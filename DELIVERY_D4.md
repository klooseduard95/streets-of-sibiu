# Delivery 4 — phone fixes, levels, bosses, upgrades, end screens (branch `d4-fixes-and-levels`)

## Fixed after the last presentation
- **Aim on the phone:** the touch (and mouse) point was converted with the vertical axis mirrored, so shots went to the wrong place. Fixed. While the right half of the screen is held, a crosshair shows where the shots go.
- **Controls off-screen on the right:** the app targets Android 15+, where the game draws under the navigation bar and the camera cutout. DASH, PARRY, R, E and the pause button are now placed inside the visible safe area on any phone. The app hides the system bars with the current Android API and draws under the cutout.

## New in the game
- **Levels 1–8** generated like the original: spawn room → corridors → dead ends (one exit, the others hold a garbage bin), deeper levels from level 6. Doors stay locked until every enemy in the room is dead; walking into an open door fades to the next room; unused doors are blocked with traffic cones.
- **Rewards:** after a room is cleared, the upgrade window (3 cards) offers small or big upgrades; the exit room gives the level rewards (knife, bat/chainsaw, short dash, rifle, dash choice, SMG/Negev/sniper, parry choices, big upgrades), then the exit manhole appears. The garbage bin offers two consumables once.
- **New enemies:** ghost (sends orbs to other enemies), manhole (spawns rats and pigeons every 10 s), **King Rotta** on level 8 (3-orb volleys, charges, second phase at half health with 6 rats and 2×5-orb volleys).
- **End screens:** "YOU DIED" and "YOU WIN" with the player statistics, Retry and Main Menu. The pause menu now shows the real statistics.

## How to try it
- Install: `./gradlew :app:installDebug` (or Run in Android Studio) with the phone connected.
- Dev shortcuts (desktop `-Psos.…`, Android `adb shell am start -n ro.klooseduard.streetsofsibiu/.AndroidLauncher -e screen game -e …`): `level=8` starts on level 8 (boss), `room=exit` starts in the exit room with its enemies removed, `reward=big_upgrades` opens an upgrade window, plus the D3 switches `items`, `ground`, `enemies`.
- Note: the knife and other secondary weapons go into slot 3 (where Punch is). To take one, select slot 3 and press E; this is the original behaviour.

## Tests
`./gradlew :logic:test :core:test`: **161 tests, 0 failures** (9 new): level generator on 10 000 seeded levels per depth (no overlapping rooms, exactly one exit, every door linked or barricaded, room types), King Rotta volleys/charge and phase 2, manhole spawn distribution, ghost orbs, room locking, exit reward sequence.

## Checked
- Desktop screenshots: warp into the next room, upgrade window and card choice, exit-room flow (rewards → exit → next level), death screen, boss/ghost/manhole scene.
- Emulator (API 37) with a simulated tall cutout and 3-button navigation: all controls visible, touch aim shoots at the touched point, no crash in the log. The emulator settings were restored afterwards.

## Still open for 2026-12-23
CRT shader on the main menu; release APK with R8; a 30-minute session and performance check on your phone; the full level 1–8 checklist on your phone.
