#!/usr/bin/env python3
"""
Enriches `app/src/main/assets/players_grid_clean.json` with up-to-date `trophies` arrays
using Wikipedia's official MediaWiki API.

Re-run this script after any new football season to refresh World Cup, Champions League,
Euro, Copa América, Premier League, and Ballon d'Or winners automatically:
    python scripts/enrich_trophies.py
"""

from __future__ import annotations

import json
import re
import time
import unicodedata
import urllib.parse
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JSON_PATH = ROOT / "app" / "src" / "main" / "assets" / "players_grid_clean.json"

HEADERS = {
    "User-Agent": "QuizBallTrophyEnricher/1.0 (Android Football Trivia App; MediaWiki API)"
}

TROPHY_WORLD_CUP = "World Cup"
TROPHY_UCL = "Champions League"
TROPHY_BALLON_DOR = "Ballon d'Or"
TROPHY_EURO = "Euro"
TROPHY_COPA_AMERICA = "Copa América"
TROPHY_PREMIER_LEAGUE = "Premier League"

# Valid winning nations per international tournament (prevents false matches against unrelated players)
WORLD_CUP_NATIONS = {
    "Argentina", "Brazil", "England", "France", "Germany", "Italy", "Spain", "Uruguay"
}
EURO_NATIONS = {
    "Czech Republic", "Czechoslovakia", "Denmark", "France", "Germany", "Greece",
    "Italy", "Netherlands", "Portugal", "Russia", "Soviet Union", "Spain"
}
COPA_AMERICA_NATIONS = {
    "Argentina", "Bolivia", "Brazil", "Chile", "Colombia", "Paraguay", "Peru", "Uruguay"
}

# Clubs that have won the UEFA Champions League (1992-2026) / European Cup
UCL_CLUBS = {
    "Real Madrid", "Barcelona", "Bayern Munich", "AC Milan", "Inter", "Liverpool",
    "Man Utd", "Man City", "Chelsea", "Paris SG", "Bor. Dortmund", "Juventus",
    "Ajax", "FC Porto", "Marseille", "PSV Eindhoven", "Feyenoord", "Celtic",
    "Benfica", "Aston Villa", "Forest", "Hamburger SV", "Red Star", "FCSB"
}

PL_WIKI_TO_JSON_CLUB = {
    "manchester united": "Man Utd",
    "manchester city": "Man City",
    "chelsea": "Chelsea",
    "arsenal": "Arsenal",
    "liverpool": "Liverpool",
    "leicester city": "Leicester",
    "blackburn rovers": "Blackburn",
}

