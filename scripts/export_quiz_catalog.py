"""
Exports EVERY built-in quiz question, answer, option, clue, and metadata from StepBall's
Kotlin data banks & JSON assets into `admin-desktop/src/main/resources/builtin_quiz_catalog.json`
so the StepBall Admin Desktop Studio can browse, search, edit, disable, and add questions
across ALL Offline, Online, and StepHub game modes.
"""
import json
import os
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA_DIR = ROOT / "app" / "src" / "main" / "kotlin" / "com" / "stepan" / "stepball" / "data"
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets"
OUT_FILE = ROOT / "admin-desktop" / "src" / "main" / "resources" / "builtin_quiz_catalog.json"


def read_text(path: Path) -> str:
    return path.read_text(encoding="utf-8") if path.exists() else ""


def extract_balanced_calls(src: str, fn_name: str):
    """Yields the raw argument string inside each `fn_name(...)` call."""
    pattern = re.compile(r"\b" + re.escape(fn_name) + r"\s*\(")
    idx = 0
    while True:
        m = pattern.search(src, idx)
        if not m:
            break
        start = m.end()
        depth = 1
        in_str = False
        esc = False
        pos = start
        while pos < len(src) and depth > 0:
            ch = src[pos]
            if in_str:
                if esc:
                    esc = False
                elif ch == "\\":
                    esc = True
                elif ch == '"':
                    in_str = False
            else:
                if ch == '"':
                    in_str = True
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
            pos += 1
        if depth == 0:
            yield src[start : pos - 1]
        idx = pos


def split_top_args(arg_str: str):
    """Splits a Kotlin argument list at top-level commas."""
    parts = []
    buf = []
    depth = 0
    in_str = False
    esc = False
    for ch in arg_str:
        if in_str:
            buf.append(ch)
            if esc:
                esc = False
            elif ch == "\\":
                esc = True
            elif ch == '"':
                in_str = False
        else:
            if ch == '"':
                in_str = True
                buf.append(ch)
            elif ch in "([{":
                depth += 1
                buf.append(ch)
            elif ch in ")]}":
                depth -= 1
                buf.append(ch)
            elif ch == "," and depth == 0:
                parts.append("".join(buf).strip())
                buf = []
            else:
                buf.append(ch)
    tail = "".join(buf).strip()
    if tail:
        parts.append(tail)
    return parts


def unquote(val: str) -> str:
    val = val.strip()
    if val.startswith('"') and val.endswith('"') and len(val) >= 2:
        inner = val[1:-1]
        return inner.replace('\\"', '"').replace("\\n", "\n").replace("\\t", "\t")
    return val


def parse_named_or_pos(arg_str: str, pos_names):
    args = split_top_args(arg_str)
    out = {}
    pos_i = 0
    for a in args:
        m = re.match(r"^([a-zA-Z_][a-zA-Z0-9_]*)\s*=\s*(.+)$", a, re.S)
        if m:
            out[m.group(1)] = m.group(2).strip()
        else:
            if pos_i < len(pos_names):
                out[pos_names[pos_i]] = a.strip()
            pos_i += 1
    return out


def parse_string_list(expr: str):
    expr = expr.strip()
    m = re.match(r"listOf\s*\((.*)\)\s*$", expr, re.S)
    if not m:
        return []
    return [unquote(x) for x in split_top_args(m.group(1)) if x.strip()]


def parse_players():
    items = []
    for fname in ["PlayerQuestions.kt", "PlayerQuestionsExtra.kt"]:
        src = read_text(DATA_DIR / fname)
        for call in extract_balanced_calls(src, "PlayerQuestionEntry"):
            d = parse_named_or_pos(call, ["id", "nationality", "position", "league", "trophies", "age", "correctPlayer"])
            if not d.get("correctPlayer"):
                continue
            qid = unquote(d.get("id", ""))
            if not qid:
                continue
            items.append({
                "id": qid,
                "question": f"{unquote(d.get('nationality',''))} • {unquote(d.get('position',''))} • {unquote(d.get('league',''))} • {unquote(d.get('trophies',''))} Trophies • Age {unquote(d.get('age',''))}",
                "answer": unquote(d["correctPlayer"]),
                "options": [],
                "category": unquote(d.get("league", "")),
                "extra": "",
                "fields": {
                    "id": qid,
                    "correctPlayer": unquote(d["correctPlayer"]),
                    "nationality": unquote(d.get("nationality", "")),
                    "position": unquote(d.get("position", "")),
                    "league": unquote(d.get("league", "")),
                    "trophies": unquote(d.get("trophies", "")),
                    "age": unquote(d.get("age", "")),
                }
            })
    return items


