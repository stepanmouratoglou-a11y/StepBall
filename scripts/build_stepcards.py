#!/usr/bin/env python3
"""
StepBall — StepCard Dataset Generator (API-Football v3 -> assets/stepcards.json)

Fetches factual seasonal football player statistics from API-Football, strips all
copyrighted image/logo URLs, computes original StepBall ratings (OVR + ATK/CRE/TEC/DEF/PHY/IMP)
and rarity tiers, and writes a lightweight JSON bundle for the Android app.

Features:
  - Zero third-party dependencies (Python 3.9+ standard library only)
  - Resumable local cache (scripts/.stepcards_cache.json) — safe for the 100 req/day free tier
  - Built-in rate limiting (6.5s delay = <10 req/min)
  - Deduplicates & merges players appearing in both domestic leagues and Champions League
  - `--rebuild-only` mode to tweak rating formulas and regenerate JSON with 0 API calls

Usage:
  1. Get a free API key at https://dashboard.api-football.com
  2. PowerShell:
       $env:API_FOOTBALL_KEY = "YOUR_API_KEY"
       python scripts/build_stepcards.py
  3. Run again the next day to finish remaining leagues automatically.
"""

from __future__ import annotations

import argparse
import json
import math
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

# Default leagues: Top 5 European leagues + UEFA Champions League
DEFAULT_LEAGUES: dict[int, tuple[str, float]] = {
    39: ("Premier League", 1.04),
    140: ("La Liga", 1.03),
    135: ("Serie A", 1.01),
    78: ("Bundesliga", 1.01),
    61: ("Ligue 1", 0.98),
    2: ("Champions League", 1.06),
}

REPO_ROOT = Path(__file__).resolve().parent.parent
DEFAULT_CACHE_PATH = REPO_ROOT / "scripts" / ".stepcards_cache.json"
DEFAULT_OUTPUT_PATH = REPO_ROOT / "app" / "src" / "main" / "assets" / "stepcards.json"
ENV_CANDIDATES = [
    REPO_ROOT / ".env",
    REPO_ROOT / "app" / ".env",
    REPO_ROOT / "scripts" / ".env",
]


def load_dotenv_files() -> None:
    """Loads KEY=VALUE pairs from .env / app/.env / scripts/.env without external packages."""
    for env_path in ENV_CANDIDATES:
        if not env_path.exists():
            continue
        try:
            for raw_line in env_path.read_text(encoding="utf-8").splitlines():
                line = raw_line.strip()
                if not line or line.startswith("#") or "=" not in line:
                    continue
                key, value = line.split("=", 1)
                key = key.strip()
                value = value.strip().strip('"').strip("'")
                if key and key not in os.environ:
                    os.environ[key] = value
        except OSError:
            continue


def clamp(value: float, low: float, high: float) -> float:
    return max(low, min(high, value))


def safe_float(value: Any, default: float = 0.0) -> float:
    if value is None:
        return default
    if isinstance(value, (int, float)):
        return float(value)
    if isinstance(value, str):
        cleaned = value.strip().replace("%", "")
        try:
            return float(cleaned)
        except ValueError:
            return default
    return default


def safe_int(value: Any, default: int = 0) -> int:
    return int(round(safe_float(value, float(default))))


def normalize_position(raw_pos: str | None) -> str:
    pos = (raw_pos or "").strip().lower()
    if "goal" in pos or pos == "gk":
        return "GK"
    if "def" in pos or pos in {"cb", "lb", "rb", "lwb", "rwb"}:
        return "DEF"
    if "mid" in pos or pos in {"cm", "cdm", "cam", "lm", "rm"}:
        return "MID"
    return "FWD"


def compute_short_name(full_name: str, last_name: str | None) -> str:
    clean = full_name.strip()
    if not clean:
        return "Player"
    if len(clean) <= 16:
        return clean
    parts = [p for p in clean.split() if p]
    if len(parts) <= 1:
        return clean[:16]
    surname = (last_name or parts[-1]).strip().split()[-1]
    return f"{parts[0][0]}. {surname}"[:16]


