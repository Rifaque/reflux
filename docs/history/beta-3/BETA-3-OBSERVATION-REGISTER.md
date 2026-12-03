> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Beta 3 observation register

**Beta 3 is qualified for beta distribution (the developer, 2026-12-02; [the decision](BETA-3-QUALIFICATION-DECISION.md)).** This register stays the record of observations, which continue as optional follow-up; nothing in it is a gate for the Beta 3 milestone.

The record of Beta 3's (`0.9.0-beta.3`, Android versionCode 90033, candidate `7113a04`, release run 46826961179) observation and qualification period. Opened 2026-12-02 by the post-release observation session; it continues [BETA-3-FINAL-AUDIT-2026-12-02.md](BETA-3-FINAL-AUDIT-2026-12-02.md) and [SESSION-HANDOVER-2026-12-02.md](SESSION-HANDOVER-2026-12-02.md).

**Rules for this register.** Nothing is entered without evidence; the source of each entry is named. Kinds of evidence: physical, emulator, VM, container, hosted (CI), static (reading files, logs, consoles), owner (the owner's own word). A tester announcement, an installation, actual use and a completed qualification test are different things and are recorded as such. Defects go to [the tracker](../../BETA-BUG-TRACKER.md) with the next free ID (**B-124** at the register's opening); this register points to them.

## 1. Testing window

| | State | Evidence |
| --- | --- | --- |
| Build installable | GitHub pre-release 2026-12-02 10:13:47 UTC; Play Closed testing - Alpha published ("Released on Dec 2 3:43 PM" IST); Amazon Live App Test 1 "Test in-progress" | `gh release view`; the audit, section 5 (consoles read 2026-12-02) |
| Testers notified | **No announcement will be sent: the owner's decision of 2026-12-02 (final unless the owner changes it).** The draft in [the checklists](BETA-3-QUALIFICATION-CHECKLISTS.md), section 1, stays unsent and is not evidence of notification. Whether any earlier Beta 3 message went out is unknown (no record; searched 2026-12-02); nothing is inferred. Amazon's automatic invitation reached only the owner's alias; Play sends no notice of a new version, but updates opted-in testers who have Beta 2 without telling them | Repository, transcripts; the owner |
| Testers able to install | **Play: yes, for opted-in testers (console, 2026-12-02 read).** Closed testing - Alpha active, 90033 "Available to selected testers", 178 countries / regions, the list "Reflux Beta" (12 users) attached, join on Android and on the web; the dashboard's production card marks "at least 12 testers opted in" **met**. **Amazon: effectively no outside tester:** the group "Reflux" has 1 tester, apparently the console owner's own alias, invitation "Delivered" (acceptance not shown) | Play Console, Amazon developer console (read only), section 1A |
| Testers installed 90033 | **None confirmed.** The owner's Windows PC runs the candidate (row O-001). GitHub asset downloads 4 to 6 each (2026-12-02, after the release): who downloaded is unknown, and the release's own verification downloads count among them | `gh release view` |
| Testers testing | **None confirmed.** No Beta 3 report in the tracker or the support route as known to the repository | Static |
| **Window start** | **Not a Beta 3 requirement** (the developer, 2026-12-02): Beta 3 is qualified without an observation window that depends on tester activity. BETA.md's week without a new critical report belongs to the exit to 1.0. No announcement will be sent; if Play's statistics show 90033 on testers' devices, that is recorded here. Nothing is backdated | — |