def parse_stadiums():
    items = []
    src = read_text(DATA_DIR / "StadiumQuestions.kt")
    for call in extract_balanced_calls(src, "StadiumQuestionEntry"):
        d = parse_named_or_pos(call, ["id", "league", "capacity", "opened", "nickname", "correctStadium"])
        qid = unquote(d.get("id", ""))
        ans = unquote(d.get("correctStadium", ""))
        if not qid or not ans:
            continue
        items.append({
            "id": qid,
            "question": f"{unquote(d.get('nickname',''))} • {unquote(d.get('league',''))} • Cap {unquote(d.get('capacity',''))} • Opened {unquote(d.get('opened',''))}",
            "answer": ans,
            "options": [],
            "category": unquote(d.get("league", "")),
            "extra": unquote(d.get("nickname", "")),
            "fields": {
                "id": qid,
                "correctStadium": ans,
                "league": unquote(d.get("league", "")),
                "capacity": unquote(d.get("capacity", "")),
                "opened": unquote(d.get("opened", "")),
                "nickname": unquote(d.get("nickname", "")),
            }
        })
    return items


def parse_career():
    items = []
    src = read_text(DATA_DIR / "CareerPathQuestions.kt")
    for call in extract_balanced_calls(src, "CareerPathQuestionEntry"):
        d = parse_named_or_pos(call, ["id", "stops", "correctPlayer"])
        qid = unquote(d.get("id", ""))
        ans = unquote(d.get("correctPlayer", ""))
        if not qid or not ans:
            continue
        stops = []
        for sc in extract_balanced_calls(d.get("stops", ""), "CareerStop"):
            sd = parse_named_or_pos(sc, ["club", "country", "years"])
            stops.append(f"{unquote(sd.get('club',''))} ({unquote(sd.get('years',''))})")
        items.append({
            "id": qid,
            "question": " → ".join(stops),
            "answer": ans,
            "options": stops,
            "category": f"{len(stops)} clubs",
            "extra": "",
            "fields": {
                "id": qid,
                "correctPlayer": ans,
                "stopsSummary": " | ".join(stops),
            }
        })
    return items


def parse_shirt_numbers():
    items = []
    src = read_text(DATA_DIR / "ShirtNumberQuestions.kt")
    for call in extract_balanced_calls(src, "ShirtNumberEntry"):
        d = parse_named_or_pos(call, ["id", "playerShortName", "jerseyNameplate", "club", "season", "correctNumber", "jerseyStyle", "plausibleDistractors"])
        qid = unquote(d.get("id", ""))
        player = unquote(d.get("playerShortName", ""))
        num = unquote(d.get("correctNumber", ""))
        if not qid or not player:
            continue
        club = unquote(d.get("club", ""))
        season = unquote(d.get("season", ""))
        distractors = re.findall(r"\d+", d.get("plausibleDistractors", ""))
        items.append({
            "id": qid,
            "question": f"{player} at {club} ({season})",
            "answer": f"#{num}",
            "options": [f"#{x}" for x in ([num] + distractors)],
            "category": club,
            "extra": season,
            "fields": {
                "id": qid,
                "playerShortName": player,
                "jerseyNameplate": unquote(d.get("jerseyNameplate", player.upper())),
                "club": club,
                "season": season,
                "correctNumber": int(num) if num.isdigit() else 10,
                "distractors": ", ".join(distractors),
            }
        })
    return items