def load_cache(cache_path: Path, season: int) -> dict[str, Any]:
    if cache_path.exists():
        try:
            data = json.loads(cache_path.read_text(encoding="utf-8"))
            if data.get("season") == season:
                data.setdefault("leagueTeams", {})
                data.setdefault("teams", {})
                data.setdefault("leagues", {})
                data.setdefault("rawEntries", {})
                data.setdefault("liveSquads", {})  # str(player_id) -> live squad info
                data.setdefault("squadSyncedClubs", [])  # list of synced club names (lowercase)
                data.setdefault("squadSyncedTeamKeys", [])  # list of f"{league_id}_{team_id}"
                return data
        except (json.JSONDecodeError, OSError):
            pass
    return {
        "season": season,
        "leagues": {},
        "leagueTeams": {},
        "teams": {},
        "rawEntries": {},
        "liveSquads": {},
        "squadSyncedClubs": [],
        "squadSyncedTeamKeys": [],
    }


def save_cache(cache_path: Path, cache: dict[str, Any]) -> None:
    cache_path.parent.mkdir(parents=True, exist_ok=True)
    tmp_path = cache_path.with_suffix(".tmp")
    tmp_path.write_text(json.dumps(cache, ensure_ascii=False), encoding="utf-8")
    tmp_path.replace(cache_path)


def api_football_get(
    api_key: str,
    endpoint: str,
    query: dict[str, Any],
    use_rapidapi: bool = False,
) -> dict[str, Any]:
    params = urllib.parse.urlencode(query)
    if use_rapidapi:
        url = f"https://api-football-v1.p.rapidapi.com/v3/{endpoint}?{params}"
        headers = {
            "x-rapidapi-key": api_key,
            "x-rapidapi-host": "api-football-v1.p.rapidapi.com",
            "Accept": "application/json",
        }
    else:
        url = f"https://v3.football.api-sports.io/{endpoint}?{params}"
        headers = {
            "x-apisports-key": api_key,
            "Accept": "application/json",
        }

    req = urllib.request.Request(url, headers=headers, method="GET")
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            body = resp.read().decode("utf-8")
            return json.loads(body)
    except urllib.error.HTTPError as err:
        detail = err.read().decode("utf-8", errors="ignore")
        raise RuntimeError(f"HTTP {err.code} from API-Football: {detail[:300]}") from err
    except urllib.error.URLError as err:
        raise RuntimeError(f"Network error contacting API-Football: {err.reason}") from err


def fetch_league_teams(
    api_key: str,
    league_id: int,
    season: int,
    use_rapidapi: bool = False,
) -> dict[str, Any]:
    return api_football_get(
        api_key=api_key,
        endpoint="teams",
        query={"league": league_id, "season": season},
        use_rapidapi=use_rapidapi,
    )


def fetch_team_players_page(
    api_key: str,
    team_id: int,
    season: int,
    page: int,
    use_rapidapi: bool = False,
) -> dict[str, Any]:
    return api_football_get(
        api_key=api_key,
        endpoint="players",
        query={"team": team_id, "season": season, "page": page},
        use_rapidapi=use_rapidapi,
    )


def fetch_live_team_squad(
    api_key: str,
    team_id: int,
    use_rapidapi: bool = False,
) -> dict[str, Any]:
    return api_football_get(
        api_key=api_key,
        endpoint="players/squads",
        query={"team": team_id},
        use_rapidapi=use_rapidapi,
    )


