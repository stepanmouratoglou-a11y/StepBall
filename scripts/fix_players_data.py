#!/usr/bin/env python3
"""
QuizBall / StepBall Player Data Auditor & Fixer.

Fixes two major data issues across `app/src/main/assets/` (`stepcards.json`,
`players_master.json`, `players_grid_clean.json`) and `scripts/.sporting_nationalities_cache.json`:

  1. Wrong / inconsistent nationalities:
     - Canonicalizes nation names ("Republic of Ireland" -> "Ireland", "Czechia" -> "Czech Republic",
       "Korea Republic" -> "South Korea", "Congo DR" -> "DR Congo", etc.).
     - Applies curated FIFA sporting-nationality overrides for known international switches and
       Wikidata false positives (e.g. Elliot Anderson -> England, Justin Kluivert -> Netherlands,
       Dean Huijsen -> Spain, Amir Rrahmani -> Kosovo, Aaron Wan-Bissaka -> DR Congo, etc.).
     - Syncs authoritative sporting nationalities from `players_master.json` +
       `.sporting_nationalities_cache.json` into `stepcards.json` using strict club + name matching
       (so abbreviated names like "A. Gray" at Tottenham never collide with "Andre Gray").

  2. Duplicate players & dirty strings:
     - Unescapes HTML entities (e.g. "D. O&apos;Shea" -> "D. O'Shea") and collapses double spaces.
     - Safely deduplicates `players_master.json` and `players_grid_clean.json`:
         * Exact normalized-name duplicates
         * Initial-abbreviated duplicates ("B. Saka" <-> "Bukayo Saka", "P. Foden" <-> "Phil Foden")
         * Active same-club mononym duplicates ("Fermín" <-> "Fermín López", "Bremer" <-> "Gleison Bremer")
         * Prefix-subset patronymic duplicates ("Pau Cubarsí" <-> "Pau Cubarsí Paredes") while
           protecting hyphenated distinct players ("Kyle Walker" != "Kyle Walker-Peters")
     - Merges clubs, nationalities, trophies, and keeps the richest canonical full name.

Usage:
    python scripts/fix_players_data.py --dry-run   # Audit and preview all changes without writing
    python scripts/fix_players_data.py             # Apply all fixes in-place
"""

from __future__ import annotations

import argparse
import html
import json
import re
import unicodedata
from collections import defaultdict
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parent.parent
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets"
STEPCARDS_PATH = ASSETS_DIR / "stepcards.json"
MASTER_PATH = ASSETS_DIR / "players_master.json"
GRID_PATH = ASSETS_DIR / "players_grid_clean.json"
SPORTING_CACHE_PATH = ROOT / "scripts" / ".sporting_nationalities_cache.json"

NATION_ALIASES: dict[str, str] = {
    "republic of ireland": "Ireland",
    "ireland": "Ireland",
    "turkey": "Türkiye",
    "turkiye": "Türkiye",
    "ivory coast": "Cote d'Ivoire",
    "cote d ivoire": "Cote d'Ivoire",
    "cote d'ivoire": "Cote d'Ivoire",
    "côte d'ivoire": "Cote d'Ivoire",
    "united states": "USA",
    "united states of america": "USA",
    "korea republic": "South Korea",
    "south korea": "South Korea",
    "czechia": "Czech Republic",
    "czech republic": "Czech Republic",
    "congo dr": "DR Congo",
    "dr congo": "DR Congo",
    "democratic republic of the congo": "DR Congo",
    "republic of the congo": "Congo",
    "bosnia and herzegovina": "Bosnia-Herzegovina",
    "bosnia herzegovina": "Bosnia-Herzegovina",
    "cape verde": "Cape Verde",
    "cabo verde": "Cape Verde",
    "macedonia": "North Macedonia",
    "fyr macedonia": "North Macedonia",
    "china pr": "China",
    "canadian": "Canada",
    "the gambia": "Gambia",
    "turkey a2": "Türkiye",
    "east germany": "Germany",
    "west germany": "Germany",
    "serbia and montenegro": "Serbia",
    "yugoslavia": "Serbia",
    "czechoslovakia": "Czech Republic",
    "soviet union": "Russia",
    "cis": "Russia",
    "corsica": "France",
    "catalonia": "Spain",
    "basque country": "Spain",
}