**Play's "0 users" (investigated 2026-12-02, from the repository's records only; the console was not read).** The discrepancy is between two different numbers, not a lost audience:
- The "12 users" (BETA.md, "Beta 2 testing") is the size of the **e-mail list** "Reflux Beta" attached to the closed track. Being on the list is not being opted in: a tester must also accept through https://play.google.com/apps/testing/dev.rsxdevelops.reflux.
- **No opt-in count above zero has ever been recorded.** The only console reading of opt-ins is "0 testers opted in" (2026-11-16, release/google-play.md, before Beta 1's track was approved). Nothing since records an opt-in count, for Beta 1, Beta 2 or Beta 3.
- "Available to 0 users" was read at publication (2026-12-02, about 15:43 IST), on the release card. It agrees with zero opted-in testers, though what exactly that card counts is not documented in the repository.
- Amazon's Live App Test group "Reflux" listed **1 tester** at Beta 2 (BETA.md); Beta 3's count was not read.
- **No Beta 3 announcement is recorded** anywhere in the repository (the runbook says "Not done here: the testers' announcement"; BETA.md and DECISIONS.md: none). Beta 2's announcement text exists in BETA.md, but whether it was sent is not recorded either.

**Consequence (superseded in part by section 1A, the console reading).** From the repository alone, Android and Fire TV testers may never have had a confirmed path to Beta 3. The Play console shows otherwise for Android (section 1A); Fire TV has no outside tester. **Evidence still needed:** (1) the owner: whether and when Beta 3 (or Beta 2) was announced, and to how many; (2) any tester reply or report since 2026-12-02 at support@rsxdevelops.dev; (3) if wanted, the Play statistics of installs by version code (not read).

### 1A. Store consoles, read only (2026-12-02, about 12:30 UTC)

Read in the owner's browser with the owner's sign-ins; nothing was changed, saved, applied for or sent. The tab was closed afterwards.

| Console | What was read | Reading |
| --- | --- | --- |
| Google Play, Closed testing | Track list | One active track, **Closed testing - Alpha**: "Release: 90033 (0.9.0-beta.3) · Last updated: Dec 2, 2026"; open and internal testing inactive; production inactive |
| Google Play, the track | Releases | Active; latest release 90033; 178 countries / regions; "Available to selected testers · 1 version code · Released on Dec 2 3:43 PM"; summary: version code 90033, 178 countries, 21,466 supported devices. No user count shown now |
| Google Play, the track | Release history | **90031 released Nov 17, 2026 10:20 AM**, replaced Nov 22, 2026 4:08 PM; **90032 released Nov 22, 2026 4:08 PM**, replaced Dec 2, 2026 3:43 PM |
| Google Play, the track | Testers | Email lists: **"Reflux Beta", 12 users, attached (ticked)**; Google Groups not used; feedback "support@rsxdevelops.dev"; join on Android and on the web (links offered; not copied) |
| Google Play, app dashboard | Production access card | **All three criteria shown met** (ticked, struck through): "Publish a closed testing release"; **"Have at least 12 testers opted-in to your closed test"**; **"Run your closed test with at least 12 testers, for at least 14 days"**. "Apply for production" is offered (**not pressed**) |
| Google Play | Testing feedback | Not read (the page did not load at its guessed address; not retried) |
| Amazon, Live App Testing | Test 1 | Release **0.9.0-beta.3**, FOS, start **Wed Dec 02 2026**, **"Test in-progress"**; one APK, "APK3 (version code 90033)", FOS. The app's production version "Not Submitted" (expected) |
| Amazon, Test 1 testers | Tester groups | **"Reflux (1)", 1 total tester**; that tester's invitation status **"Delivered"** (no accepted or installed state shown). The address is an alias of the console owner's own account (not recorded here) |

**What this corrects.** The repository recorded no opt-in count above zero; the Play console now says the 12-tester opt-in and the 14-day run are **both met**. The track has carried a build continuously since Nov 17 (90031, then 90032, then 90033), which is consistent with a 14-day run ending about Dec 1. "Available to 0 users" at publication (the earlier reading) is therefore not the opt-in count; what that card counted is still not known. **What it does not show:** when testers were told about Beta 3, whether any tester has installed 90033, or any tester's use. Opted in is access, not notification or use. **Amazon:** no tester other than (apparently) the owner, invitation delivered, not shown accepted: Fire TV has no outside testing route in use.

### 1B. Play statistics, Open testing and policy state, read only (2026-12-02, about 13:30 IST)

Read in the owner's browser on the owner's authority for a read-only inspection; only the report view (metric, breakdown) was changed, nothing was saved, exported, applied for or published.

| Page | Reading |
| --- | --- |
| Statistics, last 28 days (Nov 4 to Dec 1; the newest day with data is **Nov 30**) | **Installed audience** (users): 0 to Nov 15, 3 on Nov 16, **4** from Nov 17 to Nov 30 (5 on one day about Nov 22), all India. **Install base** (active devices): 4 from Nov 16, 5 to 7 between Nov 19 and Nov 29, **6 on Nov 30**, all on 0.9.0-beta.2 (90032) by Nov 26 |
| Statistics by app version | Only 0.9.0-beta.2 (90032) appears (and the older 90031 before the Nov 22 upgrade). **90033 has no data:** it was published on Dec 2 and the reports end on Nov 30, about two days behind |
| Crashes and ANRs (user-perceived, Nov 4 to Dec 2, data updated Dec 2 1:30 PM) | **0 affected users, 0 events, no issues** |
| App content | "You're all caught up": no declaration needing attention |
| Publishing overview | Managed publishing **on**; no changes waiting; last published Dec 2, 2026 |
| **Open testing** | **Locked:** "Open testing is available when you have production access"; the page offers only "Go to Dashboard". No Open testing track or release exists |

**What this shows.** About 4 Google accounts and 6 devices held Beta 2 through late November, all in India; how many of them are the owner's own (the owner has a phone and a tablet, and the emulators are not Play installs) is not known. Opted in (the list: 12) is not installed (about 4 users), and installed is not used: these reports count installations on active devices, not launches or playback. **No figure for 90033 exists yet;** it should appear from about Dec 4. No crash or ANR was reported by Play for any version in 28 days, which at about 4 users is weak evidence. **Open testing cannot be prepared from this account until production access is granted**: the "Open testing next, production later" sequence is not available as such.

## 2. Distribution and installation

| Channel | Published | Installed (confirmed) | Used | Qualified |
| --- | --- | --- | --- | --- |
| GitHub (Windows installer, zip; Linux tarball) | Yes | Owner's Windows PC (the candidate's installer, before publication: the same files) | Owner, 2026-12-02 (O-001) | Installer matrix earlier, physical Windows (VERIFICATION.md) |
| Website download page | Offers Beta 3 (the audit) | — | — | Links checked live by the audit |
| Google Play, Closed testing - Alpha | Yes (90033, since 2026-12-02 15:43 IST) | None confirmed (≥12 opted in per the console; installs of 90033 not read) | — | Opt-in install and in-place upgrade on a device **not tested**; upgrade on the emulator: pass (section 7) |
| Amazon Live App Test (Fire TV) | Live, "Test in-progress" (APK 90033) | None: 1 tester in the group, apparently the owner; invitation "Delivered" | — | Beta Hub install **not tested** |

