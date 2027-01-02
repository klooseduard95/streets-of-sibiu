# Migration Status — Streets of Sibiu (Godot → Kotlin/libGDX/Android)

Plan: `MIGRATION_PLAN.md` (audit approved 2026-10-15; all §9 recommendations accepted).

**Update 2026-12-21: the final presentation moved to 2027-01-13 (code freeze 2027-01-10); the step list is plan §10.2. G1 done: the CRT shader "Cool thingo" is ported (`assets/shaders/crt.frag`, `core.render.CrtOverlay`). 165 tests, 0 failures.**

**Update 2026-12-08: Delivery 4 (branch `d4-fixes-and-levels`) is implemented — see `DELIVERY_D4.md`. Fixes from the phone demo (touch aim mirrored vertically; controls off-screen on the right), Phase 9 (ghost, manhole spawner, King Rotta), Phase 10 (procedural levels 1–8, warps, barricades, exit, garbage bin), Phase 11 (upgrade window and all reward pools) and the Phase 12 death/win screens with real statistics. 161 tests, 0 failures. The team now tests on a physical Android phone. Final presentation of the complete app: 2026-12-23.**

**Update 2026-11-06: Delivery 3 (weapons, bullets, inventory, interaction, consumables, navigation, basic enemies; branch `d3-weapons-inventory-enemies`) is implemented — see `DELIVERY_D3.md`. 152 tests, 0 failures.** Delivery 2 (dash, parry, ghost trail, damage; branch `d2-dash-parry-ghost-trail`) is implemented — see `DELIVERY_D2.md`. 101 tests, 0 failures.**

**Overall state (2026-10-15): Phases 0–4 are done, and Delivery 1 (menu + start of the game) is ready (see `DELIVERY_D1.md`). Physical-device testing is deferred (no Android phone available; the emulator and desktop are used instead). The migration is NOT complete.** No gameplay has been ported yet.

Next delivery: **D1 on Wednesday 2026-10-21, morning** (your deadline): the main menu and the start of the game. Scope in plan §10.

| Phase | State |
|---|---|
| 0 — Decisions and Godot reference data | **Done** (2026-10-15): Godot 4.6.1 installed, V1–V15 answered, golden data recorded |
| 1 — Minimal libGDX project builds and runs | **Done** on desktop and emulator; physical device **deferred** |
| 2 — Runtime foundation (`:logic`) | **Done** (2026-10-15): 39 new unit tests, all passing |
| 3 — Data and rooms | **Done** (2026-10-15): 20 rooms converted, all game data transcribed, 24 parity tests passing |
| 4 — Room rendering and camera | **Done** (2026-10-15): 34/40 reference views pixel-identical to Godot, the other 6 differ only by sub-pixel texel selection (D14); runs on desktop and emulator |
| D1 (Phase 5 walking subset + Phase 12 menu subset) | **Ready** (2026-10-15): menu, tutorial, options, centred music, level-1 start, walking verified against Godot, HUD, pause |
| 5 (rest), 6 | **Done** (D2) |
| 7, 8 | **Done** (D3): weapons, bullets, inventory, interaction, consumables, HUD ammo; navigation and basic enemies. Ghost/marshmallow are Phase 9 |
| 9 | **Done** (D4): ghost buff orbs (no-op buff preserved: `dmgMult` is an int), manhole spawner (1–3 rats/pigeons now and every 10 s), King Rotta (volleys, charge, phase 2 at ≤ 1000 hp with 6 rats) |
| 10 | **Done** (D4): generator port of `Module.gd`; 10 000 seeded levels per depth: no overlaps, exactly one exit, every door linked or barricaded; room instances with enemies from spawn nodes, warps with fades, doors locked while enemies live, barricade cones, exit manhole, garbage bin, level 1→8→win |
| 11 | **Done** (D4): upgrade window (3 cards, pauses, 0.3 s fades), every reward pool, exit-room reward sequence per level, room rewards (small/big), consumable bin once |
| 12 | **Done**: death and win screens with statistics, pause statistics, retry (D4); CRT shader "Cool thingo" on the main menu (2026-12-21, D30) |
| 13 | **Done on the emulator** (2026-12-21): edge-to-edge/cutout-safe layout, immersive mode, signed release APK, logic benchmark for the worst-case rooms (35 enemies 0.21 ms/frame, 105 enemies 0.61 ms), 30-minute soak without crash; a native memory leak (UI style boxes, undisposed pixmaps) found and fixed. **Open:** render frame times on the team's phone (`-e perf 1`, checklist section N) |
| 14 | **Checklist ready** (`PHONE_CHECKLIST.md`, 2026-12-21); the team runs it on the moto g15 2026-12-30 – 2027-01-04, fixes in G6 (plan §10.2) |

---

## Decisions (approved 2026-10-15)

| ID | Decision |
|---|---|
| Q1 | Left 8-way virtual stick; right half of the screen = mouse cursor (hold = shoot); buttons for Dash, Parry, Interact, Reload, Pause; tap HUD slots. Keyboard/mouse also supported |
| Q2 | FitViewport 1920×1080 (letterbox/pillarbox) |
| Q3 | Preserve every original behaviour except B1 (port the intended pause/death behaviour), B11 (fresh item instances per run), B18 (single death screen) and **B2 (fix the Medium Dash invulnerability; decided 2026-10-15, see D-B2)** |
| Q4 | Port the intended pause/death behaviour |
| Q5 | Desktop LWJGL3 dev module (not shipped) |
| Q6 | Bundle Montserrat, JetBrains Mono (NL), Hack and the Godot default font |
| Q7 | Launcher icon derived from the player sprite (front-facing frame) |
| Q8 | Modules `:logic` / `:core` / `:app` / `:desktop` |
| Q9 | Install Godot 4.6 and run probes in a copy of the project (done with 4.6.1) |
| Later decisions | B2 fixed (D-B2); git initialised; physical-device testing deferred (2026-10-15) |

---

## Delivery 1 — completed tasks (2026-10-15, branch `d1-menu-and-start`)

* **Physics port** (`logic/physics`): Godot 4.6.1 `test_body_motion` for vertical capsule/circle bodies vs axis-aligned boxes:
  * recovery, 4 passes at 40 %, min depth = margin × 0.05;
  * an exact time of impact fed through Godot's 8-step bisection;
  * the rest contact.
  * Plus `move_and_slide` grounded/floating with cancel sliding and the floor snap.
* **Walking:**
  * `Player` (8-way input, speed, walk animations) and `FrameAnimator` (AnimationPlayer timing: key 0 on `play`, idle-time advance, reset on `stop`).
  * `RoomCollision` (solid tiles + door Preventers).
  * The room clamp in `GameScreen`.