def parse_missing_xi():
    items = []
    src = read_text(DATA_DIR / "MissingXiQuestions.kt")
    for call in extract_balanced_calls(src, "MissingXiEntry"):
        d = parse_named_or_pos(call, ["id", "competitionBadge", "matchTitle", "subtitle", "rows", "distractors", "outfieldKit", "goalkeeperKit"])
        qid = unquote(d.get("id", ""))
        match_title = unquote(d.get("matchTitle", ""))
        if not qid or not match_title:
            continue
        missing_player = ""
        all_xi = []
        for lp in extract_balanced_calls(d.get("rows", ""), "LineupPlayer"):
            ld = parse_named_or_pos(lp, ["shortName", "number", "isMissing", "fullName"])
            sname = unquote(ld.get("shortName", ""))
            fname = unquote(ld.get("fullName", sname))
            all_xi.append(sname)
            if ld.get("isMissing", "").strip() == "true":
                missing_player = fname or sname
        distractors = parse_string_list(d.get("distractors", ""))
        opts = ([missing_player] if missing_player else []) + distractors
        items.append({
            "id": qid,
            "question": f"{match_title} — {unquote(d.get('subtitle',''))}",
            "answer": missing_player or "Missing Starter",
            "options": opts,
            "category": unquote(d.get("competitionBadge", "")),
            "extra": "XI: " + ", ".join(all_xi),
            "fields": {
                "id": qid,
                "matchTitle": match_title,
                "subtitle": unquote(d.get("subtitle", "")),
                "competitionBadge": unquote(d.get("competitionBadge", "")),
                "missingPlayer": missing_player,
                "distractors": distractors,
            }
        })
    return items


def parse_transfers():
    items = []
    src = read_text(DATA_DIR / "TransferQuestions.kt")
    for call in extract_balanced_calls(src, "t"):
        d = parse_named_or_pos(call, ["id", "playerName", "position", "window", "year", "fromClub", "fromCode", "toClub", "toCode", "feeMillions"])
        qid = unquote(d.get("id", ""))
        player = unquote(d.get("playerName", ""))
        if not qid or not player or not d.get("feeMillions"):
            continue
        fee = unquote(d.get("feeMillions", "0"))
        try:
            fee_val = float(fee)
        except ValueError:
            continue
        from_club = unquote(d.get("fromClub", ""))
        to_club = unquote(d.get("toClub", ""))
        year = unquote(d.get("year", ""))
        items.append({
            "id": qid,
            "question": f"{player}: {from_club} → {to_club} ({unquote(d.get('window',''))} {year})",
            "answer": f"€{fee_val:g}M",
            "options": [],
            "category": year,
            "extra": unquote(d.get("position", "")),
            "fields": {
                "id": qid,
                "playerName": player,
                "position": unquote(d.get("position", "")),
                "window": unquote(d.get("window", "Summer")),
                "year": year,
                "fromClub": from_club,
                "toClub": to_club,
                "feeMillions": fee_val,
            }
        })
    return items


def parse_impostor():
    items = []
    src = read_text(DATA_DIR / "ImpostorQuestions.kt")
    for call in extract_balanced_calls(src, "ConnectionGroup"):
        d = parse_named_or_pos(call, ["groupId", "connectionTitle", "trioTag", "clue", "trioVerb", "members", "impostors"])
        gid = unquote(d.get("groupId", ""))
        title = unquote(d.get("connectionTitle", ""))
        if not gid or not title:
            continue
        members = [unquote(parse_named_or_pos(mc, ["name", "shortName", "subtitle"]).get("name", "")) for mc in extract_balanced_calls(d.get("members", ""), "m")]
        impostors = [unquote(parse_named_or_pos(ic, ["name", "shortName", "subtitle", "tagline", "reason"]).get("name", "")) for ic in extract_balanced_calls(d.get("impostors", ""), "imp")]
        items.append({
            "id": gid,
            "question": f"Connection: {title} ({unquote(d.get('clue',''))})",
            "answer": "Impostors: " + ", ".join(impostors),
            "options": members,
            "category": unquote(d.get("trioTag", "")),
            "extra": "Members: " + ", ".join(members),
            "fields": {
                "id": gid,
                "connectionTitle": title,
                "trioTag": unquote(d.get("trioTag", "")),
                "clue": unquote(d.get("clue", "")),
                "members": members,
                "impostors": impostors,
            }
        })
    return items