INVALID_CACHE_SUBSTRINGS = (
    "beach",
    "futsal",
    "national ",
    "under-",
    "u17",
    "u18",
    "u19",
    "u20",
    "u21",
    "u23",
    " a2",
    " b team",
)

CLUB_ALIASES: dict[str, str] = {
    "manchester city": "man city",
    "man city": "man city",
    "manchester united": "man united",
    "man utd": "man united",
    "man united": "man united",
    "paris saint germain": "paris sg",
    "paris saint-germain": "paris sg",
    "psg": "paris sg",
    "fc barcelona": "barcelona",
    "inter milan": "inter",
    "internazionale": "inter",
    "ac milan": "milan",
    "atletico de madrid": "atletico madrid",
    "atletico madrid": "atletico madrid",
    "bayern munich": "bayern",
    "bayern munchen": "bayern",
    "fc bayern munchen": "bayern",
    "borussia dortmund": "bor dortmund",
    "bor dortmund": "bor dortmund",
    "bayer leverkusen": "leverkusen",
    "bayer 04 leverkusen": "leverkusen",
    "tottenham hotspur": "tottenham",
    "nottingham forest": "forest",
    "wolverhampton wanderers": "wolves",
    "newcastle united": "newcastle",
    "west ham united": "west ham",
    "brighton and hove albion": "brighton",
    "brighton hove albion": "brighton",
    "real betis balompie": "real betis",
    "athletic bilbao": "athletic club",
    "as roma": "roma",
    "ss lazio": "lazio",
    "ssc napoli": "napoli",
    "olympique lyonnais": "lyon",
    "olympique de marseille": "marseille",
    "as monaco": "monaco",
    "real sociedad de futbol": "real sociedad",
    "villarreal cf": "villarreal",
    "atalanta bc": "atalanta",
    "sc freiburg": "freiburg",
    "fsv mainz 05": "mainz",
    "1899 hoffenheim": "hoffenheim",
    "tsg hoffenheim": "hoffenheim",
    "vfb stuttgart": "stuttgart",
    "rb leipzig": "rb leipzig",
    "eintracht frankfurt": "frankfurt",
    "sv werder bremen": "werder bremen",
}

# Verified FIFA sporting-nationality overrides (norm_key(full_name) -> canonical FIFA nation).
# Fixes both outdated youth nationalities in API-Football/stepcards and Wikidata P27/P54 false positives.
SPORTING_NATIONALITY_OVERRIDES: dict[str, str] = {
    "elliot anderson": "England",
    "dean huijsen": "Spain",
    "aaron wan bissaka": "DR Congo",
    "assane diao": "Senegal",
    "petar sucic": "Croatia",
    "jean ricner bellegarde": "Haiti",
    "reda belahyane": "Morocco",
    "fisayo dele bashiru": "Nigeria",
    "axel tuanzebe": "DR Congo",
    "emil audero": "Indonesia",
    "eren dinkci": "Türkiye",
    "justin kluivert": "Netherlands",
    "amir rrahmani": "Kosovo",
    "ange yoan bonny": "France",
    "alvaro djalo": "Spain",
    "christantus uche": "Nigeria",
    "beto": "Guinea-Bissau",
    "mergim berisha": "Germany",
    "archie gray": "England",
    "andre gray": "Jamaica",
    "yoane wissa": "DR Congo",
    "michael olise": "France",
    "brahim diaz": "Morocco",
    "inaki williams": "Ghana",
    "nico williams": "Spain",
    "aymeric laporte": "Spain",
    "robin le normand": "Spain",
    "mateo retegui": "Italy",
    "alejandro garnacho": "Argentina",
    "matty cash": "Poland",
    "declan rice": "England",
    "jack grealish": "England",
    "jamal musiala": "Germany",
    "kenan yildiz": "Türkiye",
    "ferdi kadioglu": "Türkiye",
    "antoine semenyo": "Ghana",
    "tariq lamptey": "Ghana",
    "ademola lookman": "Nigeria",
    "alex iwobi": "Nigeria",
    "calvin bassey": "Nigeria",
    "ola aina": "Nigeria",
    "ben brereton diaz": "Chile",
    "ethan mbappe": "France",
    "kylian mbappe": "France",
    "eduardo camavinga": "France",
    "ousmane dembele": "France",
    "marc guehi": "England",
    "levi colwill": "England",
    "bukayo saka": "England",
    "kobbie mainoo": "England",
    "morgan rogers": "England",
    "noni madueke": "England",
    "myles lewis skelly": "England",
    "nico o reilly": "England",
    "mile svilar": "Serbia",
    "zion suzuki": "Japan",
}


