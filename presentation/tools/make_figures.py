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
            ax.text(ps + timedelta(days=(pe - ps).days / 2), y - 0.22, "comasat", ha="center", va="center", color=TEXT_2, fontsize=11)
    ax.set_yticks(range(n))
    ax.set_yticklabels([r["task"] for r in reversed(rows)], fontsize=12)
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
    ax.text(TODAY, n - 0.35, " azi (21.12)", color=TEXT_2, fontsize=11, va="bottom")
    fig.text(0.02, 0.94, "Calendarul portării: plan vs. realitate", fontdict=TITLE_FONT)
    legend = [
        Patch(facecolor="none", edgecolor=PLAN, linewidth=1.5, label="planificat"),
        Patch(facecolor=AI, label="realizat"),
        Patch(facecolor=TEAM, label="de făcut (plan final)"),
        Line2D([0], [0], marker="D", color="none", markerfacecolor=TEXT_2, markersize=9, label="prezentare / reper"),
    ]
    ax.legend(handles=legend, loc="upper left", bbox_to_anchor=(-0.55, 1.1), ncol=4, frameon=False, fontsize=12, labelcolor=TEXT)
    note = "Jocul original în Godot: până la 22.02.2026 (ultimul commit)"
    if godot and godot["actual_start"] not in ("", "TBD"):
        note = f"Jocul original în Godot: {parse(godot['actual_start']):%d.%m.%Y} – {parse(godot['actual_end']):%d.%m.%Y}"
    fig.text(0.02, 0.055, "Barele goale: planul din 15.10.2026 (D1–D5) și planul final din 21.12.2026 (G, P). Munca la portare s-a făcut în 6 zile de lucru intens.", color=TEXT_2, fontsize=11)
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
    fig, ax = canvas("Arhitectura aplicației Android")
    box(ax, 1.0, 6.0, 5.2, 1.5, ":app", f"lansatorul Android · {m['app']['main_lines']} linii\necran complet, zone sigure, semnare release")
    box(ax, 7.0, 6.0, 5.2, 1.5, ":desktop", f"doar pentru dezvoltare · {m['desktop']['main_lines']} linii\ncapturi automate, scenarii de test")
    box(ax, 2.5, 3.5, 8.2, 1.7, ":core  (libGDX)", f"{m['core']['main_lines']} linii · ecrane, randare, UI, controale tactile,\naudio, shader CRT, monitor de performanță")
    box(ax, 2.5, 0.8, 8.2, 1.9, ":logic  (Kotlin pur, fără grafică)",
        f"{m['logic']['main_lines']} linii + {m['logic']['test_lines']} linii de teste · runtime ca în Godot (timere, tween-uri),\nfizică, navigare A*, jucător, arme, inamici, niveluri, date",
        edge=AI, title_color=TEXT)
    box(ax, 11.6, 0.8, 4.1, 2.3, "Unelte", "convertor Python: 20 de camere\nsonde Godot 4.6.1: date de referință\ncomparare de imagini cu originalul", size=13)
    box(ax, 11.6, 3.4, 4.1, 1.9, "assets/", "53 PNG, 16 MP3\nfonturi, shadere", size=13)
    arrow(ax, (3.6, 6.0), (5.0, 5.2))
    arrow(ax, (9.6, 6.0), (8.2, 5.2))
    arrow(ax, (6.6, 3.5), (6.6, 2.7))
    arrow(ax, (11.6, 1.9), (10.7, 1.9))
    arrow(ax, (11.6, 4.35), (10.7, 4.35))
    ax.text(0.4, 0.25, "Săgeata = „depinde de / folosește”. :logic nu știe de libGDX, de aceea se testează pe JVM, fără telefon.", color=TEXT_2, fontsize=11)
    save(fig, "architecture")


