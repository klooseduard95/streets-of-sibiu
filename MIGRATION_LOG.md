# Migration Log — Streets of Sibiu

A chronological record of everything done in this migration: requests, decisions, commands, findings and results. New entries are appended at the end. Use it to rebuild context in a new session.

Related documents:
- `MIGRATION_PLAN.md` — the audit and the phased plan.
- `MIGRATION_STATUS.md` — current state, test results and the differences register.

## Working agreements (from the user)

- Recreate the Godot 4.6 game `2026-Game_of_the_year-main/newgame/` as a Kotlin/libGDX Android app. Never modify the original project.
- Preserve the original gameplay. Record every unavoidable difference in the register in `MIGRATION_STATUS.md`.
- Work iteratively, one phase at a time. **The user delivers every 2 weeks; the first deadline is the week of 2026-10-19 (date to confirm).**
- **No Android phone is available (Apple devices only).** Test on the Android emulator (AVD `Medium_Phone_API_37.0`) and the desktop build. Physical-device validation is deferred.
- Log everything here.

## Environment facts

- macOS (arm64). Repository root: `/Users/kloos/AndroidStudioProjects/StreetsofSibiu`.
- Run Gradle with Android Studio's JDK: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"` (JBR 25.0.3). The desktop run task uses a JDK 21 toolchain (found automatically).
- Android SDK at `~/Library/Android/sdk`. Emulator: `~/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_37.0 -no-window -no-audio`. adb at `~/Library/Android/sdk/platform-tools/adb`.
- Screen capture from the terminal is not permitted. Use the desktop screenshot harness (`-Psos.screenshot=…`) or `adb exec-out screencap -p`.

---

## 2026-10-15 — Session 1: audit (Phase 1 of the request, "audit only")

**Request:** audit the Godot project and write `MIGRATION_PLAN.md`; do not implement anything.

**Done:**
- Read all 42 `.gd` files, 57 `.tscn` scenes, 24 `.tres` resources, `project.godot`, the bus layout, export presets and import settings.
- Decoded the binary TileMapLayer data of all 21 room scenes with a scratch Python script. Format 0: 2-byte header, then 12 bytes per cell (int16 x, int16 y, uint16 source, atlasX, atlasY, alt). All rooms share the same tile semantics: solid = row 0 except (1,0), plus row 4; walkable = (1,0) and rows 1–3.
- Measured all images and audio. Found no plugins, no save system and no font files.

**Key findings** (details in plan §6–§7):
- `death_screen.gd` line 28 and `pause_menu.gd` line 47 use mixed tab/space indentation and may fail to parse (V1).
- Gameplay-relevant original bugs B1–B19, e.g. B2 (Medium Dash permanent invulnerability) and B4 (ghost buff truncated to int).
- Engine-emergent behaviour E1–E18, e.g. a shared projectile hitbox, area re-enable re-firing `body_entered`, navigation search limits.
- Framework choice: libGDX without Box2D, plus a custom kinematic/overlap/navigation layer.

**Output:** `MIGRATION_PLAN.md`.

## 2026-10-15 — Session 2: approval and Phase 1

**User:** "Approved, go with your recommendations and start Phase 1." Q1–Q9 accepted. Q7: launcher icon derived from the player sprite.

**Done:**
- Baseline: the template project built as-is.
- Found libGDX 1.14.2 and Kotlin 2.4.21 on Maven Central. AGP 9.4.1 uses its built-in Kotlin; the root declares the `kotlin-jvm` plugin 2.4.21.
- Created modules `:logic` (pure Kotlin), `:core` (libGDX), `:desktop` (LWJGL3, dev only). Converted `:app` into the libGDX Android launcher.
- Removed template parts: AppCompat, Material, core-ktx, Espresso, the example tests, the template theme and icons.
- Native-libs Sync task `copyAndroidNatives` (configuration-cache safe: one configuration per ABI; `ArchiveOperations` injected via an interface, held in a local val).
- Copied 57 runtime assets into `assets/` under their original relative paths (Android assets dir + desktop working dir).
- `MenuBackdropScreen` shows `menu.png` in a FitViewport 1920×1080.
- Tests: `GodotProjectSettingsParityTest` (3), `AssetIntegrityTest` (2, MD5 against the originals).
- Desktop `ScreenshotHarness` (`-Psos.screenshot`, `-Psos.window`).
- `tools/make_launcher_icons.py`.

**Problems hit and fixes:**
- `variantOf` is only usable inside a `dependencies {}` block.
- The configuration cache cannot serialize a script `zipTree` reference → use an injected `ArchiveOperations`.
- LWJGL 3.3.3 JNI warning on JDK 25 → JDK 21 toolchain for `:desktop:run`.

**Results:**
- All builds and tests pass.
- Desktop frame pixel-identical to `menu.png`.
- Emulator: installs, launches, 240 px pillarbox, pixel-identical content, survives home/resume, no logcat errors.
- Release R8 build OK.
- Physical device: not tested (none available).

**Notes:**
- `gdx-backend-android` pulls in `androidx.core` (and transitively lifecycle and coroutines). We do not use them.
- The first relaunch shows Android's "Viewing full screen" system hint for immersive mode.

## 2026-10-15 — Session 3: decisions, git, Phase 0

**User:** "Fix the Medium Dash, init git, and continue with Phase 0. I have to deliver something each 2 weeks (first deadline is next week) so we will work iteratively in phases, not all at once. I don't have an Android phone to use right now. I have only Apple devices, so we'll test later. Save everything we do in a log file for future use and context."

**Decisions recorded:**
- **B2 → fix (D-B2):** Medium Dash invulnerability ends when its slide ends, like the Short Dash. To be implemented in Phase 6.
- Physical-device testing deferred. The emulator is the Android test target until a phone is available.
- This log file created.

**Git:**
- `git init -b main`. `.gitignore` additions: `.kotlin/`, the original zip (duplicate of the committed folder), and the Godot engine/download/copy folders.
- Checked the original project for CRLF files before committing: none, so its nested `.gitattributes` changes nothing.
- Baseline commit `cd77101` on `main`: audit + Phase 1 + the original project as read-only reference.
- Phase 0 work is on branch `phase-0-godot-reference`.

**Phase 0 (Godot reference):**
- Chose **Godot 4.6.1-stable**: newest release before the project's last file date (2026-02-22). Downloaded the official macOS universal zip into `tools/godot-reference/downloads/`, verified SHA-512 against `SHA512-SUMS.txt`, extracted to `engine/`. `--version` → `4.6.1.stable.official.14d19694e`.
- `setup_copy.sh` copies the original to `project-copy/` and imports it headless. (The editor UI language there is Romanian; harmless.)
- `--check-only` on every script: only `death_screen.gd` and `pause_menu.gd` have real parse errors. The "GlobalUtils not found" errors are a `--check-only` artifact, because autoloads are not registered in that mode.
- Probe framework: SceneTree scripts extending `probe_base.gd` by path (new `class_name`s need an editor import). The runner writes JSON plus a log to `results/`.

**Probes and fixes along the way:**
- `v0_smoke`: autoloads load in script mode; headless root viewport is 64×64, so camera probes use a 1920×1080 SubViewport.
- `v1_runtime`: V1 confirmed at runtime. In the real game the pause panel is visible and dead from the start. Level 1 generated 6 rooms in the probe run.
- `v2_defaults`: V2 = 100, V10 truncation, V11 fonts all fall back to Open Sans SemiBold 16, V12 shared shapes, agent/camera/body/audio defaults, easing samples.
- `v9_player_traces`:
  - First run: dashes did not trigger, because `Input.action_press` is only "just pressed" on the next physics tick and my schedule released the move key on that tick. Fixed the schedules and documented the semantics in the results.
  - Added room-clamp scenarios after seeing a Short Dash push the player out through the east wall (x 2510) without MainBackground's clamp.
  - Moved the stop ticks so V3 is unambiguous.
- `v4_camera`: scale ignored, midpoint centring, exponential smoothing, integer limits per room.
- `v6_areas`: re-enable re-fires `body_entered`; bullet order is hitbox then body.
- `v8_navigation`: the first run returned empty SpawnRoom paths because the navigation map had not synced. Now waits for `map_get_iteration_id` to advance; all rooms return paths. The 500 px limit truncates most medium/big-room paths.
- Engine source (MIT) for audio panning, tween, scene tree, input, camera, character body, navigation agent/map/queries, area, physics space, easing, animation player, audio server → `tools/godot-reference/engine-source/` (with LICENSE and COPYRIGHT).
- V5 from source: the music source at world origin makes the music left-panned (0.625/0.375 in the menu). The root viewport is the 2D audio listener (`scene_tree.cpp:2076`).
- V14/V15 from source: tween default idle / PAUSE_BOUND / linear / EASE_IN_OUT; `action_press` sets `pressed_physics_frame = physics_frames + 1`; `legacy_just_pressed_behavior = false`.

**Documents updated:**
- `tools/godot-reference/README.md`: reproduction steps and the V1–V15 answers table.
- `MIGRATION_PLAN.md`: §8.3 answered; B16 and E18 resolved; B2 decision; new §10 delivery schedule proposal (D1 2026-10-22 … D6 2027-01-14).
- `MIGRATION_STATUS.md`: Phase 0 done; physical device deferred (D11); open questions O1 (fonts), O2 (music panning), O3 (delivery dates).

**Next:** Phase 2 (runtime foundation), Phase 3 (data/room conversion), Phase 4 (room rendering + camera), targeting D1.

## 2026-10-15 — Session 4: run instructions and Phase 2