def clean_str(text: str) -> str:
    s = html.unescape(text or "").strip()
    return re.sub(r"\s+", " ", s)


def strip_accents(text: str) -> str:
    nfd = unicodedata.normalize("NFD", text)
    return "".join(ch for ch in nfd if unicodedata.category(ch) != "Mn")


def norm_key(text: str) -> str:
    cleaned = strip_accents(clean_str(text)).lower()
    cleaned = re.sub(r"[^a-z0-9\s]", " ", cleaned)
    return re.sub(r"\s+", " ", cleaned).strip()


def canonical_nation(raw: str) -> str:
    s = clean_str(raw)
    if not s:
        return ""
    low = s.lower()
    if any(bad in low for bad in INVALID_CACHE_SUBSTRINGS):
        return ""
    if low in NATION_ALIASES:
        return NATION_ALIASES[low]
    nk = norm_key(s)
    if nk in NATION_ALIASES:
        return NATION_ALIASES[nk]
    return s


def canonical_club(raw: str) -> str:
    nk = norm_key(raw)
    return CLUB_ALIASES.get(nk, nk)


def clubs_set(entry: dict[str, Any]) -> set[str]:
    clubs = set()
    for c in entry.get("clubs") or []:
        cc = canonical_club(c)
        if cc:
            clubs.add(cc)
    cur = canonical_club(entry.get("currentClub") or "")
    if cur:
        clubs.add(cur)
    return clubs


def nats_set(entry: dict[str, Any]) -> set[str]:
    nats = set()
    for n in entry.get("nationalities") or []:
        cn = norm_key(canonical_nation(n))
        if cn:
            nats.add(cn)
    pn = norm_key(canonical_nation(entry.get("primaryNationality") or ""))
    if pn:
        nats.add(pn)
    return nats


def name_quality_score(name: str) -> tuple[int, int, int, int]:
    """Higher score = better canonical display name."""
    parts = norm_key(name).split()
    is_not_abbrev = 1 if (parts and len(parts[0]) > 1) else 0
    is_multi_word = 1 if len(parts) >= 2 else 0
    # Prefer concise 2-word full name over overly long 3+ word maternal patronymic (e.g. Pau Cubarsí vs Pau Cubarsí Paredes)
    word_pref = 2 if len(parts) == 2 else (1 if len(parts) == 3 else 0)
    has_accents = 1 if strip_accents(name) != name else 0
    return (is_not_abbrev, is_multi_word, word_pref, has_accents, len(name))