# Common Wikipedia title -> Transfermarkt/JSON name aliases (normalized keys)
NAME_ALIASES: dict[str, list[str]] = {
    "dani carvajal": ["daniel carvajal"],
    "alisson becker": ["alisson"],
    "alisson": ["alisson becker"],
    "ederson moraes": ["ederson"],
    "kepa arrizabalaga": ["kepa"],
    "thiago alcantara": ["thiago"],
    "rodri": ["rodrigo hernandez"],
    "rodrigo hernandez": ["rodri"],
    "vinicius junior": ["vinicius jr"],
    "neymar": ["neymar jr"],
    "nacho": ["nacho fernandez"],
    "nacho fernandez": ["nacho"],
    "gabi": ["gabriel fernandez"],
    "kaka": ["ricardo kaka"],
    "pepe": ["kepler laveran de lima ferreira"],
    "pedro": ["pedro rodriguez"],
    "pedro rodriguez": ["pedro"],
    "jorginho": ["jorginho frello"],
    "gabriel magalhaes": ["gabriel"],
    "gabriel dos santos magalhaes": ["gabriel magalhaes", "gabriel"],
    "vitinha": ["vitor ferreira"],
    "emerson palmieri": ["emerson"],
    "emerson": ["emerson palmieri"],
    "fabinho": ["fabio henrique tavares"],
    "casemiro": ["carlos henrique casimiro"],
    "marquinhos": ["marcos aoas correa"],
    "fernandinho": ["fernando luiz roza"],
    "willian": ["willian borges da silva"],
    "oscar": ["oscar dos santos emboaba junior"],
    "arthur melo": ["arthur"],
    "allan marques loureiro": ["allan"],
    "danilo luiz da silva": ["danilo"],
    "marcelo vieira": ["marcelo"],
    "david raya": ["david raya martin"],
    "alejandro gomez": ["papu gomez"],
    "papu gomez": ["alejandro gomez"],
    "chicharito": ["javier hernandez"],
    "javier hernandez": ["chicharito"],
    "jose maria gimenez": ["jose gimenez"],
    "son heung-min": ["heung-min son"],
    "kim min-jae": ["min-jae kim"],
    "park ji-sung": ["ji-sung park"],
    "ji-sung park": ["park ji-sung"],
    "ronaldo nazario": ["ronaldo"],
    "ronaldo": ["ronaldo nazario"],
    "julian alvarez": ["julian alvarez"],
    "emiliano martinez": ["dibu martinez"],
    "sergio aguero": ["kun aguero"],
    "bobby firmino": ["roberto firmino"],
    "andy robertson": ["andrew robertson"],
    "andrew robertson": ["andy robertson"],
    "ben white": ["benjamin white"],
    "david silva": ["david jimenez silva"],
    "jesus navas": ["jesus navas gonzalez"],
    "xavi hernandez": ["xavi"],
    "xavi": ["xavi hernandez"],
    "luis suarez": ["luis alberto suarez"],
    "rafael varane": ["raphael varane"],
    "eder militao": ["eder gabriel militao"],
    "rodrygo goes": ["rodrygo"],
    "dani alves": ["daniel alves"],
    "daniel alves": ["dani alves"],
    "filipe luis": ["filipe luis kasmirski"],
    "lucas paqueta": ["lucas tolentino coelho de lima"],
    "richarlison": ["richarlison de andrade"],
    "joao cancelo": ["joao pedro cavaco cancelo"],
    "ruben dias": ["ruben dos santos gato alves dias"],
    "bernardo silva": ["bernardo mota veiga de carvalho e silva"],
    "nuno mendes": ["nuno alexandre tavares mendes"],
    "joao neves": ["joao pedro goncalves neves"],
    "bradley barcola": ["bradley barcola"],
    "desire doue": ["desire doue"],
    "khvicha kvaratskhelia": ["khvicha kvaratskhelia"],
}

