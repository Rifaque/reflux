# Beta 3 observation register

The record of Beta 3's (`0.9.0-beta.3`, Android versionCode 90033, candidate `7113a04`, release run 46826961179) observation and qualification period. Opened 2026-12-02 by the post-release observation session; it continues [BETA-3-FINAL-AUDIT-2026-12-02.md](BETA-3-FINAL-AUDIT-2026-12-02.md) and [SESSION-HANDOVER-2026-12-02.md](SESSION-HANDOVER-2026-12-02.md).

**Rules for this register.** Nothing is entered without evidence; the source of each entry is named. Kinds of evidence: physical, emulator, VM, container, hosted (CI), static (reading files, logs, consoles), owner (the owner's own word). A tester announcement, an installation, actual use and a completed qualification test are different things and are recorded as such. Defects go to [the tracker](../../BETA-BUG-TRACKER.md) with the next free ID (**B-124** at the register's opening); this register points to them.

## 1. Testing window

| | State | Evidence |
| --- | --- | --- |
| Build installable | GitHub pre-release 2026-12-02 10:13:47 UTC; Play Closed testing - Alpha published ("Released on Dec 2 3:43 PM" IST); Amazon Live App Test 1 "Test in-progress" | `gh release view`; the audit, section 5 (consoles read 2026-12-02) |
| Testers notified | **Not established.** No record in the repository that the Beta 3 announcement was sent (BETA.md, DECISIONS.md, the runbook: none); the agent has no mail channel | Static |
| Testers able to install | **Not established.** Play read "Available to 0 users" at the audit, although the track's e-mail list "Reflux Beta" had 12 users for Beta 2 (BETA.md); Amazon's install count not read | The audit; BETA.md |
| Testers installed 90033 | **None confirmed.** The owner's Windows PC runs the candidate (row O-001). GitHub asset downloads 4 to 6 each (2026-12-02, after the release): who downloaded is unknown, and the release's own verification downloads count among them | `gh release view` |
| Testers testing | **None confirmed.** No Beta 3 report in the tracker or the support route as known to the repository | Static |
| **Window start** | **Not yet started on the evidence.** It starts on the first day testers are known to have been notified *and* able to install (the owner confirms the announcement's date; the Play console's tester count) | — |
| **Earliest window end** | Seven full days after that start. If the owner confirms the announcement went out on 2026-12-02 and Play's list could install, the earliest end is **2026-12-09**; otherwise later | BETA.md, "Exit" ("a week without a new critical report") |

**Open question about Play's "0 users".** For Beta 2 the closed track listed 12 users on its list. "Available to 0 users" for Beta 3 could mean that the list was not attached to the new release's track, that the console counts installs, or something else. It must be read in the console before the Android side of the window counts. This is the owner's to read (or to let the agent read through the browser, read only).

## 2. Distribution and installation

| Channel | Published | Installed (confirmed) | Used | Qualified |
| --- | --- | --- | --- | --- |
| GitHub (Windows installer, zip; Linux tarball) | Yes | Owner's Windows PC (the candidate's installer, before publication: the same files) | Owner, 2026-12-02 (O-001) | Installer matrix earlier, physical Windows (VERIFICATION.md) |
| Website download page | Offers Beta 3 (the audit) | — | — | Links checked live by the audit |
| Google Play, Closed testing - Alpha | Yes | None known | — | Opt-in install and in-place upgrade **not tested** |
| Amazon Live App Test (Fire TV) | Live | None known | — | Beta Hub install **not tested** |

## 3. Observations

| ID | When (UTC) | Who / environment | Version, code | Platform, device | Source of install | Workflow | Expected | Actual | Evidence | Kind of finding | Issue | Severity, disposition |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| O-001 | 2026-12-02 09:11:45 to 09:15:52 | The owner | 0.9.0-beta.3 (`7113a04`) | Windows 11, development PC, 2560×1440, hardware decoding (d3d11) | The candidate's installer | Start (twice), play local films | Starts, opens the existing library, plays | Started twice; two playbacks, direct play, video and audio preserved; no error in the log | `%LOCALAPPDATA%\Reflux\reflux.log` (read 2026-12-02); installed version from the uninstall registry: 0.9.0-beta.3 | Usage (owner), no defect | — | — |
| O-002 | Log of 2026-11-22 20:37:47 (read 2026-12-02) | The owner | 0.9.0-beta.2 (`ff98a0d`) | Windows 11, development PC | GitHub (Beta 2) | Start two minutes after an interrupted download | Library refresh succeeds | "Refreshing the library failed", `SQLITE_BUSY_SNAPSHOT` | Same log | Confirmed, **already known**: B2-008 cites this very line; fixed in Beta 3's source (`BEGIN IMMEDIATE`, `LibraryDriver.kt`) | [B2-008](PERSONAL-BUG-REGISTER.md#b2-008) | Beta 2 only; Beta 3's fix still needs physical acceptance |
| O-003 | Event log 2026-11-18 to 2026-11-19 (read 2026-12-02) | The owner's PC | 0.9.31 (Beta 1 and development builds); `java.exe` 21.0.12 | Windows 11, development PC | — | — | — | Six `APPCRASH` `0xc0000374` (heap corruption, `ntdll.dll`): `Reflux.exe` 11-18 12:08, 11-19 18:07, 18:37, 19:34 (local time); `java.exe` 11-19 18:42 (two). B-050 records only the two of 11-19 when the controller was switched off. **None since 2026-11-19**, Beta 2 and Beta 3 included | Windows Application log, events 1000/1001; WER ReportArchive | Confirmed, **known** (B-050); one more occurrence (11-18) recorded there | [B-050](../../BETA-BUG-TRACKER.md#b-050) | Not Beta 3 |
| O-004 | 2026-12-02 | Hosted CI | `main` at `4d795de` | GitHub Actions | — | CI on `main` | Green, as on `beta-3` | Red: B-123 (section 5) | Run logs | CI infrastructure, not the product | [B-123](../../BETA-BUG-TRACKER.md#b-123) | Low; the owner decides the cache operation |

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
- **Proposed minimal diagnostic (not implemented; awaits the owner):** add `-XX:ErrorFile=<data folder>\crash\hs_err_pid%p.log` to the packaged JVM options (desktop `jvmArgs`), and list that folder in the support report, so that any recurrence among testers is captured. No change to rendering. Corrective options remain OD-16's: (a) wait and report upstream (recommended), (b) OpenGL on Windows (needs measurement), (c) accept.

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
- **Workflow (separate change, the owner's):** do not save the Gradle home from a failed job (setup-gradle's `cache-write-only`/conditions, or `gradle-home-cache-cleanup` with a save only on success), and narrow restore-key fallback so one job cannot seed another.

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

## 7. Change log

- 2026-12-02: opened. Window status, distribution, O-001 to O-004, device matrix, B-061 re-read, B-123 cause chain corrected, personal issue table.
