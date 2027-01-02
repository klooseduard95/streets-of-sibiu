# Listă de verificare pe telefon — Streets of Sibiu (Faza 14)

Scop: înainte de prezentarea din 13 ianuarie 2027 verificăm pe telefonul echipei (moto g15) că tot jocul funcționează ca originalul din Godot. Perioada: 30 decembrie 2026 – 4 ianuarie 2027. Ce pică se repară între 5 și 9 ianuarie (pasul G6 din plan, §10.2).

## Cum se completează

- Fiecare rând are un **ID** (de exemplu `D3`). În coloana **Rezultat** scrieți `OK` sau `PICĂ`; la `PICĂ` scrieți în **Notă** ce s-a întâmplat și, dacă se poate, faceți o captură de ecran (Power + Volum jos) cu ID-ul în numele fișierului.
- Trimiteți înapoi fișierul completat (sau doar rândurile cu `PICĂ`) plus capturile.
- Dacă jocul se închide singur, rulați imediat `adb logcat -d > crash.txt` și trimiteți fișierul.

## Pregătire

1. Telefonul conectat prin USB, cu depanarea USB pornită (`adb devices` îl arată).
2. **O singură dată:** dezinstalați versiunea veche (cea de debug are altă semnătură): `adb uninstall ro.klooseduard.streetsofsibiu`.
3. Construiți și instalați versiunea de release: `./gradlew :app:assembleRelease`, apoi `adb install app/build/outputs/apk/release/app-release.apk`.
4. Testele din secțiunile A–M se fac pornind jocul **din iconiță**, fără scurtături, cu excepția rândurilor marcate „scurtătură”.

### Scurtături (doar pentru testare)

Toate pornesc direct în joc. Înainte de fiecare: `adb shell am force-stop ro.klooseduard.streetsofsibiu`. Apoi:

```
adb shell "am start -n ro.klooseduard.streetsofsibiu/.AndroidLauncher -e screen game <opțiuni>"
```

| Opțiune | Efect |
|---|---|
| `-e level 8` | începe direct la nivelul indicat (1–8) |
| `-e room exit` | începe în camera de ieșire a primului nivel, cu inamicii eliminați |
| `-e items primary_medium,primary_short` | pune arme în inventar (`primary_medium`, `primary_short`, `primary_alternative`, `primary_sniper`, `secondary_knife`, `secondary_bat`, `secondary_chainsaw`) |
| `-e ground 'consumable_health@120,0;consumable_shield@-120,0'` | pune obiecte pe jos lângă jucător (consumabile: `consumable_health`, `consumable_shield`, `consumable_speed`, `consumable_x2dmg`, `consumable_dmg_reduction`, `consumable_enemy_stun`, `consumable_ghost`, `consumable_ups_and_downs`) |
| `-e dash short` | dash deblocat: `short` sau `medium` |
| `-e parry normal` | parry deblocat: `normal`, `medium` sau `charge` |
| `-e enemies 'thief@300,0;rat@-300,0'` | inamici lângă jucător (`rat`, `pigeon`, `thief`, `criminal`, `ghost`, `marshmallow`, `king_rotta`) |
| `-e reward big_upgrades` | deschide o fereastră de recompensă |
| `-e perf 1` | scrie performanța în log la fiecare 5 s (`adb logcat -s SosPerf`) |

Scurtăturile se aplică doar primului nivel al unei rulări. După test: force-stop și pornire din iconiță, altfel Android păstrează opțiunile.

## A. Instalare și pornire

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| A1 | Instalați release-ul (Pregătire, pașii 2–3) | „Success”; iconița cu personajul apare în listă | | |
| A2 | Porniți din iconiță | Meniul apare în cel mult câteva secunde, pe tot ecranul, fără bare de sistem; muzica pornește | | |
| A3 | Prima atingere după pornire (pe „Options”) | Reacționează din prima. Dacă trebuie atins de două ori, notați | | |
| A4 | Rotiți telefonul în ambele sensuri | Jocul rămâne în modul landscape și se întoarce corect | | |