# Disambiguation rules for duplicate/mononym names in `players_grid_clean.json`
# Maps normalized_name -> required (club_set, nation_set) hint per trophy (or "*" for any trophy)
DISAMBIGUATION_HINTS: dict[str, dict[str, tuple[set[str] | None, set[str] | None]]] = {
    "marcelo": {
        TROPHY_UCL: ({"Real Madrid"}, {"Brazil"}),
        "*": ({"Real Madrid"}, {"Brazil"}),
    },
    "ederson": {
        "*": ({"Man City"}, {"Brazil"}),
    },
    "luis suarez": {
        "*": (None, {"Uruguay"}),
    },
    "rodri": {
        "*": ({"Man City", "Atlético Madrid"}, {"Spain"}),
    },
    "pepe": {
        "*": ({"Real Madrid", "FC Porto"}, {"Portugal"}),
    },
    "pedro": {
        "*": ({"Barcelona", "Chelsea"}, {"Spain"}),
    },
    "danilo": {
        TROPHY_UCL: ({"Real Madrid"}, {"Brazil"}),
        TROPHY_PREMIER_LEAGUE: ({"Man City"}, {"Brazil"}),
        "*": ({"Real Madrid", "Man City", "Juventus"}, {"Brazil"}),
    },
    "alisson": {
        "*": ({"Liverpool", "AS Roma"}, {"Brazil"}),
    },
    "marquinhos": {
        "*": ({"Paris SG"}, {"Brazil"}),
    },
    "fernandinho": {
        "*": ({"Man City"}, {"Brazil"}),
    },
    "fabinho": {
        "*": ({"Liverpool"}, {"Brazil"}),
    },
    "casemiro": {
        "*": ({"Real Madrid", "Man Utd"}, {"Brazil"}),
    },
    "willian": {
        "*": ({"Chelsea"}, {"Brazil"}),
    },
    "jorginho": {
        "*": ({"Chelsea", "Arsenal"}, {"Italy"}),
    },
    "arthur": {
        "*": ({"Barcelona", "Juventus"}, {"Brazil"}),
    },
    "allan": {
        "*": ({"Napoli", "Everton"}, {"Brazil"}),
    },
    "anderson": {
        "*": ({"Man Utd"}, {"Brazil"}),
    },
    "emerson": {
        "*": ({"Chelsea", "West Ham"}, {"Italy"}),
    },
    "adriano": {
        TROPHY_UCL: ({"Barcelona"}, {"Brazil"}),
        TROPHY_COPA_AMERICA: ({"Inter", "AS Roma"}, {"Brazil"}),
    },
    "alex": {
        "*": ({"Chelsea", "Paris SG"}, {"Brazil"}),
    },
    "gabriel": {
        TROPHY_PREMIER_LEAGUE: ({"Arsenal"}, {"Brazil"}),
    },
    "gabriel magalhaes": {
        TROPHY_PREMIER_LEAGUE: ({"Arsenal"}, {"Brazil"}),
    },
    "vitinha": {
        TROPHY_UCL: ({"Paris SG"}, {"Portugal"}),
    },
    "xavi": {
        "*": ({"Barcelona"}, {"Spain"}),
    },
    "thiago": {
        "*": ({"Barcelona", "Bayern Munich", "Liverpool"}, {"Spain"}),
    },
    "ronaldo": {
        "*": ({"Real Madrid", "Inter", "Barcelona", "AC Milan"}, {"Brazil"}),
    },
    "kaka": {
        "*": ({"AC Milan", "Real Madrid"}, {"Brazil"}),
    },
    "nani": {
        "*": ({"Man Utd"}, {"Portugal"}),
    },
    "dec": {
        "*": ({"Barcelona", "FC Porto"}, {"Portugal"}),
    },
    "deco": {
        "*": ({"Barcelona", "FC Porto"}, {"Portugal"}),
    },
    "lucio": {
        "*": ({"Inter", "Bayern Munich"}, {"Brazil"}),
    },
    "maicon": {
        "*": ({"Inter"}, {"Brazil"}),
    },
    "julio cesar": {
        "*": ({"Inter"}, {"Brazil"}),
    },
    "oscar": {
        "*": ({"Chelsea"}, {"Brazil"}),
    },
    "ramires": {
        "*": ({"Chelsea"}, {"Brazil"}),
    },
    "fabi": {
        "*": ({"Liverpool"}, {"Brazil"}),
    },
    "joao pedro": {
        "*": ({"Chelsea"}, {"Brazil"}),
    },
    "aaron ramsey": {
        "*": ({"Arsenal"}, {"Wales"}),
    },
    "adama traore": {
        "*": ({"Barcelona", "Wolves"}, {"Spain"}),
    },
    "joao mario": {
        TROPHY_EURO: ({"Sporting CP", "Inter", "Benfica"}, {"Portugal"}),
        "*": ({"Sporting CP", "Inter", "Benfica"}, {"Portugal"}),
    },
    "fred": {
        TROPHY_COPA_AMERICA: ({"Olympique Lyon", "Fluminense", "Cruzeiro"}, {"Brazil"}),
        "*": ({"Olympique Lyon", "Fluminense", "Cruzeiro"}, {"Brazil"}),
    },
    "felipe": {
        TROPHY_COPA_AMERICA: ({"Vasco da Gama", "Flamengo"}, {"Brazil"}),
    },
    "luis suarez": {
        TROPHY_BALLON_DOR: ({"Inter"}, {"Spain"}),
        "*": (None, {"Uruguay"}),
    },
}


def is_pre_modern_wiki_title(title: str) -> bool:
    """Skip historical pre-1970 namesakes like 'Luis Suárez (footballer, born 1935)'."""
    m = re.search(r"\bborn\s+(\d{4})\b", title)
    if m and int(m.group(1)) < 1970:
        return True
    return False