def parse_top5():
    items = []
    for fname in ["Top5Questions.kt", "Top5QuestionsExtra.kt"]:
        src = read_text(DATA_DIR / fname)
        for call in extract_balanced_calls(src, "q5"):
            d = parse_named_or_pos(call, ["id", "category", "prompt", "entries", "nearMisses", "hint"])
            qid = unquote(d.get("id", ""))
            prompt = unquote(d.get("prompt", ""))
            if not qid or not prompt:
                continue
            entries = []
            for ec in extract_balanced_calls(d.get("entries", ""), "e5"):
                ed = parse_named_or_pos(ec, ["rank", "name", "subtitle", "stat"])
                entries.append(f"#{unquote(ed.get('rank',''))} {unquote(ed.get('name',''))} ({unquote(ed.get('stat',''))})")
            items.append({
                "id": qid,
                "question": prompt,
                "answer": " | ".join(entries),
                "options": entries,
                "category": unquote(d.get("category", "")),
                "extra": unquote(d.get("hint", "")),
                "fields": {
                    "id": qid,
                    "category": unquote(d.get("category", "")),
                    "prompt": prompt,
                    "entries": entries,
                    "hint": unquote(d.get("hint", "")),
                }
            })
    return items


def parse_scores():
    items = []
    src = read_text(DATA_DIR / "ScoreQuestions.kt")
    for call in extract_balanced_calls(src, "s"):
        d = parse_named_or_pos(call, ["id", "comp", "stage", "year", "venue", "home", "hc", "away", "ac", "hg", "ag", "note", "clue"])
        qid = unquote(d.get("id", ""))
        home = unquote(d.get("home", ""))
        away = unquote(d.get("away", ""))
        if not qid or not home or not away or not d.get("hg"):
            continue
        hg = unquote(d.get("hg", "0"))
        ag = unquote(d.get("ag", "0"))
        if not hg.isdigit() or not ag.isdigit():
            continue
        items.append({
            "id": qid,
            "question": f"{home} vs {away} — {unquote(d.get('comp',''))} {unquote(d.get('stage',''))} ({unquote(d.get('year',''))})",
            "answer": f"{hg}–{ag}",
            "options": [],
            "category": unquote(d.get("comp", "")),
            "extra": unquote(d.get("clue", "")),
            "fields": {
                "id": qid,
                "competition": unquote(d.get("comp", "")),
                "stage": unquote(d.get("stage", "")),
                "year": unquote(d.get("year", "")),
                "venue": unquote(d.get("venue", "")),
                "homeTeam": home,
                "awayTeam": away,
                "homeGoals": int(hg),
                "awayGoals": int(ag),
                "clue": unquote(d.get("clue", "")),
                "note": unquote(d.get("note", "")),
            }
        })
    return items


def parse_find_imposter():
    items = []
    src = read_text(DATA_DIR / "ImposterPlayerPool.kt")
    idx = 0
    for fn in ["active", "legend"]:
        for call in extract_balanced_calls(src, fn):
            d = parse_named_or_pos(call, ["name", "club", "pos", "nat", "league"])
            name = unquote(d.get("name", ""))
            if not name:
                continue
            idx += 1
            qid = f"fi_{idx:03d}_" + re.sub(r"[^a-z0-9]+", "_", name.lower()).strip("_")
            club = unquote(d.get("club", ""))
            pos = unquote(d.get("pos", ""))
            nat = unquote(d.get("nat", ""))
            league = unquote(d.get("league", ""))
            items.append({
                "id": qid,
                "question": f"{name} ({'Active' if fn == 'active' else 'Legend'})",
                "answer": f"{club} • {pos} • {nat} • {league}",
                "options": [club, pos, nat, league],
                "category": league,
                "extra": "Active" if fn == "active" else "Legend",
                "fields": {
                    "id": qid,
                    "name": name,
                    "club": club,
                    "position": pos,
                    "nationality": nat,
                    "league": league,
                    "isActive": fn == "active",
                }
            })
    return items


def parse_road_to_final():
    items = []
    for fname in ["RoadToFinalQuestions.kt", "RoadToFinalExtraPacks.kt"]:
        src = read_text(DATA_DIR / fname)
        for fn in ["RawRoadQuestion", "rq"]:
            for call in extract_balanced_calls(src, fn):
                d = parse_named_or_pos(call, ["id", "prompt", "correctAnswer", "wrongOptions", "factNote"])
                qid = unquote(d.get("id", ""))
                prompt = unquote(d.get("prompt", ""))
                ans = unquote(d.get("correctAnswer", ""))
                if not qid or not prompt or not ans:
                    continue
                wrongs = parse_string_list(d.get("wrongOptions", ""))
                items.append({
                    "id": qid,
                    "question": prompt,
                    "answer": ans,
                    "options": [ans] + wrongs,
                    "category": "Road to Final",
                    "extra": unquote(d.get("factNote", "")),
                    "fields": {
                        "id": qid,
                        "prompt": prompt,
                        "correctAnswer": ans,
                        "wrongs": wrongs,
                        "factNote": unquote(d.get("factNote", "")),
                    }
                })
    return items