**User:** asked how to run the build. Explained the desktop run (`./gradlew :desktop:run` with Android Studio's JDK), the emulator (Android Studio or adb) and opening the Godot reference copy. The user's first attempt typed the folder path without `cd` (zsh "permission denied" means a directory was executed); fixed. **User:** "it works, continue with Phase 2."

**Phase 2, on branch `phase-2-runtime-foundation`** (branched from `phase-0-godot-reference`, so it contains Phase 0):
- Fetched more Godot 4.6.1 sources: `main/main.cpp`, `main/main_timer_sync.*`, `scene/main/timer.cpp`, `core/math/random_pcg.*`, `core/variant/array.cpp`, `scene/animation/tween.h`. Read the exact rules: `Main::iteration` order, max-steps excess handling, `SceneTree::physics_process`/`process` order, `process_timers` (`<= 0`, skip new timers), Timer node (`< 0`, `+= wait_time`), `Tween::step` (leftover delta, loops), `PropertyTweener` (start value at step start), easing tables (sine in double, returned as float), `randi_range`, `Array.shuffle`, `action_press` (+1 frame).
- Decided not to port `MainTimerSync`'s jitter fix (D12). It only shifts ticks between rendered frames.
- Wrote `logic/runtime/`: `SceneNode`, `Timers`, `Tween` (+`Easing`), `GameRandom`, `GameRuntime`, `GameLoop` (+`FrameHooks`), `ActionInput`.
- Computed the expected timer frames independently with Python double arithmetic (0.1 s fires on frame 7, not 6, because of floating point; Godot does the same).
- Tests: 6 suites, 39 tests. The easing parity test reads Godot's recorded samples from `tools/godot-reference/results/v2_defaults.json`.

**Interruption:** the user's laptop slept mid-session. My last message had announced the tween and random files without writing them. On resume I checked the disk (only `SceneNode.kt` and `Timers.kt` existed) and continued from there. Nothing was lost.

**Results:** `:logic:test` 42/42 pass. The full build is clean (`--warning-mode all`). The original project is untouched.

**Deferred on purpose:** `GameEvents` (no consumer yet), and wiring `GameLoop` into `:core` (Phase 4).

**Next:** Phase 3 (room converter + data), Phase 4 (room rendering + camera), aiming at D1 (2026-10-22, to confirm).

## 2026-10-15 — Session 5: Phase 3 (data and rooms)

**User:** "continue with Phase 3". Branch `phase-3-data-and-rooms` (from `phase-2-runtime-foundation`).

**Done:**
- Audited the room scene structure. Every room has the same node layout: root, TileMapLayer (no transform), GenerationNodes and ModuleBox with no props, GN instances (position/rotation/scale/orientation only), Shape, EnemySpawnNodes. No overrides inside instances; one atlas definition everywhere.
- Found there are **20** room modules, not 21. Corrected the plan.
- Data model `logic/math` (`Vec2`, `Rect`) and `logic/data/rooms` (`RoomModel`, `RoomCatalog`).
- Decided on generated Kotlin instead of JSON for room data: no JSON dependency in `:logic`, compile-time checked, still verified against the original.
- `tools/convert_rooms.py` generates `GeneratedRooms.kt` (float32 rounding, door geometry from `GenerationNode.tscn`).
- Transcribed data: `Stats`, `Enemies` (stats, looks, scaling, attacks), `Items` (weapons, consumables), `Upgrades` (pools, reward rules), `LevelRules` (depth, pools, barricades, rewards, spawn tables), `PlayerDefs`.
- Test-side Godot text parser `parity/GodotText.kt`, plus `RoomParityTest` (9) and `GameDataParityTest` (15).

**Problems and fixes:**
- Kotlin nested comments: `/*` inside KDoc paths (`enemy_types/*.tres`) opened comments that never closed. Reworded.
- zsh aborted a command line on an unquoted `--include=*.kt` glob. Quote globs.
- **External edit at 16:07** to `build.gradle.kts`/`settings.gradle.kts` (Android Studio "Configure Kotlin"): duplicate plugin, `jvmToolchain(8)`. It broke the build. Asked the user; **reverted with approval**. User advised to dismiss that prompt in future.
- First parity run: 3 failures.
  - **Real data error:** the Adrenaline description is missing an empty line. Fixed.
  - **Test bugs:** `Array[PackedScene]` contains `]`; `=[` without a space; an over-broad call regex. Fixed.
- My hand-computed tile total (12045) was wrong; the correct sum from the per-room counts is 10565. I also removed a meaningless filler assertion I had written.
- Mutation check: changed a weapon value and a tile. Both caught; restored. The converter is reproducible.

**Results:** `:logic:test` 66/66. The full build is clean. The original is untouched.

**Next:** Phase 4 (room rendering + camera, wiring the game loop into `:core`) to complete D1.

## 2026-10-15 — Session 6: Phase 4 (rooms and camera)

**User:** "continue with Phase 4. Font i guess is fine for now, fix the left-panned music and i have to deliver a first part (not the whole game just maybe the start of the game and the menu) until wednesday morning."

**Decisions recorded:**
- O1: fonts are fine for now (keep Q6).
- O2: centre the music (D13).
- O3: first delivery **Wed 2026-10-21 morning**, covering the menu and the start of the game. D1 scope revised in plan §10.

**Phase 4, on branch `phase-4-rooms-camera`:**
- Read Godot `camera_2d.cpp`: `get_camera_transform`, `_update_scroll`, notifications. With smoothing on, it updates once per physics tick in the internal physics process; `reset_smoothing` = `_update_scroll` + snap; ENTER_TREE sets first = true.
- `CameraRig` (logic) + `CameraRigTest` (replays the `v4_camera` probe: limits, 70 smoothing ticks, reset; integer room limits).
- Default clear colour confirmed from `main.cpp`: (0.3, 0.3, 0.3), not overridden by the project.
- `:core`: `GodotView` (y-down), `RoomRenderer`, `LoopScreen`, `RoomViewerScreen`; start-screen option on desktop (`-Psos.screen=rooms`) and Android (`-e screen rooms`); `RoomCaptureHarness` (`-Psos.captureRooms`).
- Godot probe `v10_room_screens` (windowed; a Godot window appears briefly) + `tools/compare_room_screens.py`.

**Pixel-comparison iterations:**
1. 2/40 identical. Two causes:
   - The probe's SubViewport used linear filtering. Fixed by setting Nearest, as the root viewport does.
   - The corner views were never limited (enterTree snap).
2. 0/40: seams from atlas bleeding at half-pixel positions. Found Godot's `use_texture_padding` (`tile_set.cpp`, default true) and implemented `PaddedTileAtlas`. Also, `reset_smoothing` only takes effect on the next update, so the harness now advances one tick per frame.
3. **34/40 identical.** The remaining 6 have half-pixel x camera positions. Tried ±0.01 and ±0.25 px biases: no change. ~96 % of the differing pixels are exact 1-px texel shifts. Accepted as D14 to protect the deadline.

**Also:**
- Reference PNGs re-saved losslessly optimised (9.6 MB, kept in git).
- Emulator black screenshots were caused by the device sleeping. Fixed with `KEYCODE_WAKEUP` + `svc power stayon true`.

**Results:** 72 tests pass; the build is clean; the emulator room viewer works; the original is untouched.

**Next:** D1. Main menu, tutorial, options, centred music, then the level-1 start screen.

## 2026-10-15 — Session 7: Delivery 1 (menu + start of the game)

**User:** "continue, walking is more important than the retro effect". Branch `d1-menu-and-start` (from `phase-4-rooms-camera`).

**Walking:**
- Read Godot `character_body_2d.cpp` (`move_and_slide`, grounded/floating, floor snap), `physics_body_2d.cpp` (`move_and_collide` cancel-sliding) and `godot_space_2d.cpp` (`test_body_motion`: recovery 4×, 40 %, min contact depth margin × 0.05, 8-step bisection with margin 0, rest contact at the unsafe position; `TEST_MOTION_MARGIN_MIN_VALUE` 0.0001).
- Implemented `logic/physics` (exact TOI via a ray vs rounded-rectangle Minkowski region, fed into Godot's bisection) and `KinematicBody`.
- First replay of the 9 walking traces: max error 0.073 px. Then `Player` + `FrameAnimator`; end-to-end replay through `GameLoop`: frames identical. Committed `73b81a9`.

**UI and audio:**
- Fetched `default_theme.cpp`, Godot's `OpenSans_SemiBold.woff2` (converted with fontTools) and the slider grabber SVGs.
- Downloaded Montserrat (JulietaUla repo) and JetBrains Mono NL (release v2.304 zip; the raw URL had returned 404). OFL licences copied.
- Added gdx-freetype (core, Android natives per ABI, desktop natives).
- Wrote `Fonts`, `StyleBoxFlat`/`StyleBoxLine`, `UiKit`, `SettingsView`, `HudView`, `PauseView`, `MainMenuScreen`, `OptionsScreen`, `GameScreen`, `KeyboardInput`, `TouchStick`, `AudioBuses`, `MusicDirector`. Removed `MenuBackdropScreen`.
- Dev start screens: `tutorial`, `options`, `paused`, `game`.
- Found the Godot LabelSettings rule: when label_settings is set, its font size wins over the theme override, so the tutorial text is 16 px.

**Godot comparison:**
- Probe `v11_ui_screens` (windowed; it crashes on exit after saving, which is harmless).
- Fixed after comparing: tutorial blank line, Exit text, title shadow (stamped halo), +3 line spacing, VBox spacing, vertical separators, `Locale.ROOT` formatting.
- The Godot game-start render also shows the original's stuck pause panel (V1 confirmed visually).

**Emulator:**
- Full flow tested (audio on). Logcat errors were system-only.
- Mistakes: wrong tap coordinates first; a tap in the bottom gesture zone opened Gemini (risk D16).
- Added slot selection (keys 1–5, taps).

**Results:** 74 tests pass; the build is clean; `DELIVERY_D1.md` written. Status and plan updated (D15–D17).

**Not done:** the CRT shader (optional before Wednesday); physical device.

## 2026-10-15 — Session 8: merge to main

**User:** "merge into main".

- Fast-forwarded `main` to `d1-menu-and-start`, bringing in Phases 0, 2, 3, 4 and Delivery 1 (no merge commit needed: the branches are linear).
- The phase branches are kept for reference: `phase-0-godot-reference`, `phase-2-runtime-foundation`, `phase-3-data-and-rooms`, `phase-4-rooms-camera`, `d1-menu-and-start`.
- Verified on `main` after the merge: build and all tests pass.
- From now on, new work branches off `main`.

## 2026-10-15 — Session 9: questions answered, stopping for the week

**User:**
- Asked which GitHub repo we work on. **Answer: none.** The repo is local only (`git init` in session 3, no remote, nothing pushed); `gh` is not installed. The original folder name suggests a GitHub ZIP download of `2026-Game_of_the_year`, but it has no `.git` data. If a remote is wanted later: ask for the repo URL and visibility first (recommend private: the original team's code and assets, music rights R15). Push only after explicit confirmation.
- "stop for now. it's fine. Just log everything in our log for next week so you know where to continue from."

---

# HANDOFF — where to continue (written 2026-10-15)

## State
- `main` (`ddd3d62` + this log commit) contains everything: audit, Phases 0–4 and **Delivery 1 (ready for Wednesday 2026-10-21 morning)**. Clean build; **74 tests pass**.
- Phase branches are kept for reference (not needed): `phase-0-godot-reference`, `phase-2-runtime-foundation`, `phase-3-data-and-rooms`, `phase-4-rooms-camera`, `d1-menu-and-start`. **New work: branch off `main`.**
- Delivery documents: `DELIVERY_D1.md` (hand-over note), `MIGRATION_STATUS.md` (status, tests, differences register D1–D17, decisions), `MIGRATION_PLAN.md` (audit, phases, §10 delivery schedule).

## Open questions for the user
1. Port the "Cool thingo" CRT shader before Wednesday, or start D2? (Asked; not answered.)
2. GitHub remote: none so far; only if the user asks.
3. Delete the old phase branches? (Offered; not answered.)

## Next work, in priority order
1. *(Optional, before Wed 2026-10-21)* **CRT shader** (`shader_goesbrrrr.gdshader` → GLSL ES on a FrameBuffer; menu only). Notes: use texture2D (no textureLod), `highp` for the hash noise, check the FRAGCOORD origin, keep the scene's parameter values (curvature 0.0, etc.).
2. **D2 (Wed 2026-11-04): rest of Phase 5 + Phase 6.**
   - Dash NONE mini-slide, SHORT, MEDIUM (with the **D-B2 fix**: `can_take_dmg = true` when the slide ends, without the blue tint), LONG (teleport to the cursor; on Android the right-half "cursor" touch, Q1).
   - Ghost trail (every 0.15 s, fade 0.75 s, grey modulate).
   - Parries NORMAL/MEDIUM/CHARGE (B5–B7 rules).
   - Invulnerability flicker, `take_dmg`.
   - Golden traces already exist in `tools/godot-reference/results/v9_player_traces.json` (dash scenarios incl. dash into walls with/without clamp, NONE mini-slide, MEDIUM, parries, error paths).
   - **Input caveat (V15):** in those traces an edge action pressed at tick t is seen at tick t+1 (`action_press` semantics); held keys are seen at tick t.
   - Extend `PlayerTraceTest` to the dash/parry scenarios.
   - Dash velocity changes depend on `move_and_slide` velocity corrections (floor/ceiling/wall rules); these are already ported in `KinematicBody`.
3. Then, as in plan §10:
   - D3: weapons, inventory, interaction, HUD ammo; basic enemies with navigation (port A*/funnel with search limits; golden paths in `v8_navigation.json`).
   - D4: ghost, spawner, King Rotta; level generation (+ verify Godot's Area2D result for exactly touching ModuleBoxes; `Rect.overlaps` is strict for now).
   - D5: upgrades, consumables, death/win, remaining menus and audio.
   - D6: Android hardening + validation on a physical phone.

## How to work (environment)
- Gradle: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"`, then `./gradlew :logic:test :core:test :app:assembleDebug :desktop:installDist --warning-mode all`.
- **Desktop run:**
  - `./gradlew :desktop:run [-Psos.screen=menu|game|tutorial|options|paused|rooms] [-Psos.room=ID] [-Psos.window=WxH]`
  - screenshot: `-Psos.screenshot=/abs/path.png -Psos.screenshotFrame=N` (the 960×540 window = 1920×1080 back buffer on this Retina Mac)
  - room capture: `-Psos.captureRooms=/dir`, then `python3 -I tools/compare_room_screens.py /dir`
- **Emulator:**
  - start: `~/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_37.0 -no-window -no-boot-anim -no-snapshot-load -no-snapshot-save` (run in background; never touch the user's Quick Boot snapshot)
  - then: `adb wait-for-device`; wake with `adb shell input keyevent KEYCODE_WAKEUP; adb shell svc power stayon true`
  - dev start: `adb shell am start -n ro.klooseduard.streetsofsibiu/.AndroidLauncher -e screen game|rooms`
  - screenshot: `adb exec-out screencap -p > file.png`
  - geometry: the view is 1920×1080 at x offset 240 on the 2400×1080 screen
  - avoid taps in the bottom ~84 px (system gestures)
  - stop with `adb emu kill`
- **Godot reference (4.6.1, never touch the original):**
  - `tools/godot-reference/setup_copy.sh` recreates `project-copy/`
  - `tools/godot-reference/run_probe.sh <probe> [--windowed]`
  - probes in `tools/godot-reference/probes/`, results in `results/`, MIT engine sources in `engine-source/` (the porting reference: read the source before porting a behaviour)
- Original Godot project: `2026-Game_of_the_year-main/newgame/`, read-only. Check after each session with `find 2026-Game_of_the_year-main -newer 2026-Game_of_the_year-main.zip` (must print nothing).

## Gotchas learned (do not repeat)
- **zsh:** an unquoted glob with no match aborts the whole command line (`--include='*.kt'`, `rm dir/*.png`). Quote it or use `find -delete`.
- **Kotlin:** `/*` inside KDoc opens a nested comment (e.g. "enemy_types/*.tres").
- **Android Studio "Configure Kotlin in Project" breaks the build** (duplicate `kotlin("jvm")`, `jvmToolchain(8)`). Revert `build.gradle.kts`/`settings.gradle.kts` if it reappears (ask the user first).
- **Godot probes:**
  - new `class_name` scripts need an editor import → extend `"res://probes/probe_base.gd"` by path;
  - the headless root viewport is 64×64 → use a 1920×1080 SubViewport;
  - a SubViewport defaults to **linear** filtering → set Nearest;
  - wait for the navigation map sync (`map_get_iteration_id`);
  - windowed probes may crash at exit after saving (harmless).
- `String.format` uses the Mac's locale (comma decimals) → always `Locale.ROOT`.
- The emulator sleeps, giving black screenshots → wake + `svc power stayon true`.
- **Black screen in Android Studio's Device Manager (reported 2026-10-15):** the AVD uses Quick Boot (`fastboot.forceFastBoot=yes`) and resumed a `default_boot` snapshot after my headless SwiftShader runs. The emulator log showed `Failed to find ColorBuffer` / `invalid color buffer`. Fix for the user: power button → **Cold Boot Now** → if needed, switch Graphics Hardware/Software. **My runs must use `-no-snapshot-load -no-snapshot-save`** and be stopped (`adb emu kill`) before the user opens the emulator.
- When transcribing from `.tscn`, do not filter out blank lines: multi-line strings contain them (the tutorial text bug).

## Constraints recap
- Deliver every two weeks (D1 Wed 2026-10-21; then 11-04, 11-18, 12-02, 12-16, 2027-01-13 per plan §10, to confirm).
- No Android phone (Apple devices only): emulator + desktop; physical-device validation deferred (D11).
- Decisions in force: Q1–Q9, B1/B2/B11/B18 fixed; O1 fonts kept (Montserrat etc.); O2 music centred (D13).
- Log every session here; keep `MIGRATION_STATUS.md` in sync.

## 2026-10-15 — Session 10: black screen in Device Manager (diagnosed)

**User:** the virtual phone shows a black screen when started from Android Studio's Device Manager.

**Diagnosis (via adb on the running instance; Android Studio had launched it with `-qt-hide-window`, embedded in Running Devices):**
1. The phone had booted (`sys.boot_completed=1`) but the **display was off** (`mWakefulness=Asleep`, screen OFF).
2. After waking, Android still drew black. Quick Boot had restored a `default_boot` snapshot from 16:11 (uptime 31 min), with an **old build of our app (Phase 1 era) in the foreground**. That app's GL surface did not render after the snapshot restore.

**Fix applied:**
- Woke the screen.
- Force-stopped and restarted the app: it renders.
- Installed the current build (`:app:installDebug` from `main`): the Delivery 1 menu shows.

**Verified:**
- Screen off → on with today's build pauses and resumes correctly (`AndroidGraphics: paused/resumed`, frame redrawn). **Not a game bug.**
- The emulator-only cause is the snapshot restore and screen sleep.

**For the user:**
- If it happens again: press the emulator's power button. If the game is still black, restart it, or use **Cold Boot Now**.
- After rebuilding, press Run (or `./gradlew :app:installDebug`) so the emulator has the current build. The Quick Boot snapshot may otherwise bring back an old one.

## 2026-10-20 — Session 11: progress summary for the teacher

**User:** "check our progress and explain me what we have done until now. I have to explain it tomorrow to my teacher."

- Re-read the plan, status, delivery note and log; no code changes since 2026-10-15.
- Re-ran `:logic:test :core:test :app:assembleDebug`: build OK, **74 tests, 0 failures**. Original project still untouched.
- Gave the user a plain-language summary of Phases 0–4 and Delivery 1 for the presentation on Wed 2026-10-21.
- **User:** "make a short slide deck for tomorrow". Made a 9-slide deck with speaker notes: project, method, progress table, Delivery 1 features, key numbers, decisions, roadmap D2–D6, demo. Placeholder left: `[Your name]` on the cover.

## 2026-10-20 — Session 12: code comments removed (branch `remove-code-comments`)

**User (in Romanian):** write the progress so far in Romanian for the teacher, and "I would prefer you remove the comments from the code."

**Done:**
- Branch `remove-code-comments` from `main`.
- Removed all comments (line, block, KDoc; Python `#` comments and docstrings; GDScript `#`/`##`; shell comments except the shebang) from our own code: 61 Kotlin files, 6 Gradle scripts, 3 Python tools, 10 Godot probes, 2 shell scripts. Used a string-aware stripper (scratchpad, not committed), so `"res://…"` and raw strings were not touched.
- `tools/convert_rooms.py` no longer emits comments into `GeneratedRooms.kt`; regenerating gives a byte-identical file.
- Not touched: the original Godot project, the Godot engine sources (MIT licence headers), the Gradle wrapper (`gradlew`, `gradlew.bat`), config files (XML, `.properties`, `.toml`, keep rules, `.gitignore`) and the Markdown documents.

**Checks:**
- Every remaining line is an original line, at most with a trailing comment cut off; every deleted line was a comment, docstring or blank.
- Python files parse; `bash -n` OK on the shell scripts; Godot 4.6.1 `--check-only` OK on all 10 probes (sanity-checked that it does catch a broken script).
- Clean build `:logic:test :core:test :app:assembleDebug :desktop:installDist --warning-mode all`: OK, **74 tests, 0 failures**. Original project untouched.

**Note for future sessions:** the code has no comments now, by the user's choice. The explanations (Godot source references, why a behaviour is ported a certain way) remain in this log, `MIGRATION_PLAN.md`, `MIGRATION_STATUS.md`, `tools/godot-reference/README.md` and the git history (`main` before this branch). Do not add comments to new code unless the user asks.

## 2026-11-06 — Session 13: Delivery 2 (branch `d2-dash-parry-ghost-trail`)

**User:** continue with the next implementation, new branch from main, follow the plan.

- Asked about the unmerged `remove-code-comments` branch; user chose "merge first". Merged it into `main` (`782d5cb`), branched `d2-dash-parry-ghost-trail`, no comments in new code.
- Plan §10: D2 = rest of Phase 5 + Phase 6 (dash, parry, ghost trail, touch controls). Implemented `Player` per `player.gd` (see `DELIVERY_D2.md`).
- Found by the dash traces: Godot's SAT gives **two contacts** for horizontal-normal face contacts (edge–edge `_generate_contacts_edge_edge`); ported. Fetched `godot_collision_solver_2d_sat.cpp` (4.6.1-stable, MIT) into `tools/godot-reference/engine-source/modules/godot_physics_2d/`.
- Trace test details: the probe applies the clamp *before* the snapshot; edge-triggered timer states (`can_take_dmg` after the 0.2 s parry timer) are compared with ±1 tick because Godot's idle deltas jitter.
- Open: D18 (dash teleported into a 2-tile wall next to a Preventer ends up to 30 px from Godot's position; cause unconfirmed).
- Emulator: started with `-no-snapshot-load -no-snapshot-save`, stopped with `adb emu kill`. A "System UI isn't responding" dialog appeared (software rendering, not the game); dismissed with Wait.
- Results: `:logic:test :core:test :app:assembleDebug :desktop:installDist` OK, 101 tests, 0 failures; original project untouched.
- Next: D3 (weapons, bullets, inventory, interaction, HUD ammo; basic enemies with navigation), due 2026-11-19.

## 2026-11-06 — Session 14: history rewritten to remove tool attribution

- On request, rewrote all branches: removed the co-author and session trailers from every commit message and the artifact link from `MIGRATION_LOG.md` (all revisions). All commit hashes changed; content is otherwise identical.
- Re-checked messages and file contents of every revision: no match. Authors and committers are only `klooseduard95`.
- From now on commits and pull requests carry no attribution lines.

## 2026-11-06 — Session 15: Delivery 3 started (branch `d3-weapons-inventory-enemies`), milestone 1: weapons

**User:** start Delivery 3 on a new branch; never write any co-author or tool reference (saved to memory).

- Branch from `main`. Plan §10 D3 = Phases 7 and 8 (weapons, bullets, inventory, interaction, HUD; enemies with navigation).
- Done in `:logic`: `HeldWeapon` (shoot, ammo, reload, crit, damage formula, chainsaw ramp with real-time decay, sniper empties the magazine), `Bullet` + `BulletSystem` (movement, range, wall/hitbox/enemy-body rules from `bullet.gd`, hit detection at the start of the next physics tick like Godot's Area2D signals; capsule r11/h32 along travel, r36/h92 perpendicular for melee), `Inventory` (slots, equip/unequip modifiers, `add_item`, `swap_item`; B11 fix: fresh instances; B10 preserved), `Player` hooks (shoot while held, reload on press, aim at the cursor).
- Done in `:core`: left mouse / right-half touch hold = shoot, bullet drawing (melee shows the weapon icon), HUD inventory icons and ammo label states ("Ammo: a / b", "∞", "Reloading..."), R button on Android, weapon sounds. Dev switch `-Psos.items=primary_medium,Knife` (desktop) / `-e items ...` (Android) since pickups do not exist yet; the screenshot harness can script touches (`100:touch:800:270,111:untouch:800:270`).
- Tests: 17 new weapon/inventory/bullet tests; crit rate measured 20.1 % for the sniper (expected 20 %).
- Not done yet in D3: ground items and interaction (E), consumables activation, enemies (stats, AI, navigation, projectiles, health bars), enemy hitboxes as `BulletTarget`.

## 2026-11-06 — Session 16: Delivery 3, milestone 2: ground items, interaction, consumables

**User:** continue with ground items and interaction.

- Ported `interactable.gd`, `interacting_component.gd` and `item_placeholder.gd` (GameItem) to `:logic` (`Interaction.kt`):
  - the interact range is a circle of r 45 (30 × 1.5) against the item's Interactable circle of r 95, so an item is offered up to 140 px away;
  - overlaps are evaluated at the start of the physics tick (area signals); the list keeps entry order and is sorted by distance every idle frame;
  - E acts on the first entry; the label keeps its previous text if the first entry is not interactable;
  - picking up: `add_item` into the first free matching slot (the ground item is freed), otherwise `swap_item` with the selected slot: the old item stays on the ground as "Switch with X". B11: fresh instances.
- Consumables (`consumable_item.gd`): used on the press, Health only below max HP (capped by the `max_hp` stat), negative HP applies directly (stun grenade), shield, timed buffs and the Adrenaline after-effect; potion sound; the slot empties. `slown_enemy` is tracked on the player (`slownEnemy`) for the enemies.
- `ItemDef` interface for weapons and consumables.
- Core: ground item sprites at native size, label 42 px below the player (default font 16), E key and an E button on Android, dev switch `-Psos.ground="primary_sniper@120,0;consumable_health@-300,0"` (desktop) / `-e ground ...` (Android), offsets from the spawn-room centre. Ground items are cleared when a level is generated (B12), dev items are spawned after that.
- Tests: 17 new (interaction range and label, nearest first, pick up, swap rules, every consumable). Screenshots checked on desktop: label "Pick up Sniper Rifle", pick-up puts the sniper in slot 1 with "Ammo: 1 / 1".
- Still open in D3: enemies (Phase 8) and enemy hitboxes as bullet targets.

## 2026-11-06 — Session 17: Delivery 3, milestone 3: navigation (enemy pathfinding)

**User:** start on the enemies. Enemies need `NavigationAgent2D`, which was not ported yet (plan E4), so navigation came first.

- Fetched the missing Godot 4.6.1 sources (MIT) into `tools/godot-reference/engine-source/`: `servers/nav_heap.h`, `modules/navigation_2d/2d/nav_map_builder_2d.cpp`, `nav_region_builder_2d.cpp`, `nav_mesh_queries_2d.h`, `nav_base_iteration_2d.h`, `nav_utils_2d.h`, `triangle2.cpp`, `nav_agent_2d.cpp`, `nav_region_2d.cpp`.
- `logic/nav`:
  - `NavMesh`: one square polygon per walkable cell (tile nav polygon is the full tile, vertex order (+,+), (−,+), (−,−), (+,−)); neighbours linked through shared edges in the order Godot's map builder inserts them.
  - `NavQuery`: Godot's A* with its heap (`nav_heap.h`), f/h-cost tie-break, `path_search_max_polygons` / `path_search_max_distance` (partial path to the closest reachable polygon), corridor funnel and `_query_task_clip_path` (this is why paths contain a point at every portal crossing). Costs are rounded to float32, which Godot uses.
  - `NavAgent`: `NavigationAgent2D` target/waypoint logic (path_desired 20, target_desired 10, path_max_distance 100).
  - `RoomNav.mesh(room)`.
- **The A* tie-breaks depend on the order of the regions** (one region per tile). The order that reproduces Godot is the order of the cells in the `.tscn` `tile_map_data`, not row-major. `tools/convert_rooms.py` now also emits `order = "x,y,…"` for each room (`TileGrid.cellOrder`); regenerating changed only those 20 lines of `GeneratedRooms.kt`.
- Results against Godot: **120 of 120** recorded paths (limited to 500 px and unlimited, 5 rooms) identical, worst deviation 0.001 px; walkable tile counts equal; both recorded chase traces (agent + floating `move_and_slide`) match within 0.0002 px, including the `is_navigation_finished` flag.
- Next: enemy data (stats, scaling, size roll), `BasicEnemy` AI (agro tick, line of sight, attack loop, projectiles), health bar, death, hitboxes as bullet targets, spawning from the room spawn nodes, rendering and sounds.

## 2026-11-06 — Session 18: Delivery 3, milestone 4: basic enemies

**User:** continue with the enemies (after navigation).

- `:logic` `Enemy` + `EnemySystem` (`Enemy.kt`, `EnemySystem.kt`), from `IEnemy.gd`, `enemy.gd`, `EnemyHitbox.gd`, `enemy_projectile.gd`, `EnemySpawnNode.gd`:
  - Stats with per-level scaling (rat hp +3 dmg +1, pigeon +2/+1, thief and criminal +3/+1.5) and the size roll (10 % stay, 75 % → 1.25, 15 % → 1.5; a 1.25 then has a 15 % chance of 1.5; hp and damage bonuses as in the script). The random calls are made in the original order.
  - AI: 1 s tick, aggro circle (vision × 10, scaled), line of sight as a ray that walls, other enemies and the player block; `agro += (11 − agro) / 3` gives 0 → 3 → 5 → 7 → 8 → 9, −1 per tick without sight, idle at 0; path target is set while agro > 0; velocity = direction to the next path point × walkSpeed × `slownEnemy`; floating `move_and_slide` with a circle collider of r 10 × size.
  - Attack loop: the hit range is an area (r = reach × size) that fires when the player enters; it is disabled (deferred) during windup and cooldown and re-enabled afterwards, so attacks repeat while the player stays in reach (V6). The projectile is spawned after the windup at the player's position at that moment.
  - Projectiles: speed in px per tick, life timer, piercing rules, damage to the player with a 0.1 s flicker, walls free non-piercing ones; the rectangle shape is shared, so every live projectile uses the size of the latest spawned one (E12).
  - Sprite animation: the 15-tick frame logic per type, including the `!row` quirk for thief and criminal.
  - Health bar hidden until the first damage, tween 0.4 s; death: count −1, damage and speed 0, 0.3 s fade, removal. Hitbox (circle r 27) is hit first by bullets, the body (circle r 10) blocks ranged bullets and not melee ones.
  - `EnemySystem.spawnFromNode` follows the level spawn tables (ghost and marshmallow are skipped until Phase 9).
- `StaticWorld` now supports dynamic round obstacles (the player capsule and enemy circles) so enemies and the player collide with each other; boxes gained an inflate radius for rounded shapes.
- `:core`: enemies, health bars and projectiles are drawn; enemy sounds (Rat, Pigeon, Grunt, 30 % CeTelefonAi) play non-positionally; dev switch `-Psos.enemies="rat@300,0;pigeon@-300,100"` (desktop) / `-e enemies ...` (Android), offsets from the spawn-room centre.
- Tests: 17 new enemy tests (scaling, χ² of the size roll over 20 000 spawns: 0.48 against a critical value of 13.8, agro sequence, line of sight, chase, attack loop, projectile rules, death, collision with the player, spawn tables). Screenshot on desktop shows all four types chasing and hurting the player.
- Not done in D3: enemy hitbox/body hits for chainsaw ramp are wired through `BulletTarget`; the spawn of enemies from rooms during level generation belongs to Phase 10 (D4).

## 2026-11-06 — Session 19: Delivery 3 wrap-up and merge

- Emulator pass (API 37, `-no-snapshot-load -no-snapshot-save`): weapons, enemies and the four action buttons work, no crash. A first launch with `;` inside an `adb shell` extra failed because the device shell split the command; escape it as `\;`. A tap near the bottom edge had earlier opened the system assistant (D16).
- Wrote `DELIVERY_D3.md`, updated `MIGRATION_STATUS.md` (phases 7 and 8 done; D21, D22).
- Merged `d3-weapons-inventory-enemies` into `main`.
- Next: D4 (due 2026-12-03): ghost, manhole spawner, King Rotta; level generation, warps, barricades, exits.

## 2026-12-08 — Session 20: schedule review, phone fixes, Delivery 4 (Phases 9–11, end screens)

**User:** the complete app is presented in two weeks (final date set to 2026-12-23), with another presentation tomorrow (2026-12-09); speed up. At the last presentation the aim did not work (you could not choose where to shoot) and the controls were off-screen on the right. The team now tests everything on an Android phone. Continue the implementation.

- Schedule review: D1–D3 done; D4 (due 2026-12-03) had not started (no work since 2026-11-06). Revised plan §10.1: D4 now (2026-12-09), final 2026-12-23 with code freeze 2026-12-22. Memory updated: the team has a phone.
- Branch `d4-fixes-and-levels` from `main`.
- **Aim bug:** `AimInput` unprojected through the Stage viewport (y-up) but the game used the value as a y-down offset from the camera's top-left, so the vertical aim was mirrored. Fixed in `toView`. Added a crosshair drawn while a touch aims.
- **Controls off-screen:** targetSdk 37 means edge-to-edge; the buttons sat at fixed 1920-px positions, under the navigation bar or cutout on some phones. `AndroidLauncher` now uses `renderUnderCutout`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS`, hides the system bars with `WindowInsetsController` and records insets in `core.platform.SafeArea`; `GameScreen.layoutControls()` anchors the pause and action buttons to the visible safe rectangle every frame. Emulator check with the tall-cutout and 3-button-nav overlays: all visible; overlays restored afterwards.
- **Phase 10:** `LevelGenerator` (port of `Module.generateFromNode/generateAll`, including the random calls for disabled doors and the bin roll), `LevelRoom`/`LevelDoor`, barricade cells; `RoomInstance` (collision with barricades, own `EnemySystem` and nav mesh, enemies from spawn nodes, exit spawners, warp doors with enter detection, fixtures). `EnemySystem.onEnemyCountChanged` mirrors the `enemyCount` setter. GameScreen: level generation per level, warp sequence with 0.25 s fades, camera limits per room, room clear → 1 s → rewards → exit/warps, level 8 → King Rotta, level 9 → win.
- **Phase 11:** `UpgradeWindow` (layout from `upgrade_card.tscn`/`select_upgrade_scene.tscn`), queue of reward pools with the 0.1 s pausable gaps, card effects (drop item, dash, parry, permanent buff).
- **Phase 12 (part):** `DeathView` (death/win) and `PlayerStatsText` (same text as `death_screen.gd`/`pause_menu.gd`, including the `int()` truncation of the sniper value). HUD max HP now uses the `max_hp` stat.
- **Phase 9:** ghost (1 s tick, orbs to basic enemies in reach × size, buff is a no-op because `dmgMult` is an int), manhole (1/2/3 minions with 30/50/20 %, every 10 s), King Rotta (attack timer, 30 % charge at 1500 px/s decaying over 0.7 s, volleys, phase 2). Per-type hitbox/body radii, sprite scales and health bar geometry from the scenes (`EnemyTypes.shape`).
- Dev switches: `level`, `reward`, `room=exit` (game screen), plumbed for desktop and Android.
- Found while testing: picking up the knife needs slot 3 selected (secondary slot holds Punch) — original behaviour, noted in the delivery note.
- Tests: 161, 0 failures (`LevelGeneratorTest`, `BossAndLevelFlowTest`). `:app:assembleDebug` OK.
- Docs: `DELIVERY_D4.md`, `MIGRATION_STATUS.md` (phases 9–14, D23–D28), plan §10.1.

### HANDOFF (2026-12-08)
- Next: feedback from 2026-12-09; CRT shader; release APK with R8 (`./gradlew :app:assembleRelease`, check keep rules for libGDX/freetype); performance in the largest room; Phase 14 checklist on the team's phone.
- Emulator overlays for layout checks: `adb shell cmd overlay enable com.android.internal.display.cutout.emulation.tall` and `adb shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.threebutton`; restore with `disable …tall` and `enable-exclusive --category …navbar.gestural`.
- 2026-12-08: at the user's request, pushed `main` to `origin` (github.com/klooseduard95/streets-of-sibiu): `d374de3..a894fbf`.

## Session 21 — 2026-12-09: stuck between levels on the phone

- Report: the team could not get from one level to the next on the phone.
- Probe (temporary test, removed): 2,956 rooms across levels 1–8; every room reports cleared once its enemies die, and no enemy spawns inside a wall or outside its room. Level flow logic is sound.
- Desktop run (level 1/2, `room=exit`, scripted taps; on this Mac the harness taps use logical pixels, half the 1920×1080 back buffer): the reward weapon drops at the player's feet, often right on the manhole. E then offers the nearest interactable, the item. A knife cannot be picked up unless slot 3 is selected (original behaviour), so E did nothing and "Exit Level" was never offered.
- Fix (difference D29): secondary weapons swap with slot 3 regardless of selection (`Inventory.swapItemAt`); `Interactable.canUse` ranks unusable items last; fixtures win ties; `RoomInstance.addExit` moves items on the manhole to a free, nav-reachable spot beside it.
- Tests: 4 new (InteractionTest ×3, BossAndLevelFlowTest ×1, 200 generated exit rooms). Totals: 165 tests, 0 failures; `:app:assembleDebug` OK.
- Verified on desktop: level 1 exit shows the knife below the manhole, label "Exit Level", E loads level 2.
- Installed on the team's phone (moto g15); the user confirmed level 1 → 2 works. Committed and pushed to `main` at the user's request.
- Follow-up report: "the level order is wrong and the spawn is in the wrong area". Room centres checked against collision for all 20 rooms: none is inside a wall; the original also places the player at the SpawnRoom centre (`getRoomCenter()`), so the normal spawn matches. Cause: the dev switches (`room=exit`, `reward`, `ground`, `enemies`) were applied on every generated level, so after the exit each new level started in its exit room with the enemies already dead. They now apply only to the first level of a run (Retry starts a new run). Desktop check: level 1 exit → level 2 starts in SpawnRoom. Installed on the phone; the user confirmed it works. Committed and pushed to `main` at the user's request.
- Question: "how do I start the game in the menu instead of directly in a level". No code change needed: the default start screen is `menu` (desktop `sos.screen`, Android extra `screen`), and the Android Studio run configuration passes no extras. The phone opened in a level because the last test launch used `adb shell am start ... -e screen game -e room exit`; Android keeps that intent for the task, so resuming from Recents or relaunching the live activity reuses it. Fix: force-stop the app and open it from the icon, or launch it without extras.

## 2026-12-21 — Session 22: final schedule to 2027-01-13, G1 CRT shader

**User:** the whole project is presented on 13 January. The game must be complete and working, and we need a PowerPoint deck with the whole development journey, how AI was used, the prompts and a Gantt chart. Start step by step with each thing to implement and generate.
- Decisions (asked 2026-12-21): the AI tool is named explicitly in the deck only (code, commits and docs stay free of attribution); the timeline covers the original Godot game and the port; no new feedback from 2026-12-09; the deck uses the game's look (dark, pixel art, screenshots), editable `.pptx`.
- Assumed: the final presentation moved from 2026-12-23 to 2027-01-13. Plan §10.2 written: G1–G6 (game) and P1–P6 (presentation), code freeze 2027-01-10.
- Baseline on `main`: 165 tests, 0 failures; `:app:assembleDebug` OK. Branch `final-crt-release-presentation`.
- Godot dates: the zip only carries its last commit date (2026-02-22); `gh` is not installed. Dates for the Godot phase come from the team.
- **G1 CRT shader.** The original `ColorRect` (scene params, curvature 0) sits above the menu and below `TutorialScreen`, ignores the mouse and belongs to the menu scene, so changing scene turns it off. Port: `assets/shaders/crt.vert`/`crt.frag` (line-by-line port, GLSL ES 1.0, `highp` when available), `core.render.CrtOverlay` (FrameBuffer of the viewport in back-buffer pixels, nearest filter, clamp-to-edge; opaque full-viewport pass). `MainMenuScreen` keeps menu actors in a `content` group: CRT on → content drawn into the FBO, shader pass, then the tutorial drawn on top. `crtEnabled` moved from `StreetsOfSibiuGame` into the menu (`crtVisible`), matching the original's reset after Options. Shader compiled lazily on first toggle. Difference D30.
- Desktop run failed: GLFW found no monitor (`glfwGetMonitorPos` NPE). The display was off or locked, so the check was done on the emulator (`-no-window -no-snapshot-load -no-snapshot-save`).
- Emulator check: toggle on (scanlines, vignette, chroma shift, grain, rolling bar), tutorial over the CRT image like Godot, Options without the effect, Go Back → effect off. The first tap after a fresh launch is swallowed on the emulator (already noted: one-time immersive hint).
- Tests: 165, 0 failures; `:app:assembleDebug` OK. Captures kept for the deck: `presentation/media/menu.png`, `presentation/media/menu_crt.png`.
- **G2 lifecycle and register.** Auto-pause on backgrounding and Back = pause were already in place (`GameScreen.pause()`, `GameInput`). Closed the gap during level generation: backgrounding then sets `pauseRequested`, applied when the fade-in ends; `pauseRequested` is now cleared once used (before, the dev `paused` start would have paused every later level too). Register rows checked against the code and tests: D1, D3, D6, D-B1, D-B11, D-B18 marked implemented.
- **Missing feature found: inventory tooltips (D5).** The original sets `tooltip_text` on each filled slot (`[color=coral][u][b]name[/b][/u][/color]\n[color=MintCream]description[/color]`, custom `RichTextLabel` 400 px wide, project tooltip delay 0.1 s, default `TooltipPanel` style from `default_theme.cpp`). Ported in `HudView` (hover on desktop, long-press 0.4 s on touch, no slot selection after a long-press); `setInventory` now takes `InventorySlot(icon, name, description)`. Difference D31. Emulator check: long-press on Punch shows "Punch / 2 Damage / 0.2s Cooldown / 1 Tile Range" above the finger, hides on release, selection unchanged. Tests: 165, 0 failures. Captures: `presentation/media/inventory_tooltip.png`, `presentation/media/level1_spawn.png`.
- **G3 release APK.** The user approved creating the release key. Keystore `~/.android/streets-of-sibiu-release.jks` (PKCS12, RSA 4096, 10 000 days, alias `streetsofsibiu`, DN "CN=Streets of Sibiu, O=Streets of Sibiu Team, C=RO"); random 32-character password in `~/.android/streets-of-sibiu-release.properties`; both mode 600, outside git. Certificate SHA-256 `1F:FC:74:AE:57:2B:8D:E7:2A:12:1C:69:DE:7F:23:30:9E:FD:07:F2:81:05:6A:23:52:02:4F:14:C7:75:FE:B8`. **Back both files up: without them no update of the installed release can be signed.**
- `app/build.gradle.kts` reads the properties file (override with `-Psos.signing=/path`); when it is missing, the release builds unsigned as before. `.gitignore` now excludes `*.jks`, `*.keystore` and the properties file.
- `./gradlew :app:assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (12.1 MB), `apksigner verify`: v1 + v2 OK. R8 only optimises `androidx`, `kotlin`, `kotlinx`, so no keep rules were needed for libGDX or the game.
- Emulator smoke test of the release build (debug build uninstalled first: different signature): launcher icon → menu → tutorial → level 1, stick movement, `-e screen game -e room exit` → both reward windows → E → level 2 spawn room. No crash in logcat.
- Kotlin warning seen in the build (pre-existing): `setDecorFitsSystemWindows` deprecated in `AndroidLauncher`; harmless on API 35+, left as is.
- For the team's phone: the debug build and the release build have different signatures, so uninstall the debug build once before `adb install app/build/outputs/apk/release/app-release.apk` (Android Studio's Run installs the debug build again).
- **G4 performance, part 1 (logic benchmark).** New `PerformanceBudgetTest` (logic): the room with most spawn nodes (`FIGHTROOM_13_BIG`, 7 nodes) and the largest room (`FIGHTROOM_12_BIG`), with the level-8 worst case (5 enemies per node: 35 and 30) and three times that; mixed thieves, criminals, rats, pigeons, ghosts; player invulnerable and moved to the next spawn node every 2 s so the pack keeps re-pathing across the room. First attempts were not realistic and were discarded: enemies placed at the spawn nodes never saw the player (vision range 300), and with a static player they crowd around it and stop (`moving=0`). Result on this Mac (JVM, JIT warm): 35 enemies avg 0.21 ms/frame, p99 2.8 ms; 105 enemies avg 0.61 ms, p99 7.6 ms (budget 16.7 ms at 60 fps). Spikes come from the whole pack re-pathing in the same frame (all spawned together, so their 1 s aggro timers are in phase, as in Godot). The test asserts avg < 4 ms.
- **Perf monitor (dev switch `perf`).** `core.platform.PerfMonitor`: every 5 s logs to logcat tag `SosPerf` the fps, frame-time avg/p95/max, number of frames over 25 ms, game-loop and draw CPU time (`LoopScreen.lastLoopNanos/lastDrawNanos`), enemies in the active room, Java and native heap. Android extra `-e perf 1`, desktop `-Psos.perf=1`. Off by default.
- Emulator stress (release build, 36 enemies in the spawn room): loop avg 0.03–0.08 ms after warm-up; draw ≈ 23 ms and ≈ 36 fps, because the emulator renders in software (SwiftShader). The real render cost has to be measured on the team's phone.
- **G5 phone checklist.** `PHONE_CHECKLIST.md` (in Romanian, for the team): set-up (uninstall the debug build once, install the signed release), test shortcuts (`level`, `room`, `items`, `ground`, `dash`, `parry`, `enemies`, `reward`, `perf`) with the ids accepted by each, and 14 sections A–N with ID, steps, expected result, result and note columns: install/start, menu/options/tutorial/CRT, touch controls (incl. tooltip long-press and the gesture zone D16), all 8 weapons, ground items and all 8 consumables, the 4 dash states, the 4 parry states, every enemy type, rooms and levels 1–8, rewards per level, King Rotta, pause/death/win/retry, Android lifecycle (Home, lock, call, 30 minutes), performance with `perf`. Expected results checked against the code (stun costs the player 20 HP and freezes enemies; thieves shoot, criminals slash; health potion refused at 100 HP as in the original, B8; level reward table from `LevelRules.exitRewards`). The team runs it 2026-12-30 – 2027-01-04; failures go to G6.
- **P1 presentation data.** `presentation/tools/collect_metrics.py` (re-runnable) → `presentation/data/metrics.json` and `commits.tsv`: original 42 scripts / 2,490 lines, 57 scenes, 24 resources; port 8,035 main + 3,595 test lines in 91 Kotlin files; 166 tests; 39 commits on 6 working days; 22 sessions; 36 register rows, 19 original bugs, 18 engine behaviours, 15 verification items, 20 rooms, 10 Godot probes. `timeline.csv` (planned vs actual per delivery and final step; the Godot row has start `TBD`), `prompts.md` (16 real prompts: exact where the transcript or log has the words, otherwise the log summary; what the agent did; result), `ai_workflow.md` (work loop, how fidelity was verified, what the team decided, 8 AI mistakes and how they were caught, limits). Transcripts from October–November no longer exist locally; those prompts come from the log.
- **G4 part 2 (soak) — leak found.** 30-minute soak on the release build (36 enemies, scripted movement/shooting, Retry after every death, ~60 runs): no crash, same process throughout, but native heap grew 57 → 78 MB (~0.7 MB/min) and the Java heap minimum crept up. Cause: `UiKit.flat()` created a new `StyleBoxFlat` (with GPU textures) on every call and kept it until exit, so every new GameScreen, menu, pause/death view and upgrade window added more; plus `Texture(Pixmap)` in `GameScreen` (circle, crosshair) and `SettingsView` (slider grabber) never disposed the source pixmaps. Fix: style boxes cached per parameter set (`FlatKey`), `textureOf(pixmap)` disposes the pixmap after upload. The perf line now also reports `ui styles=N`. A first verification run was invalid (the emulator rebooted itself at ~11:05).
- **P2 figures.** `presentation/tools/make_figures.py` (re-runnable, reads `presentation/data`) → `presentation/figures/*.png|svg`: `gantt` (planned outline vs actual blue vs to-do orange, milestones, today line; colours validated for colour-blind separation on the deck surface #15121c), `architecture` (modules with line counts, assets, tools), `ai_loop` (8-step session loop, team vs agent), `scene_flow` (menu → tutorial → level n → exit/boss → win/death/retry, pause), `tests_growth` (5 → 166 tests per milestone). Fonts from the game (Open Sans, Montserrat). Each figure rendered and checked visually; fixed clipped labels, arrows crossing labels and two glyphs missing from Open Sans.
- **G4 leak fix verified.** 15-minute soak on the fixed release build (same script; the emulator was slow, so it covered ~8 minutes of game time, dozens of Retry cycles): `ui styles` stays at 13, native heap flat at 57 MB (before: 57 → 65 MB over the same 8 minutes), Java heap minimum 3–4 MB (before: rising). `dumpsys meminfo` at the end: native heap 55 MB (before the fix: 77 MB after 30 minutes). No crash, same process throughout.
- **Pause/death panel layout fixed (found while taking screenshots).** The original `PanelContainer` (700×630, `grow_horizontal = 2`) grows symmetrically when its HBox content is wider (buttons + stats ≈ 835 px), the HBox has the default 4 px separation, and `StatsContainer` is itself a `PanelContainer` with the default style (black-ish 0.1/0.6, radius 3, `default_theme.cpp`). The port kept the background at 700 px, so the buttons hung outside the panel on the left, and the stats had no box. Now `buildPanelRow`/`fitPanel` (in `DeathView.kt`, shared with `PauseView`) size the panel to `max(700, content)` around the centre, add the separation and the stats box, radius 3. "YOU WIN" is dark green because the original multiplies the red title colour by a green `modulate`: kept as in the original.
- **P3 screenshots.** Release build on the emulator, dev switches per scene, cropped to the 1920×1080 game view → `presentation/media/`: menu, menu_crt, tutorial, options, level1_spawn, inventory_tooltip, combat, ghost_manhole, boss, upgrade_cards, exit_room, pause, death, win. Enemies placed just outside their vision range so the player survives until the capture. The dash trail could not be captured: adb cannot hold the stick and tap DASH at the same time.
- **P3 demo video.** Two scripted recordings (`adb shell screenrecord`, 3 min) were made and checked frame by frame (AVFoundation frame grabs; no ffmpeg on this Mac). Neither is good enough to show: adb cannot play in real time, so the player dies in the combat and boss scenes, and at the end the player sits beside the manhole out of interaction range, so "Exit Level" never appears. Not kept. Instead `presentation/VIDEO_SHOTLIST.md` (Romanian): how to record on the team's phone with Android's screen recorder and a 12-scene shot list (~2–3 min). `presentation/media/*.mp4` is git-ignored.
- **P4 outline.** `presentation/OUTLINE.md` (Romanian): 19 slides in four acts (the game; Godot → Android; how AI was used, naming the tool on the slides only; timeline and results), each with a sentence title, content, image (from `presentation/media` and `presentation/figures`), speaker notes; 5 backup slides for questions. Placeholders `[[…]]` for the team: members, faculty/course, teacher, Godot period, why a Kotlin/libGDX port rather than a Godot export, how the phone is projected, phone FPS. Numbers checked against the measurements (logic time is from this Mac, the 30-minute run from the emulator, the leak was found by the soak test, not on the phone). Waiting for the team's approval before P5.

## 2026-12-21 — Session 22 (continued): future-features slide and beta validation

**User:** the deck needs a section with features/improvements to implement in the future. We also need a "validation" system: distribute the game to several people for testing and have them leave feedback on their experience, without time for the Play Store. A web hosting with a domain is available for a feedback form, or Google Forms.
- Outline: two new slides, "Validation: N testers played the beta" (17) and "What comes next" (18: game, phone experience, platform/quality; no save of progress or settings exists, as in the original); 21 slides.
- Decisions (asked): distribute from a page on the team's domain; feedback form on their own hosting (PHP), not Google Forms; Feedback button in the menu and on the end screens; crashes attached to the next feedback. Plan §10.2.1 (V1–V5).
- **V1 `beta-site/`:** `index.php` (download, QR if present, install and controls help, Romanian), `feedback.php` (form: play time, level reached, 1–5 ratings for controls/graphics/sound/smoothness/overall, difficulty scale, crash yes/no, recommend, three free texts; auto fields from the game), `results.php` (password login, session cookie httponly/samesite, averages, table, CSV with formula-injection guard, JSON), `lib.php`. Storage: JSONL in `data/responses.php` behind an `<?php exit; ?>` first line, so the data is not readable even on servers that ignore `.htaccess`; no IP stored (rate limit keeps an HMAC of the IP for 10 minutes); honeypot, HMAC-signed form time (3 s – 24 h), 5 submissions per 10 minutes. `.htaccess` (APK MIME type, no listing, deny lib/config), `data/.htaccess`. Helpers in `tools/beta/`: `make_config.php` (random secret, random admin password shown once, config.php mode 600, git-ignored), `build_beta.sh <feedbackUrl>`, `make_qr.py <pageUrl>`. `beta-site/README.md` (Romanian): requirements, set-up, upload, checks, new versions, personal data.
- Local test (`php -S`): pages, APK MIME, prefill, early/honeypot/missing/invalid submissions rejected, valid saved, data file empty over HTTP, login, CSV, HTML escaped. **Bug found by the emulator run, missed by the first curl test:** PHP turns the numeric option keys ('1'…'8') into ints and `h(?string)` under strict types threw, so the form stopped rendering before the submit button. Fixed (`h(mixed)`, string comparisons); now every page is checked to render to `</html>` with 4 selects, 30 radios and the submit button.
- **V2 app:** `core.platform.PlatformInfo`/`Feedback` (link builder, crash summary) with `FeedbackTest` (3 tests); `StreetsOfSibiuGame.openFeedback()`; Feedback buttons (D32); `AndroidLauncher` platform info from `Build`/`BuildConfig` and crash capture (D33); `versionCode 2`, `versionName "1.0-beta1"`, `BuildConfig.FEEDBACK_URL` from `sos.feedbackUrl` (empty in `gradle.properties` → no button). Desktop: `-Psos.feedbackUrl`.
- Emulator end-to-end (release build pointing to `http://10.0.2.2:8765/feedback.php`): installed over 1.0 (same key, higher versionCode); `adb shell am crash` → relaunch → Feedback opened Chrome with `versiune=1.0-beta1`, `telefon=Google sdk_gphone64_arm64`, `android=Android 17 (SDK 37)` and the crash summary (`RemoteServiceException$CrashedByAdbException: shell-induced crash` + frames); Back returns to the game. Landing page and form checked in Chrome on the emulator (portrait).
- Waiting for the team: the domain/folder (for the APK's feedback URL and the QR), then upload.
- **User:** what if the site has no database: where are errors sent and where is all the feedback saved? Answer: in a file on the server (`data/responses.php`, JSONL behind an exit guard); a crash is stored on the phone and travels inside the next feedback, so a crash is only known if the tester presses Feedback afterwards (offered: automatic crash upload on next launch, needs the INTERNET permission, not answered yet).
- **User:** prefers a database so that several people can write feedback at the same time. Noted that the file storage already serialised concurrent writes with a lock; switched anyway, since the hosting has MySQL and a database is easier to query and export.
- `lib.php`: PDO storage. MySQL/MariaDB from `db_dsn`/`db_user`/`db_pass` (utf8mb4, InnoDB, prepared statements, native types); SQLite fallback `data/feedback.sqlite` for local tests only (WAL, busy timeout, denied in `.htaccess`). Tables `feedback` (one column per question, created automatically) and `rate_limit` (HMAC of the IP, 10 minutes). `with_retry()` retries lock/deadlock errors up to 5 times with jitter. Database outages show a clear message on the form ("Serverul nu poate salva acum…") and on the results page ("Baza de date nu răspunde"), never a 500 or a misleading "wrong password". Rate limit configurable (`rate_limit`), default raised from 5 to 30 per 10 minutes per IP, because testers on the same Wi-Fi share one IP.
- `tools/beta/make_config.php` asks for the database host, name, user and password (password hidden; `SOS_DB_*` environment variables for scripted runs). Bug found while testing: `host:port` must become `host=…;port=…` in the PDO DSN; fixed.
- Tests: a throwaway MySQL 9.4 instance (ServBay's binaries, own data dir in the scratchpad, port 3399, stopped and deleted afterwards; the user's own MySQL was not touched) and `php -S` with 8 workers. 40 simultaneous submissions: 40/40 saved in under a second, three runs, Romanian diacritics and emoji intact, results page/CSV/JSON complete, column types checked in `information_schema`. SQLite: the first run lost 1–4 of 40 to "database is locked" on a fresh database (the tester saw the error message, nothing was lost silently); after setting the busy timeout before WAL and adding the retry: 40/40 in three fresh runs.
- `beta-site/README.md`: creating the database and user in cPanel, phpMyAdmin to clear test answers, behaviour when the database is down, local testing with SQLite.
- **User:** yes, add the automatic crash upload.
- App: `INTERNET` permission; `StreetsOfSibiuGame.uploadPendingCrash()` at start-up posts the saved crash once (form-encoded, 10 s timeout, `Gdx.net`) to `crash.php` next to the feedback URL (`Feedback.crashEndpoint`), marks it uploaded only on `HTTP 200 ok`, logs the outcome under `SosCrash`; a new crash resets the flag. The crash is still attached to the next feedback. Debug-only `network_security_config` allows cleartext to 10.0.2.2 and 127.0.0.1 for local tests; release builds keep Android's default (no cleartext), so the site must use HTTPS (`build_beta.sh` refuses non-https URLs). Tests: `FeedbackTest` +2 (endpoint derivation, encoded and capped form).
- Server: `crash.php` (POST only, 405/400/429/503, field limits, shared rate limit), table `crashes` (created automatically), "Rapoarte automate de eroare" section and count in `results.php`, crashes in the JSON export; the beta page and README announce the automatic reports; README now says HTTPS is required.
- Emulator end-to-end: `am crash` → relaunch → nothing arrived. `SosCrash` showed a connect timeout to 10.0.2.2 although Chrome and `nc` from the shell reached the same server: **Android 17's local network protection blocks private addresses for apps targeting SDK 37** (shell and Chrome are exempt). Not an issue for a public domain; for local tests use `adb reverse tcp:PORT tcp:PORT` and `http://127.0.0.1:PORT/…` (added to the debug network config).
- **Real crash found by the new reporter:** when the activity is destroyed before the first frame (app opened and left immediately), libGDX calls `dispose()` without `create()`, and `ui.dispose()` threw a NullPointerException (also `pause()`/`resume()` used `music`). Fixed with `isInitialized` guards. That crash was then uploaded automatically on the next launch: `HTTP 200 ok`, stored with phone model and Android version, shown in `results.php` and the JSON; a further relaunch sent nothing (no duplicates).
- Tests: 171, 0 failures; release build OK. Test server, adb reverse and emulator stopped.
- **User:** where are the website files? The URL will be https://mobile.klooseduard.ro. Answer: `beta-site/` in the repository.
- `gradle.properties`: `sos.feedbackUrl=https://mobile.klooseduard.ro/feedback.php`, so every release build has the Feedback button and the crash upload (crash endpoint `https://mobile.klooseduard.ro/crash.php`). `tools/beta/build_beta.sh` → `beta-site/streets-of-sibiu-1.0-beta1.apk` (12.1 MB, release key, BuildConfig checked). QR for `https://mobile.klooseduard.ro/` in `beta-site/images/qr.png` and `presentation/figures/qr_beta.png`, decoded back with macOS CIDetector.
- `tools/beta/package_site.sh`: refuses to run without `config.php`, the APK named in it, or the QR; zips the site (with the hidden `.htaccess` files; without README, .gitignore, sample config, local SQLite) into `dist/mobile-klooseduard-ro.zip` (mode 600, `/dist/` git-ignored because the zip holds the database password). Dry run with a temporary config: contents checked, temporary files removed.
- `beta-site/README.md`: subdomain set-up in cPanel (Document Root, AutoSSL), upload by zip + Extract into the subdomain's document root, the real URLs in the checks.
- Next for the team: create the MySQL database and user, run `php tools/beta/make_config.php`, `tools/beta/package_site.sh`, upload and extract, run the checks in the README, then send the link/QR to testers.
- **User:** the site is uploaded, check it. Live check of https://mobile.klooseduard.ro (LiteSpeed, IP 185.250.104.102): valid Let's Encrypt certificate (TLS 1.3, expires 2027-03-21); images, CSS, QR served; APK served as `application/vnd.android.package-archive`, byte-identical to the local build (SHA-256); `config.php`, `lib.php`, `.htaccess`, `data/`, `data/feedback.sqlite`, `.gitignore`, directory listings → 403; README and sample config absent (404); `crash.php` GET → 405; security headers present.
- **Problems found:** (1) the server runs **PHP 7.4** ("must be an instance of mixed"): `index.php` and `feedback.php` stop with a fatal error, and `results.php` login and `crash.php` POST would fail the same way (`with_retry(): mixed`), so the database connection could not be checked yet; (2) `http://` is served without a redirect to HTTPS.
- Fix: audit for PHP 8-only code found only `mixed` (2×), `str_contains`, `str_starts_with`; removed the types, added polyfills, a clear message below PHP 7.4, an HTTP → HTTPS redirect in `.htaccess`; README now says PHP 7.4+ with 8.2+ recommended (7.4 has had no security fixes since 2022-11). No PHP 7.4 binary on this Mac and Docker is not running, so 7.4 compatibility rests on the audit; regression on PHP 8.4 passed (pages render fully, submit, crash, login). To do by the team: switch the subdomain to PHP 8.2+ in cPanel (fixes the site without re-uploading) and re-upload `lib.php` and `.htaccess`; then re-check, including the database connection.
- **User:** switched the subdomain to PHP 8.4 and re-uploaded the files; `feedback.php` returns error 500. Live check: `/` and `index.php` 200 (full page), `results.php` 200, `crash.php` GET 405, `http://` → 301 to HTTPS. **Database connection confirmed without writing feedback:** a wrong-password login answered "Parolă greșită", which runs the rate-limit queries (tables created automatically). `feedback.php` 500 with an empty body, and an incomplete `crash.php` POST also 500 instead of 400: both call `clip()` → `mb_substr` before touching the database, so **`mbstring` is not enabled in the account's PHP 8.4** (it was in 7.4).
- Fix: `clip()` uses `mb_substr` when present, otherwise `utf8_prefix()` (PCRE `/^.{0,N}/su`, byte cut only for invalid UTF-8); identical to `mb_substr` on all test strings (diacritics, emoji, 2,700-character text, newlines). `clip()` also ignores non-scalar input (`versiune[]=…` gave a TypeError → 500). Local run with `-d disable_functions=mb_substr`: pages complete, submit saved with diacritics and emoji intact, `crash.php` 400/200, array injection 200, no warnings. README: `mbstring` optional. To do by the team: re-upload `lib.php` (or enable `mbstring` in cPanel → Select PHP Version → Extensions).
- **User:** cPanel shows "Warning: nd_mysqli, pdo_mysql skipped as conflicting"; what to change? Explained: CloudLinux PHP Selector offers two mutually exclusive MySQL families (`mysqli`/`pdo_mysql` vs `nd_mysqli`/`nd_pdo_mysql`); mixed ticks are skipped with that warning. Live check after the change: `feedback.php` 200 with the full form, database answers (wrong-password login → "Parolă greșită"), incomplete `crash.php` POST → 400. Nothing to change; optional clean set: `mysqlnd`, `nd_mysqli`, `nd_pdo_mysql`, `pdo`, `mbstring` on, `mysqli`/`pdo_mysql` off. Remaining: the team's phone check (install, Feedback, test answer in results.php, empty the table), then send the link/QR to testers.
- **P5 deck.** `presentation/tools/build_deck.py` (python-pptx; run from a scratch venv) builds `presentation/StreetsOfSibiu.pptx` from `data/`, `figures/`, `media/` and the outline: 21 main slides + 6 backup slides (prompts 1/2 and 2/2, AI mistakes, original bugs kept/fixed, performance, install/run), speaker notes on all 27, placeholders `[[…]]` rendered orange/italic. Dark theme #15121c, Montserrat titles, Open Sans text (installed into `~/Library/Fonts` on this Mac for the preview; the team must install them on the presentation laptop, see `presentation/README.md`). The AI tool is named on the slides only, as decided. `collect_metrics.py` now counts unique sessions (22); `tests_growth` takes the last value from the metrics (171).
- Checked by exporting to PDF with PowerPoint (AppleScript) and rendering every page (PDFKit): fonts embedded (Open Sans, Montserrat); fixed the title slide (deck title over the screenshot's own title → moved down, darker overlay), slide 2 (bullet hidden under the boss picture → shorter bullets, picture moved), page numbers removed from full-figure slides (collided with the AI-loop legend), a prompt prefix not cleaned in backup A, darker "Thank you" background. `presentation/StreetsOfSibiu.pdf` kept as the safe fallback. 17 placeholders listed in `presentation/README.md`.
- **User:** the presentation must be in German; where is the Gantt diagram? Answer: slide 14, titled "Calendarul portării" (so it did not read as a Gantt). Now the whole deck is German: slide texts, speaker notes, backup tables, and all five figures (`make_figures.py`; Gantt titled "Gantt-Diagramm: Plan und Realität der Portierung", task names from a new `task_de` column in `timeline.csv`). Real prompts stay verbatim; Romanian ones carry a German translation ("(übers.)"); backup A lists 18 prompts including the beta and German-deck requests. The timeline was brought up to date (P1–P5 done on 21.12, beta rows V1–V3 done, beta test 23.12–08.01, beta 2 on 09.01). PowerPoint for Mac exported a stale cached copy when re-opening the same file name; exporting from a uniquely named copy fixed it. All 27 PDF pages checked; fixed a clipped Gantt label, backup tables touching the footer, a two-line backup title. `presentation/README.md` lists the German placeholders; the outline notes the deck language.
- **User:** restyle the prompts instead of showing them exactly as typed: reformulate them by prompt-engineering practice, concise and detailed enough. Done transparently (presenting rewritten prompts as the originals would misrepresent how the AI was used, which is what is graded): `presentation/data/prompts_refined.json` holds 19 prompts (original, refined German version, result) and five rules (Ziel, Kontext, Rahmen, Abnahme, Ergebnis). Slide 10 is now "Vom spontanen Prompt zum guten Prompt" (refined prompt, original in small type below, result) with the line "Überarbeitet nach unseren Prompt-Regeln"; new slide 11 "Unsere Prompt-Regeln" with an annotated example; backup A "Alle Prompts, überarbeitet" on three slides. Deck: 29 slides (22 + 7). All prompt slides checked in the PDF export. README placeholders renumbered.
- **User:** the beta site, the forms and the game stay in their current language (Romanian site/forms, game texts as in the original); only the presentation is German.
- At the user's request, merged `final-crt-release-presentation` into `main` (merge commit, no attribution) and pushed `main` to `origin`: `dc86ffe..ad83056`. Checked first: 171 tests, 0 failures; no keystore, `config.php`, APK, `dist/` or database password tracked; no attribution in any commit message.
- **User (2026-12-21):** tested the live beta site on the phone; it works (V1–V2 accepted). Next: empty the test answers, send the link/QR to testers (V3), collect feedback until 2027-01-08.
- **User:** team: Kloos Eduard-Andreas, Jarda Andrei-Mihai, Farcas Radu Stelian; supervisor: Dr. ing. Kuderna-Iulian Bența. Title slide: names in German order (first name, surname), "Betreuung: Dr.-Ing. Kuderna-Iulian Bența"; faculty/course still a placeholder. PDF re-exported and checked. Not pushed (push only on request).
- **User:** faculty: Facultatea de Matematică și Informatică, Informatică în limba germană. Title slide: "Fakultät für Mathematik und Informatik · Informatik (deutschsprachig)", supervisor on its own line. PDF re-exported and checked. Not pushed.
- At the user's request, pushed `main` (title slide with team, faculty and supervisor) to `origin`.
- **User:** change aiming/shooting for guns and melee: touching the right half to pick a direction felt unnatural when the player was not well placed; use a joystick like the movement one, on the opposite side (as in other games). Implemented a twin-stick scheme (D34, replaces D23): `AimInput` has a floating aim stick on the right half (stage buttons keep priority; orange stick drawn like the movement stick); past a 35 px dead zone it holds SHOOT and sets the direction; a tap (≤ 250 ms, no drag) presses SHOOT until the next physics tick (one shot / one potion); deflection maps to an aim distance of 150–600 px from the player, used for the Long dash teleport and drawn as the crosshair. Desktop mouse aiming unchanged. Emulator: tap → ammo 15 → 14 (one shot); drag right/left → bullets follow the stick, thief hit; Long dash after aiming right/down teleports that way. Side effect noted: aiming for a Long dash also fires.
- Docs: `PHONE_CHECKLIST.md` C3, C4, F4; beta page controls text; register D34; deck slide 2 ("Zwei Joysticks: laufen und zielen"), APK version on slide 17. Version bumped to `1.0-beta2` (versionCode 3); `beta-site/streets-of-sibiu-1.0-beta2.apk` built (aapt: versionCode 3, new code present). Tests: 171, 0 failures. To do by the team: try it on the phone, then upload the new APK and `index.php` and set `apk_file`/`version` in the server's `config.php`.
- At the user's request, pushed `main` (twin-stick aiming, version 1.0-beta2) to `origin`.

## 2027-01-01 — Results page password reset

- **User:** forgot the `results.php` password and asked for a new one. Generated a new random password and replaced only `admin_password_hash` in the local, untracked `beta-site/config.php`; checked that the hash matches the password and that all other settings are unchanged. The password is not recorded here. To do by the team: replace the `admin_password_hash` line in the server's `config.php` through cPanel (the local file still says `1.0-beta1`, so uploading it whole could undo the beta2 `apk_file`/`version` on the server).
- **User:** replaced the hash on the server; asked for a check of the site and reported that one of the 3 received reviews has no phone model. Live check: pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403, beta2 APK offered and served, login with the new password works, 3 responses, 0 crash reports.
- Missing phone model: that response also lacks the version and Android version. Those three come only from the link opened by the in-game Feedback button; the "Lasă feedback" button on `index.php` opens `feedback.php` without them, and the form neither asks for the phone nor warns. Most likely cause: the form was opened from the website. Nothing changed yet; proposed an optional phone field shown when the data is missing.
- **Tester feedback (via the user):** the small circle of the attack stick should move within a radius about 50% smaller. `AimInput.RADIUS` 150 → 75 px (the large circle shrinks with it); dead zone (35 px), tap and aim distance range (150–600 px) unchanged, so the full distance range is now covered by 40 px of travel instead of 115; the Long dash teleport distance is therefore more sensitive. Movement stick unchanged. Tests: 171, 0 failures; emulator screenshot while dragging far right: the knob stops at 75 px, full aim distance, no game crash. Register D34 updated. Not yet in a beta APK.
- At the user's request, built `beta-site/streets-of-sibiu-1.0-beta3.apk` (versionCode 4) with the shorter attack stick. Checked: version, same signing certificate as beta2, feedback address included; the release APK itself was not run (the debug build of the same stick change was, on the emulator). To do by the team: upload the APK, then set `apk_file`/`version` in the server's `config.php`. The deck still says beta2 on slide 17.
- **User:** uploaded beta3. Live check: the page offers `1.0-beta3`, the served APK is byte-identical to the local build (SHA-256), pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403. Next: phone check of beta3, then tell the testers.
- **User:** no automatic update system (an in-game "new version" notice was proposed and declined); continue improving the game.
- **User:** remove the Long dash (useless on a phone) together with its bonus that reloaded the sniper. The bonus belongs to the Medium Dash (+2 ammo, which refills the sniper), not to the Long one; asked, and the user chose to keep the Medium Dash with its bonus. Removed `DashType.LONG`, its card, cooldown, mechanic and slowdown timer; the `DASH` reward shows one card. Parity tests now skip the removed original card (36 cards), the long dash test is deleted. Tests: 170, 0 failures. Emulator: level 4 reward shows only the Medium Dash card, no game crash. Register D35, `PHONE_CHECKLIST.md` (F4 removed, J3). `dash1.png` stays in the assets, unused. Not yet in a beta APK.
- At the user's request, corrected the Medium Dash card: "Reduces sniper cooldown by 0.2s" (never worked, B3) → "Reloads the sniper" (what the +2 ammo does). Parity test maps the original line to the new one; register D36. Tests: 170, 0 failures.
- **User:** make the tutorial text and all in-game hint texts (e.g. the one at the sewer) about twice as large, and check whether double is fine. Done: 16 → 32 px for the tutorial, the interaction hint, the inventory tooltips and the reward cards, with resized boxes (register D37). HUD numbers (HP, shield, ammo) unchanged. Tests: 170, 0 failures. Emulator screenshots (2400×1080): tutorial, Charge/Reload Parry, SMG/Negev/Sniper, big upgrades, Negev tooltip by long press, "Pick up Medium Rifle", "Exit Level": everything fits, nothing cut. Found while checking: the tutorial still lists keyboard and mouse controls, which do not exist on a phone; not changed, proposed to the user. Not yet in a beta APK.
- At the user's request, the tutorial now describes the touch controls (drag left/right, DASH/PARRY, slots, E, R, pause button) instead of keyboard and mouse; register D38. Tests pass (170, 0 failures); emulator screenshot checked.
- **User:** the weapon slots sit under the movement thumb; move them to the right side and put a minimap in their old place, because players get lost. Done (D39, D40): slots in a column on the right edge; minimap bottom left with all rooms, visited/current room, player and exit; tutorial line "-Map: orange is you, green is the exit". New `LevelMapTest` (levels 1–8, 50 seeds each: every room fits and stays at least 8 px). Tests: 172, 0 failures. Emulator: slot tap and tooltip, walking from the map area, map after a room change, levels 6 and 8. Open point: while walking, the left thumb covers part of the map; alternative place proposed: top left under the HP panel. Not yet in a beta APK.
- At the user's request, moved the minimap to the top left under the HP panel (410 px wide, hidden while paused or while a reward window is open) and made a run start with Punch selected (D40 updated, D41). Tests: 172, 0 failures; emulator: map position and a punch right after the start.
- **User:** a newly picked-up weapon should be selected automatically (D42; consumables are not selected), then commit, push and build beta4. Tests: 173, 0 failures (one new). Built `beta-site/streets-of-sibiu-1.0-beta4.apk` (versionCode 5, same signing certificate as beta3). The release APK itself was run on the emulator: picked up a rifle, it was selected, no crash. To do by the team: phone check, upload, set `apk_file`/`version` in the server's `config.php`.
- **User:** uploaded beta4. Live check: the page offers `1.0-beta4`, the served APK is byte-identical to the local build (SHA-256), pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403. Next: phone check, then tell the testers.
- **User:** feedback sent directly from the website leaves version, phone and Android empty; add these fields to the form and fill them automatically when it is opened from the game. Done in `beta-site/feedback.php` and `lib.php`: version list (from `version` in `config.php` down to beta1, plus "Nu știu"), phone model (text with brand suggestions), Android list (6–17, plus "Nu știu"); all three required. From the game they are visible, prefilled and editable; the exact values the game sends are kept (e.g. "Android 15 (SDK 35)"). No database or APK change. Local test (PHP 8.4, SQLite, curl): direct form, prefilled form, missing fields rejected with the other answers kept, both kinds of answer saved. Not checked in a phone browser. To do by the team: upload `feedback.php` and `lib.php` (not `config.php`: the local one still says beta1).
- **User:** uploaded the new form. Live check: `feedback.php` shows the three new fields (versions beta4 to beta1), a link like the one from the game fills them in, an incomplete submission is rejected with the choices kept and no database error; other pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403. No complete answer was sent, to keep the results clean. Next: open the form from the game on the phone.
- At the user's request, committed the feedback form change and pushed `main` to `origin`.
- **User:** the crosshair could go far beyond the reach of short weapons (e.g. the knife); limit it to each weapon's range. Done (D43): `AimInput.distanceFor` maps the stick travel to at most the selected weapon's `maxRange`, capped at 650 px. Damage, ranges and bullets unchanged. New `AimDistanceTest` (2 tests). Tests: 175, 0 failures. Emulator, full stick: knife 150 px, bat 250 px, rifle 550 px from the player, no crash. Not yet in a beta APK.
- At the user's request, built `beta-site/streets-of-sibiu-1.0-beta5.apk` (versionCode 6, same signing certificate as beta4, feedback address included), committed and pushed `main` to `origin`. The release APK was installed over beta4 on the emulator and run without a crash. To do by the team: phone check, upload, set `apk_file`/`version` in the server's `config.php`.
- **User:** uploaded beta5. Live check: the page offers `1.0-beta5`, the served APK is byte-identical to the local build (SHA-256), the feedback form lists beta5 first and fills in a link like the one from the game; pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403. Next: phone check, then tell the testers.
- **User:** what could be improved and extended with the current assets? Proposed for before the freeze: score and record, heavier hits (shake, vibration, damage numbers), enemy drops, elite enemies, two small text/statistics fixes; later: endless mode, mini-boss, special rooms, new upgrade types. The user chose to start with score and record and asked about a global leaderboard.
- Score and local record done (D44). Tests: 180, 0 failures (5 new). Emulator (debug build): a dev run shows the score and saves nothing; a normal run lost on level 1 showed "SCORE 20 - NEW RECORD!" and saved it; the menu shows it after a restart. Not committed, not yet in a beta APK. Global leaderboard: proposed on the existing site (PHP/MySQL), waiting for the user's decision.
- At the user's request, committed and pushed score and record; the global leaderboard was approved as proposed (voluntary nickname, top 10 in the game, `leaderboard.php`, beta6).
- Global leaderboard built (D45): `beta-site/scores.php`, `leaderboard.php`, `scores` table and checks in `lib.php`, link and privacy text in `index.php`, README; in the game `Leaderboard`, `LeaderboardView`, the submit button and the menu button. Tests: 184, 0 failures (4 new). Local server (PHP 8.4, SQLite): valid, duplicate, repeated nickname, win, and impossible/blocked/malformed submissions, rate limit. Emulator (debug build, local server): a normal run was lost, sending without a server showed a message and could be repeated, then the score was saved and ranked; the menu shows the top after a restart. Not tested on MySQL.
- Built `beta-site/streets-of-sibiu-1.0-beta6.apk` (versionCode 7, same signing certificate), installed over beta5 on the emulator, started without a crash. To do by the team: upload `lib.php`, `scores.php`, `leaderboard.php`, `index.php`, then the APK, then set `apk_file`/`version` in the server's `config.php`. Committed and pushed at the user's request.
- **User:** uploaded beta6. Live check: the page offers `1.0-beta6`, the served APK is byte-identical to the local build (SHA-256), `scores.php` answers with an empty top (the `scores` table exists and can be read), an impossible score is rejected, `leaderboard.php` and the other pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403. No score was sent, so saving on the live database is not confirmed yet. Next: a real run on the phone, "Submit score", then check `leaderboard.php`.
- **User:** continue with heavier hits; asked whether to keep all improvements in beta6 to avoid many betas. Done (D46): damage numbers, critical hits in orange, screen shake, vibration, two switches in Options. Tests: 187, 0 failures (3 new). Emulator (debug build, screen recordings): numbers, criticals with the sniper, shake on kills, vibrations logged by the system (40 ms hits, 250 ms death), switches saved after a restart, no crash. How the vibration feels must be checked on the phone. Committed and pushed at the user's request. Decision: no APK per change; the remaining improvements go together into one beta7 before 2027-01-10.
- Potions dropped by enemies (D47). The first chances gave about 26 potions per full run (measured with the real level generator); lowered and capped at 2 per level: about 8. Small text fixes (D48), parity test adapted for the two corrected cards. Tests: 192, 0 failures (5 new). Emulator (debug build): 80 ghosts killed, exactly two potions dropped, the Health Potion was picked up, no crash. Committed and pushed at the user's request; no APK yet. Difficulty with the extra potions must be judged by playing.
- **User:** go on with the next improvements; only 3 people have tested so far (beta2), and the game goes to more testers only after the improvements. Done: elite enemies (D49) and perks that change the way of playing (D50). Tests: 199, 0 failures (7 new: piercing, ricochet off tiled and side walls, life per kill, dash damage, perk offers, elites). Golden thieves first raised the potions to 11.4 per run; they now count towards the level limit (10.4). Emulator (debug build): elite auras and a perk card seen, no crash; the perks themselves were checked only by tests. Committed and pushed at the user's request; no APK yet.
- Mini-boss "Pigeon King" on level 4 (D51), made only from existing sprites and sounds. Tests: 203, 0 failures (4 new: warning before damage, flock limit, second phase, placement only on level 4, score within the server's limit). Emulator (debug build, recording): warning, swoops, flock, no crash; a player standing still with the SMG lost after 11 s. The fight was not won on the emulator; its difficulty must be judged on the phone. Committed and pushed at the user's request; no APK yet. Next: endless mode (needs a server change: `scores.php` accepts only 8 levels).
- Endless mode (D52). The game sends a new field `victorie` (seconds at the win); `lib.php`, `scores.php` and `leaderboard.php` changed, no database change; requests from beta6 without the field are still accepted. Tests: 206, 0 failures (3 new: levels 9-24 with their bosses, scaling, win counted once). Local server (SQLite): 4 valid scores stored, 5 impossible ones rejected, no PHP warnings. Emulator (debug build): choice screen, "Keep going" to level 9, end screen from the pause menu, "Finish"; pause and Back do not bypass the choice; no crash. Not checked: a fight on level 9 or later, the difficulty there, and the changed PHP files on the live MySQL server. Committed and pushed at the user's request; no APK yet. The three PHP files must be on the server before beta7 is handed out.
- User feedback: the dash brakes instead of speeding up, and the green exit marker on the minimap discourages exploring. Dash fixed (D53), marker removed (D40), tutorial text adapted. Tests: 208, 0 failures; the Godot dash traces are now replayed with the stick released during the slide, and the trace of the old mini slide without a dash card is no longer compared. Emulator: basic dash on level 1 recorded (moves ahead of its trail), minimap without marker, tutorial text fits. Steering and the Short/Medium Dash changes were checked only by unit tests.
- beta7 built (versionCode 8, 1.0-beta7, 12155197 bytes, SHA-256 e03122b8ba5ae065864d778ca3532a0c2e528769fcbf7f72698d61a80e0f9089): same certificate as beta6, installed over beta6 on the emulator, starts without crash. Not uploaded yet. Dash, marker and version bump committed and pushed at the user's request.
- beta7 uploaded by the user. Live check: pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403, APK identical to the local one (SHA-256), site and feedback form offer 1.0-beta7, no PHP errors in the pages. The leaderboard holds one real score (30 points, level 1), so saving on the live MySQL database works. An impossible score is rejected. Not confirmable from outside without storing a test score: whether the new `lib.php`, `scores.php` and `leaderboard.php` (levels above 8) are the ones on the server.
- **User:** quitting loses the run; asked whether saving makes sense and how it affects the leaderboard, then approved the proposal. Done (D54): save at the start of each level, "Continue" in the menu, confirmation before a new game, "Save & Quit" and "Finish run". No server change. Tests: 215, 0 failures (7 new: round trip, potion effects not permanent, win counted once, damaged saves ignored, death reported at once, played time kept, a finished run stays deleted).
- Emulator: the installed beta7 has another signature, so a debug build with a temporary application id was installed next to it and removed afterwards; project files unchanged by this. Checked with a prepared save: menu, confirmation, continue on level 9 with the same HP, shield, weapons, ammo and bonuses, time added after HOME and a forced stop, "Save & Quit", "Finish run" and death by potion both delete the save. In a temporary copy with saving allowed in dev runs: leaving level 8 writes a level 9 save with the win. No crash. Not checked: a complete run played by hand, the release build, and sending a resumed score to the live server. Accepted limit: closing the game just before dying allows the level to be replayed. Not committed, not yet in a beta APK.
- **User:** tapped a shield slot and saw "Shield: 0"; asked whether it is a bug and what the maximum is. Read in the code: a tap only selects, the active shield falls only through damage, and it has no maximum (as in the original). Done at the user's request (D55): a second tap uses the consumable, new tutorial line. Tests: 217, 0 failures (2 new). Emulator (temporary application id, removed afterwards): shield 60 stays 60 on the first tap, 210 after the second, slot emptied, tutorial text fits, no crash. Open: a Health Potion is refused at 100 HP or more even with a higher maximum (B8, kept from the original); proposed to the user. Not committed.
- At the user's request, the Health Potion now works up to the upgraded maximum HP (D56, was B8). Tests: 218, 0 failures (1 new); not run on the emulator. Committed and pushed together with the saved run (D54) and the second tap (D55). beta8 not built yet.
- **Tester feedback (via the user):** the chainsaw kills everything around the player while the rifle is weak. Measured with the real bullet rules (still targets, no upgrades): chainsaw 155 damage/s over 10 s, rifle 11. Proposed and approved: D57. Four thieves with 42 HP around the player now fall in 8.5 s with the chainsaw (was 3.5) and 10.9 s with the rifle (was 16.6). Tests: 219, 0 failures (1 new; parity, damage and ramp tests adapted to the new values). Emulator (temporary application id, removed afterwards): chainsaw, SMG and Negev cards fit. The first emulator run, right after boot, showed "System UI isn't responding" and one fatal log line that was not identified; the repeated run had none. Not checked: a fight with the chainsaw on the emulator, and the boss difficulty without the old chainsaw, which must be judged on the phone. Scores sent with the old chainsaw stay in the leaderboard. Committed and pushed at the user's request; beta8 not built yet.
- **User:** enemies end up under the thumbs and the movement stick ignores small moves; also black side bars on a tester's Samsung S22. Movement dead zone 30 -> 18 px (D58); all tests pass; the feel must be checked on the phone. The user does not want black areas, so the camera does not go past the room edge. Calculated for a 2400x1080 screen: a full-screen view alone raises the share of the room under the left thumb from 17% to 21%; with the camera 480 px past the sides and 300 px below it falls to 4%. Proposed: full screen on every aspect ratio with pavement drawn outside the rooms instead of black. Not committed.
- At the user's request: full screen with pavement around the rooms, a camera that keeps the player away from the thumbs, and a movement stick that follows the thumb (D59-D61). Changed against the proposal: the picture is not enlarged, because the pavement already fills the wider view, so nothing of the height is lost. Tests: 227, 0 failures (8 new: stick, screen edges with cutout, no black cell in or around all 20 rooms, streets past the edge, player position in the corners of every room on four screen formats). Emulator (temporary application id, removed afterwards), 2400x1080, 2340x1080 with an emulated cutout, 1920x1080 and 1600x1200: no black bars, HUD and buttons at the edges, damage numbers and crosshair in the right place, no crash. Not checked: real phones (speed on the moto g15, feel, rounded corners); the emulator speed says nothing about it. Screenshots in the presentation still show the old bars. Not committed.
- beta8 built (versionCode 9, 1.0-beta8, 12155188 bytes, SHA-256 67da0a3000713bf9ada4e4f090248bff766012d6cd02420e30329ec145520b1d): same certificate as beta7, feedback address included, installed over beta7 on the emulator; menu, tutorial, start and walking work without a crash. Saving checked in a release build of a temporary copy with saving allowed in dev runs: "Continue - Level 5" after a forced stop. The emulator was overloaded and its system services restarted once during an install. Contains D54-D61. No server file changed. Not uploaded yet. Committed and pushed at the user's request. To do by the team: check on the moto g15 and the Samsung S22 (PHONE_CHECKLIST L6-L10, E5, E6b, B8-B10, boss on level 8), then upload the APK and set `apk_file`/`version` in the server's `config.php`.
- beta8 uploaded by the user. Live check: pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403, APK identical to the local one (SHA-256), download page offers 1.0-beta8 and the feedback form lists it, no PHP errors in the pages. The leaderboard answers and holds one score (1790 points, level 4). No test score, feedback or crash report was sent to the live server.
- Punch against Knife checked at the user's request (simulation in a temporary copy, project code unchanged). One target, damage per second: Punch 9.2, Knife 12.0, Bat 16.0. The Knife kills a single target faster at every tested HP (5 to 300). With four enemies around and a spinning aim the Punch wins slightly at 7 HP (2.9 s against 3.4 s) and 16 HP (5.9 s against 6.3 s). The Knife card says 0.5s Cooldown, the real value is 0.4 s; the original Godot file has the same mismatch. Proposed, not applied: Knife 6 damage and a corrected card.
- At the user's request all eight weapons were simulated (still target, four enemies around, and a moving player against rats, pigeons, thieves and criminals) and two values changed (D62): Knife 5 -> 6 damage with the card corrected to 0.4s, Negev 3 -> 3.5. Tried and not applied: Bat 9, rifle 5.5 and 6, SMG 4, Negev 4, Sniper 22. The movement simulation lives only in a temporary copy. Not played by hand, not in beta8.
- At the user's request the beta start page was updated (`beta-site/index.php`, `h3` style in `style.css`): "Ce e nou" section for beta8 and beta7, note about installing over an older beta, corrected controls (DASH from the start, inventory on the right, second tap uses a potion, minimap). The second weapon balance (D62) is not listed because it is not in beta8. To do by the team: upload `index.php` and `style.css`.
- Updated start page uploaded by the user. Live check: `index.php` identical to the local one except for the version (the server correctly offers 1.0-beta8), `style.css` identical, APK identical to the local beta8 (SHA-256), pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403, no PHP errors in the start page. `style.css` is cached for 7 days, so returning visitors may see the old subheading style until then.
- At the user's request, using a consumable (by second tap or the right side) selects the last held weapon again (D63, `Inventory.consumeSelected`); the press that used it does not fire the weapon. Tests: 229, 0 failures (2 new); `:app:assembleDebug` OK. Not checked on the emulator or a phone, not in beta8. Committed and pushed at the user's request.
- At the user's request the beta site was redesigned in the look of the game (street, pavement, pixel-art sprites): new `index.php` and `style.css`, header on `feedback.php` and `leaderboard.php`, versioned stylesheet link (`style.css?v=3`) in all pages because the server caches CSS for 7 days. Fonts served from the site itself: Jersey 10 and Figtree (both OFL). Sprites come from `assets/`, the two screenshots from the current desktop build (20:9 window). The start page shows the first three leaderboard scores and hides them if the database fails. Checked in headless Chrome at 1440, 500 and 360 px against a local copy with SQLite and test scores: no horizontal overflow, no broken images, no PHP errors. Not checked on a phone or on the live server.
- Redesigned site uploaded by the user. Live check: stylesheet, fonts and images identical to the local files, start page rendered correctly in headless Chrome at 1440 px, it offers 1.0-beta8 (APK identical, SHA-256) and shows the live leaderboard score; pages 200 without PHP errors, `crash.php` GET 405, `config.php`/`lib.php` 403, uploaded archive no longer on the server. `results.php` checked only up to the login form. No test data was sent.

## 2027-01-02 — Crosshair and aim stick

- User report: the crosshair is too transparent and gets lost (green suggested), and the right stick is too sensitive and moves strangely. Changed (D64): opaque green crosshair with a black outline that stays on the screen, longer stick travel, calmer distance, smoothed direction, no flicker between firing and not firing at the edge of the dead zone. Tests: 234, 0 failures (5 new, `AimStickTest`); `:app:assembleDebug` OK. Emulator 2400x1080 (temporary application id, removed afterwards): crosshair checked with the Punch and the Negev in several directions, no crash. The feel of the stick can only be judged on a phone. Not in beta8. Committed and pushed at the user's request.
- Ghosts (D65): the user noticed that they do nothing. The buff now works: 30 % more damage for 3 s and a grey aura on the enemy touched by an orb. Found while checking on the desktop: a port error, not in the original. Within its reach of the player the ghost also ran the normal attack of the other enemies and sent a harmless orb at the player every second tick (the long grey trail, also visible in `beta-site/images/play.webp`); those orbs would have set the damage factor of the enemies to 0. Ghosts no longer attack. Tests: 237, 0 failures (3 new, 1 changed from "no buff" to "buff"); `:app:assembleDebug` OK; aura and single orbs checked in a desktop screenshot. Not checked on a phone, not in beta8. Committed and pushed at the user's request.
- Sound settings (D66): the user reported that the volumes are lost after leaving the game. They were never written to the phone (neither in the original); now `AudioBuses` saves them in the settings file next to vibration and screen shake. Tests: 239, 0 failures (2 new); `:app:assembleDebug` OK. Emulator (temporary application id, removed afterwards): three volumes changed, game killed and restarted, sliders restored. Seen on the way, not changed: the sliders are thin and easy to miss with a finger, and the title says "Optons", as in the original. Not in beta8. Committed and pushed at the user's request.
- King Rotta (D67): the user reported that the last boss seems impossible and asked for orbs that start from a larger circle. The port was compared with `KingRotta.gd`: same logic, so the difficulty is the original design (orbs at 1800 px/s from one point, no warning). Measured with a simulated walking player (temporary test, removed; two boss rooms, 10 fights of one minute each): before, about 6.5 hits per minute in phase 1 and 32 in phase 2, the same with and without dodging. After: a player who does not dodge about 13 and 34, a good one 0.6 and 1.7, one with 0.35 s reaction and mistakes 4 and 7. Staying close to him is the most dangerous place, far away the safest. Tests: 243, 0 failures (4 new); `:app:assembleDebug` OK; ring and glow checked in desktop screenshots. Not checked on a phone. Not in beta8. Committed and pushed at the user's request.
- Options screen (D68), at the user's request: title corrected to "Options", thicker sliders with a large knob and a high touch row, larger labels and switches, darker panel. The pause menu uses the same view. Tests: 243, 0 failures; `:app:assembleDebug` OK. Desktop: touches about 35 px above and below the line move the sliders. Not checked on a phone. Not in beta8. Committed and pushed at the user's request.
- Parry (D69, D70), at the user's request: Reload Parry with a potion selected no longer leaves the player invulnerable, and the Charge Parry card now says x10 weapon damage for 0.5s, as in the game. Medium Dash had the same error with a potion selected and was fixed too. Tests: 245, 0 failures (2 new; the card check adapted, the two Godot traces of the error no longer compared); `:app:assembleDebug` OK. Not checked on the emulator or a phone. Not in beta8. Committed and pushed at the user's request.
- beta9 built at the user's request (versionCode 10, 1.0-beta9, 12171578 bytes, SHA-256 06f0077cfbc1dafb9ea0481ef067284b49487ebda75bff07c1cd3044027b4cc5): same certificate as beta8, feedback address included. Contains D62-D70. Tests pass. Emulator started read-only: installed over beta8, menu and the King Rotta fight on level 8 run without a crash. Beta page: "Ce e nou" for beta9, the beta8 news moved to the list below, new image `images/rotta-fight.webp` (desktop screenshot); rendered in headless Chrome at 1440 and 500 px. Not checked on a phone; potion with Reload Parry checked only by tests. Not uploaded yet. Committed and pushed at the user's request. To do by the team: upload the APK, `index.php` and `images/rotta-fight.webp`, then set `apk_file` and `version` in the server's `config.php`.
- beta9 uploaded by the user. Live check: pages 200, `crash.php` GET 405, `config.php`/`lib.php` 403, APK, `style.css` and `images/rotta-fight.webp` identical to the local files (APK by SHA-256), start page identical to the local one apart from the server values, it offers 1.0-beta9 and the feedback form lists it, no PHP errors in the pages. The leaderboard answers and holds one score (10990 points, level 8). `results.php` checked only up to the login form. No test data was sent.