def normalize_name(name: str) -> str:
    # Strip Wikipedia disambiguation suffixes like "(footballer, born 1988)"
    cleaned = re.sub(r"\s*\([^)]*\)\s*$", "", name.strip())
    decomposed = unicodedata.normalize("NFD", cleaned)
    stripped = "".join(ch for ch in decomposed if unicodedata.category(ch) != "Mn")
    stripped = stripped.replace("’", "'").replace("`", "'").replace("‐", "-").replace("–", "-")
    stripped = re.sub(r"\s+", " ", stripped).strip().lower()
    return stripped


def wiki_api_get(params: dict[str, str | int]) -> dict:
    url = "https://en.wikipedia.org/w/api.php?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers=HEADERS)
    for attempt in range(4):
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                return json.loads(resp.read().decode("utf-8"))
        except urllib.error.HTTPError as e:
            if e.code == 429 and attempt < 3:
                wait = 2.0 * (attempt + 1)
                print(f"  Rate-limited (429), sleeping {wait:.1f}s...")
                time.sleep(wait)
                continue
            raise
    raise RuntimeError(f"Failed Wikipedia API request: {params}")


def fetch_category_members(category_title: str) -> list[str]:
    members: list[str] = []
    cmcontinue = None
    while True:
        params: dict[str, str | int] = {
            "action": "query",
            "list": "categorymembers",
            "cmtitle": category_title,
            "cmnamespace": 0,  # articles only
            "cmlimit": 500,
            "format": "json",
        }
        if cmcontinue:
            params["cmcontinue"] = cmcontinue
        data = wiki_api_get(params)
        for item in data.get("query", {}).get("categorymembers", []):
            title = item.get("title", "")
            if title and not title.startswith("List of"):
                members.append(title)
        cmcontinue = data.get("continue", {}).get("cmcontinue")
        if not cmcontinue:
            break
        time.sleep(0.35)
    return members


def fetch_premier_league_winners() -> list[tuple[str, set[str]]]:
    """
    Parses Wikipedia's `List of Premier League winning players` table.
    Returns list of (player_name, set_of_json_club_names).
    """
    data = wiki_api_get({
        "action": "query",
        "titles": "List of Premier League winning players",
        "prop": "revisions",
        "rvprop": "content",
        "rvslots": "main",
        "format": "json",
        "redirects": 1,
    })
    page = next(iter(data.get("query", {}).get("pages", {}).values()))
    wikitext = page.get("revisions", [{}])[0].get("slots", {}).get("main", {}).get("*", "")

    results: list[tuple[str, set[str]]] = []
    # Split table by row delimiter "|-"
    rows = re.split(r"\n\|-\s*\n", wikitext)
    for row in rows:
        lines = [ln.strip() for ln in row.splitlines() if ln.strip()]
        if not lines:
            continue
        header_line = lines[0]
        if not header_line.startswith('!scope="row"') and not header_line.startswith("! scope=\"row\""):
            continue

        # Extract player name(s) from {{sortname|First|Last|LinkTarget|...}} or [[Link|Label]]
        player_names: list[str] = []
        m_sort = re.search(r"\{\{sortname\|([^}]+)\}\}", header_line, re.IGNORECASE)
        if m_sort:
            parts = [p.strip() for p in m_sort.group(1).split("|") if "=" not in p]
            if len(parts) >= 2 and parts[0] and parts[1]:
                player_names.append(f"{parts[0]} {parts[1]}")
            elif len(parts) >= 1 and parts[0]:
                player_names.append(parts[0])
            if len(parts) >= 3 and parts[2]:
                player_names.append(parts[2])
        else:
            m_link = re.search(r"\[\[([^\]|]+)(?:\|([^\]]+))?\]\]", header_line)
            if m_link:
                if m_link.group(2):
                    player_names.append(m_link.group(2).strip())
                player_names.append(m_link.group(1).strip())

        if not player_names:
            continue

        # Extract winning clubs from the row text
        row_lower = row.lower()
        clubs_won: set[str] = set()
        for wiki_club, json_club in PL_WIKI_TO_JSON_CLUB.items():
            if wiki_club in row_lower:
                clubs_won.add(json_club)

        for pname in player_names:
            results.append((pname, clubs_won))

    return results


