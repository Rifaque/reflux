# Phase 6 (Playback depth), PLAY-16, B-207/B-208, B-203/UX-29: code map

Branch `feat/beta-4-foundations`. Read-only mapping; nothing built or run. Line numbers are of the working tree on 2026-12-16
(AppState.kt and several ui files carry uncommitted edits from another workstream; numbers there may drift by a few lines).
"Inferred" marks anything not shown by code I opened.

Paths are relative to `the repository root`.

---------------------------------------------------------------------------------------------------------------------------

## PART A. PLAY-16, B-207, B-208 (do first: small, decisive, tests exist)

### A.1 Record
- PLAY-16 "Volume and fullscreen that do only what they are asked". Status: Partially implemented. Depends on PLAY-15.
- AC-1: volume change by keyboard/D-pad/stick with controls hidden shows only a volume indicator; controls stay hidden; focus does not move.
- AC-2: repeated changes update one indicator that leaves after a short rest; while controls are shown, they update and no second indicator is added.
- AC-3: in fullscreen F and Escape each return to the window, same playback and position, neither opens the mini-player.
- AC-4: mini-player opens only by its own command; returning from it restores the presentation it was opened from.
- AC-5: the volume control has a place in the bar at six sizes and largest text; AC-PLAY-15-1 still passes.
- AC-6: checked with the Fire TV remote and a desktop keyboard, recorded as physical.
- B-207 "Changing the volume brings up all of the player's controls": Open, planned for Run 3 (docs/BETA-BUG-TRACKER.md:5033). Wanted: AC-1, AC-2.
- B-208 "Leaving fullscreen with F or Escape can also open the mini-player": Open, planned for Run 3 (tracker:5041). Wanted: AC-3, AC-4.

### A.2 Who owns which state (verified)
- Fullscreen: `Platform.fullscreen` + `requestFullscreen()` (ui/.../state/Platform.kt:285-291). Desktop implementation is a plain
  `mutableStateOf` (desktop/app/.../DesktopPlatform.kt:155-160); the window follows it in `Main.kt:249-251`
  (`LaunchedEffect(platform.fullscreen) { fullscreen.set(...) }`), carried out by `Fullscreen.kt:28-56` (borderless on Windows,
  `WindowPlacement.Fullscreen` elsewhere). Android `AndroidPlatform.kt:271-273` is the same flag (landscape lock, `fullscreenMode`).
- Presentation: `PlaybackSession.presentation` (`PlayerPresentation.FULL/MINI/SYSTEM`, PlaybackSession.kt:221). `AppState.watching`
  = playback in FULL (AppState.kt:159), `AppState.docked` = in MINI (:162). `miniPlayerAvailable = platform.docksVideo && !platform.television` (:168).
- The player remembers the window it took: `private val wasFullscreen = app.platform.fullscreen` (PlaybackSession.kt:123), restored in
  `collapse()` (:247) and `close()` (:1140). `expand()` (:253-257) sets FULL and calls `touch()`; it does NOT restore fullscreen.
- Controls visibility: not stored. `PlayerOverlay` derives a `ChromeMode` from facts + `ChromeHold(revealedUntil, pins, dismissed)`
  (PlayerOverlay.kt:176-215, ChromeModel.kt:97-105). The only input from "the viewer did something" is `player.interactions`.

### A.3 B-207 trace (keys to controls) and root cause

Path, keyboard arrows on desktop (steps):
1. AWT `KeyEventDispatcher` (Main.kt:279-290) maps `KeyEvent` with `toRefluxKey()` (Keys.kt:34-60: VK_UP -> `Key.ARROW_UP`) and calls
   `app.onKey(key, repeat)` (Main.kt:282). Volume media keys are NOT read on desktop by design (Keys.kt, doc of `mediaKeyOf`;
   DesktopKeysTest `theVolumeKeysAreTheSystemsAndNothingElseIsGuessedAt`). So desktop volume = arrows, wheel, M, the bar's slider.
2. `AppState.onKey` (AppState.kt:1583-1620) -> `InputMapping.map(key, PLAYBACK)` (InputMapping.kt:80: ARROW_UP -> `NAVIGATE_UP`) -> `dispatch` (:1800) -> `act` -> `watching?.let { return it.handle(action) }` (:1915).
3. `PlaybackSession.handle` (PlaybackSession.kt:536) first line is `touch()` (:537); `touch()` is `autoplay.onInteraction(); interactions++` (:632-635).
4. With no list open and keyboard modality, `directional` is false (:590) so `NAVIGATE_UP -> controller?.handle(VOLUME_UP)` (:582) and
   `NAVIGATE_DOWN -> VOLUME_DOWN` (:583); the controller does `player.setVolume(volume +/- 5)` (core/.../PlaybackController.kt:64-65, `VOLUME_STEP` :173).
5. `PlayerOverlay` has `LaunchedEffect(player.interactions, patience) { revealedUntil = now + patience; dismissed = false }` (PlayerOverlay.kt:197-201);
   `chrome()` returns `SHOWN` while `nowMs < revealedUntilMs` (ChromeModel.kt:104). SHOWN draws all layers (ChromeModel.kt:151): title,
   bar, scrims; and `keepSubtitlesClear` lifts the subtitles (PlayerOverlay.kt:~318, PlaybackSession.kt:1099).

Same cause on every other volume route (all call `touch()` before the volume changes):
- wheel: PlayerOverlay.kt:262-273 `player.handle(VOLUME_UP/DOWN)` (and the pointer tracker `player.touch()` at :255-260 shows controls on any pointer move anyway);
- mute key M / `Key.VOLUME_MUTE` -> `MUTE` through `handle` (:556-ish `else -> controller?.handle(action)` at :585);
- the bar slider: `player.setVolume()` (PlaybackSession.kt:1061-1065) also calls `touch()` (appropriate there: the bar is already shown).
- the docked mini-player: `DOCKED_ACTIONS` includes VOLUME_UP/DOWN/MUTE (AppState.kt:2640-2642) -> `docked.handle` -> touch (harmless: overlay not drawn).