def sanitize_api_item(item: dict[str, Any], league_id: int, league_name: str) -> dict[str, Any] | None:
    """
    Extracts ONLY factual stats & metadata, stripping all photo/logo/flag URLs for IP safety.
    """
    player = item.get("player") or {}
    stats_list = item.get("statistics") or []
    player_id = player.get("id")
    name = (player.get("name") or "").strip()
    if not player_id or not name or not stats_list:
        return None

    # Pick the primary club entry (most minutes in this league)
    best_stat = max(
        stats_list,
        key=lambda s: safe_int((s.get("games") or {}).get("minutes"), 0),
    )

    games = best_stat.get("games") or {}
    shots = best_stat.get("shots") or {}
    goals = best_stat.get("goals") or {}
    passes = best_stat.get("passes") or {}
    tackles = best_stat.get("tackles") or {}
    duels = best_stat.get("duels") or {}
    dribbles = best_stat.get("dribbles") or {}
    fouls = best_stat.get("fouls") or {}
    team = best_stat.get("team") or {}

    minutes = sum(safe_int((s.get("games") or {}).get("minutes"), 0) for s in stats_list)
    apps = sum(safe_int((s.get("games") or {}).get("appearences"), 0) for s in stats_list)

    return {
        "id": int(player_id),
        "name": name,
        "lastName": (player.get("lastname") or "").strip(),
        "age": safe_int(player.get("age"), 0),
        "nationality": (player.get("nationality") or "Unknown").strip(),
        "leagueId": league_id,
        "league": league_name,
        "club": (team.get("name") or "Free Agent").strip(),
        "position": normalize_position(games.get("position")),
        "shirtNumber": games.get("number") if isinstance(games.get("number"), int) else None,
        "apps": apps,
        "minutes": minutes,
        "rating": safe_float(games.get("rating"), 0.0),
        "goals": sum(safe_int((s.get("goals") or {}).get("total"), 0) for s in stats_list),
        "assists": sum(safe_int((s.get("goals") or {}).get("assists"), 0) for s in stats_list),
        "conceded": sum(safe_int((s.get("goals") or {}).get("conceded"), 0) for s in stats_list),
        "saves": sum(safe_int((s.get("goals") or {}).get("saves"), 0) for s in stats_list),
        "shotsTotal": sum(safe_int((s.get("shots") or {}).get("total"), 0) for s in stats_list),
        "shotsOn": sum(safe_int((s.get("shots") or {}).get("on"), 0) for s in stats_list),
        "passesTotal": sum(safe_int((s.get("passes") or {}).get("total"), 0) for s in stats_list),
        "passesKey": sum(safe_int((s.get("passes") or {}).get("key"), 0) for s in stats_list),
        "passAccuracy": safe_float(passes.get("accuracy"), 0.0),
        "tackles": sum(safe_int((s.get("tackles") or {}).get("total"), 0) for s in stats_list),
        "blocks": sum(safe_int((s.get("tackles") or {}).get("blocks"), 0) for s in stats_list),
        "interceptions": sum(safe_int((s.get("tackles") or {}).get("interceptions"), 0) for s in stats_list),
        "duelsTotal": sum(safe_int((s.get("duels") or {}).get("total"), 0) for s in stats_list),
        "duelsWon": sum(safe_int((s.get("duels") or {}).get("won"), 0) for s in stats_list),
        "dribblesAttempts": sum(safe_int((s.get("dribbles") or {}).get("attempts"), 0) for s in stats_list),
        "dribblesSuccess": sum(safe_int((s.get("dribbles") or {}).get("success"), 0) for s in stats_list),
        "foulsDrawn": sum(safe_int((s.get("fouls") or {}).get("drawn"), 0) for s in stats_list),
    }