def candidate_normalized_names(wiki_title: str) -> set[str]:
    norm = normalize_name(wiki_title)
    out = {norm}
    for alias in NAME_ALIASES.get(norm, []):
        out.add(normalize_name(alias))
    return out


def player_passes_disambiguation(
    player: dict,
    norm_name: str,
    trophy: str,
    required_clubs: set[str] | None = None,
    required_nations: set[str] | None = None,
    is_duplicate_name: bool = False,
) -> bool:
    p_clubs = set(player.get("clubs", []))
    p_nations = set(player.get("nationalities", []))

    if required_clubs is not None and not (p_clubs & required_clubs):
        return False
    if required_nations is not None and not (p_nations & required_nations):
        return False

    hint_map = DISAMBIGUATION_HINTS.get(norm_name)
    if hint_map:
        hint = hint_map.get(trophy) or hint_map.get("*")
        if hint:
            h_clubs, h_nations = hint
            if h_clubs and not (p_clubs & h_clubs):
                return False
            if h_nations and not (p_nations & h_nations):
                return False
            return True

    # If two players in the JSON have the exact same name and we have no specific hint,
    # require at least one tournament-valid club/nation check to avoid false positives.
    if is_duplicate_name:
        if trophy == TROPHY_UCL and not (p_clubs & UCL_CLUBS):
            return False
        if trophy == TROPHY_PREMIER_LEAGUE and not (p_clubs & set(PL_WIKI_TO_JSON_CLUB.values())):
            return False

    return True