## B. Meniu, opțiuni, tutorial

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| B1 | Atingeți „Cool thingo” | Efect de televizor vechi (linii, margini întunecate, zgomot, bară care coboară); butoanele încă funcționează | | |
| B2 | Atingeți din nou „Cool thingo” | Efectul dispare | | |
| B3 | Porniți efectul, mergeți în Options, apoi „Go Back” | Meniul revine **fără** efect (ca în original) | | |
| B4 | În Options mutați pe rând Master, Music, SFX la 0 și înapoi | Volumul muzicii se schimbă imediat; la 0 nu se aude. Glisoarele se prind ușor cu degetul, din prima | | |
| B4b | Schimbați cele trei volume, închideți jocul complet (și din aplicațiile recente) și porniți-l din nou | Volumele rămân cum le-ați lăsat, și în Options, și la sunet | | |
| B5 | Start Game | Apare tutorialul peste meniu (cu efectul CRT sub el, dacă era pornit) | | |
| B6 | În tutorial atingeți „Start” | Ecran negru care se luminează, camera de start a nivelului 1, HUD (HP 100/100, Shield 0), inventar în dreapta, harta în stânga sus, Punch selectat | | |
| B7 | Lăsați meniul deschis 2–3 minute | Muzica se repetă; foarte rar (1/250 pe secundă) se aude calul — nu e eroare | | |
| B8 | Pe fiecare telefon (moto g15, Samsung S22): meniu, joc, pauză, carduri | Nicio margine neagră; butoanele și viața se văd întregi, neacoperite de colțurile rotunjite sau de cameră | | |
| B9 | Mergeți în toate colțurile camerei de start | Omul nu ajunge sub degete; în jur se vede trotuar mai închis, nu negru | | |
| B10 | Trageți joystick-ul departe într-o parte, apoi înapoi; faceți și mișcări foarte mici | Omul se întoarce repede; pornește la mișcări mici, dar stă pe loc cu degetul nemișcat | | |

## C. Controale pe ecran

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| C1 | Trageți cu degetul pe jumătatea stângă | Personajul merge în cele 8 direcții, animația urmează direcția; se oprește când ridicați degetul | | |
| C2 | Mergeți în pereți și pe lângă colțuri | Nu trece prin pereți; alunecă de-a lungul lor | | |
| C3 | Puneți degetul pe jumătatea dreaptă și trageți-l într-o direcție (joystick de țintire) | Apare al doilea joystick (portocaliu) și ținta; cât timp e împins, personajul trage/lovește în direcția lui; când lăsați degetul, se oprește. Ținta nu trece de raza armei alese (aproape la cuțit, departe la pușcă) | | |
| C4 | Rotiți joystick-ul de țintire în toate direcțiile; apoi o atingere scurtă pe dreapta | Loviturile urmează direcția joystick-ului (și pe verticală); atingerea scurtă dă un singur foc în ultima direcție (muniția scade cu 1) | | |
| C4b | Țineți joystick-ul de țintire aproape nemișcat, apoi întoarceți-l brusc; țintiți și în sus cu o pușcă | Ținta verde stă liniștită, nu tremură; la întoarcere răspunde imediat; nu iese din ecran | | |
| C5 | Mișcare și țintire în același timp (două degete) | Ambele merg simultan | | |
| C6 | Butoanele DASH, PARRY, E, R și pauza (sus-dreapta) | Toate sunt vizibile complet, nimic nu e tăiat de margine, cameră sau bara de navigare | | |
| C7 | Atingeți fiecare slot din inventar | Slotul atins devine galben (selectat) | | |
| C8 | Țineți apăsat ~0,5 s pe slotul cu Punch | Apare caseta cu „Punch / 2 Damage / 0.2s Cooldown / 1 Tile Range” în stânga slotului; dispare la ridicare; slotul selectat **nu** se schimbă | | |
| C9 | Mergeți dintr-o cameră în alta și urmăriți harta din stânga sus | Camera curentă e albă, cele vizitate albastre, punctul portocaliu e personajul, pătratul verde e ieșirea | | |

## D. Arme (scurtătură: `-e items primary_medium,primary_short` și altele pe rând)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| D1 | Medium Rifle: trageți până se golește încărcătorul | 15 gloanțe, apoi reîncărcare automată la următoarea apăsare (0,75 s); contorul de muniție se actualizează | | |
| D2 | Apăsați R cu încărcătorul pe jumătate | Reîncarcă | | |
| D3 | SMG | 30 de gloanțe, foc rapid, personajul merge puțin mai repede cu ea în mână | | |
| D4 | Negev (`primary_alternative`) | 60 de gloanțe, personajul merge mai încet cu ea în mână | | |
| D5 | Sniper (`primary_sniper`) | Un glonț, apoi reîncărcare; glonț foarte lung (traversează camera) | | |
| D6 | Knife, Bat, Chainsaw (`secondary_…`) | Lovituri de aproape; Chainsaw lovește foarte des, iar daunele cresc cât timp loviți continuu, de la 1 la cel mult 3 pe lovitură (fără critice și bonusuri) | | |
| D7 | Cu două arme principale: schimbați slotul 1 ↔ 2 | Contorul de muniție arată arma din mână | | |
| D8 | Gloanțe în perete | Dispar la perete, nu trec prin el | | |

