# Structura prezentării — Streets of Sibiu (13 ianuarie 2027)

**De aprobat de echipă (pasul P4).** 21 de slide-uri. După aprobare, fișierul `.pptx` se generează din această structură (P5). Ce e între `[[ ]]` trebuie completat de voi.

- Durată țintă: **~15 minute + 3 minute demo + întrebări** `[[confirmați durata primită]]`
- Limbă: **germană** (decis 2026-12-21; structura de mai jos e scrisă în română, slide-urile sunt în germană). Aspect: fundal închis (#15121c), fonturile jocului (Montserrat pentru titluri, Open Sans pentru text), capturi din joc.
- Fiecare slide are o singură idee, scrisă ca titlu-propoziție. Detaliile stau în notițele vorbitorului.

## Actul 1 — Jocul

### 1. Titlu
- **Titlu:** Streets of Sibiu — de la un joc Godot la o aplicație Android, construită împreună cu un agent AI
- **Conținut:** `[[membrii echipei]]` · `[[facultatea / materia]]` · `[[profesorul]]` · 13 ianuarie 2027
- **Imagine:** `media/menu_crt.png` pe tot fundalul, întunecată
- **Notițe:** Cine suntem, ce vom arăta: jocul, cum l-am mutat pe Android, cum am folosit AI-ul și ce am învățat.

### 2. Streets of Sibiu e un roguelite cu vedere de sus, pe străzile Sibiului
- **Conținut:** 8 niveluri generate din camere desenate de mână · șobolani, porumbei, hoți, infractori, fantome, canale · boss final King Rotta · arme, dash, parry, recompense după fiecare cameră
- **Imagine:** `media/combat.png` mare + `media/boss.png` mic
- **Notițe:** Bucla de joc în 2 propoziții: intri, cureți camera, alegi o recompensă, mergi mai departe; la nivelul 8 te bați cu King Rotta.

### 3. Cum arată jocul de la un capăt la altul
- **Imagine:** `figures/scene_flow.png`
- **Notițe:** Meniu → tutorial → nivelul n → recompense → ieșire → … → boss → YOU WIN; moarte → Retry.

## Actul 2 — De la Godot la Android

### 4. Am pornit de la jocul nostru din Godot 4.6
- **Conținut:** `[[perioada: început – 22.02.2026]]` · 42 de scripturi GDScript (2 490 de linii) · 57 de scene · 20 de camere · 53 de imagini, 16 sunete · rulează doar pe PC, cu tastatură și mouse
- **Imagine:** captura meniului din Godot (`tools/godot-reference/results/ui_screens/menu.png`)
- **Notițe:** `[[2–3 propoziții despre cum ați făcut jocul original: cine, ce a făcut fiecare]]`

### 5. Obiectivul: același joc, nativ pe Android, cu controale tactile
- **Conținut:** Kotlin + libGDX (Android Studio) · comportament identic cu originalul, verificat, nu „pare la fel” · controale pe ecran: joystick, țintire cu degetul, butoane · livrări la fiecare 2 săptămâni
- **Notițe:** `[[de ce portare în Kotlin/libGDX și nu export direct din Godot: cerința materiei?]]`

### 6. Primul pas a fost un audit, nu cod
- **Conținut:** agentul AI a citit tot proiectul și a scris un plan de ~14 000 de cuvinte · 19 bug-uri găsite în original · 18 comportamente ascunse ale motorului Godot · 9 decizii pentru echipă (controale, ecran, fonturi, bug-uri) · 14 faze
- **Notițe:** Exemplu de bug găsit: Medium Dash lăsa jucătorul invulnerabil până la camera următoare. Am decis să-l reparăm; celelalte au rămas ca în original.

### 7. Aplicația are 4 module, iar logica jocului nu depinde de grafică
- **Imagine:** `figures/architecture.png`
- **Notițe:** `:logic` e Kotlin pur, deci se testează pe calculator fără telefon; `:core` desenează; `:app` e Android; `:desktop` e doar pentru testare.

## Actul 3 — Cum am folosit AI-ul

### 8. Am lucrat cu Claude Code, un agent AI care lucrează direct în proiect
- **Conținut:** citește și scrie fișiere, rulează build-uri, teste, emulatorul și jocul original din Godot, face commit-uri · echipa dă direcția, decide și testează pe telefon · 22+ sesiuni și numărul de commit-uri (luate automat din `data/metrics.json` la generare)
- **Notițe:** Diferența față de un chatbot: nu copiem cod din chat; agentul lucrează în repository și își verifică singur munca.

### 9. Fiecare sesiune a urmat aceeași buclă
- **Imagine:** `figures/ai_loop.png`
- **Notițe:** Planul, statusul și jurnalul sunt „memoria” proiectului; de aceea prompturile pot fi scurte.

### 10. Prompturile au fost scurte; contextul era în documente
- **Conținut (3–4 exemple reale, din `data/prompts.md`):**
  - „Fix the Medium Dash, init git, and continue with Phase 0. I have to deliver something each 2 weeks…” → plan cu livrări, jurnal
  - „continue, walking is more important than the retro effect” → livrarea D1
  - „nu reușesc să trec dintr-un nivel în altul.” → simulare pe 2 956 de camere, cauza găsită, reparat în aceeași oră
  - „continuă cu G4” → benchmark + test de 30 de minute → scurgere de memorie găsită și reparată
- **Notițe:** Cele mai valoroase prompturi au fost rapoartele de pe telefon.

### 11. Echipa a decis; AI-ul a executat și a verificat
- **Conținut (două coloane):** *Echipa:* ce bug-uri păstrăm, controalele, fonturile, ritmul livrărilor, testarea pe telefon, cheia de semnare · *Agentul AI:* audit, plan, cod, teste, comparații cu originalul, documentație, investigarea bug-urilor
- **Notițe:** Agentul a pus întrebări la fiecare decizie care nu era a lui.

### 12. Am verificat fidelitatea cu date din jocul original, nu din ochi
- **Conținut:** Godot 4.6.1 rulat local cu 10 sonde · traiectoria de mers identică până la 0,01 px · 34 din 40 de imagini de camere identice pixel cu pixel · 10 000 de niveluri generate fără erori · 36 de diferențe inevitabile, toate documentate
- **Imagine:** meniul Godot vs. meniul Android, unul lângă altul
- **Notițe:** Restul de 6 imagini diferă doar prin texeli mutați cu un pixel.

### 13. Fiecare etapă a adăugat teste automate
- **Imagine:** `figures/tests_growth.png`
- **Notițe:** 166 de teste, toate trec; ele ne-au lăsat să schimbăm cod fără frică.

## Actul 4 — Parcursul și rezultatele

### 14. Calendarul: plan vs. realitate
- **Imagine:** `figures/gantt.png`
- **Notițe:** Munca s-a făcut în 6 zile intense, nu uniform; D3 a ieșit odată cu D2, D4 cu o săptămână întârziere, D4 și D5 comasate. `[[adăugați perioada Godot când o avem]]`

### 15. Telefonul și testele lungi au găsit ce testele scurte nu vedeau
- **Conținut (tabel scurt):** țintirea inversată pe verticală · butoane ieșite din ecran · blocat între niveluri · scurgere de memorie după multe rulări (găsită de testul de 30 de minute) → toate explicate și reparate
- **Imagini:** `media/exit_room.png`, `media/inventory_tooltip.png`
- **Notițe:** Fiecare a devenit un test sau o regulă nouă.

### 16. Rezultatul în cifre
- **Conținut (5 cifre mari):** 8 035 de linii Kotlin · 166 de teste · 0,2 ms de logică pe cadru în cea mai grea cameră (măsurat pe calculator) · 30 de minute fără nicio cădere (emulator) · `[[FPS de pe telefon, din secțiunea N a listei]]` · APK semnat de 12 MB
- **Notițe:** Cifrele vin din `data/metrics.json` și din testele de performanță.

### 17. Validare: `[[N]]` testeri au jucat versiunea beta și au lăsat feedback
- **Conținut:** cum am distribuit-o (pagina beta, cod QR, fără Play Store) · câte persoane, ce telefoane · nota medie pe categorii (controale, dificultate, grafică, performanță) · top 3 lucruri lăudate, top 3 probleme · ce am reparat din feedback până la prezentare
- **Imagine:** graficul notelor din formular (generat din răspunsuri) + codul QR al paginii beta
- **Notițe:** Feedback-ul vine din formularul deschis direct din joc, care completează singur versiunea și modelul telefonului.

### 18. Ce urmează: funcționalități și îmbunătățiri
- **Conținut (trei coloane):**
  - *Joc:* salvarea progresului și a setărilor (originalul nu are niciuna) · niveluri, inamici și boși noi · dificultate reglabilă · clasament și realizări
  - *Experiență pe telefon:* controale reconfigurabile (poziție, mărime) · vibrații la lovituri · suport pentru gamepad · traducere RO/EN · opțiuni de accesibilitate (contrast, butoane mai mari)
  - *Platformă și calitate:* publicare pe Google Play (testare internă → producție, politică de confidențialitate) · raportare automată a căderilor · versiune iOS (libGDX o permite) · profilare grafică pe telefoane slabe
- **Notițe:** Lista e prioritizată după feedback-ul testerilor `[[actualizați după beta]]`; câteva bug-uri ale originalului păstrate intenționat (de ex. buff-ul fantomei fără efect) pot fi reparate într-o versiune „remasterizată”.

### 19. Demo live
- **Conținut:** telefonul conectat la proiector `[[cum: cablu / scrcpy / cameră]]` · video de rezervă
- **Notițe:** Ordinea demo-ului = lista din `VIDEO_SHOTLIST.md`.

### 20. Ce am învățat
- **Conținut:** un plan și un jurnal scrise fac AI-ul util pe termen lung · verificarea automată față de original prinde greșelile AI-ului · testarea pe dispozitiv real rămâne treaba oamenilor · deciziile rămân ale echipei
- **Notițe:** Limite: agentul nu poate atinge telefonul; emulatorul nu arată performanța reală.

### 21. Întrebări
- **Imagine:** `media/win.png` estompat
- **Conținut:** mulțumim · link GitHub `[[dacă vreți să-l arătați]]`

## Slide-uri de rezervă (pentru întrebări)

- A. Lista completă a prompturilor (`data/prompts.md`)
- B. Greșelile AI-ului și cum au fost prinse (`data/ai_workflow.md`)
- C. Bug-urile originalului: ce am păstrat, ce am reparat
- D. Performanța: benchmark și testul de memorie înainte/după reparație
- E. Cum se instalează și se rulează (release APK, scurtături de test)
