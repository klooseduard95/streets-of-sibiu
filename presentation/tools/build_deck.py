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
FOOTER = "Streets of Sibiu · prezentarea finală · 13.01.2027"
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


def md_table(path, header_startswith):
    lines = path.read_text(encoding="utf-8").splitlines()
    start = next(i for i, l in enumerate(lines) if l.startswith("| " + header_startswith))
    rows = []
    for line in lines[start + 2:]:
        if not line.startswith("|"):
            break
        rows.append([c.strip() for c in line.strip("|").split(" | ")])
    return rows


def clean(text):
    text = re.sub(r"`([^`]*)`", r"\1", re.sub(r"\*\*([^*]*)\*\*", r"\1", text))
    return re.sub(r"^\((exact|rezumat)[^)]*\)\s*", "", text)


m = metrics
orig = m["original"]
totals = m["port_totals"]
tests = m["tests"]["tests"]
commits = m["git"]["commits"]
sessions = len(m["sessions"])
days = m["git"]["working_days"]

s = new_slide("Cine suntem și ce vom arăta: jocul, cum l-am mutat pe Android, cum am folosit AI-ul și ce am învățat. [[Cine prezintă ce parte]].", footer=False)
s.shapes.add_picture(str(MEDIA / "menu_crt.png"), 0, 0, W, H)
overlay(s, 0.9)
textbox(s, MARGIN, Inches(2.55), Inches(11.5), Inches(0.4), "PROIECT · PREZENTAREA FINALĂ", size=14, color=ACCENT, bold=True)
textbox(s, MARGIN, Inches(3.0), Inches(12), Inches(1.2), "Streets of Sibiu", size=60, font=TITLE_FONT)
textbox(s, MARGIN, Inches(4.2), Inches(11.5), Inches(1.0), "De la un joc Godot la o aplicație Android, construită împreună cu un agent AI", size=24, color=TEXT)
textbox(s, MARGIN, Inches(5.45), Inches(11.5), Inches(1.4), ["[[Membrii echipei]]", "[[Facultatea / materia]] · coordonator: [[profesorul]]", "13 ianuarie 2027"], size=18, color=MUTED, spacing=4)

s = new_slide("Bucla de joc în două propoziții: intri într-o cameră, o cureți de inamici, alegi o recompensă și mergi mai departe. Nivelurile se generează la întâmplare din camere desenate de mână; la nivelul 8 te bați cu King Rotta.",
              "Actul 1 · Jocul", "Streets of Sibiu e un roguelite cu vedere de sus, pe străzile Sibiului")
textbox(s, MARGIN, Inches(1.9), Inches(5.3), Inches(2.9), [
    "8 niveluri generate la întâmplare",
    "Șobolani, porumbei, hoți, fantome, canale",
    "Boss final: King Rotta, în două faze",
    "Arme, dash, parry, recompense",
    "Joystick stânga, țintire cu degetul",
], size=18, bullets=True, spacing=8)
picture(s, MEDIA / "combat.png", Inches(6.2), Inches(1.85), w=Inches(6.5), border=True)
picture(s, MEDIA / "boss.png", MARGIN, Inches(4.85), w=Inches(3.6), border=True)
textbox(s, MARGIN + Inches(3.8), Inches(5.7), Inches(1.7), Inches(0.9), ["King Rotta,", "boss-ul final"], size=13, color=MUTED, spacing=0)

figure_slide(FIG / "scene_flow.png", "Meniu → tutorial → nivelul n → recompense → ieșire → … → boss → YOU WIN; dacă mori, Retry pornește o rulare nouă. Fluxul e identic cu originalul; pe telefon se adaugă butonul Back și pauza automată.")

s = new_slide("[[2–3 propoziții despre cum ați făcut jocul original: cine, ce a făcut fiecare, cât a durat.]] Jocul rula doar pe PC, cu tastatură și mouse.",
              "Actul 2 · De la Godot la Android", "Am pornit de la jocul nostru din Godot 4.6")