def merge_master_entries(keep: dict[str, Any], drop: dict[str, Any]) -> dict[str, Any]:
    """Merge `drop` into `keep`, preserving the richest metadata."""
    merged = dict(keep)

    # Pick better canonical name
    if name_quality_score(drop["name"]) > name_quality_score(keep["name"]):
        merged["name"] = drop["name"]

    # Merge nationalities preserving canonical uniqueness
    seen_nats: dict[str, str] = {}
    for src in (keep, drop):
        for n in src.get("nationalities") or []:
            cn = canonical_nation(n)
            if cn:
                seen_nats.setdefault(norm_key(cn), cn)
    merged["nationalities"] = sorted(seen_nats.values())

    # Pick primaryNationality
    primary = canonical_nation(keep.get("primaryNationality") or drop.get("primaryNationality") or "")
    if not primary and merged["nationalities"]:
        primary = merged["nationalities"][0]
    if primary:
        merged["primaryNationality"] = primary
        if norm_key(primary) not in seen_nats:
            merged["nationalities"] = sorted(set(merged["nationalities"] + [primary]))

    # Merge clubs
    seen_clubs: dict[str, str] = {}
    for src in (keep, drop):
        for c in src.get("clubs") or []:
            cc = canonical_club(c)
            if cc:
                seen_clubs.setdefault(cc, clean_str(c))
    merged["clubs"] = sorted(seen_clubs.values())

    # Keep non-empty currentClub (prefer keep's, fallback to drop's)
    cur = clean_str(keep.get("currentClub") or "") or clean_str(drop.get("currentClub") or "")
    if cur:
        merged["currentClub"] = cur
        if canonical_club(cur) not in seen_clubs:
            merged["clubs"] = sorted(set(merged["clubs"] + [cur]))

    # Keep non-default position if one has better info
    pos_k = (keep.get("position") or "").strip().upper()
    pos_d = (drop.get("position") or "").strip().upper()
    merged["position"] = pos_k if pos_k in {"GK", "DEF", "MID", "FWD"} else (pos_d or "MID")

    # Merge trophies
    trophies = sorted({clean_str(t) for t in (keep.get("trophies") or []) + (drop.get("trophies") or []) if clean_str(t)})
    if trophies:
        merged["trophies"] = trophies

    return merged


