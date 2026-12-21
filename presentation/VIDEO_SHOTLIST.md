# Videoul de rezervă pentru prezentare (de filmat pe telefon)

Folosim videoul doar dacă demo-ul live nu merge (proiector, cablu, telefon descărcat). Durata țintă: 2–3 minute.

## Cum se filmează

1. Pe moto g15: trageți de două ori din partea de sus a ecranului → **Înregistrare ecran** (Screen record). Dacă nu apare, apăsați creionul și adăugați-o în panoul rapid.
2. Alegeți „cu sunet din dispozitiv” (muzica jocului), fără microfon.
3. Volum media la ~70 %, luminozitate maximă, modul „Nu deranja” pornit.
4. Filmați de câteva ori și păstrați cea mai bună variantă; după aceea o puteți tăia cu editorul din Google Foto.
5. Copiați fișierul în `presentation/media/demo.mp4` (nu îl puneți în git dacă trece de ~50 MB; ajunge pe stick-ul pentru prezentare).

## Scene, în ordine

| # | Scenă | Durată | Ce trebuie să se vadă |
|---|---|---|---|
| 1 | Pornire din iconiță, meniul | 10 s | Titlul, muzica |
| 2 | „Cool thingo” pornit, apoi oprit | 8 s | Efectul de televizor vechi |
| 3 | Start Game → tutorial → Start | 8 s | Tutorialul, intrarea în nivel |
| 4 | Lupta în prima cameră cu inamici | 30 s | Mers, țintire cu degetul (apare ținta), inamici care mor, ușile care se deschid |
| 5 | Fereastra de recompensă, alegerea unui card | 8 s | Cele 3 carduri |
| 6 | Trecerea prin ușă în camera următoare | 5 s | Tranziția întunecată |
| 7 | Țineți apăsat pe un slot din inventar | 4 s | Caseta cu numele și descrierea obiectului |
| 8 | Dash (după ce l-ați deblocat) | 5 s | Urma de „fantome” albastre |
| 9 | Pauză (butonul din dreapta sus) și Resume | 6 s | Statisticile jucătorului |
| 10 | Ieșirea din nivel (Exit Level) | 6 s | Capacul de canal, nivelul următor |
| 11 | Boss-ul King Rotta (pornit cu scurtătura `-e screen game -e level 8`, cu o armă bună: `-e items primary_alternative`) | 20 s | Salvele de globuri, năvala, bara lui de viață |
| 12 | Final: „YOU WIN” (scurtătura `-e screen game -e level 8 -e room exit`, alegeți cardul, mergeți pe capac, E) sau „YOU DIED” | 8 s | Ecranul final cu statistici |

Scurtăturile sunt în `PHONE_CHECKLIST.md` (secțiunea „Scurtături”). Înainte de a filma scenele 1–10, porniți jocul din iconiță, ca să arate exact ce vede un jucător.
