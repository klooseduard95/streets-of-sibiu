import csv
import json
from datetime import date, timedelta
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.dates as mdates
import matplotlib.pyplot as plt
from matplotlib import font_manager
from matplotlib.patches import FancyArrowPatch, FancyBboxPatch, Patch
from matplotlib.lines import Line2D

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "presentation" / "data"
OUT = ROOT / "presentation" / "figures"

SURFACE = "#15121c"
PANEL = "#221d2e"
TEXT = "#efefef"
TEXT_2 = "#a59fb5"
GRID = "#2e2840"
AI = "#338ced"
TEAM = "#e76624"
PLAN = "#8a849a"
TODAY = date(2026, 12, 21)

for f in ["OpenSans-SemiBold.ttf", "Montserrat-Regular.ttf"]:
    font_manager.fontManager.addfont(str(ROOT / "assets" / "fonts" / f))
plt.rcParams.update({
    "font.family": "Open Sans",
    "font.size": 13,
    "text.color": TEXT,
    "axes.labelcolor": TEXT_2,
    "xtick.color": TEXT_2,
    "ytick.color": TEXT,
    "axes.edgecolor": GRID,
    "figure.facecolor": SURFACE,
    "axes.facecolor": SURFACE,
    "savefig.facecolor": SURFACE,
})
TITLE_FONT = {"family": "Montserrat", "size": 22, "color": TEXT}


def parse(d):
    return date.fromisoformat(d) if d and d != "TBD" else None


def save(fig, name):
    OUT.mkdir(parents=True, exist_ok=True)
    fig.savefig(OUT / f"{name}.png", dpi=150)
    fig.savefig(OUT / f"{name}.svg")
    plt.close(fig)


def gantt():
    rows = list(csv.DictReader(open(DATA / "timeline.csv", encoding="utf-8")))
    godot = next((r for r in rows if r["id"] == "GODOT"), None)
    rows = [r for r in rows if r["id"] != "GODOT"]
    fig, ax = plt.subplots(figsize=(13.33, 7.5))
    fig.subplots_adjust(left=0.36, right=0.97, top=0.86, bottom=0.15)
    n = len(rows)
    one_day = timedelta(days=1)
    for i, r in enumerate(rows):
        y = n - 1 - i
        ps, pe, as_, ae = parse(r["planned_start"]), parse(r["planned_end"]), parse(r["actual_start"]), parse(r["actual_end"])
        if r["kind"] == "milestone":
            when = as_ or ps
            done = as_ is not None
            ax.scatter([when], [y], marker="D", s=110, color=AI if done else TEAM, edgecolor=SURFACE, linewidth=2, zorder=4)
            continue
        if ps and pe:
            ax.barh(y + 0.18, (pe - ps + one_day).days, left=ps, height=0.3, color="none", edgecolor=PLAN, linewidth=1.5, zorder=2)
        if as_ and ae:
            ax.barh(y - 0.12, (ae - as_ + one_day).days, left=as_, height=0.34, color=AI, edgecolor=SURFACE, linewidth=2, zorder=3)
        elif as_:
            end = pe or TODAY
            ax.barh(y - 0.12, (TODAY - as_ + one_day).days, left=as_, height=0.34, color=AI, edgecolor=SURFACE, linewidth=2, zorder=3)
            ax.barh(y - 0.12, (end - TODAY).days, left=TODAY + one_day, height=0.34, color=TEAM, edgecolor=SURFACE, linewidth=2, zorder=3)
        elif ps and pe and pe > TODAY:
            ax.barh(y - 0.12, (pe - ps + one_day).days, left=ps, height=0.34, color=TEAM, edgecolor=SURFACE, linewidth=2, zorder=3)
        if r["kind"] == "merged":
            ax.text(ps + timedelta(days=(pe - ps).days / 2), y - 0.32, "zusammengelegt", ha="center", va="center", color=TEXT_2, fontsize=11)
    ax.set_yticks(range(n))
    ax.set_yticklabels([r["task_de"] for r in reversed(rows)], fontsize=12)
    ax.set_ylim(-0.7, n - 0.3)
    ax.set_xlim(date(2026, 10, 10), date(2027, 1, 18))
    ax.xaxis.set_major_locator(mdates.WeekdayLocator(byweekday=mdates.MO, interval=2))
    ax.xaxis.set_major_formatter(mdates.DateFormatter("%d.%m"))
    ax.grid(axis="x", color=GRID, linewidth=1)
    ax.set_axisbelow(True)
    for side in ["top", "right", "left"]:
        ax.spines[side].set_visible(False)
    ax.tick_params(axis="y", length=0)
    ax.axvline(TODAY, color=TEXT_2, linewidth=1, linestyle=(0, (3, 3)), zorder=1)
    ax.text(TODAY, n - 0.35, " heute (21.12.)", color=TEXT_2, fontsize=11, va="bottom")
    fig.text(0.02, 0.94, "Gantt-Diagramm: Plan und Realität der Portierung", fontdict=TITLE_FONT)
    legend = [
        Patch(facecolor="none", edgecolor=PLAN, linewidth=1.5, label="geplant"),
        Patch(facecolor=AI, label="erledigt"),
        Patch(facecolor=TEAM, label="offen (finaler Plan)"),
        Line2D([0], [0], marker="D", color="none", markerfacecolor=TEXT_2, markersize=9, label="Präsentation / Meilenstein"),
    ]
    ax.legend(handles=legend, loc="upper left", bbox_to_anchor=(-0.55, 1.1), ncol=4, frameon=False, fontsize=12, labelcolor=TEXT)
    note = "Originalspiel in Godot: bis 22.02.2026 (letzter Commit)"
    if godot and godot["actual_start"] not in ("", "TBD"):
        note = f"Originalspiel in Godot: {parse(godot['actual_start']):%d.%m.%Y} – {parse(godot['actual_end']):%d.%m.%Y}"
    fig.text(0.02, 0.055, "Leere Balken: Plan vom 15.10.2026 (D1–D5) und finaler Plan vom 21.12.2026 (G, P). Die Portierung entstand an 6 intensiven Arbeitstagen.", color=TEXT_2, fontsize=11)
    fig.text(0.02, 0.02, note + ".", color=TEXT_2, fontsize=11)
    save(fig, "gantt")