def deduplicate_master(players: list[dict[str, Any]]) -> tuple[list[dict[str, Any]], list[tuple[str, str, str]]]:
    """Deduplicate players_master.json safely and return (cleaned_list, merge_log)."""
    # First clean strings & canonicalize nations
    cleaned: list[dict[str, Any]] = []
    for p in players:
        entry = dict(p)
        entry["name"] = clean_str(entry.get("name", ""))
        if entry.get("currentClub"):
            entry["currentClub"] = clean_str(entry["currentClub"])
        if entry.get("clubs"):
            entry["clubs"] = [clean_str(c) for c in entry["clubs"] if clean_str(c)]
        if entry.get("nationalities"):
            entry["nationalities"] = sorted({canonical_nation(n) for n in entry["nationalities"] if canonical_nation(n)})
        if entry.get("primaryNationality"):
            entry["primaryNationality"] = canonical_nation(entry["primaryNationality"])
        cleaned.append(entry)

    merges: list[tuple[str, str, str]] = []
    removed: set[int] = set()

    # Pass 1: Exact normalized name duplicates
    by_exact: dict[str, int] = {}
    for idx, p in enumerate(cleaned):
        nk = norm_key(p["name"])
        if not nk:
            removed.add(idx)
            continue
        if nk in by_exact:
            keep_idx = by_exact[nk]
            merges.append(("exact", cleaned[idx]["name"], cleaned[keep_idx]["name"]))
            cleaned[keep_idx] = merge_master_entries(cleaned[keep_idx], cleaned[idx])
            removed.add(idx)
        else:
            by_exact[nk] = idx

    # Pass 2: Initial-abbreviated ("B. Saka") <-> Full name ("Bukayo Saka")
    # Match when first token is 1 char, last name matches (and any middle tokens match),
    # and they share at least 1 canonical club.
    full_by_init_last: dict[tuple[str, str], list[int]] = defaultdict(list)
    for idx, p in enumerate(cleaned):
        if idx in removed:
            continue
        parts = norm_key(p["name"]).split()
        if len(parts) >= 2 and len(parts[0]) > 1:
            full_by_init_last[(parts[0][0], parts[-1])].append(idx)

    for idx, p in enumerate(cleaned):
        if idx in removed:
            continue
        parts = norm_key(p["name"]).split()
        if not (len(parts) >= 2 and len(parts[0]) == 1):
            continue
        a_clubs = clubs_set(p)
        a_nats = nats_set(p)
        cands = []
        for b_idx in full_by_init_last.get((parts[0][0], parts[-1]), []):
            if b_idx in removed or b_idx == idx:
                continue
            b = cleaned[b_idx]
            b_parts = norm_key(b["name"]).split()
            # Ensure all surname tokens after the initial appear in full name
            if not all(tok in b_parts[1:] for tok in parts[1:]):
                continue
            if a_clubs & clubs_set(b):
                if not a_nats or not nats_set(b) or (a_nats & nats_set(b)):
                    cands.append(b_idx)
        if len(cands) == 1:
            keep_idx = cands[0]
            merges.append(("initial", cleaned[idx]["name"], cleaned[keep_idx]["name"]))
            cleaned[keep_idx] = merge_master_entries(cleaned[keep_idx], cleaned[idx])
            removed.add(idx)

    # Pass 3: Mononym ("Fermín", "Bremer") <-> Full name ("Fermín López", "Gleison Bremer")
    # Strict safety: require BOTH active at the SAME canonical currentClub + compatible nationality + unique match!
    active_multi_by_club_tok: dict[tuple[str, str], list[int]] = defaultdict(list)
    for idx, p in enumerate(cleaned):
        if idx in removed:
            continue
        cur = canonical_club(p.get("currentClub") or "")
        parts = norm_key(p["name"]).split()
        if cur and len(parts) >= 2:
            active_multi_by_club_tok[(cur, parts[0])].append(idx)
            active_multi_by_club_tok[(cur, parts[-1])].append(idx)

    for idx, p in enumerate(cleaned):
        if idx in removed:
            continue
        cur = canonical_club(p.get("currentClub") or "")
        parts = norm_key(p["name"]).split()
        if not (cur and len(parts) == 1 and len(parts[0]) >= 4):
            continue
        a_nats = nats_set(p)
        cands = []
        for b_idx in active_multi_by_club_tok.get((cur, parts[0]), []):
            if b_idx in removed or b_idx == idx:
                continue
            b_nats = nats_set(cleaned[b_idx])
            if not a_nats or not b_nats or (a_nats & b_nats):
                cands.append(b_idx)
        if len(cands) == 1:
            keep_idx = cands[0]
            merges.append(("mononym", cleaned[idx]["name"], cleaned[keep_idx]["name"]))
            cleaned[keep_idx] = merge_master_entries(cleaned[keep_idx], cleaned[idx])
            removed.add(idx)

    # Pass 4: Contiguous prefix patronymic ("Pau Cubarsí" <-> "Pau Cubarsí Paredes")
    # Strict safety: shorter has >= 2 words, longer starts with all shorter tokens,
    # NOT hyphenated right after shorter (protects "Kyle Walker" != "Kyle Walker-Peters"),
    # UNIQUE candidate per shorter name (protects common names like "Carlos Alberto" / "Júlio César"),
    # and same canonical currentClub (or >= 2 shared clubs) + compatible nationality.
    by_first_two: dict[tuple[str, str], list[int]] = defaultdict(list)
    for idx, p in enumerate(cleaned):
        if idx in removed:
            continue
        parts = norm_key(p["name"]).split()
        if len(parts) >= 2:
            by_first_two[(parts[0], parts[1])].append(idx)

    for (t0, t1), idxs in by_first_two.items():
        if len(idxs) < 2:
            continue
        # Group by shorter candidate and only merge when a shorter entry has a UNIQUE longer match
        for s_idx in idxs:
            if s_idx in removed:
                continue
            sp = norm_key(cleaned[s_idx]["name"]).split()
            s_raw = strip_accents(cleaned[s_idx]["name"]).lower()
            s_cur = canonical_club(cleaned[s_idx].get("currentClub") or "")
            s_nats = nats_set(cleaned[s_idx])
            s_clubs = clubs_set(cleaned[s_idx])
            cands = []
            for l_idx in idxs:
                if l_idx == s_idx or l_idx in removed:
                    continue
                lp = norm_key(cleaned[l_idx]["name"]).split()
                if len(lp) <= len(sp) or lp[: len(sp)] != sp:
                    continue
                l_raw = strip_accents(cleaned[l_idx]["name"]).lower()
                if l_raw.startswith(s_raw + "-"):
                    continue
                l_cur = canonical_club(cleaned[l_idx].get("currentClub") or "")
                same_active_club = bool(s_cur and l_cur and s_cur == l_cur)
                shared_clubs = s_clubs & clubs_set(cleaned[l_idx])
                if not (same_active_club or len(shared_clubs) >= 2):
                    continue
                l_nats = nats_set(cleaned[l_idx])
                if s_nats and l_nats and not (s_nats & l_nats):
                    continue
                cands.append(l_idx)
            if len(cands) == 1:
                l_idx = cands[0]
                merges.append(("patronymic", cleaned[l_idx]["name"], cleaned[s_idx]["name"]))
                cleaned[s_idx] = merge_master_entries(cleaned[s_idx], cleaned[l_idx])
                removed.add(l_idx)

    result = [p for i, p in enumerate(cleaned) if i not in removed]
    result.sort(key=lambda x: norm_key(x["name"]))
    return result, merges


