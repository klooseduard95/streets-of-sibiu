# Prezentarea Streets of Sibiu (13 ianuarie 2027)

- **`StreetsOfSibiu.pptx`:** prezentarea editabilă: 21 de slide-uri principale și 6 de rezervă pentru întrebări, toate cu notițe pentru vorbitor.
- **`StreetsOfSibiu.pdf`:** aceeași prezentare în PDF, cu fonturile incluse. E rezerva sigură dacă pe calculatorul de la prezentare lipsesc fonturile sau PowerPoint.
- **`OUTLINE.md`:** structura aprobată.
- **`data/`, `figures/`, `media/`:** cifrele, diagramele și capturile folosite.

## Fonturi (important pe calculatorul de la prezentare)

Prezentarea folosește fonturile jocului: **Montserrat** (titluri) și **Open Sans** (text). Instalați-le din `assets/fonts/`:
- `Montserrat-Regular.ttf`;
- `OpenSans-SemiBold.ttf`.

Instalarea se face cu dublu-clic → *Install* (Windows: clic dreapta → *Install*). Fără ele, PowerPoint pune alte fonturi și textele se pot muta. PDF-ul nu are această problemă.

## Ce trebuie completat

Textele portocalii, în cursiv, între `[[ ]]`, sunt locuri de completat. Lista e în tabelul de mai jos. Puteți scrie direct în PowerPoint. Dacă regenerați prezentarea din script, modificările făcute în PowerPoint se pierd, deci completați la final sau spuneți-ne textele, ca să intre în script.

| Slide | Ce lipsește |
|---|---|
| 1 | Membrii echipei, facultatea / materia, profesorul; în notițe: cine prezintă ce parte |
| 4 | Când a început jocul Godot; în notițe: 2–3 propoziții despre cum l-ați făcut |
| 5 | De ce o portare în Kotlin/libGDX și nu exportul din Godot |
| 14 | (notițe) perioada Godot, când o avem; atunci se actualizează și diagrama Gantt |
| 16 | FPS-ul de pe telefon (lista de verificare, secțiunea N) |
| 17 | Numărul de testeri și rezultatele formularului (după 8 ianuarie) |
| 18 | (notițe) prioritățile, după feedback |
| 19 | Cum proiectați telefonul; cine ține telefonul și cine vorbește |
| 21 | Linkul GitHub, dacă îl arătați |

## Regenerare (după schimbări de date)

Din folderul proiectului:

```
python3 presentation/tools/collect_metrics.py      # cifrele (teste, linii, commit-uri)
python3 presentation/tools/make_figures.py         # diagramele (Gantt, arhitectură, …)
python3 presentation/tools/build_deck.py           # StreetsOfSibiu.pptx
```

`build_deck.py` are nevoie de `python-pptx` (`pip3 install python-pptx`). PDF-ul se exportă din PowerPoint: *File → Save As → PDF*. Dacă există `figures/validation.png` (graficul cu rezultatele testerilor), slide-ul 17 îl folosește automat.