## E. Obiecte de pe jos și consumabile (scurtătură: `-e ground '…'`)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| E1 | Mergeți lângă un obiect | Sub personaj apare „Pick up …” | | |
| E2 | Apăsați E | Obiectul intră în primul slot liber de tipul lui; o armă se și selectează | | |
| E3 | Cu sloturile de arme principale pline, mergeți la altă armă principală și apăsați E | Arma din slotul selectat se schimbă cu cea de jos („Switch with …”) | | |
| E4 | O armă secundară (Knife) pe jos, apăsați E | Intră în slotul 3, în locul lui Punch, oricare slot e selectat (diferența D29) | | |
| E5 | Health Potion cu HP sub maxim (și peste 100, dacă maximul e mai mare): selectați slotul, apoi atingeți dreapta | +40 HP, sunet de băutură, slotul se golește. La HP maxim nu se consumă | | |
| E6 | Shield | +150 Shield în HUD, personajul merge mai încet 10 s | | |
| E6b | Atingeți de două ori slotul unui consumabil | Prima atingere îl selectează (HUD neschimbat), a doua îl folosește, golește slotul și revine la ultima armă ținută | | |
| E6c | Selectați un consumabil și folosiți-l din dreapta, ținând degetul apăsat | Revine la ultima armă; arma nu trage până nu ridicați degetul și apăsați din nou | | |
| E7 | Speed, Rage, Armor, Stun Grenade, Ghost, Adrenaline | Efectul din descriere pe durata indicată (Stun: inamicii stau 6 s și jucătorul pierde 20 HP; Ghost: nu primiți daune 5 s) | | |

## F. Dash (scurtătură: `-e dash short`, apoi `medium`)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| F1 | Fără dash deblocat, apăsați DASH | O alunecare scurtă de ~40 px (ca în original) | | |
| F2 | Short: mergeți și apăsați DASH | Teleport scurt pe direcția de mers, apoi alunecare; personajul se colorează albastru; o urmă de „fantome”; nu primește daune în timpul alunecării; 1 s pauză până la următorul | | |
| F3 | Medium | Ca Short, cu pauză de 0,5 s și +2 muniție la arma din mână | | |
| F3b | Medium cu o poțiune selectată | Alunecare normală; după ea personajul primește din nou daune | | |

## G. Parry (scurtătură: `-e parry normal`, `medium`, `charge` și `-e enemies 'thief@300,0'`)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| G1 | Fără parry deblocat, apăsați PARRY | Nu se întâmplă nimic (ca în original) | | |
| G2 | Normal: PARRY chiar când lovește inamicul | Clipire verde, nicio daună; 1 s până la următorul | | |
| G3 | Medium („Reload”) | Clipire galbenă, primește muniție | | |
| G3b | Medium cu o poțiune selectată, apoi lăsați inamicul să lovească după parry | Clipire galbenă; după parry personajul primește din nou daune | | |
| G4 | Charge: PARRY, stați pe loc 1 s și lăsați inamicul să lovească | Nicio daună, apoi personajul e foarte rapid 2 s și lovește mult mai tare 0,5 s | | |

## H. Inamici (scurtătură: `-e enemies '…'`)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| H1 | Șobolan, porumbel | Vă văd de aproape și vin după voi; ocolesc pereții | | |
| H2 | Thief, Criminal | Thief trage gloanțe de la distanță; Criminal lovește de aproape cu o tăietură care înaintează; ambele vă iau HP; bara de viață de deasupra lor scade când îi loviți | | |
| H3 | Ghost (`-e enemies 'ghost@400,0;thief@550,0;rat@300,150'`) | Trimite globuri către ceilalți inamici; cei atinși primesc o aură gri și lovesc cu 30% mai tare; aura dispare la câteva secunde după ce omorâți fantoma | | |
| H4 | Canalul (`marshmallow`) | Scoate 1–3 șobolani sau porumbei la început și apoi la fiecare 10 s | | |
| H5 | Omorâți un inamic | Dispare; când toți inamicii din cameră au murit, ușile se deschid | | |

