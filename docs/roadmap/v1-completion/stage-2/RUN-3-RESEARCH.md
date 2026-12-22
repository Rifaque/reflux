# Run 3: research

**Written 2026-12-16, at Run 2's closure, against `feat/beta-4-foundations`.** What Run 3 is, how the code it touches works today, what each piece of work needs, in what order, and what the developer has still to decide. Nothing here is built. The plan that follows from it is [RUN-3-IMPLEMENTATION-PLAN.md](RUN-3-IMPLEMENTATION-PLAN.md); the first thing to read in a new working session is RUN-3-STARTUP-HANDOFF (removed; in Git at `37ce4450`).

The detail is in six maps under [run-3/](run-3/), each with files, symbols and line numbers read from the code at Run 2's close. **Line numbers drift: check each against HEAD before editing.** Every map ends with the facts it could not verify; they are not repeated here.

| Map | Covers |
| --- | --- |
| [HOME-AND-DISCOVERY.md](run-3/HOME-AND-DISCOVERY.md) | HOME-12, HOME-10, HOME-11's remaining target, B-216, SEARCH-07's pictures |
| [PLAYER-AND-SOUNDS.md](run-3/PLAYER-AND-SOUNDS.md) | PLAY-16, B-207, B-208, B-203 and UX-29, every Phase 6 record |
| [SYSTEM-VOLUME.md](run-3/SYSTEM-VOLUME.md) | Volume as the system's master volume; where the slider goes |
| [SIDEBAR.md](run-3/SIDEBAR.md) | Why the sidebar floats; three integrated directions |
| [PHASES-5-AND-8.md](run-3/PHASES-5-AND-8.md) | Background checks, notifications (Phase 5); updates and distribution (Phase 8) |
| [PHASE-7.md](run-3/PHASE-7.md) | New sources and system integration |

## 1. Scope

Run 3 is **Phases 5 to 8** of [IMPLEMENTATION-PHASES.md](IMPLEMENTATION-PHASES.md), with what Run 2 handed on:

- **Carried by decision (2026-12-15 and 16):** HOME-12 (a curated Home, product-wide), HOME-10 (recommendations made on the device), HOME-11's 1.5 s target, B-216 (More Like This), B-215's legibility over a busy backdrop, PLAY-16 with B-207 and B-208, UX-29 (the sound palette) with B-203's listening check, SEARCH-07-8 (stills found by identifiers).
- **Open in Run 2's own scope** ([RUN-2-CLOSURE.md](RUN-2-CLOSURE.md#f-what-remains)): DOWN-05, DOWN-11-3, DOWN-12-2, PROF-07-1 and 2, PROF-08, PERS-01.
- **New directions under research (2026-12-16), not decided:** the volume control as the system's master volume on Windows and Linux (PLAY-17), a vertical slider at the player's right, and an integrated sidebar (UX-30). Both records are entered as "Research required" and "Pending developer decision".

Phases 9 (website) and 10 (convergence, including DETAIL-06) are not Run 3.

Run 3 holds more than one run can finish well. [The plan](RUN-3-IMPLEMENTATION-PLAN.md) orders it by what the developer has asked for most (the player, Home, sounds, volume, sidebar), then Phases 5, 7 and 8, and says where to stop.

## 2. Home and discovery

**How Home is made.** `Library.home` (`library/…/Home.kt`) reads the library once, builds one `RowCandidate` per row with a `reason`, lets `HomeRules.compose` judge them (a work in at most two rows, no two rows starting alike, a minimum per row), and shows them in the profile's `HomeLayout` order, whose default is `HomeSection`'s order. The `reason` is the subtitle under each row (`SectionHeader`, `ui/…/components/Controls.kt`). The hero is `Hero.select`. The kept Home (`KeptHome.kt`) is drawn at start and replaced in place.

**HOME-12** is a reordering, a rename, a threshold and fewer subtitles, all in `Home.kt`, `HomeRules.kt` and `HomeScreen.kt`. A stored layout keeps its order, so the developer must decide whether profiles that stored the old default move to the new one (recognisable in `HomeLayout.decode`). **Conflict:** AC-HOME-05-1 wants every row to carry a reason a test can check; HOME-12 wants fewer shown. Recommended: keep every reason in the data, the screen reader's words and the tests; show it only for personal rows. Needs a decision.

**HOME-10** has no engine today; the proposal is one pure `Taste` (new `library/…/Taste.kt`) read by the genre rows, Because You Watched, the hero and possibly More Like This. Nothing leaves the device (a test with a recording HTTP client).