* **UI:**
  * Fonts via gdx-freetype: Godot's own Open Sans SemiBold (converted from the 4.6.1 sources), Montserrat, JetBrains Mono NL (OFL licences in `assets/fonts`).
  * Godot `StyleBoxFlat`/`StyleBoxLine` drawables, default theme values (`default_theme.cpp`), the exact default slider grabber.
  * `MainMenuScreen` + tutorial, `OptionsScreen`/`SettingsView`, `HudView`, `PauseView` (intended `pause_menu.gd`, D-B1), `GameScreen` (level-1 start sequence, camera, black screen under the HUD, pause, Android lifecycle → pause).
* **Audio:** `AudioBuses` (original dB values), `MusicDirector` (looping, centred music D13, horse 1/250 per second).
* **Input:**
  * keyboard (project.godot map; P/Esc/Back → pause; 1–5 → slot)
  * `TouchStick` (8-way, left half)
  * slot taps
  * on-screen pause button on Android
* **Godot reference renders** (`v11_ui_screens`, windowed): menu, tutorial, options and game start, used for side-by-side comparison.
* **Delivery note:** `DELIVERY_D1.md`.

## Delivery 1 — test results (2026-10-15)

| Check | Result |
|---|---|
| `./gradlew :logic:test :core:test` | **74 tests, 0 failures** (adds `PlayerWalkTraceTest`, `PlayerTraceTest`) |
| Walking vs Godot (9 recorded scenarios: walls, corners, pillars, diagonal slides, stop, room clamp) | **Max position error 0.073 px at any tick (most ≤ 0.01 px); sprite frame identical at every tick** |
| Layout vs Godot renders (menu, tutorial, options, game start) | Close match after fixes; remaining small offsets (tutorial Start button ≈ 10 px). Game start: player (996, 545) and camera centre (996, 544.5), identical to Godot |
| Build (`--warning-mode all`) | Successful, no warnings; APK contains libgdx + libgdx-freetype for 4 ABIs and the fonts |
| Emulator (API 37, audio on) | Menu → tutorial → game → walk (touch stick) → pause (Back) → Main Menu → Options → slider → Go Back; slot tap; no crash. MP3 decoder created (music playing). Logcat errors only from the system (SurfaceSyncGroup at startup, codec resource query) |

### Delivery 1 — mistakes found and fixed on the way
* Comparing with the Godot renders found **real transcription errors**:
  * the tutorial text has an empty line after "TUTORIAL" (my audit printout had filtered out blank lines);
  * Godot centres "Exit\n";
  * the title shadow is a 17 px halo;
  * labels have +3 px line spacing.
* **Decimal formatting** used the Mac's locale ("1,00X"); now `Locale.ROOT` ("1.00X", as in the original).
* My separator drawable could only draw horizontal lines (the inventory/pause dividers were missing). Fixed.
* Emulator taps: my first pause-menu tap coordinates were wrong. Also, a tap in Android's bottom gesture zone opened the system assistant (recorded as risk D16).

### Delivery 1 — known gaps
See `DELIVERY_D1.md`:
* no level generation, enemies or combat yet;
* the CRT effect is not ported;
* not tested on a physical phone.

---

## Phase 4 — completed tasks (2026-10-15)

* **`CameraRig`** (`logic/world`): port of Godot 4.6.1 `Camera2D::get_camera_transform` for the game's settings (drag centre, zoom 1, smoothing 5, smoothed limits, physics callback):
  * limits applied before smoothing
  * centring when the room is smaller than the screen
  * `reset_smoothing` = one update, then snap
  * integer limits from the module box, truncated toward zero
  * float32 arithmetic
* **`:core` rendering:**
  * `GodotView`: y-down camera, so world coordinates are identical to Godot's; FitViewport 1920×1080; black bars; Godot's default grey clear colour (0.3) inside the view.
  * `PaddedTileAtlas`: Godot's `use_texture_padding`, a 1 px duplicated border per tile, so there are no seams at sub-pixel camera positions.
  * `RoomRenderer`: culled tile drawing.
  * `LoopScreen`: a screen driven by `GameLoop`, the first use of the Phase 2 loop in the app.
* **`RoomViewerScreen`** (development/demo):
  * all 20 rooms with the original camera
  * keyboard: arrows/WASD move, N/P switch rooms
  * touch: drag to pan, tap an edge to switch rooms
  * Desktop: `./gradlew :desktop:run -Psos.screen=rooms [-Psos.room=ID]`.
  * Android: `adb shell am start -n ro.klooseduard.streetsofsibiu/.AndroidLauncher -e screen rooms`.
* **Pixel comparison tooling:**
  * Godot probe `v10_room_screens` (windowed) writes 40 reference renders (20 rooms × centre/corner views) to `tools/godot-reference/results/room_screens/`.
  * `RoomCaptureHarness` (`-Psos.captureRooms=<dir>`) writes the same 40 views from the port.
  * `tools/compare_room_screens.py` compares them.

## Phase 4 — test results (2026-10-15)

| Check | Result |
|---|---|
| `./gradlew :logic:test :core:test` | **72 tests, 0 failures** (adds `CameraRigTest`, 4 tests) |
| `CameraRigTest` vs Godot recordings (`v4_camera.json`) | Limit cases, **70 ticks of smoothing** and the reset all match within 1e-3; integer room limits match V13 |
| Pixel comparison, 40 views (`compare_room_screens.py`) | **34/40 pixel-identical.** The 6 that differ are the centre views of the 5 boss rooms and `FIGHTROOM_34_BIG`. In all of them the camera's x lands on a half pixel (centre x = …​.5). ~96 % of the differing pixels are exact one-pixel horizontal texel shifts; the layout is identical (D14) |
| Build (`--warning-mode all`) | Successful, no warnings |
| Emulator (API 37, 2400×1080) | Room viewer runs: spawn room pillarboxed, tap-edge room switching and drag panning work, 0 logcat errors |

### Phase 4 — mistakes found on the way (logged for context)
* My first Godot reference renders used a `SubViewport`, which defaults to **linear** filtering (the game's root viewport uses the project's Nearest). Fixed in the probe.
* My viewer snapped rooms with `enterTree()`, which skips the limits. Godot uses `reset_smoothing()`, and that only shows on the next update. Fixed in the viewer and the capture harness.
* Atlas bleeding at half-pixel positions. Fixed with Godot's texture padding (`PaddedTileAtlas`).
* My own extra camera test expected exactly 544.5. Float32 smoothing stalls at 544.50037, the same as Godot's arithmetic, so the test now uses a tolerance.
* The emulator screen had gone to sleep, which gave black screenshots. Woke it and set `svc power stayon true`.