for i, (value, label) in enumerate([
    (str(orig["gd_files"]), f"scripturi GDScript ({num(orig['gd_lines'])} de linii)"),
    (str(orig["scenes"]), "scene"),
    (str(m["rooms_converted"]), "camere desenate de mână"),
    (str(orig["assets"].get(".png", 0)), f"imagini și {orig['assets'].get('.mp3', 0)} sunete"),
]):
    stat(s, MARGIN + (i % 2) * Inches(2.85), Inches(1.95) + (i // 2) * Inches(1.75), Inches(2.65), Inches(1.55), value, label)
textbox(s, MARGIN, Inches(5.6), Inches(5.6), Inches(0.9), ["Perioada: [[început]] – 22.02.2026 (ultimul commit)", "Doar PC: tastatură și mouse"], size=15, color=MUTED, spacing=4)
picture(s, ROOT / "tools/godot-reference/results/ui_screens/menu.png", Inches(6.6), Inches(1.95), w=Inches(6.1), border=True)
textbox(s, Inches(6.6), Inches(5.45), Inches(6.1), Inches(0.4), "Meniul original, randat de Godot 4.6.1", size=12, color=MUTED, align=PP_ALIGN.CENTER)

s = new_slide("[[De ce portare în Kotlin/libGDX și nu export direct din Godot: cerința materiei?]] Ținta a fost comportament identic, verificat cu date, nu „pare la fel”.",
              "Actul 2 · De la Godot la Android", "Obiectivul: același joc, nativ pe Android, cu controale tactile")
card(s, MARGIN, Inches(1.95), Inches(3.85), Inches(4.4), "Tehnologie", ["Kotlin + libGDX", "Android Studio, Gradle", "minSdk 23, țintă Android 17"], accent=AI)
card(s, MARGIN + Inches(4.1), Inches(1.95), Inches(3.85), Inches(4.4), "Fidelitate", ["Același comportament ca originalul", "Verificat cu date înregistrate din Godot", "Fiecare diferență inevitabilă e documentată"], accent=ACCENT)
card(s, MARGIN + Inches(8.2), Inches(1.95), Inches(3.85), Inches(4.4), "Ritm", ["Livrare la fiecare 2 săptămâni", "Testare pe telefon real (moto g15)", "De ce portare: [[motivul]]"], accent=TEAM)

s = new_slide("Exemplu de bug găsit la audit: Medium Dash lăsa jucătorul invulnerabil până la camera următoare. Am decis să-l reparăm; celelalte bug-uri au rămas ca în original, ca jocul să fie același.",
              "Actul 2 · De la Godot la Android", "Primul pas a fost un audit, nu cod")
for i, (value, label, color) in enumerate([
    ("~14 000", "cuvinte în planul de migrare", TEXT),
    (str(m["registers"]["original_bugs_found"]), "bug-uri găsite în jocul original", TEAM),
    (str(m["registers"]["engine_behaviours_found"]), "comportamente ascunse ale motorului Godot", AI),
    ("9", "decizii puse echipei (controale, ecran, fonturi, bug-uri)", ACCENT),
]):
    stat(s, MARGIN + i * Inches(3.05), Inches(2.0), Inches(2.85), Inches(2.1), value, label, color)
textbox(s, MARGIN, Inches(4.5), Inches(12), Inches(1.8), [
    "Agentul a citit toate scripturile, scenele și resursele și a decodat formatul binar al hărților din cele 21 de camere",
    "Rezultat: 14 faze de lucru, fiecare cu criterii de acceptare clare",
], size=17, color=MUTED, bullets=True)

figure_slide(FIG / "architecture.png", ":logic e Kotlin pur, fără grafică, deci se testează pe calculator, fără telefon. :core desenează și gestionează ecranele; :app e lansatorul Android; :desktop e doar pentru dezvoltare și capturi automate.")

s = new_slide("Diferența față de un chatbot: nu am copiat cod din chat. Agentul lucrează direct în repository, rulează build-uri, teste, emulatorul și jocul original din Godot și își verifică singur munca.",
              "Actul 3 · Cum am folosit AI-ul", "Am lucrat cu Claude Code, un agent AI care lucrează direct în proiect")
card(s, MARGIN, Inches(1.95), Inches(5.9), Inches(3.4), "Ce face agentul", [
    "Citește și scrie fișiere în proiect",
    "Rulează Gradle, testele, emulatorul și Godot",
    "Compară rezultatele cu jocul original",
    "Scrie planul, statusul și jurnalul; face commit-uri",
], accent=AI, size=16)
card(s, MARGIN + Inches(6.2), Inches(1.95), Inches(5.9), Inches(3.4), "Ce face echipa", [
    "Dă direcția și prioritățile",
    "Ia deciziile (bug-uri, controale, publicare)",
    "Testează pe telefon și raportează",
    "Prezintă și răspunde de rezultat",
], accent=TEAM, size=16)
for i, (value, label) in enumerate([(str(sessions), "sesiuni de lucru"), (str(commits), "commit-uri"), (str(days), "zile de lucru intens")]):
    textbox(s, MARGIN + i * Inches(4.05), Inches(5.55), Inches(3.9), Inches(0.9), [(value, {"size": 30, "color": TEXT}), (label, {"size": 13, "color": MUTED})], font=TITLE_FONT, spacing=0)

figure_slide(FIG / "ai_loop.png", "Fiecare sesiune pornește din jurnal și se termină cu un commit. Planul, statusul și jurnalul sunt „memoria” proiectului; de aceea prompturile pot fi scurte.")

s = new_slide("Cele mai valoroase prompturi au fost rapoartele de pe telefon: o propoziție a dus la o investigație completă și la o reparație confirmată în aceeași oră.",
              "Actul 3 · Cum am folosit AI-ul", "Prompturile au fost scurte; contextul era în documente")
examples = [
    ("„Fix the Medium Dash, init git, and continue with Phase 0. I have to deliver something each 2 weeks…”", "plan cu livrări la 2 săptămâni, jurnalul proiectului"),
    ("„continue, walking is more important than the retro effect”", "livrarea D1: meniu, tutorial, mers verificat pe traseele din Godot"),
    ("„nu reușesc să trec dintr-un nivel în altul.”", "simulare pe 2 956 de camere, cauza găsită, reparat și confirmat pe telefon"),
    ("„continuă cu G4”", "benchmark + test de 30 de minute → scurgere de memorie găsită și reparată"),
]
for i, (prompt, result) in enumerate(examples):
    y = Inches(1.9) + i * Inches(1.18)
    rect(s, MARGIN, y, W - 2 * MARGIN, Inches(1.02), fill=PANEL, line=LINE)
    textbox(s, MARGIN + Inches(0.25), y + Inches(0.12), Inches(6.6), Inches(0.85), prompt, size=15, italic=True)
    textbox(s, MARGIN + Inches(7.1), y + Inches(0.12), Inches(4.85), Inches(0.85), "→ " + result, size=14, color=MUTED)

s = new_slide("Agentul a pus întrebări la fiecare decizie care nu era a lui: ce bug-uri păstrăm, ce controale folosim, unde ținem cheia de semnare, cum distribuim versiunea de test.",
              "Actul 3 · Cum am folosit AI-ul", "Echipa a decis; AI-ul a executat și a verificat")
card(s, MARGIN, Inches(1.95), Inches(5.9), Inches(4.5), "Deciziile echipei", [
    "Ce bug-uri ale originalului păstrăm sau reparăm",
    "Schema de controale tactile și ecranul",
    "Fonturile, iconița, muzica centrată",
    "Ritmul livrărilor și ce intră în fiecare",
    "Testarea pe telefon, cheia de semnare, site-ul beta",
], accent=TEAM, size=16)
card(s, MARGIN + Inches(6.2), Inches(1.95), Inches(5.9), Inches(4.5), "Munca agentului AI", [
    "Audit, plan, cod, teste",
    "Comparații automate cu jocul original",
    "Investigarea bug-urilor raportate",
    "Documentație și jurnal pentru fiecare sesiune",
    "Întrebări când o decizie nu era a lui",
], accent=AI, size=16)

s = new_slide("Restul de 6 imagini de camere diferă doar prin texeli mutați cu un pixel la poziții de jumătate de pixel; în joc camera se mișcă continuu, deci nu se vede.",
              "Actul 3 · Cum am folosit AI-ul", "Am verificat fidelitatea cu date din jocul original, nu din ochi")
textbox(s, MARGIN, Inches(1.95), Inches(5.0), Inches(4.6), [
    f"Godot 4.6.1 rulat local cu {m['godot_probes']} sonde de măsurare",
    "Traiectoria de mers identică până la 0,01 px",
    "34 din 40 de imagini de camere identice pixel cu pixel",
    "10 000 de niveluri generate pe fiecare adâncime, fără erori",
    f"{m['registers']['differences_registered']} de diferențe inevitabile, toate documentate",
], size=18, bullets=True, spacing=10)
picture(s, ROOT / "tools/godot-reference/results/ui_screens/menu.png", Inches(5.9), Inches(1.95), w=Inches(3.45), border=True)
picture(s, MEDIA / "menu.png", Inches(9.5), Inches(1.95), w=Inches(3.45), border=True)
textbox(s, Inches(5.9), Inches(4.0), Inches(3.45), Inches(0.4), "Godot (original)", size=13, color=MUTED, align=PP_ALIGN.CENTER)
textbox(s, Inches(9.5), Inches(4.0), Inches(3.45), Inches(0.4), "Android (portarea)", size=13, color=MUTED, align=PP_ALIGN.CENTER)

figure_slide(FIG / "tests_growth.png", f"{tests} de teste automate, toate trec. Ele ne-au lăsat să schimbăm cod fără frică: orice regresie apare imediat.")

figure_slide(FIG / "gantt.png", "Munca s-a făcut în câteva zile intense, nu uniform: D3 a ieșit odată cu D2, D4 cu o săptămână întârziere, iar D4 și D5 au fost comasate. [[Adăugați perioada Godot când o avem]].")

s = new_slide("Fiecare problemă a devenit un test sau o regulă nouă. Testarea pe telefon real și testele lungi au găsit lucruri pe care testele scurte și emulatorul nu le vedeau.",
              "Actul 4 · Parcursul și rezultatele", "Telefonul și testele lungi au găsit ce testele scurte nu vedeau")
table(s, MARGIN, Inches(1.95), Inches(8.1), [
    ["Problemă", "Cum a fost găsită", "Rezolvare"],
    ["Țintirea inversată pe verticală", "Prezentarea pe telefon", "Conversia coordonatelor reparată"],
    ["Butoane ieșite din ecran", "Testul echipei pe telefon", "Aranjare după zona vizibilă"],
    ["Blocat între niveluri", "Raport de pe telefon + simulare", "Ieșirea nu mai e ascunsă de obiecte"],
    ["Memoria creștea după multe rulări", "Testul de 30 de minute", "Stiluri UI refolosite, imagini eliberate"],
    ["Cădere dacă aplicația e închisă imediat", "Raportorul automat de erori", "Oprirea jocului făcută sigură"],
], [0.36, 0.32, 0.32], size=13, row_h=0.62)
picture(s, MEDIA / "exit_room.png", Inches(9.0), Inches(1.95), w=Inches(3.7), border=True)
picture(s, MEDIA / "inventory_tooltip.png", Inches(9.0), Inches(4.2), w=Inches(3.7), border=True)

s = new_slide("Cifrele vin din data/metrics.json și din testele de performanță. Timpul de logică e măsurat pe calculator; testul lung a rulat pe emulator; FPS-ul real vine de pe telefon.",
              "Actul 4 · Parcursul și rezultatele", "Rezultatul în cifre")
for i, (value, label, color) in enumerate([
    (num(totals["main_lines"]), "linii Kotlin în aplicație", TEXT),
    (str(tests), "teste automate, toate trec", AI),
    ("0,2 ms", "logică pe cadru în cea mai grea cameră (calculator)", TEXT),
    ("30 min", "de joc fără nicio cădere (emulator)", TEXT),
    ("12 MB", "APK semnat, versiunea 1.0-beta1", TEXT),
    ("[[FPS]]", "pe telefon (moto g15, secțiunea N din listă)", TEAM),
]):
    stat(s, MARGIN + (i % 3) * Inches(4.05), Inches(1.95) + (i // 3) * Inches(2.2), Inches(3.85), Inches(2.0), value, label, color)

s = new_slide("Feedback-ul vine din formularul deschis direct din joc, care completează singur versiunea și modelul telefonului. Căderile se raportează automat la următoarea pornire. [[Actualizați cu rezultatele după 8 ianuarie]].",
              "Actul 4 · Parcursul și rezultatele", "Validare: [[N]] testeri au jucat versiunea beta și au lăsat feedback")
validation = FIG / "validation.png"
if validation.exists():
    picture(s, validation, MARGIN, Inches(1.9), w=Inches(8.3), h=Inches(4.7))
else:
    card(s, MARGIN, Inches(1.95), Inches(8.3), Inches(4.5), "Cum am validat, fără Play Store", [
        "Pagina beta mobile.klooseduard.ro: descărcare, instrucțiuni, cod QR",
        "Butonul Feedback din joc deschide formularul completat cu telefonul",
        "Răspunsurile ajung într-o bază de date MySQL; mai mulți testeri simultan",
        "Căderile se trimit automat la următoarea pornire",
        "Rezultate: [[note medii, top 3 lăudate, top 3 probleme, ce am reparat]]",
    ], accent=ACCENT, size=16)
rect(s, Inches(9.35), Inches(1.95), Inches(3.35), Inches(4.5), fill=PANEL, line=LINE)
picture(s, FIG / "qr_beta.png", Inches(9.65), Inches(2.2), w=Inches(2.75))
textbox(s, Inches(9.45), Inches(5.1), Inches(3.15), Inches(1.2), ["mobile.klooseduard.ro", ("Scanează și încearcă jocul", {"size": 13, "color": MUTED})], size=16, align=PP_ALIGN.CENTER, spacing=2)

s = new_slide("Lista e prioritizată după feedback-ul testerilor [[actualizați după beta]]. Câteva bug-uri ale originalului păstrate intenționat (de exemplu buff-ul fantomei fără efect) pot fi reparate într-o versiune „remasterizată”.",
              "Actul 4 · Parcursul și rezultatele", "Ce urmează: funcționalități și îmbunătățiri")
cols = [
    ("Joc", ["Salvarea progresului și a setărilor", "Niveluri, inamici și boși noi", "Dificultate reglabilă", "Clasament și realizări"], TEAM),
    ("Experiența pe telefon", ["Controale reconfigurabile", "Vibrații la lovituri", "Suport pentru gamepad", "Traducere RO / EN", "Opțiuni de accesibilitate"], ACCENT),
    ("Platformă și calitate", ["Publicare pe Google Play", "Versiune iOS (libGDX o permite)", "Profilare grafică pe telefoane slabe", "Raportare automată extinsă"], AI),
]
for i, (heading, items, color) in enumerate(cols):
    card(s, MARGIN + i * Inches(4.05), Inches(1.95), Inches(3.85), Inches(4.5), heading, items, accent=color, size=16)

s = new_slide("Ordinea demo-ului urmează lista din VIDEO_SHOTLIST.md. Dacă proiecția nu merge, folosim videoul de rezervă. [[Cine ține telefonul, cine vorbește]].",
              "Actul 4 · Parcursul și rezultatele", "Demo live", footer=True)
picture(s, MEDIA / "combat.png", MARGIN, Inches(1.85), w=Inches(7.4), border=True)
textbox(s, Inches(8.4), Inches(1.95), Inches(4.3), Inches(4.5), [
    "Meniu și efectul CRT",
    "Luptă, recompense, inventar",
    "Pauză, ieșirea din nivel",
    "King Rotta și ecranul final",
    ("Proiecție: [[cablu / scrcpy / cameră]]", {"color": MUTED, "size": 15}),
    ("Rezervă: video de 2–3 minute", {"color": MUTED, "size": 15}),
], size=19, bullets=True, spacing=10)

s = new_slide("Limite: agentul nu poate atinge telefonul; emulatorul nu arată performanța reală; fără plan și jurnal scrise, prompturile scurte n-ar fi funcționat.",
              "Încheiere", "Ce am învățat")
lessons = [
    ("Un plan și un jurnal scrise fac AI-ul util pe termen lung", "reluăm lucrul după o lună fără să pierdem contextul"),
    ("Verificarea automată prinde greșelile AI-ului", "date din original, teste, comparații de imagini"),
    ("Testarea pe dispozitiv real rămâne treaba oamenilor", "telefonul a găsit ce emulatorul nu putea găsi"),
    ("Deciziile rămân ale echipei", "AI-ul propune și execută; noi alegem"),
]
for i, (head, detail) in enumerate(lessons):
    x = MARGIN + (i % 2) * Inches(6.1)
    y = Inches(1.95) + (i // 2) * Inches(2.25)
    rect(s, x, y, Inches(5.9), Inches(2.05), fill=PANEL, line=LINE)
    textbox(s, x + Inches(0.3), y + Inches(0.25), Inches(5.3), Inches(1.0), head, size=19, bold=True)
    textbox(s, x + Inches(0.3), y + Inches(1.2), Inches(5.3), Inches(0.7), detail, size=15, color=MUTED)

s = new_slide("Mulțumim! Întrebările frecvente au răspuns în slide-urile de rezervă de după acesta.", footer=False)
s.shapes.add_picture(str(MEDIA / "win.png"), 0, 0, W, H)
overlay(s, 0.95)
textbox(s, MARGIN, Inches(2.4), Inches(8), Inches(1.2), "Mulțumim!", size=60, font=TITLE_FONT)
textbox(s, MARGIN, Inches(3.65), Inches(8), Inches(1.4), ["Întrebări?", ("mobile.klooseduard.ro · [[link GitHub, dacă îl arătați]]", {"size": 16, "color": MUTED})], size=26, spacing=8)
picture(s, FIG / "qr_beta.png", Inches(9.6), Inches(2.3), w=Inches(2.8))

prompt_rows = md_table(DATA / "prompts.md", "#")
for part, chunk in enumerate([prompt_rows[:8], prompt_rows[8:]], start=1):
    s = new_slide("Lista completă e în presentation/data/prompts.md, cu ce a făcut agentul la fiecare.", "Rezervă A", f"Prompturile reale ({part}/2)")
    rows = [["Data", "Prompt", "Rezultat"]] + [[r[1], clean(r[2])[:170] + ("…" if len(clean(r[2])) > 170 else ""), clean(r[4])] for r in chunk]
    table(s, MARGIN, Inches(1.85), W - 2 * MARGIN, rows, [0.11, 0.57, 0.32], size=11, row_h=0.6)

mistakes = md_table(DATA / "ai_workflow.md", "Greșeală")
s = new_slide("Fiecare greșeală a fost prinsă de o verificare: comparație cu originalul, test pe telefon sau test lung.", "Rezervă B", "Greșelile AI-ului și cum au fost prinse")
table(s, MARGIN, Inches(1.85), W - 2 * MARGIN, [["Greșeală", "Cum a fost prinsă", "Lecție"]] + [[clean(c) for c in r] for r in mistakes], [0.38, 0.32, 0.30], size=11, row_h=0.52)

s = new_slide("Implicit am păstrat bug-urile originalului, ca jocul să fie același; le-am reparat doar pe cele care strică jocul.", "Rezervă C", "Bug-urile originalului: ce am păstrat, ce am reparat")
table(s, MARGIN, Inches(1.85), W - 2 * MARGIN, [
    ["Bug în original", "Efect", "Decizie"],
    ["Medium Dash nu redă vulnerabilitatea", "Jucătorul rămâne invulnerabil până la camera următoare", "Reparat"],
    ["Mai multe ecrane de moarte la lovituri repetate", "Ecrane suprapuse", "Reparat (un singur ecran)"],
    ["Obiecte partajate între rulări", "Muniția trece în rularea următoare", "Reparat (obiecte noi la Retry)"],
    ["Pauza/moartea cu indentare greșită", "Scripturile pot să nu se încarce", "Portat comportamentul intenționat"],
    ["Buff-ul fantomei trunchiat la întreg", "Buff-ul nu are efect", "Păstrat"],
    ["Poțiunea de viață refuzată la 100 HP", "Nu se poate bea peste 100 HP de bază", "Păstrat"],
    ["Dash fără upgrade", "Mini-alunecare fără control", "Păstrat"],
    ["Încetinirea poate deveni negativă", "Inamicii merg înapoi", "Păstrat"],
], [0.36, 0.40, 0.24], size=12, row_h=0.5)

s = new_slide("Benchmark: camera cu cele mai multe puncte de spawn și camera cea mai mare, cu maximul de inamici de la nivelul 8 și de trei ori mai mult; jucătorul se mută la fiecare 2 secunde ca inamicii să-și recalculeze drumul.", "Rezervă D", "Performanța: benchmark și testul de memorie")
table(s, MARGIN, Inches(1.85), Inches(6.0), [
    ["Scenariu (calculator)", "Medie", "p99"],
    ["35 de inamici", "0,21 ms", "2,8 ms"],
    ["105 inamici", "0,61 ms", "7,6 ms"],
    ["Buget la 60 FPS", "16,7 ms", ""],
], [0.55, 0.22, 0.23], size=14, row_h=0.6)
table(s, MARGIN + Inches(6.3), Inches(1.85), Inches(5.8), [
    ["Test de 30 min (emulator)", "Înainte", "După"],
    ["Memorie nativă", "57 → 78 MB", "57 MB stabil"],
    ["Stiluri UI", "creșteau", "13 fixe"],
    ["Căderi", "0", "0"],
], [0.46, 0.27, 0.27], size=14, row_h=0.6)
textbox(s, MARGIN, Inches(4.7), W - 2 * MARGIN, Inches(1.2), ["Cauza scurgerii: stiluri de interfață create la fiecare ecran nou și imagini temporare neeliberate; găsită de testul lung, reparată și verificată cu același test."], size=15, color=MUTED)

s = new_slide("Comenzile complete sunt în PHONE_CHECKLIST.md și beta-site/README.md.", "Rezervă E", "Cum se instalează și se rulează")
card(s, MARGIN, Inches(1.95), Inches(5.9), Inches(4.5), "Pentru oricine", [
    "Deschide mobile.klooseduard.ro pe Android",
    "Descarcă și instalează APK-ul",
    "Permite instalarea din surse necunoscute",
    "La Play Protect: „Instalează oricum”",
], accent=ACCENT, size=16)
card(s, MARGIN + Inches(6.2), Inches(1.95), Inches(5.9), Inches(4.5), "Pentru dezvoltare", [
    "./gradlew :app:assembleRelease (APK semnat)",
    "./gradlew test (toate testele)",
    "Scurtături: -e screen game -e level 8 …",
    "Performanță: -e perf 1, adb logcat -s SosPerf",
], accent=AI, size=15)

prs.save(OUT)
print(f"{OUT} ({counter['n']} slide-uri)")