def apply_master_nationalities(
    players: list[dict[str, Any]],
    sporting_cache: dict[str, str],
) -> tuple[int, list[tuple[str, str, str]]]:
    """Apply canonicalization + curated overrides + sporting cache to players_master.json."""
    fixed_count = 0
    changes: list[tuple[str, str, str]] = []
    for p in players:
        nk = norm_key(p["name"])
        old_primary = p.get("primaryNationality") or ""
        override = SPORTING_NATIONALITY_OVERRIDES.get(nk)
        cached = canonical_nation(sporting_cache.get(nk, ""))
        target = override or cached or canonical_nation(old_primary)
        if not target and p.get("nationalities"):
            target = canonical_nation(p["nationalities"][0])

        if target and target != old_primary:
            changes.append((p["name"], old_primary, target))
            p["primaryNationality"] = target
            fixed_count += 1
            nats = [canonical_nation(n) for n in (p.get("nationalities") or []) if canonical_nation(n)]
            if norm_key(target) not in {norm_key(n) for n in nats}:
                nats.append(target)
            p["nationalities"] = sorted(set(nats))
    return fixed_count, changes


def fix_stepcards(
    cards: list[dict[str, Any]],
    master_players: list[dict[str, Any]],
    sporting_cache: dict[str, str],
) -> tuple[list[tuple[int, str, str, str]], list[tuple[int, str, str]]]:
    """Unescape HTML entities, canonicalize nationalities, and sync sporting nationalities into stepcards.json."""
    # Build strict club-scoped lookup from master_players
    by_exact_club: dict[tuple[str, str], dict[str, Any]] = {}
    by_abbrev_club: dict[tuple[str, str], list[dict[str, Any]]] = defaultdict(list)
    by_mono_club: dict[tuple[str, str], list[dict[str, Any]]] = defaultdict(list)
    by_exact_unique: dict[str, list[dict[str, Any]]] = defaultdict(list)

    for p in master_players:
        nk = norm_key(p["name"])
        parts = nk.split()
        by_exact_unique[nk].append(p)
        for cc in clubs_set(p):
            by_exact_club[(nk, cc)] = p
            if len(parts) >= 2:
                abbrev = f"{parts[0][0]} {parts[-1]}"
                by_abbrev_club[(abbrev, cc)].append(p)
                by_mono_club[(parts[0], cc)].append(p)
                by_mono_club[(parts[-1], cc)].append(p)

    nat_changes: list[tuple[int, str, str, str]] = []
    name_changes: list[tuple[int, str, str]] = []

    for c in cards:
        old_name = c.get("name", "")
        new_name = clean_str(old_name)
        if new_name != old_name:
            name_changes.append((c["id"], old_name, new_name))
            c["name"] = new_name
        if c.get("shortName"):
            c["shortName"] = clean_str(c["shortName"])
        if c.get("club"):
            c["club"] = clean_str(c["club"])

        nk = norm_key(c["name"])
        cc = canonical_club(c.get("club", ""))
        parts = nk.split()
        old_nat = c.get("nationality", "")
        canon_old_nat = canonical_nation(old_nat)

        # Resolve matching master player (strictly club-scoped first!)
        matched_master: dict[str, Any] | None = None
        if (nk, cc) in by_exact_club:
            matched_master = by_exact_club[(nk, cc)]
        elif len(parts) >= 2 and len(parts[0]) == 1:
            abbrev = f"{parts[0][0]} {parts[-1]}"
            cands = by_abbrev_club.get((abbrev, cc), [])
            if len(cands) == 1:
                matched_master = cands[0]
        elif len(parts) == 1:
            cands = by_mono_club.get((parts[0], cc), [])
            if len(cands) == 1:
                matched_master = cands[0]
        elif len(by_exact_unique.get(nk, [])) == 1:
            matched_master = by_exact_unique[nk][0]

        target_nat = canon_old_nat
        if matched_master is not None:
            m_key = norm_key(matched_master["name"])
            m_primary = (
                SPORTING_NATIONALITY_OVERRIDES.get(m_key)
                or canonical_nation(matched_master.get("primaryNationality") or "")
                or canonical_nation(sporting_cache.get(m_key, ""))
            )
            if m_primary:
                target_nat = m_primary
        elif nk in SPORTING_NATIONALITY_OVERRIDES:
            target_nat = SPORTING_NATIONALITY_OVERRIDES[nk]

        if target_nat and target_nat != old_nat:
            nat_changes.append((c["id"], c["name"], old_nat, target_nat))
            c["nationality"] = target_nat

    return nat_changes, name_changes