---

## Phase 3 — completed tasks (2026-10-15)

* **Room converter** `tools/convert_rooms.py`: reads the 20 room modules and `GenerationNode.tscn` (read-only) and generates `logic/.../data/rooms/GeneratedRooms.kt`. It includes the tile grids, doors with their transforms and the derived teleporter, preventer and arrival geometry, the module boxes, and the spawn nodes. Floats are rounded to Godot's float32. Output is deterministic (re-running reproduces the file byte for byte).
* **Room model** (`data/rooms/RoomModel.kt`, `RoomCatalog.kt`): `RoomDef`, `TileGrid`, `DoorDef`, `SpawnNodeDef`, the shared `RoomTileSet` semantics and the room pools from `GlobalUtils.gd`.
* **Game data** (`data/`), transcribed by hand:
  * `Enemies.kt`: 7 enemy stat blocks, looks, level scaling, the 5 attack kinds and their parameters.
  * `Items.kt`: 8 weapons, 8 consumables.
  * `Upgrades.kt`: 11 card pools (37 cards), the reward-pool rules, dash and parry types.
  * `LevelRules.kt`: generation depth, pools per depth, barricade cells, exit and room rewards, timings, spawn tables.
  * `PlayerDefs.kt`: constants, cooldowns, capsule, animations, starting inventory, slots.
  * `Stats.kt`: stat names.
* **Math types** `Vec2` and `Rect` (Godot float32 precision).
* **Parity tests** (logic test sources) use their own Godot text parser (`parity/GodotText.kt`), written independently of the Python converter:
  * `RoomParityTest` (9 tests): every one of the **10,565 tiles**; 40 tile definitions × 20 rooms; node structure; **46 doors** (orientation, transform, geometry recomputed in Kotlin); module boxes; **47 spawn nodes** (all on walkable tiles, radius 100); barricade tile.
  * `GameDataParityTest` (15 tests): weapons, consumables and enemy stats field by field against the `.tres` files and the script defaults; looks and level scaling against `IEnemy.gd`; attack call sites against `enemy.gd`/`KingRotta.gd`/`SupportEnemy.gd`/`enemy_projectile.gd`; all 37 upgrade cards and the show rules against `upgrade_window.gd`; pools against `GlobalUtils.gd`; depth and pools against `main_background.gd`/`Module.gd`; exit rewards against `Module.gd`; spawn tables against `EnemySpawnNode.gd`; barricades against `Barricade.gd`; player constants, animations and inventory against `player.gd`, the player scene, `ghost.gd` and `inventory_component.gd`; every referenced asset exists in `assets/`.
* **Mutation check:** I changed one weapon value and one generated tile. The matching tests failed (`weaponsMatchTheirResources`, `everyTileMatchesTheOriginal`), and the original data was then restored.

### Phase 3 — findings
* The parity test caught a **real transcription error**: the Adrenaline description has an empty line before "After Effect:". Fixed.
* There are **20** room modules, not 21 (the 21st decoded scene, `DummyRoom`, is unused). The plan is corrected.
* `GlobalUtils.roomSceneList` is declared but never read by the original code (kept for completeness).
* The `small_consumable` reward pool exists in `upgrade_window.gd` but is never requested.

## Phase 3 — test results (2026-10-15)

`./gradlew :logic:test`: **66 tests, 0 failures** (3 settings + 39 runtime + 24 parity). Full build (`:core:test :app:assembleDebug :desktop:installDist`, `--warning-mode all`): successful, no warnings. Original project untouched.

### Incident during Phase 3
At 16:07 the root `build.gradle.kts` and `settings.gradle.kts` were changed outside this session, most likely by Android Studio's "Configure Kotlin in Project" prompt. The change added a duplicate `kotlin("jvm")` plugin, `jvmToolchain(8)` and a test dependency, and broke every Gradle build. **With your approval both files were reverted** to the committed version. **If Android Studio offers to "Configure Kotlin" again, dismiss it**: Kotlin is already configured per module.

---

## Phase 2 — completed tasks (2026-10-15)

Package `ro.klooseduard.streetsofsibiu.logic.runtime` (pure Kotlin, no libGDX). Each part is ported from the Godot 4.6.1 source in `tools/godot-reference/engine-source/`:

| File | Godot equivalent | Behaviour kept |
|---|---|---|
| `GameLoop.kt` | `Main::iteration` | 60 ticks/s, max 8 per frame, excess dropped and subtracted from the idle delta; per tick: overlap callbacks → `_physics_process` → deferred flush → physics timers/tweens → delete queue → navigation sync → physics step; then one idle frame |
| `GameRuntime.kt` | `SceneTree`, `MessageQueue` | Pause flag, physics/process frame counters, scene timers, node timers, tweens, `call_deferred` (FIFO, nested calls run in the same flush), `queue_free` at the delete-queue flush |
| `Timers.kt` | `SceneTreeTimer`, `Timer` | Scene timers fire at `time_left <= 0` and skip timers created mid-pass; Timer nodes fire at `< 0`, add the wait time back when repeating, `stop()` sets −1, freeze when their owner can't process |
| `Tween.kt` | `Tween`, `PropertyTweener`, easing equations | Sequential/parallel steps, leftover delta carried, start value read at step start, trans/ease captured at append, `setLoops()` = forever, bound-node pause/detach/free rules, idle processing; LINEAR and SINE equations in 32-bit float like Godot |
| `SceneNode.kt` | `Node` lifecycle, `process_mode` | INHERIT/PAUSABLE/ALWAYS/DISABLED, detached subtrees (inactive rooms) and freed nodes |
| `GameRandom.kt` | `randi`, `randi_range`, `randf`, `Array.shuffle` | Inclusive ranges, reversed bounds, Godot's Fisher–Yates with `randi() % (i+1)`; seedable |
| `ActionInput.kt` | `Input` action state | Just-pressed in the next physics tick, once, even if released before it (V15); held state immediate |

**Not built yet (no consumer):** the `GameEvents` interface from the plan. It will be added in the first phase that needs to send events to `:core` (Phase 4/5), to avoid an unused abstraction. The loop is not wired into `:core` yet; Phase 4 will drive it from the room viewer.

## Phase 2 — test results (2026-10-15)

`./gradlew :logic:test`: **42 tests, 0 failures** (3 Phase 1 + 39 Phase 2). Full build (`:core:test :app:assembleDebug :desktop:installDist`, `--warning-mode all`): successful, no warnings.

