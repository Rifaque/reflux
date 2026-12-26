# The RC 1 rehearsal (2026-12-02 to 2026-12-12)

> **This was a rehearsal. It published nothing.** No `v1.0.0-rc.1` tag, GitHub release, store upload, store submission, website deployment or merge to `main` was ever made under it, and nothing named RC 1 reached a user. It is **not** the future real `1.0.0-rc.1`: that is a later, separate programme, planned after Beta 4 ([After Beta 4](#after-beta-4)). Its go/no-go, its candidate and its runbooks are not approval or instructions for anything.

One record of the whole programme: Parts 1 to 8.10, and the outline of Part 9, which was never started. Its work is Beta 4's baseline ([what Beta 4 inherits](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/RC1-BASELINE.md)). The original documents are in Git at commit `37ce4450`, under `docs/roadmap/releases/`. Issue detail is in the [tracker](../BETA-BUG-TRACKER.md), decisions in [DECISIONS.md](../decisions/DECISIONS.md), runs in [VERIFICATION.md](../verification/VERIFICATION.md).

Documents from the programme that are still used were moved out of it: [LINUX-PACKAGES.md](../release/LINUX-PACKAGES.md), [LINUX-PACKAGE-ARCHITECTURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/release/LINUX-PACKAGE-ARCHITECTURE.md), [RELEASE-TRIGGER-MAP.md](../release/RELEASE-TRIGGER-MAP.md), [PERFORMANCE-AUDIT.md](../engineering/PERFORMANCE-AUDIT.md), [UI-COVERAGE-MAP.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/engineering/UI-COVERAGE-MAP.md), [PLAYBACK-SYNC-INVESTIGATION.md](../engineering/PLAYBACK-SYNC-INVESTIGATION.md) and the unfiled [B-061 upstream report](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/engineering/B-061-UPSTREAM-REPORT-DRAFT.md).

## Programme and parts

RC 1 was first written on 2026-12-02 as a single proposal, restructured on 2026-12-04 into two parts, and grown part by part by the developer's decisions to nine. All work was on the branch `rc-1`, which is kept as history and not changed.

Its purpose: turn Beta 3 into a candidate for [V1.0](../roadmap/releases/V1.0.md): establish what blocks 1.0, refine the existing experience on every form factor, give Ubuntu an installer, and prove the result through the existing release chain, adding no capability planned for 1.1 or later.

| Part | What | Outcome |
| --- | --- | --- |
| [1](#part-1-bug-and-finding-consolidation) | Bug and finding consolidation | Done 2026-12-04 |
| [2](#part-2-ux-linux-installer-and-quality-of-life) | UX, Windows and Linux installers, quality of life, UI coverage | Complete 2026-12-07 on `3c4a875` |
| [3](#part-3-physical-linux-qualification) | Physical Linux qualification | Closed administratively 2026-12-08 on `a0ff9a5`, risks carried |
| [4](#part-4-windows-qualification) | Back to Windows | Closed 2026-12-09 |
| [5](#part-5-linux-risks-website-release-readiness) | Linux risks, website, release readiness, review | Complete 2026-12-10; release execution moved out |
| [6](#part-6-linux-qualification-and-stabilisation) | Linux qualification and stabilisation | 2026-12-10, PASS WITH DOCUMENTED LIMITATIONS |
| [7](#part-7-qualification-and-release-preparation-baseline) | Qualification and release preparation | Closed 2026-12-11; release postponed |
| [8](#part-8-linux-distributions-and-installers) | Linux distributions and installers (8.0 to 8.10) | Complete 2026-12-11 and 12, PASS WITH DOCUMENTED LIMITATIONS |
| [9](#part-9-never-started) | Final readiness and publication | Planned, never started |

The version: `reflux.version` was set to `1.0.0-rc.1` in Part 7 (promotion commit `1b7d871`); the published build stayed `0.9.0-beta.3`. On 2026-12-13 Beta 4 became the next release.

## Scope lifecycle and the fix-only freeze

Decided 2026-12-04: Part 1 allowed consolidation and approved blocker fixes; Part 2 its own sections A to G and nothing beyond; from Part 2's completion until a candidate was cut, a **fix-only freeze** (no features, redesigns or scope expansion; only fixes, stability and release-blocking corrections, each with its tracker entry and tests; exceptions by the developer in DECISIONS.md). The freeze governed `rc-1`; it does not govern `beta-4`. Capabilities planned for 1.1 and later stayed out throughout.

## Release-gate decisions

Decided by the developer on 2026-12-04 ([DECISIONS.md](../decisions/DECISIONS.md#2026-12-04--rc-1-release-gate-decisions-b-061-ubuntu-rpm-g-win-and-physical-hardware)). These remain decisions about 1.0 unless a later one replaces them.

### B-061

**Option A:** a known issue, not a V1.0 blocker, worded cautiously (a rare crash of the Windows app seen once, cause not confirmed). Deferred: diagnostics in the support report, and filing the [upstream report](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/engineering/B-061-UPSTREAM-REPORT-DRAFT.md). Not authorised: option D. Reconsidered only if it recurs. The evidence: one crash found on 2026-11-20 after 11 h 43 min of running, on the AWT thread during a resize, never reproduced; the suspected cause (a removed Direct3D device whose Skia context is closed, not abandoned) is a hypothesis; no further crash found to 2026-12-02 ([tracker](../BETA-BUG-TRACKER.md#b-061)).

### Supported Ubuntu versions

26.04 LTS is the `.deb` target. 24.04 LTS is added only after a desktop session there plays through the current renderer on its libmpv 0.37 and a decision says so. 22.04 LTS gets no `.deb` (it has `libmpv1`, not `libmpv2`). Part 8 later widened the packaging; the current levels are in [LINUX-PACKAGES.md](../release/LINUX-PACKAGES.md#distribution-support-levels).

### RPM

2026-12-04: no `.rpm` in RC 1. Superseded on 2026-12-11 by Part 8, which built one.

### G-WIN

Before broad 1.0 distribution the developer chooses (a) trusted direct signing, (b) Microsoft Store distribution, or (c) knowingly unsigned, with the reason recorded (DECISIONS.md, 2026-11-13; [BETA-1.md](BETA-1.md#release)). It gates V1.0 criterion 17. An eligibility check with recorded evidence was required in RC 1 before the route is chosen. The installer half was provisionally met (the Inno Setup installer shipped in Beta 3); the signing half was not. **G-WIN is still open.**

### Physical-hardware qualification

V1.0 criteria 7 and 12 stay as written: no missing physical qualification is waived or recorded as an accepted gap ([V1.0.md](../roadmap/releases/V1.0.md#physical-hardware-evidence-at-the-gate)). Automated, emulator, VM, physical and release acceptance are recorded separately. The 15 to 20 beta testers of BETA.md are a target, not a V1.0 gate.

## Cross-platform acceptance

What was mandatory for RC 1's promotion; none of it was run on a promoted candidate.

| Platform | Mandatory | Optional |
| --- | --- | --- |
| Windows 11 | Install the RC installer over Beta 3 (data kept), uninstall; CI | Windows 10; 150 to 200 % scaling |
| Linux | The `.deb` on Ubuntu 26.04: containers, the VM and the developer's Ubuntu laptop | A 24.04 desktop check; other distributions; the tarball on the laptop |
| Android phone or tablet | The RC from Play over Beta 3 | Both devices |
| Fire TV | Install from Amazon's Live App Test on the developer's stick | Outside testers |
| Google TV | Emulator (no device exists; a recorded gap) | A device |
| Controller | The developer's controller on Windows or Fire TV (B2-009's checklist) | |

## Exit criteria

RC 1's own, none of which closed as a release: (1) candidate identity, checksums, attestations and signing verified; (2) CI and the rehearsal green on it; (3) Part 1 complete with no open blocker or critical defect; (4) Part 2 complete; (5) the `.deb` installs, appears in the menu and dock with Reflux's name and icon, launches, upgrades and uninstalls cleanly, in containers, the VM and on the Ubuntu laptop; (6) the upgrade from Beta 3 keeps data on Windows and Android (physical on at least one device each) and on the Android TV emulator; (7) the mandatory physical checks recorded; (8) release notes, known issues and website updated; (9) no unapproved change, G-WIN's check recorded.

## Open decisions

Left open when the programme stopped. None is current until the real release-candidate programme takes it up: G-WIN's route; adding Ubuntu 24.04; the candidate's version; the build route and candidate branch; the Play track and the Amazon route; the website's direction; the DualSense gap; which Linux distributions a release promises; B-174's priority; Path A (promote) or B (another candidate) after a release candidate.

## Part 1: bug and finding consolidation

**Done on `rc-1`, 2026-12-04**, from `ee955c1`, under its own acceptance rules (DECISIONS.md, 2026-12-04: Linux accepted in the Ubuntu QA VM, no manual testing). The ledger is the tracker ([reconciliation](../BETA-BUG-TRACKER.md#rc-1-part-1-reconciliation-2026-12-04)).

- Reconciled: B-001 to B-124, F-001 to F-006, F-P1 to F-P4, B2-001 to B2-019, OD-4 to OD-19, the Beta 3 reviews, audit and observation register, and the final audit's A-01 to A-12.
- The developer's findings entered as B-125 to B-130: B-125, B-126, B-128, B-129 fixed (automated, measured); B-127 fixed (automated, simulated; physical 8BitDo outstanding); B-130 Not Reproduced.
- Found: B-131 (a start without a sound server), fixed with B-108, Verified (Linux VM).
- A-09 (security): Linux sign-ins without a reachable keyring are kept for the session only, never written unsealed.
- A-10: detekt, an OSV dependency audit in CI (it found Guava's GHSA-xxph-c9ww-hj94 in the Android release, fixed by a constraint), Kover on request, CLI tests ([QUALITY-TOOLS.md](../engineering/QUALITY-TOOLS.md)).
- **No fix blocked V1.0.** Remaining: physical evidence for criteria 7 and 12, and B-061.

### The bug audit

On 2026-12-05 every recorded issue was read against the tracker, code and tests (B-146 to B-148 added 2026-12-06): of 179 B-, F- and B2- IDs, 123 fixed and verified, 27 fixed but insufficiently verified, 6 open, 9 not reproducible, 13 accepted or deferred, 1 duplicate. Part 4 then moved B-026 to verified. The tracker, not this count, is current.

## Part 2: UX, Linux installer and quality of life

Sections: A settings and profiles; B player UX; C the Search keyboard and PIN pad; D the Windows installer; E the Ubuntu `.deb`; F UI qualification; G automated UI testing; H to R added by the Phase Two mandate. **Complete on 2026-12-07** on `3c4a875`.

**Phase One (A, B, C, and G's coverage map), 2026-12-04**, `rc-1` `11a182a` to `5506d14` (`39a0835`, `e727140`, `9c20b15`, `1a328ff`, `2a0f0c9`). Evidence: the Compose harness on the physical Windows 11 machine, simulated input.

- A: one home for each setting (device settings in Settings, the profile's own on its Profile page); Downloads, Sources and Settings opened from a phone's Profile page unwind back to it.
- B: lists for Episodes, Chapters, Audio, Subtitles, Speed and Advanced; playback details behind Advanced; a season episode browser; the phone bar is Next episode, Episodes, Subtitles, More, Fullscreen ([PLAYBACK.md](../product/PLAYBACK.md), sections 9 and 19). Fixed B-132, B-133.
- C1: a keyboard placed under its field was measured against the docked one in 16 cases (`KeyboardPlacementTest`). **The docked keyboard is kept**: under the field it hides Search's filters on every layout and the first result on most, and gains nothing on a television, a sideways phone or the PIN gate. Decided 2026-12-07.
- C2: B2-013 and B2-014 re-measured; B-134 fixed. Both accepted as implemented and checked by hand on 2026-12-07 (OD-4).

**Phase Two (D to R), 2026-12-05 to 07** (`cd43b31` to `3c4a875`):

- E: the Ubuntu `.deb` (package, scripts, no per-user entry when packaged, workflow, `release.py`, download page); containers pass on 26.04 and 24.04, Debian 12 refuses it as expected; the Ubuntu QA VM.
- D: the installer qualified in the clean Windows 11 VM; B-154 fixed and verified there.
- Features: subtitle appearance per profile (mpv and Media3); a controller's X takes the skip on offer; Home's suggestions hero (up to ten, turning every 8 s, never under reduced motion, a screen reader or focus); Home rows hidden and reordered per profile; interface size 90 to 150 %; a heart on posters under a pointer; Downloads loading and error states; a show's downloads under the show; "Add Reflux to Steam"; the player's timeline on its own row when crowded.
- Fixed: B-135 to B-147 as the tracker records; the performance audit found and fixed B-141 and B-143.
- F: the walkthrough passed on every row on the physical Pad 7, Phone (2a) and Fire TV, and on emulators.
- B-139 (playback slowing, sound ahead): investigated, not reproduced ([record](../engineering/PLAYBACK-SYNC-INVESTIGATION.md)).
- R: IntroSkipper has no roadmap item; skips stay chapter-based.
- Hosted CI 47810455042 and Release 47810455055 green on `3c4a875`.

Limitations recorded: Android subtitle appearance compiled but not seen on a device at Phase Two's report; the hero and Home rows checked on a desktop layout; in the VM playback follows the emulated audio clock.

## Part 3: physical Linux qualification

**Closed administratively 2026-12-08** on `a0ff9a5`, risks carried forward; not a pass of every check. Physical: the developer's laptop, Ubuntu 26.04.1, kernel 7.0.0-44, GNOME 50.1 on Wayland (Reflux through XWayland, scale 2), Intel Core Ultra 7 255HX (Arrow Lake graphics, Mesa 26.0.8, iHD 26.1.2) and NVIDIA RTX 5060 Laptop, panel 3840 × 2400 at 165 Hz on Intel, HDMI 4096 × 2304 at 143.85 Hz on NVIDIA, PipeWire, libmpv2 0.41. Commits `bdc6c4c`, `5e2b2a2`, `abf0b33`, `641935e`, `94b14f4`, `d082de2`, `c3756a9`. Evidence: [rc-1-part-3-linux](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux).

- **Passed:** the package checks (`.deb` from `94b14f4`, SHA-256 `bf7947a9…`; tarball `3fd139d4…`), the B-139 run (not reproduced), a 30-minute sustained run, hardware decoding per codec, the hybrid GPU (B-104), a GameSir walk, audio device switching and a PipeWire restart, keyboard, mouse and subtitles by the developer; the full `check` (1,939 tests, 0 failed).
- **Found:** B-158 (screen locking during a film), fixed and verified on the laptop; B-157 (package lint), resolved by documentation.
- **B-159** (dots and dashes in 10-bit HEVC on Intel hardware decoding): located in libmpv's per-playback picture texture and mitigated with `opengl-pbo=yes` (about 13 in 44 plays to 1 in 41 to 46), not fixed; fixed in Part 6.
- **B-161** (dropped frames full screen on the HDMI screen): 60 drops in 4 minutes with the buffer on, 89 with it off, 0 on the Intel panel; display-specific, cause not established.
- **B-160** (window tests on GNOME, Low) left open.
- Deferred or blocked: an X11 session (Ubuntu 26.04 offers none), suspend, refresh-rate changes, a 10-minute streamed run, full-length codec runs, a start without a sound server (blocked: PipeWire restarts on demand), the 8BitDo (no pad).

## Part 4: Windows qualification

**Closed 2026-12-09.** Under test `b185284`, version `0.9.0-beta.3`. Environments: physical Windows 11 (26300, Core Ultra 7 255HX, RTX 5060 Laptop and Intel graphics), the VM `Reflux-QA-Windows-11`, hosted CI. Evidence: [rc-1-part-4-windows](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-4-windows). Builds (never published): `cur-setup.exe` SHA-256 `1691993B13403F49…`, `cur.zip` `5CE24E1500FBB05C…`, a qualification-only `1.0.0-rc.1` installer `4A2ACA8333E8AC80…`, Beta 3's published setup `579F6ABF9D5A0949…`.

- Automated: `check`, `:ui:jvmTest` and the CLI, 1,939 tests with 1 failure (a build-identity test on the uncommitted tree); window tests 168 with only B-121 failing (this PC's displays); CI 48156441614 green but B-163's one test; rehearsal 48156441694 green.
- Playback on the NVIDIA GPU (`d3d11va`, `gpu-next`): 30 minutes H.264 with 0 drops; 1080p60 dropped 48 frames at 59.951 Hz and 0 at 143.9 Hz (B-164: the refresh rate's arithmetic, Not Reproduced as a defect); 4K HEVC 10-bit and AV1 0 drops.
- The installer lifecycle in the VM; Steam; the developer's mouse, Xbox controller and Start-menu checks.
- **Blocked:** DualSense checks (no device). **Incomplete:** a profile PIN with a download in the VM.
- B-026 verified on physical Windows; B-162 (CI caches and shards) and B-163 (a test) fixed.

### B-026 on the physical machine

The launcher check that had been outstanding since Beta 3 passed on the physical Windows 11 machine, in the VM and in hosted Release runs ([tracker](../BETA-BUG-TRACKER.md#b-026)).

## Part 5: Linux risks, website, release readiness

Added 2026-12-09, complete 2026-12-10 **as preparation and review, not platform qualification**. Phases: 0 documentation; 1 Linux risks and regression in the Ubuntu 26.04 and CachyOS VMs; 2 website redesign, store and website images, a product video, channels, release notes, version audit, rehearsal; 3 freeze, candidate, tag, pre-release, stores, website (prepared and rehearsed only); a final readiness review.

- Phase 1 (VM): B-160 (keys lost after a second launch on GNOME), B-166 (black picture after a seek while paused: `LinuxGlVideo` now draws whenever libmpv has called back) and B-167 (KDE full screen kept the windowed size) fixed, Verified (Linux VM), commit `d50e892`. B-159 and B-161 not testable in a VM. B-165 (sound dropouts in the CachyOS VM: 118 device errors in the first play against 0 to 1 for a tone and `mpv`) and B-168 (KDE maximise or keyboard resize never reaching the content, also in Beta 3) found. The `.deb` installed, upgraded from the Beta 3 tarball and an older `.deb`, removed, purged and reinstalled with user data untouched. Evidence: [rc-1-part-5-linux](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux).
- Phase 2: the website redesign built and checked, not deployed ([rc-1-part-5-website](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-website)); store assets under `store-assets/release-1.0.0-rc.1/`; Fire TV images still Beta 3's; B-169 found (phone Search with the mini-player open, emulator only). Mobile LCP stayed above 2.5 s (one 497 KB script, 146 KB compressed).
- Phase 3: rehearsed with a throwaway key; nothing built with the upload key, tagged or published ([rc-1-part-5-release](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-release), with the store and signing research).
- CI and rehearsal runs, all green: 48484406959 and 48484406999 (`9b89dad`), 48486998192 and 48486998240 (`545f0b9`, `dd2a4ae`), 48490924559 and 48490924493 (`1f5b77f`, `6ce23c5`), 48500504706 and 48500504701 (`f90018e`, `5a45703`).

### Channel states on 2026-12-10

GitHub: no RC tag or release. Google Play: closed testing on `0.9.0-beta.3`; **production access applied for by the developer on 2026-12-10, under Google's review**, open testing unavailable until approved. Amazon: Live App Test 1 on `0.9.0-beta.3`; an upcoming version would be RC 1's route. Website: production still Beta 3. These are states of that date; [release/google-play.md](../../release/google-play.md) and [release/amazon-appstore.md](../../release/amazon-appstore.md) carry the console procedures.

### Linux handed to Part 6

B-159 (High), B-161 (Medium), B-165, B-168, and the limitations of the window tests and the native-window fallback.

## Part 6: Linux qualification and stabilisation

**2026-12-10: PASS WITH DOCUMENTED LIMITATIONS** (a first verdict of FAIL, the same day, was superseded when B-159 was fixed). Evidence: [rc-1-part-6-linux](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux). No VM could run (they are on the laptop's Windows installation), so **no Part 6 result is a VM result**. Most runs were physical but **off-screen** (nested GNOME and KWin on the Intel GPU, a private PipeWire graph with a null sink; not display-path or sound-card results); from the B-159 incident on, Reflux ran on the real session on the HDMI screen. CI 48609387653 (19 jobs) and rehearsal 48609387870 passed on `a604cb2`.

| Issue | Disposition |
| --- | --- |
| B-159 | **Verified fixed** (physical, on screen, Arrow Lake): two-plane frames drawn by Intel's OpenGL were the faulty step; the decoder, copy-back, pixel buffer and Mesa's compression were exonerated. 10 corrupted plays in 10 without the fix, 0 in 10 with it, 0 in 70 on-screen plays. It costs about a third of a core at 2160p |
| B-161 | Not reproduced in its exact condition (0, 4, 0, 0 drops in four 5-minute runs, against 60 and 89); not fixed; NVIDIA's libraries differed from Part 3's |
| B-165 | Not reproduced on physical Ubuntu (33 plays, one 21.3 ms gap); the VM condition not re-run |
| B-168 | **Verified fixed** (KWin 6.6.7 nested; not physical KDE): Java's X11 toolkit was told KWin on Wayland does not reparent; `LinuxWindowManager.kt`; `REFLUX_KWIN_RESIZES=0` turns it off |

Not qualified: NVIDIA rendering, other Intel generations, AMD, physical KDE, CachyOS, other distributions, sound-card timing, VM suspend, Plex (no account, and a local server could not be confined to loopback), and the `.deb`'s `dpkg` steps (Part 5's VM run stands). Passed: a throwaway loopback Jellyfin 12.4 for the engine's live tests, scaling at 100 to 200 %. No new issue.

**Why B-165's VM condition needs a person:** audible behaviour was the acceptance, and the QA VMs' sound output is kept off (it once played on the development machine's speakers). The settling check: in `Reflux-QA-CachyOS` with output on, alone on the host, play a 1080p HEVC Main 10 or H.264 film with AC-3 5.1 through Reflux twice from a fresh login, and listen.

## Part 7: qualification and release-preparation baseline

Added 2026-12-10 to release RC 1; **closed 2026-12-11 with limitations, release publication postponed** until after Parts 8 and 9 ([decision](../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)). No release action was executed. Phases: 7.0 baseline; 7.1 qualification; 7.2 candidate build and verification; 7.3 distribution readiness; 7.4 **CONDITIONAL GO** (historical, not approval); 7.5 execution handoff (prepared, never executed, superseded).

| Candidate (historical) | |
| --- | --- |
| Version | `1.0.0-rc.1` (versionCode 1000061; Windows 1.0.61; Debian `1.0.0~rc.1`) |
| Source commit | `77f4aac703545b5b2e00701416171838bb01cabb` on `rc-1` |
| Candidate run | 48641121371 (`candidate: true`, passed on its second attempt after a Maven Central HTTP 429) |
| CI and rehearsal | 48630191839 (19 of 19 jobs) and 48630192178 |
| Verification | Checksums recomputed, `release.py verify`, `gh attestation verify` on all seven package files, APK and AAB signed with Beta 3's upload key: [evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-7-release/README.md) |
| Smoke tests | Windows zip (physical, scratch profile) and Linux archive (Ubuntu QA VM): pass |
| Files | Kept until 2026-12-24T20:47:54Z, then gone. Never to be promoted or reused: it predates the B-171 fix |

Conditions never met: the `.deb` lifecycle on the candidate (no `sudo` in the VM), physical upgrades from Beta 3 on Windows and Android, Fire TV acceptance and captures, B-169 on a physical phone, and the developer's acceptance of B-159, B-161 and B-165 as known issues. The lifecycle script for a person with `sudo` is `tools/qa/deb-lifecycle.sh`. Production release on Play was never the intended route; Open testing was.

## Part 8: Linux distributions and installers

Added 2026-12-11. **Complete, PASS WITH DOCUMENTED LIMITATIONS**; approves no release. Evidence: [rc-1-part-8-linux](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-linux). Phases: 8.0 baseline and support matrix (research); 8.1 packaging architecture and 19 decisions; 8.2 Debian family; 8.3 RPM; 8.4 Arch (B-170 fixed: no font declared); 8.5 Flatpak and immutable systems (**not delivered**); 8.6 portable formats (archive; no AppImage); 8.7 cross-cutting qualification; 8.8 automation; 8.9 closeout; 8.10 keyring.

### Packaging

One payload, the Linux archive, packaged per family with its own dependency table ([architecture](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/release/LINUX-PACKAGE-ARCHITECTURE.md), [packages](../release/LINUX-PACKAGES.md)). Made: `rpm/reflux.spec`, `arch/PKGBUILD`, `tools/packaging/linux/`, disposable desktop-VM scripts in `tools/qa/rc-1-part-8-desktop/`, the release workflow and `release.py` (kinds `rpm` and `pacman`). Delegated decisions A to G: keep RPM and Arch in the asset set with codec limits; set levels conservatively; no Flatpak (Flathub's policy on AI-assisted submissions; the manifest would have to be written and defended by the developer personally); three disposable desktop VMs, then deleted; the upstream PKGBUILD only, no AUR submission; focused fast-forward pushes to `rc-1`; close with documented limitations.

Tested: the lifecycle (27 checks) in 10 package environments (10 pass; Debian 12 refuses the `.deb` as expected), the archive in 6 distributions, version ordering per format, `release.py` 88 tests, rehearsals 48749754276 and 48783638181, CI 48749754266 and 48783638111. Desktop VMs (Ubuntu 26.04 `.deb`, Fedora 45 RPM with SELinux enforcing, Arch): install, menu, playback pass; the keyring round trip failed (B-171, B-172). No GPU, hardware decoding, audible sound or physical hardware was tested.

The support matrix and the codec results moved to [LINUX-PACKAGES.md](../release/LINUX-PACKAGES.md#distribution-support-levels). Risks found: CachyOS ships `mpv-git`; Manjaro lags Arch; layering the RPM with `rpm-ostree` puts `/opt` under `/var/opt` (untested, not recommended); CI's lifecycle images are moving tags, so a failure there may be the distribution's.

### Part 8.10: sign-ins in the keyring

**PASS WITH DOCUMENTED LIMITATIONS, 2026-12-12.** Evidence: [rc-1-part-8-10-keyring](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-10-keyring).

- **B-171:** GNOME Keyring's *unencrypted* keyring keeps only the first line of a secret ([upstream #147](https://gitlab.gnome.org/GNOME/gnome-keyring/-/issues/147)); Reflux stored several lines, so the token was lost and nothing said so. Reproduced with 46.1, 48.0, 50.0 and 51.1. Fixed by one-line storage (`reflux-b64:v1:`), read-back, and "Sign in again". Lost tokens cannot be recovered; a new sign-in keeps the source and watch history. Part 8 had first blamed `secret-tool`; that was wrong.
- **B-172:** the first sign-in failed while the keyring asked for a new keyring's password (10 s timeout, now 120 s); on Fedora 45 under automatic login no application can store a secret, and Reflux says so.
- **B-174** (a keyring unlocked after start is read-only until the next start) left open, proposed Low.
- Commits `0831460` (before), `bbbba9e`, `ead7b52`; CI 48978952536 and rehearsal 48978952484 pass; `check` 2040 tests, 0 failed. Verified (Linux VM) on Ubuntu 26.04 and 24.04, Debian 13, Fedora 45, Arch; CachyOS and Manjaro in containers only; KWallet not run.
- **Any candidate must be built from `ead7b52` or later.** Release notes: someone signed in by an earlier build on an unencrypted keyring signs in once more.

## Part 9: never started

Planned as the authoritative release milestone, in order: consolidate documentation; audit roadmap, tracker, notes, workflows and version references; reassess every open bug and accepted limitation and Part 7's evidence; qualify the Linux matrix; requalify Windows, Android (with the upgrade from Beta 3 on physical devices) and Fire TV; reassess Play; build a fresh candidate from one approved commit; verify every artifact; a new readiness assessment, risk register and go/no-go; the developer's approval; publication in separately authorised steps. It was to decide the candidate's name. The stable release is `1.0.0`; candidates are `1.0.0-rc.N`, never `0.9.0-rc.N` ([VERSIONING.md](../release/VERSIONING.md)).

## The release procedure as prepared

Never executed; kept because the next release candidate can start from it. The current process is [RELEASE.md](../release/RELEASE.md).

1. **Freeze:** the commit named; sign-offs recorded; no open blocker or critical issue; version references audited; notes approved in `CHANGELOG.md`; rehearsal green on the commit.
2. **Build:** a promotion commit changing only `reflux.version` and the changelog heading; hosted CI green; the candidate run; for every artifact check version, build identity, signing, dependencies, checksums, attestations, install and smoke test, each recorded by environment.
3. **GitHub:** annotated tag on the candidate commit; promotion run with no rebuild; review the draft; publish as a pre-release on the developer's word; download every public file and check it. A published tag or release is never moved or replaced: a defect found later is fixed in the next candidate.
4. **Stores:** upload the candidate's own files; record uploaded, sent for review, approved and available as separate events with times.
5. **Website:** commit the publication record and `release/stores.json`, run the site's checks, merge on the developer's word, verify the live downloads.
6. **Stop and ask** when CI or the candidate fails for anything but a known transient, an artifact check fails, the tag would land elsewhere, a store refuses a binary, or a blocker is found.

## After Beta 4

Decided 2026-12-13 ([decision](../decisions/DECISIONS.md#2026-12-13--beta-4-is-the-next-release-rc-1-becomes-a-later-programme-of-its-own)). The future `1.0.0-rc.1` is a separate programme, planned after Beta 4 meets its [completion criteria](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/COMPLETION-CRITERIA.md), and is not Beta 4's Stage 3 under another name. It needs its own scope freeze; full regression on every platform including physical devices; security and performance review; installation and upgrade qualification from Beta 3 and Beta 4; store and distribution readiness; defect handling between candidates; publication gates and the developer's approval. Part 9 above is the outline to start from. January 2027 was named as a possible time, not a commitment.

## Plans once written for releases after 1.0 (V1.1 to V1.5)

**Not commitments and not current plans.** On 2026-12-13 they were absorbed into Beta 4, and no 1.1 to 1.5 release is planned. What Beta 4 actually commits to is decided only in its authoritative documents; the item-by-item mapping is [V1X-ROADMAP-ABSORPTION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/V1X-ROADMAP-ABSORPTION.md). [V2.0](../ROADMAP.md#v20-reflux-across-your-devices) is separate and still on the roadmap.

| Former plan | Ideas it held |
| --- | --- |
| V1.1, your library, your way | Membership of several server libraries and browsing them (B-027); sorting and filtering (B-038); collections screens; Home discovery and variety (B-040), deterministic, no AI. Research: [V1.1-LIBRARY-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/research/V1.1-LIBRARY-RESEARCH.md) |
| V1.2, playback depth | Audio passthrough; desktop HDR output; Android background audio and downloads; desktop media keys and system controls (MPRIS); multi-part and disc structures; subtitle styling and picture controls; research into wider server negotiation |
| V1.3, more sources, easier installs | Emby and DLNA; Plex Home managed users; a Flatpak evaluation; opt-in desktop update notices; "Open with Reflux"; Linux sign-ins without a Secret Service; casting re-evaluated |
| V1.4, personalisation | Customisable and per-profile Home; library presentation; artwork preferences; keyboard shortcut remapping; advanced playback preferences |
| V1.5, the household (exploring) | Guest mode; per-profile source and download visibility; per-profile preferences and Home; faster profile switching; PIN improvements; parental controls (research only) |

Then decided: no Reflux account; no Reflux transcoder; an Android FFmpeg extension reopens only with measurements and legal review (DECISIONS.md, 2026-11-01); controller remapping and a TV mini-player are research candidates only.

## Raw evidence

Kept as recorded, under [docs/verification/](../verification/): `rc-1-part-2-phase-one`, `rc-1-part-2-windows-vm`, `rc-1-part-3-linux`, `rc-1-part-4-windows`, `rc-1-part-5-linux`, `rc-1-part-5-release`, `rc-1-part-5-website`, `rc-1-part-6-linux`, `rc-1-part-7-release`, `rc-1-part-8-linux`, `rc-1-part-8-10-keyring`.

## Lessons still in force

- A candidate's go/no-go belongs to its commit and scope; change either and it is assessed again.
- A container shows packaging compatibility only; a VM desktop run is not physical; off-screen physical runs are not display-path or sound-card results.
- A level of support is claimed only as far as the evidence reaches.
- An intermittent playback fault needs a before-and-after count in the same conditions, with a negative control.
- Screen captures that flag a defect are looked at, never counted by a number alone.
- Store a secret as one line and read it back; a fake that keeps everything whole hides what a real service drops.
- Candidate artifacts expire after 14 days; a release day is planned around that.