def fix_grid_players(
    players: list[dict[str, Any]],
    master_players: list[dict[str, Any]] | None = None,
) -> tuple[list[dict[str, Any]], int]:
    """Clean HTML entities, canonicalize nationalities, preserve/sync trophies, and dedupe exact normalized names."""
    master_trophies_by_key: dict[str, list[str]] = {}
    for mp in master_players or []:
        t = mp.get("trophies") or []
        if t:
            master_trophies_by_key[norm_key(mp.get("name", ""))] = [clean_str(x) for x in t if clean_str(x)]

    by_key: dict[str, dict[str, Any]] = {}
    removed = 0
    for p in players:
        name = clean_str(p.get("name", ""))
        nk = norm_key(name)
        if not nk:
            removed += 1
            continue
        nats = sorted({canonical_nation(n) for n in (p.get("nationalities") or []) if canonical_nation(n)})
        clubs = sorted({clean_str(c) for c in (p.get("clubs") or []) if clean_str(c)})
        trophies = sorted(
            {clean_str(t) for t in (p.get("trophies") or []) if clean_str(t)}
            | set(master_trophies_by_key.get(nk, []))
        )
        if nk in by_key:
            existing = by_key[nk]
            existing["nationalities"] = sorted(set(existing["nationalities"]) | set(nats))
            existing["clubs"] = sorted(set(existing["clubs"]) | set(clubs))
            merged_trophies = sorted(set(existing.get("trophies") or []) | set(trophies))
            if merged_trophies:
                existing["trophies"] = merged_trophies
            removed += 1
        else:
            entry: dict[str, Any] = {"name": name, "nationalities": nats, "clubs": clubs}
            if trophies:
                entry["trophies"] = trophies
            by_key[nk] = entry
    result = sorted(by_key.values(), key=lambda x: norm_key(x["name"]))
    return result, removed