def compute_stepball_ratings(merged: dict[str, Any]) -> tuple[int, dict[str, int], str]:
    """
    Original StepBall rating formula computed strictly from factual match stats.
    Produces 6 original attributes (ATK, CRE, TEC, DEF, PHY, IMP) on a 42..96 scale
    plus a position-weighted OVR and StepBall rarity tier.
    """
    pos = merged["position"]
    minutes = max(merged["minutes"], 1)
    per90 = 90.0 / minutes
    league_weight = merged["leagueWeight"]

    goals_90 = merged["goals"] * per90
    assists_90 = merged["assists"] * per90
    shots_on_90 = merged["shotsOn"] * per90
    key_passes_90 = merged["passesKey"] * per90
    passes_90 = merged["passesTotal"] * per90
    tackles_90 = merged["tackles"] * per90
    interceptions_90 = merged["interceptions"] * per90
    blocks_90 = merged["blocks"] * per90
    dribbles_90 = merged["dribblesSuccess"] * per90
    fouls_drawn_90 = merged["foulsDrawn"] * per90
    saves_90 = merged["saves"] * per90
    conceded_90 = merged["conceded"] * per90

    pass_acc = merged["passAccuracy"] if merged["passAccuracy"] > 1 else merged["passAccuracy"] * 100.0
    duel_win_pct = (merged["duelsWon"] / merged["duelsTotal"] * 100.0) if merged["duelsTotal"] >= 10 else 50.0
    dribble_pct = (
        merged["dribblesSuccess"] / merged["dribblesAttempts"] * 100.0
        if merged["dribblesAttempts"] >= 5
        else 50.0
    )

    # Sample-size confidence factor (prevents 1-game wonders from hitting 95 OVR)
    sample_factor = clamp(minutes / 1800.0, 0.55, 1.0)
    raw_rating = merged["rating"] if merged["rating"] >= 5.5 else 6.75

    if pos == "GK":
        atk = clamp(42 + passes_90 * 0.25 + assists_90 * 35, 42, 68)
        cre = clamp(48 + pass_acc * 0.30 + passes_90 * 0.20, 45, 84)
        tec = clamp(50 + pass_acc * 0.28 + (raw_rating - 6.5) * 14, 48, 86)
        # Goalkeeper DEF = shot-stopping + low goals conceded
        gk_stop = 58 + saves_90 * 7.5 - conceded_90 * 6.0 + (raw_rating - 6.7) * 18
        defense = clamp(gk_stop * league_weight, 52, 95)
        phy = clamp(58 + math.log1p(minutes) * 2.4 + duel_win_pct * 0.12, 54, 90)
    else:
        atk_raw = 46 + goals_90 * 44.0 + shots_on_90 * 10.5 + assists_90 * 14.0
        cre_raw = 46 + assists_90 * 46.0 + key_passes_90 * 11.5 + pass_acc * 0.22 + min(passes_90, 80) * 0.10
        tec_raw = 48 + dribbles_90 * 11.5 + dribble_pct * 0.18 + fouls_drawn_90 * 4.0 + pass_acc * 0.14
        def_raw = 40 + tackles_90 * 7.2 + interceptions_90 * 7.8 + blocks_90 * 6.0 + duel_win_pct * 0.14
        phy_raw = 46 + duel_win_pct * 0.30 + math.log1p(minutes) * 1.8 + tackles_90 * 1.8

        atk = clamp(atk_raw * league_weight, 42, 96)
        cre = clamp(cre_raw * league_weight, 44, 95)
        tec = clamp(tec_raw * league_weight, 45, 95)
        defense = clamp(def_raw * league_weight, 42, 95)
        phy = clamp(phy_raw * league_weight, 46, 94)

    # Match Impact (average match rating + UCL presence + reliability)
    ucl_bonus = 3.0 if merged["hasUclMinutes"] else 0.0
    imp = clamp((55.0 + (raw_rating - 6.5) * 24.0 + ucl_bonus) * league_weight, 48, 96)

    # Position-weighted OVR
    if pos == "FWD":
        base_ovr = atk * 0.34 + tec * 0.20 + cre * 0.16 + phy * 0.12 + imp * 0.18
    elif pos == "MID":
        base_ovr = cre * 0.28 + tec * 0.22 + imp * 0.20 + defense * 0.14 + atk * 0.08 + phy * 0.08
    elif pos == "DEF":
        base_ovr = defense * 0.36 + phy * 0.22 + imp * 0.20 + cre * 0.12 + tec * 0.10
    else:  # GK
        base_ovr = defense * 0.48 + imp * 0.26 + phy * 0.14 + cre * 0.12

    # Blend slightly toward 68 for low-minute players so OVR stays realistic
    adjusted_ovr = base_ovr * (0.72 + 0.28 * sample_factor) + 68.0 * (0.28 * (1.0 - sample_factor))
    ovr = int(round(clamp(adjusted_ovr, 58, 95)))

    rarity = (
        "STEP_LEGEND"
        if ovr >= 88
        else "ALL_STAR"
        if ovr >= 83
        else "CAPTAIN"
        if ovr >= 78
        else "FIRST_TEAM"
        if ovr >= 72
        else "ACADEMY"
    )

    stats = {
        "atk": int(round(atk)),
        "cre": int(round(cre)),
        "tec": int(round(tec)),
        "def": int(round(defense)),
        "phy": int(round(phy)),
        "imp": int(round(imp)),
    }
    return ovr, stats, rarity