def box(ax, x, y, w, h, title, body="", color=PANEL, edge=GRID, title_color=TEXT, size=14):
    ax.add_patch(FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0,rounding_size=0.12", facecolor=color, edgecolor=edge, linewidth=2))
    if body:
        ax.text(x + w / 2, y + h * 0.66, title, ha="center", va="center", fontsize=size, color=title_color, fontweight="bold")
        ax.text(x + w / 2, y + h * 0.3, body, ha="center", va="center", fontsize=size - 3, color=TEXT_2, linespacing=1.4)
    else:
        ax.text(x + w / 2, y + h / 2, title, ha="center", va="center", fontsize=size, color=title_color, linespacing=1.3)


def arrow(ax, a, b, color=TEXT_2, rad=0.0, label=None, label_offset=(0, 0)):
    ax.add_patch(FancyArrowPatch(a, b, arrowstyle="-|>", mutation_scale=18, color=color, linewidth=1.8,
                                 connectionstyle=f"arc3,rad={rad}", shrinkA=4, shrinkB=4))
    if label:
        ax.text((a[0] + b[0]) / 2 + label_offset[0], (a[1] + b[1]) / 2 + label_offset[1], label, ha="center", va="center",
                fontsize=11, color=TEXT_2, backgroundcolor=SURFACE)


def canvas(title):
    fig, ax = plt.subplots(figsize=(13.33, 7.5))
    fig.subplots_adjust(0, 0, 1, 1)
    ax.set_xlim(0, 16)
    ax.set_ylim(0, 9)
    ax.axis("off")
    fig.text(0.02, 0.93, title, fontdict=TITLE_FONT)
    return fig, ax


def architecture(metrics):
    m = metrics["port_modules"]
    fig, ax = canvas("Architektur der Android-App")
    box(ax, 1.0, 6.0, 5.2, 1.5, ":app", f"Android-Starter · {m['app']['main_lines']} Zeilen\nVollbild, sichere Bereiche, Release-Signatur")
    box(ax, 7.0, 6.0, 5.2, 1.5, ":desktop", f"nur für die Entwicklung · {m['desktop']['main_lines']} Zeilen\nautomatische Screenshots, Testszenarien")
    box(ax, 2.5, 3.5, 8.2, 1.7, ":core  (libGDX)", f"{m['core']['main_lines']} Zeilen · Bildschirme, Rendering, UI, Touch-Steuerung,\nAudio, CRT-Shader, Leistungsmonitor")
    box(ax, 2.5, 0.8, 8.2, 1.9, ":logic  (reines Kotlin, ohne Grafik)",
        f"{m['logic']['main_lines']} Zeilen + {m['logic']['test_lines']} Zeilen Tests · Laufzeit wie in Godot (Timer, Tweens),\nPhysik, A*-Navigation, Spieler, Waffen, Gegner, Level, Daten",
        edge=AI, title_color=TEXT)
    box(ax, 11.6, 0.8, 4.1, 2.3, "Werkzeuge", "Python-Konverter: 20 Räume\nGodot-4.6.1-Sonden: Referenzdaten\nBildvergleich mit dem Original", size=13)
    box(ax, 11.6, 3.4, 4.1, 1.9, "assets/", "53 PNG, 16 MP3\nSchriften, Shader", size=13)
    arrow(ax, (3.6, 6.0), (5.0, 5.2))
    arrow(ax, (9.6, 6.0), (8.2, 5.2))
    arrow(ax, (6.6, 3.5), (6.6, 2.7))
    arrow(ax, (11.6, 1.9), (10.7, 1.9))
    arrow(ax, (11.6, 4.35), (10.7, 4.35))
    ax.text(0.4, 0.25, "Pfeil = „hängt ab von / nutzt“. :logic kennt libGDX nicht und wird daher auf der JVM getestet, ohne Handy.", color=TEXT_2, fontsize=11)
    save(fig, "architecture")


def ai_loop(metrics):
    fig, ax = canvas("So haben wir mit dem KI-Agenten gearbeitet: eine Sitzung")
    steps = [
        ("1. Kurzer Prompt\noder Handy-Bericht", TEAM),
        ("2. Liest Plan,\nStatus und Logbuch", AI),
        ("3. Liest den Godot-\nQuellcode", AI),
        ("4. Implementiert\nin Kotlin / libGDX", AI),
        ("5. Prüft gegen Godot:\nTests, Bilder, Emulator", AI),
        ("6. Logbuch, Status,\nCommit", AI),
        ("7. Team testet\nauf dem Handy", TEAM),
        ("8. Team entscheidet:\nbehalten / beheben / weiter", TEAM),
    ]
    import math
    cx, cy, rx, ry = 8.0, 4.2, 5.6, 2.9
    w, h = 3.3, 1.15
    pts = []
    for i, (label, color) in enumerate(steps):
        a = math.pi / 2 - i * 2 * math.pi / len(steps)
        x, y = cx + rx * math.cos(a), cy + ry * math.sin(a)
        pts.append((x, y))
        box(ax, x - w / 2, y - h / 2, w, h, label, color=PANEL, edge=color, size=12)
    for i in range(len(steps)):
        (x1, y1), (x2, y2) = pts[i], pts[(i + 1) % len(steps)]
        dx, dy = x2 - x1, y2 - y1
        d = math.hypot(dx, dy)
        sx, sy = x1 + dx / d * 1.25, y1 + dy / d * 0.75
        ex, ey = x2 - dx / d * 1.25, y2 - dy / d * 0.75
        arrow(ax, (sx, sy), (ex, ey), rad=-0.15)
    ax.text(cx, cy + 0.35, f"{len(metrics['sessions'])} Sitzungen", ha="center", fontsize=20, color=TEXT, fontweight="bold")
    ax.text(cx, cy - 0.35, "jede beginnt mit dem Logbuch\nund endet mit einem Commit", ha="center", va="center", fontsize=12, color=TEXT_2)
    legend = [Patch(facecolor=PANEL, edgecolor=TEAM, linewidth=2, label="Team"), Patch(facecolor=PANEL, edgecolor=AI, linewidth=2, label="KI-Agent")]
    ax.legend(handles=legend, loc="lower right", frameon=False, fontsize=13, labelcolor=TEXT)
    save(fig, "ai_loop")


def scene_flow():
    fig, ax = canvas("Bildschirmablauf im Spiel")
    box(ax, 0.4, 6.2, 2.6, 1.1, "Menü\n(+ CRT-Effekt)", size=13)
    box(ax, 0.4, 3.6, 2.6, 1.1, "Options\n(Lautstärke)", size=13)
    box(ax, 3.9, 6.2, 2.4, 1.1, "Tutorial", size=13)
    ax.add_patch(FancyBboxPatch((7.4, 2.4), 6.0, 5.2, boxstyle="round,pad=0,rounding_size=0.15", facecolor="none", edgecolor=AI, linewidth=2))
    ax.text(10.4, 7.2, "Level n  (1 … 8, zufällig generiert)", ha="center", fontsize=13, color=TEXT)
    box(ax, 7.8, 5.6, 2.4, 1.0, "Startraum", size=12)
    box(ax, 10.6, 5.6, 2.4, 1.0, "Kampfräume\nTüren gesperrt", size=11)
    box(ax, 10.6, 3.8, 2.4, 1.0, "Belohnungen\n(3 Karten)", size=12)
    box(ax, 7.8, 3.8, 2.4, 1.0, "Ausgang\n(Gullydeckel)", size=12)
    box(ax, 7.8, 2.7, 5.2, 0.7, "Level 8: King Rotta", size=12)
    box(ax, 14.2, 6.2, 1.6, 1.1, "Pause", size=13)
    box(ax, 14.2, 3.8, 1.6, 1.1, "YOU\nDIED", size=13)
    box(ax, 14.2, 1.3, 1.6, 1.1, "YOU\nWIN", size=13)
    arrow(ax, (3.0, 6.75), (3.9, 6.75))
    ax.text(3.45, 7.55, "Start Game", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (1.9, 6.2), (1.9, 4.7))
    arrow(ax, (1.3, 4.7), (1.3, 6.2))
    ax.text(2.05, 5.45, "Options", ha="left", va="center", fontsize=11, color=TEXT_2)
    ax.text(1.15, 5.45, "Go Back", ha="right", va="center", fontsize=11, color=TEXT_2)
    arrow(ax, (6.3, 6.75), (7.8, 6.25))
    ax.text(6.95, 6.95, "Start", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (10.2, 6.1), (10.6, 6.1))
    arrow(ax, (11.8, 5.6), (11.8, 4.8))
    ax.text(11.95, 5.2, "alle Gegner besiegt", ha="left", va="center", fontsize=11, color=TEXT_2)
    arrow(ax, (10.6, 4.3), (10.2, 4.3))
    arrow(ax, (9.0, 3.8), (9.0, 3.4))
    arrow(ax, (7.8, 4.3), (7.75, 5.9), rad=-0.7)
    ax.text(6.95, 5.1, "E:\nLevel\nn+1", ha="right", va="center", fontsize=11, color=TEXT_2)
    arrow(ax, (13.4, 6.75), (14.2, 6.75))
    ax.text(13.8, 7.5, "Back / II", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (13.4, 4.6), (14.2, 4.6))
    ax.text(13.8, 4.85, "HP 0", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (14.2, 4.05), (13.4, 4.05))
    ax.text(13.8, 3.65, "Retry", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (13.0, 2.9), (14.2, 1.85))
    ax.text(13.35, 2.0, "Boss\nbesiegt", ha="center", va="center", fontsize=11, color=TEXT_2)
    ax.text(0.4, 0.75, "Aus Pause, YOU DIED und YOU WIN führt Main Menu zurück ins Menü; Retry startet einen neuen Durchlauf ab Level 1.", color=TEXT_2, fontsize=11)
    ax.text(0.4, 0.25, "Gleicher Ablauf wie im Godot-Original; auf dem Handy kommen die Zurück-Taste (Pause) und die automatische Pause beim Verlassen der App hinzu.", color=TEXT_2, fontsize=11)
    save(fig, "scene_flow")


def tests_growth(metrics):
    points = [
        ("Phase 1\n15.10.", 5), ("Phase 2\n15.10.", 42), ("Phase 3\n15.10.", 66), ("Phase 4\n15.10.", 72), ("D1\n15.10.", 74),
        ("D2\n06.11.", 101), ("D3\n06.11.", 152), ("D4\n08.12.", 161), ("Handy\n09.12.", 165), ("Final\n21.12.", metrics["tests"]["tests"]),
    ]
    fig, ax = plt.subplots(figsize=(13.33, 7.5))
    fig.subplots_adjust(left=0.07, right=0.97, top=0.84, bottom=0.14)
    xs = range(len(points))
    ax.bar(xs, [p[1] for p in points], width=0.6, color=AI, edgecolor=SURFACE, linewidth=2, zorder=3)
    for x, (_, v) in zip(xs, points):
        if x in (0, 4, 6, 9):
            ax.text(x, v + 3, str(v), ha="center", va="bottom", color=TEXT, fontsize=13)
    ax.set_xticks(list(xs))
    ax.set_xticklabels([p[0] for p in points], fontsize=11, color=TEXT_2)
    ax.set_ylabel("automatische Tests (alle grün)")
    ax.grid(axis="y", color=GRID, linewidth=1)
    ax.set_axisbelow(True)
    for side in ["top", "right", "left"]:
        ax.spines[side].set_visible(False)
    ax.tick_params(length=0)
    fig.text(0.02, 0.92, "Automatische Tests in jeder Phase", fontdict=TITLE_FONT)
    fig.text(0.02, 0.87, "Jedes portierte Verhalten wird gegen Daten geprüft, die im Originalspiel aufgezeichnet wurden.", color=TEXT_2, fontsize=12)
    save(fig, "tests_growth")


def main():
    metrics = json.load(open(DATA / "metrics.json", encoding="utf-8"))
    gantt()
    architecture(metrics)
    ai_loop(metrics)
    scene_flow()
    tests_growth(metrics)
    print("figures written to", OUT)


if __name__ == "__main__":
    main()