def main() -> None:
    parser = argparse.ArgumentParser(description="Fix player nationalities and duplicates across QuizBall assets.")
    parser.add_argument("--dry-run", action="store_true", help="Preview changes without modifying files.")
    args = parser.parse_args()

    # Load sporting nationalities cache
    cache_raw: dict[str, Any] = {}
    sporting_cache: dict[str, str] = {}
    if SPORTING_CACHE_PATH.exists():
        cache_raw = json.loads(SPORTING_CACHE_PATH.read_text(encoding="utf-8"))
        sporting_cache = dict(cache_raw.get("sportingNationalities", {}))

    # Sanitize existing sporting cache entries & apply curated overrides
    cache_updates = 0
    for k in list(sporting_cache.keys()):
        sanitized = canonical_nation(sporting_cache[k])
        if not sanitized:
            del sporting_cache[k]
            cache_updates += 1
        elif sanitized != sporting_cache[k]:
            sporting_cache[k] = sanitized
            cache_updates += 1
    for k, v in SPORTING_NATIONALITY_OVERRIDES.items():
        if sporting_cache.get(k) != v:
            sporting_cache[k] = v
            cache_updates += 1

    # 1. Fix nationalities first, then deduplicate players_master.json (so fixed nationalities match in 1 pass)
    master_raw = json.loads(MASTER_PATH.read_text(encoding="utf-8"))
    master_players_orig = master_raw["players"]
    master_players_copy = [dict(p) for p in master_players_orig]
    master_nat_count, master_nat_changes = apply_master_nationalities(master_players_copy, sporting_cache)
    master_players, master_merges = deduplicate_master(master_players_copy)

    # 2. Fix stepcards.json
    stepcards_raw = json.loads(STEPCARDS_PATH.read_text(encoding="utf-8"))
    sc_nat_changes, sc_name_changes = fix_stepcards(stepcards_raw["cards"], master_players, sporting_cache)

    # 3. Fix players_grid_clean.json
    grid_raw = json.loads(GRID_PATH.read_text(encoding="utf-8"))
    grid_is_list = isinstance(grid_raw, list)
    grid_orig = grid_raw if grid_is_list else grid_raw["players"]
    grid_fixed, grid_removed = fix_grid_players(grid_orig, master_players)

    # Print clear summary report
    print(f"=== QuizBall Player Data Fixer ({'DRY RUN' if args.dry_run else 'APPLY'}) ===")
    print(f"1. players_master.json: {len(master_players_orig)} -> {len(master_players)} players ({len(master_merges)} duplicates merged)")
    for kind, dropped, kept in master_merges:
        print(f"   [{kind:10s}] merged '{dropped}' -> '{kept}'")
    print(f"   Nationality updates in players_master.json: {master_nat_count}")
    for name, old_n, new_n in master_nat_changes:
        print(f"   [nat] {name}: {old_n!r} -> {new_n!r}")

    print(f"\n2. stepcards.json: {len(sc_name_changes)} HTML/name cleanups, {len(sc_nat_changes)} nationality fixes")
    for cid, old_n, new_n in sc_name_changes:
        print(f"   [name] #{cid}: {old_n!r} -> {new_n!r}")
    for cid, cname, old_nat, new_nat in sc_nat_changes:
        print(f"   [nat]  #{cid} {cname}: {old_nat!r} -> {new_nat!r}")

    print(f"\n3. players_grid_clean.json: {len(grid_orig)} -> {len(grid_fixed)} players ({grid_removed} duplicates merged)")
    print(f"4. .sporting_nationalities_cache.json: {cache_updates} override(s) synced")

    if args.dry_run:
        print("\nDry run complete — no files were written.")
        return

    master_raw["players"] = master_players
    if "totalPlayers" in master_raw:
        master_raw["totalPlayers"] = len(master_players)
    MASTER_PATH.write_text(json.dumps(master_raw, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")

    STEPCARDS_PATH.write_text(json.dumps(stepcards_raw, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")

    if grid_is_list:
        GRID_PATH.write_text(json.dumps(grid_fixed, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    else:
        grid_raw["players"] = grid_fixed
        if "totalPlayers" in grid_raw:
            grid_raw["totalPlayers"] = len(grid_fixed)
        GRID_PATH.write_text(json.dumps(grid_raw, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")

    if SPORTING_CACHE_PATH.exists():
        cache_raw["sportingNationalities"] = dict(sorted(sporting_cache.items()))
        SPORTING_CACHE_PATH.write_text(json.dumps(cache_raw, ensure_ascii=False, indent=2), encoding="utf-8")

    print("\nAll asset files updated successfully!")


if __name__ == "__main__":
    main()