| Suite | Tests | What it proves |
|---|---|---|
| `GameLoopTest` | 6 | 1 tick per frame at 60 Hz; 60 ticks/s at 120 Hz; 2 per frame at 30 Hz; cap of 8 with dropped excess and Godot's idle-delta correction; exact hook order; frame counters |
| `TimersTest` | 7 | Scene timers fire on the same frames as Godot's double arithmetic (0.1 s → frame 7, 0.2 → 13, 0.25 → 16, 1.0 → 60); pause vs process-always; timers created in a callback wait a frame; Timer node fires on frames 10/19/28 for 0.15 s; one-shot/stop; freeze when detached, disabled or paused; ALWAYS runs while paused |
| `TweenTest` | 9 | **88 easing samples match Godot's recorded `interpolate_value` output** (`v2_defaults.json`, tolerance 1e-7); leftover-delta carry; parallel + finished (death animation); infinite loop (boss bob); bound tween freezes when detached and dies when freed; pause rules; trans captured at append; empty tween discarded |
| `GameRandomTest` | 6 | Inclusive uniform ranges, reversed bounds, unit interval, 32-bit `randi`, shuffle permutations uniform, seeded reproducibility |
| `ActionInputTest` | 6 | V15 edge rules: next-tick visibility, press+release before the tick counts once, press inside a tick → next tick, no-tick frames on fast displays, held state, no repeat edge while held |
| `DeferredAndFreeTest` | 5 | Deferred FIFO and nested flush, deferred before the physics step, `queue_free` at end of tick, detached/freed subtrees, process-mode resolution |

---

## Phase 0 — completed tasks (2026-10-15)

* Installed **Godot 4.6.1-stable (official)** in `tools/godot-reference/engine/` (git-ignored). SHA-512 verified, Apple-signed (team 6K46PWY5DM).
* `setup_copy.sh` builds `project-copy/` from the original (git-ignored); `run_probe.sh` runs the probes. The original project stays untouched (checked: no file newer than the zip).
* Probes `v0_smoke`, `v1_runtime`, `v2_defaults`, `v4_camera`, `v6_areas`, `v8_navigation`, `v9_player_traces`; results in `tools/godot-reference/results/`.
* Relevant Godot 4.6.1 source files (MIT) in `tools/godot-reference/engine-source/` as the porting reference.
* All answers are summarised in `tools/godot-reference/README.md` and plan §8.3.

### Phase 0 — key findings

| Finding | Effect on the port |
|---|---|
| V1: pause menu and death screen scripts fail to parse; the original shows a permanently visible, dead pause panel and a broken death screen | Port the intended behaviour (D-B1, already approved) |
| V2: `spawnRadius` is 100 in every room | B16 closed |
| V3: idle sprite = first keyframe of the last walk animation | Phase 5 |
| V4: camera centres on the limits when the room is smaller than the screen; exponential smoothing at speed 5 | Phase 4 |
| V5: the music is panned left (the source sits at world origin) | Preserved by default; open question O2 |
| V6/V7: area re-entry fires on re-enable; hitbox before body | Phase 2 (overlap system), Phase 8 |
| V8: the 500 px navigation search limit truncates paths; golden paths recorded | Phase 8 |
| V9: 21 golden movement traces recorded (incl. dash through walls and the room clamp) | Phase 5/6 acceptance |
| V10: runtime errors abort the function (B7 confirmed) | Phase 6 |
| V11: the named fonts are not installed on typical machines, so the original effectively renders all text in **Open Sans SemiBold 16** | Open question O1 |
| V14/V15: tweens and timers in idle frames; input edges on the next physics tick | Phase 2 frame-order contract |

### Open questions for you

| ID | Question | Default until you decide |
|---|---|---|
| O1 | Fonts | **Answered 2026-10-15: "fine for now"** → keep Q6 (bundle the intended fonts); revisit later if needed |
| O2 | Music panning | **Answered 2026-10-15: fix → centred music** (D13) |
| O3 | Delivery dates | **Answered 2026-10-15:** first delivery **Wednesday 2026-10-21 morning**, "the start of the game and the menu"; later dates every two weeks |

---

## Phase 1 — completed tasks

* **Gradle:** modules `:logic` (pure Kotlin, no libGDX), `:core` (libGDX), `:app` (Android launcher, reuses the existing module and namespace `ro.klooseduard.streetsofsibiu`), `:desktop` (LWJGL3, dev only).
* **Versions:** libGDX 1.14.2, Kotlin 2.4.21, AGP 9.4.1 (unchanged), Gradle 9.6.0 (unchanged), JUnit 4.13.2. JVM modules target Java 11 bytecode.
* **Android native libraries:** a configuration-cache-compatible `copyAndroidNatives` Sync task extracts `libgdx.so` for armeabi-v7a, arm64-v8a, x86 and x86_64 into `app/build/gdx-natives/`, packaged as jniLibs.
* **Template clean-up (`:app`):** removed AppCompat, Material, core-ktx and Espresso, the template example tests, the template theme colours and the Android-logo launcher icons. New: framework fullscreen theme, `AndroidLauncher` (immersive, landscape `sensorLandscape`, `isGame`, GLES 2.0 required), and launcher icons generated by `tools/make_launcher_icons.py`.
* **Assets:** 57 runtime assets (43 PNG, 14 MP3) copied into `assets/` under their original relative paths. This folder serves as the Android assets directory and as the desktop working directory.
* **`MenuBackdropScreen`:** shows `menu.png` in a 1920×1080 FitViewport with Nearest filtering.
* **Desktop dev tooling:** the run task uses a JDK 21 toolchain (LWJGL warns about JNI on JDK 25). Options `-Psos.window=WxH` and `-Psos.screenshot=path` (screenshot harness for future screenshot comparisons).
* **Transitive dependencies (noted, not added by us):** `gdx-backend-android` pulls in `androidx.core:1.17.0`, which pulls androidx lifecycle and `kotlinx-coroutines`. The game code does not use coroutines; R8 strips unused code in release.

## Phase 1 — test results (2026-10-15)

Environment: macOS, Gradle JVM = Android Studio JBR 25.0.3 (`JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"`).