def build_stepcards_from_cache(
    cache: dict[str, Any],
    min_minutes: int,
    max_cards: int,
) -> list[dict[str, Any]]:
    by_player: dict[int, list[dict[str, Any]]] = {}
    for record in cache.get("rawEntries", {}).values():
        pid = record["id"]
        by_player.setdefault(pid, []).append(record)

    live_squads: dict[str, Any] = cache.get("liveSquads") or {}
    synced_clubs: set[str] = {c.lower() for c in (cache.get("squadSyncedClubs") or [])}

    cards: list[dict[str, Any]] = []
    skipped_departed = 0
    for pid, entries in by_player.items():
        # Prefer domestic league entry for primary club/league display; fall back to highest minutes
        domestic = [e for e in entries if e["leagueId"] != 2]
        primary = max(domestic or entries, key=lambda e: e["minutes"])

        total_minutes = sum(e["minutes"] for e in entries)
        if total_minutes < min_minutes:
            continue

        # Live-squad reconciliation: override club/league/shirtNumber with live squad data,
        # and exclude players who have left a club whose live squad has already been synced.
        live_info = live_squads.get(str(pid))
        if live_info is None and primary["club"].lower() in synced_clubs:
            skipped_departed += 1
            continue

        active_club = live_info["club"] if live_info else primary["club"]
        active_league = live_info["league"] if live_info else primary["league"]
        active_league_id = live_info["leagueId"] if live_info else primary["leagueId"]
        active_position = live_info["position"] if live_info else primary["position"]
        active_age = live_info["age"] if (live_info and live_info.get("age")) else primary["age"]
        active_shirt = live_info.get("shirtNumber") if live_info else primary.get("shirtNumber")

        total_apps = sum(e["apps"] for e in entries)
        weighted_rating_num = sum(e["rating"] * max(e["minutes"], 1) for e in entries if e["rating"] > 0)
        weighted_rating_den = sum(max(e["minutes"], 1) for e in entries if e["rating"] > 0)
        avg_rating = (weighted_rating_num / weighted_rating_den) if weighted_rating_den > 0 else 0.0

        league_weight = DEFAULT_LEAGUES.get(active_league_id, (active_league, 1.0))[1]
        has_ucl = any(e["leagueId"] == 2 and e["minutes"] >= 90 for e in entries)

        merged = {
            "id": pid,
            "name": primary["name"],
            "lastName": primary.get("lastName", ""),
            "age": active_age,
            "nationality": primary["nationality"],
            "club": active_club,
            "league": active_league,
            "position": active_position,
            "shirtNumber": active_shirt,
            "apps": total_apps,
            "minutes": total_minutes,
            "rating": avg_rating,
            "leagueWeight": league_weight,
            "hasUclMinutes": has_ucl,
            "goals": sum(e["goals"] for e in entries),
            "assists": sum(e["assists"] for e in entries),
            "conceded": sum(e["conceded"] for e in entries),
            "saves": sum(e["saves"] for e in entries),
            "shotsTotal": sum(e["shotsTotal"] for e in entries),
            "shotsOn": sum(e["shotsOn"] for e in entries),
            "passesTotal": sum(e["passesTotal"] for e in entries),
            "passesKey": sum(e["passesKey"] for e in entries),
            "passAccuracy": primary["passAccuracy"],
            "tackles": sum(e["tackles"] for e in entries),
            "blocks": sum(e["blocks"] for e in entries),
            "interceptions": sum(e["interceptions"] for e in entries),
            "duelsTotal": sum(e["duelsTotal"] for e in entries),
            "duelsWon": sum(e["duelsWon"] for e in entries),
            "dribblesAttempts": sum(e["dribblesAttempts"] for e in entries),
            "dribblesSuccess": sum(e["dribblesSuccess"] for e in entries),
            "foulsDrawn": sum(e["foulsDrawn"] for e in entries),
        }

        ovr, stats, rarity = compute_stepball_ratings(merged)

        cards.append(
            {
                "id": pid,
                "name": merged["name"],
                "shortName": compute_short_name(merged["name"], merged["lastName"]),
                "nationality": merged["nationality"],
                "age": merged["age"],
                "club": merged["club"],
                "league": merged["league"],
                "position": merged["position"],
                "shirtNumber": merged["shirtNumber"],
                "ovr": ovr,
                "rarity": rarity,
                "stats": stats,
                "seasonTotals": {
                    "apps": total_apps,
                    "minutes": total_minutes,
                    "goals": merged["goals"],
                    "assists": merged["assists"],
                },
            }
        )

    if skipped_departed > 0:
        print(f"[SYNC] Removed {skipped_departed} outdated club assignments using live squads.")
    cards.sort(key=lambda c: (-c["ovr"], -c["seasonTotals"]["minutes"], c["name"]))
    if max_cards > 0:
        cards = cards[:max_cards]
    return cards