## I. Camere și niveluri (rulare normală, din iconiță)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| I1 | Cât timp sunt inamici în cameră, mergeți spre o ușă | Nu puteți ieși | | |
| I2 | După ce camera e curată, intrați pe o ușă | Ecranul se întunecă scurt și apăreți în camera următoare | | |
| I3 | Ușile fără cameră în spate | Blocate cu conuri | | |
| I4 | Camera de ieșire, după recompense | Apare capacul de canal cu „Exit Level”; E duce la nivelul următor (camera de start) | | |
| I5 | O cameră fără ieșire (fundătură) | Are un tomberon; E deschide o singură dată o alegere între 2 consumabile | | |
| I6 | Treceți prin nivelurile 1 → 8 | Fiecare nivel e diferit; de la nivelul 6 sunt mai multe camere; nimeni nu rămâne blocat | | |

## J. Recompense (ferestre cu 3 carduri)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| J1 | Curățați o cameră | După ~1 s apare fereastra cu carduri; jocul stă pe pauză | | |
| J2 | Alegeți un card | Fereastra se închide; efectul se vede în statistici (pauză) sau în inventar | | |
| J3 | Ieșirea nivelurilor 1–7 | Recompensele nivelului, apoi un upgrade mare: 1 Knife; 2 Bat sau Chainsaw + dash scurt; 3 Basic rifle; 4 Medium Dash; 5 SMG, Negev sau Sniper + parry normal; 6 alegerea parry-ului; 7 încă un upgrade mare | | |

## K. Boss — King Rotta (scurtătură: `-e level 8`)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| K1 | Intrați în camera bossului | Cele 3 globuri apar pe un cerc în jurul lui King Rotta, cu lumină roșie, așteaptă aproape o secundă și abia apoi pleacă; uneori dă năvală spre voi. Ferindu-vă, se pot evita | | |
| K2 | Coborâți-i viața sub jumătate | Faza 2: apar 6 șobolani și două valuri: 5 globuri, apoi 4, cu un gol în locul în care stați. Greu, dar se poate câștiga (notați câte încercări) | | |
| K3 | Omorâți-l | Apare ieșirea; după ea, ecranul „YOU WIN” cu statistici | | |

## L. Pauză, moarte, câștig

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| L1 | Butonul de pauză | Totul se oprește; apar statisticile reale; Resume continuă | | |
| L2 | Butonul Back al telefonului (sau gestul de înapoi) în joc | Pune pauză; încă o dată reia | | |
| L3 | Din pauză: Options și înapoi, apoi Main Menu | Merg; Main Menu duce la meniu | | |
| L4 | Muriți | „YOU DIED” cu statistici; un singur ecran, chiar dacă mai sunteți lovit | | |
| L5 | Retry | Rulare nouă de la nivelul 1, cu Punch în slotul 3 și inventarul gol în rest | | |
| L6 | La nivelul 2 sau mai sus: pauză, „Save & Quit”, apoi „Continue” în meniu | Același nivel, de la început, cu viața, armele și upgrade-urile de la intrarea în nivel | | |
| L7 | La nivelul 2 sau mai sus: închideți jocul din Recents, redeschideți-l | „Continue - Level N” în meniu; continuă ca la L6 | | |
| L8 | Muriți și închideți imediat jocul | Nu mai apare „Continue” | | |
| L9 | Cu o rundă salvată: „Start Game” | Cere confirmare; „Cancel” păstrează runda, „New game” o șterge | | |
| L10 | După boss: „Keep going”, apoi pauză | Apar și „Finish run” (ecranul cu scorul), și „Save & Quit” | | |

## M. Viața aplicației pe Android

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| M1 | În timpul unui nivel apăsați Home, apoi reveniți | Jocul e pe pauză, nimic nu s-a stricat; muzica reia | | |
| M2 | Blocați ecranul în joc, deblocați | La fel ca M1 | | |
| M3 | Primiți un apel sau o notificare în joc (sau deschideți altă aplicație din Recents) | La fel ca M1 | | |
| M4 | Jucați 30 de minute fără oprire | Nu se închide; telefonul se încălzește moderat; notați dacă devine sacadat | | |

## N. Performanță (cu `-e perf 1`, într-o cameră plină)

| ID | Pași | Rezultat așteptat | Rezultat | Notă |
|---|---|---|---|---|
| N1 | Porniți cu `-e perf 1 -e enemies 'thief@300,0;thief@-300,0;criminal@0,250;criminal@0,-250;rat@400,100;rat@-400,-100;pigeon@200,200;pigeon@-200,-200;ghost@500,0;thief@-500,0'` și jucați 1 minut, apoi rulați `adb logcat -d -s SosPerf > perf.txt` | Trimiteți `perf.txt`. Ținta: `fps` aproape de 60, `slow` mic | | |
| N2 | La fel, într-un nivel normal (fără `enemies`), 2 minute | Trimiteți `perf.txt` | | |