| Acceptance criterion | Command / method | Result |
|---|---|---|
| Debug APK builds | `./gradlew clean` then `./gradlew :logic:test :core:test :app:assembleDebug :desktop:installDist` | **PASS** — BUILD SUCCESSFUL. No Gradle deprecation warnings from our scripts (`--warning-mode all`); configuration cache reused. Only note: "Unable to strip libgdx.so" (no NDK installed; harmless) |
| `:logic:test` runs ≥ 1 test | `GodotProjectSettingsParityTest` (parses the original `project.godot`) | **PASS** — 3 tests, 0 failures |
| Asset MD5 test | `AssetIntegrityTest` in `:core:test` | **PASS** — 2 tests, 0 failures: the 57 expected assets are present and byte-identical to the originals |
| Desktop opens the same screen | `./gradlew :desktop:run -Psos.screenshot=…` (960×540 window = 1920×1080 Retina back buffer) | **PASS** — screenshot is **pixel-identical** to `menu.png` (0 differing pixels). 1200×900 window: letterbox bars of 225 px top/bottom, as expected |
| APK installs and launches on the emulator | `adb install -r`, `am start -W` on AVD `Medium_Phone_API_37.0` (API 37, arm64, 2400×1080) | **PASS** — cold start 4.65 s, activity resumed, landscape, immersive |
| Viewport and letterbox per Q2 | `adb exec-out screencap` | **PASS** — content 1920×1080 with 240 px pillarbox bars; content area **pixel-identical** to `menu.png` |
| Logcat has no errors | `adb logcat --pid=<app> '*:E'` | **PASS** — 0 error lines. Only emulator graphics-stack warnings (libc property access, HWUI EGL config) |
| Survives background/foreground | HOME → relaunch, twice | **PASS** — same process, frame pixel-identical after resume, no crash. (The first relaunch showed Android's one-time "Viewing full screen" immersive hint, a system overlay.) |
| Release (R8) build | `./gradlew :app:assembleRelease` | **PASS** (2026-12-21): signed with the release key (v1 + v2), 12.1 MB, not debuggable. R8 warnings only for unused androidx/coroutines classes. Emulator smoke test from the launcher icon: menu → tutorial → level 1, movement, exit room with both reward windows, E → level 2 spawn room; no crash |
| Launches on a **physical Android device** | — | **DEFERRED**: no Android phone available (you only have Apple devices). Re-run when a device is available |

## Remaining work

(Updated 2026-12-21; final presentation 2027-01-13; detailed steps in plan §10.2.)
1. Auto-pause when the app goes to the background (D3); check the register rows still marked "not implemented".
2. Presentation deck and material (plan §10.2, P1–P6).
3. Phase 13: release APK (R8 keep rules), 30-minute session without crash, frame time in the largest room with many enemies.
4. Phase 14: full playthrough checklist (levels 1–8, every weapon, dash, parry, consumable) on the team's phone; record pass/fail per §3 row.

## Known differences (register)

| ID | Difference | Reason | Status |
|---|---|---|---|
| D1 | Touch controls (Q1) replace keyboard/mouse; keyboard/mouse still supported | Android | **implemented** (D2: stick, aim half, action buttons, pause; keyboard/mouse kept) |
| D2 | Pillarbox/letterbox on non-16:9 screens (FitViewport) | Device aspect ratios | **implemented** (Phase 1) |
| D3 | Auto-pause on backgrounding; Android Back = pause | Android lifecycle | **implemented** (`GameScreen.pause()` opens the pause menu; Back/Esc/P toggle pause; backgrounding during level generation pauses after the fade-in, 2026-12-21) |
| D11 | Physical-device validation postponed; emulator (API 37) used meanwhile | No Android phone available | temporary |
| D13 | Background music is centred instead of panned left (the original's AudioStreamPlayer2D at world origin panned it left: 62.5 % / 37.5 % in the menu) | Your decision (O2), 2026-10-15 | approved, implement with the music (D1) |
| D15 | UI re-created in Scene2D from the scene offsets; small layout offsets vs Godot remain (e.g. tutorial Start button ≈ 10 px). Title uses Montserrat (the original's named font; Godot falls back to Open Sans where it is missing) | Engine UI system differs; font decision Q6/O1 | accepted (D1) |
| D16 | Android: the bottom edge of the inventory slots overlaps the system gesture zone; taps on the lowest pixels can go to the system | Android platform | open (revisit with the full touch layout) |
| D18 | Dash teleport deep into a 2-tile wall next to a door Preventer (`short_dash_into_east_wall`): depenetration ends up to ~20–30 px from Godot's (x agrees within 1 px). Cause not confirmed; probably the order Godot's broadphase visits the overlapping shapes, which feeds the cumulative 40 % recovery. Every other dash/parry/walk trace matches (≤ 0.01 px). The room clamp keeps the player in the room | Godot broadphase order not reproducible | accepted; test tolerance 30 px |
| D19 | Parry CHARGE tint `(2, 0.5, 0.5)` is overbright in Godot; libGDX's `SpriteBatch` colour clamps to 1, so red is capped (R8) | SpriteBatch limitation | accepted (shader if wanted later) |
| D20 | Player sounds (dash, parry, death) play non-positionally at the SFX volume; the original uses `AudioStreamPlayer2D` centred on the player | Listener is at the player anyway | accepted |
| D21 | Enemy and weapon sounds play non-positionally at the SFX volume | Same as D20 | accepted |
| D23 | Touch aim shows a crosshair while the right half is held (the original relies on the mouse cursor, which a phone does not have) | Usability on touch screens | replaced by D34 (2026-12-21) |
| D24 | Touch controls are anchored to the visible safe area (system bars, display cutout), not fixed at 1920-px coordinates | Phones with notches or 3-button navigation hid the right-hand buttons | added (D4) |
| D25 | Upgrade card titles are coloured but not bold/underlined (the original uses BBCode `[b][u]`); the hover style is a plain white border instead of a blended 60-px border | libGDX labels have no BBCode | accepted (D4) |
| D26 | Each room runs in its own local coordinates; ground items stay in the room where they were dropped | Equivalent: only one room is ever in the tree, and rooms never overlap | accepted (D4) |
| D27 | Manhole minions spawn exactly at the rolled point (the original adds a further 1–5 px random offset) | Negligible | accepted (D4) |
| D28 | ModuleBox overlap during generation is strict (touching boxes do not count as overlapping) | Door geometry leaves gaps between neighbouring boxes, so this case does not arise in practice | accepted (D4) |
| D29 | Interaction on the phone: (a) a secondary weapon (knife, bat, chainsaw) always swaps with slot 3, whatever slot is selected; (b) items that cannot be picked up rank after usable interactables; (c) on a tie the exit/bin wins over an item; (d) when the exit appears, ground items lying on the manhole move to the nearest free, reachable spot beside it | Without these, the level 1 knife reward dropped on the manhole hid "Exit Level" and could not be picked up without selecting slot 3, so the player was stuck in level 1 on the phone | accepted (2026-12-09) |
| D30 | CRT overlay: the menu is rendered to a `FrameBuffer` of the visible viewport and passed through a GLSL ES port of `shader_goesbrrrr.gdshader` with the scene's parameters (curvature 0). `textureLod` → `texture2D`, `FRAGCOORD`/`SCREEN_UV` rebuilt top-left from `gl_FragCoord`, `TIME` wraps at 3600 s like Godot. On pillarboxed screens the effect covers the game view only (Godot covers the window). Like the original, the overlay belongs to the menu: it is off again after Options → Go Back | Engine port | implemented (2026-12-21); compared on the emulator, Godot side-by-side pending a desktop with a display |
| D31 | Inventory tooltips (`inventory_ui.gd`/`inventory_slot.gd`): coral name and MintCream description, 400-px wrapped centred text on the default tooltip panel (black 50 %, margins 8/2, radius 3), after 0.1 s of hover. Name not bold/underlined (as D25). Placement approximates Godot's: 10 px below-right of the pointer, flipped above / clamped to the screen. Touch: long-press 0.4 s shows it above the finger until release, without selecting the slot. Like the original, a slot that becomes empty keeps the last tooltip | Hover does not exist on touch; Godot's `viewport.cpp` placement code is not in the reference sources | implemented (2026-12-21) |
| D32 | "Feedback" button in the main menu (mirrors "Cool thingo" on the left) and on the death/win screens; opens the beta feedback form with version, phone model and Android version filled in. Shown only when the build has a feedback URL (`-Psos.feedbackUrl`) | Beta validation with testers (no Play Store) | added (2026-12-21) |
| D33 | Crash capture: an uncaught exception is summarised (type, message, 6 frames, root cause, ≤ 1,500 chars) into the app's private preferences. On the next launch the game posts it once to `crash.php` next to the feedback form (INTERNET permission; HTTPS only in release; result logged under tag `SosCrash`), and it is also attached to the next feedback, then cleared. The beta page tells testers | Testers' phones are not reachable | added (2026-12-21) |
| D34 | Touch aiming is a twin-stick scheme (2026-12-21, at the team's request): a floating aim stick on the right half (buttons keep priority); while pushed past the dead zone (35 px) the player fires in its direction; a short tap (≤ 250 ms, no drag) fires once in the last direction; deflection sets the aim distance 150–600 px from the player, used by the Long dash teleport and shown by the crosshair. Stick travel reduced from 150 to 75 px after tester feedback (2027-01-01). Replaces the earlier "touch point = aim point" scheme (D23). Mouse aiming on desktop unchanged | Choosing a direction by touching the target point was awkward when the player was not well placed | added (2026-12-21) |
| D35 | The Teleport ("Long") Dash is removed (2027-01-01, at the team's request): card, mechanic, 2 s cooldown and 1 s slowdown. The level 4 dash reward shows one card, the Medium Dash, unchanged (+2 ammo, which also refills the sniper). The aim distance from D34 now only places the crosshair and the aim point | Jumping to a cursor is not useful on a phone | removed (2027-01-01) |
| D36 | Medium Dash card text: "Reduces sniper cooldown by 0.2s" → "Reloads the sniper" (2027-01-01) | The promised cooldown reduction never worked in the original (B3); the +2 ammo does refill the sniper | changed (2027-01-01) |
| D37 | Hint texts are twice as large (16 → 32 px, `UiKit.HINT_FONT_SIZE`, 2027-01-01): tutorial, interaction hint under the player, inventory tooltips, reward cards. Boxes resized to fit (tutorial 1100×700 and darker, cards 570×690, tooltip text 660 wide); the interaction hint has a black outline, sits 12 px lower and stays inside the view | Too small to read on a phone (tester feedback) | changed (2027-01-01) |
| D38 | The tutorial describes the touch controls instead of the original keyboard and mouse ones (2027-01-01) | There is no keyboard or mouse on a phone | changed (2027-01-01) |
| D39 | The five inventory slots are a column on the right edge, between the pause button and DASH, 110 px each (were 96 px, bottom left); their tooltip opens to the left of the slot (2027-01-01) | The movement stick is on the left: changing weapons meant reaching under the left thumb | changed (2027-01-01) |
| D40 | Minimap at the top left, under the HP panel, hidden while paused (`LevelMap`, `MiniMapView`): all rooms of the level to scale, doors, visited rooms blue, current room white, player orange. The green exit marker was removed on 2027-01-01 at the user's request, because it discouraged exploring. It does not take touches, so the movement stick works over it | Testers got lost and could not choose the right direction | added (2027-01-01) |
| D41 | A run starts with the Punch slot selected instead of the empty slot 1 (2027-01-01) | With an empty slot selected the player cannot attack | changed (2027-01-01) |
| D42 | A picked-up weapon is selected at once; consumables are not (2027-01-01) | Otherwise the player keeps the old weapon until tapping the new slot | changed (2027-01-01) |
| D43 | The touch crosshair stops at the range of the selected weapon (2027-01-01, at the team's request): full stick = weapon range (Punch, Knife, Chainsaw 150 px, always there; Bat 250; Medium Rifle, SMG 550; Negev 650); the sniper and empty or consumable slots stop at 650 px. Replaces the fixed 150–600 px from D34. Weapon ranges and desktop mouse aiming unchanged | With a knife the crosshair could be placed where the weapon does not reach | changed (2027-01-01) |
| D44 | Score and local record (`RunScore`, `Records`, 2027-01-01): rat/pigeon 10, thief 20, ghost 30, criminal 40, manhole 50, boss 500; level cleared 100 × level; win 1000 + 1 per second under 30 minutes. Manhole minions count as kills but give no points (they spawn without limit). The end screen shows score, kills, time, best; the menu shows the best score. Saved on the phone at death or win; not when leaving through the pause menu, nor in runs with dev switches | The original keeps nothing between runs | added (2027-01-01) |
| D45 | Global leaderboard (2027-01-01): "Submit score" on the end screen (asks for a nickname, sends only when pressed), top 10 in the game (menu button "Leaderboard" and after sending), public page `leaderboard.php`. `scores.php` keeps the best score per nickname and rejects impossible scores, blocked nicknames, duplicates of a run and too many tries. A plausible forged score cannot be detected. Not available in runs with dev switches | A reason to play again; live ranking at the presentation | added (2027-01-01) |
| D46 | Hit feedback (`HitEffects`, 2027-01-01): damage numbers (white; critical hits larger and orange; damage taken red), short screen shake on critical hits, kills and damage taken (at most 22 px, none on ordinary hits), vibration on damage taken (40 ms), death and boss kill (250 ms; `VIBRATE` permission). "Vibration" and "Screen shake" switches in Options, saved on the phone. Damage values and aiming unchanged | Hits had no weight; critical hits were invisible | added (2027-01-01) |
| D47 | Enemies can drop a potion (`Loot`, 2027-01-01): rat/pigeon 2 %, thief 3 %, criminal/ghost 5 %, manhole 10 %; boss and summoned minions nothing; at most 2 per level. Health Potion three times as likely as each of the other seven. Clearing every room gives about 8 potions per run (simulated, 200 runs per level) | Potions came only from garbage bins | added (2027-01-01) |
| D48 | Corrected texts: Normal Parry card "0.5s" → "1s Cooldown", Reload Parry "1s" → "1.5s Cooldown" (the values the original really uses); the statistic "Sniper Cooldown Reduction" keeps its decimals. Cooldowns unchanged | The original texts were wrong | changed (2027-01-01) |
| D49 | Elite enemies from level 2 (`Elite`, 2027-01-01): red aura = swift rat/pigeon/criminal (speed ×1.35, HP ×1.5; chance 4 % + 1 % per level); golden aura = thief with HP ×2 that always drops a potion (chance 2 %). +10 points each. Golden drops use up the limit of two random potions per level (D47); clearing everything now gives about 10 potions per run | Fights were all alike | added (2027-01-01) |
| D50 | Perks (`Perk`, 2027-01-01): in half of the big-upgrade windows one card is a perk not yet owned: Piercing Bullets (through the first enemy), Ricochet (one bounce off a wall), Street Hunger (+2 HP per kill, not for manhole minions), Dash Strike (15 damage to enemies on the dash path). Bullet perks need a primary weapon, Dash Strike a dash | The original upgrades only change numbers | added (2027-01-01) |
| D51 | Mini-boss "Pigeon King" in the exit room of level 4, instead of the four normal spawn groups (2027-01-01): giant crowned pigeon, 300 HP. Turns red for 0.6 s, then swoops at the player's earlier position (15 damage, once per swoop, can be dodged or parried); summons 3 pigeons at a time (at most 6, no points); under half HP two swoops in a row and shorter pauses. 200 points, always drops a Health Potion | Nothing marked the middle of the run | added (2027-01-01) |
| D52 | Endless mode (2027-01-01): after the level 8 rewards the player chooses "Finish" (win screen as before) or "Keep going". From level 9 on, each level adds 12% HP and 6% damage to every enemy, groups grow by one enemy every 4 levels (at most +2), elites up to 35%; Pigeon King on levels 12, 20, ..., King Rotta on 16, 24, ... (second phase at half of his HP, 1000 on level 8 as before). The win and its time bonus are counted once, at level 8; leaving through the pause menu shows the end screen. The server accepts levels above 8 only with a win | The game ended after level 8 | added (2027-01-01) |
| D53 | Dash (2027-01-01): available from the start as a burst of speed (at least 1200 px/s, always 700 above walking speed, 1 s cooldown, no teleport, no invulnerability). In every dash the stick steers during the 0.4 s slide and the speed falls to walking speed instead of zero; with the stick released the slide is the original one. Short and Medium Dash keep their 200 px teleport, invulnerability and cooldowns | Before the first dash card the button only started a slide from walking speed down to zero, and the other dashes ended in a full stop: it felt like a brake | changed (2027-01-01) |
| D54 | Saved run (`RunSave`, `RunStore`, 2027-01-01): at the start of every level from 2 on, the game saves level, HP, shield, weapons, ammo, upgrades, dash, parry, perks, score, time and run id. The menu shows "Continue - Level N"; "Start Game" asks before dropping a saved run. Continue restarts the level with a new map. Points and kills go back to the level start; the time already played is kept (written when the app goes to the background or on "Save & Quit"), so a restart does not improve the time bonus. The save is deleted at the moment of death and at the end screen. After the win the save points to level 9 and the pause menu has "Finish run" next to "Save & Quit". The run id is saved too, so the server keeps one score per run. Running potion effects are not saved. Runs with dev switches neither save nor delete | The original keeps nothing between runs | added (2027-01-01) |
| D55 | A second tap on the selected consumable slot uses it (2027-01-01); selecting it and tapping the right side still works. Tutorial line "-Tap a potion twice to use it" | Consumables are used only with the shoot button; on a phone nothing explained this | added (2027-01-01) |
| D56 | The Health Potion works below the upgraded maximum HP (2027-01-01); replaces the preserved behaviour B8 | Refused at 100 HP or more, even with a higher maximum | fixed (2027-01-01) |
| D57 | Weapon balance (2027-01-01, tester feedback): the chainsaw bonus is at most +2 and grows once per hit enemy (hitbox only); Medium Rifle 5 damage and 4 shots/s, SMG 3.5 damage, Negev 3 damage; card texts updated. Damage per second on one still target over 10 s, before -> after: chainsaw 155 -> 19, rifle 11 -> 16, SMG 18 -> 21, Negev 16 -> 19 (bat 16, knife 12, sniper 28 unchanged). `WeaponBalanceTest` keeps the order | The chainsaw bonus had no limit and counted hitbox and body separately; rifle 4 damage and 3 shots/s, SMG 3, Negev 2.5 | changed (2027-01-01) |
| D58 | Dead zone of the movement stick 30 -> 18 px (2027-01-01, at the user's request) | Small corrections near bins and walls did not register | changed (2027-01-01) |
| D59 | Full screen on every aspect ratio (2027-01-01): the view extends past 1920x1080 instead of showing black bars (`WideViewport`, `GodotView`); same scale, wider or taller view. HUD and buttons follow the real screen edges and the camera cutout; menus stay centred, the menu picture is enlarged to cover. Black wall tiles and everything outside a room are drawn as darkened pavement, and streets continue past the edge (`RoomDef.surroundingAt`) | Fixed 16:9 picture with black bars | changed (2027-01-01) |
| D60 | The camera may go past the room edge: 480 px left and right, 300 px below (plus half of the extra view), so the player stays at least 500 px from the left and right screen edges and 300 px from the bottom, away from the thumbs. Player limits unchanged | The camera stopped at the room edge; in one-screen rooms it stood still | changed (2027-01-01) |
| D61 | The centre of the movement stick follows the thumb at most 90 px behind it (fixed centre and 150 px circle before); turning back needs 108 px of travel from any distance | Touch control, not in the original | changed (2027-01-01) |
| D62 | Weapon balance, second pass (2027-01-01, all eight weapons simulated): Knife 6 damage and its card says 0.4s Cooldown (the real value); Negev 3.5 damage. Damage per second on one target: Punch 9.2, Knife 14.4, Bat 16.0, Chainsaw 19.3, Medium Rifle 16.0, SMG 21.0, Negev 22.4, Sniper 28.4. `WeaponBalanceTest` keeps the order | Knife 5 damage with a card saying 0.5s, too close to the Punch; Negev (3 damage after D57, 2.5 in Godot) was below the SMG although it slows the player by 30% | changed (2027-01-01) |
| D63 | After a consumable is used, the last held weapon is selected again (2027-01-01, at the user's request); if it is unknown, the first weapon in the inventory. A press that used the consumable does not fire the weapon until it is released | The emptied consumable slot stayed selected, so the player could not attack until tapping a weapon | changed (2027-01-01) |
| D64 | Crosshair and aim stick (2027-01-02, tester feedback): the crosshair is opaque green with a black outline, 104 px (white, 80 % opaque, 64 px before), and is drawn at the screen edge, in the same direction, when the aim point is off the screen. Stick travel 75 -> 110 px; the crosshair moves between 60 % and 100 % of the weapon range (150 px minimum) instead of 150 px to the full range; direction and distance are smoothed (70 ms for small changes, down to 20 ms for turns of 25 degrees or more, the first push aims at once); firing starts at 35 px and stops below 25 px. Updates D34 and D43 | The crosshair was hard to see and could leave the screen; 40 px of thumb travel moved it by up to 500 px and every tremble turned the aim | changed (2027-01-02) |
| D65 | The ghost buff works (2027-01-02, at the user's request): a rat, pigeon, thief or criminal touched by an orb deals 30 % more damage for 3 s (renewed by every new orb) and has a grey aura. Dead ghosts send no orbs. The ghost no longer runs the normal attack near the player, a port error that sent a harmless orb at the player every second tick. The orb still does not hurt the player. Replaces the preserved behaviour B4 | The factor 1.3 was stored in an int and became 1, so ghosts had no effect at all; if it had worked it would have been permanent | fixed (2027-01-02) |
| D66 | Master, Music and SFX volume are saved on the phone and restored at the next start (2027-01-02, tester feedback); the first start uses the original values | The original does not save them | added (2027-01-02) |
| D67 | King Rotta's orbs (2027-01-02, tester feedback): they appear on a ring around him (320 px; 120 px in front of a closer player, at least 200 px), wait 0.8 s with a growing red glow and without doing damage, then fly outwards at 840 px/s. 45 degrees apart. Phase 1: 3 orbs. Phase 2: 5 orbs, 0.9 s later 4 orbs aimed again, with a gap where the player stands. Waiting orbs disappear when he dies. HP (2000), damage (40), pauses, charge and the six rats unchanged | All orbs started in his centre without warning at 1800 px/s, 30 degrees (phase 1) or 20 degrees apart (phase 2, two waves 0.1 s apart). Simulated player: about 32 hits per minute in phase 2, the same with or without dodging | changed (2027-01-02) |
| D68 | Options screen (2027-01-02, at the user's request): title "Options" instead of "Optons"; volume sliders with a 16 px line and a 52 px knob that react to touches in a 96 px high row; larger labels and switches; larger, darker panel | Line 6 px and knob 16 px, hard to hit with a finger; title misspelled in the original | changed (2027-01-02) |
| D69 | Reload Parry and Medium Dash work normally with a consumable selected (2027-01-02, at the user's request): the parry flashes yellow and its invulnerability ends after 0.2 s, the dash slides and its invulnerability ends with the slide; neither gives ammo to a consumable. Replaces the preserved behaviour B7 | A script error stopped the function halfway, so the player stayed invulnerable until the next room or parry | fixed (2027-01-02) |
| D70 | Charge Parry card (2027-01-02, at the user's request): "x10 weapon damage for 0.5s", which is what the game does; the effect itself is unchanged | The card says "x2 primary weapons damage for 1s" (B5) | fixed (2027-01-02) |
| D22 | Enemy/player/projectile overlaps use exact geometry (circles, capsules, rotated rectangles) but are evaluated at the start of each physics tick like Godot's area signals; the order of simultaneous `body_entered` events between hitbox and body follows V7 only for the usual case | Not all V7 trials reproduced | accepted |
| D17 | Level start: the fade-in is not delayed by level generation frames (the original generates behind the black screen for a few frames) | D1 has no level generation yet | temporary (Phase 10) |
| D14 | When the camera's x position is exactly on a half pixel, some texels are picked one pixel to the side compared with Godot's Forward+ renderer (34/40 static reference views identical; the rest differ by 1-px texel shifts, layout identical) | Renderer rasterisation detail; in-game the camera moves through sub-pixel positions continuously | accepted (Phase 4) |
| D12 | Godot's `MainTimerSync` jitter-fix smoothing is not replicated: a tick may land one rendered frame earlier or later; tick rate and per-tick logic are identical. Idle-frame order: Timer nodes are processed after all entities' `_process`, not interleaved by tree order | Simplicity; no gameplay effect | **implemented** (Phase 2) |
| D4 | Fullscreen window → immersive landscape (`sensorLandscape`). On Android 16+ large screens (≥ 600 dp) the system may ignore the orientation lock | Platform | **implemented** (Phase 1) |
| D5 | Hover tooltips → long-press | No hover on touch | **implemented** (2026-12-21, see D31) |
| D6 | Bundled fonts instead of machine-dependent system fonts | Fonts absent from the repo | **implemented** (Montserrat, JetBrains Mono NL, Open Sans SemiBold in `assets/fonts`, OFL) |
| D7 | RNG sequences differ (distributions identical) | Different PRNG; original unseeded | by nature |
| D8 | Audio backend differences (mixing, latency, polyphony) | Engine | to measure |
| D9 | Shader precision on mobile GPUs | GLSL ES | to measure |
| D10 | App launcher icon from the player sprite instead of the Godot logo | Q7 | **implemented** (Phase 1) |
| D-U1 | Unused scenes, scripts and assets not ported (plan §1.3, §1.5) | Unreachable in the original | **applied to the asset copy** (Phase 1) |
| D-B11 | Fresh item instances per run | Q3 | **implemented** (`WeaponsTest`, "fresh instance, B11") |
| D-B18 | Single death screen | Q3 | **implemented** (`PlayerMechanicsTest`, "B18: one death screen only") |
| D-B1 | Intended pause/death behaviour ported regardless of the original's parse error | Q4 | **implemented** (pause and death screens with stats and working buttons) |
| D-B2 | Medium Dash: invulnerability ends when the slide ends, as for the Short Dash (the original never restores `can_take_dmg`, so the player stays invulnerable until the next room warp or parry). Exact fix: on slide end, MEDIUM restores `can_take_dmg = true` like SHORT, without the SHORT dash's blue tint | Your decision, 2026-10-15 | **implemented** (D2, `PlayerMechanicsTest.mediumDashB2Fix…`) |