def main() -> int:
    load_dotenv_files()
    parser = argparse.ArgumentParser(description="Build StepCard JSON dataset from API-Football v3.")
    parser.add_argument("--api-key", default=os.environ.get("API_FOOTBALL_KEY", ""), help="API-Football API key")
    parser.add_argument("--rapidapi", action="store_true", help="Use RapidAPI host instead of api-sports.io")
    parser.add_argument("--season", type=int, default=2024, help="Season start year (free tier supports up to 2024)")
    parser.add_argument(
        "--leagues",
        default=",".join(str(lid) for lid in DEFAULT_LEAGUES.keys()),
        help="Comma-separated API-Football league IDs (default: Top 5 + UCL)",
    )
    parser.add_argument("--max-requests", type=int, default=90, help="Max API requests for this run (default: 90)")
    parser.add_argument("--max-page", type=int, default=3, help="Max page number per team (free tier max is 3)")
    parser.add_argument("--delay", type=float, default=6.5, help="Seconds between requests (free tier: 10 req/min)")
    parser.add_argument("--min-minutes", type=int, default=270, help="Minimum minutes played to include a card")
    parser.add_argument("--max-cards", type=int, default=2500, help="Maximum number of cards to export (0 = unlimited)")
    parser.add_argument("--cache", type=Path, default=DEFAULT_CACHE_PATH, help="Path to resumable cache JSON")
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT_PATH, help="Output Android assets JSON path")
    parser.add_argument("--rebuild-only", action="store_true", help="Rebuild JSON from cache without calling API")
    parser.add_argument(
        "--sync-squads",
        action="store_true",
        help="Sync live current-season squads & shirt numbers via /players/squads (1 req/club, works on free plan!)",
    )
    parser.add_argument("--status", action="store_true", help="Check remaining daily API-Football quota (0 requests used)")
    args = parser.parse_args()

    if args.status:
        if not args.api_key:
            print("ERROR: Missing API key.", file=sys.stderr)
            return 1
        st = api_football_get(args.api_key, "status", {}, use_rapidapi=args.rapidapi).get("response") or {}
        req_info = st.get("requests") or {}
        sub_info = st.get("subscription") or {}
        print(
            f"API-Football Plan: {sub_info.get('plan')} | "
            f"Used today: {req_info.get('current')}/{req_info.get('limit_day')}"
        )
        return 0

    cache = load_cache(args.cache, season=args.season)
    league_ids = [int(x.strip()) for x in args.leagues.split(",") if x.strip().isdigit()]

    if args.sync_squads:
        if not args.api_key:
            print("ERROR: Missing API key.", file=sys.stderr)
            return 1

        synced_keys: set[str] = set(cache.get("squadSyncedTeamKeys") or [])
        synced_clubs: set[str] = set(cache.get("squadSyncedClubs") or [])
        requests_made = 0

        for league_id in league_ids:
            if league_id == 2:
                continue  # UCL clubs are already covered by domestic leagues
            league_name = DEFAULT_LEAGUES.get(league_id, (f"League {league_id}", 1.0))[0]
            lkey = str(league_id)
            teams_list = cache["leagueTeams"].get(lkey)
            if not teams_list:
                if requests_made >= args.max_requests:
                    break
                print(f"[TEAMS] Fetching clubs for {league_name} ({league_id}) ...", flush=True)
                t_payload = fetch_league_teams(args.api_key, league_id, args.season, args.rapidapi)
                requests_made += 1
                if t_payload.get("errors"):
                    print(f"[API ERROR] {t_payload.get('errors')}", file=sys.stderr)
                    save_cache(args.cache, cache)
                    return 2
                teams_list = [
                    {"id": int(e["team"]["id"]), "name": (e["team"].get("name") or "").strip()}
                    for e in (t_payload.get("response") or [])
                    if (e.get("team") or {}).get("id")
                ]
                cache["leagueTeams"][lkey] = teams_list
                save_cache(args.cache, cache)
                if requests_made < args.max_requests:
                    time.sleep(max(args.delay, 0.2))

            for team in teams_list:
                team_id = int(team["id"])
                team_name = team["name"]
                tkey = f"{league_id}_{team_id}"
                if tkey in synced_keys:
                    continue
                if requests_made >= args.max_requests:
                    print(f"\nReached --max-requests ({args.max_requests}). Live squad sync progress saved!")
                    break

                print(f"[LIVE SQUAD] {league_name} | {team_name} ({team_id}) ...", flush=True)
                try:
                    sq_payload = fetch_live_team_squad(args.api_key, team_id, args.rapidapi)
                except RuntimeError as err:
                    print(f"[STOP] {err}", file=sys.stderr)
                    save_cache(args.cache, cache)
                    return 2

                requests_made += 1
                if sq_payload.get("errors"):
                    print(f"[API ERROR] {sq_payload.get('errors')}", file=sys.stderr)
                    save_cache(args.cache, cache)
                    return 2

                resp = sq_payload.get("response") or []
                sq_players = (resp[0].get("players") if resp else []) or []
                for p in sq_players:
                    pid = p.get("id")
                    if not pid:
                        continue
                    cache["liveSquads"][str(int(pid))] = {
                        "id": int(pid),
                        "name": (p.get("name") or "").strip(),
                        "age": safe_int(p.get("age"), 0),
                        "shirtNumber": p.get("number") if isinstance(p.get("number"), int) else None,
                        "position": normalize_position(p.get("position")),
                        "club": team_name,
                        "league": league_name,
                        "leagueId": league_id,
                    }
                synced_keys.add(tkey)
                synced_clubs.add(team_name)
                cache["squadSyncedTeamKeys"] = sorted(synced_keys)
                cache["squadSyncedClubs"] = sorted(synced_clubs)
                save_cache(args.cache, cache)
                print(f"  -> Synced {len(sq_players)} live players for {team_name}.")
                if requests_made < args.max_requests:
                    time.sleep(max(args.delay, 0.2))

            if requests_made >= args.max_requests:
                break

    elif not args.rebuild_only:
        if not args.api_key:
            print(
                "ERROR: Missing API key. Set API_FOOTBALL_KEY env var or pass --api-key YOUR_KEY.",
                file=sys.stderr,
            )
            return 1

        requests_made = 0
        for league_id in league_ids:
            league_name = DEFAULT_LEAGUES.get(league_id, (f"League {league_id}", 1.0))[0]
            lkey = str(league_id)

            # Step 1: Fetch & cache the list of teams in this league (1 API call per league)
            teams_list = cache["leagueTeams"].get(lkey)
            if not teams_list:
                if requests_made >= args.max_requests:
                    print(
                        f"\nReached --max-requests ({args.max_requests}). "
                        "Progress saved! Re-run tomorrow to continue."
                    )
                    break
                print(f"[TEAMS] Fetching clubs for {league_name} ({league_id}) season {args.season} ...", flush=True)
                try:
                    t_payload = fetch_league_teams(
                        api_key=args.api_key,
                        league_id=league_id,
                        season=args.season,
                        use_rapidapi=args.rapidapi,
                    )
                except RuntimeError as err:
                    print(f"[STOP] {err}", file=sys.stderr)
                    save_cache(args.cache, cache)
                    return 2

                requests_made += 1
                api_errors = t_payload.get("errors")
                if api_errors:
                    print(f"[API ERROR] {api_errors}", file=sys.stderr)
                    save_cache(args.cache, cache)
                    return 2

                teams_list = []
                for entry in t_payload.get("response") or []:
                    team_obj = entry.get("team") or {}
                    tid = team_obj.get("id")
                    tname = (team_obj.get("name") or "").strip()
                    if tid and tname:
                        teams_list.append({"id": int(tid), "name": tname})

                cache["leagueTeams"][lkey] = teams_list
                save_cache(args.cache, cache)
                print(f"  -> Found {len(teams_list)} clubs in {league_name}.")
                if requests_made < args.max_requests:
                    time.sleep(max(args.delay, 0.2))

            # Step 2: Fetch each club's squad (typically 1-2 pages, always <= --max-page 3!)
            for team in teams_list:
                team_id = int(team["id"])
                team_name = team["name"]
                tkey = f"{league_id}_{team_id}"
                tstate = cache["teams"].setdefault(
                    tkey, {"nextPage": 1, "totalPages": None, "done": False}
                )
                if tstate.get("done"):
                    continue

                while not tstate.get("done"):
                    if requests_made >= args.max_requests:
                        print(
                            f"\nReached --max-requests ({args.max_requests}). "
                            "Progress saved! Re-run tomorrow to continue."
                        )
                        break

                    page = int(tstate.get("nextPage", 1))
                    if page > args.max_page:
                        tstate["done"] = True
                        save_cache(args.cache, cache)
                        break

                    print(
                        f"[FETCH] {league_name} | {team_name} ({team_id}) — page {page} ...",
                        flush=True,
                    )
                    try:
                        payload = fetch_team_players_page(
                            api_key=args.api_key,
                            team_id=team_id,
                            season=args.season,
                            page=page,
                            use_rapidapi=args.rapidapi,
                        )
                    except RuntimeError as err:
                        print(f"[STOP] {err}", file=sys.stderr)
                        save_cache(args.cache, cache)
                        return 2

                    requests_made += 1
                    api_errors = payload.get("errors")
                    if api_errors:
                        print(f"[API ERROR] {api_errors}", file=sys.stderr)
                        save_cache(args.cache, cache)
                        return 2

                    paging = payload.get("paging") or {}
                    total_pages = safe_int(paging.get("total"), page)
                    capped_total = min(total_pages, args.max_page)
                    items = payload.get("response") or []

                    added = 0
                    for item in items:
                        # Prefer the club's stats for this league when filtering multi-competition responses
                        stats_all = item.get("statistics") or []
                        league_stats = [
                            s for s in stats_all if safe_int((s.get("league") or {}).get("id"), -1) == league_id
                        ]
                        filtered_item = dict(item)
                        if league_stats:
                            filtered_item["statistics"] = league_stats
                        sanitized = sanitize_api_item(filtered_item, league_id, league_name)
                        if sanitized is not None:
                            cache["rawEntries"][f"{league_id}_{sanitized['id']}"] = sanitized
                            added += 1

                    tstate["totalPages"] = capped_total
                    if page >= capped_total or not items:
                        tstate["done"] = True
                        tstate["nextPage"] = capped_total + 1
                        print(f"  -> Saved {added} players. {team_name} complete ({page}/{capped_total}).")
                    else:
                        tstate["nextPage"] = page + 1
                        print(f"  -> Saved {added} players (page {page}/{capped_total}).")

                    save_cache(args.cache, cache)

                    if requests_made < args.max_requests:
                        time.sleep(max(args.delay, 0.2))

                if requests_made >= args.max_requests:
                    break

            if requests_made >= args.max_requests:
                break

    # Build final StepCards JSON from whatever is currently cached
    cards = build_stepcards_from_cache(
        cache=cache,
        min_minutes=args.min_minutes,
        max_cards=args.max_cards,
    )

    output_payload = {
        "version": 1,
        "season": args.season,
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "totalCards": len(cards),
        "cards": cards,
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(
        json.dumps(output_payload, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )

    rarity_counts: dict[str, int] = {}
    for c in cards:
        rarity_counts[c["rarity"]] = rarity_counts.get(c["rarity"], 0) + 1

    print(f"\nWrote {len(cards)} StepCards to {args.output}")
    if rarity_counts:
        summary = ", ".join(f"{k}: {v}" for k, v in sorted(rarity_counts.items()))
        print(f"Rarity breakdown -> {summary}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
