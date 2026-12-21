import json
import re
from pathlib import Path

from lxml import etree
from PIL import Image
from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import MSO_ANCHOR, PP_ALIGN
from pptx.oxml.ns import qn
from pptx.util import Emu, Inches, Pt

ROOT = Path(__file__).resolve().parents[2]
DECK = ROOT / "presentation"
MEDIA = DECK / "media"
FIG = DECK / "figures"
DATA = DECK / "data"
OUT = DECK / "StreetsOfSibiu.pptx"

SURFACE = RGBColor(0x15, 0x12, 0x1C)
PANEL = RGBColor(0x22, 0x1D, 0x2E)
LINE = RGBColor(0x3A, 0x31, 0x50)
TEXT = RGBColor(0xEF, 0xEF, 0xEF)
MUTED = RGBColor(0xA5, 0x9F, 0xB5)
AI = RGBColor(0x33, 0x8C, 0xED)
TEAM = RGBColor(0xE7, 0x66, 0x24)
ACCENT = RGBColor(0x9C, 0x7B, 0xFF)
TITLE_FONT = "Montserrat"
BODY_FONT = "Open Sans"
W, H = Inches(13.333), Inches(7.5)
MARGIN = Inches(0.6)
FOOTER = "Streets of Sibiu · Abschlusspräsentation · 13.01.2027"
PLACEHOLDER = re.compile(r"(\[\[.*?\]\])")

metrics = json.loads((DATA / "metrics.json").read_text(encoding="utf-8"))
prs = Presentation()
prs.slide_width, prs.slide_height = W, H
BLANK = prs.slide_layouts[6]
counter = {"n": 0}


def num(value):
    return f"{value:,}".replace(",", " ")


def runs(paragraph, text, size, color, font, bold=False, italic=False):
    for part in PLACEHOLDER.split(text):
        if not part:
            continue
        run = paragraph.add_run()
        run.text = part
        is_placeholder = PLACEHOLDER.fullmatch(part) is not None
        run.font.size = Pt(size)
        run.font.name = font
        run.font.bold = bold
        run.font.italic = italic or is_placeholder
        run.font.color.rgb = TEAM if is_placeholder else color


def bullet(paragraph, level=0):
    ppr = paragraph._p.get_or_add_pPr()
    indent = 0.32 + level * 0.3
    ppr.set("marL", str(Inches(indent)))
    ppr.set("indent", str(-Inches(0.26)))
    for tag in ("a:buNone", "a:buChar", "a:buAutoNum"):
        for old in ppr.findall(qn(tag)):
            ppr.remove(old)
    color = etree.SubElement(ppr, qn("a:buClr"))
    etree.SubElement(color, qn("a:srgbClr")).set("val", "9C7BFF")
    char = etree.SubElement(ppr, qn("a:buChar"))
    char.set("char", "•" if level == 0 else "–")


def textbox(slide, x, y, w, h, lines, size=18, color=TEXT, font=BODY_FONT, bold=False, align=PP_ALIGN.LEFT,
            anchor=MSO_ANCHOR.TOP, bullets=False, spacing=6, italic=False):
    box = slide.shapes.add_textbox(x, y, w, h)
    frame = box.text_frame
    frame.word_wrap = True
    frame.vertical_anchor = anchor
    frame.margin_left = frame.margin_right = Inches(0.05)
    frame.margin_top = frame.margin_bottom = Inches(0.03)
    if isinstance(lines, str):
        lines = [lines]
    for i, line in enumerate(lines):
        p = frame.paragraphs[0] if i == 0 else frame.add_paragraph()
        p.alignment = align
        p.space_after = Pt(spacing)
        level = 0
        line_color, line_size, line_bold = color, size, bold
        if isinstance(line, tuple):
            line, style = line
            level = style.get("level", 0)
            line_color = style.get("color", color)
            line_size = style.get("size", size)
            line_bold = style.get("bold", bold)
        if bullets:
            bullet(p, level)
        runs(p, line, line_size - (2 if level else 0), line_color, font, line_bold, italic)
    return box


def rect(slide, x, y, w, h, fill=PANEL, line=None, radius=True, alpha=None):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE if radius else MSO_SHAPE.RECTANGLE, x, y, w, h)
    if radius:
        shape.adjustments[0] = 0.06
    shape.fill.solid()
    shape.fill.fore_color.rgb = fill
    if alpha is not None:
        srgb = shape.fill._xPr.find(qn("a:solidFill")).find(qn("a:srgbClr"))
        etree.SubElement(srgb, qn("a:alpha")).set("val", str(int(alpha * 100000)))
    if line is None:
        shape.line.fill.background()
    else:
        shape.line.color.rgb = line
        shape.line.width = Pt(1.5)
    shape.shadow.inherit = False
    shape.text_frame.text = ""
    return shape


def picture(slide, path, x, y, w=None, h=None, border=False):
    with Image.open(path) as im:
        iw, ih = im.size
    if w is not None and h is not None:
        scale = min(w / iw, h / ih)
        pw, ph = int(iw * scale), int(ih * scale)
        x, y = x + (w - pw) // 2, y + (h - ph) // 2
    elif w is not None:
        pw, ph = w, int(w * ih / iw)
    else:
        pw, ph = int(h * iw / ih), h
    pic = slide.shapes.add_picture(str(path), x, y, pw, ph)
    if border:
        pic.line.color.rgb = LINE
        pic.line.width = Pt(1)
    return pic