## 3. Observations

| ID | When (UTC) | Who / environment | Version, code | Platform, device | Source of install | Workflow | Expected | Actual | Evidence | Kind of finding | Issue | Severity, disposition |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| O-001 | 2026-12-02 09:11:45 to 09:15:52 | The owner | 0.9.0-beta.3 (`7113a04`) | Windows 11, development PC, 2560×1440, hardware decoding (d3d11) | The candidate's installer | Start (twice), play local films | Starts, opens the existing library, plays | Started twice; two playbacks, direct play, video and audio preserved; no error in the log | `%LOCALAPPDATA%\Reflux\reflux.log` (read 2026-12-02); installed version from the uninstall registry: 0.9.0-beta.3 | Usage (owner), no defect | — | — |
| O-002 | Log of 2026-11-22 20:37:47 (read 2026-12-02) | The owner | 0.9.0-beta.2 (`ff98a0d`) | Windows 11, development PC | GitHub (Beta 2) | Start two minutes after an interrupted download | Library refresh succeeds | "Refreshing the library failed", `SQLITE_BUSY_SNAPSHOT` | Same log | Confirmed, **already known**: B2-008 cites this very line; fixed in Beta 3's source (`BEGIN IMMEDIATE`, `LibraryDriver.kt`) | [B2-008](PERSONAL-BUG-REGISTER.md#b2-008) | Beta 2 only; Beta 3's fix still needs physical acceptance |
| O-003 | Event log 2026-11-18 to 2026-11-19 (read 2026-12-02) | The owner's PC | 0.9.31 (Beta 1 and development builds); `java.exe` 21.0.12 | Windows 11, development PC | — | — | — | Six `APPCRASH` `0xc0000374` (heap corruption, `ntdll.dll`): `Reflux.exe` 11-18 12:08, 11-19 18:07, 18:37, 19:34 (local time); `java.exe` 11-19 18:42 (two). B-050 records only the two of 11-19 when the controller was switched off. **None since 2026-11-19**, Beta 2 and Beta 3 included | Windows Application log, events 1000/1001; WER ReportArchive | Confirmed, **known** (B-050); one more occurrence (11-18) recorded there | [B-050](../../BETA-BUG-TRACKER.md#b-050) | Not Beta 3 |
| O-004 | 2026-12-02 | Hosted CI | `main` at `4d795de` | GitHub Actions | — | CI on `main` | Green, as on `beta-3` | Red: B-123 (section 5). After the owner-approved deletion of three cache entries, attempt 3 **green** (2026-12-02 11:52 UTC) | Run logs | CI infrastructure, not the product | [B-123](../../BETA-BUG-TRACKER.md#b-123) | Low; resolved operationally; the workflow exposure open |

| O-005 | 2026-12-02 11:25 to 11:35 | The agent; `Reflux_Phone` **emulator** (Android 16, 1080×2400), started `-read-only` (every change discarded at exit) | 90032 → 90033, the archived release APKs | Android phone (**emulator**) | Release APKs by `adb install`, then `adb install -r` (the store's in-place update path, not the store itself) | In-place upgrade keeping profiles, settings, library, sources, downloads | Everything made under Beta 2 is there under Beta 3 | **Kept** (section 7) | Screenshots and UI dumps in the session's scratchpad (outside the repository) | Qualification test, emulator: **pass** | — | — |
| O-006 | 2026-12-02 15:00 to 15:45 | The agent; `Reflux_Phone` **emulator** (Android 16), `-read-only`; disposable Jellyfin 10.10.7 on loopback | 90032 → 90033, the archived release APKs | Android, emulator | `adb install -r` | Upgrade with a local folder, a Jellyfin sign-in and two part-watched films | Everything kept; resume where stopped; the sign-in still reports progress | As expected: Continue Watching and both sources kept; Jellyfin resumed from 111 s and reported 141 s from "Reflux 0.9.0-beta.3"; the local film resumed near 75–85 s; no crash or ANR | Section 7A; screenshots in the session's scratch folder | Qualification (emulator) | — | Pass (emulator; not physical) |

**No tester report for Beta 3 exists** as of 2026-12-02.

## 4. Physical device qualification

Available = known to exist and usable by the agent when attached; Installed / Launched / Functionally tested / Fully qualified refer to **the released Beta 3 build** (90033 or the published desktop files), not to development or instrumented builds.

| Device | Kind | Available now | Installed | Launched | Functionally tested | Fully qualified | Gap and practical alternative |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Windows 11 development PC | Physical | Yes | Yes (installer) | Yes | Partly: the owner's acceptance (installer, sounds, motion), O-001 | No (Windows 10, 150–200 %, Narrator, B-061 exposure) | — |
| Nothing Phone (2a) | Physical | **Not attached** (`adb devices` empty, 2026-12-02) | No | No | No | No | The owner attaches it; Play opt-in install and an in-place upgrade from 90032 |
| Xiaomi Pad 7 | Physical | **Not attached** | No | No | No | No | The owner attaches it and accepts HyperOS's install prompt; PIN only on the command line |
| Fire TV Stick 4K Plus | Physical | Network adb, address on request | Not with the released APK | — | Debug/instrumented builds only (Group B, sounds, B-119) | No | Beta Hub install of the live test; the owner gives the address |
| Physical Linux desktop (the owner's Ubuntu laptop) | Physical | Not available to the agent | No | No | No | No | The owner runs VERIFICATION.md's Linux checklist; VM and containers are not substitutes |
| Physical Google TV | — | **None exists** | — | — | — | — | Emulator only (`Reflux_TV`). Criterion 12 needs one: a purchase or a tester's device is the owner's decision |
| A human with a controller | Physical | The owner's controllers | — | — | Scripted only on the final build | No | The owner's walk (B2-009, 013, 014, 017–019, F-006) |

## 5. Priority investigations

### B-061 / OD-16 (Windows Skia crash)

- **Evidence re-read 2026-12-02.** The original crash log `hs_err_pid40688.log` is **no longer on disk**: not in the repository's root (where the tracker left it, uncommitted), and no `hs_err*` file in the user profile, Documents, `%LOCALAPPDATA%\Reflux` or the installed `%LOCALAPPDATA%\Programs\Reflux`. Its content survives only as the tracker's summary. If the owner has a copy, it should be archived outside the repository.
- **Since then:** no `hs_err` file anywhere searched; the installed Beta 3's launcher (`Reflux.cfg`) passes no `-XX:ErrorFile`, so a JVM crash of the packaged app writes its log to the process's working directory, which is not a fixed place, and the support report cannot include it. A JVM fatal error is handled by the JVM itself and is not reliably in the Windows event log either, so the absence of events is not evidence of absence.
- **Versions:** Beta 3 ships Skiko 0.150.1 (Compose 1.12.1), as Beta 2 did: Beta 3 is affected exactly as before. No stable Compose Multiplatform release with a newer Skiko was found (1.13.0-beta01 is an early-access release).
- **Reproduction:** not attempted. It needs a Direct3D device loss under a resizing window (a driver reset, display sleep, a GPU or monitor change) on the owner's PC, which is in use. A disposable method exists (`dxcap`/a driver restart with Win+Ctrl+Shift+B while resizing a packaged build), but it drives the owner's displays: only with the owner's permission and an idle PC.
- **Candidate diagnostic for a future authorised build (the owner, 2026-12-02: not now):** `-XX:ErrorFile=<data folder>\crash\hs_err_pid%p.log` in the packaged JVM options, and that folder in the support report, so a recurrence among testers is captured. No change to rendering. Corrective options remain OD-16's: (a) wait and report upstream (recommended), (b) OpenGL on Windows (needs measurement), (c) accept. B-061 stays open (Investigating).

### B-123 (`main` CI, Linux UI shard 4)

Re-investigated 2026-12-02 from the job logs and `gh cache list` (hosted, static). **The final audit's account is corrected:** the poisoned state did not come from the cancelled `beta-3` run (GitHub scopes caches by branch, and `main` cannot read `beta-3`'s). The chain, in order:

1. **09:58–10:03 UTC, a live resolution failure, not a cache one.** Three jobs that started with an **empty** Gradle home ("Gradle User Home cache not found") failed at configuration with the same `Plugin [id: 'app.cash.sqldelight', version: '2.4.1'] was not found`: the tag's CI 46856439973 shards 3 and 4 (10:00:02, read-only cache) and `main`'s CI 46856450360 Android job (about 10:02:50). Jobs with a warm Gradle home passed at the same time. The repositories (plugin portal, Maven Central, Google) did not serve the plugin to fresh resolvers for those minutes.
2. **The failed Android job saved its Gradle home anyway** (`main` push: caches are writable): `gradle-home-v2|Linux-X64|android[…]-7113a04` (36 KiB), with a 286 KiB dependencies bundle (healthy ones are about 288 MiB).
3. **setup-gradle's restore keys fall back across jobs.** `main`'s shard 4 on `7113a04` found no entry of its own and restored the Android entry as a *partial match*; it failed in 11 s and saved `ui-tests[546fa4ba…]-7113a04` (39 KiB).
4. On `4d795de`, attempt 1 restored that entry (partial match) and failed; it saved `ui-tests[546fa4ba…]-4d795de` (39 KiB). Attempt 2 restored the exact key and failed again.
5. Why a restored home keeps failing within the job is not proven. The likeliest reading (a hypothesis, not checked against Gradle's source or the cache's contents) is that the saved home holds Gradle's record of a module it could not find, which Gradle honours for a time without asking the repositories again. If so, the entries might stop failing once that record expires; until it does, an exact-key restore brings it back each time.
6. The plugin resolves today: its marker and artifact answer 200 from the plugin portal and Maven Central.

Classification: an **external repository failure for a few minutes, made persistent by caching a failed job's Gradle home and by restore-key fallback across jobs**. It is not a Gradle configuration fault and not the product. Proposals (none done; each needs the owner):
- **Operational (smallest):** delete the three poisoned `main` entries (`gh cache delete` ids 11440596935, 11440279609, 11439734101) and re-run CI 46859162393's failed jobs.
- **Workflow (separate change, the owner's):** do not save the Gradle home from a failed job, and narrow restore-key fallback so one job cannot seed another. Not authorised (DECISIONS.md, 2026-12-02).

**Done (2026-12-02, approved):** the three entries deleted after checking each key; CI 46859162393's failed jobs re-run: **attempt 3 success**. Shard 4 restored a healthy partial match (`ui-tests[098ce22d…]-4d795de`, 289 MiB dependencies) and passed in 25 m 43 s; the aggregation and "All checks passed" success. `main` is green on `4d795de`.

## 6. The owner's personal issues (B2-001 to B2-019)

The acceptance criteria are in [PERSONAL-BUG-REGISTER.md](PERSONAL-BUG-REGISTER.md) (each issue's quotation) and [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md) (required kinds per platform). Nothing is closed by this register. State on 2026-12-02:

| ID | Evidence that exists | Missing (required by the matrix) | State |
| --- | --- | --- | --- |
| B2-001 | Taskbar name on a fresh folder and the packaged build (physical Windows) | The owner's look | Unverified (owner's look) |
| B2-002 | Not reproduced in the VM | VM reproduction or the owner's film and VM (OD-13); physical Ubuntu separately | Unverified, blocked on evidence |
| B2-003 | Implemented for the reported machine | CachyOS retired (OD-5); physical Ubuntu, both renderers | Unverified (OD-5) |
| B2-004 | Automated, live throwaway server, emulators | Physical phone and Fire TV; Windows physical | Unverified (devices) |
| B2-005 | Container, VM | Physical Ubuntu, both renderers | Unverified (physical Linux) |
| B2-006 | Container, VM | Physical Ubuntu | Unverified (physical Linux) |
| B2-007 | Measured at 125 % and 150 % | The owner's look | Unverified (owner's look) |
| B2-008 | Automated stress (Windows, WSL2), emulator walks; O-002 is the Beta 2 occurrence | Physical Android and Fire TV; time on the owner's PC without a recurrence (O-001 so far) | Unverified (devices); being observed |
| B2-009 | Automated, emulators; OD-3 decided | A press on a physical controller, Pad 7, Fire TV | Unverified (physical) |
| B2-010 | Pad 7 (Phase 2), Fire TV on final code (physical) | The owner's acceptance | Evidence largely complete; owner's acceptance open |
| B2-011 | Ubuntu VM dock | Physical Ubuntu | Unverified (physical Linux) |
| B2-012 | Emulator matrix only | The owner's film and the Nothing Phone (OD-6) | Blocked on evidence |
| B2-013 | Harness, emulators | OD-4's requirements; physical controller, remote, touch; the owner's acceptance | Open by the owner's word |
| B2-014 | Harness, emulators | As B2-013 | Open by the owner's word |
| B2-015 | No recording | A physical touchpad recording | Blocked on evidence (decision: no change without one) |
| B2-016 | Automated, fake and live throwaway servers | Physical devices; Jellyfin at two addresses (OD-9) | Unverified (devices, OD-9) |
| B2-017 | Automated with controls, emulators | Fire TV, Pad 7, Windows controller | Unverified (physical) |
| B2-018 | As B2-017 | As B2-017 | Unverified (physical) |
| B2-019 | As B2-017 | As B2-017 | Unverified (physical) |

Accepted: 0. Rejected: 0. Deferred: 0 (B2-015 is held by a decision, not deferred). Unverified or blocked: 19.

## 7. Android in-place upgrade, 90032 → 90033 (O-005): **emulator, pass**

**Kind: emulator.** It is not physical-device qualification, and it does not test Play's or Amazon's delivery (the release APKs were installed by `adb`; both are signed by the upload key, certificate `288c3810…3b1370`; the stores re-deliver their own signed copies).

**Inputs, verified first.** Beta 2's APK `reflux-0.9.0-beta.2-android.apk` (SHA-256 `40f2e37d…dfae766`, equal to its archived `manifest.json`; 90032) and Beta 3's `reflux-0.9.0-beta.3-android.apk` (`d79c76a5…fa6f8f`, equal to its manifest; 90033), both `dev.rsxdevelops.reflux`, the same signer. The emulator had no store package installed before (only the separate debug build, untouched), so Beta 2 was a clean first install.

**Disposable environment.** `Reflux_Phone` started `-read-only -no-window` (the AVD unchanged); a WsgiDAV 4.4.1 server bound to `127.0.0.1:8765` only (checked with `netstat`), read-only, Basic authentication with a disposable user and password passed by environment, never written to a file; reached from the emulator through `adb reverse`; two generated 45–50 s test films (`ffmpeg` test patterns, distinct content). No owner data was used. Afterwards: the server stopped (port closed), the emulator shut down (its changes discarded), the films and the server's environment deleted.

**State made under Beta 2:**

| What | Made |
| --- | --- |
| Source and library | WebDAV share `http://127.0.0.1:8765/Films`, signed in; library "Upgrade Test Alpha (2021)", "Upgrade Test Bravo (2022)" |
| Profiles | Main (first); **Guest** added, with a 4-digit PIN; Guest left as the last-used profile |
| Per-profile state (Main) | Alpha marked watched; Bravo a favourite |
| Download | Bravo, SD, 749 KB, "from 127.0.0.1"; Downloads: "1 on this device · 749 KB" |
| Settings (this device) | Interface haptics turned **on** (off by default); Online metadata & artwork **on** (as found); Controller rumble **on** (Beta 2's default) |

**Upgrade:** app stopped; `adb install -r` Beta 3: success; versionCode 90033, `firstInstallTime` unchanged (16:55:25 local), `lastUpdateTime` 17:00:30, so an update in place, not a new install.

**After the upgrade, under Beta 3:**

| Check | Result |
| --- | --- |
| First start | Opened on **Guest's PIN prompt**: the last-used profile and its PIN kept; the PIN accepted |
| Profiles | Main and Guest both listed; Guest "Watching now" |
| Library and source | Both films on Home; Sources: "127.0.0.1 · Network share · 2 movies" (as before) |
| Per-profile state | Main: Alpha "Mark as unwatched" (watched, kept), Bravo "Remove from favorites" (favourite, kept). Guest: neither (correct: they were Main's) |
| Download | Bravo "Downloaded", "On this device"; Downloads "1 on this device · 749 KB · from 127.0.0.1" (as before) |
| Download's file | With the server cut off (`adb reverse` removed): Alpha "not connected", Bravo still "on this device"; **Bravo played offline** (media session PLAYING, position 5.9 s; its test pattern on screen, fitting the width) |
| Settings | Interface haptics **on** (kept); Online metadata **on** (kept); **Controller rumble off**: F-006's intended migration (an "on" stored by an earlier build is read as off), not a loss; Menu sounds on (new in Beta 3) |
| Stability | No crash in logcat's crash buffer, no ANR, no Reflux fatal; the process alive throughout |

**Not covered:** Play and Amazon delivery; physical phones, tablets, Fire TV; a local-folder source (its folder permission); Jellyfin or Plex sign-ins kept across the update; watch progress in the middle of a film (only "watched"); a PIN on Main; Continue Watching. These remain for the physical upgrade (Nothing Phone, Pad 7) through Play's opt-in.

### 7A. Second emulator run (O-006, 2026-12-02 evening): local folder, Jellyfin sign-in, part-watched progress: **emulator, pass**

**Kind: emulator** (`Reflux_Phone`, Android 16, `-read-only -no-window`, the AVD unchanged). Not physical qualification; not store delivery (the same verified APKs as above installed by `adb`; the Beta 3 APK is the released candidate's, run 46826961179).

**Disposable environment.**
- A Jellyfin 10.10.7 container from the image already on this PC (nothing downloaded), published on `127.0.0.1:8096` only and reached from the emulator at `10.0.2.2`. It had its own empty configuration and a disposable user whose generated password was kept in the session's scratch folder, then deleted.
- Media: three test-pattern films made with ffmpeg: two on the server (5 min, 4 min) and one pushed to the emulator's `Movies/RefluxQA`.
- Afterwards the container was removed, port 8096 confirmed closed, and the media, configuration and credentials deleted.

**Made under Beta 2 (90032, a fresh install):**
- the local folder `RefluxQA` added through Android's folder picker, with access granted;
- the Jellyfin server added and signed in ("Jellyfin · 2 movies");
- the server's film played about 110 s and stopped: Jellyfin's own record **111 s**;
- the local film played about 75 s and stopped;
- Home: Continue Watching with both films, each "3 min left".

**Upgrade:** `adb install -r` 90033, `firstInstallTime` 21:00:43 unchanged, `lastUpdateTime` 21:07:26 (an update in place).

| Check under Beta 3 | Result |
| --- | --- |
| Continue Watching | Both films, "3 min left", as before |
| Sources | "RefluxQA · Folder · 1 movie" and "Jellyfin · 2 movies", as before |
| Jellyfin film resumed | The film's burned-in clock read **00:02:14** about 20 s after resuming: it resumed from the stored ~111 s, not from 0 |
| Jellyfin sign-in kept | While it played, the server recorded the position **141 s** from a session "Reflux 0.9.0-beta.3": the sign-in survived the update, and progress still reaches the server |
| Local-folder film resumed | Its seconds counter read **90** about 6 s after resuming, so it resumed near where Beta 2 stopped. The folder permission survived the update (it played) |
| Stability | No Reflux crash in logcat's crash buffer, no ANR or fatal exception |

**Still not covered:** Plex (no Plex server available to the agent); a PIN on Main; Play and Amazon delivery; physical devices. With section 7, emulator coverage of the upgrade now includes:
- profiles and PIN; settings;
- WebDAV; a local folder; a Jellyfin sign-in;
- watched, favourites, part-watched progress and Continue Watching;
- a download played offline.

## 8. Change log

- 2026-12-02: opened. Window status, distribution, O-001 to O-004, device matrix, B-061 re-read, B-123 cause chain corrected, personal issue table.
- 2026-12-02 (closing): **Beta 3 qualified for beta distribution by the developer**; the window is no longer a Beta 3 requirement (section 1). Observations continue as optional follow-up. No new observation
- 2026-12-02 (night, the continuation mandate): the owner's decision recorded: **the Play announcement is not sent** (section 1); the window cannot start as defined, and an alternative start is put to the owner. Qualification verdict **INCONCLUSIVE**, with the verification matrix and exit criteria: [BETA-3-QUALIFICATION-DECISION.md](BETA-3-QUALIFICATION-DECISION.md). Release integrity re-checked; CI 46917527313 and rehearsal 46917527408 on `1d35f24` green. B-061's upstream report drafted, not submitted. No new observation, no issue closed
- 2026-12-02 (evening, the standing mandate): second emulator upgrade run (section 7A, O-006): local folder, Jellyfin sign-in and part-watched progress kept across 90032 → 90033, **emulator, pass**. B-061: Skiko's crash path read at the source (tracker): a removed Direct3D device destroyed without abandoning the Skia context is the probable mechanism; the upstream rewrite keeps the same teardown.
- 2026-12-02 (push investigation; B-124 closed): the push of `a2b6314` traced to the agent's own command (GitHub activity, this clone's reflog, the session record, the run actors: all `Rifaque`, 15:02:25 UTC); no other actor. `d269825` pushed (`a2b6314..d269825`). B-124 closed by the owner (transient, external). Fire TV invited 0, accepted 0 (the owner's to send). Announcement not sent; clock stopped.
- 2026-12-02 (the owner's decisions on B-124 and Fire TV): B-124 not re-run (CI on `cd18f0a` passed; the job's dependents would rebuild); recorded as a transient Maven Central 429 (still open; closing is the owner's). `a2b6314` pushed by the agent at 15:02:25 UTC within the owner's approval (first misreported as "found already"; corrected below). Fire TV recruitment of 3 to 5 outside testers approved: the owner sends 5.1 and adds testers; counts to be recorded here (invited 0, accepted 0 so far).
- 2026-12-02 (the owner's approvals for B-124 and `448dad5`): `448dad5` pushed (`cd18f0a..448dad5`). B-124's re-run **held**: re-running the Linux archive job would also re-run "Android, Windows, and provenance" (`needs: [libmpv, linux]`); the owner decides. CI 46883781738 on `cd18f0a` passed. Announcement still unknown. Fire TV tester instructions added ([checklists](BETA-3-QUALIFICATION-CHECKLISTS.md), section 5).
- 2026-12-02 (owner's decisions after the statistics reading): `eedaeab`, `186f2d8`, `cd18f0a` pushed (`851d708..cd18f0a`). Announcement record searched: none found; draft prepared, not sent. Checklists for the physical devices, the 19 issues' acceptance evidence, Play production readiness and Amazon recruitment: [BETA-3-QUALIFICATION-CHECKLISTS.md](BETA-3-QUALIFICATION-CHECKLISTS.md). B-061: no new evidence on this PC since 11-25. The push's release rehearsal (run 46883781708) failed its Linux archive job on a Maven Central 429: **B-124**, external, not re-run. Next Play statistics reading: from about Dec 4, when 90033 first has data.
- 2026-12-02 (statistics reading): Play statistics, vitals, app content and Open testing read only (section 1B): about 4 users and 6 devices on 90032 to Nov 30; no 90033 data yet; 0 crashes or ANRs; Open testing locked until production access.
- 2026-12-02 (console reading): Play and Amazon read only (section 1A): Play's 12-tester opt-in and 14-day run shown met; Amazon 1 tester (the owner's alias), invitation delivered. The window still not started (notification not established).
- 2026-12-02 (later): the owner's decisions applied: documents pushed (`c54ba0b..851d708`); B-123 cache cleared and `main` green; B-061's diagnostic recorded as a future candidate; the emulator upgrade test (O-005, section 7: pass); Play's "0 users" investigated (section 1). The window is **not** started.