def parse_shootout():
    items = []
    seen = set()
    for fname in ["StepShootoutQuestions.kt", "StepShootoutQuestionsExtra.kt"]:
        src = read_text(DATA_DIR / fname)
        for call in extract_balanced_calls(src, "q"):
            d = parse_named_or_pos(call, ["id", "cat", "prompt", "a", "b", "ans", "diff", "fact"])
            qid = unquote(d.get("id", ""))
            prompt = unquote(d.get("prompt", ""))
            if not qid or qid == "id" or not prompt or qid in seen:
                continue
            seen.add(qid)
            optA = unquote(d.get("a", ""))
            optB = unquote(d.get("b", ""))
            cidx = int(d.get("ans", "0").strip()) if d.get("ans", "0").strip().isdigit() else 0
            diff = d.get("diff", "MEDIUM").split(".")[-1].strip()
            ans = optA if cidx == 0 else optB
            cat = unquote(d.get("cat", "Live"))
            fact = unquote(d.get("fact", ""))
            items.append({
                "id": qid,
                "question": prompt,
                "answer": ans,
                "options": [optA, optB],
                "category": f"{diff} • {cat}",
                "extra": fact,
                "fields": {
                    "id": qid,
                    "prompt": prompt,
                    "optionA": optA,
                    "optionB": optB,
                    "correctIndex": cidx,
                    "difficulty": diff,
                    "category": cat,
                    "factLine": fact,
                }
            })
        for call in extract_balanced_calls(src, "yn"):
            d = parse_named_or_pos(call, ["id", "prompt", "yes", "diff", "fact", "cat"])
            qid = unquote(d.get("id", ""))
            prompt = unquote(d.get("prompt", ""))
            if not qid or qid == "id" or not prompt or qid in seen:
                continue
            seen.add(qid)
            is_yes = d.get("yes", "true").strip() == "true"
            cidx = 0 if is_yes else 1
            diff = d.get("diff", "MEDIUM").split(".")[-1].strip()
            cat = unquote(d.get("cat", "CLUB CHECK"))
            fact = unquote(d.get("fact", ""))
            items.append({
                "id": qid,
                "question": prompt,
                "answer": "YES" if is_yes else "NO",
                "options": ["YES", "NO"],
                "category": f"{diff} • {cat}",
                "extra": fact,
                "fields": {
                    "id": qid,
                    "prompt": prompt,
                    "optionA": "YES",
                    "optionB": "NO",
                    "correctIndex": cidx,
                    "difficulty": diff,
                    "category": cat,
                    "factLine": fact,
                }
            })
    return items


def parse_gauntlet():
    items = []
    for fname in ["BallonGauntletQuestions.kt", "BallonGauntletQuestionsExtra.kt"]:
        src = read_text(DATA_DIR / fname)
        for call in extract_balanced_calls(src, "RawGauntletQuestion"):
            d = parse_named_or_pos(call, ["id", "era", "prompt", "correct", "wrongs", "fact"])
            qid = unquote(d.get("id", ""))
            prompt = unquote(d.get("prompt", ""))
            ans = unquote(d.get("correct", ""))
            if not qid or not prompt or not ans:
                continue
            wrongs = parse_string_list(d.get("wrongs", ""))
            era = d.get("era", "ERA_2020S").split(".")[-1].strip()
            items.append({
                "id": qid,
                "question": prompt,
                "answer": ans,
                "options": [ans] + wrongs,
                "category": era,
                "extra": unquote(d.get("fact", "")),
                "fields": {
                    "id": qid,
                    "era": era,
                    "prompt": prompt,
                    "correct": ans,
                    "wrongs": wrongs,
                    "fact": unquote(d.get("fact", "")),
                }
            })
    return items