def main() -> None:
    print(f"Loading {JSON_PATH}...")
    players: list[dict] = json.loads(JSON_PATH.read_text(encoding="utf-8"))
    print(f"Loaded {len(players)} players.")

    # Index players by normalized name
    by_norm_name: dict[str, list[int]] = {}
    for idx, p in enumerate(players):
        norm = normalize_name(p["name"])
        by_norm_name.setdefault(norm, []).append(idx)

    # Track assigned trophies per player index
    trophies_by_idx: dict[int, set[str]] = {i: set() for i in range(len(players))}

    def assign_from_names(
        trophy: str,
        wiki_titles: list[str],
        required_clubs: set[str] | None = None,
        required_nations: set[str] | None = None,
    ) -> int:
        matched_players = 0
        for title in wiki_titles:
            if is_pre_modern_wiki_title(title):
                continue
            for cand in candidate_normalized_names(title):
                indices = by_norm_name.get(cand)
                if not indices:
                    continue
                is_dup = len(indices) > 1
                for idx in indices:
                    if player_passes_disambiguation(
                        player=players[idx],
                        norm_name=cand,
                        trophy=trophy,
                        required_clubs=required_clubs,
                        required_nations=required_nations,
                        is_duplicate_name=is_dup,
                    ):
                        if trophy not in trophies_by_idx[idx]:
                            trophies_by_idx[idx].add(trophy)
                            matched_players += 1
        return matched_players

    # 1. Premier League (with exact winning club per player!)
    print("Fetching Premier League winning players...")
    pl_rows = fetch_premier_league_winners()
    print(f"  Parsed {len(pl_rows)} rows from Wikipedia PL table.")
    pl_matched = 0
    for pname, clubs_won in pl_rows:
        req_clubs = clubs_won if clubs_won else set(PL_WIKI_TO_JSON_CLUB.values())
        for cand in candidate_normalized_names(pname):
            indices = by_norm_name.get(cand)
            if not indices:
                continue
            is_dup = len(indices) > 1
            for idx in indices:
                if player_passes_disambiguation(
                    player=players[idx],
                    norm_name=cand,
                    trophy=TROPHY_PREMIER_LEAGUE,
                    required_clubs=req_clubs,
                    is_duplicate_name=is_dup,
                ):
                    if TROPHY_PREMIER_LEAGUE not in trophies_by_idx[idx]:
                        trophies_by_idx[idx].add(TROPHY_PREMIER_LEAGUE)
                        pl_matched += 1
    print(f"  Matched {pl_matched} players in JSON for {TROPHY_PREMIER_LEAGUE}.")
    time.sleep(0.4)

    # 2. UEFA Champions League
    print("Fetching UEFA Champions League winning players...")
    ucl_titles = fetch_category_members("Category:UEFA Champions League–winning players")
    print(f"  Fetched {len(ucl_titles)} category members.")
    ucl_matched = assign_from_names(TROPHY_UCL, ucl_titles, required_clubs=UCL_CLUBS)
    print(f"  Matched {ucl_matched} players in JSON for {TROPHY_UCL}.")
    time.sleep(0.4)

    # 3. FIFA World Cup
    print("Fetching FIFA World Cup winning players...")
    wc_titles = fetch_category_members("Category:FIFA World Cup–winning players")
    print(f"  Fetched {len(wc_titles)} category members.")
    wc_matched = assign_from_names(TROPHY_WORLD_CUP, wc_titles, required_nations=WORLD_CUP_NATIONS)
    print(f"  Matched {wc_matched} players in JSON for {TROPHY_WORLD_CUP}.")
    time.sleep(0.4)

    # 4. UEFA Euro
    print("Fetching UEFA European Championship winning players...")
    euro_titles = fetch_category_members("Category:UEFA European Championship–winning players")
    print(f"  Fetched {len(euro_titles)} category members.")
    euro_matched = assign_from_names(TROPHY_EURO, euro_titles, required_nations=EURO_NATIONS)
    print(f"  Matched {euro_matched} players in JSON for {TROPHY_EURO}.")
    time.sleep(0.4)

    # 5. Copa América
    print("Fetching Copa América winning players...")
    copa_titles = fetch_category_members("Category:Copa América–winning players")
    print(f"  Fetched {len(copa_titles)} category members.")
    copa_matched = assign_from_names(TROPHY_COPA_AMERICA, copa_titles, required_nations=COPA_AMERICA_NATIONS)
    print(f"  Matched {copa_matched} players in JSON for {TROPHY_COPA_AMERICA}.")
    time.sleep(0.4)

    # 6. Ballon d'Or
    print("Fetching Ballon d'Or winners...")
    bdo_titles = fetch_category_members("Category:Ballon d'Or winners")
    print(f"  Fetched {len(bdo_titles)} category members.")
    bdo_matched = assign_from_names(TROPHY_BALLON_DOR, bdo_titles)
    print(f"  Matched {bdo_matched} players in JSON for {TROPHY_BALLON_DOR}.")

    # Attach sorted trophies list onto each player
    players_with_trophies = 0
    for idx, p in enumerate(players):
        t_list = sorted(trophies_by_idx[idx])
        if t_list:
            p["trophies"] = t_list
            players_with_trophies += 1
        elif "trophies" in p:
            del p["trophies"]

    JSON_PATH.write_text(
        json.dumps(players, ensure_ascii=False, separators=(",", ":")),
        encoding="utf-8",
    )
    print(f"\nSaved enriched JSON! {players_with_trophies}/{len(players)} players now have trophies.")

    # Spot-check key players & edge cases
    spot_checks = [
        "William Saliba", "Bukayo Saka", "Declan Rice", "Lionel Messi", "Cristiano Ronaldo",
        "Kylian Mbappé", "Ousmane Dembélé", "Harry Kane", "Rodri", "Luka Modrić",
        "Kurt Zouma", "Florent Malouda", "Nicolas Anelka", "Marcelo", "Ederson", "Luis Suárez"
    ]
    print("\n--- Spot Checks ---")
    for name in spot_checks:
        hits = [p for p in players if p["name"] == name]
        for h in hits:
            print(f"  {h['name']} ({h['nationalities']}, clubs[:3]={h['clubs'][:3]}) -> {h.get('trophies', [])}")


if __name__ == "__main__":
    main()
