# Cum am lucrat cu AI-ul — fapte pentru prezentare

Agentul AI a lucrat direct în proiect, în terminal: a citit fișiere, a scris cod, a rulat Gradle, teste, emulatorul Android și o copie a jocului original în Godot, a făcut commit-uri. Echipa a dat direcția, a luat deciziile și a testat pe telefon.

## Bucla de lucru (o sesiune)

1. **Context:** agentul citește la început `MIGRATION_LOG.md` (secțiunea HANDOFF), `MIGRATION_STATUS.md` și planul.
2. **Prompt scurt** de la echipă: „continue with Phase 3”, „continuă cu G4” sau un raport de pe telefon.
3. **Ramură git nouă** din `main`.
4. **Citește sursa originală** (scriptul `.gd`, scena `.tscn`, sursa motorului Godot) înainte să porteze un comportament.
5. **Implementează** în Kotlin/libGDX, fără comentarii în cod (cererea echipei).
6. **Verifică** față de original: teste unitare, „date de referință” înregistrate din Godot, comparații de imagini, rulare pe emulator cu capturi de ecran.
7. **Notează** în jurnal ce s-a cerut, ce s-a făcut, ce a mers prost și ce rămâne; actualizează statusul și registrul diferențelor.
8. **Commit** (fără nicio mențiune a unealtei AI); push doar când echipa cere.
9. **Echipa testează** pe telefon și raportează; raportul devine promptul următor.

## Cum s-a verificat că portarea e fidelă

- **Godot 4.6.1 instalat local**, cu o copie a jocului (originalul n-a fost modificat niciodată). 10 sonde GDScript au înregistrat comportamente exacte: traiectorii de mers și dash, ordinea evenimentelor de coliziune, rotunjiri, randări ale camerelor și ale interfeței.
- **Teste de paritate**: Kotlin trebuie să dea aceleași numere ca Godot (de exemplu traiectoria de mers până la 0,01 px).
- **Comparație pixel cu pixel** a camerelor: 34 din 40 de imagini identice, restul cu diferențe de un pixel la texturi (notat D14).
- **Simulări masive**: 10 000 de niveluri generate pe fiecare adâncime (fără suprapuneri, exact o ieșire), 2 956 de camere verificate pentru inamici blocați în pereți.
- **Teste automate**: 166 de teste, 0 eșecuri.
- **Registrul diferențelor** (36 de rânduri): tot ce diferă inevitabil de original e scris, cu motivul.

## Ce a decis echipa (nu AI-ul)

- Păstrarea sau repararea celor 19 bug-uri găsite în original (de ex. Medium Dash lăsa jucătorul invulnerabil pentru totdeauna: reparat; poțiunea de viață refuzată peste 100 HP: păstrat).
- Muzica centrată în loc de deplasată spre stânga; fonturile; iconița aplicației.
- Ritmul: livrări la 2 săptămâni; ce intră în fiecare livrare.
- Testarea reală pe telefon (moto g15) și raportarea problemelor.
- Unde se păstrează cheia de semnare a aplicației.

## Greșeli ale AI-ului și cum au fost prinse

| Greșeală | Cum a fost prinsă | Lecție |
|---|---|---|
| Textul tutorialului transcris fără un rând gol | Comparația cu randarea din Godot | Verificare automată față de original, nu din memorie |
| Numere afișate cu virgulă („1,00X”) din cauza limbii Mac-ului | Comparația cu textul din Godot | `Locale.ROOT` peste tot |
| Țintirea pe telefon inversată pe verticală | Prezentarea din 9 decembrie / testul echipei pe telefon | Emulatorul nu prinde tot: testare pe dispozitiv real |
| Butoanele ieșeau din ecran pe telefon | Testul echipei pe telefon | Aranjare relativă la zona vizibilă, nu coordonate fixe |
| Recompensa cădea pe ieșire și jucătorul rămânea blocat | Raport de pe telefon, apoi simulare | Scenarii reale de joc, nu doar teste pe bucăți |
| Opțiunile de test se aplicau la fiecare nivel | Raport de pe telefon | Comutatoarele de dezvoltare au nevoie de teste și ele |
| Benchmark nerealist (inamicii nu vedeau jucătorul) | Agentul a numărat câți inamici se mișcă de fapt | Măsurătorile trebuie validate și ele |
| Scurgere de memorie nativă (stiluri UI și pixmap-uri) | Testul de 30 de minute | Testele lungi găsesc ce testele scurte nu văd |

## Ce a mers bine

- **Viteză**: portarea a 2 490 de linii GDScript și 57 de scene în ~8 000 de linii Kotlin plus ~3 600 de linii de teste, în 6 zile de lucru efectiv (15 oct, 20 oct, 6 nov, 8–9 dec, 21 dec).
- **Fidelitate măsurabilă**: date de referință din Godot în loc de „pare la fel”.
- **Continuitate**: jurnalul și memoria au permis reluarea după pauze de o lună (7 nov – 7 dec) fără pierdere de context.

## Limite

- Agentul nu poate atinge telefonul echipei: verificarea finală e umană.
- Emulatorul randează software: performanța reală se măsoară doar pe telefon.
- Fără un plan și un jurnal scrise, prompturile scurte n-ar fi funcționat.