ROOT CAUSE (shown from code): there is no volume path that avoids `touch()`; "every action counts as still watching" (comment at :535) is
implemented as "every action reveals the controls". The existing test pins it: `PlaybackSessionTest.semanticActionsDriveTheEngine` asserts
`player.interactions > before, "every action reveals the controls"` after a list including `NAVIGATE_DOWN` (volume) and `MUTE` (PlaybackSessionTest.kt:614-632).
There is no volume indicator in the codebase at all (grep "volume" in ui/commonMain: only the bar's Mute+slider at PlayerOverlay.kt:521-529, `PlayerControlSet.volume` at PlayerControls.kt:28/94).

What the code does NOT show (inferred / unverified):
- Fire TV / D-pad: on a television `directional` is true (`systemVolume` true, AndroidPlatform.kt:166), so Up/Down are NOT volume
  (PlaybackSession.kt:578-579: Down opens the lists, Up takes a skip offer), yet both still run `touch()` first. The remote's real volume keys are
  never delivered to Reflux (`Input.key` returns null for KEYCODE_VOLUME_*; asserted by EngineOnDeviceTest.kt:194). So on a TV the "controls appear" report
  is the arrows' own `touch()` (Up with nothing to skip just shows the controls; Down opens a list), not a volume change. Inferred: whatever the developer
  saw on the stick is that. If the stick really shows Reflux controls on a hardware volume press, nothing in `MainActivity` I opened explains it (I did not
  read MainActivity's key dispatch beyond grep; not verified).
- A controller on desktop: there is no controller volume mapping at all (InputMapping.kt controller table has no VOLUME_*; INPUT_MODEL.md:84 says a
  controller's D-pad Up/Down are offer/lists, keyboard arrows keep volume). So AC-1's "D-pad or stick" has no existing action to attach to.

### A.4 B-208 trace (F and Escape) and root cause

F (steps): `Key.F` (also F11, Keys.kt:40) -> `FULLSCREEN` (InputMapping.kt:89) -> `dispatch` -> `watching.handle` -> `action == FULLSCREEN -> app.platform.requestFullscreen(!app.platform.fullscreen)` (PlaybackSession.kt:557).
It is handled once (the AWT dispatcher returns true so the toolkit does not see it again, Main.kt:282). `requestFullscreen` only flips the flag; Main.kt:251 applies it.
Nothing in this path calls `collapse()`. CODE DOES NOT SHOW F OPENING THE MINI-PLAYER. (Inferred: the report's "F or Escape" is Escape only, or a held F repeating;
`repeats.pressed` marks repeats but F has no repeat guard: a held F toggles fullscreen repeatedly, which is a separate small fault.) Needs a repro on Windows before claiming F is fixed.

Escape (steps): `Key.ESCAPE` -> `BACK` (InputMapping.kt:87) -> `watching.handle(BACK)`. With no list open and no error, the line is
`action == SemanticAction.BACK -> if (!collapse()) close()` (PlaybackSession.kt:566). `collapse()` (:240-251) on a desktop (`miniPlayerAvailable` true)
runs `if (app.platform.fullscreen != wasFullscreen) app.platform.requestFullscreen(wasFullscreen)` then `presentation = MINI`.

ROOT CAUSE (shown from code): Escape is Back; Back in the full player is "step aside into the mini-player" (PlaybackSession.kt:564-566, `backRoute`
`BackRoute.COLLAPSE` AppState.kt:2023), and `collapse()` itself restores the window as a side effect (:247). So Escape in fullscreen = leave fullscreen AND
open the mini-player in one action: exactly the report. Nothing treats "in fullscreen" as a layer to peel first. Shared path is by design, not a double handler.
Pinned by tests: `PresentationTest.steppingAsideLeavesFullscreen` (PresentationTest.kt:169-176: `collapse()` leaves fullscreen; `expand()` "does not take the screen unasked")
and `PlayerM10Test.backInTheFullPlayerStepsAsideWhereThereIsAMiniPlayer` (PlayerM10Test.kt:152-158).

Other implicit openings of the mini-player (AC-4 "only by its own command"): (a) Back/Escape/controller B at :566 and Android back gesture (`BackRoute.COLLAPSE`);
(b) the top-left chevron "Minimize player" (PlayerOverlay.kt:441-443) - an explicit command, fine; (c) `I` / `MINI_PLAYER` (:555) - explicit;
(d) navigating to a page from the player ("goingHomeByTheNameLeavesPlaybackInTheDock", SourcesInlineAndBrandHomeTest.kt:169) - browsing while playing, existing design.
AC-4's "returning restores the presentation it was opened from" contradicts the existing test at PresentationTest.kt:175-176 (see decisions).

### A.5 Proposed implementation
1. Core rule in `PlaybackSession.handle` (PlaybackSession.kt:566): when `app.platform.fullscreenMode == FullscreenMode.WINDOW && app.platform.fullscreen`
   (desktop window fullscreen, not Android's landscape lock), `BACK` = `requestFullscreen(false)` and return, before `collapse()`/`close()`.
   `backRoute` (AppState.kt:2012-2036) must agree "by construction" (its doc says so): add a branch returning `BackRoute.APP` for that case, else the Android-style
   `BackRoute.COLLAPSE` test `backInTheFullPlayerStepsAsideWhereThereIsAMiniPlayer` shape would diverge. Escape in the window keeps its meaning (collapse).
   Also covers controller B and mouse back in fullscreen (INPUT_MODEL.md:153 B-052 mini-player rules unaffected: they apply to MINI, not FULL).
2. `collapse()`: keep restoring `wasFullscreen` only when the viewer asked to minimise from fullscreen (explicit chevron / `I`): record `leftFullscreen` and, in
   `expand()`, `requestFullscreen(true)` if it was left that way. This is the AC-4 reading; it flips `PresentationTest.steppingAsideLeavesFullscreen`'s last assertion (see D-A2).
3. Volume without reveal: add `PlaybackSession.volumeChanged` state (level + counter) and a `volume(action)` path used by `NAVIGATE_UP/DOWN` (non-directional, :582-583), `VOLUME_*`,
   `MUTE`, and the wheel (PlayerOverlay.kt:270). It must NOT call `touch()` when the chrome is hidden. When the chrome is shown (or `menu != null`), call `touch()` (keeps the bar alive, AC-2) and
   raise no indicator. Needs the overlay to tell the player state whether it is shown: simplest is the overlay observing `player.volumeNudge` and only drawing the indicator when `mode != SHOWN`
   (state-derived; no new input from overlay to the player state). `touch()` must still be called for "still watching" autoplay (`autoplay.onInteraction()`): split `touch()` into `stillWatching()` (autoplay only) and `reveal()` (`interactions++`); volume keys call `stillWatching()` only.
4. Indicator: a new layer in `ChromeLayers` (ChromeModel.kt:130-153) for HIDDEN: `volume: Boolean` (true in HIDDEN, false in SHOWN/LOADING/ENDING/FAILURE so a second indicator is impossible by the model,
   tested by `ChromeModelTest.eachModeDrawsOnlyWhatItsLayersSay`). Drawn in PlayerOverlay near the notice box (PlayerOverlay.kt:337-352) with `announces("Volume 65 percent")`, no focus target, hidden after ~1.2 s
   by one timer (`LaunchedEffect(player.volumeNudge)`; do not add a second deadline to `nextChange`, or add it there to keep "one deadline", ChromeModel.kt:118-126). Muted shows the muted icon (`Icon.VOLUME_MUTED`, Icons.kt:204).
5. Controller / TV: do nothing new for TVs (system volume stays system, AC says Android hardware keys keep system behaviour). For a controller on desktop, either leave without volume (current) or map a volume action; see D-A1.
6. F: no code change needed for opening the mini-player; add a regression test; optionally ignore auto-repeat for FULLSCREEN (Main.kt:282 passes `repeat`; in `onKey` do not dispatch FULLSCREEN when `repeat`).
7. AC-5 (bar place): desktop bar already holds Mute + slider (PlayerOverlay.kt:521-529, width `chrome.volumeWidthDp`, counted in `buttonsWidth` :641-647). No relocation is required unless PLAY-09/10/13 add bar buttons; the place is "kept", enforced by `PlayerChromeLayoutTest.theTimelineKeepsRealWidthAtEverySizeAndNextEpisodeTakesNoneOfIt` (PlayerChromeLayoutTest.kt:80). Any new volume control on a phone/tablet is out of scope (`volume = !systemVolume && !phone`, PlayerControls.kt:94).

Files to change: PlaybackSession.kt, AppState.kt (`backRoute`, maybe `onKey` repeat guard), ui/.../player/ChromeModel.kt, ui/.../player/PlayerOverlay.kt, (Fixtures `FakePlatform` if fullscreenMode used).
Files not to change: core InputMapping.kt (controller mapping preserved; Back/Escape stay `BACK`), Main.kt, Fullscreen.kt, Keys.kt, DesktopPlatform.kt, Android Input.kt (volume stays the system's), PlayerControls.kt (bar membership).

### A.6 Tests
Existing (verified names): `PlaybackSessionTest.semanticActionsDriveTheEngine` (must be edited: split volume out of the "every action reveals" assertion), `PlaybackSessionTest.volumeCarriesOverToTheNextSession`
(:643), `PointerTest.theWheelIsTheVolumeAndADoubleClickIsFullscreen` (PointerTest.kt:286), `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` (known intermittent B-044: re-run twice, record both),
`PresentationTest.steppingAsideLeavesFullscreen` (must change with D-A2), `PlayerM10Test.backInTheFullPlayerStepsAsideWhereThereIsAMiniPlayer` / `whereThereIsNoMiniPlayerBackClosesThePlayer` / `anOpenListIsClosedBeforeThePlayerIsLeft`,
`ChromeModelTest.eachModeDrawsOnlyWhatItsLayersSay` and `noCombinationOfFactsDrawsALoaderBesideControls`, `DirectionalInputTest.theViewButtonTogglesFullscreenAnywhere` (:169), `PlayerControlsTest.aDesktopHasThePointersBarWithVolumeAndTheWindow`,
`PlayerChromeLayoutTest.*` (AC-5), `DesktopShellTest.f11IsFullscreenLikeEveryDesktopApp`, `DesktopKeysTest.theVolumeKeysAreTheSystemsAndNothingElseIsGuessedAt`, desktop `MiniPlayerWindowTest.onePlaybackMovesBetweenTheWholeWindowAndTheDock`.
To add (ui/jvmTest):
- `PlaybackSessionTest.aVolumeKeyWithHiddenControlsRaisesTheIndicatorNotTheControls` (interactions unchanged, `volumeNudge` advanced, focus untouched, position unchanged).
- Compose test in PointerTest/PlayerChromeLayoutTest style: Up/Down/wheel/M with chrome HIDDEN: indicator exists with description "Volume N percent", no "Pause"/"Timeline" node; with chrome SHOWN: no indicator node, bar slider value changes (AC-2).
- `PresentationTest.escapeInFullscreenLeavesFullscreenAndKeepsThePlayerFull`, `fInFullscreenNeverOpensTheMiniPlayer`, `escapeInTheWindowStillStepsAside`, `backRouteAgreesWithEscapeInFullscreen`.
- Window-level `desktop/app/src/test` (`DesktopShellTest`-style, Windows only): Escape key through the real dispatcher while fullscreen.
- ChromeModel test: HIDDEN has `volume` layer only.
Environments: JVM (all above); Windows desktop keyboard (physical, AC-6); Fire TV remote (physical; confirm what a remote's volume press shows, and that Up/Down behaviour is unchanged); Ubuntu VM for F11/Escape on KWin/GNOME fullscreen (B-167 paths in Fullscreen.kt:37-43).

### A.7 Dependencies, risks, decisions
- D-A1 (open, recommend): which inputs count as "volume" on a controller: recommend none new on a TV or phone; on desktop with a controller none (INPUT_MODEL.md:84). AC-1 wording "D-pad or stick" then applies to keyboard arrows, wheel, M, and the Windows keyboard only; record that as the interpretation.
- D-A2 (open, recommend): AC-PLAY-16-4 "returning restores the presentation it left" vs `PresentationTest.steppingAsideLeavesFullscreen` ("does not take the screen unasked"). Recommend: restore fullscreen only when the viewer minimised from fullscreen by the explicit command and returns with the explicit command; Back/Escape leaving fullscreen does not minimise at all so it needs no restore.
- D-A3 (open, recommend): should Back/B on a controller in desktop fullscreen also leave fullscreen first? Recommend yes (same semantic action; the player has no separate Escape).
- Risk: `touch()` also feeds `autoplay.onInteraction()` ("Still watching?"): volume must keep that; do not simply drop `touch()`.
- Risk: Android phone landscape lock uses `fullscreen` too; limit the new Back rule to `FullscreenMode.WINDOW`.
- Depends on PLAY-15 (bar width) only for AC-5; no code dependency.

---------------------------------------------------------------------------------------------------------------------------

## PART B. B-203 and UX-29 (menu sounds)

### B.1 Records
- B-203 "Menu sounds fall behind and pile up while a direction is held": Status "Fixed (automated tests); device check owed" (tracker:4993-5010), fix commit `6d59c7bd` already on this branch.
- UX-29 "A sound for Reflux's menus": Implemented, needs refinement. Depends on UX-14.
  - AC-1 each kind of action has its sound or a stated reason for none; every sound original. AC-2 holding a direction 10 s on physical Fire TV never plays a move >50 ms after focus moved, never two at once.
  - AC-3 a confirmation right after fast moves is heard. AC-4 sounds can be turned off and given a volume apart from playback, with preview, kept. AC-5 none during playback or over audio that plays.
  - AC-6 checked on physical Fire TV, phone, tablet, Windows, and the Linux VM.

### B.2 Trace: a focus move to a played sound (current code, verified)
1. Input -> `AppState.dispatch(action)` (AppState.kt:1800-1809): `before = surface()`, `quiet = !menusAreHeard()`, `act(action)` moves toolkit focus (`moveFocus?.invoke`), then
   `heard(action, before, handled)` picks `MenuSound` (:1851-1863) and `sounds::play`. Runs synchronously on the UI thread right after the move (so it is called after, not before, the focus change). Buttons pressed by the toolkit itself go via `pressed()` (:1826-1831).
2. Gate: `menusAreHeard()` = DIRECTIONAL or KEYBOARD modality && `watching == null` && docked mini-player not PLAYING/BUFFERING (:1846-1847). So touch/pointer never; nothing in the full player; nothing beside a playing mini-player (AC-5 for video; "audio that plays" other than Reflux's own video is not detected: inferred, no code reads system audio).
3. `MenuSounds.play` (ui/.../state/MenuSounds.kt:107-120): off => return; per-sound minimum interval (`MIN_INTERVAL_MS` MOVE 90, OPEN/CLOSE/CONFIRM 120, REFUSED 500, :126); MOVE is dropped within 60 ms of any sound (`AFTER_ANOTHER_MS`, :127,114); a held direction (`since < 260 ms`) plays at 0.45 gain (:118). So at most ~11 moves/s even before the queue. Then `target.play(sound, pcm, gain)` inside `runCatching`.
4. Output = `Platform.sounds` (`SoundOutput?`, Platform.kt:192): Android `AndroidSounds()` (AndroidPlatform.kt:131), desktop `DesktopSounds()` (DesktopPlatform.kt:48). One player each, one platform object, `MenuSounds` is `AppState.sounds` (AppState.kt:318; starts `on = false` until the stored choice is read, :2668-2672).
5. Shared queue `SoundQueue` (ui/.../state/SoundQueue.kt, new in `6d59c7bd`): two lanes. MOVE keeps only the newest and is not queued at all if any "other" is waiting (:21-23); open/close/confirm/refused: `KEEP = 3`, drop oldest when full, clear a waiting move (:24-28). `poll()` drops entries older than `moveStaleMs` (80) / `keepStaleMs` (400) (:32-41). Not thread-safe; each player holds its own lock.
6. Android (`android/app/.../AndroidSounds.kt`): `play()` takes `lock`, `queue.offer`, starts `drain` on the single-thread `worker` if not already draining (:59-68). `drain()` (:83-101) polls under lock; for a non-move it first `stop()`s the MOVE track (:88); one `StaticTrack` per sound (`stop` if not stopped, `reloadStaticData`, `setVolume(gain)`, `play`, :21-27); on exception the track is released and re-made (:92-94); one idle check at a time releases all tracks after 10 s (:103-116, `IDLE_MS`). Players: up to 5 `AudioTrack`s (one per `MenuSound`) + 1 thread. Caller never waits.
7. Desktop (`desktop/app/.../DesktopSounds.kt`): `play()` offers to its own `SoundQueue(moveStale = 150 ms, keepStale = 450 ms)` under a monitor, starts the worker thread if none (:25-33); worker `awaitNext()` (:69-78), opens one `SourceDataLine` of the default device (`defaultLine()` :103-109, buffer 1/20 s), writes the whole sound with a blocking `line.write` (:52), drains/closes after 0.8 s quiet (`IDLE_MS`, :97). A move that waited >2 x `lateMs` (300 ms) is skipped (:50). One thread, one line; sounds are written one after another (never mixed), so two moves cannot overlap.

### B.3 Is the hypothesis supported by the code?
YES for the code before `6d59c7bd`, shown by `git show 6d59c7bd^:android/app/src/main/kotlin/dev/reflux/android/AndroidSounds.kt`: `hand()` did `worker.execute { ... track.stop(); track.reloadStaticData(); setVolume; play }` for every request
on one thread with no age check and no coalescing, and scheduled an idle task per request (`worker.schedule` on every `hand`). The tracker records that desktop's queue kept the oldest and refused the newest. Both facts are in the old code/diff; the actual timings on the Fire TV were never measured (tracker says so).
Now (current code): backlog and stale playing are removed by construction (tests below). NOT shown by code, inferred: the device's own latency for starting a static `AudioTrack` on a Fire TV stick (HAL start, 20-100+ ms) is outside the queue; `MOVE_STALE_MS = 80` bounds only queue wait, so AC-UX-29-2 (<= 50 ms after focus) cannot be proven by the queue alone and 80 > 50. Android hardware status: `adb input keyevent` does not count as a remote here (tracker B-203 device note).

### B.4 What is missing or wrong (B-203 residual and UX-29)
- B-203: only the physical-remote check is owed (hold Down 5 s, ~10 presses/s, OK+Back burst, `dumpsys media.audio_flinger` meanwhile). `MOVE_STALE_MS` 80 vs AC 50 ms: choose and justify one (recommend 40 ms for the queue wait; then measure play-start latency on the stick: if track start dominates, replace the per-sound `AudioTrack` with `SoundPool`, the system's low-latency interface sound path - inferred, unmeasured).
- UX-29 kinds: the record lists move, open, back, confirm, switch, section, playback start, pause/resume, refused, edge. Code has five `MenuSound` values (MenuSounds.kt:13-28): MOVE, OPEN, CLOSE (= back), CONFIRM, REFUSED. Missing or to be given a "stated reason for none": switch (toggle/setting), section (rail change; today `after.page != before.page` -> OPEN/CLOSE, AppState.kt:1856), playback start, pause and resume (`PLAY_PAUSE` is explicitly excluded from sounds, AppState.kt:1808, and the player is silent by AC-5), edge (silent by design, `keyboardEdge` :1853 and docs/product/SOUND.md "the edge of a page is silent").
- UX-29 AC-4: no volume and no preview. `docs/product/SOUND.md` says "A separate volume was considered and left out" - direct conflict; there is one switch (SettingsScreen.kt:244-251, `AppState.setMenuSounds` AppState.kt:320-324, key `MenuSounds.MENU_SOUNDS`). Per-device storage exists (`setSetting` device setting). Gain path exists (`SoundRequest.gain`, Android `setVolume`, desktop `bytes()` multiply).
- UX-29 "original sound identity": current sounds are code-synthesised sine glides (MenuSoundDesign.design, MenuSounds.kt:47-53), originality is by construction; whether it is "an identity" and pleasant is unjudged (SOUND.md last line).
- UX-29 AC-5 "never over audio that plays": only Reflux's own playing mini-player is checked.

### B.5 Proposed implementation (small bounded phases)
- S1 (B-203 close-out): decide `MOVE_STALE_MS`; if changed edit SoundQueue.kt:44, DesktopSounds.kt `LATE_MS`(:98), docs/product/SOUND.md "No backlog", and the three test files; physical Fire TV check (see tests). Files: ui/state/SoundQueue.kt, desktop/app/DesktopSounds.kt, tests, SOUND.md, tracker entry.
- S2 (UX-29 volume + preview): add `MenuSounds.volume` (steps, default e.g. 100 %) applied as multiplier of `gain` inside `MenuSounds.play` (single gateway; no output changes), setting key `menu_sounds_volume` read at `AppState.kt:2668-2672` init, setter beside `setMenuSounds` (:320), a stepper row after the switch in SettingsScreen.kt:244-251 with preview by `sounds.play(MenuSound.CONFIRM)` on change (as `setMenuSounds` already does). Update the assertion in `MenuSoundsTest.nothingButTheGatewayPlaysASound`-style only if the gateway moves; it should not.
- S3 (UX-29 kinds): extend `MenuSound` with SWITCH (setting toggles; `feel(TOGGLE)` exists, Haptics event), SECTION if wanted; or document each missing one as "none" with reason in SOUND.md and in the record's evidence. Do not add playback-start/pause sounds (player is silent by AC-5): state reason. Keep few ("a sound for everything says nothing").
- S4 (UX-29 identity): only after S2/S3 and the developer's ear check (design values in `MenuSoundDesign.design`, MenuSounds.kt:47-53; `theyAreShortSoftAndWithoutAnEdge`, `pitch` tests measure level/length).
Files not to change: AndroidSounds.kt / DesktopSounds.kt except for S1 constants; the `heard()` mapping (AppState.kt:1851-1863) except for a new SWITCH case.

### B.6 Tests
Existing (verified names): `SoundQueueTest.aMoveNeverWaitsBehindAMoveOnlyTheNewestDoes`, `aStaleMoveIsDroppedNotPlayedLate`, `otherSoundsAreNotDroppedForMovesAndComeInOrder`, `theOthersAreFewAndTheOldestGoesFirst`, `anOtherSoundThatWaitedFarTooLongIsDropped`, `aConfirmRightAfterMovesIsPlayedAndNothingIsPlayedWhenOff` (AC-3);
`AndroidSoundsTest.aBurstOfMovesBehindASlowStartIsOneNewestMove`, `aMoveThatWaitedTooLongIsNotPlayed`, `aConfirmAfterMovesIsPlayedAndTheWaitingMoveIsNot`, `aLongRunMakesOneTrackASoundAndOneThread`, `anActivityThatGoesLeavesNoThread`, `aSoundAskedForAfterItHasGoneIsNotAFailure`;
`DesktopSoundsTest.aBurstOfMovesBehindASlowWriteLeavesOnlyTheNewest`, `aConfirmBehindMovesIsPlayedAndTheStaleMoveIsNot`, `aMoveThatWaitedTooLongIsNotPlayed`, `aSoundAskedForAsTheDeviceIsLetGoIsHeard`, `aroundTheMomentItGoesQuietNoneIsLost`, `quietItHoldsNothing`, `closedItPlaysNothing`, `withoutADeviceItIsQuietAndTriedAgainLater`;
`MenuSoundsTest.theyAreShortSoftAndWithoutAnEdge`, `rapidMovesAreFewAndSoftAndNeverBesideAnother`, `aControllerHearsWhereItIsGoing`, `arrowsAndEnterAreHeardAndTheKeyboardsEdgeIsNot`, `aMouseAndAFingerHearNothingAndNeitherDoesAnyoneWhoTurnedThemOff`, `whatIsDoneAfterAMoveThatWaitedIsHeard`, `aRefusalIsHeard`, `nothingButTheGatewayPlaysASound`; androidTest `MenuSoundsOnDeviceTest.activitiesMadeAgainLeaveNoThreads`.
To add: `MenuSoundsTest.theMenuVolumeScalesGainAndKeepsRatios`, `theVolumeIsKeptAndRestoredAcrossStarts` (AppState settings test next to `AppStateConstructionTest`), Settings row test (`SettingsScreen` search "Menu sounds"), a held-direction simulation: 10 s of 30 Hz Down presses through `AppState.dispatch` with a fake `SoundOutput` and clock asserting no two plays closer than `MIN_INTERVAL_MS` and every played request age <= 50 ms (needs a stub that records `now - at`, i.e. expose age via `SoundRequest.at`).
Verification environments: JVM; Windows (physical, desktop device line); Ubuntu VM (default sink via Java sound; VM has audio off per memory note, so only "no error / no device" is checkable there, and for playback tests measure with pw-top); physical Fire TV Stick 4K Plus with its remote (AC-2, 10 s hold, `dumpsys media.audio_flinger`), phone and tablet (keyboard or controller only; touch is silent by design).

### B.7 Dependencies, risks, decisions
- UX-14 (motion rules): UX-29 depends on it; no code dependency for S1/S2.
- D-B1 (open, recommend): AC-UX-29-2 50 ms vs `MOVE_STALE_MS` 80: set the queue's stale limit at 40 ms and treat device start latency separately, measured on the stick; if the stick exceeds 50 ms end to end with a static track, move to `SoundPool`.
- D-B2 (open, recommend): reverse the "no separate volume" line in SOUND.md (record AC-4 supersedes it) and add the volume as 5 steps with preview; the system stream volume is not reachable by Reflux (Android uses the sonification stream; desktop uses the default device).
- Risk: `MenuSounds` throttles (90/120 ms, 60 ms after another, 0.45 gain when held) interact with the 50 ms rule only through the queue; do not remove them.
- No D-xx exists for UX-29 beyond F-007 (decision 2026-11-30 referenced in SOUND.md).

---------------------------------------------------------------------------------------------------------------------------

## PART C. Phase 6 records (IMPLEMENTATION-PHASES.md:164-185, "Needs phases 1, 2, 4"; devices: receiver, HDR display on Windows, phone, tablet, Fire TV Stick; risk D-38 equipment)

Common facts: engines are mpv (`playback/mpv/.../MpvPlayer.kt`, `DesktopCapabilities.kt`) and Media3 (`android/app/src/main/kotlin/dev/reflux/android/playback/Media3Player.kt`, `AndroidCapabilities.kt`); both implement `core/.../playback/Player.kt`.
Observed capabilities: `desktop/engine/.../ObservedCapabilities.kt` (display, decode probe, audio output channels) feeds `DesktopCapabilities.of`. "Without the equipment the record stays open as a recorded limit" (phase's finished-when).

### PLAY-14 Truthful capability reporting (do first; gates PLAY-01/02/03/08/13, PERS-04)
- Status: Partially implemented. ACs: AC-1 no capability true/false without an observation or a named engine fact, held by a test; AC-2 after a playback the details name the output used.
- Current: `DesktopCapabilities.ENGINE_OUTPUTS_HDR = false` (playback/mpv/.../DesktopCapabilities.kt:45) and `audioPassthrough = emptySet()`, `atmosPassthrough = UNSUPPORTED` (:79-80) are constants with comments; `DeviceCapabilities.audioPassthroughKnown` exists (core/.../DeviceCapabilities.kt:94-95) and is used by Android (`AndroidCapabilities.kt:192-193`); `ObservedCapabilities` has display + decode + `audioOutput` channels observations (ObservedCapabilities.kt:63-110); `SupportReport.kt:62` prints "Audio passthrough".
- Missing: no per-capability provenance (observed / engine-stated / unknown); no test enforcing it; no "output used" field in the details (`PlaybackReport`). Desktop `canToneMap = true` is an engine fact stated as constant (DesktopCapabilities.kt:~84), `containers`/`videoDecoders` partly constant.
- Proposal: add `enum Provenance { OBSERVED, ENGINE_STATED, UNKNOWN }` and a `capabilityProvenance` map in `DeviceCapabilities` (core), set by `DesktopCapabilities.of` / `AndroidCapabilities`; surface in `SupportReport.kt` and the Advanced details (PlayerMenu.INFO, PlaybackSession.kt:~79 `INFO`); add observed audio-output name after play (mpv `audio-device`/`current-ao`, ExoPlayer `AudioDeviceInfo` already read in AndroidCapabilities audioOutput, :147).
- Do not change: version-selection logic semantics (`VersionSelector.kt:195`, `PlaybackAssessment.kt:113`) beyond reading `Unknown` as not-supported.
- Tests: existing `DesktopCapabilitiesTest`, `PlaybackCapabilitiesTest`, `PlaybackReportTest`, `PlaybackAssessorTest`; add `CapabilityProvenanceTest` (core commonTest) that fails when a boolean field has no provenance; a mpv-engine test (`MpvEngineTest`) for the output name. JVM + Windows (mpv) + Android instrumented.
- Dependencies/risk: none upstream; large surface in core so keep as the first small phase. No D-xx.

### PLAY-01 Audio passthrough on Windows and Linux
- Status: Missing. ACs: AC-1 on a named receiver each supported format lights its indicator, recorded with the device; AC-2 a refusing output plays decoded within 3 s and says so; AC-3 no capability says passthrough before a playback shows it.
- Current: `audioPassthrough = emptySet()` (DesktopCapabilities.kt:79); `audio-spdif` is not set anywhere (grep of playback/mpv: no hit); mpv options in `MpvPlayer.kt:~300-325` (`hwdec auto-safe`, `vo`, `ao` list for Linux).
- Missing: setting per output and per format (off by default), mpv `audio-spdif=ac3,eac3,dts,dts-hd,truehd` and `audio-exclusive` on WASAPI, a refusal fallback within 3 s (observe `ao` error/`audio-out-params` and reload decoded), a message, volume/speed disabled notes (mpv passthrough ignores volume and speed), observation feeding `ObservedCapabilities` (new `passthroughObserved` set).
- Proposal: `PlaybackPreferences` setting (device, per format) -> `Player.setAudioPassthrough(formats)` (new default no-op on the interface, core Player.kt) -> `MpvPlayer` sets `audio-spdif`; on failure event call `setProperty("audio-spdif","")` + reload at position; `ObservedCapabilities.passthrough(...)`; UI rows under Settings (PERS-04) and a notice via `app.notify`. Files: core Player.kt, MpvPlayer.kt, ObservedCapabilities.kt, DesktopCapabilities.kt, SettingsScreen.kt, PlaybackSession (notice). Not: Media3 side.
- Tests: JVM unit with a fake mpv property recorder; `MpvEngineTest`/`AudioOutputTest` (exist) for options; the real proof needs a receiver (D-38): Windows physical, Ubuntu VM cannot (no real sound; VM audio off). Recorded limit if no receiver.
- Dependencies: PLAY-14, D-38 (equipment), PERS-04 (UI). Risks: exclusive-mode WASAPI blocks other apps; keep off by default.

### PLAY-02 Audio passthrough on Android and televisions
- Status: Partially implemented. ACs: AC-1 Fire TV Stick + named receiver, E-AC-3 and AC-3 undecoded and details say so; AC-2 changing speed during passthrough still changes speed.
- Current: `AndroidCapabilities.audioOutput` (AndroidCapabilities.kt:147) reads output encodings; `audioPassthrough = audio.passthrough` (:192); Media3 passes through by itself (no code); speed via `Media3Player` playback parameters (not read for passthrough).
- Missing: observation that a stream was actually passed through (Media3 `AudioSink` `AudioTrackConfig`/`Format` encoding via an `AnalyticsListener.onAudioTrackInitialized` - inferred API), a details line, and a speed path: on speed change during passthrough, disable passthrough for that playback (`DefaultAudioSink` with `setEnableAudioTrackPlaybackParams`, or `ExoPlayer` `setAudioAttributes`/`setSkipSilence`... inferred; needs an API read) and re-prepare at position.
- Proposal: observation hook in Media3Player (state field `PlayerState.audioPassthrough`), report line in `PlaybackReport`, speed handler. Files: Media3Player.kt, AndroidCapabilities.kt, core PlayerState, PlaybackReport. Tests: android unit tests under `android/app/src/test` (Robolectric-free pieces), androidTest on the stick; JVM for report text. Physical: Fire TV Stick 4K Plus + receiver (D-38).
- Dependencies: PLAY-14, PLAY-13 (speed). Risk: device-specific audio HAL behaviour.

### PLAY-03 HDR output on the desktop
- Status: Research required. ACs: AC-1 on a named HDR display, engine's reported output PQ/BT.2020 with Windows HDR on, SDR with off; AC-2 SDR test card identical on/off; AC-3 on Linux details say converted to SDR.
- Current: `ENGINE_OUTPUTS_HDR = false` with doc "target-colorspace-hint not asked" (DesktopCapabilities.kt:45); display HDR state is read on Windows (`ObservedDisplay.hdr`, ObservedCapabilities.kt:16, `WindowsDisplays`); `DesktopCapabilities.of(displayShowsHdr, hdrOutput)` already derives HDR only where both true (:73-84); mpv `vo gpu-next,gpu` on Windows (MpvPlayer.kt:315). The record says the pinned mpv 0.42 sets the display colour space by default: unverified (no code).
- Missing: setting "Automatic / Always convert to SDR"; mpv `target-colorspace-hint=auto|no`; read mpv `video-out-params/colormatrix,gamma` after playback to observe PQ/BT.2020 and set `hdrOutput` from the observation, not the constant; Linux details line; Dolby Vision never claimed.
- Proposal: engine option in `MpvPlayer` (set before load from preference), observation in `ObservedCapabilities`, UI row (PERS-04), details text. Files: MpvPlayer.kt, DesktopCapabilities.kt, ObservedCapabilities.kt, Settings. Tests: mpv engine property test (JVM+Windows), no automated pixel proof for HDR; an SDR test card comparison (AC-2) can be a rendered-frame hash on mpv `screenshot-raw` (inferred). Physical: HDR display (D-38). Linux: no feasible HDR (D-26 accepts SDR): text only, testable on the VM.
- Dependencies: PLAY-14, D-38, D-26. Risk: highest of Phase 6 (research); leave as recorded limit without display.

### PLAY-04 Background audio on Android
- Status: Missing. ACs: AC-1 with it on, Home then ten minutes dark screen without a gap over 1 s on both Android devices; AC-2 with it off, leaving pauses as today; AC-3 Fire TV/Google TV keep no decoder, nothing in background.
- Current: `MainActivity.onStop` pauses and `standBy()` (MainActivity.kt:671-682); manifest has download services only (AndroidManifest.xml:77-95), no media service; the engine's `MediaSession` is created per `Media3Player` (Media3Player.kt:392-393, `SystemControls` :568); D-06 reverses the earlier ruling; D-27 (decisions:75) recommends "Off by default, phones and tablets only, for what the viewer was playing when they left".
- Missing: a foreground `MediaSessionService` (type mediaPlayback), notification with named controls, a setting `keepPlayingAudio` (device/profile), video-track disable on stop (`TrackSelectionParameters` `setTrackTypeDisabled(VIDEO)`), idle stop timer when paused long, lock-screen title hidden for PIN profiles, position restoration on return.
- Proposal: new `android/app/.../playback/PlaybackService.kt` owning the player when enabled; `AndroidPlatform.createPlayer` (AndroidPlatform.kt:~275) binds; `onStop` branches on the setting and `platform.television`. Manifest edit (service, FOREGROUND_SERVICE_MEDIA_PLAYBACK). Files: AndroidManifest.xml, MainActivity.kt, Media3Player.kt, AndroidPlatform.kt, SettingsScreen (row only on phone/tablet via a Platform flag), new service. Not: ui player state (`wasFullscreen`, presentation).
- Tests: JVM state tests (the setting), androidTest on phone and tablet; physical walk with `dumpsys media_session`, `dumpsys audio`; ten-minute dark-screen run (AC-1) on both devices. Fire TV: assert the row is absent.
- Dependencies: PLAY-06 (MediaSession API), D-27 (pending: confirm recommendation), D-06. Risk: foreground-service rules on Android 14+/17, notification privacy.

### PLAY-05 Desktop media keys
- Status: Partially implemented. ACs: AC-1 with another application in front each key acts once; AC-2 with nothing playing, keys left to the system.
- Current: `Keys.kt:mediaKeyOf` reads Windows virtual keys from `rawCode` only while a Reflux window has focus (Keys.kt, doc and constants `WINDOWS_MEDIA_*`); `DOCKED_ACTIONS` routes them to the docked playback (AppState.kt:2640-2642); no hook outside focus (design rule: no keyboard hook).
- Missing: acting when Reflux is not in front = through the system's media controls (PLAY-06): Windows SMTC (`SystemMediaTransportControls` via JNA/WinRT), MPRIS on Linux. While focused, keys must not also be acted on by SMTC (once each).
- Proposal: do not extend `Keys.kt`; implement through PLAY-06 and add a "media key arrived through the system" action path `PlaybackSession.handle(PLAY_PAUSE/NEXT/PREVIOUS)` + a guard that suppresses the focused-window read when the system control is registered (to avoid double). Files: new `desktop/app/.../SystemMedia*.kt`, Main.kt key dispatcher, DesktopPlatform. Tests: `DesktopKeysTest` (add double-delivery case), `DesktopShellTest`; physical Windows with another window in front; Ubuntu VM with `playerctl` for MPRIS (VM, not physical).
- Dependencies: PLAY-06. Risk: duplicate action (focused + SMTC).

### PLAY-06 System media controls
- Status: Partially implemented. ACs: AC-1 title, artwork, play, pause, next, previous in Windows' media panel and in GNOME's and Plasma's; AC-2 closing Reflux removes its entry, a desktop without D-Bus plays as before.
- Current: Android `MediaSession` per player (Media3Player.kt:392-393) with `SystemControls` (:568); Windows and Linux none; `LinuxIdleInhibitor.kt:23` shows the D-Bus-through-JNA route.
- Missing: Windows SMTC bridge (JNA to WinRT, or `Windows.Media.Playback`), Linux MPRIS2 service (`org.mpris.MediaPlayer2.reflux`) over D-Bus via JNA, metadata (title; artwork file; PIN profiles show "Reflux"), removal when nothing plays, failure isolation (`runCatching`, playback continues).
- Proposal: a `SystemMediaControls` interface in `ui/state/Platform.kt` (default no-op), `DesktopPlatform` implementation per OS, driven from `PlaybackSession` state changes (`onState`) and `handle` for incoming commands. Files: Platform.kt, PlaybackSession.kt (publish metadata), new desktop classes. Tests: JVM fake; Ubuntu VM with `dbus-send`/`playerctl` (VM evidence); Windows physical media panel; CachyOS VM for Plasma (AC-1 names GNOME and Plasma).
- Dependencies: none (feeds PLAY-04/05). Risks: native calls, D-Bus absent, privacy of titles.

### PLAY-07 Multi-part films
- Status: Partially implemented. ACs: AC-1 two-part fixture is one version with summed length, seek across boundary within 1 s; AC-2 resume in part 2; AC-3 "Dune" and "Dune: Part Two" stay two films.
- Current: `NameParser` finds `part` (core/.../identify/NameParser.kt:27,121), `ParsedMedia.part` (:67), stored as `MediaVersion.part` (library Mapping.kt:122); nothing joins parts; Offline uses `partOf` (Offline.kt:444).
- Missing: grouping rule in library identity (same folder, same name, same format, contiguous part numbers), a playback target of many files (mpv `edl://` or append; ExoPlayer `ConcatenatingMediaSource`/playlist), a summed duration and cross-part seek, resume mapping (position -> part + offset), "2 parts" label.
- Proposal: grouping in `library` (depends on LIB-01 membership), a `PlaybackTarget.Parts` in core, mpv EDL generation, Media3 concatenation. Large; schedule last among Phase 6 records or defer. Tests: core NameParser/grouping unit tests (negative "Dune: Part Two"), mpv engine fixture with two clips, androidTest for Media3.
- Dependencies: LIB-01 (Phase 3 migration order). Risk: scope; mark as "partly implemented" until engines done.

### PLAY-08 Disc structures
- Status: Missing. ACs: AC-1 unprotected BDMV and VIDEO_TS play main title with chapters/tracks on Windows and Linux; AC-2 same folder on a share and on Android gives its reason.
- Current: `MediaPathParser` returns `DISC_STRUCTURE` (core/.../identify/MediaPathParser.kt:77); library text "file of a disc copy, which Reflux can't play yet" (SourceLibraryScreen.kt:226); Windows libmpv has no disc support (D-26: LGPL build kept; allowing a disc build is pending).
- Missing: folder-level identification (one film per disc folder, main-title only), playing via `bluray://`/`dvd://` (libmpv with libbluray/libdvdnav), reasons for share and Android, protected-disc reporting.
- Proposal: blocked by D-26 on Windows; Linux libmpv (system) may already have `dvd://`/`bluray://` (inferred, not checked): do Linux + reasons first. Files: MediaPathParser, library grouping, MpvPlayer target building, ui text. Tests: core parser tests, a tiny synthetic VIDEO_TS fixture only if licence-free (inferred: generate with ffmpeg/dvdauthor in the Ubuntu VM).
- Dependencies: PLAY-14, D-26. Defer to the end; record the limit if the build decision is "no".

### PLAY-09 Picture controls
- Status: Missing. ACs: AC-1 all at zero is identical to none; AC-2 interlaced fixture shows no combing with deinterlacing on; AC-3 Reset returns everything in one action.
- Current: none (grep of `playback`, `android/app/src/main` for panscan/zoom/brightness/contrast/deinterlace: no hit).
- Proposal: add the controls under Advanced (PLAY-15 says new controls go in lists, not the bar): `PlayerMenu.ADVANCED` options (PlaybackSession.kt `options()` area ~:760-860) with aspect/zoom (mpv `video-aspect-override`, `panscan`/`video-zoom`; Media3 `setVideoScalingMode` and surface scaling), desktop-only `deinterlace`, `brightness`, `contrast`, `saturation`, `gamma`, one reset. New `Player.setPicture(PictureAdjust)` (default no-op). Files: core Player.kt, MpvPlayer.kt, Media3Player.kt (aspect/zoom only), PlaybackSession.kt (options/choose/adjust at :920), PlayerOverlay lists, tests. Per-title or global: recommend not persisted (reset on next title) to match "for the current title" style; open question.
- Tests: `PlayerMenusTest` (exists), PlaybackSession unit tests; mpv engine test reading properties back; AC-2 with an interlaced fixture and combing metric (inferred, `ffmpeg` generated); physical: Windows; Android only aspect/zoom on phone/tablet/Fire TV.
- Dependencies: none; PLAY-15 layout. Risk: Android colour controls only "if free" - default to not offering.

### PLAY-10 Chapter navigation
- Status: Implemented, needs refinement. AC-1: on a three-chapter fixture each step lands within 100 ms (desktop) and 500 ms (Android).
- Current: `PlayerMenu.CHAPTERS` (PlaybackSession.kt:77, offered if >1 chapters :695; list options :760-763; choose -> `seekTo(chapter.startMs)` :850); marks on the timeline; `SkipSegments` (:629). `MEDIA_NEXT`/`PREVIOUS` act on episodes (`PlaybackController.kt:67-71`, restart if >5 s).
- Missing: a next/previous chapter step action (new `SemanticAction`s or keys, e.g. Page keys are already PREVIOUS/NEXT = episodes; do not reuse), "previous near the chapter start goes to the one before" rule.
- Proposal: pure function `ChapterSteps.target(chapters, position, forward, nearStartMs)` in core; `PlaybackSession.stepChapter(forward)`; bind to keyboard (e.g. `[` `]`; check `Key` enum) and a Chapters-list shortcut, announce the chapter name via `announces`. Files: core playback (new small file), SemanticAction.kt, InputMapping.kt, PlaybackSession.kt. Tests: core unit test (exact rule), PlaybackSession test with fake player, `PlaybackControllerTest`-style; latency check on mpv fixture (`MpvEngineTest`) and Android (androidTest). Keep next-episode control separate.
- Dependencies: none. Risk: key choice vs INPUT_MODEL (open question; recommend `PAGE_UP/DOWN` stay episodes).

### PLAY-11 Audio-track selection
- Status: Implemented, needs refinement. ACs: AC-1 a profile preferring Japanese starts a dual-audio episode in Japanese, another in English; AC-2 a choice in one episode holds in the next.
- Current: `selectAudio` (PlaybackSession.kt:1073-1078) records `chosenAudio` (:145, reset at :326, used at :471); profile languages `ProfilePlayback.audio` -> `over(device)` (ProfilePlayback.kt:21) -> `AppState.viewer` (AppState.kt:1274); subtitle choice remembered per work (`remember`/`rememberSubtitle`, PlaybackSession.kt:1089-1093); nothing equivalent for audio (the record says so).
- Missing: remembering audio choice per work/show (language, channels) like `SubtitlePreference`, applied by `TrackSelector` for the next episode.
- Proposal: add `AudioPreference` beside `SubtitlePreference` (core), library persistence next to `rememberSubtitle`, `TrackSelector` reads it. Files: core playback/TrackSelector, SubtitlePreference-like new class, library store, PlaybackSession.selectAudio. Tests: `TrackSelectorTest`, `ProfilePlaybackTest`, `SubtitlePreferenceTest` exist; add `AudioPreferenceTest`, a `PlaybackSessionTest` for two episodes. JVM only (+ one device spot check).
- Dependencies: PROF-04 (exists, ProfilePlayback). Risk: library schema change = migration; check with Phase 3's migration order (this adds a settings key per work, likely none).

### PLAY-12 Video-track selection
- Status: Partially implemented. AC-1: two-track fixture offers the list and switches on both engines; ordinary file shows none.
- Current: `MpvPlayer.selectVideo(trackId)` -> `vid` (MpvPlayer.kt:112); no list in `PlayerMenu`; `PlayerState` has audio/subtitle tracks (video tracks field not verified).
- Proposal: add `videoTracks` to `PlayerState`/`TrackType.VIDEO` (core), mpv track-list already parsed in `MpvTracks.kt` (not opened), Media3 (`C.TRACK_TYPE_VIDEO` group at Media3Player.kt:~461-470 handles audio/text only), a list under Advanced shown only if >1 picture tracks, `Player.selectVideo` on the interface. Tests: `MpvEngineTest` with a two-video-stream fixture, androidTest for Media3, `PlayerMenusTest`.
- Dependencies: none. Risk: low value; do after PLAY-09 pattern.

### PLAY-13 Playback speed
- Status: Implemented, needs refinement. AC-1: at each speed, duration right within 1 % and a 440 Hz tone keeps pitch within 1 %.
- Current: `PlaybackController.SPEEDS` 0.5..2.0 (:174), `nextSpeed` (:180-181), `PlayerMenu.SPEED`, `setSpeed` (PlaybackSession.kt:1067); mpv `speed` property (MpvPlayer.kt:82), Media3 speed.
- Missing: shown while not normal (an indicator in the bar/timeline, e.g. "1.5x"), reset to 1.0 at next title (verify `app` carry-over: only volume/mute carry over, AppState.kt:444-445, `rememberVolume` PlaybackSession.kt:1298), announce, passthrough interplay (PLAY-02), pitch/duration fixture tests.
- Proposal: small label in the bar's existing button (speed button shows value, PlayerOverlay ~:530-550), `PlaybackSession` resets speed at `load`. Tests: `PlaybackControllerTest`, `PlayerExtrasTest`, add engine test with a generated 440 Hz sine (mpv `audio-pitch-correction` default yes: inferred) and `FormatFixtureTest` style; Android androidTest.
- Dependencies: PLAY-14 (passthrough note). Risk: PLAY-15 bar width.

### PLAY-15 Seek-bar space and control density (constraint on all of Phase 6)
- Status: Implemented and verified. AC-1: after every player feature of the programme, the layout test still passes at six sizes and largest text.
- Current: `PlayerControls.timelineAbove` (PlayerControls.kt:62: bar - buttons < max(320, bar/2)), `buttonsWidth` (PlayerOverlay.kt:635-647), `PlayerChromeLayoutTest.theTimelineKeepsRealWidthAtEverySizeAndNextEpisodeTakesNoneOfIt` (:80).
- Action: run `PlayerChromeLayoutTest`, `PlayerControlsTest`, `HandheldLayoutTest` after each Phase 6 player change (PLAY-09, 10, 13, 16). No code change by itself.

### SUB-01 Subtitle background (Implemented and verified)
- AC-1: on a phone, a tablet and the Fire TV the chosen background is seen in a capture of a text subtitle.
- Current: `SubtitleStyle.background/backgroundOpacity` (core/.../SubtitleStyle.kt:19-21, `OPACITIES` 25..100), mpv `sub-border-style background-box` / `sub-back-color` (MpvPlayer.kt:427-428), Android subtitle layer drawn in `MainActivity.kt:724` from `player.cues`.
- Missing: device captures only. Proposal: no code; physical captures (phone, tablet, Fire TV) with `adb exec-out screencap`, stored under docs/verification; record in VERIFICATION.md. Tests: `SubtitleStyleTest` exists.

### SUB-02 Subtitle size (Implemented, needs refinement)
- AC-1: a text, an ASS and a PGS fixture each grow by the chosen factor on both engines.
- Current: `SubtitleStyle.SIZES` 60..200 (SubtitleStyle.kt:46), mpv `sub-scale` (MpvPlayer.kt:424) and `sub-ass-override` (:425); Android scales text and picture (doc at SubtitleStyle.kt:7-10).
- Missing: mpv does not scale picture subtitles by `sub-scale` (inferred; PGS/VobSub are bitmaps - a different path, e.g. `sub-ass-style-overrides` does not apply; needs an engine probe); no test measures the growth; the setting's text must say where a kind cannot scale.
- Proposal: engine capability per `SubtitleKind` (`SubtitleKind.of`, SubtitleStyle.kt:134) feeding a note in the "Subtitle appearance" panel (`PlayerMenu.SUBTITLE_STYLE`). Tests: engine fixture measuring rendered subtitle height (mpv `screenshot-raw` or the `sub-text` bounding via `sub-bitmap`... inferred), `SubtitleStyleTest`, androidTest on Media3. Environments: Windows, Ubuntu VM (mpv), physical Android.

### SUB-03 Subtitle position, delay and kinds
- Status: Partially implemented. ACs: AC-1 each step moves the next cue by 0.1 s on both engines, earlier and later; AC-2 next title starts without a delay.
- Current: position exists (`SubtitleStyle.position` / `lift`, SubtitleStyle.kt:16,82). No delay anywhere (grep for subtitleDelay/sub-delay: no hits).
- Proposal: delay is playback state, not style: `PlayerState.subtitleDelayMs`, `Player.setSubtitleDelay(ms)` (core Player.kt), mpv `sub-delay` property (seconds; note libmpv sign convention: positive delays subtitles - verify), Android: shift cue lookup by the delay in the cue source (Media3Player cue flow, Media3Player.kt:190 `mutableCues`) - Media3 has no delay setter (inferred), so implement in a `CueDelay` wrapper that re-publishes cues by `position - delay`. UI: rows "Later / Earlier / Reset" with value shown in the Subtitles list (visible while not zero, announced), reset to zero at `load`. Files: core Player.kt/PlayerState, MpvPlayer.kt, Media3Player.kt, PlaybackSession.kt (options, adjust), docs/product/PLAYBACK.md.
- Tests: PlaybackSession test with fake player; mpv engine test (property round-trip + cue timing with an .srt fixture); Media3 unit test of `CueDelay` clock; AC-2 PlaybackSession test across two loads.
- Dependencies: none. Risk: Media3 cue timing needs the player clock; keep delay in 0.1 s steps, range +/-30 s (recommend).

### SUB-04 Subtitles and the controls (Implemented, needs refinement)
- ACs: AC-1 on each form factor showing/hiding controls moves subtitles once each way with no overlap; AC-2 with subtitle settings open a sample or the live line is visible.
- Current: `PlayerOverlay` computes `clearance = if (mode == SHOWN) bar else 0f` and calls `player.keepSubtitlesClear` (PlayerOverlay.kt:~314-318) -> `PlaybackSession.keepSubtitlesClear` (:1099-1105) -> `Player.setSubtitleClearance`; mpv `sub-pos` from `SubtitleStyle.lift` (MpvPlayer.kt:95,101). `SubtitlePlacementTest.openingAListLeavesTheSubtitlesWhereTheBarPutThem` (SubtitlePlacementTest.kt:18). B-137 Fixed.
- Missing: device walk (phone, tablet, Fire TV; the record notes "no device or VM walk"); a sample/live line during the appearance panel on all forms (check Android: cues drawn by MainActivity.kt:724; sample line not verified).
- Interaction with PLAY-16: the new volume indicator must not move subtitles (volume must not set `clearance`; with controls hidden the indicator is a separate small layer outside the bar region) - include in the PLAY-16 tests.
- Tests: existing above + captures on devices; no new code unless the walk finds overlap.

### PERS-04 Advanced playback preferences
- Status: Partially implemented. ACs: AC-1 each preference changes the behaviour it names on both engines where it applies; AC-2 a choice a platform cannot honour is not shown there.
- Rows named: preferred version by rule, seek step, rewind on resume, watched threshold, next-episode countdown, skip intros/credits (ask/auto), hardware decoding (auto/off), passthrough, HDR "when built". No free-text engine options.
- Current constants: seek step `PlaybackController.SEEK_STEP_MS = 10_000` (:170); watched `WatchRules.COMPLETION_RATIO = 0.90` (core/.../watch/WatchRules.kt:13); countdown ticks `COUNTDOWN_TICK_MS` (PlaybackSession.kt:1321, countdown logic ~:1280-1290); skips: `skippable`/`skip` (PlaybackSession.kt:627-631, 1045); hwdec `auto-safe` constant (MpvPlayer.kt:313); languages already per profile (`ProfilePlayback`, key `playback.languages`). Existing profile settings pattern: `Library.profileSetting` (AppState.kt:2615-2620 `profilePreferences`).
- Missing: a `PlaybackPreferences` model (profile or device per row; recommend profile for rules/countdown/skip, device for decoding/passthrough/HDR), settings rows (depends on PERS-06 structure), plumbing into `PlaybackController` (seek step), PlaybackSession (rewind on resume at `load`, countdown length, auto-skip), `WatchRules` (threshold parameter), mpv `hwdec` option (allowlist: `auto-safe`/`no`; never text, AC security), version rule inputs (`VersionSelector`).
- Proposal: one new core class `PlaybackPreferences` (encode/decode like `ProfilePlayback`, with defaults and a one-sentence description list), `AppState` loads it at profile switch next to `profilePreferences` (:2615), exposes it to playback; rows land in SettingsScreen via PERS-06. Do one preference per small commit in the order: seek step, rewind on resume, countdown, skip mode, watched threshold, hwdec, then passthrough/HDR after PLAY-01/03.
- Tests: `PlaybackControllerTest` (step), `PlaybackSessionTest` (rewind, countdown, auto-skip), core `WatchRulesTest`-style, `ProfilePlaybackTest`-style round trip, mpv option test (`MpvEngineTest`); JVM for state, Windows for hwdec effect.
- Dependencies: PERS-06 (settings structure), PLAY-14. Risk: schema keys per profile; keep every row's default equal to today's behaviour (acceptance defaults).

---------------------------------------------------------------------------------------------------------------------------

## PART D. Dependency graph (records)

```
PLAY-14 -> PLAY-01, PLAY-02, PLAY-03, PLAY-08, PLAY-13, PERS-04(hw/passthrough/HDR rows)
PLAY-06 -> PLAY-04, PLAY-05
PERS-06 (Phase 5/settings) -> PERS-04 rows;  PLAY-01/03 -> PERS-04 passthrough/HDR rows
LIB-01 (Phase 3) -> PLAY-07
D-38 (equipment) -> PLAY-01, 02, 03 ;  D-26 -> PLAY-03 (Linux SDR), PLAY-08 ;  D-27 -> PLAY-04
PLAY-15 (constraint) <- PLAY-09, 10, 13, 16 ;  PLAY-16 depends PLAY-15
PLAY-16 / B-207 / B-208 : independent of the rest (touches PlaybackSession, ChromeModel, PlayerOverlay, AppState.backRoute)
UX-29 / B-203 : independent (MenuSounds, SoundQueue, Settings row); UX-14 soft
PLAY-12, PLAY-09 : share "list under Advanced + Player interface method" pattern
SUB-03 shares PlaybackSession options + Player interface with PLAY-09/12
```

## PART E. Recommended order (small bounded phases)

| # | Records | Files (main) | Targeted tests | Physical / VM check |
| --- | --- | --- | --- | --- |
| P1 | B-208 + PLAY-16 back rule (A.5-1/2/6) | PlaybackSession.kt, AppState.kt (`backRoute`), PresentationTest/PlayerM10Test | `PresentationTest`, `PlayerM10Test`, `PlaybackSessionTest` | Windows keyboard: F, Escape in fullscreen (physical); Ubuntu VM F11/Escape |
| P2 | B-207 + PLAY-16 volume indicator (A.5-3/4/5) | PlaybackSession.kt, ChromeModel.kt, PlayerOverlay.kt, Fixtures if needed | `ChromeModelTest`, `PlaybackSessionTest.semanticActionsDriveTheEngine`, `PointerTest.theWheel...`, `PlayerChromeLayoutTest` | Windows keyboard + wheel; Fire TV remote (what a hardware volume press and Up/Down show) |
| P3 | B-203 residual + UX-29 volume/preview (B.5 S1, S2) | SoundQueue.kt, DesktopSounds.kt, MenuSounds.kt, AppState.kt, SettingsScreen.kt, SOUND.md | `SoundQueueTest`, `DesktopSoundsTest`, `AndroidSoundsTest`, `MenuSoundsTest` + new | Fire TV remote 10 s hold, `dumpsys media.audio_flinger`; Windows; phone/tablet with a controller |
| P4 | PLAY-14 | core DeviceCapabilities.kt, DesktopCapabilities.kt, AndroidCapabilities.kt, SupportReport.kt, PlaybackReport | `DesktopCapabilitiesTest`, `PlaybackReportTest`, new provenance test | none (JVM) then Windows details view |
| P5 | PLAY-13 (indicator, reset), PLAY-10 (chapter step) | PlaybackSession.kt, PlayerOverlay.kt, core input, ChapterSteps | `PlaybackControllerTest`, `PlayerMenusTest`, new | Windows; engine fixtures |
| P6 | SUB-03 delay, SUB-02 note/fixtures, SUB-04/01 device captures | core Player.kt, MpvPlayer.kt, Media3Player.kt, PlaybackSession.kt | `SubtitleStyleTest`, `SubtitlePlacementTest`, `MpvEngineTest` | phone, tablet, Fire TV captures (physical); Ubuntu VM mpv |
| P7 | PLAY-11 audio memory, PLAY-12 video list, PLAY-09 picture controls | core TrackSelector, Player.kt, MpvPlayer.kt, Media3Player.kt, PlaybackSession.kt | `TrackSelectorTest`, `PlayerMenusTest`, engine fixtures | Windows; phone for aspect/zoom |
| P8 | PERS-04 (one row per commit, after PERS-06) | new core PlaybackPreferences, AppState, Settings, controller | listed per row | Windows (hwdec) |
| P9 | UX-29 kinds/identity (S3, S4) | MenuSounds.kt, AppState.heard, SOUND.md | `MenuSoundsTest` | the developer's ear on Fire TV/phone |
| P10 | PLAY-06 then PLAY-05 then PLAY-04 | Platform.kt, desktop native classes, Android service | JVM fakes | Windows media panel; Ubuntu/CachyOS VM MPRIS; phone + tablet ten-minute dark run |
| P11 | PLAY-01, PLAY-02, PLAY-03 (equipment) | MpvPlayer.kt, ObservedCapabilities.kt, Media3Player.kt | option/property tests | receiver, HDR display (D-38); else recorded limit |
| P12 | PLAY-07, PLAY-08 | library, core, engines | parser/grouping tests, fixtures | defer; D-26 and LIB-01 first |

Parallel without touching the same files: P3 (sounds: MenuSounds/SoundQueue/DesktopSounds/Settings row) is disjoint from P1/P2 (player state) - the only shared file is `AppState.kt` (P1 edits `backRoute` ~:2012; P3 edits ~:318 and ~:2668): different regions, merge-safe but one implementer should hold AppState at a time. P4 (core capabilities), P10 (native media controls, new files), P11 (engine option files MpvPlayer/ObservedCapabilities) are separable. P1 and P2 both edit PlaybackSession.kt and must be one implementer, sequential. P5, P6, P7 all edit PlaybackSession.kt/Player.kt/MpvPlayer.kt: serialize them. P6 (Media3Player/mpv) and P11 share MpvPlayer.kt: serialize.

## PART F. Facts I could not verify
- Whether F really opens the mini-player on Windows: the code shows no such path (only Escape/Back does); needs a repro (run with `KeyTrace`, Main.kt:278).
- What the Fire TV shows on a hardware volume press: `Input.key` returns null for volume (EngineOnDeviceTest.kt:194), but `MainActivity`'s key dispatch was not read; B-207's TV part is unexplained by the code beyond D-pad arrows' `touch()`.
- Real play-start latency of a static `AudioTrack` on the Fire TV stick (B-203 timings never measured); `SoundPool` as a faster path is inferred.
- Whether mpv 0.42 on Windows already switches the display's colour space (PLAY-03 note in the record); mpv `sub-scale` on bitmap subtitles; `audio-spdif` behaviour under WASAPI shared mode; Media3 passthrough observation API; Media3 cue-delay support.
- Names/keys for chapter-step bindings and whether `Key` enum has bracket keys (not opened); `PlayerState` video-track field existence; `MpvTracks.kt` contents; `PlaybackReport` shape; library schema for per-work audio preference.
- Whether any hidden `Player.setVolume` consumer other than `PlaybackController` and `PlaybackSession.setVolume` exists on Android (Media3Player.kt:311 only checked at the signature).
- The decisions D-26, D-27, D-38 are quoted from DECISIONS.md rows (lines 74, 75, 85); their final text beyond the first columns was not re-read.