def ai_loop():
    fig, ax = canvas("Cum am lucrat cu agentul AI: o sesiune")
    steps = [
        ("1. Prompt scurt\nsau raport de pe telefon", TEAM),
        ("2. Citește planul,\nstatusul și jurnalul", AI),
        ("3. Citește sursa\nGodot originală", AI),
        ("4. Implementează\nîn Kotlin / libGDX", AI),
        ("5. Verifică față de Godot:\nteste, imagini, emulator", AI),
        ("6. Jurnal, status,\ncommit", AI),
        ("7. Echipa testează\npe telefon", TEAM),
        ("8. Echipa decide:\npăstrăm / reparăm / urmează", TEAM),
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
    ax.text(cx, cy + 0.35, "22 de sesiuni", ha="center", fontsize=20, color=TEXT, fontweight="bold")
    ax.text(cx, cy - 0.35, "fiecare pornește din jurnal\nși se termină cu un commit", ha="center", va="center", fontsize=12, color=TEXT_2)
    legend = [Patch(facecolor=PANEL, edgecolor=TEAM, linewidth=2, label="echipa"), Patch(facecolor=PANEL, edgecolor=AI, linewidth=2, label="agentul AI")]
    ax.legend(handles=legend, loc="lower right", frameon=False, fontsize=13, labelcolor=TEXT)
    save(fig, "ai_loop")


def scene_flow():
    fig, ax = canvas("Fluxul ecranelor în joc")
    box(ax, 0.4, 6.2, 2.6, 1.1, "Meniu\n(+ efect CRT)", size=13)
    box(ax, 0.4, 3.6, 2.6, 1.1, "Options\n(volum)", size=13)
    box(ax, 3.9, 6.2, 2.4, 1.1, "Tutorial", size=13)
    ax.add_patch(FancyBboxPatch((7.4, 2.4), 6.0, 5.2, boxstyle="round,pad=0,rounding_size=0.15", facecolor="none", edgecolor=AI, linewidth=2))
    ax.text(10.4, 7.2, "Nivelul n  (1 … 8, generat la întâmplare)", ha="center", fontsize=13, color=TEXT)
    box(ax, 7.8, 5.6, 2.4, 1.0, "Camera\nde start", size=12)
    box(ax, 10.6, 5.6, 2.4, 1.0, "Camere de luptă\nușile se blochează", size=11)
    box(ax, 10.6, 3.8, 2.4, 1.0, "Recompense\n(3 carduri)", size=12)
    box(ax, 7.8, 3.8, 2.4, 1.0, "Ieșire\n(capac de canal)", size=12)
    box(ax, 7.8, 2.7, 5.2, 0.7, "Nivelul 8: King Rotta", size=12)
    box(ax, 14.2, 6.2, 1.6, 1.1, "Pauză", size=13)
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
    ax.text(11.95, 5.2, "toți inamicii morți", ha="left", va="center", fontsize=11, color=TEXT_2)
    arrow(ax, (10.6, 4.3), (10.2, 4.3))
    arrow(ax, (9.0, 3.8), (9.0, 3.4))
    arrow(ax, (7.8, 4.3), (7.75, 5.9), rad=-0.7)
    ax.text(6.95, 5.1, "E:\nnivelul\nn+1", ha="right", va="center", fontsize=11, color=TEXT_2)
    arrow(ax, (13.4, 6.75), (14.2, 6.75))
    ax.text(13.8, 7.5, "Back / II", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (13.4, 4.6), (14.2, 4.6))
    ax.text(13.8, 4.85, "HP 0", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (14.2, 4.05), (13.4, 4.05))
    ax.text(13.8, 3.65, "Retry", ha="center", fontsize=11, color=TEXT_2)
    arrow(ax, (13.0, 2.9), (14.2, 1.85))
    ax.text(13.35, 2.0, "boss\nînvins", ha="center", va="center", fontsize=11, color=TEXT_2)
    ax.text(0.4, 0.75, "Din Pauză, YOU DIED și YOU WIN, butonul Main Menu duce înapoi la Meniu; Retry pornește o rulare nouă de la nivelul 1.", color=TEXT_2, fontsize=11)
    ax.text(0.4, 0.25, "Același flux ca în originalul Godot; pe telefon se adaugă butonul Back (pauză) și pauza automată la ieșirea din aplicație.", color=TEXT_2, fontsize=11)
    save(fig, "scene_flow")


def tests_growth(metrics):
    points = [
        ("Faza 1\n15.10", 5), ("Faza 2\n15.10", 42), ("Faza 3\n15.10", 66), ("Faza 4\n15.10", 72), ("D1\n15.10", 74),
        ("D2\n06.11", 101), ("D3\n06.11", 152), ("D4\n08.12", 161), ("Telefon\n09.12", 165), ("Final\n21.12", metrics["tests"]["tests"]),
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
    ax.set_ylabel("teste automate (toate trec)")
    ax.grid(axis="y", color=GRID, linewidth=1)
    ax.set_axisbelow(True)
    for side in ["top", "right", "left"]:
        ax.spines[side].set_visible(False)
    ax.tick_params(length=0)
    fig.text(0.02, 0.92, "Teste automate la fiecare etapă", fontdict=TITLE_FONT)
    fig.text(0.02, 0.87, "Fiecare comportament portat e verificat față de datele înregistrate din jocul original.", color=TEXT_2, fontsize=12)
    save(fig, "tests_growth")


def main():
    metrics = json.load(open(DATA / "metrics.json", encoding="utf-8"))
    gantt()
    architecture(metrics)
    ai_loop()
    scene_flow()
    tests_growth(metrics)
    print("figures written to", OUT)


if __name__ == "__main__":
    main()
