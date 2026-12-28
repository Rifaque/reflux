# Beta bug tracker: every finding, its status, and its evidence

**Purpose.** The permanent, detailed record of every bug, UX issue, product improvement, feature request, investigation, performance concern, and verification task found in Beta testing and during Beta 2 development: what was reported, what is known, what was done, what was tested and where, and what is left. A future developer or agent should be able to pick up any issue from its entry alone.

**Scope.** B-001 to B-042 and F-001 to F-005 (the owner's original findings), two registered sidebar proposals (F-P1, F-P2), every issue found since (B-043 onward), and an index of the personal issues B2-001 to B2-019, whose detail is [archived](history/BETA-3.md#personal-issues). Release gates, phase scope, phase order, and exit criteria are **not** here: they are in [BETA-2.md](history/BETA-2.md#the-three-phases), which links back to this file. What each test run was, in full, is in [VERIFICATION.md](verification/VERIFICATION.md); decisions and their reasons are in [DECISIONS.md](decisions/DECISIONS.md).

**Last updated:** 2026-12-27: B-300 back to Open (its status had been overwritten), and seen a second time the same day; B-027, B-038 and B-040 brought up to what their feature records show; a new [current status](#current-status), which alone names the next free ID. The older notes that follow name the ID that was next on their own day. 2026-12-26: B-302 and B-303 found and fixed; new: B-304 (fixed), B-305 (a walk, fixed), B-306 (Open), B-307 and B-309 (tests, fixed), B-308 (fixed). 2026-12-25: Beta 5's fixes (B-251, B-284 to B-286, B-288, B-289), new B-291 to B-297; the next free ID was then B-310. Before that, 2026-12-17: B-224 and B-225 fixed (automated) on `fix/run3-regression`. Earlier the same day: B-226 (the Downloads page can list a copy twice and end the app), B-227 (a quick second press on Home's layout page can be lost) and B-228 (a page opening further in drifts beside the navigation column) found by Run 3's full regression and fixed (automated); the next free ID was then B-253 (B-242 to B-244 entered 2026-12-20, from the full regression and the Pad 7; B-230 and B-231 entered 2026-12-19: a downloaded episode without sound, Windows kept from restarting; B-232 entered 2026-12-20: a television show's page arriving a few pixels scrolled; B-233 the same day: Android's library not opening again after a write cut short; B-234 to B-239 the same day, from the walks on the devices); B-229 recorded 2026-12-17 from the H3 review. Before that, 2026-12-16: B-224 (Recently Added keeps works older than seven days) and B-225 (the hero moves on while it has focus) found by Run 2's remediation tests; the next free ID was then B-226. Earlier the same day: B-209 to B-214 fixed, B-209 to B-212 Verified (physical, Fire TV), B-215 not reproduced, B-216 to Run 3; the next free ID is still B-217. Later the same day: B-203's listening check on the Fire TV recorded; B-217 to B-221 entered from it, B-222 found while measuring B-221, B-223 by the phone's walk; the next free ID was then B-224. Before that, 2026-12-15: B-201 to B-216 entered from the developer's use of Beta 4 (B-209 to B-216 from the Fire TV walk, product-wide); the next free ID was then B-217. Before that, 2026-12-13: Beta 4's Stage 2, Phases 0 to 2 in progress ([change history](#change-history)): seventeen entries Fixed, B-169 Verified (physical); B-193 to B-200 entered; the next free ID was B-201. Before that, the same day: Beta 4's Stage 1 ([findings](#beta-4-planning-findings-2026-12-13)): B-175 to B-192 entered, B-027, B-038 and B-040 placed in Beta 4; no status of an older issue changed; the next free ID was then B-193. Earlier, 2026-12-12: RC 1 Part 8.10 ([closeout](history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)): B-171 and B-172 fixed and Verified (Linux VM), with documented limits on Fedora 45 and Debian 13; B-174 found, Open; the next free ID is B-175. Earlier, 2026-12-11: RC 1 Part 8's desktop qualification in disposable VMs ([closeout](history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)): B-171 (a keyring sign-in loses its token at restart; Open) and B-172 (the first sign-in fails without a keyring; Open) found, both application changes left to the developer; B-173 (the package guide's archive-to-package note) found and fixed; the next free ID is B-174. Earlier the same day: B-170 found by the Arch package's lifecycle test and fixed in its PKGBUILD. Earlier, 2026-12-10: RC 1 Part 6 closed ([qualification report](history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation)): B-159 fixed and Verified (physical, on screen); B-168 fixed and Verified (KWin nested on the physical laptop); B-165 not reproduced on physical hardware; B-161 not reproduced in its exact condition; no new issue, the next free ID still B-170. Earlier the same day: RC 1 Part 5 closed; B-159, B-161, B-165 and B-168 handed to RC 1 Part 6 ([closeout](history/RC1-REHEARSAL.md#linux-handed-to-part-6)), statuses unchanged. Earlier the same day: RC 1 Part 5, Phase 1 ([results](history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness)): B-160, B-166 and B-167 Verified (Linux VM); B-159 and B-161 dispositioned (not testable in a VM), still Open; B-165 to B-168 found; B-169 found in Phase 2; the next free ID is B-170 ([change history](#change-history)). Before that, 2026-12-03: the [current status](#current-status-2026-12-04-after-rc-1-part-1), the [index of the personal issues B2-001 to B2-019](#personal-issues-b2-001-to-b2-019) (their detail archived with the Beta 3 programme), and the [decisions carried from Beta 3](#open-decisions-carried-from-beta-3). No issue's status changed. Earlier updates, from 2026-11-19 to 2026-12-02, are in the [change history](#change-history).

## Contents

1. [Status definitions and how this tracker is kept](#status-definitions-and-how-this-tracker-is-kept)
2. [Current status](#current-status) (2026-12-27), and [the one of 2026-12-04](#current-status-2026-12-04-after-rc-1-part-1), kept as history
3. [Personal issues (B2-001 to B2-019)](#personal-issues-b2-001-to-b2-019)
4. [Open decisions carried from Beta 3](#open-decisions-carried-from-beta-3)
5. [Executive status summary](#executive-status-summary) (dated summaries, kept as history)
6. [Phase overview](#phase-overview)
7. [Issues: bugs and product issues (B-001 to B-042)](#issues-bugs-and-product-issues-b-001-to-b-042)
8. [Issues: original feature findings (F-001 to F-005)](#issues-original-feature-findings-f-001-to-f-005)
9. [Unassigned issues and unresolved owner decisions](#unassigned-issues-and-unresolved-owner-decisions)
10. [Newly discovered issues (B-043 onward)](#newly-discovered-issues-b-043-onward)
11. [Beta 3 backlog](#beta-3-backlog-from-phase-3s-closure-2026-11-20)
12. [Regression tracking](#regression-tracking)
13. [Verification and evidence summary](#verification-and-evidence-summary)
14. [Change history](#change-history)
15. [Beta 4 planning findings](#beta-4-planning-findings-2026-12-13) (B-175 to B-192)

## Status definitions and how this tracker is kept

| Status | Meaning |
| --- | --- |
| **Not Started** | No investigation or implementation work has begun. |
| **Investigating** | Active investigation, reproduction, diagnosis, or root-cause work. |
| **In Progress** | Implementation or remediation underway. |
| **Fixed** | A change has been implemented; full verification may still be outstanding. |
| **Verified** | The acceptance criteria are satisfied and the verification the [matrix](history/BETA-2.md#verification-matrix) requires exists. |
| **Blocked** | Work cannot proceed because of an identified dependency or blocker. |
| **Deferred** | Explicitly moved out of current scope by an authorised (owner) decision. |
| **Not Reproduced** | Investigation has failed to reproduce the issue. This does **not** mean it is resolved. |

**Verification is reported by kind, never merged.** Each entry keeps these apart: *automated tests passed* · *emulator verification* · *physical-device verification* · *desktop/OS-specific verification* (a VM or container is named as such) · *regression testing* · *owner acceptance*. An issue is never Verified because a patch compiles or a unit test passes when its acceptance needs a device, a platform, an integration, or a manual walk. Owner acceptance is pending for every issue until the owner accepts the phase that holds it.

**Rules for keeping it** (also in [CLAUDE.md](../CLAUDE.md)):

- Read an issue's entry before working on it; update the entry **as the work happens** (investigation started, reproduction found, cause confirmed or rejected, fix landed, tests added, runs on each kind of environment, platform differences, regressions, blockers, acceptance), not at the end of a phase. Code changed without its tracker entry updated is incomplete work.
- IDs are stable and never reused or deleted; a fixed issue stays, with its history.
- A new issue takes the next free ID (B-043, B-044, …; a new feature F-006 onward, once the owner has numbered F-P1 and F-P2), keeps its description as found, says how it was found, and is allocated only by existing scope or an owner decision.
- A phase change or a deferral needs the owner's decision, recorded in DECISIONS.md and in the [change history](#change-history).
- Nothing is invented to fill a field: unknown is written as unknown or pending.

**Sources of each entry.** *Original description* is the owner's master tracker prompt of 2026-11-19 (authoritative for the findings and the phase plan). *Findings document* is the owner's "Reflux Beta Testing Findings" (build 0.9.0-beta.1, 18 November 2026), whose text was first registered in BETA-2.md and is kept here word for word where it adds detail (reproduction notes, screenshots, corrections). Where the two disagree, both are kept and the difference is listed under [owner decisions](#unassigned-issues-and-unresolved-owner-decisions).

## Current status

As of 2026-12-28, after the stabilisation of Beta 6 ([its scope and state](roadmap/releases/BETA-6.md)). Read from the entries' own statuses; what is not of Beta 6 was not tested again for it. An entry says more than its line here, and wins where the two differ.

**The next free ID is B-360.** This is the only place that names it; whoever takes it changes it here.

| Disposition | IDs |
| --- | --- |
| Open, rated High | [B-139](#b-139) (sound ahead of the picture: reproduced and fixed for a decoder that is too slow; the tester's own case is not known) |
| Open, the behaviour confirmed | [B-152](#b-152), B-174, [B-200](#b-200) (fixed in part, a limitation remains), B-206 (the start's time on devices not measured), B-216, B-229, B-230, B-237, B-280, B-281, B-298 |
| Beta 6, Phase 3 | Implemented: [B-324](#b-324), [B-325](#b-325), [B-327](#b-327) to [B-329](#b-329). Fixed: B-306, [B-326](#b-326) |
| Beta 6, Phase 5 (controller sizes and focus) | Implemented: [B-356](#b-356), [B-357](#b-357). Fixed: [B-358](#b-358). Open: [B-359](#b-359) |
| Beta 6, Phase 4 (navigation, Home's own page, text and motion) | Implemented: [B-348](#b-348) to [B-350](#b-350), [B-353](#b-353), [B-354](#b-354). Fixed: [B-351](#b-351), [B-352](#b-352), [B-355](#b-355) |
| Beta 6, television sizes, Settings, pictures and sounds | Implemented: [B-342](#b-342), [B-343](#b-343), [B-344](#b-344). Fixed: [B-346](#b-346) and [B-347](#b-347) (choices of Library that did nothing), [B-340](#b-340) (posters read again), [B-345](#b-345) (menu sounds that trail). Fixed in part: [B-341](#b-341) (Home on a Fire TV) |
| Beta 6, sidebar and What's New | Implemented: [B-331](#b-331) to [B-333](#b-333), [B-338](#b-338). Fixed: [B-107](#b-107) (a test), [B-061](#b-061) (a lost graphics device on Windows), B-271, B-297, [B-335](#b-335), [B-336](#b-336), [B-337](#b-337), [B-339](#b-339), [B-330](#b-330), [B-334](#b-334), B-221 (the Fire TV's lag). Fixed, verified on a phone: B-290 (Android 17 and the home network) |
| Beta 6, Phase 2 (Downloads) | Implemented: [B-319](#b-319) to [B-321](#b-321), [B-323](#b-323). Fixed: [B-318](#b-318), [B-322](#b-322) |
| Beta 6, Phase 1 | Closed by the developer's decision: [B-310](#b-310). Fixed: B-311 to B-315. Implemented, not yet tried by hand: [B-316](#b-316), B-317 |
| Being looked into | [B-006](#b-006), [B-022](#b-022), B-191, B-257 |
| Open, seen twice in automated runs, not at will | [B-300](#b-300) (a crash on Linux around the moment of quitting) |
| Open or watched, not reproduced | B-231, B-240, B-252, B-202, B-215, B-283, [B-015](#b-015), [B-081](#b-081), [B-094](#b-094), [B-096](#b-096), [B-101](#b-101), [B-130](#b-130), [B-135](#b-135), [B-148](#b-148), [B-149](#b-149), [B-161](#b-161), [B-164](#b-164), [B-165](#b-165) |
| Blocked: no device that shows it | [B-088](#b-088) |
| Fixed, a check still owed (named in the entry or in Beta 5's state) | On a device: B-183, B-185, B-203, B-205, B-207, B-208, B-218, B-219, B-220, B-223, B-225, B-251, B-284, B-285, B-293, B-295, B-303. On a physical Linux computer: [B-031](#b-031), [B-084](#b-084), [B-100](#b-100), [B-103](#b-103), [B-104](#b-104), [B-142](#b-142). Others: B-044, B-089, B-181 (fixed in part), F-002 |
| Implemented in Beta 4, evidence incomplete | [B-040](#b-040) |
| Deferred, or a feature not started | [B-056](#b-056), [F-003](#f-003); [F-005](#f-005); [F-004](#f-004) (in progress by design: nothing is sent) |
| Outside Reflux | [B-121](#b-121), [B-122](#b-122) |

No open entry is rated Blocker or Critical; several entries carry no rating, which is the developer's to give. What Beta 5 went out without is in [its state](roadmap/releases/BETA-5.md#state).

## Current status (2026-12-04, after RC 1 Part 1)

Kept as history: what follows is as it stood on its date, with the additions made until 2026-12-13. The current one is [above](#current-status).

RC 1 Part 1 reconciled every entry from B-001 to B-131, F-001 to F-006, F-P1 to F-P4, the personal issues B2-001 to B2-019 and the open decisions below ([the reconciliation](#rc-1-part-1-reconciliation-2026-12-04)). The disposition when Beta 3 was qualified on 2026-12-02 is [the decision, section 5](history/BETA-3.md#qualification-decision). The next free ID was then B-193 (B-175 to B-192 were entered on 2026-12-13 while Beta 4 was planned; B-174 was found in RC 1 Part 8.10, 2026-12-12; B-171 to B-173 were found in RC 1 Part 8's desktop qualification, 2026-12-11; B-170 was found in RC 1 Part 8, 2026-12-11; B-169 was found in RC 1 Part 5, Phase 2, 2026-12-10; B-165 to B-168 in Phase 1, 2026-12-09 and 2026-12-10; B-162 to B-164 were found in RC 1 Part 4, 2026-12-09; B-157 to B-161 in RC 1 Part 3, 2026-12-08; B-132 to B-135 were found in RC 1 Part 2, Phase One; B-136 to B-140 in Phase Two; B-141 to B-148 in the RC 1 completion work, B-149 in Part 2's close-out B-150 to B-152 in its Windows completion pass, 2026-12-06, and B-153 to B-156 in its qualification, 2026-12-07, whose classification of every issue is [RC1-REHEARSAL.md](history/RC1-REHEARSAL.md#the-bug-audit)).

| Disposition | IDs |
| --- | --- |
| Blocker or critical, open | None |
| Accepted known issue (decided) | [B-061](#b-061) (Windows: a Skia crash after a Direct3D failure; one occurrence; cause a hypothesis). Option A, 2026-12-04: a known issue, not a V1.0 blocker; diagnostics and upstream filing deferred; status kept Investigating |
| Fixed in RC 1 Part 1 | [B-108](#b-108), [B-131](#b-131) (Verified, Linux VM); [B-125](#b-125), [B-126](#b-126), [B-128](#b-128), [B-129](#b-129) (automated, measured); [B-127](#b-127) (automated, simulated); A-09 (Linux sign-ins without a keyring, [below](#a-01-to-a-12)) |
| Fixed in RC 1 Part 2, Phase One | [B-132](#b-132) (automated, simulated controller), [B-133](#b-133) (automated), [B-134](#b-134) (automated, simulated controller); [B-135](#b-135) observed once (a test's timing under load), not reproduced |
| Fixed in RC 1 Part 2, Phase Two | [B-136](#b-136) (automated, rendered, simulated controller and pointer), [B-137](#b-137) (automated, rendered) |
| Fixed after RC 1 Part 2, Phase Two | [B-138](#b-138) (automated; hosted CI), [B-140](#b-140) (automated); [B-141](#b-141), [B-143](#b-143) (automated, measured: a long show's page, Home), [B-142](#b-142) (automated, reader fixtures; an 8BitDo on Linux, physical pending), [B-144](#b-144), [B-145](#b-145) (automated, rendered), [B-146](#b-146) (automated), [B-147](#b-147) (automated; hosted CI) |
| Open from RC 1 Part 2, Phase Two | [B-139](#b-139): playback slowing and the sound running ahead, a tester's report; not reproduced (Windows physical, Ubuntu QA VM) |
| Observed once in hosted CI, not reproduced | [B-148](#b-148): `TypingWalkTest.aPinByEachInput`, a wrong PIN not refused within 30 s (hosted Windows, one run); 10 of 10 local runs pass |
| Observed once in hosted CI, not reproduced | [B-149](#b-149): `PageMotionTest.aPosterGoesWithTheViewerOnASlowMachine`, focus not back on the card after B (hosted Windows, one run); 5 of 5 local runs pass |
| Carried, open, with a named destination | [B-006](#b-006), [B-022](#b-022) (measurement, V1.0's performance check); [B-094](#b-094) (Fire TV; V1.0 criterion 7's device run) |
| Fixed in RC 1 Part 2, verified in the VM | [B-026](#b-026): jpackage 21's launcher restarted Reflux as a second process and, sent a close itself (`taskkill` without `/f`), ended the application at once and stayed behind two error boxes, blocking Setup. Reflux now uses a later jpackage's launcher with `win.norestart=true`: one process. Physical and hosted Release verification pending |
| Fixed in RC 1 Part 2, verified in the VM | [B-150](#b-150): Windows' first window taller than a small work area, its title bar off the screen (1024 × 768 at 100 %, 1920 × 1080 at 150 %, 2560 × 1440 at 200 %) |
| Fixed and verified (VM), RC 1 Part 2 | [B-151](#b-151): the uninstaller's "choose Retry" under Windows 11's "Try again"; the new text seen in a packaged uninstaller |
| Open from RC 1 Part 2 (low) | [B-152](#b-152): above 100 % a window can be dragged smaller than Reflux's minimum; pages scroll; one attempted fix rejected |
| RC 1 Part 2 (medium) | [B-153](#b-153): Android, a controller's left stick moved focus twice a push and raced when held; verified, physical (the developer's check, 2026-12-07); closed |
| RC 1 Part 2 (low) | [B-154](#b-154): Windows, an older installer's warning had "Install anyway" as its default button; fixed, verified in the Windows VM |
| RC 1 Part 2 (high) | [B-155](#b-155): Android, after a touch a controller's D-pad and stick moved nothing, and the platform's focus took a page's start; verified, physical; closed |
| RC 1 Part 2 (medium) | [B-156](#b-156): phone, Left or Right at the end of a row dropped focus into the top or bottom bar; verified, physical; closed |
| Closed in RC 1 Part 2 (2026-12-07) | Part 2 complete ([the result](history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)): B-153, B-155, B-156 verified physical; B2-013, B2-014 and OD-4 resolved ([decision](decisions/DECISIONS.md#2026-12-07--rc-1-part-2-complete-od-4-b2-013-and-b2-014-resolved)). Watched: B-149; the phone's intermittent `theLibrarysSignNeverCoversALabelOrAField` |
| Not Reproduced after a bounded investigation | [B-015](#b-015), [B-081](#b-081), [B-088](#b-088) (also B2-012), [B-096](#b-096), [B-101](#b-101), [B-107](#b-107), [B-130](#b-130) |
| Accepted limitation (test environment, external service) | [B-121](#b-121), [B-122](#b-122) |
| Deferred | [B-056](#b-056), [F-003](#f-003) |
| Planned for Beta 4 (since 2026-12-13; before that V1.1) | [B-027](#b-027), [B-038](#b-038), [B-040](#b-040); [B-175 to B-192](#beta-4-planning-findings-2026-12-13) |
| Features outside the plan | [F-004](#f-004) (in progress by design); [F-005](#f-005) (a research candidate) |
| Resolved operationally or closed | [B-098](#b-098), [B-123](#b-123), [B-124](#b-124) |
| Carried into [RC 1 Part 5, Phase 1](history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness) and dispositioned there (2026-12-10) | [B-160](#b-160) Verified (Linux VM); [B-159](#b-159) (High, mitigated) and [B-161](#b-161) (Medium) Open: not reproduced in the VMs, hardware-specific, the developer deciding the remaining risk |
| Found in RC 1 Part 5, Phase 1 (2026-12-09 to 2026-12-10) | [B-165](#b-165) (sound in the CachyOS VM), [B-166](#b-166) Verified (Linux VM), [B-167](#b-167) Verified (Linux VM), [B-168](#b-168) Not Started (KDE maximise; predates RC 1) |
| Dispositioned in [RC 1 Part 6](history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation) (2026-12-10) | [B-159](#b-159) Verified (physical, on screen; fixed); [B-168](#b-168) Verified (KWin nested on the physical laptop; fixed); [B-165](#b-165) Not reproduced on physical hardware; [B-161](#b-161) Not reproduced in its exact condition (physical, on screen) |
| Found in RC 1 Part 5, Phase 2 (2026-12-10) | [B-169](#b-169) Verified (physical; phone Search with the mini-player open) |
| Found in RC 1 Part 8 (2026-12-11) | [B-170](#b-170) (the Arch package declared no font; packaging only) |
| Fixed in RC 1 Part 8.10 (2026-12-12) | [B-171](#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts), [B-172](#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password) (Verified, Linux VM) |
| Open from RC 1 Part 8.10 | [B-174](#b-174-linux-a-keyring-unlocked-after-reflux-has-started-is-read-only-at-the-next-start) (proposed Low): a keyring unlocked after the start is read at the next start |
| From RC 1 Part 4 | [B-164](#b-164): Not Reproduced beyond the refresh rate's minimum; the DualSense checks blocked (no device), carried as a gap, not passed |
| Every other entry | Fixed or Verified, as its own entry says; what each still lacks is physical-device evidence for V1.0's criteria 7 and 12 ([the reconciliation](#rc-1-part-1-reconciliation-2026-12-04)) |
| Personal issues B2-001 to B2-019 | [index below](#personal-issues-b2-001-to-b2-019) |

## Personal issues (B2-001 to B2-019)

The developer's own Beta 3 issues, entered on 2026-11-29. **Their IDs are separate from the B-IDs and are never renumbered.** Each one's report, investigation, work record and acceptance criteria are in the [archived register](history/BETA-3.md#personal-issues), which keeps their chronology. **This table is their current status** (A-07): the state recorded on 2026-12-02 ([observation register, section 6](history/BETA-3.md#personal-issues)) and the RC 1 Part 1 disposition beside it. "Limitation" names evidence that only a physical device can give; it belongs to V1.0's criteria 7 and 12, not to Part 1.

| ID | Title | Priority | State (2026-12-02) | RC 1 Part 1 disposition (2026-12-04) |
| --- | --- | --- | --- | --- |
| [B2-001](history/BETA-3.md#b2-001) | Windows taskbar displays a long marketing description instead of the application name | Low | Unverified: the developer's look | Fixed (the taskbar name read on a fresh folder and in the packaged build, Phase 3) |
| [B2-002](history/BETA-3.md#b2-002) | Ubuntu VirtualBox playback audio is unreliable | High | Blocked on evidence (not reproduced in the VM) | Fixed, Verified (Linux VM): the one mechanism found, a start without a sound server, is [B-108](#b-108) and [B-131](#b-131), fixed in `935c4d4`; with the server running, every playback in the 2026-12-04 walk had mpv's PipeWire stream `[active]` |
| [B2-003](history/BETA-3.md#b2-003) | CachyOS video is blurry and the player controls appear in a detached translucent layer | High | Unverified: CachyOS retired (OD-5) | Fixed, Verified (Linux VM) for the integrated renderer: picture and controls are one window and one scene (2026-12-04). Limitation: Hyprland itself not reachable |
| [B2-004](history/BETA-3.md#b2-004) | Jellyfin Continue Watching progress does not synchronise across devices | High | Unverified: physical devices | Fixed (automated, live server, emulators). Limitation: two physical devices |
| [B2-005](history/BETA-3.md#b2-005) | Ubuntu mini-player video does not consistently clip to rounded corners | Medium | Unverified: physical Linux | Verified (Linux VM): rounded on the integrated renderer (2026-12-04) and the fallback (Phase 1) |
| [B2-006](history/BETA-3.md#b2-006) | Ubuntu player tooltips appear behind the video | Low | Unverified: physical Linux | Verified (Linux VM), Phase 1's measurement on both renderers (no film in the label's area) |
| [B2-007](history/BETA-3.md#b2-007) | Windows mini-player background corners clip inconsistently while scrolling | Medium | Unverified: the developer's look | Fixed (measured at 125 % and 150 %) |
| [B2-008](history/BETA-3.md#b2-008) | SQLite snapshot write conflicts during library refresh | High | Unverified: physical devices; being observed | Fixed (automated). Limitation: devices |
| [B2-009](history/BETA-3.md#b2-009) | Controller Sources/Menu button toggles the sidebar | Medium | Unverified: physical controller, Pad 7, Fire TV | Fixed (automated, emulators); OD-3 unchanged (rails and televisions open Sources). Limitation: a physical controller |
| [B2-010](history/BETA-3.md#b2-010) | Quick View takes 5–6 seconds for large TV series | Medium | Evidence largely complete | Fixed, measured on the Pad 7 and the Fire TV (physical) |
| [B2-011](history/BETA-3.md#b2-011) | Linux dock/taskbar Reflux icon and branding are inconsistent | Low | Unverified: physical Linux | Verified (Linux VM): the dock shows Reflux's icon and groups its one window (2026-12-02, 2026-12-04) |
| [B2-012](history/BETA-3.md#b2-012) | Android playback sometimes appears tiny with black bars on all four sides | Medium | Blocked on evidence (OD-6) | Not Reproduced (the emulator matrix); with [B-088](#b-088). Reopen with the film and the phone |
| [B2-013](history/BETA-3.md#b2-013) | Complete Xbox-style on-screen keyboard redesign | High | Resolved (2026-12-07) | Measured against every listed requirement in [RC 1 Part 2, C2](history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life) (2026-12-04): no objective gap left in the keyboard itself; results partly covered on a television is the placement question (C1, open). Its sizing defect is [B-129](#b-129), fixed. Resolved by the developer, 2026-12-07: the Xbox-style keyboard as implemented, checked by hand ([decision](decisions/DECISIONS.md#2026-12-07--rc-1-part-2-complete-od-4-b2-013-and-b2-014-resolved)) |
| [B2-014](history/BETA-3.md#b2-014) | Dedicated compact PIN keypad | Medium | Resolved (2026-12-07) | Measured in RC 1 Part 2, C2 (2026-12-04): one gap found and fixed, the pad covering and repeating the gate's field on a television ([B-134](#b-134)). Resolved by the developer, 2026-12-07: the PIN pad as implemented, checked by hand ([decision](decisions/DECISIONS.md#2026-12-07--rc-1-part-2-complete-od-4-b2-013-and-b2-014-resolved)) |
| [B2-015](history/BETA-3.md#b2-015) | Desktop trackpad scrolling lacks natural momentum | Medium | Blocked on evidence | Deferred: no change without a physical recording of trackpad events (kept as decided) |
| [B2-016](history/BETA-3.md#b2-016) | Jellyfin incorrectly reported as disconnected during application startup | High | Unverified: physical devices; two addresses (OD-9) | Fixed (automated: `StartupAvailabilityTest`). Limitation: the live two-address procedure (VERIFICATION.md) |
| [B2-017](history/BETA-3.md#b2-017) | Controller scrolling cuts off media card labels | Medium | Unverified: physical | Fixed (automated, emulators). Limitation: a physical controller |
| [B2-018](history/BETA-3.md#b2-018) | Home cannot reliably receive focus from the sidebar | Medium | Unverified: physical | Fixed (automated, emulators). Limitation: a physical controller |
| [B2-019](history/BETA-3.md#b2-019) | Continue Watching thumbnail scaling is inconsistent with episode metadata | Medium | Unverified: physical | Fixed (automated, emulators) |

## Open decisions carried from Beta 3

Decisions the Beta 3 programme left open, from its [status page](history/BETA-3.md#decisions) (IDs kept). Answered ones are recorded there and in DECISIONS.md. RC 1's own decision points are in [its plan](history/RC1-REHEARSAL.md#open-decisions).

| ID | Decision or input | State |
| --- | --- | --- |
| OD-4 | B2-013, B2-014: what in the keyboard and PIN pad (B-085, B-086) is incomplete; a reference picture if one is meant; whether Done is the required Enter | Resolved, 2026-12-07: the developer accepted the keyboard and PIN pad as implemented under the 2026-11-30 decision in code (an Xbox keyboard's order with its buttons on its keys, in Reflux's look; Enter is the word on the key that was Done, the PIN pad keeps Done; docked at the foot), after checking both by hand; no reference picture ([decision](decisions/DECISIONS.md#2026-12-07--rc-1-part-2-complete-od-4-b2-013-and-b2-014-resolved)) |
| OD-5 | B2-003: what stands for its acceptance now the CachyOS machine is gone | **Settled** by the Linux VM acceptance rule (DECISIONS.md, 2026-12-04) |
| OD-6 | B2-012: the film, the phone and the steps | Open; B2-012 and B-088 Not Reproduced until it is given |
| OD-7 | B-084 and B-083/B-102: formal acceptance and release placement | Shipped in Beta 3; Linux acceptance is the VM's (2026-12-04); Hyprland a limitation |
| OD-9 | A live check of Jellyfin at two addresses (VERIFICATION.md's procedure) | Open; a limitation of B-003 and B2-016, not a Part 1 blocker |
| OD-10 | When the devices, the laptop, the desktop and the VM's sign-in are available | Superseded for Part 1 (no manual testing, DECISIONS.md, 2026-12-04); devices remain V1.0's criteria 7 and 12 |
| OD-13 | B2-002, B2-004, B2-016: the film and VM used, film length, server resume settings, the second device's state, platforms and addresses | B2-002 closed by its fix; open for B2-004 and B2-016 only as a limitation |
| OD-16 | B-061: wait for a newer Skiko and report upstream, OpenGL on Windows, or accept | **Decided** (the developer, 2026-12-04): accept as a known issue (option A); the crash-log diagnostic and the upstream report deferred; OpenGL (option D) not authorised |
| OD-17 | B-108: which release; a physical Linux check before any change | **Settled**: RC 1 Part 1, accepted in the Linux VM (2026-12-04); fixed in `935c4d4` |
| OD-18 | R8: a server slower than 1.5 s is not heard before Play | Accepted as it is (1.5 s) |
| OD-19 | R17: `keepEarly` keeps a place below the server administrator's minimum | Kept as it is |

## RC 1 Part 1 reconciliation (2026-12-04)

[RC 1 Part 1](history/RC1-REHEARSAL.md#part-1-bug-and-finding-consolidation), run on `rc-1` from `ee955c1`. Every entry below was read against its own acceptance criteria, its outstanding field and the current code; the evidence for each change is in its entry and in [VERIFICATION.md, "RC 1 Part 1"](verification/VERIFICATION.md#rc-1-part-1-2026-12-04). The rules applied are the developer's (DECISIONS.md, 2026-12-04, "RC 1 Part 1: how it is accepted"):

- **Linux is accepted in the Ubuntu QA VM**: an issue whose criteria pass there is **Verified (Linux VM)**; a VM result is never called physical, and a container never stands for a desktop.
- **No manual testing.** Acceptance is automated, simulated, emulator or VM evidence. The developer's acceptance or look, where an entry still asks for it, is the release's own acceptance step (RC 1's gate), not an open fix.
- **Physical-only evidence** (a physical controller, the Fire TV, the phone and tablet by hand, a hybrid-GPU laptop, Hyprland) is a named limitation that belongs to V1.0's criteria 7 and 12, which are unchanged; it does not keep an issue open in Part 1.

### What was found and fixed in Part 1

| ID | What | Disposition |
| --- | --- | --- |
| [B-125](#b-125) | Mini-player Close: no sign of a held B (and none with the hints hidden) | Fixed (automated) |
| [B-126](#b-126) | Mini-player focus and hover outlines too large | Fixed (automated, measured) |
| [B-127](#b-127) | 8BitDo pads classed as PlayStation; X and Y reversed | Fixed (automated, simulated); a physical 8BitDo for criterion 12 |
| [B-128](#b-128) | PlayStation marks sit low in their caps | Fixed (automated, measured) |
| [B-129](#b-129) | Keyboard glyphs oversized in their keys | Fixed (automated, measured) |
| [B-130](#b-130) | CachyOS bottom black bar, once | Not Reproduced (bounded, VM) |
| [B-131](#b-131), [B-108](#b-108) | Linux: no start, and `sndio`, without a sound server | Fixed, Verified (Linux VM) |
| A-09 | Linux sign-ins without a Secret Service were stored unsealed | Fixed: kept for the session only, never written unsealed (below) |

### Every entry from B-001 to B-124, F-001 to F-006 and F-P1 to F-P4

| Disposition | IDs |
| --- | --- |
| **Verified (Linux VM)**, physical Linux not required | B-031 (de_DE locale: switched to C for libmpv, playback ran, 2026-12-04), B-058 (integrated renderer: controls over the picture in one window, 2026-12-04), B-063 (scaling, the VM's 2026-11-20 check), B-083 (the dock's icon and one grouped window; pinning in a user's own dock not automated), B-100 (corners), B-103 (a second launch, 2026-12-04: one process, one window), B-108 |
| **Fixed, with a named limitation for V1.0** | B-084 (Hyprland not reachable; the VM's GNOME session is one window), B-104 (a hybrid-GPU laptop), B-043 (Linux Mint: containers only), B-089 (hosted Linux CI runs both tests with the pinned font; the default path without `FONTCONFIG_FILE` not run on Linux), B-050 (a DualSense through the joystick API), B-051 (the mouse on Linux: VirtualBox's keyboard input only, and xdotool would need remote-desktop consent, which is not granted), B-127 |
| **Fixed in source, now Fixed (automated)**: the remaining wording was the absence of a person | B-074, B-090 (a real-window test), B-109, B-111, B-113, B-115 |
| **Fixed or Verified; remaining evidence physical (V1.0 criteria 7 and 12) or the release's acceptance** | B-001 to B-005, B-007 to B-014, B-016 to B-021, B-023 to B-025, B-028 to B-030, B-032 to B-037, B-039, B-041, B-042, B-044 (a known intermittent, re-run, never weakened), B-045 to B-049, B-052 to B-055, B-057, B-059, B-060, B-062, B-064 to B-073, B-075 to B-080, B-082, B-085 to B-087, B-091 to B-093, B-095, B-097, B-099, B-102, B-105, B-106, B-110, B-112, B-114, B-116 to B-120; F-001, F-002, F-006 (rumble off by default: implemented and tested), F-P1 to F-P4 |
| **Accepted known issue** | B-061 (option A, decided 2026-12-04; status kept Investigating, cause a hypothesis; no diagnostic, no upstream report, no OpenGL) |
| **Carried open, with a destination** | B-006 (provider, artwork and enrichment latency unmeasured; the local search part is Fixed) and B-022 (a large-library measurement): V1.0's performance check; B-094 (Fire TV, intermittent, unattributed; no Fire TV reachable in Part 1): V1.0 criterion 7's device run |
| **Not Reproduced after a bounded investigation** | B-015, B-026, B-081, B-096 (kept as they were); B-088 (with B2-012: the emulator matrix; reopen with the film and phone, OD-6); B-101 (not since: VM 47 of 47 in Beta 3 and every close on 2026-12-04, Windows 50 of 50); B-107 (not in 54 runs, nor in Part 1's runs); B-130 |
| **Accepted limitation (environment, external)** | B-121 (this PC's display arrangement; the test is not weakened), B-122 (github.com's 503s to automated link checks) |
| **Deferred** | B-056 (the developer's decision, 2026-11-20), F-003 |
| **Later versions, or features (not defects)** | B-027, B-038, B-040 (V1.1); F-004 (in progress by design); F-005 (a research candidate); F-007, F-008 (accepted, DECISIONS.md) |
| **Resolved or closed** | B-098, B-123, B-124 |

No duplicate or regression was found among these entries beyond the links each already records (B-012 with B-039; B-088 with B2-012; B-108 with B-131 and B2-002).

### Reviews, audits and observations

The Beta 3 phase reviews' findings all have dispositions in their own documents: Phase 1's are closed; Phase 2's "partly" rows (P5 and Q6, P6, P12, P17 to P20 and Q4, P22, Q7) are test-coverage and wording gaps with no product defect, accepted as recorded, and their controller and remote walks fold into V1.0 criterion 12; Phase 3's V15 and P13 are informational. The [final audit](history/BETA-3.md#final-audit) and the [observation register](history/BETA-3.md#verification-matrix) list no finding without a tracker ID. The CachyOS audit's CACHY entries were entered as B-081 to B-089 at the time. Only one finding had no ID until now, the start without a sound server; it is [B-131](#b-131).

### A-01 to A-12

The Beta 3 final audit's findings (A-IDs are the audit's own).

| ID | Finding | Outcome |
| --- | --- | --- |
| A-01 | ROADMAP.md contradicted itself on Beta 3's exit and qualification | Fixed: "Where Reflux is" is the one current statement; Beta 3's qualification decision is kept as it was; the RC 1 plan agrees |
| A-02 | BETA-NOTES said Beta 3 had not reached testers | Checked: the notes already distinguish publication, eligibility and installation; no change needed |
| A-03 | Release and README text said nothing was published | Fixed: README.md's status line and SECURITY.md's supported versions follow the publication records; no installation or tester action is claimed |
| A-04 | The tracker's summary was dated and stopped at B-107 | Fixed: [current status](#current-status-2026-12-04-after-rc-1-part-1) covers B-001 to B-131; the next free ID is B-132 |
| A-05 | VERIFICATION.md's introduction linked the archived M0–M13 roadmap | Fixed: it links the current roadmap; the archived one is named as history |
| A-06 | CLAUDE.md carried a stale status narrative | Fixed: it points to ROADMAP.md for status and keeps only durable facts and the testing rules |
| A-07 | Issue state was recorded in several registers | Fixed: this tracker owns current status, B2 included ([index](#personal-issues-b2-001-to-b2-019)); the personal register keeps the original reports and chronology, its own index marked historical |
| A-08 | Project status was repeated in eight places | Fixed: ROADMAP.md, "Where Reflux is", is the one statement; README, CLAUDE.md, AGENTS.md and the RC 1 plan link to it |
| A-09 | Linux without a Secret Service stored source sign-ins unsealed | Fixed (`6a6f172`, `2918263`): new sign-ins are kept for the session only and never written unsealed; the connect form and diagnostics say why (no keyring, or `secret-tool` not installed); records an earlier version stored are left untouched; with a keyring, sealing is as before. No home-grown encryption. Tested both ways (`CredentialStorageTest`, `SourcesUiTest`); Verified (Linux VM): the VM's Ubuntu 26.04 has a keyring but no `secret-tool`, and the form and log say so |
| A-10 | No Kotlin static analysis, dependency scanning, coverage, or CLI tests | Fixed: detekt 1.23.8 (bug-finding rule sets, a baseline of deliberate cases, part of `check`); an OSV dependency audit in CI; Kover reports on request; `CliTest` (7). [QUALITY-TOOLS.md](engineering/QUALITY-TOOLS.md) |
| A-11 | Large files (AppState, RefluxApp, PlaybackSession, PlayerOverlay, JellyfinSource) | Assessed: of the five, Part 1's fixes touched only RefluxApp.kt (the hint bar's hold progress now comes from the shared `rememberBackHoldProgress`, 1 line in, 6 out); no extraction was needed to make a fix safe or testable, so none was made |
| A-12 | Stale local `main`; historical tags not on a branch | Assessed: expected after the 2026-11-27 and 2026-12-03 rewrites (the commit maps record both); no history operation is authorised or made |

### The V1.0 blocker list (from Part 1)

**No fix blocks V1.0** on the present evidence. Still to be shown on physical hardware before 1.0 (V1.0 criteria 7 and 12, unchanged): controller walks on Windows, the tablet and a television (B-007 to B-013, B-023, B-025, B-039, B-127 with an 8BitDo in both modes, B2-009, B2-017, B2-018); Fire TV (B-004, B-005, B-094); the phone and tablet by hand (B-001, B-018, B-036, F-001); Jellyfin at two addresses (B-003, B2-016, OD-9); two devices' progress (B2-004). B-061 is a known issue for the release notes.

## Executive status summary

The dated summaries below are kept as history; the current state is [above](#current-status).

**Phase 4 (2026-11-21):** one entry added, **B-075** (release tooling: store "What's new" text), **Fixed**, which makes 83 entries and 57 Fixed (and at the Beta 2 release, **B-076**, Fixed by the owner's scoped fix, **B-077**, a test race, Open for Beta 3, **B-078**, stale window tests, Fixed, **B-079**, the Linux CI time limit, Fixed by the owner's decision, **B-080**, a live-server test, and **B-081**, a window-test intermittent, Open for Beta 3: 89 entries); B-074 gained Phase 4 evidence (not reproduced in two full runs, see its entry) and stays Investigating. No other status changed: Phase 4 changed no product behaviour. The table below is as of Phase 3's closure.

**The CachyOS final audit (2026-11-24, the owner's brief):** of these, only B-082, B-083 and B-087 are bug fixes; F-P1 (the sidebar shrink), B-085 (the keyboard redesign) and B-086 (the PIN pad) are features and redesigns of the kind Beta 2's freeze sends to Beta 3, done on the brief and for the owner to place in a release (the ledger's "What kind of change each is"). nine entries added, which makes **98**: B-082, B-083, B-085, B-086, B-087 **Fixed**; B-084 **Fixed** (one window on Linux; the owner's check pending); B-088 **Blocked** (no device); B-089 **Open** (test reliability, pre-existing); B-090 **Open** (pre-existing, reproduced on the baseline). F-P1 Not Started → **Fixed**. The session's own record is [CACHYOS-FINAL-AUDIT-LEDGER.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).

**The Windows acceptance audit (2026-11-24) and the owner's final CachyOS session (2026-11-25):** thirteen entries added, which makes **111** (B-001 to B-103, F-001 to F-005, F-P1 to F-P4). Fixed on the review branch `cachyos-final-audit`: B-091 (a regression the branch introduced, Start on Quick View), B-092 (Linux fallback window tests: test synchronisation, plus a one-frame production lag), B-093 and B-097 (test fixes), B-099 (the integrated renderer's context replacement), B-102 (Reflux keeps its own Linux desktop entry, a feature by the owner's choice); B-098 **Resolved** by the owner's decision. Open: B-094 (Fire TV, unattributed), B-095 (emulator data, pre-existing), B-096 (Android accessibility, pre-existing), B-100 (fallback square corners, pre-existing), B-101 (not reproduced), B-103 (the owner's decision). None of the review branch's fixes is in a released build; `main` is Beta 2 as released (`1d65dcf`). Where each belongs: [Review-branch work and its release placement](#review-branch-work-and-its-release-placement-2026-11-25).

**The Ubuntu validation and the Beta 3 integration (2026-11-26):** two entries added, which makes **113** (B-001 to B-105, F-001 to F-005, F-P1 to F-P4): B-104 (Linux integrated player decodes on the NVIDIA GPU; Open, cause established, fix proposed) and B-105 (a Windows CI test race; Fixed, test only).

**The CI performance work (2026-11-26):** one entry added, which makes **114** (B-001 to B-106, F-001 to F-005, F-P1 to F-P4): B-106 (`AppState`'s start-up coroutines and construction order; a test race, Investigating).

**The attribution cleanup and the testing handoff (2026-11-27):** one entry added, which makes **115** (B-001 to B-107, F-001 to F-005, F-P1 to F-P4): B-107 (`SilentSourceTest`, an intermittent window test, Open).

**At Phase 3's formal closure (2026-11-20; the owner accepted and closed Phase 3).** Reconciled entry by entry against the code, the commits, VERIFICATION.md, and the owner's confirmations. All 82 entries are B-001 to B-074, F-001 to F-005, F-P1 to F-P4 (F-P1 and F-P2 share one entry, counted once):

| Status | Count | Entries |
| --- | --- | --- |
| Verified | 11 | B-001, B-033 (Phase 1); B-016, B-017, B-029, B-030, B-042, F-P3 (Phase 3, physical); B-071, B-072, B-073 (the owner's manual test, closed) |
| Fixed | 56 | Phases 1 and 2 as below; Phase 3: B-014, B-028, B-041, B-045, B-062, F-P4, B-063 to B-070. Each entry names what was and was not checked |
| Investigating | 5 | B-006, B-022 (carried); B-044, B-074 (test reliability, Beta 3); B-061 (crash, Beta 3 candidate) |
| In Progress | 1 | F-004: foundation and validation done, nothing can be sent; a provider is the owner's later choice |
| Deferred | 2 | F-003 (future version, no release assigned); B-056 (a later beta) |
| Not Started | 5 | B-027, B-038, B-040 (V1.1 candidates, researched); F-005, F-P1 (unassigned) |
| Not Reproduced | 2 | B-015, B-026 |

From here on, new findings go to the [Beta 3 backlog](#beta-3-backlog-from-phase-3s-closure-2026-11-20).

**Earlier summary (as of 2026-11-19, kept as history).** Counts were reconciled against the code, the commits, and VERIFICATION.md.

| | Count |
| --- | --- |
| Original bugs and product issues (B-001 to B-042) | **42** |
| Original feature findings (F-001 to F-005) | **5** |
| Registered proposals outside the original findings (F-P1, F-P2) | 2 |
| Newly discovered issues (B-043 to B-045) | 3 |
| Findings added by the owner's Phase 2 brief (B-046 to B-049; the brief's B-043 to B-046, renumbered) | 4 |
| Registered proposals for Phase 3 (F-P3 Media Quick View, F-P4 Adaptive Virtual Keyboard) | 2 |
| Found in Phase 2's verification and closing walks (B-050 to B-060; B-051 to B-053 and B-055 from the owner's follow-up, B-057 from the owner's steer) | 11 |

Status of the 47 original findings:

| Status | Count | Issues |
| --- | --- | --- |
| Not Started | 12 | B-014, B-016, B-017, B-027 to B-030, B-038, B-040, B-042; F-003, F-005 |
| Investigating | 3 | B-006, B-022, B-041 |
| In Progress | 1 | F-004 (Phase 1 foundation implemented; Phase 2 provider evaluation; Phase 3 validation to come) |
| Fixed | 27 | Phase 1: B-003, B-005, B-018, B-024, B-031. Phase 2: B-002, B-004, B-007 to B-013, B-019 to B-021, B-023, B-025, B-032, B-034 to B-037, B-039; F-001, F-002 (each lacks a required check: see its entry) |
| Verified | 2 | B-001, B-033 (owner acceptance still pending, as for every issue) |
| Blocked | 0 | |
| Deferred | 0 | |
| Not Reproduced | 2 | B-015, B-026 |

Newly discovered: B-043 Fixed; B-044 Investigating; B-045 Not Started. Added by the owner's Phase 2 brief: B-046, B-047, B-048, B-049 Fixed. Found in Phase 2's verification: B-050 (controller reconnect crash), B-054 (Reflux keyboard cursor) Fixed. The owner's Phase 2 follow-up: B-051, B-052, B-053 Fixed; B-055 (hints) Fixed; B-056 (blank on closing the mini-player) accepted as a known minor issue by the owner's decision (2026-11-20). The owner's Search steer: B-057 Fixed. Found in Phase 2's closing walks (2026-11-20): B-058 (Linux Wayland video over the controls; older than Phase 2), B-059 (Search tab and Backspace), B-060 (in-place panels and focus) Fixed. F-P2 (Y toggles the sidebar): Fixed, placed in Phase 2 by the owner on the Windows walk. F-P1, F-P3: Not Started. F-P4 (Adaptive Virtual Keyboard, Phase 3): Not Started, researched and planned (2026-11-20).

| Phase | Items | Fixed | Investigating / In Progress | Not Reproduced | Not Started | Verified | Owner acceptance |
| --- | --- | --- | --- | --- | --- | --- | --- |
| **1** | 11 (9 bugs, F-004 foundation, B-041 baseline) | 5 | 3 (B-006, B-041, F-004) | 1 (B-026) | 0 | 2 | **Pending**: exit criteria met (BETA-2.md); the owner's own checks and acceptance remain |
| **2** | 23 issues in 19 steps, and B-046 to B-049 | 25 (incl. B-046 to B-049; B-002 aside) | 1 (B-002) | 1 (B-015) | 0 | 0 | **Pending**: implemented and tested; device, controller and owner checks named in each entry |
| **3** | 8 issues + 2 checkpoints (B-041 final, F-004 final) | 0 | 0 | 0 | 8 | 0 | Not started |
| Unassigned / pending | B-016, B-017, B-022, B-042, F-005 (and F-P1, F-P2) | 0 | 1 (B-022, measured under B-041) | 0 | 6 | 0 | Owner decisions needed |

**Phase 3 (2026-11-20): accepted and formally closed by the owner** (BETA-2.md, "Phase 3 closure"); the paragraph that follows is as it stood before the closure. Fixed in Phase 3: B-014, B-016, B-017, B-028, B-029, B-030, B-042, B-045, B-062 (new), F-P3, F-P4. Investigating: B-022 (measured), F-003 (feasibility shown, not shipped), B-061 (new, a crash in the owner's build). B-041 and F-004 have their second checkpoints recorded. B-027, B-038 and B-040 are V1.1 candidates, researched and not implemented. The counts below are as of 2026-11-19 and predate Phase 3.

**Phase 1 was accepted by the owner (2026-11-19). Phase 2 was accepted and closed by the owner (2026-11-20)** (PHASE-2-PLAN.md, "Closure"; VERIFICATION.md, "Phase 2: closing walks and closure"; DECISIONS.md, 2026-11-20). Its accepted limitations: B-056 deferred as a known minor issue; DualSense not applicable; Linux verified in a VM; the Linux controller covered by automated tests; the Phone 2a Search walk completed on the emulator. Phase 3 has not started. Beta 2 is not cut.

## Phase overview

Scope, order, dependencies, exit criteria, and the gate: [BETA-2.md](history/BETA-2.md#the-three-phases). Status here.

**Phase 1: reliability, security, data integrity, foundational investigations**

| # | Issue | Status |
| --- | --- | --- |
| 1 | [B-018](#b-018) Profile deletion authorization | Fixed |
| 2 | [B-031](#b-031) Linux libmpv locale/init | Fixed (VM desktop session and containers; physical Linux pending) |
| 3 | [B-001](#b-001) Playback lifecycle/frozen frame | Verified (physical devices, server source included) |
| 4 | [B-026](#b-026) Windows process shutdown | Not Reproduced (including closing during playback) |
| 5 | [B-003](#b-003) Multiple Jellyfin endpoints | Fixed (live server pending) |
| 6 | [B-033](#b-033) Orphaned favourites | Verified (phone and tablet walks) |
| 7 | [B-024](#b-024) Resolution/HDR metadata | Fixed (Windows walk pending) |
| 8 | [B-005](#b-005) Scan status UI | Fixed (phone, tablet walked; TV on the emulator; Fire TV pending) |
| 9 | [B-006](#b-006) Metadata/search latency | Investigating (local search part fixed) |
| 10 | [F-004](#f-004) Analytics architecture, schema, privacy, consent | In Progress (foundation implemented; nothing transmitted) |
| 11 | [B-041](#b-041) Performance baseline | Investigating (baseline recorded on all six platforms; gaps named) |

**Phase 2: controller, focus, interaction, input, and haptics**

| # | Issue | Status |
| --- | --- | --- |
| 1 | [B-025](#b-025) Shared whole-app controller/focus architecture | Fixed |
| 2 | [B-008](#b-008) Focus recovery after Home | Fixed |
| 3 | [B-007](#b-007) See All and row navigation | Fixed |
| 4 | [B-004](#b-004) Source configuration input | Fixed (TV emulator walked; Fire TV pending) |
| 5 | [B-019](#b-019), [B-020](#b-020), [B-021](#b-021) Backspace and shortcut handling | Fixed |
| 6 | [B-023](#b-023) Reflux on-screen keyboard | Fixed (TV emulator walked) |
| 7 | [B-011](#b-011) Controller-only search | Fixed |
| 8 | [B-039](#b-039), [B-012](#b-012) Controller mapping review | Fixed (X reserved for Phase 3's Quick View) |
| 9 | [F-002](#f-002) Controller rumble | Fixed (physical controller pending) |
| 10 | [F-001](#f-001) Interface haptics | Fixed (felt on a device pending) |
| 11 | [B-036](#b-036) Mobile search/keyboard navigation | Fixed (Phone 2a walked; tablet emulator) |
| 12 | [B-034](#b-034) Mobile search placeholder | Fixed (Phone 2a walked) |
| 13 | [B-035](#b-035) Mobile search chips | Fixed (Phone 2a walked) |
| 14 | [B-037](#b-037) Search empty state | Fixed (Phone 2a and TV emulator) |
| 15 | [B-010](#b-010) Search suggestion focus/clipping | Fixed |
| 16 | [B-009](#b-009), [B-032](#b-032) Focus outlines and poster indicators | Fixed |
| 17 | [B-002](#b-002) Multi-monitor playback controls | Fixed (reproduced and walked on the owner's two monitors) |
| 18 | [B-015](#b-015) Poster alignment | Not Reproduced |
| 19 | [B-013](#b-013) Home hero restoration | Fixed |
| + | [B-046](#b-046) Redundant Profile button on Profiles | Fixed (Phone 2a walked) |
| + | [B-047](#b-047) Unexplained dot beside the Profile button | Fixed (marks made meaningful; owner to confirm which dot) |
| + | [B-048](#b-048) Pull-to-refresh | Fixed (Phone 2a walked; tablet emulator) |
| + | [B-049](#b-049) Authorised PIN removal | Fixed |
| + | Forgot PIN (owner's decision) | Implemented (Android system authentication; Keep/Reset elsewhere) |
| + | [B-050](#b-050) Controller reconnect crash (Windows) | Fixed (walked; a DualSense hot-plug not applicable: the owner has no DualSense) |
| + | [B-054](#b-054) Reflux keyboard cursor and held erase | Fixed (walked) |
| + | [F-P2](#f-p1-and-f-p2) Y toggles the sidebar (owner's decision) | Fixed (walked) |
| + | [B-051](#b-051) Mouse keyboard in Search (W, L) | Fixed (Windows walked; Linux VM pending) |
| + | [B-052](#b-052) Close the mini-player: RT or hold B | Fixed (Windows walked) |
| + | [B-053](#b-053) Details opens on Play | Fixed (Windows and Fire TV walked) |
| + | [B-055](#b-055) Controller hints: LT, shapes, motion | Fixed (Windows walked) |
| + | [B-056](#b-056) Blank on closing the mini-player | Deferred: accepted as a known minor issue (owner's decision; a later beta) |
| + | [B-057](#b-057) Search redesign | Fixed (automated; Phone 2a physical, phone and Google TV emulators, Linux VM) |
| + | [B-058](#b-058) Linux on Wayland: the video covered the player's controls | Fixed (Linux VM walked; physical Linux desktop pending, the owner's) |
| + | [B-059](#b-059) A clicked Search tab took the typing from the field | Fixed (Linux VM walked; automated) |
| + | [B-060](#b-060) Panels opened in place lost focus, and Back skipped them | Fixed (Google TV emulator walked by hand; automated) |
| — | [B-042](#b-042) Controller focus and mouse hover conflict | Moved to Phase 3 by the owner's work order (2026-11-20) and Fixed there |

**Phase 3: media experience, discovery, Trickplay, and final performance** (the owner's Phase 3 work order, 2026-11-20, which set this scope)

| # | Issue | Status |
| --- | --- | --- |
| 1 | [B-016](#b-016) Open the last-used profile | Verified (Pad 7 and Fire TV physical; emulators) |
| 2 | [B-017](#b-017) Switch profile and Log out | Verified (Pad 7 physical; the owner's Windows walk) |
| 3 | Bug sweep, with [B-042](#b-042) | B-042 **Verified** (the owner's physical walk); B-045 Fixed; B-062 found and Fixed; B-061 registered (Investigating, Beta 3 candidate); B-044 cause found (carried) |
| 4 | [B-030](#b-030) Trickplay previews | Verified (the owner's Windows walk; Jellyfin live; Plex against the format only) |
| 5 | [B-029](#b-029) Right-stick Trickplay navigation | Verified (the owner's physical controller on Windows) |
| 6 | [F-P3](#f-p3) Media Quick View | Verified (Pad 7, Fire TV, the owner's Windows walk) |
| 7 | [B-014](#b-014) Featured hero | Fixed (automated; rendered) |
| 8 | [B-028](#b-028) Media atmosphere | Fixed (automated with a perceptibility threshold; rendered) |
| 9 | [F-P4](#f-p4) Adaptive Virtual Keyboard | Fixed (automated; Fire TV physical and Google TV emulator grid walks; desktop renders) |
| 10 | [F-003](#f-003) Video-synchronised haptics | **Deferred** (owner, 2026-11-20): a future experimental feature, no release assigned; feasibility findings kept |
| 11 | [B-041](#b-041) Final performance comparison | Fixed: both checkpoints recorded, no regression where comparable; gaps named |
| 12 | [B-022](#b-022) Windows start-up | Investigating (measured with a breakdown; no optimisation justified yet) |
| 13 | [F-004](#f-004) Final analytics validation | Checkpoint 2 validated (nothing can be sent; network checked) |
| — | [B-027](#b-027), [B-038](#b-038), [B-040](#b-040) | **V1.1 candidates** (the work order): researched ([V1.1-LIBRARY-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/research/V1.1-LIBRARY-RESEARCH.md)), not implemented |
| + | Final validation: [B-063](#b-063) Linux display scale | Fixed (Ubuntu VM only; physical Linux and the Surface not tested: accepted limitation) |
| + | [B-064](#b-064), [B-065](#b-065) The keyboard following the mouse; Tab, ⌫, spacebar | Fixed (in the accepted build) |
| + | [B-066](#b-066) Profile management | Fixed (in the accepted build) |
| + | [B-067](#b-067), [B-068](#b-068) LT hides every hint; RS back to the full player | Fixed (in the accepted build) |
| + | [B-069](#b-069) Quick View look; the Trickplay hint removed | Fixed (in the accepted build) |
| + | [B-070](#b-070) Steam artwork | Fixed (files only; never applied in Steam: accepted limitation) |
| + | [B-071](#b-071), [B-072](#b-072), [B-073](#b-073) The empty hint bar; Right from the sidebar into Home; row arrows | **Verified by the owner** (manual test of the rebuilt app) and closed |
| ✓ | **Phase 3** | **Accepted and formally closed by the owner, 2026-11-20** ([BETA-2.md, "Phase 3 closure"](history/BETA-2.md#phase-3-media-experience)) |

**Unassigned or pending:** [F-005](#f-005), [F-P1 and F-P2](#f-p1-and-f-p2) (F-P2 done in Phase 2). After the closure: the [Beta 3 backlog](#beta-3-backlog-from-phase-3s-closure-2026-11-20) (B-061, B-074, B-044, B-056, F-003). See [owner decisions](#unassigned-issues-and-unresolved-owner-decisions).

## Issues: bugs and product issues (B-001 to B-042)

Each entry: the header facts, the original report (the master tracker prompt's text, then the findings document's where it adds detail), reproduction, expected and actual behaviour, acceptance criteria, and the work record. Platforms: **P** Android phone, **T** Android tablet, **TV** Android TV / Google TV, **F** Fire TV, **W** Windows, **L** Linux. Components named as "likely" are a reading of the code's layout, not a confirmed location.

<a id="b-001"></a>
### B-001: Video frame stuck while audio continues

- **Category:** Bug (playback) · **Priority:** High, provisional · **Platforms:** P T TV F (Android)
- **Components:** `android:app` (`MainActivity.VideoLayer`, the `SurfaceView` host), `ui` (`AppState.play` / `finishPlayback` / `createPlayer`), the Media3 engine adapter
- **Phase:** 1, step 3 · **Status:** Verified (physical devices; Google TV on the emulator; owner acceptance pending) · **Last updated:** 2026-11-19
- **Related:** the M10 surface-continuity contract (one surface per playback across full player, dock, PiP)

**Original description.** Opening another movie or episode can leave the previous media's final frame on screen while the new media's audio and playback time continue. *Investigate:* player lifecycle, media transitions, surface attachment/detachment, playback state reset, asynchronous races, and rendering state.

**Findings document.** On two occasions, opening another movie or episode left the previous video's final frame visible while new audio and playback time continued. Investigate: player reuse/release lifecycle, decoder/surface attachment, asynchronous transitions and race conditions.

**Steps to reproduce.** Reported: play a film, then open another (twice, intermittently). Confirmed by test: play film A, leave it to the mini-player, then start film B; B's audio and clock run over A's last frame (`SurfaceHandoverOnDeviceTest`, the mini-player case, on the old code).

**Expected behaviour.** When new media starts, its video surface shows the new content; the previous media's frame never remains frozen as the new playback's picture.

**Actual behaviour (before the fix).** The new engine was never attached to the surface when it was created in the same frame as the old one's release; the surface kept the old buffer.

**Acceptance criteria.** The new item is never shown over the previous frame; transitions (close then play, natural end, stop, mini-player, rapid changes) are correct; the new item's first frame renders on hardware; M10 continuity still holds; different source types.

**Work record**

- **Investigation findings:** `VideoLayer` attached the engine only in `AndroidView.factory`, which runs once per composition node. `AppState.play` → `finishPlayback()` → `createPlayer()` ran back to back; with no frame composed between them the node survived and engine B was never attached. Timing-dependent, hence intermittent.
- **Root cause:** established (the new test fails on the old code in the mini-player case and passes with the fix).
- **Implementation:** the surface is keyed on the engine (`key(player)`: a new engine gets a new `SurfaceView`, with nothing of A's buffer or fixed size), and attachment is a `DisposableEffect(player, view)`, not the factory alone. One engine still keeps one surface across full player, dock and PiP. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** new `SurfaceHandoverOnDeviceTest` (red and blue generated films, colour read off the surface with `PixelCopy`; five cases: mini-player to another film, close then play and reopen, end then another, stop then another, five changes in a row). Closeout (2026-11-19): a sixth case, `fromAFolderToAServerAndBack`: a folder film, then a film streamed over HTTP from a WebDAV share on the device's loopback (`LoopbackFileShare`, byte ranges, the media framework's own HTTP stack), then the folder film again; the share sees only reading methods.
- **Automated verification:** the instrumented tests below; full `./gradlew check` on Windows for the JVM modules.
- **Emulator verification:** Google TV emulator (`Reflux_TV`): 4/4 + 1 skipped (no mini-player on TV). Closeout: 5 + 1 skipped, the server-source case included.
- **Physical/device verification:** old code on the Pad 7: 4 passed, mini-player case **failed** (the reproduction). Fixed code: Pad 7 5/5, Phone 2a 5/5, Fire TV Stick 4K Plus 4/4 + 1 skipped. Closeout run (2026-11-19, commit `556887b` plus the new tests): the whole class with the server case, Phone 2a 6/6 and Pad 7 6/6.
- **Regression testing:** unchanged and passing: `SurfaceContinuityOnDeviceTest` 2/2 (Pad 7, Phone 2a, Fire TV, emulator); `PlayerAccessibilityOnDeviceTest` 1/1 (Pad 7, Phone 2a); `ActivityRecreationOnDeviceTest` 1/1 (all four); `TelevisionOnDeviceTest` 2/2 (Fire TV, emulator); `PlaybackOnDeviceTest` 4 + 2 skipped (both handhelds).
- **Evidence:** VERIFICATION.md, "Phase 1", B-001. Debug build `dev.rsxdevelops.reflux.debug`, installed beside the store build.
- **Outstanding work:** owner acceptance. The server-source case ran on the two handhelds, not on the Fire TV or the TV emulator (the reported scenarios did). A Jellyfin or Plex server source specifically was not tried (none is reachable); the share exercises the same streamed path through the media framework. *(Status history: "Verified on physical device" in BETA-2.md; Fixed when this tracker was made, for want of the source-type case; Verified at Phase 1 closeout once that case passed.)*

<a id="b-002"></a>
### B-002: Playback controls disappear or misrender after moving windows between monitors

- **Category:** Bug (desktop UI/playback) · **Priority:** Medium · **Platforms:** W
- **Components (likely):** `desktop:app` window handling; `ui` (`PlayerControls`, `PlayerOverlay`, `MiniPlayer`, `VideoStage`); the libmpv video surface (`playback:mpv`)
- **Phase:** 2, step 17 · **Status:** Fixed (reproduced, fixed and walked on the owner's two monitors, Windows, physical) · **Last updated:** 2026-11-19
- **Related:** B-025 (shared layout and focus); B-041 (window sizes and densities)

**Original description.** Playback controls become mispositioned, disappear, or render incorrectly when the application window is moved between monitors. Mini-player expansion can reproduce or contribute to the issue. *Investigate:* monitor DPI, display scaling, Compose layout sizing, window changes, player surface dimensions, overlays, and mini-player transitions. *Expected:* playback controls and player UI remain correctly positioned and functional across monitor changes and display scaling configurations.

**Findings document.** Moving the window between monitors causes controls to disappear or render incorrectly. Expanding the mini-player can reproduce it. Investigate: per-monitor DPI, Compose sizing and surface recreation.

**Steps to reproduce.** Reported: play on Windows and move the window to another monitor (whether the monitors' scaling differs is not stated), or expand the mini-player. Not yet reproduced by Reflux.

**Expected behaviour.** Controls and player UI positioned and working across monitor changes and scaling.

**Actual behaviour.** Controls mispositioned, missing, or misrendered (reported).

**Acceptance criteria.** Controls correct after moving between monitors of equal and different scaling, while playing, paused, in the mini-player, and on expanding it; a Windows walk on two monitors.

**Work record**

- **Environment found:** the owner's Windows machine has two monitors at different scaling (125% and 150%: `GetDpiForWindow` 120 and 144).
- **Code:** the player's controls are a separate transparent `ComposeDialog` owned by the main window (`VideoOverlay`), placed over the video's `Canvas` by `setBounds` from the anchor's `locationOnScreen` on every move, resize, show and hide of the window or its ancestors.
- **Reproduction attempt (2026-11-19):** a script played a film in the packaged app and moved the window between the monitors with `SetWindowPos`.
  - **Stopped** after one run: it found the owner was using the machine, and its keystrokes to start playback went to the foreground window instead.
  - Its window measurements stand: the main window went 1280 × 800 → 1536 × 960 on the 150% monitor → 1067 × 667 back on the 125% one. The window does not come back to its size, so per-monitor DPI handling is in play.
  - The controls window was not visible in any reading, because playback had not started.
  - The screenshots were deleted (they showed the owner's screens).
- **Hypotheses, not yet confirmed:**
  - the owned dialog keeps the old monitor's `GraphicsConfiguration` and scale after the owner changes screens, so its user-space bounds map to the wrong device pixels;
  - its Compose layer keeps the old density.
- **Reproduction (2026-11-19, the owner's go-ahead, the machine free).** A new driver replaced the first script:
  - it sends input only after checking that the foreground window belongs to the Reflux test process, raising it without sending keys to anything else, and aborts otherwise (it refused once, correctly);
  - it moves the pointer only where Reflux's own window is under it;
  - it captures only Reflux's own windows (PrintWindow), never the screen;
  - the test library holds only test films.
  - **Found:** on the 150% monitor the controls window was 1010 × 1044 device pixels over a 1514 × 1566 picture: its size had not been scaled. The title, transport and close button fell outside it; only the minimise chevron showed. This held after a fresh start of playback on that monitor and after a real title-bar drag.
- **Cause (narrowed, not fully root-caused inside the JDK).**
  - Reflux's own record (and the toolkit's) of both windows was right (traced in place); only the native size was wrong.
  - A plain Swing owned dialog on JDK 21 was sized right; Compose's own transparent `ComposeDialog` reproduced the fault outside Reflux, and an opaque one did not.
  - Compose makes a transparent window on Windows with Direct3D a toolkit-translucent window, and with Java2D's own Direct3D pipeline off (`-Dsun.java2d.d3d=false`) it was sized right.
  - Rejected on the way: reshaping the dialog after a screen change (cured plain Swing, not Compose), and snapping its native bounds to the surface (undone again about 150 ms later).
- **Fix.** `prepareToolkit()` turns Java2D's Direct3D pipeline off on Windows before the toolkit starts (an explicit `-Dsun.java2d.d3d` is kept). `HiddenCursor` is made lazily, because making it started the toolkit before `main`. Compose draws through Skia's own Direct3D, so nothing Reflux shows is drawn differently.
- **Tests:** `ToolkitPreparationTest` (3).
- **Walk (Windows, physical, two monitors, 125% and 150%):**
  - playing, then title-bar drags each way and back: controls window = picture each time (1515 × 906 over 1514 × 904 at 150%; 1264 × 755 over 1262 × 753 at 125%);
  - programmatic moves: 1515 × 1566 over 1514 × 1566;
  - paused; the mini-player on each monitor (its controls window over the docked picture); expanding it on the 150% monitor; maximised there (2562 × 1494 over 2560 × 1494);
  - captures looked at: the full controls on each.
  - **Control run:** the same build with `-Dsun.java2d.d3d=true` brought the fault back on a real drag (1010 × 604 over 1514 × 904).
- **Noted, not a bug:** the main window's height grew on the *programmatic* moves (an artefact of `SetWindowPos` with a fixed size); on real drags it kept its size.
- **Outstanding:** owner acceptance.
<a id="b-003"></a>
### B-003: Multiple Jellyfin addresses overwrite each other

- **Category:** Bug (source connectivity/data configuration) · **Priority:** Medium · **Platforms:** reported P T; the code path is shared by every platform
- **Components:** `sources:jellyfin` (config `alt=`, `JellyfinApi`); `core` (`EndpointSelector`); `desktop:engine` / `library` (`SourceConnections`, `SourceConnector.combine`); `ui` (Sources address list)
- **Phase:** 1, step 5 · **Status:** Fixed · **Last updated:** 2026-11-29
- **Related:** B-027 (one server's several *libraries*; a different problem from one server's several *addresses*)

**Original description.** Adding a Tailscale address to a Jellyfin server can overwrite the previously configured LAN address. A logical Jellyfin server may have more than one reachable endpoint. *Expected:* support multiple connection endpoints for the same logical server; prefer the LAN endpoint when appropriate, fall back to other available endpoints, and avoid treating each address as a separate server unnecessarily. *Investigate:* server identity, endpoint storage, endpoint selection, availability checks, connection fallback, and source configuration.

**Findings document.** Adding a Tailscale endpoint overwrites the existing LAN endpoint. Expected: one logical server with multiple endpoints, LAN preferred and Tailscale fallback. Investigate: server identity, endpoint storage, deduplication and failover.

**Steps to reproduce.** Add a Jellyfin server at its LAN address; add the same server again at its Tailscale address in the same profile. Before the fix the second address replaced the first and signed the LAN session out.

**Expected behaviour.** One source with every address; LAN preferred; fallback when an address does not answer; back to the LAN when it returns.

**Actual behaviour (before the fix).** Same server ID + user ID ⇒ same `SourceId` ⇒ the `existing` branch replaced the config (one `serverUrl`), re-pointed `endpoint_id`, and signed the LAN session out.

**Acceptance criteria.** One source, several addresses; LAN preferred; fallback; recovery; survives restart; one address removable (never the last); other profiles unaffected; an old single-address connection reads unchanged.

**Work record**

- **Investigation findings:** identity and library survived; only the address was lost. Version locators carry no host, so the base URL can change; Jellyfin tokens are not bound to the Host header.
- **Root cause:** established in code (above).
- **Implementation:** the ordered addresses live in the sealed connection (Jellyfin `alt=`; no SQL migration; an old connection reads as one address). `EndpointSelector` (core, pure): home network first, then overlay networks (Tailscale), then the rest, in the order added; sticky to the address that last answered; fails over only when an address does not answer at all (never on an HTTP status); re-tries preferred addresses at most once a minute. A second sign-in to an account already in the profile is combined (`SourceConnector.combine`): the new token kept, the old session ended, every address kept. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** `EndpointSelectorTest` (4, new); `JellyfinEndpointsTest` (7, new); `JellyfinEndpointsLibraryTest` (4, new).
- **Automated verification:** `:core:jvmTest --tests EndpointSelectorTest` 4/4; `:sources:jellyfin:jvmTest` all passed (63 existing + 7 new); `:desktop:engine:test --tests JellyfinEndpointsLibraryTest` 4/4 (real library and connections, fake servers). Windows.
- **Physical/device verification:** none. No live Jellyfin server at two addresses was available.
- **Regression testing:** full `./gradlew check` (Windows) passed with these tests included.
- **Evidence:** VERIFICATION.md, "Phase 1", B-003 (with the owner's procedure).
- **Outstanding work:** a live server at a real LAN and Tailscale address (owner procedure in VERIFICATION.md); a device walk of Sources' address list; owner acceptance.
- **Beta 3 Phase 1 (2026-11-29):** verified through B2-016's tests and live engine starts at one address; `EndpointSelector` unchanged. Two real addresses: still the owner's.

<a id="b-004"></a>
### B-004: Source configuration/controller input is unreliable

- **Category:** Bug (controller/input UX) · **Priority:** Medium · **Platforms:** TV (controller)
- **Components (likely):** `ui` (`SourcesScreen`, `TextInput`, `Focus`); `android:app` (input method)
- **Phase:** 2, step 4 · **Status:** Fixed (automated; TV emulator walk below) · **Last updated:** 2026-11-19
- **Related:** B-023, B-025, B-011, B-019 to B-021

**Original description.** Address entry and source configuration using a controller is unreliable. The address field can lose its keyboard, and pressing A may not reliably reopen it. Navigation behaviour is inconsistent. *Expected:* all source configuration actions must be accessible and predictable with a controller, including focusing fields, opening text input, entering/editing an address, and completing configuration. *Investigate:* focus management, text input lifecycle, controller action dispatch, and keyboard interactions.

**Findings document.** Address field opens the keyboard and then loses it. Pressing A/select again does not reliably reopen it. Source setup navigation is inconsistent. Investigate: focus management, keyboard activation and input-method lifecycle.

**Steps to reproduce.** Reported: on Android TV with a controller, add a source, focus the address field, press A (the keyboard opens, then closes); press A again (it does not reliably reopen). Not yet reproduced by Reflux.

**Expected behaviour.** Every source-setup action reachable and predictable with a controller; the keyboard opens on A and reopens reliably; text kept.

**Actual behaviour.** Keyboard lost; A does not reliably reopen it; inconsistent navigation (reported).

**Acceptance criteria.** Source setup completed end to end with a controller only on Android TV (emulator), Fire TV (physical), and Windows with a controller; text never lost on dismissing and reopening.

**Work record**

- **Cause:**
  - On a television, `keyboardByRemote` hid the system keyboard while focus arrived and asked for it on OK's release. A keyboard that dismissed itself (its own Next, Back, Fire TV's quirks) left OK depending on the field still having focus and the IME answering `show()`.
  - On a desktop or a tablet with a controller, confirm on a field did nothing: a field was not a focused control.
- **Fix:**
  - With a controller or a remote, every field uses the Reflux keyboard (B-023) on every form factor, television included, and the system keyboard is kept away under directional input.
  - OK (on release) or confirm opens it; B or Back closes it with the text kept; Done goes on to the next field, or connects from the last (`SourcesScreen`'s `onDone`).
- **Tests:** `KeyboardTest.aRemoteOpensTheRefluxKeyboardWhenOkIsLetGoAndNeverTheSystems`; `InteractionContractTest.aRemoteOpensTheRefluxKeyboardOnATelevisionAndBackPutsItAway`.
- **Outstanding:** Fire TV (physical; not connected); owner acceptance.
<a id="b-005"></a>
### B-005: Scan status toast overlaps interface

- **Category:** Bug (UX) · **Priority:** Low to Medium · **Platforms:** reported P T; layouts also checked at desktop and TV sizes
- **Components:** `ui` (`CompactNavigation`, the activity indicator, `PageBar`)
- **Phase:** 1, step 8 · **Status:** Fixed · **Last updated:** 2026-11-19
- **Related:** B-032 (another indicator collision)

**Original description.** The "Finding titles and details" scan status/toast overlaps existing interface elements such as the search field, posters, and headers. *Expected:* scan status should be presented without obstructing important content or controls, with an appropriate placement and adaptive treatment across screen sizes.

**Findings document.** "Finding titles and details" overlaps search, poster rows and headers. Evidence: multiple screenshots supplied. Investigate: placement, duration, responsive behaviour and component lifecycle.

**Steps to reproduce.** On a phone, start a library scan: the indicator's words grow leftwards over the section heading, and on Search over the field.

**Expected behaviour.** Never covers search, headers, navigation, rows, or player controls, on any form factor.

**Actual behaviour (before the fix).** On phones (`BOTTOM_BAR`) the floating row's text grew over the heading and Search's field; on TV (`TV_RAIL`) within the page bar.

**Acceptance criteria.** No overlap at phone, tablet, desktop, small-window and TV sizes, with Search open, long source names, and a docked player; device walks on phone, tablet and TV.

**Work record**

- **Investigation findings:** desktop and tablet pages reserve a 64 dp bar and did not collide; phones and TVs did.
- **Root cause:** established in code (above).
- **Implementation:** on phones and TVs the sign is a dot in a fixed place (its words for screen readers, and in full on Sources); on Search's row it steps aside as the profile entry does; beside a rail or sidebar the words stay in their own bar, cut short. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** new `ActivityIndicatorLayoutTest` (the sign's bounds against every heading and text field); at closeout, on-device `PhaseOneWalkOnDeviceTest.theLibrarysSignNeverCoversALabelOrAField`.
- **Automated verification:** 4/4 at phone (412×915: Home, Movies with a very long source name, Search), tablet (1200×800), desktop (1440×900), small window (960×640) and television sizes. Its first run found a second overlap (the dot over the phone's Search field: x 372–396 against the field's 68–388), since fixed.
- **Physical/device verification (Phase 1 closeout, 2026-11-19):** Home, Movies and Search opened in turn while 400 new files were scanned for each; whenever the sign was on screen, its bounds were checked against every other visible label and text field through the accessibility tree. **Phone 2a:** Home and Movies, sign seen and clear; Search, no sign (on a phone's Search it steps aside, by design). **Pad 7:** all three seen and clear. Screenshots looked at (phone Movies: the dot beside the profile button, the heading clear; tablet Search: "Scanning Walk library" in its own bar above the field).
- **Emulator verification:** Google TV emulator: all three pages, sign seen and clear (its screenshot was taken just after the sign went, so the bounds check is the evidence there).
- **Regression testing:** full `./gradlew check` passed with it.
- **Evidence:** VERIFICATION.md, "Phase 1", B-005, and "Phase 1 closeout walks".
- **Outstanding work:** a Fire TV walk (the matrix asks for it; the Fire TV was not connected); owner acceptance.

<a id="b-006"></a>
### B-006: Metadata and search latency

- **Category:** Performance (investigation) · **Priority:** Low to Medium · **Platforms:** reported P and W
- **Components:** `library` (`Library.search`, `smartSearch`, listings, availability); `metadata:trakt` (rate limit); `ui` (artwork loading)
- **Phase:** 1, step 9 · **Status:** Investigating (the local search part: Fixed) · **Last updated:** 2026-11-19
- **Related:** B-041 (where the measurements continue); B-022

**Original description.** Metadata loading and search feel slower than expected. The precise provider, operation, and source of latency are not yet established. *Investigate:* network requests, provider response time, caching, artwork loading, database queries, main-thread work, repeated requests, rendering, and loading-state behaviour. *Expected:* identify measured bottlenecks before optimizing; avoid speculative changes that do not address the actual cause.

**Findings document.** Search and movie/show metadata loading feel slow. The exact provider referred to in the original report needs clarification. Investigate: network requests, cache behaviour, artwork loading, database access and main-thread work.

**Steps to reproduce.** None given beyond "feels slow"; measured on a fixture instead (below).

**Expected behaviour.** Bottlenecks measured, then removed where justified; not only a change to perceived loading.

**Actual behaviour.** Local search rebuilt its documents on every keystroke and every library revision (measured; fixed). Metadata for a new library is bounded by Trakt's 500 requests per 5 minutes (a hard ceiling; not measured end to end).

**Acceptance criteria.** Each slow operation in the report identified and measured; justified fixes with before/after numbers; the reported provider identified.

**Work record**

- **Investigation findings:** before, each keystroke and each library revision resolved metadata for every item (about 103 ms: 44 freshly compiled 500-parameter lookups, even with no metadata) and read every row (about 47 ms), then read availability for the whole library to show 50 hits.
- **Root cause:** established for local search and listings; not established for metadata, artwork, or the reported provider.
- **Implementation:** search keeps its documents until the library changes (invalidated by the database's change notifications on every table it is built from); a listing reads availability only for what it shows. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** `SearchPerformanceTest` (fixture; runs with `-Preflux.perf=true`); `SearchFreshnessTest` (3, new).
- **Automated verification:** fixture of 1,000 films and 200 shows × 50 episodes (11,000 playables), JVM, warm, 25 runs each: title prefix median 236 → 13 ms; two words 226 → 16; a miss 157 → 1; an episode's show 225 → 27; smart structured 170 → 99; smart falling back to title 232 → 17. `SearchFreshnessTest` 3/3.
- **Physical/device verification:** none (the fixture was not run on Android).
- **Regression testing:** full `./gradlew check` passed.
- **Evidence:** VERIFICATION.md, "Phase 1", B-006 (table).
- **Outstanding work:** identify the reported provider with the owner and tester; measure Trakt lookups, artwork fetch and decode, episode enrichment, offline behaviour, and the fixture on Android (with B-041).
- **RC 1 Part 1 (2026-12-04):** Carried open (Investigating): provider, artwork and enrichment latency are still unmeasured; destination V1.0's performance check. The local search part stays Fixed ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-007"></a>
### B-007: Home D-pad skips or mishandles "See All"

- **Category:** Bug (controller navigation) · **Priority:** Medium · **Platforms:** W (controller); TV relevance to assess
- **Components (likely):** `ui` (`HomeScreen`, `Focus`)
- **Phase:** 2, step 3 · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-025, B-008, B-013

**Original description.** Home navigation can skip or mishandle "See All" controls. Focus and row-boundary navigation can be inconsistent. *Expected:* predictable focus order across cards, rows, section actions, and adjacent content using D-pad navigation.

**Findings document.** Vertical navigation sometimes skips See All. Moving down from See All can focus the next row's See All instead of its corresponding content. Investigate: focus graph, row boundaries and lazy-list behaviour.

**Steps to reproduce.** Reported: Home on Windows with a controller; move down through the rows; See All is sometimes skipped; down from See All lands on the next row's See All. Not yet reproduced by Reflux.

**Expected behaviour.** Predictable D-pad order across cards, rows, section actions and adjacent content.

**Actual behaviour.** See All skipped; down from See All goes to the next See All (reported).

**Acceptance criteria.** A defined focus order for Home, documented and covered by UI tests; walked with a controller on Windows and on TV.

**Work record**

- **Cause:** See all sat at the right of each row's title, and Compose's beam search governs vertical movement. Moving down card to card never stops on it ("skipped"). Down from See all finds the next row's See all, straight below and nearer than any card.
- **Decision (documented in INPUT_MODEL.md):** See all belongs to its row.
  - Up from any of a row's cards is its See all.
  - Down from See all is back into that row, to the card focus was last on, or the first in view (decided when Down is pressed).
  - Moving down card by card is unchanged.
  - Rows without See all are unchanged.
- **Implementation:** `HomeScreen.RowSection` (`focusProperties` on each card's `up` and on See all's `down`; per-card requesters; no `focusRestorer`, which broke the rail's way back in).
- **Tests:** `HomeFocusTest.seeAllBelongsToItsRow`; `TelevisionTest.theRemoteMovesARowAtATimeAndComesBackToWhereItWas`, updated to the new order (Up from a row's card stops at its See all first).
- **Outstanding:** controller walks on Windows and TV; owner acceptance.
- **Beta 3 Phase 2 (2026-11-30, emulators):** regression walk passed on `Reflux_TV` and the tablet emulators: `GroupBWalkOnDeviceTest` (Home and Movies down, right and up by a remote and a controller) and `onATelevisionAControllerBrowses...`. Status unchanged; a controller in a hand is the owner's.

<a id="b-008"></a>
### B-008: Returning Home leaves controller navigation stuck

- **Category:** Bug (controller navigation) · **Priority:** Medium · **Platforms:** W (controller)
- **Components (likely):** `ui` (`HomeScreen`, `Navigator`, `Focus`, lazy-list state)
- **Phase:** 2, step 2 · **Status:** Fixed (automated; root causes reproduced) · **Last updated:** 2026-11-19
- **Related:** B-025, B-007, B-013

**Original description.** Navigating Home → Movies → Home can leave focus, navigation, or scroll restoration in an unusable state. *Expected:* returning Home restores a valid, usable focus target and appropriate scroll state; navigation must not become stuck or lose focus.

**Findings document.** After Home → Movies → Home, right D-pad/joystick navigation sometimes fails to enter the main content. Focus restoration and scroll position are inconsistent. Investigate: focus restoration and lazy-list state.

**Steps to reproduce.** Reported: Windows with a controller; Home → Movies → Home; press right; focus sometimes does not enter the content. Not yet reproduced by Reflux.

**Expected behaviour.** A valid focus target and scroll state on return; never stuck.

**Actual behaviour.** Right does not enter the content; restoration inconsistent (reported).

**Acceptance criteria.** Round trips between every sidebar destination and Home restore focus and scroll (UI tests); controller walks on Windows and TV.

**Work record**

- **Reproduced (`HomeFocusTest`):** two causes, both found by the tests before the fix.
  1. Home → Movies → Home by the rail, then Right, landed on the hero's Play rather than the card that was left. The page remembered only an item that had been *opened* (`rememberFocusReturn`), and `RailFocus.enterPage` held a requester of the page that had gone.
  2. After a quick round trip by the bumpers, Right arrived before Home had been read again and had anything to focus. Nothing had focus, so the toolkit's search took the nearest control, the rail's Home. This is the reported "sometimes" (`DEBUGFOCUS` trace: `hasFocus=false`, `inChrome=false`).
- **Fix:**
  1. The item with focus is remembered as the one to come back to, whatever way the page is left, and is not pulled into focus while focus is on the navigation.
  2. A press while nothing has focus and the page has nothing yet waits up to 30 frames for the page's start, then falls back to the toolkit.
- **Tests:** `HomeFocusTest.homeToMoviesToHomeByTheRailLeavesRightIntoTheContent`, `everyRoundTripFromHomeComesBackUsable` (Movies, Shows, Search, Settings, Profiles, repeated; four bumper round trips), `aDetailsPageAndBackReturnsToTheCardItWasOpenedFrom`.
- **Outstanding:** controller walks on Windows and TV; owner acceptance.
- **Beta 3 Phase 2 (2026-11-30, emulators):** regression walk passed on `Reflux_TV` and the tablet emulators: `homeIsEnteredFromItsNavigationEveryTime`, 60 of 60. Status unchanged; a controller in a hand is the owner's.

<a id="b-009"></a>
### B-009: Focus outline obscures titles

- **Category:** Bug (UI/accessibility) · **Priority:** Medium · **Platforms:** W, F, TV (findings: more severe on Windows, smaller on Fire TV)
- **Components (likely):** `ui` (`Artwork` cards, `Focus`); `design` (scale)
- **Phase:** 2, step 16 (with B-032) · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-032, B-042, B-015

**Original description.** Controller focus outlines can obscure poster/title text or other content. *Expected:* focus indicators must remain visually clear without obstructing important information, appropriate across layouts, screen densities, and TV distances.

**Findings document.** White focus border extends over movie titles. More severe on Windows, smaller on Fire TV. Evidence: Windows and mobile screenshots supplied. Investigate: card bounds, clipping, elevation and scaling.

**Steps to reproduce.** Reported: focus a poster card with a controller; the white outline covers the title below it. The screenshots are the owner's.

**Expected behaviour.** Clear focus that never covers titles or other content.

**Actual behaviour.** The outline covers titles (reported, with screenshots).

**Acceptance criteria.** A focused card's outline never overlaps title text at any density or size (a layout test like `ActivityIndicatorLayoutTest`); looked at on Windows, Fire TV, and TV.

**Work record**

- **Cause (measured from the code):** a controller's poster is 193 × 290 dp and lifts by 8%, about 11.6 dp on every side. Its ring reaches 6 dp more and its glow 12 dp more. The title started 8 dp below the unscaled poster, and the row's top padding was 14 dp under the section's title.
- **Fix:**
  - While a poster is lifted its words step down with it, by exactly the lift's reach plus the ring's (`liftReach`, animated with the lift), so they never pass under the ring.
  - A row leaves room above its cards for the same reach.
  - Nothing else in the row moves.
- **Tests:** `CardLayoutTest.aFocusedCardsRingNeverCrossesItsTitleOrTheRowsTitle` (1440 × 900, 1024 × 768, 960 × 540 television: three focused cards each, the ring against the card's own words and the row's title).
- **Outstanding:** looking at it on Windows, Fire TV and TV with the owner's library; owner acceptance.
- **Beta 3 Phase 2 (2026-11-30, emulators):** regression walk passed on `Reflux_TV` and the tablet emulators: the pictures of `aFocusedCardIsWhole`, looked at. Status unchanged; a controller in a hand is the owner's.

<a id="b-010"></a>
### B-010: Search suggestion focus spacing/clipping

- **Category:** Bug (controller UI) · **Priority:** Medium · **Platforms:** W (controller)
- **Components (likely):** `ui` (Search's suggestion chips)
- **Phase:** 2, step 15 · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-011, B-035, B-025

**Original description.** Search suggestion focus behaviour and spacing are inconsistent; suggestions can be clipped or poorly positioned. *Expected:* search suggestions should be visible, correctly spaced, unclipped, and navigable through controller focus.

**Findings document.** Suggestion chips are too close together, focus outlines overlap neighbours, and the final suggestion is clipped. Investigate: responsive layout, horizontal scrolling and padding.

**Steps to reproduce.** Reported: open Search on Windows with a controller and move through the suggestion chips; outlines overlap neighbours; the last chip is clipped.

**Expected behaviour.** Spaced, unclipped, navigable suggestions.

**Actual behaviour.** Overlapping outlines; the last chip clipped (reported).

**Acceptance criteria.** A focused chip's outline never overlaps a neighbour, and the last chip scrolls fully into view (layout test); a controller walk on Windows.

**Work record**

- **Cause:**
  - Chips were 8 dp apart while a ring reaches 6 dp beyond its control, so a focused chip's ring met its neighbour.
  - The chips were inside the grid's padded header, so the last one ended at the page's margin, cut off.
- **Fix:** 12 dp apart, no lift, and a `LazyRow` with focus scrolling inside the window's edges (`FocusScrollInsets`) and room for the ring above and below.
- **Tests:** `CardLayoutTest.suggestionChipsKeepTheirRingsApartAndScrollWholeIntoView` (1440 and 412 wide: every chip focused in turn is whole on screen, and every pair is at least 12 dp apart).
- **Outstanding:** a controller walk on Windows; owner acceptance.
- **Beta 3 Phase 2 (2026-11-30, emulators):** regression walk passed on `Reflux_TV`: `onATelevisionAControllerWalksEveryPageWhateverTheLibrary`. Status unchanged; a controller in a hand is the owner's.

<a id="b-011"></a>
### B-011: Controller-only search lacks usable keyboard

- **Category:** Bug (input/UX) · **Priority:** Medium · **Platforms:** W (controller), TV relevance
- **Components (likely):** `ui` (Search, `TextInput`, `Focus`)
- **Phase:** 2, step 7 · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-023, B-025, B-004, B-010

**Original description.** Search is not reliably usable when operated exclusively by a controller. *Expected:* a controller user must be able to open search, focus the field, enter text, navigate suggestions/results, and finish the interaction without requiring a mouse or touch.

**Findings document.** A user cannot reliably enter a search query using only a controller.

**Steps to reproduce.** Reported: on Windows with only a controller, open Search and try to enter a query. Not yet reproduced by Reflux.

**Expected behaviour.** Open, type, browse suggestions and results, and finish with a controller alone.

**Actual behaviour.** A query cannot reliably be entered (reported).

**Acceptance criteria.** The whole search flow completed controller-only on Windows, Android TV (emulator) and Fire TV (physical); UI test of the flow.

**Work record**

- **Cause:** as B-023. On Windows with a controller alone there was no way to type: confirm on the field did nothing, and no keyboard was offered.
- **Fix:** the Reflux keyboard. Done (Start) goes on to the results (Search's `onDone` moves focus down). The query lives in `AppState`, so it survives opening a result and coming back.
- **Tests:** `InteractionContractTest.searchIsUsableWithAControllerAlone`: Search reached by the bumpers, the field, the keyboard, "heat" typed by moving to each key, Start into the results, a result opened, Back to Search, the query kept.
- **Outstanding:** walks on Windows (physical controller), the Google TV emulator, Fire TV; owner acceptance.
<a id="b-012"></a>
### B-012: Controller shortcuts incomplete or unclear

- **Category:** Product decision / UX investigation · **Priority:** Low · **Platforms:** W (controller)
- **Components (likely):** `ui` (input handling, `Controls`); docs/product/INPUT_MODEL.md
- **Phase:** 2, step 8 (with B-039) · **Status:** Fixed (with B-039) · **Last updated:** 2026-11-19
- **Related:** B-039 (the mapping design), F-005 (customisation), F-P2 (Y and the sidebar)

**Original description.** Existing controller shortcuts are incomplete or not clearly assigned. Y currently opens Sources, X has no useful action, and other buttons/triggers appear unused. *Expected:* establish a consistent, intentional controller mapping; document it and expose useful hints where appropriate; do not assign controls without checking for conflicts with existing behaviour.

**Findings document.** Y opens Sources, X does nothing, and triggers appear unused. Improvement: useful documented and configurable mappings.

**Steps to reproduce.** Press X, LB/RB, LT/RT on Windows with a controller: no useful action (reported).

**Expected behaviour.** A deliberate, documented, conflict-checked mapping with hints.

**Actual behaviour.** As described above.

**Acceptance criteria.** Delivered with B-039: a mapping decision in DECISIONS.md, INPUT_MODEL.md updated, hints shown, conflict analysis recorded, tests of each mapped action.

**Work record**

- **Resolved with B-039:**
  - Y opens Sources and is now named in the hints.
  - X is deliberately reserved (Phase 3's Quick View), not forgotten.
  - The triggers have no browsing meaning, by decision.
  - The mapping is documented in INPUT_MODEL.md.
- **Outstanding:** as B-039.
<a id="b-013"></a>
### B-013: Home hero position is not restored after scrolling

- **Category:** Bug (navigation UX) · **Priority:** Medium · **Platforms:** W (controller)
- **Components (likely):** `ui` (`HomeScreen` hero and scroll state)
- **Phase:** 2, step 19 · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-008, B-007, B-014

**Original description.** Home hero content is not restored to its expected full position after navigating or scrolling. *Expected:* hero and Home layout restoration should be consistent and predictable.

**Findings document.** Returning to the featured area leaves only Play/Details visible rather than restoring the full hero artwork and content.

**Steps to reproduce.** Reported: on Windows with a controller, scroll down Home, then move back up to the featured area: only Play/Details are visible. Not yet reproduced by Reflux.

**Expected behaviour.** Moving back to the hero restores its full artwork and content.

**Actual behaviour.** Only Play/Details visible (reported).

**Acceptance criteria.** Returning focus to the hero scrolls to its top (UI test); walked on Windows and TV.

**Work record**

- **Cause:** on a desktop, a phone and a tablet, focus moving back up to the hero brought only its focused button into view (`BringIntoViewSpec`), leaving the page scrolled to just above it: only Play and Details showed. A television already moved a row at a time to the hero's top.
- **Fix:** when focus comes back into the hero, Home scrolls to its very top (`moveToItem(0, 0)`, at once with motion reduced).
- **Tests:** `HomeFocusTest.comingBackUpToTheHeroShowsAllOfIt` (scrolled five rows down; back up, the hero's heading is where it was at the start).
- **Outstanding:** walks on Windows and TV; owner acceptance.
<a id="b-014"></a>
### B-014: Featured hero appears alphabetically selected

- **Category:** Product decision / UX investigation · **Priority:** Low (design question) · **Platforms:** all (Home)
- **Components:** `library` (`Home.kt`, `Library.home`, the `featured` selection); `ui` (`HomeScreen`)
- **Phase:** 3, step 8 · **Status:** Fixed (automated; rendered; no finding in the owner's walk) · **Last updated:** 2026-11-20
- **Related:** B-040 (discovery variety), B-013

**Original description.** The featured Home hero appears to be selected alphabetically, for example "2 Fast 2 Furious". It is unclear whether this is intended. *Investigate:* hero selection logic, rotation, randomization, recommendations, and sorting. *Expected:* decide on an intentional, sensible featured-content strategy; do not assume alphabetical selection is desired.

**Findings document.** Hero displays 2 Fast 2 Furious. It may be selecting the first alphabetical title. Investigate: intended selection logic and whether multiple featured titles should rotate.

**Steps to reproduce.** Reported: open Home; the hero shows "2 Fast 2 Furious".

**Expected behaviour.** An intentional, explainable featured-content strategy decided by the owner.

**Actual behaviour.** The same alphabetically early title (reported).

**Acceptance criteria.** A strategy decided and recorded in DECISIONS.md; implemented with tests; never alphabetical by default merely because it happens now.

**Work record**

- **Root cause (confirmed in the code):** with nothing in Continue Watching, the hero was the first of Recently Added with a backdrop. After a first scan every work has the same `added_at`, and `recentlyAdded` breaks ties by `sort_key`, so the alphabetically first work with a backdrop ("2 Fast 2 Furious") was featured.
- **Strategy (DECISIONS.md, 2026-11-20, "Phase 3: Trickplay …; the featured hero …"):** what the viewer is in the middle of; otherwise a pick for the day and the profile among the twelve best-rated unwatched films and shows with a backdrop (ties by identity, never title); with nothing unwatched, among everything with a backdrop; nothing without a backdrop. Deterministic, stable through a day, different between profiles, no new query (`Featured.choose` in `library/Home.kt` over what Home already loads).
- **Tests:** `FeaturedTest` (5): continuing first; stable within a day and changing across days; listing order irrelevant; the alphabetical first no more likely than any other; profiles differ on most days; watched works step aside; no backdrop, no hero. `SmartLibraryTest` 6/6 unchanged.
- **Automated verification:** library JVM tests, Windows, 2026-11-20. Rendered (`quick-view-controller`): Home's hero is "Mad Max: Fury Road", not "Alien", the alphabetical first of the test library.
- **Outstanding:** walks per the matrix; owner acceptance. Not a recommendation engine: B-040 (V1.1) would give the hero a "because you watched" pick.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-015"></a>
### B-015: Poster alignment/clipping vertically

- **Category:** Bug (UI) · **Priority:** Low · **Platforms:** W (desktop)
- **Components (likely):** `ui` (`Artwork` cards, rows)
- **Phase:** 2, step 18 · **Status:** Not Reproduced (layout test green; a likely cause recorded) · **Last updated:** 2026-11-19
- **Related:** B-009, B-042

**Original description.** Posters can appear vertically misaligned or clipped. *Expected:* poster cards and artwork should align consistently within their rows and containers.

**Findings document.** Some posters appear vertically offset or partially hidden. Evidence: screenshots supplied.

**Steps to reproduce.** Reported on the Windows desktop with screenshots (the owner's). Not yet reproduced by Reflux.

**Expected behaviour.** Consistent alignment within rows and containers.

**Actual behaviour.** Offset or partly hidden posters (reported).

**Acceptance criteria.** Cards in a row share top and bottom edges at every size (layout test); looked at on Windows.

**Work record**

- **Investigation:** `CardLayoutTest.cardsInARowShareTheirTopAndBottom`: on Home, every row's cards share their top and bottom to within a pixel, with and without artwork, under a pointer and a controller.
  - Grids already use equal columns (`EqualColumns`, introduced so that captions line up).
  - What can make one poster look offset is the lift of a card that is hovered or focused: under a pointer, hover lifts a card by 4% about its centre. That is B-042's shared hover/focus state, unassigned.
- **Not reproduced** without the tester's screenshots, which are not in the repository.
- **Outstanding:** the owner's screenshots, or a walk with the owner on Windows.
- **2026-11-20:** the likely cause above (a card lifted by a resting pointer) is fixed with B-042: under a controller nothing but the focused card is lifted. Still Not Reproduced without the screenshots.
<a id="b-016"></a>
### B-016: App opens last-used profile instead of profile selection

- **Category:** Product decision / UX · **Priority:** Medium · **Platforms:** W L P T (desktop and Android)
- **Components (likely):** `ui` (`ProfilesScreen`, start-up), `library` (profiles); docs/product/WATCH_STATE.md ("Profiles")
- **Phase:** **3** (the owner's Phase 3 work order, 2026-11-20) · **Status:** Verified (physical: the Pad 7 and Fire TV walks, VERIFICATION.md, "Phase 3") · **Last updated:** 2026-11-20
- **Related:** B-017, B-018

**Original description.** The application opens directly into the last-used profile instead of presenting an obvious profile-selection experience. *Expected:* provide a startup profile chooser with the last-used profile prominently available, rather than making profile selection invisible or implicit. Phase allocation is unresolved; do not assign without recording the owner decision.

**Findings document.** After creating and using a Guest profile, restarting the application automatically opens the last-used profile. Expected: a startup profile chooser, with the most recently used profile first.

**Steps to reproduce.** Create and use a Guest profile; restart: the app opens Guest without asking.

**Expected behaviour.** A start-up chooser with the last-used profile first.

**Actual behaviour.** Opens the last-used profile. **This is the current design** (WATCH_STATE.md, "Profiles": a phone or a computer opens the profile it had; a TV asks), so changing it is a design decision as well as a fix.

**Acceptance criteria.** To be set with the owner's decision.

**Work record**

- **Investigation findings:** the behaviour matched the documented design (above). The active profile is persisted as the library's active row; `ensureProfiles` repairs none or several active, and `deleteProfile` makes another active when the open one goes, so a missing, deleted or invalid last profile cannot be opened.
- **Owner's decision (2026-11-20, the Phase 3 work order):** "Implement the behaviour so that the app opens using the last-used profile instead of forcing profile selection on every launch", with profile selection still reachable. This reverses the tester's expectation above; the work order is the later instruction (DECISIONS.md, 2026-11-20, "Phase 3: every device opens the last-used profile").
- **Implementation:** `AppState.askWhoIsWatchingAtStart` no longer asks on a television; every device opens the profile it had, and a profile with a PIN still opens locked. Selection stays a press away (B-017).
- **Tests:** `ProfilesUiTest.aTelevisionOpensTheProfileItHadAndAsksWhoIsWatchingOnlyWhenAsked` (replaces the test that held the old television rule); `aProfileWithAPinOpensLockedAtStart` unchanged and passing.
- **Automated verification:** `ProfilesUiTest` 15/15, `ProfileSecurityTest` 4/4, `ProfileBoundaryTest` 3/3 (Windows JVM, 2026-11-20).
- **Device verification:** see VERIFICATION.md, "Phase 3".
- **Outstanding:** owner acceptance.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-017"></a>
### B-017: No obvious logout/profile switch

- **Category:** Product decision / UX · **Priority:** Medium · **Platforms:** all
- **Components (likely):** `ui` (`ProfilesScreen`, navigation chrome)
- **Phase:** **3** (the owner's Phase 3 work order, 2026-11-20) · **Status:** Verified (physical: the Pad 7 walk; the owner's Windows walk, 2026-11-20) · **Last updated:** 2026-11-20
- **Related:** B-016, B-018

**Original description.** There is no obvious way to log out, switch profiles, or return to "Who's watching?". *Expected:* profile switching/logout must be discoverable and predictable without damaging profile data. Phase allocation is unresolved; do not assign without recording the owner decision.

**Findings document.** Profile switching is not discoverable. Expected: a clear "Who's watching?" or profile-switching entry point.

**Steps to reproduce.** Look for a way to switch profile or log out (reported as not obvious).

**Expected behaviour.** A discoverable, predictable switch that never damages profile data.

**Actual behaviour.** Not discoverable (reported).

**Acceptance criteria.** To be set with the owner's decision.

**Work record**

- **Investigation findings:** switching existed only as the profile list on Profiles (a utility entry); there was no log out, and no switch where the profile is shown (Settings).
- **Implementation:** with several profiles, Settings' profile section offers **Switch profile** (the "Who's watching?" question, which Back steps out of) and **Log out**; Profiles has **Log out of <name>** beside the list. `AppState.logOut` stops playback (recorded for its profile), closes the keyboard, clears the session's search, last playback report and notice, locks a PIN profile again, shows Home beneath, and asks who is watching as a required question (Back leaves Reflux). Nothing is deleted or signed out of: logging out is not resetting or deleting. With one profile neither entry is shown (one profile is never mentioned). Every action is an ordinary control, so it works by touch, pointer, keyboard, controller and remote.
- **Tests:** `ProfilesUiTest.logOutAsksWhoIsWatchingKeepsEverythingAndBackDoesNotGetPastIt` (history and PIN kept, PIN asked again, session cleared, Home beneath, Back does not pass); `switchProfileIsOfferedInSettingsAndOnProfilesOnlyOnceThereAreSeveral`; the existing `nothingOfOneViewersSessionIsLeftForTheNext` and `switchingProfileWhilePlayingStopsThePlaybackForTheProfileItWasFor`.
- **Automated verification:** as B-016 (2026-11-20).
- **Outstanding:** owner acceptance.
- **Verified, physical (2026-11-20, the owner on Windows):** add a profile, Switch profile, Log out to "Who's watching?" and back, delete: "The profile functionality works." Its management was then redesigned (B-066).
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-018"></a>
### B-018: Profile deletion without proving ownership

- **Category:** Security · **Priority:** Critical · **Platforms:** all
- **Components:** `library` (`Library.deleteProfile`, `verifyPin`); `ui` (`ProfilesScreen`, `AppState.deleteProfile`)
- **Phase:** 1, step 1 · **Status:** Fixed · **Last updated:** 2026-11-19
- **Related:** B-016, B-017; the open "Forgot PIN" decision

**Original description.** Guest was able to delete Main without entering a PIN or proving authorization. *Expected:* protected profile deletion must enforce authorization at the underlying operation level, not merely hide or disable a UI control; verify bypass attempts and other deletion paths. *Investigate/fix:* authorization enforcement, profile ownership, protected profile rules, PIN validation, deletion entry points, and regression tests.

**Findings document.** While signed into Guest, the user could delete Main without entering Main's PIN. Expected: authorization enforced at the underlying deletion operation, not merely through UI visibility or confirmation. Investigate: profile ownership and authorization boundaries.

**Steps to reproduce.** In Guest: Profiles → "Delete Main…" → Confirm. Before the fix Main (PIN-protected) was deleted.

**Expected behaviour.** A protected profile is deleted only with its own PIN, checked where the deleting happens.

**Actual behaviour (before the fix).** `ProfilesScreen` → `AppState.deleteProfile` signed accounts out and deleted downloads, then `Library.deleteProfile`, with no PIN check anywhere; a confirmation was the only gate.

**Acceptance criteria.** Deletion of a protected profile only with its own PIN, enforced in the operation; the lockout counts wrong entries; nothing signed out or deleted on a wrong PIN; isolation of other profiles; the last profile kept; accounts first.

**Work record**

- **Investigation findings:** confirmed in code (above). `resetProfile` ("Forgot PIN") erases a protected profile's private data without the PIN, by design.
- **Root cause:** established.
- **Implementation:** `Library.deleteProfile(id, pin, key)` verifies the target's PIN inside the deleting transaction with the same counting and waits as opening it (one rule, `verifyPin`); `AppState.deleteProfile(profile, pin)` checks first, so nothing is signed out or deleted on a wrong PIN; the screen asks for the PIN with the existing pad. No reusable token. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** `ProfilesTest` (6 new: no PIN, a PIN without a key, wrong, empty, another profile's PIN, a PIN just accepted for another profile; five wrong then a wait that also blocks opening and survives reopening; only the target's rows go; accounts first; last profile kept); `ProfilesUiTest` / `ProfileBoundaryTest` (3 new).
- **Automated verification:** `:library:jvmTest --tests ProfilesTest --tests SubtitleMemoryTest` 18 + 7 passed; `:ui:jvmTest --tests ProfilesUiTest --tests ProfileBoundaryTest` 13 + 3 passed. Windows.
- **Physical/device verification:** none (a Windows walk of the reported Guest/Main case is outstanding).
- **Regression testing:** full `./gradlew check` passed.
- **Evidence:** VERIFICATION.md, "Phase 1", B-018.
- **Forgot PIN (decided 2026-11-19, implemented in Phase 2):** Keep profile, or Reset profile (after a warning and a second confirmation; the reset now needs that confirmation step in the state itself). On Android phones and tablets the system's own prompt can remove the PIN and keep everything. `ProfileSecurityTest`, `ProfilesUiTest`; PHASE-2-PLAN.md, "Forgot PIN".
- **Outstanding work:** a walk of the reported case; confirming with a fingerprint on a handheld (cancelling was walked on the Phone 2a); owner acceptance.

<a id="b-019"></a>
### B-019: Backspace in PIN input triggers Home

- **Category:** Bug (input/navigation) · **Priority:** Medium (findings document) · **Platforms:** controller and keyboard inputs (W L)
- **Components (likely):** `ui` (PIN pad, global shortcut handling in `RefluxApp` / `Controls`)
- **Phase:** 2, step 5 (with B-020, B-021) · **Status:** Fixed (automated; root cause confirmed) · **Last updated:** 2026-11-19
- **Related:** B-020, B-021, B-023, B-025

**Original description.** Pressing Backspace while entering a PIN can trigger Home navigation instead of deleting the input character. *Expected:* input editing must take precedence while a text/PIN field is actively receiving input; Backspace must edit the field instead of propagating to global navigation.

**Findings document.** Backspace navigates Home instead of deleting a digit.

**Steps to reproduce.** Open a PIN prompt; type digits; press Backspace: Home opens (reported).

**Expected behaviour.** Backspace deletes a digit.

**Actual behaviour.** Home navigation (reported).

**Acceptance criteria.** Backspace edits every active PIN field and never navigates (UI test); one input/shortcut priority model (B-021).

**Work record**

- **Root cause (confirmed in code and reproduced):** `InputMapping.map(Key.BACKSPACE) = BACK`. Keys go to Reflux before the toolkit, and Reflux leaves them alone only while `AppState.textInputActive`. Only Search, Identify and the Sources forms set that. No PIN field did (unlock, deletion, PIN setup), so Backspace was Back: from a section, Home; on the gate, the gate's Back.
- **Fix:** B-025's `Modifier.textEntry`, through which every field reports its own focus.
- **Tests:** `InteractionContractTest.backspaceInADeletionPinErasesADigitAndNeverGoesHome`, `backspaceInTheUnlockPinErasesAndTheGateStays`.
- **Outstanding:** a physical keyboard walk on Windows and Linux; owner acceptance.
<a id="b-020"></a>
### B-020: Backspace in profile-name input triggers Home

- **Category:** Bug (input/navigation) · **Priority:** Medium (findings document) · **Platforms:** controller and keyboard inputs (W L)
- **Components (likely):** `ui` (profile name field, global shortcut handling)
- **Phase:** 2, step 5 (with B-019, B-021) · **Status:** Fixed (automated; root cause confirmed) · **Last updated:** 2026-11-19
- **Related:** B-019, B-021, B-023

**Original description.** Backspace in profile-name input can trigger Home navigation. *Expected:* Backspace correctly edits text without triggering unrelated navigation.

**Findings document.** Backspace navigates Home instead of deleting a character.

**Steps to reproduce.** Create or rename a profile; type a name; press Backspace: Home opens (reported).

**Expected behaviour.** Backspace deletes a character.

**Actual behaviour.** Home navigation (reported).

**Acceptance criteria.** As B-019, for the profile name field.

**Work record**

- **Root cause:** as B-019. Neither the profile-name field (Profiles' Add) nor Settings' rename set `textInputActive`.
- **Fix:** as B-019.
- **Tests:** `InteractionContractTest.backspaceInAProfileNameErasesAndEscapeLetsGoFirst` (Profiles' Add and Settings' rename; Escape lets go of the field first, then the next Escape is Back).
- **Outstanding:** as B-019.
<a id="b-021"></a>
### B-021: Backspace behaviour inconsistent across inputs

- **Category:** Bug (input/navigation) · **Priority:** Medium (findings document) · **Platforms:** cross-platform input (reported W L)
- **Components (likely):** `ui` (`TextInput`, global shortcut propagation)
- **Phase:** 2, step 5 (with B-019, B-020) · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-019, B-020, B-023, B-025

**Original description.** Backspace handling is inconsistent across text inputs and can leak into global shortcut handling. *Expected:* establish a consistent input event/shortcut priority model; active text inputs must handle editing keys before global navigation shortcuts.

**Findings document.** PIN/name fields are affected, while Search and some source fields behave differently. Investigate: global shortcut propagation and input focus.

**Steps to reproduce.** Compare Backspace in the PIN, profile-name, Search and source fields (reported: PIN and name navigate; Search and some source fields do not).

**Expected behaviour.** One priority model: an active input handles editing keys first.

**Actual behaviour.** Inconsistent; leaks into global shortcuts (reported).

**Acceptance criteria.** A documented priority model (INPUT_MODEL.md); a test per text input that editing keys never navigate.

**Work record**

- **Cause:** the fields that worked (Search, some Sources fields) set `textInputActive` by hand; the others did not. That is the inconsistency reported.
- **Fix:** one priority model, written in INPUT_MODEL.md, "Event priority": the active text editor, the active modal, the focused control, the destination, then global shortcuts, with stated exceptions (Escape, Up/Down, Ctrl+1–6, media keys, a touchscreen's Back). One mechanism carries it (`Modifier.textEntry`), and no screen sets the flag.
- **Tests:** the B-019 and B-020 tests; `KeyboardSessionTest.whileTypingTheButtonsAreTheKeyboardsAndNothingIsAShortcut`; `NavigationTest` (Ctrl+number still works from inside a field).
- **Outstanding:** as B-019.
<a id="b-022"></a>
### B-022: Windows startup slower than Android

- **Category:** Performance (investigation) · **Priority:** Low to Medium · **Platforms:** W
- **Components (likely):** `desktop:app` (start-up, JVM and Compose initialisation), `library` (database open), `playback:mpv` (engine initialisation)
- **Phase:** **3** (the owner's Phase 3 work order, 2026-11-20, with B-041) · **Status:** Investigating (carried: measured with a breakdown in Phase 3; no optimisation justified yet) · **Last updated:** 2026-11-20
- **Related:** B-041 (its baseline holds the measurements), B-006

**Original description.** Startup feels slower than Android; approximately 3–4 seconds was observed. *Investigate:* measure cold startup, warm startup, initial usable UI, source initialization, database work, media engine initialization, rendering, and blocking operations. *Expected:* establish actual measurements and optimize justified bottlenecks.

**Findings document.** Windows startup takes approximately 3–4 seconds, while the tested Android device starts faster. Investigate: cold/warm startup, JVM/Compose initialisation, database and source loading.

**Steps to reproduce.** Start the packaged Windows app; time to a usable window (reported 3–4 s).

**Expected behaviour.** Measured, with justified bottlenecks optimised.

**Actual behaviour.** Measured (below): within the reported range warm, slower on a first cold run.

**Acceptance criteria.** Cold, warm and first-usable-UI times measured on Windows with a breakdown of where the time goes; optimisations only where the breakdown justifies them; before/after numbers.

**Work record**

- **Investigation findings:** Phase 1 baseline (one Windows machine, empty library, packaged, 7 runs): start to window median 2.7 s (HEAD) and 2.6 s (Phase 1 tree); 5.0–5.2 s on each first, cold run, then 2.2–2.7 s. Android release cold start medians 238–480 ms on four devices. Not a like-for-like comparison (a JVM desktop window against an Android activity). No breakdown of where the desktop time goes yet.
- **Root cause:** not established.
- **Implementation / tests:** none.
- **Physical/device verification:** the measurement above is on the physical Windows development machine.
- **Evidence:** VERIFICATION.md, "Phase 1", Baselines (WS11).
- **Phase 3 measurement (2026-11-20, the same Windows machine, method and workload as Phase 1: the packaged app from `createDistributable` at Phase 3's tree, an empty library through `REFLUX_HOME`, 7 runs, start to the window's appearance by its process, the window closed with `WM_CLOSE`):**
  - Start to window: 5,091 ms on the first (cold) run, then 2,162 to 2,240 ms; **median of 7: 2,227 ms**. Phase 1: 2.6 to 2.7 s, cold 5.0 to 5.2 s.
  - Working set at 6 s: 446 to 490 MB (cold run 359 MB). Phase 1: 492 to 500 MB.
  - Close to the processes gone: 682 to 714 ms. Phase 1: 0.71 to 0.82 s.
  - No regression; the difference from Phase 1 is within what the machine's state moves.
- **The breakdown (new, `StartupTrace`, opt-in with `REFLUX_STARTUP_TRACE=1` or `REFLUX_STARTUP_TRACE_FILE`; milliseconds after the JVM's start, warm runs):**
  - main 0;
  - **environment (the database, sources and registry) about 780 ms;**
  - composition about 940 ms;
  - **window about 1,660 ms;**
  - first frame about 1,970 ms;
  - the launcher and the JVM's own start before `main` make up the rest of the 2.2 s seen from outside.
- **Where the time goes:** creating `DesktopEnvironment` (about 0.78 s), and from the first composition to the window (about 0.7 s: `AppState`, the window, the toolkit's first layout). Android starts in 0.24 to 0.48 s, but that is not a like-for-like comparison: an activity in a running runtime against a JVM and a desktop toolkit started from nothing.
- **Root cause / optimisation:** none established. The next step is a profile of `DesktopEnvironment`'s construction (database open and migration check, the artwork cache's directory, source records, the engine's library lookup) on a library of the tester's size. An optimisation without that evidence would be guesswork, which B-041 rules out.
- **Outstanding:** that profile; a non-empty, large library run; the owner's acceptance of the measurement.
- **RC 1 Part 1 (2026-12-04):** Carried open (Investigating): a large-library measurement; destination V1.0's performance check ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-023"></a>
### B-023: Reflux-designed controller keyboard

- **Category:** Feature / UX improvement · **Priority:** High (UX requirement) · **Platforms:** W, T; TV relevance to assess
- **Components (likely):** `ui` (new keyboard component, `TextInput`, `Focus`); `design`
- **Phase:** 2, step 6 · **Status:** Fixed (automated; device and TV emulator walks below) · **Last updated:** 2026-11-19
- **Related:** B-004, B-011, B-019, B-020, B-021, B-025

**Original description.** Provide a Reflux-designed on-screen keyboard suitable for controller and touch input. *Expected capabilities:* letters; numbers; symbols; space; backspace; confirm/submit; clear and predictable focus behaviour; reliable insertion and dismissal; ability to reopen; suitable layouts for search, profile names, PINs, and source addresses; appropriate touch and controller operation. Investigate whether platform-native keyboards or custom keyboard layouts are more suitable per platform, but keep cross-platform UX consistent.

**Findings document.** Platforms: Windows desktop and Android tablets; TV applicability to be assessed. Native OS keyboard alone is not the desired experience. Reflux should provide an integrated, polished keyboard navigable with D-pad/joystick. Expected: letters, numbers, symbols, space, backspace, confirm, clear focus states, reliable insertion, dismissal/reopening without losing text and responsive layouts. Fields: search, profile creation, PIN entry and source configuration.

**Steps to reproduce.** Not applicable (a feature).

**Expected behaviour.** As the capabilities above.

**Actual behaviour.** No Reflux keyboard; the platform's keyboard (or none, on Windows with a controller).

**Acceptance criteria.** Each capability above works with controller and touch in each field type (search, profile name, PIN, source address); dismiss and reopen never lose text; a per-platform decision (native or custom) recorded in DECISIONS.md; UI tests; walks on Windows, tablet, TV.

**Work record**

- **Decision (per platform; DECISIONS.md and INPUT_MODEL.md):**
  - Touch keeps the system keyboard.
  - A physical keyboard types directly.
  - A controller or any remote uses the Reflux keyboard on every form factor: Windows and Linux have no controller-friendly system keyboard, a tablet's cannot be driven with a D-pad, and a television's lifecycle caused B-004.
- **Implementation:**
  - `KeyboardSession` (`ui/state/Keyboard.kt`): pure state.
    - Layouts per `InputKind`: text, search, name (first letter capitalised), address (`:` `/` `.` `-` and `http://` on its first page), secret, and a PIN number pad.
    - Keys are chosen by where they are (nearest above or below).
    - Typing goes at the cursor, and the field's own filter is read back.
    - Shift is once, locked or off; there is a symbols page; erase, clear, done, and the cursor.
  - `RefluxKeyboard`: the panel, at the foot of the window and above everything, the profile gate included. It shows a preview with the cursor (masked for secrets), the chosen key lit, touch and pointer presses, and controller hints.
  - A `TEXT_ENTRY` input context: A types, B closes, X erases, Y types a space, LB/RB move the cursor, LT is Shift, RT is symbols, Start is Done. Nothing global acts while it is open. A physical keyboard still types into the field underneath.
- **Tests:** `KeyboardSessionTest` (9), `InteractionContractTest` (typing with a controller; a PIN over the gate; a remote on a television), `KeyboardTest`.
- **Outstanding:** walks with a physical controller on Windows and the tablet; Fire TV; owner acceptance.
<a id="b-024"></a>
### B-024: Conflicting resolution values in media descriptions

- **Category:** Bug (metadata) · **Priority:** Medium, provisional · **Platforms:** reported W; the formatting is shared
- **Components:** `core` (`VersionNames`, release-name lexicon); `sources:jellyfin` (version names); `ui` (`Formatting`, the version's technical line)
- **Phase:** 1, step 7 · **Status:** Fixed · **Last updated:** 2026-11-19
- **Related:** none

**Original description.** Media descriptions display conflicting or duplicated resolution/format values, such as "1080p · 1080p" or "1440p · Dolby Vision · 2160p HDR". *Expected:* use the authoritative video stream resolution; separate resolution, HDR format, codecs, audio format, and other metadata correctly; avoid duplicating or mixing incompatible values. *Investigate:* metadata parsing, stream selection, probe data, display formatting, and codec/format classification.

**Findings document.** Version list shows `1080p · 1080p` for one copy and `1440p · Dolby Vision · 2160p HDR` for another. Clarification: display resolution does not determine source resolution. The second version appears to contain two conflicting source-resolution values. Expected: one authoritative source resolution, with HDR/Dolby Vision compatibility, codec and audio presented separately. Investigate: media probing, metadata precedence and release-title parsing.

**Steps to reproduce.** A Jellyfin item with two versions named from their file names ("2160p HDR", "1080p"): the version list showed the probed class plus the name as an "edition".

**Expected behaviour.** One authoritative resolution; range, codec and audio separate.

**Actual behaviour (before the fix).** `versionQuality` = resolution class · range · edition, and Jellyfin's edition was its MediaSource name (taken from the file name) whenever an item had two versions.

**Acceptance criteria.** Measured size authoritative; inferred values not shown as fact; unknowns omitted; HDR10/HDR10+/DV/HLG handled; two versions told apart.

**Work record**

- **Investigation findings:** two authorities (the probe and the file name) shown as one.
- **Root cause:** established in code.
- **Implementation:** a server's version name is an edition only when what remains after removing quality words (resolution, range, codec, source, audio) is non-empty ("Director's Cut" kept; "Heat 4K", "2160p HDR" not); the exact picture size is shown on the version's technical line only when a probe or the source measured it. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** `VersionNamesTest` (3, new); `FormattingTest` (1 new); `JellyfinSourceTest`'s expectation that "Heat 4K" and "Heat 1080p" are editions changed to none (it asserted the defect).
- **Automated verification:** `:core:jvmTest --tests VersionNamesTest` 3/3; `:ui:jvmTest --tests FormattingTest` 11/11. Windows.
- **Physical/device verification:** none.
- **Regression testing:** full `./gradlew check` passed.
- **Evidence:** VERIFICATION.md, "Phase 1", B-024.
- **Outstanding work:** a Windows walk of the reported version list (real library); owner acceptance.

<a id="b-025"></a>
### B-025: Robust whole-app controller support

- **Category:** Product requirement (cross-platform UX) · **Priority:** High · **Platforms:** W, TV (Android TV, Google TV), F, and controller-capable P/T
- **Components (likely):** `ui` (`Focus`, `Navigator`, `Controls`, every screen); `android:app` and `desktop:app` input; docs/product/INPUT_MODEL.md, docs/product/NAVIGATION.md
- **Phase:** 2, step 1 · **Status:** Fixed (shared architecture and contract implemented and tested; device and controller walks partly done: see below) · **Last updated:** 2026-11-19
- **Related:** B-007 to B-013, B-004, B-019 to B-021, B-023, B-039, B-042, F-002, F-P2

**Original description.** Controller support needs to be robust throughout the entire application, not just Home or playback. *Expected coverage:* D-pad navigation; analog sticks; face buttons; bumpers; triggers; Start/Select; platform remotes where relevant; focus and focus restoration; scroll navigation; dialogs and overlays; search and text entry; profile management; source management; playback controls; mini-player; settings; downloads and other screens. *Expected:* no trapped focus, inaccessible controls, unexpected focus loss, mouse-only actions, or navigation dead ends. Establish a shared controller/focus architecture and regression test strategy.

**Findings document.** Platforms: Windows, Android TV, Google TV, Fire TV and Android devices with controllers. Controller support should be consistent and complete, not merely basic button handling. Inputs: D-pad, analogue sticks, face buttons, bumpers, triggers, Start/Select and platform-specific remotes. Areas to validate: navigation, focus restoration, scrolling, dialogs, text entry, profile management, source setup, playback controls, mini-player, settings, downloads and all primary actions. Expected: predictable focus movement, no trapped focus, no accidental navigation, clear focus indication, coherent back/cancel behaviour and complete controller-only operation.

**Steps to reproduce.** Not a single defect: an audit of every screen with a controller only.

**Expected behaviour.** As above.

**Actual behaviour.** Not audited yet; the reported controller defects (B-007 to B-013, B-004) are its symptoms.

**Acceptance criteria.** A shared focus/input architecture recorded in DECISIONS.md and INPUT_MODEL.md; an audit table of every screen and dialog with controller-only results; a regression test strategy (UI tests per screen); walks per BETA-2.md's matrix (tablet, Android TV, Fire TV, Windows), each for focus movement, Back, sidebar entry and exit, focus restoration, mouse and controller together, hover and focus states, screen sizes, mapping, and unsupported controllers.

**Work record**

- **Investigation (audit):** PHASE-2-PLAN.md, Stage A. Reflux already had a shared input architecture: `core/input`'s semantic actions and modality; `AppState.dispatch` as the one router; `FocusEntry`, `RailFocus`, `FocusedControl`. The defects were gaps in it, not its absence:
  - "typing is active" was opt-in per screen;
  - a text field could not be activated by a controller;
  - a television relied on the system keyboard's lifecycle;
  - the focus lift crossed titles;
  - a page left by anything but opening an item forgot where focus was;
  - a press that arrived before a page had anything to focus fell to the toolkit's search.

  Every screen and dialog is listed in the audit table.
- **Decision:** extend the architecture rather than rewrite it. The interaction contract (event priority, one way to report typing, text entry by input, focus movement, restoration, Back, pointer/touch/controller together, hints) is PHASE-2-PLAN.md Stage B and INPUT_MODEL.md, "Event priority".
- **Implementation:**
  - `Modifier.textEntry` and `TextEditing` (`LocalTextEntry`): every field reports its own focus, is the focused control for a controller's confirm, and opens the Reflux keyboard. The per-screen `textInputActive` wiring (Search, Identify, Sources) was removed.
  - A `TEXT_ENTRY` input context with its own actions.
  - The Reflux keyboard (B-023).
  - `rememberFocusReturn` remembers the last focused item, not only the one opened (B-008).
  - A press before the page can take focus waits for its start (B-008).
  - See all belongs to its row (B-007).
  - The card lift is clear of titles and of the row above (B-009).
  - The hero is restored whole (B-013).
- **Validation slice (Home rows and cards; a nested page and its return; a dialog; a text field; Search suggestions and results; controller → pointer → controller):** `InteractionContractTest` (8), `HomeFocusTest` (5), `KeyboardSessionTest` (9), `CardLayoutTest` (4); with the existing `DirectionalInputTest`, `PointerTest`, `TelevisionTest`, `NavigationTest`, `FocusEntryTest` and `AccessibilityTest` re-run green.
- **B-042 (unassigned, not changed):** `Pressable` treats hover and focus as one active state (`active = hovered || ring`), so a pointer resting on one card lifts it while a controller focuses another. Recorded for the owner's decision.
- **Outstanding:** a physical controller walk on Windows (owner's PC; see B-002's note), Fire TV (not connected), owner acceptance.
- **Beta 3 Phase 2 (2026-11-30, emulators):** regression walk passed on `Reflux_TV` and the tablet emulators: three television walks with a controller, `GroupBWalkOnDeviceTest` with a remote and a controller. Status unchanged; a controller in a hand is the owner's.

<a id="b-026"></a>
### B-026: Windows process persists after close

- **Category:** Investigation (lifecycle) · **Priority:** Medium, provisional · **Platforms:** W
- **Components:** `desktop:app` (`Main`, `exitApplication`, the packaged launcher); `playback:mpv` (release); `ui` (`finishPlayback`)
- **Phase:** 1, step 4 · **Status:** Verified (physical Windows 11, RC 1 Part 4, 2026-12-09; also the Windows VM and hosted Release runs) · **Last updated:** 2026-12-09
- **Related:** B-041 (shutdown is one of its measurements)

**Original description.** Reported by a tester on their PC. Reflux appeared to remain in Task Manager under Background Processes after closing, with two entries around 22 MB each. The owner could not reproduce this. *Expected:* Reflux should fully exit after closing unless an intentional, user-visible background activity is in progress. *Investigate:* window shutdown, coroutines, native media player processes, background workers, JVM processes, child processes, disposal, tray/background modes, and lifecycle cleanup. Do not label this explained or resolved without evidence; record attempts and actual observations.

**Findings document.** Correction: this was observed on the friend's PC, not the user's own PC. Friend opened Reflux, closed it, and later found Reflux listed under Task Manager's Background processes. The screenshot showed two Reflux entries, each using approximately 22 MB. User could not reproduce the behaviour on their own PC. Important: this is not a report that Reflux is classified as a background process while its window is open; the reported issue is that it appears to remain after closing. Investigate: executable paths, PIDs and parent/child relationships; whether the two entries are instances, JVM processes, or helpers; whether the window closes or hides; non-daemon threads; native libmpv resources; a tray component; particular operations or Windows configurations. Do not assume Task Manager classification alone proves a defect; establish actual process lifecycle first.

**Steps to reproduce.** Reported: open Reflux on the tester's PC, close it, later look in Task Manager. Attempted (below) on the owner's machine without success.

**Expected behaviour.** Closing the last window ends Reflux unless a designed, visible background operation is active.

**Actual behaviour.** On the tester's PC: two ~22 MB "Reflux" entries after closing (reported). On the owner's machine: none (19 attempts).

**Acceptance criteria.** The report explained by evidence (a process listing from an affected machine, or a reproduction), and fixed if it is a defect; closing during playback and with a hung engine tested.

**Work record**

- **Investigation findings:** a packaged Reflux is two processes, the launcher (5 threads) and the application (~100 threads, ~500 MB working set on an empty library) as its child; this is what Task Manager shows as two entries *while running*. Code: every Reflux thread is a daemon; children are `reg query` (2 s bound) and the folder picker; `Main` waits for `finishPlayback()` (5 s patience) then `exitApplication()`. 19 rounds (packaged, scratch `REFLUX_HOME`, WM_CLOSE to the window; 5 + 7 Phase 1 tree, 7 HEAD): the application exited 0.70–0.82 s after close, the launcher within 10 ms with code 0, nothing left. The report's two ~22 MB entries match neither a running application nor this pair as measured.
- **Root cause:** not established. **Not explained** and not resolved.
- **Implementation:** none (no evidence to justify a change).
- **Tests:** none added; measurement script (first rounds closed the launcher, which has no window; not counted).
- **Physical/device verification:** the 19 rounds, and the 5 closes during playback, ran on the owner's physical Windows machine.
- **Evidence:** VERIFICATION.md, "Phase 1", B-026 (with the tester procedure: `Get-CimInstance Win32_Process | ? ExecutablePath -like '*Reflux*' | select ProcessId,ParentProcessId,ThreadCount,CreationDate,CommandLine`, plus a support report, and whether something was playing).
- **Closing during playback (Phase 1 closeout, 2026-11-19):** the packaged app (`createDistributable` of `556887b`), a scratch library with one local film, five rounds: started, the film played (Tab, Enter; screenshot of each round with the clock running; `libmpv-2.dll` loaded in the application process), then WM_CLOSE to the window as the title bar's X sends. Before closing: the launcher (5 threads, 8 MB) and the application (160–168 threads, 595–646 MB). Every round: both processes gone 738–816 ms after the close, launcher exit code 0, nothing left. Still not reproduced; the report is still not explained.
- **Outstanding work:** a hung engine (the 5 s release patience); the tester's process listing if it recurs (procedure in VERIFICATION.md); an attempt on a second Windows machine.
- **Reproduced (RC 1 Part 2, 2026-12-06; VM `Reflux-QA-Windows-11`, a clean Windows 11 Home 10.0.26300; the installer built from `e4f6cb1`):** with a film paused in the mini-player, `taskkill /im Reflux.exe` (no `/f`) sent its close to both processes, the launcher included. The application (270 MB) ended within 15 s; the **launcher (PID 9024, four threads, 12 MB) stayed, without a child, for the more than six minutes it was watched**, until it was ended with `/f`. While it stayed, the silent uninstaller refused (exit 1) and the installer refused (exit 7, "Reflux is open"), since the launcher holds `Reflux.exe`. Alt+F4 on the window, and a close sent to the application alone (`taskkill /pid` of the child), ended both processes each time (three times). Listings: `docs/verification/rc-1-part-2-windows-vm/logs/b026-first-pass/`.
  - **What it suggests (not established):** the launcher does not end when its application ends if it has itself been asked to close. Windows sends such a close to every process of an application from Task Manager's "End task" on the group, from `taskkill` and from some uninstall and update tools, which would leave one launcher per such close: the tester's "two entries of about 22 MB" could be two of them. The earlier rounds that closed the launcher (this entry's first measurement, "not counted") are the same path.
  - **Not done:** the launcher's source path (jpackage's) not traced; End task from Task Manager not tried; no fix. Status set to Investigating; whether it is a V1.0 blocker is the developer's decision.
- **Root cause (established 2026-12-06, VM; the reproduction turns on and off with it).** The Windows launcher of JDK 21's jpackage (`src/jdk.jpackage/windows/native/applauncher/WinLauncher.cpp`, jdk21u) restarts itself whenever `PATH` lacks the image's `app` folder, which is always for Reflux: it starts the application as a second `Reflux.exe` in a job with `JOB_OBJECT_LIMIT_KILL_ON_JOB_CLOSE`, waits for it on a worker thread, and runs a message loop, `GetMessage(&msg, hwnd, …)`, filtered to a hidden message-only `STATIC` window of its own. `taskkill` without `/f`, by name or by the launcher's process, posts `WM_CLOSE` to that window; the default handling destroys it; `GetMessage` then fails with error 1400 (invalid window handle); the launcher's error handling closes the job, which **ends the application at once** (0.09 to 0.16 s after the close, where a close through the window takes 0.7 to 1.4 s, so what was playing is not saved), and the GUI launcher reports the error in **two "GetMessage() failed. System error [1400]" message boxes** titled `Reflux.exe`, waiting for OK, holding `Reflux.exe` open, so Setup (exit 7) and the uninstaller (exit 1) say Reflux is open. Matrix, eight ways of closing, each from a fresh start with its own `REFLUX_HOME`, idle (`logs/b026-cause-and-fix/matrix.txt`): Alt+F4 (`WM_SYSCOMMAND SC_CLOSE`), `WM_CLOSE` to the window, `taskkill /pid` of the application, `taskkill /f` of either process: both ended, nothing left; **`taskkill /pid` of the launcher, `taskkill /im Reflux.exe`, and `WM_CLOSE` posted to the launcher's hidden window alone: the application ended in 0.1 s and the launcher stayed behind the two boxes** (bounded at 40 s, then ended with `/f`). JDK 25's launcher, used the same way, does the same (`proto-restart.txt`): the code is unchanged upstream. Task Manager's End task (Windows 11 26300) ends Reflux forcibly (exit code 1, like `taskkill /f`; `taskmanager-end-task.txt`, on the fixed build), so it is not one of the failing paths; on the old build it was not tried. The tester's two entries of about 22 MB match a launcher left this way (19 to 39 MB measured), but no listing from their machine exists: consistent, **not established**.
- **Fix.** `desktop/app/build.gradle.kts`, `windowsLauncher` (`WindowsLauncher`): the launcher of a later jpackage, which starts the Java runtime in its own process when the configuration says `win.norestart=true` (`[Application]`, JDK-8340311, JDK 24 onwards): a pinned Temurin 25 toolchain's jpackage makes it, branded as jpackage brands it (name, icon, FileVersion 0.9.33, FileDescription Reflux, vendor, copyright), and `packageDesktopArchive` puts it in place of the image's `Reflux.exe` and adds the line to `app/Reflux.cfg`. The runtime packed with Reflux is still Temurin 21; the installer, which installs the archive's contents, needs no change. Reflux becomes **one process**: a close sent to it by any means is a close of its window. Nothing in Reflux depended on the second process (`jpackage.app-path`, the Steam launcher path and single instance read the current process, which is `Reflux.exe` either way); libmpv and Skiko load by full path.
- **Tests.** `tools/release/check_windows_lifecycle.ps1`, run by the Release workflow on the Windows archive it builds ("Reflux closes as one process"): unpacks it, and for `taskkill /pid`, `taskkill /im` and the window's close, each twice, starts Reflux with its own data folder, requires one Reflux process, Setup's test (`install.iss`, `InUse`) seeing it, an end within 30 s with exit code 0, no message box, and nothing running afterwards. In the VM: **9 of 9 and 9 of 9** (three rounds each, two runs, 0.58 to 1.48 s); the same archive with JDK 21's launcher put back and the line removed **fails** ("2 Reflux processes, not one") (`check.txt`, `check-first.txt`; the first run of the check counted one process wrongly, a bug of the check fixed before these).
- **VM verification (`Reflux-QA-Windows-11`; not a physical machine).** The installer built from `2cbd626` with the fix (working tree; SHA-256 `3c40f42582c80bd1bbff396547b0f5d2ac346835385af18e27f7fbfcbb7888d0`) installed over the installed Reflux (exit 0; `fix.txt`). The matrix with the fixed launcher (`proto-norestart.txt`): every graceful way, `taskkill /pid` and `taskkill /im` included, ended Reflux in 0.75 to 1.0 s with exit code 0 and the files free; the forced ways at once. With a film playing (libmpv loaded in the one process): `taskkill /pid` at 0:56, 1.27 s; `taskkill /im` paused in the mini-player at 1:38, 1.12 s, and on reopening Home said "Continue watching, 1 min left", Resume; the window's close at about 2:43, 0.78 s, and on reopening the film was marked watched (`play-*.txt` and screenshots; one round, `play-sc_close.txt`, is void: the reopened Reflux of the round before was still running, so the new start handed over to it). Setup while Reflux ran: exit 7, Reflux untouched; the uninstaller: exit 1, nothing removed; after `taskkill /pid` (0.81 s): Setup exit 0.
- **Physical verification:** pending (the development machine is in use; Part 4, section 3). **Hosted (windows-2025 runner, a hosted VM):** Release run 47641415923 on `7c9faad` passed, its step "Reflux closes as one process" 6 of 6 (`taskkill /pid`, `taskkill /im`, the window; 2 rounds each; about 0.5 s, code 0). Two of its six times printed as about -13,441,029,183 s: `Process.ExitTime` read as the year 1601 once the process had gone, so the check now times the close with a stopwatch and waits with `WaitForExit`; the outcome it checks is unchanged.
- **Re-run on the B-150 build (VM, 2026-12-06):** the same check on the archive built with B-150's fix, 6 of 6, 0.76 to 0.90 s, code 0 ([`b150-build.txt`](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/logs/d2/b150-build.txt)). Alt+F4 while a film played in the mini-player closed the installed Reflux at once, during the interactive uninstall check.
- **Not done:** a hung engine (the 5 s release patience) with the fixed launcher; End task on the old build.
- **Priority recommendation.** The failing paths are external closes (`taskkill` without `/f`, by name or by the launcher; scripts and tools that do the same), not the window's own close; but where they happen the viewer loses what was playing, sees two error boxes, and cannot update or uninstall until the launcher is ended. With the fix the defect is gone in the VM; that it stays a V1.0 blocker until the fix is verified on a physical machine and in a hosted Release run is the recommendation, and the developer's decision.
- **Physical verification (RC 1 Part 4, 2026-12-09; the Windows 11 development machine, `b185284`'s Windows archive unpacked to its own folder with its own data folder; the everyday installation not running and not touched):** `check_windows_lifecycle.ps1`, 6 of 6: one Reflux process, ended within 0.67 to 0.85 s each time, exit code 0, Setup's in-use test true while running and false after ([lifecycle-physical.txt](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-4-windows/physical/lifecycle-physical.txt)). Alt+F4 while a film played: no Reflux process left, no Application-log event. In the VM the same commit's installer refused while Reflux ran (exit 7) and installed after a normal close (exit 0); Beta 3 as published still ran as two processes there, as expected of `7113a04`. Setup was not run on the physical machine (it would replace the everyday installation). [RC1-PART-4-RESULTS.md, sections 4 and 5](history/RC1-REHEARSAL.md#b-026-on-the-physical-machine).
<a id="b-027"></a>
### B-027: Separate Jellyfin libraries and aggregate views

- **Category:** Feature / product requirement · **Priority:** V1.1 product requirement in the findings document; moved into Beta 2 by the owner's phase plan (confirmation requested, below) · **Platforms:** all, with platform-specific navigation
- **Components (likely):** `sources:jellyfin` (user views, library IDs); `library` (library identity, aggregate queries); `ui` (`BrowseScreen`, `SourceLibraryScreen`, sidebar, mobile navigation)
- **Phase:** **Beta 4** (the developer's decision, 2026-12-13; see [the planning findings](#beta-4-planning-findings-2026-12-13)). Before that a V1.1 candidate (the Phase 3 work order, 2026-11-20: researched in Phase 3, not implemented) · **Status:** Fixed (automated) · **Last updated:** 2026-12-27
- **Related:** B-003 (a different problem), B-038 (filter by library), F-P1 (sidebar)

**Original description.** Support viewing separate Jellyfin libraries individually as well as aggregated Movies and Shows. For example, users may have Marvel, DC, Anime, and other libraries but still want aggregate Movies and TV views. *Expected:* aggregate Movies view; aggregate Shows view; access to each original Jellyfin library separately; appropriate library navigation and separation; desktop/TV sidebar navigation; appropriate mobile navigation; preserve original source/library identity. This was originally identified as a V1.1 candidate. Later Beta 2 scope notes include it in Phase 3. Treat this discrepancy as an owner scope decision to reconcile, not an invitation to silently change scope.

**Findings document.** Correction: this is not about genres or show taxonomy. A friend has multiple separate Jellyfin libraries, such as a Marvel library containing only Marvel movies and TV shows, alongside other libraries. Desired library model: Movies and TV Shows remain the two primary aggregated sections; media from all relevant libraries also appears in the appropriate aggregated section; each original source library remains separately accessible as its own view (Marvel movies in Movies and Marvel; Marvel shows in TV Shows and Marvel); other Jellyfin libraries are preserved similarly. Desktop/TV direction: sidebar can contain primary Movies and TV Shows plus individual source-library entries. Mobile direction: do not simply copy the desktop sidebar; reconsider the phone navigation and collection discovery experience to expose separate libraries without overcrowding the bottom navigation. Investigate: Jellyfin user views/library IDs, library content types, membership, item deduplication across aggregate and individual views, source-specific permissions, refresh and offline behaviour. Target: V1.1 candidate, not a V1.0 acceptance requirement.

**Steps to reproduce.** Not applicable (a feature).

**Expected behaviour.** As above.

**Actual behaviour.** Movies and Shows aggregate every library; each server library already has its own page under Sources (M3), but not as first-class navigation.

**Acceptance criteria.** As the expected list above, per form factor; deduplication across aggregate and library views; permissions, refresh and offline behaviour tested; walks per the matrix.

**Work record**

- **Until 2026-12-13:** researched, not implemented ([V1.1-LIBRARY-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/research/V1.1-LIBRARY-RESEARCH.md)).
- **2026-12-27, from the feature records (nothing was run again):** built in Beta 4, Run 1, as [LIB-01](product/FEATURES.md#lib-01-multi-library-membership) and [LIB-02](product/FEATURES.md#lib-02-server-libraries-in-the-main-navigation). Both records say "Implemented and verified" ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-01)), and every one of their criteria is "10 Complete" in [CRITERIA.md](product/CRITERIA.md).
- **Outstanding work:** none named by the records. This entry claims no check on a physical device.

<a id="b-028"></a>
### B-028: Media atmosphere changes have little/no visible effect

- **Category:** Bug (UX/feature) · **Priority:** Medium, provisional · **Platforms:** all
- **Components:** `design` (`ArtworkAtmosphere.kt`); `ui` (`Artwork`, `Theme`, `DetailsScreen`, `HomeScreen`, Settings)
- **Phase:** 3, step 6 · **Status:** Fixed (automated with a perceptibility threshold; rendered; no finding in the owner's walk) · **Last updated:** 2026-11-20
- **Related:** none

**Original description.** Media atmosphere/ambience functionality appears to have little or no visible effect. *Investigate:* colour extraction, active state, animation, theme integration, rendering, cache updates, intensity, and whether changes are perceptible. *Expected:* if advertised, the feature should visibly work; effects must be intentional and tasteful, not so subtle that users cannot tell it is active; document limitations if any platform cannot support it.

**Findings document.** Tester did not notice meaningful changes when media atmosphere was expected to respond to selected media. Investigate: whether active; colour extraction and application; subtlety; updates on change; caching or rendering; platform/theme differences. Expected: if enabled and advertised, it should produce a perceptible, consistent result; otherwise communicate its purpose and limitations honestly.

**Steps to reproduce.** Reported: change the selected media with atmosphere enabled; no noticeable change.

**Expected behaviour.** A perceptible, consistent, tasteful effect, or honest communication of its limits.

**Actual behaviour.** Little or no visible effect (reported).

**Acceptance criteria.** Effect measurable (colour difference between two items' backgrounds above a set threshold) and visible on each platform; limitations documented.

**Work record**

- **Investigation:** the atmosphere was working, and invisible: the page tone was the artwork's dominant hue at lightness 0.2 and saturation 0.45, washed over the near-black page at **22 %**, which moves each channel by a few levels (a red work: about (24, 14, 14) against (10, 10, 10)). The UI test held it to a colour distance of 0.03, which passed while testers saw nothing.
- **Fix:** the wash is **60 %** (`ATMOSPHERE_STRENGTH`): a red work's page is about (49, 21, 21). The tone's lightness is unchanged, so primary text stays above 7:1 on it (`ArtworkAtmosphereTest.atmosphereIsAlwaysABackground`, `VisualSystemTest`). Still off by default, still only Home's hero and a title's page, as Settings says; the transition is the page's own colour animation, instant under reduced motion (`MotionPolicy`).
- **Tests:** `VisualSystemTest.mediaAtmosphereIsOffByDefaultAndAWashWhenOn` now requires a colour distance above 0.08 (perceptible) besides saturation and the 7:1 contrast; it passes. Renders `m4-atmosphere-off` / `-on` looked at.
- **Performance:** one sample of each artwork's pixels, cached (`ArtworkSamples`, held to one read per image by its test); the wash is a gradient drawn behind the page, not recomposed while scrolling. Nothing added.
- **Outstanding:** walks (TV, phone, tablet) per the matrix; owner acceptance.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-029"></a>
### B-029: Right analogue stick Trickplay navigation

- **Category:** Feature requirement · **Priority:** Medium (UX requirement) · **Platforms:** controller-capable (W, TV, F, controller P/T)
- **Components (likely):** `ui` (`PlayerControls`, input handling), Trickplay from B-030
- **Phase:** 3, step 4 (after B-030) · **Status:** Verified (physical: the owner's controller walk on Windows, 2026-11-20) · **Last updated:** 2026-11-20
- **Related:** B-030 (dependency), B-039 (mapping), F-003

**Original description.** Use the right analog stick for scene-based Trickplay navigation. *Expected:* the stick should navigate scene previews, not blindly seek by arbitrary time increments; integrate with preview selection and confirmation.

**Findings document.** Left joystick and D-pad both perform directional navigation. Right joystick currently does nothing. Desired: use the right analogue stick during playback for scene-based seeking through Trickplay previews.

**Steps to reproduce.** Move the right stick during playback: nothing happens.

**Expected behaviour.** Scene previews navigated; A confirms the seek; B cancels without seeking.

**Actual behaviour.** No action.

**Acceptance criteria.** BETA-2.md, "Acceptance criteria … Trickplay": right-stick navigation through preview timestamps; A confirms; B cancels without seeking; graceful when no previews exist.

**Work record**

- **Implementation:** docs/product/PLAYBACK.md, "Trickplay". `core/input/StickStepper` (dead zone 0.5 engage / 0.3 release, one step at once, repeats 260→70 ms by deflection, ×3 and ×8 steps after 2 and 4 s held); `PlaybackSession.rightStick` with `SceneScrub(origin, target)`: a scene is a preview picture, 10 s where there are none; playback does not move until **A** (`commitScrub`), **B** stays (`cancelScrub`), D-pad left/right fine-tune, 8 s untouched or the controller lost (`stickLost`) ends it without seeking. Only in the full player; nothing while browsing.
- **Input:** Windows reads XInput's right thumb X and the joystick API's Z axis (DualShock and other HID pads); Linux `ABS_RX` (or `ABS_Z` where the triggers are not there); Android `AXIS_Z` where it is a stick, with device removal ending the scrub. The desktop poller reports the latest value to the UI thread at most once per pass of its queue.
- **Tests:** `StickStepperTest` (6); `TrickplayUiTest`: a flick is one scene; A seeks there without pausing; B seeks nowhere and stays in the player; a lost controller and the 8 s idle end it without seeking; held, it repeats and speeds up; without previews it steps 10 s; nothing while browsing.
- **Outstanding:** walks with physical controllers (Windows: the owner's Xbox controller; Fire TV and the Pad 7 with a controller where one pairs); the Google TV emulator has no analogue stick; owner acceptance.
- **Verified, physical (2026-11-20, the owner on Windows with a controller):** a right-stick flick showed the scene preview with its time; B stayed; A went there; holding it sped up; 8 s idle cleared it; a work without previews showed the time alone. "All worked." (The "A Go here, B Stay" line was removed afterwards: B-069.)
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-030"></a>
### B-030: Trickplay previews missing

- **Category:** Feature requirement (playback UX) · **Priority:** High · **Platforms:** W L TV F P T
- **Components (likely):** `sources:jellyfin`, `sources:plex` (preview data); `ui` (`PlayerControls` timeline); `library` (cache); `playback:mpv` / Media3 (local generation, if pursued)
- **Phase:** 3, step 3 · **Status:** Verified (physical: the owner's mouse walk on Windows, 2026-11-20; Jellyfin live; Plex against the recorded format only) · **Last updated:** 2026-11-20
- **Related:** B-029, B-041

**Original description.** Playback needs scene thumbnail previews, both for mouse timeline hover and controller-driven scene navigation. *Mouse expectations:* hover over timeline positions; show the scene preview image and timestamp; update as the pointer moves; clicking/selecting the position seeks appropriately. *Controller expectations:* right stick navigates scene previews; preview selection is visible and updated; A confirms/seeks; B cancels without accidentally seeking. *Investigate:* thumbnail generation, indexing, caching, player timeline integration, sync, performance, media source capabilities, and local/remote sources. Support Jellyfin and Plex where usable preview data exists. Investigate local-file support separately. Gracefully fall back if previews are unavailable; do not break normal seeking.

**Findings document.** Moving the mouse over the playback progress/seek bar does not show preview images of scenes at corresponding timestamps. Expected mouse behaviour: hover over the seek bar; a small preview window with the scene thumbnail and the timestamp, updating as the pointer moves; seek to the chosen timestamp when selected. Expected controller behaviour: during playback, the right analogue stick moves backward and forward through scene previews shown with their timestamp in a floating window; A/select seeks there; Back/cancel exits without seeking. Source support: work with local media and supported remote sources where preview generation is possible. Fallback: if a source or media item has no Trickplay thumbnails, provide a graceful fallback rather than pretending previews are available. Note: this is a playback capability, not merely a cosmetic tooltip.

**Steps to reproduce.** Hover the seek bar during playback: no preview.

**Expected behaviour.** As above.

**Actual behaviour.** No previews.

**Acceptance criteria.** BETA-2.md, "Acceptance criteria … Trickplay": mouse hover previews with timestamp; right-stick navigation; A confirms; B cancels; thumbnails cached, never the same tile downloaded twice; Jellyfin and Plex where their data exists; sources without Trickplay handled clearly; local files investigated separately, not promised.

**Work record**

- **Research:** Jellyfin (10.9+) keeps trickplay tiles per media source and width when its administrator turns on extraction (`BaseItemDto.Trickplay`, `Videos/{item}/Trickplay/{width}/{index}.jpg`); Plex keeps a BIF index per part when its owner turns on video preview thumbnails (`/library/parts/{id}/indexes/sd`). Neither is generated by Reflux: local generation would compete with playback for the decoder and is a later investigation. Recorded in docs/product/PLAYBACK.md, "Trickplay".
- **Live check (Jellyfin 12.4.0 in Docker, `tools/ci/jellyfin-test-server.sh`, extraction turned on through its API):** the 40-minute test film's `Trickplay` answered `{"<source>": {"320": {"Width":320,"Height":180,"TileWidth":10,"TileHeight":10,"ThumbnailCount":240,"Interval":10000}}}`; sheets 0 and 2 fetched (810,762 and 369,415 bytes, `image/jpeg`), sheet 3 404, and without the token 401. Sheet 2 looked at: pictures 200 to 239 on a 10 × 10 grid, as the mapping expects.
- **Implementation:** `core/playback/Trickplay.kt` (`TrickplayManifest`, the frame mapping, `TrickplaySource`, `BifIndex`); `JellyfinSource` and `PlexSource` implement it; `ui/state/Trickplay.kt` (`TrickplayPreviews`: only the newest place loaded, older loads cancelled, a 60 ms settle before a new sheet, sheets kept encoded across playbacks in `TrickplaySheets` (32 MB) so none is downloaded twice while it fits, three decoded at most, background dispatcher); the timeline's floating preview (`TimelinePreview`) for the pointer, a dragged thumb, held seek keys and the right stick, the time alone where there are no previews.
- **Tests:** `TrickplayTest` (6: mapping, clamping, malformed manifests, BIF reading, a multiplier of zero, malformed BIFs); `JellyfinTrickplayTest` (4: the width nearest 320, the account's token, one request per version, an unreachable server asked again, malformed answers); `PlexTrickplayTest` (2); `TrickplayUiTest` (hover shows the scene, sheets fetched once, looking is not seeking, no previews shows the time alone).
- **Outstanding:** Plex against a server with generated previews (none available); walks on the matrix's platforms; owner acceptance.
- **Verified, physical (2026-11-20, the owner on Windows):** the mouse over the timeline showed the scene pictures from the Jellyfin test server; a work without previews showed the time alone.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-031"></a>
### B-031: Linux libmpv fails under non-C numeric locales

- **Category:** Bug (Linux compatibility) · **Priority:** High; potentially release-blocking · **Platforms:** L
- **Components:** `playback:mpv` (`NumericLocale`, `createHandle`, `MpvPlayer`, `MpvProbe`, `MpvDecodeProbe`); `desktop:app` (`main`); `desktop:engine` (`DiagnosticLog`)
- **Phase:** 1, step 2 · **Status:** Fixed (verified in a VM desktop session and in containers; physical Linux pending) · **Last updated:** 2026-11-19
- **Related:** B-043 (the Linux install hint)

**Original description.** libmpv 0.42.0 reports an error when launched with `LC_NUMERIC=en_US.UTF-8`: `Non-C locale detected. This is not supported. Call 'setlocale(LC_NUMERIC, "C");'`. The application had a workaround using `LC_NUMERIC=C` to launch Reflux. *Expected:* establish the C numeric locale safely before libmpv initialization as required; preserve the user's system language and regional formatting for the rest of the application; avoid forcing the entire application into English or changing all user locale settings; log a meaningful error when needed without flooding logs; investigate Wayland/XWayland separately where relevant, without claiming it is the cause unless confirmed. *Investigate:* initialization order, native library calls, locale safety, Compose/JVM/native interactions, and desktop packaging.

**Findings document.** Source: friend's investigation/report supplied on 18 November; not yet independently verified by the Reflux developer. Reported environment: Linux, libmpv 0.42.0, `LC_NUMERIC=en_US.UTF-8`. Reported error: `Non-C locale detected. This is not supported. Call 'setlocale(LC_NUMERIC, "C");' in your code.` Reported behaviour: Reflux finds installed libmpv but cannot initialise it, preventing playback. Reported workaround: `LC_NUMERIC=C ~/Downloads/reflux-0.9.0-beta.1-linux-x64/bin/Reflux`. Likely root cause: the process inherits a non-C numeric locale, and libmpv initialisation does not establish the required C numeric locale first. Required: reproduce on a supported distribution; establish the C numeric locale safely before libmpv starts; verify playback without the workaround; preserve the user's language and formats; log the actual libmpv error; avoid flooding logs on repeated Play. Additional findings: the log said only that libmpv was found but could not be initialised; repeated attempts repeated the errors; Wayland/XWayland is a possible later issue, to investigate only if playback still fails or video stays black after the locale fix. The environment-variable workaround is diagnostic, not the desired product fix.

**Steps to reproduce.** Linux with any `LC_NUMERIC` other than "C" (`en_US.UTF-8` as much as `de_DE.UTF-8`): start the tarball and press Play. Reproduced in WSL2 under `de_DE.UTF-8` (22 of 24 engine tests failing on HEAD).

**Expected behaviour.** libmpv starts under the person's locale, with everything but `LC_NUMERIC` untouched; a meaningful, non-repeating log.

**Actual behaviour (before the fix).** `mpv_create()` returned NULL ("Non-C locale detected"); the log said only "libmpv was found but could not be initialized", once per Play press.

**Acceptance criteria.** libmpv starts under a non-C numeric locale without the workaround; language and formats preserved; Windows unchanged; repeated errors do not flood; verified on a physical Linux desktop under `en_US.UTF-8` and `de_DE.UTF-8`, with local and Jellyfin playback.

**Work record**

- **Investigation findings:** `mpv/client.h`: "The LC_NUMERIC locale category must be set to "C"", and `mpv_create()` returns NULL otherwise. On Linux the JVM adopts the person's locale for every category before `main()`. `setlocale(LC_NUMERIC, "C")` alone makes libmpv work with `LC_CTYPE` still the person's. An AWT window with focus on Xvfb did not set it back (no real input method available, so it is re-checked anyway).
- **Root cause:** established (the probe, and the before/after engine tests).
- **Implementation:** `NumericLocale` (`playback:mpv`): on Linux, through libc via JNA, if `LC_NUMERIC` is not "C" it is set to "C" (only that category; Java's `Locale` untouched); first thing in `main()`, and re-checked before every engine and probe (written only if something changed it); Windows untouched. Failures say why; `DiagnosticLog` counts identical repeats instead of writing them again. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** `NumericLocaleTest` (new); `DiagnosticLogTest` (3).
- **Automated verification (Windows):** `:playback:mpv:test` all passed; `NumericLocaleTest` 4 + 1 skipped (Linux-only); `DiagnosticLogTest` 3/3.
- **Desktop/OS-specific verification (VM and containers, not physical):** WSL2 Ubuntu 24.04, libmpv 0.37, `de_DE.UTF-8`: HEAD `MpvEngineTest` 22 of 24 failed; fixed tree 24/24 and `NumericLocaleTest` 3 + 1 skipped, 50 engines made and destroyed, a real file played at speed 1.5. Packaged tarball in Docker containers under `de_DE.UTF-8`: engine started on Ubuntu 22.04, Ubuntu 24.04, Debian 12, Fedora 41; Arch started its engine (image has no locale data, so the locale case was not exercised); playback through the CLI to the end on Ubuntu 22.04 and 24.04.
- **Desktop session in a VM (Phase 1 closeout, 2026-11-19; a VM result, not physical):** the Ubuntu 26.04 QA VM (`Reflux-QA-Ubuntu-26.04`: GNOME on Wayland, Reflux's window through XWayland, VMSVGA with 3D; the distribution's `libmpv2` 0.41.0). **Before:** the released `0.9.0-beta.1` tarball (SHA-256 matching the release's SHA256SUMS) under the session's own `en_US.UTF-8`: Play printed "Non-C locale detected. This is not supported. Call 'setlocale(LC_NUMERIC, "C");'" and logged "libmpv was found but could not be initialized": the tester's report, reproduced. **After:** the tarball built from `556887b`, no workaround: under `en_US.UTF-8` the film played (clock seen advancing 00:00:06 → 00:00:21), the log said "The numeric locale was en_US.UTF-8; it is C for libmpv (language and formats are unchanged)" and reported the audio output; under `de_DE.UTF-8` the same, with "was de_DE.UTF-8". The CLI's probe under `en_US.UTF-8` read the film's streams through libmpv. The version line showed the measured `1920 × 1080` (B-024's technical line).
- **Physical/device verification:** none. No physical Linux desktop is available to the agent.
- **Regression testing:** full `./gradlew check` (Windows) passed; the Windows engine tests unchanged.
- **Evidence:** VERIFICATION.md, "Phase 1", B-031 and Workstream 12; "Website documentation portal…" (Arch, the wording correction).
- **Outstanding work:** a physical Linux desktop under `en_US.UTF-8` (as reported) and `de_DE.UTF-8`, local and Jellyfin playback, ideally libmpv 0.42.0 as reported (owner check; the VM had 0.41.0). Wayland: the VM's session was Wayland with XWayland and the picture showed, so nothing points at it.
- **RC 1 Part 1 (2026-12-04):** **Verified (Linux VM)**: on `935c4d4` the log shows `de_DE.UTF-8` switched to C for libmpv, and playback ran. Physical Linux is not required (DECISIONS.md, 2026-12-04) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-032"></a>
### B-032: Disconnected-source badge overlaps poster/watch indicator

- **Category:** Bug (UI) · **Priority:** Medium · **Platforms:** P T (potentially others)
- **Components (likely):** `ui` (`Artwork` card badges)
- **Phase:** 2, step 16 (with B-009) · **Status:** Fixed (automated; device walk below) · **Last updated:** 2026-11-19
- **Related:** B-009, B-005, B-033

**Original description.** The disconnected-source indicator text (e.g., "Not connected…") is truncated or overlaps the watched/checkmark indicator. *Expected:* a compact, responsive, accessible treatment; avoid collision between source connectivity state and watched state; ensure both remain understandable on narrow layouts.

**Findings document.** Evidence: multiple screenshots supplied on 18 November. The "Not connected…" source-status badge appears over poster artwork and is truncated with an ellipsis. The watched checkmark can overlap the same badge. Expected: status understandable without covering poster content; watched state distinguishable; indicators never collide; readable at phone and tablet sizes. Investigate: badge placement, width constraints, priority, icon positioning, responsive card layouts and whether the status should be a compact icon or another treatment. Design direction: avoid long, truncated toast-like labels over posters; consider a compact, consistent status treatment with accessible explanation.

**Steps to reproduce.** Disconnect a source on Android; look at its posters: a truncated "Not connected…" badge, overlapped by the watched checkmark (reported, with screenshots).

**Expected behaviour.** Compact status and watched state that never collide.

**Actual behaviour.** Truncated badge over artwork; checkmark overlap (reported).

**Acceptance criteria.** Badge and checkmark bounds never intersect at phone and tablet sizes (layout test); accessible description; device walk.

**Work record**

- **Fix:**
  - "Not connected" is a small round mark (the offline icon) at the card's top start, and watched the same mark with a check at its top end.
  - Both are 22 dp with an 8 dp inset, so they need 60 dp, and the narrowest poster is 112 dp: they cannot meet or be cut short.
  - Not connected also dims the artwork.
  - The words are in the card's description ("…, not connected, watched") for a screen reader, and in full on the work's page.
- **Tests:** `CardLayoutTest.aCardsStateMarksNeverMeetOnTheNarrowestCard`.
- **Device evidence before the fix:** the store build on the Phone 2a showed "Not connec…" truncated on every poster (screenshot, 2026-11-19).
- **Outstanding:** a device walk with a disconnected source; owner acceptance.
<a id="b-033"></a>
### B-033: Orphan favourites after source removal

- **Category:** Bug (data integrity/UX) · **Priority:** Medium · **Platforms:** reported Android; the library rules are shared
- **Components:** `library` (`favorites()`, availability); `ui` (`DetailsScreen` `Gone` page, Home shelf)
- **Phase:** 1, step 6 · **Status:** Verified (physical phone and tablet; owner acceptance pending) · **Last updated:** 2026-11-19
- **Related:** B-032 (disconnected-source display)

**Original description.** Removing a source can leave orphaned favourites that point to media no longer in the library. Selecting them produces a "no longer in library" type of message. *Expected:* provide a way to manage and remove orphaned favourites; distinguish temporarily disconnected sources from permanently removed sources; do not silently delete favourites without appropriate handling; preserve favourites when a source is temporarily unavailable.

**Findings document.** Evidence: screenshots supplied on 18 November. Jungle Book remains in Favorites after its original demo library/source was disconnected and removed. Selecting it opens "This is no longer in your library". Expected: a favourite whose item is no longer available should have a clear management path; the user must be able to remove the stale favourite without reconnecting the old source. Investigate: favourite persistence, source removal, item identity, tombstones/orphan records, stale UI cache and deletion semantics. Do not silently delete user favourites merely because a source is temporarily unavailable; distinguish temporary disconnection from permanent source removal and provide explicit cleanup.

**Steps to reproduce.** Favourite a title from a source; remove the source; open the favourite: "This is no longer in your library" with only Back.

**Expected behaviour.** The favourite kept and marked unavailable, removable without the source; never deleted automatically.

**Actual behaviour (before the fix).** The `Gone` page offered only Back.

**Acceptance criteria.** Favourite kept, marked, removable without the source; not returned when the source is re-added after removal; temporary disconnection keeps it playable on return; other profiles untouched.

**Work record**

- **Investigation findings:** `favorites()` resolved item rows without regard to versions; Details' model had no visible version, so the page was `Gone`. Favourites are profile state and correctly survived.
- **Root cause:** established in code.
- **Implementation:** the `Gone` page says it is a favourite (or in a collection) and offers "Remove from favorites"; favourite cards with nothing to play are marked "Not available". Nothing deleted automatically. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18.
- **Tests added or modified:** `UnavailableFavoritesTest` (2, new); `ScreensTest` (1 new); at closeout, on-device `PhaseOneWalkOnDeviceTest.aFavouriteOfARemovedSourceIsKeptAndCanBeRemoved` (the reported case through the real activity).
- **Automated verification:** `:library:jvmTest --tests UnavailableFavoritesTest` 2/2; `:ui:jvmTest --tests ScreensTest` 23/23. Windows.
- **Physical/device verification (Phase 1 closeout, 2026-11-19):** the reported case on the Phone 2a and the Pad 7 (debug build beside the store build): a favourite film; its source removed the way Sources removes it (`AppState.removeSource`); still a favourite; its page read "This is no longer in your library" with "Its files were moved or deleted, or its source was removed. It stays in your favorites until you remove it…" and a "Remove from favorites" button; pressed through the accessibility tree; the favourite gone. Passed on both; screenshots of each step kept (VERIFICATION.md).
- **Emulator verification:** the same walk passed on the Google TV emulator.
- **Regression testing:** full `./gradlew check` passed.
- **Evidence:** VERIFICATION.md, "Phase 1", B-033, and "Phase 1 closeout walks".
- **Outstanding work:** owner acceptance.

<a id="b-034"></a>
### B-034: Mobile search placeholder is too long and visually heavy

- **Category:** UX (polish) · **Priority:** Low to Medium · **Platforms:** P T
- **Components (likely):** `ui` (Search field)
- **Phase:** 2, step 12 · **Status:** Fixed (automated; device walks below) · **Last updated:** 2026-11-19
- **Related:** B-035, B-036, B-037

**Original description.** The search placeholder is too long, large, and bold. *Expected:* a shorter, understated placeholder with lighter visual weight and colour; entered text must be visually distinct; prefer a short placeholder rather than marquee behaviour.

**Findings document.** Placeholder "Search titles, people, genres, or…" is too long, too large, bold and prominent. Desired: shorten it (preferred over a marquee); reduce size and weight; a faded colour; entered text visually distinct from the placeholder.

**Steps to reproduce.** Open Search on a phone.

**Expected behaviour / acceptance criteria.** A short placeholder that fits without truncation at phone width; lighter weight and colour than entered text; screenshot comparison on phone and tablet.

**Actual behaviour.** As reported.

**Work record**

- **Fix:** the placeholder is "Search your library", in the body style and the tertiary colour, smaller and lighter than typed text, which keeps the field's larger, brighter title style.
- **Tests:** `ScreensTest` (Search screenshots); on device, `PhaseTwoWalkOnDeviceTest` (the short placeholder shown).
- **Outstanding:** owner acceptance.
<a id="b-035"></a>
### B-035: Mobile search chips are oversized and contain unnecessary "Try" label

- **Category:** UX (polish) · **Priority:** Low to Medium · **Platforms:** P T
- **Components (likely):** `ui` (Search suggestion chips)
- **Phase:** 2, step 13 · **Status:** Fixed (automated; device walks below) · **Last updated:** 2026-11-19
- **Related:** B-010, B-034

**Original description.** Search chips are too large, and "Try" is unnecessary. *Expected:* remove "Try", reduce chip dimensions/padding, and use an edge-to-edge scrollable row on mobile while retaining accessibility and touch usability.

**Findings document.** Suggested query chips are large, and the row begins with an unnecessary "Try" label. Desired: remove "Try"; smaller chips; on mobile, an edge-to-edge chip row; comfortable touch targets and horizontal scrolling kept.

**Steps to reproduce.** Open Search on a phone.

**Expected behaviour / acceptance criteria.** No "Try"; smaller chips with touch targets at least 48 dp; an edge-to-edge scrolling row on phones; UI test and screenshots.

**Actual behaviour.** As reported.

**Work record**

- **Fix:**
  - No "Try".
  - Suggestions are compact chips: caption-strong text, 14 dp padding, a hairline edge. Each is at least the layout's minimum target tall, so 48 dp on touch.
  - The chips are on a `LazyRow` that runs edge to edge (it bleeds through the page's margins and starts in line with them), 12 dp apart.
- **Tests:** `ScreensTest.searchSuggestsAndAdmitsWhenNothingMatches` (no "Try"); `CardLayoutTest.suggestionChipsKeepTheirRingsApartAndScrollWholeIntoView`; on device, chip height ≥ 48 dp.
- **Outstanding:** owner acceptance.
<a id="b-036"></a>
### B-036: Mobile search/IME lifecycle breaks navigation

- **Category:** Bug (mobile UI/navigation) · **Priority:** Medium · **Platforms:** P T
- **Components (likely):** `ui` (Search, navigation scaffold, `CompactNavigation`); `android:app` (window insets, `adjustResize`)
- **Phase:** 2, step 11 · **Status:** Fixed (automated; device and emulator walks below) · **Last updated:** 2026-11-19
- **Related:** B-034, B-035, B-037, B-025

**Original description.** Search interaction can cause vertical shifts, missing back controls, and disappearing bottom navigation after the keyboard is dismissed. *Expected:* stable search layout; predictable keyboard resize/insets; clear back-button behaviour; correct distinction between dismissing the IME and leaving Search; bottom navigation remains correct after keyboard dismissal; query is preserved where appropriate.

**Findings document.** Entering Search shifts the UI as the keyboard appears; no obvious in-app back button; after dismissing the keyboard the bottom navigation bar disappears; recovery needs the Android back gesture. Expected: Search a stable destination; predictable resize; navigation available (or an intentional replacement) with the keyboard hidden; Back tells dismissing the keyboard from leaving Search; no layout jumps or lost query. Investigate: Compose WindowInsets, IME animation, `adjustResize`, navigation scaffold visibility and focus state.

**Steps to reproduce.** On a phone: open Search (the UI shifts); dismiss the keyboard (the bottom bar disappears); only the system back gesture recovers.

**Expected behaviour.** As above.

**Actual behaviour.** As reported.

**Acceptance criteria.** Each expectation above checked on the Phone 2a and Pad 7 (physical), with the query kept; instrumented or UI tests where feasible.

**Work record**

- **Cause:**
  - `CompactNavigation` hid the bottom bar for as long as a field had focus (`!textInputActive`), not for as long as the keyboard was up. Putting the keyboard away with the system's Back left the field focused and the bar gone, so only the system's Back gesture recovered.
  - The next Back then only let go of the field (the desktop rule), which looked like nothing to the viewer.
  - Search is a section, so it has no Back arrow of its own.
- **Fix:**
  - The Android shell reports whether the system keyboard is up (`WindowInsets.isImeVisible` → `AppState.systemKeyboardShown`). The bar, and the mini-player's row, step aside only while it is up.
  - On a touchscreen the system keyboard takes the first Back, so the next Back navigates (and lets go of the field) instead of only letting go.
  - The query lives in `AppState` and is kept.
  - Layout: the page keeps the window's layout, and only the keyboard's inset is given to pages (unchanged since 2026-11-16).
- **Tests:** on device, `PhaseTwoWalkOnDeviceTest.searchKeepsItsNavigationAndBackTellsTheKeyboardFromLeaving`; JVM `HandheldLayoutTest` (unchanged, green).
- **Outstanding:** the Phone 2a walk (it was unplugged during this phase's walks); owner acceptance.
<a id="b-037"></a>
### B-037: Search has no designed empty state

- **Category:** UX · **Priority:** Low to Medium · **Platforms:** all, especially mobile
- **Components (likely):** `ui` (Search, and the Movies/Shows/filter empty states)
- **Phase:** 2, step 14 · **Status:** Fixed (automated; device walks below) · **Last updated:** 2026-11-19
- **Related:** B-034 to B-036, B-038

**Original description.** Search returns a plain text empty state without a designed experience. *Expected:* a deliberate, lightweight empty state with appropriate messaging and a useful next action without cluttering the interface.

**Findings document.** No-results state is plain text ("Nothing in your library matches 'abc'.") with a large empty area. Expected: a deliberate empty state: a visual, a concise explanation, a useful next action; consistent across Search, Movies, Shows, filters, and source states; lightweight.

**Steps to reproduce.** Search for "abc" in a library with no match.

**Expected behaviour / acceptance criteria.** A designed empty state with a next action, consistent across Search, Movies, Shows, filters and source states; UI test.

**Actual behaviour.** Plain text, large empty area.

**Work record**

- **Fix:** `NoResults`, a light, deliberate empty state:
  - a search mark in a soft circle;
  - "No matches for “…”";
  - "Try fewer or different words, or ask for something like “unfinished shows”.";
  - two quiet actions: Clear search (back to the field) and Browse movies.

  Movies, Shows and filters have their own empty states, which B-038 (Phase 3) revisits.
- **Tests:** `ScreensTest.searchSuggestsAndAdmitsWhenNothingMatches`; on device, `PhaseTwoWalkOnDeviceTest`.
- **Outstanding:** owner acceptance.
<a id="b-038"></a>
### B-038: Movies and Shows sorting/filtering

- **Category:** Feature / product requirement · **Priority:** Medium · **Platforms:** all
- **Components (likely):** `library` (queries, indexes); `ui` (`BrowseScreen`, settings persistence)
- **Phase:** **Beta 4** (the developer's decision, 2026-12-13; see [the planning findings](#beta-4-planning-findings-2026-12-13)). Before that a V1.1 candidate (the Phase 3 work order, 2026-11-20: researched in Phase 3, not implemented) · **Status:** Fixed (automated) · **Last updated:** 2026-12-27
- **Related:** B-027 (filter by library), B-037, B-041 (large libraries)

**Original description.** Add meaningful sorting and filtering for Movies and Shows. *Expected sorting* includes appropriate supported fields such as title, year, date added, rating, runtime. *Expected filtering* includes supported fields such as genre, year, watched/unwatched, favourites, resolution, source, library. *Requirements:* only show options supported by available metadata; Movies and Shows should have consistent, sensible behaviour; filters must be clearable/resettable; persist state appropriately; avoid unnecessary full reloads and expensive work for every filter change; test with realistic library sizes.

**Findings document.** Expected: a discoverable sort/filter entry point; sorting by title, release year, date added, rating, runtime, and other supported metadata; filters by genre, year, watched, favourites, resolution, source/library, and other meaningful fields; no unsupported or misleading filters; predictable state; obvious clearing. Investigate: existing query capabilities, metadata completeness, cross-platform UI and large-library performance.

**Steps to reproduce.** Not applicable (a feature).

**Expected behaviour.** As above.

**Actual behaviour.** No sort or filter controls in Movies and Shows.

**Acceptance criteria.** BETA-2.md, "Acceptance criteria … Sorting and filtering", and the owner's confirmed requirements: only options supported by actual data; consistent Movies and Shows behaviour; persistent state where appropriate; clear reset; no expensive repeated reloads; tested on large libraries (the 11,000-item fixture at least).

**Work record**

- **Until 2026-12-13:** researched, not implemented ([V1.1-LIBRARY-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/research/V1.1-LIBRARY-RESEARCH.md)).
- **2026-12-27, from the feature records (nothing was run again):** built in Beta 4, Run 1, as LIB-03 to LIB-07 ([LIB-03](product/FEATURES.md#lib-03-sort-movies) to [LIB-07](product/FEATURES.md#lib-07-combined-filters-clearing-and-persistence)). Their records say "Implemented and verified" ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-03)), and every one of their criteria is "10 Complete" in [CRITERIA.md](product/CRITERIA.md).
- **Outstanding work:** none named by the records. This entry claims no check on a physical device.

<a id="b-039"></a>
### B-039: Controller mapping design

- **Category:** Product decision / UX investigation · **Priority:** Medium (UX requirement) · **Platforms:** controller-capable
- **Components (likely):** `ui` (input handling, hints); docs/product/INPUT_MODEL.md
- **Phase:** 2, step 8 (with B-012) · **Status:** Fixed (mapping decided, documented, conflict-checked; hints) · **Last updated:** 2026-11-19
- **Related:** B-012, F-005, F-P2 (Y toggles the sidebar), B-029 (right stick), B-025

**Original description.** Review the current mapping. A selects, B backs, Y opens Sources, X is unused, and LB/RB/LT/RT are largely unused. *Expected investigation:* evaluate Y opening the sidebar from anywhere in the application; find a useful, distinct action for X; consider LB/RB for section/page navigation; consider LT/RT for contextual actions or playback; avoid conflicts with player controls, dialogs, text input, and platform conventions; provide controller hints; consider custom mapping as a future feature. Do not implement arbitrary mapping changes without evaluating conflicts and documenting the decision.

**Findings document.** Current: A selects; B goes back; Y opens Sources; X does nothing; LB/RB and LT/RT have no clearly useful behaviour. Proposed direction: Y opens the sidebar immediately from anywhere; X a distinct useful action; LB/RB section or page navigation; LT/RT playback or consistent contextual actions. Requirements: no conflicts with platform conventions, remotes, or player shortcuts; discoverable hints; consider configurable mappings. Status (original): proposed interaction design, not an approved mapping specification.

**Steps to reproduce.** Not applicable (a design review).

**Expected behaviour.** A conflict-checked, documented mapping with hints.

**Actual behaviour.** As "Current" above.

**Acceptance criteria.** A conflict analysis (player, dialogs, text input, remotes, platform conventions) and the chosen mapping recorded in DECISIONS.md and INPUT_MODEL.md; hints; tests per mapped action; walks on Windows, TV and Fire TV.

**Work record**

- **Decision:** INPUT_MODEL.md, "Controller mapping", with its conflict matrix (browsing, player, Reflux keyboard, gate and panels; text input, playback, Back, remotes, platform conventions, F-P2, Phase 3).
  - A, B, Start/Menu, View and LB/RB are unchanged while browsing.
  - **X is reserved** for Phase 3's Media Quick View (the owner's decision, 2026-11-19) and is unmapped while browsing and playing.
  - **Y** ~~keeps Sources~~: the sidebar toggle (F-P2), the owner's decision on the Windows walk (2026-11-19). Start and a remote's Menu open Sources.
  - **RT** closes the mini-player while it is up (B-052); it has no other browsing meaning.
  - **LT/RT** have no browsing meaning: none that is useful without a conflict.
  - **The right stick** is reserved for B-029's Trickplay.
  - The keyboard's buttons are B-023's.
- **Hints:** `browsePrompts`, shared by the phone's bar and the page bar: Select; Back (where there is somewhere to go back to); Y Sources (where Sources is not already shown and no panel is open). X is never offered.
- **Tests:** `DirectionalInputTest.theFirstPressMorphsTheLayoutAndFocusesTheMainAction` (Triangle/Y named for Sources, Square never); `KeyboardSessionTest` (the keyboard context's buttons).
- **Outstanding:** walks with physical controllers; owner acceptance.
<a id="b-040"></a>
### B-040: Home recommendations/discovery lack variety

- **Category:** Product improvement · **Priority:** Low to Medium · **Platforms:** all (Home)
- **Components:** `library` (`Home.kt`, `Library.home()` rows, smart search); `ui` (`HomeScreen`)
- **Phase:** **Beta 4** (the developer's decision, 2026-12-13; see [the planning findings](#beta-4-planning-findings-2026-12-13)). Before that a V1.1 candidate (the Phase 3 work order, 2026-11-20: researched in Phase 3, not implemented) · **Status:** In Progress (implemented in Beta 4; evidence incomplete) · **Last updated:** 2026-12-27
- **Related:** B-014, B-027

**Original description.** Improve the variety and usefulness of Home recommendations and discovery. *Potential sections* based on available metadata and watch state: because you liked…; similar content; genre-based recommendations; unwatched favourites; recently added; hidden gems; continue watching; next episode; director-based recommendations; franchise collections. *Expected:* meaningful, deterministic, and explainable selection logic where appropriate; avoid duplicate or redundant sections; avoid empty rows; avoid excessive Home scrolling; respect profile privacy and watch-state separation; do not present recommendations that lack sufficient data as if they were personalized.

**Findings document.** Investigate: deterministic sections from existing metadata and watch state (Because you liked…, similar genres, unwatched favourites, recently added, hidden gems, Continue Watching, Next Up, directors, actors, franchises), no opaque or random results. Requirements: no redundant or empty rows, no excessive scrolling; respect the active profile and its privacy boundary. Status (original): improvement request, not a confirmed defect.

**Steps to reproduce.** Not applicable (an improvement).

**Expected behaviour.** As above.

**Actual behaviour.** Home today: Continue Watching, Recently Added, Favorites, Ready to Watch, Stunning in 4K HDR, franchises, TV Shows, up to four top genres, Movies (from `Library.home()`; empty rows omitted).

**Acceptance criteria.** Each new section deterministic and explainable, with a minimum-data rule; no duplicate or empty rows; profile-separated; tests per section.

**Work record**

- **Until 2026-12-13:** researched, not implemented ([V1.1-LIBRARY-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/research/V1.1-LIBRARY-RESEARCH.md)).
- **2026-12-27, from the feature records (nothing was run again):** the rows are [HOME-01](product/FEATURES.md#home-01-discovery-rows) and [HOME-05](product/FEATURES.md#home-05-rows-that-explain-themselves). The records disagreed: their "Status today" said "Missing" until they were corrected the same day, while [CRITERIA.md](product/CRITERIA.md) names passing tests for all six criteria, four of them "10 Complete"; AC-HOME-01-3 stands at "8 Consolidated automated passed" and AC-HOME-01-5 at "7 Targeted tests passed". Not called Fixed on that.
- **Outstanding work:** the consolidated run AC-HOME-01-5 waits for.
- **2026-12-27, beside Beta 6's item 47** (Home without repeats): they are two things. This entry's rules choose rows that differ, and only keep a row from opening with the same four titles as another; a title may still be in several rows. Item 47 takes a title out of every row after the first that has it, as the last step, on the rows as they are shown, and is off unless switched on. It needs a rule of its own for a row it leaves nearly empty. **Built on 2026-12-28:** [B-338](#b-338).

<a id="b-041"></a>
### B-041: Cross-platform performance audit

- **Category:** Performance (release readiness) · **Priority:** High (V1 readiness requirement) · **Platforms:** P, T, TV (Android TV, Google TV), F, W, L
- **Components:** all (measurement harnesses: `SearchPerformanceTest`; packaged desktop timing; `am start -W` on Android)
- **Phase:** **one issue, two checkpoints**: Phase 1 step 11 (baseline) and Phase 3 step 9 (final optimisation and comparison) · **Status:** Fixed (both checkpoints recorded: the Phase 1 baseline and Phase 3's comparison, no regression where comparable; gaps named, for release verification) · **Last updated:** 2026-11-20
- **Related:** B-006, B-022, B-026 (shutdown), B-030, B-038

**Original description.** Perform a comprehensive cross-platform performance audit and establish measurable baselines and optimization criteria. *Platforms:* Android phone, Android tablet, Android TV, Google TV, Fire TV, Windows, Linux. *Audit areas:* cold startup; warm startup; first usable UI; content loading; library scanning; search; artwork and cache performance; memory use; scrolling/frame pacing; UI transitions; playback startup and transitions; CPU/GPU use; battery where applicable; shutdown; long sessions. *Test conditions:* release builds; physical devices where available; desktop operating systems; different densities and window sizes; realistic/large libraries; connected and disconnected sources. *Expected:* document measured baselines; identify bottlenecks supported by measurements; prioritize optimizations based on evidence; establish sensible regression thresholds. *Phase allocation:* baseline measurements belong in Phase 1; final optimization and repeat measurements belong in Phase 3. This is a single issue with separate checkpoints, not two duplicated issues.

**Findings document.** Areas to measure: cold and warm startup; first usable screen; first library content; large-library scan and metadata; search latency; artwork loading, caching, memory; scrolling and frame pacing; navigation transitions; playback startup, buffering, seeking, recovery; CPU, memory, GPU, battery; background work and shutdown; long-session stability and memory growth. Test matrix: physical devices, representative desktop hardware, densities and resolutions, large libraries, connected and disconnected sources. Expected output: measured baseline, bottleneck evidence, platform findings, regression thresholds. Do not optimise on assumptions or one device. Compare release builds, not only debug builds.

**Checkpoint 1: baseline (Phase 1). Status: recorded, with the gaps named below** (every platform has numbers: Windows, Android phone, tablet and Fire TV physical, Google TV on the emulator, Linux in a VM).

| Area | Platform | Measured | Kind |
| --- | --- | --- | --- |
| Start to window (packaged, empty library, 7 runs) | Windows | HEAD median 2.7 s, Phase 1 tree 2.6 s; first cold run 5.0–5.2 s | Physical (development machine) |
| Working set at 6 s | Windows | median 492 MB (HEAD), 500 MB (Phase 1) | Physical |
| Close to both processes gone | Windows | 0.71–0.80 s (HEAD), 0.71–0.82 s (Phase 1) | Physical |
| Release cold start (`am start -W -S`, store build, 7 runs) | Phone 2a | median 347 ms, p95 1,283 ms (one outlier; others 313–412) | Physical |
| | Pad 7 | median 302 ms, p95 397 ms | Physical |
| | Fire TV Stick 4K Plus | median 480 ms, p95 517 ms (6 of 7 runs reported) | Physical |
| | Google TV (`0.9.0-alpha.2` under the store ID) | median 238 ms, p95 419 ms | **Emulator** |
| Local search (11,000-item fixture) | JVM on Windows | see [B-006](#b-006) | Physical (JVM) |
| Start to window (packaged, empty library, 7 runs; run 1 after a page-cache drop) | Linux (Ubuntu 26.04 QA VM, GNOME/XWayland, 4 vCPU, 8 GB) | cold 6.45 s; warm 2.84–3.35 s; median of 7: 2.90 s | **VM** |
| Resident memory at 6 s (one process on Linux) | Linux VM | warm 676–721 MB (cold run 346 MB, its window just up) | **VM** |
| Close (WM_DELETE) to process gone | Linux VM | 454–709 ms, one run 2,046 ms; median 591 ms | **VM** |
| Memory after a cold start (store build, `dumpsys meminfo` TOTAL PSS at 6 s, 3 runs) | Phone 2a | 300, 323, 367 MB | Physical |
| | Pad 7 | 273, 282, 326 MB | Physical |
| Frame pacing scrolling Home (store build, `dumpsys gfxinfo`, 16 swipes, 3 runs) | Phone 2a | 2,780–2,824 frames; janky 0.04–0.43 %; p50 10 ms, p90 14–17 ms, p95 21 ms, p99 40–46 ms | Physical |
| | Pad 7 | 1,260–1,352 frames; janky 0.16–0.22 %; p50 13 ms, p90 18–22 ms, p95 30 ms, p99 36–38 ms | Physical |
| Close during playback to both processes gone (5 rounds) | Windows | 738–816 ms (B-026) | Physical |

The store build is `0.9.0-beta.1` (release), with the owner's own library as installed (its size was not read); the frame figures are Home only. Not measured yet: an Android release build of the Phase 1 code (none can be installed beside the store build without replacing it), Linux on hardware, scrolling frame times beyond Home and on TV, Android CPU, GPU, battery, large-library scans on devices, artwork, playback start and transitions, long sessions; regression thresholds not set. Macrobenchmark recommended for M12, at its cost (a module, an AndroidX dependency, a benchmark build type).

**Checkpoint 2: final optimisation and comparison (Phase 3). Status: recorded where a like-for-like comparison is possible; gaps named.**

| Area | Platform | Phase 1 | Phase 3 (2026-11-20) | Kind |
| --- | --- | --- | --- | --- |
| Start to window (packaged, empty library, 7 runs) | Windows | median 2.6 to 2.7 s; cold 5.0 to 5.2 s | median 2.23 s; cold 5.09 s | Physical (development machine) |
| Working set at 6 s | Windows | 492 to 500 MB | 446 to 490 MB | Physical |
| Close to processes gone | Windows | 0.71 to 0.82 s | 0.68 to 0.71 s | Physical |
| Start-up breakdown | Windows | none | environment 0.78 s; first composition to window 0.70 s; window to first frame 0.31 s | Physical |
| Local search, 11,000 items | JVM | B-006's fix | unchanged code path; `SearchPerformanceTest` in the full check | Physical (JVM) |
| Trickplay | Jellyfin 12.4.0 (Docker), JVM | none | a version described in one request; sheets 0.37 to 0.81 MB each, fetched once and kept | Container server |

- **Rendering cost of Phase 3's features:**
  - The keyboard's morph places about 60 keys from animated values read at placement (no recomposition per frame).
  - Trickplay decodes at most three sheets, off the UI thread.
  - Atmosphere samples each image once (unchanged).
  - A static composition local that would have recomposed every page on each recomposition of the root was found and fixed before commit (`LocalQuickView`).
- **Not measured again, and why:**
  - **Android cold start:** the store build on the devices is still `0.9.0-beta.1`, so measuring it again says nothing about Phase 3's code, and no release build of Phase 3's code can be installed beside it. The debug build's times are not comparable.
  - **Linux:** the QA VM was not run in Phase 3.
  - **Frame pacing, CPU, battery:** not measured.
  - Regression thresholds are not set. Macrobenchmark is still recommended for M12.
- **Conclusion:** no regression where a like-for-like comparison exists; no bottleneck established beyond the desktop start-up breakdown (B-022).

**Acceptance criteria.** Every audit area measured on the matrix's platforms with method, device, OS, build and commit, sources, cold/warm, run count, median and P95, and the physical/emulator/VM distinction; bottlenecks evidenced; optimisations prioritised by evidence; regression thresholds set; the Phase 3 run compared with this baseline.

**Work record**

- **Investigation findings:** as the table. The desktop is a launcher plus a JVM child (B-026).
- **Root cause:** not applicable yet (no bottleneck established except local search, B-006).
- **Implementation:** measurement procedures only.
- **Tests added or modified:** `SearchPerformanceTest` (B-006).
- **Evidence:** VERIFICATION.md, "Phase 1", Baselines (WS11).
- **Outstanding work:** the unmeasured areas above; thresholds; then Phase 3's checkpoint.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-042"></a>
### B-042: Controller focus and mouse hover conflict

- **Category:** Bug (UI/controller interaction) · **Priority:** To be determined (master tracker prompt); "Major" in the master prompt that first reported it (see owner decisions) · **Platforms:** controller-capable desktop layouts (W, and L)
- **Components (likely):** `ui` (`Artwork` card focus/hover state, `Focus`)
- **Phase:** **3** (the owner's Phase 3 work order, 2026-11-20: "reverify B-042 as part of the bug sweep") · **Status:** Verified (physical: the owner's walk on Windows with a controller and a mouse, 2026-11-20) · **Last updated:** 2026-11-20
- **Related:** B-025, B-009, B-015

**Original description.** When controller focus expands a media card, moving the mouse over a different card can cause hover behaviour to interact incorrectly with the previously focused card, producing flicker or confusing expansion behaviour. *Expected:* controller focus and mouse hover must coexist predictably; moving the mouse should not cause the previous controller-focused card to incorrectly behave as hovered; focus and hover state must remain separate and correctly managed; avoid globally disabling hover as a simplistic fix. *Recommended phase:* Phase 2, alongside B-025 shared focus architecture. This is a recommendation, not yet an owner-confirmed allocation; record it as pending approval.

**Master prompt (2026-11-19), as first registered in BETA-2.md.** Severity: Major. When browsing movie cards with a controller, the focused card expands into its highlighted state. If the pointer rests near the edge of another card when controller focus moves, pointer hover can activate the previously focused card, competing with controller focus; the visual state changes repeatedly and flickers. Expected: controller focus and pointer hover never fight over a card's state; moving focus never makes the previous card flicker; mouse hover works normally when the mouse is in use; switching between mouse and controller is predictable; controller navigation and focus accessibility preserved. Test controller-only use and simultaneous mouse and controller input. Investigate the interaction architecture; do not globally disable hover.

**Steps to reproduce.** On Windows: browse cards with a controller with the pointer resting near the edge of another card; move focus: the previous card flickers between states (reported).

**Expected behaviour.** As above.

**Actual behaviour.** Flicker and competing expansion (reported).

**Acceptance criteria.** Focus and hover held as separate states; no flicker in a UI test that moves focus with the pointer resting on another card; controller-only and simultaneous input walks on Windows; hover not disabled globally.

**Work record**

- **Reverification (2026-11-20):** the work order believed B-042 fixed. **It was not:** `Pressable` still computed `active = hovered || ring`, and a card's lift (`liftedBy`) still lifted on hover whatever the modality, as recorded under B-025.
- **Reproduced:** `CardLayoutTest.aRestingPointerNeverLiftsACardWhileAControllerHasFocus` rests the pointer on a card, then moves focus with the controller; with the old rule the card under the pointer stayed lifted beside the focused one (the test failed: two lifted cards in one row).
- **Root cause:** hover and focus were one "active" state, so a resting pointer was a second focus while a controller drove.
- **Fix:** `LayoutProfile.hoverShows` (true only while the modality is POINTER); `Pressable` and `liftedBy` count hover only then. Hover is not disabled: it shows again once the pointer is moved (the test checks this too). Focus rings are unchanged (`showsFocus`).
- **Tests:** the test above, failing before the fix and passing after; `CardLayoutTest` 5/5 (Windows JVM, 2026-11-20).
- **Outstanding:** a walk on Windows with the mouse and a controller together (VERIFICATION.md, "Phase 3"); owner acceptance.
- **Beta 3 Phase 2 (2026-11-30):** nothing of it changed; `CardLayoutTest` green in the full check. The owner's verification stands.

## Issues: original feature findings (F-001 to F-005)

Feature proposals, kept apart from bugs. The confirmed defaults are acceptance criteria, not preferences (BETA-2.md, "Acceptance criteria the owner set"; CLAUDE.md).
- **Verified, physical (2026-11-20, the owner on Windows):**
  - With the mouse resting over another card while the controller moved, only the controller's card lifted and was outlined; the hovered card stayed flat.
  - Moving the mouse again brought hover back.
  - The owner's words: "This is correct. I like this behaviour." Kept as it is.

<a id="f-001"></a>
### F-001: Interface haptics

- **Category:** Feature · **Platforms:** Android phone and tablet with haptic capability
- **Components (likely):** a new central haptics service (`ui` / `android:app`), Settings
- **Phase:** 2, step 10 · **Status:** Fixed (automated; device walk below) · **Last updated:** 2026-11-19
- **Confirmed default:** **OFF**: the user must explicitly enable it in Settings.
- **Related:** F-002, F-003 (independent of it)

**Original description.** Add optional interface haptic feedback for actions such as focus, selection, navigation, and errors. *Requirements:* subtle, purposeful feedback; no repeated vibration tied to animation frames or continuous rendering; capability-aware behaviour; centralized haptics service/gateway; every vibration request must check the user's preference centrally to prevent feature code from bypassing the preference; no device vibration whatsoever before opt-in.

**Findings document.** Optional interface haptics (research proposal, not approved): feedback for focus movement, selection, confirmation, dialogs, navigation boundaries, errors; subtle and restrained; never on every animation frame; platform APIs with capability-aware fallbacks.

**Acceptance criteria.** Off by default; explicit opt-in in Settings; absolutely no device vibration before opt-in; one central service enforces the preference on every request and no feature can bypass it (a test that fails if code reaches the platform vibrator outside the service); capability-aware; subtle; never repeated per animation frame; controller input never triggers device vibration; settings persist and behave the same on every platform; unsupported hardware disables the option or explains why. Physical phone and tablet checks.

**Work record**

- **Implementation:**
  - **Through the same gateway:** interface haptics **off by default** (kept as `interface_haptics=on` only once turned on), for touch only. A controller never makes the device vibrate.
  - **Android:** `AndroidDeviceHaptics`, the platform's own effect on the window (`CONFIRM`, `REJECT`, `CLOCK_TICK`), so the system's touch-feedback setting applies too. Television: none.
  - **The toolkit's own haptics** (`LocalHapticFeedback`, which Compose's text selection uses) are routed into the gateway, so nothing vibrates before opt-in, even selecting text.
  - **Events:** a pull that refreshes (B-048); turning interface haptics on; a wrong PIN.
  - **Settings:** "Interface haptics", offered only where the device has a vibrator.
- **Tests:** `HapticsTest` (off by default: no vibration of any kind before opting in; only touch events; repeats limited; the source scan above).
- **Outstanding:** feeling it on the Phone 2a and the Pad 7 (physical); owner acceptance.

<a id="f-002"></a>
### F-002: Controller rumble

- **Category:** Feature · **Platforms:** supported game controllers (W, TV, F, controller P/T)
- **Components (likely):** controller input (`desktop:app` XInput, `android:app` `InputDevice` vibrator), a rumble service, Settings
- **Phase:** 2, step 9 · **Status:** Fixed (felt on Windows with a physical controller; Linux implemented and tested against a faked kernel, physical pending) · **Last updated:** 2026-11-19
- **Confirmed default:** **ON**, with a user-disableable setting. **Revised by the owner (2026-11-19, final verification brief):** controller UI haptics are required, on by default, on **Windows and Linux**; Android interface haptics stay off and opt-in, and are not the same thing. Unsupported controllers must not produce errors or unusable behaviour.
- **Related:** F-001, F-003, B-025

**Original description.** Add controller rumble feedback for suitable events. *Requirements:* detect controller rumble capability; gracefully handle unsupported devices; stop rumble immediately when controller disconnects; use appropriate intensity and duration; avoid continuous or annoying vibration; user can disable rumble; persist preference.

**Findings document.** Optional controller rumble (research proposal, not approved): compatible controllers' motors for interface confirmations and selected playback events; detect support and handle its absence gracefully.

**Acceptance criteria.** On by default; disableable globally; only on compatible controllers; capability detected; unsupported devices handled without error; stops at once on disconnect; no excessive intensity or duration; preference persisted. Physical controller checks on Windows, tablet, TV and Fire TV.

**Work record**

- **Implementation:**
  - **The gateway** (`ui/state/Haptics.kt`):
    - events `CONFIRM`, `TOGGLE`, `BOUNDARY`, `ERROR`, each with a short, light pattern and a minimum interval (a boundary at most every 450 ms);
    - rumble **on by default**, kept as `controller_rumble=off` only once it is turned off, so it persists;
    - capability checked on each request, an unsupported controller a quiet no-op, a failing platform never reaching the caller;
    - `stopRumble()` when it is turned off.
  - **Windows:** `XInputSetState` for XInput pads (`WindowsGamepads.rumble`). `GamepadInput` implements `ControllerRumble` for the controller last used, stops it after its duration from the polling thread, forgets it at once when it disconnects, and stops it on close. Joystick-API pads (DualSense, Switch Pro, generic) have no motors Reflux can drive and are not offered rumble.
  - **Linux:** ~~the joystick interface has no force feedback, so it is not offered~~ (superseded). `LinuxRumble` uses the kernel's force-feedback interface:
    - it finds the event node of the controller's joystick node in sysfs (`/sys/class/input/jsN/device/eventM`);
    - it offers rumble only where that node has `FF_RUMBLE` in `capabilities/ff` and the session may write to it (systemd's `uaccess` grants game controllers' nodes to the seat's user);
    - it uploads one `FF_RUMBLE` effect (`EVIOCSFF`), changes it in place, and plays or stops it with `EV_FF` events;
    - it closes the node, which removes the effect, on unplug, on a rescan that no longer finds it, and on close.
    - A node that cannot be opened is not asked again; no force-feedback interface at all is a quiet no-op.
  - **Android:** `AndroidControllerRumble`: the `InputDevice`'s vibrator (`VibratorManager` on 12+) for the controller last used; an input-device listener forgets one that is removed; stopped when the activity ends.
  - **Events:** a direction with nowhere to go, and on the Reflux keyboard; a wrong PIN. ~~Never moving between items.~~ Revised on the owner's walk: a light tick on each move (`NAVIGATE`, at most every 300 ms, so a held direction patters rather than buzzes), a confirmation when Select takes effect, the mini-player closed (B-052).
  - **Stop:** also when Reflux stops being the application in use (`GamepadInput`).
  - **Settings:** "Controller rumble", offered where the platform can drive motors.
- **Tests:** `HapticsTest` (on by default; off means none; repeats limited; unsupported a no-op; failures contained; stop reaches the controller); a source scan that fails if anything but the gateway's platform halves reaches a vibrator, `VibrationEffect`, `XInputSetState`, `EVIOCSFF`, or `LocalHapticFeedback.current`. `ControllerFeelTest` (2: moves tick, choices confirm, all subtle; a keyboard feels nothing; rumble off is nothing). `LinuxRumbleTest` (4: the kernel's request number; the effect and play/stop events sent; no motors, no permission, no interface; unplug).
- **Walk (Windows, physical GameSir G7 Pro, XInput, 2026-11-19), by the owner:** ticks on every move by D-pad and stick; X and Y and LT/RT give none of their own; Controller rumble off: nothing; on again: back.
- **Found by lint (full check):** the manifest lacked `VIBRATE`, so `Vibrator.vibrate` would have failed, quietly caught, on every Android device; `USE_BIOMETRIC` likewise for Forgot PIN. Both added.
- **Outstanding:** a physical Xbox controller on Windows, and a controller on the tablet and TV, to feel it and to pull the cable mid-rumble; owner acceptance.

<a id="f-003"></a>
### F-003: Video-synchronised haptics

- **Category:** Feature (experimental) · **Platforms:** supported controllers/devices
- **Components (likely):** playback audio analysis, the rumble/haptics services, player settings
- **Phase:** **none: a deferred future feature** (the owner, 2026-11-20: not part of Phase 3 or Beta 2; no release assigned; Phase 4 places it) · **Status:** Deferred (owner's decision) · **Last updated:** 2026-11-20
- **Confirmed defaults:** **OFF** by default; controller video haptics **OFF** by default; explicit opt-in required; must remain experimental and must not be enabled automatically.
- **Related:** F-001, F-002, B-029, B-030

**Original description.** Explore haptics synchronized with video content using available signal information, including audio energy, transients, frequency bands, dedicated tracks, or platform APIs. *Requirements:* volume alone must not drive constant rumble; video haptics must be independent from interface haptics; provide separate controls; intensity ceiling; rate limits/cooldowns; sensible envelopes; pause/stop/seek/error/disconnect handling; avoid unexpectedly activating when switching playback device, profile, or media; test for performance and playback impact.

**Findings document.** Optional video-synchronised haptics (experimental; not a V1 commitment): audio-derived haptics (low-frequency energy, transients), dedicated haptic tracks, or platform audio-coupled haptics; explicit opt-in, intensity limits, cooldowns, pause and mute behaviour, synchronisation, hardware detection; volume alone must not determine intensity; research Android HapticGenerator, controller vibration APIs, media haptic formats.

**Acceptance criteria.** Off by default and independent of interface haptics (enabling one never enables the other); controller video haptics off until enabled there; explicit opt-in; intensity ceiling; rate limits and cooldowns; short envelopes; pause, stop, seek, error and disconnect handled; never continuous rumble from audio volume alone; no activation on switching media, profile or output device; playback performance measured with it on.

**Work record**

- **Feasibility probe (2026-11-20, Windows, Reflux's own libmpv binding; a scratch test, not committed):** a generated file with a 60 Hz pulse for 0.25 s every 2 s (plus a quiet 1 kHz tone), played with `af=@haptics:lavfi=[lowpass=f=150,astats=metadata=1:reset=1]` and `ao=null`; `af-metadata/haptics` read every 10 ms against `time-pos`. The low band's RMS went from −62 dB to about −5 dB for each pulse, cleanly, and **every pulse was seen about 400 ms before the playback clock reached it** (pulses at 2.0 and 4.0 s seen at positions 1.60–1.92 and 3.60–3.92 s): the filter runs ahead of output by the audio buffer.
- **Conclusion:**
  - **Detection is feasible on the desktop:** low-band energy and onsets, never volume alone.
  - **Synchronisation needs the lead measured against the real output device:** WASAPI, PulseAudio/PipeWire and passthrough each add their own latency, which `ao=null` cannot show. Without that, rumble would land early by an unknown amount.
  - **Android needs a custom Media3 `AudioProcessor`** in the renderer chain: a separate piece of work. `Visualizer` needs the recording permission and is not acceptable.
  - **Passthrough (bitstreamed audio) bypasses filters:** no haptics there, and that must be said.
  - **Validation needs a controller someone can feel,** on each platform: the owner's.
- **The owner's decision (2026-11-20, Phase 3's closure):** video-synchronised haptics are deferred as a future experimental feature. They are not part of Phase 3 or Beta 2, are not to be implemented, shipped or enabled, and have no release yet. V1.2, V1.3, V1.4 and Version 2 are possible, deliberately undecided, and Phase 4's roadmap work places them ([BETA-2.md](history/BETA-2.md#phase-4-release-preparation)). Before then they need their own research, design, hardware validation, synchronisation investigation, platform analysis, safety controls, and implementation and testing plan. The findings below are kept for that work.
- **Earlier reasoning (before the owner's decision):** no haptic output was shipped in Phase 3. A setting for a feature that does not exist would misrepresent it (the acceptance requires settings that reflect behaviour), and an unsynchronised rumble is the "fake implementation" the work order rules out. The owner decides whether F-003 moves to a later phase.
- **Design for when it is scheduled:**
  1. A core `HapticDirector`, pure and tested: onsets from band energy over a running floor; an intensity ceiling; envelopes of at most 150 ms; at most one event per 250 ms; a 2 s cooldown after five in a row; stop on pause, seek, end, error, disconnect, preference off.
  2. The desktop engine adds the analysis filter only while video haptics are on, and reads its metadata at 50 Hz.
  3. Each event is scheduled for `lead + measured device latency` after its detection.
  4. An Android `AudioProcessor` feeds the same director.
  5. Off by default, separate from interface haptics, and off on controllers until enabled there (BETA-2.md, the acceptance list).
- **Outstanding:** the owner's scheduling decision; then the design above; physical validation.

<a id="f-004"></a>
### F-004: Privacy-respecting analytics

- **Category:** Feature / architecture / privacy review · **Platforms:** all
- **Components:** `core` (`dev.reflux.core.telemetry`: `TelemetryEvent`, `TelemetryContext`, `TelemetryConsent`, `ConsentStore`, `TelemetryTransport`, `TelemetryRecorder`); docs/release/PRIVACY.md
- **Phase:** **two checkpoints**: Phase 1 step 10 (architecture, schema, privacy, consent) and Phase 3 step 10 (final validation) · **Status:** In Progress (carried beyond Phase 3 by design: the foundation is implemented and checkpoint 2 validated that nothing can be sent; no provider is integrated until the owner chooses one) · **Last updated:** 2026-11-20
- **Confirmed default:** **OFF**. No data may be transmitted until explicit informed consent.
- **Related:** B-041 (performance events would carry its measurements)

**Original description.** Investigate whether useful analytics can be implemented without compromising Reflux's privacy principles. *Requirements:* prefer local logs and explicitly user-submitted diagnostics; if aggregate analytics are implemented, require informed explicit opt-in; no advertising; no fingerprinting; no cross-app tracking; no media titles, filenames, library contents, paths, server addresses, credentials, tokens, watch history, profile names, PII, or device identifiers in transmitted events; define an event schema; document each event's purpose; define retention; provide user controls for consent and withdrawal; consider deletion where applicable; review any SDK/provider, data transmission, privacy policy, and store Data Safety/legal declarations before implementation or release; no transmission before consent; verify that turning consent off prevents subsequent transmissions.

**Findings document.** Privacy-respecting analytics and diagnostics (research and product decision required): crash reporting, performance metrics, anonymous aggregate usage, user-submitted reports, opt-in beta diagnostics, each investigated separately; start with local logs and user-submitted reports; never advertising trackers, cross-app tracking, fingerprinting, personal media information, filenames, paths, server addresses, credentials, profile names, device identifiers, or watch history; documented purpose, minimal fields, retention, clear controls, accurate disclosures; assess any SDK's dependencies, network behaviour, and Data safety implications first; never a prerequisite for using Reflux.

**Acceptance criteria.** Phase 1: schema, consent, persistence interface, transport interface, off means nothing sent, provider evaluation, documentation. Phase 3: event purposes, retention, consent and withdrawal controls, deletion where applicable, actual network behaviour validated (nothing before consent; nothing after opt-out), provider/SDK, privacy policy and store declarations reviewed and updated before any collection.

**Checkpoint 1 (Phase 1): Fixed (foundation).**

- **Implementation:** a closed schema (every field an enum, a coarse bucket, or the build's context; no free text), consent `OFF` by default, installation-wide; a recorder that drops everything without consent, keeps a bounded queue, and forgets it on opt-out; a transport interface whose only implementation in any build is `TelemetryTransport.Disabled`; no SDK, no endpoint, no Settings switch while no transport exists. Commit `c1ca1d1`; DECISIONS.md, 2026-11-18 (with the provider evaluation: Aptabase recommended for evaluation behind Reflux's own transport; Firebase, PostHog SDK, Sentry, Plausible/Umami, TelemetryDeck rejected for stated reasons); PRIVACY.md, "Statistics".
- **Tests added:** `TelemetryTest`, `TelemetrySchemaTest`.
- **Automated verification:** `:core:jvmTest --tests "dev.reflux.core.telemetry.*"` 5 + 1 passed (off by default; nothing recorded or sent; the build's transport sends nothing even with a yes and makes Settings offer nothing; a yes sends one batch, a no stops and forgets; a refused or offline batch dropped once; bounded queue; buckets; every field an enum or the build's context). Nothing in the app records or sends an event.
- **Physical/device verification:** not applicable yet (nothing is sent).

**Checkpoint 2 (Phase 3): validated (2026-11-20); nothing is sent, so the validation is that nothing can be.**
- **Code paths:** `TelemetryRecorder` is constructed only in tests; no production module records an event; the only transport in any build is `TelemetryTransport.Disabled`; Settings offers no switch (nothing to consent to). Read from the code, not the documents.
- **Dependencies:** every Gradle build file, version catalogue and Android manifest searched for analytics, crash-reporting or telemetry SDKs (Firebase, Crashlytics, Sentry, PostHog, Aptabase, Amplitude, Mixpanel, Segment, TelemetryDeck, App Center, Bugsnag): none.
- **Network, on the Google TV emulator (Phase 3's debug build, a fresh start, then 30 s on Home; every TCP and UDP socket of the app's UID read from `/proc/net` every 2.5 s):**
  - two connections to `10.0.2.2:8096`, the Jellyfin server the emulator's library was set up with: a source the user added;
  - one socket listening on `127.0.0.1`: Reflux's own loopback stream server for SMB files, which nothing outside the device can reach;
  - nothing else.
- **Consent, opt-out, withdrawal, retention:** the recorder's tests (`TelemetryTest`, `TelemetrySchemaTest`) still pass in the full check: off by default; nothing recorded or sent without consent; a no stops and forgets; a bounded queue; every field an enum or the build's context. Retention and deletion stay to be set with a provider, as no data exists.
- **Documents:** PRIVACY.md ("RSX Develops: Nothing"; the statistics foundation, with no transport and no switch), the website's privacy page (no analytics), and the code agree. No change was needed.
- **Outstanding (unchanged, the owner's):** a provider and its data contract; then the transport, the Settings switch, PRIVACY.md, the website's privacy page, and the store declarations, before anything is sent.

**Outstanding work.** The owner's provider approval and data contract; retention; the Settings switch (only with a transport); PRIVACY.md, the website's privacy page, Play's Data safety and Amazon's questionnaire updated before anything is sent; network-level validation in Phase 3.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="f-005"></a>
### F-005: Controller mapping customisation

- **Category:** Feature (future UX) · **Platforms:** controller-capable
- **Phase:** **Unassigned**: do not place in Phase 2 or 3 automatically · **Status:** Not Started · **Last updated:** 2026-11-19
- **Related:** B-039 (its "consider custom mapping as a future feature"), B-012

**Original description.** Explore user-configurable controller mappings. *Requirements/considerations:* allow users to configure controls in a future iteration if appropriate; consider platform compatibility; persist custom mappings; reset to defaults; avoid conflicts with text input, playback, navigation, dialogs, and platform remotes; provide accessible mapping UI.

**Findings document.** Controller mapping customisation (future design proposal): configurable A/B/X/Y, bumpers, triggers, sticks; platform expectations and sensible defaults kept; no conflicts with playback or navigation contexts.

**Acceptance criteria.** To be set if the owner schedules it.

**Work record:** none. **Outstanding work:** the owner's decision.

<a id="f-p1-and-f-p2"></a>
### F-P1 and F-P2: sidebar proposals (registered, outside the original findings)

Registered in BETA-2.md from the owner's master prompt of 2026-11-19, which numbered them F-005 and F-006; those numbers clash with the findings document's F-005, so they are held as F-P1 and F-P2 until the owner numbers them. Not counted in the 47 original findings.

- **F-P1 Collapsible sidebar.** Expanded (icon and label) and collapsed (icons only); cross-platform and accessible; desktop, phone, tablet, Android TV, and Fire TV considered separately; preference persisted where appropriate; transitions tested; no one behaviour or size forced on every form factor. **Phase:** the owner's CachyOS audit brief (2026-11-24), which specified it. **Status:** Fixed (automated and renders; walks with a controller outstanding).
  - **As specified:** a controller's Start (≡) toggles the sidebar between icons with names and icons alone, focus staying where it is; Y still goes into it. Phone unchanged.
  - **Implementation:** `SemanticAction.COLLAPSE_NAVIGATION` (Start while browsing); `AppState.navigationCollapsed`, kept as a setting; `LayoutProfile.navigationWidthDp` (76 dp shrunk), which the page's insets, the page bar and the grid's columns follow; the shrunk sidebar shows the mark and the icons, each destination keeping its name for a screen reader. For a pointer, a finger or a keyboard, Reflux's name at the head of the sidebar is the toggle ("Reflux, shrink sidebar" / "Reflux, expand sidebar"; the owner's correction of 2026-11-24 replaced a button at the sidebar's foot); Y never shrinks it. Only `SIDEBAR` shrinks: a tablet's rail (the Pad 7, about 1164 dp, is always one) already has small icons with names beneath, and a television's rail is icons until focused; there Start opens Sources as before. Hints: "Shrink sidebar" or "Expand sidebar".
  - **Tests:** `SidebarCollapseTest` (5, new: Start shrinks and expands without moving focus, Y and the sidebar still work shrunk, the choice survives a restart, a tablet-sized window keeps Start on Sources, the name toggles for a pointer and a finger with no other button, Y never shrinks it); `SourcesInlineAndBrandHomeTest` (the tablet's name still goes Home); `ShellSurfaceTest`; `DirectionalInputTest.theSourcesPageIsAButtonAwayAndBackIsTheWayOut` now reaches Sources through the sidebar (Start shrinks it there). Renders looked at.
  - **Ledger:** CACHY-004 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **F-P2 Sidebar focus toggle with Y.** With a controller, Y moves focus to the sidebar and Y again returns it to the exact previous item, selection and scroll kept, repeated toggles not resetting state, no shortcut conflicts, an unavailable previous item handled; developed and tested with F-P1, and to be reconciled with B-039 (whose proposed Y is the same). **Phase:** 2 (the owner's decision on the Windows controller walk, 2026-11-19, confirmed again on the follow-up: "Y was supposed to be for opening up the sidebar"). **Status:** Fixed (walked on Windows with a physical controller).
  - **Implementation:** `SemanticAction.TOGGLE_NAVIGATION` for a controller's Y while browsing. `RefluxApp` remembers the item left (`RailFocus.leavingPage`) and returns to it (`enterPage`), falling back to the page's start when that item is gone. It applies where the navigation is beside the page; there is none to toggle with a phone's bottom bar.
  - **Sources:** Start, and a remote's Menu, still open Sources. Hints say "Y Sidebar". A light tick is felt on the controller.
  - **Tests:** `HomeFocusTest.yGoesToTheSidebarAndBackToExactlyWhereFocusWas` (three round trips to the same card and place; moving in the sidebar without choosing; another destination chosen); `DirectionalInputTest` hints.
  - **Walk:** the owner on Windows: "works perfectly fine".

<a id="f-p3"></a>
### F-P3: Media Quick View (the owner's Phase 3 requirement; X reserved)

- **Category:** Feature (future UX) · **Platforms:** all (controller, mouse, touch, remote)
- **How found:** the owner's Phase 3 feature planning notice, given during Phase 2 (2026-11-19; DECISIONS.md, same date, "Controller X is reserved for Media Quick View")
- **Phase:** **3** (owner's decision) · **Status:** Verified (physical: Pad 7, Fire TV, and the owner's Windows walk with a controller and a mouse, 2026-11-20) · **Last updated:** 2026-11-20
- **Related:** B-039, B-012 (X kept free in Phase 2's mapping), F-005, F-P2

**Original description (the owner's).** A controller's X is reserved as the universal contextual action for movies and TV shows, opening a new Media Quick View popup.
- It opens when a media item is focused. Otherwise X has no media-context action.
- The popup is Phase 3 scope and must not be implemented in Phase 2.
- Phase 2's mapping must not give X a conflicting global action.
- The Phase 3 feature will also open from a mouse's right-click, a touch long-press, a remote's Options/Menu, and a long press of OK/Select.

**Phase 2's part (done).**
- X is unmapped while browsing and in the player. Its only meaning is Erase on the Reflux keyboard, a text-entry context with no media item focused.
- Long press of OK, right-click and touch long-press on a card are given no other meaning.
- Recorded for Phase 3: Menu/Options currently opens Sources while browsing, and Quick View's Menu trigger on a focused item has to be reconciled with that (docs/product/INPUT_MODEL.md, "Controller mapping").

**Phase 3's implementation (2026-11-20).**
- **Activation:** a controller's X (`SemanticAction.CONTEXT`, BROWSE context), a pointer's right-click, a long touch, and a remote's or keyboard's Menu, on a focused film or show's card (`Pressable(onContext)`, `FocusedControl.context`, `LocalQuickView`). With nothing to show, X does nothing and Menu opens Sources.
- **Menu and Sources reconciled:** a controller's Start is never a context key and always opens Sources. A remote's Menu is the card's context on a card, and Sources elsewhere.
- **Long press of OK is not a trigger:** Reflux acts on OK when it is pressed (B-025's contract), so a long press would open the card first. Changing that contract is not a Phase 3 bug fix (DECISIONS.md, 2026-11-20).
- **The popup (`screens/QuickView.kt`):** poster, title, facts (year, runtime, rating), genres, tagline or overview; Play/Resume (focused on opening), Favorite, Download where the source and platform can keep a copy, and Details. Only supported actions are shown. Missing artwork, facts or overview leave their place out; a work gone from the library says so and offers Close.
- **Closing:** Back, X, Menu or a click outside close it, and focus returns to the card. Play and Details close it first. The page behind is inert while it is open.
- **Found on the Pad 7's walk and fixed:** the system's Back (a gesture) did not close it, because Android routes it by `AppState.backRoute`, which did not yet know Quick View and handed Back at Home to the system. `backRoute` is now the app's while Quick View is open; `QuickViewUiTest.aLongTouchOpensIt` asserts it; the walk then passed.
- **Device walks (`PhaseThreeWalkOnDeviceTest.quickViewOpensOnAFilmAndBackClosesIt`), all passed:**
  - Pad 7 (physical): a long touch, then Back;
  - Fire TV Stick 4K Plus (physical): the remote's Menu, then Back;
  - Google TV emulator: the remote's Menu on a work whose source is away, showing Favorite, Download and Details without Play;
  - phone emulator: a long touch.
- **Tests:** `QuickViewUiTest` (6): X opens it on Play, navigating and playing nothing, and B returns focus to the card; Play plays and Details opens the page; right-click opens it and a click outside closes it; a long touch opens it on a phone; a remote's Menu opens it on a TV while Start still opens Sources; X with no film or show focused does nothing.
- **Renders looked at:** `quick-view-controller`, `-phone`, `-tv`.
- **Outstanding:** walks (Fire TV remote, Windows mouse and controller, a phone's long touch); owner acceptance.
- **Verified, physical (2026-11-20, the owner on Windows):** X on a focused card, a right-click, and closing; it works. Its look was then made more solid (B-069).
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="f-p4"></a>
### F-P4: Adaptive Virtual Keyboard and Cross-Modality Layout Morphing (Phase 3)

- **Category:** Feature (input and UX) · **Platforms:** controller layout everywhere a controller or remote types (W, L, Android phone and tablet with a controller, TV, Fire TV); mouse layout on Windows and Linux desktop only; touch on Android keeps the system keyboard
- **How found:** the owner's steer (2026-11-20): research and plan now, implement in Phase 3
- **Phase:** **3** (the owner's decision) · **Status:** Fixed (automated; Fire TV physical and Google TV emulator grid walks; the owner's Windows walk found B-064 and B-065, fixed in the accepted build) · **Last updated:** 2026-11-20
- **Related:** B-023, B-051, B-054, B-004, B-011, B-025, B-057, F-P3
- **Plan (full research, design, acceptance and tests):** [KEYBOARD.md](product/KEYBOARD.md)

**Problem.** One controller grid serves every input. On a desk the mouse gets the same grid, which looks nothing like a keyboard. The controller grid itself was never designed against evidence, and nothing adapts when the hand changes while the keyboard is open.

**Recommendation (from the plan).**
- **Controller:** a column-aligned QWERTY with the digits on top, a right-hand action column (Erase, Space, Done), a short bottom row (Shift, &123, ←, →, Clear), horizontal wrap, and the existing button shortcuts (X erase, Y space, LB/RB cursor, LT Shift, RT symbols, Start done).
  - An alphabetic layout is not the default: there is no controller evidence that it beats QWERTY, and the industry moved from ABC to QWERTY. Not offered in F-P4 (owner's decision D1); the architecture stays open to it.
- **Mouse (W, L):** a staggered ANSI-style keyboard with a number row, the physical proportions (wide Backspace, Tab, Caps, Enter as Done, both Shifts, a 6u Space), hover, transient press, and no persistent highlight.
- **One system:** stable key identities, layouts as data, one session (text, cursor, Shift/Caps, page, chosen key), and only presentation adapting.
- **Arbitration:** explicit acts (a click, a button) switch at once; pointer travel switches only after 48 dp within 400 ms over the keyboard; 500 ms of hysteresis against incidental signals.
- **Morph:** a per-key animation of each key's rectangle, about 300 ms on a near-critically damped spring.
  - Keys in both layouts slide and resize.
  - Keys unique to one layout fade and scale out first (120 ms), and in as the others settle.
  - The container follows; reduced motion is a 150 ms crossfade.
- **State:** nothing is lost on a switch, and focus is mapped by key identity, then to the last controller key, then to the nearest key.

**Milestones.** M1 data → M2 controller layout → M3 mouse layout → M4 arbiter → M5 morph → M6 focus and state → M7 verification (the plan, §14).

**Owner's decisions (2026-11-20; the plan, §16):**
- **D1:** refined QWERTY only (no alphabetic option in F-P4; extensible).
- **D2:** library-backed title completions in scope. They never take focus; selecting fills the query and keeps the keyboard open; Done goes to the results.
- **D3:** the mouse keyboard follows the system layout (AZERTY, QWERTZ…), labels always matching what is typed, with a US fallback and a visible note.
- **D4:** dictation and phone entry excluded.
- **D5:** physical typing never hides or presses the virtual keyboard.

**Acceptance criteria and test matrix:** the plan, §12. **Risks:** §15.

**Phase 3's implementation (2026-11-20).**
- **Layouts as data** (`ui/state/KeyboardLayouts.kt`):
  - the controller's column-aligned QWERTY grid with the digits on top, the action column (Erase, Space, Done; `http://` and `.com` for an address) and the bottom row (Shift, &123, ←, →, Clear);
  - the desk keyboard: staggered ANSI with Backspace, Caps, Enter (Done), both Shifts, &123, a 6.5u Space, Clear, Hide; a symbols page that never repeats a key on the board;
  - the PIN pad, unchanged.
- **Key identity:** keys are identified by what they are (`KeyboardKey.Type` by its text), and focus is mapped by key (§9).
- **The system layout (D3, `desktop/SystemKeyboardLayout.kt`):**
  - Windows: `GetKeyboardLayout` of the focused window's thread, `MapVirtualKeyEx` and `ToUnicodeEx` with an empty state and the no-state-change flag, plain and Shift.
  - Linux: XKB (`XkbKeycodeToKeysym` in the current group), keysyms as text.
  - Fallback: US with a "US layout" note for Chinese, Japanese and Korean input methods, a layout giving nothing printable, or no display; a failure to read is logged once.
  - Dead keys type their spacing accent.
  - **Not done:** an AltGr key (third-level characters are on &123) and dead-key composition, as the plan allows.
- **Arbitration (`core/input/KeyboardModeArbiter`):** explicit acts switch at once; pointer travel switches only after 48 dp within 400 ms over the keyboard; motion is ignored for 500 ms after a switch; a stick at 0.8 or more counts as explicit. A controller press that only reveals the grid types nothing.
- **The morph (`components/RefluxKeyboard.kt`):**
  - each key is composed by identity, and its rectangle is animated on a spring (damping 0.9, stiffness 500), read at placement so nothing recomposes per frame;
  - keys of one layout only fade and scale out (120 ms) and in (180 ms after 120 ms);
  - the container follows;
  - under reduced motion, a 150 ms crossfade with nothing sliding.
- **State:** text, cursor, Shift/Caps and page are the session's and never change with the presentation.
- **Title completions (D2):**
  - from the library's titles only, read once per search keyboard; no network or metadata request;
  - case- and accent-insensitive (`TitleText.key`): prefix first, then word-prefix; at most 3 (grid) or 5 (desk), after Search's 140 ms pause;
  - never focused by appearing; Up from the top row, Tab, or a click reaches them;
  - choosing fills the query and keeps the keyboard open, and Done goes to the results.
- **Physical keyboard (D5):** off a television, a key never presses, lights or moves a virtual key, nor changes the presentation. Letters and arrows are the field's; Enter finishes (or chooses the focused completion); Escape closes (or leaves the completions); Tab moves along the completions. Before this, a physical Enter pressed the chosen virtual key.
- **Tests:**
  - `KeyboardLayoutsTest` (8): no overlap or duplicate key in any layout; grid alignment and the action column; wrap and edges; the desk's stagger and special keys; an AZERTY keymap typing what its keys show; switching keeps everything and maps focus by key; a desk-only key maps to the nearest grid key; completions never focused, reached by Up, filling the query.
  - `KeyboardModeArbiterTest` (4).
  - `AdaptiveKeyboardTest` (5): the desk keyboard for a pointer; a controller press morphs it into the grid, q travelling between its two places, nothing lost, focus from the last clicked key; a nudge does not switch and deliberate travel does; physical keys never touch the virtual keyboard; completions fill without opening anything; the US note; a TV has only the grid.
  - `KeyboardSessionTest` (2 updated to the approved grid: Done in the action column, left and right wrapping), `PointerKeyboardTest`, `InteractionContractTest`, `TelevisionTest`, `SearchDesignTest` passing.
- **Renders looked at:** `keyboard-desk`, `keyboard-desk-azerty`, `keyboard-grid-after-morph`, `keyboard-completions`.
- **Outstanding:** a Windows walk with a real AZERTY or QWERTZ layout and two DPIs (the owner's machine); the Linux VM's XKB reading; the morph measured on the Fire TV (no desk keyboard there, so the grid alone); owner acceptance.

## Unassigned issues and unresolved owner decisions

Nothing here is assigned to a phase until the owner decides; each decision, when made, goes into DECISIONS.md and this tracker's change history.

| Issue | Decision required | Recommendation | Reasoning | Options | Current allocation / status |
| --- | --- | --- | --- | --- | --- |
| [B-016](#b-016) | ~~Whether to change start-up to a profile chooser, and when~~ **Decided by the owner's Phase 3 work order (2026-11-20): open the last-used profile; Phase 3; Fixed** | Phase 2, with B-017 | It is interaction work next to B-019/B-020's profile inputs, and it changes documented design (WATCH_STATE.md), which is the owner's call | Phase 2 · Phase 3 · V1.1 · keep the current design (and close as by design) | Phase 3 · Fixed |
| [B-017](#b-017) | ~~Whether and when to add a discoverable profile switch~~ **Decided (2026-11-20): Phase 3; Fixed** | Phase 2, with B-016 | One entry point serves both | Phase 2 · Phase 3 · V1.1 | Phase 3 · Fixed |
| [B-022](#b-022) | Phase for any Windows start-up optimisation: **Phase 3 (the work order); measured, no optimisation justified yet** | Measure under B-041 (Phase 1 baseline taken), optimise in Phase 3 only if the breakdown justifies it | Start-up is one of B-041's audit areas; no bottleneck is established yet | Phase 3 under B-041 · its own Phase 2/3 item · V1.1 | Phase 3 · Investigating |
| [B-042](#b-042) | ~~Approve Phase 2 allocation~~ **Phase 3 (the work order); Fixed** | Phase 2, with B-025 | It is a focus/hover architecture question that B-025's shared model must answer | Phase 2 · Phase 3 · later | Phase 3 · Fixed |
| [F-005](#f-005) | Whether to schedule controller remapping | V1.1 | B-039 should first settle the default mapping; customisation depends on it | Phase 2 (after B-039) · Phase 3 · V1.1 · not planned | Unassigned · Not Started |
| [B-027](#b-027) | **Resolved by the work order (2026-11-20): a V1.1 candidate, researched in Phase 3, not implemented.** (Was: confirm the scope change from "V1.1 candidate" to Beta 2 Phase 3) | Confirm Phase 3 as the owner's plan of 2026-11-19 states | The owner's phase plan listed "Separate Jellyfin libraries: Included" and DECISIONS.md records it; the tracker prompt asks for confirmation before implementation | Confirm Phase 3 · return to V1.1 | Phase 3 (owner's plan) · Not Started; **not to be implemented until confirmed** |
| [F-P1, F-P2](#f-p1-and-f-p2) | Number them and place them | Number F-006, F-007; Phase 3 with B-027 (sidebar entries for libraries) or Phase 2 with B-039 for F-P2 | The sidebar's library entries (B-027) and Y's role (B-039) both touch them | Phase 2 · Phase 3 · V1.1 | Unallocated · Not Started |
| [B-018](#b-018) | "Forgot PIN" still erases a protected profile's private data without its PIN | **Decided by the owner (2026-11-19):** Keep profile / Reset profile, plus system authentication where it is secure | Implemented in Phase 2: Android phones and tablets through the system's prompt; TV, Windows, Linux keep the two choices (PHASE-2-PLAN.md) | — | Phase 1 · Fixed; decision **resolved** (DECISIONS.md, 2026-11-19) |
| [F-004](#f-004) | Statistics provider, region, data contract, retention | Aptabase through its HTTP API behind Reflux's transport (EU-hosted or self-hosted), not its SDKs | Evaluated in Phase 2 (PHASE-2-PLAN.md, "F-004"): fits; its daily IP-derived count is still processing of the address, to be disclosed | Aptabase · own endpoint · none | Foundation done; evaluated; nothing sent |
| [B-006](#b-006) | Which provider the original report meant | — | Needed to measure the right path | Ask the tester | Investigating |

**Differences between sources, recorded and not resolved by the tracker:** B-042's severity (above); B-042's phase (BETA-2.md listed it in Phase 2; the tracker prompt says pending approval, so BETA-2.md now shows it as pending); B-027's scope (above); the F-005 numbering (above); titles differ slightly between the tracker prompt and the findings document for most issues (both kept in each entry; meanings identical); the tracker prompt gives no priority for B-019 to B-021 (the findings document's "Medium" is kept).

## Newly discovered issues (B-043 onward)

Found during Beta 2 work, not in the original findings. Each was allocated by existing scope; none is a scope change.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-043"></a>
### B-043: Linux install hint names a package that the Ubuntu 22.04 base of Mint 21 and Pop!_OS 22.04 lacks

- **Category:** Bug · **Priority:** Medium (wrong instructions for a supported path) · **Platforms:** L (Linux Mint 21, Pop!_OS 22.04, other Ubuntu-based derivatives)
- **Components:** `desktop:app` (`LinuxPlaybackSetup`)
- **How found:** 2026-11-19, writing the website's Linux Mint install tab during Phase 1 closeout. The hint itself was new in Phase 1 (workstream 12, uncommitted at the time), so the defect was caught before commit and **never reached a released build**.
- **Phase:** 1 (introduced and fixed within it; part of B-031's Linux playback path) · **Status:** Fixed · **Last updated:** 2026-11-19
- **Related:** B-031

**Description.** Reflux's in-app hint for installing libmpv read the distribution's own version, so it told Linux Mint 21 (whose base is Ubuntu 22.04) and Pop!_OS 22.04 to install `libmpv2`, which does not exist on that base (`libmpv1` does).

**Steps to reproduce.** Run the tarball without libmpv on Linux Mint 21: the hint says `sudo apt install libmpv2`.

**Expected behaviour.** The hint names the package of the base release (`libmpv1` on a 22.04 base, `libmpv2` on 24.04).

**Work record**

- **Root cause:** established in code: the hint chose the package by the distribution's own `VERSION_ID` (Mint's "21"), not by its Ubuntu base.
- **Implementation:** reads the base from `UBUNTU_CODENAME` (or Debian's `VERSION_CODENAME`). Commit `c1ca1d1`.
- **Tests:** `LinuxPlaybackSetupTest` 2/2 (Mint 21 and 22, Pop!_OS 22.04, Raspbian 11 added).
- **Desktop/OS-specific verification:** the base packages verified in Ubuntu 22.04 and 24.04 containers (B-031); Mint itself not run.
- **Outstanding work:** a run on Linux Mint (VM or physical).
- **RC 1 Part 1 (2026-12-04):** Fixed; a named limitation: Linux Mint was checked in containers only ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-044"></a>
### B-044: `AccessibilityTest.withoutAScreenReaderTheyStillGo` timed out once under full-check load

- **Category:** Bug (test reliability) · **Priority:** Low (test intermittent; no user-facing defect shown) · **Platforms:** Windows JVM test run
- **Components:** `ui` tests (`ui/src/jvmTest/.../AccessibilityTest.kt`, line 218)
- **How found:** 2026-11-19, the forced full check (`./gradlew check --continue --rerun-tasks`) on the four committed Beta 2 commits.
- **Phase:** none needed (test reliability; carried with M12's intermittents) · **Status:** Fixed (player controls; hosted suite green); loaded runs pending · **Last updated:** 2026-11-30
- **Related:** the known intermittents `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` and `AboutWindowTest` (CLAUDE.md, "Known intermittents"); B-045

**Description.** `ComposeTimeoutException` in `await("the controls to leave") { !exists("Timeline") }` after `mainClock.advanceTimeBy(Motion.CONTROLS_AUTO_HIDE_MS * 3)`: the player controls had not left within the wait while every module was compiling and testing at once.

**Work record**

- **Investigation findings:** the test file is unchanged since `540147c`; none of the four commits touches it or the player controls. `:ui:jvmTest --tests "*AccessibilityTest*" --rerun` alone: 3/3 passed. Suspected the same timing family as `PointerTest` (a wall-clock wait under load); not confirmed.
- **Root cause:** not established.
- **Implementation:** none. Not to be "fixed" by weakening the test.
- **Later run:** the next forced full check (Phase 1 closeout, 2026-11-19) passed it: 1,496 tests, 0 failures.
- **Root cause (2026-11-20, from the code):** the player's chrome waits with `delay` (the test's virtual clock) but reads the time from `UiClock` (wall-clock monotonic time). After `mainClock.advanceTimeBy`, the chrome wakes, finds by the wall clock that its time has not come, and waits again, so the controls leave only once real seconds pass; under a full-check load the virtual clock advances slowly enough for the 30-second wait to run out.
- **Recommended fix (not applied):** let tests drive `UiClock` from the Compose test clock. It changes the time base of every UI test that touches the player, so it is test-infrastructure work for M12's intermittents, not a Phase 3 bug fix.
- **2026-11-30:** `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` failed in two full checks of three (lines 313 and 323), not under load but on a quiet, quicker machine; the class alone passed 5 of 5. Measured: VERIFICATION.md, Beta 3 Phase 2. Nothing changed.
- **Outstanding work:** that change, then re-running the known intermittents (`PointerTest`, this one) under load.
- **Phase 3 (2026-11-30), the player's controls only:** `PlayerOverlay` reads its time from `LocalNowMs` (in the application `UiClock`, as before); the test harness gives it the test's clock, on which its `delay` already waits. **On demand:** with the wall clock held still, both `controlsLeaveWhilePlayingAndReturnWithThePointer` and `withoutAScreenReaderTheyStillGo` fail; with the same still wall clock and the harness's clock, both pass. `PointerTest` and `AccessibilityTest` 57 of 57 (Windows 11). **The whole UI suite** on hosted Linux: 617 of 617 (46452552559), and Check (windows-2025) green. **Not yet:** 50 loaded runs. `PlaybackSession`'s right stick and `AppState`'s keyboard arbiter still pair `delay` with `UiClock`, and were left.

<a id="b-045"></a>
### B-045: `AboutWindowTest` fails on unmodified HEAD (a focus stop added after the test was written)

- **Category:** Bug (test defect) · **Priority:** Low · **Platforms:** Windows (real-window tests, `-Preflux.windowTests=true`)
- **Components:** `desktop:app` tests (`AboutWindowTest`)
- **How found:** 2026-11-19, during the GPL transition's About-page checks.
- **Phase:** none needed (test defect; picked up in Phase 3's bug sweep) · **Status:** Fixed (test updated; the window run is recorded in VERIFICATION.md, "Phase 3") · **Last updated:** 2026-11-20
- **Related:** B-044

**Description.** On unmodified HEAD the test failed 2 of 2 runs at the arrow to Reflux's terms row, which lands on Privacy, a stop added after the test was written; on the GPL branch 1 of 2 runs passed the whole flow and 1 failed at the same step.

**Work record:** recorded in VERIFICATION.md, "Open-source transition".
- **Cause (2026-11-20):** the test pressed Down twice from the build's stop, expecting Reflux's terms; the page now has a Privacy stop, and a provider's credits stop before it when a provider is configured, so two presses land on Privacy or the credits.
- **Fix:** the test moves a stop at a time, waiting for each press, until "Copyright and license" (at most three stops), and asserts that Privacy is the stop just before it. What it checks is unchanged or stronger.
- **Outstanding:** the window run (VERIFICATION.md, "Phase 3").

<a id="b-046"></a>
### B-046: Redundant Profile navigation button on the Profile destination

- **Category:** Bug (navigation UX) · **Priority:** Low · **Platforms:** P (phone, upright; the bottom-bar layout)
- **Components:** `ui` (`RefluxApp.CompactNavigation`, `ProfileButton`)
- **How found:** the owner's Phase 2 brief (2026-11-19), where it was numbered B-043. Renumbered because B-043 was taken (DECISIONS.md, 2026-11-19, "Phase 2 authorised").
- **Phase:** 2 (owner's brief, section 7) · **Status:** Fixed (automated; device and emulator walks below) · **Last updated:** 2026-11-19
- **Related:** B-047, B-017

**Original description.** On mobile, the top-right Profile icon opens the Profile page, which holds profile management, Downloads, Sources and Settings. On the Profile destination itself, the same icon stays visible in the top right and still navigates to the current destination, which is redundant.
- *Investigate:* the shared header and scaffold; destination awareness; navigation state; selected destination; Back; whether similar self-navigation controls exist elsewhere; phone and tablet differences; controller focus and accessibility.
- *Fix:* hide, remove or transform the control on its own destination, without awkward alignment or layout jumps, in the shared navigation model, without redesigning unrelated navigation.
- *Tests:* the icon opens Profile; on Profile it is not shown, or acts appropriately; navigation from Profile into nested screens and back works; header alignment holds; other destinations are unaffected; phone and tablet tested.

**Investigation.** `CompactNavigation` drew `ProfileButton` on every section's page except Search, Profiles included.
- **Phone, upright** (`BOTTOM_BAR`): the profile entry is that button.
- **Phone on its side** (`COMPACT_RAIL`), **tablet**, **desktop** and **television**: the profile entry is the last item of the rail or sidebar, marked as the current destination, not a self-link in a header. No other header control navigates to its own page; Search already hid it.
- **Downloads, Sources and Settings** are sections reached from Profiles on a phone. There the button is the way back to Profiles, lit as where the viewer is, so it is kept.
- **Focus:** it is reachable only on a phone (touch, or a controller on a phone). Without it on Profiles, focus starts on the first profile as before.

**Implementation.** `showsProfileButton(destination)` is one rule for the top row: a section, not Search, not Profiles. The button floats in a row of its own, so hiding it moves nothing else.

**Tests / verification:** `PhaseTwoWalkOnDeviceTest.profilesHasNoButtonToItselfAndHomeHasOne` (Home has it; Profiles does not; Settings has it as the way back); the JVM suites green. Phone and tablet walks: VERIFICATION.md, "Phase 2". Owner acceptance pending.

<a id="b-047"></a>
### B-047: Unexplained dot beside the Profile icon

- **Category:** Bug (UI clarity) · **Priority:** Low · **Platforms:** P (reported); every layout with the marks
- **Components:** `ui` (`RefluxApp.ActivityIndicator` compact form; `ProfileButton` and the navigation's downloading mark)
- **How found:** the owner's Phase 2 brief (2026-11-19), where it was numbered B-044. Renumbered because B-044 was taken.
- **Phase:** 2 (owner's brief, section 7) · **Status:** Fixed (both of Reflux's marks now say what they are; which dot the owner saw to be confirmed) · **Last updated:** 2026-11-19
- **Related:** B-005 (the compact activity sign), B-046

**Original description.** A small, persistent dot sits next to the Profile button, on Home and seemingly every screen.
- *Investigate:* identify exactly what it is, through the shared header, state, notification and status systems, profile state, debugging UI, placeholders, theme and decorative code. Do not assume.
- *Fix:* if intentional, make it meaningful and show it only when its state warrants; if obsolete or meaningless, remove it; never remove it before its source is understood.
- *Tests:* every relevant screen; phone, tablet, desktop and TV; light and dark themes where they apply; no accidental indicator left.

**Investigation (code and device).** Two things in Reflux draw a dot there, and a third dot sits just above it on the owner's phone.

1. **The library-activity sign, compact.** A 6 dp grey dot to the left of the Profile button on a phone's top row (and on a television's bar). It shows only while the library pipeline is busy (`PipelineActivity` not `Idle`: scanning, reading media details, finding titles and details, fetching artwork). It came from Phase 1's B-005 fix, which cut the sign's words where the page's heading starts beside it. So it is **not in 0.9.0-beta.1**. It appears in the Phase 1 debug build installed beside the store build for the closeout walks, whose 400-file walk library kept it busy for a while.
2. **The downloading mark.** A 7 dp white dot at the top-right corner of the Profile button (and of the rail's Downloads and Profile items). It shows while any visible download is queued, preparing or downloading. It **is in beta.1**.
   - A download waiting for its source is `FAILED` with `SOURCE_UNAVAILABLE`, not queued, so a disconnected source does not keep it lit.
   - It is lit only while there is real work.
3. **Android's status bar.** On the owner's Phone 2a it shows its own "more notifications" dot at the far right, directly above Reflux's Profile button, on every screen of every app. Reflux does not draw it.

**Device evidence, 2026-11-19.** A read-only screenshot of the store build (0.9.0-beta.1) on Home, every source "Not connected". It showed neither Reflux dot at that moment (no downloads, no activity), and the status bar's dot above the button.

**Which dot the owner saw is not established.** "Persistent… on every screen" fits the status bar's dot best. In a Reflux build, it fits the activity sign during a long refresh.

**Fix (both of Reflux's marks are intentional; each now says what it is).**
- **The compact activity sign** is a small turning arc, the common "work in progress" sign. It still has its full words for a screen reader, says them on Sources, and is shown only while there is activity.
- **The downloading mark** is a download arrow in a small lit badge, named "…, downloading" to a screen reader, and shown only while a download is active.
- Nothing is removed.
- **Owner check:** a screenshot of the dot, if it is still seen, would settle which one it is.

**Tests / verification:** JVM suites green (`ActivityIndicatorLayoutTest`, B-005's, still holds with the arc). The arc, and the badge on a download, are looked at in the walks' screenshots (VERIFICATION.md, "Phase 2"). Owner check: a screenshot if a dot is still seen.

<a id="b-048"></a>
### B-048: Touchscreen pull-to-refresh for library changes

- **Category:** Feature (touch UX) · **Priority:** Medium · **Platforms:** P T (touch)
- **Components:** `ui` (`components/PullToRefresh`, `HomeScreen`, `BrowseScreen.PosterGrid`, `AppState.pullToRefresh`); `library` (`LibraryPipeline.refresh`, unchanged)
- **How found:** the owner's Phase 2 brief (2026-11-19), where it was numbered B-045. Renumbered because B-045 was taken.
- **Phase:** 2 (owner's brief, section 7) · **Status:** Fixed (automated; device and emulator walks below) · **Last updated:** 2026-11-19
- **Related:** B-005 (the activity sign), B-041

**Original description.** A pull-down refresh gesture at the top of the scrollable content on Home, Movies and TV Shows, to check for library changes and refresh what is shown.
- *Expected:* it triggers the existing refresh/synchronisation pipeline, and:
  - detects added and removed media, and reconciles changes;
  - updates the listings and Home's sections;
  - handles connected, disconnected and multiple sources;
  - keeps cached content during errors;
  - does not redownload metadata or artwork unnecessarily;
  - avoids concurrent refreshes;
  - keeps the indicator's lifecycle correct and reports failure gracefully;
  - does not disrupt ordinary scrolling, and works on touch.

  It is a library change check, not an indiscriminate metadata refresh.
- *Implementation:* reuse the existing pipeline; the Compose approach that fits the project's Material/Compose versions.
- *Tests:* Home, Movies and Shows; added and removed media; multiple and disconnected sources; cache kept on failure; no storms; ordinary scrolling unaffected; only at the top, not mid-scroll; the indicator resets after success and after failure.

**Investigation.** `AppState.refresh()` runs `LibraryPipeline.refresh(null)`, the same path as Sources' refresh, the automatic availability checks and a watched folder's changes:
- every source is scanned, then probing, metadata and artwork run only for what is new or due;
- an unreachable source keeps its works (its availability is recorded, nothing deleted);
- calls are serialised, and one already waiting its turn is joined.

The project draws its own components on Compose Foundation and depends on no Material library, whose pull-to-refresh lives there. A Material dependency for one gesture was judged not worth it.

**Implementation.**
- **The gesture.** `PullToRefresh`, built on nested scrolling:
  - only a finger's drag that the list leaves over at its top pulls;
  - a fling reaching the top does not pull, a pointer's wheel never does, and pushing back retracts it;
  - the pull is resisted, its threshold is 72 dp, and the sign turns while refreshing and goes when the work is done, success or failure.
- **The refresh.** `AppState.pullToRefresh()`: one at a time (a pull while one runs starts nothing), through `refresh()`, which already reports a failure ("The library couldn't be updated") and leaves everything shown as it was.
- **Where.** Home and the Movies and Shows pages; not Search, listings or a source's own page.
- **Feedback.** A light confirmation tap through the haptics gateway, only if interface haptics are on (F-001).

**Tests / verification:** `PullToRefreshTest` (4: Home finds an added film and loses a removed one, every page reads the library again; Movies and Shows pull too; one refresh at a time, a short pull is nothing; a drag in the middle of the page only scrolls). On device: `PhaseTwoWalkOnDeviceTest.aPullAtTheTopOfHomeFindsWhatWasAdded`. A disconnected source keeps its works (the pipeline's existing behaviour, `SourceSilenceTest`). Owner acceptance pending.

<a id="b-049"></a>
### B-049: Allow PIN removal from a profile (authorised)

- **Category:** Bug (security/usability) · **Priority:** High · **Platforms:** all
- **Components:** `library` (`Profiles.kt`: `setPin`, `changePin`, `removePin`, `removePinConfirmedBySystem`; `Library.sq` `setFirstProfilePin`); `ui` (`SettingsScreen`, `AppState.setPin`, `removePin`, `pinRefused`)
- **How found:** the owner's Phase 2 brief (2026-11-19), where it was numbered B-046. Renumbered because B-046 was taken by the brief's B-043.
- **Phase:** 2 (owner's brief, section 7) · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-018, Forgot PIN (DECISIONS.md, 2026-11-19)

**Original description.** Once a profile has a PIN there is no proper way to remove it. Users need a legitimate way to disable PIN protection without deleting the profile.
- *Expected:* a clear, discoverable security option to remove the PIN that:
  - requires authorisation (the current PIN or an explicitly authorised recovery mechanism) and never creates a bypass;
  - explains that the profile will no longer be protected, and confirms first;
  - removes the requirement properly;
  - keeps the profile's data, and other profiles and their security;
  - persists across restarts and works across profile switching;
  - is distinct from resetting or deleting a profile.

  It is not to be an unprotected toggle.
- *Security tests:* authorised removal succeeds; a wrong PIN cannot remove it; cancel keeps it; data intact; other profiles unaffected; persists after restart; no longer required afterwards; a PIN can be set again; no alternate route around profile security.

**Investigation.** The defect was worse than "no proper way": the way that existed was **unprotected**.
- Settings showed "Remove PIN" (a quiet button) and "Change PIN", calling `Library.removePin(id)` and `setPin(id, pin)` with no check.
- Anyone at an unlocked device could strip, or silently replace, the open profile's PIN in two taps.

**Implementation.** Authorisation is in the operation, as for deletion (B-018):
- `Library.removePin(id, current, key)` and `changePin(id, current, next, key)` verify the current PIN in the same transaction, with `checkPin`'s counting and lockout. A wrong PIN changes nothing and counts as a try.
- `setPin` only gives a first PIN: one SQL statement that refuses a profile which already has one, so it cannot be used to go around the PIN.
- **Settings:**
  - "Remove PIN" opens a panel that says what it means ("…will open without a PIN. Anyone using this device can then see its watch history…"), asks for the current PIN, and has the safe "Keep PIN" first.
  - "Change PIN" asks for the current PIN before the new one, twice.
  - A refused PIN is said, announced, and felt (haptics gateway).
- The only way to drop a PIN without it is `removePinConfirmedBySystem`, used only after the system's own confirmation of the device's owner in Forgot PIN (Android phones and tablets).

**Tests / verification:** Library: `ProfilesTest.aPinIsChangedOrRemovedOnlyWithItself` (wrong, missing, or another profile's PIN refused and counted; the lockout applies; a first PIN cannot replace one; change and removal with the right PIN; history kept; the other profile untouched; kept after reopening; a PIN can be set again) and the existing PIN tests. UI: `ProfileSecurityTest` (4: removing needs the PIN, Keep PIN changes nothing, a wrong one is refused, the right one removes only the PIN, and it holds after a restart; changing needs the current PIN; Forgot PIN with the device lock, cancelled, failed, then confirmed; Keep profile and Back through each question), `ProfilesUiTest` updated. Owner acceptance pending.

<a id="b-050"></a>
### B-050: Reflux crashes when a controller is switched off and on (Windows)

- **Category:** Bug (crash) · **Priority:** Critical · **Platforms:** W
- **Components:** `desktop:app` (`gamepad/WindowsGamepads.kt`)
- **How found:** the Windows controller walk (2026-11-19, GameSir G7 Pro on its 2.4 GHz receiver). Reflux disappeared twice when the owner switched the controller off; Windows logged `APPCRASH`, exception `0xc0000374` (heap corruption) in `ntdll.dll`, at the moments the press log showed a disconnect. One earlier crash with the same signature is logged for 2026-11-18.
- **Phase:** 2 (found in its verification) · **Status:** Fixed (automated; walked on Windows with a physical controller) · **Last updated:** 2026-11-19
- **Related:** F-002, B-039

**Cause (isolated).** Four probe processes, each calling one of the reader's native paths the way Reflux does, ran while the owner switched the controller off and on three times:
- the joystick API (`winmm` `joyGetNumDevs` / `joyGetPosEx` / `joyGetDevCapsW`) crashed with the same heap corruption when the controller came back;
- so did the full reader;
- XInput (with rumble pulses three times a second) and raw-input enumeration survived every cycle.

The joystick API is asked for every HID game controller, XInput ones included, every 2 s.

**Fix.** The joystick API is asked only when raw input lists a HID game controller (usage page 1, usage 4 or 5) that XInput does not read, and not while the set of controllers has changed in the last 4 s. An XInput pad (Xbox, GameSir, most PC pads) never reaches it.

**Verification.**
- **Windows, physical:** the same three off/on cycles with Reflux open and the full-reader probe running. No crash: the reader went pads 1→0→1 three times, Reflux stayed open, and the controller still navigated. No new Application Error events.
- **Regression test (added 2026-12-05, the RC 1 bug audit):** the gate was moved, unchanged in behaviour, into `JoystickGate` (`WindowsGamepads.kt`); `GamepadTest.theJoystickApiIsAskedOnlyForOtherPadsAndOnlyOnceTheControllersHaveSettled` checks that an XInput pad never reaches the joystick API and that another pad is not read until the list has stayed the same for 4 s, a quick off and on starting the wait again. Without the wait, it fails.
- **Outstanding:** a non-XInput controller (the owner's DualSense) still goes through the joystick API, now only after a settled 4 s. Its hot-plug walk is pending. If it still crashes, the joystick API is to be replaced (raw HID through `hid.dll`).
- **Event log re-read (2026-12-02, Beta 3 observation, static):** the development PC's Application log holds four `Reflux.exe` 0.9.31.0 faults `0xc0000374` in `ntdll.dll` (2026-11-18 12:08; 2026-11-19 18:07, 18:37, 19:34, local time) and two `java.exe` 21.0.12 ones (2026-11-19 18:42). The one of **11-18 predates the controller walk** and was not recorded here; its cause is not known (Beta 1 era; plausibly a controller, unproven). **None since 2026-11-19**, through Beta 2's and Beta 3's use on that PC. Register: BETA-3-OBSERVATION-REGISTER.md, O-003.
- **RC 1 Part 1 (2026-12-04):** Fixed; a named limitation for V1.0 criterion 12: a DualSense through the joystick API ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-051"></a>
### B-051: Mouse-accessible on-screen keyboard in Search (Windows and Linux)

- **Category:** Feature (accessibility/input) · **Priority:** Medium · **Platforms:** W, L
- **Components:** `ui` (`BrowseScreen` Search row, `RefluxKeyboard` `KeyCap`, `components/TextEntry.kt` `FieldKeyboard`, `Icons.kt` `KEYBOARD`); `Platform.pointerKeyboard` (true in `DesktopPlatform` only)
- **How found:** the owner's Phase 2 follow-up (2026-11-19, issue 1)
- **Phase:** 2 (approved follow-up) · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-023, B-025, B-042

**Description.** On a desk with only a mouse, Search could not be typed into: the Reflux keyboard opened for a controller or a remote only. *Expected:* a keyboard button beside the clear button in Search, on Windows and Linux only. Keys are clicked with transient press feedback; a controller keeps its lit key.

**Implementation.**
- **The button:** Search shows a keyboard button where `Platform.pointerKeyboard` (the desktop's only) says so. It is always shown, beside the clear button when there is text, in the field's row.
  - It focuses the field and opens the Reflux keyboard through the field's own `FieldKeyboard` opener, the same request a controller makes.
  - Results update as typed, through the field's usual `onValueChange`.
- **Visuals by modality:**
  - The lit (white-filled) chosen key is shown only under directional input or on a television.
  - A pointer or a finger gets no lit key. A pressed key sinks to 93% and brightens while down, and for 110 ms after a click too quick to see. A hovered key brightens a little.
  - Picking up a controller lights its key again.
- **Not touched:** Android phone, tablet and TV keep their keyboards as they were (`pointerKeyboard` false).

**Tests.** `PointerKeyboardTest`:
- a mouse alone types "heat" (results shown), then Erase, Space, Shift and a capital, with no key left lit after any click;
- both buttons beside the field;
- a controller lights a key again, and Start finishes;
- the button is not offered on a phone, tablet or television platform;
- a controller's lit key unchanged.

**Walk (Windows, packaged app, by the owner):** the keyboard button, keys clicked with no key left lit, Erase, Space: "All worked".

**Outstanding:** the Linux VM.
- **RC 1 Part 1 (2026-12-04):** Fixed (automated). A Linux mouse walk is not possible in the VM harness (keyboard input only; xdotool would need remote-desktop consent, which is not granted): a named limitation ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-052"></a>
### B-052: Close playback directly from the mini-player with a controller or remote

- **Category:** Bug (controller UX) · **Priority:** Medium · **Platforms:** W, L, A (phone, tablet); TV has no mini-player
- **Components:** `ui` (`AppState.closeMiniPlayer`, `onGamepadHold`, `onBackHeld`, `backWaitsForRelease`, `BACK_HOLD_MS`; `browsePrompts`); `desktop:app` (`GamepadTranslator` `waitsForRelease`/`hold`); `android:app` (`MainActivity.heldBack`)
- **How found:** the owner's Phase 2 follow-up (2026-11-19, issue 2)
- **Phase:** 2 (approved follow-up) · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-039, F-002, M10 player spec

**Description.** B in the full player minimises it into the mini-player, but closing playback then needed a walk to the mini-player's own close button.

**Decision (owner, 2026-11-19):**
- Two ways, each enough alone: **RT**, or **holding B** (a remote's Back).
- View stays fullscreen. X stays reserved (F-P3).

**Implementation.**
- **RT:** with the mini-player up and nothing over it (no full player, keyboard, profile gate, panel), RT closes it. The session is closed and released, not hidden; the page and its focus stay. The triggers had no other browsing meaning; in the player RT is still faster.
- **Holding B:** in the same state, B waits for its release. A short B is Back, as before. Held 700 ms (`BACK_HOLD_MS`), it closes the player instead, never both.
  - The desktop's controller translator does this for the cancel button.
  - Android does it for a controller's B, and for a remote's Back up to Android 12 (`MainActivity.heldBack`). From Android 13 Back is the back callbacks' (predictive back, which lint enforces), and they know no held key; there a remote closes it with Stop.
- **Also:** a remote's Stop key already closed it (`STOP` is a docked action). A confirmation is felt on the controller.
- **Hints:** "RT Close player", and B as "Back · hold to close player" (or "Hold to close player" at a root). B is marked as a button to hold: its circle fills as a ring while it is held, and a small ▼ sits above it (B-055).
- **Unchanged:** B in the full player still minimises.

**Tests.**
- `MiniPlayerTest.withAControllerBMinimisesAndRtOrAHeldBClosesForGood`:
  - B minimises;
  - both hints offered;
  - RT closes, the player released and the page unchanged;
  - again by a held B;
  - holding B with nothing playing does nothing;
  - a remote's held Back closes it.
- `GamepadTest.aButtonThatWaitsForItsReleaseIsAPressWhenTappedAndAHoldWhenHeldNeverBoth`.

**Walk (Windows, physical GameSir G7 Pro, by the owner):** RT closes the mini-player, and holding B does too, with the ring filling; "All worked". The screen's brief blank on closing is B-056 (seen by mouse too, and with the B-002 change off).

**Outstanding:** a remote's held Back on an Android handheld.

<a id="b-053"></a>
### B-053: Focus Play when a media details page opens from a card

- **Category:** Bug (controller/remote UX) · **Priority:** Medium · **Platforms:** all with a controller or remote
- **Components:** `ui` (`components/Focus.kt` `initialFocus(onArrival)`, `DetailsScreen`)
- **How found:** the owner's Phase 2 follow-up (2026-11-19, issue 3)
- **Phase:** 2 (approved follow-up) · **Status:** Fixed (automated) · **Last updated:** 2026-11-19
- **Related:** B-008, B-013, B-025

**Description.** A on a card opened its page with nothing focused, so playing took a D-pad press and a second A.

**Cause.** `initialFocus` marked a page's main action only for the *first directional press*; nothing took focus when the page arrived.

**Fix.**
- `initialFocus(onArrival = true)` also focuses the control as the page is shown, but only where focus is shown (directional input, a television), not while focus is in the navigation, and once.
- Details gives it to its main action: Play, Resume or Play episode, by `playLabel`. Where nothing can be played (offline, no playable copy), the first action beside it gets it.
- A pointer or a finger is never handed focus. Nothing plays on arrival. Back's return to the card is the existing `rememberFocusReturn`.

**Tests.**
- `DetailsFocusTest`:
  - A on a Home card opens on Play, nothing playing, and A again plays;
  - Back returns to the card;
  - the same from Movies and from Shows;
  - a mouse click opens the page with nothing focused.
- `DirectionalInputTest.aControllerBrowsesOpensAndGoesBack` updated, since arrival on Play is now by design.

**Walks.**
- **Windows, physical controller (the owner):** A on a poster lands on Play, and A again plays.
- **Fire TV Stick 4K Plus, physical,** with the remote's key codes injected by the system's input service (`input keyevent`, as adb does), in `PhaseTwoWalkOnDeviceTest.onATelevisionOkOnACardOpensItsPageOnPlayAndOkAgainPlays`:
  - OK on a card opens Details with the ring on Play (screenshot looked at);
  - nothing plays on arrival, and OK again plays.

<a id="b-054"></a>
### B-054: Reflux keyboard: cursor jumps to the end; holding X does not keep erasing

- **Category:** Bug (input) · **Priority:** High · **Platforms:** all with the Reflux keyboard
- **Components:** `ui` (`state/Keyboard.kt` `KeyboardSession`, `components/TextEntry.kt` `rememberFieldValue`, `AppState.repeatsWhileHeld`); `desktop:app` (`GamepadTranslator` `repeats`)
- **How found:** the Windows controller walk (2026-11-19).
- **Phase:** 2 · **Status:** Fixed (automated; walked on Windows with a physical controller) · **Last updated:** 2026-11-19
- **Related:** B-023, B-011

**Description (owner).** Typing A, B, D, LB once, C, then E gave ABCDE rather than ABCED: after one letter the cursor went back to the end. The cursor was not drawn where it was, in either the keyboard's box or the search field, whose caret stayed at the start. Holding X erased only one character.

**Cause.**
- After each key the session read the field's text back at once. A field hands its new text back only when it is composed again, so the session took the old text as a refusal and put the cursor at the end.
- The field (a `String` `BasicTextField`) kept its own selection, at 0.
- The desktop controller translator repeated only directions.

**Fix.**
- The session keeps what it wrote as its record; the cursor stays where it was put while the field shows that text. It goes to the end only when the field shows something else (a refused character, a physical keyboard's edit).
- Fields take their caret from the keyboard's cursor while it is open for them (`rememberFieldValue`).
- Erase and the cursor buttons repeat while held on the keyboard (`repeatsWhileHeld`). Android already repeats held buttons.

**Tests.**
- `KeyboardSessionTest.theCursorStaysWhereItWasPutWhenTheFieldCatchesUpLate`, the reported sequence with a lagging field.
- `InteractionContractTest.searchIsUsableWithAControllerAlone`: the field's caret follows, letters go in at the cursor, and X repeats only while the keyboard is open.
- `GamepadTest.aButtonTheAppSaysRepeatsRepeatsLikeADirectionAndStopsWhenItNoLongerDoes`.

**Verification:** Windows, physical controller, by the owner: "All correct" (ABCED, the cursor visible in both places, holding X keeps erasing).

<a id="b-055"></a>
### B-055: Controller hints: LT hides them; keys in their controller shapes; calm motion

- **Category:** Feature (controller UX) · **Priority:** Medium · **Platforms:** all with a controller
- **Components:** `ui` (`components/Focus.kt` `ButtonPrompts`, `KeyCap`, `HoldPrompt`; `RefluxApp.browsePrompts`, `rememberBackHold`; `AppState.hintsHidden`, `toggleHints`); `core` (`SemanticAction.TOGGLE_HINTS`, `InputMapping`)
- **How found:** the owner, during the follow-up's Windows walk (2026-11-19)
- **Phase:** 2 (the owner's request during the approved follow-up) · **Status:** Fixed (walked on Windows by the owner: "Looks right") · **Last updated:** 2026-11-19
- **Related:** B-039, B-052, F-P2

**Requests (owner, in order).**
- LT hides the hints; hidden, only LT's own hint stays, to show them again.
- The hints made elegant, shown only where they mean something, and the bar expanding and shrinking smoothly.
- After a first attempt:
  - the keys outlined as before, not filled;
  - A, B, X and Y round, and the bumpers and triggers in their own shapes;
  - more legible;
  - calm motion: the first attempt's spring bounced, and LT moved as the bar resized;
  - the hold hint not making the bar taller.

**Implementation.**
- **LT** (`TOGGLE_HINTS`) while browsing toggles `hintsHidden`, kept as the device setting `controller_hints`. Hidden, the bar shows only "LT Show hints"; shown, it ends with "LT Hide hints". In the player LT is still slower, and on the keyboard Shift.
- **Keys:** drawn outlined in their controller shapes. Face buttons are circles (PlayStation's ✕ ○ □ △ as shapes), bumpers flat with rounded tops, triggers taller with rounder tops, and menu buttons small pills. Outline 42% and fill 16%; labels at 86% white.
- **Motion:**
  - Each hint keeps its place while the bar is up, opening or closing where it belongs, toward the bar's anchored end, on one 220 ms ease with no overshoot.
  - The bar is exactly as wide as its hints at every moment; nothing animates its size separately, so LT at the end stays put.
  - A changed label cross-fades in place.
- **Hold (B-052):** B's own circle is the ring that fills over the 700 ms hold, and a small ▼ sits in the bar's margin above it. The bar's height never changes.

**Tests.** `HintsTest`:
- LT hides, leaving its own hint; the buttons still work while hidden; LT shows them again;
- a PlayStation pad named in its own terms;
- kept after a restart.

`MiniPlayerTest` (the hold mark, the ring half full half way and full at the end, empty on release), `DirectionalInputTest`, `ControllerFeelTest`, `InteractionContractTest`. Rendered and looked at: Xbox, PlayStation, hidden, and the mini-player's hold.

<a id="b-056"></a>
### B-056: The screen blanks briefly when the mini-player is closed (Windows)

- **Category:** Bug (rendering) · **Priority:** Medium · **Platforms:** W (seen); others not checked
- **Components (likely):** `desktop:app` (`VideoSurface`, `VideoOverlay`, `SurfaceCorners`: the video surface and its controls window torn down together); `playback:mpv`
- **How found:** the owner, closing the mini-player during the follow-up's Windows walk (2026-11-19). By controller (RT or a held B) and by mouse alike: "the screen blanks for a few 100 ms".
- **Phase:** 2 (found in its verification) · **Status:** Deferred (the owner's decision, 2026-11-20: accepted as a known minor issue; skipped in Phase 2, a later beta if evidence comes up) · **Last updated:** 2026-11-20
- **Related:** B-002, B-052

**Owner's decision (2026-11-20, Phase 2's closure):** a minor nitpick and not a Beta 2 blocker. No further investigation in Phase 2. It stays documented, to be revisited in a later beta if reproducible evidence (an on-screen capture of the blank) comes up. It is not a failure of Phase 2's verification.

**Investigation so far.**
- **Not today's B-002 change:** the owner saw the same blank in a build with Java2D's Direct3D pipeline forced back on.
- **Not the new buttons:** a mouse click on the mini-player's own close does it too.
- **Not in Reflux's drawing:** 20 PrintWindow captures of Reflux's window across 1.5 s after the click showed no blank frame. It is therefore likely at the composition level, as the native video surface and the controls window go: a heavyweight child removed from a Compose window, or DWM recomposing.
- A capture of the window's area on screen was tried, but the driver's own setup of playback was unreliable, and it was stopped rather than kept trying.

**Next:**
- an on-screen capture of the close, done with the owner present;
- comparing the full player's close (Back from it), which tears down the same surface;
- if confirmed, hiding the surface and the controls window first and disposing them a frame later, or keeping the surface until the page under it has drawn.

<a id="b-057"></a>
### B-057: Search redesign: the idle page, a real filter, shortcuts from the library, results in sections

- **Category:** Feature (UX) · **Priority:** Medium · **Platforms:** all
- **Components:** `ui` (`screens/SearchScreen.kt`, new; `state/SearchModels.kt`, new: `SearchScope`, `QuickFind`, `GenreFind`, `SearchDiscovery`, `searchDiscovery`, `searchSections`, recent searches; `AppState.searchScope`; `BrowseScreen.kt` loses the old Search)
- **How found:** the owner's Search steer (2026-11-19): "stale, under-designed, and visually empty; the filter chips and suggestions are the weakest part"
- **Phase:** 2 (approved Search UX improvement) · **Status:** Fixed (automated; renders looked at; device walks below) · **Last updated:** 2026-11-19
- **Related:** B-011, B-034 to B-037, B-010, B-051, B-054

**Audit (before).**
- **The page:** a field, a single row of five fixed text chips, and an empty page below.
- **The chips** were not filters. They were smart-search queries ("4K movies I haven't watched", "unfinished shows", "90s movies", "favorites", "movies under 2 hours"), offered whether or not the library had anything for them.
- **Interpretation:** the only "filters" were the read-only chips saying how a query was understood. There was no way to narrow a search.
- **Results:** one grid, films and shows mixed. The no-results state was B-037's.
- **Input:** controller and remote reach the field (B-011, B-023); a mouse has the Reflux keyboard on a desk (B-051).

**Design decisions.**
- **The field leads:** taller (64 dp; 56 on a phone; 60 on a TV), with a brighter rim and icon when focused. Clear and (on a desk) the keyboard button stay inside it. The placeholder stays B-034's.
- **A filter, separate from suggestions:** All / Movies / Shows, a segmented switch that narrows typed queries, shortcuts, their counts and the empty state alike. It sits on the field's line where there is room, and under it on a phone.
  - With results, Down from the field (and the keyboard's Done) goes straight to the first result, as before. The switch is one step up from the results.
- **The idle page, from this library only:**
  - **Recent:** the profile's own recent searches on this device, recorded when a search led somewhere (a result opened, or Done), six at most; Clear forgets them. They are never sent anywhere.
  - **Quick finds:** compact tiles, each an emblem (New, 4K, HDR, 2h, ’10, a play or heart icon), a name and how many titles it finds here. They are offered only when the library has something for them: continue watching, not seen yet, favorites, 4K, HDR, under 2 hours, and the library's two biggest decades.
  - **Genres:** the library's own genres by size (up to 12; 8 on a phone), as tiles with a muted hue of their own and a count.
  - A library with nothing to suggest yet gets a short word on what Search does, not an empty page.
  - No posters fill space; nothing is offered that finds nothing.
- **Results:** a quiet line with the count and each thing understood ("12 results · Movies · 4K"); sections with headings and counts when films, shows and episodes are all found; the same poster cards, opening Details as before.
- **Nothing found:** no "0 results" line. The query stays in the field, and the page says so. Clear search; Search everything when the switch narrowed it (else Browse movies); and up to three quick finds that do find something.
- **Layout by screen:** tiles in as many equal columns as fit (four quick finds and five genres on a desktop window; two across a phone; three or four larger ones on a television). Plain rows, so a D-pad moves along and between them. Tiles light on focus without lifting, so a focus ring never meets a neighbour (B-010).

**Tests.**
- **`SearchDesignTest` (6):**
  - only what the library has, with counts, and a quick find asks its query;
  - the switch narrows results and the empty state, offers Search everything, and the idle counts follow it;
  - sections by kind;
  - a search that opened something is remembered, asked again, and cleared;
  - a controller goes from the field to a tile and chooses it, without typing;
  - renders at a phone, a tablet (1280 × 800), a desktop window and a television.
- **Updated:**
  - `CardLayoutTest` (tiles in rows, rings apart);
  - `ScreensTest` (idle and no results);
  - `PointerTest` (a genre tile by mouse);
  - the Android walk (a quick find is a finger's target).
- **Unchanged and passing:** `InteractionContractTest` (Search with a controller alone), `TelevisionTest` (Search from the remote), and `PointerKeyboardTest` (the desk keyboard button).

**Second design (2026-11-19, after the owner's review of the first on Windows).** The owner found the first design out of place in Reflux:
- the scope switch was a widget bolted to the field;
- quick finds looked like dashboard metric tiles;
- genres were a rainbow of gradient boxes;
- too many modules, each in its own box.

Asked for a rethink, not a tweak, the page was rebuilt as **one search line with an editorial index beneath it**:
- **Scope as part of the search:** All / Movies / Shows are plain text tabs on the field's own line, the chosen one bright with a short rule under it, no container. It is the same on every screen. With a query, the count and what was understood sit at the far end of that line ("Unwatched · 12 results").
- **No helper line, no boxes, no badges, no colours.** Hierarchy is the field first, then type: small letter-spaced labels ("Recent", "Start with", "Genres"), body-sized lines, and display-sized genre words.
- **"Start with"** replaces the quick-find tiles: a list of lines, each a name with its count quietly at the right edge, lit softly when pointed at or focused. Recent searches sit above it in the same column, with Clear.
- **Genres as an index:** the library's genres set as words in the section-title size, flowing and wrapping, each with a small superscript-like count, underlined and lit when pointed at or focused. Counts are secondary.
- **Layout:** wide screens put "Start with" in a narrow left column and the genre index in the wide right one; a phone stacks them; a television sets the same at its larger type with wider gaps.
- **Focus path:** Down from the field goes straight to the results; Up walks back over what is on screen (results, then the tabs, then the field). Idle, Down goes from the field to the tabs, then into the index.
- **Nothing found:** the title-sized message, its actions, and "Or start with" as lines of the same index.
- **Kept:** every useful shortcut, genre filtering, the scope filter, results in sections, clear, the desk keyboard button, IME, controller and remote, and focus rules.

**Tests (second design).**
- `SearchDesignTest` 6/6 (counts shown, none zero); `CardLayoutTest` (lines and words keep their rings apart);
- `ScreensTest`, `PointerTest`, `InteractionContractTest`, `PointerKeyboardTest`;
- `TelevisionTest` (Up from a result reaches the tabs, then the field);
- renders looked at: desktop idle with Recent, phone, television, results, no results.

**Outstanding:** the owner's review.

<a id="b-058"></a>
### B-058: Linux on a Wayland session: the video covered the player's controls and sat out of place

- **Category:** Bug (playback, platform) · **Priority:** High (Linux) · **Platforms:** L (GNOME on Wayland, Ubuntu's default; Reflux runs through XWayland)
- **Components:** `desktop:app` (`DesktopPlatform.embeddedOptions`), `playback:mpv` (`MpvPlayer.create`, list options)
- **How found:** Phase 2's closing Linux VM walk (2026-11-20). In the player, only the controls' ▼ and × showed (above the picture), never the bottom bar. The pointer never brought the controls back, and the picture sat about 22 px low.
- **Phase:** found in Phase 2's closure and fixed there. It is older than Phase 2: the released `0.9.0-beta.1` does the same in the same VM. Its allocation is the owner's to confirm. · **Status:** Fixed · **Last updated:** 2026-11-20
- **Related:** B-031, B-002

**Cause (verified).**
- Reflux gives libmpv its own X11 window (`wid`). On a Wayland session, mpv's GPU output probes Wayland first. It cannot embed into an X11 window, so it made a Wayland surface of its own above Reflux's windows. That surface covered the controls window (which was correct in its own pixels, read with `XGetImage`) and took the pointer.
- **Shown three ways:**
  - Reflux's redacted mpv log (`REFLUX_MPV_LOG`): "Initializing GPU context 'auto'" then `'waylandvk'`;
  - a bare libmpv with an X11 `wid` reports `current-gpu-context = wayland`;
  - starting Reflux without `WAYLAND_DISPLAY` set put everything right.

**Fix.**
- On Linux the embedded player is given `gpu-context=x11egl,x11,x11vk`: X11 contexts, EGL first.
- **One name a build lacks no longer drops the whole list.** Ubuntu's libmpv 0.41 has no `x11` (GLX) context and rejected the list as a whole. So a list option that is rejected (`gpu-context`, `gpu-api`, `vo`) is set again with only the names this libmpv takes, in order.

**Tests:** `EmbeddedOptionsTest` (3), `ListOptionTest` (3).

**Verification (Linux VM, not physical):**
- under Wayland, mpv's log says "Initializing GPU context 'x11egl'";
- the full controls show over the picture, and the pointer brings them back;
- the picture is in place;
- playback advanced 0:18 → 0:24 over 5 s;
- pause, seek +10 s, Esc to the mini-player (the picture follows into the dock), and the mini-player's close all work.

**Outstanding:** a physical Linux desktop (the owner's procedure in VERIFICATION.md), with a real GPU, on Wayland and on X11.
- **RC 1 Part 1 (2026-12-04):** **Verified (Linux VM)**: the integrated renderer draws the controls over the picture in one window (2026-12-04). A real GPU and X11 are limitations, not a Part 1 blocker ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-059"></a>
### B-059: A Search tab clicked with the mouse took the typing from the field, and Backspace then left Search

- **Category:** Bug (input) · **Priority:** Medium · **Platforms:** W, L (pointer)
- **Components:** `ui` (`SearchScreen`: `ScopeTabs`, "Search everything")
- **How found:** Phase 2's closing Linux VM walk (2026-11-20). Type "night", click the All tab, press Backspace to correct it: Reflux went back to Home. Backspace outside a text field is Back on a desktop (INPUT_MODEL.md), and the click had put focus on the tab.
- **Phase:** 2 (a regression of B-057's design) · **Status:** Fixed · **Last updated:** 2026-11-20
- **Related:** B-057, B-020

**Fix.**
- A tab chosen with the pointer hands the typing back to the field. A controller or the arrows keep focus on the tabs, to move along them.
- "Search everything" (in the empty state) gives the field its focus back for every input, as the quick finds already did.

**Test:** `SearchDesignTest.aClickedTabLeavesTheTypingInTheField`. It fails with the fix turned off and passes with it.

**Verification (Linux VM, not physical):** with the fix, "night", a click on Movies, then Backspace gives "nigh", still on Search.

<a id="b-060"></a>
### B-060: Panels opened in place (a confirmation, a rename, a PIN panel) lost focus, and Back skipped them

- **Category:** Bug (input, focus) · **Priority:** High (controller and remote) · **Platforms:** all with directional input (TV, controller, keyboard)
- **Components:**
  - `ui`: `Focus.kt` (`takesFocus`, `PanelReturn`/`returnsFocus`); `AppState` (Back closes an open panel first, and its route stays in the app while one is open);
  - the panels: `ProfilesScreen` (`Confirm`, `ClosesOnBack`, add and delete a profile, the deletion PIN) and `SettingsScreen` (rename, the PIN panels, clear watch history).
- **How found:** Phase 2's closing Google TV emulator walk (2026-11-20). A on "Clear watch history" showed its confirmation, but focus fell out of the page to the sidebar. B, from there, then left Settings for Home with the confirmation still open.
- **Phase:** 2 · **Status:** Fixed · **Last updated:** 2026-11-20
- **Related:** B-025 (the input contract), B-020, B-053

**Cause.**
- Each panel replaces, in place, the control that opened it. With that control gone, focus fell to the navigation.
- The panels' first controls were marked `initialFocus()`, which only says where the first directional press should go. It does not move focus.
- Back had no notion of a panel open on the page: `pane()`'s dismiss is a screen reader's action only.

**Fix.**
- **On opening:** a panel's first control takes focus as it appears, for input that shows focus. That is "Keep" on a confirmation, the field on a rename or PIN panel, and "Keep PIN" on removal. A pointer or a finger sees nothing change.
- **On closing:** when it closes (cancelled, kept, or done), focus goes back to the control that opened it.
- **Back:** Back (a remote's, B, Escape) closes the innermost open panel before anything else on the page, and its route stays in the app while one is open.
- **B-020's contract, refined:** with a keyboard, the first Escape still lets go of the field. The next one now closes the panel, and the one after leaves the page. Before, the second left the page with the panel open.

**Tests:**
- `PanelFocusTest` (3: confirmation, rename, PIN), on the television harness;
- `InteractionContractTest` (B-020's sequence updated as above);
- `AccessibilityTest` (39), `TelevisionTest` (5).

**Verification (Google TV emulator, by hand with gamepad keys):** A on Clear watch history puts focus on Keep. B closes the confirmation, stays on Settings, and focus is on Clear watch history again.

**Not walked on a device by a test:** on the emulator the accessibility tree runs behind a move, so a walk's check of where focus is pressed once too often. That landed on "Online metadata & artwork", and A turned it on. It was turned back off by hand, and verified off. The device walk therefore leaves Settings alone, and this behaviour is `PanelFocusTest`'s.

<a id="b-061"></a>
### B-061: The desktop app ended in Skia's native code when Direct3D failed while its window was resized (Windows)

- **Category:** Bug (crash) · **Priority:** High, provisional (a crash; one occurrence seen) · **Platforms:** W
- **Components:** `desktop:app` (the window); Compose Multiplatform's Skiko renderer (`skiko-windows-x64.dll`)
- **How found:** 2026-11-20, Phase 3's work: a JVM crash log (`hs_err_pid40688.log`) left in the repository's root by the owner's packaged desktop build (`jpackage` app version 0.9.31, run from `desktop/app/build/compose/binaries`), which had run for 11 h 43 min. Not caused by Phase 3's changes (the build predates them).
- **Phase:** Beta 6 · **Status:** Fixed for a lost graphics device (reproduced, automated); the first crash itself is not proved to have been one · **Last updated:** 2026-12-28
- **Related:** B-002 (monitors and window moves), B-056 (blank on closing the mini-player)

**Description.** `EXCEPTION_ACCESS_VIOLATION` reading `0xffffffffffffffff` in `skiko-windows-x64.dll` on the AWT event thread. The Java stack: a Swing layout pass resized the window's `ComposeWindowPanel` → `SkiaLayer.reshape` → `Direct3DRedrawer.renderImmediately` failed → `RedrawerManager.findNextWorkingRenderApi` (Skiko giving up on Direct3D and trying the next renderer) → `Direct3DRedrawer.dispose` → `ContextHandler.dispose` → a Skia object's native finalizer, which crashed. Heap 66 of 120 MB used: not memory exhaustion.

**Reading (not a confirmed cause).** Direct3D stopped working under the window (a device lost: a driver reset, the display sleeping and waking, a monitor or GPU change after almost twelve hours), and Skiko's fallback freed its Direct3D context in a way that crashed. That path is Skiko's, not Reflux's; Reflux chooses no renderer.

**Work record**
- **Reproduction:** not attempted on the owner's machine (the owner's displays and the owner's running session). Nothing in the log says what changed the window's size.
- **Options, for the owner:** (1) report it upstream with the log (JetBrains' Skiko) and update Compose Multiplatform when a fix lands; (2) pin `skiko.renderApi` to OpenGL or software on Windows (avoids the Direct3D fallback path at a performance cost, and needs its own measurement); (3) catch nothing: a native crash cannot be caught in Java.
- **Outstanding:** the owner's account of what happened at 11:37 (sleep, a monitor, a game); a reproduction; the decision above. The log is left in place, uncommitted.
- **Beta 3 Phase 1 (2026-11-29):** decision paper, no code. Reflux has Skiko 0.150.1 (Compose 1.12.1), where `Direct3DRedrawer.dispose` closes the context and then the device. Upstream rewrote that stack (skiko #1234, 2026-08-07; #1273, 2026-08-31): neither is in 0.150.1, both are in 0.156.1 and 0.157.0, and a fallback manager still exists there. No upstream issue found that matches (searched titles and text for device removed, device lost, DXGI, access violation), and **nothing shows that the rewrite cures it**. Not reproduced (the owner's displays). Options: (a) wait for a Compose release with Skiko 0.156 or later, and report the log upstream with the owner's agreement (recommended; no change now); (b) `skiko.renderApi=OPENGL` on Windows, which avoids the path and needs its own performance and video measurement; (c) accept. Status stays Investigating; the choice is the owner's.
- **Beta 3 observation (2026-12-02, static):** Beta 3 ships the same Skiko 0.150.1 (the installed `Reflux.cfg`), so it is exposed exactly as before. **The original `hs_err_pid40688.log` is no longer on disk** (not in the repository's root, the profile, Documents, the data folder or the install folder); its content survives only in this entry. No other `hs_err` file was found, and no `Reflux.exe` fault event since 2026-11-19 (those are B-050's); a JVM fatal error is not reliably in the event log, so that is not proof of absence. The packaged launcher passes no `-XX:ErrorFile`, so a recurrence writes its log to an unpredictable working directory and the support report cannot carry it. No stable Compose Multiplatform release newer than 1.12.x was found (1.13.0-beta01 is early access), so option (a) has nothing to adopt yet. **Candidate diagnostic for a future authorised build** (a fixed `-XX:ErrorFile` in the data folder, included in the support report): **the owner, 2026-12-02: not to be implemented now** (DECISIONS.md); B-061 stays open with its evidence. Reproduction (a Direct3D device reset while resizing) drives the owner's displays: only with permission and an idle PC. Register: [BETA-3.md](history/BETA-3.md#verification-matrix), section 5. **Last updated:** 2026-12-02
- **Re-read 2026-12-02 (later), no new evidence.** This PC since 2026-11-25: no `hs_err_pid*.log` under the profile, local app data, temp or installed programs; no Windows Error Reporting archive or queue entry for Reflux; the event log holds only two `RADAR_PRE_LEAK_64` memory-growth diagnostics (`javaw.exe` 25.0.2 on 11-26, `java.exe` 22.0.2 on 11-30), which are neither crashes nor Reflux's own runtime. Still open; the diagnostic is still not implemented.
- **Source analysis of the crash path (2026-12-02, Skiko's own code at the tags; nothing run, no change).** The code read at `v0.150.1`: `RedrawerManager.kt`, `Direct3DRedrawer.kt`, `Direct3DContextHandler.kt`, `ContextHandler.kt`, `Managed.jvm.kt` and `directXRedrawer.cc`.
  1. **The sequence matches the log.** A failed `renderImmediately` leads to `findNextWorkingRenderApi`. That calls `redrawerFactory(nextApi, oldRedrawer)`, which disposes the old redrawer. `Direct3DRedrawer.dispose` takes the draw lock, cancels the frame dispatcher, then calls `contextHandler.dispose()`. That closes the two swap-chain `Surface`s and then **`context.close()`**: the `GrDirectContext` is destroyed through Skia's native finalizer (`Managed.close` → `CleanerThunk` → `_nInvokeFinalizer`), which is the frame that crashed. Only then does `disposeDevice` delete the D3D12 device, fence and queue.
  2. **Nothing on this path notices a removed device.** `directXRedrawer.cc` never calls `GetDeviceRemovedReason` and never abandons the context. The Kotlin side calls `close()`, never `DirectContext.abandon()`. Skia's documented handling of a lost GPU context is to abandon it before destroying it, so that destruction does not touch the GPU. A normal destroy flushes and waits for the GPU's outstanding work, through the device's fence.
  3. **The crash address fits a removed device.** D3D12 documents that `ID3D12Fence::GetCompletedValue` returns `UINT64_MAX` (`0xFFFFFFFFFFFFFFFF`) once the device has been removed, and the crash read exactly `0xffffffffffffffff`. **Correlation, not proof:** the log has no native frames inside Skia to show which value was read.
  4. **The upstream rewrite keeps the same teardown.** At `v0.157.0` (`Direct3DRenderer.kt`, `Direct3DSwingRenderer.kt`, `directXRenderer.cc`), dispose is still `context.close()` then `disposeDevice`, with no abandon and no device-removed check. **So waiting for a newer Compose/Skiko (option (a)) is not shown to cure B-061.** It may still change timing, but nothing in the code says so.
- **Reading, revised (still not a confirmed cause).** The probable mechanism is the Direct3D device being removed (a driver reset, sleep and wake, a display or GPU change). Skiko's fallback then destroys a Skia D3D context as if the GPU were healthy instead of abandoning it, and the native teardown reads a value only a removed device produces. **What would confirm it:** a recurrence with its `hs_err` file (the candidate diagnostic), or a reproduction that forces a device removal, e.g. a deliberate GPU timeout (TDR) on a test machine. A TDR blanks every display and disturbs every running program, so it is never done on the owner's desktop while it is in use, and only with the owner's yes. **What it would mean for a fix:** an upstream report with this analysis (the owner's agreement to file); or, in Reflux, avoiding Skiko's Direct3D path on Windows (`skiko.renderApi`, option (b)), which needs a build and its own measurement. Both are owner decisions; neither is done. Priority unchanged (High, provisional; one occurrence).
- **Disposition (the developer, 2026-12-04): option A.** Not a V1.0 blocker on the available evidence; listed as a known issue in RC 1's release notes in cautious words. The crash-log diagnostic (option B) is not implemented in RC 1 and the upstream report is not filed; OpenGL (option D) is not authorised. Reconsidered only if the crash recurs or new evidence justifies it. The status stays Investigating and the mechanism a hypothesis ([RC 1](history/RC1-REHEARSAL.md#b-061)).
- **Upstream report drafted (2026-12-02, internal, not submitted):** [B-061-UPSTREAM-REPORT-DRAFT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/engineering/B-061-UPSTREAM-REPORT-DRAFT.md). Filing it is an external communication: the owner's. Re-checked the same evening: no `hs_err` file and no Windows Error Reporting entry for Reflux since 2026-11-25. Status unchanged: Investigating; the mechanism stays a hypothesis.
- **Reproduced and fixed (Beta 6, 2026-12-28).** D3D12 can take a device away from one process alone (`ID3D12Device5::RemoveDevice`), which is what a driver reset does to every program. Done to a window with Skiko 0.150.1 just before its size changed, the process ended in `skiko-windows-x64.dll` on the event thread in every run (5 of 5), from the same layout pass → `SkiaLayer.reshape` → `Direct3DRedrawer.renderImmediately`. It ended one step earlier than the crash of 2026-11-20: in `makeDirectXSurface`, which uses the buffers of a swap chain that could not be resized, and not in the fallback's `ContextHandler.dispose`. So a lost device does end Reflux in this place; that the first crash was one stays likely, not proved.
- **The fix** (`GraphicsLoss`, `SkikoGl.renew`): right before each picture Reflux asks the device whether it is still there. If not, it abandons Skia's context, which Skia asks for with a lost device, and has Skiko make the window's drawing anew. Direct3D stayed in use, at the same number of frames a second. The log says when it happened and why. OpenGL for everybody, the other way out, is not needed.
- **Limits:** the device is read from Skiko's own record, which is known for Skiko 0.150.1 only; with another version nothing is asked, and `SkikoGl.TESTED_VERSION` has to be looked at. A device lost between the question and the drawing, some thousandths of a second, still meets Skiko's fault. The video is libmpv's and has a device of its own: what it does after a real driver reset is not known. A real driver reset was not made, as it would have disturbed every program on the computer.
- **Tests:** `GraphicsLossWindowTest` (on request, Windows): a process of its own whose window loses its device three times, with and without a change of size, and once more before it closes. By hand 14 further runs with the fix, all well.

<a id="b-062"></a>
### B-062: A television started Home in the navigation when the featured work could not play, and Right could not leave it

- **Category:** Bug (focus) · **Priority:** Medium · **Platforms:** TV, F (any start with the hero's Play disabled)
- **Components:** `ui` (`HomeScreen` hero); `library` (`Featured.choose`)
- **How found:** 2026-11-20, Phase 3's Google TV emulator walk. The emulator's library was from a Jellyfin source that needed signing in again, so the featured work's Play was disabled.
- **Phase:** 3 (found and fixed in Phase 3's walks) · **Status:** Fixed (Google TV emulator walked; automated) · **Last updated:** 2026-11-20
- **Related:** B-014, B-053, B-025

**Description.** Home started with focus in the navigation rail rather than on the page; Right from the rail did not reach the page (nothing focusable level with it), and Down moved within the rail.

**Work record**
- **Not caused by Phase 3:** the build before Phase 3 (`9903e86`, built in a temporary worktree) behaved the same on the same emulator and library.
- **Cause:** the hero's Play is the page's starting focus (`initialFocus`), and a disabled button cannot take focus, so the start fell back to the navigation.
- **Fix:**
  - Where the hero cannot play now, Details is the starting focus.
  - The featured pick prefers works that can play now (`Featured.choose`), falling back to the rest.
- **Tests:**
  - `HeroFocusTest`: a television with the library away starts on Details; failed before the fix and passes with it. With the library there it starts on Play.
  - `FeaturedTest.whatCanBePlayedNowComesFirst`.
- **Walked:** the Google TV emulator starts on Details. Down then reaches a card, and the remote's Menu opens Quick View (screenshot looked at).
- **Outstanding:** owner acceptance.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-063"></a>
### B-063: On a Linux desktop scaled above 100%, Reflux was drawn at 100%: small, or enlarged and blurred by the compositor

- **Category:** Bug (rendering) · **Priority:** High (text blurred on a HiDPI laptop: unreadable) · **Platforms:** L (X11, and Wayland through XWayland)
- **Components:** `desktop:app` (`LinuxDisplayScale`, `Main.kt`, `VideoSurface.kt`)
- **How found:** 2026-11-20, the owner's cousin: CachyOS (KDE) on a Microsoft Surface Laptop 5, "extremely blurry" text (an owner's screenshot beside the file manager).
- **Phase:** 3 (found in its final validation; the owner's steer) · **Status:** Fixed (verified in the Ubuntu VM only; physical Linux, the Surface Laptop 5 with KDE, and mixed-scale monitors not tested: an accepted limitation) · **Last updated:** 2026-11-20
- **Related:** B-031 (Linux playback), B-002 (scaling on Windows)

**Versions:** Compose Multiplatform 1.12.1 (Skiko); Java 21 (bundled runtime); X11 toolkit (XToolkit; no native Wayland toolkit in that runtime), so on Wayland Reflux runs through XWayland. Renderer: Skiko's OpenGL on Linux; it plays no part (the scale is wrong before anything is drawn).

**Cause (measured).**
- **Java ignores the desktop's scale.** Java 21's X11 toolkit scales a window only by a whole `GDK_SCALE`: it ignores Xft.dpi, and rounds a fractional `sun.java2d.uiScale` down.
- **The probe:** Java 21.0.13 under Xvfb, `ScaleProbe` printing the default transform. The results were 1.0 plain; 2.0 with `GDK_SCALE=2`; 1.0 with `uiScale=1.5`; 2.0 with `uiScale=2`.
- **What the desktops do:** KDE and GNOME tell X11 applications their scale through Xft.dpi (144 at 150%, 192 at 200%), which GTK and Qt apply. Reflux ignored it and drew at 100%.
- **The two outcomes:**
  - Where the desktop lets applications scale themselves (KDE's "Legacy applications: Apply scaling themselves"; GNOME's XWayland native scaling), Reflux was half size or smaller.
  - Where the compositor scales X11 windows instead ("Scaled by the system"), it enlarged Reflux's 100% picture: blurred everything, text most visibly. This matches the report.
- **Not the cause:**
  - fonts or hinting (the text is rasterised at 1× correctly, then enlarged);
  - CachyOS itself;
  - Skiko's renderer.

**Fix.**
- **Reflux applies the desktop's scale itself** (`LinuxDisplayScale`): Xft.dpi ÷ 96 (from XSETTINGS, else `xrdb -query`), less what the toolkit already applies, so nothing is scaled twice.
  - Compose content is drawn at that density in the window's own pixels, in both Compose roots (the window and the player's controls window).
  - The window opens at the same size for the eye, within 90% of the screen.
- **Rounding:** to the desktops' eighths.
- **GNOME's large text:** its text-scaling-factor (which Reflux already applies to text alone) is taken out.
- **Overrides:** an explicit `GDK_SCALE` or `sun.java2d.uiScale` is respected, and `REFLUX_SCALE` sets the scale outright for a desktop that says nothing.
- **Recorded:** the applied scale goes into diagnostics.
- **Unchanged:** Windows and Android (the code returns 1 off Linux).

**Tests:** `LinuxDisplayScaleTest`, 5 cases:
- 125/150/175/200% at toolkit scale 1;
- `GDK_SCALE=2`, never doubled;
- 100%, and nothing known;
- large text taken out;
- the override, the rounding, and the `xrdb` parsing.

**Verified (VM, not physical): the Ubuntu 26.04 QA VM**, GNOME on Wayland, Reflux through XWayland, display set to 2560 × 1600. Captures are of Reflux's own window and compared at native pixels, without resampling.
- **100%:** Xft.dpi 96; nothing applied; unchanged.
- **200%:**
  - Xft.dpi 192.
  - Before (`REFLUX_SCALE=1`, the old behaviour): a 1360 × 823 window, everything half size.
  - After: ×2, a 2183 × 1345 window. The text is crisp at native pixels and the layout correct (the compact rail, as a 1150 dp window has).
- **125%** (GNOME's fractional and XWayland native scaling): Xft.dpi 192 over a 4096 × 2560 XWayland screen. GNOME draws X11 applications at 2× and reduces them, and Reflux's ×2 matches it.
- **Restored afterwards:** the VM's display (1280 × 800, 100%, no experimental features).

**Remaining:**
- **Physical checks (the owner's):**
  - the Surface Laptop 5 with CachyOS (KDE): 150%, both legacy-scaling modes;
  - Linux Mint (X11, Cinnamon);
  - a second monitor at another scale (the scale is read once at start: moving between monitors of different scales is not followed).
- **KDE's "Scaled by the system" mode:** it still enlarges every X11 application, Reflux included. The remedy there is the desktop's own setting, "Apply scaling themselves" (System Settings › Display & Monitor › Legacy Applications (X11)), which Reflux now honours. Its user documentation is for Phase 4's website work.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").
- **RC 1 Part 1 (2026-12-04):** **Verified (Linux VM)**, on its 2026-11-20 VM check; physical Linux is not required ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-064"></a>
### B-064: The adaptive keyboard did not follow the mouse: moving it changed only the hints, a click's first key was lost, a controller's first A typed nothing

- **Category:** Bug (input) · **Priority:** High (the owner: "the most important functional issue") · **Platforms:** W, L (the desk keyboard)
- **Components:** `ui` (`RefluxKeyboard`, `AppState` keyboard and modality), `core` (`KeyboardModeArbiter`)
- **How found:** 2026-11-20, the owner's physical controller and mouse walk on Windows.
- **Phase:** 3 (final validation) · **Status:** Fixed (automated with real mouse events; part of the build the owner tested and accepted; no separate owner confirmation recorded) · **Last updated:** 2026-11-20
- **Related:** F-P4, B-051, B-023

**Causes (each reproduced by `KeyboardWalkTest`, with real mouse events, before its fix).**
1. **Moving the mouse never showed the desk keyboard.** The keyboard measured the pointer's travel with `positionChange()`, which was zero for every move of a hovering mouse. It now measures from the last position it saw.
2. **The hints and the keyboard switched at different times.** The app's modality (which the hints follow) does not see moves over the keyboard. So the hints changed later, on a click's press, and the hints bar leaving moved the keys from under the pointer before its release. That click typed nothing.
   - Now the keyboard's switch sets the modality too, and the pointer taking over anywhere shows the desk keyboard after the arbiter's hold.
   - Not on a click's press.
   - A click anywhere on the panel, not only on a key, shows it on release.
3. **A controller's first A after the mouse only revealed the grid's focus.** It now types at once.

**Tests:** `KeyboardWalkTest`:
- every key by mouse, including Erase, Space, Shift, Caps Lock, Clear and Tab;
- the controller's first press types, X erases, and a mouse click types after the switch;
- the pointer's travel shows the desk keyboard without a key being clicked.

The existing `AdaptiveKeyboardTest`, `PointerKeyboardTest` and `KeyboardTest` pass unchanged.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-065"></a>
### B-065: The desk keyboard had an empty place where Tab is, and Backspace and Space were spelt out in large words

- **Category:** Polish (keyboard) · **Priority:** Low · **Platforms:** W, L
- **Components:** `ui` (`KeyboardLayouts`, `Keyboard`, `RefluxKeyboard`)
- **How found:** 2026-11-20, the owner's walk.
- **Phase:** 3 (final validation) · **Status:** Fixed (automated; part of the build the owner accepted) · **Last updated:** 2026-11-20

**Fix.**
- **Tab is a key where a physical keyboard has it.** In a search it takes the offered title (the focused one, else the first), as Tab completes in a terminal; elsewhere it finishes the field.
- **Erase is the conventional erase glyph,** drawn as a key outline pointing left with a cross. It deletes before the cursor, as before, and is never the cursor's arrow.
- **Space is a long bar.**
- **Screen reader names:** "Backspace", "Space", "Tab, take the suggestion".
- **Test:** `KeyboardWalkTest` (Tab fills "Blade Runner 2049").
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-066"></a>
### B-066: Profiles listed every other profile's Delete below them all, and the navigation's profile initial was oversized

- **Category:** UX · **Priority:** Medium · **Platforms:** All
- **Components:** `ui` (`ProfilesScreen`, `RefluxApp` navigation)
- **How found:** 2026-11-20, the owner's walk.
- **Phase:** 3 (final validation) · **Status:** Fixed (automated; part of the build the owner accepted) · **Last updated:** 2026-11-20

**Fix.**
- **A Manage button (⋯) beside each profile** opens that profile's options under its row, one at a time; Back closes the panel first.
  - **The open profile:** Rename (here) and Add a PIN or Change PIN (in Settings, where the current PIN is asked). It is not deleted while open, which keeps Reflux from being left without a profile; the panel says why.
  - **Another profile:** Delete…, confirmed, and with its own PIN where it has one. Its name and PIN stay its owner's.
- **Add a profile** stays apart from any one profile.
- **The navigation's initial** is icon-sized (20 dp beside 20 dp icons; its letter about half the circle). Profiles' own large initials are unchanged.

**Tests:** `ProfilesUiTest.eachOtherProfileIsManagedFromItsOwnMenu_theOpenOneRenamedOnThePageButNeverDeleted` (renamed in `39a0835`, RC 1 Part 2 Phase One, when the open profile moved to its page). The deletion tests (B-018, B-019) go through the new menu and pass.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-067"></a>
### B-067: The player's hints could not be hidden, LT changed the speed there, and hidden hints still showed LT's

- **Category:** UX (controller) · **Priority:** Medium · **Platforms:** All with a controller
- **Components:** `core` (`InputMapping`), `ui` (`AppState`, `PlayerOverlay`, `RefluxApp`)
- **How found:** 2026-11-20, the owner's walk.
- **Phase:** 3 (final validation) · **Status:** Fixed (automated; part of the build the owner accepted; B-071 followed from it and is verified) · **Last updated:** 2026-11-20
- **Related:** B-055

**Fix.**
- **LT shows and hides the hints in the player** as it does everywhere: one preference, kept across restarts (`controller_hints`).
- **Hidden means none,** LT's own included.
- **The triggers no longer change the speed in the player.** Speed is in Options, as before, and on the keyboard's `,` and `.`.

**Tests:**
- `HintsTest`: everything hidden including LT, and kept after a restart;
- `MiniPlayerTest`: the player's hints hidden by LT, playback untouched, and the choice kept.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-068"></a>
### B-068: With a controller, nothing brought the mini-player back to the full player

- **Category:** UX (controller) · **Priority:** Medium · **Platforms:** All with a controller and a mini-player
- **Components:** `ui` (`AppState`, `RefluxApp`), `core` (`InputMapping` glyphs)
- **How found:** 2026-11-20, the owner's walk: only by moving focus across the page to the video.
- **Phase:** 3 (final validation) · **Status:** Fixed (automated; part of the build the owner accepted) · **Last updated:** 2026-11-20
- **Related:** B-052

**Fix.**
- **Pressing the right stick** (RS on Xbox, R3 on PlayStation) brings the same playback back to the full player, from wherever focus is.
- **Why this button:**
  - It is the player's own stick (its scenes, B-029).
  - Nothing else uses it.
  - It never plays, closes or opens anything else.
  - Every other button is taken: A, B, X and Y; Start (Sources); View (fullscreen); the bumpers (sections); LT (hints); RT (closes the mini-player).
- **Hinted** as "RS Full player" beside "RT Close player", and hidden with the other hints.

**Tests:** `MiniPlayerTest.theRightStickBringsTheMiniPlayerBackToTheFullPlayer_andLtHidesThePlayersHintsToo`: minimise and restore three times, with focus moved, the same playback each time.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-069"></a>
### B-069: Quick View was too translucent over too strong a blur, and scene navigation spelt out "A Go here, B Stay"

- **Category:** Polish · **Priority:** Low · **Platforms:** All
- **Components:** `ui` (`QuickView`, `Glass`, `PlayerOverlay`)
- **How found:** 2026-11-20, the owner's walk.
- **Phase:** 3 (final validation) · **Status:** Fixed (automated; part of the build the owner accepted) · **Last updated:** 2026-11-20

**Fix.**
- **Quick View's surface:** a slightly darker, more solid tint (90%, a third of the way from the surface colour to the background) over 40% of the blur.
- **The dim behind:** 60% instead of 72%.
- **Unchanged:** the layout, the motion and the hierarchy.
- **Scene navigation's preview** keeps its picture and time; the "A Go here, B Stay" line is gone, and A and B still commit and cancel.

**Tests:** the Quick View and Trickplay suites pass.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").

<a id="b-070"></a>
### B-070: Added to Steam as a non-Steam game, Reflux showed only its name

- **Category:** Polish (desktop, outside the app) · **Priority:** Low · **Platforms:** W, L (Steam's library and Big Picture)
- **Components:** `design/brand/steam/`, `tools/brand/make-steam-artwork.py`
- **How found:** 2026-11-20, the owner's cousin, on Windows and Linux.
- **Phase:** 3 (the owner's steer) · **Status:** Fixed (the files made and checked; never applied in Steam on Windows or Linux: an accepted limitation) · **Last updated:** 2026-11-20

**Done.**
- **A Steam artwork set,** rendered from the brand's master geometry, in the same way as the store artwork:
  - the portrait cover, 600 × 900;
  - the landscape capsule, 920 × 430;
  - the hero, 3840 × 1240, with no lettering;
  - the lockup on transparency, 1280 × 264;
  - the icon, 256.
- **A README for people,** on Windows and Linux, covering every slot through Steam's own menus.
- **Nothing in the app changed.**

**Checked:** dimensions, modes (RGB covers, an RGBA logo and icon), the logo's alpha from 0 to 255, the brand's clear space, and the cover at 150 px wide. The covers and the hero, with the logo over it, were looked at together.

**Not done:**
- **Not applied in Steam:** Steam on this machine is the owner's, and adding a shortcut there changes their library. The owner's (or the cousin's) check.
- **Not checked against a client:** Steam's slot sizes are from Valve's library-asset sizes and current community guides, not checked against a client here.
- **Closure (2026-11-20):** accepted with Phase 3 by the owner (DECISIONS.md, "Phase 3 accepted and formally closed").
- **RC 1 Part 2, P3 (2026-12-05), `0de03db`:** Reflux now adds itself. Settings has **Add Reflux to Steam** and **Remove Reflux from Steam** in a packaged Reflux on a computer with Steam (`SteamShortcuts`, `design/brand/steam/README.md`). For each Steam account it writes the non-Steam shortcut to `shortcuts.vdf` and places the five images in `grid/` under the shortcut's ID: the CRC-32 of the quoted target and the name, with the top bit set. Every other shortcut is kept byte for byte, including types Reflux does not write. The file is backed up beside itself and replaced whole. Nothing is changed while Steam runs, and a file Reflux cannot parse is refused without being rewritten. Removing takes out only Reflux's entry and images. Steam has no description field for a non-Steam game, so none is set.
  - **Tests:** `SteamShortcutsTest` (9): format round trip, the ID, preservation, idempotent add keeping play time, removal, refusal while running, several accounts, no Steam, an unreadable file. `SteamSettingsTest` (2): the row, the refusal message, add and remove.
  - **Checked read-only** against this machine's real `shortcuts.vdf` (one shortcut; parsed and written back identical; Steam not running).
  - **Not done:** adding Reflux to a real Steam client and seeing the artwork there. Steam on this machine is the developer's own library, and a packaged build was not installed for it. **Steam-client verification pending.**
- **Steam client check (2026-12-06), with the developer's approval, Windows 11 development machine (physical), the real Steam client:** an isolated copy, the Windows zip built locally from `e4f6cb1` unpacked into its own folder, with its own data folder (`REFLUX_HOME`, also given to Steam's environment so a launch from Steam used it); the everyday installation and its data were compared file by file before and after: **unchanged**. Steam's `shortcuts.vdf` (one account had one, a Reflux entry of the everyday installation) was backed up first.
  - **Add** (Steam closed): "Reflux is in Steam's library for the 6 Steam accounts on this computer, with its artwork." Each account's `shortcuts.vdf` gained one entry named Reflux, target the isolated `Reflux.exe`, appid 2953878409, beside the existing entry, which was kept; five images under that ID in each `grid/`. **Pass.**
  - **In Steam:** a second "Reflux" in the library, with its hero and logo on its page (the existing everyday entry, which Reflux did not add, has none). **Pass.**
  - **Launch from Steam:** Play started the isolated copy (its path; its log "Reflux 0.9.0-beta.3 (e4f6cb1, modified) started" in the isolated data folder). **Pass.**
  - **Persistence:** after Steam was shut down and started again, the entry, its images and its page were as before. **Pass.**
  - **Remove** (Steam closed): only that entry and its five images went from each account; the everyday entry stayed; Steam then listed 41 games and one Reflux. **Pass.**
  - **Add again:** as before, the same ID and 30 images; launched from Steam again. **Pass.**
  - **Afterwards:** removed again; the account's `shortcuts.vdf` is byte for byte its backup; the files and folders the add created in the five other accounts were deleted; Steam left closed, as it was found.
  - **Not checked:** Big Picture mode, a Steam Deck, and Steam Input with a controller (none attached).
  - **Status:** P3 verified in a real Steam client on Windows (physical), Big Picture and the Deck aside.

<a id="b-071"></a>
### B-071: Hidden hints left a small dot where the bar was

- **Category:** Bug (visual) · **Priority:** Low · **Platforms:** All with a controller
- **Components:** `ui` (`RefluxApp`, `ButtonPrompts`)
- **How found:** 2026-11-20, the owner's manual test of the build with B-067 in it.
- **Phase:** 3 (final validation) · **Status:** Verified (physical: the owner's manual test of the rebuilt app on Windows, 2026-11-20) · closed · **Last updated:** 2026-11-20
- **Related:** B-067, B-055

**Cause:** B-067 made hidden mean no hints at all, LT's own included, but the browsing bars stayed shown while a controller was in use. A bar with no hints was still its frosted pill (its padding on a round surface), drawn as a small dot.

**Fix.**
- **Both browsing bars hide with the hints** (the bottom bar beside the navigation, and the top bar).
- **The bar keeps its last hints while it fades out,** and draws nothing when it has none.

**Test:** `RailEntryTest.hiddenHintsLeaveNoBarBehind`: once the hints are hidden there is no bar, empty or not.
- **Owner-verified (2026-11-20):** the owner tested the rebuilt application on Windows by hand and confirmed the fix ("all fixed"). Closed with Phase 3.

<a id="b-072"></a>
### B-072: Right from the sidebar sometimes did not enter Home (an old issue)

- **Category:** Bug (focus) · **Priority:** High (the owner: Home unreachable from the sidebar by controller or keyboard) · **Platforms:** W, L, tablets (the sidebar or rail beside the page)
- **Components:** `ui` (`RefluxApp`: focus from the navigation into the page; `RailFocus`, `FocusEntry`)
- **How found:** 2026-11-20, the owner's manual test of the final build. The owner says it was an old issue, never recorded.
- **Phase:** 3 (final validation) · **Status:** Verified (physical: the owner's manual test of the rebuilt app on Windows, 2026-11-20) · closed · **Last updated:** 2026-11-20
- **Related:** B-008 (the same failure when nothing had focus), B-062

**Reproduction (the test harness, before the fix).** Choose Movies in the sidebar, then Up and A on Home, then Right after a delay:

| Delay after choosing Home | Result before the fix |
| --- | --- |
| 0 to 120 ms | Focus ended on nothing |
| 250 ms | Focus stayed in the sidebar |
| 400 ms | Worked |

A second Right always worked. Every slower route tried (by Left or Y, after Quick View or Details, with a work in progress, by keys or a controller: 18 in all) worked. That is the "sometimes": in the real app Home reads its library and artwork before it can offer a place to start, so the window was wider than in the harness. Movies, starting on a plain grid, offered sooner.

**Causes.**
1. **The page's start was taken from the leaving page.** The focus entry learned which page was on screen only when it was next composed. A Right in the same instant as the choice took the start of the page that was leaving, and focus went with that page.
2. **No wait from the sidebar.** With nothing to start on yet, Right fell to the toolkit's own search, which found the leaving page (nothing) or nothing at all (the sidebar). B-008 had added a wait only for the case where nothing has focus.
3. **The sidebar returned focus to any page.** It went back to the item last left without checking which page that item was on.

**Fix.**
- **The entry follows the navigator** at once, for Right and for Y.
- **Right from the sidebar waits for the chosen page's start,** for up to about 1.5 s and as long as focus is still in the sidebar on that page, before the toolkit's search.
- **Focus returns only to the same page:** the sidebar goes back to an item only on the page it was left from.

**Tests:**
- `RailEntryTest.rightFromTheSidebarEntersHomeHoweverSoonAfterChoosingIt`: 0, 16, 120 and 250 ms. It failed at every one of these delays before the fix (by the probe) and passes with it.
- `HomeFocusTest`, `NavigationTest`, `TelevisionTest`, `HintsTest` and `MiniPlayerTest` pass.
- **Owner-verified (2026-11-20):** the owner tested the rebuilt application on Windows by hand and confirmed the fix ("all fixed"). Closed with Phase 3.

<a id="b-073"></a>
### B-073: A Home row's paging arrows showed while a controller was in use

- **Category:** Bug (input modality) · **Priority:** Low · **Platforms:** W, L (a mouse beside a controller or keys)
- **Components:** `ui` (`HomeScreen` rows)
- **How found:** 2026-11-20, the owner's manual test.
- **Phase:** 3 (final validation) · **Status:** Verified (physical: the owner's manual test of the rebuilt app on Windows, 2026-11-20) · closed · **Last updated:** 2026-11-20
- **Related:** B-042 (the same rule for cards)

**Cause:** the arrows showed while the row was hovered. A mouse resting over the row stays "hovering" while a controller or the keys move, so the arrows stayed.

**Fix:** the arrows show only while the row is hovered and the mouse is the input in use. They fade when a controller or the keys move, and come back when the mouse moves.

**Test:** `RailEntryTest.aRowsArrowsAreTheMousesAndFadeWhenTheControllerMoves`.

<a id="b-074"></a>
### B-074: Two `SourcesUiTest` cases time out under the full UI and core run

- **Category:** Test reliability (not a product bug) · **Priority:** Low · **Platforms:** the test machine (Windows)
- **Components:** `ui` tests (`SourcesUiTest`)
- **How found:** 2026-11-20, the UI and core run after B-071 to B-073 (941 tests, 2 failures).
- **Phase:** **Beta 3** (test infrastructure; registered at Phase 3's closure, after the freeze) · **Status:** Fixed in source (a proven cause of the symptom); not seen since · **Last updated:** 2026-12-01
- **Related:** B-044 (the other known intermittents)

**Observed.** `aServerThatIsAwayOrStopsAnsweringIsRemovedAtOnce` ("Timed out waiting for the server's films") and `aServerThatIsAwayStaysListedAndInTheLibraryAndCanBeSignedInAgain` ("Timed out waiting for the notice") failed in the full `:ui:jvmTest :core:jvmTest` run.
- **Rerun alone:** `SourcesUiTest` passed 11/11 at once.
- **History:** both passed in the full `./gradlew check` of the same day before B-071 to B-073, and those changes touch nothing they exercise.

**Reading (not a confirmed cause).** Their waits on servers going away are too short when the machine is loaded by the whole suite. A Jellyfin test container was also running on the machine at the time.

**To do (Beta 3):** run them repeatedly under load, find what they wait on, and make the waits deterministic without weakening the test (CLAUDE.md: intermittents are not "fixed" by weakening).

**Phase 4 (2026-11-21).**
- **What they wait on:** `Harness.await` is Compose's `waitUntil` with `PATIENCE_MS` = 30 s of wall-clock time; the two waits are for the library pipeline (the server's films arriving in `world.library`) and for the notice, both driven by coroutines on real dispatchers, not by the test clock. Under a loaded machine 30 s of wall clock can pass while the software-rendered frames and the scan compete for CPU; the reading above stands and is still not a confirmed cause.
- **Fresh full run:** `./gradlew check` at the start of Phase 4 (Windows 11, no Docker or emulator running, 16.8 GB free): `:ui:jvmTest` 548 tests, **0 failures**; `SourcesUiTest` passed in the full run. Not reproduced.
- **Second sample:** `./gradlew check --rerun-tasks` at Phase 4's end (every task executed): `:ui:jvmTest` 548, **0 failures**. Two full runs in a row without the failure; with Phase 3's failing run on a machine also running a Jellyfin container, load remains the likeliest reading.
- **Disposition:** stays **Investigating**, Beta 3 (test infrastructure). No test was changed: lengthening the patience would only hide a slow pipeline, and the fix is to make the wait deterministic (drive the pipeline from the test's dispatcher), which is Beta 3 work.

**The Windows acceptance audit (2026-11-24/25).**
- **Seen again, on Linux this time:** hosted CI run 45460552173 on `cachyos-final-audit` at `4be4c45`, Check (ubuntu-24.04), `:ui:allTests` 567, 1 failed: `aServerThatIsAwayOrStopsAnsweringIsRemovedAtOnce`, "Timed out waiting for the server's films" (line 533) after 30 s. The class's other tests took 2.7 to 22 s each on that runner. The branch changes nothing this test exercises (sources, the connect form, the pipeline).
- **Measured (Windows 11, a temporary probe in the test, removed afterwards: the pipeline's activity, the sources, the films and the notice every 20 ms from the sign-in):** unloaded, the films arrive **1.5 s** after the form is filled (sign-in 1 s, the source listed at 1.2 s, its scan at 1.5 s); the startup refresh had ended before the test reached the form. **Pinned to one CPU core** (the whole build, `start /affinity 0x1`, `--no-daemon`), three runs: **1.4 to 1.8 s**. The **full `:ui:jvmTest :core:jvmTest` run pinned to two cores**, twice (15 to 16 min each): **under 0.5 s**, both PASS. With the full `./gradlew check` earlier in the audit: **8 of 8 PASS** here.
- **Ruled out, by reading and by those measurements:** CPU load on the test (it barely slows at one core); state left in `HomeNetwork` by another test (`world()` resets it; `AccessibilityTest` only reads it; the UI tests run one at a time); a refresh dropped while another runs (`LibraryPipeline.refresh` queues behind one lock and joins a waiting request for the same source; nothing is dropped); the startup refresh holding that lock (over before the form here; its enrichment cannot wait: `FakeCatalog` has no delays and `ProviderGate` throws at once while resting); work left by earlier tests in the same JVM (the full suites on two cores did not slow it).
- **Not found:** the cause. The wait at line 533, unlike its twin at line 552, said nothing of the app's state when it timed out, so no failure so far has left evidence of where it stuck.
- **Changed:** the wait now reports, on timeout, where the app is, the pipeline's activity, each source with its availability, the films counted, the notice and the platform's reports (as line 552 already did). The patience is unchanged (30 s): not weakened. This is an investigation step, not a fix.
- **Next:** read that state from the next hosted Linux failure; until then, re-run and record both runs (CLAUDE.md, "Known intermittents").
- **Beta 3 Phase 3 (2026-12-01), a cause of the symptom found and proven:** `LibraryPipeline.refresh` lets a caller join a refresh that waits its turn. The watch is started again whenever a source is connected, removed or a profile opened (`AppState.watchSources`), which cancels the old one's jobs; a refresh of the new source that the watch had asked for first, cancelled while it waited, took with it everyone who had joined it: the caller's coroutine ended as if it had itself been cancelled, the source was left unread, and nothing was said until the next change. The state the failing wait would show ("the server's films" never come) is this one. It is a **defect of the product**, not only of the test.
- **Proof:** `LibraryPipelineTest.aRefreshThatWasJoinedIsMadeThoughWhoAskedFirstGoes` fails on `5343382` and passes on `a67b5af`. **Not proven:** that this, and not something else, was what each hosted failure met; no run has been seen to fail with the state reported.
- **Compared:** giving the pipeline a scope of its own (the refresh outlives its caller, and nothing then ends it with the application), patience (hides it), asking again by whoever joined (chosen: the smallest, and cancelling still cancels only who was cancelled). **Fix:** `a67b5af`.
- **RC 1 Part 1 (2026-12-04):** Fixed (automated): a proven cause, fixed; not seen in Part 1's runs ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-075"></a>
### B-075: Store "What's new" text included category headings

- **Category:** Release tooling (not in the app) · **Priority:** Medium (it would have reached both stores' listings) · **Platforms:** Google Play and Amazon Appstore release notes
- **Components:** `tools/release/release.py` (`plain_text`, `store_text`)
- **How found:** 2026-11-21, Phase 4, while grouping every CHANGELOG release under categories: Phase 3 had introduced `###` category headings in Unreleased, and `plain_text` treats any non-empty line that is not a `- ` item as an item, so Beta 2's store text would have begun "• ### Playback & Media".
- **Phase:** Phase 4 (release infrastructure, in the owner's Phase 4 scope; no product code) · **Status:** Fixed · **Last updated:** 2026-11-21

**Second part (found in the Phase 4 rehearsal).** Unreleased's preface paragraph ("Not in a downloadable build yet…") became the first store bullet; promotion renames only the heading, so it would have shipped too.

**Fix.** Lines starting with `#` end the current item and are skipped; a paragraph before the first item is skipped (a paragraph after the list is still kept, as an existing test requires). **Tests:** `test_category_headings_are_not_store_items`, `test_a_preface_before_the_list_is_not_a_store_item` (new); `python -I -m unittest discover -s tools/release -p "test_*.py"`: 49 tests, OK. **Rehearsed:** `release.py notes --version 0.9.0-beta.2 --allow-unreleased` on the real CHANGELOG: store text 446 of 500 characters, starting with the first change, no heading. **Not verified:** a run in the release workflow (no release has been cut). **For the owner:** Beta 2's long items leave room for two in Play's 500 characters; BETA-NOTES.md's highlights can replace them by hand.

<a id="b-076"></a>
### B-076: On the Downloads page, a remote's Right can be lost just after the list changes (CI, Linux)

- **Category:** Focus timing (TV and controllers) · **Priority:** Low · **Platforms:** found in a test on the hosted Linux runner
- **Components:** `ui` (`DownloadsUiTest.aRemoteReachesEveryDownloadControlAndFocusComesBack`; the television's focus-entry rule)
- **How found:** 2026-11-21, hosted CI run 44912262295 on `ecce561` (the `0.9.0-beta.2` promotion): Check (ubuntu-24.04), `:ui:jvmTest` 548 tests, 1 failed: "Timed out waiting for focus on its removal. Instead: [the download's row]" (`DownloadsUiTest.kt:441`), after a second copy was added and the page opened, one Right press did not move focus to the row's removal button in 30 s.
- **Phase:** Beta 2 (a release blocker by the owner's decision of 2026-11-21: a scoped fix before release) · **Status:** Fixed (hosted CI green: run 44994139313 on `ff98a0d`) · **Last updated:** 2026-11-22

**Diagnosis (2026-11-21, Linux CI image locally, `reflux-linux-check`):**
- **Deterministic on Linux, not intermittent:** the hosted rerun of the failed job failed the same way, and the test failed 2 of 2 in the Linux image locally; it passes on Windows (hosted and local, 6 of 6).
- **Bisected** between the last green hosted Linux CI (`044c8f0`, main, 2026-11-17) and the release: the first failing commit is **`77b994c`**, "Beta 2 Phase 2: interaction contract, Reflux keyboard, controller mapping…"; its parent passes. B-072's `03b4ec2` is not the cause (its parent fails too).
- **What happens** (instrumented in a throwaway worktree, nothing committed): on the Downloads page the Right press reaches the toolkit's `moveFocus(Right)` through the ordinary path (focus in the page, not in the navigation), which **returns true**; the removal button is focusable and enabled, and the row and button bounds are the same as on Windows (only a 17 px vertical offset from font metrics). Focus is then **pulled back to the page's first row** before the test's next check: a focus-restart in the page's start rule, the family of the M11 race, newly reachable since Phase 2's contract.
- **Narrowed further (the owner authorised a scoped fix, 2026-11-21; eight instrumented runs in the Linux image, none committed):**
  - **The first Right after arriving is consumed:** with one press and then 3 s of the app's clock advanced, focus never reaches the removal button; a **second** press (after 100 ms) does. Advancing 2 s and requesting the button directly also lets the test pass.
  - **Ruled out:** the television start rule re-placing focus (no programmatic focus request happens after the press; stopping that loop on the viewer's move changed nothing); the toolkit's geometric search (an explicit `focusProperties { right = … }` from the line to its first action fails the same way); `FocusDirection.Enter` in `FocusEntry.start` (a plain request fails the same way; `Enter` dates from October anyway); the line taking focus itself on arrival (`initialFocus(onArrival = true)`); the input modality (already DIRECTIONAL before the press); the notice (still shown when the second press works); geometry (identical horizontally on Windows and Linux).
  - **So:** something in Phase 2's `77b994c` makes the first directional press after this arrival a no-op on Linux timing, while `moveFocus` reports success. Next step: bisect *within* `77b994c` by reverting its `RefluxApp.kt`/`AppState.kt` hunks one at a time in the Linux image (about 3 minutes a run).
- **Release consequence:** none of the candidate fixes held, so none was kept; under the owner's choice (fix before release) **Beta 2 is held** until this is fixed and hosted CI is green.

**Intra-commit bisect of `77b994c` (2026-11-22, Linux CI image, a throwaway worktree at `77b994c`; one change reversed per run, `DownloadsUiTest.aRemoteReaches…` once each):**

| Reversed (alone) | Result |
| --- | --- |
| nothing (baseline `77b994c`) | **Fails** (reproduced) |
| `RefluxApp.kt`: the directional routing (hunks 3+4, and 4 alone) | Fails |
| `RefluxApp.kt`: the text-entry bridge (5); the docked chrome condition (6); the keyboard panel (7); the page prompts (10); the activity arc (12+13) | Fails, each |
| `AppState.kt`: controller dispatch (6); the move's haptic feedback (7) | Fails, each |
| `RefluxApp.kt` 8+11, 0+1+2; `AppState.kt` 0, 1+2, 3, 4+5+8+9, 10–15 | Do not build alone (later code depends on them); not decisive |
| `components/Focus.kt` (its whole change in `77b994c`) | **Passes** |
| `Controls.kt`, `Artwork.kt`, `Platform.kt` | Do not build alone |

- **Cause:** `77b994c` changed `rememberFocusReturn` so an item becomes the one to come back to as soon as it **has focus** (B-008, `onFocusChanged` sets `entry.left`). An item's `returning` used to change only while the page was away; now it flips to true *while the item is on screen*, at its next recomposition after gaining focus. That recomposition enters the return branch for the first time, so its `LaunchedEffect` starts and **requests focus back onto the item**. On the Downloads page the line gains focus on arrival and recomposes as its copy's state settles: on Windows before the test's Right, on Linux's slower timing **after** it, so the Right's move (which `moveFocus` reported as done) was undone. The earlier instrumentation watched only `FocusEntry`'s requests, which is why it saw no programmatic request.
- **Fix** (`ui/.../components/Focus.kt`, `rememberFocusReturn`): focus is put back on an item only if it was the one to come back to **when it appeared** (`cameBackTo = remember(entry, screen) { returning }`). Coming back to a page composes its items afresh, so that case is unchanged; the item's offer to the focus entry (`DisposableEffect`) is unchanged, so B-008's return still works through it. Five lines; no test changed.
- **Regression test:** `FocusEntryTest.anItemThatBecameTheOneToComeBackToDoesNotTakeFocusBackWhenItRecomposes`: a television layout, a line and its action; focus on the line, then the action, then the line recomposes. **Fails without the fix on Windows** (focus back on the line), so it reproduces B-076 on every OS without depending on timing; passes with it.
- **Verification so far (2026-11-22):** Windows: `FocusEntryTest`, `DownloadsUiTest`, `HomeFocusTest`, `DetailsFocusTest`, `NavigationTest`, `TelevisionTest` pass. Linux CI image: `DownloadsUiTest` **3 of 3** pass (was 0 of 2 and failing at every Phase 2 hunk), `FocusEntryTest` passes. The full local check and hosted CI are in VERIFICATION.md, "B-076 fix".

**Evidence so far.** Passed on the hosted Windows runner in the same run, in the local full `check --rerun-tasks` on the same commit (1,650 tests, 0 failures), and 6 of 6 repeated local runs of `DownloadsUiTest` (Windows). No product or test code changed since Phase 3's accepted build. The key was lost, not slow: the likeliest reading (not confirmed) is the same family as the M11 race (history/verification/VERIFICATION-ALPHA-TO-BETA-1.md, "Hosted CI on bf71793"): the page's focus-entry rule placing focus again when its first item changes, after the key had moved it. A failed-job rerun of the CI run is recorded in VERIFICATION.md, "Beta 2 release".

**Release decision (2026-11-21, superseded the same day):** first judged not a blocker; then, with hosted CI red on every Linux run, the owner chose a scoped fix before release, so it **blocked Beta 2's gate (step 8)** until fixed; fixed 2026-11-22 (above), the test unchanged.

<a id="b-077"></a>
### B-077: `MpvEngineTest.theEnginesLogCarriesNoCredentials` can fail with a ConcurrentModificationException (test race)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** hosted Linux runner (four times by 2026-11-26)
- **Components:** `playback/mpv` tests only (`MpvEngineTest.kt`, `theEnginesLogCarriesNoCredentials`)
- **How found:** 2026-11-21, hosted CI run 44934158483 on `9604cc5`, Check (ubuntu-24.04): `:playback:mpv:test` 60 tests, 1 failed: `java.util.ConcurrentModificationException`. It passed in the next run (44941967966 on `dc70958`) and in every local run.
- **Phase:** Beta 3 (found after the freeze; not covered by the owner's B-076 authorisation) · **Status:** Fixed (test) · **Last updated:** 2026-11-30
- **Cause (from the code, not yet reproduced):** the test collects the engine's log lines into `Collections.synchronizedList` from mpv's log thread, and reads it with `lines.none { … }` / `lines.any { … }` (an iteration) without holding the list's lock, while the engine may still be appending; a synchronized list must be iterated under its own lock. The engine and its redaction are not involved: what the test checks (no token in the log) is unaffected.
- **Fix (Beta 3):** iterate a snapshot taken under the lock (`synchronized(lines) { lines.toList() }`), without loosening what is asserted.
- **Seen again (2026-11-25):** hosted CI on `406382b`, the Linux check's first attempt (CI 45585080925): `theEnginesLogCarriesNoCredentials` FAILED with a `ConcurrentModificationException` (reported at line 512, Kotlin's inline mapping of `lines.none { … }`), so the window tests after it did not run; the re-run of the job passed. Also the cause of the stop on `0377cab` (CACHYOS-FINAL-AUDIT-LEDGER.md). Still Beta 3 by the tracker; it now blocks a green hosted Linux check now and then: a candidate for the owner to authorise early.
- **Ubuntu (2026-11-26):** passed in the CI-equivalent unit check on the owner's laptop under Ubuntu 26.04.1 (one run; it is intermittent, so this decides nothing). Still open. [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)
- **Seen again (2026-11-26), the fourth time on hosted Linux:** CI [45829860032](https://github.com/Rifaque/reflux/actions/runs/45829860032) on `b823a74` (a documentation commit; `MpvEngineTest.kt` unchanged since `406382b`), Check (ubuntu-24.04): `theEnginesLogCarriesNoCredentials` FAILED, `ConcurrentModificationException` at `MpvEngineTest.kt:512`, as on `406382b`; the build stopped, so the desktop window tests did not run. Not re-run (the owner's instruction: no retry to obtain a green result). The occurrences: CI 44934158483 (`9604cc5`), the stop on `0377cab` (CI 45379331219), CI 45585080925 (`406382b`, first attempt), CI 45829860032 (`b823a74`). The specified fix is unchanged and not implemented.
- **Fixed (2026-11-30, Phase 3):** the lines are read held still (`synchronized`, as specified); what is asserted is the same. **On demand (Windows 11):** with a thread writing to the list while it is read, the old reading fails (`ConcurrentModificationException`, the hosted failure) and the new passes with the same thread. A first control, whose writer had ended before the reading, failed neither and was not counted. The test as committed: passed; on hosted Linux executed and passed once (46452552559), which for an intermittent decides little: the control does.

<a id="b-078"></a>
### B-078: Three real-window tests still expected the interface before Phase 2 (stale tests, CI Linux)

- **Category:** Test maintenance (stale expectations) · **Priority:** High for the release (it blocks hosted CI), none for viewers · **Platforms:** the Linux CI job's "Desktop window tests" step (Xvfb); these tests run nowhere else by default
- **Components:** `desktop/app` tests only: `BrowsingWindowTest` (`theMouseBrowsesTheRealWindow`, `aControllerBrowsesTheRealWindow`), `EmbeddedPlaybackTest` (`playsInsideTheWindowAndAnswersToTheMouse`)
- **How found:** 2026-11-22, hosted CI run 44941967966 attempt 2 on `dc70958`: with B-076 fixed, Linux's "Build and test" step passed for the first time since Phase 2 (`BUILD SUCCESSFUL in 51m 32s`), so the window tests after it ran; 77 tests, 3 failed. Every Linux run since `77b994c` had stopped before this step, and Phase 3 ran only `AboutWindowTest` (B-045), so the three had not run since Phase 2.
- **Phase:** Beta 2 (needed for the release's CI gate; test code only, no product change) · **Status:** Fixed (hosted CI green: run 44994139313) · **Last updated:** 2026-11-22
- **Cause, each an accepted Phase 2 change the test had not followed** (checked in the code, not assumed):
  - Search's idle page lists suggestions under "Start with" by title (B-034 to B-037): the test clicked a literal `favorites` and waited for "Try"; the page shows "Favorites" and "Start with".
  - The page's controller prompts are Select, Back, Y "Sidebar" and LT "Hide hints" (F-P2, B-055); Start (PlayStation: "Options") still opens Sources but is no longer advertised. The test waited for an "Options" prompt.
  - With a film in progress, Home leads with it (the featured title) and Continue Watching, so Recently Added is below the window, and Home is a lazy list that does not compose rows out of view (the row is still there, `library/Home.kt`). The test waited for "Recently Added" before opening a show.
- **Fix (tests only):** click "Favorites" and wait for "Start with"; wait for the `Triangle Sidebar` prompt (still a prompt in the controller's family's terms, as the test meant); after Back, wait for Home, then open the show from Shows. Nothing asserted was removed or loosened.
- **Verification:** reproduced in the Linux CI image (`tools/ci/linux-check.sh window`): 3 failed, the same messages. With the fix, `window 2`: **2 of 2 runs pass**, all three cases executed (not skipped). Hosted CI: VERIFICATION.md, "B-076 fix".

<a id="b-079"></a>
### B-079: The Linux CI job no longer fits its 60-minute limit (CI capacity)

- **Category:** CI infrastructure · **Priority:** High for the release (it blocks hosted CI) · **Platforms:** hosted `ubuntu-24.04` runner only
- **Components:** `.github/workflows/ci.yml`, job "Check" on Linux (`timeout-minutes: 60`: "Build and test", then "Desktop window tests")
- **How found:** 2026-11-21/22, with B-076 and B-078 fixed. Run 44941967966 attempt 1 (`dc70958`): cancelled at 60 min inside "Build and test". Run 44953745884 (`3986850`) attempts 1 and 2: **"Build and test" passed both times** (every test on Linux green), then cancelled at 60 min inside "Desktop window tests" (22:52 and 23:53 UTC). The only Linux job to finish since the fixes (44941967966 attempt 2, 56 min) finished early because three window tests failed fast (B-078).
- **Measured:** Linux `:ui:jvmTest` alone is 48.6 min of test time over 67 classes (no hang; slowest class 4.4 min); "Build and test" ~51–52 min; the window tests ~4–8 min more on the hosted runner. Before Phase 2 the job's tests were mostly restored from Gradle's cache, so the limit was never approached.
- **Phase:** Beta 2 (blocks the release's CI gate) · **Status:** Fixed (hosted CI run 44994139313 on `ff98a0d`: Linux 53.8 min, every job green) · **Last updated:** 2026-11-22
- **Options first offered (none applied):** raise the Linux job's `timeout-minutes` (for example to 90; nothing skipped or loosened, every test still runs and must pass); or move "Desktop window tests" into a job of its own with its own limit; or speed up the UI tests (Beta 3 work, not a release fix).
- **The owner's decision (2026-11-22):** not to raise the limit first, but to measure and shorten the Linux job, keeping the 60 minutes unless optimisation proves insufficient.
- **Measurements (2026-11-22; hosted logs of runs 44953745884 and 44941967966, and the Linux CI image limited to 4 CPUs and 14 GB like the runner):**
  - **Per step, hosted:** Linux "Build and test" 51–60 min, window tests 2–4 min, the rest under 1 min; Windows runs the **same Gradle command** in 25–30 min.
  - **Per task, hosted (gaps between task lines):** `:ui:jvmTest` **54.7 min on Linux, 25.2 min on Windows**; everything else (compilation, the other modules' tests, the CLI) about 3 min on both.
  - **Per test:** 542 UI tests in both; Linux 1.70× slower overall, **uniformly** (every class 1.6–2.3×; no outlier, no Linux-only wait or timeout). So the cost is per-frame work, not a hot spot.
  - **Why it did not use the runner:** the test task ran one JVM; sampling the container showed **about 1.06 cores busy** of the 4 allowed. Each class renders in software on one thread.
  - **Ruled out:** the build cache (working: unchanged inputs come from it, which is why `044c8f0`'s run took 2m43s; on a changed tree nothing can, and compilation is about 3 min); dependency downloads (restored by `setup-gradle`); package installation (20–40 s); the window tests themselves (2–4 min; the step reruns `:desktop:app`'s 77 tests, about 30 s of them not window tests: left as it is, not worth a risk to coverage).
- **Experiment (the 8 heaviest classes, 103 tests, 4 CPUs):** 1 JVM 927 s; 2 JVMs 548 s (1.69×); 4 JVMs 382 s (2.43×); the same 103 tests passing in each.
- **Change** (`ui/build.gradle.kts`, the UI module's test task only): `maxParallelForks = (availableProcessors / 2).coerceIn(1, 4)`: two JVMs on a 4-CPU runner, leaving a core for Gradle, the collector and Skia's threads (B-044's tests also read the wall clock). Safe because the UI tests share nothing across processes (no fixed port, file, home directory or preference; each world is made in its test; temporary directories are unique). No test, assertion, step or limit changed; `timeout-minutes` stays 60.
- **Verification:** the complete Linux job (`linux-check.sh`: `check`, then the window tests) in the CI image on 4 CPUs, **twice, every task executed** (the second with the build cache off): exit 0 both times, **25.8 and 26.4 min**; 1,595 distinct tests in `check` (549 UI), 0 failures, the same two UI skips as hosted CI (AboutUiTest's documented headless-Linux case; WebsiteShowcaseTest, on request); the window tests ran (10 more executed). Windows, the complete `./gradlew check --rerun-tasks`: **32m10s before, 6m31s after** on the development machine (4 JVMs there), 1,651 tests, 0 failures (one earlier run met B-080, unrelated). Hosted timings: VERIFICATION.md, "B-076 fix".

- **Hosted result of the change (run 44991408564 on `2f59c37`, 2026-11-22):** faster, but **less reliable**, so **reverted**:

  | | One JVM (before) | Two JVMs (`2f59c37`) |
  | --- | --- | --- |
  | Linux "Build and test" | 51.5–57.9 min; green 3 of 3 since B-076's fix | **28.5 min, 2 failures** |
  | Windows "Build and test" | 25–30 min; green in every run | **23.1 min, 1 failure** |

  - Linux: `VisualSystemTest.artworkIsReadForItsColorOnceNotOnEveryVisit` failed with "uncaught exceptions before the test started" (a `NullPointerException` from a coroutine on `Dispatchers.Default`, left by an earlier test in the same JVM: a latent leak that a different class order lands on another test); `SourcesUiTest.removingAServerSignsOutOfItAndAddingItAgainSignsInAfresh`, "Timed out waiting for the server's films" (B-074's class).
  - Windows: `HomeFocusTest.everyRoundTripFromHomeComesBackUsable`, "round 1: right lands in the page" (focus left on the navigation).
  - None of the three had failed with one JVM on the hosted runners; the container at 4 CPUs did not show it (2 of 2 green), so the hosted runners' 4 vCPUs are more contended than the container's.
  - The owner's constraints exclude making the tests less reliable, and rerunning until green would be exactly that; fixing the leak and the timing sensitivity is test-reliability work (B-044, B-074; Beta 3), not a CI performance change. `ui/build.gradle.kts` is back as it was.
- **Remaining bottleneck (evidence above):** `:ui:jvmTest`, serial: 51.5–57.9 min of "Build and test" on hosted Linux (one run was still in it at 59m45s when the limit stopped it), then the window tests 2–4 min, setup under 1 min: **about 54 to over 64 minutes** in all. No other safe saving exists in the job (compilation ~3 min, cached when it can be).
- **Recommendation:** raise the Linux Check job's `timeout-minutes` from 60 to **75**: the slowest observed need (over 64 min) plus about 15 % margin; every test still runs and must pass, nothing is skipped or loosened; Windows' jobs finish in 25–30 min, well inside either limit. Parallel test JVMs are a Beta 3 candidate once the leak and B-044/B-074 are fixed.
- **The owner's decision (2026-11-22):** approved 75 minutes for the Linux Check job only; the parallel experiment stays reverted; serial execution and every test kept. **Applied** in `.github/workflows/ci.yml`: `timeout-minutes: ${{ startsWith(matrix.os, 'ubuntu') && 75 || 60 }}` (Windows stays at 60). Nothing else in CI changed.
- **2026-11-30 (OD-20, the owner's decision):** 75 minutes no longer hold the Linux check with Phase 2's tests; **the limit is kept**, and Linux's UI tests run in four jobs of their own with it, every test kept ([CI-PERFORMANCE-AUDIT.md](engineering/CI-PERFORMANCE-AUDIT.md), section 11).
- **2026-11-26:** the `VisualSystemTest` failure of the parallel experiment has the same suppressed exception as [B-106](#b-106), which reproduces its cause (`AppState`'s start-up coroutines and construction order); B-106 holds that work. The other two failures here are not part of it.

<a id="b-080"></a>
### B-080: `JellyfinExecutionLiveTest`'s remux case can find the server's session unconfirmed (live test, intermittent)

- **Category:** Test reliability (live server) · **Priority:** Low · **Platforms:** the Windows development machine with a live Jellyfin server configured (`~/.reflux-live/jellyfin.env`); never runs in CI (it skips without a server)
- **Components:** `desktop/engine` tests only (`JellyfinExecutionLiveTest.everyDeliveryIsPlannedNegotiatedPlayedAndConfirmed`, line 147)
- **How found:** 2026-11-22, a complete local `check` during B-079's work: "expected PRESERVED but was UNKNOWN" for the remux delivery; its evidence line reads `actual UNKNOWN … unconfirmed CONTAINER VIDEO AUDIO`. The other five deliveries matched their plans. Run alone: failed once, passed once (`actual REMUX, video PRESERVED, audio PRESERVED`); the next complete check passed. It had passed in the morning's check too.
- **Phase:** Beta 3 (found after the freeze) · **Status:** Fixed (test; live server) · **Last updated:** 2026-11-29
- **Not caused by B-079's change:** it failed alone, with no UI test running; the engine and this test are unchanged.
- **Likely cause (not confirmed):** the test reads the server's account of the session 500 ms after the seek; when the server has not yet registered the remuxed session, Reflux correctly reports the delivery as unconfirmed. To investigate in Beta 3: wait for the server's session facts, as the subtitle case already waits, without loosening what is compared.
- **Beta 3 Phase 1 (2026-11-29):** cause seen: the evidence was read 500 ms after the seek, before the server told of the session, and was right a moment later. The test now waits up to 15 s for the server's account, its assertion unchanged (`201af48`). 3 of 3 live runs pass.

<a id="b-081"></a>
### B-081: `FirstRunTest` can find the first folder empty (real-window test, intermittent, Linux CI)

- **Category:** Test reliability (window tests) · **Priority:** Low · **Platforms:** hosted Linux runner, "Desktop window tests"
- **Components:** `desktop/app` tests (`FirstRunTest.choosingAFolderBuildsTheLibraryAndTheNextLaunchRemembersIt`, line 64); possibly the first scan's timing
- **How found:** 2026-11-22, hosted CI run 45003843008 on `b7d5ba2` (documentation only above `ff98a0d`): "Timed out waiting for \"Recently Added\"… On screen: Nothing to watch here yet, No movies or shows were found in My Media". The same code passed on hosted CI (44994139313 on `ff98a0d`) and in four Linux-image runs (B-078, B-079).
- **Phase:** Beta 3 (found after the freeze) · **Status:** Not Reproduced · **Last updated:** 2026-11-29
- **To investigate (Beta 3):** whether the first scan can run before the test's media is visible, and whether Reflux then picks it up by itself as the empty state promises (a product question, not only a test one); not weakened.
- **Beta 3 Phase 1 (2026-11-29):** the first scan was run 300 times on the old driver and 300 on B2-008's, with the availability watch beside it: 0 empty on either, so a link to B2-008 is **not shown**. the CI image's window suite (container, Xvfb, fallback renderer), from an LF checkout of 7f28f7c, 2 repetitions: 107 tests, 0 failed, 15 skipped in each, FirstRunTest among those that ran (2 of 2); in LinuxOverVideoWindowTest the sharp bars' edges 0 to 1 px, the blurred ones 8 to 9 px.

<a id="b-082"></a>
### B-082: Quick View waited for every episode of a long show

- **Category:** Performance · **Priority:** Medium · **Platforms:** all (shared UI); measured on the CachyOS laptop (physical Linux)
- **Components:** `ui` (`QuickView.kt`, `state/Models.kt`), `library` (`Library.showOutline`)
- **How found:** the owner's CachyOS audit brief (2026-11-24): Quick View took about 5 to 6 seconds on *The Vampire Diaries* (8 seasons) and *The Originals* (5 seasons). CACHY-003 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** the owner's CachyOS audit (authorised in the brief) · **Status:** Fixed · **Last updated:** 2026-11-30
- **Cause (measured):** Quick View built the whole details page model: an entry (artwork, watch state, metadata, availability) for the show, every season and every episode, a card per episode, the cast and version choices, none of which it shows. About 1 ms an episode on a fast desktop; many times that on a tablet or a Fire TV.
- **Fix:** `Library.showOutline` (seasons and episodes as plain items, with Next Up, an entry only for the show) and `quickViewModel`, which shares the show's facts and main-button label with the details page (`showSummary`).
- **Measured (same method before and after):** the model, on a copy of the owner's library: 143–161 → 6–7 ms (171 episodes), 77–84 → 4–5 ms (92), 39–41 → 3 ms (42). In the real shell (pane shown, polled every 80 ms): cold 813 → 202 ms and warm 242 → 81–84 ms for *The Vampire Diaries*.
- **Tests:** `QuickViewModelTest` (3, new: Quick View says exactly what the details page says, a started show included); `QuickViewUiTest` (6) and `DetailsFocusTest` (3) pass. Opt-in measurements: `QuickViewTimingTest`, `QuickViewWalkTest`.
- **Outstanding:** timing on the Pad 7 and the Fire TV (no device attached in the session).
- **Physical Xiaomi Pad 7 (2026-11-30):** see B2-010 in [the personal register](history/BETA-3.md#b2-010): cold 192 ms, warm 117 ms (medians) for 171 episodes. Fire TV: pending.

<a id="b-083"></a>
### B-083: On Linux the dock showed no Reflux icon: the window had no stable class and the archive no desktop entry

- **Category:** Bug (platform integration) · **Priority:** Medium · **Platforms:** Linux (found on Hyprland, XWayland)
- **Components:** `desktop/app` (`LinuxWindowClass.kt`, `Main.kt`, `build.gradle.kts`), `desktop/app/packaging/linux/install-desktop-entry`
- **How found:** the owner's CachyOS audit brief (BUG D). CACHY-001 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** the owner's CachyOS audit · **Status:** Fixed · **Last updated:** 2026-11-24
- **Cause (verified):** the portable Beta 2 window's class was `dev-reflux-desktop-MainKt` (the toolkit's default, from the Java main class; under tests another), and the archive shipped no `.desktop` file, so nothing could match the window to Reflux's icon.
- **Fix:** Reflux names its X11 windows `reflux` (with `--add-opens java.desktop/sun.awt.X11`; without it Reflux runs as before and says so in its log). The Linux archive has `bin/install-desktop-entry` (and `--remove`), which writes a per-user `reflux.desktop`: `StartupWMClass=reflux`, the archive's icon, the Exec path quoted as the specification says; a folder path with `%` is refused with a reason, since GLib's launchers cannot start it.
- **Tests:** `LinuxDesktopEntryTest` (3, new); the entry was also checked with `desktop-file-validate` and opened and launched through GLib (`Gio.DesktopAppInfo`) from paths with spaces, `$`, quotes, backquotes and backslashes.
- **Verified (physical Linux, Hyprland 0.57.2):** a development build's two windows are class `reflux` (`hyprctl clients`).
- **Outstanding:** pinning the entry in a dock and relaunching from it (the owner's procedure in VERIFICATION.md: it needs the owner's own dock).
- **Update (2026-11-25, the owner's final CachyOS session; physical Linux, Noctalia's dock):** the installer's entry pinned, launched by the dock's own activation (`gio launch`): class `reflux`, focused, Reflux's logo on the pinned icon, the running window grouped on it (VERIFICATION.md, "The owner's final CachyOS session"). The dock-pin check above is **done**; only a press on the dock by a person's finger remains the owner's. Reflux now also writes the entry itself (B-102). Release placement: with B-102 (the owner's decision). **Last updated:** 2026-11-25.
- **RC 1 Part 1 (2026-12-04):** **Verified (Linux VM)**: Reflux's icon, with one grouped window, in the VM's dock (2026-12-02, 2026-12-04). Pinning in a user's own dock is not automated ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-084"></a>
### B-084: On Hyprland the player was two windows: a video window without controls and a controls window on a blank panel

- **Category:** Bug (platform, rendering) · **Priority:** High (release-blocking on the owner's CachyOS acceptance) · **Platforms:** Linux; found on Hyprland 0.57 with a hybrid Intel/NVIDIA laptop
- **Components:** `desktop/app` (`Main.kt`, `LinuxGlVideo.kt`, `SkikoGl.kt`, `DesktopPlatform.kt`; the fallback `LinuxVideoShape.kt`, `VideoSurface.kt`), `playback/mpv` (`MpvGlRender.kt`), `ui` (`player/VideoCutouts.kt`, the `cutsVideo` marks in `PlayerOverlay.kt` and `MiniPlayer.kt`)
- **How found:** the owner's CachyOS audit brief (BUG C), then the owner's rejection of the audit (2026-11-24): "one window contains the video with no visible controls; a second contains only the controls, on a blank background". CACHY-002 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** the owner's CachyOS audit · **Status:** Fixed (physical Linux, the owner's own check pending) · **Last updated:** 2026-11-29
- **Cause (measured on the real desktop):** the desktop player was the video (libmpv's X11 window in the main window) and the controls in a second, transparent window above it. On that XWayland, windows reach the compositor **without alpha**: the controls window's buffer was `rgb24`, and so was a plain Java window with a clear background, under every Java 2D pipeline and Skiko's software renderer, though the JDK reports per-pixel translucency supported. Its transparent areas were black: a dark panel over the picture, the controls' first frame laid out too small, and, as a separate toplevel, floated and blurred by the compositor and left behind on a workspace move. That XWayland had both GPUs open; a nested Hyprland on the Intel GPU alone kept alpha, which is why the audit's first check (a window rule, `opacity 1.0 override` and `no_blur`, in a nested Hyprland) passed there and failed on the real desktop. The rule cannot help: the window has no alpha to keep.
- **Fix (the owner chose a single window):** on Linux the video surface is the main window's own native child, placed where Compose lays out the video stage, and the controls are composed in the main window beneath it, over black. The surface's bounding shape (X SHAPE, `LinuxVideoShape`) leaves out the areas the controls draw, which they report with `Modifier.cutsVideo()`; its input shape is empty, so the pointer reaches the controls everywhere. No transparency is needed, and the compositor sees one window. Windows keeps its controls window; Android is unchanged.
- **Tests:** `LinuxVideoShapeTest` (6), `VideoCutoutsTest` (2), new; `EmbeddedPlaybackTest`, `MiniPlayerWindowTest`, `PlayerChromeResizeTest` branch where Linux has no controls window; the full desktop and UI runs (VERIFICATION.md).
- **Verified on the owner's real desktop** (Hyprland, a test workspace on the HDMI monitor, captures of Reflux's window only): playing tiled, floating, resized, paused, seeked, fullscreen and back, moved to another workspace and back, and the mini-player: one window throughout, a sharp picture, the controls over it, nothing left on a workspace.
- **Superseded on Linux (2026-11-24, CACHY-011):** the owner rejected the black bands. The picture is now drawn by Compose: libmpv's render API renders into a texture in Skiko's own OpenGL context, inside Compose's draw, and Skia draws it under the player's overlay (`MpvGlRender.kt`, `LinuxGlVideo.kt`, `SkikoGl.kt`, `GlibcTrim.kt`; `DesktopPlatform.kt`, `Main.kt`). The shaped window above is kept only as the fallback, named in the log (`linux-x11-shape-fallback`). Found and fixed while verifying: the renderer chosen before the window existed; the picture upside down; a playback with sound and no picture (the render context made after the file opened); decoding on the NVIDIA GPU for a picture drawn on the Intel one; ~12 MB of malloc arenas kept per playback. Decoding on Mesa is copy-back (`vaapi-copy`): zero-copy VA-API needs EGL and Skiko uses GLX (measured: `hwdec=vaapi` falls to software); on NVIDIA's OpenGL it is zero-copy `nvdec`. Tests: `MpvGlRenderTest` 2, `LinuxGlVideoTest` 5, opt-in `IntegratedPlayerLifecycleTest` and `IntegratedPlayerPerfTest`; `HyprlandWalkTest` +3 steps; `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` branch for a drawn picture. Verified on the owner's real desktop (VERIFICATION.md, "The Linux picture in Reflux's own scene"); measurements and limits in CACHYOS-FINAL-AUDIT-LEDGER.md, CACHY-011. Then, from the owner's test: the docked video kept square corners inside the rounded card; the video canvas is now clipped to the dock's own radius (`pictureClip`), verified in the floating nested Hyprland (CACHY-011).
- **Outstanding:** the owner's acceptance of the Linux player (the owner played it on the CachyOS desktop and reported it working, then the corners, fixed in `1da6aaf`); CachyOS was retired on 2026-11-24, so the acceptance and the corner fix's real-desktop check wait for the next Linux machine. Not merged into `main`.
- **Update (2026-11-25, the owner's final CachyOS session; physical Linux):** the corner fix **was** checked on the real desktop after all (the owner brought the laptop back): the docked video's own pixels stop at the curve, at the display's scale and at 1.25, during the move and at rest (`MiniPlayerCornersWalkTest`); accepted as measured. One lifecycle defect found and fixed (B-099). The player window tests passed on both renderers (B-092). The sentence above ("wait for the next Linux machine") is superseded for the corners; **still open:** the owner's formal acceptance of the integrated player and its release placement (the ledger, "Closure": recommended for the Linux beta, "Beta 3-class in size"), and its first validation on Ubuntu ([BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu), section 4). Verified on one machine only (Intel, Mesa, Hyprland, XWayland). **Last updated:** 2026-11-25.
- **Ubuntu (2026-11-26), physical laptop, GNOME 50.1 on Wayland (XWayland), Mesa 26.0.8, libmpv 0.41.0:** the integrated picture was selected for every playback and drew on Intel's Mesa (ARL), 0 dropped frames with the window visible, A/V ~0, the lifecycle walk 8 of 8 contexts released; decoding went to NVIDIA instead of `vaapi-copy` on Intel (new: [B-104](#b-104)). Covered XWayland windows are throttled to ~1 fps, which a perf walk must not mistake for dropped frames. [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu), section 4
- **Beta 3 Phase 1 (2026-11-29):** VM (GNOME, integrated and forced fallback): player walks pass on both renderers and the picture is sharp (B2-003's work record). Not a physical result; the owner's acceptance still open.
- **RC 1 Part 1 (2026-12-04):** Fixed; a named limitation: Hyprland is not reachable (CachyOS retired). The VM's GNOME session shows one window ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-085"></a>
### B-085: The Reflux keyboard was too large, repeated the field, and hid the results; Xbox-style shortcuts

- **Category:** UX · **Priority:** Medium · **Platforms:** every platform where the Reflux keyboard is used (controller, remote, desk)
- **Components:** `ui` (`RefluxKeyboard.kt`, `RefluxApp.kt`, `TextEntry.kt`, `state/Keyboard.kt`), `core` (`InputMapping`)
- **How found:** the owner's CachyOS audit brief (BUGs F and G). CACHY-005 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** the owner's CachyOS audit · **Status:** Fixed · **Last updated:** 2026-11-24
- **Before (renders):** a panel up to 980 dp wide with blank glass beside its keys, a copy of the field under Search's own field, and on a television a panel over the tabs and every result.
- **Fix:** the panel is as wide as its keys (about 660 dp at a desk, 600 dp on a television), with smaller keys (unit 74 → 56 dp at a desk, 66 → 50 on a television; height 46 → 40) and gaps (6 → 4); the typed text is shown in the keyboard only where the panel would cover the field (the field reports where it is), and is still said to a screen reader; suggestions kept; hints wrap on a narrow panel. Shortcuts as on an Xbox: the left stick's press is Shift, LT the &123 page (RT no longer is). Docked rather than dropped down from the field: DECISIONS.md, 2026-11-24.
- **Tests:** `KeyboardRendersTest` (6 renders, looked at); the keyboard and interaction suites in the full UI run.
- **Outstanding:** walks with a controller on a television, a tablet and a desk (no controller or device in the session).
- **Beta 3 Phase 2, emulators:** `aControllerWritesAWholeText` (`GroupBWalkOnDeviceTest`, emulators (`Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`), clean data, 2026-11-30) passed twice on each: a capital by the left stick, a number, Space by Y, a symbol by LT, erasing by X, Clear, Enter; what is found in sight above the keyboard (the pictures of the second pass looked at). A controller in a hand is the owner's.

<a id="b-086"></a>
### B-086: The PIN pad was a small pad in a wide panel

- **Category:** UX · **Priority:** Low · **Platforms:** all · **Components:** `ui` (`RefluxKeyboard.kt`)
- **How found:** the owner's CachyOS audit brief (BUG H). CACHY-006 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** the owner's CachyOS audit · **Status:** Fixed · **Last updated:** 2026-11-24
- **Fix:** the PIN pad is sized by its own design: three keys across (68 dp at a desk, 60 on a television, 76 on a phone), the panel as wide as them (420 → about 224 dp at a desk), hints in two rows within its width, no copy of the profile gate's own PIN field.
- **Tests:** `KeyboardRendersTest` (`pin-pad-desk`, `pin-pad-tv`, `pin-gate-desk`, looked at); `InteractionContractTest.aPinIsEnteredWithAControllerOverTheQuestionOfWhoIsWatching`.
- **Beta 3 Phase 2, emulators:** `aControllerEntersAPin` (`GroupBWalkOnDeviceTest`, emulators (`Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`), clean data, 2026-11-30) passed twice on the television and `Reflux_Tablet`, once on `Reflux_Tablet7` (a first run there ended with the emulator's own crash, no result): a wrong PIN refused, a digit erased, the right one let in. The pad stands over the question's field and the foot of its name, its own field showing what is typed: for the owner's look (B2-014).

<a id="b-087"></a>
### B-087: While the Reflux keyboard was open, the page's hints still named browsing's buttons

- **Category:** Bug (UX) · **Priority:** Low · **Platforms:** all with a controller · **Components:** `ui` (`RefluxApp.kt`)
- **How found:** the session's keyboard renders (2026-11-24): "Y Sidebar" stayed at the top of the page while Y typed a space. CACHY-008 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** the owner's CachyOS audit · **Status:** Fixed · **Last updated:** 2026-11-24
- **Fix:** the page's hint bars step aside while the keyboard is open; the keyboard names its own buttons.

**Regression test (added 2026-12-05, the RC 1 bug audit):** `HintsTest.thePagesHintsStepAsideWhileTheKeyboardIsOpen`: the page's hints, then the keyboard open (they are gone), then closed (back). With the fix's three conditions taken out, it fails.

<a id="b-088"></a>
### B-088: Android: a film sometimes plays in a small box with black on all four sides

- **Category:** Bug (playback, Android) · **Priority:** Medium · **Platforms:** Android phones (reported); other Android devices to check
- **Components:** `android/app` (`MainActivity.VideoLayer`, `Media3Player`)
- **How found:** the owner's CachyOS audit brief (BUG E). CACHY-007 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** Beta 3 (no device in the session) · **Status:** Blocked (no device) · **Last updated:** 2026-11-29
- **Analysis (code only):** the picture is laid out at its own shape (pixel aspect included) and centred, so a correctly flagged film is boxed on two sides at most. Black on all four sides means a picture smaller than the box both ways: a source with bars of its own (a windowboxed encode), or a surface buffer (`setFixedSize`) that disagrees with what the decoder renders (rotation or crop metadata).
- **Procedure (needs the phone and the film):** a screenshot; `adb shell dumpsys SurfaceFlinger` (the video layer's buffer and display size); `ffmpeg -i <file> -vf cropdetect -frames:v 300 -f null -` on the same file (bars in the source). Then either a zoom to fill (a source with bars) or a surface fix (a mismatch), with a test of its own.
- **Beta 3 Phase 1 (2026-11-29):** emulator matrix right for every shape; the reported picture is what a file with its own bars looks like; a different fault (a rotated film flattened when tracks are chosen) fixed in `8491834`. The phone and the film are still needed. B2-012's work record.
- **RC 1 Part 1 (2026-12-04):** **Not Reproduced** (the emulator matrix), with B2-012; reopen with the film and the phone (OD-6) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-089"></a>
### B-089: Two phone-layout UI tests depend on the machine's default font (fail on CachyOS, pass on hosted CI)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** the desktop JVM test run on a machine whose default sans font is wider (CachyOS: Noto Sans)
- **Components:** `ui` tests `DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine`, `EpisodeVersionsUiTest.theVersionsAreBeneathTheEpisodeOnAPhone`
- **How found:** the CachyOS audit's full UI run (2026-11-24). CACHY-009 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** Beta 3 · **Status:** Fixed in source; a Linux run pending · **Last updated:** 2026-11-30
- **Evidence:** both fail alone and in the full run, **and identically on an untouched worktree of `1d65dcf`**, so the session's changes are not their cause; hosted CI passed them on `ff98a0d`. Reflux ships no font on desktop, so Skia uses the system's default sans (`fc-match sans-serif` → Noto Sans here): the first test's four actions measured 16–292 dp for the two buttons and wrapped the other two to a second line in a 412-dp phone layout.
- **To do (Beta 3):** pin a font for UI tests (or ship one), rather than loosen either assertion; check whether the second test's timeout has the same cause.
- **Lead found in the Windows repository audit (2026-11-25; not verified by a run):** the Linux CI job **already pins** the test font: `FONTCONFIG_FILE=tools/ci/fonts.conf` (Liberation Sans for `sans-serif`) around `./gradlew check`, in `ci.yml` and `tools/ci/linux-check.sh` (DECISIONS.md, "Linux CI measures text with Liberation Sans"; the first of these two tests is the one that decision was made for). Nothing in this entry or the CachyOS record says the CachyOS runs set it, and the ledger's "Likely cause" (a font wider than the CI image's) matches running without it. So the likely explanation is **the local runs' configuration, not a new defect**: on Ubuntu, run the `ui` suite with `FONTCONFIG_FILE` set and `fonts-liberation` installed ([BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu), A1). If both pass, this becomes a documentation item (the local procedure), not a code change; the font margin DECISIONS.md notes (0 dp to spare under Liberation Sans) still stands. Status unchanged until that run. **Last updated:** 2026-11-25.
- **Ubuntu (2026-11-26):** both tests **pass** on the owner's laptop under Ubuntu 26.04.1 with `FONTCONFIG_FILE=tools/ci/fonts.conf`, as on hosted CI; the font remains the cause found on CachyOS. Still open for Beta 3 (pin a font for UI tests). [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)
- **Phase 3 (2026-11-30), not run on Linux yet:** `ui/build.gradle.kts` gives the UI tests `tools/ci/fonts.conf` on Linux where FONTCONFIG_FILE is not set; it needs Liberation Sans installed. Assertions unchanged.
- **RC 1 Part 1 (2026-12-04):** Fixed. Hosted Linux CI runs both tests with the pinned font. A named limitation: the default path without `FONTCONFIG_FILE` has not run on Linux here (WSL2 has no Liberation Sans) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-090"></a>
### B-090: After the dock's Stop, the details page's Back did not return Home (real-window test, reproduced on the baseline)

- **Category:** Bug (player teardown) · **Priority:** Medium · **Platforms:** desktop: Windows 11 (physical, measured), Linux (hosted openbox, a nested Hyprland)
- **Components:** `desktop/app` test `EmbeddedPlaybackTest.playsInsideTheWindowAndAnswersToTheMouse` (line 209, "Home again"); the shell's Back after playback ends from the mini-player
- **How found:** hosted CI on the `cachyos-final-audit` branch (run 45345526419, Linux "Desktop window tests"), then reproduced on CachyOS. CACHY-010 in [the CachyOS audit ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).
- **Phase:** Beta 3 · **Status:** Fixed in source from the dock (2026-12-01, `662efc7`); no person has tried it · **Last updated:** 2026-12-01
- **Evidence:** on CachyOS, in a nested Hyprland that floats Reflux's windows, the test fails at the same step **on an untouched `1d65dcf` worktree and on the branch alike**: the page shows the film's details and its Back button, Back is clicked, and Home never comes. So it is not caused by the audit's changes. Hosted CI passed the same test on `ff98a0d` (2026-11-22), so it depends on timing or the window manager.
- **To investigate:** whether Back is lost while the closing player's windows (the dock and its controls window) are still going, which a person clicking quickly after Stop could meet too.
- **Beta 3 Phase 2 (2026-11-30), not reproduced:** `EmbeddedPlaybackTest` 15 of 15 and, with `REFLUX_NATIVE_VIDEO_WINDOW`, 15 of 15 under load (WSL Ubuntu, **VM**, Xvfb, no window manager); the hosted window-test job green on every run since 2026-11-26 but one (B-107). **The hypothesis to investigate**, Back lost while the dock is going: `MiniPlayerTest.backRightAfterTheDocksStopGoesBack` (new) clicks Back 0 to 40 frames after Stop and is not lost, 3 runs of 3 (Windows 11, the harness). **Limits (the review):** the suspicion is of the closing player's *native windows*, which the harness does not have, so that test clears the Compose layer only and is no evidence against it. The failure was seen under openbox (hosted CI, whose window-test job has passed since, but is not a loop) and a floating Hyprland (a machine since retired); a loop in a real session (the Ubuntu VM) is **not run**. No change to Reflux.
- **A real session (2026-12-01, `efd152a`; the Ubuntu 26.04 VM, VirtualBox, GNOME on Wayland through XWayland):** the test's valid runs passed, **4 of 4** (integrated 2, native window 2). **26 more are void, neither passes nor failures:** the VM itself froze (soft lockups of 63 to 477 s); two runs (no window in 60 s; stopped early in playback) fall in the freezes of 01:47 and 01:51, and the 24 of a loop began after `systemd-logind` had been killed by its watchdog (01:51:38) and the login screen had taken the display. Bringing that session back needed its sign-in; a fresh boot signs in by itself (2026-12-01). None showed "Home again". Four runs are no loop: the evidence stays thin.
- **Reproduced (2026-12-01, physical Windows 11, two displays):** the full window suite on `e418408` failed here ("Home again"); then 1 of 8 runs of the class; with the mouse's events logged, 2 of 127 rounds of dock, Stop, Back in one window. The log of a lost click (the last round of the first loss): Back's press went to **the video surface**, 57 ms before the controls window closed.
- **Cause (proven):** when a docked playback ends, `rememberVideoPlacement` took the dock's end for the whole window (`docking` to 0, `VideoFrame.Full`), while the shell keeps the native surface until the engine has let go of it. For those tens of milliseconds the surface covered the page and took its clicks. Measured on the unfixed code: over Back in **15 of 19** rounds, up to 46 ms (and 1 click lost of 38). Older than Phase 2 (M9 and M10). It is not input order, focus, or the test.
- **Fix:** a surface whose playback ended in the dock is out of sight until it is gone; a new playback is across the window from its first layout. `VideoStage.kt`; the Windows controls window goes with it (`Main.kt`).
- **Tests:** `MiniPlayerTest.theSurfaceOfAPlaybackEndedInTheDockIsNeverOverThePage` fails on the unfixed code ("over the page after Stop: 0, 0, 1440, 900") and passes; `MiniPlayerTest` 16 of 16, twice. The probe was not kept.
- **After the fix:** (Windows on the working tree that became `662efc7`, a comment apart; the rest on `662efc7`) Windows 11 physical: **0 clicks lost in 358 rounds**, over Back in 0 of 90 measured; the full window suite green (120, 0 failed, 18 skipped). Linux (WSL, Xvfb; software drawing), fallback and native window: 0 of 112. Ubuntu **VM**, GNOME, the integrated renderer: 0 lost of 61, over Back in 0 of 30, the renderer started in all 61; the native window there: 21 rounds, 0 lost, in runs the VM's freezes ended. Android's surface tests (13, 1 skipped) pass on an **emulator**.
- **Authority:** The plan asks Phase 2 to report a cause in the player's teardown before editing: it was said to the owner in the session before the edit, and done under their mandate of 2026-12-01 to fix legitimate Phase 2 defects; no separate answer was waited for.
- **Reviewed** (a separate agent, the seventh reading's follow-up, the change as it was before its commit): acceptable; its Lows are in the review's answers. **Not covered:** the end of a full player (B-113). **Pending:** a person's try.
- **RC 1 Part 1 (2026-12-04):** Fixed (automated, real-window test) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-091"></a>
### B-091: A controller's Start no longer closed Quick View (regression on `cachyos-final-audit`)

- **Category:** Bug (regression introduced by the branch) · **Priority:** Medium · **Platforms:** every platform with a controller (desktop, Android tablet and phone with a controller, Android TV, Fire TV with a game controller); a remote's or keyboard's Menu was not affected
- **Components:** `ui` `AppState.dispatch` (Quick View's own actions); `core` `InputMapping` (Start while browsing)
- **How found:** the Windows acceptance audit of `cachyos-final-audit` (2026-11-24), by source review: F-P1 (CACHY-004, `17aba72`) mapped Start while browsing from `MENU` to the new `COLLAPSE_NAVIGATION`, but Quick View's dispatch closed itself only on `BACK`, `CONTEXT` and `MENU`, and swallowed everything else. So Start with Quick View open did nothing, where before it closed it; INPUT_MODEL.md's own table ("Profile gate, panels": Start "Closes Quick View") still said it did.
- **Phase:** found in the audit of a review branch, before any release; fixed on that branch · **Status:** Fixed (automated) · **Last updated:** 2026-11-24
- **Fix:** Quick View also closes on `COLLAPSE_NAVIGATION` (`AppState.kt`), as it did on `MENU`. It neither shrinks the sidebar behind it nor opens Sources.
- **Regression test:** `QuickViewUiTest.aControllersStartClosesQuickView_withoutTouchingTheSidebarOrSources` (a 1440 × 900 desk with a sidebar, and a television): **failed before the fix** (Windows 11, "Timed out waiting for closed by Start" at the desk), **passes after**; `QuickViewUiTest`, `SidebarCollapseTest`, `DirectionalInputTest` PASS on Windows 11 after it.
- **Device check:** on the **Google TV emulator** (`Reflux_TV`, Android 16, the branch's debug build with this fix; an emulator, not a physical TV): Movies, a film's card focused, a remote's Menu (`keyevent 82`) opened Quick View; a controller's Start (`keyevent 108`, BUTTON_START) closed it, and Reflux stayed on Movies, not Sources. **Physical Fire TV, phone and Pad 7:** the debug build with the fix installed and their device walks run (VERIFICATION.md, "Windows acceptance audit"); none of those walks presses Start with Quick View open, so B-091's press itself was not made on a physical device.
- **Beta 3 Phase 2, emulators (2026-11-30):** `startShrinksTheSidebarOrOpensSources`: `Reflux_Tablet`, six presses of Start, the sidebar's size changed each time and the same element kept focus; a television and a tablet with a rail open Sources and B comes back. Closing Quick View with Start stays as it was verified.

<a id="b-092"></a>
### B-092: Linux player window tests fail intermittently on the shaped-window fallback (`linux-x11-shape-fallback`)

- **Category:** Test synchronisation (both failures), plus a small production lag found on the way (fixed) · **Priority:** Medium (blocked a green hosted Linux CI on `cachyos-final-audit`) · **Platforms:** Linux desktop where Skiko does not draw with OpenGL (hosted CI's Xvfb), so the player takes the fallback
- **Components:** `desktop/app` `Main.kt` (the fallback's surface placement); tests `MiniPlayerWindowTest.theDockFollowsTheWindow`/`comesBackToTheWholePlayer`, `PlayerChromeResizeTest`, `WindowHarness.clickSurface`/`hoverSurface`
- **How found:** hosted CI run 45416718643 on `fec8a4a` (2 window tests failed), again on `5b39a27` and `3197225` (run 45551089504: `PlayerChromeResizeTest` NPE at line 58; `MiniPlayerWindowTest` passed that time).
- **Phase:** found in the audit of a review branch; fixed on that branch · **Status:** Fixed (CI-identical Xvfb and physical Linux; hosted CI green on `99fff18` and `406382b`, below) · **Last updated:** 2026-11-25
- **The earlier diagnosis (2026-11-24, WSL2) is withdrawn.** It said the fallback's dock layer was laid out as a 226 × 33 box below the picture. On the real desktop (scale 1.6, both renderers) and on a CI-identical Xvfb the layer is laid out **exactly over the picture** (for example 998,557, 320 × 180, the surface's own place) and receives the pointer events; that reading did not hold.
- **Environment of this investigation (the owner's final CachyOS session, 2026-11-25):** Xvfb `:99` 1600 × 1000 × 24, openbox, xcompmgr (the Arch packages of the three, extracted into the session's scratch folder, nothing installed; **a virtual display on the physical laptop**, as hosted CI's), through `tools/ci/desktop-window-tests.sh` as CI runs it; every playback `linux-x11-shape-fallback (Skiko 0.150.1 draws with SOFTWARE_FAST, not OpenGL)`, as on hosted CI; no sound device. Every run with `--rerun` (an environment variable is not a Gradle input: without it a repeat can be a cached result, which made two earlier repeats in this session meaningless; they are not counted).
- **Reproduction:** both tests alone: **PASS 2 of 2**. The whole window suite as CI runs it: **FAIL 2 of 2** (`PlayerChromeResizeTest` both times, `MiniPlayerWindowTest` once). `EmbeddedPlaybackTest` → `FirstRunTest` → `MiniPlayerWindowTest` in one JVM: `MiniPlayerWindowTest` **FAIL 3 of 4** (with diagnostics never committed).
- **Cause 1, `PlayerChromeResizeTest`: its film ran out.** The sample film was 150 s; the walk takes 149–152 s alone and 173–177 s in the whole suite here, longer on a hosted runner. The film ended, the player closed as it should, and the walk failed for want of a player: the details page with "Mark as unwatched" on screen here, and on hosted CI, sooner, the NullPointerException at line 58 (`controlsSize()` finds no video surface). Not the player. **Fix (test fixture):** a 600 s film; no assertion changed. After: the walk takes 126–134 s and the film never ends.
- **Cause 2, `MiniPlayerWindowTest`: the test went on before the dock had moved, and clicked where the picture had been.** Diagnostic trail of a failing run: the click "on the picture" went to window pixel (950, 504), the centre of where the dock was **before** the window was made its size again (814,428, 272 × 153), while the dock was already being laid out at 1006,561. Two reasons in the test: (a) `theDockFollowsTheWindow` waited for "window wide again, `docked()`, `covered()`", which the **old** state satisfies right after `setBounds`, before Reflux has laid itself out again (old dock, old surface, still in agreement): the walk went on while the dock was still to move (and so never checked that it followed); (b) `clickSurface` read where the picture is in one pass of the UI thread and clicked in another, so a frame between them could move the dock. **Fix (test, stricter):** the dock's own bounds must change on the smaller window and come back to where they were (within the tolerance `docked()` uses: a window manager may give the window back a pixel off, as Hyprland did); the harness reads the picture's place and clicks (or hovers) in **one** pass.
- **Production lag found on the way (fixed):** after a resize, the fallback's native surface followed its controls a frame late: the dock layer (`MiniPlayerSurface`) and the black stage box were laid out in one pass, but the surface was moved only in the recomposition the box's state change brought (`SideEffect { placeSurface(…) }`), so for a frame or more the picture one saw and the layer that takes its clicks were in different places. The surface is now placed in the same layout pass (`placeSurface` from the box's `onGloballyPositioned`; the state is kept for the surface's shape). Trace after the fix: layer, box and the surface's move in the same pass.
- **Negative control (honest):** with the production change removed and the corrected tests kept, `MiniPlayerWindowTest` **PASS 6 of 6** in the failing sequence. So the hosted failures were the test's synchronisation (cause 2), not the lag; the lag is real but these tests do not measure it.
- **After (Xvfb `:99`, CI-identical):** the failing sequence **8 of 8** `MiniPlayerWindowTest` PASS (one run had a failure in `EmbeddedPlaybackTest` or `FirstRunTest`, its result file not kept: not attributed); the whole window suite **3 of 3 PASS** (101 tests, 14 skipped, 0 failed), then, after the tolerance change, see VERIFICATION.md. **Physical Linux (the owner's laptop, Hyprland, workspace 2 or 3 shown on the laptop's screen):** `MiniPlayerWindowTest` on the fallback (`REFLUX_NATIVE_VIDEO_WINDOW=1`) and on the integrated picture, **2 of 2 each**. First version of the stricter wait compared the dock's bounds exactly and **failed on Hyprland** (the window came back 861 px high instead of 860): corrected to the tolerance above.
- **Not weakened:** no assertion removed or loosened beyond the tolerance `docked()` already had; no sleep added; nothing skipped.
- **Hosted CI on `99fff18` (run 45576109106): Check (ubuntu-24.04) PASS**, the desktop window tests on the fallback included: the first green hosted Linux check on this branch.
- **Hosted CI on `406382b` (CI 45585080925, Release 45585081047): every job PASS**, the Linux check on its second attempt (the first stopped before the window tests on B-077, in `playback:mpv`); the window tests on the fallback passed. Final state; no CI was run after it (the closure, 2026-11-25).
- **Ubuntu (2026-11-26):** the window suite on a CI-identical Xvfb (verified clean environment) **passed**; `MiniPlayerWindowTest` and `PlayerChromeResizeTest` passed there, and `MiniPlayerWindowTest` on the real GNOME session. With GNOME's session variables inherited, one playback per Xvfb suite stayed in `LOADING` (2 of 2 suites, different tests; not attributed; recorded in the report as Finding 2, not under this ID). On the real GNOME session `PlayerChromeResizeTest` cannot get its exact window size (mutter rounds an odd height; pre-existing test assumption, the report's Finding 3). [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)

<a id="b-093"></a>
### B-093: On the Xiaomi Pad 7, the Search walk's tap on a suggestion does not fill the query (pre-existing)

- **Category:** Bug or test input (to be told apart) · **Priority:** Low · **Platforms:** Xiaomi Pad 7 (HyperOS, Android 16), physical
- **Components:** `android` test `PhaseTwoWalkOnDeviceTest.searchOnAPhoneFindsNarrowsEditsAndKeepsItsQuery` (line 673, "Timed out waiting for asked"); Search's suggestions ("Not seen yet")
- **How found:** the Windows acceptance audit of `cachyos-final-audit` (2026-11-24), on the physical Pad 7. The test was added late in Phase 2 and verified then only on the phone emulator (VERIFICATION.md, Phase 2); there was no earlier Pad 7 result for it.
- **Phase:** found in the audit of a review branch; fixed on that branch (a test fix; the product defect it uncovered is B-096) · **Status:** Fixed (physical Pad 7) · **Last updated:** 2026-11-25
- **Evidence (physical Pad 7, the same device and session, only the debug app swapped):** the branch's debug build fails it **6 of 6**; the untouched baseline `1d65dcf` fails it **4 of 5**, at the same step with the same message. So it is **not caused by the branch**. It passes on the physical Nothing Phone (2a) (this audit) and on the phone emulator (Phase 2). Every other test of the Pad 7 set passes (below).
- **Investigation (physical Pad 7, landscape 1164 × 777 dp; screen recordings of the run, temporary logging in the test, removed afterwards):**
  1. Search opens with its field focused and the system keyboard up (by design on a touchscreen: `showsKeyboardOnFocus`); the keyboard rises about half a second **after** the page has settled, and takes about half the height.
  2. Taps were not landing on the suggestion: UiAutomation's window list is empty here (no keyboard window to measure), and a scroll of the page into view moved the suggestion but the tap at its reported centre still did nothing.
  3. Decisive experiment, keyboard up: a tap on the "Not seen yet" text at its **reported** centre does nothing; the "Movies" tab's reported bounds were in the status bar; a tap at the **drawn** position of the words (from a screenshot at that moment) **works** (query `unwatched`). Keyboard down: the reported and drawn positions agree, and the same reported-centre tap works.
  So the cause: **while the system keyboard is up, the accessibility tree reports Search's index about 200 px below where it is drawn** (text drawn at about y 681–731, reported 899–954; still so after a second's rest). The test taps where accessibility says. A person's finger, on the drawn words, is not affected. The reporting defect is recorded as B-096.
- **Fix (test, `PhaseTwoWalkOnDeviceTest`):** before tapping the suggestion the walk puts the system keyboard away (`keyboardAway()`): it waits for the keyboard to be up (Back before then would leave Search), presses Back, and checks it is still on Search. The step's purpose (a suggestion asks its question, by touch) is unchanged; the keyboard's own walk is `searchKeepsItsNavigationAndBackTellsTheKeyboardFromLeaving`.
- **After (physical Pad 7):** the test **5 of 5** PASS; the whole class **11/11** (7 run, 4 TV-only skipped). Phone emulator: `PhaseTwoWalk` 11/11 twice (its Search failures in B-095 had the same cause).

<a id="b-094"></a>
### B-094: Fire TV: `TelevisionOnDeviceTest`'s playback from a chosen path intermittently does not start (unattributed)

- **Category:** Bug or test environment (to be told apart) · **Priority:** Medium (playback on Fire TV) · **Platforms:** Fire TV Stick 4K Plus (Fire OS, Android 11), physical
- **Components:** `android` test `TelevisionOnDeviceTest.aFolderChosenByItsPathBecomesALibraryThatPlaysAndSurvivesItsStorage` ("Timed out waiting for playback from a path"; the player in `ERROR` once and `PAUSED` at 0 once)
- **How found:** the Windows acceptance audit of `cachyos-final-audit` (2026-11-24), on the physical Fire TV.
- **Phase:** Beta 3 · **Status:** Open (unattributed) · **Last updated:** 2026-11-29
- **Evidence:** the branch's debug build failed it in its first **3** runs and passed the next **3** (3 of 6); the untouched baseline passed **4 of 4**, run between them. The branch changes no Android code (`android/` is untouched; the shared player changes are `Modifier.cutsVideo()`, which does nothing without a provider, and only Linux provides one), and the branch's failures were all in the runs that started on a debug data directory left by an older debug build. Neither "caused by the branch" nor "pre-existing" is shown: recorded as unattributed.
- **Also seen and explained:** `PhaseTwoWalkOnDeviceTest` failed 5 TV walks twice on the Fire TV's old debug data ("Timed out waiting for Home" and similar); after the baseline had run on the same device, the branch passed **11/11** (the baseline also 11/11). Recorded as the old data's state, not a product failure.
- **To investigate:** a clean debug data directory, then repeated runs of both builds; the player's error on the `ERROR` run.
- **Beta 3 Phase 1 (2026-11-29):** no Fire TV attached: nothing run. Still unattributed.
- **RC 1 Part 1 (2026-12-04):** Carried open: no Fire TV was reachable in Part 1; destination V1.0 criterion 7's device run ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-095"></a>
### B-095: On the phone and tablet emulators, three device walks fail on the baseline as on the branch (emulator data)

- **Category:** Test environment (to be told apart from a bug) · **Priority:** Low · **Platforms:** `Reflux_Phone` and `Reflux_Tablet7` emulators (Android 16); **not** the physical Nothing Phone (2a) or Pad 7, where the same classes pass (B-093 apart)
- **Components:** `android` tests `PhaseThreeWalkOnDeviceTest.quickViewOpensOnAFilmAndBackClosesIt` ("Timed out waiting for a card on Home", line 166), `PhaseTwoWalkOnDeviceTest.searchOnAPhoneFindsNarrowsEditsAndKeepsItsQuery`, `…searchKeepsItsNavigationAndBackTellsTheKeyboardFromLeaving`
- **How found:** the Windows acceptance audit of `cachyos-final-audit` (2026-11-24), emulator runs.
- **Phase:** Beta 3 · **Status:** Fixed (test; emulators, clean data; walked again as corrected 2026-12-01); its question about B-037 is the owner's · **Last updated:** 2026-12-01
- **Evidence (the same emulator and data, only the debug app swapped, two runs each):** `Reflux_Tablet7`: baseline `1d65dcf` fails all three, 2 of 2; the branch the same three, 2 of 2. `Reflux_Phone`: baseline fails `quickViewOpens…` 2 of 2 and one Search walk in each run; the branch `quickViewOpens…` 2 of 2 and one Search walk in one run. **Not caused by the branch.**
- **Likely cause of `quickViewOpens…` (not confirmed):** the emulators' debug libraries are seeded by earlier sessions, and Home's first cards are landscape Continue Watching cards; the test's card filter requires a portrait card (`width < height`).
- **After B-093's test fix (2026-11-25):** `Reflux_Phone`: `PhaseTwoWalk` **11/11 twice** (its Search failures shared B-093's cause); `quickViewOpens…` still fails (2 of 2). `Reflux_Tablet7` (960 × 600 dp): both Search walks still fail 2 of 2, with a different message from the start ("actual value is null": the suggestion node not found at all), so a cause of their own; `quickViewOpens…` still fails.
- **To investigate:** a clean debug data directory on the emulators; the test's card filter; why the tablet emulator's Search has no "Not seen yet" node.
- **Attributed (2026-11-30; emulators, clean data, read-only):** the walks, not Reflux. (1) They read an accessibility tree kept from before: with no accessibility service on, the toolkit tells of no changes (B-096), and UiAutomation answers from what it last read. A picture taken at the failing line ("the bar steps aside for the keyboard", Phase 2's open question) shows the bar gone. (2) `Reflux_Tablet7`: Search opens with the system keyboard up and the index is under it, as is the empty state's row of actions; Home's first cards are below what leads it. **Corrected:** the tree is read fresh (Android 14 and later). **What the walks no longer ask** (the review's finding; on a tablet under 700 dp high only): that Search's index and the empty state's actions are above the system keyboard (they are under it, and looked for once it is away: whether B-037 allows that there is a question for the owner), and that Home shows a card before it is moved. The first had been dropped for every tablet, and is asked of the others again. **Walks:** `Reflux_Phone` `PhaseTwoWalk` 11 of 11 twice, `PhaseThreeWalk` 3 of 3; `Reflux_Tablet7` the same. Before, the phone's had failed in its class 4 of 5 times on `72bc3dd`, 6 of 6 on `6b3629b` and 2 of 2 on this tree.
- **Walked again as corrected (2026-12-01, `efd152a`, emulators, clean data):** `PhaseTwoWalk` and `PhaseThreeWalk` pass on `Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`, `Reflux_Phone` (a test not for the device is skipped). `Reflux_Tablet7`'s first start ended in the emulator's own crash (`nvoglv64.dll`) at boot: no result.

<a id="b-096"></a>
### B-096: Android: while the system keyboard is up, the accessibility tree places Search's index about 200 px below where it is drawn

- **Category:** Accessibility bug · **Priority:** Medium (TalkBack users) · **Platforms:** Android; measured on the Xiaomi Pad 7 (HyperOS, Android 16, landscape); other devices not measured
- **Components:** `ui` `SearchScreen` (the idle index in its `LazyVerticalGrid`), the shell's keyboard padding (`MainActivity`: `windowInsetsPadding(WindowInsets.ime…)` around the page; `adjustResize`); Compose's accessibility bounds
- **How found:** B-093's investigation (2026-11-25).
- **Phase:** Beta 3 · **Status:** Not Reproduced on emulators (likely a stale UiAutomation cache); the Pad 7, where it was seen, pending · **Last updated:** 2026-12-01
- **Evidence (physical Pad 7):** with the keyboard up, "Not seen yet" drawn at about y 681–731 px (screenshot at the moment) and reported by accessibility at 899–954, a second later still; the "Movies" tab reported in the status bar; a tap at the reported centre does nothing, a tap at the drawn words fills the query. With the keyboard down, reported and drawn positions agree.
- **Impact:** TalkBack's focus outline and its double-tap target on Search would be misplaced while the system keyboard is up; a sighted finger is not affected.
- **Not known:** the mechanism (whether the reported bounds lag the page's resize or scroll while the keyboard animates in, or are computed against the window before its keyboard inset); whether a phone shows it. Not changed blind: to be measured with TalkBack on a device, then fixed with a test of its own.
- **Cause (2026-11-30):** the first evidence was read through UiAutomation, which keeps what it read until an event says it changed; Compose sends those events only while an accessibility **service** is on, and UiAutomation is not one to it (and turns the others off). **Measured (`GroupBWalkOnDeviceTest.aScreenReaderIsToldWhereThingsHaveMoved`, `Reflux_Tablet`, emulator, Search moved with nothing cleared):** no service, 6 of 6 places wrong (by 240 px); **TalkBack on, 0 of 6.** And read fresh, what is reported is where it is: with the system keyboard up a finger put there chooses it, moved or not, 27 of 27 on three emulators; where it is under the keyboard (3 rounds, `Reflux_Tablet7`) it is not said to be in sight (`withTheKeyboardUpWhatIsReportedIsWhereItIs`). No change to Reflux. **Limits (the review):** what was read is UiAutomation's cache with TalkBack on, not TalkBack's own outline or double tap; those six places were of a scrolled page without a keyboard; the Pad 7 was not measured again.
- **As corrected (2026-12-01, emulators):** a finger landed 6 of 6 on `Reflux_Tablet` and `Reflux_Phone`; on `Reflux_Tablet7` 3 of 6, the other three under the keyboard, not said to be in sight, and back once it is away. TalkBack on `Reflux_Tablet`: 0 wrong, three pages moved.
- **RC 1 Part 1 (2026-12-04):** Not Reproduced (kept as it was) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-097"></a>
### B-097: `PlannedPlaybackWindowTest` named a film that has left the live test server

- **Category:** Test fixture · **Priority:** Low · **Platforms:** Windows (the live-server window test; run only where `~/.reflux-live/jellyfin.env` names a server)
- **Components:** `desktop/app` test `PlannedPlaybackWindowTest.aPlanIsCarriedOutInTheRealWindow`
- **How found:** the Windows acceptance audit (2026-11-24): `NoSuchElementException` (no film titled "Mission: Impossible - Fallout").
- **Phase:** found in the audit of a review branch; fixed on that branch · **Status:** Fixed (Windows 11, the live server) · **Last updated:** 2026-11-25
- **Investigation:** a temporary test (never committed; removed from both scratch worktrees) connected as the test does and printed counts and two titles only: the branch and the baseline sync identically (one scan report, `added=999`, 181 films, 38 shows, 814 episodes); "Mickey 17" present, nothing titled "Mission" at all. The Jellyfin read pages by 500 until the server's own `TotalRecordCount` (no cap), so the film is not among what the server lists for this account: the test failed on the baseline as on the branch. (The branch's first sync took 170 s against a cold server; warm, 8.4 s, as the baseline's 8.1 s.) 66 of the server's films have a non-forced PGS track.
- **Fix:** the test still prefers Fallout where the server has it; otherwise it takes the first film, by title, with what its steps need, not a name: a non-forced PGS track **and** only AC-3 or E-AC-3 audio (the stand-in device has neither, so the plan's `AUDIO_CONVERSION` holds whichever track plays). A first version that asked only for PGS chose a film that plays directly (`DIRECT_PLAY`) and failed the plan's check, so the audio condition is required. With none suitable it fails saying so.
- **After (Windows 11, physical, the live server):** PASS in 98 s on *American Assassin*: planned `AUDIO_CONVERSION` = actual, the other language from its place, the PGS subtitle extracted with the picture running (picture by 7 s, subtitle by 35 s).

<a id="b-098"></a>
### B-098: The website's link check failed CI whenever gnu.org dropped one connection from a runner

- **Category:** CI reliability (the check, not the site) · **Priority:** Low · **Platforms:** hosted CI (the Website job)
- **Components:** `website/scripts/check-links.mjs` (external links)
- **How found:** CI run 45460552173 on `4be4c45` (2026-11-24): "unreachable https://www.gnu.org/licenses/gpl-3.0.html", 1 of 31 external links. The site is unchanged by the branch, and the same job passed on `fec8a4a` the day before.
- **Phase:** found in the audit of a review branch; resolved on that branch by the owner's decision (option 3) · **Status:** Resolved (gnu.org not asked from CI; the cause outside Reflux, not diagnosed further) · **Last updated:** 2026-11-25
- **Research:** the link is valid: the checker's own request (Node `fetch`, its user agent) answers **200 in about 1 s** from the Windows machine, and `curl` likewise. gnu.org has failed on GitHub's runners before and passed on the next run (VERIFICATION.md: runs on `dc70958`/`3986850`, "gnu.org reachable again" on `2f59c37`, and run 45345526419), and the `LICENSE` download from gnu.org was once "reset by the network". The checker asked each link **once** and turned any thrown error into a bare "unreachable", so the log never said why.
- **Fix:** a link is asked up to **three times, only on a transient failure** (no answer at all, or a 5xx), with a short back-off; each attempt has a 20 s timeout; the error and its cause code are printed. A 4xx, or no answer after the last attempt, fails exactly as before: not weakened.
- **2026-11-30 (OD-21, the owner's decision):** github.com answered 503 to hosted runners for pages of this repository that exist, longer than these tries lasted (`d6158d6`, `11ea7c6`, `91c99bc`). The waits are now 10, 30 and 60 s, and 429 no longer passes unasked (WEBSITE.md, "Checks").
- **Verification (Windows 11):** the site's 27 pages, 31 external links, **0 broken**; fault injection, a host that does not exist: retried twice, then **unreachable** with `ENOTFOUND` (still a failure); the website's `npm test` 34/34.
- **Hosted CI on `5b39a27` (run 45477982184), with the retry and the cause printed:** gnu.org failed **all three attempts with `ETIMEDOUT`** (the TCP connection never answered), and again on a re-run of the Website job on a fresh runner. So it was not a dropped connection a retry recovers: those runners could not connect at all, while the Windows machine gets 200 in about 1 s. The retry stays (harmless, and it names the cause); it is **not** the fix.
- **Narrowed:** www.gnu.org has an IPv4 (209.51.188.116) and an IPv6 (2001:470:142:5::116) address; GitHub's Ubuntu runners have no IPv6, and Node 22's `fetch` tries the addresses in turn with a short per-address window. Either gnu.org does not answer those runners' addresses (it has failed on some runs and passed on others for weeks), or the IPv4 attempt does not answer within Node's window. The combined `ETIMEDOUT` does not tell them apart.
- **Options, for the owner:** (1) print each address's own error and widen Node's per-address window (fixes the second cause, diagnoses the first; one more CI run); (2) not fail CI when a third-party host times out from the runner (a weakening: the owner's decision); (3) keep the link (the site serves the GPL itself at `/license` and `license.txt`; gnu.org is linked from `Legal.jsx` and `seo.js`) and decide how CI treats it.
- **The owner's decision (2026-11-25): option 3.** The gnu.org link stays on the site (`Legal.jsx`, `seo.js`); the CI link check does **not ask `gnu.org` or `www.gnu.org`**, and only those exact hosts (`ftp.gnu.org`, look-alike hosts and every other external link are still checked; the retry and the printed cause stay for them). The check prints each link it does not ask, with the reason. No further CI run is spent diagnosing IPv4 and IPv6 for this domain. Documented in WEBSITE.md, "Checks".
- **Verified (Windows 11):** `check-links`: 27 pages, **30 external links checked, 1 not asked (www.gnu.org, listed), 0 broken**; the exclusion is exact (`gnu.org`, `www.gnu.org` not asked; `ftp.gnu.org`, `notgnu.org`, `www.gnu.org.evil.example` asked); `npm test` 34/34.

<a id="b-099"></a>
### B-099: Linux integrated player: when Skiko replaces its OpenGL context during playback, libmpv's objects were freed in the new context and the picture was lost

- **Category:** Bug (resource lifecycle) · **Priority:** Medium · **Platforms:** Linux desktop with OpenGL (`linux-mpv-gl-integrated`)
- **Components:** `desktop/app` `LinuxGlVideo.draw` (the `context !== skia` branch), `MpvPlayer.selectVideo`; test `IntegratedContextReplacementTest` (new)
- **How found:** the Windows audit's review noted the edge (CACHYOS-FINAL-AUDIT-LEDGER.md, "Review of the change set"); examined and reproduced in the owner's final CachyOS session (2026-11-25).
- **Phase:** found in the audit of a review branch; fixed on that branch · **Status:** Fixed (physical Linux) · **Last updated:** 2026-11-29
- **What Skiko does (Skiko 0.150.1's bytecode, `javap`):** `LinuxOpenGLRedrawer.dispose()` makes its context current, closes its Skia `DirectContext` (an unref, not an abandon) and destroys the GLX context; a new redrawer makes a new context. Skiko makes a new redrawer when the layer is re-added to a window or when drawing fails (`RedrawerManager.findNextWorkingRenderApi`). So when Reflux's draw first sees the new context, the old one, and everything libmpv and the texture had in it, is already gone.
- **The defect (three parts):** (1) `render.free()` ran with the **new** context current, so libmpv's `glDelete*` calls went to names that may be Skia's own live objects there; (2) `image.close()` dropped the last reference to the old Skia context, whose teardown deletes its resources the same way; (3) libmpv turns video **off** when its render context is freed during playback (the video track is deselected), so after the render context was made again **no frame ever came**: sound only. Also found when it was first exercised: (4) one draw during the replacement could not reach Skiko's context, and `fail()` marked the integrated picture failed for good ("the next one uses `linux-x11-shape-fallback`").
- **Fix:** on a replacement, the old render context and image are let go with **no** GLX context current (`glXGetCurrent*`, `glXMakeCurrent(dpy, None, NULL)`, then the previous context made current again), where OpenGL calls do nothing; the video track in use is selected again once the new render context exists (`MpvPlayer.selectVideo`); a draw that cannot reach the context after the render context exists skips that frame and asks for the next (logged once), and fails only while the playback's render context has never been made.
- **Test:** `IntegratedContextReplacementTest` (window test, Linux with OpenGL; skips on the fallback): plays a film, makes Skiko replace its redrawer through its own recovery path, and requires a new context, the "selected again" log line, **frames rendered in the new context**, playback going on, nothing failed, two render contexts made and one released.
- **Verified (physical Linux: the owner's CachyOS laptop, Hyprland, Intel Arc Mesa, workspace 3 shown on the laptop's screen, no sound device):** before the fourth part's fix the test failed on "nothing failed" (the transient `fail`) while the picture did come back; after: **PASS 4 of 4**. **Negative control:** with `selectVideo` taken out, the test **FAILS** ("Timed out waiting for frames rendered in the new context"): without it the picture never comes back.
- **Limits of the verification (recorded 2026-11-25):** one machine and one driver (Intel Arrow Lake, Mesa, under Hyprland through XWayland); the replacement was **forced** through Skiko's own recovery path by the test, never seen happening by itself in use; NVIDIA's OpenGL, AMD, GNOME and KDE not exercised; hosted CI cannot run the test (no OpenGL on its runner: it skips on the fallback). First re-check: Ubuntu, [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu), P5.
- **Ubuntu (2026-11-26), physical laptop, GNOME on Wayland:** `IntegratedContextReplacementTest` **passed** on the real session (window visible). [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)
- **Beta 3 Phase 1 (2026-11-29):** `IntegratedContextReplacementTest` passes in the Ubuntu VM (integrated renderer). VM only.

<a id="b-100"></a>
### B-100: Linux fallback player: the mini-player's video has square corners (pre-existing)

- **Category:** Visual · **Priority:** Low · **Platforms:** Linux desktop on the native-window fallback (`linux-x11-shape-fallback`) only
- **Components:** `LinuxVideoShape` (the X shape is rectangles minus the controls' holes), `SurfaceCorners` (Windows only)
- **How found:** the owner's final CachyOS session (2026-11-25), `MiniPlayerCornersWalkTest` with `REFLUX_NATIVE_VIDEO_WINDOW=1` on the real desktop: in every docked capture the test card reaches the very corner pixel of the picture box (diagonal offset 0), and the rim's arcs (drawn beneath the native surface) are covered.
- **Phase:** Beta 3 · **Status:** Fixed (container and VM; physical pending) · **Last updated:** 2026-11-29
- **Not a regression:** on `main` (`1d65dcf`) `SurfaceCorners` says "Only on Windows; elsewhere it does nothing and the picture stays square"; Linux's docked video has always been square on the native-window path. The branch rounds only the integrated picture (`pictureClip`, `1da6aaf`), which is what a Linux desktop with OpenGL uses.
- **Possible fix (for the owner to place):** cut the corners from the surface's X bounding shape (a few rectangles per corner at the dock's radius), with the rim drawn beneath showing at the edge.
- **Beta 3 Phase 1 (2026-11-29):** the corners are cut from the surface's shape (`405f139`). Before: the film in every corner pixel; after: 5 px in on all four at three sizes. B2-005's work record.
- **RC 1 Part 1 (2026-12-04):** **Verified (Linux VM)** (corners, Phase 1) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-101"></a>
### B-101: Once, a Reflux whose window was closed stayed running without a window (unattributed)

- **Category:** Bug (to be told apart) · **Priority:** Medium (a process left behind) · **Platforms:** Linux (the packaged build, XWayland on Hyprland)
- **How found:** the owner's final CachyOS session (2026-11-25), the dock walk: two instances launched from the desktop entry, both windows closed by the compositor (`hl.dsp.window.close`). The second instance exited; the first (started 4 s earlier) stayed: no window, 70 threads (the AWT event and shutdown threads among them, `reflux-stream` in `accept`, a `cuda…` thread from the start-up decoding probe), every thread sleeping. It did not answer a JVM attach (`jstack`: no response) and ignored SIGTERM; it was ended with SIGKILL. Its SIGQUIT thread dump went to a pipe that kept only the last lines, so it was lost.
- **Phase:** Beta 3 · **Status:** Open (not reproduced: 1 of 2 tries; the same walk again, both exited; and every other close in the session exited) · **Last updated:** 2026-11-30
- **Known:** the exit path (`leave` → `finishPlayback` → `exitApplication`, `exitProcessOnExit`) is unchanged from `main`; no playback had run in that instance. A process that keeps its AWT threads, refuses an attach and ignores SIGTERM looks stuck inside the JVM's shutdown (a shutdown hook or a native call). **Not known:** which; whether `main` does it too.
- **Next:** repeat two-instance launch and close with output to a file, and take `kill -QUIT` the moment one lingers.
- **Ubuntu (2026-11-26):** not reproduced: the packaged archive, four rounds of two instances closed through the window manager (`wmctrl -c`) on GNOME, **8 of 8 processes exited within 2 s**. Still open (unattributed). [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)
- **Beta 3 Phase 3 (2026-11-30), physical Windows 11, packaged build:** 50 of 50 starts and closes ended (667 to 869 ms, median 765), without playback. Linux, where it was seen, and with playback: pending. A Reflux that lingers keeps another from opening only while it still answers (B-103, M1).
- **2026-12-01, `662efc7`:** 20 of 20 closes on physical Windows 11 (670 to 804 ms), `e418408` 8 of 8 in the Ubuntu **VM** (0.5 to 1.3 s), none with playback. Not reproduced.
- **Beta 3 Phase 3 (2026-12-01):** closing now ends by itself after at most 8 s whatever the playback does (`221298f`, V9); it was unbounded there. That is a cause a process could have been left by, and not shown to be the one seen. Cycles on the final code: below, as they are run.
- **RC 1 Part 1 (2026-12-04):** **Not Reproduced** after a bounded investigation: every close in the VM on 2026-12-04 exited (Alt+F4: process gone, unit inactive), as in Beta 3 (VM 47 of 47; Windows 50 of 50) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-102"></a>
### B-102: Linux: Reflux's logo missing on the dock and in the file manager until `install-desktop-entry` was run

- **Category:** Bug / integration (the owner's request in the final CachyOS session) · **Priority:** Medium · **Platforms:** Linux desktop (the packaged archive)
- **Components:** `desktop/app` `LinuxDesktopEntry` (new), `Main.kt` (start-up), `packaging/linux/install-desktop-entry`; tests `LinuxDesktopEntryTest`
- **How found:** the owner asked that the logo show on the dock and in the file manager (2026-11-25). Measured on the real desktop (Hyprland, Noctalia's dock, Dolphin): with no entry, a running Reflux showed a **generic gear** on the dock; the extracted `bin/Reflux` showed a generic executable icon in Dolphin; with the entry installed, the dock showed Reflux's logo (512 × 512, sharp), grouped the running window on the pinned icon, counted two instances on it, and Dolphin showed the logo on `reflux.desktop`.
- **Cause:** on Wayland a dock finds a window's icon only through a desktop entry named for its app id (`reflux`, CACHY-001); it does not read the icon Reflux sets on its window. A file manager shows no icon for a Linux executable. So nothing in the window can fix it: the entry has to exist.
- **Phase:** found in the owner's final CachyOS session; fixed on the review branch **as a feature, the owner's choice** ("Self-install on start"); release scope with the installer's (decision 3) · **Status:** Fixed (automated; physical Linux check below) · **Last updated:** 2026-11-25
- **Fix:** a **packaged** Reflux (the jpackage launcher's `jpackage.app-path`; never a Gradle or test run) writes, at every start, the same entry the script writes (byte for byte; one quoting) to `$XDG_DATA_HOME/applications/reflux.desktop`, atomically: added when absent and never written before; updated when it is Reflux's own (`X-Reflux-Managed=true`, which the script now writes too) and the folder has moved; **an entry someone made or edited is left alone; one Reflux wrote and someone removed is not put back** (a mark in Reflux's data folder). It also writes `Reflux.desktop` beside `bin/` in the extracted folder (where writable), so the file manager shows the logo there. A failure is only logged.
- **Verified (physical Linux, the owner's laptop, Noctalia's dock and Dolphin, 2026-11-25):** the packaged archive started with **no** entry anywhere and nothing pinned: Reflux added its entry and `Reflux.desktop` beside `bin/` (logged), the dock showed **Reflux's logo** for the running window from this first launch, and Dolphin showed the logo on `Reflux.desktop` in the extracted folder; Reflux exited when its window was closed. The entry and the mark were removed afterwards, leaving the owner's system as it was.
- **Hosted CI on `99fff18`:** the Windows check failed one of these tests (line 99 compared the `Exec` line with a raw path; a Windows path's backslashes are doubled by the quoting, correctly): the test now compares the whole entry for the moved folder. The product code was unchanged.
- **Tests:** `LinuxDesktopEntryTest` 6/6: the entry equals the script's for a folder name with `$`, quotes, a backtick and a backslash; not written off Linux or outside a package; added once, unchanged on the next start, updated after a move, not re-added after removal, someone's own entry untouched; a path a menu cannot start from gets none.
- **Ubuntu (2026-11-26), GNOME 50.1:** the packaged archive's first start wrote `~/.local/share/applications/reflux.desktop` (valid by `desktop-file-validate`, `StartupWMClass=reflux`) and `Reflux.desktop` beside `bin/`; the window's class is `reflux`. The dock icon was not looked at. The entry was removed afterwards (`install-desktop-entry --remove`). [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)

<a id="b-103"></a>
### B-103: Linux: launching Reflux again opens a second Reflux (observation)

- **Category:** Behaviour (for the owner) · **Priority:** Low · **Platforms:** Linux (seen); not checked elsewhere
- **How found:** the dock walk (2026-11-25): a second launch from the desktop entry started a second process with its own window (the dock counted "2"), rather than bringing the first forward. Reflux has no single-instance handling (none in the code, on `main` either).
- **Phase:** Beta 3 · **Status:** Fixed; Windows seen; VM pending on the final code; physical Linux pending · **Last updated:** 2026-12-01
- **Ubuntu (2026-11-26):** the same on GNOME: a second launch opened a second Reflux. Unchanged (the owner's decision).
- **The owner's decision (2026-11-30, OD-2):** "Open the existing window. If Reflux is already running and the user launches it again, bring the existing window to the foreground rather than opening a second instance."
- **Fix:** `SingleInstance` (`desktop/app`), asked in `main` before the library is opened. The first Reflux for a data folder holds a lock on `instance.lock` (the system lets go of it when the process ends, however it ends) and listens on the loopback address, on a port and with a secret it writes beside it (owner-only where the system has permissions). A second asks it forward and ends. One that is closing is waited for; one that holds the lock and does not answer at all for 10 s does not keep Reflux from opening (but see M1 below); a folder that takes no lock opens as before; each of the last two is written to the log. Another data folder is another Reflux. On Windows the one just launched lets the first come forward (`AllowSetForegroundWindow`).
- **Tests:** `SingleInstanceTest` 11 of 11 (Windows 11): three launches in turn, one before the first has a window, twelve at once, closing, not answering, a note left from before or that makes no sense, a stranger without the secret, a killed process.
- **Pending:** a window coming forward on a screen (Windows and Linux: a Wayland compositor may only mark it as wanting attention), and the packaged build.
- **On a screen (2026-11-30, physical Windows 11, the packaged build, a data folder of its own):** 10 of 10 second launches, the first minimised or behind another application: the second ended in 0.33 to 0.45 s, the first came forward, one window. After closing, a launch opens; one launched while the other closes waits and opens. Linux pending.
- **The sixth reading (2026-12-01), open, not changed (Phase 3):** **M1 (Medium)** the answer comes from a thread of its own, so a Reflux whose window is frozen still answers, and every further launch ends without a word: a stuck Reflux keeps another from opening unless it does not answer at all. **M2 (Medium)** coming forward asks for focus (`window.requestFocus()`), which may take it from where the viewer was typing. Found by reading, neither run. Lows: the reading's answers.
- **Beta 3 Phase 2 finalisation (2026-12-01):** Windows 11 physical, packaged, `662efc7`: 10 of 10 again. Ubuntu **VM**, GNOME: minimised, the second ended in about 0.4 s and the first came forward 10 of 10 (within 3 s), one window. Behind a Wayland application the first only asks for attention, as GNOME does (3 looks, not judged a pass). Physical Linux pending. The review adds to M1: it also answers before any window exists.
- **Beta 3 Phase 3 (2026-12-01): M1, M2, N3, L1 to L5 fixed** (`6e238c4`, then the review's V2, V8, V9 in `221298f`). **M1, N3:** it says it stays only once the thread its window is on has answered, within 2 s; with no window yet it says it is starting. One that is stuck or closing is waited for 10 s and one that is starting 30 s; then Reflux opens, and why is in the log: no launch ends with nothing to see. **M2:** `window.requestFocus()` gave the frame itself the focus (measured on Windows: the toolkit's focus went from the drawing surface to the window, also when it was in front already); now it is given to what had it, and not asked for where a Reflux window has it. Windows' own rule is kept (the one launched allows it; refused, the taskbar button asks for attention, which is the system's doing). **L1:** the "newer library" message comes forward. **L2, V9:** closing always closes, after at most 8 s. **L3:** one second in all for a client's message, eight at once, each on its own. **L4:** the note names the computer and the login session as digests; one elsewhere is not waited for (it cannot come forward here) and Reflux opens as well, as it did after 10 s. **L5:** `SingleInstanceTest` launches processes: six at once, one starting, stuck, closing, killed, and (Linux) suspended.
- **Supported:** one Reflux for one library in one session of one computer. Two sessions or two computers on one library each open, as Beta 2 did.
- **Compared:** a heartbeat file (says the process lives, not its window), asking the window's thread (chosen), killing the stuck one (its playback and writes are the viewer's). Opening as well rather than a message: it is what Beta 2 does and leaves the viewer with a window.
- **Controls:** with the answer given at once and the old `requestFocus`, 6 of `SingleInstanceTest`, and `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas`, fail on Windows 11.
- **RC 1 Part 1 (2026-12-04):** **Verified (Linux VM)**: on `935c4d4` a second launch left one process and one window, and the launcher exited 0 ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-104"></a>
### B-104: Linux integrated player: `vaapi-copy` opens the first render node, which on the Ubuntu laptop is the NVIDIA GPU, so decoding wakes NVIDIA

- **Category:** Bug (power and efficiency; playback works) · **Priority:** Medium · **Platforms:** Linux desktop with the integrated picture on a hybrid laptop whose discrete GPU owns `/dev/dri/renderD128` (seen: the owner's laptop on Ubuntu 26.04.1; not seen on the same laptop under CachyOS)
- **Components:** `desktop/app` `DesktopPlatform.renderedHwdec` (asks `vaapi-copy,auto-copy-safe` on Mesa); libmpv's VA-API device choice
- **How found:** the Ubuntu validation (2026-11-26, [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)), `IntegratedPlayerPerfTest` on the real GNOME session: the integrated picture drew on Intel's Mesa (as designed), but every file decoded with **`nvdec-copy`** (1080p H.264, 1080p HEVC 10-bit, 4K HEVC); NVIDIA's power rose from 6.7 W (library shown) to 11.6–12.0 W while playing. On CachyOS the same walk gave `vaapi-copy` on Intel (CACHY-011).
- **Phase:** Beta 3 (found after the freeze; not a playback blocker) · **Status:** Fixed in source (automated; the hybrid laptop pending) · **Last updated:** 2026-11-29
- **Cause (measured):** on this Ubuntu install the NVIDIA GPU is `card1`/`renderD128` and the Intel GPU `card2`/`renderD129`. libmpv's `vaapi-copy` makes its own VA display on the default DRM render node, `renderD128`: libva looks for `nvidia_drv_video.so` there and fails ("Failed to initialize VAAPI"), so `auto-copy-safe` takes `nvdec-copy`. `mpv --hwdec=vaapi-copy` (the same libmpv 0.41.0) reproduces it; with `--vaapi-device=/dev/dri/renderD129` VA-API initializes with Intel's iHD driver at once. `vainfo` agrees (`renderD128`: `vaInitialize failed`; `renderD129`: iHD 26.1.2, H.264/HEVC/VP9/AV1 decode). So the design's assumption, "decode on the GPU that draws (`vaapi-copy`) and leave the other asleep", silently fails wherever the drawing GPU is not the first render node.
- **Impact:** none on the picture or sound (hardware decoding, no dropped decoder frames, A/V sync ~0); the NVIDIA GPU is woken for every playback (about +5 W on this laptop, which matters on battery). Not a regression of the released player (`main`'s Linux player uses its own window and `hwdec=auto-safe`, with no device chosen either).
- **Proposed fix (Beta 3, for the owner to place):** pass libmpv's `vaapi-device` the render node of the GPU Skiko draws with (the node whose PCI vendor matches the OpenGL vendor Skiko reports, from `/sys/class/drm/renderD*/device/vendor`), and keep today's request where none matches; a unit test for the node choice, and a perf walk on this laptop showing `vaapi-copy` and NVIDIA idle.
- **Related:** the start-up decoding probe (`MpvDecodeProbe`, `auto-copy-safe`, the same on `main`) also initializes CUDA on the NVIDIA GPU at every start (the test JVM is listed by `nvidia-smi` as a compute process); whether that alone keeps the GPU awake could not be measured here (the external monitor is wired to the NVIDIA GPU, which keeps it active).
- **Beta 3 Phase 1 (2026-11-29):** `vaapi-device` is the render node of the GPU that draws, from the DRM vendor (`256bdb1`, `DesktopPlatform.drawingNode`; `LinuxGlVideoTest.decodingIsOnTheNodeOfTheGpuThatDraws` with a made `/sys` tree). Whether NVIDIA stays asleep can only be measured on the owner's laptop: not run.
- **RC 1 Part 1 (2026-12-04):** Fixed (automated); a named limitation: a hybrid-GPU laptop ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).
- **RC 1 Part 3 (2026-12-08), the hybrid laptop (physical, Ubuntu 26.04.1, the `.deb` from `5e2b2a2`):** the cause reproduced outside Reflux (mpv 0.41, `--hwdec=vaapi-copy`: "Failed to initialize VAAPI" on the default node, then `nvdec`; with `--vaapi-device=/dev/dri/renderD129`, `vaapi-copy`). In Reflux every file decoded with `vaapi-copy`: the process's DRM clients were all Intel's (`0000:00:02.0`), with time on its video engine, NVIDIA's decoder stayed at 0 % and `nvidia-smi` listed no Reflux process. NVIDIA was not idle (P5, about 11.7 W, 15–20 %) because gnome-shell composites the external display it drives; with the library shown it was in P8. **Status: Verified (physical Linux).** At rest Reflux holds NVIDIA's device files (the start-up probe's CUDA), as noted above; NVIDIA stayed in P8.

<a id="b-105"></a>
### B-105: `LocalFolderSourceTest.watchesForNewMediaIncludingNewFolders` waited a fixed 300 ms for the folder watcher to register (test race, Windows CI)

- **Category:** Test race · **Priority:** Medium (it fails the hosted Windows check, which stops the build) · **Platforms:** seen on hosted Windows CI; reproduced on Windows 11 under CPU load; any platform in principle
- **Components:** `sources/local` test `LocalFolderSourceTest.watchesForNewMediaIncludingNewFolders`; `LocalFolderSource.changes()` (unchanged)
- **How found:** hosted CI run 45785524870 on `cachyos-final-audit` at `76b526a` (a documentation-only commit), job 139791205394, Check (windows-2025), Windows Server 2025, Temurin 21.0.13, Gradle 9.7.1: `:sources:local:test` FAILED, `TimeoutCancellationException: Timed out waiting for 10000 ms` at `LocalFolderSourceTest.kt:94`, the **first** wait; 6 tests, 1 failed. CI does not pass `--continue`, so the build stopped there and the remaining tasks (the UI tests among them) did not run; the window-test step was skipped. Every other job of the run passed.
- **Phase:** Beta 3 (found in the Beta 3 integration, [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)) · **Status:** Fixed (test only; Windows 11, physical; hosted CI on `54c21a4` passed) · **Last updated:** 2026-11-26
- **Not caused by the Linux work:** the production tree of `76b526a` is identical to `406382b`'s, on which every CI job passed (run 45585080925); `sources/local` was last changed on 2026-10-18 (`c8b5820`). No earlier failure of this test in the reachable CI history (the failed runs since 2026-11-13 were checked; each failed on something else, already tracked).
- **Cause:** `changes()` registers its `WatchService` inside `callbackFlow`, once collection has started on `Dispatchers.IO`; the test waited a fixed `delay(300)` and then created the first file. When starting the collector takes longer than 300 ms (a loaded runner: the failure came while `:ui:compileKotlinJvm` and other tasks ran beside it), the file is created before the folder is watched, no event is ever reported, and the 10 s wait times out. Every later wait in the test comes after the watcher has reported, which is why only the first one failed.
- **Reproduced (Windows 11, physical, the development machine):** in isolation 15 of 15 passed; with every core busy (40 spinning shells on 20 logical processors) **8 of 12 failed**, the same exception at the same line. **Mechanism confirmed:** with the wait lengthened to 5 s (an experiment, not committed) 12 of 12 passed under the same load.
- **Fix (test only):** the fixed wait is replaced by a handshake: rewrite the already-present `Movies/existing.mkv` until the watcher reports (each try 200 ms, at most 10 s), then let events settle and drain them, as the test already does between its steps. Nothing asserted is removed or loosened: a new file, a new folder, a file in that folder, and an ignored `.txt` are checked as before.
- **After (Windows 11, physical):** the class 6 of 6; the test under the same load **12 of 12**. **Negative control:** with the watcher no longer registering new subfolders (product code changed temporarily, reverted) the test **fails** (timeout at the wait for the file in the new folder), so the handshake does not hide a broken watcher.
- **Hosted CI (2026-11-26):** `beta-3` pushed with the owner's approval; `54c21a4` ran CI [45811843168](https://github.com/Rifaque/reflux/actions/runs/45811843168) and the release rehearsal [45811843105](https://github.com/Rifaque/reflux/actions/runs/45811843105): every applicable job passed on its first attempt. The Windows check ran `:sources:local:test` and this test passed; the Windows desktop-window step is Linux-only by design (skipped), and the Linux check's desktop window tests passed. One green run does not rule out a rare recurrence.
- **Question, not verified:** in the app, the library's initial refresh and the watcher start independently (`AppState.start`, `LibraryPipeline.watch`), so a file added in the moment before the watcher registers would presumably wait for the next refresh. Not observed, not measured; recorded for the owner, not changed.

<a id="b-106"></a>
### B-106: `AppState`'s start-up coroutines can touch members not yet initialised (NullPointerException), reported as `UncaughtExceptionsBeforeTest` in `VisualSystemTest` (test race)

- **Category:** Test reliability (a construction-order hazard in `AppState`, seen only in tests) · **Priority:** Medium (it fails the hosted Linux check) · **Platforms:** hosted Linux CI; reproduced on Windows 11
- **Components:** `ui` `AppState` (`init` at `AppState.kt:237–251`; `haptics` at 284, `profiles` at 1528); test `VisualSystemTest.theMediaAtmosphereSwitchIsAnOrdinarySwitchAndIsRemembered` (line 167); the victim `VisualSystemTest.artworkIsReadForItsColorOnceNotOnEveryVisit`
- **How found:** CI [45853439508](https://github.com/Rifaque/reflux/actions/runs/45853439508) on `9e5769e`, Check (ubuntu-24.04), the ordinary single-JVM UI test run: `VisualSystemTest.artworkIsReadForItsColorOnceNotOnEveryVisit` FAILED, `kotlinx.coroutines.test.UncaughtExceptionsBeforeTest` at `VisualSystemTest.kt:250` (1 of 567); the window tests did not run. Its report's suppressed exception: `NullPointerException: Cannot invoke "kotlin.Lazy.getValue()" because "<local1>" is null` at `AppState.getHaptics(AppState.kt:284)` from `AppState$2.invokeSuspend(AppState.kt:242)`, a `StandaloneCoroutine` on `Dispatchers.Default`. The first time this has been seen in the normal, serial UI test run.
- **Phase:** Beta 3 · **Status:** Fixed (automated; the cause made to happen every time, and gone) · **Last updated:** 2026-11-26
- **What the failure means:** `UncaughtExceptionsBeforeTest` is `kotlinx-coroutines-test` reporting an exception that escaped some coroutine while no test was running; the test that reports it is the next one to start, not necessarily its cause. Here `artworkIsReadForItsColorOnceNotOnEveryVisit` is the victim.
- **Cause (from the code, then reproduced):** `AppState`'s `init` block launches coroutines on the `scope` it is given; one of them, after `read { … }`, sets `haptics.interfaceOn`. `haptics` is a `by lazy` property declared **after** that `init` block, and Kotlin assigns its delegate only when construction reaches it. With a scope that dispatches to another thread, the coroutine can resume before the constructor has got there: the delegate is still null. `theMediaAtmosphereSwitchIsAnOrdinarySwitchAndIsRemembered` builds a second `AppState` on `CoroutineScope(SupervisorJob() + Dispatchers.Default)`, outside any `runTest` and with no exception handler, so the exception is collected by `kotlinx-coroutines-test` and thrown at the next test's start.
- **Reproduced (Windows 11, physical; a temporary probe test, never committed, deleted):** `AppState` built as line 167 builds it, 400 times, with a handler counting the exceptions: **1 of 400** `getHaptics` NullPointerExceptions idle; **10 of 400** with every core busy. The same probe found a **second instance of the same hazard**: 6 of 400 under load in `AppState.setProfiles`, from `loadProfiles`, launched by `init` through `askWhoIsWatchingAtStart`: the `profiles` property (`AppState.kt:1528`, a `mutableStateOf`) not yet initialised (the trace's `AppState.kt:2111` is Kotlin's mapping of the inlined `setValue`, past the file's end).
- **Not in the product (from the code):** the desktop builds `AppState` with `rememberCoroutineScope` (the UI thread, which is running the constructor) and Android with `Dispatchers.Main.immediate` on the main thread, where each launch runs only to its first suspension (`read` always suspends) and resumes on that same thread after the constructor. Neither can resume a start-up coroutine before construction ends. Only a scope on another thread, as in this test, can.
- **Relation to [B-079](#b-079):** B-079's parallel-JVM experiment (run 44991408564 on `2f59c37`) failed the same test with the identical suppressed exception (`AppState.getHaptics(AppState.kt:283)` from `AppState$2.invokeSuspend(AppState.kt:242)`; one line earlier in that version of the file). That failure is very likely this cause; it is not proven to be, and B-079's two other failures (`SourcesUiTest`, B-074's class; `HomeFocusTest`) are different and stay with B-079. More contention (two JVMs then, a busier hosted runner now) widens the race.
- **Proposed fix (not implemented; the owner places it):** (1) `AppState`: launch the start-up coroutines only after every property is initialised: move that `init` block to the end of the class body (property initialisers and `init` blocks run in order), or start them from a method called after construction. This removes the hazard at its source, for both instances found. (2) `VisualSystemTest.kt:167`: give the extra scope a handler that fails the test that made it (or build it from the test's own scope), so a coroutine's error is reported where it happens, not by the next test. (3) Keep the probe's check as a regression test once (1) is in: many constructions on `Dispatchers.Default`, no exception.
- **Fixed (2026-11-30, the owner's prompt, before its phase):** the start-up reads are the last thing `AppState` makes, after every property they touch; what they do is unchanged. `VisualSystemTest`'s second `AppState` has a handler, so its error is its own test's. **Tests:** `AppStateConstructionTest`: everything answered at once (`Dispatchers.Unconfined`), which met all three members (`haptics`, `sounds`, `profiles`) every time; and 400 constructions with every processor busy. **Before, 3 of 3 runs failed both; after, 10 of 10 passed.** Not a matter of sharding: a property of the constructor, met wherever a scope has threads of its own (no product does).
- **Splitting the UI tests (S1 in [the CI performance audit](engineering/CI-PERFORMANCE-AUDIT.md)) was to wait for this fix.** The owner had it done before (OD-20, 2026-11-30): the hazard was then as it had been, in shard 3 (it is fixed since, above). The review of it saw a third place, `sounds` (F-007), declared after the `init` block as `haptics` is.

<a id="b-107"></a>
### B-107: `SilentSourceTest.dataReturningOnTheHeldConnectionClearsTheFailureAndPlaybackGoesOn` failed once in CI's window tests (intermittent)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** hosted Linux CI (the window-test job, Xvfb, the shaped-window fallback)
- **Components:** `desktop/app` test `SilentSourceTest` (unchanged since `0fbae46`, 2026-10-16)
- **How found:** CI [45897629306](https://github.com/Rifaque/reflux/actions/runs/45897629306) attempt 1, on `10177a3` (the gitleaks fingerprint commit after the attribution cleanup; code identical to `0bd84c9`), job "Desktop window tests (ubuntu-24.04)": `java.lang.AssertionError at SilentSourceTest.kt:118` (101 tests, 1 failed, 14 skipped). Line 118 is `assertNotNull(world.app.playback?.error)`, after the source is made to stall and 30 s of the test's virtual time are advanced while the real libmpv engine runs on the wall clock.
- **Phase:** Beta 3 · **Status:** Fixed (a fault of the test; reproduced on purpose) · **Last updated:** 2026-12-28
- **Evidence:** the same job on identical code passed on `fdb68c7` (45881492615), `0bd84c9` (45891073808), `0efc15e` (45894717175, before it was superseded) and in this run's **attempt 2** (the failed jobs re-run once, to classify the failure, both attempts recorded here). The runner environment differed from the previous run only by a binutils security update (`2.42-4ubuntu2.10` to `.11`; libmpv, FFmpeg, Mesa and fonts the same), which is why the test environment fingerprint changed and the Linux check re-ran its tests (`docs/engineering/CI-PERFORMANCE-AUDIT.md`, L2). Locally, WSL2 Ubuntu 24.04 (a VM) on Xvfb with libmpv 0.37.0: the class 10 times, **20 of 20** executions passed; that is the class alone, not the whole suite in one JVM as CI runs it.
- **Suspected, not established:** the test mixes the test clock and the wall clock, the pattern of [B-044](#b-044); a busier runner could leave the engine short of the state the advanced virtual time assumes. No fix proposed until it is reproduced or understood.
- **Phase 3 (2026-11-30):** the assertion now says, should it fail, what the engine was doing, its connections and requests. Not a fix; the loaded runs are pending.
- **Beta 3 Phase 3 (2026-12-01), not reproduced:** the whole window suite in one JVM, as CI runs it, on `5343382` in the CI image: **54 of 54** runs green, six JVMs at once on 12 CPUs with the container's memory at its limit; then, on 3 CPUs (half a CPU each), **7 runs before the container ran out of memory**, 3 of them complete: `SilentSourceTest` passed in every one that reached it. (Those that were killed are not results.) The diagnostic stays.
- **RC 1 Part 1 (2026-12-04):** **Not Reproduced**: not in 54 runs, and it passed in Part 1's full run ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).
- **Seen again, and understood (2026-12-28):** CI [52213337313](https://github.com/Rifaque/reflux/actions/runs/52213337313), the same job, on `8fc86db6b`. The report has the whole trace this time: the assertion that failed is the later one, "the message made way", and line 118 is only the line the test begins on. In November line 118 was that too, so the entry above names the wrong assertion for the first failure; which one it was is not known, and this one fits.
- **Cause:** the test. It gives the session its turn, then looks at the engine. When the data comes back between the two, the engine already plays and the session has not been told: the message is still there for that instant. In Reflux the session is told at once, by itself.
- **Reproduced:** with the data coming back inside that gap, the same failure in 3 of 3 runs before the correction and none of 3 after it.
- **Fix:** the test waits for the message to go, at most ten seconds, as it waits for everything else, and checks that the playback is still there. Nothing it demands was taken away.

<a id="b-108"></a>
### B-108: Linux: while the sound server is away, libmpv can take the sound card through `sndio`

- **Category:** Bug (playback, sound) · **Priority:** Medium, provisional · **Platforms:** Linux desktop (seen in the VirtualBox VM only)
- **Components:** `playback/mpv` `MpvPlayer.defaultOptions` (no `ao` is set, so libmpv tries every output it was built with)
- **How found:** Beta 3 Phase 1, B2-002 (2026-11-29), by stopping PipeWire during playback in the VM.
- **Phase:** RC 1 Part 1 · **Status:** Fixed, Verified (Linux VM) · **Last updated:** 2026-12-04 (fixed in `935c4d4`; earlier: 2026-11-30, the title corrected)
- **Evidence (VM):** B2-002's work record: `sndio` in 2 of 3 ten-second outages that began normally, `pulse` in the other, and `sndio` at once where the server was down at the start; there the card's owner is Reflux's own process and its pointer moves in real time, and `pw-play` was silent in one check just after Reflux closed. Without Reflux, the same outage leaves `pw-play` heard. A two-second outage recovers through `pulse`.
- **Not known:** whether anything is heard while `sndio` plays (the monitor cannot say), whether it happens on a physical machine, and whether it has to do with B2-002's report.
- **Candidate, not implemented:** limit the list to `pipewire,pulse,alsa` (3 of 3 outages recovered; too few to conclude). It needs physical Linux first.
- **RC 1 Part 1 (2026-12-04): cause proven, fixed, Verified (Linux VM).** Linux is accepted in the QA VM (DECISIONS.md, 2026-12-04, "RC 1 Part 1: how it is accepted"), so OD-17's physical-Linux precondition no longer applies. A ctypes harness against the VM's own libmpv 0.41 showed the mechanism directly: with no `ao`, the server down, libmpv opens `sndio`; with `pipewire,pulse,alsa` it falls back to `null` and never touches the card. Fixed in `935c4d4` (`ao=pipewire,pulse,alsa` on Linux; [B-131](#b-131) has the detail and tests). In the VM on that build, with the server stopped before playback and again during it, Reflux held no `/dev/snd` descriptor and no process held the card; with the server back, mpv's PipeWire stream was `[active]`. An outage *during* playback still freezes the picture until the server returns (libmpv's PipeWire output blocks, with either list; the film then continued and finished): recorded as a limitation, not a Reflux defect.
- **Status (2026-12-04):** Fixed, Verified (Linux VM). Not physical.

<a id="b-109"></a>
### B-109: With Quick View opened by the mouse and nothing focused, a controller's first move can go behind it

- **Category:** Bug (focus) · **Priority:** Medium, provisional · **Platforms:** where a mouse and a controller are both used
- **Components:** `ui` Quick View (no focus group or trap, as the folder picker and the offline sheet have), `RefluxApp.moveFocus`
- **How found:** Beta 3 Phase 2's independent review, fourth reading (S1, 2026-11-30), by reading; **not run**.
- **Phase:** none assigned (the owner allocates) · **Status:** Fixed in source (automated) · **Last updated:** 2026-12-01
- **Evidence (source):** `inert` takes the page's semantics away, not its focus, so the toolkit's search finds the sidebar or the page behind. Before Phase 2 the page's own start took it, also behind; only where it lands changed (`107f18b`).
- **Candidate, not implemented:** a focus group with an exit trap, and the first move to the panel's own first control.
- **Beta 3 Phase 3 (2026-12-01), reproduced** (`QuickViewFocusTest`, 6 of 7 fail on `5343382`): opened by a mouse, the first arrow went to the page or the sidebar; opened by a controller, Left at its edge went to the sidebar behind; A and Enter pressed what had focus behind. **Cause:** as read, no focus region; `inert` takes semantics, not focus. **Fix** (`51e8a4c`; V1, V3, V7 in `221298f`): the panel keeps focus while it is open (`onExit`, as the folder picker's does); a move or a press while something is over the page goes into it first; what had focus behind lets it go when a pointer opens it, and has it again after. While it reads nothing behind is moved or pressed. What goes over everything (a PIN, the launcher's card, another profile) closes what was open. **Compared:** taking focus as it opens for every input (a finger's and a pointer's focus is not shown, and Enter would play unasked), swallowing every key globally (traps Back). **Tests:** ten in `QuickViewFocusTest`; `HomeEntryMatrixTest.aQuestionOverThePageIsEnteredAtOnce` in four directions, from the page and from the navigation (S2, S3).
- **RC 1 Part 1 (2026-12-04):** Fixed (automated) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-110"></a>
### B-110: `FirstRunTest` fails on a machine whose online lookups find its films (real-window test)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** physical Windows 11 (window tests); not hosted Linux, where it passes
- **Components:** `desktop/app` test `FirstRunTest.launchWithoutTheFolder` (line 109)
- **How found:** the Windows window tests of 2026-11-30, 2 of 2 runs, the same message.
- **Phase:** found in Beta 3 Phase 3; not in its scope · **Status:** Fixed (test, `e418408`, 2026-12-01) · **Last updated:** 2026-12-01
- **Evidence:** it waits for a node that says exactly "Not connected"; Home's featured film then said "Not connected  ·  2021  ·  1h 22m  ·  ★ 6.5" with a plot: a film the test made ("Night Drive") had been looked up on the internet. **Likely cause, not proven by a run with lookups off:** with nothing found the words stand alone. What Reflux showed is right.
- **Cause (proven, 2026-12-01):** this PC's Gradle settings give the build Trakt's identifier; hosted builds have none. With it, Home features a film with a backdrop, so its line holds facts beside the words; without it, the first card happens to be a show without a year, and the words stand alone. On one machine (WSL, Xvfb): the old test passes without the identifier and fails with it. Reflux is right.
- **Fix (the owner's word, 2026-12-01):** no provider is asked; the words are looked for as one fact of Home's line, once Sources, which says them too, has gone; and the same is asked again of a film described by a provider held in the test (year, length, rating, backdrop). **Controls:** passes with and without the identifier (3 of 3); with Home's words taken out it fails. **Passed:** physical Windows 11 (the full suite, twice), hosted Linux (CI 46578012985, 46588997085), the Ubuntu VM (three times).
- **Rate:** every run that reached it on this PC (2026-11-30, with and without B2-007's change); hosted Linux passes. **Expected:** passes whatever the internet knows.

<a id="b-111"></a>
### B-111: With very large text and a controller, the Reflux keyboard's "Shift" and "&123" words are cut beside their button's picture

- **Category:** Bug (appearance, accessibility) · **Priority:** Low · **Platforms:** Android, text at about twice its size, with a controller
- **Components:** `ui` `ButtonCap` (`Focus.kt`, 18 dp high), `RefluxKeyboard.kt` `KeyCap`
- **How found:** the Phase 2 review's seventh reading (2026-12-01), by reading and arithmetic; **not run**. Spoken names are whole. No keyboard test sets the text size.
- **Phase:** none assigned (Phase 2's own work) · **Status:** Fixed in source (automated) · **Last updated:** 2026-12-01
- **Beta 3 Phase 3 (2026-12-01), reproduced** by measuring every key's text on eight screens at 1, 1.3, 2 and 2.25 (`KeyboardLargeTextTest`): words and, on a television from 1.3, whole rows of letters were cut. **Fix** (`51e8a4c`, `221298f`): keys grow with the system's text as wide as the window and to a little over half its height; where a word does not fit beside its button's picture the buttons are said beneath, as on a phone; only where the keys can grow no more do all words come down together, never below their ordinary size. Nothing changes at the ordinary size. **Compared:** smaller text (refused by the issue), wrapping (a key is one line), a cap on the text's scale (what navigation does; it says less). **Evidence:** the whole matrix 0 cut, with a controller, under a mouse, the PIN pad and the address keys; pictures looked at by the implementer.
- **RC 1 Part 1 (2026-12-04):** Fixed (automated) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-112"></a>
### B-112: A key typed in the toolkit's folder chooser is also Reflux's shortcut (Linux without zenity or kdialog)

- **Category:** Bug (keyboard) · **Priority:** Low · **Platforms:** Linux desktop where Reflux falls back to the toolkit's own chooser
- **Components:** `desktop/app` `Main.kt` (`KeyEventDispatcher`, which hears every window of the process)
- **How found:** Ubuntu **VM** (2026-12-01): a path typed in the chooser ("…rifaque…") left Reflux fullscreen; F is fullscreen. Seen once; the cause read, not proven by a control. Since the first desktop shell (`91211bc`).
- **Phase:** none assigned · **Status:** Fixed; Windows and Xvfb seen · **Last updated:** 2026-12-01
- **Beta 3 Phase 3 (2026-12-01), reproduced and proven:** `ChooserKeysWindowTest.whatIsTypedInTheChooserIsTheChoosers` (real windows, Windows 11 and Linux, Xvfb): with the old dispatcher F in the toolkit's chooser made Reflux fullscreen. The key dispatcher, the mouse's back button and the controllers' "is Reflux in front" all asked of any window of the process. **Fix** (`6e238c4`): they ask for a Compose window, which Reflux's own and its controls' are and the toolkit's are not; letting a key go is still heard. Text fields and shortcuts are as they were, and work again when the chooser is closed. The native choosers (Windows, zenity, kdialog) are other windows or programs and never reached it.

<a id="b-113"></a>
### B-113: When a full player ends, its surface is over the page until the engine has gone

- **Category:** Bug (player teardown) · **Priority:** Low · **Platforms:** desktop
- **Components:** `ui` `VideoStage.kt`; B-090's neighbour. A click on the page in those tens of milliseconds is lost; the page is also covered, so it does not look free.
- **How found:** B-090's review (2026-12-01), by reading; **not run**. Left alone by B-090's fix.
- **Phase:** none assigned · **Status:** Fixed in source (Windows measured) · **Last updated:** 2026-12-01
- **Beta 3 Phase 3 (2026-12-01), reproduced, physical Windows 11:** the surface was over the page after 20 of 20 closes of a full player, for 34 to 178 ms after; with the fix 1 of 20, 1 ms (the moment of asking). **Cause:** not B-090's (which was the dock's end being taken for the whole window) but its neighbour: nothing says a surface with no playback is out of sight, and the shell keeps it until its engine has let go. **Fix** (`3d86eb2`; V4 in `221298f`): out of sight unless something plays or its engine is being made. That also closes B-090's N2 (the page could be clicked while the next engine started) and N3 (the Windows controls window goes with the surface: `VideoOverlay`). No engine code was changed. **Tests:** two in `MiniPlayerTest`, which fail on the old code, with B-090's.
- **RC 1 Part 1 (2026-12-04):** Fixed (measured on Windows) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-114"></a>
### B-114: `AboutWindowTest` and `PlayerChromeResizeTest` need a display larger than 1280 × 800 (real-window tests)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** Ubuntu VM at its own 1280 × 800
- **Evidence:** both failed there, twice each (2026-12-01: "About Reflux" below what a lazy Settings page had composed; a window of 1314 and 1814 px asked of 1280), and passed on the same boot at 1920 × 1080. Reflux is not at fault.
- **Phase:** none assigned · **Status:** Fixed (test) · **Last updated:** 2026-12-01
- **Beta 3 Phase 3 (2026-12-01):** `AboutWindowTest` looked for a row a lazy page had not composed (it scrolls to it now); `PlayerChromeResizeTest` asked for a window larger than the display and waited for it. It now asks, and where the desktop keeps the window within its display expects the tier of the size it has; on a display that holds 1814 x 1037 every fixed value and all three tiers are asked for as before. Reflux needs no larger display than it did. `8faa265`.

<a id="b-115"></a>

### B-115: With Quick View open the mini-player's picture stays over it

- **Category:** Bug (layering) · **Priority:** Low · **Platforms:** everywhere the mini-player docks a picture beside the page
- **How found:** Beta 3 Phase 3 (2026-12-01), reading for B-109. The picture is a surface above everything, and only the sheet, the folder picker and the question of who is watching put it out of sight; in a small window it covered Quick View's corner and took its clicks.
- **Fix:** Quick View does too, and holding Back or pressing the right stick no longer act on the mini-player behind it (`3d86eb2`, `221298f`). `MiniPlayerTest.thePictureIsNotOverQuickView`.
- **Phase:** Beta 3, Phase 3 · **Status:** Fixed in source (automated) · **Last updated:** 2026-12-01
- **RC 1 Part 1 (2026-12-04):** Fixed (automated) ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-116"></a>

### B-116: `BrowsingWindowTest.aControllerBrowsesTheRealWindow` presses for less time than a starved machine takes to look (window test)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** the CI image on half a CPU a JVM
- **How found:** Beta 3 Phase 3's loaded runs on `5343382` (2026-12-01): failed in 4 of the 6 first runs at that load, at three different steps; in 0 of 54 at six JVMs on 12 CPUs. **Cause:** the scripted controller held a button for 70 ms of the wall's clock, and the thread that polls it did not always look in that time.
- **Fix (test):** a press lasts until it has been read by a look that began after it, and so does letting go (`8faa265`). What is asserted is the same.
- **Loaded runs (2026-12-02, container, six JVMs on three CPUs):** 23 of 24; the one failure was another press too soon: A pressed before the second Down had landed, and played the hero's title. The walk now sees each move land before the next (`e0a027e`); the runs again: VERIFICATION.md.
- **Phase:** Beta 3, Phase 3 · **Status:** Fixed (test) · **Last updated:** 2026-12-02

<a id="b-117"></a>

### B-117: `GroupBWalkOnDeviceTest` does not wait for the keys it sends, and takes the Pad 7's rail for a sidebar (device walk)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** Fire TV Stick 4K Plus, Xiaomi Pad 7 (**physical**; the walks had only been run on emulators)
- **How found:** the owner attached both on 2026-12-01. **Fire TV:** 3 of 7 failed, then 4 of 7, at different places each time ("Left never reached the navigation (nothing)", "Type(&) cannot be reached from Space", "only 0 cards were reached"), while `PhaseTwoWalk` (11), `PhaseThreeWalk` (3) and `TelevisionOnDevice` (2), which do not send keys that way, pass there. `press` starts the system's `input` command and does not wait for it, and a stick takes the best part of a second to start it. **Pad 7:** Start opens Sources there, as OD-3 says (its 1164 dp have the rail); the walk asks `screenWidthDp >= 1100` and expects a sidebar.
- **Change (test, `8a41dcb`):** it waits for the command to end (but for the seven quick presses, which are sent without waiting), reads each node again before Android 14, and asks Reflux whether it has a sidebar; the width is written to the log.
- **Result (2026-12-02):** **Fire TV Stick 4K Plus (physical, Fire OS 8, Android 11):** twice 5 of 5, 2 skipped by their own assumptions (Android 14 and a screen reader); the owner's two other builds as they were. A first run that day is void: an earlier stopped script's clean-up took the test build away under it. **Emulators (Android 16):** `Reflux_TV` 5 of 5, 2 skipped; `Reflux_Tablet` (2560 x 1600, 320 dpi, gestures) 7 of 7, "a sidebar"; `Reflux_Tablet7` and `Reflux_Phone` in VERIFICATION.md. **Pad 7:** away; by the owner's word of 2026-12-02 a tablet emulator stands in, `Reflux_Tablet7` (960 x 600 dp, the rail, as the Pad's 1164 dp has). HyperOS was not tried.
- **Phase:** Beta 3, Phase 3 · **Status:** Fixed (test); Pad 7 substituted by an emulator · **Last updated:** 2026-12-02

<a id="b-118"></a>

### B-118: `CapabilitiesWindowTest` expects a window whose corner is on a small screen to be on that screen (window test)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** Windows with a second screen smaller than Reflux's window
- **How found:** Beta 3 Phase 3 (2026-12-02): the Windows window suite on `8a41dcb`, 140 tests, 1 failed, 19 skipped. The machine then had an 800 x 600 virtual display beside its 2560 x 1440 one at 125 %, which earlier runs had not.
- **Cause:** the test put the window's corner 50 px inside the other screen; a window is on the screen that most of it is on. Reflux read the display rightly. A first fix (by the middle) failed too, and said why: 1700 x 1075 px has 585,900 px left on the first screen, against the second's 480,000 in all.
- **Fix (test):** what does not fit is kept off the screen it came from. What is asserted is the same (the display read is the other screen's). `e9ba3ed`. 2 of 2 on that display; the suite in VERIFICATION.md. Reflux's smallest supported size and the owner's displays were not changed.
- **Phase:** Beta 3, Phase 3 · **Status:** Fixed (test) · **Last updated:** 2026-12-02

<a id="b-119"></a>

### B-119: On a television, Back that closes Quick View also puts focus on the navigation

- **Category:** Bug (focus) · **Priority:** Medium · **Platforms:** Android TV, Google TV, Fire TV
- **How found:** Beta 3 Phase 4 (2026-12-02), capturing the store's pictures: a remote's Menu on a card opens Quick View, Back closes it, and focus is on the navigation's first entry instead of the card. Fire TV Stick 4K Plus (**physical**) 4 of 4; the Google TV emulator too.
- **Cause:** Quick View's own focus leaves with it, Android then gives focus to the first thing it finds (the navigation), and a television's rule "focus somewhere already is the viewer's doing" left it there, though the panel had recorded the card to go back to. A first guess (the key's release acting again) changed nothing on Android 16 and was not kept.
- **Fix:** a panel that recorded where to go back to goes back there (`RefluxApp.kt`; `9989d67`). **Test:** `PhaseThreeWalkOnDeviceTest.quickViewOpensOnAFilmAndBackClosesIt` now asks where focus is after Back: on `Reflux_TV` (emulator, Android 16) the old code fails 5 of 5, the new passes 5 of 5; the television walks green; the focus suites 126 of 126 (Windows, harness). The physical Fire TV: see VERIFICATION.md.
- **Phase:** Beta 3, Phase 4 · **Status:** Fixed · **Last updated:** 2026-12-02

<a id="b-120"></a>

### B-120: `MiniPlayerTest.theDockOperatesTheSessionItShows` expects the engine closed the moment the dock goes (test race)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** Windows JVM test run
- **How found:** the second full check on `9b03ce7` (2026-12-02): 1,847 tests, 1 failed, this one, at its last line.
- **Cause:** the session is taken away first and its engine let go after, off the interface's thread (since B-113); the test asserted the second at the first.
- **Fix (test):** it waits for the engine to be let go (`74d7489`). The class 5 of 5 after.
- **Phase:** Beta 3, Phase 4 · **Status:** Fixed (test) · **Last updated:** 2026-12-02

<a id="b-121"></a>

### B-121: `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas` cannot minimise its window with this machine's present displays (window test)

- **Category:** Test reliability (environment) · **Priority:** Low · **Platforms:** the development PC as its displays are on 2026-12-02 (a second screen of 1707 x 1067 at -2048, -58)
- **How found:** the window suite on the final code (`3f212bc`, 2026-12-02): 140, 1 failed, 19 skipped. Its class alone fails 6 of 6. The window's state stays 0 and it keeps focus after the test asks the toolkit to minimise it, so nothing of Reflux's own is reached.
- **Not Reflux:** the same test on `8a41dcb`, where the suite had passed it that morning, now fails the same way. No code under it changed between the two. A plain Swing window minimises on either screen. The packaged Reflux minimises and is brought forward by a second launch 4 of 4 (`second-pkg.ps1`).
- **Open:** why the toolkit's request is refused for this window with these displays. Until then the test is a failing environment check on this machine, not evidence about B-103 (which the packaged runs cover).
- **Phase:** Beta 3, Phase 4 · **Status:** Open (environment) · **Last updated:** 2026-12-02
- **RC 1 Part 1 (2026-12-04):** Accepted limitation (this PC's display arrangement); the test is not weakened ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-122"></a>
### B-122: The website's external link check fails when github.com answers 503 to automated requests (CI, external availability)

- **Category:** CI reliability (external service) · **Priority:** Low · **Platforms:** hosted CI, the job "Website (audit, build, production checks, links, layout)"; not the product
- **How found:** CI run 46845294139 on `3dc8764` (2026-12-02, a documents-only commit) failed only that job, at `scripts/check-links.mjs`: `broken https://github.com/Rifaque/reflux/blob/main/CONTRIBUTING.md: 503, then 503, then 503, then 503 (4 attempts)`, the same for `LICENSE` and `SECURITY.md`; "27 pages, 30 external links checked, 1 not asked (listed above), 3 broken". Every other job passed; "All checks passed" failed only because of it. Found in the release session's reconciliation, 2026-12-02.
- **Not the repository:** all three files exist on `main` (the API's contents endpoint returned their blobs: `CONTRIBUTING.md` `30312176a0ab…`, `LICENSE` `f288702d2fa1…`, `SECURITY.md` `bef62fe5e92c…`), and the repository is public. From the development PC at about 15:20 IST, the same three `blob/main` pages answered 503 to a plain automated request, and two of three still answered 503 with a browser's user agent while one answered 200; the repository's front page answered 200. So github.com was refusing or failing automated page requests at the time: an external availability failure, not a broken link or a defect in the commit. The candidate's own CI (46826944804 on `7113a04`) is green and was not affected.
- **Not done:** the check was not weakened, skipped or given more retries. Whether the link check should treat a 5xx from a page host differently from a 404 is open (a design question for the owner, not a fix here).
- **Phase:** Beta 3, release · **Status:** Open (external) · **Last updated:** 2026-12-02
- **RC 1 Part 1 (2026-12-04):** Accepted limitation (external): github.com's 503 responses to automated link checks ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)).

<a id="b-123"></a>
### B-123: On `main`, one UI test shard cannot resolve SQLDelight's Gradle plugin after restoring its cached Gradle state (CI)

- **Category:** CI reliability (cache state) · **Priority:** Low (no product effect; `main`'s CI shows red) · **Platforms:** hosted CI, "UI tests (ubuntu-24.04, shard 4)" on `refs/heads/main`; not the product
- **How found:** the final audit of 2026-12-02. CI 46859162393 on `4d795de` (`main`, the publication record; the code and build files are the candidate's, `7113a04`) failed that one job 11 s into Gradle, at configuration: `Plugin [id: 'app.cash.sqldelight', version: '2.4.1', apply: false] was not found` ("could not resolve plugin artifact" in the Gradle Central Plugin Repository, MavenRepo and Google). No test ran. The aggregation ("UI tests, every one once") and "All checks passed" failed because of it.
- **Reproduced:** the failed jobs were re-run (attempt 2, 11:03 UTC): **the same failure**, again within a minute. So it is not a passing outage: 2 of 2.
- **What the logs show:** both attempts restored the Gradle home entry `gradle-home-v2|Linux-X64|ui-tests[546fa4ba…]-4d795de…` (setup-gradle's "Enhanced Caching" provider). That key was first saved at 10:17:14 by the `beta-3` run on the same commit (46859156317), whose shard 4 had reused its results from the build cache ("BUILD SUCCESSFUL in 19s") just before the run was cancelled by the next push; attempt 1 then saved the key again (10:19:49) after failing. The jobs that resolved the plugin restored other entries. The same build files resolved the plugin in every other job of the run, in the `beta-3` run 46859867822 on `c54ba0b` (its shard 4 passed with its own entry), and in the candidate's CI 46826944804.
- **Cause:** probable, **not proven**: a Gradle home restored from that entry lacks what plugin resolution needs, and Gradle does not recover it within the job. Why it does not fetch the plugin again was not established.
- **Not done (needs the owner):** deleting the `main` cache entries for `4d795de` (`gh cache delete`) and re-running, or any workflow change. Both change CI infrastructure, which the audit's mandate excludes. Nothing was weakened or skipped.
- **Re-investigation (2026-12-02, the observation session; hosted logs and `gh cache list`, static). Corrects the paragraph "What the logs show" above:** `main` cannot read `beta-3`'s caches (GitHub scopes them by branch), and attempt 1 did not restore the `beta-3` entry: it restored `ui-tests[546fa4ba…]-7113a04` from `main` as a partial match. The chain:
  1. **The origin was a live resolution failure, not a cache.** Between 10:00:02 and about 10:02:50 UTC, three jobs that started with an **empty** Gradle home failed with the same error: the tag's CI 46856439973 Linux shards 3 and 4 (read-only cache) and `main`'s CI 46856450360 Android job. Jobs with a warm home passed.
  2. That Android job **saved its Gradle home although it had failed**: `android[…]-7113a04` (36 KiB; its dependencies bundle `0c0c07c8…` is 286 KiB, against about 288 MiB when healthy).
  3. setup-gradle's restore keys fall back **across jobs**: `main`'s shard 4 on `7113a04` restored the Android entry (partial match), failed in 11 s, and saved `ui-tests[546fa4ba…]-7113a04` (39 KiB); `4d795de`'s attempt 1 restored that (partial match), failed, and saved `…-4d795de` (39 KiB); attempt 2 restored it exactly and failed.
  4. The plugin's marker and artifact answer 200 today (plugin portal, Maven Central).
  5. Why a restored home fails without fetching again: **not proven**; a hypothesis is a recorded "module not found" in the saved home.
- **Classification:** an external repository failure for a few minutes, made persistent by saving a failed job's Gradle home and by restore-key fallback between jobs. Not a Gradle configuration fault, not the product, not a concurrency fault (the cancelled runs played no part in the poisoning).
- **Proposed (the owner decides; nothing done):** (1) delete the poisoned `main` entries 11440596935, 11440279609 and 11439734101 and re-run CI 46859162393's failed jobs; (2) separately, a workflow change so a failed job does not save the Gradle home and one job's entry cannot seed another's. Record: [BETA-3.md](history/BETA-3.md#verification-matrix), section 5.
- **Cleared (2026-12-02, the owner's approval; DECISIONS.md):** exactly the three entries above deleted (`gh cache delete`), then only the failed jobs re-run: CI 46859162393 attempt 3 **success** (shard 4 restored a healthy entry, `ui-tests[098ce22d…]-4d795de`, and passed in 25 m 43 s; the aggregation and "All checks passed" success). No workflow or cache-policy change. That the deletion was enough supports the cause chain; why a poisoned home never fetches again stays unproven.
- **Remaining risk (not addressed, by decision):** the workflow still saves a failed job's Gradle home and still lets one job's entry seed another's, so a few minutes' repository failure can recur as a persistent red. A workflow change is the owner's to authorise separately.
- **RC 1 Part 4 (2026-12-09), authorised in the Part 4 brief's CI workstream:** CI's `setup-gradle` steps now set `gradle-home-cache-strict-match: true` (the pinned v6.4.1's input: "will not attempt to restore the Gradle User Home entries from other Jobs"), so one job's home can no longer seed another's, step 3 of the chain above. A failed job can still save its own home (the action has no input to prevent it), now on every pushed branch, since caches are written by every push (B-162). Validated by hosted CI on the push that carries it ([CI-PERFORMANCE-AUDIT.md, section 13](engineering/CI-PERFORMANCE-AUDIT.md#13-rc-1-part-4-audit-2026-12-09)).
- **Phase:** Beta 3, final audit; observation period · **Status:** Resolved operationally (cache cleared, `main` green); cross-job seeding closed in the workflow (2026-12-09); a failed job saving its own home remains (CI only) · **Last updated:** 2026-12-09

<a id="f-006"></a>
<a id="f-007"></a>
<a id="f-008"></a>
### F-006, F-007, F-008: controller rumble off by default; menu sounds; motion between pages

- **Asked by:** the owner, 2026-11-30 (DECISIONS.md). **Phase:** Beta 3 Phase 2 · **Status:** in source; **F-007 (sounds) and F-008 (motion) accepted by the owner** on the candidate's installed build, 2026-12-02 ("2 accepted", "3 excellent and accepted"; DECISIONS.md); F-006 not accepted (no controller in hand)
- **F-006** (`ec1d391`): off until turned on, kept both ways; an "on" from before was stored as nothing, so it becomes off. No controller in hand.
- **F-007** ([SOUND.md](product/SOUND.md); `150baad`, then the review's fixes): nobody has listened.
- **F-008** ([MOTION.md](product/MOTION.md); `14da951`, then the review's fixes): nobody has judged it by eye. **A poster's way (2026-11-30):** hosted Linux failed `aPosterGoesWithTheViewerToItsPage` at "and goes straight to its place" (three records said "it begins on the card"; that assertion held). Its way was worked out from a place measured while its page was still coming nearer, and the page's scale applied again: on a slow machine it began 12 to 28 px off its card and went up to 3.7 px the wrong way. Now worked out from the page's own scale (`ArtworkConnection.kt`, `RefluxApp.kt`). Tests and controls: VERIFICATION.md.

<a id="b-124"></a>
### B-124: The release rehearsal's Linux archive job fails when Maven Central answers 429 Too Many Requests (CI, external availability)

- **Category:** CI reliability (external) · **Priority:** Low (no product effect; a documents-only push's rehearsal shows red) · **Platforms:** hosted CI, the Release workflow's "Linux archive" job on `refs/heads/beta-3`; not the product
- **How found:** 2026-12-02, after the owner-approved push of `cd18f0a` (documents only). Release run 46883781708: "Windows libmpv from source" passed; **"Linux archive" failed** 45 s into Gradle at `:desktop:app:checkRuntime`: `Could not download gradle-plugin-internal-jdk-version-probe-1.12.1.jar` … `Could not GET 'https://repo.maven.apache.org/maven2/org/jetbrains/compose/gradle-plugin-internal-jdk-version-probe/1.12.1/…jar'. Received status code 429 from server: Too Many Requests`. The later jobs were skipped as dependents. The same workflow passed on `851d708` (run 46870620719) a few hours earlier.
- **Cause:** Maven Central refused the download (rate limit) at that moment. Nothing in the change could cause it (Markdown only). **Not B-123:** this is a 429 from the server during a task, not a plugin missing from a restored Gradle home.
- **Not done:** no re-run, no workflow or cache change (the owner's standing rule: present first). A re-run of the failed job alone would show whether it was transient. It rebuilds the Linux tarball as a rehearsal artifact, not a release; the owner decides.
- **The owner's approval (2026-12-02): re-run only the failed Linux archive job, once. Held, not done.** `release.yml` gives "Android, Windows, and provenance" (`release`) `needs: [libmpv, linux]`. GitHub re-runs a re-run job's dependents with it, so re-running `linux` also rebuilds the Android and Windows rehearsal artifacts. It ran and passed in the previous rehearsal (run 46870620719); `draft` and `verify` stay skipped without a tag. That is more than "only the failed job", so it is put back to the owner. Not done either: a full re-run, a workflow change, any change to the source. Meanwhile CI 46883781738 on the same `cd18f0a` **passed** every job, with downloads from the same repositories.
- **The owner's decision (2026-12-02): no re-run.** CI 46883781738 passed every job on the same `cd18f0a`. Re-running the Linux archive job would also rebuild the dependent Android, Windows and provenance artifacts. **No retry was performed**, no workflow was changed. The next rehearsal on `beta-3`, run 46907084942 on `448dad5`, passed, downloading from the same repositories.
- **Classification:** a transient Maven Central HTTP 429 (rate limit) during one download; external; no product or repository cause.
- **Closed by the owner (2026-12-02): resolved, a transient failure of an external dependency.** The history above stands: Maven Central's HTTP 429 in rehearsal 46883781708; the approved targeted retry held because GitHub would re-run the dependent "Android, Windows, and provenance" job; normal CI 46883781738 passed every job on `cd18f0a`; release rehearsal 46907084942 passed on `448dad5`. No retry, no workflow or cache change.
- **Status:** Closed (resolved: transient, external).

<a id="b-125"></a>
### B-125: Holding B to close the mini-player shows nothing on its Close button, and nothing at all while LT hides the hints (desktop, controller)

- **Category:** UX (feedback) · **Priority:** Normal · **Platforms:** where the mini-player is a dock (Windows, Linux; the hold works the same on Android handhelds with a controller)
- **How found:** reported by the developer with screenshots, 2026-12-04, at the start of RC 1 Part 1. **The report:** holding B closes the mini-player (B-052), but when LT has hidden the controller hints (B-067) nothing shows that B is being held. The X (Close) control needs its own circular hold-progress indicator: invisible at rest, appearing and completing progressively only while B is held, closing the mini-player at the existing threshold.
- **Related:** [B-052](#b-052) (B held closes the mini-player), [B-055](#b-055) (the hint bar's hold ring), [B-067](#b-067) (LT hides every hint).
- **Cause:** the only sign of the hold was the hint bar's ring ([B-055](#b-055)), drawn inside the hint for B; with the hints hidden there was none, and the Close button itself never showed one.
- **Fix (2026-12-04):** `MiniPlayer.kt`: a ring around the dock's Close, drawn only while the hold that closes the mini-player is in progress (`app.backHolding && app.backWaitsForRelease`), filled linearly over the existing `BACK_HOLD_MS` (700 ms; unchanged) and gone at once when B is let go or the hold completes. Its progress is `rememberBackHoldProgress`, which the hint bar's ring now uses too (`RefluxApp.kt`), so the two can never disagree. No second close mechanism: the hold still closes through the existing `onGamepadHold` path.
- **Tests:** `MiniPlayerTest.theMiniPlayersCloseShowsAHeldBWhetherOrNotTheHintsAreShown`: with the hints shown and with them hidden by LT: nothing at rest; a short tap shows nothing and does not close; half the hold shows the ring about half full; moving focus during the hold keeps it; letting go below the threshold removes it and leaves the dock open; a full hold closes the mini-player through the existing path; reopened, the ring is gone. **Before the fix it failed** (no ring at any point); after, it passes. Results: VERIFICATION.md, "RC 1 Part 1".
- **Verification:** automated (desktop Compose UI test, Windows; hosted CI). Not tried with a physical controller (none attached; the hold itself is unchanged and is B-052's).
- **Status:** Fixed (automated). Physical controller check: a limitation for V1.0's criterion 12, not a Part 1 blocker.

<a id="b-126"></a>
### B-126: The mini-player's focus and hover outlines around Play/Pause and Close are too large and crowd the dock (desktop)

- **Category:** UI (visual) · **Priority:** Normal · **Platforms:** desktop (Windows, Linux); the same component on Android handhelds
- **How found:** reported by the developer with screenshots, 2026-12-04. **The report:** the controller focus and mouse hover outlines around the mini-player's Play/Pause and Close are too large and visually interfere with the mini-player; a smaller, restrained indicator is needed.
- **Cause:** the dock's buttons were ordinary `IconButton`s, which grow to the minimum target for the input in use (56 dp under a controller) and, focused, draw the full focus treatment (ring at a 3 dp gap, two glow rings, a lift of 0.8 dp's scale) meant for cards on a page, on a 40 dp glyph inside a small dock.
- **Fix (2026-12-04):** `Controls.kt`: `IconButton(compact = true)` keeps the button at its drawn size where the input is not touch (touch keeps its 48 dp target), with no lift and no glow; `Pressable(glows = false)` draws the ring alone. `MiniPlayer.kt` uses it for Play/Pause and Close. The ring is still the system's focus ring (the same colour, width and gap), so a focused control stays recognisable.
- **Tests:** `MiniPlayerTest.theMiniPlayersButtonsShowFocusAndHoverWithoutCrowdingTheDock`, at 1440 × 900 and 1024 × 640 and densities 1 and 1.5: each button is 40 dp; focus moved to it changes no pixel farther than the focus ring's reach (gap + width) + 1 dp outside the button; hover changes none outside it. **Before the fix it failed** (56 dp targets and glow); after, it passes.
- **Verification:** automated (pixel-measured, Windows; hosted CI); not looked at by a person.
- **Status:** Fixed (automated, measured).

<a id="b-127"></a>
### B-127: An 8BitDo controller shows PlayStation symbols, and its X and Y act reversed (desktop controller identity and mapping)

- **Category:** Input (controller identity, mapping) · **Priority:** High · **Platforms:** desktop (Linux, Windows); Android is unaffected (it classifies by Sony's vendor ID only)
- **How found:** reported by the developer, 2026-12-04. **The report:** an 8BitDo controller worked in Beta 2; in Beta 3 it is shown with PlayStation symbols instead of Xbox A/B/X/Y, and X and Y are reversed: Triangle activates X when it should activate Y; Square activates Y when it should activate X. Expected: XInput devices use Xbox glyphs; PlayStation symbols only for PlayStation identities; DInput buttons map to the correct actions; glyphs and actions agree.
- **Related:** [B-012](#b-012), [B-039](#b-039) (the controller mapping and its glyphs), [F-005](#f-005); [INPUT_MODEL.md](product/INPUT_MODEL.md), "Controller mapping".
- **Investigation (2026-12-04).** `ControllerFamilies.of` read a name **containing** "wireless controller" as PlayStation (Sony's own product string). 8BitDo's pads call themselves "8BitDo Ultimate Wireless Controller" (and similar), so with any vendor ID other than Microsoft's or Nintendo's they became PLAYSTATION: PlayStation glyphs. On Linux, `JoystickLayout` then read the kernel's `BTN_NORTH`/`BTN_WEST` positionally for every family but XBOX; but xpad and hid-generic report an Xbox-labelled pad's X as `BTN_X` (= `BTN_NORTH`) and Y as `BTN_Y` (= `BTN_WEST`), so X and Y were swapped: exactly the reported Triangle-acts-as-X. On Windows, a pad in DInput mode is read through the joystick API, whose button numbers for 8BitDo's DInput mode follow the Android gamepad order (A, B, -, X, Y, ...), not the DualShock order assumed for every non-Xbox pad. **Beta 2 versus Beta 3:** the classification and the Linux reading are byte for byte the same in both tags (`git show v0.9.0-beta.2:…/Gamepads.kt`), so the "worked in Beta 2" part is not explained by the desktop code; the likeliest difference is the mode the pad was in (XInput mode is read by XInput and was always XBOX). Not established.
- **Fix (2026-12-04):** `Gamepads.kt`: "Wireless Controller" is PlayStation only as Sony's whole product string (optionally prefixed "Sony [Interactive|Computer] Entertainment"), never as part of another brand's name; explicit PlayStation names (DualSense, DualShock, PlayStation, PS3-5) are unchanged. `LinuxGamepads.kt`: only PlayStation and Nintendo pads (whose drivers report by position) are read positionally; everything else, xpad and generic HID included, by its letters. `WindowsGamepads.kt` with `NumberedButtons.layoutOf`: a joystick-API pad from 8BitDo (USB vendor `0x2DC8`) that is not PlayStation- or Nintendo-classified uses the gamepad order. No global X/Y swap; 8BitDo is not made a family: its glyphs follow its classification (XBOX), its actions its reported layout.
- **Tests:** `GamepadTest` (desktop app), 4 new and 1 changed: a third-party "…Wireless Controller" is not PlayStation; Sony's own string, a Sony vendor and a "DualShock" HORI still are; an XInput-style pad on Linux that is not Microsoft's keeps X west and Y north; 8BitDo in DInput mode on Linux and on Windows acts by its letters (North = Y, West = X), with Xbox glyphs. **On the old code three of them failed** (the Windows one does not compile there, being a new API); now 22 of 22 pass.
- **Verification:** automated, with event fixtures (kernel codes and joystick-API button masks) only. **No physical 8BitDo controller was available**: the fixtures reproduce the reported symptom from the reported names, but the pad's real USB IDs, names and button numbering in each mode are not confirmed on hardware. If a mode reports a name or numbering other than these, the symptom could remain for that mode.
- **Status:** Fixed (automated, simulated). Physical controller acceptance remains (V1.0 criterion 12).

<a id="b-128"></a>
### B-128: PlayStation symbols sit too low inside their circular button caps, in the hint bar and on the keyboard (UI)

- **Category:** UI (visual) · **Priority:** Low · **Platforms:** every platform with a controller's hints
- **How found:** reported by the developer with screenshots, 2026-12-04. **The report:** PlayStation symbols sit too low inside the circular controller buttons in the hints bar; the same in the on-screen keyboard; Xbox letters look correctly centred in the hints bar.
- **Investigation (measured from pixels, 2026-12-04).** The symbols were text glyphs (✕ ○ □ △) centred by the font's line box, not by their ink; their ink sits low in the line. Measured: in the hint bar □ 2 px low at density 1 and 4.5 px low at density 2; on the keyboard's caps every mark 1.5 to 3 px low.
- **Fix (2026-12-04):** `Focus.kt`: PlayStation face marks are drawn as shapes (`PlayStationMark`: cross, circle, square, triangle), centred by their own bounds, in both the hint bar (`KeyCap`) and the keyboard's caps (`ButtonCap`); Xbox letters stay text, lifted 0.5 dp on the keyboard's caps for optical centring.
- **Tests:** `ControllerGlyphTest.theHintBarsMarksAreCentredInTheirCircles` and `…theKeyboardsMarksAreCentredAndInProportionToTheirCircles`: Xbox and PlayStation, four face buttons, densities 1 and 2; every mark's visible bounds within 1 px × density of its circle's centre. **Both failed before** (the measurements above); after, every mark is within 0.5 px. **Hosted CI (2026-12-04, run 47298218374) failed the keyboard test on Linux:** the test counted only pixels above 70 % white, so at density 1 it measured fragments of a 9 sp Liberation Sans letter (2 to 3 rows) and called "A" 1.5 px low. The measure now counts all visible ink inside a disc of 0.7 of the radius (a square's corners had reached the circle's own outline). Reproduced and then passing on Linux (WSL2 with Liberation Sans and `tools/ci/fonts.conf`): every mark is within 0.5 px. On Windows, every mark is within 1 px × density; the largest offset is the hint bar's unchanged Xbox letters at density 2 (1.5 px, 0.75 dp).
- **Verification:** automated (pixel-measured, Windows; hosted CI).
- **Status:** Fixed (automated, measured).

<a id="b-129"></a>
### B-129: The on-screen keyboard's letters and symbols are oversized inside their keys (UI)

- **Category:** UI (visual) · **Priority:** Low · **Platforms:** every platform with the Reflux keyboard
- **How found:** reported by the developer with screenshots, 2026-12-04. **The report:** letters and symbols look oversized inside keyboard keys. Check letters, digits, symbols, action keys, controller and mouse layouts, window sizes and scales; do not shrink every glyph globally; keep the hints bar's Xbox caps as they are.
- **Investigation (measured).** Key text was the body style at its full size whatever the key's height; on a television's keys a digit filled a third of its key; the keyboard's button caps (B-128) filled 0.50 to 0.53 of their circle, against about 0.36 in the hint bar.
- **Fix (2026-12-04):** `RefluxKeyboard.kt`: `keyGlyphs` sizes a key's character at most 0.36 of an ordinary key's height (medium weight) and a word (Space, Enter, Shift, …) at most 0.33, never larger than the body style, so small keys keep the body size and only large keys are capped. `Focus.kt`: the keyboard's caps use a 9 sp letter (the hint bar is unchanged).
- **Tests:** `ControllerGlyphTest.theKeysGlyphsAreInProportionToTheKeysOnEveryFormFactor` (a digit's visible height 0.2 to 0.3 of its key, desk 1440 × 900, television 960 × 540, phone 412 × 915, densities 1 and 2; before: up to 0.333 on a television; after: 0.24 to 0.26), and the keyboard-cap proportion in the test above (before 0.50 to 0.53; after about 0.36). Existing keyboard tests unchanged and passing.
- **Verification:** automated (pixel-measured, Windows; hosted CI).
- **Status:** Fixed (automated, measured).

<a id="b-130"></a>
### B-130: Once on CachyOS (Hyprland), a black bar along the bottom of the window (Linux, intermittent)

- **Category:** UI (rendering) · **Priority:** Low · **Platforms:** Linux desktop (seen once, CachyOS with Hyprland; that machine was retired on 2026-11-24)
- **How found:** reported by the developer with a screenshot, 2026-12-04: once, an intermittent black bar along the bottom of Reflux's window on CachyOS/Hyprland.
- **Related:** [B-084](#b-084) (Hyprland's two windows), [B-099](#b-099), [B-100](#b-100), [B-063](#b-063) (scaling).
- **Investigation (one bounded pass, 2026-12-04).** *Historical images:* the CachyOS audit's `integrated-resized.png` has 40 near-black rows at the bottom, matched by the same at the top: the film's letterbox, not a bar; the `player-before-*` images predate B-084's fix. *Code:* `LinuxGlVideo.draw` renders into a texture of the Compose canvas's own size every frame and the canvas fills the window (`fillMaxSize`); nothing reserves a bottom inset on Linux. No credible code-level cause was found. *Ubuntu QA VM (`Reflux-QA-Ubuntu-26.04`, GNOME on Wayland, Reflux through XWayland, integrated renderer `linux-mpv-gl-integrated`), build `935c4d4`:* the window restored, resized to 900 × 600, 1100 × 700, 700 × 500 and maximised twice, on Home: no pure-black rows at the window's bottom at any size; playing a 16:9 film at maximised, 1000 × 700, 1200 × 600 and 950 × 720: the black rows at top and bottom are equal to within one (24/25, 69/69, 0/0, 93/93), so the picture is centred letterboxing with no extra bar.
- **Not established:** whether the original came from Hyprland's own surface handling (not reachable: no Hyprland machine; recreating one was judged disproportionate for a single low-priority sighting).
- **Status:** Not Reproduced (bounded investigation closed, 2026-12-04). Reopen on a new sighting with its window size, scale and log.

<a id="b-131"></a>
### B-131: Linux: a playback started while the sound server is down did not start (30 s), and could stall after the server returned

- **Category:** Bug (playback, sound) · **Priority:** Normal · **Platforms:** Linux desktop
- **How found:** RC 1 Part 1's VM walk (2026-12-04), while finishing [B-108](#b-108) and [B2-002](history/BETA-3.md#b2-002): with PipeWire and PipeWire-Pulse stopped (`systemctl --user stop pipewire.socket pipewire-pulse.socket pipewire pipewire-pulse wireplumber`), a new playback of a local film twice ended "did not start within 30 s"; after the server came back, Try again once stalled paused at 0:11 until Space, and once started about 35 s late.
- **Cause (proven with libmpv 0.41 itself, outside Reflux).** Reflux set no `ao`, so libmpv tried every output it was built with; with the sound server down it opened `sndio`, and with `sndio` one start in two never began within 45 s. A small ctypes harness against the VM's own `libmpv.so.2` (`vo=null`, `audio-fallback-to-null=yes`, the same film): default list, server down: `current-ao=sndio`, no start in 1 of 2; `ao=pipewire,pulse,alsa`, server down: `current-ao=null`, started in 1.2 s, 2 of 2; server up, both lists: `pipewire`. Same mechanism as B-108.
- **Fix (`935c4d4`):** `MpvPlayer.defaultOptions(os)` sets `ao=pipewire,pulse,alsa` on Linux only (`LINUX_AUDIO_OUTPUTS`), and `ao` is a list option. With `audio-fallback-to-null` (already set), a machine with none of the three plays silently instead of not starting. Windows and Android are unchanged.
- **Tests:** `AudioOutputTest` (2): the Linux option list holds exactly those outputs, and no other OS gets an `ao`; `ListOptionTest`, `MpvEngineTest` unchanged and passing (24 + 3). **Before the fix the first failed** (no `ao`).
- **Verification (Linux VM)**, `Reflux-QA-Ubuntu-26.04`, build `935c4d4`, integrated renderer: server stopped before launch, Coastline S01E01 started and its picture advanced (it begins in about 9 s on this VM, as with the server up); Reflux held no `/dev/snd` file descriptor and no process held the card; the next episode, after the server was started again, played with mpv's PipeWire stream `[active]`. **Verified (Linux VM).** Not physical.
- **What remains, recorded, not fixed here:** an outage *during* playback freezes the picture until the server returns, then playback continues (the Locale Test film resumed and finished, marked watched). The same harness shows it is libmpv's PipeWire output blocking, with the default list exactly as with the new one, so it is neither caused nor changed by this fix; at the end of an episode the same outage once led to Reflux's "Playback isn't starting" with Try again, which then worked. Kept under [B-108](#b-108)'s record as a known limitation of libmpv's output, not an open Reflux defect.
- **Status:** Fixed, Verified (Linux VM).

<a id="b-132"></a>
### B-132: A controller on a desk could not take a skip offer, and its D-pad's down changed the volume instead of opening the lists

- **Category:** Bug (input, player) · **Priority:** Normal · **Platforms:** Windows and Linux desktop with a controller
- **How found:** RC 1 Part 2, B's chapter-skip audit (2026-12-04), reading `PlaybackSession`'s directions against INPUT_MODEL.md's controller table ("D-pad: up/down: lists" in the player).
- **Cause:** up and down in the player were the skip offer and the lists only where loudness is the device's (`Platform.systemVolume`: Android, a television). On a desk they were always the volume, whatever was in hand, so a controller had no way to take "Skip intro" (the button is for a pointer) and its down did not open the lists as the table says.
- **Fix:** `PlaybackSession.directional`: where the device's volume is its own, or directional input (a controller or a remote) is in use, down opens the lists and up takes an offered skip. A desk keyboard's arrows keep the volume. The skip button shows its up arrow where directional input is in use.
- **Tests:** `PlaybackSessionTest.aControllerOnADesktopTakesTheSkipOfferWithUpAndOpensTheListsWithDown`. **Before the fix it failed** (position 95000, expected 150000: the press changed the volume). Existing keyboard volume tests unchanged and passing.
- **Verification:** automated (Compose harness, simulated controller). Not run with a physical controller.
- **Status:** Fixed in source; automated.

<a id="b-133"></a>
### B-133: Common chapter names for an intro or credits offered no skip

- **Category:** Bug (player) · **Priority:** Low · **Platforms:** All
- **How found:** RC 1 Part 2, B's chapter-skip audit (2026-12-04): the names recognised were a short list, and widespread ones ("Opening Titles", "Main Titles", "End Titles", "Closing Credits", "OP1", "ED", a numbered "01 - Intro") offered nothing.
- **Fix:** `SkipSegments` recognises the names listed in docs/product/PLAYBACK.md, section 19, matched whole and in any case after a leading number and trailing punctuation are set aside; a name only containing such a word stays a scene.
- **Tests:** `SkipSegmentsTest.commonNamesForTitlesAndEndingsAreRecognisedAndScenesAreNot`. **Before the fix it failed** ("Opening Titles": expected INTRO, was null).
- **Verification:** automated (core unit test).
- **Status:** Fixed in source; automated.

<a id="b-134"></a>
### B-134: On a television the PIN pad covered the gate's PIN field and repeated it; at a desk it covered Forgot PIN

- **Category:** Bug (layout, profiles) · **Priority:** Normal · **Platforms:** Android TV and Fire TV layouts (960 × 540 dp), desktop
- **How found:** RC 1 Part 2, C2's measurement of B2-014 against its requirements (2026-12-04), from renders of the PIN gate with the pad open (`KeyboardPlacementTest`, `KeyboardRendersTest`).
- **Cause:** the pad is docked at the window's foot, over the gate, and the gate stayed centred in the whole window. On a 540 dp television the pad (327 dp with the field repeated) reached above the gate's field (y 285 to 333 under a pad whose top was 201), so the pad repeated the field, which B2-014 rules out ("No duplicate PIN field"). At a desk the field was clear, but Forgot PIN was under the pad.
- **Fix:** while the PIN pad is open over the gate, the gate keeps to the room above the pad (`AppState.keyboardTop`, `ProfileGateOverlay`) and scrolls its field, Someone else and Forgot PIN into it; the pad then sees the field and does not repeat it. Where the room is short (a television) the profile's name scrolls up out of sight while the pad is open and comes back with it. PIN checking, attempts and waiting are unchanged.
- **Tests:** `TypingWalkTest.theGateKeepsItsFieldAboveThePadOnEveryScreen` (television, desk, phone: field and buttons above the pad, no second field, the PIN accepted). **Before the fix it failed** on the television ("the gate's field is above the pad: 350, 285, 610, 333, the pad at 201").
- **Verification:** automated (Compose harness, simulated controller). Not run on an emulator or device.
- **Status:** Fixed in source; automated.

<a id="b-135"></a>
### B-135: `HomeEntryMatrixTest.whateverWasLeftOnHomeIsFoundAgain` failed once on its wall-clock budget during a full UI run

- **Category:** Test reliability · **Priority:** Low · **Platforms:** Windows (the UI test harness)
- **How found:** RC 1 Part 2, Phase One's full `./gradlew :ui:jvmTest --rerun --continue` (2026-12-04, Windows 11, 49 min): one cell of 18, "a poster far down, back from Settings", returned focus to the right poster ("Arrival") but in 711 ms against the test's 700 ms. The time is measured with `System.nanoTime` while frames are rendered in software, so it depends on the machine's load.
- **Investigation:** the same test passed in the full `check` run on the same day, and in two isolated reruns of the class (9 of 9 each, that cell "ok" both times). Focus was correct in the failure; only the time was over. Nothing in Phase One changed Home or how focus returns to it; Settings, the page left from, has fewer rows than before.
- **Disposition:** recorded as a load-dependent intermittent, not a product defect, and not "fixed" by loosening the budget. Phase Two's CI runs (the UI shards) are where it would show again.
- **Seen again (2026-12-05, RC 1 Part 2, Phase Two):** the full `./gradlew :ui:jvmTest --continue` on `c148dd6` ran 1 h 5 min (37 min for a larger run earlier the same day), and every cell of the matrix was over budget (836 to 1,250 ms), each with focus on the right control. The class alone, twice: 9 of 9 each time. Phase Two's hero carousel (K) adds work to Home's first frames; whether it contributes is not measured. The budget was not loosened.
- **Status:** Observed twice, both under a slow full run; not reproduced in isolation.

<a id="b-136"></a>
### B-136: The focus and hover light of Search's field buttons and the mini-player's buttons spread past the field and the dock

- **Category:** Visual (interaction states) · **Priority:** Medium · **Platforms:** Desktop and every form factor with Search's field and the dock (shared ui code)
- **How found:** RC 1 Part 2, Phase Two, H1 (the developer's report of oversized circles on Search's keyboard and clear buttons and the mini-player's play/pause and close). Reproduced on renders before any change (Windows 11, the UI test renderer, 1440 × 900).
- **Cause:** `IconButton` drew its face, focus ring and glow at its whole touch target (`minTargetDp`, 44 to 48 dp, with a 0.8 lift), while these buttons sit in a 64 dp field and a 32 dp dock row. The ring (3 dp gap and 2 dp stroke outside the target) and the glow went past the field's rim and onto the dock's progress line and edge. The hit target was right; what was drawn was the target's size.
- **Fix:** the drawn size is separate from the hit target: `IconButton(drawn = …)` draws its face, ring and press at that size, centred in the full target, with no lift or glow; `Pressable(inset = …)` draws the ring inside the target. Search's field buttons are drawn at 36 dp, the dock's at 32 dp; their targets are unchanged.
- **Tests:** `InteractionCollisionTest` (2): on the rendered picture, a controller's ring on Clear search and On-screen keyboard stays inside the button and the field's rim; a pointer's and a controller's light on the dock's buttons stays inside the target and the dock. **Both failed before the fix** (the working tree stashed) and **pass after** (Windows 11).
- **Not changed:** the pointer's tooltips (`HoverLabel`) still overlap the field's rim and the dock's progress line; they cover no text and are noted for the H2 matrix.
- **Status:** Fixed (automated, rendered; simulated controller and pointer). No physical device walk.

<a id="b-137"></a>
### B-137: Subtitles jumped when the player's controls showed and again when a list opened

- **Category:** Playback (subtitle layout) · **Priority:** Medium · **Platforms:** Desktop (mpv) and Android (Compose subtitle layer), the same session code
- **How found:** RC 1 Part 2, Phase Two, J3 (the developer's report). Confirmed in the code: `PlayerOverlay` measured the whole bottom block (what is playing, an open list, the bar) and gave its height to the engine as the subtitles' clearance, with a fixed 2 % of the window added.
- **Cause:** opening a list made the measured block several times taller, so subtitles were thrown up the picture and dropped again when it closed; the title's line above the bar did the same.
- **Fix:** only the bar is measured, with 8 dp of air instead of a share of the window; the viewer's chosen position (J) and the bar's clearance are one lift, the higher of the two, never added (`SubtitleStyle.lift`), capped at 35 % of the picture. A list may cover subtitles while it is open; it no longer moves them.
- **Tests:** `SubtitlePlacementTest` (rendered, 1440 × 900): the clearance with the bar showing is the same with Subtitles open, a level down in Subtitle appearance, and after closing it. **Negative control:** with the old measurement put back, it fails ("expected 0.177, was 0.354"). `SubtitleStyleTest.theBarAndTheViewersPlaceAreOneLiftNeverAdded`; `MpvEngineTest` (real libmpv 0.42 on Windows) reads `sub-pos` back.
- **Status:** Fixed (automated, rendered). Not walked on a physical device or in the Linux VM.

<a id="b-138"></a>
### B-138: Since Home's hero carousel, focus takes about three times as long to come back to Home

- **Category:** Performance (focus, Home) · **Priority:** High (a regression; RC 1 blocker until fixed or dispositioned) · **Platforms:** Shared ui code; measured on Windows
- **How found:** RC 1 Part 2, Phase Two. `HomeEntryMatrixTest.whateverWasLeftOnHomeIsFoundAgain` failed in hosted CI on `5142c71` (windows-2025, shard 1: 736 and 808 ms against its 700 ms budget) and in the local full UI run; CI on `5506d14` had passed. Focus lands on the right control every time; only the time is over.
- **Investigation (Windows 11, the UI harness, the class's one test with each cell's time printed by a change not committed):** at `5506d14` the cells take 291 to 469 ms (two runs, median about 350); at `c148dd6` 1,037 to 1,530 ms (median about 1,250). Taking parts away one at a time: the hero with one suggestion (no dots, no turning) about 600 ms; several suggestions with both the dots and the turning off about 600 ms; the dots alone off, about 1,340 ms; the turning alone off, about 1,200 ms; the crossfade removed, about 1,200 ms. So the dots and the turning each cost about 600 ms on their own, and something else in Phase Two's changes about 250 ms. `homeModel` takes the same time at both commits (566 against 590 ms per call on the test library), so the library and the model are not the cause. The test draws real frames at 60 Hz and measures wall time, so this is either more work per frame or more frames before Home's start control exists; which was not established. The hero's crossfade was also found to draw the new image in both layers, so it does not fade from the old one.
- **Not done:** the budget was not loosened, and the carousel was not deferred to move its cost outside the measured time without knowing the cause.
- **Investigation, continued (2026-12-05, Windows 11, the same test with each cell's time and the frames drawn before focus entered printed by a change not committed):** wall time alone was noisy (the first round's figures were taken with other builds running), so the frames drawn before focus entered the page were counted as well. Two alternating runs each: `5506d14` 15 frames (medians 307 and 300 ms), `1228f18` 24 and 25 frames (431 and 448 ms). Every cell paid about ten frames, and each frame took no longer, so the page's start control came later; it did not cost more to draw. Taken away one at a time, with no change: the turning (24 frames), the dots (24), both (24), the hero's hover and focus hooks (24.5), the crossfade (24), the card's heart (24), the session's shuffle (24.5). With the model's suggestions cut to the featured work alone: 15.5 frames, 295 ms. Timed inside `homeModel` (36 reads): the library's feed 220 ms, the rows 15 ms, the suggestions 171 ms, of which their cards were 20 ms.
- **Cause:** each suggestion's overview was read with a second `entry(detailsId)` lookup, about 17 ms each, nine of them, on every read of Home. Home's model is read afresh each time Home is composed (`libraryState` starts from nothing), and focus waits for the page it builds; ten frames is that wait. The first round's attribution to the dots and the turning was wrong (noise).
- **Fix:** a suggestion is a film or a show, its own details page, and its entry already holds its overview: it is taken from there, and only something else (none today) reads its details page (`Models.kt`, `overview`). Checked against the old lookup on all 324 suggestions the test read: the same overview every time.
- **Measured after:** 16 frames, medians 304.5 and 303 ms (two runs), against 15 frames and about 300 ms before the carousel. `HomeEntryMatrixTest`, `HomeChoicesTest`, `HomeFocusTest`, `AccessibilityTest`, `TelevisionTest` and `SmartLibraryTest`: 64 tests, all pass. The test's budget is unchanged.
- **The crossfade:** fixed at the same time. Each layer now draws its own suggestion's picture, so the old one fades out under the new. `HomeChoicesTest.theHerosPictureFadesFromTheOldSuggestionToTheNew` fits the picture a quarter of the way through a step as a mix of the old and new ones: the old one's share is 0.71; **with the old crossfade put back it is 0.005 and the test fails**.
- **The crossfade test, corrected (2026-12-06):** it failed in the full run on `6015e17`, and 3 times in 15 runs of its own, on its precondition ("the two suggestions' pictures differ"). The hero's order after the first suggestion is shuffled for each session (`AppState.homeSession`, a random seed), and the test world paints each backdrop in a hue from its address: Mad Max: Fury Road's is 294 and Heat's 286, and under the hero's tint the two pictures are alike within the test's threshold, so the run failed whenever Heat came next. The test now steps on until a suggestion's picture differs from the one before and measures the crossfade there; it fails if no step changes the picture. 20 runs pass (shares 0.70 to 0.72); with its first step forced to be skipped it measured at step 4 and passed. The fit and its 0.1 floor are unchanged; the old crossfade was not put back again to re-check the negative control.
- **Hosted CI:** run 47510290742 on `4d32722` (the fix and the two commits after it): every job passed, every UI shard included.
- **Status:** Fixed (automated, Windows 11; hosted CI, Windows and Ubuntu).

<a id="b-139"></a>
### B-139: Playback slows down and the sound runs ahead of the picture as a film goes on

- **Category:** Playback (audio and video synchronization, frame rate) · **Priority:** High (treated as release-blocking until its scope and severity are known) · **Platforms:** reported on Linux; Windows, Android, Android TV and Fire TV not yet known
- **How found:** a tester's report, given to RC 1 Part 2, Phase Two: "When you start playing a video, as you go further in the video, the FPS starts getting lower and the audio starts playing ahead of the video." The tester's machine, distribution, GPU, desktop and media are not known.
- **Investigation:** [PLAYBACK-SYNC-INVESTIGATION.md](engineering/PLAYBACK-SYNC-INVESTIGATION.md) holds the research, the media, the platform matrix, the measurements and the experiments.
- **Diagnostics:** an opt-in timing log on the desktop (`REFLUX_PLAYBACK_TIMING` in the environment): every 10 s while a film plays, and at its end, the position, libmpv's A/V offset and its total correction, dropped, delayed and mistimed frames, the container's and the measured frame rates, the display's rate and sync mode, the cache, the decoder, video and audio outputs, the integrated renderer's draws, frames and longest gap (Linux), and the process's memory and processor time; never a path, an address or a title. `PlaybackTimingLogTest` (real libmpv, Windows 11) checks the fields and that nothing names the film.
- **Measured (2026-12-05; details in the investigation, section 7):** in the Ubuntu QA VM (**VM**, software decoding, PipeWire), Reflux's integrated renderer played a 30-minute H.264 1080p 23.976 file to the end with the A/V offset within 0.012 ms, libmpv's correction unchanged, 43,150 of 43,157 frames rendered, 8 dropped (all in the first 6.5 minutes), and render time and memory flat; a 4K HEVC 10-bit file for 5 minutes, 2 dropped, offset within 0.085 ms. Standalone libmpv in the same VM: no drops. Windows 11 (**physical**), Reflux's libmpv 0.42 with `d3d11va` for 30 minutes: no drops, no drift.
- **Reproduction:** not reproduced, in the VM or on Windows. Android, Android TV and Fire TV were not run (no device attached).
- **Mechanism measured:** the integrated renderer loses a frame when the window's draw comes more than 200 ms late (libmpv counts a frame not taken in time as dropped); every interval with a drop had such a gap. Small and not cumulative here; a credible cause on a machine that draws slowly, not shown to be the tester's.
- **Cause:** not confirmed. Not ruled out: late drawing in the integrated renderer on the tester's machine, copy-back VA-API decoding at high bit rates, their audio path or files. Nothing was changed in playback: the measurements give no reason to.
- **Needed:** a diagnostics log of a playback that shows it, with `REFLUX_PLAYBACK_TIMING=1`, and the tester's system, GPU, session and source; then the same file with `REFLUX_NATIVE_VIDEO_WINDOW=1`. A physical Linux machine with Intel or AMD graphics for the matrix with VA-API.
- **Found on the way:** the log's first version ended Reflux as playback started when it was on (the packaged runtime has no `java.management`); fixed in `188f240`, before any release.
- **Status:** Open (not reproduced; release impact unknown until the tester's evidence or a physical Linux run).
- **RC 1 Part 3 (2026-12-08), physical Linux** (Ubuntu 26.04.1, GNOME 50 on Wayland, Intel Arrow Lake drawing and decoding with `vaapi-copy`, NVIDIA RTX 5060 driving the external display, PipeWire): C1, 30 minutes untouched, H.264 1080p 23.976 windowed, the `.deb` from `5e2b2a2`: 0 dropped frames (output, decoder), no delayed frame, A/V offset at most 0.017 ms, libmpv's correction constant, memory and render time flat, longest gap between draws 83 ms; standalone libmpv 10 minutes alike; eight codecs for 20 s each and about 40 short plays of real films without drift. The only stalls seen were [B-158](#b-158)'s (the screen locking during the film, now fixed): about half a second as the screen went and as it came back, the mechanism measured above. **Not reproduced on physical Linux with this hardware**; stays open for the tester's own log ([results](history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)).
- **Beta 6 (2026-12-28): the symptom reproduced, one cause fixed.** Where decoding is slower than the film, libmpv as Reflux set it up showed fewer and fewer frames and fell further behind the sound without end: 2.94 s after 28 s on Windows, 2.98 s in Linux (VM), with the processor cores held to two. It dropped late frames only after decoding them. It may now skip them before (`framedrop=decoder+vo`): 0.03 s and 0.12 s. Where decoding keeps up nothing changed: no frame dropped, no offset ([measurements](engineering/PLAYBACK-SYNC-INVESTIGATION.md#10-a-decoder-slower-than-the-film-beta-6-2026-12-28)). `MpvEngineTest.theDecoderMaySkipFramesThatAreLate` holds the setting.
- **Status now:** Fixed for a decoder that is too slow, which fits the report in every point; that it was the tester's case is not shown, as their system is not known. Late drawing and their sound path stay possible. **Last updated:** 2026-12-28

<a id="b-140"></a>
### B-140: The Downloads page was sometimes blank, then worked again

- **Category:** Reliability (Downloads) · **Priority:** Medium · **Platforms:** every one with downloads (shared ui code)
- **How found:** the developer's report, given to RC 1 Part 2, Phase Two, M: the page was intermittently blank, then started working again, for no known reason. Not reproduced as reported.
- **Investigation (the code):** the page was drawn only once its model was read (`DownloadsScreen`: `val model = loaded ?: return`), so it was blank while the read lasted, and a read that failed left it blank: nothing caught the failure, and only the next change to the library or to a download read it again, which is "then it worked again". The model reads the library's downloads, their works and versions, and the storage's free space on every read; a work no longer in the library is already handled ("No longer in your library"), the storage query is not.
- **Fix:** the page shows a loader while it reads (only if the wait lasts), and a failed read says "Downloads couldn't be read just now." with Try again, and is reported to the diagnostics; where a device has no downloads at all the page says so. Nothing about downloading itself changed.
- **Tests:** `DownloadsUiTest.aPageThatCannotBeReadSaysSoAndTriesAgain`: storage that cannot be asked (a drive gone) gives the message and Try again; once storage answers, Try again shows the page. **With the old page the test fails**: the failure escaped the page's read unhandled (`IOException`) and nothing was drawn. The other seven `DownloadsUiTest` cases pass (Windows 11).
- **Not shown:** which failure the developer met; the storage query is one path that produces it, not proven to be theirs.
- **Status:** Fixed (automated, Windows 11). The redesign (M2) is not done.
- **M2 (2026-12-05), `92b9582`:** the redesign is done. A show's episodes (two or more) are gathered under a heading with the show's poster, how many there are and their size; a film or a single episode stays on its own row; every button keeps the episode's full name. `DownloadsUiTest.aShowsEpisodesAreGatheredUnderTheShowAndAFilmStandsAlone`; the nine `DownloadsUiTest` cases pass (Windows 11).

<a id="b-141"></a>
### B-141: A long show's page read every episode's versions in full to know whether to offer Identify

- **Category:** Performance · **Priority:** Medium · **Platforms:** all (shared `library` code)
- **How found:** the RC 1 performance audit ([PERFORMANCE-AUDIT.md](engineering/PERFORMANCE-AUDIT.md)), 2026-12-05. Measured on B-006's large library (1,000 films and 200 shows of 50 episodes: 11,000 files), the show page was the slowest screen to enter: about 1.45 s cold and 1.5 s warm, against about 0.46 s for Settings, a page with nothing to read.
- **Cause:** measured: of the page's model build (`detailsModel`, a median of 592 ms on that library), `identificationStatus` took 300 ms. To know whether a show was weakly identified or corrected, it read each episode's versions one by one with their tracks and subtitles (`versions()`), and kept only each file's location and confidence.
- **Fix:** (`21ff885`) one query for the whole work (`identifiedFilesOfShow`, `identifiedFilesOfItem`): the same files in the unified library, in the same order, with only those two fields. Nothing the page shows changed.
- **Measured after (same machine, same library):** `identificationStatus` 15 ms (was 300); the show page's model build 287 ms (was 592), in one process. Paired runs (the fix reverted, then put back): the model 580 to 222 ms (with B-143's fix too), `identificationStatus` 359 to 12 ms, the page 832 / 767 to 633 / 545 ms cold / warm. On the busier first runs the page went from about 1.45 / 1.5 s to 0.65 / 0.6 s.
- **Tests:** `IdentifyTest` (4), with a show's corrected state now checked for the identified folder and the untouched one; the 298 `library` tests pass. The measurement is `ScreenEntryPerformanceTest` (`-Preflux.perf=true`).
- **Status:** Fixed (automated, measured; Windows 11, JVM harness).

<a id="b-142"></a>
### B-142: On Linux, an 8BitDo that reports numbered buttons was read with another layout than on Windows

- **Category:** Bug (controller) · **Priority:** Medium · **Platforms:** Linux (the joystick reader)
- **How found:** RC 1 Part 2, I3: a report that an 8BitDo works on Windows and misbehaves on Linux, traced through both readers.
- **Cause:** Windows numbers an 8BitDo's DInput buttons in 8BitDo's gamepad order (A, B, C, X, Y, Z, …; `NumberedButtons.layoutOf`, B-127). On Linux, buttons the kernel reports with their own codes (xpad's `BTN_SOUTH` and the rest, or hid-generic's gamepad codes `0x130` onward) were already read by those codes, and B-127's tests cover both. But buttons reported only by number (`BTN_TRIGGER`, `0x120` onward: a HID joystick collection) were read with the standard numbering (west, south, east, north) whatever the vendor. So an 8BitDo reporting that way had its A on B, its B on X and its X and Y elsewhere, where Windows read the same pad by its letters.
- **Fix:** (`6edb0f0`) the Linux layout is told the device's vendor (sysfs `id/vendor`, already read for its family) and numbers such buttons with the same `NumberedButtons.layoutOf` as Windows. It is a vendor layout that was already established, not a device-name rule. Every other pad keeps its numbering.
- **Tests:** `GamepadTest.anEightBitDoPadThatOnlyNumbersItsButtonsOnLinuxActsAsItDoesOnWindows` (each of the 15 buttons as on Windows; another vendor's pad unchanged) and `GamepadTest.anEightBitDoPadOnLinuxIsReadFromItsSysfsDescriptionAndItsEvents` (sysfs description, then events: a tap between polls, a hold, a release).
- **Not shown:** which mode and connection the reporter's pad used; this is the one difference between the two readers that the code shows, and it is not proven to be theirs. **Physical verification pending:** no 8BitDo and no physical Linux machine here.
- **Status:** Fixed (automated, realistic reader fixtures). Physical verification pending.

<a id="b-143"></a>
### B-143: Home read every film and show again for each of its smart-search rows

- **Category:** Performance · **Priority:** Medium · **Platforms:** all (shared `library` code)
- **How found:** the RC 1 performance audit ([PERFORMANCE-AUDIT.md](engineering/PERFORMANCE-AUDIT.md)), 2026-12-05. With [B-141](#b-141) fixed, Home was the slowest screen on the busier runs (1.0 to 1.2 s), and its model read alone took 967 ms on one of them.
- **Cause:** measured in one process on the 11,000-file library: Home's feed (`home`) took 561 ms, of which the "Stunning in 4K HDR" row's `smartSearch` took 318 ms. The smart search read the whole film and show lists again (45 and 144 ms), although Home had just read them. In a library with metadata, each of Home's four genre rows does the same.
- **Fix:** (`23ff99f`) Home hands the lists it has read to its smart searches (`Library.smartSearch(query, limit, movies, shows)`, internal; the public `smartSearch` reads them as before). The same rows, in the same order.
- **Measured after:** `home` 353 ms (was 561), Home's model 433 ms (was 652), in one process. Paired runs: Home's model 515 to 347 ms, the screen 807 / 708 to 554 / 507 ms cold / warm.
- **Tests:** the `library` tests (Home's rows, smart search) and the Home UI suites pass; see VERIFICATION.md. The measurement is `ScreenEntryPerformanceTest` (`-Preflux.perf=true`).
- **Status:** Fixed (automated, measured; Windows 11, JVM harness).

<a id="b-144"></a>
### B-144: Focus rings cut off, crossing their neighbours, or with focus under the phone's top row

- **Category:** Interface (focus) · **Priority:** Medium · **Platforms:** all (shared `ui` code); found in the JVM harness's phone, tablet, desktop and television layouts
- **How found:** the app-wide focus collision audit (RC 1 Part 2, H2 to H4), `CollisionAuditTest`, 2026-12-05: focus walked by a simulated controller (a remote on the television layout) through Home, Movies, Shows, Search, both Details pages, Quick View, Identify, Sources, Profiles, Settings and the player, with every ring drawn in a colour nothing else uses and read from the frame. Each finding was looked at in its marked render (`ui/build/collision/evidence/`).
- **Found (before the fixes):**
  1. **The phone's bottom bar** (with a controller or a keyboard): each destination's ring was cut by the bar's top, bottom and rounded ends and ran into the next destination: under a controller each button is 56 dp tall, the bar's own height, 4 dp from the next, and its ring reaches 5 dp out.
  2. **Sources:** the source row's ring was cut away by its card, which clips to its shape: on a desktop and a tablet only a sliver beside its actions showed; on a phone and a television nothing did. Refresh's ring crossed into In your library beside it.
  3. **Details, phone:** "Always play this" sat 2 dp beneath its version, and each one's ring crossed the other. **At 150 %** (desktop), Add to favorites' ring touched Mark as watched (the icons 6 dp apart).
  4. **Search:** the filter tabs (All, Movies, Shows), 2 dp apart, each ring crossing the next (desktop and television).
  5. **Phone:** a focused card on a section page could stop under the profile button (Home's Whiplash): focus stopped 20 dp from the top, where the page's heading starts, beside the button that runs from 12 to 56 dp.
  6. **Television with a controller:** the prompts across the top covered the top of Search's field and its clear button's ring: the field is the page's first item and cannot scroll below where the page starts (36 dp), while the prompts end at 64 dp.
  7. **Phone grids under a controller** (Movies, Shows, Search): a focused poster, lifted 8 %, and its ring reached into the poster beside it across the 10 dp gutter.
- **Cause:** spacing and clipping below the ring's reach (`FocusRingReach`, 6 dp; 5 dp drawn) where focus is shown, and on the phone and the television a focus inset that ignored the chrome over the top of the page.
- **Fix:** (`36024ea`) the bar draws its destinations compact (52 × 44 dp, 16 dp apart) where focus is shown; a finger keeps the wide targets and sees no ring. The source row's ring is drawn inside it (`inset = FocusRingReach`); its actions are 10 dp apart. The phone's version choice is 10 dp below its version; Details' icon group 8 dp apart. Search's tabs 8 dp apart where focus is shown. A phone's gutter is 16 dp under a controller, as on a tablet or a desk (10 dp by touch). On a phone, focus stops beneath the top row (`CompactRowBottom` and the ring's reach); on a television with the prompts shown, a page that does not open on artwork starts beneath them.
- **Not counted as collisions** (the audit's rules, in the test): controls behind Quick View (a pane over the page), and a floating control's ring (Back, the profile button, the television's rail) over the page that scrolls beneath it; a page control with focus under floating chrome is counted (OBSCURED). Text fields show focus by their own border and caret.
- **Tests:** `CollisionAuditTest` (a desk at 100 % and 150 %) and `CollisionAuditDevicesTest` (a television by remote, a tablet and a phone by controller) fail on any finding; both passed with no findings after the fixes, and in both full UI runs of 2026-12-06. B-144's 10 dp beneath the phone's versions brought out [B-146](#b-146), and its 8 dp between Details' icons [B-147](#b-147). In hosted CI (run 47578852176, on `741a176`) the audit's walks on Ubuntu took longer than the harness's five minutes and failed on time, not on a finding (desk at 100 % and 150 %, the television): Linux runs the walk about three times as slowly as Windows. `51e8408` made each layout's walk two tests and asked the harness for 10 minutes; that limit never applied: `runDesktopComposeUiTest` (Compose 1.12.1) runs the test inside an outer `runTest` that keeps the JVM's default, 5 minutes (`kotlinx.coroutines.test.default_timeout`, ui/build.gradle.kts), and hands its `testTimeout` only to the inner one. Run 47585355132 passed because every half happened to finish inside 5 minutes; run 47590404990 (`8ddf857`, documents only) failed three halves on time again (desk at 150 %, both halves; the television's other pages), no finding among them. The walk is now six tests per layout, two screens each (30 in all, the same twelve screens and checks); the harness's `timeout` argument is removed and the JVM's limit is unchanged. Locally (Windows) all 30 passed with no findings, the longest in 29 s; in hosted CI run 47597930825 on `6291d7d` all 30 passed on ubuntu-24.04 and windows-2025 (every job green on its second attempt, the first lost to the Kover plugin repository).
- **Status:** Fixed (automated, rendered; Windows 11, JVM harness). Not seen on a device.

<a id="b-145"></a>
### B-145: Settings' rows cut their words short at the largest text size

- **Category:** Accessibility · **Priority:** Medium · **Platforms:** all (shared `ui` code)
- **How found:** the coverage map's largest-text check (RC 1 Part 2, G), `AccessibilityTest.everyOtherPageSurvivesTheLargestTextSize`, 2026-12-05: its render of Settings at 360 dp and text at 200 % showed "Online metadat…", "Media Atmosph…" and their descriptions cut short.
- **Cause:** the rows Settings and Sources are built from (`SwitchRow`, `Option`) held their name to one line and their description to two at every text size.
- **Fix:** (`ad9539e`) both rows let their words wrap.
- **Tests:** the test now fails on any text on Settings or About that runs past the lines it may show (`didOverflowHeight`; Skia's text does not report `isLineEllipsized`). With the old rows put back it fails ("settings: "Online metadata & artwork" is cut short … 1 lines at most"); with the fix it passes.
- **Status:** Fixed (automated, rendered; Windows 11, JVM harness).

<a id="b-146"></a>
### B-146: A mouse's press near the phone's bar moved the button away before the release

- **Category:** Input · **Priority:** Medium · **Platforms:** all (shared `ui` code); seen with a pointer on the phone layout
- **How found:** the full UI run of 2026-12-06 on `36024ea`: `EpisodeVersionsUiTest.theVersionsAreBeneathTheEpisodeOnAPhone` timed out waiting for "Always play this" to keep the choice. It failed on every run, and passed with B-144's 10 dp spacing of the phone's versions put back to 2 dp. The harness's `performClick` is a mouse's click; a touch's tap on the same button worked.
- **Cause:** a pointer's press focuses the control it presses, and the page's scrolling then brings the focused control clear of the floating chrome (`FocusScrollInsets`, the bottom bar's inset). "Always play this" sat just inside that inset (817 to 857 px of 915), so the press scrolled it 44 px up (to 773 to 813) and the release landed where it no longer was: the click was lost. B-144's spacing moved this button into the inset; the behaviour itself is older, and any control there was affected.
- **Fix:** (`6015e17`) the insets apply only while focus is shown (a controller, a remote or a keyboard); a pointer's or a touch's focus scrolls a control only as far as it takes to be seen.
- **Tests:** `EpisodeVersionsUiTest.aMousePressNearTheBarKeepsTheButtonUnderThePointer` presses the button with a mouse, checks it has not moved while held, releases, and waits for the choice to be kept. Without the fix it fails ("the button stayed under the pointer: …817.0…857.0, then …773.0…813.0") and so does `theVersionsAreBeneathTheEpisodeOnAPhone`; with it all eight of the class's tests pass.
- **Status:** Fixed (automated; Windows 11, JVM harness).

<a id="b-147"></a>
### B-147: On a phone held in hand, Details' four actions no longer fitted one line on Linux

- **Category:** Layout (regression from B-144) · **Priority:** Medium · **Platforms:** shared `ui` code; seen in the harness on hosted Ubuntu
- **How found:** hosted CI run 47578852176 on `741a176`, UI shard 1 on ubuntu-24.04: `DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine` failed ("all four share a line: primary=…16.0, 454.0, 145.0, 502.0 fromStart=…155.0, 454.0, 284.0, 502.0 watched=…16.0, 512.0…"). It passed on Windows and had passed on Ubuntu before `36024ea`.
- **Cause:** B-144 widened the gap between Details' icons from 6 to 8 dp everywhere but a television, for the focus ring at 150 %. At 412 dp with a finger, Linux's text makes Resume and From the start 9 px wider than on Windows; with 8 dp the row needed 398 px of 396, and the icons wrapped. A finger sees no focus ring, so the wider gap bought nothing there.
- **Fix:** (`a00cb0c`) the 8 dp gap only where focus is shown; 6 dp by touch and pointer, as before B-144.
- **Tests:** `DetailActionsLayoutTest` passes on Windows (four actions at 412 dp by touch: 16 to 387 px). The audit at 150 % (focus shown, 8 dp) still passes. **Hosted CI run 47585355132 on `9d1e0e4`**: the test passed on ubuntu-24.04 and Windows, every job green.
- **Status:** Fixed (automated; Windows 11 and hosted ubuntu-24.04, JVM harness).

<a id="b-148"></a>
### B-148: Once in hosted CI, a wrong PIN by controller was not refused in time

- **Category:** Test reliability (cause not established) · **Priority:** Low · **Platforms:** seen on the hosted windows-2025 runner, JVM harness
- **How found:** hosted CI run 47590404990 on `8ddf857` (a documentation commit; the same code passed every job in run 47585355132 on `9d1e0e4`), UI shard 3 on windows-2025: `TypingWalkTest.aPinByEachInput` failed at line 194, "Timed out waiting for refused" (`ComposeTimeoutException`, 30,000 ms): by controller, after a mouse took over and gave the pad back, "2589" was chosen and Start pressed, and the gate's attempt count never reached 1. 173 tests in the shard, 1 failed.
- **Investigation:** the test alone, `--rerun-tasks`, 10 runs on the Windows 11 development machine (physical): **10 of 10 pass**. Not reproduced. Whether a key went unchosen, Start was not taken, or the check of the PIN did not finish in time is not known: the failure gives only the timed-out condition. No product or test change; the test is not loosened.
- **Status:** Not reproduced (one hosted occurrence); watched in later runs.

<a id="b-149"></a>
### B-149: Once in hosted CI, focus was not back on the card after a poster's page was left

- **Category:** Test reliability (cause not established) · **Priority:** Low · **Platforms:** seen on the hosted windows-2025 runner, JVM harness
- **How found:** hosted CI run 47616508514 on `2c14eeb` (documentation, a new test class and a shard assignment; no product code changed since run 47597930825 passed), UI shard 3 on windows-2025: `PageMotionTest.aPosterGoesWithTheViewerOnASlowMachine` failed at line 312, "back on the card it was opened from": after B from a film's page, 600 ms of the test clock later, the focused node was not the Heat card. The poster's own motion checks before it passed. 185 tests in the shard, 1 failed.
- **Investigation:** this case paces its frames with the wall clock (`Thread.sleep`, a slow machine's frames) while the focus check after B runs on the test clock, the mix B-044 describes; a loaded runner is a plausible difference, not a proven one. `PageMotionTest` alone, `--rerun`, 5 runs on the Windows 11 development machine (physical): **5 of 5 pass**. No product or test change; the test is not loosened.
- **Status:** Not reproduced (one hosted occurrence); watched in later runs.

<a id="b-150"></a>
### B-150: On Windows, Reflux's first window was taller than a small screen's work area, its title bar above the top edge

- **Category:** Desktop window (layout) · **Priority:** High (the window cannot be moved, resized or closed by its title bar until it is maximised; common laptop configurations are affected) · **Platforms:** Windows (seen); the code path is every system without Reflux's own Linux scale
- **How found:** the RC 1 Part 2 completion pass, 2026-12-06, `Reflux-QA-Windows-11` (VM, 1024 × 768, 100 %), the interactive fresh install of the fixed B-026 build: on its first start from the Start menu Reflux's window was "normal" with the rectangle -10,-34 to 1034,754 against a work area of 1024 × 720; the title bar, with its minimise, maximise and close buttons, was above the screen and the bottom under the taskbar. Win+Up maximised it correctly; the title bar's Restore put it back where it was. Window state from `GetWindowPlacement`, in `docs/verification/rc-1-part-2-windows-vm/logs/d2/window.txt`; screenshot `b150-first-window-title-bar-off-screen.png`.
- **Cause:** `scaledWindowSize` (desktop `Main.kt`) bounded the first window (1360 × 860) and the minimum (900 × 600) to nine tenths of the screen only when Reflux applies a Linux desktop's scale itself (B-063); otherwise it returned 1360 × 860 as it was. Where the work area is shorter than 860 (device-independent pixels), Windows cuts the window to the screen and the centring puts its title bar above the top edge. 1366 × 768 at 100 % (work area about 720) and 1920 × 1080 at 125 % (about 816) or 150 % (about 672) are all affected.
- **Fix:** the bound applies on every system: `windowSize(width, height, extra, screen)`, nine tenths of the work area (`maximumWindowBounds`) after any Linux scale.
- **Tests:** `WindowSizeTest` (desktop): the size asked for where there is room; within the work area at 1366 × 768 100 %, 1920 × 1080 125 % and 150 %, and the VM's 1024 × 768; Linux's scale applied then bounded. 3 of 3 pass; with the old Linux-only bound put back, `withoutAnyScaleOfReflux_sOwnTheWindowStillFitsTheWorkArea` fails ("1360.0.dp x 860.0.dp fits 1366.0.dp x 720.0.dp"), so the test sees the fault.
- **Verification (VM `Reflux-QA-Windows-11`, not physical; 2026-12-06):** the installer built with the fix (SHA-256 `a1632c209d4c47209a660c3888f55f01ae3e47bf000ab2815eb44e5a5e48804f`) installed after an uninstall that kept the data, exit 0. First start from the Start menu: at 1920 × 1080 and 150 %, 64,34 to 1216,639 in a work area of 1280 × 672 (before: -8,-32 to 1289,705); at 2560 × 1440 and 200 %, 64,34 to 1216,639 in 1280 × 672; at 1024 × 768 and 100 %, 51,36 to 973,684 in 1024 × 720 (before: -10,-34 to 1034,754). In each the title bar and its buttons are on the screen. The window was then resized by its corner with the pointer, maximised and restored by double-clicking its title bar, and kept its size across a live change from 150 % to 200 %. Evidence: [`logs/d2/window.txt`](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/logs/d2/window.txt), `b150-*.png`, `sc05-first-window-at-200.png`.
- **Status:** Fixed; verified in the VM. A physical Windows machine at 125 % or 150 % is Part 4's.

<a id="b-151"></a>
### B-151: The uninstaller asked for "Retry" where Windows 11's button says "Try again"

- **Category:** Installer (wording) · **Priority:** Low · **Platforms:** Windows 11 (the label of a Retry/Cancel message box)
- **How found:** the RC 1 Part 2 completion pass, 2026-12-06, `Reflux-QA-Windows-11` (VM): the uninstaller started while Reflux was open showed "Reflux is open. Close it, then choose Retry." over the buttons "Try again" and "Cancel" (`u01-uninstall-while-open-message.png`). Windows 11 labels `MB_RETRYCANCEL`'s first button "Try again"; earlier versions say "Retry".
- **Fix:** `install.iss`, `InitializeUninstall`: "Reflux is open. Close it, then try again.", which names no button and reads right under either label. The behaviour is unchanged: the uninstaller still refuses while Reflux is open, and Cancel, Esc or Alt+F4 leave everything in place (the interactive run's log: "User chose Cancel", "InitializeUninstall returned False; aborting").
- **Verification (2026-12-06, `Reflux-QA-Windows-11`, VM).** The qualification-only installer built from `7ea83b3` as 1.0.0-rc.1 (VERIFICATION.md, "RC 1 Part 2, D: the version-dependent installer checks"): with Reflux open, the packaged uninstaller showed "Reflux is open. Close it, then try again." over "Try again" and "Cancel" (`v-b151-box.png`). Try again while Reflux was still open asked again (the log: "User chose Retry", "Reflux is open", the box again); Cancel (and Esc) ended the uninstaller with everything in place ("InitializeUninstall returned False; aborting"; Reflux.exe, the Start menu entry and the registry entry unchanged); after Reflux was asked to close (`taskkill /pid`, no `/f`), Try again went on to "Remove Reflux from this PC?", then "Reflux was removed." naming `%LOCALAPPDATA%\Reflux`, which was kept (`library.db` present); the installation folder, the shortcut and the registry entry gone. Not seen on a physical machine (Part 4).
- **Status:** Fixed and verified (VM).

<a id="b-152"></a>
### B-152: On Windows above 100 %, a window can be dragged smaller than Reflux's minimum

- **Category:** Desktop window (layout) · **Priority:** Low (every page stays usable: the content scrolls) · **Platforms:** Windows at a scale above 100 % (seen at 150 % in the VM); Linux applies its own scale (B-063) and was not examined here
- **How found:** the RC 1 Part 2 completion pass, 2026-12-06, `Reflux-QA-Windows-11` (VM, 1920 × 1080, 150 %), the pointer resize for B-150: dragging the corner far inward stopped at 900 × 600 *physical* pixels, 600 × 400 at 150 %, where Reflux asks for a minimum of 900 × 600 (`window.minimumSize`, `Main.kt`). At that size the PIN gate's "Forgot PIN" was cut at the bottom; the wheel scrolled it into view (`b152-smallest-window-at-150-forgot-pin-cut.png`, `b152-page-scrolls-forgot-pin-reachable.png`).
- **Investigation:** giving the minimum in the screen's pixels (900 × 600 times the scale) was tried and rejected the same day: the first window was again too tall for the work area (-8,-32 to 1289,705 at 150 %) and the drag made the window larger, not smaller (`b152-attempt-scaled-minimum-oversized.png`, `logs/d2/b152-build.txt`, `window.txt`). The toolkit applies the minimum in its own units when it sizes the window and in physical pixels when Windows limits a drag, so no single value is right for both. The attempt was reverted and the B-150 build put back; nothing of it is in the source.
- **Status:** Open. The minimum enforced while dragging is the one asked for divided by the scale. A fix would have to answer Windows' `WM_GETMINMAXINFO` with the scaled size itself, without changing the size the toolkit gives the window; not attempted in this pass.

<a id="b-153"></a>
### B-153: Android: a controller's left stick moves focus twice a push, and races when held

- **Category:** Input (controller) · **Priority:** Medium (every controller user on a phone, tablet or television; nothing lost, but navigation overshoots) · **Platforms:** Android (phone, tablet, Android TV, Fire TV); the desktop reads its controllers itself and is not affected
- **How found:** the developer's report, 2026-12-07, with a GameSir G7 Pro on the Xiaomi Pad 7 (physical): the controller feels "overly sensitive" on Android, the tablet and televisions alike.
- **Investigation:** `MainActivity.dispatchGenericMotionEvent` consumed a joystick motion only when it carried a new direction (`StickDirections`), and passed every other motion on to the system. Android turns a joystick motion that nothing handles into directional key presses of its own (from the left stick and the hat), which Reflux then took as a controller's D-pad (`Input.gamepadButton`): the motion after a push, still deflected, became a second press, and while the stick was held the system repeated it at its own fast pace. Reflux's own reading also had one line (60 %) for pushing and letting go, so a stick resting near it could press again and again, and Reflux had no repeat of its own for a held stick, where the desktop repeats after 420 ms, then every 110 ms (`Gamepads`; INPUT_MODEL.md: "a held direction repeats").
- **Fix:** every joystick motion is consumed by Reflux, so the system makes no directional keys from it; `StickDirections` engages at 60 % and lets go below 35 %, and repeats a held direction after 420 ms, then every 110 ms, as the desktop does; the repeat stops when the stick is let go, the controller goes away, or the window loses the input.
- **Tests:** `StickDirectionsTest` (JVM, 5 cases: one press a push, no press again near the line, the other way at once, the repeat's pace and end, the hat, a diagonal). `StickOnDeviceTest` sends a held stick through the whole input pipeline (`UiAutomation`) and fails if any system directional key reaches the window.
- **Verification (2026-12-07, Xiaomi Pad 7, physical; the input injected, not a hand on a controller):** before the fix `StickOnDeviceTest` saw 21 system `DPAD_RIGHT` presses reach Reflux for a stick held 1.5 s, the first at once and then about 14 a second; after it, none, alone and in the full on-device suite ([VERIFICATION.md](verification/VERIFICATION.md#rc-1-part-2-the-xiaomi-pad-7-and-b-153-2026-12-07)). `StickDirectionsTest` 5 of 5. Not run on a television; not yet felt with a physical controller.
- **Regression (2026-12-07, the developer's walk on the Pad 7 with the GameSir G7 Pro):** after this fix, on a fresh installation opened by touch, the D-pad and the left stick moved nothing; A did nothing on Home; the shoulders, LT, the system keyboard and the player worked. B-153's fix took away the system's directional keys, which had been, by accident, what took the window out of Android's touch mode for the left stick; the cause itself is older and is [B-155](#b-155). The same five device tests: before B-153 (`7ea83b3`) 2 of 5 passed (the stick's two, through the system's keys), with B-153 (`0ebee43`) none, with B-155's fix 5 of 5.
- **Status:** Verified (physical). The developer's own check, 2026-12-07, with the GameSir G7 Pro on the Xiaomi Pad 7, the Phone (2a) and the Fire TV: a held stick repeats and stops when let go, at a comfortable pace ([VERIFICATION.md](verification/VERIFICATION.md#rc-1-part-2-the-developers-controller-check-and-the-closing-evidence-2026-12-07)); with the injected-input tests above. Closed.

<a id="b-154"></a>
### B-154: Windows: an older installer's warning has "Install anyway" as its default button

- **Category:** Installer · **Priority:** Low (the warning is clear and Cancel leaves everything as it was; silent installs refuse) · **Platforms:** Windows
- **How found:** RC 1 Part 2, the version-dependent installer checks, 2026-12-07, `Reflux-QA-Windows-11` (VM): Beta 3's published installer run over the local qualification build `1.0.0-rc.1` showed "This is an older Reflux. You have 1.0.0-rc.1; this is 0.9.0-beta.3…" with "Install anyway" focused, so Enter installs the older version, which may not open the newer one's library ([VERIFICATION.md](verification/VERIFICATION.md#rc-1-part-2-d-the-version-dependent-installer-checks-2026-12-06-to-07), `v14`). A silent install over a newer version is refused (exit 7) unless `/ALLOWDOWNGRADE`.
- **Fix (2026-12-07):** on the older-version welcome page only, Cancel is the default button and has focus, so Enter cancels; "Install anyway" is still there and must be chosen. Every other page keeps Next as the default. Silent installs are unchanged (refused with exit 7 unless `/ALLOWDOWNGRADE`). `pages.iss`, `CurPageChanged`; `WindowsInstallerScriptTest` guards it.
- **Status:** Fixed, **verified (Windows VM)** 2026-12-07 in `Reflux-QA-Windows-11` (a VM, not physical), over the local `1.0.0-rc.1` qualification build: the warning shows Cancel with the focus ring; Enter closed Setup and left 1.0.0-rc.1 byte for byte; Alt+I ("Install anyway") installed 0.9.0-beta.3, whose finish page keeps "Open Reflux" as its default; a silent run over 1.0.0-rc.1 exited 7 with nothing changed ([VERIFICATION.md](verification/VERIFICATION.md#rc-1-part-2-b-154-the-older-version-warnings-default-2026-12-07)). A physical Windows check is Part 4's.

<a id="b-155"></a>
### B-155: Android: after a touch, a controller's D-pad and stick move nothing, and a page's start is lost to the platform's focus

- **Category:** Input (controller, focus) · **Priority:** High (a controller cannot use the application on a phone or tablet once the screen was touched; a Part 2 blocker) · **Platforms:** Android phones and tablets (any controller whose D-pad is a hat, as most are, and every left stick); televisions are never in touch mode, but the second half (focus given back by the platform) applies to them too. The desktop is not affected.
- **How found:** the developer's walk, 2026-12-07, Xiaomi Pad 7 (physical) with a GameSir G7 Pro, the debug build of `0ebee43`, a fresh installation: the D-pad and stick did not navigate, A did nothing on Home, Y did not open the sidebar, Settings could not be walked; LB/RB, LT, Search's keyboard and the player worked.
- **Investigation:** traced on the tablet with `getevent`, `dumpsys input`, injected input and logged focus. The GameSir's D-pad is a hat (`ABS_HAT0X/Y`), so Android reports it, like the sticks, as joystick positions; its buttons are keys. A finger leaves the window in touch mode, where Compose makes nothing focusable that a finger presses (its clickables are focusable only outside touch mode), and Android leaves touch mode only for a directional *key* passing through the window. Reflux turns positions into directions itself, so nothing ever took the window out of touch mode: focus could not be placed or moved, and A, with nothing focused, chose nothing. The player worked because its controls act without focus; the shoulders, LT and the keyboard likewise. Before B-153 the left stick escaped by accident, through the directional keys the system made from the joystick motions Reflux left unhandled; the hat never did. A second, related cause, found on the way: outside touch mode, when the focused control goes (a page left), Compose clears the view's focus and Android gives it back to the first control it finds (stack trace: `View.clearFocus` → `rootViewRequestFocus` → `AndroidComposeView.requestFocus`): on "Add media" that was the page's Back button, from which Down went to the navigation; back on Home it was the navigation, so the item to come back to was not restored. The desktop leaves nothing focused there and the next press starts the page.
- **Fix:** every controller or remote signal asks Compose for its keyboard input mode (`AppState.keyboardInputMode`, installed by the root composable; on Android that takes the window out of touch mode). Focus the platform placed itself (on leaving touch mode, and whenever Android gives focus back; the shell reports it from a global focus listener) is treated as none (`FocusEntry.unchosen`): a frame later the page's own start, or the item to come back to, takes it, and if the page has none yet the next direction starts it. The empty Home's "Connect a server or share" and "Media sources" are now items to come back to.
- **Tests:** `ControllerNavigationOnDeviceTest` (5: after a touch, the D-pad gives focus, moves it, reaches a film, A opens it and B comes back to it; the left stick; Settings; A and Y; a held stick repeats and stops when let go). `FreshInstallControllerOnDeviceTest` (a cleared installation: the D-pad reaches both of Home's ways in, A opens the server form and the system's folder picker, B and Back come back to the item, LB/RB, Settings, LT). `ControllerInputModeTest` (JVM).
- **Follow-up (2026-12-07, the phone layout):** on a phone, the first focusable Android finds on leaving touch mode is the top bar's "Profile and settings", and A pressed then was handed to it: the platform's choice was taken for the viewer's (the tablet hid this, its first focusable being the rail's current destination, which is what A should show anyway). A on focus the platform placed now shows where the viewer is, as a first direction does (the page's start, or else the navigation's current destination) and chooses nothing; where focus already is the page's start (Search's field), A acts on it as before (the first version of this rule kept A from opening the Reflux keyboard on a television, caught by `PhaseTwoWalkOnDeviceTest` on `Reflux_TV`). Found on the `Reflux_Phone` emulator (`ControllerNavigationOnDeviceTest`, "A after a touch focused … Profile and settings"). Verified on the Phone (2a) (physical, injected input), the Fire TV (physical) and the tablet and television emulators ([VERIFICATION.md](verification/VERIFICATION.md#rc-1-part-2-the-phone-b-155s-follow-up-and-b-156-2026-12-07)).
- **Status:** Verified (physical). Injected input on the Pad 7, the Phone (2a) and the Fire TV, emulators, and the developer's own check with the GameSir on all three, 2026-12-07: from a touch, the controller takes focus and moves it ([VERIFICATION.md](verification/VERIFICATION.md#rc-1-part-2-the-developers-controller-check-and-the-closing-evidence-2026-12-07)). Closed.

## Beta 3 backlog (from Phase 3's closure, 2026-11-20)

Phase 3 is closed and Beta 2's fix scope is frozen (DECISIONS.md, 2026-11-20, "Phase 3 accepted and formally closed"). Every bug, UX issue, request or improvement found from now on is entered here, and in its own entry with the next free number, for **Beta 3 or a later release**, unless the owner explicitly authorises it as a critical Beta 2 blocker.

| Item | What | Status |
| --- | --- | --- |
| [B-074](#b-074) | Two `SourcesUiTest` cases time out under the full run (seen on hosted Linux 2026-11-24) | Fixed in source (a proven cause, `a67b5af`); not seen since. This row said "Investigating" until the final audit of 2026-12-02 brought it into line with the entry |
| [B-061](#b-061) | A Skia crash after a Direct3D failure (Windows, the owner's build) | Investigating; a Beta 3 candidate (the owner places it) |
| [B-044](#b-044) | Test intermittents mixing the test and wall clocks | Fixed (player controls; hosted suite green); loaded runs pending |
| [B-056](#b-056) | Blank on closing the mini-player | Deferred by the owner (a later beta) |
| [B-081](#b-081) | `FirstRunTest` once found the first folder empty (window test, Linux CI) | Not Reproduced (Phase 1) |
| [B-088](#b-088) | Android: a film in a small box with black on all four sides | Blocked (no device in the CachyOS audit) |
| [B-089](#b-089) | Two phone-layout UI tests depend on the machine's default font | Fixed in source; a Linux run pending |
| [B-090](#b-090) | After the dock's Stop, Back on the details page did not return Home (window test; baseline too) | Fixed in source, from the dock (Windows measured); B-113 is its neighbour |
| [B-091](#b-091) | A controller's Start no longer closed Quick View (regression on `cachyos-final-audit`) | Fixed on the branch (automated) |
| [B-092](#b-092) | Linux player window tests failed on the shaped-window fallback: a film shorter than its walk, and a walk that clicked before the dock had moved | Fixed on the branch (tests; and the fallback surface's one-frame lag) |
| [B-093](#b-093) | Pad 7: the Search walk's tap on a suggestion did not fill the query (baseline too) | Fixed on the branch (test; physical Pad 7) |
| [B-094](#b-094) | Fire TV: playback from a chosen path intermittently does not start in `TelevisionOnDeviceTest` | Open (unattributed) |
| [B-095](#b-095) | Phone and tablet emulators: device walks fail on the baseline as on the branch | Fixed (test; walked again 2026-12-01) |
| [B-096](#b-096) | Android: with the system keyboard up, accessibility places Search's index about 200 px below where it is drawn | Not Reproduced on emulators; Pad 7 pending |
| [B-097](#b-097) | `PlannedPlaybackWindowTest` named a film that has left the live test server | Fixed on the branch (test; Windows, live server) |
| [B-098](#b-098) | The website's link check failed CI because GitHub's runners cannot connect to gnu.org | Resolved by the owner's decision: gnu.org not asked from CI, every other link still checked |
| [B-099](#b-099) | Linux integrated player: a replaced OpenGL context freed libmpv's objects in the new one and lost the picture | Fixed on the branch (physical Linux) |
| [B-100](#b-100) | Linux fallback player: the mini-player's video has square corners | Fixed (container and VM; physical pending) |
| [B-101](#b-101) | Once, a closed Reflux stayed running without a window | Open (unattributed; not reproduced) |
| [B-102](#b-102) | Linux: no logo on the dock or in the file manager until `install-desktop-entry` had run | Fixed on the branch (Reflux keeps its own entry; the owner's choice) |
| [B-103](#b-103) | Linux: launching Reflux again opens a second Reflux | Fixed; Windows seen; Linux pending; review M1, M2 open |
| [B-104](#b-104) | Linux integrated player: `vaapi-copy` opens the first render node (the NVIDIA GPU on the Ubuntu laptop), so decoding wakes NVIDIA | Fixed in source (automated; hybrid laptop pending) |
| [B-105](#b-105) | `LocalFolderSourceTest` waited a fixed 300 ms for the folder watcher (Windows CI test race) | Fixed (test only; hosted CI passed on `54c21a4`) |
| [B-106](#b-106) | `AppState`'s start-up coroutines can touch members not yet initialised; seen as `VisualSystemTest`'s `UncaughtExceptionsBeforeTest` | Fixed (2026-11-30) |
| [B-107](#b-107) | `SilentSourceTest` failed once in CI's window tests | Open (intermittent; not reproduced) |
| [B-108](#b-108) | Linux: with the sound server away, libmpv can take the card through `sndio` (VM) | Investigating |
| [B-109](#b-109) | With Quick View opened by the mouse and nothing focused, a controller's first move can go behind it | Fixed in source (automated) |
| [B-110](#b-110) | `FirstRunTest` fails where online lookups find its films (window test) | Fixed (test) |
| [B-111](#b-111) | Very large text with a controller: the keyboard's "Shift" and "&123" are cut | Fixed in source (automated) |
| [B-112](#b-112) | Keys typed in the toolkit's folder chooser are also Reflux's shortcuts (Linux fallback) | Fixed; Windows and Xvfb seen |
| [B-113](#b-113) | A full player's surface is over the page for a moment at its end | Fixed in source (Windows measured) |
| [B-114](#b-114) | Two window tests need more than 1280 × 800 | Fixed (test) |
| [B-115](#b-115) | With Quick View open the mini-player's picture stays over it | Fixed in source (automated) |
| [B-116](#b-116) | A scripted controller's press is shorter than a starved machine's look (window test) | Fixed (test); loaded runs pending |
| [B-117](#b-117) | Group B's device walk does not wait for its keys, and takes the Pad 7's rail for a sidebar | Fixed (test); Pad 7 substituted by an emulator |
| [B-118](#b-118) | A window test expects a window on a screen too small for it | Fixed (test) |
| [B-119](#b-119) | On a television, Back that closes Quick View puts focus on the navigation | Fixed |
| [B-120](#b-120) | A mini-player test expects the engine closed at once | Fixed (test) |
| [B-121](#b-121) | A window test cannot minimise its window with this PC's present displays | Open (environment) |
| [B-122](#b-122) | The website's external link check fails when github.com answers 503 to automated requests | Open (external) |
| [B-123](#b-123) | On `main`, a UI shard cannot resolve SQLDelight's plugin after restoring its cached Gradle state | Open (investigating; CI only) |
| [B-084](#b-084) | Hyprland: the player as two windows (video without controls, controls on a blank panel) | Fixed on the branch: the integrated renderer, the shaped window its fallback (physical Linux, one machine); the owner's acceptance and release placement pending; validated on Ubuntu 26.04.1 (physical, GNOME, 2026-11-26) |
| [F-P1](#f-p1-and-f-p2) | A controller's Start (≡) shrinks the sidebar to its icons; Reflux's name toggles it (with B-091, which exists only because of it) | Fixed on the branch; **Beta 3** by the closure's recommendation (the owner places it); still on `cachyos-final-audit`, to be separated |
| [B-085](#b-085) | The compact keyboard and its LS (Shift) / LT (&123) shortcuts | Fixed on the branch; **Beta 3** by recommendation; to be separated |
| [B-086](#b-086) | The smaller PIN pad | Fixed on the branch; **Beta 3** by recommendation, with B-085 (one file's layout); to be separated |
| [B-080](#b-080) | A live-server test's remux case can be unconfirmed (local only) | Fixed (test; live server) |
| [B-079](#b-079) | The Linux CI job no longer fits its 60-minute limit | Fixed: Linux's limit 75 min (the owner's decision); parallel JVMs tried and reverted; the UI tests in jobs of their own (2026-11-30) |
| [B-078](#b-078) | Three real-window tests expected the interface before Phase 2 (tests only) | Fixed before Beta 2's release |
| [B-077](#b-077) | `MpvEngineTest`'s credentials-log test can race its log thread (test only) | Fixed (test) |
| [B-076](#b-076) | A remote's Right lost on Downloads just after the list changes (CI, Linux) | Fixed before Beta 2's release (the owner's scoped fix) |
| [B-075](#b-075) | Store "What's new" included category headings (release tooling) | Fixed in Phase 4 |
| [F-003](#f-003) | Video-synchronised haptics | Deferred: a future version, **no release assigned**; needs its own research, hardware validation, design and plan first |

### Review-branch work and its release placement (2026-11-25)

Everything from the CachyOS and Windows audits is on `cachyos-final-audit` and `beta-3` (code `406382b` on both, every hosted CI job green; `cachyos-final-audit` at the closure's `5de9fae`, `beta-3` with later documentation-only commits), **not on `main`** and in no released build. The ledger's "Closure" is the authority for the recommendations and the separation recipe; this table only says, per item, where it is meant to go. Nothing here is decided until the owner decides it.

| Item | Kind | Meant for | Decided by the owner? |
| --- | --- | --- | --- |
| B-082 Quick View, B-087 hints while typing | Bug fixes | The current release (stays on `cachyos-final-audit`) | Recommended; the merge is the owner's |
| B-083 window class, `bin/install-desktop-entry`; B-102 Reflux keeps its own entry | Bug fix and features (Linux only) | The next Linux release that ships an archive, the two together or neither | **Open** |
| B-084 / CACHY-011 integrated renderer (with B-092's production change, B-099) | Architectural (Linux only) | Recommended for the Linux beta | **Open** |
| B-092, B-093, B-097 test fixes; B-098 CI link check | Tests and CI | Wherever the code they test goes | Follows the above |
| F-P1 sidebar shrink, with B-091 | Feature | **Beta 3** | Recommended; separation pending |
| B-085 compact keyboard and LS/LT; B-086 PIN pad | Redesigns | **Beta 3** | Recommended; separation pending |

**The separation** (taking F-P1 with B-091, B-085 and B-086 out of `cachyos-final-audit`, leaving them on `beta-3`) is not done: it needs hand edits across shared files and the full suites, window tests, device walks and hosted CI. Its recipe and the files it touches: the ledger, "Closure", with the corrections of "Windows repository audit (2026-11-25)" below it.

### Entering Beta 2 testing findings

The next phase is systematic Beta 2 testing (after Ubuntu is set up and its major playback blockers fixed). Each finding:

- takes the next free ID, which the [current status](#current-status) names (it was B-118 when this was written; F-006 onward only for a feature, once the owner numbers it);
- gets its own entry under "Newly discovered issues" with an `<a id="b-nnn">` anchor (CI's link check fails without one), the fields the entries above use (Category, Priority, Platforms, Components, How found, Phase, Status, Last updated), and **the build it was seen on** (`0.9.0-beta.2` as released, or a branch and commit) and **the device or environment**, physical, emulator or VM said plainly;
- says whether it reproduces on `1d65dcf` (Beta 2 as released) before it is called a regression of anything newer;
- goes to this backlog for Beta 3 unless the owner authorises it as a critical Beta 2 blocker (the freeze; BETA.md, "Beta operations", for the triage levels);
- is linked from BETA.md's known issues if testers can meet it.

## Regression tracking

Every regression found, and every recurring failure watched, with the run that found it. A regression introduced by a Beta 2 change gets a new B-number in the section above and a row here.

| Date | What | Found by | Caused by Beta 2 work? | State |
| --- | --- | --- | --- | --- |
| 2026-11-18 | Phone Search: the scanning dot over the Search field | `ActivityIndicatorLayoutTest`'s first run | No: a second instance of B-005 | Fixed with B-005 |
| 2026-11-19 | Linux hint named `libmpv2` for Ubuntu 22.04-based derivatives | Writing the website's Mint tab | **Yes**: workstream 12's new hint, before commit | [B-043](#b-043), fixed before commit |
| 2026-11-18 | `JellyfinSourceTest` expected file-name versions to be editions | B-024's change | No: the test asserted the defect | Test corrected |
| 2026-11-19 | `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` failed in the GPL branch's full check | `./gradlew check --continue` | No (known intermittent, M12 backlog; the change touched no pointer or player code) | 3 isolated reruns 18/18; open in M12's backlog |
| 2026-11-19 | `AboutWindowTest` fails | GPL transition checks | No (fails on unmodified HEAD) | [B-045](#b-045) |
| 2026-11-19 | `AccessibilityTest.withoutAScreenReaderTheyStillGo` timed out | Forced full check on `0a0396f` | Not shown (file and player untouched by the commits) | [B-044](#b-044); 3/3 alone |

**Full-check history for Beta 2:** Phase 1 tree (uncommitted, before the license change): `./gradlew check --continue` BUILD SUCCESSFUL, 1,496 tests, 0 failures, 24 skipped. GPL branch: 1,496 tests, 1 failure (`PointerTest`, known). Committed tree `0a0396f`, forced (`--rerun-tasks`): BUILD FAILED in 10 min 53 s, 1,496 tests, 1 failure (B-044), 0 errors, 24 skipped. Hosted CI has not run on any of it (nothing pushed).

## Verification and evidence summary

Per fixed or investigated issue, by kind of verification. ✓ done · ✗ required and not done · — not required by the matrix · ◐ partial.

| Issue | Automated tests | Emulator | Physical device | Desktop/OS (VM, container) | Regression (full check) | Owner acceptance |
| --- | --- | --- | --- | --- | --- | --- |
| B-001 | ✓ (instrumented) | ✓ Google TV (server case too) | ✓ Pad 7, Phone 2a (with a server source), Fire TV | — | ✓ | Pending |
| B-003 | ✓ 15 new | — | ✗ live two-address server, device walk | — | ✓ | Pending |
| B-005 | ✓ layout, 5 sizes; on-device walk | ✓ Google TV | ✓ Phone 2a, Pad 7; ✗ Fire TV | — | ✓ | Pending |
| B-006 | ✓ fixture (JVM) | — | ✗ Android fixture | — | ✓ | Pending |
| B-018 | ✓ 9 new | — | ✗ walk of the reported case | ✓ Windows JVM | ✓ | Pending |
| B-022 | measurement | — | ✓ Windows timing (one machine) | — | — | Pending |
| B-024 | ✓ | — | ✗ Windows walk | ✓ Windows JVM | ✓ | Pending |
| B-026 | measurement (19 closes; 5 during playback) | — | ✓ owner's Windows machine (not reproduced) | — | — | Pending |
| B-031 | ✓ | — | ✗ physical Linux desktop | ✓ Ubuntu 26.04 VM desktop session (before and after, `en_US` and `de_DE`); WSL2 VM; Ubuntu 22.04/24.04, Debian 12, Fedora 41, Arch containers | ✓ | Pending |
| B-033 | ✓; on-device walk | ✓ Google TV | ✓ Phone 2a, Pad 7 | ✓ Windows JVM | ✓ | Pending |
| B-041 | measurement | ✓ Google TV cold start | ◐ Windows; Phone 2a, Pad 7 (cold start, memory, Home frames); Fire TV cold start | ◐ Linux in a VM (start, memory, close) | — | Pending |
| B-043 | ✓ | — | — | ◐ base packages in containers; Mint not run | ✓ | Pending |
| F-004 | ✓ 6 | — | — (nothing sent) | — | ✓ | Pending |
| B-025, B-008, B-007, B-013 | ✓ HomeFocusTest, InteractionContractTest, existing suites | ◐ Google TV (Search, keyboard) | ✗ controller walks (Windows, Fire TV) | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| B-019 to B-021, B-023, B-011, B-004 | ✓ | ✓ Google TV (remote, Reflux keyboard) | ✗ physical controller; Fire TV | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| B-039, B-012 | ✓ | — | ✗ physical controllers | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| F-001, F-002 | ✓ HapticsTest + source scan | — | ✗ felt on device / controller | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| B-034 to B-037, B-010 | ✓ | ✓ tablet emulator; Google TV (empty state) | ✓ Phone 2a; ✗ Pad 7 (PIN) | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| B-009, B-032, B-015 | ✓ CardLayoutTest | — | ✗ Windows look with the owner's library | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| B-002 | — | — | ✗ (stopped; owner session) | — | — | Pending |
| B-046, B-048 | ✓ | ✓ tablet emulator | ✓ Phone 2a | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| B-047 | ✓ | — | ✓ Phone 2a (arc seen); owner to confirm | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |
| B-049, Forgot PIN | ✓ ProfilesTest, ProfileSecurityTest | — | ✓ Phone 2a (system prompt opened, cancelled, nothing changed) | — | ✓ full check, 1,537 tests, 0 failures (after a lint fix) | Pending |

Machines (CLAUDE.md, "Testing environment"): Windows 11 development machine (physical); Xiaomi Pad 7, Nothing Phone (2a), Fire TV Stick 4K Plus (physical); Google TV emulator; WSL2 Ubuntu 24.04 (VM); Docker containers; the **Ubuntu 26.04 VirtualBox VM** (`Reflux-QA-Ubuntu-26.04`, created 2026-11-19: 4 vCPU, 8 GB, 60 GB, VMSVGA with 3D, 128 MB video memory; GNOME on Wayland; used for B-031's desktop walk and B-041's Linux baseline). Full runs: VERIFICATION.md, "Phase 1", "Open-source transition", "Website documentation portal…", and "Beta bug tracker and register reconciliation".

## Change history

| Date | Change | By |
| --- | --- | --- |
| 2026-11-19 | Tracker created from the owner's master tracker prompt, BETA-2.md's register, PHASE-1-PLAN.md, VERIFICATION.md, DECISIONS.md and the code at `0a0396f`. All of B-001 to B-042 and F-001 to F-005 entered once, with both source texts. Statuses moved to the tracker's eight words. **B-001** recorded as Fixed (BETA-2.md had "Verified on physical device"; its "different source types" criterion is not met). **B-042** shown as pending owner approval (BETA-2.md had listed it in Phase 2). **B-026** Not Reproduced. New issues **B-043** (Linux hint), **B-044** (`AccessibilityTest` timeout), **B-045** (`AboutWindowTest`). F-P1 and F-P2 kept. The per-issue text in BETA-2.md moved here; BETA-2.md keeps phases, order, exit criteria and the gate. | the developer, for the owner's review |
| 2026-11-19 | **Phase 1 closeout walks.** B-001 → Verified (server-source case on Phone 2a and Pad 7, and on the Google TV emulator); B-033 → Verified (reported case walked on Phone 2a and Pad 7, and the emulator); B-005 walked on phone, tablet and TV emulator (Fire TV pending, stays Fixed); B-031 walked in the Ubuntu 26.04 VM's desktop session, before (beta.1 reproduces) and after, under `en_US` and `de_DE` (physical pending, stays Fixed); B-026 closed during playback 5 times, clean (Not Reproduced); B-041 baseline recorded on all six platforms (Linux VM; Android memory and Home frame pacing); B-044 passed in the next full check. Counts: 35 Not Started, 3 Investigating, 1 In Progress, 5 Fixed, 2 Verified, 1 Not Reproduced. | the developer |
| 2026-11-19 | **Phase 2 implemented** (the owner's Phase 2 brief; PHASE-2-PLAN.md; code commit `77b994c`).
- **New entries:** B-046 to B-049 (the brief's B-043 to B-046, renumbered because those IDs were taken) and F-P3 (Media Quick View, Phase 3, with X reserved).
- **Fixed:** B-004, B-007 to B-013, B-019 to B-021, B-023, B-025, B-032, B-034 to B-037, B-039, B-046 to B-049, F-001, F-002.
- **Not Reproduced:** B-015.
- **Investigating:** B-002 (reproduction stopped; the owner was using the machine).
- **Forgot PIN** decided and implemented. **F-004** provider evaluated (Aptabase, not integrated).
- **Counts:** 12 Not Started, 4 Investigating, 1 In Progress, 26 Fixed, 2 Verified, 2 Not Reproduced (47 original). | the developer |
| 2026-11-19 | Consistency check (throwaway script): 51 entries, one anchor each, no duplicates; every link and anchor in the tracker, BETA-2.md, CLAUDE.md, ROADMAP.md, DECISIONS.md, PHASE-1-PLAN.md and VERIFICATION.md resolves; every entry's status is one of the eight; the phase overview matches the entries; counts 35 Not Started, 3 Investigating, 1 In Progress, 7 Fixed, 1 Not Reproduced (47). 0 problems. | the developer |
| 2026-11-20 | **Phase 3 implemented** (the owner's Phase 3 work order; commits `dcef9fb`, `b2af2b7` and the closing commit; VERIFICATION.md, "Phase 3").
- **Fixed:** B-014, B-016, B-017, B-028, B-029, B-030, B-042 (believed fixed, it was not; reproduced first), B-045, F-P3, F-P4.
- **New:** B-061 (a Skia crash in the owner's build: Investigating) and B-062 (TV start focus: Fixed).
- **Investigating:** B-022 (measured with a breakdown), F-003 (feasibility shown, not shipped).
- **Checkpoints:** B-041 and F-004 second checkpoints recorded.
- **V1.1 candidates (the work order):** B-027, B-038, B-040 researched (V1.1-LIBRARY-RESEARCH.md), not implemented.
- **B-044:** cause found (mixed virtual and wall clocks), not changed. | the developer |
| 2026-11-20 | **Phase 3 final validation** (the owner's physical controller and mouse walk on Windows, and the owner's steers on Linux scaling and Steam).
- **B-042 Verified (physical):** with a mouse resting over one card and a controller moving, only the controller's card lifts; the owner likes it, and it is unchanged.
- **New and Fixed:** B-063 (Linux scale), B-064 (keyboard following the mouse), B-065 (Tab and the key glyphs), B-066 (profile management), B-067 (player hints and LT), B-068 (the mini-player back to the full player), B-069 (Quick View look; the Trickplay hint), B-070 (Steam artwork).
- **F-003:** Deferred by the owner as a future feature.
- **A stale on-device test:** the Phase 2 Fire TV walk still said "X does nothing" (Quick View since F-P3); updated. | the developer |
| 2026-11-20 | **The owner's manual test of the final build:** B-071 (hidden hints left a dot), B-072 (Right from the sidebar into Home, an old issue never recorded), B-073 (row arrows with a controller): found, reproduced in tests, and fixed. | the developer |
- **Owner-verified (2026-11-20):** the owner tested the rebuilt application on Windows by hand and confirmed the fix ("all fixed"). Closed with Phase 3.
| 2026-11-20 | **Phase 3 accepted and formally closed by the owner.**
- **Owner-verified and closed:** B-071, B-072, B-073 (the owner's manual test of the rebuilt app).
- **Reconciled with the evidence:** B-016, B-017, B-029, B-030 and F-P3 are Verified (physical walks, the owner's among them, which still read "pending"); B-041 is Fixed (both checkpoints); the Phase 3 final-validation fixes are recorded as in the accepted build.
- **Carried open:** B-022, B-044, B-061, F-004 and the deferred items.
- **New:** B-074, the two timing-sensitive `SourcesUiTest` cases, for Beta 3.
- **Freeze:** a Beta 3 backlog section opened. New findings go there unless the owner authorises a critical Beta 2 blocker.
- **Counts:** 82 entries: 11 Verified, 56 Fixed, 5 Investigating, 1 In Progress, 2 Deferred, 5 Not Started, 2 Not Reproduced. | the developer, for the owner |
| 2026-11-24 | **The owner's CachyOS final audit** (the owner's brief authorised these fixes inside Beta 2's freeze; DECISIONS.md, 2026-11-24; [the ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md)).
- **New and Fixed:** B-082 (Quick View on a long show), B-083 (Linux window class and desktop entry), B-085 (a compact keyboard, Xbox-style shortcuts), B-086 (the PIN pad), B-087 (page hints under the keyboard).
- **New, Fixed in part:** B-084 (Hyprland: blur and opacity over the picture, mitigated by a rule the new class allows; the workspace move a known limitation).
- **New, Blocked:** B-088 (Android: a small box with black all round; no device in the session).
- **New, Open:** B-089 (two phone-layout UI tests depend on the machine's default font; pre-existing, fail identically on the baseline); B-090 (after the dock's Stop, Back did not return Home in a window test; reproduced on the baseline).
- **F-P1:** Not Started → Fixed, as the owner specified it (Start shrinks the sidebar). | the developer, for the owner |
| 2026-11-24 | **The owner rejected the CachyOS audit; B-084 reopened and fixed** (DECISIONS.md, 2026-11-24 later).
- **B-084:** the real cause was measured on the owner's desktop (windows without alpha on that XWayland); the window-rule mitigation is withdrawn; on Linux the player is now one window, the video surface shaped around the controls beneath it. Fixed in part → Fixed; the owner's check pending.
- **F-P1:** corrected as the owner asked: Reflux's name at the head of the sidebar is its toggle; the button at the foot is gone; Y never shrinks it. | the developer, for the owner |
| 2026-11-24 | **The Windows acceptance audit of `cachyos-final-audit`** (recorded here on 2026-11-25; the entries were written at the time).
- **New and Fixed on the branch:** B-091 (a regression of F-P1), B-093 and B-097 (test fixes).
- **New, Open:** B-092 (then: Linux fallback window tests), B-094 (Fire TV, unattributed), B-095 (emulator data, pre-existing), B-096 (Android accessibility, pre-existing).
- **New, then Resolved:** B-098 (gnu.org from CI; the owner's option 3). | For the owner's review |
| 2026-11-25 | **The owner's final CachyOS session** (recorded here on 2026-11-25).
- **B-092 → Fixed** (two test-synchronisation causes; a production lag fixed separately; negative control); hosted CI green on `99fff18`'s Linux check and on every job of `406382b`.
- **New and Fixed on the branch:** B-099 (context replacement), B-102 (Reflux keeps its own Linux desktop entry: the owner's choice, reversing a decision of 2026-11-24).
- **New, Open:** B-100 (fallback square corners, pre-existing), B-101 (not reproduced), B-103 (the owner's decision).
- **B-077:** seen again on `406382b`. **Closure:** `beta-3` created; the Beta 3 separation deferred (the ledger, "Closure"). | For the owner's review |
| 2026-11-25 | **Windows repository audit before Ubuntu** (documentation only, no code, no runs).
- **Reconciled:** B-083 (the dock pin done in the final session), B-084 (the corners checked on the real desktop; acceptance and placement still open), B-092 (hosted CI recorded in its status), B-099 (verification limits written down), B-089 (a lead: the CachyOS runs did not use CI's pinned test font; status unchanged until a run). Header, executive summary and this history brought up to B-103 (111 entries).
- **Added:** the Beta 3 backlog rows for F-P1, B-085, B-086; [the review-branch work's placement](#review-branch-work-and-its-release-placement-2026-11-25); [how Beta 2 testing findings are entered](#entering-beta-2-testing-findings) (next free ID B-104). | For the owner's review |
| 2026-11-26 | **The Beta 3 integration** ([BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)): `cachyos-final-audit`'s Ubuntu validation (`76b526a`: B-104 and the Ubuntu bullets on B-077, B-084, B-089, B-092, B-099, B-101 to B-103) merged into `beta-3`, both branches' bullets kept; B-084's backlog row says it was validated on Ubuntu.
- **New and Fixed (test only):** B-105 (the Windows CI failure of run 45785524870: a test race, reproduced under load, fixed with a handshake, negative control).
- Next free ID **B-106**. | For the owner's review |
| 2026-11-26 | **After the documentation reorganisation's push (`b823a74`).** B-077 seen a fourth time on hosted Linux (CI 45829860032); still Open. The release rehearsal's libmpv source-bundle failure and its correction are not a tracker issue: a documentation change's mistake, recorded in the reorganisation report and VERIFICATION.md. | For the owner's review |
| 2026-11-26 | **The CI performance work** ([CI-PERFORMANCE-AUDIT.md](engineering/CI-PERFORMANCE-AUDIT.md)). New, Investigating: B-106 (the `VisualSystemTest` failure of CI 45853439508; cause reproduced, fix proposed, not implemented). B-079 points to it. Next free ID **B-107**. | For the owner's review |
| 2026-11-27 | **The attribution cleanup and the testing handoff.** New, Open: B-107 (`SilentSourceTest`, intermittent; CI 45897629306 attempt 1 failed, attempt 2 passed; 20 of 20 locally). Next free ID **B-108**. Commit hashes in this tracker are those before the cleanup: [COMMIT-MAP-2026-11-27.md](history/verification/COMMIT-MAP-2026-11-27.md). | For the owner's review |
| 2026-11-29 | **The Beta 3 programme** (no status changed). The owner's personal issues B2-001 to B2-019 have [a register of their own](history/BETA-3.md#personal-issues); which of this tracker's entries each phase works on is [the cross-reference](history/BETA-3.md#the-programme). The testing freeze was lifted (DECISIONS.md, 2026-11-29). Next free ID **B-108**. | For the owner's review |
| 2026-11-29 | **Beta 3 Phase 1 (Group A).** B-080 and B-100 Fixed, B-104 Fixed in source, B-081 Not Reproduced; B-003, B-061, B-084, B-088, B-094, B-099 have notes, their statuses unchanged. New, Investigating: B-108 (116 entries). Next free ID **B-109**. | For the owner's review |
| 2026-11-30 | **Beta 3 Phase 1 completed and Phase 2 begun** (no tracker status changed). B-108's title corrected. The phone emulator's `searchKeepsItsNavigation...` walk (listed under B-095, whose phone part B-093 fixed) fails again, "the bar steps aside for the keyboard": 4 of 5 on `72bc3dd`, 6 of 6 on `6b3629b`; cause not known, whether it is B-095 not known. The owner's three additions took **F-006** (rumble off by default), **F-007** (menu sounds) and **F-008** (motion): DECISIONS.md, 2026-11-30. B-090 and B-096 not worked. **B-109** entered (Quick View and focus behind it). Next free IDs: **B-110**, **F-009**. | For the owner's review |
| 2026-12-01 | **Beta 3 Phase 2 finalised.** B-090 Fixed in source from the dock (cause proven on Windows); B-110 Fixed (test). New, Open: B-111, B-112, B-113, B-114. Next free ID: B-115 | The Phase 2 finalisation |
| 2026-12-01 | **Beta 3 Phase 3** (the owner's mandate). B-109, B-111, B-112, B-113, B-114 fixed; B-074 a proven cause fixed; B-103's M1, M2 and Lows fixed; B-107 not reproduced in 54 runs. New: B-115, B-116, B-117. Next free ID: B-118 | Phase 3 |
| 2026-12-02 | **Beta 3 released** (the owner's word, 2026-12-02). New, Open (external): B-122 (the website's link check and github.com's 503s, CI 46845294139). B-121 unchanged. Next free ID: **B-123** | The Beta 3 release |
| 2026-12-02 | **Beta 3 observation.** B-123 resolved operationally (cache cleared, `main` green). New: **B-124** (Maven Central's 429 in the rehearsal of `cd18f0a`), closed by the owner the same day as transient and external. B-061 still open, no new evidence. Next free ID: **B-125** | Observation |
| 2026-12-02 | **Beta 3 qualification, the standing mandate.** No status changed. B-061: Skiko's crash path read at the source (probable mechanism: a removed Direct3D device torn down without abandoning the Skia context; 0.157.0 keeps the same teardown). Second emulator upgrade run (register 7A). Next free ID: **B-125** | Qualification |
| 2026-12-02 | **Beta 3 qualification, the continuation mandate.** No status changed and no issue closed (none had its acceptance demonstrably met). Disposition summary and verdict (INCONCLUSIVE): [BETA-3.md](history/BETA-3.md#qualification-decision). B-061's upstream report drafted, not submitted. Next free ID: **B-125** | Qualification |
| 2026-12-02 | **Beta 3 qualified for beta distribution** (the developer). No issue's status changed; the 19 personal issues and B-061 keep their states. RC 1 planning: [RC1-REHEARSAL.md](history/RC1-REHEARSAL.md). Next free ID: **B-125** | Beta 3 closure |
| 2026-12-02 | **The final audit of Beta 3** ([report](history/BETA-3.md#final-audit)). No status changed by new evidence except F-007 and F-008 (the owner's acceptance). B-074's backlog row brought into line with its entry (Fixed in source). New, Open: **B-123** (CI 46859162393 on `main`: a UI shard cannot resolve a Gradle plugin after a cache restore, 2 of 2; no test ran; CI only). Next free ID: **B-124** | The final audit |
| 2026-12-03 | **Documentation consolidation.** Added the current status, the index of B2-001 to B2-019 (the register archived to `docs/history/beta-3/`, IDs and dispositions unchanged) and the open decisions carried from the Beta 3 programme's status page. No issue's status changed; no ID added. Before this, the header's "Last updated" read: 2026-11-26: the Beta 3 integration of the Ubuntu validation ([BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)), and the Ubuntu validation itself (B-104; Ubuntu results on B-077, B-084, B-089, B-092, B-099, B-101 to B-103; [BETA-3.md](history/BETA-3.md#linux-cachyos-and-ubuntu)). Before that, 2026-11-25: the Windows repository audit before the move to Ubuntu (statuses reconciled with the final CachyOS session; [the review-branch work's release placement](#review-branch-work-and-its-release-placement-2026-11-25); [how Beta 2 testing findings are entered](#entering-beta-2-testing-findings)). Before that, 2026-11-24 and 25, the CachyOS final audit, the Windows acceptance audit and the owner's final CachyOS session (B-082 to B-103, F-P1; [their ledger](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md)). Before that, 2026-11-20, Phase 3 implementation (branch `open-source-gpl`; Phase 3's commits from `dcef9fb`). Phase 3's summary and walks: VERIFICATION.md, "Phase 3". | the developer |
| 2026-12-04 | **Roadmap reorganisation** (documentation only). RC 1 is planned in two parts ([Part 1](history/RC1-REHEARSAL.md#part-1-bug-and-finding-consolidation): this tracker's reconciliation and the V1.0 blocker list; [Part 2](history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life): UX, the Ubuntu `.deb`, UI qualification). The RC 1 plan, the B-061 upstream draft and the V1.1 research moved to `docs/roadmap/` and their links here were updated. F-005 stays unassigned (no longer suggested for V1.5; a research candidate). No issue's status changed; no ID added. Next free ID: **B-125** | the developer |
| 2026-12-04 | **Roadmap decisions** (documentation only). RC 1's fix-only freeze after Part 2; V1.5 Exploring; the TV mini-player an unassigned research candidate; the player's Info out of the ordinary menus ([DECISIONS.md](decisions/DECISIONS.md)). B-061's options unchanged; a recommendation, not a decision, is in [RC 1, "Release-gate questions"](history/RC1-REHEARSAL.md#b-061). No issue's status changed; no ID added. Next free ID: **B-125** | the developer |
| 2026-12-04 | **Release-gate decisions** (documentation only). B-061: option A, a known issue and not a V1.0 blocker; diagnostics and upstream filing deferred; OD-16 settled. Ubuntu 26.04 the `.deb`'s first target; no `.rpm` in RC 1; G-WIN's eligibility check in RC 1, G-WIN open; V1.0 criteria 7 and 12 kept as written ([RC 1](history/RC1-REHEARSAL.md#release-gate-decisions)). B-061's status unchanged (Investigating); no ID added. Next free ID: **B-125** | the developer |
| 2026-12-04 | **RC 1 Part 1** ([reconciliation](#rc-1-part-1-reconciliation-2026-12-04)). Every entry B-001 to B-124, F-001 to F-006, F-P1 to F-P4 and B2-001 to B2-019 dispositioned; A-01 to A-12 resolved or assessed. New: B-125 to B-129 (the developer's reports; fixed), B-130 (Not Reproduced), B-131 (fixed, Verified (Linux VM)). B-108 fixed, Verified (Linux VM); B-101 and B-107 Not Reproduced; B-031, B-058, B-063, B-083, B-100, B-103 Verified (Linux VM); OD-5 and OD-17 settled, OD-10 superseded for Part 1. Next free ID: **B-132** | RC 1 Part 1 |
| 2026-12-06 | **RC 1 Part 2 Windows completion pass, D.** B-150 found and fixed (the first window bounded on every system), verified in `Reflux-QA-Windows-11` at 100 %, 150 % and 200 %; B-151 found and fixed in source (the uninstaller's wording); B-152 found, open (low), one fix attempted and reverted. B-026's regression check reports its time with a stopwatch (the hosted run on `7c9faad` printed a negative time from `Process.ExitTime`). Next free ID: **B-153** | RC 1 Part 2 |
| 2026-12-07 | **RC 1 Part 2 qualification.** D's version-dependent checks with the local qualification build `1.0.0-rc.1` (VM); B-151 verified in a packaged uninstaller; B-153 found (the developer's report) and fixed in source; B-154 found, open. Next free ID: **B-155** | RC 1 Part 2 |
| 2026-12-08 | **RC 1 Part 3, first session** (the physical Ubuntu laptop; [results](history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)). New: B-157 (lintian's report of the empty maintainer scripts; Open, Low), B-158 (the screen locking during a film; fixed in `5e2b2a2`, Verified physical Linux), B-159 (fixed dots in the picture with Intel hardware decoding in the integrated renderer; Open, High). B-104 Verified (physical Linux, the hybrid laptop). B-139 not reproduced on physical Linux; stays open. Next free ID: **B-160** | RC 1 Part 3 |
| 2026-12-08 | **RC 1 Part 3, second session** (the bounded closeout; [results, section 13](history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)). B-157 resolved (documentation). B-158 verified on the final package. B-159 located and mitigated (`641935e`, `opengl-pbo`), still Open (High) by the developer's decision. New: B-160 (two window tests fail on a real GNOME Wayland session; Open, Low); B-161 (full-screen playback drops frames, C2 failed; Open). Next free ID B-162. |
| 2026-12-08 | **RC 1 Part 3, final session; Part 3 closed administratively** ([disposition](history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)). B-161's two authorised runs: the drops follow the HDMI screen, not `opengl-pbo` (Open, Medium). B-160 triaged: `PlayerChromeResizeTest` a test limitation, `ChooserKeysWindowTest` a possible product issue (Open, Low). B-159 carried as a known issue (Open, High). No further Linux work under Part 3. |
| 2026-12-09 | **RC 1 Part 4, Windows qualification** ([results](history/RC1-REHEARSAL.md#part-4-windows-qualification)). B-026 → Verified (physical Windows 11). New: B-162 (CI: caches and the package step; fixed in the workflow), B-163 (a test that did not wait for its saves; fixed in the test), B-164 (C4's drops on a 59.95 Hz display; after a controlled comparison Not Reproduced beyond the rate's minimum, C4 judged on a display at least as fast as the film, DECISIONS.md). B-162 → Verified (hosted CI). Part 4 closed: the DualSense checks blocked (no device), carried. Checked and unchanged: B-044 (both tests passed at the first attempt), B-061 (not seen), B-090, B-110, B-146 (their tests pass), B2-001 (the executable's identity), B-121 (reproduced, accepted), B-148 (not seen). B-159 to B-161 (Linux) not touched. | Part 4 |
| 2026-12-09 | **RC 1 Part 5 planned** ([plan](history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness); DECISIONS.md, 2026-12-09). Phase 0 (documentation) only: B-159, B-160 and B-161 carried into Part 5's Phase 1, their statuses unchanged (Open: High, Low, Medium); B-164 stays Not Reproduced; the DualSense checks stay blocked, not passed. No issue opened, closed or changed. Next free ID: **B-165** | Part 5, Phase 0 |
| 2026-12-10 | **RC 1 Part 5, Phase 1, Linux qualification in VMs** ([results](history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness)). B-160 → Verified (Linux VM) (fixed: the focus restored after a second launch). New, found in the VMs: B-165 (sound in the CachyOS VM), B-166 (black picture after a paused seek; fixed, Verified (Linux VM)), B-167 (KDE full screen keeping the windowed size; fixed, Verified (Linux VM)), B-168 (KDE: a window-manager resize never reaches the content; Not Started, predates RC 1). B-159 and B-161: not reproduced in the VMs, hardware-specific; Open, for the developer's risk decision. The next free ID is B-169 | RC 1 Part 5, Phase 1 |
| 2026-12-10 | **RC 1 Part 5, Phase 2** (the store screenshots' captures): new B-169 (Not Started, emulator). The next free ID is B-170 | RC 1 Part 5, Phase 2 |
| 2026-12-10 | **RC 1 Part 6, Linux qualification and stabilisation** (the physical laptop; [qualification report](history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation)). B-159 → Verified (physical, on screen): reproduced by the developer, then under capture; fixed (two-plane frames drawn as three on Intel). B-168 → Verified (KWin 6.6.7 nested, physical machine, off-screen). B-165 → Not reproduced on physical hardware. B-161 → Not reproduced in its exact condition (physical, on screen). No new issue; the next free ID is still B-170 | RC 1 Part 6 |
| 2026-12-11 | **RC 1 Part 7, Phases 7.0 and 7.1** ([results](history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline)). No issue opened, closed or changed in status. B-161 and B-165 carried as known issues with physical or person-judged retest procedures; B-169 added to the release's known issues; the `.deb`'s `dpkg` lifecycle BLOCKED (no privileged environment). Next free ID B-170 | RC 1 Part 7 |
| 2026-12-11 | **RC 1 Part 7 closed; release postponed** ([closeout](history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline); Parts 8 and 9 added). Documentation only: no issue opened, closed or changed in status. B-161, B-165 and B-169 stay open as recorded; the `.deb`'s lifecycle stays blocked; Part 9 reassesses every open issue and accepted limitation. Next free ID B-170 | RC 1 Part 7 |
| 2026-12-11 | **RC 1 Part 8** (Linux packages; [closeout](history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)). New: [B-170](#b-170), the Arch package declared no font; found by the container lifecycle test and fixed in the PKGBUILD. Next free ID B-171 | RC 1 Part 8 |
| 2026-12-11 | **RC 1 Part 8, desktop qualification** (three disposable VMs: Ubuntu 26.04 `.deb`, Fedora 45 RPM, Arch package; [Phase 8.7, §3](history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)). New: [B-171](#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts) (Open, proposed High: `secret-tool store` keeps one line, so a keyring sign-in loses its token at restart; Ubuntu and Arch VMs), [B-172](#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password) (Open, proposed Medium), [B-173](#b-173-linux-packagesmd-after-an-archive-reflux-the-menu-keeps-opening-the-archives-copy) (Fixed, documentation, verified in the Ubuntu VM). The next free ID is B-174. | RC 1 Part 8 |
| 2026-12-12 | **RC 1 Part 8.10** ([closeout](history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)). B-171 (cause corrected) and B-172 fixed in `46b4367` and `ead7b52`, Verified (Linux VM). New: B-174 (Open, proposed Low). The next free ID is B-175. | RC 1 Part 8.10 |
| 2026-12-13 | **Beta 4, Stage 1.** B-175 to B-192 entered with their kind (defect, observation, improvement, investigation, requirement). B-027, B-038 and B-040 moved from V1.1 to Beta 4. No code changed and no status of an older issue | The developer |
| 2026-12-13 | **Beta 4, Stage 2, Phases 0 to 2 (in progress).** Fixed, with automated tests: B-176 to B-180, B-182, B-184, B-185, B-189, B-192, B-194, B-195, B-197 to B-199; also on the emulator: B-169, B-175, B-190. New: B-193 (Investigating), B-194, B-195 and B-197 to B-199 (found and fixed), B-196 (Open). None is Verified: no change was checked on a physical device after it was made, except the start's speed on one phone. The next free ID is B-200 | Beta 4 Run 1 |
| 2026-12-14 | **Beta 4, Stage 2: the sessions on devices** ([results](verification/VERIFICATION.md#device-sessions-of-beta-4-run-1-2026-12-13-and-14)). B-169 → Verified (physical). New: B-200 (Open; slow page changes on the Fire TV Stick). The next free ID is B-201 | Beta 4 Run 1 |
| 2026-12-17 | **Run 3, the full regression of `1e6d39f9` triaged** ([triage](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-3-REGRESSION-TRIAGE.md)). New, and Fixed (automated) on `fix/run3-regression`: B-226 (`0c1d6206`), B-227 (`608e71c3`), B-228 (`d2583951`). The next free ID is B-229 | Run 3 |
| 2026-12-25 | **Beta 5, built on `beta-5`** ([results](verification/VERIFICATION.md#beta-5-on-the-fire-tv-stick-physical-2026-12-25), [plan and state](roadmap/releases/BETA-5.md)). B-251, B-284, B-285, B-286, B-288, B-289 fixed. New and fixed: B-291 (niri), B-292 (the way back from a pinned place's menu). B-283 not reproduced; B-290 not started. No phone or tablet was used. The next free ID is B-293 | Beta 5 |
| 2026-12-27 | **Beta 6 opened; the record put right, no code changed.** B-300: Fixed → Open, not reproduced (its status had been overwritten with B-307's text in `e3d56352a`; restored from `910c0c169`). B-027, B-038: Not Started → Fixed (automated), and B-040: Not Started → In Progress, from the feature records of Beta 4. A new [current status](#current-status); the next free ID stands there only | Beta 6 |
| 2026-12-27 | **Beta 6, Phase 3, Sources and Settings.** B-310 closed by the developer's decision, its cause not established. New: B-324, B-325, B-327 to B-329 (implemented), B-326 (fixed but for the player). B-306 fixed | Beta 6 |
| 2026-12-27 | **Beta 6, Phase 2, Downloads.** New: B-319 to B-321 and B-323 (implemented), B-322 (fixed) | Beta 6 |
| 2026-12-27 | **Beta 6, Phase 1 begun.** The developer's 49 items are [listed](roadmap/releases/BETA-6.md#the-backlog); eight have entries. New: B-310 to B-315 and B-318 (fixed), B-316 and B-317 (implemented) | Beta 6 |
<a id="b-156"></a>
### B-156: Phone: Left or Right at the end of a row drops focus into the top or bottom bar

- **Category:** Input (controller, keyboard; focus) · **Priority:** Medium (a controller on a phone ends up in the navigation from the hero, and Down from there goes nowhere; no data lost) · **Platforms:** phones (the compact layout's top row and bottom bar); tablets, desktops and televisions have a rail or sidebar and are not affected.
- **How found:** 2026-12-07, `ControllerNavigationOnDeviceTest.afterATouchTheDpadTakesFocusAndMovesItAndAChooses` on the `Reflux_Phone` emulator (1080 × 2400, Android 16; an emulator): from Home's hero, Right, Right went Play → Details → the bottom bar's "Shows"; with the bottom bar's entry blocked, the top bar's "Profile and settings". The toolkit's search takes anything further across, however far below or above.
- **Cause:** the compact layout's top row and bottom bar were ordinary focus targets for every direction; with a single hero (no dots to the right), nothing in the page lay to the right of its last button, so the search went on to the bars.
- **Fix:** both bars refuse to be entered by Left or Right (`focusProperties { onEnter = { cancelFocusChange() } }` for those directions): the bottom bar is gone into by Down, the top row by Up, as before. Inside a bar Left and Right still move between its destinations.
- **Tests:** `ControllerNavigationOnDeviceTest` on a phone (the D-pad from the hero reaches the film in Home's rows; A opens it, B comes back to it).
- **Status:** Verified (physical). Injected input on the Phone (2a) (`ControllerNavigationOnDeviceTest` 7 of 7), the `Reflux_Phone` emulator, and the developer's own check with the GameSir on the Phone (2a), 2026-12-07 ([VERIFICATION.md](verification/VERIFICATION.md#rc-1-part-2-the-developers-controller-check-and-the-closing-evidence-2026-12-07)). Closed.


<a id="b-157"></a>
### B-157: lintian reports the `.deb`'s empty `preinst` and `postrm`, which RELEASE.md does not list

- **Category:** Packaging (documentation of the package's lintian report) · **Priority:** Low (no effect on installing, upgrading or removing; lintian is not a gate) · **Platforms:** Linux (`.deb`)
- **How found:** RC 1 Part 3, A1, on the physical Ubuntu laptop, 2026-12-08: `lintian` on the `.deb` built from `b338c38` reported, beyond what [RELEASE.md, "The Ubuntu package"](release/RELEASE.md) says it always reports, `W: maintainer-script-empty [preinst]`, `W: maintainer-script-empty [postrm]`, `E: shared-library-is-executable 0755 [opt/reflux/lib/libapplauncher.so]` and `W: codeless-jar` (6). A1's "Pass when" asks for nothing about the control file, scripts or menu entry, so A1 is a fail on the first two.
- **Cause:** the two scripts are deliberately empty (each says why: they stand in for jpackage's own, which handle services Reflux does not have); lintian flags a script with no commands. `libapplauncher.so`'s mode and the codeless jars come from jpackage's image.
- **Proposed:** the developer's choice: list these tags in RELEASE.md with the reason (no change to the package), or drop the two scripts from the resource directory if jpackage's defaults are shown to be harmless. Nothing was changed in Part 3.
- **Resolution (RC 1 Part 3, second session, 2026-12-08):** jpackage always ships a `preinst` and a `postrm`: without Reflux's it writes its templates (`template.preinst`, `template.postrm` in `jdk.jpackage`), whose `postrm` is just as empty and whose `preinst` adds service handling Reflux has no use for. Removing Reflux's would not clear the tags, so they are expected: [RELEASE.md, "The Ubuntu package"](release/RELEASE.md) now lists them, with `shared-library-is-executable` and `codeless-jar`, and why. The package is unchanged. lintian on the final `.deb` (`94b14f4`) reports exactly that set.
- **Status:** Fixed (documentation). Evidence: `docs/verification/rc-1-part-3-linux/package/lintian.txt` and `lintian-94b14f4.txt`. Closed.

<a id="b-158"></a>
### B-158: Linux: the screen dims, blanks and locks during a film nobody touches

- **Category:** Bug (playback, desktop integration) · **Priority:** High (every film longer than the session's idle delay is interrupted by a dark and locked screen on a default GNOME; the picture also stalls for about half a second as the screen goes and as it comes back) · **Platforms:** Linux with the integrated picture (the default renderer); not Windows (mpv's own window prevents the screen saver there), not Android
- **How found:** RC 1 Part 3, the physical Ubuntu 26.04.1 laptop (GNOME 50.1 on Wayland, Reflux through XWayland), 2026-12-08, C1's first run (`REFLUX_PLAYBACK_TIMING=1`, H.264 1080p 23.976, windowed, untouched): GNOME's screen saver activated at 5 min 27 s (`org.gnome.ScreenSaver.ActiveChanged (true)`, idle delay 300 s, lock delay 0) and the screen locked; the developer confirmed it. No idle inhibitor was held by Reflux (`org.gnome.SessionManager.GetInhibitors` listed only the terminal's).
- **Effect measured (timing log):** A/V offset unaffected (≤ 0.008 ms throughout); one 502 ms gap between draws and 10 dropped frames as the screen went, one 596 ms gap and 11 dropped frames as it came back; otherwise 240 draws per 10 s, no drops.
- **Cause:** mpv keeps the screen on itself (`stop-screensaver`, on by default) only through a video output with a window of its own. The integrated picture (B-084) uses `vo=libmpv`, which has none, and Reflux asked the session for nothing.
- **Fix:** `LinuxIdleInhibitor` asks the session's `org.freedesktop.ScreenSaver` (GNOME's screen-saver proxy, KDE and other freedesktop sessions provide it) to `Inhibit` while the engine's status is playing, buffering or loading, and `UnInhibit`s when it pauses, ends, stops or fails, and when the player is released (`DesktopPlatform.keptAwake`). Through libdbus (a library libmpv itself links), on a private connection of Reflux's own, so the session forgets the request if Reflux ends. A session without the service is recorded once in the log and playback goes on. Both Linux renderers (integrated and fallback) are covered; nothing changes elsewhere.
- **Tests:** `LinuxIdleInhibitorTest`: which states hold the screen; the session bus's address; with no bus, nothing fails and the reason is given once; on a real GNOME session (window tests), holding makes `org.gnome.SessionManager.IsInhibited(8)` true and letting go or closing ends it. 4 of 4 on the physical laptop.
- **Physical verification (2026-12-08, the `.deb` from `5e2b2a2`, the same laptop):** C1 played 30 minutes untouched; while it played gnome-session listed `Reflux` / flags 8 (idle) / "Playing a film" and `IsInhibited(8)` was true; at 470 s idle (delay 300 s) the screen saver was not active, and it never activated in the 30 minutes; 0 dropped frames ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux/playback/b158-verification.txt)). Regression: `:desktop:app:test` 166 and `:playback:mpv:test` 64, 0 failures (Linux, CI's fonts). Windows is untouched by design (`keptAwake` returns there) and is in Part 4's cross-platform regression.
- **On the final package (RC 1 Part 3, second session, the `.deb` from `94b14f4`):** while a film played gnome-session listed `Reflux` as holding the idle inhibitor, and released it after ([log](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux/second-session/b158-final-package-inhibitor.txt)).
- **Status:** Verified (physical Linux, GNOME 50 on Wayland). Other desktops (KDE and the rest) not tested; they provide the same `org.freedesktop.ScreenSaver` service.

<a id="b-159"></a>
### B-159: Linux: fixed dots and short lines in the picture with Intel hardware decoding in the integrated renderer

- **Category:** Bug (playback, picture) · **Priority:** High (seen in ordinary playback of HEVC 10-bit films, the developer's own library, in about a third to a half of plays) · **Platforms:** Linux with the integrated renderer and Intel hardware decoding (`vaapi-copy`); seen on Intel Arrow Lake, Mesa 26.0.8, iHD 26.1.2, Ubuntu 26.04.1. Not seen on Windows. Other GPUs not known
- **How found:** RC 1 Part 3, 2026-12-08, the developer during the GameSir walk (E9) on the physical laptop, the `.deb` from `5e2b2a2`: "clean dots here and there, clean small lines", in the video only (never in the interface or other applications), in 5 of 8 films played from the Jellyfin server; the same film twice with them and the third time without. The dots stay in fixed places on the screen while the picture moves, change places between films, and sometimes do not appear at all. Every film was HEVC Main 10 (`p010`, 1920 × 804 to 1080), decoded with `vaapi-copy`.
- **Investigation (same films, same session; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux/b159)):** default 5 of 8 and, as the control after the others, 3 of 10 plays with dots; `REFLUX_NATIVE_VIDEO_WINDOW=1` (mpv's own window) 0 of about 10; `REFLUX_RENDER_HWDEC=no` (integrated renderer, software decoding) 0 of 6 to 10; `INTEL_DEBUG=noccs` (integrated renderer, `vaapi-copy`, Mesa's lossless colour compression off) 0 of 6 to 10. Decoding checked directly: FFmpeg on the same film, 1,200 frames from 10 minutes in, Intel VA-API three times against software decoding: every frame bit-identical, every run. The synthetic HEVC 10-bit test file likewise (600 frames, three runs).
- **What that shows:** the decoder's output is right. The dots arise after it, only where copy-back hardware frames are drawn by the integrated renderer (libmpv's render API into the RGBA8 texture Reflux makes in Skiko's GLX context), and they did not appear with Mesa's compression off. Their fixed positions, different per playback, fit a fault in a surface made per playback rather than in decoded pictures.
- **Not shown:** at a rate of about 30 %, none in about 8 plays happens by chance about 5 % of the time, so each comparison alone is indicative; which surface (mpv's textures for the uploaded `p010` planes, or the frame texture Reflux makes) and why mpv's own window is not affected are not established. A Mesa defect is a hypothesis, not a finding.
- **Workaround:** `REFLUX_RENDER_HWDEC=no` (software decoding; more processor, as R4).
- **RC 1 Part 3, second session (2026-12-08): where the dashes are.** A window test reads the integrated picture back (`IntegratedFrameCaptureTest`: the frame texture through `glReadPixels`, and Reflux's own X window through FFmpeg's x11grab of that window alone) and compares it with software decoding of the same frame. During a dashed play of a Jellyfin film in the installed `.deb`, the grab of Reflux's window held the dashes (thousands of black runs one or two rows tall, a few coloured specks): they are in Reflux's own pixels, not added by GNOME or by the NVIDIA-driven HDMI output. Made smaller while paused (Reflux's frame texture made again at the new size, libmpv drawing the paused frame into it again), the window still had them, moved with the picture: they are in libmpv's per-playback textures for the picture (the uploaded `p010` planes), not in Reflux's frame texture.
- **Mitigation, `641935e`:** the integrated renderer sets libmpv's `opengl-pbo=yes`, so each frame reaches those textures through a pixel buffer copied by the GPU instead of being written into them directly. With the developer playing Jellyfin films on the HDMI screen: with it 0 of 15 mixed films and 0 of 15 plays of one episode; without it (same build, same session) 2 to 4 of 9 plays of that episode, and about 13 of 44 plays over the day. **On the final installed `.deb` (`94b14f4`) the first play after launch was dashed heavily, and the next 10 to 15 were clean:** with the buffer, about 1 in 41 to 46 plays, against about 13 in 44 without. A large reduction, not a cure. Verified in force: `opengl-pbo=yes` read back from the engine in every captured playback, `vaapi-copy` on Intel still decoding (`p010`).
- **Cost of the mitigation** (`IntegratedPlayerPerfTest`, 20 s per file, the same laptop, against `5e2b2a2`): one core's processor share H.264 1080p 36 → 38 %, 1080p60 47 → 47 %, 2160p60 87 → 89 %, HEVC 10-bit 2160p 91 → 106 %; 0 dropped frames throughout. Only 4K HEVC 10-bit costs noticeably more (about 15 points of one core).
- **Ruled out:** the decoder (bit-identical to software decoding); the compositor and the second GPU (the dashes are in the window's own pixels); Reflux's frame texture (they survive its replacement); the first play after start-up only (dashed plays came 1st, 9th and deep into a long session); the age of the process (after a restart and in the old process, other films and the same film were clean). **Not reproduced in automation:** 0 dashed in 54 captured plays of a local copy of a 10-bit HEVC film (41 without the buffer; 13 with it, 8 of them the first play of a fresh process), each scored by a dash detector checked against the developer's dashed grabs (743 to 5,947 runs against tens to hundreds on clean frames; line art scores a few hundred, so a flagged frame is looked at, never counted by the number alone). Every dashed play was a film streamed from Jellyfin; whether streaming matters is not established (the harness cannot reach the server without its credentials).
- **Not established:** the mechanism. Mesa's lossless compression off (`INTEL_DEBUG=noccs`) also prevented them in the first session's runs, which points at the driver's compression state for textures written by the processor, but that is a hypothesis, and no upstream report is claimed. No further graphics change was made: one would be a guess.
- **Workarounds:** `REFLUX_RENDER_HWDEC=no` (software decoding; more processor); `REFLUX_NATIVE_VIDEO_WINDOW=1` (mpv's own window, the fallback's look). A dashed playback is cleared by closing it and playing again.
- **Not related to B-161:** B-161's diagnostic (RC 1 Part 3, final session) dropped as many frames in full screen on the HDMI screen with the buffer off; the buffer is not implicated there.
- **Decision (the developer, 2026-12-08):** keep `opengl-pbo=yes`; no software-decoding default for Intel 10-bit HEVC without evidence that it addresses the Jellyfin reproduction; no further investigation in Part 3.
- **RC 1 Part 5, Phase 1 (2026-12-09; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b159)):** in the `Reflux-QA-CachyOS` **VM** (VMSVGA, Mesa's SVGA3D driver; no VA-API device, so every play was software-decoded although Reflux asked for `vaapi-copy`), a 10-bit HEVC film (Sintel re-encoded, HEVC Main 10, 1920 × 818) was paused at a fixed time in each play and Reflux's frame texture and window read back and compared play against play (byte for byte, and against the median frame): **170 plays**, GNOME 51.2 and KDE Plasma 6.8.4, local and streamed through a throwaway Jellyfin server (direct play): **no dash in any**. The frame textures of streamed and local plays are byte-identical, so streaming does not change the decoded picture in this path (software decoding, one paused frame per play). The one defect found is [B-166](#b-166) (the whole picture black after a paused seek, a different symptom; fixed in the working tree, checked in 20 plays on KDE). Limits: one paused frame per play; every play with `opengl-pbo=yes` (the configuration Part 3 already found clean in software decoding); no positive control; the last 20 KDE plays ran with B-166's change to the same renderer. **Disposition: not reproduced in the VM.** The VM cannot reach Intel's hardware decoder on Arrow Lake graphics, which is where the dashes were seen; nothing here shows they are gone there. No rendering change was made for B-159 (no reproduction).
- **RC 1 Part 5 closed (2026-12-10):** carried to RC 1 Part 6 (Linux qualification and stabilisation) with its status unchanged ([handover](history/RC1-REHEARSAL.md#linux-handed-to-part-6)); whether it blocks RC 1 is decided after Part 6.
- **RC 1 Part 6 (2026-12-10; [results](history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation), [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b159)): not reproduced off-screen on the physical Intel GPU; not fixed.**
  - **Setting:** the developer's laptop, in a nested GNOME (`gnome-shell --headless`) rendering on the Arrow Lake GPU (Mesa 26.0.8 iris, iHD 26.1.2), so the harness's windows stayed off the developer's screens. The same 10-bit HEVC film as Part 3, local and streamed from a throwaway Jellyfin 12.4 on 127.0.0.1.
  - **Decoding read back in every play:** `vaapi-copy` with `p010`, or software decoding with `yuv420p10`; and `opengl-pbo` as set.
  - **The pixel buffer:** switched by a new diagnostic variable, `REFLUX_RENDER_PBO`, which changes nothing unless it is set.
  - **The batches, one variable apart:**
    - local and streamed, with the buffer on and off;
    - software decoding;
    - paused at 600 s;
    - playing for 20 s with the pointer moving over the picture, so the controls come and go over it.
  - **Result: 160 plays, 0 dashed.** That includes 70 plays with the buffer off, the condition that gave about 13 dashed plays in 44 on screen in Part 3.
    - Streamed and local frames at the same time are identical byte for byte.
    - The highest scores (201 to 415) are the film's own halftone logo, checked by eye.
  - **Reading:**
    - The dashes need something an off-screen session does not have: the developer's real session (Wayland at scale 2, the window on the HDMI screen driven by NVIDIA while Intel renders), their server across the network, or their pattern of use.
    - Together with Part 3's 54 automated plays, **no automated play has ever been dashed**. Every dashed play was the developer's own, on screen, streamed from their server.
  - **On-screen batches:** none ran while the owner was away; superseded by the incident below.
- **RC 1 Part 6, the developer's physical test and the fix (2026-12-10; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b159-incident)).**
  - **Reproduced by the developer, physically.**
    - **The build:** the Part 6 build (`692cb9f` with Part 6's changes, `.deb` `337fd73c…`), installed apart from their own Reflux, with a test profile signed in to their Jellyfin server.
    - **What happened:** on the third playback of the process, an episode of a series, it showed the dashes and coloured specks all over the picture (their screenshot, kept on the laptop with the other frames: they show the developer's own media, so they are not committed; [what was kept](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b159-incident/README.md#images)).
    - **What it was playing:** H.264 8-bit, 1280 × 544, streamed by direct play, decoded with `vaapi-copy` to **NV12**, `opengl-pbo=yes`. Not HEVC 10-bit, so B-159 was never specific to 10-bit HEVC.
    - **How it behaved:** the dashes stayed while paused, through new frames (playback from 115 s to 126 s) and through a resize. Their positions in video coordinates matched across two different frames (overlap 0.25, against 0.02 for a shifted control): a surface kept for the whole playback, not the decoded pictures.
  - **Reproduced under automation, on the developer's own screen.** The owner authorised visible testing: `IntegratedFrameCaptureTest` on their real session (`:0`, GNOME on Wayland, the window on the NVIDIA-driven HDMI screen, Intel drawing).
    - **The method:** 10 playbacks per row, each after two warm-up plays, paused at the same frame. Every frame read back from the frame texture and compared pixel by pixel with a verified clean frame (`classify.py`: more than 500 pixels off by more than 8 is corrupted; clean frames differ by at most 1).
    - **The result:** the dashes came back with nothing changed, the first automated reproduction ever. The 160 off-screen plays, in a nested GNOME on the same GPU and driver, had none. What in the real session matters is not established.

    | Run | Decoding | Planes drawn | Corrupted |
    | --- | --- | --- | --- |
    | V1, V6 | `vaapi-copy` (P010) | two | 6 of 10, 6 of 10 |
    | V5 | the same, `opengl-pbo=no` | two | 5 of 10 |
    | V2 | the same, `INTEL_DEBUG=noccs` | two | 8 of 10, smaller (about 29,000 pixels, the same in each) |
    | V3 | the same, `INTEL_DEBUG=nofc` | two | 6 of 10 |
    | V4, V7 | software (`yuv420p10`; V7 without direct rendering) | three | 0 of 10, 0 of 10 |
    | V8, V11 | `vaapi-copy`, then `vf=format=yuv420p10` | three | 0 of 10, 0 of 10 |
    | V9 | software, then converted to P010 | two | 3 of 10 |
    | V10 | software, then converted to NV12 | two | 7 of 10 |
    | H1 | `vaapi-copy`, H.264 (NV12) | two | 5 of 10 |

  - **Where it is not:**
    - **Decoding and copy-back:** in V6, libmpv saved each paused frame as decoded and copied back, without OpenGL (`screenshot-to-file … video`). All ten were identical byte for byte (`decoded-sha256.txt`), the six whose drawn frame was corrupted among them.
    - **The pixel buffer:** V5 made no difference.
    - **Mesa's compression:** `noccs` only made the damage smaller and not rarer.
    - **Fast clears:** `nofc` changed nothing.
  - **Cause, as far as it is established:** in the integrated renderer (libmpv's OpenGL renderer in Skiko's GLX context) on Intel Arrow Lake with Mesa 26.0.8, a frame in a **two-plane layout** (NV12 or P010: luma, then one plane holding both chroma samples) is sometimes drawn from corrupted textures. When it happens, it lasts the whole playback and stays in fixed places. It happens whoever produced the frame (V9, V10). The same frames in three planes are never corrupted.
    - `vaapi-copy` always delivers two-plane frames, which is why it looked like a fault of hardware decoding.
    - Which part of the driver goes wrong is not established. The research found no matching upstream report ([notes](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b159-incident/RESEARCH.md)).
    - Why Part 3's pixel buffer seemed to help: Part 3's comparisons were small and on different days. On screen today it made no difference.
  - **The fix:** on Intel's OpenGL, the integrated renderer gives libmpv the filter `lavfi=[noformat=…]`.
    - **What it does:** it converts only two-plane frames, each to its three-plane equivalent at the same depth (NV12 to `yuv420p`, P010 to `yuv420p10`), and passes every other format untouched.
    - **What doesn't change:** hardware decoding stays on. NVIDIA (frames through CUDA, uncopied), Windows and the native-window fallback are unchanged. `REFLUX_RENDER_PLANAR=no` turns it off for comparisons.
    - **The first form failed, and was found failing by the test:** it named only the two-plane layouts. For 10-bit frames FFmpeg then chose the big-endian `yuv420p10be`, which libmpv converted back to P010: 10 of 20 corrupted (F1). The filter now also names the big-endian formats.
    - **The code:** `DesktopPlatform.planarFilter`.
    - **Regression tests:** `LinuxGlVideoTest.onIntelTwoPlaneFramesAreMadeThreePlaneBeforeTheyAreDrawn` and `thePlanarFilterLeavesOnlyFormatsTheRendererDraws`.
  - **Verified physically, on the developer's screen, with hardware decoding read back as `vaapi-copy` in every play** (Reflux on the real session `:0`, its window on the HDMI screen; every drawn frame read back from the window and compared byte for byte with the same frame decoded in software; [runs](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b159-incident/README.md)):

    | Run | Media, source | Filter | Corrupted |
    | --- | --- | --- | --- |
    | **P5** | **The episode (H.264, NV12), streamed from the developer's Jellyfin, after an H.264 film and a 10-bit HEVC film, as the developer played them** | off | **10 of 10** (the developer's dashes; about a million pixels each) |
    | **P6** | the same | **on** | **0 of 10**, every frame identical to software decoding |
    | P1, P2 | The episode, streamed, without the plays before it | off, on | 0 of 10, 0 of 10 (without that history it did not reproduce) |
    | P4 | The 10-bit HEVC film, streamed | on | 0 of 10 |
    | F2 | Part 3's 10-bit HEVC film, local, after two other films | on | 0 of 20 (the first form: 10 of 20) |
    | S1 | 10-bit HEVC 2160p, synthetic, local | on | 0 of 10 |
    | H2 | H.264 1080p, local | on | 0 of 10 (off: 5 of 10) |
    | E1, E2 | The episode and the 10-bit HEVC film, streamed, **10 minutes playing, full screen on the 4096 × 2304 HDMI screen** | on | none of the 20 window reads corrupted (each looked at; high scores were the films' own fences, wire and spray) |

    - **Each play:** opened from its card, sought to its position and paused, or held playing; the plays before it were played for 6 s each and closed, as the developer went from film to film.
    - **Drawn format:** `yuv420p` (8-bit) and `yuv420p10` (10-bit), read back from libmpv; decoding `vaapi-copy` in every play.
    - **Cost, measured on screen** (60 s of playing, `REFLUX_PLAYBACK_TIMING`): 2160p60 H.264, four pairs: 78.6 to 83.2 processor-seconds with the filter, 58.1 to 60.9 without (about a third of one core more); 2160p 10-bit HEVC, one pair: 82.5 and 65.0. The decoder dropped nothing in any play. Frames dropped at output in 60 s: with the filter 714, 5, 1 and 4; without, 2, 0, 1 and 1. The 714 were all in the first 20 s of the first play (the sound 0.5 s ahead at 10 s, then in step), not repeated in the three plays after; what caused them is not established. Decoding alone, without drawing (`mpv --vo=null --untimed`, 900 frames of 2160p60): 15.6 s without the filter and 15.6 s with it, so the conversion is not what limits the rate.
    - **Not done:** the developer's own look at the fixed build. The verification above used the developer's screen, GPU, server, films and order of play, and read every frame, so it does not depend on one.
- **Status:** **Verified fixed (physical: Intel Arrow Lake, Ubuntu 26.04, on the developer's screen), RC 1 Part 6, 2026-12-10.** Reproduced on screen (the developer, then the harness: 10 of 10 with the fix off), cause narrowed to two-plane frames drawn on Intel's OpenGL, fixed in `DesktopPlatform.planarFilter`, regression tests, and 0 corrupted in 70 on-screen plays and two 10-minute holds with it ([qualification report](history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation)). Which part of Intel's driver corrupts two-plane frames is not established; the fix avoids them. Not verified: other Intel generations, and Intel driving an external screen through its own output. **Earlier in Part 6 (2026-12-10, superseded the same day):** not reproduced off-screen (160 plays); the Linux release blocker in Part 6's first verdict. Before Part 6: Open (High). **RC 1 Part 5, Phase 1 (2026-12-09): not reproduced in the VM; hardware-specific, not testable there** (above); unchanged otherwise, and not fixed. **Before Phase 1:** Open (High), mitigated (`641935e`), not fixed; a **known issue and release risk carried out of Part 3** (closed administratively 2026-12-08; no further Linux work under Part 3) ([RC1-PART-3-RESULTS.md, section 13](history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)). What would settle it: a reproduction without the Jellyfin server (or the live gate's credentials given for one run), then the driver's part established or ruled out. **Carried into [RC 1 Part 5, Phase 1](history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness)** (planned 2026-12-09, not started): investigation in the Ubuntu 26.04 and CachyOS VMs, including plays streamed from a throwaway Jellyfin; a VirtualBox guest is not expected to have Intel hardware decoding, so a clean VM result is "not reproduced in the VM", never Verified (DECISIONS.md, 2026-12-09). Status unchanged.

<a id="b-160"></a>
### B-160: Linux: two desktop window tests fail on a real GNOME Wayland session

- **Category:** Test (desktop window tests) · **Priority:** Low until triaged (both pass on hosted CI's Xvfb; whether either shows something a user meets is not established)
- **How found:** RC 1 Part 3, second session, 2026-12-08: `tools/ci/desktop-window-tests.sh --no-daemon --rerun` on the physical laptop's own session (GNOME 50.1 on Wayland, Reflux through XWayland, scale 2.0, a 3840 × 2400 panel and a 4096 × 2304 HDMI screen), `rc-1` at `94b14f4`, after the full `check`. 168 tests, 4 failed, 18 skipped. The four were run again once, alone: `IntegratedContextReplacementTest` and `EmbeddedPlaybackTest` passed (intermittent under that run; recorded, not chased), and these two failed again the same way:
  - `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas`: after Reflux's window is brought forward from the folder chooser, the toolkit's focus owner is `null` (was the Skia layer): the window manager did not give the window focus.
  - `PlayerChromeResizeTest.theControlsFollowTheWindowWhileItIsResizedAndPlaybackNeverNoticesIt`: "Timed out waiting for the window to be 1014 x 677": the window was not given the size the test set.
- **What is known:** both fail at the window manager's answer, before any assertion about Reflux's own behaviour; the chooser test plays nothing (B-159's `opengl-pbo` cannot reach it). Mutter's focus-stealing prevention and its sizing of XWayland windows at a whole-number scale are the likely reasons; **not established**. The tests were written against Xvfb (CI) and Windows.
- **Not done (the developer's instruction: no further testing in Part 3):** whether they also fail at `5e2b2a2` (before the buffer change); whether a person bringing the window forward by hand keeps the focus.
- **Evidence:** the run's results (outside the repository, summarised in [RC1-PART-3-RESULTS.md, section 13](history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)).
- **Triage (RC 1 Part 3, final session, 2026-12-08; from the evidence above, no further runs):**
  - `PlayerChromeResizeTest`: **an environment-specific test limitation.** It fails at the test's own `window.setSize(1014, 677)`: Mutter did not give the window that size. Reflux never sizes its window that way while it runs (a person drags), the size Reflux sets at start-up passed (`WindowSizeTest`), and the failure comes before anything about the player's controls is asserted.
  - `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas`: **a possible product issue, not ruled out.** After the window was minimised, Reflux's own `bringForward` (`SingleInstance.kt`, also what a second launch of Reflux calls) brought it back in front and focused, and Reflux's own focus stayed where it was; but the toolkit's keyboard focus owner stayed `null` (it was the Skia layer). On a desktop where that happens, keys typed after Reflux comes forward may go nowhere until a click. Not checked by hand (no manual testing authorised).
- **RC 1 Part 5, Phase 1 (2026-12-09), `Reflux-QA-CachyOS` (VM: VirtualBox 7.2, CachyOS, kernel 7.3.7, one installation with Plasma 6.8.4 and GNOME 51.2, both Wayland, Reflux through XWayland, 1280 × 800, scale 1), `rc-1` at `1b421f5` ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b160)):**
  - **The two tests, three runs each:** on KDE Plasma both passed 3 of 3. On GNOME, `PlayerChromeResizeTest` passed 3 of 3 (at scale 1 Mutter gave the window the size the test set, which fits Part 3's triage that its failure belongs to scale 2.0), and `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas` failed 3 of 3 as in Part 3 ("the toolkit's is null"), and 3 of 3 again run alone with GNOME's overview closed and no other window open.
  - **`PlayerChromeResizeTest` and GNOME's remote-desktop prompt:** it drags the window with the real pointer (`java.awt.Robot`), which on GNOME through XWayland raises "Allow Remote Interaction". The prompt was refused each time and never granted. It is a separate test limitation, not this issue, and it was not open during the runs above.
  - **A person meets it (a product defect):** in the built application, Search, "abc" typed (it arrived), minimised with Super+H, Reflux launched a second time: the window came back in front with "abc" and the keyboard's window was Reflux's, but "xyz" typed next went nowhere. Brought back with GNOME's own Alt+Tab instead, the next key arrived. Keys were typed through the VM's keyboard, not by the test harness ([screenshots](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b160/screens)).
  - **Cause:** a trace of the toolkit's focus during the test shows the compositor activating the window about 1.6 s after `bringForward` asked for it, then a burst of focus changes in about 100 ms that ends with the window focused and **no** focus owner in it; the last event is the window gaining the focus, not a change of focus owner. Nothing in the window takes the keys until it is clicked. Variants, three runs each: asking again for the focus as soon as the window gains it, 3 of 3 failed; not asking for it at all, 3 of 3 failed; watching only for the focus owner becoming empty, 3 of 3 failed (that event does not come last); looking again once the window has had the focus a moment and giving the field back its focus only if nothing has it, 3 of 3 passed.
  - **Fix (working tree):** `bringForward` (`SingleInstance.kt`) watches the focus for 4 s after it asks for it, one watch at a time; whenever the window has the focus and nothing in it has, for 60 ms, the part that had it before gets it back. Nothing that has the focus is moved, and a dialog of Reflux's own that has it keeps it (`shouldRestoreFocus`, pinned by `SingleInstanceTest.focusIsRestoredOnlyWhereNothingHasIt`). On GNOME: 3 of 3 passed (13:53 to 13:54 UTC).
  - **After the fix, the person's check:** GNOME, the fixed build (`createDistributable`), the same steps: "xyz" arrived ("abcxyz"), also with CachyOS's welcome window open. KDE Plasma, minimised with Super+Page Down, brought back by a second launch: "xyz" arrived. Screenshots of both.
  - **KDE Plasma with the fix (regression):** `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas` passed 4 of 4, one run at a time, each checked for a VM stall and for the session being on screen. Eight further runs stopped before the focus check while the guest's console had been switched to the login screen after a stall; they are recorded as invalid.
  - **Not counted:** three runs with two of the guest's four cores kept busy stopped before the focus check (the window was not minimised in time) and are inconclusive. The guest's system services also missed their watchdogs during that run (the host was short of memory while the Ubuntu VM's snapshot was written), which took the GNOME session down; a manual check with the fixed build in that window never reached Reflux and is discarded.
- **Windows regression (2026-12-10, the development machine, **physical**):** the full `./gradlew check` on the working tree with every Phase 1 change (B-160, B-166, B-167): BUILD SUCCESSFUL, 2,009 tests, 0 failed, 48 skipped.
- **Full window suites with the fix (2026-12-10, CachyOS VM; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix)):** GNOME at 1920 × 1200, 171 tests, 1 failed (`FirstRunTest`, below), `ChooserKeysWindowTest` passed; KDE at 1920 × 1200, 175 tests, 0 failed. At 1280 × 800 on GNOME, `ChooserKeysWindowTest` failed inside the full suite and in three runs after it: `PlayerChromeResizeTest`, earlier in the suite, had raised GNOME's Remote Desktop prompt (refused, as always; it stays open and holds the keyboard). With the prompt dismissed (by restarting `xdg-desktop-portal-gnome`, which grants nothing) it passed 3 of 3; the three runs with the prompt open are kept as `INVALID-remote-desktop-prompt-open-*`. The prompt is the test limitation recorded above, now also seen to spill into the tests after it. `FirstRunTest` fails on GNOME only: the test answers the toolkit's folder chooser, and under GNOME Java uses its GTK look, whose chooser does not take the test's programmatic choice; with the Metal look (`-Dswing.systemlaf`) it passes. A test limitation of the harness on GNOME (a person on GNOME gets `zenity`'s or `kdialog`'s dialog; the toolkit chooser is the fallback when neither is installed, and its GTK look was not checked by hand).
- **Ubuntu GNOME (2026-12-10, `Reflux-QA-Ubuntu-26.04`, **VM**):** `ChooserKeysWindowTest` 3 of 3 at 1920 × 1200 with the fix; the person's check with the packaged `1.0.0-rc.1` qualification `.deb` (Search, "abc", minimised, Reflux launched again, "xyz"): the field read "abcxyz", with another window (Ubuntu's crash-report dialog) in front while Reflux was minimised; the full window suite 175 tests, 1 failed (`FirstRunTest`, the GTK look, a test limitation), 18 skipped ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/ubuntu)).
- **RC 1 Part 6 (2026-12-10; [earlier runs](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/stage3/EARLIER-RUNS.md)):** the full window suite on the physical laptop, in a nested GNOME 50 and a nested KWin 6.6.7 (off-screen).
  - **GNOME:** 181 tests, 1 failed: `FirstRunTest`, Part 5's limitation under GTK's chooser.
  - **Its cause:**
    - Java's GTK look drops a folder given in code to a folder-only chooser (`setSelectedFile` leaves the selection empty, and approving returns nothing).
    - A person types or picks the folder into the name field and presses Open, which the look accepts: checked with a plain chooser, typed path returned.
    - Opening a folder and pressing Open with an empty name field does nothing, as in GTK's own chooser.
    - So it was the harness, not the product. Reflux's own path on GNOME is `zenity`; this chooser is the last fallback.
  - **The fix:** `NativeDialogs` now answers it as a person does. `FirstRunTest` and `ChooserKeysWindowTest` passed on GNOME, and the KWin suite (with them) 180 tests, 0 failed.
  - **`PlayerChromeResizeTest`:**
    - its real pointer (XTest) blocks under KWin's Xwayland, as GNOME's remote-interaction prompt did in Part 5;
    - the test is unchanged, and it was excluded only from the KWin run;
    - recorded as a test limitation.
- **Status:** Verified (Linux VM), RC 1 Part 5 Phase 1 (2026-12-10): reproduced in the CachyOS VM's GNOME session, fixed, and the fix passed there, on KDE Plasma and on Ubuntu GNOME, in the test and in a person's steps on all three, and in all three desktops' full window suites; Windows' full `./gradlew check` passed with it. `PlayerChromeResizeTest`'s GNOME prompt remains a test limitation (above), for the developer · **Last updated:** 2026-12-10

<a id="b-161"></a>
### B-161: Linux: full-screen playback on a 4K screen drops about one frame in 90

- **Category:** Bug (playback, performance) · **Priority:** Medium (steady, about 1 % of frames on one kind of screen; no stall, sound and sync unaffected)
- **How found:** RC 1 Part 3, second session, 2026-12-08, C2: the window harness on the physical laptop, `rc-1` at `94b14f4` (B-159's `opengl-pbo=yes` in force), C1's file (H.264 1080p 23.976, AAC 48 kHz), 30 minutes untouched in full screen on the HDMI screen (4096 × 2304, 143.85 Hz), `vaapi-copy` on Intel, `REFLUX_PLAYBACK_TIMING=1`.
- **Measured:** `dropped(vo)` 498 (476 after the first minute: about 164 per 10 min, 2 to 3 in every 10-second sample, from start to end, not in bursts); draws 230 to 238 per 10 s (the film's rate); longest gap between draws after the first minute 83 ms; A/V offset ≤ 0.007 ms; memory and render time flat; no decoder drops. C2's criterion is ≤ 1 output drop per 10 min ([log](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux/second-session/c2-fullscreen-30min.log)).
- **Against:** C1 (windowed, the same file and screen, `5e2b2a2`, before the buffer change): 0 drops in 30 min. Windowed after the change: 0 drops in every run (D4 90 s, E8 60 s across both screens, D8, the per-codec 20 s runs).
- **Diagnostic (RC 1 Part 3, final session, 2026-12-08, the developer's authorisation for exactly two runs):** the same file, harness and full screen, 5 minutes each (C2's drops were steady at 2 to 3 every 10 s, so 4 minutes after the first separates the cases), `opengl-pbo` set for the run by a temporary, uncommitted edit in a scratch worktree of `c3756a9` and read back from the engine ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux/b161)):

  | Run | Screen, its GPU | `opengl-pbo` | Drops after the first minute | Max A/V offset | Longest gap after 1 min |
  | --- | --- | --- | --- | --- | --- |
  | C2's same span | HDMI 4096 × 2304 at 143.85 Hz, driven by NVIDIA | yes | 60 in 4 min | 0.007 ms | 83 ms |
  | 1 | HDMI, the same | **no** | 89 in about 4 min | 0.019 ms | 147 ms |
  | 2 | Laptop panel 3840 × 2400 at 164.97 Hz, driven by Intel | yes | **0** | 0.037 ms | 90 ms |

  Reflux renders on Intel in all three (Mesa, ARL), `vaapi-copy`, `vo=libmpv`, no decoder drops, memory and render time flat.
- **Interpretation:** turning the buffer off did not remove the drops; moving to the panel did. A **display-specific correlation**: full screen on the HDMI screen, which the NVIDIA GPU drives while Intel renders (frames cross GPUs), at 4096 × 2304 and 143.85 Hz. **Not a likely `opengl-pbo` regression.** Two runs show a correlation, not a cause: the cross-GPU path, the resolution and the refresh rate were not separated.
- **RC 1 Part 5, Phase 1 (2026-12-10; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b161)):** in `Reflux-QA-CachyOS` (**VM**, GNOME 51.2), one 10-minute full-screen run at 1280 × 800 (60 Hz) counts: 1 frame dropped after the first minute, no decoder drops, A/V within 0.1 ms, no stall or clock catch-up over the run (the host's CPU 26 %, above the protocol's 20 %). The other eleven runs of the planned twelve (windowed and full screen, 1280 × 800 and 4096 × 2160, the VM's closest mode to 4096 × 2304) did not run or did not finish: the guest stalled, and VirtualBox runs here through Hyper-V, under which the guests' clocks fall a minute behind every few minutes even with one VM on a quiet host ([env](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/env)), so a frame-pacing comparison in these VMs is not a qualification. **Disposition: hardware-specific, not testable** (the NVIDIA-driven 4K HDMI screen at 143.85 Hz); the VM comparison is blocked by the environment. Nothing shows B-161 gone.
- **RC 1 Part 5 closed (2026-12-10):** carried to RC 1 Part 6 (Linux qualification and stabilisation) with its status unchanged ([handover](history/RC1-REHEARSAL.md#linux-handed-to-part-6)); whether it blocks RC 1 is decided after Part 6.
- **RC 1 Part 6 (2026-12-10; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b161)): not reproduced in its exact condition, physical, on screen.**
  - **The condition:** C2's film (H.264 1080p 23.976, local) played full screen on the HDMI screen (4096 × 2304 at 143.85 Hz, driven by NVIDIA) while Intel draws, `vaapi-copy`, `REFLUX_PLAYBACK_TIMING=1`. Each run lasted 5 minutes, as in Part 3's diagnostic. B-159's fix was off in two runs and on in two, alternating.
  - **Results:**

    | Run | B-159's fix | Drops in the first minute | After it (4 min) | Longest gap after it | Draws per 10 s |
    | --- | --- | --- | --- | --- | --- |
    | 1 | off | 5 | **0** | 83 ms | 239–241 |
    | 1 | on | 5 | **0** | 84 ms | 239–241 |
    | 2 | on | 8 | **0** | 83 ms | 239–241 |
    | 2 | off | 5 | **4** | 83 ms | 234–241 |

  - **Part 3, same span:** 60 and 89.
  - **Two 10-minute holds with the fix** (B-159's E1 and E2, other films, the same screen): 7 and 0 drops after the first 20 s.
  - **What changed since Part 3:** the same laptop, screen, kernel, Mesa and libmpv. NVIDIA's libraries are now 595.112 against its 595.99.02 kernel module (Part 3: 595.99.02 throughout; an update waiting for a reboot). GNOME Shell still drives the HDMI screen through NVIDIA's GBM. Whether that difference is why the drops are gone is not established.
- **Status:** **Not reproduced** (RC 1 Part 6: VERIFIED NON-REPRODUCTION in its exact condition, physical, on screen, 4 runs of 5 minutes and 2 of 10; not fixed, cause not established). Remains Medium if it returns; not a release blocker in Part 6's verdict · **Last updated:** 2026-12-10

<a id="b-162"></a>
- **RC 1 Part 7, Phase 7.1 (2026-12-11; [results](history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline)): still open, still not fixed; no new run.** The laptop has been rebooted since Part 6 (its NVIDIA module and libraries should now match, a third condition), but it is running Windows and a Windows VM cannot reproduce the condition. A physical retest procedure (4 runs of 5 minutes on the HDMI screen, B-159's fix on and off) is written. Judged not release-blocking on the evidence (Medium; 0 to 4 drops in four recent runs; no stall; sound and sync unaffected), carried as a known issue; the developer's to accept.

### B-162: Hosted CI on `rc-1`: Linux jobs lost to a stalled package mirror and to plugin resolution, and every push re-running every test

- **Category:** CI reliability and cost · **Priority:** Medium (no product effect; Part 3's last commit needed three attempts, about 3 h 15 min, to show green) · **Platforms:** hosted CI, `ubuntu-24.04` jobs on `refs/heads/rc-1`
- **How found:** RC 1 Part 4's CI audit, 2026-12-09, from the GitHub Actions API and job logs ([CI-PERFORMANCE-AUDIT.md, section 13](engineering/CI-PERFORMANCE-AUDIT.md#13-rc-1-part-4-audit-2026-12-09)).
- **Observed:**
  - **The package mirror.** CI 48087328685 (`a0ff9a5`, documentation only), attempt 1: "Install libmpv, FFmpeg, and a virtual desktop" took 64 min 55 s and 74 min 55 s in Linux UI shards 1 and 2, which were cancelled at their 75-minute limit with no test failed; the Linux check's took 51 min. Attempt 2: shard 2's took 51 min. The log shows `us-west-2.ec2.archive.ubuntu.com` answering at about 230 kB/s and an `Ign:` (30 s timeout) per package. Over the last 20 `rc-1` CI runs (330 such steps, carried-over jobs counted again), median 19 s, 90th percentile 50 s; only these four steps (six rows) over 5 minutes. Beta 3 saw the same mirror answer 503, or take 17 to 25 minutes (CI-PERFORMANCE-AUDIT.md, section 12).
  - **Plugin resolution.** Three jobs failed 14 to 16 s into Gradle with `UnknownPluginException: Plugin [id: 'org.jetbrains.kotlinx.kover', version: '0.9.11'] was not found`: CI 48016642150 (`abf0b33`) Linux UI shard 4, CI 48087328685 attempt 2 shard 2, and CI 48071354115 (`c3756a9`) attempt 1's dependency audit. Each restored `main`'s Gradle state from `d034c05` (2026-12-03, before Kover was added on `rc-1` in `8dd7bd4`), so each had to fetch the plugin from the plugin portal. Why those fetches failed (an outage, a rate limit, something recorded in the restored home) is **not established**.
  - **No cache written on `rc-1`.** CI's `cache-read-only` was false only for pushes to `main` and `beta-3` (L1, 2026-11-26), so `rc-1` never wrote its own build cache: `a0ff9a5`, which changed only documentation, ran every UI test again (Linux shards 45 to 68 min, Windows 20 to 27 min).
- **Changes (Part 4, 2026-12-09; `.github/workflows/ci.yml`, `tools/ci/ui-test-shards.txt`, `tools/ci/test_all_checks.py`):** every push writes its branch's Gradle caches (`cache-read-only: ${{ github.event_name != 'push' }}`; pull requests read only); a job restores only its own job's Gradle home (B-123); the package step of the three Linux jobs that have one is limited to 10 minutes, so a stalled mirror fails that step quickly and says so instead of spending the job's limit; Linux shard 3 (65 test minutes, its step up to 68 of 75) gives `PageMotionTest` to shard 1 and `ScreensTest` to shard 4. No test, job, platform, limit or gate removed or loosened. `test_all_checks.py` asserts the job limits exactly as before and the new step limit (each fails on its mutation).
- **Not done:** nothing retries the mirror or the plugin portal (a retry would hide which happened); a cached `.deb` set was not added (more machinery for a rare stall).
- **Hosted (CI 48179370901, `682b834`):** green; both Check jobs 1 min (5.3 and 6.4 before), restored from `rc-1`'s own caches; the UI tests ran (their inputs changed). Linux shard 1's UI step 64.2 min (49.9 one run earlier on the same classes): variance, watched. A Release run's first attempt was lost to Maven Central's 429, a third kind of resolution failure, which a re-run cleared.
- **Hosted (CI 48192160136, `16579b0`, documentation only):** green in 7 min 24 s end to end (CI 48179370901 on `682b834`, whose UI tests changed, took 66 min; before this change every push ran them, documentation only or not); each UI shard 0 to 1 min, its tests taken from `rc-1`'s cache; Check 1 to 2 min; the window tests 7 min; the coverage gate and "All checks passed" green.
- **Status:** Verified (hosted CI) · **Last updated:** 2026-12-09

<a id="b-163"></a>
### B-163: `HomeChoicesTest.theInterfaceSizeScalesWhatRefluxDrawsAndIsKept` left its screen before its saves had run (hosted Windows)

- **Category:** Test reliability · **Priority:** Low · **Platforms:** hosted CI, `windows-2025` (UI shard 4)
- **How found:** CI 48156441614 (`b185284`), the first push of RC 1 Part 4: "Timed out waiting for kept for the next start. Instead: 100" after the test had chosen 125, 100 and 150; 361 tests in the shard, this one failed. The coverage gate and "All checks passed" failed with it, as they should.
- **Investigation (bounded):** `AppState.setUiScale` returns the save's `Job`; the test ignored it and ended its first screen after `waitForIdle`, which does not wait for work on other threads, and the screen's scope is cancelled with it. Locally (physical Windows 11) the test passed 3 of 3, and passed with every library write delayed 300 ms on a single thread; 300 rounds of 125, 100 and 150 saved on real threads kept 150 every time, so out-of-order saves are not the cause and no product defect was shown. The hosted failure was not reproduced; its cause is not proven.
- **Fix (test):** the test keeps the four saves' jobs and waits until all have completed before the screen ends. The assertion is unchanged. `ui/src/jvmTest/kotlin/dev/reflux/ui/HomeChoicesTest.kt`.
- **Hosted:** CI 48179370901 (`682b834`, the fix): Windows UI shard 4 green with the test in it; CI 48192160136 (`16579b0`) green.
- **Status:** Fixed (test), passing in hosted CI; watched · **Last updated:** 2026-12-09

<a id="b-164"></a>
### B-164: A 60 fps film drops about five frames a minute on a 59.95 Hz display (Windows, C4)

- **Category:** Playback (smoothness) · **Priority:** Low, provisional · **Platforms:** W (seen); any display slower than the film
- **How found:** RC 1 Part 4, case C4 (`Sync C4`, H.264 1080p 60, from `tools/qa/make-sync-media.sh`), physical Windows 11, NVIDIA RTX 5060, `d3d11va`, `vo=gpu-next`, `video-sync=audio`, display at 59.951 Hz, `REFLUX_PLAYBACK_TIMING=1`, 2026-12-09.
- **Observed:** windowed, 10 min: 52 frames dropped by the output (48 after the first minute), none by the decoder, A/V offset at most 0.3 ms; full screen, 10 min: 47 (42), none by the decoder, at most 0.0 ms. The criterion "at most 1 per 10 min" is not met. C1, C7 and C8 (23.976 fps) dropped none ([timing summary](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-4-windows/physical/timing-summary.txt)).
- **Explanation (arithmetic, not a defect found in code):** with `video-sync=audio` a 60 fps film on a 59.951 Hz display must lose at least (60 − 59.951) × 600 ≈ 29 frames in ten minutes; the measured rate is within a factor of two of that, and the picture stayed with the sound.
- **Controlled comparison (2026-12-09, physical; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-4-windows/b164)):** Sync C4 for 4 minutes per run, the same file and the same `libmpv-2.dll` (SHA-256 `E52F3F45…90A4`), started by a script with no keyboard or mouse input: Reflux through its own shell and embedded player (`IntegratedPlayerPerfTest`, made to run on Windows for this), and libmpv alone in mpv's own window (a comparator). `d3d11va`, `gpu-next`, `video-sync=audio` throughout.

  | Display | Reflux | libmpv alone | The minimum the rate requires |
  | --- | --- | --- | --- |
  | 59.951 Hz | 10 output drops, 0 decoder, offset 0.003 ms | 11, 0 | about 11.8 |
  | 60 Hz | not run: the driver kept 59.951 Hz when 60 was asked | not run | — |
  | 143.912 Hz | 0, 0 | 0, 0 | 0 |
  | 59.951 Hz, `display-resample` | — | 94 output drops, 138 mistimed, 42 delayed, offset up to 12 ms | — |

  Then Reflux at 143.912 Hz for the C4 length: windowed, 570 s (57 samples) and full screen, 600 s (60 samples; full screen by the developer's observation): no drop, none delayed, offset 0.0 ms, `total-avsync-change` flat.
- **Reading:** Reflux drops what libmpv drops, and both what the rate mismatch requires: the embedding adds nothing. On a display faster than the film nothing drops. Resampling is worse on this machine, so it is not adopted. The overnight runs' extra drops (about 5.3 a minute against 2.9) did not recur under control; their cause is not established.
- **Disposition:** not a Reflux defect as far as can be shown; C4 is judged on a display at least as fast as the film (DECISIONS.md, 2026-12-09), and passes there. No code change.
- **Status:** Not Reproduced (the excess over the rate's minimum; the minimum itself is expected) · **Last updated:** 2026-12-09


<a id="b-165"></a>
### B-165: Choppy, unusable sound while Reflux played in the CachyOS VM

- **Category:** Playback (sound) · **Priority:** not set (the developer's) · **Platforms:** L, seen in a VM only (`Reflux-QA-CachyOS`, VirtualBox 7.2, emulated AC'97 sound, PipeWire 1.6.12; Plasma 6.8.4 on Wayland, Reflux through XWayland)
- **How found:** RC 1 Part 5, Phase 1, 2026-12-09: the developer heard the VM's sound on the development machine's speakers while the B-159 captures played *Sintel* (HEVC Main 10 and H.264, 1080p, AC-3 5.1) through Reflux's integrated renderer with software decoding, and reported it as flaky and not usable for production. The VMs' audio output was then turned off at the developer's request (`VBoxManage controlvm … audioout off`); the guests' sound device stays, so the counters below are unchanged by it.
- **Measured in the guest** (PipeWire's error count for the output device, `pw-top`; Reflux's timing log, `REFLUX_PLAYBACK_TIMING=1`):

  | Run (60 to 90 s of sound each) | Output device errors (xruns) |
  | --- | --- |
  | A test tone (`ffmpeg … -f pulse`), 60 s | none added |
  | `mpv` alone, the same file, 60 s | none added |
  | Reflux, one play, 60 s with the test's start and stop | 21 |
  | Reflux, one play, 90 s, sampled every 3 s | 61 in the first 45 s (about 1.4 a second), then none; its own stream 6; the film's position ran 8.5 % ahead of the clock over the first minute (64.5 s at 60 s), with `video-sync=audio` and the A/V offset at most 0.013 ms |
  | Reflux, two plays in one process, 60 s each | 1 in the first, 4 at the second's start |

- **Condition of the host:** during every run above the Ubuntu QA VM was writing an 8 GB live snapshot and the host had about 3 GB of 31 GB free; the guest itself was 71 % idle. The burst did not recur on the last run, so the cause is not established: the host's load, Reflux's own start-up work, or the two together. Whether a person would hear it on a physical machine is not known; Part 3's physical playback had no sound complaint.
- **Next:** repeat the four runs with the host unloaded (no snapshot in progress); then, if Reflux still adds errors that `mpv` does not, find which part of Reflux's process starves the sound server.
- **Controlled comparison (2026-12-10; [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b165)):** CachyOS KDE, the only VM running, host CPU 13 to 18 %, no VirtualBox stall or clock catch-up over the run. Device errors per 60 s item:
  - Round 1 (Reflux's first play since login): test tone 0, `mpv` with Reflux's settings 1, **Reflux 118**, steadily, about 2 a second for the whole play.
  - Round 2: 0, 0, 7.
  - Round 3: 0, 0, 3.

  Reproduced without host load: Reflux's process causes the dropouts, most on its first play of a session. Cause not established. No physical Linux count exists.
- **RC 1 Part 5 closed (2026-12-10):** carried to RC 1 Part 6 (Linux qualification and stabilisation) with its status unchanged ([handover](history/RC1-REHEARSAL.md#linux-handed-to-part-6)); whether it blocks RC 1 is decided after Part 6.
- **RC 1 Part 6 (2026-12-10; [results](history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation), [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b165)): not reproduced on the physical laptop.**
  - **Method:**
    - **The graph:** a private PipeWire 1.6.2 graph, its only device a null sink (48 kHz, quantum 1024), with the session's real-time scheduling. The developer's speakers and settings were not touched.
    - **The films:** each has a 997 Hz tone as its sound. The sink was recorded sample by sample and checked by `tools/qa/audio-continuity.py` for gaps (1 ms of silence or more) and discontinuities; the analyser found three 20 ms holes planted in a clean tone.
    - **The counters:** `pw-top` read every 3 s.
    - **The order:** the VM's sequence: idle, a tone, `mpv` with Reflux's settings, then Reflux's first, second and third plays in one process.
  - **Results:**
    - **Reflux:** 33 plays, on all cores and on 4 (the VM's count), hardware and software decoding, stereo and 5.1 AC-3. One gap of 21.3 ms (one cycle of the graph, the stream's own error count 1) in one play; no device error in any.
    - **Standalone `mpv`:** on the 5.1 AC-3 film at 4 cores, it had gaps in 2 of its 3 runs: 42.7 ms with 4 device errors, then 490.7 ms with 23.
    - **The VM's figures:** 118, 7 and 3 errors a minute were not seen.
  - **Not covered:**
    - a sound card's own clock and driver (the null sink keeps time by a timer);
    - listening by a person;
    - the VM, which could not run.
- **Status:** **Not reproduced on physical hardware** (RC 1 Part 6: VERIFIED NON-REPRODUCTION on the physical laptop's private sound graph; the VM's own condition ENVIRONMENT UNQUALIFIED). Reflux added no measurable break that `mpv` did not; whether the VM's dropouts were the VM is not established. Not a release blocker in Part 6's verdict · **Last updated:** 2026-12-10

<a id="b-166"></a>
- **RC 1 Part 7, Phase 7.1 (2026-12-11; [results](history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline)): still open; the VM condition was not re-run.** Judging sound needs a person's ears and the VM's sound output, which is off at the developer's request; a counter-only run would repeat Part 5's measurement and prove nothing about what is audible. A procedure for the developer is written. Carried as a known issue (seen in a VM only; not reproduced on physical Ubuntu).

### B-166: Linux: after a seek while paused, the integrated picture can stay black

- **Category:** Bug (playback, picture) · **Priority:** not set (the developer's) · **Platforms:** L, the integrated renderer (`linux-mpv-gl-integrated`); seen in a VM only (`Reflux-QA-CachyOS`, GNOME 51.2 on Wayland, Reflux through XWayland, VMSVGA with Mesa 26.3.1, software decoding). Not known on physical hardware or on Windows
- **How found:** RC 1 Part 5, Phase 1, 2026-12-09, in B-159's same-frame captures (`IntegratedFrameCaptureTest`): each play pauses the film once it plays, seeks it to a fixed time (`seekTo`, exact) and reads the picture. Paused at 30 s (a bright frame), some plays read an entirely black picture, in the texture libmpv draws into and in the window's own pixels, with the player's controls drawn normally over it at 0:30 ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b159)).
- **Measured:** GNOME 51.2: at 30 s, 2 of 20 local plays, 1 of 20 plays streamed from a Jellyfin server, and 1 of 30 further local plays; at 120 s, 0 of 20. KDE Plasma 6.8.4 (same VM): at 30 s, 0 of 20 local plays and **15 of 40 streamed plays**. Every other play's picture was byte-identical to the rest. **It stays:** read again 8 s later, still paused, the black play was byte-identical black (39 other plays: the same picture at both reads).
- **What the renderer logged:** on GNOME at 30 s, the four black plays are exactly the plays in which the renderer drew fewer frames than libmpv announced (one fewer; two in one play) (its release line: for example 18 frames for 19 updates); every other play at 30 s drew one frame per update. libmpv announced the frame after the seek, and the renderer did not draw it; what showed was the last frame drawn before the seek, which at 30 s is the film's black opening. At 120 s, 12 of 20 plays were also one short, with the right picture: which update is missed decides whether it shows.
- **Cause:** libmpv's render API announces a frame through the update callback and waits only a short while for it to be rendered; when no render comes in time it makes that frame its current one itself, counts it as dropped, and no longer reports it (`mpv_render_context_update` returns no `UPDATE_FRAME`). `LinuxGlVideo.draw` rendered only on that flag (or a new texture), so a frame let go this way was never drawn: while playing the next frame hides it, but paused after a seek nothing follows and the picture stays on the frame before the seek. **Shown:** with libmpv's `frame-drop-count` recorded per play (KDE, 20 streamed plays at 30 s, `kde-stream-drops-*`), every play from the second on whose count went 0 → 1 after the seek was black, and every play whose count stayed 0 was right (the first play of each batch starts with the count left from before and is read apart).
- **Fix:** `LinuxGlVideo.draw` also renders when libmpv has called back since the last draw (`shouldRender`); with no frame pending, libmpv's render call redraws its current frame, which is the one it let go. `LinuxGlVideoTest.aFrameAnnouncedIsDrawnEvenAfterLibmpvLetItGo` pins the rule. **After** (KDE, the same 20 streamed plays at 30 s, `kde-stream-fixed-*`): **20 of 20 right**, frames drawn equal to updates in every play, including one play in which libmpv dropped the frame after the seek (0 → 1) and the picture was still right ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b159)). Before the fix, 15 of 40 in the same conditions; at that rate, 20 right plays in a row would happen by chance about 8 in 100,000 times.
- **Not established:** whether a person meets it outside the harness (a paused seek, then waiting) and on physical hardware: the same render API path is used everywhere on Linux, so it is expected to; Part 3's physical results did not report it.
- **After, GNOME** (2026-12-10, GNOME 51.2, the fix plus clearing its flag when a playback ends; [evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b159/README.md#b-166-after-the-fix-gnome)): **70 of 70 right**, at the first read and again 8 s later, every texture byte-identical to the frame of its time (`98fd0e79cd` at 30 s, `ed70864f36` at 120 s): 30 local plays and 20 streamed at 30 s, 10 local at 120 s, and 10 with the event thread held 1.5 s right after the seek (`REFLUX_CAPTURE_STALL_MS=1500`, a new mode of the capture test that makes libmpv let the frame go on purpose). **21 of the 70 had a drop after the seek** (`frame-drop-count` rising: 2 local and 5 at 120 s and 5 streamed by chance, 9 forced), the case that was black before the fix; all 21 right. Without a forced stall every play drew one frame per update; in the forced plays libmpv announced one or two frames more than were drawn (the ones it dropped), and the picture was still right. Three batches that overlapped a VM stall are not counted.
- **Workaround (before the fix):** not tested; playing on, or another seek, would be expected to draw the next frame.
- **Status:** Verified (Linux VM), RC 1 Part 5 Phase 1 (2026-12-10): reproduced and fixed in the CachyOS VM, where it was found; after the fix 20 of 20 streamed plays on KDE and 70 of 70 on GNOME were right, 21 of them with libmpv's drop after the seek forced on purpose ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/b159)). Not known on physical hardware · **Last updated:** 2026-12-10

<a id="b-167"></a>
### B-167: Linux, KDE Plasma: in full screen the content keeps the windowed size, a strip left at the right and bottom

- **Category:** Bug (window, picture) · **Priority:** not set (the developer's) · **Platforms:** L, KDE Plasma 6.8.4 on Wayland with Reflux through XWayland; seen in a VM only (`Reflux-QA-CachyOS`, 1280 × 800, scale 1). Not seen on GNOME (Part 3's physical laptop, Phase 1's VMs)
- **How found:** RC 1 Part 5, Phase 1, 2026-12-09: the window-test suite in the KDE session failed four tests (`EmbeddedPlaybackTest` and `MiniPlayerWindowTest` at "Timed out waiting for fullscreen", `BrowsingWindowTest.aControllerBrowsesTheRealWindow`, `OfflineWindowTest.aSeasonIsKeptAndPlaysFromItsCopyInTheRealWindow`), the same with and without Phase 1's changes (`1b421f5` unchanged, run alone without a VM stall) ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix)).
- **What a person sees:** playing in full screen, KWin makes the window full screen (`_NET_WM_STATE_FULLSCREEN`, 1280 × 800, no title bar), but Java still reports the title bar's insets (top 25, sides and bottom 5), so Reflux lays its content out at the windowed size: the picture is drawn in 1270 × 770 at the top-left corner, leaving a 10-pixel black column on the right and centring the film 15 pixels high ([screen](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/kde-fullscreen-playing-picture-1270x770.png), [right edge, 4×](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/kde-fullscreen-right-edge-x4-crop.png)). The controls are laid out in the same area.
- **Investigation (2026-12-10):** KWin's own state for the window, read every half second during `EmbeddedPlaybackTest` (`xprop`, [watch](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/b167/b167-before-xwatch.txt)): windowed, `_NET_FRAME_EXTENTS` 0, 0, 28, 0 (a 28-pixel title bar, no side borders); in full screen `_NET_WM_STATE_FULLSCREEN`, `_NET_FRAME_EXTENTS` 0, 0, 0, 0, the window at 0, 0, 1280 × 800. KWin is right throughout. Java's insets stay at top 25, sides and bottom 5, which match neither, so the toolkit keeps insets of its own instead of KWin's frame. GNOME (Mutter) in the same VM: full screen fills the screen, `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` pass.
- **Fix:** `Fullscreen.set` on Linux checks the window for a second after entering full screen; when the window is at the screen's size and Java still holds insets, it grows the bounds by exactly those insets (`fullscreenBoundsFor`), so the content Java derives is the whole screen. Where Java reports no insets (GNOME) or the window is not at the screen's size, nothing changes; Windows has its own path, unchanged. `FullscreenBoundsTest` pins the arithmetic (4 tests). **After, KDE in the VM:** `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` passed 3 of 3 runs at 1280 × 800 (all eight steps of the playback test, including resume, Up Next, restart and close-saves, which had never been reached on KDE); KWin's state shows the window full screen at 1280 × 800 and back at its windowed place afterwards ([watch](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/b167/b167-patch-xwatch.txt)); the screen and the window's own pixels show the film across the whole width, letterboxed and centred ([screen](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/kde-fullscreen-after-b167-patch-screen.png), [window, 1280 × 800](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/kde-fullscreen-after-b167-patch-window.png)). The whole KDE window suite at 1920 × 1200 with every Phase 1 fix: 175 tests, 0 failed, 19 skipped.
- **The other two KDE failures are not this:** `BrowsingWindowTest.aControllerBrowsesTheRealWindow` and `OfflineWindowTest` fail at 1280 × 800 because Reflux sizes its first window to at most 0.9 of the screen (1152 dp wide), which is the tablet layout (a rail, no sidebar to shrink; the episode's download mark below the fold), while the tests assume a desktop-sized window (CI's virtual screen is 1600 × 1000). Both pass at 1920 × 1200, on GNOME and on KDE. A test assumption, not a product defect.
- **Not established:** why Java keeps its own insets under KWin through XWayland (a JDK matter, not investigated); a physical KDE installation.
- **RC 1 Part 6 (2026-12-10):** the "not established" above appears to be [B-168](#b-168)'s cause. Java's toolkit takes KWin for a window manager that reparents, so under KWin on Wayland it guesses its insets instead of reading KWin's frame. With B-168's fix it reads them (top 36 from `_NET_FRAME_EXTENTS`, in a nested KWin 6.6.7). This entry's full-screen correction is kept. With both in place, `EmbeddedPlaybackTest`, `MiniPlayerWindowTest` and `FullscreenBoundsTest` passed in the nested KWin. Status unchanged.
- **Status:** Verified (Linux VM), RC 1 Part 5 Phase 1 (2026-12-10): reproduced and fixed in the CachyOS VM, where it was found (KWin's state read before and after, `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` on KDE, screenshots; the KDE window suite at 1920 × 1200 175 tests, 0 failed). Not tried on a physical KDE installation · **Last updated:** 2026-12-10

<a id="b-168"></a>

### B-168: Linux, KDE Plasma: a resize by the window manager (maximise, keyboard resize) never reaches Reflux's content

- **Category:** Bug (window) · **Priority:** not set (the developer's) · **Platforms:** L, KDE Plasma 6.8.4 on Wayland with Reflux through XWayland; seen in a VM only (`Reflux-QA-CachyOS`, 1920 × 1200, scale 1). **Not on GNOME** in the same VM: maximised through Mutter, the content follows the frame to 1920 × 1134 ([maximised, GNOME](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/gnome-m8-maximised-rc1.png))
- **How found:** RC 1 Part 5, Phase 1, 2026-12-10, M8 (window states) with the `1.0.0-rc.1` qualification tarball launched from its menu entry.
- **What a person sees:** maximising Reflux (Meta+PgUp, or KWin's own request) makes KWin's frame fill the screen (`_NET_WM_STATE_MAXIMIZED_VERT`/`_HORZ`, the window 1920 × 1142), but Reflux's content stays at the size it had (1350 × 830) in the top-left corner, the rest of the frame black ([maximised](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/kde-b168-maximised-rc1.png); [normal](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/kde-m8-normal-rc1.png)). It stays so after 15 s, after restoring and maximising again, after a resize requested through `xdotool windowsize` and after KWin's keyboard resize (Alt+F8): Java's own child windows (`sun-awt-X11-XCanvasPeer` 1350 × 830, its content window 1360 × 860 at −5, 3, the insets Java guesses) never follow the frame. Resizes Reflux asks for itself work (its first window, full screen with B-167's fix, the window tests' own sizes: the KDE window suite passed at 1920 × 1200).
- **Not from Phase 1:** the released `0.9.0-beta.3` tarball (`7113a04`, from the GitHub release, checksum verified) does the same in the same session ([maximised](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/matrix/screens/kde-b168-maximised-beta3.png)). KWin names itself (`_NET_WM_NAME` "KWin" on the supporting window) and reports the frame correctly (`_NET_FRAME_EXTENTS` 0, 0, 28, 0).
- **Likely the same family as B-167:** Java's X11 toolkit keeps its own idea of the frame under KWin through XWayland (insets 25/5/5/5 where KWin's frame is 28 at the top only) and does not take KWin's new geometry. Not established: whether Java receives KWin's configure events at all, which window manager Java's toolkit believes it is under, and whether a physical KDE installation behaves the same. Not investigated further in Phase 1.
- **RC 1 Part 5 closed (2026-12-10):** carried to RC 1 Part 6 (Linux qualification and stabilisation) with its status unchanged ([handover](history/RC1-REHEARSAL.md#linux-handed-to-part-6)); whether it blocks RC 1 is decided after Part 6.
- **RC 1 Part 6 (2026-12-10; [results](history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation), [evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/b168)): cause found and fixed.**
  - **Reproduction, without the VMs** (not reachable in Part 6):
    - KWin 6.6.7 from Ubuntu's packages, unpacked into a private folder and run nested (`kwin_wayland --virtual --xwayland`, 1920 × 1200) on the physical laptop.
    - Reflux maximised there showed the exact symptom.
    - A plain Java `Frame` with no Reflux code did the same: Java reported the window maximised, and the frame and its content kept the old size.
  - **Cause:**
    - Java's X11 toolkit recognises KWin by name (its window-manager id 8) and assumes it puts every window in a frame window of its own (reparents).
    - Until a window is reparented, `XDecoratedPeer.handleConfigureNotifyEvent` drops every size the window manager gives it; the toolkit's log says "visible but not reparented, skipping".
    - KWin on Wayland manages XWayland's windows without reparenting, so every KWin resize was dropped.
    - The same assumption makes Java guess its insets (25/5/5/5) instead of reading KWin's frame (`_NET_FRAME_EXTENTS`), probably the source of [B-167](#b-167)'s strip as well.
    - GNOME's XWayland window manager reparents, which is why GNOME was unaffected. KWin on X11 also reparents.
  - **Fix:** `LinuxWindowManager.kt`, `followKWinResizes()`, called from `runReflux` before the first window.
    - It sets the toolkit's switch for window managers that do not reparent, which `_JAVA_AWT_WM_NONREPARENTING` also sets.
    - It applies only to a Wayland session with Java's X11 toolkit and KWin as the window manager, when the user has not set the variable. `REFLUX_KWIN_RESIZES=0` leaves the toolkit as it was.
    - With it, the plain `Frame` followed the maximise (1920 × 1200, content 1920 × 1164, KWin's insets) and the restore.
  - **Tests:** `KWinResizeTest` (unit: when the switch is set and when not) and `KWinMaximiseWindowTest` (window test, KWin on Wayland only):
    - three maximise and restore cycles and a resize by the window manager;
    - each checks the content pane against the window less its insets, not only the frame.
  - **Results in the nested KWin:**
    - with the fix, passed;
    - with `REFLUX_KWIN_RESIZES=0`, failed with this issue's symptom ("window 1360x860, insets 25/5/5/5, content 1350x830, work area 1920x1200");
    - with the fix again, passed;
    - in the full window suite on KWin, `EmbeddedPlaybackTest`, `MiniPlayerWindowTest` and `FullscreenBoundsTest` (B-167's correction) also passed.
  - **Not tested:** KDE Plasma 6.8.4 (the VM's), a physical KDE installation, a scaled KDE desktop, moving between screens under KWin.
- **Status:** **Verified (KWin 6.6.7, nested on the physical laptop; off-screen)**, RC 1 Part 6 (2026-12-10): reproduced, cause found, fixed and the fix checked with and without it in the environment where it was reproduced. Not a physical KDE installation, and not Part 5's Plasma 6.8.4. Before Part 6: Not Started · **Last updated:** 2026-12-10

<a id="b-169"></a>
### B-169: Android phone: typing in Search while the mini-player is open shows the video as a strip and no results

- **Category:** Search, Playback (mini-player) · **Priority:** not set (the developer's) · **Platforms:** A (phone), seen on the emulator `Reflux_Phone` only (**emulator**)
- **How found:** RC 1 Part 5, Phase 2, 2026-12-10, while capturing the RC 1 store screenshots with LaunchFrame (the debug build of `rc-1` at `dd2a4ae`, a throwaway Jellyfin library).
- **What a person sees:** with a film in the mini-player, opening Search and typing a letter shows the video as a wide strip above the on-screen keyboard and a black area where the results should be (2 of 2 tries). Back, which hides the keyboard, brings the normal Search page back with the mini-player. With the player closed, Search behaves normally.
- **Not known:** whether it happens on the physical phone, on a tablet, or in Beta 3. It was not investigated: Phase 2 records it.
- **RC 1 Part 7 (2026-12-11):** listed under Known issues in `1.0.0-rc.1`'s changelog (emulator only, not tried on a physical phone, not investigated). No physical phone was attached. Status unchanged: Not Started.
- **Cause (2026-12-13):** while the system's keyboard is up on a phone the mini-player leaves the page, and with it the place kept for its picture. `AppState.videoFrame` took a missing place to mean "not laid out yet" and gave the picture the whole window, over the page.
- **Fix (2026-12-13):** `AppState.typingOnPhone` says that the keyboard has the bottom of a phone's screen. The picture is then out of sight and plays on, the destinations and the mini-player step aside, and the page gets the room they had. All come back with the keyboard put away.
- **Tests:** `PhoneSearchTest.threeResultsAreInSightWhileTypingWithTheMiniPlayerOpen` (automated). With the fix taken out it fails: the picture is at 0, 0, 360 × 740, the whole window.
- **On the emulator (2026-12-13):** `PhoneSearchOnDeviceTest` on `Reflux_Phone` (Android 16, **emulator**, debug build of `75974bd`): while typing, the film covers none of the screen (0.000; 0.251 in the full player before) and five results are in sight above the system's keyboard.
- **On a physical phone (2026-12-13):** the same test on the Nothing Phone (2a), Android 17, debug build of `7a7dea9`: 0.250 in the player, 0.000 while typing, five results in sight.
- **Status:** Verified (physical) · **Last updated:** 2026-12-13

<a id="b-170"></a>
### B-170: Arch package: on a system with no font installed, Reflux stops at start

- **Category:** Packaging (Linux, Arch) · **Priority:** not set (the developer's) · **Platforms:** L (Arch Linux and Arch-based), the package made in RC 1 Part 8 (**container**)
- **How found:** RC 1 Part 8, Phase 8.4, 2026-12-11, by the package lifecycle test (`tools/packaging/linux/lifecycle.sh`) in the `archlinux`, `cachyos/cachyos` and `manjarolinux/base` containers. The package was built from the `1.0.0-rc.1` archive of `ff92770` plus the uncommitted Part 8 work.
- **What happens:** Reflux logs "started", then the bundled Java runtime finds no font. It stops with "Fontconfig head is null, check your fonts or fonts configuration" and "Could not load font" (3 of 3 containers, before and after upgrade). The `.deb` and the RPM do not have this, because Debian's and Fedora's fontconfig packages bring a font with them. Arch's does not.
- **Cause:** the PKGBUILD declared `fontconfig` and `freetype2` but no font. A desktop installation almost always has fonts, so this shows on a minimal system. It is a missing dependency all the same.
- **Fix:** `depends` gains `ttf-dejavu` (`desktop/app/packaging/linux/arch/PKGBUILD`). A first fix depended on the virtual `ttf-font`. Arch and Manjaro then passed, but CachyOS still stopped. pacman's default provider for `ttf-font` is `gnu-free-fonts`, which has OpenType (CFF) fonts only. On CachyOS, Reflux stopped with only that font installed and started once `ttf-dejavu` was added (tested side by side, 2026-12-11). DejaVu is also the font Debian's fontconfig brings. No application change.
- **Tests:** the lifecycle test is the regression test. Its start step fails on the missing font, and it runs on every push in the release workflow for Arch (Phase 8.8).
- **Verification (container, 2026-12-11):** with `ttf-dejavu`, all 27 lifecycle checks pass in the `archlinux`, `cachyos/cachyos` and `manjarolinux/base` containers. Reflux starts and decodes its probe samples on each ([Phase 8.4](history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers); logs in `docs/verification/rc-1-part-8-linux/lifecycle/`). Not run in a desktop VM: an Arch desktop always has fonts, so a VM would not exercise the condition.
- **Status:** Fixed (automated, container) · **Last updated:** 2026-12-11

### B-171: Linux: a server or share sign-in kept in the keyring loses its token when Reflux restarts

- **Category:** Bug (Linux, secure storage) · **Priority:** not set (the developer's); proposed High, as a candidate release blocker for Linux · **Platforms:** L, every Linux desktop where Reflux uses the Secret Service
- **How found:** RC 1 Part 8, desktop qualification, 2026-12-11, in the disposable VM `Reflux-P8-ubuntu-26.04-disposable` (Ubuntu 26.04, GNOME 50 on Wayland, GNOME Keyring, libsecret 0.21.7), with the `1.0.0-rc.1` `.deb` of `ff92770` and the project's throwaway Jellyfin 12.4.0 (`tools/ci/jellyfin-test-server.sh`).
- **What happens:** signing in to Jellyfin works, and so does playback in the same session (DIRECT_PLAY, authenticated). After Reflux restarts, the source and its films are still listed, but Play does nothing: no message, no line in the log, and no request reaches the server (the server's session list shows no activity from Reflux after the sign-in). Reproduced twice. Signing in again makes it play until the next restart.
- **Cause:** Reflux keeps a connection as `key=value` lines (`server=`, `serverId=`, `user=`, `token=`, `device=`; Jellyfin, Plex, SMB and WebDAV all use this form) and writes it with `secret-tool store`, the secret on standard input (`SecretServiceStore.write`, `desktop/engine/.../SecretStores.kt`). This `secret-tool` stores only the first line of what it reads. In the VM, the item Reflux wrote held 27 bytes of the form `server=http://…:8096`, with no token. A test value of three lines stored with `secret-tool store` came back as its first line, both through `secret-tool lookup` and through libsecret's own API. The same value stored through libsecret's API came back whole through `secret-tool lookup`. So the loss is in `secret-tool store`, not in reading. After a restart the source opens with an address and no token, and nothing reports it.
- **Reproduced on Arch (VM, the same day):** `Reflux-P8-arch-disposable`, GNOME Keyring 51.1, libsecret 0.21.8.2, the Arch package. HEVC Main10 played from Jellyfin in the sign-in session. After a restart the item held 27 bytes, one line (`server`), and Play did nothing. A three-line test value also came back as its first line. Fedora 45 could not be tested: no keyring could be made there under automatic login (B-172).
- **Not affected:** Windows (Credential Manager through its API); a Linux session without a Secret Service (sign-ins are kept for the session only, by design, A-09).
- **Why earlier runs missed it:** the credential tests replace `secret-tool` with a fake runner or store one-line values, and earlier VM walks did not restart Reflux after a server sign-in with a working keyring.
- **Cause, corrected (2026-12-12, [root cause](history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)):** the loss is in GNOME Keyring's unencrypted keyring, not in `secret-tool`. A keyring given an empty password is kept as a text file whose secrets are written without escaping, so only the first line is read back. libsecret's own API loses the rest in the same way there. An encrypted keyring keeps every byte. Reproduced on Ubuntu 26.04 and 24.04, Debian 13, Fedora 45 and Arch (containers: 81 bytes in, 34 out).
- **Fix (`46b4367`):** a connection is written as one line (`reflux-b64:v1:` and Base64) and read back; one that does not come back whole is refused and what was there before is put back. An entry from before is read as it is. At start, a source whose connection opens empty or incomplete asks to be signed in to again; nothing is deleted. A keyring that cannot be read is never taken for a lost sign-in. Play says to sign in again.
- **Tests:** `SecretServiceStoreTest`, `ProcessRunnerTest`, `CredentialStorageTest`, `SourceConnectionsTest`, `AppStateTest`; `SecretServiceLiveTest` through a real GNOME Keyring, encrypted and not, across its restart, on every CI run (`tools/ci/secret-service-check.sh`).
- **Found while verifying:** on Fedora 45 (`oo7`), the first version of the fix took a locked keyring for a lost sign-in. Fixed in `ead7b52`, which asks the keyring whether it is locked.
- **Verification (VM, 2026-12-12, [qualification](history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)):** disposable VMs of Ubuntu 26.04 and 24.04 (`bbbba9e`), Debian 13, Fedora 45 and Arch (`ead7b52`), each over the package of `0831460`. On the four with GNOME Keyring the old build's item held 27 bytes, and the source asked for a sign-in after the upgrade. The new item held 306 bytes and survived restarts of Reflux and of the machine, and the film played from the server. On Fedora the old item was whole and went on working. CachyOS and Manjaro: containers only.
- **Status:** Verified (Linux VM) · **Last updated:** 2026-12-12

### B-172: Linux: the first sign-in fails while the keyring asks for a new keyring's password

- **Category:** Bug (Linux, secure storage) · **Priority:** not set (the developer's); proposed Medium · **Platforms:** L, a session with a Secret Service but no default keyring yet (for example after an automatic login, or on a new account)
- **How found:** RC 1 Part 8, desktop qualification, 2026-12-11, in `Reflux-P8-ubuntu-26.04-disposable` and `Reflux-P8-fedora-45-disposable` (**VMs**), GDM automatic login, so no login keyring had been made.
- **What happens:** at the first Jellyfin sign-in GNOME Keyring asks for a password for a new "Default keyring". Ten seconds later Reflux gives up: "That couldn't be connected. Try again…" and the log has `secret-tool store failed (-1): timed out`. Someone choosing a password and typing it twice takes longer than that. The prompt stays on screen after Reflux has given up.
- **Fedora 45 (VM, the same day):** worse. Fedora 45's Secret Service is `oo7-daemon` 0.7.3. Under automatic login it has no default keyring and shows no prompt; it refuses the store at once ("CLI prompter failed: … NameHasNoOwner"). Reflux then shows the same message, and server sign-in is impossible in that session. A password login, where `pam_oo7` opens the login keyring, was not tested.
- **Cause:** every `secret-tool` call is stopped after 10 seconds (`ProcessRunner`, `SecretStores.kt`), including a store the keyring is waiting on the user for. And when the Secret Service answers at start but refuses to store, Reflux has no fallback: it fails the sign-in rather than keeping it for the session (A-09's behaviour when no Secret Service answers).
- **Workaround:** create the keyring first (Passwords and Keys), or sign in again once the keyring exists. In the VM the sign-in then worked.
- **Fix (`46b4367`):** storing waits up to 120 seconds for the person to answer the keyring (reading and deleting still stop after 10). A store that is refused has its own message: the sign-in was not kept, and what to do. No unlock system, no change to PAM or the keyring, no storage in the open.
- **Verification (VM, 2026-12-12):** Ubuntu 26.04: with no keyring, GNOME's prompt was left for about 40 seconds, then answered; the sign-in completed ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-10-keyring/ubuntu-26.04/b172-prompt.png)). A first password login, where PAM makes the keyring, also works and is kept across a restart. A password login works on Ubuntu 24.04 and Arch too. Fedora 45: under automatic login the store is refused at once, Reflux reports secure storage as the problem, and nothing is kept; with a password login the sign-in works and is kept ([qualification](history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)).
- **Outside Reflux's reach:** Fedora 45 under automatic login, as above. Debian 13: in the first session of a new account, GNOME Keyring 48 does not serve the keyring it has just made, and plain `secret-tool store` hangs too; Reflux gives up after 120 seconds, and the next login works.
- **Status:** Verified (Linux VM) with GNOME Keyring; where the desktop's keyring refuses, documented ([LINUX-PACKAGES.md](release/LINUX-PACKAGES.md)) · **Last updated:** 2026-12-12

### B-173: LINUX-PACKAGES.md: after an archive Reflux, the menu keeps opening the archive's copy

- **Category:** Documentation (Linux packages) · **Priority:** not set (the developer's) · **Platforms:** L, any package installed by someone who ran the archive first
- **How found:** RC 1 Part 8, desktop qualification, 2026-12-11, in `Reflux-P8-ubuntu-26.04-disposable` (**VM**). The Phase 8.7 container test started `/opt/reflux/bin/Reflux` directly, so it could not see what the menu does.
- **What happens:** the archive's Reflux writes `~/.local/share/applications/reflux.desktop`. The package installs `/usr/share/applications/reflux.desktop`. Both have the same ID, so the menu shows one entry, the per-user one, and it opens the archive's Reflux (GIO resolves `reflux.desktop` to the per-user file). The packaged Reflux removes that entry only when it is itself started, which the menu never does. The guide's troubleshooting row said "Two Reflux entries in the menu", which is not what happens.
- **Fix:** the troubleshooting row now describes this and its remedy: start `/opt/reflux/bin/Reflux` once, or delete the per-user file. Verified in the VM: after one direct start the per-user entry was gone, and the menu then opened the packaged Reflux.
- **Status:** Fixed (VM, documentation) · **Last updated:** 2026-12-11

### B-174: Linux: a keyring unlocked after Reflux has started is read only at the next start

- **Category:** Bug (Linux, secure storage) · **Priority:** not set (the developer's); proposed Low · **Platforms:** L, an automatic login with a keyring that has a password
- **How found:** RC 1 Part 8.10, 2026-12-12, in `Reflux-P8-ubuntu-26.04-disposable` (**VM**).
- **What happens:** Reflux starts and the desktop asks for the keyring's password. Answered after the 10 seconds a read may take, the keyring opens but the source stays disconnected until Reflux is started again. Play says "This can't be played right now. Jellyfin isn't connected."; the film is not marked as unavailable. The log names the keyring. While it is locked, GNOME can ask more than once, and the start is slower (about 20 seconds more on Debian 13). Nothing is lost, and the sign-in is there at the next start.
- **Cause:** sources are opened once, at start (`SourceRegistry.load`); nothing opens them again when the keyring answers later.
- **Workaround:** start Reflux again after unlocking, or log in with a password.
- **Fix:** not made. One direction: open such sources again in the background, with the time a store is given.
- **Status:** Open · **Last updated:** 2026-12-12

## Beta 4 planning findings (2026-12-13)

Found or reported while Beta 4 was planned ([Stage 1](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/README.md)). Nothing here is fixed, and nothing was reproduced on a device in that stage. The kinds are kept apart on purpose: a wish for the interface is not a defect, and a cause read in the code is not a reproduction. Priorities are the ones of the named records. Findings that stayed observations are in the [register](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/ISSUE-AND-FINDING-REGISTER.md).

| ID | Finding | Kind | Records |
| --- | --- | --- | --- |
| [B-175](#b-175-android-home-looks-disconnected-for-a-while-after-the-start) | Android: Home looks disconnected for a while after the start | Developer observation; a cause in the code, not reproduced | PERF-04 (measure first), PERF-05 |
| [B-176](#b-176-two-loading-signs-at-the-same-time) | Two loading signs at the same time | Confirmed defect (by reading the code) | UX-23 |
| [B-177](#b-177-home-shows-the-logo-and-loads-again-on-every-return) | Home shows the logo and loads again on every return | Developer observation; cause confirmed in the code | HOME-07 |
| [B-178](#b-178-recently-added-is-in-alphabetical-order-for-a-jellyfin-library) | Recently Added is in alphabetical order for a Jellyfin library | Confirmed defect (by reading the code) | HOME-02, LIB-11 |
| [B-179](#b-179-android-suggestions-in-search-take-about-a-minute) | Android: suggestions in Search take about a minute | Developer observation; a cause in the code, not reproduced | SEARCH-01 |
| [B-180](#b-180-phone-the-search-heading-and-field-scroll-away) | Phone: the search heading and field scroll away | Interface improvement; confirmed by reading | SEARCH-03, SEARCH-06 |
| [B-181](#b-181-phone-the-episode-list-is-crowded) | Phone: the episode list is crowded | Interface improvement; confirmed by arithmetic | DETAIL-04 |
| [B-182](#b-182-cast-portraits-are-cut) | Cast portraits are cut | Confirmed defect (by reading the code) | DETAIL-03 |
| [B-183](#b-183-changing-the-season-is-awkward) | Changing the season is awkward | Interface improvement | DETAIL-05 |
| [B-184](#b-184-changes-between-pages-all-feel-like-the-same-fade) | Changes between pages all feel like the same fade | Interface improvement | UX-24 |
| [B-185](#b-185-downloads-settings-and-profiles-have-a-pale-gradient-behind-them) | Downloads, Settings and Profiles have a pale gradient behind them | Interface improvement; Fixed (D-51: it goes) | UX-28 |
| [B-186](#b-186-smart-downloads-downloads-nothing-by-itself) | Smart Downloads downloads nothing by itself | Feature requirement | DOWN-01, DOWN-04, DOWN-08, DOWN-09, DOWN-10 |
| [B-187](#b-187-smart-offline-gaps) | Smart Offline: gaps | Feature requirement; one technical investigation | DOWN-06, DOWN-11, DOWN-12 |
| [B-188](#b-188-smart-search-gaps) | Smart Search: gaps | Feature requirement | SEARCH-02, SEARCH-04, SEARCH-05, LIB-05, LIB-11 |
| [B-189](#b-189-a-refresh-that-reaches-no-source-says-nothing) | A refresh that reaches no source says nothing | Confirmed defect (by reading the code) | PERF-05, UX-23 |
| [B-190](#b-190-no-copy-of-the-library-is-made-before-its-format-changes) | No copy of the library is made before its format changes | Technical investigation with a confirmed gap; high priority | UPD-09, QA-01 |
| [B-191](#b-191-windows-whether-hdr-is-put-out-is-not-known) | Windows: whether HDR is put out is not known | Technical investigation; not verified | PLAY-03, PLAY-14 |
| [B-192](#b-192-a-key-released-in-another-window-is-taken-for-held) | A key released in another window is taken for held | Technical investigation; the fault in the classes is shown, the report is not reproduced | WIN-01 |

The older wishes [B-027](#b-027-separate-jellyfin-libraries-and-aggregate-views), [B-038](#b-038-movies-and-shows-sortingfiltering) and [B-040](#b-040-home-recommendationsdiscovery-lack-variety) are Beta 4's as well (LIB-01 to LIB-07, SRC-01 to SRC-04, HOME-01 to HOME-05).

### B-175: Android: Home looks disconnected for a while after the start

- **Kind:** Developer observation; a cause in the code, not reproduced · **Platforms:** Android phone and tablet, worse on the tablet
- **Reported or found:** 2026-12-13. After the start Home can stay disconnected or without its sources for a while, with a logo missing.
- **Known:** The database and each server's sign-in are opened on the main thread before the first frame (`MainActivity.kt:171`, `AndroidEnvironment.kt`). Every new activity starts a whole pass, source after source, with 10 s to connect, 30 s to read and no limit for the whole (`AppState.kt:416`, `LibraryPipeline.kt:129`).
- **Not known:** How long each step takes on either device; whether a first check fails because Wi-Fi is not ready (a hypothesis); why the tablet is worse. Nothing specific to it was found in the code.
- **Where it goes:** PERF-04 (measure first), PERF-05 in the [inventory](product/FEATURES.md); research in [STARTUP-AND-HOME-REFRESH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/STARTUP-AND-HOME-REFRESH-RESEARCH.md).
- **Fix:** `968d073` opens the library and the sign-ins off the thread that draws; `9b4b0cd` asks every source side by side, each with its own limit, calls a server away only after two misses, and shows "checking" until then.
- **Tests (automated):** `LibraryPipelineTest` (`aSourceThatNeverAnswersDelaysNoOther`, `aServerIsAwayAfterASecondMissAndAFolderAtOnce`, `aMissIsFollowedUpSoon`), `RefreshSignsUiTest.aServerNotHeardOfYetIsBeingCheckedAndTheLibraryIsThere`; on the emulator `StartThreadOnDeviceTest` 1 of 1.
- **Not verified:** the start was measured on the Nothing Phone (2a) only, and before these two commits. The tablet was not measured, and a start while Wi-Fi is not ready was not tried.
- **Status:** Fixed (automated, emulator) · **Last updated:** 2026-12-13

### B-176: Two loading signs at the same time

- **Kind:** Confirmed defect (by reading the code) · **Platforms:** All
- **Reported or found:** 2026-12-13. One spinner on the page and another in the message at the top right.
- **Known:** A pull draws its own sign (`PullToRefresh.kt:105`) and the activity message a second one (`RefluxApp.kt:1577`). "Scanning" is also said while Reflux only asks whether a source is there.
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** UX-23 in the [inventory](product/FEATURES.md); research in [STARTUP-AND-HOME-REFRESH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/STARTUP-AND-HOME-REFRESH-RESEARCH.md).
- **Fix:** `4415b66`: a pull, a start and a refresh by hand each have one sign, and each kind of work has its own words.
- **Tests (automated):** `RefreshSignsUiTest` (`aStartHasTheLoaderAlone`, `aPullHasOneSignAndEndsWithItsResult`, `onlyReadingFilesHasTheMark`, `everyStateHasItsWords`).
- **Not verified:** on a device.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-177: Home shows the logo and loads again on every return

- **Kind:** Developer observation; cause confirmed in the code · **Platforms:** All; seen on Android
- **Reported or found:** 2026-12-13. Going back to Home loads it as if for the first time.
- **Known:** Home is removed when it is left, and its model starts empty for each new composition (`AppState.kt:2145`, `HomeScreen.kt:114`). The sign appears when the read takes longer than 400 ms.
- **Not known:** The time of the read on the two devices.
- **Where it goes:** HOME-07 in the [inventory](product/FEATURES.md); research in [STARTUP-AND-HOME-REFRESH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/STARTUP-AND-HOME-REFRESH-RESEARCH.md).
- **Fix:** `f812810`: Home and the library pages are kept and shown in the first frame on return, then renewed behind it.
- **Tests (automated):** `KeptPageUiTest` (`comingBackShowsThePageInItsFirstFrame`, `anotherProfileNeverSeesTheKeptPages`, `aReadThatFailsKeepsWhatWasShownAndTheNextOneCounts`).
- **Not verified:** on a device.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-178: Recently Added is in alphabetical order for a Jellyfin library

- **Kind:** Confirmed defect (by reading the code) · **Platforms:** All
- **Reported or found:** 2026-12-13. New works of a Jellyfin server are listed by name, not by when they were added.
- **Known:** All works of one scan get the same `added_at` (`PlanApplier.kt`), and equal times are ordered by title (`Library.sq`). The server's `DateCreated` is read but not used for this.
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** HOME-02, LIB-11 in the [inventory](product/FEATURES.md); research in [HOME-AND-SEARCH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOME-AND-SEARCH-RESEARCH.md).
- **Fix:** `15f052c`: a work has its server's own date, and a file its earliest time (D-23).
- **Tests (automated):** `LibraryFactsTest` (`aServersItemKeepsTheServersDateWheneverItIsRead`, `aFolderHasEachFilesEarliestTimeAndWhatHasNoneIsOrderedByWhenItWasSeen`, `aShowIsAsNewAsItsNewestEpisodeAndAsRecentAsTheLastOnePlayedByThisProfile`).
- **Not verified:** on a device.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-179: Android: suggestions in Search take about a minute

- **Kind:** Developer observation; a cause in the code, not reproduced · **Platforms:** Android phone; the code is shared
- **Reported or found:** 2026-12-13. The suggestions on the idle search page appeared after about a minute.
- **Known:** The idle page runs up to eight searches of the whole library and starts over at every change (`SearchModels.kt:63`, `SearchScreen.kt:129`). A read that has begun cannot be stopped.
- **Not known:** The time, its share of a running scan, and whether it happens without one.
- **Where it goes:** SEARCH-01 in the [inventory](product/FEATURES.md); research in [HOME-AND-SEARCH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOME-AND-SEARCH-RESEARCH.md).
- **Fix:** `2e74986`, `ce9b417` and `a49956a` answer every search of a page from one reading of the library; `2618365` offers what is known as soon as Search opens.
- **Tests (automated):** `KeptPageUiTest` (`searchOffersWhatItKnowsAtOnce`, `everyCountIsWhatChoosingItFinds`).
- **Not verified:** the minute that was reported was never reproduced, and Search was not timed on the phone after the change.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-180: Phone: the search heading and field scroll away

- **Kind:** Interface improvement; confirmed by reading · **Platforms:** Phone, tablet, desktop
- **Reported or found:** 2026-12-13. After scrolling the results the field is out of reach.
- **Known:** The field is an item of the list (`SearchScreen.kt:157`).
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** SEARCH-03, SEARCH-06 in the [inventory](product/FEATURES.md); research in [HOME-AND-SEARCH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOME-AND-SEARCH-RESEARCH.md).
- **Fix:** `17d6874`: the field, its scopes and the count stand above the results, except on a television, whose page moves a row at a time.
- **Tests (automated):** `PhoneSearchTest.theFieldStaysInReachAndAScrollPutsTheKeyboardAway`.
- **Not verified:** on a device.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-181: Phone: the episode list is crowded

- **Kind:** Interface improvement; confirmed by arithmetic · **Platforms:** Phone
- **Reported or found:** 2026-12-13. Thumbnail, title, description and download mark are too close together.
- **Known:** A 176 dp thumbnail and a 56 dp mark leave about 60 dp for the text at 360 dp (`DetailsScreen.kt:574`, `:694`).
- **Not known:** How it looks on the device with large text.
- **Where it goes:** DETAIL-04 in the [inventory](product/FEATURES.md); research in [DETAILS-PHONE-AND-MOTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/DETAILS-PHONE-AND-MOTION-RESEARCH.md).
- **Fix (Run 2, 2026-12-15):** a numbered title, the row's own button, a sheet for the episode's actions and a description that opens where it is (`85ebf8f3`, focus ring `73c77343`). `PhoneEpisodesTest` (360 × 780): the text has its room at normal size; the description opens and closes; the sheet marks an episode watched without leaving the list.
- **Checked 2026-12-17 against the code and Run 2's closure:** AC-DETAIL-04-1 met. AC-DETAIL-04-2 (200 % text), -3 (the download state read and changed from the list) and -4 (an open description kept across a rotation) are partly met, and are Batch 2.2's ([register](product/CRITERIA.md)).
- **Status:** Fixed in part (automated) · **Last updated:** 2026-12-17

### B-182: Cast portraits are cut

- **Kind:** Confirmed defect (by reading the code) · **Platforms:** All
- **Reported or found:** 2026-12-13. Portraits are cut badly by their round shape.
- **Known:** An 84 dp circle is filled from the top of the picture (`DetailsScreen.kt:761`).
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** DETAIL-03 in the [inventory](product/FEATURES.md); research in [DETAILS-PHONE-AND-MOTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/DETAILS-PHONE-AND-MOTION-RESEARCH.md).
- **Fix:** `17d6874`: a portrait is a rounded rectangle of two to three; another shape fills it from its upper middle, and initials stand in for a missing or broken picture.
- **Tests (automated):** `PortraitTest`.
- **Not verified:** on a device.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-183: Changing the season is awkward

- **Kind:** Interface improvement · **Platforms:** All
- **Reported or found:** 2026-12-13. Moving between seasons takes too much effort, above all on the phone.
- **Known:** A sideways row of tabs without counts, which does not bring the chosen one into view; the place in a season is not kept (`DetailsScreen.kt:186`).
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** DETAIL-05 in the [inventory](product/FEATURES.md); research in [DETAILS-PHONE-AND-MOTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/DETAILS-PHONE-AND-MOTION-RESEARCH.md).
- **Fix (Run 2, 2026-12-15):** a sheet or a row of seasons, each keeping its place (`ec878766`). DETAIL-05 was met at Run 2's closure on all five criteria (`SeasonSwitchTest`, `SeasonChoiceTest`).
- **Checked 2026-12-17:** the code and both tests are on `feat/beta-4-foundations`. Not yet seen on a device.
- **Status:** Fixed (automated); device check owed · **Last updated:** 2026-12-17

### B-184: Changes between pages all feel like the same fade

- **Kind:** Interface improvement · **Platforms:** All
- **Reported or found:** 2026-12-13. Home, Movies and Shows follow each other with one fade after another.
- **Known:** Different movements exist (beside, deeper, back, the travelling poster) but are close to each other.
- **Not known:** Frame times on the slowest devices.
- **Where it goes:** UX-24 in the [inventory](product/FEATURES.md); research in [DETAILS-PHONE-AND-MOTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/DETAILS-PHONE-AND-MOTION-RESEARCH.md).
- **Fix:** each relation between two pages has its own movement ([MOTION.md](product/MOTION.md)); another season fades in where it is.
- **Tests (automated):** `PageMotionTest` (`eachRelationHasItsOneMovement`, `eachRelationIsItsOwnTransitionAndReducedMotionLeavesNone`, `aSeasonCrossfadesInPlace`).
- **Not verified:** how it feels and how evenly it runs on a phone, a tablet and the Fire TV Stick.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-185: Downloads, Settings and Profiles have a pale gradient behind them

- **Kind:** Interface improvement; decided by the developer on 2026-12-13: the light goes (D-51) · **Platforms:** All
- **Reported or found:** 2026-12-13. The light has no clear purpose on these pages.
- **Known:** The shared page draws `AmbientBackdrop`, which was made for empty pages (`SourcesScreen.kt:103`, `HomeScreen.kt:521`).
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** UX-28 in the [inventory](product/FEATURES.md); research in [DETAILS-PHONE-AND-MOTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/DETAILS-PHONE-AND-MOTION-RESEARCH.md).
- **Fix:** the shared page no longer draws the light; the first run, an empty library and a title that is gone keep it. In Downloads' lines and a phone's search rows, a work without a poster is one flat tone and its first letter.
- **Tests:** `PlainPagesTest` (JVM harness, Windows 11): the five pages at the six review sizes, and with high contrast, are one colour down the edge and along the top, within one step of 255; it fails with the light put back. The first run still has it.
- **Status:** Fixed, not yet seen on a device · **Last updated:** 2026-12-13

### B-186: Smart Downloads downloads nothing by itself

- **Kind:** Feature requirement · **Platforms:** All
- **Reported or found:** 2026-12-13. The feature should take care of the next episodes.
- **Known:** It suggests when asked. There is no rule per show and none for mobile data, battery, a limit or finished copies. Choosing a version, fitting it into the storage and resuming exist and are tested.
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** DOWN-01, DOWN-04, DOWN-08, DOWN-09, DOWN-10 in the [inventory](product/FEATURES.md); research in [SMART-FEATURES-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/SMART-FEATURES-AUDIT.md).
- **Beta 4 (2026-12-19):** the work is tracked criterion by criterion in the [criteria register](product/CRITERIA.md) (AC-DOWN-01, 04, 08, 09, 10); state at the Phase 2 closure in [PHASE-2-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/PHASE-2-CLOSURE.md).
- **Fix:** what was asked of it for Beta 4 (DOWN-01, 04, 08, 09, 10) is built and tested; the evidence, and what is still owed on devices, is in the register · **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-187: Smart Offline: gaps

- **Kind:** Feature requirement; one technical investigation · **Platforms:** All
- **Reported or found:** 2026-12-13. Offline use should explain itself.
- **Known:** Copies play with the source away, share the progress and tell the server later. A start with no network at all has no test. A copy is not compared with its changed origin. Films and Shows cannot be limited to what is on the device.
- **Not known:** What a start without a network does on each platform.
- **Where it goes:** DOWN-06, DOWN-11, DOWN-12 in the [inventory](product/FEATURES.md); research in [SMART-FEATURES-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/SMART-FEATURES-AUDIT.md).
- **Beta 4 (2026-12-19):** the work is tracked criterion by criterion in the [criteria register](product/CRITERIA.md) (AC-DOWN-06, 11, 12; "On this device" and the newer-copy check were built in Batch 2.3); state at the Phase 2 closure in [PHASE-2-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/PHASE-2-CLOSURE.md).
- **Fix:** what was asked of it for Beta 4 (DOWN-06, 11, 12) is built and tested; the evidence, and what is still owed on devices, is in the register · **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-188: Smart Search: gaps

- **Kind:** Feature requirement · **Platforms:** All
- **Reported or found:** 2026-12-13. Search should understand more and look further.
- **Known:** Genres, years, quality, length and state are understood. A wrong letter, a surname alone and a title in another language are not. Works beyond the library are an open decision (D-52).
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** SEARCH-02, SEARCH-04, SEARCH-05, LIB-05, LIB-11 in the [inventory](product/FEATURES.md); research in [SMART-FEATURES-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/SMART-FEATURES-AUDIT.md).
- **Beta 4 (2026-12-19):** the work is tracked criterion by criterion in the [criteria register](product/CRITERIA.md) (AC-SEARCH-02, 04, 05, AC-LIB-05, 11; SEARCH-05 waits for D-52); state at the Phase 2 closure in [PHASE-2-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/PHASE-2-CLOSURE.md).
- **Fix:** SEARCH-02, SEARCH-04, LIB-05 and LIB-11 are built and tested; works beyond the library (SEARCH-05) are deferred until after Beta 4 by D-86; the evidence, and what is still owed on devices, is in the register · **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-189: A refresh that reaches no source says nothing

- **Kind:** Confirmed defect (by reading the code) · **Platforms:** All
- **Reported or found:** 2026-12-13. Found while reading for B-175.
- **Known:** `AppState.refresh` drops the pipeline's reports and speaks only after an exception (`AppState.kt:517`).
- **Not known:** Nothing that would hold up the work.
- **Where it goes:** PERF-05, UX-23 in the [inventory](product/FEATURES.md); research in [STARTUP-AND-HOME-REFRESH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/STARTUP-AND-HOME-REFRESH-RESEARCH.md).
- **Fix:** `4415b66`: a refresh says what came of it and names a source that did not answer, with Try again.
- **Tests (automated):** `RefreshSignsUiTest` (`aRefreshThatReachesNobodySaysSoOnce`, `aFailureNamesTheSourceAndTryAgainSaysWhatCameOfIt`).
- **Not verified:** on a device.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-190: No copy of the library is made before its format changes

- **Kind:** Technical investigation with a confirmed gap; high priority · **Platforms:** All
- **Reported or found:** 2026-12-13. Found in Stage 1.
- **Known:** An older build refuses a newer library (`LibraryDowngradeTest`), and no code makes a copy before a migration. Beta 4 will bring at least one. No loss of data has been reported.
- **Not known:** How an interrupted migration behaves on each platform.
- **Where it goes:** UPD-09, QA-01 in the [inventory](product/FEATURES.md); research in [UPDATE-ARCHITECTURE-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/UPDATE-ARCHITECTURE-RESEARCH.md).
- **Fix:** `222f131`: before a change of format the library is copied, and the copy is checked; without room or a whole copy nothing starts. The last two copies stay.
- **Tests (automated):** `LibraryBackupTest` (an interrupted, damaged, unwritable and roomless copy, a change that fails at any step, a process that ends in the middle), `Beta3MigrationTest` with a library written by the published Beta 3; on the emulator `LibraryBackupOnDeviceTest` 4 of 4.
- **Not verified:** an update over the published Beta 3 on a physical device.
- **Status:** Fixed (automated, emulator) · **Last updated:** 2026-12-13

### B-191: Windows: whether HDR is put out is not known

- **Kind:** Technical investigation; not verified · **Platforms:** Windows
- **Reported or found:** 2026-12-13. Found in Stage 1.
- **Known:** Reflux says that the desktop never puts out HDR (`ENGINE_OUTPUTS_HDR = false`). The bundled mpv may do so by itself.
- **Not known:** What a display receives. It needs an HDR display; until then nobody may claim that it works.
- **Where it goes:** PLAY-03, PLAY-14 in the [inventory](product/FEATURES.md); research in [PLATFORM-CAPABILITY-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PLATFORM-CAPABILITY-RESEARCH.md).
- **Fix:** not made · **Status:** Investigating · **Last updated:** 2026-12-13

### B-192: A key released in another window is taken for held

- **Kind:** Technical investigation; the fault in the classes is shown, the report is not reproduced · **Platforms:** Windows, Linux
- **Reported or found:** 2026-12-13. Once, with a game running and Reflux on a second screen, the arrow keys did not control playback.
- **Known:** A temporary test of the unchanged classes on 2026-12-13 lost the key's release. Then the next press gave no jump, or one of minutes. It mends itself at the next release.
- **Not known:** Whether the reported case was this one. The change of windows itself was not reproduced.
- **Where it goes:** WIN-01 in the [inventory](product/FEATURES.md); research in [PERFORMANCE-AND-INPUT-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md).
- **Fix:** `c1f4725`: what is held is let go when the window loses the keyboard, and a press after a lost release starts anew. No global keyboard hook is used.
- **Tests (automated):** `PlayerM10Test` (`afterALostReleaseTheNextPressIsTenSeconds`, `aRepeatOfTheOtherArrowIsAPressOfItsOwn`) and `DesktopKeysTest.withTheKeyboardInAnotherWindowWhatWasHeldIsLetGo`; they failed on the unchanged code and pass on the fix.
- **Not verified:** the change of windows with a game in front, on a Windows desktop. Whether the reported case was this one stays unknown.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-193: A library left by a killed process once could not be opened in a test

- **Kind:** Intermittent test failure; seen once, not reproduced · **Platforms:** Windows 11 (JVM)
- **Reported or found:** 2026-12-13, in a run of the library tests.
- **Known:** `LibraryConcurrencyTest.aLibraryWhoseProcessWasKilledIsWhole` starts a second process, ends it while it writes, and opens its library. Once the opening ended with `SQLITE_IOERR_TRUNCATE`. Other runs passed.
- **Investigated (2026-12-14):** 180 rounds with a killed writer did not show it. A second loop, with kills during a change of the schema and the disk and processor kept busy, showed it once in 120; without load, never in 120. In the full module run it then ended another test, in the reading of the library's format that the application itself does when it opens, so a person on Windows could meet it. The next attempt, 73 ms later, worked.
- **Not known:** the exact cause. That Windows releases the files of an ended process late fits what was seen and is not shown.
- **Fix:** `4485bb7`. On the computer, opening the library tries again after this one error only, up to five more times within 1.5 seconds, writes that to the log, and then gives the error as it was. No test was loosened.
- **Tests:** `ReleasedFilesTest` (tries again, gives up, leaves every other error alone).
- **Seen again (2026-12-20, Windows 11):** `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas` ended with the same error after all six attempts, in 2 of 7 runs, both while builds and disk scans were also running. A probe of the same steps (60 kills alone, then 180 in three lanes at once) did not show it, so what holds the file is still not known, and neither is how long it can last. The 1.5 seconds are therefore not always enough.
- **Cause of the failure after the first fix (2026-12-22):** the second try never happened. `SQLException.errorCode` holds SQLite's primary code (10, an input or output error); the fix looked there for the extended one (1546, `SQLITE_IOERR_TRUNCATE`), which only the driver's own `SQLiteException.resultCode` has. The unit tests had made their errors by hand with 1546 in the first place, so they agreed with the mistake. "All six attempts" above was therefore wrong: it was one.
- **Fix (2026-12-22):** `c4c876d1`. The kind is read from the driver's error. Still only this error, up to five more times within 1.5 seconds; opening is the only thing repeated, and what is repeated writes nothing that was not rolled back.
- **Tests:** `ReleasedFilesTest` makes its errors as the driver does, and shows which code each field holds; a busy database, a failed write and any other error are tried once. The library's whole suite: 567 of 567, Windows 11. What holds the file on Windows is still not shown.
- **Status:** Fixed (automated); GitHub's Windows run to confirm · **Last updated:** 2026-12-22

### B-194: Focus is lost when a notice with Undo goes by itself

- **Kind:** Confirmed defect, in work that was never published (the Undo notice is new in Beta 4) · **Platforms:** All that use a remote, a controller or a keyboard
- **Reported or found:** 2026-12-13, by a new test of taking back an unpin with a remote.
- **Cause:** the button left the page before the notice noted that it had held focus, so nothing gave focus back to the page.
- **Fix:** `f74948f`: the notice remembers that it held focus until it has gone, then hands it to the page.
- **Tests (automated):** `PinsUiTest.anUnpinCanBeUndoneWithARemoteAndAKeyboard`; it failed before the fix.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-195: Clearing a search in Settings that found nothing loses focus

- **Kind:** Confirmed defect, in work that was never published (Settings' search is new in Beta 4) · **Platforms:** All that use a remote, a controller or a keyboard
- **Reported or found:** 2026-12-13, while the states of the pages were reviewed. "Clear search" goes with the empty page it stands on.
- **Fix:** the field takes focus when the search is cleared.
- **Tests (automated):** `SettingsTest.clearingASearchThatFoundNothingGoesBackToTheField`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-196: One stored folder that cannot be opened keeps the whole library from opening

- **Kind:** Technical investigation; seen only with an address that a test had left behind · **Platforms:** Android, seen on `Reflux_Phone` (**emulator**)
- **Reported or found:** 2026-12-13. A device test was ended early and its folder stayed in the debug build's library. From then on the application's environment could not be made: "Invalid URI".
- **Known:** `SourceRegistry.load` makes every stored source in turn, and a failure of one is not caught, so it ends the opening of all. The system's folder picker gives only valid addresses, so nobody is known to have met it.
- **Also leads there:** any stored source whose settings are damaged, by the tests written for the fix.
- **Fix:** `fa52fb3`, `fac823c`. A source that cannot be made is left out, the others open, and its works stay in the library as away. The Sources page says that its saved settings could not be opened, with Try again and Remove. The log names the kind of source and the kind of error only.
- **Tests:** `SourceRegistryLoadTest`, `SourceRegistryRetryTest`, `SourceLeftOutUiTest`. The first could not be seen to fail before the fix, because it uses what the fix adds.
- **Status:** Fixed (automated tests; not repeated on a device) · **Last updated:** 2026-12-14

### B-197: Identify named a film of another profile's server when it was opened with that film's ID

- **Kind:** Confirmed defect in depth; no way to it is known · **Platforms:** All
- **Reported or found:** 2026-12-13, by a new test in which a second profile goes through every page.
- **Known:** Identify read the title without asking whether the profile has the work. Nothing in Reflux leads a profile there: its lists, search and Details leave the work out, and a change of profile starts at Home.
- **Fix:** Identify asks as Details does, and says that the title is not in the library.
- **Tests (automated):** `ProfileWalkTest`, at the sizes of a computer, a phone, a tablet and a television; it failed before the fix.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-198: A key pressed on the first frame of going back was lost, and focus with it

- **Kind:** Confirmed defect · **Platforms:** All that use a remote, a controller or a keyboard
- **Reported or found:** 2026-12-13, by a new test for UX-24.
- **Cause:** focus stayed in the page that was leaving and went with it.
- **Fix:** `01b13ed`: a page that leaves lets go of focus as the change begins.
- **Tests (automated):** `PageMotionTest.aKeyOnTheFirstFrameActsOnTheNewPage`, by keyboard and controller; it failed before the fix.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

### B-199: On a small phone Home's Next and Pause had no room beside ten suggestions

- **Kind:** Confirmed defect · **Platforms:** Android phone, 360 dp wide
- **Reported or found:** 2026-12-13, in the pictures of every page on a phone (UX-25).
- **Cause:** ten dots of one fixed width took the row; what came after them was laid out with no width.
- **Fix:** the dots stand closer where the row is short.
- **Tests (automated):** `PhonePagesTest.everyPageOfThePhoneIsWhole` now reports a control that has no room; it failed before the fix.
- **On a physical phone (2026-12-13):** on the Nothing Phone (2a), wider than 360 dp, Previous, ten dots, Next and Pause all stand in the row. Not seen on a phone of 360 dp. The touch areas of neighbouring dots overlap: ten of 48 dp do not fit a phone's width.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-13

<a id="b-200"></a>
### B-200: On the Fire TV Stick most frames are late while pages change, and the usual one is slower than before

- **Kind:** Confirmed defect, part of it older than Beta 4 · **Priority:** not set (the developer's) · **Platforms:** Fire TV Stick 4K Plus (**physical**). Not measured on Google TV
- **Reported or found:** 2026-12-13, while measuring UX-24 on devices.
- **What was measured:** five rounds through Movies, Shows and Home by remote keys, invented library, a build compiled as a release, each version twice. Before Phase 1 (`b92d49e`): 77 % late frames, median 25 to 26 ms, 95th percentile 117 ms. At `7a7dea9`: 78 %, 32 to 34 ms, 117 ms.
- **What it means:** the late frames were there before this programme; the usual frame became about 7 ms slower in Phases 1 and 2. The phone and the tablet have neither.
- **Where the time goes** (2026-12-14, the same device and library; `framestats` by action, each suspected layer switched off in turn in a throwaway build): the application itself needs about 10 ms of a frame; its drawing on the graphics chip 56 to 59 ms. The three gradients that shade the hero took about 20 ms of that, the generated backdrop about 14 ms, the gradient of the page's wash about 8 ms. The focus glow, the shadows, the glass and the recorded scene cost nothing that could be measured. Without the gradients the median frame was 20 ms.
- **Cause:** full-screen gradients drawn again in every frame, three to six on top of each other, which this chip cannot fill in time. It is older than Beta 4: both versions do it.
- **Fix:** `e033949`. On a television the shade is kept as a small picture and laid on in one pass, the generated backdrop is drawn once and kept, and on every device the page's wash is a gradient only where there is one. Nothing was taken away: screenshots of Home before and after differ by at most 3 of 255 levels.
- **Measured after** (median, 90th percentile): opening and closing the sidebar 105, 121 → **44, 57 ms**; moving in the sidebar 61, 113 → **26, 48 ms**; moving along a row 53, 101 → **31, 53 ms**; to Movies and back 53, 121 → **38, 61 ms**. Beta 4 is now faster here than the version before Phase 1.
- **What remains:** most frames are still later than the screen's 16.7 ms, so movement is better and not smooth. Artwork with a real picture was not measured apart. Going further means drawing the whole hero once and moving it, which is a change for a later step.
- **Tests:** `ArtworkShadeTest` compares the television's shade with the one drawn elsewhere, pixel by pixel, and was seen to fail on a first version that left a line at the lower edge.
- **Again on 2026-12-28, with a real library** (Fire TV Stick 4K, physical, 1920 × 1080, a build compiled as a release; each layer switched off by itself in a throwaway build): the application's own work is about 3 ms of a frame, the graphics chip's 29 to 36 ms. The largest part was the focus glow ([B-221](#b-221)), which cost nothing in the measurement of 2026-12-14 because it was then six outlines and not 32. Next came the page's wash, a gradient from a color to the same color while Media Atmosphere is off, and the shade under the top bar.
- **Fix:** the glow is a kept picture; the wash is not drawn where it is the page's own color; the top bar's shade is a kept strip on a television. The pictures are the same: `FocusGlowPictureTest` holds the glow to one level of 255.
- **The sidebar's opening (2026-12-28, the same device and kind of build):** the column was composed and laid out again at every width between. It is laid out once now and only its edge moves; and the page is not drawn where the solid sidebar covers it. Median of a frame while it opens 42 → **19 to 20 ms**; the graphics chip's while moving in it 19 → 16 ms. A third of the frames in the sidebar, and about half while pages change, are still later than 16.7 ms.
- **Before and after** (`dumpsys gfxinfo`, medians of three rounds, late frames and 95th percentile): along a row 66 %, 36 ms → **0 %, 12 ms**; down Movies 50 %, 42 ms → **8 %, 20 ms**; up Movies 52 %, 40 ms → **0 %, 12 ms**; down Home 57 %, 44 ms → **36 %, 26 ms**; in the sidebar 72 %, 48 ms → **34 %, 32 ms**.
- **What remains:** opening the sidebar (100 % late, 95th percentile 42 ms) and a change of page (59 to 67 % late, 77 to 93 ms), where a whole page is made and laid out.
- **Where a change of page's time goes (2026-12-28, a CPU profile and the frame statistics):** the interface's own thread is 12 % of the work. In a build just installed, compiling while it runs is 32 % and reading the library in the background 42 %; the scan that follows a start is part of that. Once compiled, the usual frame needs 17 to 19 ms of the graphics chip, a whole Home at 1080p with the sidebar moving over it.
- **Reflux brings a start profile now** (`baseline-prof.txt`), so Android compiles what a start and the pages use at the install or the next night, and does not learn it first. Cold start, median of seven, installed, started once and compiled, two rounds each: 811 and 917 ms without → **756 and 785 ms** with. Until it is compiled a start takes about 1,200 ms, as before.
- **Tried and not kept,** since neither changed the frames of a change of page: reading a page again only after it has arrived; a veil of the background in place of the fade.
- **Status:** Fixed in part (measured on the physical Fire TV Stick 4K); the sidebar's opening and a change of page are still late · **Last updated:** 2026-12-28

### B-201: Continue Watching shows a finished film without the progress of its new viewing

- **Kind:** Confirmed defect by reading the code; not yet reproduced by a test · **Platforms:** All
- **Reported or found:** 2026-12-15, by the developer: a film played to its end while nobody watched was marked watched; the next day it was resumed, about ten minutes watched and stopped. Opening it again resumes at the new place, but Continue Watching does not show the new progress or time.
- **Known:** `WatchRules.onProgress` keeps `completed` when a finished work is watched again ("keeps it completed until the user marks it unwatched", `core/…/watch/WatchRules.kt`). Continue Watching takes a film by `WatchRules.resumePosition`, which does not look at `completed`, so the film can be there; but `WatchState.inProgress` (`completed` false and a position) and `LibraryEntry.started` say "not started", and what draws progress follows them. Two readings of one state disagree. Whether a synchronizing server sets `played` again afterwards is not yet known.
- **Wanted:** a viewing resumed after the end shows its place and progress in Continue Watching and on the card; the work stays watched (not marked unwatched by resuming); a finished work not resumed does not come back to Continue Watching.
- **Cause (proven by a test):** the row and the card read two definitions: `continuations()` takes a film by `WatchRules.resumePosition`, which does not look at `completed`, while `WatchState.inProgress` and `Formatting.progress` returned nothing for a completed state, so the film was in the row with no progress or time left.
- **Fix (2026-12-15):** one definition: `WatchState.inProgress` is a place to go on from, `completed` or not (a completed work only with a place `resumePosition` resumes); `Formatting.progress` uses it. Resuming does not mark it unwatched; a finished work not resumed has no place and stays out.
- **Tests:** `LibraryTest.aFinishedFilmResumedComesBackWithItsPlaceAndStaysWatched`, seen failing on the old definition and passing with the fix; core and library 872 run, 0 failed; UI tests of progress, Home, hero and kept pages 67 run, 0 failed. JVM only.
- **Not shown:** a server that sets `played` again after the new viewing (Jellyfin, Plex); the phone or tablet by hand.
- **Status:** Fixed (JVM) · **Last updated:** 2026-12-15

<a id="b-202"></a>
### B-202: Marking a film unwatched did not hold on the tablet once

- **Kind:** Reported, not reproduced · **Platforms:** Seen on the Xiaomi Pad 7 (physical); worked in another try
- **Reported or found:** 2026-12-15, by the developer.
- **Known:** `WatchRules.markUnwatched` clears the position and `completed` and sets the time of change; `WatchSync` then tells syncing servers. A server that answers later with `played` and a newer time, or a page that keeps an older reading, could undo it; neither is shown yet.
- **Read (2026-12-15):** marking goes through `AppState.setWatched` → `setWatchedEverywhere` (here first, then the servers). A scan cannot undo it from what it read before: `Library.reconcile` reads the local state when it compares and drops any answer asked for before the last change here (`asked < known`); a server that could not be told is told at the next scan (`WatchHandoffTest`, existing).
- **Test added:** `WatchHandoffTest.progressFollowsTheWorkFromAServerToALocalFile` now also marks unwatched with the server there, then has the server answer "not played" with its old place and old date: the film stays unwatched, with no place, and out of Continue Watching. It passes on the current code: the fault is **not reproduced**.
- **Uncertain:** a first meeting with a server (no record of the last agreement), where a server's "played" dated after the mark wins, as a newer viewing should; a server or device whose clock is ahead would look the same. Not shown to be what happened on the tablet.
- **Next:** one targeted check on the Pad 7 when it is free: mark a film unwatched, leave and come back, scan, restart.
- **Status:** Not reproduced (JVM); device check owed · **Last updated:** 2026-12-15

### B-203: Menu sounds fall behind and pile up while a direction is held

- **Kind:** Confirmed by the developer on a device; cause found in the code · **Platforms:** Seen on the Fire TV Stick 4K Plus (physical); the same pattern on Android phones and tablets, a related one on the desktop
- **Reported or found:** 2026-12-15, by the developer: holding down or pressing it fast through a list, focus moves at once, but the sounds come late, several together, sometimes three at once.
- **Cause (from the code; the device's timings are not measured):** on Android every sound was handed to one thread that stopped, reloaded and started a track, with no check of the request's age, so when that took longer than the gap between presses, moves waited and played late one after another; a move was never stopped for a page opening or a choice, so two or three kinds sounded together; each sound also scheduled its own idle check. On the desktop a full queue kept the old request and refused the new one, so the newest move or a choice behind a move was lost. No action makes two sounds: one focus change, one request.
- **Fix:** `6d59c7bd` (on `feat/beta-4-foundations`). One small queue for both platforms (`SoundQueue`): moves keep only the newest and are dropped after 80 ms; open, close, confirm and refused keep three at most, in order, dropped after 400 ms; a move waiting beside one of those is dropped, and on Android a playing move stops for them. The caller never waits; one idle check at a time.
- **Tests:** `SoundQueueTest` (6), `AndroidSoundsTest` (4 new, with a slow track and a clock), `DesktopSoundsTest` (3 new; two failed on the code before). The Android tests need the new seams, so they were not run against the old code.
- **Device, 2026-12-15 (Fire TV Stick 4K Plus, physical, debug build of `6d59c7bd`):** installed and started; thirty Down presses sent with `adb shell input keyevent` moved focus with no error, but Reflux opened no audio track at all (`dumpsys media.audio_flinger` lists no client of its process), so keys injected by adb do not count as a remote here and this run says nothing about the fix.
- **Not yet:** the check with the physical remote, by ear: hold Down for five seconds in a long row, then about ten presses a second, then OK and Back in a burst; and `dumpsys media.audio_flinger` meanwhile. Whether 80 ms suits the stick.
- **Listening check, 2026-12-16 (Fire TV Stick 4K Plus, physical, its own remote; debug build of `b56ebddb`; Movies, 182 films, menu sounds on), the developer's report:** holding Down about 10 s and Right about 5 s, the move sounds are acceptable and do not noticeably lag behind focus; the interface itself sometimes lags (B-221). In a fast Down, OK and Back burst the Back sound is present; the OK (select) sound is disliked and is to be replaced (B-217). Not reported either way, so not passed: sounds overlapping while a direction is held, sounds continuing after release, and whether OK or Back is swallowed by moves.
- **Still owed:** the objective timing on the stick (AC-UX-29-2, 50 ms, D-64), measured apart from the listening check; a confirmation of overlap, after-release and burst behaviour.
- **Status:** Fixed (automated tests); listening check partly done (moves acceptable, by ear, physical); timing and overlap checks owed · **Last updated:** 2026-12-16

### B-204: An episode found by its title is shown as the show, and opens the show at its first season

- **Kind:** Reported · **Platforms:** All
- **Reported or found:** 2026-12-15, by the developer: a search for a word of an episode's title gives a result that looks like the show; choosing it opens the show's page, not the episode, and an episode of season 2 opens at season 1.
- **Cause (read in the code, 2026-12-15):** the matcher does find episodes by their titles (`Library.searchDocuments` holds episode documents; episodes rank after films and shows, `SearchMatcher.kt`). The card of an episode takes the **show's** title, with "S1E3 · episode title" as its caption and the show's poster (`Models.kt`, `cards()`), so it looks like the show. Choosing it calls `Destination.Details(card.detailsId)`, and for an episode `detailsId` is the show's id (`SearchScreen.kt`, `Models.kt`): the episode and its season are dropped, and the show opens at its default season. `Destination.Details` gains an optional season and episode in the Details workstream (DETAIL-05); SEARCH-07 then passes them and changes the card.
- **Wanted:** the result names the episode, its show, season and number, with the episode's or show's picture; choosing it opens that episode in its season, by remote, touch and pointer, and Back returns to the results.
- **Fix (2026-12-15, `SearchScreen.kt`):** an episode is drawn as its own result: its own title first (its number where it has none, never an invented title), then "show · S2 · E2"; its own still in a frame of 16:9 that keeps its size, and the show's poster upright inside the frame where it has none; two columns wide where there are two. Choosing it opens `Destination.Details(show, season, episode)`. The matcher was not changed.
- **Tests:** `SearchEpisodesUiTest` (5): season 2's episode with its still opens season 2 and Back keeps the search and its result; an episode without a still shows its show's poster; a phone; a remote's OK; an untitled episode named by its number. Existing Search tests: 70 run, 0 failed. JVM only; no device.
- **Not shown:** that the chosen episode has focus on the show's page (only its season is checked); the layouts at the six sizes (Run 4); stills found by identifiers where the source and metadata have none (Run 3).
- **Status:** Fixed (JVM) · **Last updated:** 2026-12-15

### B-205: A show's page opens at season 1 when the viewer is in a later season

- **Kind:** Reported · **Platforms:** All
- **Reported or found:** 2026-12-15, by the developer; most visible when earlier seasons were watched elsewhere (for example in another Jellyfin client) and never marked here.
- **Wanted:** the page opens at the season of the episode watched last by the active profile, whether or not earlier seasons are complete; without any history, at the first season. Part of DETAIL-05 ("the page opens at the season being watched").
- **Fix (Run 2, 2026-12-15):** `seasonBeingWatched` (`SeasonChoice.kt`, `b0f9374c`). The page opens at the season of the active profile's most recently watched or begun episode, whether earlier seasons are marked or not. Without history it opens at the first regular season, and never at the specials unless they are all there is. AC-DETAIL-05-5 was met at Run 2's closure.
- **Tests:** `SeasonChoiceTest`, which covers the active profile alone, an episode marked unwatched no longer counting, and ties; and `SeasonSwitchTest`.
- **Not checked:** the case reported, earlier seasons watched in another Jellyfin client. It depends on the server's play state reaching Reflux's watch state, and is a device check with the developer's server.
- **Status:** Fixed (automated); device check owed · **Last updated:** 2026-12-17

<a id="b-206"></a>
### B-206: Home takes seconds to appear at start, and in Beta 3 also on every return

- **Kind:** Confirmed on a device · **Platforms:** Android seen; all expected
- **Reported or found:** 2026-12-15, by the developer: Home takes about 3 to 6 s at start and when coming back from Search, Movies, Shows or Settings, while details pages are quick.
- **Reproduced (physical, Nothing Phone (2a)):** published Beta 3: about 35 to 45 s from start to Home, and a full-page loader for more than 8.5 s on returning from Movies. Beta 4 debug build (Run 1's code): returning shows Home at once (HOME-07); at start the first frame with content comes after 6.6 to 9.5 s, of which reading Home is 3.5 to 6.4 s with a 6 MB library. Numbers: [VERIFICATION.md](verification/VERIFICATION.md#homes-start-and-return-2026-12-15-physical-devices).
- **Known:** `pageState` keeps the last Home in memory only (`KeptPages`), so a new process has nothing to draw until a whole read of Home ends; a second whole read starts at once after the first. Which part of the read costs the seconds is not yet measured.
- **Wanted:** HOME-11.
- **Fix (2026-12-15, JVM only):** each profile's last Home is kept in its profile settings (`home.kept`: row ids, titles, reasons, see-all, card shape, item ids, hero picks) and, after a start, drawn first from ids with `itemsByIds` and `entries` instead of `home()`; the full read then replaces it in place (row and work keys unchanged; `KeptHomeUiTest` shows focus and the hero's work kept when it answers). Dropped when the format, a visible source, the layout or the card choices differ, after 30 days, and for a guest, which is never written. On the JVM with 3,000 films the rebuild takes about 26 ms against 178 ms for `home()` (medians, `KeptHomeTest`); `home()` itself is not made cheaper.
- **Tests:** `KeptHomeTest` (library), `KeptHomeUiTest` (UI).
- **Status:** Open (return: fixed in Beta 4 by HOME-07, verified on the phone; start: implemented, verified on the JVM only; the cold-start first frame within 1.5 s on the phone, tablet and Fire TV is not yet measured) · **Last updated:** 2026-12-15

### B-207: Changing the volume brings up all of the player's controls

- **Kind:** Reported · **Platforms:** desktop and televisions seen (keyboard arrows, D-pad); all expected
- **Reported or found:** 2026-12-15, by the developer: a volume change with the arrows or a controller shows the whole control layer where only the volume should show.
- **Known:** not yet read in the code; how the player routes volume keys and when it shows its controls is to be found first.
- **Wanted:** PLAY-16 (AC-PLAY-16-1, -2).
- **Cause:** every volume action in the player went through `PlaybackSession.touch()`, the same call that reveals the controls for any interaction.
- **Fix (`b98a2805`, `d67fb29f`, merged `5f978cb3`):** volume actions (volume keys, mute, and Up and Down where they mean volume) only count as the viewer still watching (`stillWatching()`, for autoplay's question) and no longer reveal the controls. On the desktop a change while the controls are hidden shows only an indicator for 1.2 s (first a vertical one at the left; since 2026-12-17 a small speaker and short bar with no background at the bottom right of the player, clear of the subtitles' band and the offer to skip); with the controls shown, or the volume overlay open, none. The wheel over the volume button turns the system's volume by 2 % a notch. The desktop's volume is the system's master volume (D-58, D-59; see PLAY-17).
- **Tests:** `VolumeSessionTest` (10) and `VolumeUiTest` (11), new; `PlaybackSessionTest.semanticActionsDriveTheEngine` now asserts volume does not reveal the controls. On the merged branch, 2026-12-16: the volume, player, pointer, screens, layout and chrome classes and `:desktop:app:test`, 374 tests, 0 failed, 38 skipped (the round trips that change the real master volume run only with `-Preflux.masterVolumeTests=true`). JVM only.
- **Not yet:** a real window on Windows and in the Ubuntu VM; a television with its remote.
- **Status:** Fixed (automated, JVM); device and desktop checks owed · **Last updated:** 2026-12-16

### B-208: Leaving fullscreen with F or Escape can also open the mini-player

- **Kind:** Reported · **Platforms:** desktop seen
- **Reported or found:** 2026-12-15, by the developer: in fullscreen, F or Escape returns to the window and puts the film in the mini-player at the same time; F should only toggle fullscreen, and Escape in fullscreen only return to the window.
- **Known:** Cause (Run 3, P1): Escape, a controller's B and a mouse's back are all Back, and Back in the full player was "step aside into the mini-player", whose `collapse()` also gave the window back: one press left fullscreen and opened the mini-player. F itself never reached `collapse()`; held, it toggled fullscreen again with each repeat. Fix (`2c307e83`, merged `3ff4a19a`): in a desktop window's fullscreen Back leaves fullscreen only, the same player in the window (`PlaybackSession.handle`, `AppState.backRoute` agreeing); a repeated F is ignored; the mini-player opened from fullscreen by its own command returns to fullscreen (AC-PLAY-16-4). Android's landscape lock is not window fullscreen and is unchanged. `PresentationTest` (11 new or changed; 6 failed before the fix), `PlaybackSessionTest`, `DirectionalInputTest`: 211 tests of the related classes pass (JVM, 2026-12-16).
- **Wanted:** PLAY-16 (AC-PLAY-16-3, -4).
- **Status:** Fixed · Verified (automated, JVM). Owed: a physical Windows keyboard in fullscreen (the developer's desktop was in use), the Ubuntu VM's F11 and Escape (VM). · **Last updated:** 2026-12-16

### B-209: Choosing a film or show flashes the navigation open and the details page does not come

- **Kind:** Reported · **Platforms:** All with a rail or sidebar and focus: televisions, desktop and Android by keys or controller (shared navigation code); touch is not affected
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Cause: when the chosen card goes with its page, Android gives focus to the rail; Reflux marked it as the platform's but the page arriving did not take it, and a television's rail widened for it. Fix (`29b7d083`): the arriving page takes focus the platform placed (`FocusEntry.unchosen`, `initialFocus`), and the rail widens only for focus the viewer gave it. `DetailsArrivalFocusTest`: the controller-on-a-desk case failed before the fix and passes after; the television case passed before and after (it does not reproduce the stick), so the device check decides it.
- **Wanted:** OK on a card opens its page; the rail never opens unless the viewer goes to it; Back returns to the card.
- **Placed:** Run 2 blocker.
- **Phone walk, 2026-12-16 (Nothing Phone (2a), physical, upright, bottom bar; debug build of `b56ebddb`; `RunTwoFindingsWalkOnDeviceTest` at `3d5b21ae` on `test/run3-walk-phone`):** OK on a card opened Details with focus never on the navigation and no ring drawn on it, from Home (a film: 0 of 43 samples on the navigation, no ring in 73 frames; a show: 0 of 27, none in 63), Movies (none in 74) and Shows (none in 77); Details' first control is Play. Back returned to the chosen card on Home; on Movies and Shows it did not (B-223). B-211 and B-212 passed upright (Menu on a card opens Quick View; on the bar it does nothing). On its side (compact rail) only B-211 ran (passed); B-209 and B-212 there are untested.
- **Regression, 2026-12-19 (Beta 4):** FR-01's fix (`295147dd`) kept a show's whole Details page back until the season's keep status was read, so the page could not take the focus the platform placed on the navigation for that read. Found by `RunTwoFindingsWalkOnDeviceTest` on the Xiaomi Pad 7 (physical, debug build of `b97c3438`; 2 of 3 runs, shows only). Fixed in `af9f791b` (head of the page drawn at once, only what follows the season's line held); `DetailsArrivalFocusTest.aShowWhoseSeasonIsReadSlowlyStillTakesFocusAsItArrives` fails without it and passes with it. On the Pad with the fix (`eb68b7f6`): 4 of 5 runs passed; the fifth, like the two before, had one sample on the rail at the very first Details sample and no focus ring drawn. Whether that sample fails the criterion is a pending decision; the phone and the Fire TV are owed on the fixed build.
- **The standard (D-89, 2026-12-20):** what the viewer sees. The platform still puts focus on the navigation for a moment as the card goes (18 to 51 of 78 to 113 readings on the stick), but no ring is drawn there and the side navigation stays closed. The walk now checks that, and that Down, Up, the way into the navigation and out of it, and Back still work. Fire TV Stick 4K Plus (physical, 2026-12-20): 4 of 4.
- **Status:** Fixed · Verified (physical, Fire TV Stick 4K Plus, debug build of the working tree that became `68c32f46`, 2026-12-16): a show (VisionQuest, from Latest) and a film (from Movies) were recorded opening; the rail stayed narrow in every frame. Xiaomi Pad 7 (physical, 2026-12-16, `RunTwoFindingsWalkOnDeviceTest`, both ways up): Details opened and Back returned to the card, but the rail's current item drew its focus ring for up to half a second as Details arrived; fixed by `ec062ee5` (focus the platform placed is not drawn on the rail; `DetailsArrivalFocusTest.theNavigationShowsNoFocusThePlatformPlacedThere` failed before it), then the walk passed on the Pad 7 both ways up with the debug build of `fef3e523`. Phone not walked. · **Last updated:** 2026-12-16

### B-210: Latest shows each new episode of a show as a card of its own, with the show's poster

- **Kind:** Reported · **Platforms:** All (shared: `library/…/Home.kt`, `latest`)
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Fix (`25a1690a`): `Library.latest` reads five times its limit of released items and gathers episodes by show, placed by the newest; the card carries `newEpisodes`, the count not finished, drawn as a count on the poster and kept in the kept Home so it shows at start. A show in Latest takes none of the show's two rows on Home (`HomeRules.compose`). `LatestRowTest.aShowIsInLatestOnceWithItsNewEpisodesCounted`, `KeptHomeTest.latestsCountsAreKeptAndAnOlderValueStillReads`; library tests pass.
- **Wanted:** A show is in Latest once, with its poster and a count of its new or unwatched episodes, placed by its newest episode's air date; opening it opens the show. What qualifies for Latest does not change. An episode shown as itself elsewhere keeps its identity (SEARCH-07, B-204).
- **Developer's clarification (2026-12-16, D-72), implemented on `feat/run3-home12`:** Latest and New Episodes are two rows. Latest is works (films released recently, each show once); New Episodes is episodes: each recently released (last 14 days, by the episode's own date), unwatched episode of a show the viewer has started is its own 16:9 card with the episode's own still (the show's poster upright in the frame where there is none, as in B-204), naming the show and the episode's number and title; several from one show are several cards and being in Latest removes none (`Library.newEpisodeCards`, `EpisodeWideCard`). Tests: `NewEpisodesRowTest` (one show with three new episodes is one Latest entry and three New Episodes cards; window, watched, future and unstarted rules), `HomeNewEpisodesUiTest` (every review size, with and without stills). The row keeps its minimum of two episodes.
- **Placed:** Run 2 blocker.
- **Status:** Fixed · Verified (physical, Fire TV Stick 4K Plus, debug build of the working tree that became `68c32f46`, 2026-12-16): each show once, Lanterns 7, Sterling Point 8, a show fully watched with its check mark. · **Last updated:** 2026-12-16

### B-211: A details page does not come back to its top when moving up

- **Kind:** Reported · **Platforms:** All with keys, controller or remote on details pages; Home's hero was fixed before
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Fix (`29b7d083`): when focus comes back into the details header, the page scrolls to its first item. `DetailsArrivalFocusTest.upThroughADetailsPageComesBackToItsTop` (television and desk) passes.
- **Wanted:** Up through a details page returns to its true top, the header whole; desktop regression test; touch unaffected.
- **Placed:** Run 2 blocker.
- **Status:** Fixed · Verified (physical, Fire TV Stick 4K Plus, debug build of the working tree that became `68c32f46`, 2026-12-16): eight presses down and fourteen up on VisionQuest brought the header back whole. · Xiaomi Pad 7 (physical, 2026-12-16, `RunTwoFindingsWalkOnDeviceTest`, both ways up): pass. Phone not walked. · **Last updated:** 2026-12-16

### B-212: The remote's menu key on the navigation opens Sources

- **Kind:** Reported · **Platforms:** Remote-controlled platforms: Fire TV, Android TV; a controller's Start is F-P1's and is not changed here
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Fix (`29b7d083`): a remote's Menu opens the focused card's Quick View and otherwise does nothing; a controller's Menu is unchanged. `QuickViewUiTest.aRemotesMenuWithNoCardFocusedStaysOnThePage` passes.
- **Wanted:** On a card the menu key still opens Quick View (F-P3); on the navigation or elsewhere it does nothing that leaves the page.
- **Placed:** Run 2 blocker.
- **Status:** Fixed · Verified (physical, Fire TV Stick 4K Plus, debug build of the working tree that became `68c32f46`, 2026-12-16): Menu on the sidebar stayed on Home; on a card it opened Quick View. · Xiaomi Pad 7 (physical, 2026-12-16, `RunTwoFindingsWalkOnDeviceTest`, both ways up): Menu on a card opens its Quick View; on the navigation it stays on the page. Phone not walked. · **Last updated:** 2026-12-16

### B-213: Movies' and Shows' Sort and filter sits under the heading

- **Kind:** Reported · **Platforms:** All (shared: Movies and Shows pages); responsive
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Fix (`68c32f46`): the heading and count on the left and Sort and filter on the right share one line on Movies and TV Shows at every width; Up from the works still reaches Sort and filter (`LibraryPagesUiTest` passes).
- **Wanted:** Title and count on the left, Sort and filter at the far right on one line, adapting to the width; both pages.
- **Placed:** Run 2, low risk.
- **Status:** Fixed · Seen on the Fire TV (physical, Fire TV Stick 4K Plus, debug build of the working tree that became `68c32f46`, 2026-12-16); phone and tablet by tests only. · **Last updated:** 2026-12-16

### B-214: A Collections pill floats above Movies' heading and opens a nearly empty page

- **Kind:** Reported · **Platforms:** Televisions and phones, where Collections is a tab of Movies and Shows (the TV-rail change of 2026-12-15); desktop has it in the sidebar
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Fix (`68c32f46`), decided by the developer 2026-12-15: Movies | TV Shows | Collections is one selector at the head of the three pages on every platform, the chosen tab the heading. Collections is no longer drawn in any sidebar, rail or pin row, stays a destination (`go`), and bumpers step past it. Its empty page is unchanged. `NavigationTest.aRemoteReachesCollectionsFromMovies`, the Collections tests pass.
- **Wanted:** Collections reached coherently from Movies and Shows without a floating pill and without a second destination; its empty page says what collections are for and offers what to do; nothing removed.
- **Found by the whole run of `89f11cb5`, fixed:** the tabs' scroll cut the last tab's focus ring on desktop, tablet and television (`606756f3`); on a phone the tabs, the count and Sort and filter shared one line, overlapped and ran under the profile button, and the selected tab was heavier than the others, against TY-04 (`b9aba4a5`: the controls go under the heading on a phone, the tabs end before the profile button when they are the top line, one weight). `CollisionAuditTest`, `CollisionAuditDevicesTest`, `ProfileWalkTest`, `TypographyRulesTest` pass on `678d963c`.
- **Placed:** Run 2, low risk.
- **Superseded, 2026-12-19 (D-83):** the selector this fix introduced is removed. Collections is in the navigation once the profile has collections or turns it on, and Movies and TV Shows have their own headings again (`fb66ce14`). `NavigationTest.aRemoteReachesCollectionsInTheRailOnceTheProfileHasSome` replaces `aRemoteReachesCollectionsFromMovies`; `PinsUiTest`, `NavigationTest` and `ScreensTest` pass (48 tests, JVM). The wanted outcome (no floating pill, no empty second destination) still holds.
- **Status:** Fixed · Seen on the Fire TV (physical, Fire TV Stick 4K Plus, debug build of the working tree that became `68c32f46`, 2026-12-16); phone and tablet by tests only. · **Last updated:** 2026-12-19

### B-215: A details page's year runs into its cast

- **Kind:** Reported · **Platforms:** All (shared details header); seen on a television's width
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Not reproduced: The Accountant at 960 × 540 dp on the Fire TV (physical, Fire TV Stick 4K Plus, debug build of the working tree that became `68c32f46`, 2026-12-16) has its title, tagline, the line "2016 · 2h 7m · R · ★ 7.1" and its overview on separate lines, and no cast in the header; no text overlaps text. What remains is legibility: the header text is drawn over the figure in the backdrop. No code changed.
- **Wanted:** Title, year and cast clearly apart at every size, long titles and casts included, films and shows.
- **Placed:** Run 3: the legibility of the header over a busy backdrop, with HOME-12's visual work.
- **Status:** Not reproduced · **Last updated:** 2026-12-16

### B-216: More Like This is on some details pages and not on others

- **Kind:** Reported · **Platforms:** All (shared)
- **Reported or found:** 2026-12-15, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `421f9926`); a product-wide finding, not one of the stick (the developer's clarification, same day).
- **Known:** Cause, read in the code: `MoreLikeThis.of` needs at least three playable related works (the same series; a maker or one of the three lead actors; or two genres within ten years); films and shows use the same rule, an episode page never shows it, and when it hides it leaves no gap. Pages without it have fewer than three such works; not a layout fault.
- **Wanted:** The same rule for films and shows; shown when there is something valid, gone without a gap when not; nothing made up.
- **Placed:** Run 3 (with HOME-10 recommendations); the investigation was time-boxed in Run 2.
- **Decided (D-81, the developer, 2026-12-17):** More Like This keeps its similarity rule and never falls back to the profile's taste; with too few similar works it shows fewer, or none. The behaviour recorded under "Known" is what was wanted: no code change is owed for the rule. What remains is to confirm "the same rule for films and shows; gone without a gap" against `MoreLikeThisTest` and `DetailsSimilarUiTest` and close the issue.
- **Confirmed (2026-12-19, automated):** `MoreLikeThisTest.aShowIsJudgedByTheSameRuleAsAFilm`, `tooFewSimilarGivesFewerOrNoneAndNothingElseIsBroughtIn`, `withFewerThanThreeThereIsNoRow` and `DetailsSimilarUiTest.aFilmWithFewerThanThreeSimilarHasNoRow` hold the decided behaviour; they run again in Phase 3's consolidated run. Closing the issue is the developer's decision.
- **Status:** Open (behaviour confirmed, no change owed) · **Last updated:** 2026-12-19

### B-217: The select (OK) sound is unpleasant

- **Kind:** Reported · **Platforms:** Wherever menu sounds play (Android, Fire TV, desktop); heard on the Fire TV
- **Reported or found:** 2026-12-16, by the developer, during B-203's listening check on the Fire TV Stick 4K Plus (physical, debug build of `b56ebddb`).
- **Wanted:** a subtle, clean confirmation sound that suits a media app: no harsh click, no sharp high frequencies, not loud; distinct from the move and Back sounds; not the move sound reused; adds no latency and does not get in the way of fast navigation. The move and Back sounds stay.
- **Which sound (the developer, 2026-12-16):** the one heard on choosing a film's poster or a navigation item: `MenuSound.OPEN`, the rising glide 440 → 659 Hz over 150 ms (`MenuSoundDesign`), not `CONFIRM` (D-73).
- **Audition, 2026-12-16 (Fire TV Stick 4K Plus, physical, debug build of `c7b814fc` with `SoundAuditionOnDeviceTest`):** today's open, move and close sounds, then five candidates through Reflux's own `AndroidSounds`, each three times and once after two moves: A soft pluck (659 Hz, 110 ms), B two-note step (523 then 784 Hz, 140 ms), C muted bell (880 Hz with an inharmonic partial, 150 ms), D warm tap (392 Hz, 75 ms), E short lift (523 to 587 Hz, 95 ms). Played twice. **The developer chose A, the soft pluck.**
- **Approach:** a few alternatives auditioned on the Fire TV's own output, not chosen on a computer's speakers. **The replacement is the developer's choice:** alternatives are presented for listening before one is adopted.
- **Fix:** `MenuSoundDesign`'s OPEN is the soft pluck exactly as auditioned (659.3 Hz with its octave at 0.18, decays 10 and 16, 110 ms, peak -28.9 dBFS, the same as before); move, close, confirm and refused unchanged. `MenuSoundsTest`'s "open rises" became "open holds its note" (the design changed by the developer's choice, not to pass). `MenuSoundsTest`, `SoundQueueTest`, `HapticsTest` and `AndroidSoundsTest` pass (JVM).
- **In use, 2026-12-16 (Fire TV Stick 4K Plus, physical, debug build of `e015797a`, its own remote):** the developer chose posters and navigation items and called the sound "perfect".
- **Status:** Fixed · Verified by ear (physical, Fire TV) · **Last updated:** 2026-12-16

### B-218: The Movies | TV Shows | Collections selector spoils the head of the page

- **Kind:** Reported (design) · **Platforms:** All, since B-214's fix made it one selector at the head of the three pages on every platform; seen on the Fire TV
- **Reported or found:** 2026-12-16, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `b56ebddb`): the three-option selector looks worse than the page's earlier heading and count, and does not fit the look the developer prefers.
- **Context:** the selector was the developer's decision of 2026-12-15 for B-214 (Collections reached from Movies and Shows without a floating pill or a second destination). That decision stands until the developer replaces it.
- **Wanted:** access to Movies, TV Shows and Collections kept, without a cluttered head; compared with the earlier heading treatment; its behaviour on Fire TV, Windows and Linux looked at.
- **Approach:** alternatives rendered and presented; **no navigation redesign without the developer's approval.**
- **Decided (D-83, the developer, 2026-12-19):** remove the selector; Movies and TV Shows are destinations with their own headings; Collections goes to the navigation beside the pinned places where the profile has or shows it.
- **Fix:** `fb66ce14`. The head of Movies, TV Shows and Collections is the page's name and count, as before B-214, with Sort and filter beneath. Tests: `NavigationTest` (14), `ScreensTest` (23), `PinsUiTest` (11) pass (JVM, 2026-12-19); renders `phone-movies`, `navigation-phone-bar-five` looked at. **Device check owed:** the head of Movies on the Fire TV and a phone.
- **Status:** Fixed (automated), device check owed · **Last updated:** 2026-12-19

<a id="b-219"></a>
### B-219: The focus glow looks like several translucent rings, not a soft glow

- **Kind:** Reported (defect) · **Platforms:** All with directional focus (televisions, controllers, keyboards); most visible on the Fire TV; the developer recalls it from early in Reflux
- **Reported or found:** 2026-12-16, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `b56ebddb`).
- **Wanted:** the white outline kept; the glow around it a smooth, gradual diffusion with no visible concentric lines or hard edges; still clearly visible on a television; the same on every kind of component. Not fixed by lowering opacity alone: the way it is drawn is to be found and replaced.
- **Where:** `focusGlow` in `ui/.../components/Controls.kt`.
- **Cause:** the glow was six stroked outlines, 2 dp apart, each at one alpha (0.16 stepping down by 0.023 per ring): a staircase of six plateaus, each 2 dp wide, 5 to 6 of the display's 256 levels apart on a dark page (measured on a flat background: plateaus 4 px wide at 2x, steps of 6), with a hard edge between them and a hard last edge. Its corners were also drawn from the same corner radius at every size, so the rings were not parallel there.
- **Fix:** one gradient in bands one pixel wide (at most 32), each stroked on an outline grown from the shape's own (a rounded corner's radius grows with it), with alpha following a smooth S-curve (zero slope at the ring and at the far edge), peak 0.16, reach 16 dp (was 12). The outlines are made once per size (`drawWithCache`); a frame of the animation only draws them again at the animated strength. Public sizes: `FocusRoom` (ring and glow), `FocusGlowReach`.
- **Tests:** `FocusGlowTest` (samples the light outward from the ring on a flat background: it only falls, and no step exceeds 2.5 levels at 2x, 4 at 1x). Before: both fail (steps of 6, plateaus). `FocusGlowRendersTest` saves renders at 960 x 540 (2x) and 1440 x 900.
- **Found after the merge (`b0a8e44e`), 2026-12-16:** `CollisionAuditTest.aDeskAtTheLargestInterfaceSizeSourcesAndProfiles` failed (Sources at 150 %: the "In your library" switch's ring covers the card's header beside it); it passed at `f5dac112`, and the glow's own commit (`1dcd2180`) alone on `f5dac112` fails it, so the glow exposed it. The ring is unchanged: lit by the glow under it, its anti-aliased edge now reads as ring to the audit's probe. The overlap itself is old: the switch's row started 4 dp from the header while a ring reaches 5 dp. Fixed in the layout, not the audit: the row starts `FocusRingReach` (6 dp) from the header. After the fix `CollisionAuditTest` 12 of 12 pass, no findings; `CollisionAuditDevicesTest` passed 18 of 18 with no findings before it.
- **Verification:** unit and render only (desktop toolkit). **Device check owed:** on the Fire TV Stick 4K Plus, that the glow reads as one gradient and the interface does not lag more than before (B-221); the cost is about 3 times the strokes of the old glow on the one focused element, with no allocation per frame.
- **Status:** Fixed in source, device check owed · **Last updated:** 2026-12-16

### B-220: Rows clip the focus glow at their edges

- **Kind:** Reported (defect) · **Platforms:** All with directional focus; seen on the Fire TV
- **Reported or found:** 2026-12-16, by the developer, on the Fire TV Stick 4K Plus (physical, debug build of `b56ebddb`): in several places the container of a row leaves too little room, so the focused item's glow stops sharply at the container's edge.
- **Wanted:** room for the whole focus treatment in every focusable row, at its first and last item and near the screen's edges, by fixing the rows' layout rather than per-component offsets, without changing alignment, spacing or scrolling otherwise.
- **Cause:** a scroller clips at its ends along the axis it scrolls (across it, the toolkit's clip reaches 30 dp past its bounds). Rows and lists left `FocusRingReach` (6 dp), the ring alone, or a margin, at their ends, while the glow reaches 22 dp: the library's tabs and the pinned places (ring only), the player's menu tabs (2 dp), the library's chips and a source's libraries (none), the vertical lists of the view panel, the folder picker and the player's menus (6 dp), and the television's navigation list (10 dp).
- **Fix:** one shared constant, `FocusRoom` (22 dp), and one modifier, `focusRoom`, which measures the scroller that much larger at both ends and places it that far out, with the same padding added inside the scroll: the clip is wider, the items, the spacing and the space taken in the page are what they were. The tabs' own `ringRoom` is replaced by it. Home's and Details' rows have a page margin (64 dp on a television) at their ends and needed nothing along their scroll.
- **Not changed then:** the desktop and tablet sidebar was a rounded glass panel that clipped the glow at its edge; `FocusRoomTest` skipped it. **Since the solid column (UX-30, D-67, merged `d0c3d1ce`)** the skip is gone: the navigation's list is held to the same room as every other scroller, and `FocusRoomTest` walks the column through every destination on the desktop sidebar, the tablet rail and the television rail, requiring each ring to stay `FocusRingReach` from the window's edge and from the hairline (5 tests pass; with the sidebar's inset narrowed to 4 dp as a check, the desktop walk fails at every destination).
- **Tests:** `FocusRoomTest` walks Home, Movies, TV Shows, Collections, Search, Settings, a show's and a film's page with a controller at 960 x 540 (2x) and 1440 x 900, and fails where what has focus is less than `FocusRoom` from the end of the scroller that scrolls it (the end of its own scroll, not the window's edge).
- **Verification:** unit (desktop toolkit). **Device check owed:** the Fire TV, first and last tab, the pinned row on a phone, the player's menus.
- **Status:** Fixed in source, device check owed · **Last updated:** 2026-12-16

<a id="b-221"></a>
### B-221: The interface sometimes lags while a direction is held on the Fire TV

- **Kind:** Reported · **Platforms:** Seen on the Fire TV Stick 4K Plus; others not known
- **Reported or found:** 2026-12-16, by the developer, during B-203's listening check (physical, debug build of `b56ebddb`, Movies, 182 films): the sounds keep up, the focus movement and page sometimes do not.
- **Context:** related to B-200 (frame delays on the stick); the audio and the drawing are measured separately, their causes not assumed to be shared. A debug build's speed is not the release's (HOME-11, 2026-12-16), so it is measured on a release-compiled build as well.
- **First measurement, 2026-12-16 (Fire TV Stick 4K Plus, physical, debug build of `b56ebddb`, Movies grid, 30 Down keys sent in one `adb shell input keyevent` call, `dumpsys gfxinfo` reset before each burst):** Down: 66 frames, 92 % janky, median 113 ms, 90th 150 ms, 45 slow UI-thread frames; Up: 66 frames, 97 % janky, median 65 ms, 44 slow UI-thread frames; a second Down: 88 % janky, median 69 ms. A debug build; the release-compiled build is still to be measured, and the cause is not yet found.
- **Cause (2026-12-28, the same kind of stick, a build compiled as a release):** the focus glow. The fix of [B-219](#b-219) drew it as 32 outlines in every frame, and made the outlines anew in every frame of its fading in, though they were meant to be made once. With the glow switched off the median frame along a row went from 31 to 11 ms; no other layer came near it. The device check of its speed that B-219 owed had not been made.
- **Fix:** the bands are drawn once into a picture, shared by controls of one size and bounded by the pixels it holds; a frame only lays it down with the glow's strength, without composing anything.
- **Measured after:** along a row no late frames (66 % before), the Movies grid 0 to 8 % (50 to 52 %). More in [B-200](#b-200).
- **Tests:** `FocusGlowPictureTest` (the picture against the bands drawn as before, at four densities and six shapes; one for a row of cards; bounded), `FocusGlowTest`, `FocusRoomTest`.
- **Status:** Fixed (measured on the physical Fire TV Stick 4K); a direction held on the remote itself is still to be tried by hand · **Last updated:** 2026-12-28

### B-222: A fast run of Down presses in the Movies grid loses the column

- **Kind:** Found (defect) · **Platforms:** Seen on the Fire TV Stick 4K Plus; others not yet tried
- **Reported or found:** 2026-12-16, while measuring B-221 (physical, debug build of `b56ebddb`, Movies, 182 films): from the 5th column, a burst of 8 Down keys (one `adb shell input keyevent` call) left focus in the 2nd column, the next burst in the 1st, where it stayed. Down pressed once every 1.2 s kept the 4th column through six rows. An earlier burst of 30 from the 4th column also ended in the 1st. Screenshots kept outside the repository.
- **Wanted:** focus keeps its column however fast Down or Up is pressed or held, except where the next row is shorter.
- **Known:** Cause: the toolkit's focus search for Down looks among the cards that are composed and placed; a press that arrives before the frame that placed the cards the last move brought into being (the grid's beyond-bounds line) finds new cards that have no place yet, all at the grid's corner, and focus goes to one of them: the second column, then the first. The stick's frames are slow (B-221), so a burst of keys outruns them. Reproduced in `GridFocusKeptTest` with a television layout of five columns, the clock held between presses: Film 25 (fifth column) then a card at the corner, then the first column. Fix (`dd447e51`): `GridMoves` (`ui/.../screens/GridFocus.kt`, used by `PosterGridContent`) takes Up and Down in a poster grid before the toolkit's search (`FocusEntry.verticalMoves`, called from `RefluxApp`'s `moveFocus`): the card a row away is the one `columns` further on (the count the grid was laid out with), the last card where the row below is shorter, and nothing where there is no row (the toolkit then leaves the grid, up to its controls). A card not composed yet is scrolled towards, and a press made meanwhile goes on from where the earlier one was headed, so none is lost. Not changed: Search's and Collections' own grids (no report).
- **Tests:** `GridFocusKeptTest.aFastRunOfDownKeysKeepsTheColumnAndLosesNoPress` (a television layout, five columns, three bursts of eight Down presses with none, one, two or three frames between the presses; the column holds and the three bursts end where 24 presses made one at a time end). Before the fix it failed (the column went from 836 to 347 px after the first burst); after it passes (five runs).
- **Verification:** Fire TV Stick 4K Plus (physical, debug build of `dd447e51`, Movies, 182 films, five columns), 2026-12-16: from the fifth column, three bursts of eight Down keys, each one `adb shell input keyevent` call, kept the fifth column (rows Daredevil, Guardians of the Galaxy Vol. 3, Murder Mystery 2); eight Up keys kept it; thirty Down keys ended on the last card, the shorter last row's second column, as intended. Screenshots kept outside the repository.
- **Status:** Fixed · Verified (physical, Fire TV Stick 4K Plus, debug build of `dd447e51`, 2026-12-16) · **Last updated:** 2026-12-16

### B-223: Back from Details to the Movies or Shows grid on a phone comes back with fewer columns and focus on another card

- **Kind:** Found (defect) · **Platforms:** Seen on the Nothing Phone (2a), upright (physical); the Xiaomi Pad 7 passes the same check; others not yet known
- **Reported or found:** 2026-12-16, by `RunTwoFindingsWalkOnDeviceTest` (B-209's return check), debug build of `b56ebddb`, real key events: on Movies, Ember Court focused in a 3-column grid, OK, then Back: the grid is drawn with 2 columns, scrolled elsewhere, and focus is on Don't Say Good Luck. On Shows the same: Lantern Hill chosen, focus back on The Gentlemen in a 2-column grid. Home's shelves return to the chosen card. Screenshots kept outside the repository.
- **Wanted:** Back from Details returns to the same grid, the same number of columns, the same scroll position and focus on the card that was chosen.
- **Known:** Cause: a remote's centre key (`Key.DPAD_CENTER`, which `adb shell input keyevent 23` sends, and Back) is read as a controller's on anything but a television (`InputModalityTracker.keyPressed`), so the layout goes from keyboard to directional on the press that opens Details, and a phone's posters grow by 15 % (`AdaptiveLayout.profile`): three columns become two. The change is made while Details is in front; the grid that comes back has its saved scroll position (the same first item) but a row now holds fewer cards, so the card that was chosen lies below what is composed. `rememberFocusReturn` can only give focus back to a card that composes, and nothing did; the toolkit's own fallback took the first. A tablet's wider window holds the same number of columns either way, which is why the Xiaomi Pad 7 passed. The change of columns by that key is the layout's design (a controller's larger targets) and is left as it is. Fix (`dd447e51`): `KeepsTheChosenCardInView` (`GridFocus.kt`): as the grid first appears, and again whenever its columns change for focus that is shown, the card in `FocusEntry.left` is scrolled into the window if it is not in it (a third of the way down), so it composes and takes focus back.
- **Tests:** `GridFocusKeptTest.backFromAFilmsPageOnAPhoneComesBackToTheCardThatWasChosen` (412 by 915 dp, touch, then arrows, the centre key, Back): failed before the fix (no card had focus after Back), passes after; `backFromAFilmsPageWithAControllerComesBackToTheSameGrid` (a controller throughout: the same columns, the same card in the same place) passes before and after, as a guard.
- **Status:** Fixed (automated). The Nothing Phone (2a) was not driven: another app was in front when the check was made, so the device walk (`RunTwoFindingsWalkOnDeviceTest`, upright and on its side) is still to be run · **Last updated:** 2026-12-16

### B-224: Recently Added holds works older than seven days, and works without a usable date

- **Kind:** Found (defect against a requirement) · **Platforms:** All (the rule is in the library, `library/.../Home.kt`)
- **Reported or found:** 2026-12-16, during Run 2's remediation, by `RecentlyAddedWindowTest` (new, branch `test/run3-home-criteria`), written to name AC-HOME-02-5 and AC-HOME-02-6.
- **Requirement:** AC-HOME-02-5, "A work is in Recently Added only within seven days of its date added (D-23), and is gone from the row after them", and AC-HOME-02-6, "A release or premiere date never makes a work eligible for Recently Added, and neither does a missing or future date"; both the developer's requirements of 2026-12-15 (`98c32866`, HOME-02, the row). Run 2's closure took them as implemented by `Hero.ADDED_DAYS`, which limits only the hero's picks of what was added this week.
- **Evidence:** the row is the newest works by date added with no time limit (`queries.datesAdded(…)`, `newest = dates.take(rowLimit)`). The test's five cases fail: a work added seven days and a minute ago, and one 30 days ago, are in the row; 12 works 21 to 32 days old fill it behind the one of this week; works with no date, a zero date and a future date are at its end; with nothing inside seven days the row is still shown. The order itself is D-23's in every case (newest first, undated last).
- **Wanted:** the row holds only works whose D-23 date added is within the last seven days, the seventh day included; a work without a usable date is never in it; with none, no row. The date's source (D-23) is not changed.
- **Fix:** `Library.home` keeps from D-23's dates only those within `HomeRules.RECENTLY_ADDED_DAYS` (7), the seventh day included; a work whose date is missing, zero or in the future is never in the row, whatever its first-seen time; the hero's "added this week" uses the same constant. The row's note in the layout editor says "Added to your library in the last week". `59050108` (branch `test/run3-home-criteria`), merged into `fix/run3-regression` in `2ba0f564`. The shared interface fixture dated its files 8.8 to 10 days back, so its Recently Added would have been empty; it was written so "a library made over time has a Recently Added" and now dates them six days back, two hours apart (`8a06926a`).
- **Tests:** `RecentlyAddedWindowTest` 5 of 5 (all five failed before); `:library:jvmTest` 476 tests, 475 passed, 1 skipped, 1 failed: `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas`, an SQLite I/O error while truncating a temporary file. That test does not touch Home; alone it passed 12 of 12, 3 of 3 runs. After the fixture change, each alone: `HeroHoldTest` 3, `HeroStatesTest` 4, `HeroFocusTest` 2, `HeroSwipeTest` 11, `HeroRendersTest` 6, `HomeChoicesTest` 6, `HomeEditorUiTest` 4, `HomeFocusTest` 6, `HomeLoadingUiTest` 2, `HomeRowsChosenUiTest` 3, `KeptHomeUiTest` 7, `SourcesInlineAndBrandHomeTest` 8, `HomeNewEpisodesUiTest` 2: all passed. `HomeEntryMatrixTest` 10, 1 failed: `aPageScrolledAwayFromItsStartIsEnteredWhereItIs`, a wall-clock budget, 1,319 ms against 1,200 on the Movies page. Alone it passed 3 of 3 (762 to 834 ms). The full interface suite after the fixture change is owed. Windows development machine, toolkit tests.
- **Status:** Fixed (automated; full suites passed at `e9ee1068`) · **Last updated:** 2026-12-17

### B-225: The hero moves on by itself while it has focus

- **Kind:** Found (defect against a requirement) · **Platforms:** Every form with focus in the hero: televisions, a controller or a keyboard
- **Reported or found:** 2026-12-16, during Run 2's remediation, by `HeroHoldTest.whileTheHeroHasFocusItDoesNotMoveOn` (new, branch `test/run3-home-criteria`): on the television layout, focus on the hero's Play, the suggestion on show changed after one dwell (8 s): Parasite, then Heat.
- **Requirement:** AC-HOME-06-10, "While the hero has focus, a finger on it or the pointer over it, it does not change by itself" (the developer's requirement of 2026-12-15).
- **Cause:** in `HomeScreen.kt` the hero's rotation stops for the pointer (`!hovered`) but not for focus: gaining focus only restarts the wait (`carousel.touched()`), so focus held on the hero lets it move on after each dwell.
- **Expected:** no change by itself for as long as focus is anywhere in the hero; when focus leaves, nothing changes at once, and it moves on after a whole dwell from then. The pointer already behaves so (`HeroHoldTest.whileThePointerIsOverTheHeroItDoesNotMoveOn` passes both ways).
- **Fix:** focus anywhere in the hero holds it, as the pointer over it does, and so does a finger resting on it, from touch to lift (it only watches the touch; swipes and buttons see it as before); each lets go into a whole new dwell. `869500d0` (branch `test/run3-home-criteria`), merged into `fix/run3-regression` in `2ba0f564`.
- **Tests:** `HeroHoldTest` 3 of 3, which failed before: focus held through four dwells (32 s) with no change, then no change at once nor at 7 s after focus leaves, and a change after a whole dwell; the pointer's two sides; a finger's. Hero classes as under B-224. Windows development machine, toolkit tests; the television's focus is simulated, not the Fire TV.
- **Status:** Fixed (automated; full suites passed at `e9ee1068`; Fire TV by remote owed) · **Last updated:** 2026-12-17

### B-226: The Downloads page can list one copy twice and end the app

- **Kind:** Found (defect, crash) · **Platforms:** All (the page's model, `ui/.../state/OfflineModels.kt`)
- **Reported or found:** 2026-12-16, by the full regression of `1e6d39f9` (Run 3): `DownloadsPagesUiTest.theQueueIsPausedResumedRetriedAndArrangedWithoutDragging` failed with `IllegalArgumentException: Key "dff650bba8212f8b7" was already used`, 3 of 3 runs alone ([triage](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-3-REGRESSION-TRIAGE.md), failure 11).
- **Cause:** `downloadsModel` read the profile's downloads twice outside a transaction: once for "Downloading" (`visibleDownloads()`), once for "Waiting" (`waitingDownloads()`, which reads them again). A copy paused, resumed or started between the two reads was in both sections, and the page, which keys its lines by the copy, threw. The code is older than Run 3 (`d07c20c8`, 2026-12-05); the solid navigation column's cheaper frames made the timing that exposes it reliable in the test.
- **Fix:** both sections from the one read, "Waiting" in the queue's order (`inQueueOrder`). `0c1d6206`, branch `fix/run3-regression`.
- **Tests:** `DownloadsModelSnapshotTest` (new): the page is read again and again while a copy is paused and resumed; before the fix it failed at the third read ("is both downloading and waiting"), after it 3 of 3 runs passed (16, 13 and 13 reads across 22, 19 and 16 pauses). `DownloadsPagesUiTest` 16 of 16, 3 of 3 runs. Windows development machine, toolkit tests.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-17

### B-227: A quick second press on Home's layout page can be lost

- **Kind:** Found (defect) · **Platforms:** All with a pointer or a finger (the layout page, `ui/.../screens/HomeLayoutScreen.kt`)
- **Reported or found:** 2026-12-16, by the full regression of `1e6d39f9`: `HomeRowsChosenUiTest.aCollectionIsAddedToHomeMovedFirstAndTakenOff` timed out waiting for a row to move up, 3 of 3 runs alone (triage, failure 9).
- **Cause:** after a change the page reads Home's layout again in the background. When that read lands while the next press is held, the row moves up, out from under the pointer or finger, before it is let go; the release falls outside the button and the toolkit rightly cancels the press. Instrumented: the press reached the button and the row moved 109 px between its press and its release. (The triage first named a press made on the page's stale order; with each change made on what was kept, the press was still lost, and the instrumentation showed the movement.) Older than Run 3 (`53d3871f`, 2026-12-15), exposed by the solid column's cheaper frames.
- **Fix:** the page shows nothing new while a press is held, and the order an earlier press made appears once it is let go; every change on the page (move, show or hide, cards, genres, add, take off, restore, reset) is made on what is kept at that moment, one at a time, never on what the page showed. `608e71c3`, branch `fix/run3-regression`. `HomeEditorUiTest`'s restore press now waits until the page offers the button, as a viewer must: before it, the press reached a button the page still showed disabled.
- **Tests:** `HomeRowsChosenUiTest.pressesInQuickSuccessionAreEachCounted` (new): two presses of Move up with no wait between them move the row two places, and a genre switched twice is as it was; it failed before the fix ("Timed out waiting for two places up"). `HomeRowsChosenUiTest` 3 of 3 tests, 3 of 3 runs; `HomeEditorUiTest` 4 of 4; `HomeChoicesTest` 6 of 6; `CollectionsRenderTest` 1 of 1. Windows development machine, toolkit tests.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-17

### B-228: A page opening further in drifts sideways beside the navigation column

- **Kind:** Found (defect against a requirement) · **Platforms:** Every layout with the navigation column (desktop, tablet, television)
- **Reported or found:** 2026-12-16, by the full regression of `1e6d39f9`: `PageMotionTest.eachRelationHasItsOneMovement`, "comes up from behind, without travelling": at 1440 the arriving page moved 3.2 px across (triage, failure 12).
- **Requirement:** AC-UX-24-1, a page further in scales up from behind without travelling.
- **Cause:** the page transitions scale the full-window container about the window's middle; since D-67 a page begins at the column's edge, so its own middle is half the column's width off it, and a page growing from 97 % moved towards the window's middle. Introduced by the sidebar merge (`d0c3d1ce`).
- **Fix:** every scaling transition scales each page about the middle of its own box, the arriving and the leaving one each about its own. `d2583951`, branch `fix/run3-regression`.
- **Tests:** `PageMotionTest` 15 of 15, 3 of 3 runs; every relation now moves 0.0 px across and down where it should not, at 1440 and 412 wide. Windows development machine, toolkit tests.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-17

### B-229: Before Home is made, Search can guess Home's genre rows differently

- **Kind:** Found (inconsistency, by code review) · **Platforms:** All (shared)
- **Reported or found:** 2026-12-17, in the H3 review (finding R6), by reading `feat/run3-taste`; not reproduced.
- **What:** Search's idle page leaves out of its suggestions any genre Home already has a row for (`searchOffer`'s `onHome`). Once the profile's Home has been made in the process, that set is the rows Home showed (`Library.genresOnHome`). Before that, it is a guess, `homeGenreRows`, made from the profile's *finished films* only. Since HOME-10, Home orders its genres by the profile's taste: finished *and started* works, films and shows.
- **When it can differ:** only when Search is opened before Home has been read in the process for that profile, and only if started works (or shows) change the profile's top two genres, or a genre row would not survive Home's rules (too few unfinished works, the overlap and row-start rules).
- **What the viewer could see:** a suggestion for a genre Home also has a row for (a duplicate), or one held back for a genre Home does not show. It lasts until Home is read, which happens behind the kept Home at every start (HOME-11). The guess could already be wrong in the second way before HOME-10.
- **Fix, when taken:** build the same `Taste` in `homeGenreRows` from the films (finished and started) and the shows, or make Search wait for Home's first reading. Deferred by the developer (2026-12-17): not part of H3.
- **Status:** Open (deferred) · **Last updated:** 2026-12-17

### B-230: A downloaded episode can play without sound where streaming it had sound

- **Kind:** Reported (the developer, 2026-12-19: a downloaded episode fails to play, with an error about audio transcoding) · **Platforms:** Android (phone and tablet); possibly Fire TV and Google TV without a receiver
- **Reported or found:** 2026-12-19. The exact message and the episode's audio codec are not known yet (the screenshots did not arrive).
- **What the code did before the fix (read 2026-12-19):** a download is the server's original file, byte for byte (`downloadTarget`), and the copy's version carries the original's stream description. Streaming, a server that converts sound (`SERVER_AUDIO_CONVERSION`, Jellyfin and Plex) is asked for converted sound when the device cannot decode the original (`DeliveryMode.AUDIO_CONVERSION`); the copy on the device is in `DownloadsSource`, which converts nothing, so the same audio plan is not open to it. Android decodes only what MediaCodec lists (no FFmpeg extension in the build). A version whose sound nothing on the device can decode is `NO_PLAYABLE_AUDIO`, a *degraded* verdict, not an unplayable one, so the offline planner downloads it without a word, and Best Version prefers the copy on the device over the server's when the two are otherwise equal, also while the server is reachable.
- **Measured on the Nothing Phone (2a) (physical, `dumpsys media.player`, 2026-12-19):** audio decoders AAC, MP3, FLAC, Opus, Vorbis, PCM, AMR-NB/WB, G.711, IAMF. **No AC-3, E-AC-3, DTS or TrueHD decoder.** Most streaming-service and disc episodes carry E-AC-3, AC-3, DTS or TrueHD sound.
- **Compatibility before the fix, as the planner decided it (from the code):**

  | Sound in the file | Phone (2a), streamed from Jellyfin or Plex | Phone (2a), downloaded copy | A device with that decoder, or passthrough to a receiver |
  | --- | --- | --- | --- |
  | AAC, MP3, FLAC, Opus, Vorbis, PCM | Plays as it is | Plays | Plays |
  | AC-3, E-AC-3 | The server converts the sound | **Plays without sound** (`PLAYS_WITHOUT_AUDIO`) | Plays, or passed through |
  | DTS, DTS-HD MA, TrueHD | The server converts the sound | **Plays without sound** | Plays where decoded or passed through |
  | A file with a second, playable track (for example AC-3 and AAC) | Plays the playable track | Plays the playable track | Plays |

- **Hypothesis (not confirmed):** the reported episode's sound is one of the formats the device has no decoder for; streamed, the server converted it; downloaded, nothing does. The report's wording ("transcoding") is not a string Reflux has; Reflux's own text for this case is "No audio track can be played on this device", and its playback report says "The server converts the sound; the picture is the original." for the streamed case.
- **Reproduction (automated, 2026-12-19):** `OfflineTest` pinned the fault with a converting server and the phone's measured decoders: streamed, the sound was converted; the AC-3 film was downloaded without a word; the copy was chosen while the server was there and played without sound. That test became the two named below.
- **Fix (implemented 2026-12-19 and 2026-12-20):**
  - Android decodes in software what the device cannot: Media3's FFmpeg renderer, after the platform's, so the device's decoder or passthrough comes first. The planner is told what the library itself says it decodes on that device (`softwareAudioDecoders`).
  - A version that would play without sound loses to the same work with sound (`VersionSelector`, compatibility), so a silent copy no longer beats a server that converts.
  - A download whose sound nothing here decodes says so: "Downloading. This device can't play its sound, so the download will play without sound."
  - The support report names the formats decoded in software.
- **Dependency and licences:** [DECISIONS.md, 2026-12-20](decisions/DECISIONS.md), with four conditions before any build is distributed (patent review, licensing review, corresponding source, provenance). None is met.
- **Left out of Beta 4's closed test (D-92, 2026-12-20):** the decoders are built only with `-Preflux.softwareAudio=true`. In every other build the behaviour is the table's "before the fix" with the rest of the fix kept: a version with sound is preferred, a server converts, and a download without sound is said to be one. The device results below are of builds that had the decoders.
- **Built for Media3 1.9.0, used with 1.11.1:** every Media3 member the artifact refers to exists in 1.11.1 (checked in the bytecode), and it runs on both devices below. A Media3 upgrade needs the same check.
- **Tests (automated):** `OfflineTest.aCopyWhoseSoundNothingHereDecodesIsSaidSoAndTheServerPlaysWithSound`, `OfflineTest.aCopyWhoseSoundIsDecodedInSoftwarePlaysWithSound`; on a device, `CodecMatrixOnDeviceTest`.
- **Physical devices (2026-12-20; VERIFICATION.md):** AC-3, E-AC-3, DTS and TrueHD play, seek and play on, on the Nothing Phone (2a) (all four by FFmpeg) and the Pad 7 (AC-3 and E-AC-3 by its own Dolby decoder, DTS and TrueHD by FFmpeg). AAC, MP3, FLAC, Opus and PCM stay on the device's own. The sound was muted and not listened to: the evidence is the decoder in use and the moving clock.
- **Corrected the same day:** that evidence was wrong for TrueHD. The clock of a short film moves without sound too, and the stereo TrueHD clip had none ([B-236](#b-236-stereo-and-mono-truehd-has-no-sound-on-android-and-a-long-film-does-not-start)). The matrix now counts the sound handed to the output.
- **Formats FFmpeg cannot write (Pad 7, physical, 2026-12-20):** samples from FFmpeg's own test suite, put into films of 40 s: TrueHD mono, DTS-HD MA 7.1, DTS:X (its DTS-HD MA core), DTS-ES, E-AC-3 7.1 with Atmos and E-AC-3 5.1 play with an output active and no decoder error. TrueHD with Atmos is decoded by the same FFmpeg on a computer and was not played on a device.
- **Outstanding, so this stays open:**
  - DTS-HD MA, DTS:X and Atmos as objects: what is heard is the ordinary channels; nothing here renders objects.
  - Fire TV with a receiver, and Google TV: not run. Fire TV on a television: see VERIFICATION.md, 2026-12-20.
  - Jellyfin, Plex, SMB and WebDAV end to end, streamed and downloaded: not run on a device with these builds. The server's conversion as the fallback is covered by the planner's tests only.
  - Sound heard by a person, and passthrough.
  - The developer's own episode: its exact message and codec are still not known, so the report itself is not shown to be fixed.
  - The four conditions before distribution.
- **Status:** Open. Implemented; automated and partly verified on physical devices · **Last updated:** 2026-12-20

### B-231: Windows may be kept from restarting while Reflux is installed

- **Kind:** Reported (the developer, 2026-12-19: Windows apparently could not restart) · **Platforms:** Windows
- **Reported or found:** 2026-12-19; when it happened, what was open and which message Windows showed are not known.
- **What is installed on the development machine (read 2026-12-19):** Reflux `0.9.0-beta.3` in `%LOCALAPPDATA%\Programs\Reflux`, FileVersion 0.9.33, its `app\Reflux.cfg` **without** `win.norestart=true`: the launcher of JDK 21's jpackage, the one B-026 found staying behind, with two error boxes, when Windows asks every process of the application to close. Beta 4's source has the fixed launcher (`desktop/app/build.gradle.kts`, `WindowsLauncher`); Beta 3 does not.
- **Code read (2026-12-19):** Reflux registers no shutdown hook, no `QuitHandler`, no power request of its own; its single-instance threads are daemons; the master-volume COM thread joins the multithreaded apartment (ruled out). libmpv keeps the system awake while a video plays (its `stop-screensaver`), which Windows' own updates wait for; that alone does not refuse a restart.
- **Lead tested (2026-12-20), not supported:** that B-026's launcher, left behind when asked to close, holds the restart. It was left behind each time every process was asked to close (Beta 3, 4 of 4 trials, two of them on its main window), and Windows still ended the session 1.2 to 4.7 s after the restart was asked for.
- **Investigation (2026-12-20, a Windows 11 VM; [VERIFICATION.md](verification/VERIFICATION.md#b-231-2026-12-20-restarting-windows-with-reflux-in-a-vm), [logs](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/b-231-windows-vm)):** 32 restarts with `shutdown /r`, not forced, on Windows 11 Home 10.0.26300, with the published Beta 3, with a build of `667c1552`, and without Reflux. No application held a restart: sign-out came within 6.5 s in all 32, with no hang or error event. Every window of both builds allows the session to end, and Reflux closes as it is asked.
- **What did stop three restarts:** the VM itself froze after Windows had ended the session. Reflux had already closed in two of the three, and the same VM froze once on an idle desktop without Reflux. All three were in Beta 3 trials (of 18; none in 14 others), which chance alone would give about one time in six.
- **Classification:** none of a veto, a lingering process that holds the restart, an application delay or a launcher defect was reproduced. The reported occurrence stays unexplained. **No product change:** nothing was reproduced to fix.
- **Not tested:** a restart while a video plays, with an update waiting, from the Start menu, a sign-out, or on a physical computer.
- **Probe:** `Run-Probe.ps1` (sends `WM_ENDSESSION`) was not run. Its question alone, `Probe-EndSession.ps1`, can print "REFUSES" for a window that goes away while it is asked, because Reflux is already closing; that is not a refusal.
- **Needed to go further:** from the next occurrence, the name Windows shows on "This app is preventing you from restarting", whether a video was playing or an update waiting, and the System log's events 1074 and 6006.
- **Status:** Not Reproduced (Windows VM); stays open · **Last updated:** 2026-12-20

### B-232: A show's page can arrive a few pixels scrolled on a television

- **Kind:** Found (by `DetailsArrivalFocusTest`, 2026-12-20) · **Platforms:** Television layout; the code is shared · **Priority:** Low, provisional
- **What:** a show's page opens about 6 px below its top. Nothing is cut or unreachable, and coming back up reaches the top.
- **Cause (read in the code, with the test's measurement):** the chosen season's tab asks to be brought into view as the page is composed (`SeasonTabs`, `bringIntoView()`). It is meant for the row of tabs, sideways; the page's own list answers as well and scrolls. It was there before the work of 2026-12-20.
- **Fix (2026-12-20):** the row of tabs moves itself, sideways only, to the chosen season; nothing asks the page any more (`SeasonTabs`).
- **Tests:** `DetailsArrivalFocusTest.upThroughADetailsPageComesBackToItsTop` now requires the page to arrive at its true top (it allowed 8 px before); `SeasonSwitchTest.theChosenSeasonIsSaidAsSelectedWithItsCountAndKeptInView` keeps a late season in view. With `SeasonMarksTest`, `PageBarScrimTest` and `PhonePagesTest`, 21 of 21.
- **Verification:** JVM tests; not yet looked at on a television.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-20

### B-233: Reflux never opens again on Android after it is ended in the middle of a write

- **Kind:** Found (Fire TV walk, 2026-12-19; first recorded as the test environment's) · **Platforms:** Android, all devices · **Priority:** Blocker
- **What:** after the system or a person ends Reflux while the library is being written, every later start ends at once and the launcher comes back. Nothing in the application can undo it.
- **Seen:** Fire TV Stick 4K Plus (physical), debug build of `9c7de449`: its library kept the journal of 2026-12-19, 17:19, and each start ended with `SQLITE_READONLY_ROLLBACK`, still so with `96f8ebd1` on 2026-12-20.
- **Cause (confirmed):** before opening the library Reflux reads its format through a connection that may only read (`AndroidLibraryFiles.format`, since `72d47f42`). An unfinished write has to be undone first, which SQLite refuses on such a connection. No published version has this code: Beta 3 is not affected. The desktop's library uses SQLite's write-ahead log and another reader.
- **Fix:** when the read is refused for this reason, the library is opened to write, which undoes the unfinished write, and the format is read then. A newer library that is whole is still only read.
- **Tests:** `LibraryBackupOnDeviceTest.aWriteThatWasCutShortIsUndoneAndTheLibraryOpens` (Android's own SQLite): failed on the Fire TV without the fix with the same error, passes with it; the class 5 of 5.
- **Verification:** physical, Fire TV Stick 4K Plus, 2026-12-20: the library that could not be opened since the day before opened, its journal emptied.
- **Status:** Fixed · Verified (physical, Fire TV) · **Last updated:** 2026-12-20

### B-234: Choosing a season by touch can put the seasons out of view

- **Kind:** Found (Pad 7 walk, 2026-12-20) · **Platforms:** Touch and pointer, every size; the second part a phone · **Priority:** P2
- **What:** a season chosen by touch brought its first unseen episode to the very top of the page, beneath the page's bar, also when that is its first episode: the chosen season was faded behind the Back button, where DETAIL-05 keeps it in view. On a phone the page was also one line out (a linked episode came to the top one place late).
- **Seen:** Xiaomi Pad 7 (physical), a show of three seasons.
- **Cause (confirmed):** `DetailsScreen` scrolled to the episode without leaving room for the bar, since `ec878766`; the phone's synopsis, a line of the page since `632e2d2b`, was not counted.
- **Fix:** from its first episode a season is read from its name: the page stays where it is when both are in view, and otherwise the seasons come to the top beneath the bar. Any other episode, and a linked one, also stops beneath the bar. The synopsis is counted.
- **Tests:** `SeasonSwitchTest.aSeasonChosenByTouchStaysInViewAndTheNextOneOpensAtItsSeasons`, `SeasonSwitchTest.aPhonesLinkToAnEpisodeBringsThatEpisodeToTheTopBeneathTheBar`; both failed without the fix.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-20

### B-235: A quick Back from a search result empties the search and stays on the result's page

- **Kind:** Found (phone walk, 2026-12-20) · **Platforms:** Phone; in principle any page left with a panel of its own open · **Priority:** P1
- **What:** Back pressed within a moment of opening a result cleared the search behind it and left the viewer on the page. AC-SEARCH-07-3 asks for the results as they were.
- **Seen:** Nothing Phone (2a), `PhaseTwoWalkOnDeviceTest.searchOnAPhoneFindsNarrowsEditsAndKeepsItsQuery`.
- **Cause (confirmed):** what Back closes on a page (since SEARCH-06, a phone's search) stayed registered while the page faded out, and Back went to it before the page now shown.
- **Fix:** each names its page, and counts only while that page is the current one (`AppState.OpenPanel`).
- **Tests:** `PhoneSearchTest.aQuickBackFromAResultReturnsToTheSearchAsItWas`, failed without the fix; 141 tests of search, profiles, settings and sheets pass with it.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-20

### B-236: Stereo and mono TrueHD has no sound on Android, and a long film does not start

- **Kind:** Found (playing an invented show on the Pad 7, 2026-12-20) · **Platforms:** Android, where TrueHD is decoded by Reflux (phone, tablet, Fire TV) · **Priority:** P1
- **What:** a film whose TrueHD track is stereo or mono, as concerts and old films on disc have, stays at its first frame until "Playback isn't starting". One short enough to be read to its end plays in silence. Surround TrueHD is not affected.
- **Where the silent unit comes from:** the first access unit of 0.1 s of 5.1 silence written by FFmpeg's own TrueHD encoder (`anullsrc=r=48000:cl=5.1`, `-c:a truehd`), with byte 137 inverted so that no sound comes out of it. Built only with the software decoders (D-92).
- **Never published:** software decoding came with B-230's fix; before it such a film played without sound and said so.
- **Cause (confirmed against FFmpeg 6's source and by its library):** the decoder reads the channels of a track with a single substream only if it was told how many there are before the first packet. Media3's renderer does not tell it, and every packet is refused ("No restart header present in substream 0").
- **Why it was not seen:** `CodecMatrixOnDeviceTest` took a moving clock for sound.
- **Fix:** before the first packet, and after every seek, the decoder is given one unit of surround silence, spoiled so that nothing of it comes out (`TrueHdSound`). It then knows the channels and takes every packet of the track. None is lost.
- **Depends on** the FFmpeg in `media3-ffmpeg-decoder` 1.9.0+1 (6.0). The matrix would show it if a newer one behaved otherwise.
- **Tests:** the matrix requires sound at the output, while playing and after a seek, and has mono and 5.1 TrueHD besides. Stereo and mono failed without the fix (0 buffers in 4 s) and pass with it (about 300), on both devices below.
- **Verification (physical, 2026-12-20):** Nothing Phone (2a), Pad 7 and Fire TV Stick 4K Plus; a 60 s film that did not start before plays on the Pad 7. Not listened to by a person.
- **Status:** Verified (physical), except by ear · **Last updated:** 2026-12-20

### B-237: A seek into the last seconds of a film with stereo E-AC-3 can end it at once on the Fire TV

- **Kind:** Found (`CodecMatrixOnDeviceTest` on the Fire TV, 2026-12-20) · **Platforms:** Fire TV Stick 4K Plus, where the television takes E-AC-3 undecoded · **Priority:** Low, provisional
- **What:** with low-rate stereo E-AC-3 (192 kb/s), a seek to about the last six seconds may jump to the end.
- **Measured (physical):** in films of 60 s, nine seeks between 5 s and 52 s played on; the one to 54 s ended the film, and one to 57 s in an earlier run did not. In a film of 12 s, three of four seeks to 6 s ended it. At 640 kb/s in 5.1, ten of ten played on, 54 s among them.
- **Cause (likely):** all the sound that is left fits into the output's buffer, and Fire OS then reports it as played (`AudioTrack: startup glitch detected`, 5.4 s at once). Not confirmed in Fire OS.
- **Effect:** the end of the credits is skipped; the film counts as watched, as it would.
- **The test's own clips** are 30 s since, so that it seeks into the middle of a film.
- **Status:** Open, known issue; no fix planned for Beta 4 · **Last updated:** 2026-12-20

### B-238: After a film from far along Continue Watching is played and left, nothing on Home shows focus

- **Kind:** Found (Fire TV, by hand, 2026-12-20) · **Platforms:** All with focus: televisions, desktop and tablets by keys or controller · **Priority:** P1
- **What:** the film just played becomes the first of its row. The row stays scrolled to where the film was, so the film has focus out of sight; the next press goes from there, and Left opens the navigation.
- **Seen:** Fire TV Stick 4K Plus (physical); a walk there also came back to another card of a row that had changed meanwhile.
- **Fix:** when a row's order changes, the row goes to its card with focus, or to the one being come back to, if it is not in view (`RowSection`).
- **Tests:** `HomeFocusTest.aFilmThatMovesToTheFrontOfItsRowIsStillSeenWithItsFocus` failed without the fix (the card had no place on screen) and passes with it; 36 tests of Home, focus, Details and television pass.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-20

### B-239: On Android every page waits while a source is being read into the library

- **Kind:** Found (Fire TV, `PhaseTwoWalkOnDeviceTest`, 2026-12-20) · **Platforms:** Android: worst on a television stick; phones and tablets are quicker · **Priority:** P1
- **What:** a film opened from Home shows an empty page, without Play, for up to about 9 seconds, and focus stays in the navigation meanwhile.
- **Seen:** Fire TV Stick 4K Plus (physical), debug build of `65b0c5af`: 9 of 14 runs of `onATelevisionOkOnACardOpensItsPageOnPlayAndOkAgainPlays` failed.
- **Cause:** a scan plans, writes and reconciles in one transaction (about 8 s there, with a server's whole catalogue), and the Android library had one connection, so each read waited for it. Seen in the threads' stacks during the wait: the scan inside `Library.scanCatalog`'s transaction, the page in `SQLiteConnectionPool.waitForConnection`. The desktop has had write-ahead logging from the start and does not have this.
- **Fix:** write-ahead logging on Android too (`libraryDriver`): a read outside a transaction has its own connection and sees the library as it was before the write. The copy made before a change of format already takes the log in. What a scan writes is also worked out before its transaction begins, so that other writers wait for the writing alone; inside, the plan is used only if the corrections, aliases and names it was made from are still the same, and otherwise made again. The writing itself stays one transaction: no reader sees half a scan.
- **Tests:** `LibraryStressOnDeviceTest.aReadIsAnsweredWhileAWriteIsUnderWay`; `LibraryConcurrencyTest.aScanPlansWithoutKeepingOthersOutAndHeedsWhatTheyWroteMeanwhile`, which fails on the code before (the other writer waits out its 3 seconds).
- **Verified (physical, 2026-12-20, debug build of the working tree):** the walk that failed passed 6 of 6 on the Fire TV Stick 4K Plus with write-ahead logging, and the whole `RunTwoFindingsWalk` 4 of 4 with both changes; `LibraryStressOnDeviceTest` 8 of 8 on the Fire TV, the Pad 7 and the Nothing Phone (2a).
- **Not measured:** how long a write of the viewer's still waits behind a scan's own writing on the stick.
- **Status:** Fixed · Verified (physical, Fire TV Stick 4K Plus) · **Last updated:** 2026-12-20

### B-240: A season's download once did not finish in a test

- **Kind:** Intermittent test failure; seen once, not reproduced · **Platforms:** Windows 11 (JVM) · **Priority:** P2 until it is explained
- **Reported or found:** 2026-12-20, in the full regression on `51a2bda4`, beside other work on the machine.
- **Seen:** `DownloadsUiTest.itFitsUnderAThumb` waited 30 seconds for "Download season" to keep a season's three other episodes after one was kept. Whether the press was lost or a copy stopped is not known: the message did not say.
- **Investigated:** the class alone passed; the test alone passed 6 of 6 with the processor kept busy.
- **Changed:** the message now names each copy's state and reason, and whether a sheet was open.
- **Not shown to be its cause:** [B-279](#b-279-a-download-paused-or-removed-as-its-turn-comes-is-made-all-the-same), a race in the same queue, corrected 2026-12-23. It needs a pause or a removal, and this test has neither.
- **Status:** Open (cause not known) · **Last updated:** 2026-12-20

### B-241: Checks that fail on GitHub and not on the development machine

- **Kind:** Automated checks · **Platforms:** Linux (GitHub's Ubuntu 24.04 runners), in part Windows · **Priority:** P1 for 1.0; not part of the Android closed test's gate
- **Reported or found:** 2026-12-20, reading the CI run of `feat/b4-sheets` of that morning (run 50576910234). The full suites on the Windows development machine do not show them.
- **Fixed, not yet run on GitHub:** 38 broken documentation links; the website's vite 8.3.6, with a critical advisory about its development server (now 8.3.8); `MonitorScheduleTest.withoutAnInstalledRefluxNothingIsScheduled` (a Windows path's file name was not read on Linux); `LinuxDesktopEntryTest.theEntryNamesTheWindowClassAndThisFolder` (it expected the entry as it is since `27265e6e`); the secret scan, whose reviewed fake values were listed under the commits from before the rewrite of 2026-12-14. Six of its seven findings are those; the seventh is taken to be an invented token in `PassphraseVaultTest`, and the scan now prints, redacted, what it finds.
- **Open:**
  - Eleven window tests on Linux end in an `IllegalStateException` as they wait for the window (`AboutWindowTest`, `BrowsingWindowTest`, `CapabilitiesWindowTest`, `EmbeddedPlaybackTest`, `FirstRunTest`, `IntegratedContextReplacementTest`, `LinuxOverVideoWindowTest`, `MiniPlayerWindowTest` and others of that run). Cause not known.
  - `MpvDepthEngineTest.pictureControlsReachTheEngineAndOneResetBringsThemBack`, with Ubuntu 24.04's libmpv.
  - `DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine`: Resume is 216 dp wide there and the line breaks on a page 412 dp wide. On Windows it fits.
  - `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas` on Windows: B-193.
  - The UI tests' shard 4 reaches its time limit on both systems, so its tests do not all run there.
- **Causes found and fixed (2026-12-22, `fix/b4-ci`):**
  - The window tests waited for "Recently Added", which since B-224 is shown only where the dates added differ. Their films were all made in one second, so Home was right and the tests were stale. Their libraries now have films added one after another; a library of one film is entered from Movies. `AboutWindowTest` also counted one stop too few, now that What's new stands before Privacy.
  - `MpvDepthEngineTest`: a defect of the application, B-245. `DetailActionsLayoutTest`: a defect of the application, B-246. `LibraryBackupTest`: B-193.
  - Shard 4 did not hang. It had grown to 57 minutes on Windows and well past 75 on Linux. The interface's tests now run in eight shards, and the check that every test ran once is unchanged.
  - GitHub's run 50974679277 left four window tests, three of them behind the application as well: a season is kept with one press and no review, the mute is in the volume's panel (D-59), and the copyright line is read before the page moves down past What's new. The fourth, `BrowsingWindowTest.theMouseBrowsesTheRealWindow`, found a card that "never came to rest" after Back; the harness now says where it was last seen. Its cause is open.
  - Of the same run's interface shards, all that ended on Windows passed. On Linux: the television's walk through every page (`ProfileWalkTest`) needed more than the five minutes a test has, 2 minutes on Windows, and is now two walks over the same pages; `DetailsPhoneCriteriaTest.theEpisodesDoNotMoveWhenWhatCanBeKeptIsRead` measured a row while the page was still growing into place, and now runs with motion reduced; `HeroPhoneLayoutTest` at 130 % text held the count to the buttons' line where Linux's wider font leaves it no room, and now asks for what the room allows. Two were the application's: B-247 and B-248.
- **Status:** Fixed in source; GitHub's run to confirm · **Last updated:** 2026-12-22

### B-242: `MiniPlayerTest.withAControllerBMinimisesAndRtOrAHeldBClosesForGood` expects the player let go the moment the dock goes (test race)

- **Kind:** Test reliability · **Platforms:** Windows 11 (JVM) · **Priority:** Low
- **Reported or found:** 2026-12-20, the one failure of the full regression on `b4109628` (3,028 tests).
- **Cause:** B-120's, in a second test: the session is taken away first and its engine let go after, off the interface's thread (B-113); line 595 asserted the second at the first.
- **Fix (test):** it waits for the player to be released, and still fails if it is not.
- **Status:** Fixed (automated): `MiniPlayerTest` 21 of 21 in three runs, Windows 11 · **Last updated:** 2026-12-20

### B-243: With the tablet's keyboard open, the mini-player reaches over Search's field and results

- **Kind:** Bug, appearance · **Platforms:** Android tablet; seen on the Pad 7 (physical, landscape) · **Priority:** P3
- **Reported or found:** 2026-12-20, a walk by touch on the Pad 7 with the debug build of `0b220a00`: a film in the mini-player, then Search.
- **Seen:** the keyboard pushes the mini-player up until its top edge lies over the bottom edge of the search field, and it covers the right-hand columns of what is found. On a phone it steps aside while a search is typed (B-169; seen again the same day on the Nothing Phone (2a), physical); on a tablet it does not.
- **Cause:** the mini-player stepped aside for the system's keyboard only where the layout has no sidebar.
- **Fix (2026-12-22):** it steps aside on every screen while the system's keyboard is up for text, playing on, and comes back when the keyboard is put away. A tablet keeps its sidebar.
- **Tests:** `PhoneSearchTest.onATabletTheMiniPlayerStepsAsideForTheKeyboard`.
- **Status:** Fixed (automated); the Pad 7 to look at · **Last updated:** 2026-12-22

### B-244: Home says nothing was found in a source that is only switched off

- **Kind:** Bug, wording · **Platforms:** all (shared interface); seen on the Pad 7 (physical) · **Priority:** P3
- **Reported or found:** 2026-12-20, the Pad 7 with the debug build of `0b220a00`: "In your library" turned off for the only source, which holds 6 films and a show.
- **Seen:** Home says "No movies or shows were found in RefluxQA. Add another folder, or add media to this one and it shows up by itself." The media is there; the source is off, and turning it on is what helps.
- **Fix (2026-12-22):** with every source switched off, Home says so ("Your sources are switched off") and leads to Sources; where some are on, only those are named.
- **Tests:** `NavigationTest.homeSaysASourceIsSwitchedOffAndNotThatItIsEmpty`.
- **Status:** Fixed (automated); the Pad 7 to look at · **Last updated:** 2026-12-22

### B-245: With libmpv 0.37 a picture whose pixels are not square is squeezed

- **Kind:** Bug, playback · **Platforms:** Linux with an older libmpv (0.37, Ubuntu 24.04); not Windows, whose package carries 0.42 · **Priority:** P1
- **Reported or found:** 2026-12-20, by `MpvDepthEngineTest` on GitHub; the cause on 2026-12-22.
- **Cause:** Reflux sent `video-aspect-override=no` for "the film's own shape". That is what it means to libmpv 0.42. To 0.37 it means square pixels, and `-1` is the film's own shape. A DVD's picture of 720 x 576 was shown 720 wide and not 768. Shown with libmpv 0.37 in Ubuntu 24.04 (WSL).
- **Fix:** `8287b905`. The engine is asked for its own default (`option-info/video-aspect-override/default-value`) and is given that.
- **Tests:** `MpvDepthEngineTest.aPictureWhosePixelsAreNotSquareKeepsItsOwnShape` (its own shape, 16:9, and back), with libmpv 0.42 on Windows; `MpvPictureTest`. GitHub's Ubuntu run gives the same test 0.37.
- **Status:** Fixed (automated, Windows); Linux to confirm · **Last updated:** 2026-12-22

### B-246: On a phone the details page's four actions can break onto a second line

- **Kind:** Bug, layout · **Platforms:** phones by touch, where the font makes "Resume at 1 h 2 min" 216 dp wide or more · **Priority:** P3
- **Reported or found:** 2026-12-20, by `DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine` on GitHub's Linux.
- **Cause:** the line needed 382 dp of the 380 a phone of 412 dp gives it. The icons keep 6 dp between them by touch, but the line kept 10.
- **Fix:** by touch, on a phone, the line keeps the icons' own 6 dp. With a controller or a keyboard the wider gap stays, for the focus ring.
- **Tests:** `DetailActionsLayoutTest`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-22

### B-247: In a clock on Linux, two 1s stand closer together than other digits

- **Kind:** Bug, appearance · **Platforms:** Linux with Liberation Sans, and wherever Arial is the font · **Priority:** Low
- **Reported or found:** 2026-12-22, by `FiguresAndMiddleTest` on GitHub's Linux.
- **Cause:** a number that changes in place asks for tabular figures. This font's figures are of one width already, but it kerns two 1s, which tabular figures do not stop, so 11:11 was narrower than 10:10 and moved what is beside it.
- **Fix:** such a number asks for no kerning as well.
- **Tests:** `FiguresAndMiddleTest.figuresAskForTabularDigitsAndTheDefaultFontKeepsThemOneWidth`, with the platform's font and with Arial.
- **Status:** Fixed; its tests pass on Windows (2026-12-22), Linux in CI outstanding · **Last updated:** 2026-12-22

### B-248: On Linux a tag beside a line of text makes the line a pixel taller

- **Kind:** Bug, appearance · **Platforms:** Linux with Liberation Sans · **Priority:** Low
- **Reported or found:** 2026-12-22, by `TypographyRulesTest.ty09_aTagBesideBodyTextAddsNoHeightToItsLine` on GitHub's Linux: 18 against 17.
- **Cause:** the tag took room for its outline and its padding, and in a font with tight lines that is more than the line of text has.
- **Fix:** a tag's outline is drawn around the room it takes, one dp above and below, on every platform. It looks the same.
- **Tests:** `TypographyRulesTest`.
- **Status:** Fixed; its tests pass on Windows (2026-12-22), Linux in CI outstanding · **Last updated:** 2026-12-22

### B-249: A film whose picture the device cannot decode plays as sound over black

- **Kind:** Bug, playback · **Platforms:** All · **Priority:** High
- **Reported or found:** 2026-12-22, while checking formats no engine or device was known to decode.
- **Cause:** both engines go on with the sound when no decoder takes the video track, and nothing told the viewer.
- **Fix (`fb13ea3c`, `6177ec44`):** playback ends with a plain reason that names the format, on libmpv and on Media3, also when the track cannot even be read. A film with no video track still plays as sound. libmpv 0.37 (Ubuntu 24.04) ends such a file at once with an error that gives no reason, which read as an unknown failure; it is now the same plain reason, without the format's name, since the tracks are gone by then (`fd269b4f`).
- **Tests:** `MpvEngineTest`, `ProblemsTest`, `Media3FailureTest`, `CodecMatrixOnDeviceTest`.
- **Verification:** the engine tests on Windows 11 (physical); the codec class on the Nothing Phone (2a) and the Xiaomi Pad 7 (physical), 29 tests each without a failure; `MpvEngineTest` with libmpv 0.37 in WSL (VM), 26 of 26. In a Linux package: outstanding.
- **Status:** Fixed (automated, physical phone and tablet); CI outstanding · **Last updated:** 2026-12-22

### B-250: Uninstalling on Windows leaves the name Reflux's notifications are shown under

- **Kind:** Bug, installer · **Platforms:** Windows · **Priority:** Low
- **Reported or found:** 2026-12-22, by reading what the application writes against what the uninstaller removes.
- **Cause:** the application writes `HKCU\Software\Classes\AppUserModelId\Reflux.Reflux` with its first notification; the installer did not know of it.
- **Fix (`cc1512d8`):** the uninstaller removes the key. Setup neither makes nor changes it.
- **Tests:** `test_inno_setup.py`. An uninstall in the Windows VM with the setup of `5102548c`: the key was there before and is gone after.
- **Status:** Verified (Windows VM) · **Last updated:** 2026-12-23

### B-251: On the Fire TV, playback can stay paused after a start, a seek or near the end

- **Kind:** Bug, playback · **Platforms:** Fire TV Stick 4K Plus; others not known · **Priority:** High; does not hold back Beta 4 (D-97), first in Beta 5
- **Reported or found:** 2026-12-22, by the instrumented suite on the stick (physical, debug build), twice: `CodecMatrixOnDeviceTest` (AC-3 at 0 ms, later E-AC-3 after a seek and DTS), `PlaybackOnDeviceTest.theEnginePlaysSeeksAndEnds` (paused at 178.6 of 180 s), `SeekabilityOnDeviceTest`, and `PhoneSearchOnDeviceTest`, whose mini-player never came.
- **What is known:** the player's state is paused, with no failure, where the test had asked it to play. `RunTwoFindingsWalkOnDeviceTest.choosingACardOpensItsDetailsAndTheNavigationStaysShut` failed in the same runs with focus on another card after Back.
- **Explained:** `PhoneSearchOnDeviceTest` walks a phone's navigation and ran because a television at 1080p is under 600 dp wide; it now leaves televisions out (`0ea7e3e0`, `ed8d390d`).
- **What gives the same state:** another application taking the sound for good. Shown on the Google TV emulator by `aFilmPausesWhenAnotherTakesTheSoundAndPlayTakesItBack`: playback pauses with no failure, and Play takes the sound back. The engine's tests on the stick ran with nothing of Reflux in front, where another application may do so. That it did is not proven.
- **What the code leaves (2026-12-23):** `Media3Player.publish` says paused only while the engine has been told not to play, and the tests did not tell it. What remains is the system: the sound taken by another application, an audio output that went (`setHandleAudioBecomingNoisy`), or playback held back too long. The second is worth looking at first: AC-3, E-AC-3 and DTS were being played, and a television may change its output for them. Reasoning, not evidence.
- **On the candidate's commit (2026-12-23):** Fire TV: PASS. None of the five failures came back in repeated runs, and the only pauses written to the log are the ones a test causes by taking the sound.
- **A way to it, shown on the stick (physical, 2026-12-24, debug build of `bbc81b88`):** with Dolby and DTS sound playing, each change of Fire OS's surround setting made the system report the HDMI sound as unplugged. Android then says that the sound output went away, and Reflux pauses, as it does for headphones pulled out: three times in the log, "paused by the system: audio output removed". With nothing changed, the same tests passed (14 passed, 3 skipped) without such a pause. A television or receiver that changes its sound output is expected to do the same, and was not tried.
- **On the signed 90036 (physical, 2026-12-24):** a 3-minute film played to its end without a pause. One film does not establish a fix.
- **What is left:** that this is what stopped the first failures is not proven; their logs did not say why playback paused.
- **Next, in Beta 5:** on a television, do not pause for a sound output that is only being set up again, or play on when it is back; then the television's own sound output changed during a film.
- **Cause:** three, each shown on the stick. (1) The tests ran with nothing of Reflux in front, and another application took the sound: the test stage, not Reflux. (2) A change of the television's sound output is reported as an output removed, and Reflux paused as for headphones pulled out. (3) After a jump in Dolby Digital Plus sent undecoded, the new output says for a moment where the output before it had been (96,095, 50,015 and 71,519 frames were read) and then nothing. Media3 takes the step back for a 32-bit counter that has begun again, adds 2³² frames, and the film's clock runs to the end of what was written (6.0 s to 14.2 s in the log) and stands there, waiting for sound that has been played.
- **Shown before the fix (physical, 2026-12-25):** `CodecMatrixOnDeviceTest.dolbyAndDtsStartJumpPauseAndEndTwentyTimes`, 20 rounds of start, jump forward and back, pause, resume and end for each of five films: 15 of 20 for Dolby Digital Plus in stereo, 20 of 20 for the other four.
- **Fix (`b12e6fc0`, `afca3c9e`):** on a television only headphones that go pause playback (`SoundOutputs`). A new sound output that carries undecoded sound is not believed to have played longer than it has been playing, and never goes back (`SteadyAudioTrack`). The tests keep Reflux in front.
- **Tests:** `SoundOutputsTest`, `SteadyHeadTest`; on the device `aTelevisionsSoundSetUpAgainDoesNotPauseTheFilm` and the twenty rounds, which also hold the film's clock to the clock on the wall. The results are in [VERIFICATION.md](verification/VERIFICATION.md#beta-5-on-the-fire-tv-stick-physical-2026-12-25).
- **What the stick plays without sound:** DTS and TrueHD, where nothing connected takes them; the page says so (B-230). The twenty rounds cover their picture, clock and controls.
- **Not tried:** a receiver, a television whose own menu changes the sound output during a film, and the signed build. Headphones pulled out were not tried on a device.
- **Status:** Fixed; Verified (physical, Fire TV Stick, debug build of `9a5b30c7`), the original scenarios in two full passes; a receiver and the signed build outstanding · **Last updated:** 2026-12-25

### B-252: On the phone, a picture 80 ms from its sound, and a chosen folder that is not read in time

- **Kind:** Investigation · **Platforms:** Nothing Phone (2a) · **Priority:** Medium
- **Reported or found:** 2026-12-22, by the instrumented suite (physical, debug build): `SoundAndPictureOnDeviceTest.thePictureKeepsToTheSound` read up to 87 ms where 80 ms is the limit for all but one reading in twenty, and `TelevisionOnDeviceTest.aFolderChosenByItsPathBecomesALibraryThatPlaysAndSurvivesItsStorage` waited 15 s in vain. Both passed or were skipped on 2026-12-20.
- **On the candidate's commit (2026-12-23, physical, debug build):** both pass. On the phone's own speaker the furthest reading is 57.5 ms. On 22 December the sound may have gone to Bluetooth earphones; that is not proven.
- **Cause:** not established.
- **Status:** Not reproduced, open · **Last updated:** 2026-12-23

### B-253: The notes of a version cannot be read to the end without a pointer, and About loses its place

- **Kind:** Bug, navigation · **Platforms:** All · **Priority:** Medium
- **Reported or found:** 2026-12-22, by `AboutWindowTest` in CI (Ubuntu 24.04).
- **Cause:** "What's new" stood on About as one block taller than the window. Focus could not move inside it.
- **Fix (`3acda83a`):** the notes have a page of their own, one stop to each item, opened from a row on About and from the line shown after an update.
- **Tests:** `ReturnPlaceTest.aVersionsNotesAreReadToTheEndWithoutAPointerAndLeftToTheirRow`.
- **Status:** Fixed (automated); CI outstanding · **Last updated:** 2026-12-22

### B-254: A quick Back returns to a page with nothing focused

- **Kind:** Bug, navigation · **Platforms:** All, by keyboard, controller or remote · **Priority:** High
- **Reported or found:** 2026-12-22, by `AboutWindowTest` in CI and in WSL (VM).
- **Cause:** Back pressed while the page left was still fading out. That page let go of focus as it began to leave, and was then shown again without being made anew, so no item on it found itself the one to come back to.
- **Fix (`8d4a86b5`):** a page returned to before it had gone gives focus back to the item it was left from.
- **Tests:** `ReturnPlaceTest.backBeforeThePageHasGoneComesBackToTheRowToo`, which failed before the fix.
- **Status:** Fixed (automated); CI outstanding · **Last updated:** 2026-12-22

### B-255: The Linux menu entry changes a backslash in a folder's name

- **Kind:** Bug, installer · **Platforms:** Linux · **Priority:** Low
- **Reported or found:** 2026-12-22, by `LinuxDesktopEntryTest` in CI (Ubuntu 24.04); not in a released version.
- **Cause:** every backslash in the path was made a slash, though on Linux it may be part of a name.
- **Fix (`60b27b0a`):** only the system's own separator is changed.
- **Tests:** `LinuxDesktopEntryTest`, 9 of 9 in WSL (VM).
- **Status:** Fixed (automated, VM) · **Last updated:** 2026-12-22

### B-256: A decoder that accepts a film and gives nothing leaves the player loading

- **Kind:** Bug, playback · **Platforms:** Google TV emulator; no device known · **Priority:** Low
- **Reported or found:** 2026-12-22, by `CodecMatrixOnDeviceTest` on the emulator (`Reflux_TV`, Android 16): `c2.goldfish.h264.decoder` takes H.264 in 10 bits, and playback stays at 0 with no picture and no error.
- **What is known:** the phone, the Pad 7 and the Fire TV Stick (physical) pass the same test. Media3 ends such a wait by itself only after a long time. A shorter limit would also end a slow server's playback, so it needs a condition of its own: enough read ahead, and not one picture.
- **Fix:** with [B-274](#b-274-on-android-a-decoder-that-gives-no-picture-leaves-the-film-loading-without-end), which is the same fault: ten seconds with the film there to be decoded and not one picture.
- **Status:** Verified (emulator), with B-274 · **Last updated:** 2026-12-23

### B-257: A press on a pinned place in a short window once did nothing

- **Kind:** Bug or test, not known · **Platforms:** hosted Windows only · **Priority:** Low until seen again
- **Reported or found:** 2026-12-22, [CI run 51098574998](https://github.com/Rifaque/reflux/actions/runs/51098574998), interface group 4 on Windows: `PinsUiTest.aShortWindowScrollsToEveryPinAndAPhoneHasThemAcrossTheTop` scrolled to the sixth pin and pressed it, and its page had not opened after 30 seconds.
- **What is known:** the same test passed in the run before (51090399045). On the development machine the test passed 3 of 3, and its press alone 80 of 80, 40 of them in a new library each, with every processor busy. The cause is not found.
- **Done:** the test now says where the press went and which page is open. It is no less strict, and is not on the list of known intermittents.
- **Status:** Open, investigating · **Last updated:** 2026-12-22

### B-258: Home calls films highly rated when no rating is known

- **Kind:** Bug, Home · **Platforms:** all · **Priority:** Medium
- **Reported or found:** 2026-12-22, in the Ubuntu VM with the `.deb`: a folder of films no provider was asked about had the row "Highly Rated Unwatched".
- **Cause:** the row is every unwatched film, sorted by rating, and a film without one counts as 0. Its name (D-68) is fixed, so it was there with no rating at all. AC-HOME-10-7 asks that the row makes its reason true.
- **Fix:** where no unwatched film has a rating the row is "Unwatched Movies", and its reason says only that. With ratings nothing changes.
- **Tests (automated):** `HomeFixedRowsTest.withoutAnyRatingTheRowDoesNotCallItsFilmsHighlyRated`.
- **Status:** Fixed, CI outstanding · **Last updated:** 2026-12-22

### B-259: On GNOME a notification of new media goes away at once

- **Kind:** Bug, notifications · **Platforms:** Linux with GNOME · **Priority:** High
- **Reported or found:** 2026-12-22, in the Ubuntu 26.04 VM (GNOME Shell 50.1) with the `.deb` of `491c302c`: a background check with Reflux closed said "told 1", and GNOME showed nothing and kept nothing.
- **Cause (proven):** Reflux named its menu entry (`desktop-entry`) in the notification. GNOME closes a named application's notification when the sender leaves the bus, and `notify-send` leaves at once: `NotificationClosed` came straight after. The same message without that name stayed in GNOME's list, with Reflux's name and icon.
- **Fix:** the entry is named only on KDE, which files notifications by it. The packages now also recommend `notify-send` (`libnotify-bin` on Debian and Ubuntu), which nothing asked for before.
- **Tests (automated):** `MonitorScheduleTest.theMenuEntryIsNamedOnlyWhereItKeepsTheNotification`.
- **Verified (Linux VM), 2026-12-22:** with the `.deb` of `d84ce3c4` the message is shown as a banner and stays in the list. From an AppImage it came with a "missing image" sign, as no installed icon is called `reflux`: it now uses the icon file kept for the menu entry (`theIconIsTheMenuEntrysOwnFileWhereNoneIsInstalled`).
- **Outstanding:** the AppImage's icon in the VM; KDE has not been looked at.
- **Status:** Verified (Linux VM), the AppImage's icon fixed in source · **Last updated:** 2026-12-22

### B-260: A Flatpak offers background checks it cannot make

- **Kind:** Bug, notifications · **Platforms:** Linux, Flatpak · **Priority:** Medium
- **Reported or found:** 2026-12-22, reading the code after B-259: Settings offered "Notify me of new media … even while Reflux is closed" in a Flatpak too. The sandbox has no access to the person's systemd, and its `~/.config` is its own, so no timer could run.
- **Fix:** in a Flatpak there is no notification section. Checks from a Flatpak through the background portal would be a feature of a later version.
- **Tests (automated):** `DesktopMonitoringTest.aFlatpakOffersNoBackgroundChecks`.
- **Outstanding:** a look at Settings in a Flatpak that has the fix.
- **Status:** Fixed in source · **Last updated:** 2026-12-22

### B-261: A press on the notifications switch before it is read turns it on

- **Kind:** Bug, settings · **Platforms:** all, seen on a slow machine · **Priority:** Low
- **Reported or found:** 2026-12-22, in the Ubuntu VM: notifications were on, Settings had just opened, and a press meant to turn them off left them on. The switch is drawn off until the choice is read, and a press wrote the opposite of what was drawn. The device's network and quiet-hour switches could write defaults the same way.
- **Fix:** a press writes nothing until the choice has been read.
- **Tests:** `NotificationsUiTest` passes unchanged; the moment before the read has no test of its own.
- **Status:** Fixed in source · **Last updated:** 2026-12-22

### B-262: The playback details cut their sentences short

- **Kind:** Bug, player · **Platforms:** all · **Priority:** Low
- **Reported or found:** 2026-12-22, in the Ubuntu VM: "HDR, shown as SDR on this scre…", "The original, decoded in softwa…". The page exists to be read, and drew its lines as one-line choices.
- **Fix:** each line has its heading above and all of its text below.
- **Tests (automated):** `PlayerMenusTest.theDetailsAreNotCutShort`.
- **Status:** Fixed in source · **Last updated:** 2026-12-22

### B-263: A film that arrives in a row on Home is off its left edge

- **Kind:** Bug, Home · **Platforms:** all · **Priority:** Medium
- **Reported or found:** 2026-12-22, in the Ubuntu VM: after new films were found, Recently Added rested one card along, with the newest film out of sight.
- **Cause:** a list keeps the card that was first where it was, so a card put before it is off the edge.
- **Fix:** a row that rests at its start, without focus in it, stays at its start when its cards change. A row someone is moving along is left as it was (B-238).
- **Tests (automated):** `HomeFocusTest.aFilmThatArrivesIsInSightAtTheStartOfItsRow`, which fails without the change.
- **Status:** Fixed in source · **Last updated:** 2026-12-22

### B-264: A background check asks for the keyring's password

- **Kind:** Bug, Linux · **Platforms:** Linux desktops with a locked keyring · **Priority:** High
- **Reported or found:** 2026-12-22, in the Ubuntu VM: with the `.deb` of `d84ce3c4`, a signed-in WebDAV share and the login keyring locked, the scheduled check brought up GNOME's "Authentication required" with no Reflux window open.
- **Cause:** `secret-tool` answers a lookup of a locked entry by having the desktop ask for the password. The check itself did the right thing: the share was passed over as locked, was not marked signed out, and the folder's new films were told.
- **Fix:** a keyring that says it is locked is not looked into. Only the application has it asked for, as a step of its own (B-265).
- **Tests (automated):** `SecretServiceStoreTest.aLockedKeyringIsNotLookedIntoAndIsAskedForOnlyOnRequest`.
- **Verified (Linux VM), 2026-12-22:** the `.deb` of `55ddb907`, the same steps: no question, the share passed over and shown as not available, the folder's new film told.
- **Verified (Linux VM), 2026-12-23:** again with the `.deb` of `2679a001`, which finds out differently that the keyring is locked (B-269, B-270): eight scheduled checks in a row, no question, the share not marked signed out, the folder's new film told. KWallet has not been looked at.
- **Status:** Verified (Linux VM) · **Last updated:** 2026-12-23

### B-265: With a locked keyring Reflux asks again after every Cancel, and its window waits

- **Kind:** Bug, Linux · **Platforms:** Linux desktops with a locked keyring · **Priority:** High
- **Reported or found:** 2026-12-22, in the Ubuntu VM with the `.deb` of `55ddb907`: started with the login keyring locked, the window came only after GNOME's question had been up twice for ten seconds, and each Cancel brought the question back, more than four times.
- **Cause:** every read of a sign-in was a lookup, and a lookup of a locked entry asks. The start reads each source several times, and waits each time.
- **Fix:** reading never asks. Once the window is up the keyring is asked for once, with two minutes to answer; after that Reflux only looks whether it has been opened. Try again on a source asks once more.
- **Tests (automated):** `KeyringWatchTest` (not asked at the start, asked once after it, connected when opened), `SecretServiceStoreTest.aLockedKeyringIsNotLookedIntoAndIsAskedForOnlyOnRequest`.
- **In the VM, 2026-12-22:** with the `.deb` of `a0d1f479` the window came about four seconds after the start, there was one question, and Cancel was the end of it. How a locked keyring is recognised has changed since (B-269), and a Flatpak needed a rule of its own (B-268).
- **Verified (Linux VM), 2026-12-23:** the `.deb` of `2679a001`: eight starts with a locked keyring, one question each, after the start had gone on. Cancel was the end of it; Try again asked once, and its answer brought the share back. KWallet has not been looked at.
- **Status:** Verified (Linux VM) · **Last updated:** 2026-12-23

### B-266: Tab stops at the last control of a panel

- **Kind:** Bug, keyboard · **Platforms:** desktops, tablets with a keyboard · **Priority:** Medium
- **Reported or found:** 2026-12-22, walking the 26 tasks of UX-20 with keys alone: in "Add to a collection", Tab from Done went nowhere, and "New collection" before it could not be reached.
- **Cause:** a panel refuses to let focus out, and Tab past its last control is a way out.
- **Fix:** Tab goes from a panel's last control to its first, Shift and Tab from its first to its last. One rule in `focusPanel`, for every panel; five copies of the old one are gone. Tab also goes into a panel that is open and has not got focus: on the page of Home's rows it was swallowed for as long as the row's panel was open.
- **Tests (automated):** `KeyboardTasksTest` (every task by keys; every page round and back), `PanelFocusTest`.
- **Status:** Fixed in source · **Last updated:** 2026-12-22

### B-267: Undo needs a Menu key

- **Kind:** Bug, keyboard · **Platforms:** desktops · **Priority:** Medium
- **Reported or found:** 2026-12-22, the same walk: a message that offers Undo is taken by the Menu key, which many keyboards do not have, and Tab does not reach it.
- **Fix:** Ctrl+Z (⌘Z) takes the Undo on offer, except in a text field, where it is the field's own. [INPUT_MODEL.md](product/INPUT_MODEL.md).
- **Tests (automated):** `KeyboardTasksTest.arrangingACollection`.
- **Status:** Fixed in source · **Last updated:** 2026-12-22

### B-268: In a Flatpak, a locked keyring is out of reach until the next sign-in to the computer

- **Kind:** Bug, Linux · **Platforms:** Flatpak on GNOME · **Priority:** High
- **Reported or found:** 2026-12-22, in the Ubuntu VM with the Flatpak of `a0d1f479`, with the keyring locked at the start: the desktop asked for its password, it was given, and Reflux still said sign-ins could not be kept, at the next start too.
- **Cause:** a sandbox reaches the keyring through the desktop's portal only, which has the person unlock it before it answers. Reflux's check gave up after ten seconds, with the question on the screen. GNOME Keyring 50 marks its portal cancelled when a request is given up and never clears the mark (`gkd-secret-portal.c`), so every later request in that session was refused.
- **Fix:** in a Flatpak the question is left open to be answered. The window comes after three seconds at most, the sources wait as with any locked keyring (B-265), and connect once it is answered. A refusal is not asked again until the person asks (Try again).
- **Tests (automated):** `SecretServiceStoreTest.aSandboxesQuestionIsLeftToBeAnsweredAndAskedAgainOnlyOnRequest`, `aCommandLeftOpenRunsOnToItsAnswer`.
- **Verified (Linux VM), 2026-12-23:** the Flatpak of `2679a001`: a question left for more than ten seconds and then answered, and the keyring answered five more requests; at the next locked start one question, Cancel respected, and Try again, answered, brought the share back.
- **Status:** Verified (Linux VM) · **Last updated:** 2026-12-23

### B-269: Asking whether the keyring is locked can end GNOME Keyring

- **Kind:** Bug, Linux, in no published version · **Platforms:** Linux desktops with GNOME Keyring 50 · **Priority:** High
- **Reported or found:** 2026-12-22, in the Ubuntu VM: `gnome-keyring-daemon` ended itself while Reflux ran, and came back locked.
- **Cause:** the first fix of B-264 read the keyring's `Locked` property with `busctl`. GNOME Keyring 50 fails an assertion when a property is read by a program that is gone at once (`invoke_get_property_in_idle_cb`). In the VM, 150 such reads ended it six times.
- **Fix:** Reflux searches for its own entries instead; the answer lists the open and the locked ones apart, and asks for no password. 510 searches in the same session, some at once and some cut off, ended it no time. The property is read only from a store that hides what is locked, which GNOME Keyring does not.
- **Tests (automated):** `SecretServiceStoreTest.aLockedKeyringIsNotLookedIntoAndIsAskedForOnlyOnRequest`, `anEntryThatIsNotThereIsMissingAndAStoreThatHidesWhatIsLockedIsAsked`.
- **Verified (Linux VM), 2026-12-23:** the packages of `2679a001`, some twenty starts and checks with the keyring locked: the daemon did not end once.
- **Status:** Verified (Linux VM) · **Last updated:** 2026-12-23

### B-270: A keyring that fails to answer is taken for an open one

- **Kind:** Bug, Linux, in no published version · **Platforms:** Linux desktops with GNOME Keyring · **Priority:** High
- **Reported or found:** 2026-12-23, in the Ubuntu VM with the `.deb` of `dc64ce50`: two of the first four starts with a locked keyring asked for its password twice. The same day CI's Secret Service round trip failed for a keyring without a password.
- **Cause:** two. GNOME Keyring 50 answers about one search in ten, at random, that `SearchItems` is not implemented (56 of 575 in the VM; never more than three in a row). Reflux took that for "not locked" and went on to the lookup that asks. And a keyring without a password also counts as locked at each login, until it is first looked into, which asks nobody: Reflux left its sources waiting.
- **Fix:** a search that fails is asked again, up to eight times, a tenth of a second apart. A locked keyring whose file is plain text, which one with a password is not, is looked into.
- **Tests (automated):** `SecretServiceStoreTest.aSearchThatFailsAtRandomIsAskedAgainAndNeverTakenForAnOpenKeyring`, `aKeyringWithoutAPasswordIsLookedIntoThoughItSaysItIsLocked`; `SecretServiceLiveTest` in CI, with a real keyring of each kind.
- **In the VM, 2026-12-23:** the `.deb` of `2679a001`: eight locked starts, one question each, three of them with a search that failed.
- **CI, 2026-12-23:** the round trip with a real keyring of each kind passes with the fix ([run 51152503312](https://github.com/Rifaque/reflux/actions/runs/51152503312), Ubuntu 24.04).
- **Status:** Verified (Linux VM) · **Last updated:** 2026-12-23

### B-271: After a click, Enter goes to a place in the navigation that shows no focus

- **Kind:** Bug, navigation · **Platforms:** Windows seen; every desktop likely · **Priority:** Low
- **Reported or found:** 2026-12-23, in the Windows 11 VM with the installer of `5102548c`: a film's page opened by a click has nothing focused, as decided (a pointer is never handed focus), yet Enter opened Home, and Tab continued from the navigation.
- **Cause:** a click on a card does not move the focus, so it stays, unseen, on the item of the navigation that last had it. B-109's rule, that a key is never for something the viewer cannot see, is not kept there.
- **Workaround:** the pointer works throughout; an arrow key shows where the focus is.
- **Reproduced and fixed (2026-12-28):** `UnseenFocusTest` puts focus in the navigation with keys, opens a film's page by a click and presses Enter. A page opened by a pointer or a finger now takes the focus that shows nowhere out of the navigation, so Enter does nothing there, and the first Tab or arrow begins on the page itself. A keyboard, a controller and a remote, which show focus, are as they were.
- **Status:** Fixed (automated); not tried again in a real window · **Last updated:** 2026-12-28

### B-272: The heart covers the watched mark on a card under the pointer

- **Kind:** Bug, appearance · **Platforms:** Windows, Linux, and Android with a pointer · **Priority:** Low
- **Reported or found:** 2026-12-23, in the Windows 11 VM: the pointer resting on a watched film's poster.
- **Cause:** the heart offered to a pointer and the mark of a watched film, or the count of new episodes, were given the same corner.
- **Fix:** where the corner is taken, the heart stands beneath the mark.
- **Tests:** `MarksAndUndoTest.theHeartStandsClearOfTheWatchedMark`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-273: On Windows no screen reader can read Reflux

- **Kind:** Bug, accessibility · **Platforms:** Windows · **Priority:** Medium
- **Reported or found:** 2026-12-23, in the contents of the packaged Windows build.
- **Cause:** a Java application is read on Windows through Java's Access Bridge, and the runtime packed with Reflux left its module (`jdk.accessibility`) out. The labels of every control were there, with no way out of the application.
- **Worse than it was reported (found 2026-12-23):** Java loads the bridge as soon as it has been turned on for the user, which NVDA's set-up does. With the module missing that ends the start: Beta 3, in the Windows 11 VM with the bridge turned on, says "Failed to launch JVM" and never opens. With it turned off the same copy opens.
- **Fix:** the Windows runtime has the module. NVDA and JAWS read Java applications through it. Narrator does not use it, and cannot read Reflux; that is the toolkit's limit.
- **Verified (VM), 2026-12-23:** the installed package of `a402954a` in the Windows 11 VM, with the bridge turned on for the user as NVDA does: it hands over Home's 20 named elements with their kinds, the chosen tab and what is watched. Beta 4 also starts with it turned on, 5 of 5. NVDA and JAWS themselves were not run.
- **Tests:** none automated; it is in the package, not in the code.
- **Status:** Verified (VM) · **Last updated:** 2026-12-23

### B-274: On Android a decoder that gives no picture leaves the film loading without end

- **Kind:** Bug, playback · **Platforms:** Android, Google TV, Fire TV · **Priority:** Medium
- **Reported or found:** 2026-12-23, on the Google TV emulator (`CodecMatrixOnDeviceTest`): H.264 in ten bits. The emulator's hardware decoder says it takes the film, then gives back neither a picture nor an error.
- **Cause:** the engine moves to another decoder only when one refuses to start. One that fails later ended playback, and one that says nothing was waited for.
- **Fix:** a picture decoder that fails on a film, or gives no picture for ten seconds with the film there to be decoded, is left out for that film. The next one takes over from the same place, a software one last. With none left Reflux says that the device can't decode the video, or asks the server to convert it, as for any other such film. A slow decoder, a slow network and a decoder the system took back are left alone.
- **Tests:** `PictureWatchTest`; `CodecMatrixOnDeviceTest.aPictureNothingDecodesIsSaidAndNeverPlaysAsSoundAlone`.
- **Verified (emulator), 2026-12-23:** the hardware decoder is given up after ten seconds, the software one fails at once, and the film ends with "no decoder". The rest of the codec matrix is as before. On the physical phone and tablet: outstanding.
- **Status:** Verified (emulator) · **Last updated:** 2026-12-23

### B-275: At the largest text size a title breaks inside a word, and a button's words touch its edge

- **Kind:** Bug, appearance, accessibility · **Platforms:** All · **Priority:** Low
- **Reported or found:** 2026-12-23, in the review of Home's and the details page's renders at 200 % text: "Severanc / e" on a phone, "Extraordi / narily" on a poster without a picture, and "Play" on the lower edge of its button.
- **Cause:** a word wider than its line is broken wherever the line ends. A button had a least height and no room above and below its words.
- **Fix:** Home's top, a page's title and a poster's title are set smaller until their longest word fits, to half their size at most; scripts without spaces between words are left alone. A button grows with its words.
- **Tests:** `WholeWordsTest`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-276: In a wide window the seasons run on beneath the panel beside them

- **Kind:** Bug, layout · **Platforms:** Windows, Linux, wide tablets · **Priority:** Medium
- **Reported or found:** 2026-12-23, in the same review: a show with twenty seasons in a window 1920 wide.
- **Cause:** the panel stands where the episodes end, and the line of seasons ended where the panel would stand at the window's edge. Only where the season cannot be downloaded, which gives that line its own width.
- **Fix:** the line ends where the episodes do.
- **Tests:** `SeasonSideRoomTest.aLongLineOfSeasonsEndsBeforeTheRoom`, at 1920 and 2560.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-277: On a collection's page a controller cannot reach Sort, Rename, Arrange or Delete

- **Kind:** Bug, navigation · **Platforms:** Windows, Linux, tablets; any page of works opened from another, by controller, remote or arrow keys · **Priority:** Medium
- **Reported or found:** 2026-12-23, by the controller walk written for AC-LIB-09-1.
- **Cause:** Up from the works is led to Sort (AC-UX-26-3) by cancelling the toolkit's move and asking for Sort instead. A cancelled move is looked on from: the search took the next control above, which is Back, and Sort lost the focus it had just been given. Movies and TV Shows have no Back, so it was never seen there.
- **Fix:** Sort is asked for without cancelling the move.
- **Tests:** `TopBarFocusTest.upFromACollectionsWorksComesToItsControls`, `CollectionsByControllerTest`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-278: From Back, Down and Right do not go into the page

- **Kind:** Bug, navigation · **Platforms:** Windows, Linux, Android phones and tablets, by controller or arrow keys; not a television, which shows no Back · **Priority:** Medium
- **Reported or found:** 2026-12-23, in the same walk.
- **Cause:** the bar that Back is in floats over the page, and both begin at the window's top. The toolkit's search takes only what begins lower to be below, so it never looks in the page. Left to the navigation, and Right from there, was the only way. On a phone Down went past the whole page to the bar along the bottom.
- **Fix:** Down from that bar goes to the page's starting control; Right does where the bar has nothing more to the right.
- **Tests:** `TopBarFocusTest`, on a desktop's, a tablet's and a phone's layout: a collection, a film, and adding a source.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-279: A download paused or removed as its turn comes is made all the same

- **Kind:** Bug, downloads · **Platforms:** All · **Priority:** Medium
- **Reported or found:** 2026-12-23, `OneTapDownloadTest.aTapOnAPausedCopyContinuesIt` timed out once in CI on Windows (run 51181345461, on `a4b36398`).
- **Cause:** the queue chose the next copy, and only after that recorded that it was being made. A pause between the two found nothing to stop and wrote "paused", which the copy then wrote over as it began. A copy removed in that moment would still have been fetched.
- **Fix:** taking a copy from the queue, pausing it and removing it wait for each other, and a copy is taken only if it is still waiting.
- **Tests:** `OfflineTest.aCopyPausedOrRemovedAsItsTurnComesIsNotMade`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-23

### B-280: With TalkBack, a page that opens is read from the navigation

- **Kind:** Usability, accessibility · **Platforms:** Android tablets, and phones on their side, with a screen reader · **Priority:** Low
- **Reported or found:** 2026-12-23, in the TalkBack walk of the main tasks on the tablet emulator.
- **What happens:** the page's title is said when it opens, and TalkBack then stands on the first item of the window, "Home" in the navigation. Going on by swipes, eight more items come before the page. Touching the page goes straight to it. Coming back from a page or from Android's folder picker often finds the item it was opened from.
- **Cause:** the item that was read is gone with the page before, and the reader begins at the window's first. The toolkit gives an application no way to say where reading should begin.
- **Fix:** none in Beta 4. Every task can be done.
- **Status:** Open · **Last updated:** 2026-12-23

### B-281: On Linux no screen reader can read Reflux

- **Kind:** Limitation, accessibility · **Platforms:** Linux · **Priority:** Medium
- **Reported or found:** 2026-12-23, in the Ubuntu 26.04 VM with accessibility turned on: AT-SPI, which Orca reads from, lists the desktop's applications, GNOME's calculator with 37 elements, and not Reflux (the `.deb` of `2679a001`).
- **Cause:** the interface toolkit and its Java runtime have no bridge to AT-SPI on Linux. Every control has its name, with no way out of the application, as on Windows before B-273.
- **Fix:** none in Beta 4. It is said in the changelog and on the website, which had said that every control is labelled for screen readers without naming where that helps.
- **Status:** Open · **Last updated:** 2026-12-23

### B-282: On Android a finished download leaves its notification behind

- **Kind:** Bug, downloads · **Platforms:** Android 14 and later (phones and tablets) · **Priority:** Medium
- **Reported or found:** 2026-12-23, on the phone emulator (Android 16), a download finished with Reflux out of sight.
- **What happened:** the notification stayed: "Downloading", "Finished", a bar that kept moving, and Resume, with nothing to resume. While a download was paused, or waited, the bar moved too, under the title "Downloading".
- **Cause:** the transfer job always left its notification when it ended, which is meant for a paused download only; the service of older Android versions already made the difference. The bar was drawn whatever the state.
- **Fix:** the notification goes when nothing is left to make, wait for or resume. The bar is there only while something is made. A paused or waiting download is named, or the title is "Downloads" where a PIN hides titles or there are several. When Android stops the job, the notification says "Paused" with Resume.
- **Tests:** `DownloadNoticeTest`: `theNoticeIsOverWhenNothingIsLeftAndHasABarOnlyWhileSomethingIsMade`, `whatIsPausedIsNamedAndNeverSaidToBeDownloading`. On the emulator: progress, Pause, Resume, the end, and the job stopped by the system ([results](verification/VERIFICATION.md#android-downloads-and-background-checks-with-reflux-out-of-sight-emulator-2026-12-23)).
- **Status:** Fixed (automated); Verified on emulator · **Last updated:** 2026-12-23

### B-283: On the phone, OK on a show's card once did not open Details

- **Kind:** Investigation, focus · **Platforms:** Nothing Phone (2a) · **Priority:** Medium
- **Reported or found:** 2026-12-23, by `RunTwoFindingsWalkOnDeviceTest.choosingACardOpensItsDetailsAndTheNavigationStaysShut` in the full suite (physical, debug build of `36d845f6`).
- **What happened:** focus was on "Lantern Hill" in Shows, OK was pressed, and Shows stayed. The film's and the show's card on Home and the film's in Movies had opened.
- **Repeated:** alone, 4 of 4 passed. The same test failed on the Fire TV on 2026-12-22, with focus on another card after Back (B-251), and passes there now.
- **Cause:** not found. Reading the way of the press through the code found no place that loses it.
- **Tried again (2026-12-25):** `RunTwoFindingsWalkOnDeviceTest.okOnAShowsCardOpensItEveryTime` presses OK on a show's card 50 times: 50 of 50, twice, on the phone emulator (Android 16); on the Fire TV Stick 50 of 50, three times (2026-12-25, physical).
- **On the phone where it was seen (physical, 2026-12-25, Android 17, upright):** 50 of 50 with the debug build of `8aa440ef`, and 50 of 50 with `4fb55edf`.
- **Status:** Not Reproduced · **Last updated:** 2026-12-25

### B-284: While paused, a seek or a change of subtitles leaves no subtitle on Android

- **Kind:** Bug, subtitles · **Platforms:** Android (seen on the Nothing Phone (2a) and the Pad 7) · **Priority:** Low
- **Reported or found:** 2026-12-23, by hand on both (physical, a release-shrunk test build of `36d845f6`), in a film with two text subtitle tracks.
- **What happens:** pause inside a line, then seek into another line (both devices) or choose another subtitle track (phone): no line is drawn, for as long as it was watched (three to four seconds). On Play the right line appears.
- **Tests:** `SubtitleSeekOnDeviceTest` covers both only while playing.
- **Cause:** while paused, the engine stops working once a picture is there. The subtitle is read and decoded in later passes, and Media3 changes no line in a renderer that is not started.
- **Fix (`b12e6fc0`):** after a jump or a change of track while paused, the engine is given up to three seconds of passes, and the text renderer draws in them.
- **Tests:** `SubtitleSeekOnDeviceTest.whilePausedASeekIntoALineAndAChoiceOfSubtitlesShowTheLine`: passes on the Fire TV Stick (physical). A phone and a tablet were not used.
- **Status:** Fixed; Verified (physical, Fire TV Stick); a phone and a tablet outstanding · **Last updated:** 2026-12-25

### B-285: A file that is cut short is said to have been moved or deleted

- **Kind:** Bug, wording · **Platforms:** Android (Nothing Phone (2a)) · **Priority:** Low
- **Reported or found:** 2026-12-23, by hand (physical), an MKV cut to its first 6 MB on a network share.
- **What happens:** playback stops at once with "This file couldn't be opened. It may have been moved or deleted, or its drive or share was disconnected." Try again and Back to library work. The file is there; it is incomplete.
- **Cause:** the file ends while the reader asks for more. The engine reports that as a reading error like any other, and Reflux gave them all the same words.
- **Fix (`b12e6fc0`):** a file that was read to its end and is shorter than it says is called incomplete. One that is gone is still called gone.
- **Second fix (2026-12-26):** a real cut film was still called gone when its own index lies past the cut: the engine then reports a reading position out of range, and a server answers 416, not an early end. Both are now incomplete. Found by playing a cut film on the phone emulator; the first fix had been tested only with a made-up error.
- **Tests:** `Media3FailureTest`; `PlaybackOnDeviceTest.aFileCutShortIsSaidToBeIncomplete` (an MKV and an MP4, each cut to a third) and `aMissingFileIsSaidToBeUnreachable`, on the phone emulator (Android 16) and the Fire TV Stick (physical).
- **Status:** Fixed; shown on the Fire TV Stick (physical) and the phone emulator, a physical phone and a cut film on a share outstanding · **Last updated:** 2026-12-26

### B-286: On a phone, why a version cannot be played is cut off

- **Kind:** Bug, layout · **Platforms:** Android phone layout (seen on the emulator) · **Priority:** Low
- **Reported or found:** 2026-12-23, in the phone emulator (Android 16) with the signed candidate `36d845f6`, while the website's playback guide was followed.
- **What happens:** on a title's page, a version the device cannot play is dimmed and its line ends in an ellipsis after the file's size: "H.264 · 1280 × 720 · TrueHD · 33 MB · …". The reason comes last ("The color depth isn't supported on this device") and is the part that is cut. Pressing the version does nothing and says nothing. A screen reader is given the whole line.
- **What it touches:** the playback guide says that what a device cannot play is said, not hidden. Play still takes the version that can be played and says why.
- **Cause:** the reason is the last part of one line of facts that may not wrap.
- **Fix (`2d218b86`):** on a narrow page, and for a version that cannot be played, the reason has lines of its own under the facts.
- **Tests:** `VersionReasonTest`, at 360 and 412 dp and with large text.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-25

### B-287: On Android, a download stops when Reflux is left while a VPN is on

- **Kind:** Bug, downloads · **Platforms:** Android 14 and later (seen on the Nothing Phone (2a), Android 17, physical) · **Priority:** Medium
- **Reported or found:** 2026-12-24, with Google Play's `0.9.0-beta.4` (90035), an everyday Jellyfin server reached over a VPN.
- **What happens:** a download runs while Reflux is in front. About six seconds after Reflux is left, nothing more arrives; the row then says "Waiting for its source to come back" or "The connection was lost". Two of two. No byte is lost: it goes on from where it was, by itself after about two and a half minutes the first time and with a wait of ten minutes the second, or at once with Try again.
- **What it touches:** AC-DOWN-01-1, and the sentence "Downloads go on while Reflux is in the background" in Google Play's What's new, and what the site's patch notes and Downloads guide say. Whoever reaches a server at home over a VPN is the one who meets it. Beta 3 had no downloads in the background, so nothing that worked is lost.
- **Cause:** `BackgroundDownloads.scheduleJob` asks for its network with `NetworkRequest.Builder()`, which leaves VPNs out by default (`NOT_VPN`). With a VPN as the phone's network the transfer job's connectivity is never satisfied (`dumpsys jobscheduler`: `Unsatisfied constraints: CONNECTIVITY`, `Ready: false`), so it never runs; Reflux in the background then has its network taken away (`blocked=APP_BACKGROUND`). The retry job and the hourly check ask in another way and are not affected.
- **Why no test found it:** the emulator and the test build on the phone read a share through an address of the device itself or its host, which needs no VPN, and pass.
- **Found with it, on the emulator:** a connection that breaks out of sight (Wi-Fi took over from mobile data, and the old network went 30 seconds later) failed the copy and ended the job, and Android starts no new one from there. Also, by reading: a job that starts again could look for work before the copy the system had paused was queued, and end.
- **Fix, written (`af01ebb1`, versionCode 90036, D-99):** the request takes a VPN too; the job resumes what the system paused before it looks for work, and stays for the first three retries (30 seconds, 2 and 10 minutes). Android only.
- **Tests so far:** `BackgroundDownloadsOnDeviceTest` 4 of 4 on the phone emulator (Android 16), with the first part of the fix; `DownloadRetryWaitTest`, `DownloadNoticeTest` and `DownloadNewsTest` pass. On the same emulator, network cut for 12 seconds and Wi-Fi taking over, Reflux out of sight: with the first part alone the download stopped at 6.2 MB of 13.8 MB; with the whole fix it went on by itself after the two-minute wait (10.9 MB when last read; the end was not watched). No VPN there.
- **On the phone, physical, 2026-12-24, debug build of the fix:** seven downloads with Reflux out of sight, over the home network and over a VPN, with the VPN dropped, turned off and turned on halfway, Wi-Fi cut, and Reflux opened again: all finished whole ([results](verification/VERIFICATION.md#b-287s-fix-downloads-with-reflux-out-of-sight-physical-phone-2026-12-24)). On the Pad 7 the tests of downloads and playback pass but for the one known not to hold there. The whole suite passes in CI on `dd0be118`.
- **Google Play's signed 90036, physical, 2026-12-24:** on the phone over a VPN, left at once, and with the VPN off for 20 seconds; on the Pad 7 over the home network, left at once, and with Wi-Fi off for 20 seconds: all four finished whole ([results](verification/VERIFICATION.md#google-plays-90036-on-the-phone-and-the-pad-7-physical-2026-12-24)).
- **Google Play's signed 90037, physical, 2026-12-25:** on the phone, over the home network with no VPN, Reflux left at once: finished; Wi-Fi off for 20 seconds: went on by itself at 5,177,344 of 13,209,500 bytes and finished; Reflux opened again twice on the way: 23 % and 47 %, then finished. No copy twice, no crash. All three copies played to their end without a read from the share ([results](verification/VERIFICATION.md#b-287-with-google-plays-90037-over-the-home-network-physical-phone-2026-12-25)).
- **Not tested:** a VPN turned on or off halfway with the signed build (the debug build of the fix passes); a large file. 5 GB with the screen off is AC-DOWN-01-1, a criterion of its own, and stays open.
- **Status:** Closed, verified (physical) with the signed 90036 over a VPN and 90037 over the home network · **Last updated:** 2026-12-25

### B-288: On the Fire TV, Back from a title far along a row on Home comes back to another card

- **Kind:** Bug, focus · **Platforms:** Fire TV (seen on the Fire TV Stick 4K Plus, physical); other platforms not checked · **Priority:** Medium
- **Reported or found:** 2026-12-24, by `RunTwoFindingsWalkOnDeviceTest.choosingACardOpensItsDetailsAndTheNavigationStaysShut` (debug build, versionCode 90036), three runs of three that got to the end.
- **What happens:** go along TV Shows on Home until the row has scrolled several cards, open a show, press Back. The row comes back scrolled to an earlier place, with focus on the first card seen there. In the Shows grid, and for a title near a row's start, Back returns to the title.
- **Evidence:** pictures and the walk's own log: opened "Lantern Hill", came back to a card eight places before it. **The signed 90036 from the Appstore does it too** (by remote, row Hidden Gems): two titles far along came back about seven cards early, both times; one near the start came back to itself.
- **In Beta 5:** Back returns the row and the focus to the card that was opened.
- **Cause:** on the way back, Android gives focus to the first card in sight before Reflux puts it where it was. That card became the one to come back to, and the row began to move to it.
- **Fix (`15680c8e`):** focus the system placed counts for nothing, and a row that is come back to keeps its place until focus is on the card.
- **Tests:** `RunTwoFindingsWalkOnDeviceTest.backFromFarAlongARowReturnsToTheCard`: 12 of 12 in three rows on the Fire TV Stick (physical); `choosingACardOpensItsDetailsAndTheNavigationStaysShut` failed 4 of 4 with the old build and passes.
- **Status:** Fixed; Verified (physical, Fire TV Stick, debug build of `9a5b30c7`), in two full passes · **Last updated:** 2026-12-25

### B-289: On the Fire TV, asking to remove a source leaves the focus on Add media

- **Kind:** Bug, focus · **Platforms:** Fire TV (Fire TV Stick 4K Plus, physical); other platforms not checked · **Priority:** Low
- **Reported or found:** 2026-12-24, with the signed 90036 from the Appstore, two of two.
- **What happens:** Sources, open a network share, Remove. The question appears, but focus goes to Add media at the top instead of Keep. Nothing is removed by it; Down reaches Remove and Keep, and both work.
- **Cause:** the button that had focus goes as the question comes. A few frames later Android focuses the first control it meets, after Reflux had given focus to Keep.
- **In Beta 5:** the focus goes to the question.
- **Fix (`2d218b86`):** the question takes focus back when the system moves it.
- **Tests:** `RunTwoFindingsWalkOnDeviceTest.askingToRemoveASourcePutsFocusOnKeep`: 10 of 10 on the Fire TV Stick (physical); the build before the fix fails with focus on Add media.
- **Status:** Fixed; Verified (physical, Fire TV Stick, debug build of `9a5b30c7`), in two full passes · **Last updated:** 2026-12-25

<a id="b-290"></a>
### B-290: On Android 17, Beta 4 cannot reach the home network until a permission is given by hand

- **Kind:** Bug, regression from Beta 3 · **Platforms:** Android 17 (Nothing Phone (2a), physical). Android 16 is not affected (Pad 7, physical) · **Priority:** High
- **Reported or found:** 2026-12-24, with Google Play's 90036, adding a network share on the home network.
- **What happens:** "Nothing answered at that address", though the phone reaches it. Reflux never asks for the permission. A server or share reached through a VPN's own address works.
- **What is known:** since `f66912e3` the manifest declares `ACCESS_LOCAL_NETWORK`; Beta 3 does not. 90035 has the declaration too. Reflux targets Android 16 and takes the permission as not needed (`LocalNetworkAccess.State.NOT_REQUIRED`), so it neither asks nor explains. The system's record for the store's Reflux: allowed until shortly before the update from Beta 3, refused since.
- **Shown in a test application** (the same code, the same phone, the same share): permission taken away, "Nothing answered"; given, the share is added.
- **Why it was not found before:** the test builds were installed with every permission granted.
- **Way round:** Android's settings, Reflux, Permissions, allow the local network.
- **Fix, in 90037 (D-104), for some testers only:** the manifest no longer declares the permission while Reflux targets Android 16; `LocalNetworkManifestTest` holds the two together. A test copy built that way, newly installed on the phone with nothing granted, added the same share at once with the VPN on (branch `fix/b4-local-network`). When the target is raised, the permission has to be declared and asked for.
- **What 90037 does, on the phone (2026-12-24):** Google Play's update from 90036 did **not** bring the home network back, also after Reflux was started again. Android keeps the refusal it recorded when 90035 or 90036 was installed (`REVOKED_COMPAT`), and an update without the declaration does not lift it. Shown again with a test application:

| Way to 90037's manifest | Share on the home network |
| --- | --- |
| Newly installed | Works |
| From Beta 3's manifest, which does not declare the permission either | Works |
| From 90035's or 90036's manifest | "Nothing answered" |
| The last one, then Permissions, Nearby devices, Allow | Works |

- **Who is left:** Android 17, with 90035 or 90036 installed at some time. The way round is the switch above, once; Android calls the permission "Nearby devices".
- **The way round, on Google Play's Reflux (phone, physical, 2026-12-25):** Settings, Apps, Reflux, Permissions, Nearby devices, Allow. The share that had answered nothing was then added, and three films were downloaded from it. The permission stays allowed.
- **In Beta 5 (built 2026-12-26):** where a home address does not answer on Android 17, Reflux says that Android may be keeping it from the home network, and a button opens its page in Android's settings. Android does not tell an application with target 36 of the refusal, so the words say "may". No permission is declared or asked for, and the target is unchanged ([the ways](roadmap/releases/BETA-5.md#b-290-the-decision-that-is-asked-for)). Shown by `LocalNetworkAccessTest` and `SourcesUiTest`, which first failed: a screen reader could not find the button, fixed in `583127e3`.
- **Still owed:** a phone with Android 17, updated from 90036 and 90037 with the refusal recorded.
- **Why it was missed:** the copy that showed the fix was newly installed, not updated from a build with the declaration.
- **In Beta 6 (2026-12-28), a fix that asks:** the manifest declares the permission again, at target 36, and Reflux asks for it. Found first with a probe on an emulator with Android 17: without the declaration a request comes back at once as granted and changes nothing, so nothing Reflux does can lift the refusal; with it Android puts its question also on the phone that kept the refusal, and Allow opens the home network at once.
- **What the viewer sees:** someone with a server or a share at home finds a card on Home, and in Sources, that says why and has "Allow"; the system's question comes after that. The sources are then read without a restart. "Not now" puts the card away on Home; it stays in Sources. Where a server is added, the form says why before Connect, and Connect asks. Refused once, it can be asked again; refused for good, Reflux says so and opens its page in Android's settings. A refused home address is still tried, because a VPN may lead there.
- **What it costs:** everyone with Android 17 is asked once, also those who never had the fault: the declaration closes the home network until it is allowed. The reasons are in [DECISIONS.md](decisions/DECISIONS.md#2026-12-28--beta-6-choices-made-while-stabilising).

| Way to Beta 6's build (**emulator**, Android 17, API 37) | Before the question | After Allow |
| --- | --- | --- |
| Newly installed | Closed; the form says why | Connects |
| From Beta 5's manifest, with a share that worked | Closed; the card on Home | Read again at once |
| 90036's manifest, then Beta 5's, the refusal kept (`REVOKED_COMPAT`) | Closed, as in Beta 5 | Connects |
| Refused twice, then allowed in the settings | Says it is turned off, with the way there | Connects without a restart |

- **Tests:** `HomeNetworkUiTest` (six: the card, the settings, a television's remote, nothing said elsewhere, the form, a refusal and a VPN), `LocalNetworkAccessTest`, `LocalNetworkManifestTest` (declared and asked for belong together).
- **Found on the way:** on a television Home did not scroll to a card between the hero and the rows when it took focus; put right for this card and the one for updates.
- **On the phone with Android 17 (2026-12-28, physical, a debug build beside the store's):** Reflux showed its card, Android asked, and after "Allow" the Jellyfin server at its private address was read over Wi-Fi, without a VPN.
- **Still owed:** the same through an update from the store.
- **Status:** Fixed; verified on the phone with a debug build, and on emulator · **Last updated:** 2026-12-28

### B-291: Linux: under niri, Reflux keeps a size of its own and is drawn too large

- **Kind:** Bug, window · **Platforms:** Linux with a tiling compositor (niri, through xwayland-satellite) · **Priority:** Medium
- **Reported or found:** 2026-12-25, a report that Reflux does not follow niri's layout; reproduced the same day with niri in a headless session in WSL2 (**VM**).
- **What happened:** the window was tiled at 1507 × 1048 and its content stayed 1360 × 860. A third of a screen was refused: the least width was 900. At 150 % everything was drawn at 200 %.
- **Cause:** the toolkit does not know niri and waits for a frame that never comes, so it keeps its own size. The least size was a desktop window's. xwayland-satellite says a whole scale (192) until a window is on a display, and the display's own (144) after it; Reflux read it once, before its window.
- **Fix (`fa94b753`, `041e49c6`, `46256db2`):** under a compositor the toolkit does not know, it is told that windows are not framed, and the least size is 480 × 360, for which Reflux has a layout. The scale is followed for the first seconds a window is up.
- **Checked (VM, headless):** at 100 % and 150 %: first size, a third, half, 80 %, a whole column, full screen by niri and back: the content has the window's size each time. F11 and back, 3 of 3. At 150 % Reflux is drawn at 150 %.
- **Tests:** `KWinResizeTest`, `LinuxDisplayScaleTest`.
- **Not tried:** niri on a physical computer; a film played in it; a window moved between displays of different scales; Sway, Hyprland and labwc, which take the same path in the code. KDE Plasma and GNOME are meant to be as they were; their virtual machines were not run again.
- **Status:** Fixed; Verified (Linux VM, headless) · **Last updated:** 2026-12-25

### B-292: On a television, a pinned place's menu gives focus back to another row

- **Kind:** Bug, focus · **Platforms:** Fire TV (Fire TV Stick 4K Plus, physical); any device by remote, keyboard or controller · **Priority:** Low
- **Reported or found:** 2026-12-25, by `RunTwoFindingsWalkOnDeviceTest.aRemoteReachesDownloadsTheFindFieldAndAPinnedPlacesMenu` (now `aRemoteOpensAPinnedPlacesMenu`), in Beta 5's own new menu. No release has it.
- **What happened:** Menu on a pinned row, then Back: focus was on the page the viewer was in.
- **Cause:** entering the navigation always lands on the current page's row, a closing menu included.
- **Fix (`7b2b2961`):** the row a menu was opened from is come back to.
- **Tests:** `PinsUiTest.backFromAPinnedRowsMenuIsOnThatRowAgain`, and the walk above on the stick.
- **Status:** Fixed; Verified (physical, Fire TV Stick) · **Last updated:** 2026-12-25

### B-293: Reflux cannot be used with a controller on Linux

- **Kind:** Bug, input · **Platforms:** Linux · **Priority:** Critical for Beta 5
- **Reported or found:** 2026-12-25, passed on by the developer from a tester: navigation with a controller is badly broken. Which controller, desktop and package is not known.
- **Status:** Fixed, verified in a Linux VM with controllers the kernel reports; not tried with a physical controller on Linux · **Last updated:** 2026-12-25
- **Reproduced (Linux VM, 2026-12-25):** Debian 13, kernel 6.12, X11, controllers made through `/dev/uinput`, which Reflux reads from `/dev/input/js*` as any other. One Xbox pad alone acted correctly; two conditions each broke navigation:
  1. **Two pads for one press.** While Steam runs it shows each controller again as a pad of its own ("Microsoft X-Box 360 pad 0"), and the real one stays readable. Reflux read both: five presses of the D-pad moved ten places, and Select acted twice.
  2. **A stick that has not spoken.** The kernel gives an axis its device has not reported yet as 0. On a pad whose sticks run from 0 to 255 that is hard left and hard up: untouched, it pressed Left at once and then nine times a second, until the stick was first moved.
- **Found beside them:** Steam's desktop layout also types an arrow, Enter or Escape for a button, a third voice for the same press; an Xbox controller over Bluetooth reports its triggers as brake and gas, which were not read; and on a desk a page opened from a row showed no focus until the next press, where a television shows it at once.
- **Fix:** `GamepadTranslator` drops a press another controller has just made (within 90 ms, or while the first still holds it), compared by meaning, so Nintendo's A and Steam's are one confirm. `PressEcho` does the same between a key and a button. `LinuxGamepads` takes a stick to be at rest where it was found until it is moved, leaves alone the controllers Steam asks a program it starts to leave alone (`SDL_GAMECONTROLLER_IGNORE_DEVICES`), and reads brake and gas. A page opened with a controller starts focused (`RefluxApp`).
- **Not excluded:** the tester's own report named no controller, desktop or package. The two causes above fit "badly broken"; whether they are the tester's is to be asked. A distribution whose kernel has no `joydev` module gives Reflux no controller at all; none was found.
- **Tests:** `GamepadTest` (five new rules, every system), `LinuxKernelPadTest` (four, against the kernel; two of the three first written failed before the fix), `LinuxControllerWalkTest` (the real window, every page, Quick View and the player, by a DualSense and Steam's pad at once). The last two need a writable `/dev/uinput` and are skipped without it, as in CI.

### B-294: A click on the player does not make Reflux the active window

- **Kind:** Bug, window focus · **Platforms:** Windows desktop · **Priority:** High for Beta 5
- **Reported or found:** 2026-12-25, by the developer in use: with Chrome active, a click on the picture pauses the film, but the title bar stays inactive and the arrows still go to Chrome.
- **Cause:** on Windows the controls are a transparent window of their own over the native picture, made so that it never takes the keyboard (`focusableWindowState = false`), because the keys belong to the main window. For such a window the toolkit answers a click with "do not activate", and nothing passed the activation on. The same window covers the picture in the mini-player. A controller, read only while a Reflux window is active, was ignored for the same reason.
- **Fix:** a press on that window brings its owner forward and gives it the keyboard (`VideoOverlay`, `bringForward`); the press is not consumed. Only a press does it, and only when no window of Reflux's is active.
- **Tests:** `ClickActivatesWindowTest`: another program's process is active, the system's own pointer clicks the picture, three times over. It takes the pointer, so it runs only on a machine nobody is using.
- **Reproduced and fixed (Windows VM, 2026-12-25):** Windows 11, the same test: without the fix the click paused the film and Reflux never became the active window; with it, in a window three of three, and then maximized, in fullscreen and in the mini-player. The click still pauses or plays; the arrows then seek and change the volume; a pointer that only passes over, the wheel, and a film that plays by itself take nothing from the other program.
- **Linux (VM, Debian 13, X11, openbox):** not affected: the picture and its controls are in the main window, and the window manager gives a clicked window the keyboard. The same test passed in a window.
- **Status:** Fixed; verified on Windows and Linux (VM) · **Last updated:** 2026-12-25

### B-295: On a phone, closing Quick View can leave focus on another control than its card

- **Kind:** Bug, focus · **Platforms:** Android phones, seen on their side; any window where a remote's key makes the cards larger · **Priority:** Medium
- **Reported or found:** 2026-12-25, by `RunTwoFindingsWalkOnDeviceTest.menuOpensQuickViewOnACardAndDoesNothingOnTheNavigation` on the Nothing Phone (2a) held sideways (physical): Quick View closed, and focus was in the rail.
- **Cause:** a remote's Menu makes a phone's cards larger. A row, and Home's own list of rows, held their first item in place as they grew, so a card further along was pushed out of the window and let go, and with it what focus was to come back to. Focus then went to the page's start. B-223 had closed this for the grids of Movies and Shows only.
- **Fix:** a list keeps the item the viewer is on where it is when its cards change size, asked for before the list is measured again (`KeepsPlaceAsCardsChange`), for Home's rows and Home's page.
- **Tests:** `GridFocusKeptTest.quickViewClosedOnAPhoneOnItsSideFocusIsOnItsCard` (918 × 412, four places along a row) failed on the sixth card without the fix and passes with it; `onAPhoneOnItsSideEveryReturnIsToTheCardThatWasChosen` covers the way back from a film's page.
- **On the phone (physical, 2026-12-25, debug build of `4fb55edf`):** the walk passes with the phone upright. **Left:** the phone on its side, where it was seen; that way it is checked by the automated test only.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-25

### B-296: On a narrow phone, a show's episodes can move down while they are being read

- **Kind:** Bug, layout · **Platforms:** Android phones · **Priority:** Low
- **Reported or found:** 2026-12-25, by `DetailsPhoneCriteriaTest`, which failed or passed by which of two reads came first.
- **Cause:** the page held the episodes back until it knew what is kept of the season (FR-01), but not until it knew the same of the show. The header's Download then arrived later, took room on the line of actions, and sent Identify to a second line: 50 dp.
- **Fix:** both reads count before the episodes are shown.
- **Tests:** `DetailsPhoneCriteriaTest.theEpisodesStayWhereTheyAreWhicheverReadComesFirst`: without the fix the first episode goes from 439 to 489.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-25

<a id="b-297"></a>
### B-297: The first press after another kind of input can move the page under it

- **Kind:** Investigation, input · **Platforms:** all with touch · **Priority:** Low
- **Reported or found:** 2026-12-25, while the cause of a failing test was looked for (`ChoiceSheetTest`, whose mouse pressed without ever having moved).
- **What happens:** controls are larger for a finger than for a mouse or the keys. The first press by a finger after another input makes the page answer that at once: a show's page moved by 16 px between press and release after a key, and by 66 px where a mouse's press followed a touch. A real mouse moves first, and the page has settled when it presses.
- **Seen lost:** one of two taps that a test pressed and released in the same moment. With the time a finger takes between them, two of two opened what they pressed.
- **Worse than it was entered as:** a phone and a tablet started as if they had a mouse, so in every session the first tap of all made the controls grow from 32 to 48 dp under the finger.
- **Fix (2026-12-28):** a device with a touch screen has a finger's sizes from the start. Everywhere, the sizes for another kind of input come when its first press is over; what the page does (pulling to refresh, showing focus) follows the press at once.
- **Tests:** `PressKeepsThePageTest` (4), `PullToRefreshTest`, `ChoiceSheetTest`.
- **Status:** Fixed (automated); not yet seen on a phone · **Last updated:** 2026-12-28

<a id="b-298"></a>
### B-298: Linux: under niri, a window that opens does not get the keyboard until it is clicked

- **Kind:** Bug, focus · **Platforms:** Linux with niri, through xwayland-satellite · **Priority:** Medium
- **Reported or found:** 2026-12-25, while the prototype of Reflux Setup was walked by keyboard under niri (headless, nested in Xvfb, in WSL2: **VM**).
- **What happens:** niri shows the new window as the focused one. The window gains Java's focus and loses it at once, and no key reaches it, not even after another workspace and back. A click inside it gives it the keyboard, and everything then works by keys.
- **Not Reflux's own code:** a plain Swing window does the same, with `_JAVA_AWT_WM_NONREPARENTING` set or not. Reflux's window comes from the same toolkit, so it is expected there too; that has **not** been tried.
- **Cause:** not found. The window asks for focus by message (`WM_TAKE_FOCUS`, input hint false), and X11's focus is on the window itself, not on the toolkit's focus window.
- **Not known:** whether it is so with niri on a physical computer. KWin and Mutter, headless, give the keyboard at once.
- **2026-12-28:** not tried again. niri and xwayland-satellite are on none of the environments for testing, and nothing in Reflux is known to change that a plain Swing window would not need too.
- **Status:** Open; cause outside Reflux as far as is known, not tried with Reflux itself · **Last updated:** 2026-12-28

### B-299: Linux: Reflux Setup's page was cut at the bottom under KDE, and stayed small on a scaled desktop

- **Kind:** Bug, layout; never released · **Platforms:** Linux, KDE Plasma (Fedora 45, **VM**) · **Priority:** High
- **Found:** 2026-12-26, in the walk of Setup on a desktop.
- **The page cut:** the last line of Install Reflux stood half behind the buttons. Java guesses a frame until the window manager has told it, and took the difference (30 of 540) from the page. The window now grows by what the settled page lacks (`frameShare`, `SetupPagesTest`).
- **The scale:** at 150 and 200 % the page stayed at 100 %. The desktop's scale was read after Compose had started, which sets the property that means a scale was chosen by hand. It is read before, as Reflux does.
- **Shown:** the same page whole at 100, 150 and 200 % in the same desktop. At 200 % on 1920 × 1080 there are 540 points for window, title bar and panel, so the page scrolls and its buttons stay in sight.
- **Status:** Verified (Linux VM), in `4f364fb4` and `504a4f79` · **Last updated:** 2026-12-26

<a id="b-300"></a>
### B-300: Linux: Reflux crashed in Skia's text code around being told to quit, seen twice

- **Kind:** Bug, crash · **Platforms:** Linux (Ubuntu 24.04 under Xvfb, in WSL2 and on a GitHub runner: both **VM**) · **Priority:** Medium
- **Found:** 2026-12-26, by the crash report `setup.sh` left behind; the check itself passed.
- **What happened:** SIGSEGV, 3.8 s after the start, in `libskiko-linux-x64.so`, `SkBidiFactory::ExtractBidi`, called through an address that is no code (`pc=0x25`). The report breaks off after its first lines. Skiko 0.150.1.
- **When:** the check had just seen Reflux open twice (Setup refused to replace and to uninstall it), and its next step is SIGTERM.
- **Reading, not a confirmed cause:** at the end of the process the library's own data is torn down while the window still lays out text. The report cut short fits a process already ending.
- **Tried:** 152 more starts of the same build in the same place, 0 crash reports: 8 left alone for 20 s, 48 told to quit within 3 s of being up, 96 within 0.6 to 1.6 s.
- **Not known:** whether it can happen when Reflux is closed by its own window, on a physical computer, or on Windows; whether anything written at that moment could suffer. Not the same as [B-061](#b-061), which is Direct3D on Windows.
- **Seen again, 2026-12-27, by itself:** in [Packaging run 52081864395](https://github.com/Rifaque/reflux/actions/runs/52081864395) (`31b1a52d7`), in the same check at the same place: SIGSEGV 3.4 s after the start, in `SkBidiICUFactory::bidi_openSized`, called from the very address in `SkBidiFactory::ExtractBidi` where the first one broke. Every check of the run passed, the library was as it was, and the run before it, of `4488feb67`, left no report. The code is Beta 5's.
- **What the second report adds:** the call came from the window's own thread (`AWT-EventQueue-0`), measuring the text of a button while a page was being put together for the first time. It breaks off before the list of threads, so it does not say whether the process was already ending. The check's log and the report's time, which has no fractions, agree with the moment of SIGTERM and do not prove it.
- **Tried without Reflux, 2026-12-27** (WSL2, **VM**; Skiko 0.150.1's own Linux library, OpenJDK 21.0.13.1): a small program whose threads lay out text while the process ends. No crash in 60 ends during short layouts, 232 during the first layout, and 38 during layouts of a text of four million characters; nor in 106 ends by `halt`, which skips what a library does at its end. So the reading above is **not confirmed**. It is not ruled out either: Reflux has more libraries and threads at that moment, and was told to quit by a signal, which this program was not.
- **In the second report** the address the library was about to call was no address but bytes that read as text, so the memory that held it had been freed or written over. The report does not say by what.
- **Tried with Reflux itself, 2026-12-27** (WSL2, **VM**; the packaged Beta 5 candidate `36d845f6` on Ubuntu's OpenJDK 21, Xvfb): SIGTERM sent up to 1.5 s after the window's thread was first seen laying out text. 68 ends as they are, and 64 with that thread held before the process ended, so that nothing was laid out or drawn. **No crash in either, so there are no two behaviours or call stacks to compare.** It does not say that stopping the drawing helps, and nothing was changed for it.
- **Another reading, not tested:** both reports break off at a call through an object of the text library that no longer held what it should. That can also come from an object let go too early while Reflux runs, with no ending involved.
- **Next:** keep the whole report when it happens again, with the list of threads and the JVM's events, which would say whether the process was ending.
- **Kept:** both reports, in `.reflux/kept/crashes/` (not in Git). The run's own copy goes on 2027-01-03.
- **Status:** Open; seen twice, not reproduced at will, cause not confirmed · **Last updated:** 2026-12-27
- **Correction, 2026-12-27 (the record only):** from `e3d56352a` until this date the entry ended with the cause, the fix, the runs and the status "Fixed" of [B-307](#b-307-a-test-of-a-row-pulled-past-its-end-fails-now-and-then-on-a-busy-computer), written over this one's status by mistake. None of it is about this crash. The status was put back to the one recorded in `910c0c169`, Open and not reproduced; later the same day the crash was seen again (above).

### B-301: Linux: an empty XDG_DATA_HOME put the library wherever Reflux was started from

- **Kind:** Bug, data folder · **Platforms:** Linux · **Priority:** Low
- **Found:** 2026-12-26, in the walk of Setup's window on Ubuntu, which said that the library stays "in reflux".
- **Cause:** `AppDirectories.data` took a variable that is set and empty as a path. The desktop standard counts it as not set, as Reflux's other places already did.
- **Fix:** it counts as not set. A library made in that state is not moved; it lies in a folder `reflux` where Reflux was started.
- **Status:** Fixed, `AppDirectoriesTest` · **Last updated:** 2026-12-26

### B-302: a sign-in moved to secure storage could still be read in the library's file

- **Kind:** Bug, security · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-26, in a check of where sign-ins are kept.
- **What happened:** a token or password an early version wrote into the library as it was is moved to secure storage at start. SQLite left its bytes in the unused parts of the file: in 73 of 150 made-up libraries the whole token was still there. The copies kept from before an update could hold it too. Someone needs the file, or a backup of it, to read it.
- **Fix:** both drivers overwrite what they delete (`secure_delete`), before anything is moved. Then each library, its journals and the copies beside it are rewritten once (`LibraryTraces`).
- **What protects the library:** SQLite rewrites it in one transaction, and a checked copy lies beside it meanwhile. With too little room nothing is begun, and it is tried at the next start. One that fails leaves the library as it was and is tried in three starts. After an interruption the next start checks the library and puts the copy in its place only where SQLite calls it damaged; the damaged one is kept.
- **Limits:** it is SQLite that no longer finds the sign-in in these files. That is no forensic erasure: a flash drive's wear levelling, a filesystem that copies on write (Btrfs, ZFS, APFS), snapshots and backups made elsewhere can keep the old data. Only ending the session on the server, or a new password for the share, makes such a copy worthless. A library that could not be cleaned in three starts keeps its traces until a sign-in is moved again.
- **Tests:** `LibraryTracesTest` (processes ended in the middle, a failing disk, no room, a damaged library), `CredentialStorageTest`, `LibraryTracesOnDeviceTest`. [Results](verification/VERIFICATION.md#beta-5-old-sign-ins-2026-12-26).
- **Status:** Fixed; Verified (physical) on the Fire TV Stick · **Last updated:** 2026-12-26

### B-303: Linux without a keyring: an old unprotected sign-in was kept without a word

- **Kind:** Bug, security · **Platforms:** Linux without a Secret Service · **Priority:** Medium
- **Found:** 2026-12-26, with B-302.
- **What happened:** Beta 1 to 3 wrote sign-ins into the library as they were where no keyring answered. Beta 4 stopped that for new ones and left the old ones, which only the log said.
- **Fix:** Sources says which sign-ins are unprotected and offers a keyring, with the steps, or forgetting them. They work until the person chooses, also after one of the server's addresses is removed, which used to make such a sign-in last only until Reflux closed. Forgetting keeps the source and everything read from it, and asks the server to end the session; where it does not confirm that, or for a share, Reflux says what is left to do there. The notice also says that earlier backups can still hold them.
- **Decision:** [2026-12-26](decisions/DECISIONS.md), which replaces one clause of 2026-12-04.
- **Tests:** `CredentialStorageTest`, `SourcesUiTest`. **Owed:** the notice, and the move into a real keyring, in a GNOME and a KDE desktop.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-26

### B-304: Settings, Downloads opened with a remote now and then leaves focus in the navigation

- **Kind:** Bug, intermittent, new in Beta 5 · **Platforms:** television and tablet with a remote or a controller · **Priority:** proposed Medium
- **Found:** 2026-12-26, comparing `Dev-Tablet` with `Reflux_Tablet` ([results](verification/VERIFICATION.md#dev-tablet-compared-with-reflux_tablet-emulators-2026-12-26)).
- **What happens:** Downloads opens with nothing highlighted: focus is on "Settings" in the navigation. By the code, the next press only brings the highlight to the page. First seen in 3 of 16 runs on the tablet emulators at 960 × 600 dp; then on the Fire TV Stick (physical), in 1 of 20 first openings after a start and 0 of 51 later ones ([results](verification/VERIFICATION.md#b-304-and-b-305-on-televisions-and-a-tablet-2026-12-26)).
- **Cause:** Settings, Downloads draws its first setting once what is kept has been read, but names it as the page's start before that. A television waits about half a second for a start to be there, and longer only where frames are slow; the first reading takes 0.8 to 1.1 s on the Fire TV Stick with a real library. A tablet asks once. Nothing asked again when the setting came. The page is from `7e84563cf` (2026-12-25), so Beta 4 does not have this.
- **Fix:** a page's start that is drawn after it was named says so, and the page starts then (`FocusEntry.drawn`, in `Focus.kt`), unless the viewer has moved focus meanwhile: where they put it, in the navigation too, it stays. In Beta 5 by the developer's decision of 2026-12-26.
- **Tests:** `SettingsArrivalFocusTest` (a television and a tablet: a quick reading and a slow one; focus the viewer has moved is not taken back when the page is read again; a viewer who moves in the navigation while the page is read stays there), 5 of 8 of which fail without the fix; and the walk `aRemoteOpensDownloadsSettingsAgainAndAgain`.
- **Status:** Fixed; verified on the Fire TV Stick (physical) and on television, tablet and phone emulators · **Last updated:** 2026-12-26

### B-305: The fresh installation's walk expects the empty Home's buttons one under the other

- **Kind:** Test · **Platforms:** Android · **Priority:** Low
- **Found:** 2026-12-26, with B-304.
- **What happens:** `FreshInstallControllerOnDeviceTest` presses Down to go from "Choose a folder" to "Connect a server or share" and times out. The two stand side by side where there is room; Right reaches the second, seen on both tablet emulators at both sizes. An empty page's actions have been laid out so since `899b424bf` (2026-12-13).
- **Checked:** the layout is intended (one shared layout for empty pages, side by side where there is room), and a controller reaches and opens both buttons and comes back to them.
- **Fix:** the walk presses the direction the other button lies in. It passes on `Dev-Tablet` (emulator) at 2560 × 1600, 1920 × 1200 and, in the phone's layout, 1080 × 2400.
- **Status:** Fixed (test) · **Last updated:** 2026-12-26

### B-306: Settings, Downloads appears in parts and moves what is below

- **Kind:** Bug, minor · **Platforms:** all; seen in the UI tests on Windows · **Priority:** proposed Low
- **Found:** 2026-12-26, with B-304.
- **What happens:** each setting on the page reads for itself what is kept, and is drawn when it has. One that comes late moves those below it, by 150 dp where it was measured, so a click or a tap in the page's first moment can land where the row no longer is. The next one works, and what is chosen is saved. `DownloadsPagesUiTest.watchedCopiesAreOfferedOnlyWhenTheViewerAsksAndNothingGoesByDefault` fails now and then for this reason, with and without B-304's proposed fix.
- **Proposed:** one reading for the whole page, drawn together; or, for the test alone, waiting until the page has settled.
- **Fixed** (`0162645bf`, 2026-12-27, with [B-327](#b-327)): what is kept is read once for the page, which is drawn whole when it is there.
- **Test:** `SettingsPagesUiTest.downloadsSettingsAreThereAllAtOnceAndSayWhoseTheyAre` looks at every frame.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

### B-307: A test of a row pulled past its end fails now and then on a busy computer

- **Kind:** Test · **Platforms:** the UI tests on Windows · **Priority:** proposed Low
- **Found:** 2026-12-26, in the full UI run for Beta 5, with an emulator running beside it.
- **What happens:** `OverscrollTest.aRowPulledPastItsEndGivesAndSpringsBackWithoutSelectingAnything` said once that the row had not given ("it gave: 0.0 px"). Alone it then passed 6,955 times of 6,955 with the same code. It draws a row of its own and uses nothing of Reflux's focus.
- **Cause:** nothing of Reflux's. Whether motion is reduced is one switch for the whole process. A test before this one in the same process can leave it on, and with motion reduced a row rightly does not give. Which tests share a process changes from run to run, so it came and went. In both failed runs `MotionPiecesTest` was the last to finish before it. With the switch left on by hand the old test fails every time with the same words, and the corrected one passes.
- **Fix:** the test starts with motion not reduced. What it asks for is unchanged.
- **Runs of part 8 of the UI suite:** first run failed here, second run failed here, third run with the correction passed whole (582 tests).
- **Status:** Fixed (a test) · **Last updated:** 2026-12-26

### B-308: The Windows install command stops with an error while Setup goes on

- **Kind:** Fault, new in Beta 5 and never released · **Platforms:** Windows, the one-line command · **Priority:** proposed High
- **Found:** 2026-12-26, by `setup.ps1` in the first signed candidate of Beta 5 (Release run 51971415481, commit `67eec8f0`). That candidate was not used.
- **What happens:** now and then `irm …/install.ps1 | iex` ends with "The process cannot access the file … because it is being used by another process", though Setup goes on without a window, and the download stays in the temporary folder.
- **Cause:** the command reads Setup's report every 0.4 s, for the percentage. Setup writes each line with the file to itself, so a read in that moment is refused, and that ended the command. The other way round, a line Setup wrote while the command had the file was lost, "done" among them, and the command would have said that Setup did not finish.
- **Fix:** a refused read while Setup runs is passed over; what Setup said last is read once it has ended, again for up to 5 s. Setup tries a line again for up to 2 s.
- **Tests:** `WindowsInstallerScriptTest.theReportIsWrittenAndReadThoughTheOtherHasTheFile`; `setup.ps1`. With a stand-in that writes all the time (Windows 11, physical, PowerShell 5.1), the command before failed 8 times of 8, and the corrected one none of 8 with every line read.
- **Status:** Fixed · **Last updated:** 2026-12-26

### B-309: A test of many silent connections is refused by a busy Windows

- **Kind:** Test · **Platforms:** the desktop's tests on Windows · **Priority:** proposed Low
- **Found:** 2026-12-26, CI run 51971416571, `SingleInstanceTest.manyWhoSayNothingDoNotKeepALaunchOut`: `ConnectException` at the test's own `connect`.
- **Cause:** the test opens twelve connections at once, and Windows refuses one while as many wait as may. A launch of Reflux asks again; the test did not.
- **Fix:** the test's connection is asked for again, for up to 5 s. What it checks is unchanged.
- **Status:** Fixed (a test) · **Last updated:** 2026-12-26

<a id="b-310"></a>
### B-310: Android: a download pauses by itself and does not go on

- **Kind:** Functional bug · **Platforms:** Android phones and tablets · **Priority:** High
- **Found:** 2026-12-27, the developer, daily use ([item 34](roadmap/releases/BETA-6.md#the-backlog) of Beta 6). On a tablet, on the night of 2026-12-26 to 27, a film's download "repeatedly stopped after approximately 10 seconds". It no longer does it.
- **What the device still knew** (read the next afternoon, nothing on it changed): Reflux was in view and its process alive the whole time; the Wi-Fi stayed connected, validated and unmetered, and no VPN carried it; the film came at 4 to 7 MB a second in bursts of about ten seconds, each followed by a complete stop. A screenshot of the time shows "Download paused" with Reflux in view.
- **What that says:** not the network, not the process being ended, and not the retries running out (that would say "failed"). Without the viewer's Pause, only a stop of the transfer job by the system leads to "paused".
- **What it does not say:** why Android stopped the job. The system's job log for those minutes had been overwritten, and Reflux did not write down the reason. **The trigger is unknown.**
- **Cause of what the viewer met** (shown on the emulator by having Android stop the job): Reflux paused the copy whenever its job was stopped, also while it was in view and needed no job; it went on only when Android ran the job again, not when Reflux was opened; and it said only "Download paused". Two more, found in the code: five broken connections gave a copy up however far it had come between them; and a retry due out of sight tried to start work Android refuses there.
- **Fix:** in view, the copy goes on when the job is stopped, and a job is asked for again as Reflux is left. Out of sight it is paused for the system, and goes on when the job runs again or Reflux is opened. A viewer's pause stays a pause. The page and the notification say who paused it. A try that got at least 1 MB further begins the count of tries again. The retry's own job makes the copy itself. The reason Android gives is written to Reflux's log.
- **Tests:** `OfflineTest` (3 new), `DownloadNoticeTest`, `AfterStopTest`, `DownloadsPagesUiTest`; on the emulator `StoppedTransferOnDeviceTest` 3 of 3, and with the rule for "in view" taken out it fails in the state the tablet showed ([results](verification/VERIFICATION.md#beta-6-phase-1-2026-12-27)).
- **On a physical tablet** (Android 16, debug build, 2026-12-27): the same test, 3 of 3. It proves what Reflux does when the job is stopped, not that Android will not stop it.
- **A real download** of 9.96 GB on the same tablet finished in one go in about 10 minutes, in view and out of it. Android did not stop it.
- **Closed by the developer's decision, 2026-12-27.** It happened on one occasion and was not reproduced. The later download of 9.96 GB finished in view and out of it, with no stall, stop or restart. The developer considers it resolved and asks for no download overnight. **The exact cause was never conclusively established,** and closing it does not say what it was. If it happens again, the log now has the reason, and this entry is where to begin.
- **Status:** Closed by the developer's decision; the fix is verified automatically, on an emulator, and for the stop itself on a physical tablet · **Last updated:** 2026-12-27

<a id="b-311"></a>
### B-311: Settings: Left does not step an adjustable setting, it leaves the page

- **Kind:** Functional bug · **Platforms:** All, with a keyboard, a remote or a controller · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([item 23](roadmap/releases/BETA-6.md#the-backlog) of Beta 6).
- **Cause:** every key and button reaches Reflux's own focus movement before the control that has focus. Left goes to the navigation, and the row's own handling of Left and Right is never asked.
- **Fix** (`a63bea88e`): a control with steps has Left and Right to itself, asked before focus moves; the row's own key handler, which could never run, is gone. At the first and last step it stays where it is, so that a held Left does not end in the navigation. Up, Down, Back and Y leave it as before. It holds for every row of this kind: Interface size, Menu sounds volume, Update channel.
- **Tests:** `StepControlsTest`, by keyboard, controller and a television's remote; all three fail without the change ([results](verification/VERIFICATION.md#beta-6-phase-1-2026-12-27)).
- **Not seen on a device:** a Fire TV, a Google TV, a controller in the hand.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

<a id="b-312"></a>
### B-312: Home arrangement: the menu of a low row is cut off at the window's edge

- **Kind:** UI bug · **Platforms:** Desktop, large tablets · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([item 45](roadmap/releases/BETA-6.md#the-backlog) of Beta 6).
- **Seen:** at 1920 × 1200, on "Collections" near the bottom, "Hide from Home" shows only its top edge.
- **Cause:** the menu always opens beneath its row, with whatever height is left there, and its content does not scroll.
- **Fix** (`8117c53b4`): every menu of this frame opens beneath its row, over it where there is no room beneath, and inside the window where neither side has enough; it scrolls then. The menus of a season and an episode, which had the same frame and no scrolling either, have both.
- **Tests:** `MenuRoomTest` (window heights 200 to 2160), `HomeEditorUiTest.everyRowsMenuIsWholeInsideTheWindowWhereverTheRowIs` at 1920 × 1200, 1280 × 720 and 1000 × 480; the pictures were looked at.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

<a id="b-313"></a>
### B-313: Sidebar: a pin that was taken off leaves its highlight behind

- **Kind:** UI bug · **Platforms:** All with a sidebar or a rail · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([item 1](roadmap/releases/BETA-6.md#the-backlog) of Beta 6).
- **Cause:** the navigation remembers where each destination was drawn and never forgets one that has gone, so the mark can still be drawn there.
- **Fix** (`3cab8d9a3`): a destination that leaves the navigation takes its place along. The bar along a phone's bottom had the same fault and has the same fix.
- **Tests:** `SelectionTrackTest`; it fails without the change.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

<a id="b-314"></a>
### B-314: Taking off the pin of the library that is open leaves the viewer on it

- **Kind:** Functional bug · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([item 2](roadmap/releases/BETA-6.md#the-backlog) of Beta 6).
- **Decided** (the developer, 2026-12-27): go to Home. Undo puts the pin back where it was and stays on Home. Focus is somewhere visible.
- **Fix** (`3cab8d9a3`): as decided. Focus arrives on Home as it does from the navigation; Undo stays X's, Menu's and Ctrl+Z's while the notice is up. Unpinning another library, or one that was opened from Sources, leaves the viewer where they are. So does unpinning from a title's page inside that library.
- **Tests:** `PinsUiTest.unpinningTheLibraryThatIsOpenGoesHomeAndUndoStaysThere` (window and television), `unpinningAnotherLibraryLeavesTheViewerWhereTheyAre`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

<a id="b-315"></a>
### B-315: Home arrangement: "Hide from Home" and "Not on Home" read as two different things

- **Kind:** Wording · **Platforms:** All · **Priority:** Low
- **Found:** 2026-12-27, the developer, daily use ([item 46](roadmap/releases/BETA-6.md#the-backlog) of Beta 6).
- **Decided** (the developer, 2026-12-27): rows can already be taken off and put back, so only the words change.
- **Fix** (`8117c53b4`): "Remove from Home" for every row, with "Nothing is deleted" and where it can be had back. It was "Hide from Home" for Reflux's own rows and "Take off Home" for added ones. What it does is unchanged: only the arrangement of this profile.
- **Tests:** `HomeEditorUiTest`, `HomeChoicesTest`, `KeyboardTasksTest`.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

<a id="b-316"></a>
### B-316: Player: a controller's Up and Down do not change the volume

- **Kind:** Functional bug · **Platforms:** All with a controller · **Priority:** High
- **Found:** 2026-12-27, the developer, daily use ([item 49](roadmap/releases/BETA-6.md#the-backlog) of Beta 6). Down opens the player's options.
- **Cause:** not an accident of focus. The player gives a controller the same map as a television's remote (B-132): Down opens the options, Up takes an offered skip.
- **Asked for:** Left and Right (cross or left stick) seek; Up and Down change the volume; Y and the Menu button open the options; X does nothing. The right stick's Up and Down stay free for the brightness planned for 1.1.
- **To settle before it is built:** X takes an offered skip of an intro today, and Up does too. With both gone a controller needs another way to it. A remote has no Y, so it keeps its map.
- **Decided, 2026-12-27, the developer:** X keeps taking a skip while one is offered.
- **Done** (`f3b88c265`): with a controller, Up and Down on the D-pad and the left stick are the volume, on every device; Y and Menu open the options; X takes an offered skip and does nothing otherwise. A remote keeps its map. In a list and during the scenes nothing changed. Where the volume cannot be changed from here (a stick on HDMI) Up and Down do nothing. The offer to skip no longer shows an arrow up to a controller. Android shows the level too, as the system shows none for this.
- **This replaces [B-132](#b-132)'s rule for controllers,** which gave them the remote's map.
- **Tests:** `PlaybackSessionTest`, for every kind of controller, on a desktop and on a device with its own volume: both ends, held, muted, lists, scenes, the skip; a remote after a controller; a fixed volume; a keyboard. `VolumeUiTest` and `PlayerFeedbackTest`: with the controls hidden and shown.
- **Kept free:** the right stick's Up and Down, for the brightness planned for 1.1.
- **Status:** Implemented; automated, not yet tried with a controller in the hand · **Last updated:** 2026-12-27

<a id="b-317"></a>
### B-317: Desktop player: the volume shown over a bare picture does not look like Android's

- **Kind:** UI · **Platforms:** Desktop · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([item 48](roadmap/releases/BETA-6.md#the-backlog) of Beta 6).
- **Found so far:** both are in the shared player (`VolumeOverlay.kt`); Android's upright bar can be used as it is. The bar in the player's controls stays.
- **Done** (`f3b88c265`): one bar for every device, upright at the right, for the keys, the wheel and a controller. The small level at the bottom right is gone. It stays about a second after the last change, brings no controls up, and moves up where the viewer has raised the subtitles.
- **Tests:** `VolumeUiTest`, in windowed and fullscreen sizes from 960 × 600 to 2560 × 1440: its place, its size, clear of the subtitles and of the offer to skip, going away, nothing drawn behind it. The pictures were looked at.
- **Status:** Implemented; automated, not yet seen on a physical screen · **Last updated:** 2026-12-27

<a id="b-318"></a>
### B-318: A download paused right after a tap on Download goes on by itself

- **Kind:** Bug, downloads · **Platforms:** All · **Priority:** Low
- **Found:** 2026-12-27, `OneTapDownloadTest.aTapOnAPausedCopyContinuesIt` failed once in a full run. Older than Beta 6.
- **Cause:** a tap on Download queued the new copy and only then picked up what had been paused before. A pause made between the two counted as one from before, and was undone.
- **Fix** (`53ebe9fe7`): what was stopped is picked up first, then the new copy is queued.
- **Evidence:** with the moment between the two made 300 ms long, the paused copy was downloading again 600 ms later; with the new order and the same delay it stayed paused. Both changes for the trial were taken out again, so no test holds the order by itself: the one above meets it only by chance.
- **Not the cause of [B-310](#b-310):** the moment is a few milliseconds long, right after the tap.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

<a id="b-319"></a>
### B-319: The ring round the Downloads icon is out of line, and the icon hardly says that something is downloading

- **Kind:** UI · **Platforms:** Desktop, tablets, televisions; the icon on all · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([items 36 and 37](roadmap/releases/BETA-6.md#phase-2-downloads) of Beta 6).
- **Cause:** the ring is larger than the icon and took room of its own, so the icon's box grew with it. The icon then sat in the box's corner instead of the ring's middle, and the name beside it moved.
- **Fix** (`9323630c8`, `c79a05786`): the sign is laid over the icon and takes no room, so neither the icon nor the names beside it move. While something downloads the icon is an arrow inside its ring; a copy on the device is a filled disc with the arrow cut out of it; to carry on with a paused one is a bar and a triangle. The same signs are used in the navigation, on a title's page, in Media Quick View and beside episodes.
- **Tests:** `DownloadsPagesUiTest.theRingIsRoundTheIconAndMovesNothing`: sidebar and rail, full and shrunk, desktop, wide window and tablet.
- **Status:** Implemented; automated, and seen on a physical tablet by the developer · **Last updated:** 2026-12-27

<a id="b-320"></a>
### B-320: An active download does not say how long it will take

- **Kind:** Improvement · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer ([item 35](roadmap/releases/BETA-6.md#phase-2-downloads) of Beta 6).
- **Done** (`96930254b`, `90a51d7ea`): "About 5 min left", from how much arrived in the last 45 seconds, so it follows a connection that changes. Nothing is said until ten seconds and three measurements are in, when the size isn't known, or once nothing has arrived for 20 seconds. It is kept in memory only. It is on the Downloads page, on a title's page and in its sheet, for one copy; several episodes at once have none.
- **Tests:** `TransferPaceTest`; `DownloadStatesUiTest`, against a server that sends slowly and then stands still.
- **Status:** Implemented; automated, and seen on a physical tablet by the developer (8 minutes said, 7.7 measured) · **Last updated:** 2026-12-27

<a id="b-321"></a>
### B-321: Downloads: "Keep what you're watching" stands out too much, and choosing copies loses the page's look

- **Kind:** UI · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([items 38 and 39](roadmap/releases/BETA-6.md#phase-2-downloads) of Beta 6).
- **Done** (`90a51d7ea`): it is a quiet button beside the page's settings, and its icon alone on a phone held upright, where the page's buttons are beneath its name. While copies are being chosen, the page's own lines stay, with posters, and a box is at the left of each, all in one column. What Select, Share, Export and Remove do is unchanged. There is no bulk import in Reflux.
- **Tests:** `DownloadStatesUiTest`; `DownloadTransferUiTest` and `DownloadsCriteriaTest` as before.
- **Status:** Implemented; automated · **Last updated:** 2026-12-27

<a id="b-322"></a>
### B-322: Removing a copy on a title's page deletes it for the other profiles that keep it

- **Kind:** Bug, downloads · **Platforms:** All · **Priority:** High
- **Found:** 2026-12-27, reading the code for [B-323](#b-323). Older than Beta 6.
- **Cause:** the sheet deleted the copy itself. The Downloads page takes it from this profile only, and the file goes once nobody keeps it.
- **Fix** (`90a51d7ea`): the sheet does what the page does, and says who else keeps it. A copy that only another profile keeps can be kept too, not removed. A guest changes nothing.
- **Tests:** `DownloadStatesUiTest`, with a copy two profiles keep.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-27

<a id="b-323"></a>
### B-323: A title's page does not tell a downloaded title apart, and its "Watch offline" panel confuses

- **Kind:** UI · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([item 40](roadmap/releases/BETA-6.md#phase-2-downloads) of Beta 6).
- **Done** (`90a51d7ea`): the button has a sign and a name for each state: Download, Downloading, Download paused, Download didn't finish, Downloaded. One that did not finish says why beneath the buttons. The panel at the top right is gone. What can be done opens at the button on a desktop and a large tablet, from the bottom on a phone, and at the side otherwise. Its heading is the state: "On this device" offers Play from this device and Remove from this device, which asks first; a copy on its way offers Pause and Cancel; one that stopped offers Try again.
- **Found while checking:** a notice lay over the panel's buttons at large sizes. With the panel open, notices are at the top and beside it.
- **Tests:** `DownloadStatesUiTest`, each state at six sizes; `OfflineUiTest`, `OneTapDownloadTest`, `PhonePagesTest`, `QuickViewFocusTest`, `AccessibilityTest`.
- **Status:** Implemented; automated · **Last updated:** 2026-12-27

<a id="b-324"></a>
### B-324: Sources: a card that does not light as one, buttons without an order, and addresses that are hard to read

- **Kind:** UI · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer, daily use ([items 13, 14, 15, 17 and 18](roadmap/releases/BETA-6.md#phase-3-sources-and-settings) of Beta 6).
- **Done** (`9377be1a5`): the pointer anywhere on the head of a card lights all of it, the switch and Refresh included; each still does only its own. Open is the first action, the others are quiet, and Remove is told apart by its color. Where a sign-in has ended, Sign in again comes first. Remove asks in a window that names the source and starts on Keep; Back, a click outside and Keep all keep it, and focus is on Remove again ([B-289](#b-289-on-the-fire-tv-asking-to-remove-a-source-leaves-the-focus-on-add-media) holds). An address is one line, with the one in use marked and a small button to take it out, which asks first.
- **Icons:** a folder on this device and storage on the web have icons of their own, and an address shows whether it is at home. While a source is read, an arc turns round its mark, drawn only then. **Product logos** (Jellyfin, Plex) were looked into and are not used: they are their owners' marks, and Reflux shows no one's logo without leave.
- **Tests:** `SourceCardUiTest`, `SourcesUiTest`, `SourcesInlineAndBrandHomeTest`, `PointerTest`, `DirectionalInputTest`; six sizes, also at larger text.
- **Status:** Implemented; automated · **Last updated:** 2026-12-27

<a id="b-325"></a>
### B-325: A server's other address needs a whole new sign-in

- **Kind:** Feature · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer ([item 16](roadmap/releases/BETA-6.md#phase-3-sources-and-settings) of Beta 6).
- **Done** (`f2e3a7a9d`, `9377be1a5`), for Jellyfin: "Add another address" on the source's card asks for the address alone.
- **How the server is told.** Its id proves nothing, because every server tells it to anyone. So Reflux asks the signed-in server, at an address already in use, to begin a Quick Connect, which makes up a secret and a code. The new address must know the code that belongs to the secret. The Quick Connect is never approved, so the secret lets nobody in. Until the answer is right the new address is sent no token, no account and no device. A redirect is not followed: the address it leads to is offered instead.
- **Where it cannot be told** (Quick Connect is off, or the known address does not answer) Reflux says so and asks for the sign-in there. Another account or server is then not taken in, and that session is ended. An address that is not the server gets no such offer.
- **Limitation:** a server in between that passes everything on, as a reverse proxy does, cannot be told from the server. It is trusted by whoever types its address, as it is when signing in there.
- **Not for** Plex, SMB and WebDAV: a source of these has one address.
- **Tests:** `JellyfinAddressProofTest`, `SourceConnectionsTest`, `SourceCardUiTest`. `JellyfinAddressLiveTest` against a real Jellyfin 10.10.7 in a container: added through a relay with the sign-in it had; a copy of the server's public page refused; neither was sent the token to find out.
- **Status:** Implemented; automated, and against a real server in a container. Not tried over the internet · **Last updated:** 2026-12-27

<a id="b-326"></a>
### B-326: A redirect to another server took the Plex sign-in with it

- **Kind:** Security · **Platforms:** All · **Priority:** High
- **Found:** 2026-12-27, while building [B-325](#b-325). Nobody reported it, and no case of it is known.
- **What happened:** Java follows a redirect with the headers of the request. The version Reflux ships leaves out `Authorization` when the server changes, but not a header it does not know, such as `X-Plex-Token` (shown on this computer with JDK 21.0.12.1 and 25.0.5.1). A server that redirects elsewhere could so hand a sign-in to a third one.
- **Fixed** (`e8ebe5ca9`): Reflux follows redirects itself and leaves every sign-in behind when the server changes. The same host going from HTTP to HTTPS keeps it.
- **Downloads** (`71abd9f60`) follow the same rule.
- **The player** (`PlayerAddresses`, 2026-12-28). libmpv and Android's player follow redirects by themselves and send the file's headers along; a test with the real libmpv shows it. Reflux now asks first where an address with a sign-in leads. A server that answers itself is played as before. One that sends on to another server is streamed through Reflux's loopback server, which leaves the sign-in behind and begins each request at the server's own address, so a jump and a long pause work and an address that expires is asked for again. Subtitles beside the film always go that way, and the reading of a file's tracks uses the same addresses. A server that does not answer is given to the player without the sign-in.
- **Limits:** a conversion's playlist (HLS) that lies elsewhere is opened there without the sign-in, and one whose server sends only its *parts* elsewhere still hands the sign-in on: Reflux does not read playlists. No Plex or Jellyfin server is known to do either. A redirect that begins only after the first question is not seen until the next play.
- **Tests:** `RedirectsTest`, `JdkHttpFetcherTest`, `HttpDownloadTransportTest`, `PlayerAddressesTest` (11), `MpvEngineTest.aServerThatSendsOnElsewhereKeepsItsSignIn` (the real libmpv: play, jump, probe), `SignInStaysWithItsServerOnDeviceTest` (Android's player: play, jump, subtitle, probe; on the phone emulator). Direct play, remux, conversion and transcode against a real Jellyfin server as before.
- **Status:** Fixed; automated and verified on emulator. Not tried with a real Plex server that redirects: none is available · **Last updated:** 2026-12-28

<a id="b-327"></a>
### B-327: Settings: the pages behind the categories are hard to read

- **Kind:** UI · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer ([items 19 to 22, 24, 27, 28 and 29](roadmap/releases/BETA-6.md#phase-3-sources-and-settings) of Beta 6).
- **Done** (`0162645bf`): settings that belong together stand on one card. A row that leads somewhere looks like the rows of Settings' first page. Over each part a mark and a sentence say whose it is, and for Downloads what that means: what a profile wants kept, against files and storage that everybody shares. Poster size, cards and captions are chosen from pictures; all three ways of a caption are kept. What happens to a watched copy is drawn beside each choice.
- **Sound for a receiver** says before it is opened that it is not in use and that this is right for most people. Opened, it begins with the question that decides it.
- **Words:** "Storage for automatic downloads" instead of "Room for what Reflux keeps by itself", and "Storage used" instead of "Where the room went".
- **Tests:** `SettingsPagesUiTest`, `SettingsTest`, `SettingsArrivalFocusTest`, `UtilityNavigationTest`.
- **Status:** Implemented; automated · **Last updated:** 2026-12-27

<a id="b-328"></a>
### B-328: Settings: a language is chosen from a long list that looks like a way elsewhere

- **Kind:** UI · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer ([item 26](roadmap/releases/BETA-6.md#phase-3-sources-and-settings) of Beta 6).
- **Done** (`0162645bf`): the languages of the sound and of the subtitles each have a page. It shows those chosen in their order, which can be changed, and every language by name. Up to three can be chosen; before it was two. What is stored is as it was.
- **Tests:** `SettingsPagesUiTest`, by pointer and by remote.
- **Status:** Implemented; automated · **Last updated:** 2026-12-27

<a id="b-329"></a>
### B-329: Settings: an entry that only leads to Sources, Steam under About, and About a step too far in

- **Kind:** UI · **Platforms:** All; Steam on Linux · **Priority:** Low
- **Found:** 2026-12-27, the developer ([items 30, 31 and 32](roadmap/releases/BETA-6.md#phase-3-sources-and-settings) of Beta 6).
- **Done** (`0162645bf`): Settings has no Sources category; searching for it still leads to Sources. Its two other settings, the sources guests see and the sources each profile sees, are under Privacy with the other choices about people, and Sources has a way there. "Add Reflux to Steam" is under Integrations, which is shown only where there is a Steam to add it to. Nothing else in Settings is an integration. About shows Reflux itself at once: version, updates, help, privacy, then licenses and credits.
- **Tests:** `SettingsPagesUiTest`, `SteamSettingsTest`, `AboutUiTest`, `UpdatesUiTest`, `UtilityNavigationTest`.
- **Status:** Implemented; automated · **Last updated:** 2026-12-27

<a id="b-330"></a>
### B-330: Home's hero: the arrow through the suggestions lies on "Details"

- **Kind:** Bug, layout · **Platforms:** Televisions, tablets and small windows at a larger interface size · **Priority:** Medium
- **Found:** 2026-12-28, on a Fire TV Stick 4K (physical) with Interface size at 125 %, in the debug build of Beta 6 and with the same code in Beta 5.
- **Cause:** the row of dots stood at the bottom right by itself and knew nothing of the buttons at the left. At 125 % and 150 % the two are wider than the page.
- **Fix:** the row keeps clear of the buttons, whatever their width. Where the dots do not fit in what is left, a count ("3 / 10") takes their place, as on a phone.
- **Tests:** `HeroControlsFitTest`: a television, a desktop, a tablet and a small window at every interface size.
- **Seen fixed** on the Fire TV Stick 4K (physical) at 125 %.
- **Status:** Fixed (seen on a physical Fire TV) · **Last updated:** 2026-12-28

<a id="b-331"></a>
### B-331: Pinned libraries: the control apart from the others, a tall notice, a square under the pointer, a bare menu

- **Kind:** UI · **Platforms:** All · **Priority:** Low to medium
- **Found:** 2026-12-27, the developer (items 3, 4, 5, 6 and 10 of [Beta 6](roadmap/releases/BETA-6.md#the-sidebar-and-whats-new)).
- **Done:**
  - Pin is on the library's line of controls, first, before sort and view. A page with nothing in it keeps it in its heading.
  - A notice with an action is 48 dp tall, as one without. It was as tall as a television's focus ring needs on every device.
  - The button for a pinned library's menu is round, and the name gives it room. A square lit there before.
  - The menu says what it is for: the library's icon, its name and where it is, then the order, then taking it off, with lines between and an icon for each.
  - In Downloads, Browse movies and Browse shows have one style.
- **Tests:** `SidebarPolishTest`, `PinsUiTest`. Pictures looked at.
- **Status:** Implemented; automated · **Last updated:** 2026-12-28

<a id="b-332"></a>
### B-332: The sidebar: large text on a television, entries over Reflux's name, the open page's mark over long names

- **Kind:** UI · **Platforms:** Televisions and tablets · **Priority:** Medium
- **Found:** 2026-12-27, the developer, on a Fire TV and a tablet (items 41, 42 and 43 of [Beta 6](roadmap/releases/BETA-6.md#the-sidebar-and-whats-new)).
- **Cause:** a television's rows were 44 dp with text of 16 sp, so nine destinations already scrolled. The list scrolled to the very edge beneath the name. The mark stood at the pill's edge, where "Collections" and "Downloads" begin.
- **Done:** a television's rows are 38 dp and 4 dp apart, the text 14.5 sp (14 sp on a computer). Twelve destinations are reached with little scrolling, and what scrolls fades out beneath the name. On a tablet's rail the mark stands beside the icon, not beside the name.
- **Why not smaller:** at 1080p 14.5 sp is 29 px high in its em, a little above the text of the rows beside it. Interface size still makes all of it larger.
- **Tests:** `SidebarPolishTest`; `PinsUiTest` now asks for a target of 36 dp there, not 44: a remote does not aim, and the ring and the row's light show the place.
- **Status:** Implemented; automated, to be looked at on the television and the tablet · **Last updated:** 2026-12-28

<a id="b-333"></a>
### B-333: What's New is a line on Home that a remote has to look for

- **Kind:** UI · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-27, the developer (items 11 and 12 of [Beta 6](roadmap/releases/BETA-6.md#the-sidebar-and-whats-new)). While it was built: on Android the notes were never in the package, so it had nothing to show.
- **Done:** after an update a notice on Home says so for ten seconds and offers "See what's new". With a remote or a controller it has focus while it is there; it waits for any other notice first and is said once. What changed opens in a window over the page, with the address of every version's notes, and Back returns to where the viewer was. Settings still offers it. The line on Home stays for an update that is waiting, not for one that is done.
- **Not done, on purpose:** a permanent shortcut (decided on 2026-12-27).
- **Tests:** `UpdatedNoticeUiTest`, `ReturnPlaceTest`. Pictures of a desktop, a phone and a television looked at.
- **Status:** Implemented; automated, an update on a device not yet seen · **Last updated:** 2026-12-28

<a id="b-334"></a>
### B-334: Downloads: the page's name breaks into "Download" and "s"

- **Kind:** Bug, layout · **Platforms:** Televisions with a wide font or a larger interface size; Linux · **Priority:** Low
- **Found:** 2026-12-28 by hosted CI on Linux, whose font is wider, on the first push of the Downloads work.
- **Cause:** the words "Keep what you're watching" beside the name left it too little room.
- **Fix:** where the name does not fit on one line, that button is its icon alone, as on a phone.
- **Tests:** `DownloadStatesUiTest`, on Windows and with the hosted font on Linux.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-28

<a id="b-335"></a>
### B-335: On a computer every read of the library opened the database anew

- **Kind:** Performance · **Platforms:** Windows, Linux (Android keeps its connections) · **Priority:** Medium
- **Found:** 2026-12-28, while the time Home takes was measured.
- **Cause:** a connection was held only while it was used. Opening one makes SQLite read the whole schema, about a millisecond, and a page is made of hundreds of reads.
- **Fix:** up to four connections are kept for the next read, until nothing has used the library for a quarter of a second; then its files are settled and let go of, as before. One whose transaction did not end as it should is closed and never used again.
- **What the fix brought up:** with reads that fast, a writer among several that never paused could wait 16 s, because SQLite does not queue them; one write in 555,000 gave up. Writers of one Reflux now take turns in the order they asked. SQLite's own waiting stays, for another process.
- **Measured** (`SearchPerformanceTest`, Windows 11, physical; 1,000 films and 200 shows, 11,000 files; medians of 25), before → after:

  | What | Before | After |
  | --- | --- | --- |
  | Home, every row and the hero | 198 ms | 87 ms |
  | Search by the start of a title | 17 ms | 1 ms |
  | Search by a person's surname | 148 ms | 60 ms |
  | Movies | 34 ms | 7 ms |
  | Shows | 112 ms | 48 ms |
  | A source's page | 213 ms | 114 ms |
  | Nine writers and readers at once: the longest wait | 2,512 ms | 55 to 64 ms |

- **Tests:** `LibraryDriverTest` (7), `LibraryConcurrencyTest`, and all of `:library` and `:desktop:engine`.
- **Status:** Fixed (automated, measured) · **Last updated:** 2026-12-28

<a id="b-336"></a>
### B-336: The tests left tens of thousands of folders in the system's temporary folder

- **Kind:** Bug, tests only · **Platforms:** development machines · **Priority:** Low
- **Found:** 2026-12-28: 33,952 folders, 15 GB, nearly all from two days of test runs.
- **Fix:** every test task has a temporary folder of its own in its build directory, emptied before and after it runs. Tests that opened a database could not delete their folder on Windows, or did not try.
- **Checked:** the number in the system's folder stayed the same over the runs that followed.
- **Status:** Fixed · **Last updated:** 2026-12-28

<a id="b-337"></a>
### B-337: Downloads: focus leaves a download that starts or finishes

- **Kind:** Bug, focus · **Platforms:** wherever focus is shown: televisions, controllers, keyboards · **Priority:** Medium
- **Found:** 2026-12-28 by `DownloadsCriteriaTest`, once the library was faster ([B-335](#b-335)): until then the test looked before the copy had started.
- **Cause, two:** a copy that starts or finishes goes to another part of the page, where its line is made anew, and focus was not taken along. And a line that is made anew took focus "back" if it had been the last line with focus, wherever the viewer had gone since; that rule was for every page that can be come back to.
- **Fix:** the line takes focus along, to the same button; to the line itself once the copy is finished, whose buttons are others. Where the viewer has not moved, the page keeps showing what is being made. On every page, nothing is come back to after the viewer has moved focus there.
- **Tests:** `DownloadsCriteriaTest` follows one download from waiting to finished; the whole UI suite.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-28

<a id="b-338"></a>
### B-338: Home can show the same title in several rows (item 47)

- **Kind:** Improvement · **Platforms:** All · **Priority:** Low
- **Asked for:** 2026-12-27, the developer (item 47 of [Beta 6](roadmap/releases/BETA-6.md#the-backlog)).
- **Done:** "Show each title once" in Settings, Appearance, Home; off by default, kept for each profile. A film or show is left out of a row when a row above it has it, in the order the profile put them.
- **Rules:** works are told apart by their identity in the library, never by name, so two films of one name are two films, and copies from several sources are one. An episode counts as its show. Continue Watching, New Episodes and collections stay whole and count for the rows after them. Each other row is read four times as far as it is shown, so it is still full; one with nothing of its own left goes, since all of it is above.
- **Not touched:** favorites, collections and the library itself. Nothing more is read from the database.
- **Tests:** `HomeRowsChosenTest` (on, off, another order, the same each time), `HomeEditorUiTest`.
- **Status:** Implemented (automated) · **Last updated:** 2026-12-28

<a id="b-339"></a>
### B-339: Back from a title to Search lands in the search field, at the top of the results

- **Kind:** Bug, focus · **Platforms:** All (seen on a Fire TV Stick 4K, **physical**) · **Priority:** Medium
- **Found:** 2026-12-28, in a walk with remote keys.
- **Cause:** Search always began in its field and searched again, so nothing it could come back to was there yet. On a phone the keyboard came up with it.
- **Fix:** what was found is kept with what was asked and by whom, for the way back only. Search is then as it was left: the results where they stood, and focus on the title.
- **Tests:** `ReturnPlaceTest.searchIsComeBackToOnTheTitleThatWasOpened`, by a remote on a television and by keys at a desk.
- **Seen on the device (2026-12-28, the same Fire TV, physical):** the third row of a search's results, a title opened, Back: focus on the same poster in the same place.
- **Status:** Verified (Fire TV, physical; automated elsewhere) · **Last updated:** 2026-12-28

<a id="b-340"></a>
### B-340: Posters are read again each time a page is come back to

- **Kind:** Bug, performance · **Platforms:** All, worst on a Fire TV · **Priority:** High
- **Reported:** 2026-12-28, the developer: posters on Movies are blank and load again on coming back.
- **Measured before** (Fire TV Stick 4K, **physical**, 189 films): one walk through Movies read 221 pictures, 114 of them a second time.
- **Cause:** pictures kept in memory were few and counted, not weighed; the same picture was read once for each card that asked; and the work for cards already scrolled past stood before that for the cards in view.
- **Fix:** one memory of pictures for every platform (`ArtworkMemory`). What was used longest ago goes first once a budget in bytes is full. A picture asked for twice is read once. What is on the screen comes before what is only expected, and what nobody waits for any more is not begun. A row makes its next four posters ready. Android keeps the pictures in graphics memory and lets go of them when the system is short of it.
- **Tests:** `ArtworkMemoryTest`; `verifySharedSources`.
- **Measured after,** same device, library and script, frames late:

| Fire TV Stick 4K | Before (`fdb33a11b`) | After |
| --- | --- | --- |
| Movies, down for the first time | 48.3 % | 8.6 % |
| Movies, down again | 25.6 % | 5.7 % |
| Memory after Movies | 301 MB | 154 MB |
| Memory after Home | 240 MB | 127 MB |

  "After" also has [B-342](#b-342)'s smaller standard size, with more cards on the screen.

- **Tried and not kept:** preparing whole rows ahead of the screen. It made Home worse (66 % late at first, from 28 %) and Movies no better for certain.
- **Limit:** a burst of twelve presses in half a second still loses most frames on the stick (90 % late before; 48 and 93 % in two runs since).
- **Status:** Fixed, measured on the Fire TV; phone and tablet scroll with 0 to 0.1 % late frames (**physical**) · **Last updated:** 2026-12-28

<a id="b-341"></a>
### B-341: Home stutters when scrolled down on a Fire TV

- **Kind:** Performance · **Platforms:** Fire TV Stick 4K (**physical**) · **Priority:** High
- **Reported:** 2026-12-28, the developer.
- **Before and after** ([B-340](#b-340)'s pictures, and [B-342](#b-342)'s size), frames late: first time down 33.7 % (27.5 % in another run) and 31.6 %, with the slowest hundredth at 200 ms and now 81 ms; up 18.3 and 5.3 %; down again 13.1 and 9.0 %; up again 11.8 and 5.6 %. Along a row 0 to 0.9 % in both.
- **What is left:** the first way down. In a profile of it, before Android had compiled the build, 39 % of the processor's time was Android compiling Reflux's code. A row is put together the first time it is seen.
- **Status:** Better, not solved for the first way down · **Last updated:** 2026-12-28

<a id="b-342"></a>
### B-342: Television: what was 90 % is the new 100 %, and there are smaller sizes

- **Kind:** Improvement · **Platforms:** Android TV, Google TV, Fire TV · **Priority:** Medium
- **Asked for:** 2026-12-28, the developer.
- **Done:** on a television 100 % is drawn as 90 % was. The sizes are 70, 80, 90, 100, 110, 125, 140 and 165 %. A choice made before keeps its look: 90 becomes 100, 110 becomes 125, 125 becomes 140, 150 becomes 165; 100, or none, takes the new size. The old value stays stored. Other devices are as they were.
- **Why 70 is the smallest:** looked at on a 1080p Fire TV, nine films stand across, nothing is cut off, and the small lines under the titles can still be read in a screenshot. Smaller was not tried.
- **Found with it, two:** after a change of Interface size, on any device, columns and margins stayed those of the size before until Reflux was started again; the layout read the window by the old scale. And the smaller a television's interface was, the closer the sidebar came to the edge that some screens cut off: the margin at the top and the foot is now 5 % of the screen at every size, as it was at the sides.
- **Tests:** `HomeChoicesTest` (the sizes carried over; columns at once), `ProfileBoundaryTest` (the safe area at 70 to 100 %), `HeroControlsFitTest`, `FocusRoomTest`.
- **Seen:** Home, Movies and Settings at 100 and 70 %, Settings at 90 and 80 % (Fire TV, **physical**).
- **Status:** Implemented; automated, and seen on the Fire TV. Not yet judged from a seat · **Last updated:** 2026-12-28

<a id="b-343"></a>
### B-343: Collections: no button over Movies and Shows, and a switch for its page

- **Kind:** Improvement, navigation · **Platforms:** All · **Priority:** Medium
- **Asked for:** 2026-12-28, the developer, with a picture of Movies on a phone.
- **Done:** the row of places across the top of Movies, Shows and the pages like them is gone everywhere. "Collections page" in Settings, Appearance, Navigation puts the page in the navigation or takes it out; Settings' search finds it. On a phone it has a place in the bar, or in Profile under "More". Turned off, nothing is deleted, and Home's collection rows and a film's page still lead to collections.
- **The bar's order** (the developer, the same day): Home, Movies, Shows, then Collections or the pinned place, then Search. The rail of a phone on its side has the same order.
- **Tests:** `NavigationChoicesTest`, `PinsUiTest`.
- **Status:** Implemented; automated, and seen on the phone, the tablet and the Fire TV (**physical**) · **Last updated:** 2026-12-28

<a id="b-344"></a>
### B-344: Settings and library pages, made for the device they are on

- **Kind:** Improvement · **Platforms:** All · **Priority:** Medium
- **Asked for:** 2026-12-28, the developer.
- **Done:**
  - The drawings of poster size and cards show as many columns as this device really has, and are taller on an upright phone. The tick stands on the picture, so the names stay in the middle.
  - "None" for captions says what it does here: "None" for a finger, "When pointed at" with a mouse, "When selected" with a remote.
  - A phone on its side starts pages at the top, has Settings' categories two abreast, and has sort and filter beside the heading.
  - On an upright phone the library's controls stand under the first letter of the heading, without an empty band beneath them.
  - What scrolls under the Back button is faded. A source hidden from guests no longer says that it is shown.
- **Looked at and left:** a tablet's Settings stay one column of readable width.
- **Tests:** `SettingsOnAHandTest` walks every page of Settings by touch at five sizes and fails on a target under 44 dp; `LibraryLookTest`.
- **Seen:** phone and tablet, upright and on their side: Home, Movies, Settings, Appearance; Navigation on the phone (**physical**).
- **Status:** Implemented; automated, and seen on the devices named · **Last updated:** 2026-12-28

<a id="b-345"></a>
### B-345: Menu sounds go on after the movement has stopped

- **Kind:** Bug, sound · **Platforms:** Fire TV above all · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Not a queue in Reflux:** only the newest tick waits, for 40 ms at most.
- **Cause:** the stick's own way to the loudspeaker is 177 to 208 ms long (read from its audio system; it has no fast way). A tick was started every 90 ms while moving, so two were still on that way when the movement stopped.
- **Fix:** ticks that follow each other closely are at least 200 ms apart, so at most one is on its way. Single presses are heard as before. Android is asked for its short way to the loudspeaker; a phone has one, this stick has not.
- **Tests:** `MenuSoundsTest.ticksDoNotTrailBehindMovesThatStopped` at six speeds.
- **Measured** (Fire TV, **physical**, the starts of sounds in the system's log): 14 slow presses, 14 ticks; 24 presses in a burst, one or two; none started after the last press.
- **Limit:** the delay of the stick itself, about 0.2 s from press to sound, is out of Reflux's reach. What is heard was not recorded, only what was started.
- **Status:** Fixed; automated and measured on the Fire TV · **Last updated:** 2026-12-28

<a id="b-346"></a>
### B-346: Cards, Captions and Open on could be chosen and did nothing

- **Kind:** Bug · **Platforms:** All · **Priority:** Medium
- **Found:** 2026-12-28, while the drawings in Settings were checked against what they stand for. Known in the criteria since Beta 4 (AC-PERS-01-1, "kept but not applied"), and offered in Settings all the same.
- **Fix:** library pages and Home's posters follow the three choices. Each poster size is a different number of columns on every window; on a phone two of them were the same. Reflux opens on the page chosen, after a PIN or the question who is watching, and Back leads Home.
- **Tests:** `LibraryLookTest`.
- **Status:** Fixed (automated); seen in part on the tablet · **Last updated:** 2026-12-28

<a id="b-347"></a>
### B-347: Collections ignores poster size and cards, and has no sort, filter or search

- **Kind:** Bug and improvement · **Platforms:** All, reported on a phone · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Cause:** the page had a grid and cards of its own. [B-346](#b-346) applied the choices of Settings, Library to the other library pages and to Home, and missed this one.
- **Fix:** Collections is a library page like Movies, Shows and a pinned place. Poster size, cards, captions, the order, the filters and the search are the same code, and how the page was left is kept for each profile. A television has them in its one panel.
- **What a filter asks of a collection:** what any of its titles answers to ("Has 4K", "Has HDR", "Has favorites", genre, source, on this device); watched once every title is, in progress once some are. Its year is that of its first title, its date that of its newest, its rating the average. "Number of titles" is an order only this page has.
- **Wide cards** show the collection's own wide picture, or else those of its titles.
- **Tests:** `CollectionsTest.aCollectionAnswersToWhatItsTitlesDo`; `CollectionsUiTest`: every size, both cards and all captions on a phone and at a desk; order, filter and search on a phone; the panel by a remote.
- **Seen:** 27 collections of a Jellyfin server on the phone at the size chosen there, with its filters and a search, and on the tablet on its side (**physical**). The page on the Fire TV stick (**physical**); its panel there: automated only.
- **Status:** Fixed; automated, and verified on the phone and the tablet · **Last updated:** 2026-12-28

<a id="b-348"></a>
### B-348: Collections in the navigation has no menu and is always last

- **Kind:** Bug and improvement · **Platforms:** Computers, tablets, televisions · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Cause:** only pinned places had an order that is kept and a menu; Collections was added after them wherever the navigation was drawn.
- **Fix:** Collections is a place among the pinned ones. Its menu has Move up, Move down, Arrange navigation and Unpin, opened as theirs is. On the Navigation page it is a row in the one list, moved by the same grip ([B-349](#b-349)). Unpin leaves its page when it is open, keeps its place, and can be undone.
- **Not offered:** Change icon, since its mark is Reflux's own as those of Movies and Shows are; and Hide, which would do the same as Unpin.
- **Storage:** its place is an entry of its own in the profile's list of pins. Beta 5 does not know the entry, leaves it out and keeps it where it is.
- **Tests:** `NavigationChoicesTest.collectionsHasAPlaceAmongThePinsThatIsKept`; `ArrangingUiTest.collectionsHasAMenuAndAPlaceAmongThePinnedOnes` (menu, order after a restart, drag, Unpin, Undo) and `onATelevisionCollectionsHasItsMenuFromTheRail`.
- **Seen:** its menu on the tablet (long press) and on the Fire TV stick (Menu on the remote; Back returns to the row) (**physical**). On the stick, a page opened later from another row lost focus to the row of the menu; that was so for every pinned place, and is fixed (`ArrangingUiTest.aPageOpenedAfterAMenuWasClosedHasTheFocus`). Moving it past a pinned library: automated only, since no device had one.
- **Status:** Implemented; automated, and verified on the tablet and the Fire TV stick · **Last updated:** 2026-12-28

<a id="b-349"></a>
### B-349: Arranging Home takes a menu for every step, and its page is long

- **Kind:** Improvement · **Platforms:** All · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Cause:** a row was moved one place at a time in a menu, and taken off Home in the same menu; four sections and three resets stood under one another.
- **Fix:** the page is Home's rows in their order. A row is dragged by its grip: it follows the hand, the others make room, its place is outlined, and the page goes on at the edges. Its cards (posters or wide, drawn small) and "Remove from Home" are on the row; a phone has them in the row's sheet, where Move up and Move down are too. What is not on Home stands under "Add to Home". The resets are behind one line.
- **A remote, a controller, a keyboard:** a row is picked up (from its sheet on a television, by its grip elsewhere), moved with Up and Down, put down with OK and put back with Back. It says where it is ("3 of 15"), and nothing is kept until it is put down.
- **Storage:** the order is the one that was there. A row that is off Home keeps its place.
- **Tests:** `ArrangingUiTest`: a drag on a phone upright and on its side, a tablet and a desktop, kept after a restart; scrolling moves no row; a tap on a grip; a remote, with Back. `HomeEditorUiTest`, `HomeRowsChosenUiTest` and `HomeChoicesTest` go the new ways. `HomeRowsChosenTest.rowsArePutInAnOrderAtOnce`.
- **Seen:** dragged on the phone and the tablet, kept after the app was stopped and started; on the Fire TV stick picked up, moved and put back with Back (**physical**). The highlight stayed on the first row there while another was moved; fixed, and in the test. The orders found on the devices were put back.
- **Status:** Implemented; automated, and verified on the phone, the tablet and the Fire TV stick · **Last updated:** 2026-12-28

<a id="b-350"></a>
### B-350: Genres on Home cannot be ordered

- **Kind:** Improvement · **Platforms:** All · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Cause:** a profile could turn a genre on and off; the order was Reflux's.
- **Fix:** the Genres row opens to its genres. Those on Home have the same grip and "Remove from Home"; the others are a press each. The order is kept for the profile, and a genre that is turned off and on again is where it was, once the genres were ordered.
- **Storage:** a new field of Home's choices, which Beta 5 passes over; saved there again, the order of genres is lost and nothing else.
- **Tests:** `HomeRowsChosenTest.genresAreInTheProfilesOrderAndOneThatIsOffKeepsItsPlace`; `ArrangingUiTest.genresAreOpenedUnderTheirRowOrderedAndTurnedOffAndOn`.
- **Seen:** in renders at every size. Not walked on a device.
- **Status:** Implemented; automated · **Last updated:** 2026-12-28

<a id="b-351"></a>
### B-351: The hero's count takes a line of its own beside "Resume"

- **Kind:** Bug · **Platforms:** Phones · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Cause:** beside the buttons the count needs 72 dp and the pause 48. "Play" left that much on a phone and "Resume", which is wider, did not, so both went above the buttons.
- **Fix:** one line, whatever the button says. The words are measured before anything is drawn, and what is beside the main button gives way first: the dots become a count, "Details" becomes its icon, the count stands over the pause; last the main button closes on its words. Its words are never cut.
- **Limit:** with a label of 13 letters or more on a phone 320 dp wide, the words alone can fill the line, and the count goes above them, uncut. How many letters it takes depends on the font. Reflux's own labels, "Play" and "Resume", never come to that.
- **Found by hosted CI on `9c79982ee`,** whose font is wider: at twice the text size the count over its pause was 2 dp taller than the button. Its line is now as tall as its figures.
- **Tests:** `HeroPhoneLayoutTest.theLineIsOneLineWhateverTheMainButtonSays`: five labels, among them "Resume S1 E1" and "Resume S12 E104", at four widths and two text sizes; 130 and 200 % text. `HeroControlsFitTest` for tablets, desktops and televisions.
- **Seen:** "Resume" with the count and the pause on one line on the phone; the tablet and the Fire TV stick as before (**physical**).
- **Status:** Fixed; automated, and verified on the phone · **Last updated:** 2026-12-28

<a id="b-352"></a>
### B-352: Jagged text in places on Windows

- **Kind:** Bug · **Platforms:** Windows · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Cause:** the toolkit asks Windows for hinted text. Windows then smooths letters from side to side and not up and down, at the sizes most of the interface is set in: curves end in flat steps. Larger titles are smoothed both ways, so only some places looked rough. Seen by drawing one text with each setting.
- **Fix:** text on Windows is drawn without hinting, set in the one place every text style is made. Sizes, weights and spacing are as they were. Android and Linux are left alone: they smooth both ways already.
- **Not the same as** item 8 of the backlog (blurry text), which stays open.
- **Tests:** `ArrangingUiTest.smallTextIsSmoothedUpAndDownOnWindows`: the tops and feet of a letter at eight sizes, with and without the change.
- **Seen:** text drawn on Windows 11 with and without the change, and compared.
- **Status:** Fixed; automated on Windows · **Last updated:** 2026-12-28

<a id="b-353"></a>
### B-353: Opening Search looks like the page being enlarged

- **Kind:** Improvement · **Platforms:** Computers, tablets, phones · **Priority:** Medium
- **Reported:** 2026-12-28, the developer.
- **Cause:** the field unfolded from its magnifier on every screen but a television. Made for a phone's bar, it grew across a whole desktop page. On a phone the page slid sideways at the same time.
- **Fix:** on a computer and a tablet the field is there at once and the page arrives as every page does. On a phone it unfolds in 280 ms instead of 320, what is in it comes in sooner, and the page under it stays still. Coming back to Search it is whole at once. The field takes focus and typing from the first frame, as before.
- **Looked at and left:** the motion between pages, menus and sheets. Each has one meaning and one length ([MOTION.md](product/MOTION.md)); nothing abrupt was found that a change would have made better.
- **Tests:** `MotionPiecesTest.aFieldGrowsFromItsIconToItsOwnWidth`; the search tests at every size.
- **Seen:** five openings on the phone (**physical**, compiled as a release): 0.58 % late frames, 2.7 % the same morning before the change, with the same kind of steps but not the same script.
- **Status:** Implemented; automated, and verified on the phone · **Last updated:** 2026-12-28

<a id="b-354"></a>
### B-354: Downloads' head takes two lines on a phone

- **Kind:** Improvement · **Platforms:** Phones · **Priority:** Low
- **Reported:** 2026-12-28, the developer.
- **Cause:** held upright, the page's name had a line and its buttons another, to keep clear of the profile's button in the corner.
- **Fix:** "Downloads", then "Keep what you're watching" and the settings as icons, on one line that is level with the profile's button and ends before it. Select stands beside what there is, on the next line.
- **Tests:** `DownloadStatesUiTest.keepingWhatIsWatchedIsBesideTheSettings`: one line, touching neither the name nor the profile's button, at 360 dp, on a tablet, a desktop and a television.
- **Seen:** on the phone (**physical**). Opened from Profile there is a way back above it, and the line has the whole width.
- **Status:** Implemented; automated, and verified on the phone · **Last updated:** 2026-12-28

<a id="b-355"></a>
### B-355: "Where copies are kept" stands against the edge of its card

- **Kind:** Bug · **Platforms:** Computers, the only place a folder can be chosen · **Priority:** Low
- **Reported:** 2026-12-28, the developer, with a screenshot of Settings, Downloads.
- **Cause:** a card in Settings has a narrow edge of its own and each section adds the rest, so that rows that light up can reach further out than words. This section had neither the heading the others share nor their inset. A line kept free for messages made it too deep at the bottom.
- **Fix:** it is built with the heading and the inset of its neighbors. The line for a message is there once there is a message. In a narrow window the button stands under the field, which was left with little room beside it.
- **Tests:** `SettingsPagesUiTest.whereCopiesAreKeptIsInsetAsItsNeighbors`, at a desktop's size and at a phone's and two tablets', upright and on their side: the section had no test of its page before. On Android the section is not shown; those sizes stand for a window of that shape.
- **Seen:** in renders at each of these sizes. Not yet in the desktop app by hand.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-28

<a id="b-356"></a>
### B-356: Focus by a controller is a fill, a ring and a glow at once

- **Kind:** Improvement · **Platforms:** All with a controller, a remote or a keyboard · **Priority:** Medium
- **Reported:** 2026-12-28, the developer, with screenshots of the sidebar, Search and Settings.
- **Cause:** three, all in shared parts:
  - `Pressable` had one "active" state for hover and for focus, so focus had the whole look of hover, and then a ring and a light on top. Each screen chose its own strength for that fill, from 6 to 14 %.
  - The ring was the control's shape made again at a larger size. A larger rectangle of the same radius is not parallel to the smaller one, so the space between them narrowed at the corners. The light grew its corners and disagreed with the ring.
  - The light was behind everything, buttons and rows included.
- **Fix:** a control's content is told apart what is pointed at and what is merely active, and only a pointer lights a surface (62 places). The ring is the control's own outline moved by a distance, corners included. The light is behind pictures only and half as strong. A control grows by 4 % at most.
- **Found by looking through the rest and fixed with it:** the lists in the player showed their place by a fill alone and now have the ring; a chosen picture in Settings had a white outline like a second focus and now has a quiet edge beside its tick.
- **Tests:** `FocusLookTest`: a surface under focus is as at rest while a pointer still lies on it; no screen's source lights a surface for focus; the space to the ring at five angles for each radius; nothing left over after changing input. `CollisionAuditTest` walks every page for rings that are cut or lie over something.
- **Seen:** in renders of every kind of control, on a desktop and a television.
- **Status:** Implemented; automated · **Last updated:** 2026-12-28

<a id="b-357"></a>
### B-357: The sidebar and the controls become far larger with a controller

- **Kind:** Improvement · **Platforms:** Windows, Linux, tablets and phones with a controller · **Priority:** Medium
- **Reported:** 2026-12-28, the developer: most of all the open sidebar; the shrunk one is liked as it is.
- **Cause:** one value, `minTargetDp`, was 56 dp for a controller, more than for a finger (48). Everything takes at least that: a sidebar's row went from 36 to 56 dp, a button from 40 to 56 and its words from 16 to 19 sp.
- **Fix:** 44 dp. Rows beside their names are 44, a button and an icon's button 44. The sidebar shrunk to its icons keeps rows of 56 and grows into them as it closes. A pointer, a finger and a television are unchanged.
- **Tests:** `FocusLookTest.theSidebarIsAStepLargerForAController`; `DesignTest.controllerMorphChangesDensityNotStructure`.
- **Seen:** in renders, the sidebar open and shrunk.
- **Status:** Implemented; automated · **Last updated:** 2026-12-28

<a id="b-358"></a>
### B-358: The way back leaves the window at its top with a controller

- **Kind:** Bug · **Platforms:** Windows, Linux, tablets with a controller · **Priority:** Medium
- **Reported:** 2026-12-28, the developer, with a screenshot.
- **Cause:** the button's 44 dp became the controller's 56 in a bar 64 dp high, was drawn 6 % larger with focus and has a ring 5 dp outside: 70 dp in 64.
- **Fix:** one component for both places that have it. 40 dp are drawn in a target of 44 (a finger has 48, all of it drawn), and the ring ends 7 dp from the window's edge.
- **Tests:** `FocusLookTest.theWayBackStandsClearOfTheWindowsEdge`, on a film's page, a series' and a page of Settings, on a desktop and a tablet.
- **Seen:** in renders of six pages.
- **Status:** Fixed (automated) · **Last updated:** 2026-12-28

<a id="b-359"></a>
### B-359: A menu can open in the corner when the computer is very busy

- **Kind:** Bug · **Platforms:** Computers and large tablets, where a menu opens beside its button · **Priority:** Low
- **Found:** 2026-12-28, by the full check: `DownloadStatesUiTest.aTitlesPageTellsItsFourStatesApart` failed once ("beneath its button, not in a corner"). It passed in the full checks before and in three runs alone after.
- **Cause:** `TriggerOrigin` remembers which control was pressed for 1.5 seconds of real time. A panel that is composed later than that no longer knows its button and stands at the page's corner. The tests of that moment shared the computer with the rest of the check. Not reproduced on purpose.
- **Not changed yet:** the limit keeps a panel that opens by itself from growing out of the last button, so it cannot simply go.
- **Status:** Open · **Last updated:** 2026-12-28

The next free ID is in the [current status](#current-status).