def new_slide(notes, kicker=None, title=None, footer=True):
    counter["n"] += 1
    slide = prs.slides.add_slide(BLANK)
    slide.background.fill.solid()
    slide.background.fill.fore_color.rgb = SURFACE
    if kicker:
        textbox(slide, MARGIN, Inches(0.35), Inches(11), Inches(0.35), kicker.upper(), size=12, color=ACCENT, bold=True)
    if title:
        textbox(slide, MARGIN, Inches(0.68), W - 2 * MARGIN, Inches(1.0), title, size=30, font=TITLE_FONT)
    if footer:
        textbox(slide, MARGIN, H - Inches(0.45), Inches(8), Inches(0.3), FOOTER, size=10, color=MUTED)
        textbox(slide, W - MARGIN - Inches(1), H - Inches(0.45), Inches(1), Inches(0.3), str(counter["n"]), size=10, color=MUTED, align=PP_ALIGN.RIGHT)
    slide.notes_slide.notes_text_frame.text = notes
    return slide


def figure_slide(path, notes):
    slide = new_slide(notes, footer=False)
    slide.shapes.add_picture(str(path), 0, 0, W, H)
    return slide


def stat(slide, x, y, w, h, value, label, color=TEXT):
    rect(slide, x, y, w, h, fill=PANEL, line=LINE)
    textbox(slide, x + Inches(0.2), y + Inches(0.18), w - Inches(0.4), Inches(0.8), value, size=34, color=color, font=TITLE_FONT)
    textbox(slide, x + Inches(0.2), y + Inches(0.98), w - Inches(0.4), h - Inches(1.05), label, size=13, color=MUTED)


def card(slide, x, y, w, h, heading, lines, accent=ACCENT, size=15):
    rect(slide, x, y, w, h, fill=PANEL, line=LINE)
    bar = rect(slide, x, y, Inches(0.08), h, fill=accent, radius=False)
    textbox(slide, x + Inches(0.3), y + Inches(0.2), w - Inches(0.5), Inches(0.5), heading, size=size + 3, bold=True)
    textbox(slide, x + Inches(0.3), y + Inches(0.75), w - Inches(0.5), h - Inches(0.9), lines, size=size, color=MUTED, bullets=True, spacing=5)
    return bar


def table(slide, x, y, w, rows, widths, size=12, header_size=12, row_h=0.42):
    shape = slide.shapes.add_table(len(rows), len(rows[0]), x, y, w, Inches(row_h * len(rows)))
    tbl = shape.table
    tbl_pr = shape._element.graphic.graphicData.tbl.tblPr
    for attr in ("firstRow", "bandRow"):
        tbl_pr.set(attr, "0")
    style = tbl_pr.find(qn("a:tableStyleId"))
    if style is not None:
        style.text = "{5940675A-B579-460E-94D1-54222C63F5DA}"
    for i, width in enumerate(widths):
        tbl.columns[i].width = int(w * width)
    for r, row in enumerate(rows):
        for c, value in enumerate(row):
            cell = tbl.cell(r, c)
            cell.fill.solid()
            cell.fill.fore_color.rgb = PANEL if r == 0 else (SURFACE if r % 2 else RGBColor(0x1B, 0x17, 0x24))
            cell.margin_left = cell.margin_right = Inches(0.08)
            cell.margin_top = cell.margin_bottom = Inches(0.04)
            frame = cell.text_frame
            frame.word_wrap = True
            frame.paragraphs[0].text = ""
            runs(frame.paragraphs[0], value, header_size if r == 0 else size, MUTED if r == 0 else TEXT, BODY_FONT, bold=r == 0)
    return shape


def overlay(slide, alpha):
    rect(slide, 0, 0, W, H, fill=SURFACE, radius=False, alpha=alpha)


m = metrics
orig = m["original"]
totals = m["port_totals"]
tests = m["tests"]["tests"]
commits = m["git"]["commits"]
sessions = len(m["sessions"])
days = m["git"]["working_days"]

s = new_slide("Wer wir sind und was wir zeigen: das Spiel, die Portierung auf Android, den Einsatz von KI und was wir gelernt haben. [[Wer präsentiert welchen Teil]].", footer=False)
s.shapes.add_picture(str(MEDIA / "menu_crt.png"), 0, 0, W, H)
overlay(s, 0.9)
textbox(s, MARGIN, Inches(2.55), Inches(11.5), Inches(0.4), "PROJEKT · ABSCHLUSSPRÄSENTATION", size=14, color=ACCENT, bold=True)
textbox(s, MARGIN, Inches(3.0), Inches(12), Inches(1.2), "Streets of Sibiu", size=60, font=TITLE_FONT)
textbox(s, MARGIN, Inches(4.2), Inches(11.8), Inches(1.0), "Vom Godot-Spiel zur Android-App – entwickelt gemeinsam mit einem KI-Agenten", size=24, color=TEXT)
textbox(s, MARGIN, Inches(5.45), Inches(11.5), Inches(1.4), ["[[Teammitglieder]]", "[[Fakultät / Fach]] · Betreuung: [[Dozent/in]]", "13. Januar 2027"], size=18, color=MUTED, spacing=4)

