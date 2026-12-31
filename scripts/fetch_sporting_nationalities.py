#!/usr/bin/env python3
"""
Ultra-fast FIFA sporting nationality resolver using Wikipedia + Wikidata REST API
(`wbgetentities` — zero slow SPARQL joins, 50 players per HTTP request).

For every multi-nationality player in `players_master.json`:
  1. Resolves Wikipedia page title -> Wikidata QID (50 titles/call).
  2. Fetches Wikidata entity claims (`P1532` country for sport, `P54` senior national team,
     and `P27` citizenship) in batches of 50 QIDs/call.
  3. Resolves referenced country/team QID labels in batches of 50.
  4. Saves authoritative `norm_key(name) -> FIFA sporting nationality` to
     `scripts/.sporting_nationalities_cache.json`.
"""

from __future__ import annotations

import json
import re
import time
import unicodedata
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
MASTER_PATH = ROOT / "app" / "src" / "main" / "assets" / "players_master.json"
CACHE_PATH = ROOT / "scripts" / ".sporting_nationalities_cache.json"

WIKI_API = "https://en.wikipedia.org/w/api.php"
WD_API = "https://www.wikidata.org/w/api.php"
HEADERS = {
    "User-Agent": "QuizBallSportingNatFixer/2.0 (Android Football Trivia App; mailto:stepanmouratoglou@gmail.com)"
}

NATION_ALIASES: dict[str, str] = {
    "republic of ireland": "Ireland",
    "turkey": "Türkiye",
    "ivory coast": "Cote d'Ivoire",
    "côte d'ivoire": "Cote d'Ivoire",
    "united states": "USA",
    "united states of america": "USA",
    "korea republic": "South Korea",
    "south korea": "South Korea",
    "czechia": "Czech Republic",
    "congo dr": "DR Congo",
    "democratic republic of the congo": "DR Congo",
    "republic of the congo": "Congo",
    "kingdom of the netherlands": "Netherlands",
    "kingdom of denmark": "Denmark",
    "united kingdom": "England",
    "bosnia and herzegovina": "Bosnia-Herzegovina",
    "people's republic of china": "China",
    "cape verde": "Cape Verde",
    "cabo verde": "Cape Verde",
}


def strip_accents(text: str) -> str:
    nfd = unicodedata.normalize("NFD", text)
    return "".join(ch for ch in nfd if unicodedata.category(ch) != "Mn")


def norm_key(name: str) -> str:
    cleaned = strip_accents(name).lower()
    cleaned = re.sub(r"[^a-z0-9\s]", " ", cleaned)
    return re.sub(r"\s+", " ", cleaned).strip()


def canonical_nation(raw: str) -> str:
    s = raw.strip()
    if not s:
        return ""
    # Strip "national football team", "men's national soccer team", etc.
    s = re.sub(
        r"\s+(men'?s\s+)?national\s+(association\s+)?(football|soccer)\s+team.*$",
        "",
        s,
        flags=re.IGNORECASE,
    ).strip()
    low = s.lower()
    if low in NATION_ALIASES:
        return NATION_ALIASES[low]
    return s


def http_get_json(url: str, params: dict[str, str], retries: int = 3) -> dict[str, Any]:
    full_url = f"{url}?{urllib.parse.urlencode(params)}"
    for attempt in range(1, retries + 1):
        req = urllib.request.Request(full_url, headers=HEADERS)
        try:
            with urllib.request.urlopen(req, timeout=20) as resp:
                return json.loads(resp.read().decode("utf-8"))
        except Exception as exc:
            if attempt == retries:
                print(f"  [WARN] GET failed: {exc}", flush=True)
                return {}
            time.sleep(1.0 * attempt)
    return {}


def resolve_qids_from_wikipedia(names: list[str]) -> dict[str, str]:
    """Batch-resolves up to 50 player names -> Wikidata QIDs via en.wikipedia.org."""
    out: dict[str, str] = {}
    for i in range(0, len(names), 50):
        batch = names[i : i + 50]
        data = http_get_json(
            WIKI_API,
            {
                "action": "query",
                "format": "json",
                "redirects": "1",
                "prop": "pageprops",
                "ppprop": "wikibase_item",
                "titles": "|".join(batch),
            },
        )
        query = data.get("query") or {}
        # Map normalized & redirected titles back to original requested names
        norm_map = {x["to"]: x["from"] for x in query.get("normalized", [])}
        redir_map = {x["to"]: x["from"] for x in query.get("redirects", [])}

        for page in (query.get("pages") or {}).values():
            qid = (page.get("pageprops") or {}).get("wikibase_item")
            title = page.get("title", "")
            if not qid or not title:
                continue
            orig = title
            if orig in redir_map:
                orig = redir_map[orig]
            if orig in norm_map:
                orig = norm_map[orig]
            out[norm_key(orig)] = qid
            out[norm_key(title)] = qid
        time.sleep(0.15)
    return out


def fetch_entities_claims(qids: list[str]) -> dict[str, dict[str, Any]]:
    entities: dict[str, dict[str, Any]] = {}
    unique_qids = list(dict.fromkeys(qids))
    for i in range(0, len(unique_qids), 50):
        batch = unique_qids[i : i + 50]
        data = http_get_json(
            WD_API,
            {
                "action": "wbgetentities",
                "format": "json",
                "ids": "|".join(batch),
                "props": "claims",
            },
        )
        entities.update(data.get("entities") or {})
        time.sleep(0.15)
    return entities