**HOME-11.** Measured on the phone: first frame of Home 3.9 to 4.2 s, the kept read 1.2 to 1.4 s against 26 ms on the JVM. Found in code: Android's database is opened without write-ahead logging (`AndroidEnvironment.kt`), so the kept read and the full read, both started as Home composes, share one connection. **Inferred, not measured.** The smallest fix is to start Home's full read after the kept read answers (`HomeScreen` plus a condition in `AppState.readState`); the larger is write-ahead logging with its backup and migration tests.

**B-216.** `MoreLikeThis.of` needs three playable related works; films and shows share the rule; no gap is left. Whether to change the rule is a product question, best answered with HOME-10.

**SEARCH-07-8.** Stills come from Jellyfin, Plex and Trakt's screenshots. TMDB and TheTVDB are known only as identifiers; adding either is a new provider and needs the developer's approval.

## 3. The player: state, input and presentation

From [PLAYER-AND-SOUNDS.md](run-3/PLAYER-AND-SOUNDS.md), part A:

- **B-207** (a volume change brings up the whole player): every volume route (arrows, M, the wheel, the bar's mute and slider) goes through `PlaybackSession.handle` or `setVolume`, both of which call `touch()`, which shows the chrome. The fix is a volume path that does not touch, with its own compact indicator (PLAY-16), one at a time, hidden after a pause.
- **B-208** (leaving fullscreen can open the mini-player): Back and Escape run `if (!collapse()) close()`, and `collapse()` both restores the window and enters the mini-player. The code shows no path from F to the mini-player; that needs a reproduction with `KeyTrace`. Fullscreen, windowed and the mini-player need to be distinct states, with the mini-player entered only on request and leaving it restoring what was there.
- Both edit `PlaybackSession.kt` and `AppState.kt` and go one after the other.

## 4. Volume as the system's master volume (new, under research)

From [SYSTEM-VOLUME.md](run-3/SYSTEM-VOLUME.md):

- **Today.** Desktop volume is mpv's own `volume` and `mute` properties (`MpvPlayer.kt`), a gain inside Reflux, carried between plays in `AppState.volume` and not kept across restarts. So a Windows master at 5 % and Reflux at 100 % play at 5 %, which is the confusion the developer describes.
- **Android and Fire TV** already follow the system. `AndroidPlatform.systemVolume = true`, so no volume control is drawn, and the hardware keys fall through to the system. An application can set the media stream but not a television's or receiver's volume over HDMI-CEC (platform documentation). **Recommended: no change on Android and televisions.**
- **Windows:** `IAudioEndpointVolume` on the default output device sets and reports the master level and mute. A change callback carries a context identifier, which lets Reflux ignore its own echoes, and `IMMNotificationClient` reports a change of output device. `ISimpleAudioVolume` is the application's session volume, not master. Through JNA, which Reflux already uses; COM may need `jna-platform`, which is not yet a dependency.
- **Linux:** the default sink of PulseAudio or PipeWire (through `pipewire-pulse`), via libpulse with JNA or `pactl`, with change events. The ALSA mixer is a fallback where there is no sound server. mpv's `ao-volume` on these outputs is the stream's volume, not master.
- **The design proposed:**
  - **Port and adapters:** a `SystemVolume` port in core (a level and mute flow, `set`, `setMuted`; null when unavailable), with an optional member on `Platform` and Windows and Pulse adapters.
  - **Routing:** while an adapter is present, the session's volume actions go to it and mpv stays at 100.
  - **Echo and fallback:** echoes are ignored by tag or by value. Without an adapter, today's behaviour stays.
  - **Output device changes:** a change of device rebinds and shows the indicator once.
- **The risk:** master volume is global and outlives Reflux; mute in Reflux silences everything. **Recommended: an opt-in desktop setting** ("Volume: Reflux only / System"), which is the developer's call, given the defaults policy.
- **The slider's place:**
  - **What every design needs:** PLAY-16's indicator, which also shows changes made outside Reflux.
  - **Recommended:** keep the bar's mute and slider as the control and build the indicator first. Decide on a vertical slider at the right afterwards, with the six-size evidence. It adds a focus target outside the bar's order (unreachable by a controller, which has no volume mapping) and competes with the side lists, and master-volume support does not need it.

## 5. The sidebar (new, under research)

From [SIDEBAR.md](run-3/SIDEBAR.md):

- **Why it floats.** The rail is not in a row with the page. `Chrome` draws `NavigationRail` over the pages, and `chromeInsets` reserves its width for the page's content. Pages that open on artwork (Home, Details) are deliberately drawn under the navigation whenever `MaterialTier.artworkUnderNavigation` is true, which is every tier but BASIC. On desktop and tablet the rail is a rounded glass card with 8, 10 and 4 dp margins: that is the dead space on its left.
- **On a television** the rail has no card, only a shade, and widens over the page while focused.
- **The desktop sidebar** (216 dp, 76 collapsed) already reflows the page when collapsed or expanded.
- **The three directions:**

| Direction | What it is | For | Against |
| --- | --- | --- | --- |
| A. Fixed integrated column | Nothing behind the rail; flat surface; content starts at its edge | Answers the feedback; BASIC already draws it; cheaper on the Fire TV | The hero loses its full width |
| B. Expandable integrated | Expansion takes layout space | Desktop already reflows | On a television, reflowing on every focus moves the page 144 dp; risky after B-200 |
| C. Responsive hybrid | Desktop and tablet as A, desktop keeps its collapse; TV keeps a 64 dp column with an overlay on focus; phone unchanged | One visual language, least risk | Two behaviours to keep consistent |

- **Recommended, not decided: C, in two steps.**
  - Desktop and tablet first: remove the floating card for a flat neutral surface, and start artwork pages at the rail's edge.
  - Then the television, after a Fire TV frame capture.
  - Throughout, keep the TV rail's overflow fix, B-209's narrow rail and B-214's tabs.
- **Open questions:**
  - Hero under or beside the rail?
  - A solid or frosted surface?
  - Should the tablet collapse?
  - Should the television reflow?
  - Should the collapsed width stay 76 dp?
  - What exactly did the tester mean by the dead space?

## 6. Sounds

- **B-203 in code:** its fix (`6d59c7bd`) drops stale moves in `SoundQueue` (`MOVE_STALE_MS = 80`), with tests.
- **Still owed:** someone listening on the Fire TV. AC-UX-29-2 says 50 ms where the code uses 80: decide one.
- **UX-29:** an original palette, the kinds of sound, a volume and a preview setting. Steps S1 to S4 are in [PLAYER-AND-SOUNDS.md](run-3/PLAYER-AND-SOUNDS.md), part B. It shares only `AppState.kt` with the player work, in other regions.

## 7. Phases 5 to 8

- **Phase 5** ([map](run-3/PHASES-5-AND-8.md)): first a background engine with an outbox (P5-A), in library and JVM-only. Then preferences and secrets, Android, desktop, televisions and the history page, and cheap change signals. Android and desktop touch disjoint trees.
- **Phase 6** ([map](run-3/PLAYER-AND-SOUNDS.md), parts C to E): PLAY-14 (truthful capabilities) gates the rest. Passthrough and HDR need equipment (D-38). PLAY-15's seek-bar width constrains every control added.
- **Phase 7** ([map](run-3/PHASE-7.md)):
  - SEC-04's input limits come first: today `JdkHttpFetcher` and the WebDAV XML reader have no size limit.
  - Open with Reflux (SRC-08) needs playback without a library item and touches `AppState` and `PlaybackSession`.
  - Emby, SEARCH-05 and the passphrase store wait for decisions.
  - PERF-02 starts with a measurement of a start right after the computer is switched on.
- **Phase 8** ([map](run-3/PHASES-5-AND-8.md)): a signed release index (needs D-37, key custody) gates the rest; Windows signing waits for D-41.

## 8. What the developer has to decide

| # | Question | Gates |
| --- | --- | --- |
| 1 | System master volume on Windows and Linux: opt-in setting, default, or replace? | Workstream V |
| 2 | A vertical slider at the player's right: yes, no, after the indicator? | Last step of V |
| 3 | The sidebar: direction (A, B, C) and its open questions | Workstream N |
| 4 | Home's reasons: keep for every row, show few (AC-HOME-05-1 against HOME-12) | HOME-12 |
| 5 | Profiles that stored the old default Home order: move them? Hidden Gems' 30-day rule: keep? | HOME-12 |
| 6 | A new picture provider (TMDB) for SEARCH-07-8 | SEARCH-07-8 |
| 7 | AC-UX-29-2: 50 or 80 ms | UX-29 |
| 8 | "What's new" twice (NOTIF-07, UPD-10): names | Phases 5, 8 |
| 9 | Pending: D-26, D-27, D-28 to D-31, D-34, D-36, D-37, D-38, D-39, D-41, D-52 | See each map |

## 9. Risks

- `AppState.kt` and `PlaybackSession.kt` are touched by the player, the volume, sounds (settings) and Open with: one holder at a time.
- System master volume changes other applications' sound and outlives Reflux. Never write 0 except by the viewer's action, and never restore on exit.
- The sidebar touches the chrome every page draws, the TV rail's safe area and focus. Pin the current bounds in tests first.
- HOME-12's new order meets stored layouts; a wrong migration reorders a viewer's own choice.
- Write-ahead logging on Android changes the backup and update path (UPD-09, UPD-12).
- Device time: B-203 needs a listener; the tablet needs its PIN; passthrough and HDR need equipment.