s = new_slide("Der Spielablauf in zwei Sätzen: Man betritt einen Raum, besiegt alle Gegner, wählt eine Belohnung und zieht weiter. Die Level werden zufällig aus handgezeichneten Räumen erzeugt; in Level 8 wartet King Rotta.",
              "Teil 1 · Das Spiel", "Streets of Sibiu ist ein Roguelite aus der Vogelperspektive – in den Straßen von Sibiu")
textbox(s, MARGIN, Inches(1.9), Inches(5.3), Inches(2.9), [
    "8 zufällig generierte Level",
    "Ratten, Tauben, Diebe, Geister, Gullys",
    "Endboss: King Rotta, zwei Phasen",
    "Waffen, Dash, Parry, Belohnungen",
    "Joystick links, Zielen mit dem Finger",
], size=18, bullets=True, spacing=8)
picture(s, MEDIA / "combat.png", Inches(6.2), Inches(1.85), w=Inches(6.5), border=True)
picture(s, MEDIA / "boss.png", MARGIN, Inches(4.85), w=Inches(3.6), border=True)
textbox(s, MARGIN + Inches(3.8), Inches(5.7), Inches(1.7), Inches(0.9), ["King Rotta,", "der Endboss"], size=13, color=MUTED, spacing=0)

figure_slide(FIG / "scene_flow.png", "Menü → Tutorial → Level n → Belohnungen → Ausgang → … → Boss → YOU WIN; wer stirbt, startet mit Retry einen neuen Durchlauf. Der Ablauf ist identisch mit dem Original; auf dem Handy kommen die Zurück-Taste und die automatische Pause hinzu.")

s = new_slide("[[2–3 Sätze zur Entstehung des Originals: wer hat was gemacht, wie lange.]] Das Spiel lief nur auf dem PC, mit Tastatur und Maus.",
              "Teil 2 · Von Godot zu Android", "Ausgangspunkt war unser eigenes Spiel in Godot 4.6")