def parse_var():
    items = []
    src = read_text(DATA_DIR / "VarRefereeScenarioBank.kt")
    for call in extract_balanced_calls(src, "Triple"):
        d = parse_named_or_pos(call, ["id", "headline", "lane"])
        qid = unquote(d.get("id", ""))
        hl = unquote(d.get("headline", ""))
        if not qid.startswith("var_") or not hl:
            continue
        lane = d.get("lane", "CENTRAL_SPLIT").split(".")[-1].strip()
        call_type = "PENALTY" if "pen" in qid else "OFFSIDE"
        items.append({
            "id": qid,
            "question": hl,
            "answer": f"{call_type} • {lane}",
            "options": [call_type, lane],
            "category": call_type,
            "extra": lane,
            "fields": {
                "id": qid,
                "headline": hl,
                "callType": call_type,
                "lane": lane,
            }
        })
    for call in extract_balanced_calls(src, "VarScenarioBlueprint"):
        d = parse_named_or_pos(call, ["id", "callType", "headline", "lane", "preferredPenaltyCase"])
        qid = unquote(d.get("id", ""))
        hl = unquote(d.get("headline", ""))
        if not qid or not hl or any(x["id"] == qid for x in items):
            continue
        ct = d.get("callType", "OFFSIDE_CHECK").split(".")[-1].strip()
        lane = d.get("lane", "CENTRAL_SPLIT").split(".")[-1].strip()
        pcase = d.get("preferredPenaltyCase", "").split(".")[-1].strip()
        items.append({
            "id": qid,
            "question": hl,
            "answer": f"{ct} • {lane}" + (f" • {pcase}" if pcase and pcase != "null" else ""),
            "options": [ct, lane],
            "category": ct,
            "extra": pcase if pcase != "null" else "",
            "fields": {
                "id": qid,
                "headline": hl,
                "callType": "PENALTY" if "PENALTY" in ct else "OFFSIDE",
                "lane": lane,
                "penaltyCase": pcase if pcase != "null" else "",
            }
        })
    return items


def parse_stepcards():
    items = []
    sc_path = ASSETS_DIR / "stepcards.json"
    if not sc_path.exists():
        return items
    raw = json.loads(sc_path.read_text(encoding="utf-8"))
    cards = raw if isinstance(raw, list) else raw.get("cards", raw.get("players", []))
    for c in cards:
        cid = str(c.get("id", ""))
        name = str(c.get("name", "")).strip()
        if not cid or not name:
            continue
        club = str(c.get("club", ""))
        league = str(c.get("league", ""))
        nat = str(c.get("nationality", ""))
        pos = str(c.get("position", ""))
        ovr = c.get("ovr", c.get("overall", 75))
        items.append({
            "id": cid,
            "question": f"{name} ({pos} • OVR {ovr})",
            "answer": f"{club} • {league} • {nat}",
            "options": [f"OVR {ovr}", club, league, nat],
            "category": league,
            "extra": f"PAC {c.get('pace',0)} SHO {c.get('shooting',0)} PAS {c.get('passing',0)} DRI {c.get('dribbling',0)} DEF {c.get('defending',0)} PHY {c.get('physical',0)}",
            "fields": {
                "id": cid,
                "name": name,
                "club": club,
                "league": league,
                "nationality": nat,
                "position": pos,
                "ovr": ovr,
            }
        })
    return items


def main():
    catalog = {
        "player": parse_players(),
        "stadium": parse_stadiums(),
        "career": parse_career(),
        "number": parse_shirt_numbers(),
        "missing_xi": parse_missing_xi(),
        "transfer": parse_transfers(),
        "impostor": parse_impostor(),
        "top_5": parse_top5(),
        "score": parse_scores(),
        "find_imposter": parse_find_imposter(),
        "road_to_final": parse_road_to_final(),
        "step_shootout": parse_shootout(),
        "step_gauntlet": parse_gauntlet(),
        "step_var": parse_var(),
        "step_cards": parse_stepcards(),
    }
    OUT_FILE.parent.mkdir(parents=True, exist_ok=True)
    OUT_FILE.write_text(json.dumps(catalog, ensure_ascii=False, indent=1), encoding="utf-8")
    total = 0
    for k, v in catalog.items():
        print(f"  {k:16s}: {len(v)} items")
        total += len(v)
    print(f"TOTAL EXPORTED: {total} items -> {OUT_FILE}")


if __name__ == "__main__":
    main()
