#!/usr/bin/env python3
"""
Builds ONE unified master footballer dataset at `app/src/main/assets/players_master.json`
by combining ALL local project sources + enriching with Wikidata's free public SPARQL API
(no API key required, no copyrighted crests/images).

Sources merged:
  1. app/src/main/assets/players_grid_clean.json (existing 4,169+ grid players & trophies)
  2. app/src/main/assets/stepcards.json + scripts/.stepcards_cache.json (StepCards catalog)
  3. app/src/main/kotlin/.../ImposterPlayerPool.kt (400 curated active & legendary players)
  4. app/src/main/kotlin/.../CareerPathQuestions.kt (curated career club histories)
  5. Public Wikidata SPARQL API (thousands of active & legendary players with nationalities,
     current club, and previous clubs across major world clubs)

Usage:
    python scripts/build_master_players.py              # Merge all local + fetch Wikidata API
    python scripts/build_master_players.py --skip-api   # Instant offline rebuild from local + cache
    python scripts/build_master_players.py --refresh    # Re-query Wikidata API ignoring cache
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import time
import unicodedata
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timezone
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets"
KOTLIN_DATA_DIR = ROOT / "app" / "src" / "main" / "kotlin" / "com" / "stepan" / "stepball" / "data"

GRID_JSON_PATH = ASSETS_DIR / "players_grid_clean.json"
STEPCARDS_JSON_PATH = ASSETS_DIR / "stepcards.json"
STEPCARDS_CACHE_PATH = ROOT / "scripts" / ".stepcards_cache.json"
WIKIDATA_CACHE_PATH = ROOT / "scripts" / ".master_players_cache.json"
SPORTING_NAT_CACHE_PATH = ROOT / "scripts" / ".sporting_nationalities_cache.json"
OUTPUT_MASTER_PATH = ASSETS_DIR / "players_master.json"

WIKIDATA_SPARQL_URL = "https://query.wikidata.org/sparql"
HTTP_HEADERS = {
    "User-Agent": "QuizBallMasterPlayerBuilder/1.0 (Android Football Trivia App; mailto:stepanmouratoglou@gmail.com)",
    "Accept": "application/sparql-results+json",
}

# Major clubs on Wikidata (QID -> canonical club name matching QuizBall/Tiki-Taka)
WIKIDATA_CLUBS: list[tuple[str, str]] = [
    ("Q8682", "Real Madrid"),
    ("Q7156", "Barcelona"),
    ("Q8701", "Atlético Madrid"),
    ("Q50602", "Man City"),
    ("Q18656", "Man Utd"),
    ("Q9617", "Arsenal"),
    ("Q1130849", "Liverpool"),
    ("Q9616", "Chelsea"),
    ("Q18741", "Tottenham"),
    ("Q15789", "Bayern Munich"),
    ("Q41420", "Bor. Dortmund"),
    ("Q104761", "Bayer Leverkusen"),
    ("Q702455", "RB Leipzig"),
    ("Q1422", "Juventus"),
    ("Q1543", "AC Milan"),
    ("Q631", "Inter"),
    ("Q2641", "Napoli"),
    ("Q2739", "AS Roma"),
    ("Q483020", "Paris SG"),
    ("Q132885", "Marseille"),
    ("Q704", "Olympique Lyon"),
    ("Q81888", "Ajax"),
    ("Q11938", "PSV Eindhoven"),
    ("Q131499", "Benfica"),
    ("Q128446", "FC Porto"),
    ("Q75729", "Sporting CP"),
    ("Q18711", "Newcastle"),
    ("Q18716", "Aston Villa"),
    ("Q10329", "Sevilla FC"),
    ("Q10333", "Valencia"),
    ("Q8723", "Real Betis"),
    ("Q12297", "Villarreal"),
    ("Q170703", "Boca Juniors"),
    ("Q15799", "River Plate"),
    ("Q17479", "Flamengo"),
    ("Q80958", "Santos"),
]

# Club name canonicalization table (lowercased -> canonical name used across QuizBall)
CLUB_ALIASES: dict[str, str] = {
    "real madrid cf": "Real Madrid",
    "real madrid c.f.": "Real Madrid",
    "real madrid club de fútbol": "Real Madrid",
    "real madrid": "Real Madrid",
    "fc girondins de bordeaux": "G. Bordeaux",
    "bordeaux": "G. Bordeaux",
    "deportivo alavés": "Alavés",
    "fc barcelona": "Barcelona",
    "barcelona": "Barcelona",
    "atletico madrid": "Atlético Madrid",
    "atlético de madrid": "Atlético Madrid",
    "club atlético de madrid": "Atlético Madrid",
    "manchester city": "Man City",
    "manchester city f.c.": "Man City",
    "man city": "Man City",
    "manchester united": "Man Utd",
    "manchester united f.c.": "Man Utd",
    "man utd": "Man Utd",
    "arsenal f.c.": "Arsenal",
    "arsenal fc": "Arsenal",
    "liverpool f.c.": "Liverpool",
    "liverpool fc": "Liverpool",
    "chelsea f.c.": "Chelsea",
    "chelsea fc": "Chelsea",
    "tottenham hotspur": "Tottenham",
    "tottenham hotspur f.c.": "Tottenham",
    "fc bayern munich": "Bayern Munich",
    "fc bayern münchen": "Bayern Munich",
    "bayern münchen": "Bayern Munich",
    "borussia dortmund": "Bor. Dortmund",
    "bvb": "Bor. Dortmund",
    "bayer 04 leverkusen": "Bayer Leverkusen",
    "bayer leverkusen": "Bayer Leverkusen",
    "rasenballsport leipzig": "RB Leipzig",
    "juventus f.c.": "Juventus",
    "juventus fc": "Juventus",
    "a.c. milan": "AC Milan",
    "ac milan": "AC Milan",
    "inter milan": "Inter",
    "fc internazionale milano": "Inter",
    "internazionale": "Inter",
    "s.s.c. napoli": "Napoli",
    "ssc napoli": "Napoli",
    "a.s. roma": "AS Roma",
    "as roma": "AS Roma",
    "paris saint-germain": "Paris SG",
    "paris saint-germain f.c.": "Paris SG",
    "psg": "Paris SG",
    "olympique de marseille": "Marseille",
    "olympique lyonnais": "Olympique Lyon",
    "lyon": "Olympique Lyon",
    "as monaco": "Monaco",
    "as monaco fc": "Monaco",
    "afc ajax": "Ajax",
    "psv": "PSV Eindhoven",
    "s.l. benfica": "Benfica",
    "sl benfica": "Benfica",
    "sporting cp": "Sporting CP",
    "sporting clube de portugal": "Sporting CP",
    "sporting lisbon": "Sporting CP",
    "newcastle united": "Newcastle",
    "newcastle united f.c.": "Newcastle",
    "aston villa f.c.": "Aston Villa",
    "west ham united": "West Ham",
    "west ham united f.c.": "West Ham",
    "wolverhampton wanderers": "Wolves",
    "wolverhampton wanderers f.c.": "Wolves",
    "brighton & hove albion": "Brighton",
    "brighton & hove albion f.c.": "Brighton",
    "nottingham forest": "Forest",
    "nottingham forest f.c.": "Forest",
    "leicester city": "Leicester",
    "leicester city f.c.": "Leicester",
    "everton f.c.": "Everton",
    "crystal palace f.c.": "Crystal Palace",
    "fulham f.c.": "Fulham",
    "brentford f.c.": "Brentford",
    "afc bournemouth": "Bournemouth",
    "southampton f.c.": "Southampton",
    "leeds united": "Leeds",
    "sevilla": "Sevilla FC",
    "sevilla fc": "Sevilla FC",
    "valencia cf": "Valencia",
    "villarreal cf": "Villarreal",
    "athletic bilbao": "Athletic",
    "athletic club": "Athletic",
    "real sociedad": "Real Sociedad",
    "celta vigo": "Celta de Vigo",
    "girona fc": "Girona",
    "eintracht frankfurt": "E. Frankfurt",
    "borussia mönchengladbach": "Bor. M'gladbach",
    "atalanta": "Atalanta BC",
    "s.s. lazio": "Lazio",
    "acf fiorentina": "Fiorentina",
    "bologna f.c. 1909": "Bologna",
    "lille osc": "LOSC Lille",
    "lille": "LOSC Lille",
    "inter miami cf": "Inter Miami",
    "al-nassr fc": "Al-Nassr",
    "al-hilal sfc": "Al-Hilal",
    "al-ittihad club": "Al-Ittihad",
    "birmingham city f.c.": "Birmingham",
    "birmingham city": "Birmingham",
}

NATION_ALIASES: dict[str, str] = {
    "republic of ireland": "Ireland",
    "turkey": "Türkiye",
    "turkey a2": "Türkiye",
    "ivory coast": "Cote d'Ivoire",
    "côte d'ivoire": "Cote d'Ivoire",
    "united states": "USA",
    "united states of america": "USA",
    "korea republic": "South Korea",
    "czechia": "Czech Republic",
    "czech republic national beach soccer team": "Czech Republic",
    "czechoslovakia": "Czech Republic",
    "congo dr": "DR Congo",
    "democratic republic of the congo": "DR Congo",
    "kingdom of the netherlands": "Netherlands",
    "kingdom of denmark": "Denmark",
    "united kingdom": "England",
    "bosnia and herzegovina": "Bosnia-Herzegovina",
    "people's republic of china": "China",
    "canadian": "Canada",
    "the gambia": "Gambia",
    "east germany": "Germany",
    "west germany": "Germany",
    "serbia and montenegro": "Serbia",
    "cis": "Russia",
}

NON_FIFA_REGIONAL_TEAMS: set[str] = {
    "corsica", "catalonia", "basque country", "galicia", "andalusia",
    "united kingdom", "kingdom of italy", "soviet union", "yugoslavia",
}


def strip_accents(text: str) -> str:
    nfd = unicodedata.normalize("NFD", text)
    return "".join(ch for ch in nfd if unicodedata.category(ch) != "Mn")


def norm_key(name: str) -> str:
    cleaned = strip_accents(name).lower()
    cleaned = re.sub(r"[^a-z0-9\s]", " ", cleaned)
    return re.sub(r"\s+", " ", cleaned).strip()


def canonical_club(raw: str) -> str:
    s = raw.strip()
    if not s:
        return ""
    # Drop youth/national team labels when pulling from Wikidata
    low = s.lower()
    if any(
        bad in low
        for bad in (
            "national football team",
            "national under-",
            "u-17",
            "u-18",
            "u-19",
            "u-20",
            "u-21",
            "u-23",
            "u19",
            "u21",
            "u23",
            "youth",
            "academy",
            "women",
            "femenino",
            "féminine",
            " castilla",
            " ii",
            " b",
        )
    ):
        # Allow legitimate club names ending in "B" only if explicitly known
        if low.endswith(" b") or "national" in low or "u-" in low or "u19" in low or "u21" in low or "women" in low or "castilla" in low or "atlètic" in low or "fortuna" in low:
            return ""
    if low in CLUB_ALIASES:
        return CLUB_ALIASES[low]
    # Strip trailing F.C. / C.F. / S.C.
    stripped = re.sub(r"\s+(F\.?C\.?|C\.?F\.?|A\.?F\.?C\.?|S\.?C\.?)$", "", s, flags=re.IGNORECASE).strip()
    if stripped.lower() in CLUB_ALIASES:
        return CLUB_ALIASES[stripped.lower()]
    return stripped


def canonical_nation(raw: str) -> str:
    s = raw.strip()
    if not s:
        return ""
    low = s.lower()
    if low in NATION_ALIASES:
        return NATION_ALIASES[low]
    return s


def canonical_position(raw: str | None) -> str | None:
    if not raw:
        return None
    low = raw.strip().lower()
    if low in ("gk", "goalkeeper"):
        return "GK"
    if any(k in low for k in ("def", "back", "stopper", "sweeper")):
        return "DEF"
    if any(k in low for k in ("mid", "playmaker")):
        return "MID"
    if any(k in low for k in ("fwd", "forw", "strik", "wing", "attack")):
        return "FWD"
    return None


class MasterRegistry:
    """Deduplicating player registry merging all local & API sources."""

    def __init__(self) -> None:
        self.players: dict[str, dict[str, Any]] = {}
        self.initial_index: dict[str, list[str]] = {}

    def _index_initial(self, key: str) -> None:
        parts = key.split()
        if len(parts) >= 2 and len(parts[-1]) >= 3:
            ik = f"{parts[0][0]} {parts[-1]}"
            bucket = self.initial_index.setdefault(ik, [])
            if key not in bucket:
                bucket.append(key)

    def _resolve_existing_key(self, name: str, clubs: list[str], nations: list[str]) -> str | None:
        key = norm_key(name)
        if not key:
            return None
        if key in self.players:
            return key
        # Match abbreviated names like "B. Saka" -> "Bukayo Saka" if unique or shares club/nation
        parts = key.split()
        if len(parts) >= 2 and len(parts[0]) == 1 and len(parts[-1]) >= 3:
            ik = f"{parts[0][0]} {parts[-1]}"
            candidates = self.initial_index.get(ik, [])
            if len(candidates) == 1:
                return candidates[0]
            club_set = {c.lower() for c in clubs}
            nation_set = {n.lower() for n in nations}
            for cand in candidates:
                rec = self.players[cand]
                if (club_set and any(c.lower() in club_set for c in rec["clubs"])) or (
                    nation_set and any(n.lower() in nation_set for n in rec["nationalities"])
                ):
                    return cand
        return None

    def upsert(
        self,
        name: str,
        nationalities: list[str] | None = None,
        primary_nationality: str | None = None,
        clubs: list[str] | None = None,
        current_club: str | None = None,
        overwrite_current_club: bool = True,
        trophies: list[str] | None = None,
        position: str | None = None,
        prefer_name: bool = False,
    ) -> None:
        clean_name = name.strip()
        if not clean_name or len(clean_name) < 2:
            return
        # Skip raw Wikidata Q-IDs if label missing
        if re.fullmatch(r"Q\d+", clean_name):
            return

        clean_nations = [
            n for n in (canonical_nation(x) for x in (nationalities or []))
            if n and n.lower() not in NON_FIFA_REGIONAL_TEAMS
        ]
        clean_primary = canonical_nation(primary_nationality) if primary_nationality else ""
        if clean_primary.lower() in NON_FIFA_REGIONAL_TEAMS:
            clean_primary = ""
        if clean_primary and clean_primary not in clean_nations:
            clean_nations.insert(0, clean_primary)

        clean_clubs = [c for c in (canonical_club(x) for x in (clubs or [])) if c]
        clean_current = canonical_club(current_club) if current_club else ""
        if clean_current and clean_current not in clean_clubs:
            clean_clubs.append(clean_current)
        clean_pos = canonical_position(position)
        clean_trophies = [t.strip() for t in (trophies or []) if t and t.strip()]

        existing_key = self._resolve_existing_key(clean_name, clean_clubs, clean_nations)
        if existing_key is None:
            key = norm_key(clean_name)
            if not key:
                return
            self.players[key] = {
                "name": clean_name,
                "primaryNationality": clean_primary or None,
                "nationalities": list(dict.fromkeys(clean_nations)),
                "currentClub": clean_current or None,
                "clubs": list(dict.fromkeys(clean_clubs)),
                "trophies": list(dict.fromkeys(clean_trophies)),
                "position": clean_pos,
            }
            self._index_initial(key)
        else:
            rec = self.players[existing_key]
            # Prefer full non-abbreviated name over "B. Saka"
            existing_is_abbrev = bool(re.match(r"^[A-Z]\.\s", rec["name"]))
            new_is_abbrev = bool(re.match(r"^[A-Z]\.\s", clean_name))
            if (prefer_name and not new_is_abbrev) or (existing_is_abbrev and not new_is_abbrev):
                rec["name"] = clean_name
            if clean_primary:
                rec["primaryNationality"] = clean_primary
            for n in clean_nations:
                if n not in rec["nationalities"]:
                    rec["nationalities"].append(n)
            for c in clean_clubs:
                if c not in rec["clubs"]:
                    rec["clubs"].append(c)
            if clean_current and (overwrite_current_club or not rec["currentClub"]):
                rec["currentClub"] = clean_current
            for t in clean_trophies:
                if t not in rec["trophies"]:
                    rec["trophies"].append(t)
            if clean_pos and not rec["position"]:
                rec["position"] = clean_pos

    def apply_sporting_nationalities(self, sporting_map: dict[str, str]) -> int:
        applied = 0
        for key, rec in self.players.items():
            raw = sporting_map.get(key) or sporting_map.get(norm_key(rec["name"]))
            if not raw:
                continue
            nat = canonical_nation(raw)
            if not nat or nat.lower() in NON_FIFA_REGIONAL_TEAMS:
                continue
            rec["primaryNationality"] = nat
            if nat not in rec["nationalities"]:
                rec["nationalities"].insert(0, nat)
            applied += 1
        return applied

    def export_list(self) -> list[dict[str, Any]]:
        out: list[dict[str, Any]] = []
        for rec in self.players.values():
            clubs = sorted(dict.fromkeys(rec["clubs"]))
            current = rec["currentClub"]
            previous = [c for c in clubs if not current or c.lower() != current.lower()]
            all_nats = sorted(dict.fromkeys(rec["nationalities"]))
            primary = rec.get("primaryNationality") or (all_nats[0] if all_nats else None)
            if primary:
                ordered_nats = [primary] + [n for n in all_nats if n != primary]
            else:
                ordered_nats = all_nats
            item: dict[str, Any] = {
                "name": rec["name"],
                "nationalities": ordered_nats,
                "clubs": clubs,
            }
            if primary:
                item["primaryNationality"] = primary
            if current:
                item["currentClub"] = current
            if previous:
                item["previousClubs"] = previous
            if rec["trophies"]:
                item["trophies"] = sorted(dict.fromkeys(rec["trophies"]))
            if rec["position"]:
                item["position"] = rec["position"]
            out.append(item)
        out.sort(key=lambda x: norm_key(x["name"]))
        return out


# ---------------------------------------------------------------------------
# Local Source Loaders
# ---------------------------------------------------------------------------

def load_players_grid_clean(reg: MasterRegistry) -> int:
    if not GRID_JSON_PATH.exists():
        return 0
    data = json.loads(GRID_JSON_PATH.read_text(encoding="utf-8"))
    count = 0
    for row in data:
        reg.upsert(
            name=row.get("name", ""),
            nationalities=row.get("nationalities", []),
            clubs=row.get("clubs", []),
            trophies=row.get("trophies", []),
            prefer_name=True,
        )
        count += 1
    return count


def load_stepcards(reg: MasterRegistry) -> int:
    count = 0
    if STEPCARDS_JSON_PATH.exists():
        raw = json.loads(STEPCARDS_JSON_PATH.read_text(encoding="utf-8"))
        for card in raw.get("cards", []):
            nat = card.get("nationality", "")
            reg.upsert(
                name=card.get("name", ""),
                nationalities=[nat] if nat else [],
                primary_nationality=nat or None,
                clubs=[card.get("club", "")] if card.get("club") else [],
                current_club=card.get("club"),
                position=card.get("position"),
            )
            count += 1

    if STEPCARDS_CACHE_PATH.exists():
        cache = json.loads(STEPCARDS_CACHE_PATH.read_text(encoding="utf-8"))
        for entry in cache.get("players", {}).values():
            p = entry.get("player") or {}
            stats = (entry.get("statistics") or [{}])[0]
            team = (stats.get("team") or {}).get("name")
            pos = (stats.get("games") or {}).get("position")
            full_name = f"{p.get('firstname', '').strip()} {p.get('lastname', '').strip()}".strip()
            name = full_name if len(full_name) > len(p.get("name", "")) else p.get("name", "")
            if name:
                nat = p.get("nationality", "")
                reg.upsert(
                    name=name,
                    nationalities=[nat] if nat else [],
                    primary_nationality=nat or None,
                    clubs=[team] if team else [],
                    current_club=team,
                    position=pos,
                )
                count += 1
    return count


def load_imposter_pool_kt(reg: MasterRegistry) -> int:
    path = KOTLIN_DATA_DIR / "ImposterPlayerPool.kt"
    if not path.exists():
        return 0
    text = path.read_text(encoding="utf-8")
    # Match active("Name", "Club", "Pos", "Nat", ...) and legend("Name", "EraClub", "Pos", "Nat", ...)
    pattern = re.compile(
        r'\b(active|legend)\(\s*"([^"]+)"\s*,\s*"([^"]+)"\s*,\s*"([^"]+)"\s*,\s*"([^"]+)"'
    )
    count = 0
    for kind, name, club_raw, pos, nat in pattern.findall(text):
        clubs = [c.strip() for c in re.split(r"[/•,]", club_raw) if c.strip() and c.strip().lower() != "legend"]
        reg.upsert(
            name=name,
            nationalities=[nat],
            primary_nationality=nat,
            clubs=clubs,
            current_club=clubs[0] if kind == "active" and clubs else None,
            position=pos,
        )
        count += 1
    return count


def load_career_path_kt(reg: MasterRegistry) -> int:
    path = KOTLIN_DATA_DIR / "CareerPathQuestions.kt"
    if not path.exists():
        return 0
    text = path.read_text(encoding="utf-8")
    blocks = text.split("CareerPathQuestionEntry(")[1:]
    count = 0
    for block in blocks:
        name_m = re.search(r'correctPlayer\s*=\s*"([^"]+)"', block)
        if not name_m:
            continue
        name = name_m.group(1)
        stops = re.findall(r'CareerStop\(\s*"([^"]+)"\s*,\s*"([^"]+)"\s*,\s*"([^"]+)"', block)
        clubs = [club for club, _, _ in stops]
        current_club = next((club for club, _, years in reversed(stops) if "now" in years.lower()), None)
        reg.upsert(
            name=name,
            clubs=clubs,
            current_club=current_club,
        )
        count += 1
    return count


# ---------------------------------------------------------------------------
# Public Wikidata SPARQL API Enrichment (Free, No API Key Required)
# ---------------------------------------------------------------------------

def sparql_query(query: str, retries: int = 3) -> list[dict[str, Any]]:
    encoded = urllib.parse.urlencode({"query": query, "format": "json"})
    url = f"{WIKIDATA_SPARQL_URL}?{encoded}"
    for attempt in range(1, retries + 1):
        req = urllib.request.Request(url, headers=HTTP_HEADERS)
        try:
            with urllib.request.urlopen(req, timeout=35) as resp:
                data = json.loads(resp.read().decode("utf-8"))
                return data.get("results", {}).get("bindings", [])
        except (urllib.error.URLError, urllib.error.HTTPError, TimeoutError, json.JSONDecodeError) as exc:
            if attempt == retries:
                print(f"    [WARN] Wikidata query failed after {retries} attempts: {exc}")
                return []
            time.sleep(2.0 * attempt)
    return []


def fetch_wikidata_club_players(club_qid: str, limit: int = 260) -> list[dict[str, Any]]:
    """
    Fetches notable footballers who played for `club_qid` (since 2005 or high sitelinks),
    returning their name, nationalities, all senior clubs (with end-time flag to detect current club),
    and playing position.
    """
    query = f"""
    SELECT ?player ?playerLabel
           (GROUP_CONCAT(DISTINCT ?natLabel; SEPARATOR="|") AS ?nations)
           (GROUP_CONCAT(DISTINCT ?clubLabel; SEPARATOR="|") AS ?clubs)
           (GROUP_CONCAT(DISTINCT ?activeClubLabel; SEPARATOR="|") AS ?activeClubs)
           (SAMPLE(?posLabel) AS ?position)
    WHERE {{
      {{
        SELECT DISTINCT ?player WHERE {{
          ?player wdt:P106 wd:Q937857 ;
                  wdt:P54 wd:{club_qid} ;
                  wikibase:sitelinks ?sl .
          FILTER(?sl >= 15)
        }}
        ORDER BY DESC(?sl)
        LIMIT {limit}
      }}
      OPTIONAL {{
        ?player wdt:P27 ?nat .
        ?nat rdfs:label ?natLabel . FILTER(LANG(?natLabel) = "en")
      }}
      OPTIONAL {{
        ?player p:P54 ?clubStmt .
        ?clubStmt ps:P54 ?c .
        ?c wdt:P31/wdt:P279* wd:Q476028 .
        ?c rdfs:label ?clubLabel . FILTER(LANG(?clubLabel) = "en")
        OPTIONAL {{
          FILTER NOT EXISTS {{ ?clubStmt pq:P582 ?endDate . }}
          BIND(?clubLabel AS ?activeClubLabel)
        }}
      }}
      OPTIONAL {{
        ?player wdt:P413 ?pos .
        ?pos rdfs:label ?posLabel . FILTER(LANG(?posLabel) = "en")
      }}
      SERVICE wikibase:label {{ bd:serviceParam wikibase:language "en". }}
    }}
    GROUP BY ?player ?playerLabel
    """
    rows = sparql_query(query)
    parsed: list[dict[str, Any]] = []
    for row in rows:
        name = row.get("playerLabel", {}).get("value", "").strip()
        if not name or re.fullmatch(r"Q\d+", name):
            continue
        nations = [x.strip() for x in row.get("nations", {}).get("value", "").split("|") if x.strip()]
        clubs = [x.strip() for x in row.get("clubs", {}).get("value", "").split("|") if x.strip()]
        active_clubs = [x.strip() for x in row.get("activeClubs", {}).get("value", "").split("|") if x.strip()]
        pos = row.get("position", {}).get("value")
        parsed.append(
            {
                "name": name,
                "nationalities": nations,
                "clubs": clubs,
                "currentClub": active_clubs[0] if active_clubs else None,
                "position": pos,
            }
        )
    return parsed


def load_or_fetch_wikidata(reg: MasterRegistry, skip_api: bool, refresh: bool, max_clubs: int | None) -> int:
    cache: dict[str, Any] = {}
    if WIKIDATA_CACHE_PATH.exists() and not refresh:
        try:
            cache = json.loads(WIKIDATA_CACHE_PATH.read_text(encoding="utf-8"))
        except Exception:
            cache = {}

    clubs_to_process = WIKIDATA_CLUBS[:max_clubs] if max_clubs else WIKIDATA_CLUBS
    if not skip_api:
        for idx, (qid, club_name) in enumerate(clubs_to_process, start=1):
            if qid in cache and not refresh:
                continue
            print(f"  [Wikidata {idx}/{len(clubs_to_process)}] Fetching notable players for {club_name} ({qid})...")
            rows = fetch_wikidata_club_players(qid)
            if rows:
                cache[qid] = rows
                WIKIDATA_CACHE_PATH.write_text(json.dumps(cache, ensure_ascii=False), encoding="utf-8")
                print(f"    -> Cached {len(rows)} players for {club_name}")
            time.sleep(0.8)  # Polite rate limit for public Wikidata endpoint

    total = 0
    for qid, rows in cache.items():
        club_fallback = dict(WIKIDATA_CLUBS).get(qid)
        for row in rows:
            clubs = list(row.get("clubs", []))
            if club_fallback and club_fallback not in clubs:
                clubs.append(club_fallback)
            reg.upsert(
                name=row.get("name", ""),
                nationalities=row.get("nationalities", []),
                clubs=clubs,
                current_club=row.get("currentClub"),
                overwrite_current_club=False,
                position=row.get("position"),
            )
            total += 1
    return total


def main() -> int:
    parser = argparse.ArgumentParser(description="Build unified app/src/main/assets/players_master.json")
    parser.add_argument("--skip-api", action="store_true", help="Skip live Wikidata API calls (use local + cache only)")
    parser.add_argument("--refresh", action="store_true", help="Ignore Wikidata cache and re-fetch from API")
    parser.add_argument("--max-clubs", type=int, default=None, help="Limit number of Wikidata clubs fetched in this run")
    args = parser.parse_args()

    reg = MasterRegistry()
    print("[1/5] Loading players_grid_clean.json ...")
    n_grid = load_players_grid_clean(reg)
    print(f"      Loaded {n_grid} records ({len(reg.players)} unique)")

    print("[2/5] Loading stepcards.json & cache ...")
    n_cards = load_stepcards(reg)
    print(f"      Merged {n_cards} records ({len(reg.players)} unique)")

    print("[3/5] Loading ImposterPlayerPool.kt ...")
    n_imp = load_imposter_pool_kt(reg)
    print(f"      Merged {n_imp} records ({len(reg.players)} unique)")

    print("[4/5] Loading CareerPathQuestions.kt ...")
    n_cp = load_career_path_kt(reg)
    print(f"      Merged {n_cp} records ({len(reg.players)} unique)")

    print("[5/6] Merging Wikidata public API data ...")
    n_wd = load_or_fetch_wikidata(reg, skip_api=args.skip_api, refresh=args.refresh, max_clubs=args.max_clubs)
    print(f"      Merged {n_wd} Wikidata records ({len(reg.players)} total unique footballers)")

    if SPORTING_NAT_CACHE_PATH.exists():
        print("[6/6] Applying authoritative FIFA sporting nationalities ...")
        sn_map = json.loads(SPORTING_NAT_CACHE_PATH.read_text(encoding="utf-8")).get("sportingNationalities", {})
        n_sn = reg.apply_sporting_nationalities(sn_map)
        print(f"      Applied verified sporting nationality to {n_sn} players")

    players = reg.export_list()
    payload = {
        "version": 1,
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "totalPlayers": len(players),
        "players": players,
    }
    OUTPUT_MASTER_PATH.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT_MASTER_PATH.write_text(
        json.dumps(payload, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )
    size_kb = OUTPUT_MASTER_PATH.stat().st_size / 1024.0
    print(f"\n[DONE] Wrote {len(players)} footballers to {OUTPUT_MASTER_PATH} ({size_kb:.1f} KB)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
