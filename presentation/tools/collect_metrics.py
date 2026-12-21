import json
import re
import subprocess
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ORIGINAL = ROOT / "2026-Game_of_the_year-main" / "newgame"
OUT = ROOT / "presentation" / "data"


def lines(path):
    with open(path, encoding="utf-8", errors="replace") as f:
        return sum(1 for _ in f)


def code_files(base, suffixes):
    return [p for p in base.rglob("*") if p.is_file() and p.suffix in suffixes and "/build/" not in str(p)]


def module_stats(module):
    main = code_files(ROOT / module / "src" / "main", {".kt"}) if (ROOT / module / "src" / "main").exists() else []
    test = code_files(ROOT / module / "src" / "test", {".kt"}) if (ROOT / module / "src" / "test").exists() else []
    return {
        "main_files": len(main), "main_lines": sum(lines(p) for p in main),
        "test_files": len(test), "test_lines": sum(lines(p) for p in test),
    }


def test_results():
    total = failures = 0
    for xml in list((ROOT / "logic" / "build").rglob("TEST-*.xml")) + list((ROOT / "core" / "build").rglob("TEST-*.xml")):
        m = re.search(r'tests="(\d+)" skipped="\d+" failures="(\d+)" errors="(\d+)"', xml.read_text(encoding="utf-8"))
        if m:
            total += int(m.group(1))
            failures += int(m.group(2)) + int(m.group(3))
    return {"tests": total, "failures": failures}


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, check=True).stdout


def original_stats():
    gd = code_files(ORIGINAL, {".gd"})
    assets = Counter(p.suffix.lower() for p in ORIGINAL.rglob("*") if p.is_file() and p.suffix.lower() in {".png", ".mp3", ".wav", ".ogg"})
    return {
        "gd_files": len(gd), "gd_lines": sum(lines(p) for p in gd),
        "scenes": len(code_files(ORIGINAL, {".tscn"})), "resources": len(code_files(ORIGINAL, {".tres"})),
        "shaders": len(code_files(ORIGINAL, {".gdshader"})),
        "assets": dict(assets),
        "last_commit": "2026-02-22",
    }


def register_counts():
    status = (ROOT / "MIGRATION_STATUS.md").read_text(encoding="utf-8")
    plan = (ROOT / "MIGRATION_PLAN.md").read_text(encoding="utf-8")
    rows = re.findall(r"^\| (D-?[A-Z]?\d+) \|", status, re.M)
    return {
        "differences_registered": len(set(rows)),
        "original_bugs_found": len(set(re.findall(r"^\| (B\d+) \|", plan, re.M))),
        "engine_behaviours_found": len(set(re.findall(r"^\| (E\d+) \|", plan, re.M))),
        "verification_items": len(set(re.findall(r"^\| (V\d+) \|", plan, re.M))),
    }


def commits():
    out = git("log", "--reverse", "--date=short", "--format=%ad\t%h\t%s", "--all")
    rows = [line.split("\t", 2) for line in out.splitlines() if line]
    days = Counter(r[0] for r in rows)
    return rows, days


def sessions():
    log = (ROOT / "MIGRATION_LOG.md").read_text(encoding="utf-8")
    found = re.findall(r"^## (?:(\d{4}-\d{2}-\d{2}) — Session (\d+)|Session (\d+) — (\d{4}-\d{2}-\d{2}))[:\s—]*(.*)$", log, re.M)
    result = {}
    for a_date, a_num, b_num, b_date, title in found:
        number = int(a_num or b_num)
        result.setdefault(number, {"session": number, "date": a_date or b_date, "title": title.strip(" —:")})
    return [result[k] for k in sorted(result)]


def docs():
    names = ["MIGRATION_PLAN.md", "MIGRATION_STATUS.md", "MIGRATION_LOG.md", "PHONE_CHECKLIST.md",
             "DELIVERY_D1.md", "DELIVERY_D2.md", "DELIVERY_D3.md", "DELIVERY_D4.md"]
    return {n: {"lines": lines(ROOT / n), "words": len((ROOT / n).read_text(encoding="utf-8").split())} for n in names if (ROOT / n).exists()}


def main():
    rows, days = commits()
    modules = {m: module_stats(m) for m in ["logic", "core", "app", "desktop"]}
    tools = code_files(ROOT / "tools", {".py", ".gd", ".sh"})
    tools = [p for p in tools if "engine-source" not in str(p) and "project-copy" not in str(p) and "/engine/" not in str(p)]
    data = {
        "original": original_stats(),
        "port_modules": modules,
        "port_totals": {
            "main_lines": sum(m["main_lines"] for m in modules.values()),
            "test_lines": sum(m["test_lines"] for m in modules.values()),
            "kotlin_files": sum(m["main_files"] + m["test_files"] for m in modules.values()),
            "tool_files": len(tools), "tool_lines": sum(lines(p) for p in tools),
            "shaders": len(code_files(ROOT / "assets" / "shaders", {".frag", ".vert"})),
        },
        "tests": test_results(),
        "git": {"commits": len(rows), "working_days": len(days), "commits_per_day": dict(sorted(days.items()))},
        "sessions": sessions(),
        "registers": register_counts(),
        "rooms_converted": len(re.findall(r"^\s+id = \"", (ROOT / "logic/src/main/kotlin/ro/klooseduard/streetsofsibiu/logic/data/rooms/GeneratedRooms.kt").read_text(encoding="utf-8"), re.M)),
        "godot_probes": len(list((ROOT / "tools" / "godot-reference" / "probes").glob("*"))),
        "docs": docs(),
    }
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "metrics.json").write_text(json.dumps(data, indent=2, ensure_ascii=False), encoding="utf-8")
    with open(OUT / "commits.tsv", "w", encoding="utf-8") as f:
        f.write("date\thash\tmessage\n")
        for r in rows:
            f.write("\t".join(r) + "\n")
    json.dump(data, sys.stdout, indent=2, ensure_ascii=False)


if __name__ == "__main__":
    main()