for i, (value, label) in enumerate([
    (str(orig["gd_files"]), f"GDScript-Skripte ({num(orig['gd_lines'])} Zeilen)"),
    (str(orig["scenes"]), "Szenen"),
    (str(m["rooms_converted"]), "handgezeichnete Räume"),
    (str(orig["assets"].get(".png", 0)), f"Bilder und {orig['assets'].get('.mp3', 0)} Sounds"),
]):
    stat(s, MARGIN + (i % 2) * Inches(2.85), Inches(1.95) + (i // 2) * Inches(1.75), Inches(2.65), Inches(1.55), value, label)
textbox(s, MARGIN, Inches(5.6), Inches(5.6), Inches(0.9), ["Zeitraum: [[Beginn]] – 22.02.2026 (letzter Commit)", "Nur PC: Tastatur und Maus"], size=15, color=MUTED, spacing=4)
picture(s, ROOT / "tools/godot-reference/results/ui_screens/menu.png", Inches(6.6), Inches(1.95), w=Inches(6.1), border=True)
textbox(s, Inches(6.6), Inches(5.45), Inches(6.1), Inches(0.4), "Originalmenü, gerendert von Godot 4.6.1", size=12, color=MUTED, align=PP_ALIGN.CENTER)

s = new_slide("[[Warum eine Portierung nach Kotlin/libGDX und kein direkter Export aus Godot: Vorgabe des Fachs?]] Ziel war identisches Verhalten, belegt durch Messdaten statt „sieht gleich aus“.",
              "Teil 2 · Von Godot zu Android", "Das Ziel: dasselbe Spiel, nativ auf Android, mit Touch-Steuerung")
card(s, MARGIN, Inches(1.95), Inches(3.85), Inches(4.4), "Technik", ["Kotlin + libGDX", "Android Studio, Gradle", "minSdk 23, Ziel Android 17"], accent=AI)
card(s, MARGIN + Inches(4.1), Inches(1.95), Inches(3.85), Inches(4.4), "Originaltreue", ["Gleiches Verhalten wie das Original", "Mit Messdaten aus Godot geprüft", "Jede unvermeidbare Abweichung dokumentiert"], accent=ACCENT)
card(s, MARGIN + Inches(8.2), Inches(1.95), Inches(3.85), Inches(4.4), "Rhythmus", ["Lieferung alle 2 Wochen", "Tests auf echtem Handy (moto g15)", "Warum Portierung: [[Grund]]"], accent=TEAM)

s = new_slide("Beispiel für einen gefundenen Fehler: Der Medium Dash machte den Spieler bis zum nächsten Raum unverwundbar. Diesen haben wir behoben; die übrigen Fehler blieben wie im Original, damit es dasselbe Spiel bleibt.",
              "Teil 2 · Von Godot zu Android", "Der erste Schritt war eine Analyse, kein Code")
for i, (value, label, color) in enumerate([
    ("~14 000", "Wörter im Migrationsplan", TEXT),
    (str(m["registers"]["original_bugs_found"]), "Fehler im Originalspiel gefunden", TEAM),
    (str(m["registers"]["engine_behaviours_found"]), "versteckte Verhaltensweisen der Godot-Engine", AI),
    ("9", "Entscheidungen für das Team (Steuerung, Bildschirm, Schriften, Fehler)", ACCENT),
]):
    stat(s, MARGIN + i * Inches(3.05), Inches(2.0), Inches(2.85), Inches(2.1), value, label, color)
textbox(s, MARGIN, Inches(4.5), Inches(12), Inches(1.8), [
    "Der Agent las alle Skripte, Szenen und Ressourcen und entschlüsselte das Binärformat der Karten aller 21 Räume",
    "Ergebnis: 14 Arbeitsphasen mit klaren Abnahmekriterien",
], size=17, color=MUTED, bullets=True)

figure_slide(FIG / "architecture.png", ":logic ist reines Kotlin ohne Grafik und lässt sich daher auf dem Rechner ohne Handy testen. :core zeichnet und verwaltet die Bildschirme; :app ist der Android-Starter; :desktop dient nur der Entwicklung und automatischen Screenshots.")

s = new_slide("Der Unterschied zu einem Chatbot: Wir haben keinen Code aus einem Chat kopiert. Der Agent arbeitet direkt im Repository, führt Builds, Tests, den Emulator und das Original in Godot aus und prüft seine Arbeit selbst.",
              "Teil 3 · Einsatz von KI", "Wir haben mit Claude Code gearbeitet – einem KI-Agenten, der direkt im Projekt arbeitet")
card(s, MARGIN, Inches(1.95), Inches(5.9), Inches(3.4), "Was der Agent macht", [
    "Liest und schreibt Dateien im Projekt",
    "Führt Gradle, Tests, Emulator und Godot aus",
    "Vergleicht Ergebnisse mit dem Original",
    "Schreibt Plan, Status und Logbuch; committet",
], accent=AI, size=16)
card(s, MARGIN + Inches(6.2), Inches(1.95), Inches(5.9), Inches(3.4), "Was das Team macht", [
    "Gibt Richtung und Prioritäten vor",
    "Trifft die Entscheidungen (Fehler, Steuerung, Veröffentlichung)",
    "Testet auf dem Handy und meldet Probleme",
    "Präsentiert und verantwortet das Ergebnis",
], accent=TEAM, size=16)
for i, (value, label) in enumerate([(str(sessions), "Arbeitssitzungen"), (str(commits), "Commits"), (str(days), "intensive Arbeitstage")]):
    textbox(s, MARGIN + i * Inches(4.05), Inches(5.55), Inches(3.9), Inches(0.9), [(value, {"size": 30, "color": TEXT}), (label, {"size": 13, "color": MUTED})], font=TITLE_FONT, spacing=0)

figure_slide(FIG / "ai_loop.png", "Jede Sitzung beginnt mit dem Logbuch und endet mit einem Commit. Plan, Status und Logbuch sind das „Gedächtnis“ des Projekts – deshalb können die Prompts kurz sein.")

s = new_slide("Die wertvollsten Prompts waren Fehlerberichte vom Handy: Ein einziger Satz führte zu einer vollständigen Untersuchung und zu einer bestätigten Korrektur innerhalb derselben Stunde. Rumänische Prompts stehen im Original, mit Übersetzung.",
              "Teil 3 · Einsatz von KI", "Die Prompts waren kurz – der Kontext stand in den Dokumenten")
examples = [
    ("„Fix the Medium Dash, init git, and continue with Phase 0. I have to deliver something each 2 weeks…“", None, "Plan mit Lieferungen alle 2 Wochen, Projekt-Logbuch"),
    ("„continue, walking is more important than the retro effect“", None, "Lieferung D1: Menü, Tutorial, Laufen – geprüft an Godot-Bewegungsdaten"),
    ("„nu reușesc să trec dintr-un nivel în altul.“", "„Ich komme nicht von einem Level ins nächste.“", "Simulation von 2 956 Räumen, Ursache gefunden, behoben, auf dem Handy bestätigt"),
    ("„continuă cu G4“", "„Weiter mit G4.“", "Benchmark + 30-Minuten-Test → Speicherleck gefunden und behoben"),
]
for i, (prompt, translation, result) in enumerate(examples):
    y = Inches(1.9) + i * Inches(1.18)
    rect(s, MARGIN, y, W - 2 * MARGIN, Inches(1.02), fill=PANEL, line=LINE)
    lines = [prompt] + ([(translation, {"size": 12, "color": MUTED})] if translation else [])
    textbox(s, MARGIN + Inches(0.25), y + Inches(0.1), Inches(6.6), Inches(0.9), lines, size=15, italic=True, spacing=2)
    textbox(s, MARGIN + Inches(7.1), y + Inches(0.12), Inches(4.85), Inches(0.85), "→ " + result, size=14, color=MUTED)

s = new_slide("Der Agent fragte bei jeder Entscheidung nach, die nicht seine war: welche Fehler wir behalten, welche Steuerung, wo der Signaturschlüssel liegt, wie die Testversion verteilt wird.",
              "Teil 3 · Einsatz von KI", "Das Team hat entschieden, die KI hat umgesetzt und geprüft")
card(s, MARGIN, Inches(1.95), Inches(5.9), Inches(4.5), "Entscheidungen des Teams", [
    "Welche Fehler des Originals bleiben oder behoben werden",
    "Touch-Steuerung und Bildschirmformat",
    "Schriften, App-Symbol, zentrierte Musik",
    "Liefertakt und Inhalt jeder Lieferung",
    "Handytests, Signaturschlüssel, Beta-Website",
], accent=TEAM, size=16)
card(s, MARGIN + Inches(6.2), Inches(1.95), Inches(5.9), Inches(4.5), "Arbeit des KI-Agenten", [
    "Analyse, Plan, Code, Tests",
    "Automatische Vergleiche mit dem Original",
    "Untersuchung gemeldeter Fehler",
    "Dokumentation und Logbuch jeder Sitzung",
    "Rückfragen, wenn die Entscheidung nicht seine war",
], accent=AI, size=16)

s = new_slide("Die übrigen 6 Raumbilder unterscheiden sich nur durch um einen Pixel verschobene Texel an Halbpixel-Positionen; im Spiel bewegt sich die Kamera ständig, daher ist das nicht sichtbar.",
              "Teil 3 · Einsatz von KI", "Originaltreue prüften wir mit Daten aus dem Original, nicht nach Augenmaß")
textbox(s, MARGIN, Inches(1.95), Inches(5.0), Inches(4.6), [
    f"Godot 4.6.1 lokal mit {m['godot_probes']} Messsonden ausgeführt",
    "Laufweg identisch bis auf 0,01 px",
    "34 von 40 Raumbildern pixelgenau identisch",
    "10 000 generierte Level pro Tiefe ohne Fehler",
    f"{m['registers']['differences_registered']} unvermeidbare Abweichungen, alle dokumentiert",
], size=18, bullets=True, spacing=10)
picture(s, ROOT / "tools/godot-reference/results/ui_screens/menu.png", Inches(5.9), Inches(1.95), w=Inches(3.45), border=True)
picture(s, MEDIA / "menu.png", Inches(9.5), Inches(1.95), w=Inches(3.45), border=True)
textbox(s, Inches(5.9), Inches(4.0), Inches(3.45), Inches(0.4), "Godot (Original)", size=13, color=MUTED, align=PP_ALIGN.CENTER)
textbox(s, Inches(9.5), Inches(4.0), Inches(3.45), Inches(0.4), "Android (Portierung)", size=13, color=MUTED, align=PP_ALIGN.CENTER)

figure_slide(FIG / "tests_growth.png", f"{tests} automatische Tests, alle grün. Sie erlauben uns, Code ohne Angst zu ändern: Jede Regression fällt sofort auf.")

figure_slide(FIG / "gantt.png", "Gantt-Diagramm: leere Balken = Plan, blau = erledigt, orange = offen. Gearbeitet wurde in wenigen intensiven Tagen, nicht gleichmäßig: D3 kam zusammen mit D2, D4 eine Woche später, D4 und D5 wurden zusammengelegt; die Präsentationsunterlagen waren früher fertig als geplant. [[Godot-Zeitraum ergänzen, sobald bekannt]].")

s = new_slide("Jedes Problem wurde zu einem neuen Test oder einer neuen Regel. Tests auf einem echten Handy und Langzeittests fanden Dinge, die kurze Tests und der Emulator nicht sahen.",
              "Teil 4 · Verlauf und Ergebnisse", "Handy und Langzeittests fanden, was kurze Tests nicht sahen")
table(s, MARGIN, Inches(1.95), Inches(8.1), [
    ["Problem", "Wie gefunden", "Lösung"],
    ["Zielen vertikal gespiegelt", "Präsentation auf dem Handy", "Koordinatenumrechnung korrigiert"],
    ["Tasten außerhalb des Bildschirms", "Handytest des Teams", "Anordnung nach sichtbarem Bereich"],
    ["Zwischen Levels festgesteckt", "Handy-Bericht + Simulation", "Ausgang nicht mehr verdeckt"],
    ["Speicher wuchs nach vielen Runden", "30-Minuten-Test", "UI-Stile wiederverwendet, Bilder freigegeben"],
    ["Absturz beim sofortigen Schließen", "Automatischer Absturzbericht", "Beenden des Spiels abgesichert"],
], [0.36, 0.32, 0.32], size=13, row_h=0.62)
picture(s, MEDIA / "exit_room.png", Inches(9.0), Inches(1.95), w=Inches(3.7), border=True)
picture(s, MEDIA / "inventory_tooltip.png", Inches(9.0), Inches(4.2), w=Inches(3.7), border=True)

s = new_slide("Die Zahlen stammen aus data/metrics.json und den Leistungstests. Die Logikzeit wurde auf dem Rechner gemessen, der Langzeittest lief im Emulator, die echten FPS kommen vom Handy.",
              "Teil 4 · Verlauf und Ergebnisse", "Das Ergebnis in Zahlen")
for i, (value, label, color) in enumerate([
    (num(totals["main_lines"]), "Zeilen Kotlin in der App", TEXT),
    (str(tests), "automatische Tests, alle grün", AI),
    ("0,2 ms", "Logik pro Frame im schwersten Raum (Rechner)", TEXT),
    ("30 min", "Spielzeit ohne Absturz (Emulator)", TEXT),
    ("12 MB", "signierte APK, Version 1.0-beta1", TEXT),
    ("[[FPS]]", "auf dem Handy (moto g15, Abschnitt N der Checkliste)", TEAM),
]):
    stat(s, MARGIN + (i % 3) * Inches(4.05), Inches(1.95) + (i // 3) * Inches(2.2), Inches(3.85), Inches(2.0), value, label, color)

s = new_slide("Das Feedback kommt aus dem Formular, das direkt aus dem Spiel geöffnet wird und Version und Handymodell selbst ausfüllt. Abstürze werden beim nächsten Start automatisch gemeldet. [[Mit den Ergebnissen nach dem 8. Januar aktualisieren]].",
              "Teil 4 · Verlauf und Ergebnisse", "Validierung: [[N]] Tester haben die Beta gespielt und Feedback gegeben")
validation = FIG / "validation.png"
if validation.exists():
    picture(s, validation, MARGIN, Inches(1.9), w=Inches(8.3), h=Inches(4.7))
else:
    card(s, MARGIN, Inches(1.95), Inches(8.3), Inches(4.5), "So haben wir ohne Play Store validiert", [
        "Beta-Seite mobile.klooseduard.ro: Download, Anleitung, QR-Code",
        "Feedback-Taste im Spiel öffnet das Formular mit den Handydaten",
        "Antworten landen in einer MySQL-Datenbank, auch von vielen gleichzeitig",
        "Abstürze werden beim nächsten Start automatisch gemeldet",
        "Ergebnisse: [[Durchschnittsnoten, Top 3 Lob, Top 3 Probleme, Korrekturen]]",
    ], accent=ACCENT, size=16)
rect(s, Inches(9.35), Inches(1.95), Inches(3.35), Inches(4.5), fill=PANEL, line=LINE)
picture(s, FIG / "qr_beta.png", Inches(9.65), Inches(2.2), w=Inches(2.75))
textbox(s, Inches(9.45), Inches(5.1), Inches(3.15), Inches(1.2), ["mobile.klooseduard.ro", ("Scannen und ausprobieren", {"size": 13, "color": MUTED})], size=16, align=PP_ALIGN.CENTER, spacing=2)

s = new_slide("Die Liste wird nach dem Feedback der Tester priorisiert [[nach der Beta aktualisieren]]. Einige bewusst übernommene Fehler des Originals (z. B. der wirkungslose Geister-Buff) könnten in einer „Remastered“-Version behoben werden.",
              "Teil 4 · Verlauf und Ergebnisse", "Wie es weitergeht: Funktionen und Verbesserungen")
cols = [
    ("Spiel", ["Fortschritt und Einstellungen speichern", "Neue Level, Gegner und Bosse", "Einstellbarer Schwierigkeitsgrad", "Bestenliste und Erfolge"], TEAM),
    ("Erlebnis auf dem Handy", ["Anpassbare Steuerung", "Vibration bei Treffern", "Gamepad-Unterstützung", "Übersetzung (RO / DE / EN)", "Barrierefreiheit"], ACCENT),
    ("Plattform und Qualität", ["Veröffentlichung bei Google Play", "iOS-Version (mit libGDX möglich)", "Grafik-Profiling auf schwachen Handys", "Erweiterte Fehlerberichte"], AI),
]
for i, (heading, items, color) in enumerate(cols):
    card(s, MARGIN + i * Inches(4.05), Inches(1.95), Inches(3.85), Inches(4.5), heading, items, accent=color, size=16)

s = new_slide("Die Reihenfolge folgt VIDEO_SHOTLIST.md. Falls die Übertragung nicht klappt, zeigen wir das Reservevideo. [[Wer hält das Handy, wer spricht]].",
              "Teil 4 · Verlauf und Ergebnisse", "Live-Demo")
picture(s, MEDIA / "combat.png", MARGIN, Inches(1.85), w=Inches(7.4), border=True)
textbox(s, Inches(8.4), Inches(1.95), Inches(4.3), Inches(4.5), [
    "Menü und CRT-Effekt",
    "Kampf, Belohnungen, Inventar",
    "Pause, Levelausgang",
    "King Rotta und Endbildschirm",
    ("Übertragung: [[Kabel / scrcpy / Kamera]]", {"color": MUTED, "size": 15}),
    ("Reserve: Video, 2–3 Minuten", {"color": MUTED, "size": 15}),
], size=19, bullets=True, spacing=10)

s = new_slide("Grenzen: Der Agent kann das Handy nicht bedienen; der Emulator zeigt nicht die echte Leistung; ohne schriftlichen Plan und Logbuch hätten kurze Prompts nicht funktioniert.",
              "Abschluss", "Was wir gelernt haben")
lessons = [
    ("Plan und Logbuch machen KI langfristig nützlich", "nach einem Monat Pause ohne Kontextverlust weitergearbeitet"),
    ("Automatische Prüfungen fangen die Fehler der KI ab", "Daten aus dem Original, Tests, Bildvergleiche"),
    ("Tests auf echten Geräten bleiben Aufgabe der Menschen", "das Handy fand, was der Emulator nicht finden konnte"),
    ("Die Entscheidungen bleiben beim Team", "die KI schlägt vor und setzt um; wir wählen"),
]
for i, (head_text, detail) in enumerate(lessons):
    x = MARGIN + (i % 2) * Inches(6.1)
    y = Inches(1.95) + (i // 2) * Inches(2.25)
    rect(s, x, y, Inches(5.9), Inches(2.05), fill=PANEL, line=LINE)
    textbox(s, x + Inches(0.3), y + Inches(0.25), Inches(5.3), Inches(1.0), head_text, size=19, bold=True)
    textbox(s, x + Inches(0.3), y + Inches(1.2), Inches(5.3), Inches(0.7), detail, size=15, color=MUTED)

s = new_slide("Vielen Dank! Antworten auf häufige Fragen stehen in den Reservefolien danach.", footer=False)
s.shapes.add_picture(str(MEDIA / "win.png"), 0, 0, W, H)
overlay(s, 0.95)
textbox(s, MARGIN, Inches(2.4), Inches(8), Inches(1.2), "Vielen Dank!", size=60, font=TITLE_FONT)
textbox(s, MARGIN, Inches(3.65), Inches(8.3), Inches(1.4), ["Fragen?", ("mobile.klooseduard.ro · [[GitHub-Link, falls gezeigt]]", {"size": 16, "color": MUTED})], size=26, spacing=8)
picture(s, FIG / "qr_beta.png", Inches(9.6), Inches(2.3), w=Inches(2.8))

prompts_de = [
    ("15.10.2026", "(Zusammenfassung) Analysiere das Godot-Projekt und schreibe den Migrationsplan; noch nichts implementieren.", "MIGRATION_PLAN.md (~14 000 Wörter), 9 Entscheidungsfragen"),
    ("15.10.2026", "„Approved, go with your recommendations and start Phase 1.“", "Projekt läuft auf Desktop und Emulator"),
    ("15.10.2026", "„Fix the Medium Dash, init git, and continue with Phase 0. I have to deliver something each 2 weeks…“", "Entscheidung D-B2, Logbuch, Plan mit 2-Wochen-Lieferungen"),
    ("15.10.2026", "„continue with Phase 3“", "20 Räume konvertiert, 24 Paritätstests"),
    ("15.10.2026", "„continue with Phase 4. … i have to deliver a first part … until wednesday morning.“", "34 von 40 Raumbildern pixelgenau identisch"),
    ("15.10.2026", "„continue, walking is more important than the retro effect“", "Lieferung D1"),
    ("20.10.2026", "(übers.) Schreib den Fortschritt für den Dozenten auf; „ich würde es vorziehen, die Kommentare aus dem Code zu entfernen“.", "Präsentation am 21. Oktober"),
    ("06.11.2026", "(Zusammenfassung) Weiter mit der nächsten Implementierung, neuer Branch von main, nach Plan.", "Lieferung D2, 101 Tests"),
    ("06.11.2026", "(Zusammenfassung) Lieferung 3 auf neuem Branch; mit den Gegnern anfangen.", "Lieferung D3, 152 Tests"),
    ("08.12.2026", "(übers.) „In 2 Wochen wollen wir die komplette App präsentieren. Wir müssen schneller werden. Wie steht es um die Planung?“", "Überarbeiteter Zeitplan"),
    ("08.12.2026", "(übers.) „… Das Zielen funktionierte nicht richtig, und die Steuerung ragte rechts aus dem Bild. Wir testen alles auf einem Android-Handy. Mach weiter.“", "Lieferung D4, 161 Tests"),
    ("09.12.2026", "(übers.) „Ich komme nicht von einem Level ins nächste.“", "Behoben, auf dem Handy bestätigt"),
    ("09.12.2026", "(übers.) „Die Reihenfolge der Level stimmt nicht, und der Start ist im falschen Bereich.“", "Behoben, auf dem Handy bestätigt"),
    ("21.12.2026", "(übers.) „Am 13. Januar präsentieren wir das ganze Projekt … PowerPoint mit dem ganzen Entwicklungsweg, KI-Einsatz, Prompts, Gantt-Diagramm. Fang Schritt für Schritt an.“", "Schritte G1–G5 am selben Tag"),
    ("21.12.2026", "(übers.) „Ja, erstelle den Schlüssel dort und mach mit G3 weiter.“", "Signierte Release-APK"),
    ("21.12.2026", "(übers.) „Weiter mit G4.“", "Natives Speicherleck gefunden und behoben"),
    ("21.12.2026", "(übers.) „Wir brauchen ein Validierungssystem: an mehrere Personen verteilen, die Feedback geben – ohne Play Store.“", "Beta-Website, Feedback-Formular, Absturzberichte"),
    ("21.12.2026", "(übers.) „Die Präsentation muss auf Deutsch sein. Wo ist das Gantt-Diagramm?“", "Folien und Diagramme auf Deutsch, Gantt-Diagramm aktualisiert"),
]
for part, chunk in enumerate([prompts_de[:9], prompts_de[9:]], start=1):
    s = new_slide("Die vollständige Liste mit Originalwortlaut steht in presentation/data/prompts.md. „(übers.)“ = aus dem Rumänischen übersetzt.", "Reserve A", f"Die echten Prompts ({part}/2)")
    table(s, MARGIN, Inches(1.85), W - 2 * MARGIN, [["Datum", "Prompt", "Ergebnis"]] + [list(r) for r in chunk], [0.11, 0.6, 0.29], size=10, header_size=11, row_h=0.46)

s = new_slide("Jeder Fehler wurde durch eine Prüfung gefunden: Vergleich mit dem Original, Handytest oder Langzeittest.", "Reserve B", "Fehler der KI und wie sie gefunden wurden")
table(s, MARGIN, Inches(1.85), W - 2 * MARGIN, [
    ["Fehler", "Wie gefunden", "Lehre"],
    ["Tutorial-Text ohne Leerzeile übertragen", "Vergleich mit dem Godot-Rendering", "Automatisch gegen das Original prüfen"],
    ["Zahlen mit Komma („1,00X“) wegen Mac-Spracheinstellung", "Vergleich mit dem Godot-Text", "Überall Locale.ROOT"],
    ["Zielen auf dem Handy vertikal gespiegelt", "Präsentation / Handytest des Teams", "Der Emulator findet nicht alles"],
    ["Tasten außerhalb des Bildschirms", "Handytest des Teams", "Anordnung am sichtbaren Bereich"],
    ["Belohnung verdeckte den Ausgang", "Handy-Bericht, dann Simulation", "Echte Spielszenarien testen"],
    ["Test-Schalter wirkten auf jedes Level", "Handy-Bericht", "Auch Entwicklerschalter brauchen Tests"],
    ["Unrealistischer Benchmark", "Agent zählte die sich bewegenden Gegner", "Messungen selbst validieren"],
    ["Natives Speicherleck", "30-Minuten-Test", "Langzeittests finden mehr"],
    ["Formular stürzte auf PHP 7.4 / ohne mbstring ab", "Prüfung der Live-Website", "In der echten Zielumgebung prüfen"],
], [0.38, 0.32, 0.30], size=11, row_h=0.47)

s = new_slide("Standardmäßig haben wir die Fehler des Originals behalten, damit es dasselbe Spiel bleibt; behoben wurden nur solche, die das Spiel kaputt machen.", "Reserve C", "Fehler des Originals: behalten oder behoben")
table(s, MARGIN, Inches(1.85), W - 2 * MARGIN, [
    ["Fehler im Original", "Wirkung", "Entscheidung"],
    ["Medium Dash setzt Verwundbarkeit nicht zurück", "Spieler bis zum nächsten Raum unverwundbar", "Behoben"],
    ["Mehrere Todesbildschirme bei weiteren Treffern", "Überlagerte Bildschirme", "Behoben (ein Bildschirm)"],
    ["Gegenstände zwischen Durchläufen geteilt", "Munition wandert in den nächsten Durchlauf", "Behoben (neu bei Retry)"],
    ["Pause/Tod mit fehlerhafter Einrückung", "Skripte laden womöglich nicht", "Beabsichtigtes Verhalten portiert"],
    ["Geister-Buff auf Ganzzahl gekürzt", "Buff ohne Wirkung", "Behalten"],
    ["Heiltrank bei 100 HP abgelehnt", "Nicht trinkbar über 100 Basis-HP", "Behalten"],
    ["Dash ohne Upgrade", "Kleines Rutschen ohne Kontrolle", "Behalten"],
    ["Verlangsamung kann negativ werden", "Gegner laufen rückwärts", "Behalten"],
], [0.36, 0.40, 0.24], size=12, row_h=0.5)

s = new_slide("Benchmark: der Raum mit den meisten Spawnpunkten und der größte Raum, mit der Höchstzahl an Gegnern aus Level 8 und dem Dreifachen; der Spieler springt alle 2 Sekunden, damit die Gegner ihre Wege neu berechnen.", "Reserve D", "Leistung: Benchmark und Speichertest")
table(s, MARGIN, Inches(1.85), Inches(6.0), [
    ["Szenario (Rechner)", "Mittel", "p99"],
    ["35 Gegner", "0,21 ms", "2,8 ms"],
    ["105 Gegner", "0,61 ms", "7,6 ms"],
    ["Budget bei 60 FPS", "16,7 ms", ""],
], [0.55, 0.22, 0.23], size=14, row_h=0.6)
table(s, MARGIN + Inches(6.3), Inches(1.85), Inches(5.8), [
    ["30-Minuten-Test (Emulator)", "Vorher", "Nachher"],
    ["Nativer Speicher", "57 → 78 MB", "57 MB stabil"],
    ["UI-Stile", "wuchsen", "13 konstant"],
    ["Abstürze", "0", "0"],
], [0.46, 0.27, 0.27], size=14, row_h=0.6)
textbox(s, MARGIN, Inches(4.7), W - 2 * MARGIN, Inches(1.2), ["Ursache des Lecks: bei jedem neuen Bildschirm erzeugte UI-Stile und nicht freigegebene temporäre Bilder; vom Langzeittest gefunden, behoben und mit demselben Test bestätigt."], size=15, color=MUTED)

s = new_slide("Die vollständigen Befehle stehen in PHONE_CHECKLIST.md und beta-site/README.md.", "Reserve E", "Installation und Ausführung")
card(s, MARGIN, Inches(1.95), Inches(5.9), Inches(4.5), "Für alle", [
    "mobile.klooseduard.ro auf Android öffnen",
    "APK herunterladen und installieren",
    "Installation aus unbekannten Quellen erlauben",
    "Bei Play Protect: „Trotzdem installieren“",
], accent=ACCENT, size=16)
card(s, MARGIN + Inches(6.2), Inches(1.95), Inches(5.9), Inches(4.5), "Für die Entwicklung", [
    "./gradlew :app:assembleRelease (signierte APK)",
    "./gradlew test (alle Tests)",
    "Abkürzungen: -e screen game -e level 8 …",
    "Leistung: -e perf 1, adb logcat -s SosPerf",
], accent=AI, size=15)

prs.save(OUT)
print(f"{OUT} ({counter['n']} Folien)")