def fetch_entity_labels(qids: list[str]) -> dict[str, str]:
    labels: dict[str, str] = {}
    unique_qids = list(dict.fromkeys(qids))
    for i in range(0, len(unique_qids), 50):
        batch = unique_qids[i : i + 50]
        data = http_get_json(
            WD_API,
            {
                "action": "wbgetentities",
                "format": "json",
                "ids": "|".join(batch),
                "props": "labels",
                "languages": "en",
            },
        )
        for qid, ent in (data.get("entities") or {}).items():
            lbl = ((ent.get("labels") or {}).get("en") or {}).get("value")
            if lbl:
                labels[qid] = lbl
        time.sleep(0.15)
    return labels


def extract_qid_values(claims: dict[str, Any], prop: str) -> list[str]:
    out: list[str] = []
    for stmt in claims.get(prop, []):
        if stmt.get("rank") == "deprecated":
            continue
        val = ((stmt.get("mainsnak") or {}).get("datavalue") or {}).get("value")
        if isinstance(val, dict) and val.get("id"):
            out.append(val["id"])
    return out


def is_senior_national_team_label(label: str) -> bool:
    low = label.lower()
    if "national" not in low or ("football team" not in low and "soccer team" not in low):
        return False
    bad = ("under-", "u-", "u17", "u18", "u19", "u20", "u21", "u23", "youth", "olympic", "women", " b ", "amateur", "schoolboys")
    return not any(b in low for b in bad)


def main() -> None:
    master = json.loads(MASTER_PATH.read_text(encoding="utf-8")).get("players", [])
    existing: dict[str, str] = {}
    if CACHE_PATH.exists():
        try:
            existing = json.loads(CACHE_PATH.read_text(encoding="utf-8")).get("sportingNationalities", {})
        except Exception:
            existing = {}

    # Target ALL multi-nationality players in players_master.json (active first, then all others)
    active_multi = [p["name"] for p in master if p.get("currentClub") and len(p.get("nationalities", [])) > 1]
    other_multi = [p["name"] for p in master if not p.get("currentClub") and len(p.get("nationalities", [])) > 1]
    targets = [n for n in (active_multi + other_multi) if norm_key(n) not in existing]

    print(f"Resolving {len(targets)} multi-nationality players ({len(active_multi)} active)...", flush=True)
    if not targets:
        print("All already cached!", flush=True)
        return

    name_to_qid = resolve_qids_from_wikipedia(targets)
    print(f"  -> Matched {len(name_to_qid)} Wikipedia/Wikidata QIDs", flush=True)

    player_qids = list(dict.fromkeys(name_to_qid.values()))
    entities = fetch_entities_claims(player_qids)
    print(f"  -> Downloaded claims for {len(entities)} Wikidata entities", flush=True)

    # Collect all referenced P1532 (country for sport) & P54 (teams) QIDs to fetch their English labels
    ref_qids: set[str] = set()
    player_refs: dict[str, tuple[list[str], list[str]]] = {}
    for qid, ent in entities.items():
        claims = ent.get("claims") or {}
        # Verify entity is actually a footballer / human (has P1532 or P54)
        p1532 = extract_qid_values(claims, "P1532")
        p54 = extract_qid_values(claims, "P54")
        if p1532 or p54:
            player_refs[qid] = (p1532, p54)
            ref_qids.update(p1532)
            ref_qids.update(p54)

    print(f"  -> Fetching labels for {len(ref_qids)} referenced country/team entities...", flush=True)
    labels = fetch_entity_labels(list(ref_qids))

    qid_to_sport_nat: dict[str, str] = {}
    for qid, (p1532, p54) in player_refs.items():
        chosen = ""
        # 1. Best signal: senior national football team in P54!
        senior_nts = [labels[t] for t in p54 if t in labels and is_senior_national_team_label(labels[t])]
        if senior_nts:
            # Prefer last senior team in case of FIFA allegiance switch
            chosen = canonical_nation(senior_nts[-1])
        # 2. Second best signal: P1532 (country for sport)
        if not chosen and p1532:
            for c_qid in reversed(p1532):
                lbl = labels.get(c_qid, "")
                cand = canonical_nation(lbl)
                if cand and cand.lower() not in ("united kingdom", "kingdom of italy", "soviet union", "yugoslavia"):
                    chosen = cand
                    break
        if chosen and chosen.lower() not in ("united kingdom", "kingdom of italy", "soviet union", "yugoslavia"):
            qid_to_sport_nat[qid] = chosen

    resolved = 0
    for name in targets:
        k = norm_key(name)
        qid = name_to_qid.get(k)
        if qid and qid in qid_to_sport_nat:
            existing[k] = qid_to_sport_nat[qid]
            resolved += 1

    CACHE_PATH.write_text(
        json.dumps({"sportingNationalities": existing}, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    print(f"DONE! Newly resolved: {resolved} | Total cached sporting nationalities: {len(existing)}", flush=True)


if __name__ == "__main__":
    main()
