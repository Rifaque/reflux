# Beta 6: scope, state and qualification

**Released on 2027-01-02** for Windows and Linux: [pre-release](https://github.com/Rifaque/reflux/releases/tag/v0.9.0-beta.6), tag `v0.9.0-beta.6` on `0245d4a94`, the [signed candidate](../../verification/VERIFICATION.md#the-signed-candidate-of-beta-6-2027-01-02) promoted unchanged. The closed test on Google Play is in review, and Amazon's is a draft ([where each channel stands](../../release/BETA.md#builds)). Developed since 2026-12-27. It is worked on in the branch `beta-6`, begun from `f5190c628`, the last commit of `beta-5` ([decision](../../decisions/DECISIONS.md#2026-12-27--beta-6-is-opened)). The version in the code is `0.9.0-beta.6` since 2027-01-02, on the developer's order ([VERSIONING.md](../../release/VERSIONING.md)).

This page holds Beta 6's scope, its state and its stability record. Issues are in the [tracker](../../BETA-BUG-TRACKER.md#current-status), features in [FEATURES.md](../../product/FEATURES.md), what was run in [VERIFICATION.md](../../verification/VERIFICATION.md).

## Purpose

- A long development phase after Beta 5: what testers and daily use show, what earlier betas still owe, and the features the developer adds to it.
- Its release day is 2 January 2027 ([the rule](#stability)), step by step on the developer's word.

**Beta 5** (`0.9.0-beta.5`) is closed and with testers. Its [record](BETA-5.md), builds and tag are not changed by this work. **1.0.0** is reached through the release candidates, against [its own criteria](V1.0.md#criteria). Beta 6 may become the final beta, depending on its qualification and the developer's decision. Nothing here says that it is.

## Scope

**Set in part.** The developer gave 49 items on 2026-12-27 and approved Phases 1 and 2, then Phase 3 with further workstreams beside it. The rest are planned in this order of subjects. An issue or an unchecked criterion listed further down is a candidate, not a commitment.

### Phase 1

Download reliability first, then the ways a viewer gets stuck. Each is accepted by itself.

| Item | Issue | State | Platforms | Automated evidence | Still owed |
| --- | --- | --- | --- | --- | --- |
| 34 | [B-310](../../BETA-BUG-TRACKER.md#b-310) | Implemented (`8e260c016`); [closed by the developer's decision](../../BETA-BUG-TRACKER.md#b-310) | Android | Library, interface and notification tests; an emulator and a physical tablet with Android stopping the job; a 10 GB download on the tablet | — |
| 23 | [B-311](../../BETA-BUG-TRACKER.md#b-311) | Implemented (`a63bea88e`) | All | Keyboard, controller and remote, simulated | A look on a physical television |
| 45 | [B-312](../../BETA-BUG-TRACKER.md#b-312) | Implemented (`8117c53b4`) | Desktop, large tablets | Three window sizes, every row; pictures looked at | — |
| 1 | [B-313](../../BETA-BUG-TRACKER.md#b-313) | Implemented (`3cab8d9a3`) | All | The mark's places | — |
| 2 | [B-314](../../BETA-BUG-TRACKER.md#b-314) | Implemented (`3cab8d9a3`) | All | Window and television | — |
| 46 | [B-315](../../BETA-BUG-TRACKER.md#b-315) | Implemented (`8117c53b4`) | All | The arrangement's tests | — |
| 49 | [B-316](../../BETA-BUG-TRACKER.md#b-316) | Implemented (`f3b88c265`) | With a controller | Every kind of controller, simulated; a remote unchanged | A controller in the hand, on a computer and on Android |
| 48 | [B-317](../../BETA-BUG-TRACKER.md#b-317) | Implemented (`f3b88c265`) | Desktop | Ten windows, windowed and fullscreen; pictures looked at | — |

[B-300](../../BETA-BUG-TRACKER.md#b-300) is looked into beside it.

### Phase 2: Downloads

Approved by the developer on 2026-12-27, as local commits. The library's rules for making, stopping and resuming a copy are as they were.

| Item | Issue | State | Platforms | Automated evidence | Still owed |
| --- | --- | --- | --- | --- | --- |
| 35 | [B-320](../../BETA-BUG-TRACKER.md#b-320) | Implemented (`96930254b`, `90a51d7ea`) | All | A changing pace, a stall, too little to go by; the page and a title's page; seen on a physical tablet | A connection that changes much |
| 36 | [B-319](../../BETA-BUG-TRACKER.md#b-319) | Implemented (`9323630c8`) | Desktop, tablets, televisions | Sidebar and rail, full and shrunk, by position; seen on a physical tablet | — |
| 37 | [B-319](../../BETA-BUG-TRACKER.md#b-319) | Implemented (`9323630c8`) | All | Pictures looked at; seen on a physical tablet | — |
| 38 | [B-321](../../BETA-BUG-TRACKER.md#b-321) | Implemented (`90a51d7ea`) | All | Four sizes; pictures looked at | — |
| 39 | [B-321](../../BETA-BUG-TRACKER.md#b-321) | Implemented (`90a51d7ea`) | All | Four sizes; selecting, exporting and removing as before | — |
| 40 | [B-323](../../BETA-BUG-TRACKER.md#b-323), [B-322](../../BETA-BUG-TRACKER.md#b-322) | Implemented (`90a51d7ea`) | All | Every state at six sizes; pictures looked at | — |

Item 39 names a bulk import. Reflux has none: copies can be shared, exported and removed together, and nothing is taken in.

### Phase 3: Sources and Settings

Approved by the developer on 2026-12-27, as local commits. Every setting keeps its stored name and whose it is.

| Item | Issue | State | Automated evidence | Still owed |
| --- | --- | --- | --- | --- |
| 13, 14, 15, 17, 18 | [B-324](../../BETA-BUG-TRACKER.md#b-324) | Implemented (`9377be1a5`) | The card by pointer and remote; six sizes, also at larger text; pictures looked at | A look on a physical television |
| 16 | [B-325](../../BETA-BUG-TRACKER.md#b-325) | Implemented for Jellyfin (`f2e3a7a9d`, `9377be1a5`) | An impostor, a redirect, another account, Quick Connect off; a real Jellyfin 10.10.7 in a container, behind a relay | An address over the internet |
| 19, 20, 21, 22, 24, 27, 28, 29 | [B-327](../../BETA-BUG-TRACKER.md#b-327) | Implemented (`0162645bf`) | Every page at six sizes; pictures looked at; every row by remote | A look on a physical television |
| 26 | [B-328](../../BETA-BUG-TRACKER.md#b-328) | Implemented (`0162645bf`) | Order, limit, pointer and remote | — |
| 30, 31, 32 | [B-329](../../BETA-BUG-TRACKER.md#b-329) | Implemented (`0162645bf`) | Search still finds what moved; the ways there and back | — |
| — | [B-306](../../BETA-BUG-TRACKER.md) | Fixed (`0162645bf`) | Frame by frame: none of the page, then all of it | — |

Found beside it: [B-326](../../BETA-BUG-TRACKER.md#b-326), a sign-in that went along with a redirect to another server.

### The sidebar and What's New

Built on 2026-12-28.

| Item | Issue | State | Automated evidence | Still owed |
| --- | --- | --- | --- | --- |
| 3, 4, 5, 6, 10 | [B-331](../../BETA-BUG-TRACKER.md#b-331) | Implemented | Places and heights measured; pictures looked at | — |
| 41, 42, 43 | [B-332](../../BETA-BUG-TRACKER.md#b-332) | Implemented | Twelve destinations on a television, scrolled and not; a tablet's rail | A look on a physical television and tablet |
| 11, 12 | [B-333](../../BETA-BUG-TRACKER.md#b-333) | Implemented | Desktop, phone and television; a remote there and back; once only | An update on a device |
| — | [B-271](../../BETA-BUG-TRACKER.md) | Fixed | Enter, Tab and an arrow after a click | — |
| — | [B-330](../../BETA-BUG-TRACKER.md#b-330) | Fixed | Every interface size on four layouts | — |

### What is left

Counted on 2026-12-27 before Phase 3: of the 49 items, 14 were built, one was closed by decision (34), one is testing that goes on throughout (44) and one was research (25). That left 32 items to build, and beside them three open issues that belong to none of them (B-300, B-306, B-271).

Phase 3 built 18 items and fixed B-306. The stabilisation of 2026-12-28 built items 3 to 7, 10 to 12, 33, 41 to 43 and 47. By the table above that is 45 of the 49 built; 25 is research, done, and 44 goes on throughout. Item 9 (slow movement on a phone) was measured on 2027-01-02 and is not slow. **Not reproduced:** 8 (blurry text) and B-300. B-200, B-206 and B-221 are part of item 9; what was done for them so far is in their entries.

After that, on the developer's word of the same day: a television's sizes, the Collections page, Settings for each device, pictures in memory, menu sounds and the choices of Library that did nothing ([B-340](../../BETA-BUG-TRACKER.md#b-340) to [B-347](../../BETA-BUG-TRACKER.md#b-347)), and item 25.

### Sizes at a desk and on a television

Changed on 2026-12-28 for a desktop window only, not by one scale for everything:

| What | Before | Beta 6 | Why |
| --- | --- | --- | --- |
| Home's hero | 62 % of the window, at most 720 dp | 54 %, at most 660 dp | At 1080p the first row was cut off at its captions; now it is whole and the next one begins under it |
| The hero's and a work's title | 54 sp | 48 sp | The words beside it are 15 sp |
| Posters | 168 dp | 152 dp | Movies has nine across in 1080p, where it had eight |

Text, buttons, rows and the sidebar keep their sizes: at 2560 × 1440 they are already small beside the window. A phone, a tablet and a television are unchanged. A television's sizes are Interface size's to change; since [B-342](../../BETA-BUG-TRACKER.md#b-342) its 100 % is what 90 % was, by the developer's decision.

Compared in renders (not a screen) of eight pages at 1920 × 1080, 2560 × 1440 at 100 and 125 %, and 2560 × 1600 at 150 and 200 %. `HeroRendersTest.atADeskTheFirstRowIsWholeUnderTheHero` holds it.

### Blurry text (item 8)

Measured on 2026-12-28 in renders at 100, 125, 150 and 200 %. The first suspect was that a button or a card is drawn 1 to 8 % larger under a pointer or focus. It is not the cause: such letters have as many full pixels and as hard an edge as at rest, because they are drawn anew at that size and not stretched. What moves (a page, the hero, the sidebar) comes to rest at whole pixels. Nothing was changed, since nothing was found. Looked at again the same day in screenshots at full size: Home on the Fire TV and Movies on the phone (**physical**), and the first-run page in a window on Windows at 125 % (**physical**). The letters are clean. On the Fire TV the picture behind the hero's words has a fine pattern of its own (cloth, in the one looked at), which can pass for rough letters from a distance; that is a possibility, not a finding. **What would settle it:** the page, the device, its display scale and a screenshot at full size from when it is seen.

### The player's volume: items 48 and 49

Looked into, decided and built on 2026-12-27 (`f3b88c265`).

**What was there.** One player for every platform. A button becomes an action in `InputMapping`, and `PlaybackSession.handle` says what it does. A controller there counts as a remote, so Down opens the options and Up takes an offered skip; Y and Menu already open the options. Over a bare picture a desktop shows a small level, and Android, while a finger moves it, an upright bar at the right. Both are in `VolumeOverlay.kt`.

| Controller, in the player | Before | Beta 6 |
| --- | --- | --- |
| D-pad and left stick, Left and Right | Seek | The same |
| D-pad and left stick, Up and Down | Skip an intro that is offered; options | Volume up and down |
| Y, Menu | Options | The same |
| X | Skip an intro, a recap or credits while that is offered; otherwise nothing | The same |
| Right stick, Left and Right | Scenes | The same |
| Right stick, Up and Down | Nothing | Nothing. Kept for the brightness planned for 1.1 |

- **A remote keeps today's map.** It has no Y, and many have no Menu key. The player tells a controller from a remote by what was pressed last, as the hints do.
- **X, decided by the developer:** it keeps taking a skip while one is offered. Once Up is the volume, no other button does.
- **In an open list** Up and Down move through the list, as today. During the scenes nothing changes.
- **Where a device has no volume of its own** (a stick on HDMI) Up and Down do nothing.
- **Item 48** uses Android's upright bar for the desktop's bare picture, for the wheel, the keys and a controller alike. The level in the controls stays. It keeps clear of the subtitles.
- **Item 23** shares nothing with this but the buttons: it is about focus on a page, this is the player, which has none. Each is accepted by itself.
- **Tests:** the mapping for every kind of controller; Up and Down held, at both ends, muted, with controls shown and hidden, in a list and in the scenes; a remote unchanged; the bar's place, going away and size in three windows. What only a controller in the hand shows is recorded as not checked.

### The backlog

Decided on 2026-12-27: the caption choices are kept; What's New has no permanent shortcut; Home without repeats exempts Continue Watching; brightness is not in Beta 6.

| Item | What | State | Issue |
| --- | --- | --- | --- |
| 1 | A pin that was taken off leaves its highlight behind | Implemented | [B-313](../../BETA-BUG-TRACKER.md#b-313) |
| 2 | Taking off the pin of the open library goes to Home | Implemented | [B-314](../../BETA-BUG-TRACKER.md#b-314) |
| 3 | The Pin button into the row of controls | Implemented | [B-331](../../BETA-BUG-TRACKER.md#b-331) |
| 4 | The notice after a pin is too tall | Implemented | [B-331](../../BETA-BUG-TRACKER.md#b-331) |
| 5 | A square highlight under the pointer | Implemented | [B-331](../../BETA-BUG-TRACKER.md#b-331) |
| 6 | The menu of a pinned library | Implemented | [B-331](../../BETA-BUG-TRACKER.md#b-331) |
| 7 | The collapsed sidebar (low) | Implemented: its icons are drawn a fifth larger once their names are gone | — |
| 8 | Blurry text | Looked into, not reproduced: see [below](#blurry-text-item-8) | — |
| 9 | Slow movement on a phone | Measured, not slow: [8 late frames of 12,106](../../verification/VERIFICATION.md#movement-on-a-phone-physical-2027-01-02) | — |
| 10 | The Browse buttons | Implemented | [B-331](../../BETA-BUG-TRACKER.md#b-331) |
| 11 | What's New as a notice for about 10 s, with its own window and a link to the notes | Implemented | [B-333](../../BETA-BUG-TRACKER.md#b-333) |
| 12 | That notice by controller and remote: it takes focus while it is shown, no permanent shortcut | Implemented | [B-333](../../BETA-BUG-TRACKER.md#b-333) |
| 13 | Sources: the width of the highlight | Implemented | [B-324](../../BETA-BUG-TRACKER.md#b-324) |
| 14 | Sources: one style of button | Implemented | [B-324](../../BETA-BUG-TRACKER.md#b-324) |
| 15 | Sources: Remove asks in a window | Implemented | [B-324](../../BETA-BUG-TRACKER.md#b-324) |
| 16 | Sources: another address without signing in again | Implemented | [B-325](../../BETA-BUG-TRACKER.md#b-325) |
| 17 | Sources: the layout of addresses | Implemented | [B-324](../../BETA-BUG-TRACKER.md#b-324) |
| 18 | Sources: icons | Implemented | [B-324](../../BETA-BUG-TRACKER.md#b-324) |
| 19 | Settings: the subpages | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 20 | Settings: rows that lead somewhere | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 21 | Settings: what applies to a profile and what to the device | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 22 | Settings: appearance | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 23 | Settings: Left and Right on an adjustable control | Implemented | [B-311](../../BETA-BUG-TRACKER.md#b-311) |
| 24 | Library previews. The caption choices stay as they are | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 25 | Playback settings | Implemented: "Play the next episode"; what was left out and why is in [DECISIONS.md](../../decisions/DECISIONS.md#2026-12-28--beta-6-choices-made-while-stabilising) | — |
| 26 | The language page | Implemented | [B-328](../../BETA-BUG-TRACKER.md#b-328) |
| 27 | Sound to a receiver | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 28 | After watching: appearance | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 29 | The wording of storage | Implemented | [B-327](../../BETA-BUG-TRACKER.md#b-327) |
| 30 | The way to Sources | Implemented | [B-329](../../BETA-BUG-TRACKER.md#b-329) |
| 31 | Integrations (Steam) | Implemented | [B-329](../../BETA-BUG-TRACKER.md#b-329) |
| 32 | About | Implemented | [B-329](../../BETA-BUG-TRACKER.md#b-329) |
| 33 | Profiles: polish only; managing them is for about 1.4 | Implemented: adding a profile stands with the list, logging out and the note on deleting with the open profile | — |
| 34 | Downloads stop by themselves | Implemented; closed by the developer's decision | [B-310](../../BETA-BUG-TRACKER.md#b-310) |
| 35 | Downloads: the time left | Implemented | [B-320](../../BETA-BUG-TRACKER.md#b-320) |
| 36 | Downloads: the ring is out of line | Implemented | [B-319](../../BETA-BUG-TRACKER.md#b-319) |
| 37 | Downloads: the icon | Implemented | [B-319](../../BETA-BUG-TRACKER.md#b-319) |
| 38 | Downloads: where Keep is | Implemented | [B-321](../../BETA-BUG-TRACKER.md#b-321) |
| 39 | Downloads: choosing posters | Implemented | [B-321](../../BETA-BUG-TRACKER.md#b-321) |
| 40 | A title's page: the states of a download, and Watch offline | Implemented | [B-323](../../BETA-BUG-TRACKER.md#b-323), [B-322](../../BETA-BUG-TRACKER.md#b-322) |
| 41 | A tablet's sidebar: the open page's mark over long names | Implemented | [B-332](../../BETA-BUG-TRACKER.md#b-332) |
| 42 | Television: the size of text | Implemented | [B-332](../../BETA-BUG-TRACKER.md#b-332) |
| 43 | Television: a logo over other things | Implemented | [B-332](../../BETA-BUG-TRACKER.md#b-332) |
| 44 | Testing on virtual devices | Ongoing | — |
| 45 | Home arrangement: the menu is cut off | Implemented | [B-312](../../BETA-BUG-TRACKER.md#b-312) |
| 46 | Home arrangement: the words for taking a row off | Implemented | [B-315](../../BETA-BUG-TRACKER.md#b-315) |
| 47 | Home without repeats, off by default. Continue Watching is exempt; an earlier row keeps the title | Implemented | [B-338](../../BETA-BUG-TRACKER.md#b-338) |
| 48 | Desktop player: the volume over a bare picture | Implemented | [B-317](../../BETA-BUG-TRACKER.md#b-317) |
| 49 | Player: a controller's directions, Y and Menu | Implemented | [B-316](../../BETA-BUG-TRACKER.md#b-316) |

## Stages

| Stage | What happens | Ends when | State |
| --- | --- | --- | --- |
| 1 Foundation (Phase 0) | The branch, the record of open issues, the safeguards, a check that packages without publishing | The branch is pushed, and CI and the packaging check pass on it | **Complete** 2026-12-27 ([record](#phase-0-the-foundation-complete)) |
| 2 Development | The scope is set, built and tested, item by item | The developer says the scope is complete | **Complete** 2027-01-02: [Phase 1](#phase-1), [Phase 2](#phase-2-downloads), [Phase 3](#phase-3-sources-and-settings), [Phase 4](#phase-4-navigation-homes-own-page-text-and-motion) |
| 3 Qualification | The full checks, the owed ones the developer asks for, an update from Beta 5, on the frozen commit ([the rule](#stability)) | The rule is met and the results are recorded | **Under way**: the devices are done on `62f7e63a5` ([results](../../verification/VERIFICATION.md#the-sound-on-another-output-and-a-long-hold-physical-2027-01-02)) |
| 4 Release decision | The developer approves each step of the release; it is the last beta | Released, or sent back to development | Not started |

## Known issues and checks still owed

None of this is solved by opening Beta 6.

- **Open issues:** the [tracker's current status](../../BETA-BUG-TRACKER.md#current-status). Rated High: B-139 (sound ahead of the picture: fixed for a decoder that is too slow; after a pause on Android [a fix is made](../../engineering/PLAYBACK-SYNC-INVESTIGATION.md#made-2027-01-02) and measured on a phone, a tablet and a Fire TV).
- **[B-300](../../BETA-BUG-TRACKER.md#b-300)**, a crash in Skia on Linux around the moment Reflux is told to quit, is open and rare. The packaging check met it again on 2026-12-27; it passes all the same and keeps the report.
- **What Beta 5 was released without** ([its state](BETA-5.md#state), [its gates](BETA-5.md#gates)): the update through Google Play seen on a device; B-290 on a phone with Android 17; Linux on a physical computer; a 5 GB copy with the screen off; exports looked at by hand; headphones pulled out (done on 2027-01-02, [B-392](../../BETA-BUG-TRACKER.md#b-392)); and the rest of its [list for a phone and a tablet](BETA-5.md#what-a-phone-and-a-tablet-still-have-to-show).
- **Criteria without full evidence:** [CRITERIA.md](../../product/CRITERIA.md), criterion by criterion.
- **Playback by touch:** Beta 5's workstream 9 was not started, because its list was never made.

## Stability

**The rule** ([decided on 2027-01-02](../../decisions/DECISIONS.md#2027-01-02--beta-6-released-on-this-day-what-goes-in-with-it)): 2 January 2027 is the release day, and each step of the release is asked for by itself. Beta 6 is qualified when the full check, CI, Packaging and the device checks pass on the frozen commit and no serious bug is open.

Until then two calendar days in a row of real use without a new bug came first (2026-12-29). They are now an observation of quality and hold nothing up. They were not completed.

- **Serious:** it loses or damages someone's data, shows one profile what is another's, stops Reflux from starting, updating or playing, or crashes in ordinary use. The developer decides in doubt.
- **A change after the freeze** means the checks again on the new commit.
- **No set of platforms is required.** What was used is recorded, so that the result claims no more than it shows.

### Days of use

| Day | Build | Used on | New bugs | Counts |
| --- | --- | --- | --- | --- |
| None recorded | | | | |

### Record

| Frozen commit | Full check | CI | Packaging | Device checks | Serious bugs open | Result |
| --- | --- | --- | --- | --- | --- | --- |
| `c4108d017`, before the version was set | Passed, 3,615 tests, on the same product code | Passed | Passed | [Passed](../../verification/VERIFICATION.md#the-sound-on-another-output-and-a-long-hold-physical-2027-01-02) | None | The version was ordered |
| `0245d4a94`, version `0.9.0-beta.6` | Not repeated: only the version and documents changed | Passed | Passed | [The signed candidate](../../verification/VERIFICATION.md#the-signed-candidate-of-beta-6-2027-01-02), emulators and VMs | None | Released for Windows and Linux on 2027-01-02 |

## Updates, subtitles and the last additions

Ordered by the developer on 2 January 2027, after Phase 8.

| What | Issue | State | Still owed |
| --- | --- | --- | --- |
| Reflux on a computer looks for a newer version and installs it when asked | [B-389](../../BETA-BUG-TRACKER.md#b-389) | Implemented; [each way of installing tried in a VM](../../release/UPDATES.md#what-was-tried) | The signed list of releases; an update from the published Beta 6 |
| Subtitle tracks with the same name | [B-388](../../BETA-BUG-TRACKER.md#b-388) | Fixed; seen in the Ubuntu VM | — |
| The sound after a pause on Android | [B-139](../../BETA-BUG-TRACKER.md#b-139) | Fixed on a phone, a tablet and a Fire TV (**physical**); with it [B-391](../../BETA-BUG-TRACKER.md#b-391), a large film that stood still after a pause | Nothing |
| The sound on another output during a film | [B-392](../../BETA-BUG-TRACKER.md#b-392) | Fixed; verified on a phone (**physical**: loudspeaker, earpiece, Bluetooth earbuds) | — |
| A clear picture while double speed is held | [B-393](../../BETA-BUG-TRACKER.md#b-393) | Implemented; verified on a phone, a tablet and a Fire TV (**physical**), seen in the Ubuntu VM | — |
| The navigation on a low tablet, Tab round a long page, Search's guess at Home's genres | [B-390](../../BETA-BUG-TRACKER.md#b-390), [B-383](../../BETA-BUG-TRACKER.md#b-383), B-229 | Fixed (automated) | — |
| Old sign-ins and the keyring on Linux | [B-382](../../BETA-BUG-TRACKER.md#b-382) | Verified (Linux VM) | — |
| Recently Added, the choices in Settings, Home's large picture | [B-384](../../BETA-BUG-TRACKER.md#b-384) to [B-387](../../BETA-BUG-TRACKER.md#b-387) | Implemented; the swipe measured on a phone | — |

## Working on it

- Try a build with a library of its own, never the everyday one: [A development build beside the everyday Reflux](../../release/RELEASE.md#a-development-build-beside-the-everyday-reflux).
- The Release workflow has been switched off on GitHub since 2026-12-27, but for the candidate and the promotion of 2027-01-02, and is switched on again only on the developer's word. While it is off no channel can be given a build, Beta 5's included.
- A push to `beta-6` starts [packaging.yml](../../../.github/workflows/packaging.yml) beside CI: it builds the Linux, Windows and Android packages, tries them on the runners and publishes nothing. Its result is "Packaging passed". `tools/release/test_packaging_workflow.py` refuses a change that would let it publish.
  - Until the version changes, its update check runs from Beta 4 to the new build. The update from Beta 5 is checked from the first commit that has a Beta 6 version.
  - It says nothing about the upload key, the stores or a physical device.
- What users will notice goes under `Unreleased` in [CHANGELOG.md](../../../CHANGELOG.md) with the change that makes it.

## State

As of 2027-01-02.

**Phase 0 is complete. [Phase 1](#phase-1), [Phase 2](#phase-2-downloads) and [Phase 3](#phase-3-sources-and-settings) are built, and the stabilisation of 2026-12-28, [Phase 4](#phase-4-navigation-homes-own-page-text-and-motion), [Phase 5](#phase-5-a-controllers-sizes-and-focus), [Phase 6](#phase-6-the-sidebars-movement) and [Phase 7](#phase-7-player-downloads-and-home) with them,** on `beta-6`. What only a physical device can show is in the [device checks](../../release/BETA-6-DEVICE-CHECKS.md).

**Next:**

1. The [steps of the release](../../release/BETA-6-RELEASE.md#the-day-in-order) that are left: both stores' tests, the signed list of releases, and the updates the stores deliver.
2. What testers report goes into the tracker.
3. Whether `beta-3` is retired is a separate decision; it has not been taken.

## The plan to the release

The developer's, of 2026-12-28. It approves the plan and its preparation, and nothing that is published. Two days of use without a new bug, asked for on 2026-12-29, no longer come first ([the rule](#stability)).

| When | What |
| --- | --- |
| Until 1 January 2027 | The developer uses the builds in development and reports. Each report gets an entry in the tracker; small, safe faults are put right as they come, the rest wait. Beside it, without publishing: the release checklist, the release notes, the store texts and screenshots, the website's changes, a proposal of which open issues to put right and which to defer, and early word of whatever could stop a release on one day |
| 2 January | The last faults, the freeze, then the full check, CI, Packaging and the device checks on the frozen commit |
| The same day, once those pass | The release on Google Play, Amazon and the desktop, and the website |
| Afterwards | The testers Google Play asks for: the text to find them, the steps to join, a short guide |

The preparation is in [BETA-6-RELEASE.md](../../release/BETA-6-RELEASE.md), with the open issues proposed for a fix or for later, and in [the testers' guide](../../release/BETA-6-TESTER-GUIDE.md). The screenshots are still to be made.

**Asked for on the day, each by itself:** the version, switching on the Release workflow, the tag, the merge to `main`, each store, the website. **If a serious bug is open,** another date is proposed instead.

## Phase 4: navigation, Home's own page, text and motion

Asked for by the developer on 2026-12-28, after Phase 3. Each part has its entry in the tracker, with its cause, what was done and what was seen where.

| Part | What is wrong, and why | What it becomes |
| --- | --- | --- |
| [B-348](../../BETA-BUG-TRACKER.md#b-348) Collections in the navigation | It has no menu, and is always last: only pinned places have a stored order | A place like the others: it stands in the profile's order, which is kept, and has a menu |
| [B-349](../../BETA-BUG-TRACKER.md#b-349) Appearance, Home | A row is moved one place at a time in a menu, and taken off Home in the same menu; four sections and three resets make the page long | One list that is Home. A row is dragged by its grip; its cards and its removal are on it, or in its sheet on a phone. A remote picks a row up, moves it and puts it down |
| [B-350](../../BETA-BUG-TRACKER.md#b-350) Genres | They can be switched, not ordered | Ordered under their own row, with the same grip, in the same stored choices |
| [B-351](../../BETA-BUG-TRACKER.md#b-351) The hero's line | The count needs 72 dp and the pause beside the buttons, and takes a line of its own where a longer word leaves less | One line: the dots become a count, "Details" its icon, the count stands over the pause, and only then the main button closes on its words |
| [B-352](../../BETA-BUG-TRACKER.md#b-352) Jagged text | On Windows the text is hinted, and Windows then smooths small sizes across but not up and down | Drawn without hinting on Windows: smooth both ways at every size |
| [B-353](../../BETA-BUG-TRACKER.md#b-353) Search and transitions | The field unfolds from its icon on every screen but a television; made for a phone, it looks like a page being enlarged at a desk | Unfolds on a phone only, sooner; elsewhere the page arrives whole, by the motion pages have |
| [B-354](../../BETA-BUG-TRACKER.md#b-354) Downloads' head on a phone | The name has a line, its buttons another | Name, "Keep what you're watching" and the settings on one line |
| [B-355](../../BETA-BUG-TRACKER.md#b-355) Settings, Downloads: where copies are kept | Against the edge of its card | The heading and the inset its neighbors have |

**Order of work:** as listed; the arranging list of B-349 serves B-348 and B-350. **Risks:** the stored order must be read by Beta 5 without loss; a drag must not press what is under it; a text setting must not change widths. **Verification:** tests for each part (order kept after a restart, drag, keys, a remote; the hero's line at real labels and widths; the edges of drawn text), renders on each kind of screen, the full check, then the phone, the tablet, the Fire TV stick and the desktop where each is there. What was seen where is in the entries.

## Phase 5: a controller's sizes, and focus

Asked for by the developer on 2026-12-28. Research, a look through the whole application, a plan and the work; hover, focus and size come from a few shared parts, so nearly all of it is changed there.

**What it rests on:** WCAG 2.2's [2.4.13 Focus Appearance](https://www.w3.org/WAI/WCAG22/Understanding/focus-appearance) asks for an area as large as a 2 px outline and a contrast of 3:1 between focused and not; the white ring of 2 dp on a page of nearly black is above both without any fill. Android's [guide to focus on televisions](https://developer.android.com/design/ui/tv/guides/styles/focus-system) names an outline, growth and a glow as separate means and does not ask for all of them; growth and glow are its means for cards.

| Found | Severity | Family | What was done |
| --- | --- | --- | --- |
| Focus has hover's fill, a ring and a glow | High | All | [B-356](../../BETA-BUG-TRACKER.md#b-356): the ring |
| The ring is not parallel to its control at the corners | Medium | All but round ones | B-356: the control's own outline, moved |
| 56 dp for everything with a controller | High | Sidebar, buttons, icons, rows, menus, sheets | [B-357](../../BETA-BUG-TRACKER.md#b-357): 44 dp |
| The way back leaves the window | High | Heads of pages | [B-358](../../BETA-BUG-TRACKER.md#b-358) |
| The player's lists show their place by a fill alone | Medium | Player | B-356: the ring, inside the line |
| A chosen picture has a white outline, as focus has | Medium | Settings, Appearance | B-356: a quiet edge; the tick stays |
| Fills of 6, 7, 10, 12 and 14 % for the same state | Low | Rows, Search, menus | Gone for focus. For a pointer they stay: that look is the measure |
| A tab and a filter are 36 dp beside buttons of 44 | Low | Library's bar, player | Left: with a pointer they are 36 beside 40 as well |
| Posters are 15 % wider with a controller | — | Library | Left: a picture is chosen from further away, and fewer mean fewer steps |
| Keys of the Reflux keyboard are filled white, without a ring | — | Keyboard | Left: a grid without gaps has no room for a ring, and the fill is plain |
| The timeline and the volume grow instead of having a ring | — | Player | Left: what moves is their thumb |

**Risks:** a ring alone could be lost where its surroundings are bright (the sliver of page round it, and the light behind pictures, are for that); sizes that follow the input move the page (they still wait for a press to end, B-297). **Fire TV:** fewer kept pictures of light have to be drawn; its sizes are unchanged.

## Phase 6: the sidebar's movement

Asked for by the developer on 2026-12-28: the page, the grids, the hero and a controller's hints are to move with the sidebar as one. Looked into first, then planned, built and tested.

**What was found.** One number was animated already, the sidebar's width. Everything else had its last layout on the first frame, in the same pass, and was then carried along by drawing it to one side. No component measured late, and no two animations competed; the layouts were simply not those of the moment.

| What is seen | Why | Entry |
| --- | --- | --- |
| A black strip on Home while the sidebar opens; content past the window while it closes | The page has its last width, 140 dp less or more than there is room | [B-360](../../BETA-BUG-TRACKER.md#b-360) |
| The hero is cut anew, then moves; its dots leave the window | Its picture is cut to that width; the dots stand at its right end | B-360 |
| With a mouse, a poster lands in another row | The number of columns follows the last width at once, and nothing moves a card between its two places | [B-361](../../BETA-BUG-TRACKER.md#b-361) |
| With a controller, posters change their size first and the page follows | Fewer, wider posters keep their number; their size is that of the last width | B-361 |
| The hints jump and slide back | They stand at the right end of a bar that is moved with the sidebar | [B-362](../../BETA-BUG-TRACKER.md#b-362) |

**What was built.** The same number now sets where the page begins, read while measuring. Page rules stay with the pages: a row on Home shows less or more of itself, a grid's posters grow and shrink, the hero is cut to its room. Only a grid whose columns change needs more, and that is drawing alone, by the same number. The curve and the 220 ms are unchanged: with one movement there is nothing left to wait for, and a longer one would only be slower.

**Not chosen:** drawing the old page and fading to the new (two pages at once, and focus on neither); a toolkit animation for each card, which would run after a page that is itself moving, and end later; keeping the number of columns, which looks wrong at the end.

**Where it does not apply.** A television's column opens over the page, which does not move; a phone and a tablet's column of icons do not open. They have nothing of this to measure or draw. **Risk:** a page is laid out at each frame of those 220 ms. Two costs were taken out for it, and it is measured in VERIFICATION.md.

## Phase 7: player, Downloads and Home

Asked for by the developer on 2026-12-28. The player's state, its gestures, its engines and its surface were read first; the findings and what was chosen for each:

| Observed | Cause | Chosen | Entry |
| --- | --- | --- | --- |
| The head of Downloads is crowded | One row for the name, three equal actions and figures | Two lines, the same at every width | [B-367](../../BETA-BUG-TRACKER.md#b-367) |
| Posters tremble as the sidebar moves | A new layout, in whole pixels, in each frame | One layout, and the way there drawn | [B-368](../../BETA-BUG-TRACKER.md#b-368) |
| The number on new episodes | A bright disc with a bare number over the artwork | Words under the title | [B-369](../../BETA-BUG-TRACKER.md#b-369) |
| Subtitles disappear in one film | The film's file, as the developer concluded; no loss in any test | A test for it and a line in the device's log | [B-363](../../BETA-BUG-TRACKER.md#b-363) |
| Controls go while it waits for data | A wait was a state that replaced them | A sign beside them | [B-364](../../BETA-BUG-TRACKER.md#b-364) |
| Double speed is late and in the way | The system's long press, then the sound already in the buffer | A shorter hold, the device's own speed change, the timeline alone | [B-365](../../BETA-BUG-TRACKER.md#b-365), [B-366](../../BETA-BUG-TRACKER.md#b-366) |
| The mini-player's movement stalls or is missing | It began again with each layout of the dock; Windows cannot resize a video window evenly | One movement; on Windows a still of the picture | [B-370](../../BETA-BUG-TRACKER.md#b-370) |

**A controller and a remote** were followed through every action of the player, while playing and while waiting: play and pause, seek, volume, every list, speed, fullscreen, the mini-player and back. All were reachable; `PlayerMenusTest.aControllerAloneDoesEverythingThePlayerDoes` keeps it so. Holding for double speed was added for every input afterwards ([B-375](../../BETA-BUG-TRACKER.md#b-375)).

**How the player is built** did not need changing at large. One session holds the state, one pure function says what is drawn, and the shells place the picture. Two things were in the wrong place and are not any more: a wait for data was a mode of the controls, and the picture's movement hung on the dock's layout. Speed, pause and their return belong to the session (`startBoost`, `endBoost`), so every way out of a hold is one call, and several holds are one.

**Not chosen:** choosing the subtitle track again every so often, which would hide the fault; a fade between the full player and the mini-player, which would hide the jump; resizing the Windows video window in each frame, measured in 2026-11 as uneven.

## Phase 8: the player's interface and the last playback faults

Asked for by the developer on 2026-12-28. The causes, what was chosen and why are in each entry, and together in [the plan of that day](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/roadmap/releases/BETA-6-PLAYER.md), the results in [VERIFICATION.md](../../verification/VERIFICATION.md).

| Asked for | Outcome | Entry |
| --- | --- | --- |
| A smaller, lower bar with less space around it | New sizes by window; the bar at the foot | [B-377](../../BETA-BUG-TRACKER.md#b-377) |
| The shade to the edges of a phone's screen | Shade and gestures cover it, controls keep to the safe area | [B-378](../../BETA-BUG-TRACKER.md#b-378) |
| Lists that stay in their panel | Cut at its edges, smaller tabs, all speeds at once | [B-379](../../BETA-BUG-TRACKER.md#b-379) |
| The subtitle line after a jump | Read a little earlier, for the lines alone | [B-371](../../BETA-BUG-TRACKER.md#b-371) |
| The menu in the corner | The button is remembered until the panel can be there | [B-359](../../BETA-BUG-TRACKER.md#b-359) |
| Two unreliable tests | One was the test's fault, one led to a fault in Reflux | [B-372](../../BETA-BUG-TRACKER.md#b-372), [B-376](../../BETA-BUG-TRACKER.md#b-376) |
| The way to and from the mini-player | Measured again: even on Android and Windows, and not changed. On Windows it sets out 0.1 to 0.3 s after the press | [B-370](../../BETA-BUG-TRACKER.md#b-370) |

## Phase 0: the foundation, complete

Completed on 2026-12-27. Every check and its result is in [VERIFICATION.md](../../verification/VERIFICATION.md#beta-6-phase-0-the-foundation-2026-12-27).

**What it was:** what Beta 6 needs before anything is built in it. No bug, feature, release, version or store was part of it.

| Part | Outcome |
| --- | --- |
| Branch | `beta-6`, from `f5190c628`, on GitHub since 2026-12-27. `main`, `beta-5`, `beta-4`, `beta-3`, every tag and every release are as they were |
| Issues | The tracker says again what is known: B-300 open, and seen a second time by the packaging check; B-027 and B-038 built in Beta 4; B-040 built, evidence incomplete; one place for the next free ID |
| Documents | One status, one roadmap. The feature number given twice is resolved (DOWN-13), HOME-01 and HOME-05 say what the register shows, the tables are counted from their rows, and the guides, the inventory of environments and the criteria of 1.0 name kinds of test device, not the devices |
| Releases | The Release workflow is switched off on GitHub. It would accept betas from `beta-6`, no longer anything from `beta-3`, and a further Android package only from the beta's own branch |
| Packaging | A check of its own on every push to `beta-6`, which can read the repository and publish nothing |
| GitHub | The ruleset "Keep main and the beta branches" (30617079) refuses to delete or force-push `main` and every `beta-*` branch, with no exception for anyone. No pull request or status check is required. Dependabot alerts are on, its automatic updates off. Secret scanning and push protection were on already |
| Website | A push to `beta-6` makes a preview for the team; the public site stays on `main` |

**Commits,** up to the one that was checked, `4488feb67`: `5bb6249c5` (packaging check), `77157b764` (a development build beside Reflux), `93a5bcaa2` (Beta 6 opened), `872f6877c` (tracker), `073872eab` (the cache key test on Windows), `2b6171cc2` (candidates from `beta-6`), `7ca4ca727` (DOWN-13 and the counts), `4488feb67` (test devices). The commit that adds this record changes documents only.

**Known limits:**

- A green packaging check does not say that no crash happened: look for `linux-crash-reports` or `windows-crash-reports` among its artifacts.
- The Release workflow's changed rules are shown by their tests; the workflow itself was not run, on purpose.
- Until the version changes, the packaging check updates from Beta 4, not from Beta 5, and its files carry Beta 5's version. They are not Beta 5, and none is kept.
- Vercel's setting for the production branch cannot be read through its API. That it is `main` follows from what it did with a push to each branch.
- Dated records, the captures' records, and documents that report measurements on a device still name devices. Earlier versions of the documents remain in Git's history, which is not rewritten.
- No device, emulator or VM was used.

**Left for later:** setting the scope; every open issue; the checks owed since Beta 5; retiring `beta-3`; the version, `versionCode` 90039 and any build.
