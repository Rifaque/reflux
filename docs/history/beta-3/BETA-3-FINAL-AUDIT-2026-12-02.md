> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Beta 3 final audit (2026-12-02)

The owner's final mandate of the session of 2026-12-02: audit Beta 3 (`0.9.0-beta.3`) after its release, correct only what is genuinely necessary, assess its exit, and hand over. Every result below was checked again in this audit unless it says it was read from an earlier record; where it was read, the record is named. Kinds of evidence are named as in the protocol: physical, emulator, VM, container, hosted (CI), static.

The handover for the next session: [SESSION-HANDOVER-2026-12-02.md](SESSION-HANDOVER-2026-12-02.md).

**Superseded in its verdict (2026-12-02):** the developer qualified Beta 3 for beta distribution ([BETA-3-QUALIFICATION-DECISION.md](BETA-3-QUALIFICATION-DECISION.md)). This audit judged Beta 3 against BETA.md's exit to 1.0 and tester exposure, which are not Beta 3's gates. Its findings of fact stand; it is kept unchanged as the record of its day.

## 1. Executive summary

| | |
| --- | --- |
| **Beta 3 status** | **Released and in testing since 2026-12-02** (about 15:43 IST): GitHub pre-release, the website, Google Play Closed testing - Alpha (published), Amazon Live App Test (live) |
| **Release integrity** | **PASS.** The distributed files are the frozen candidate's, byte for byte, signed and attested to `7113a04` and run 46826961179 |
| **Code changed by this audit** | **No.** No source, build or release file changed. Only documents |
| **Candidate identity** | **Unchanged.** `7113a04`, run 46826961179; the tag points at it; nothing was rebuilt, replaced or re-uploaded |
| **Exit verdict** | **FAIL (exit not yet justified): no open blocker or critical defect is known, but the evidence the documented exit needs does not exist yet** (section 7). This is a statement about evidence, not a defect found in the build |
| **Recommendation** | **RC 1, after Beta 3's testing window**: at least a week without a new critical report and the physical qualification below. Beta 4 only if that window produces blocker or critical fixes, as BETA.md's rule for a new beta says (section 8) |
| **Major findings** | (1) No tester has yet run Beta 3 (Play read "Available to 0 users"); (2) physical qualification gaps: Google TV (no device), Pad 7, Nothing Phone, a physical Linux desktop, controllers on the final build; (3) B-061, a provisional High crash on Windows (one occurrence, Skia after a Direct3D failure), still Investigating; (4) none of the owner's 19 personal issues is closed with all its acceptance evidence; (5) CI on `main` after the release is red: one Linux UI shard cannot resolve a Gradle plugin after restoring its cached Gradle state, 2 of 2 attempts, before any test runs (B-123; CI only, the same code passed on `beta-3` and on the candidate); (6) documentation drift corrected: the roadmap's status, PHASE-STATUS's repository table and OD-11/OD-12, the tracker's B-074 row, F-007/F-008's acceptance |

## 2. Verified release identity

| | Value | How verified |
| --- | --- | --- |
| Version | `0.9.0-beta.3` (Windows 0.9.33, Linux 0.9.0~beta.3, channel beta) | `manifest.json`; `aapt2 dump badging` |
| Android versionCode | **90033**, package `dev.rsxdevelops.reflux`, versionName 0.9.0-beta.3, minSdk 26, targetSdk 36, not debuggable | `aapt2 dump badging` on the archived APK |
| Tag | `v0.9.0-beta.3`, annotated (tag object `49eb2f0`), on `7113a046decb23af0d177d244e8c6d77b7ec9f1d` | `git cat-file -p`, `git ls-remote` |
| Candidate commit | `7113a04`, tree `59d398c8e578…`, "docs(changelog): B-119 in 0.9.0-beta.3's notes" | `git show` |
| Candidate CI | **46826944804**: success; all 18 jobs success (Check on Windows and Ubuntu, Android, 8 UI shards and their aggregation, desktop window tests, website, release tools and links, secret scan, workflow lint) | `gh run view` (jobs) |
| Candidate release run | **46826961179** (`workflow_dispatch`, candidate): the three build jobs success; the three promotion jobs skipped, as a candidate run's mode requires | `gh run view` |
| Promotion run | **46856456836**: promote, draft and independent verification success; the three build jobs skipped (no rebuild) | `gh run view` |
| Candidate archive | `Documents/Reflux-release-archives/0.9.0-beta.3-candidate-46826961179/out/`: present, 9 files | Listed and hashed in this audit |
| **Another archive of the same name pattern** | `0.9.0-beta.3-candidate-46813608139/out/`: the **superseded** candidate built from `9b03ce7` before B-119's fix. Its files have **the same names**. It was never promoted or distributed | Its `manifest.json` reads `9b03ce7…`; the checkpoint records it as superseded |
| Distributed build | The 46826961179 files, unchanged: the GitHub pre-release's seven assets; the AAB to Google Play; the APK to Amazon | Section 3, C |

## 3. Audit results

### A. Repository integrity: **PASS**

- `beta-3` = `origin/beta-3` = `c54ba0b` at the audit's start; working tree clean; no stash. `main` = `origin/main` = `4d795de` (the publication record); `main` is an ancestor of `beta-3`. The local `main` branch is stale at `0420a79` (behind 130); it is not used and was not moved.
- Since the candidate `7113a04`, `beta-3` holds 12 commits. Outside `docs/` and Markdown they change exactly two files: `tools/release/release-preflight.sh` (the read-only preflight, added after the candidate, never part of a build) and `release/published/0.9.0-beta.3.json` (the publication record, **byte-identical** to the candidate's `manifest.json`, `cmp`). No product source changed after the candidate.
- Tags `v0.9.0-alpha.2`, `v0.9.0-beta.1`, `v0.9.0-beta.2`, `v0.9.0-beta.3`; none moved.
- Documentation drift found and corrected in this audit (section 5): ROADMAP.md's status still described Beta 1 in testing and Beta 2 as current; PHASE-STATUS.md's repository table and OD-11/OD-12 described the state before the release; the tracker's B-074 backlog row said Investigating while its entry says Fixed in source; F-007/F-008's status did not record the owner's acceptance.

### B. CI and automated verification: **PARTIAL**

| Run | Commit | Result | Note |
| --- | --- | --- | --- |
| CI 46826944804 | `7113a04` (candidate) | **Success**, 18 of 18 jobs | The candidate's gate |
| CI 46845294139 | `3dc8764` (documents) | Failure: the website's external link check only | **B-122**: github.com answered 503 for three existing pages |
| CI 46859162393 | `4d795de` (`main`, the record) | **Failure**, attempts 1 and 2: "UI tests (ubuntu-24.04, shard 4)" at plugin resolution (no test ran), and the two jobs that depend on it; 15 other jobs success | **B-123** |
| CI 46859867822 | `c54ba0b` (`beta-3`, documents) | **Success**, 18 of 18 jobs | The same code and build files as `main` |
| Rehearsals 46859162444, 46859867929 | `4d795de`, `c54ba0b` | Success | |
| Runs 46859156317, 46859156350 | `4d795de` on `beta-3` | Cancelled | Superseded by the next push (each workflow cancels an earlier run of its branch; the release workflow never cancels a candidate) |

- **Skips explained:** in a candidate run the promotion jobs are skipped; in a promotion run the build jobs are skipped. Both by the workflow's mode conditions (`release.yml`). No unexplained skip.
- **Coverage:** the UI tests run as one plan of four shards on both Ubuntu and Windows, with an aggregation job that checks every test ran once ("UI tests, every one once": success on the candidate).
- **Risks, not redesigned:** the website's external link check depends on github.com answering automated requests (B-122; twice in this programme, OD-21); a Gradle home restored from the cache can leave a job unable to resolve a plugin (B-123: `main`'s CI stays red until the owner approves clearing those cache entries or a workflow change). Both turn red without a product fault. `main`'s CI before the release was red on the secret scan and Windows libmpv (OD-11); `main` now carries the candidate's code, whose CI is green.

### C. Artifact integrity: **PASS**

| File | Bytes | SHA-256 (archive = manifest = GitHub digest) | Attestation |
| --- | --- | --- | --- |
| `reflux-0.9.0-beta.3-windows-x64-setup.exe` | 92,642,325 | `579f6abf…9bd61c` | `7113a04`, run 46826961179 |
| `reflux-0.9.0-beta.3-windows-x64.zip` | 107,570,713 | `141252e0…9da00` | `7113a04`, run 46826961179 |
| `reflux-0.9.0-beta.3-linux-x64.tar.gz` | 92,895,771 | `af2c0e4a…59a974` | `7113a04`, run 46826961179 |
| `reflux-0.9.0-beta.3-libmpv-source.tar.xz` | 62,568,712 | `53853ac9…1c9bfa` | Byte-identical across runs; its attestations include run 46826961179 |
| `reflux-0.9.0-beta.3-android.aab` | 11,966,830 | `d49bda0e…72fd83e` | `7113a04`, run 46826961179 |
| `reflux-0.9.0-beta.3-android.apk` | 6,815,593 | `d79c76a5…fa6f8f` | `7113a04`, run 46826961179 |

- `sha256sum -c SHA256SUMS`: 4 of 4 OK; every file against `manifest.json` (hash and size): 6 of 6 OK. `manifest.json`, `provenance.intoto.json` and `SHA256SUMS` equal the release's assets by digest.
- **Android signing:** `apksigner verify`: APK Signature Scheme v2, one signer, certificate SHA-256 `288c3810…3b1370`, equal to the repository variable `REFLUX_UPLOAD_CERT_SHA256`. The AAB's signature was checked by `release.py verify` in Phase 4 (read from VERIFICATION.md) and accepted by Play.
- **Windows:** unsigned by decision (G-WIN, RELEASE.md). **Linux:** no signature by design.
- **Mixing:** none. Every distributed file is from run 46826961179. The superseded 46813608139 archive (`9b03ce7`) is a mixing risk only by its file names (section 6).
- **Distributed versus generated:** distributed: the GitHub pre-release's seven assets (downloads when read: 4 to 6 each); the AAB (Play); the APK (Amazon). Generated and archived only: nothing else of this candidate. The superseded candidate: generated and archived, never distributed.

### D. Installation and upgrade: **PARTIAL**

| Check | Environment | Result | Source |
| --- | --- | --- | --- |
| The candidate's installer, fresh, silent install and uninstall; 50 launches and closes | Physical Windows 11 | Exit 0; 50 of 50 opened and exited; uninstall exit 0 | VERIFICATION.md, "Beta 3 Phase 3 and Phase 4" |
| Installer: update in place, downgrade refused, cancel and kill midway, locked file, running Reflux, refused folders, uninstall keeps the library | Windows 11 | Passed | RELEASE.md, "The Windows installer"; Phase 4 report |
| The owner's installed build | Physical Windows 11 (the owner's) | The candidate's installer; log "Reflux 0.9.0-beta.3 (7113a04) started"; it opened the owner's existing library; accepted by the owner | DECISIONS.md, 2026-12-02 |
| Upgrade from Beta 2's library | Windows 11 | A library made by Beta 2's CLI read unchanged by Beta 3 (films, shows, sources); schema 8 before and after; Beta 2 reads it again | VERIFICATION.md |
| Linux tarball | Containers: Ubuntu 22.04, 24.04, Debian 12, Fedora 41, Arch | Starts with and without libmpv; menu entry written and removed | VERIFICATION.md |
| The candidate's APK | `Reflux_TV`, `Reflux_Phone` **emulators** | Installs, 90033, not debuggable, starts on first-run, no crash | VERIFICATION.md |

**Missing, and why it matters:**
1. **Android upgrade 90032 → 90033 in place**, with the store build over the store build, keeping library, profiles, sources and downloads: not run on any device or emulator. It is what every Play and Amazon tester does. The schema is unchanged (8), which lowers the risk; it does not replace the test.
2. **Upgrade keeping profiles, downloads and settings** (criterion 11): the Beta 2 test covered the library and sources only.
3. **An install through the real channels** (Play's opt-in, Amazon's Beta Hub) on a device: not done.
4. **Windows installer over an existing zip install, and at 150 to 200 % and on Windows 10:** not seen.
5. Nothing destructive was run on the owner's data in this audit.

### E. Platform qualification: **PARTIAL**

| Platform | Strongest evidence for Beta 3's code | Kind | Gap |
| --- | --- | --- | --- |
| Windows 11 | Full checks (1,846 and 1,847 tests); window suite 139 of 140 (B-121, environment); packaged and installed builds; the owner's acceptance | **Physical** | Windows 10; 150–200 %; Narrator; closes with a film playing from a real process |
| Linux | Containers (five distributions), Ubuntu 26.04 VM (dock, menu, launches, closes) | **Container, VM** | **No physical Linux desktop** (the owner's Ubuntu laptop); B-108 |
| Android phone | `Reflux_Phone` walks; keyboard walk 20 of 20 | **Emulator** | **Nothing Phone (2a) not used in Beta 3's final verification**; B-088/B2-012 blocked |
| Android tablet | `Reflux_Tablet`, `Reflux_Tablet7` walks | **Emulator** | **Xiaomi Pad 7 not used**: HyperOS, its install prompt, real touch, the PIN path untested on the final code (substituted by the owner's authorisation) |
| Android TV / Google TV | `Reflux_TV` every walk; B-119 | **Emulator only** | **No physical Google TV device exists in the project**; Watch Next certification not done |
| Fire TV | Stick 4K Plus: Group B, sounds, surfaces, B-119, Quick View timing | **Physical** (one device), **debug/instrumented builds** | The released APK not installed on the stick through Beta Hub; one Fire TV model only; B-094 |

Builds exist for every platform; that is not qualification. Criterion 7 and 12 of the V1.0 criteria (physical hardware on every target) are not met.

### F. Functional qualification: **PARTIAL**

Read from the phase records (closeouts, VERIFICATION.md, the tracker), not re-run in this audit:

| Area | Evidence | Kind | Open |
| --- | --- | --- | --- |
| Startup, navigation, focus, keyboard, remote, controller | Focus suites (126 of 126), Group B walks, scripted controller on Windows | Harness, emulator, physical Fire TV, physical Windows (scripted) | **No human with a physical controller on the final build** (B2-009, 013, 014, 017–019 acceptance open) |
| Large libraries, Quick View | B2-010: Fire TV cold median 815 ms, warm 239 ms on 171 episodes; Pad 7 192 ms (Phase 2) | Physical | — |
| Local media, SMB, WebDAV | Automated suites; earlier phases | Automated | No new live check in Beta 3 |
| Jellyfin, Plex | B2-004 and B2-016 fixed with live throwaway servers and automated tests | Automated, emulator, packaged Windows | **B-003 / OD-9** (one server at two real addresses) not run; two real devices pending |
| Trakt metadata | Recorded response shapes; the live check is the owner's | Automated | Live provider run not re-recorded for Beta 3 |
| Playback, controls, mini-player | Window tests, VM closes with playback 47 of 47, B-090/B-113/B-115 fixed | Harness, VM, physical Windows | B-056 (deferred), B-061 (crash, Investigating), B-108 (Linux audio) |
| Continue Watching, progress | B2-004 | Automated, live throwaway server | Devices pending |
| Profiles, privacy | Statistics off and unsendable (F-004 foundation); no change in Beta 3 | Automated | — |
| Accessibility | TalkBack 0 wrong (emulator); `DesktopAccessibilityTest` | Emulator, harness | Narrator, high contrast unseen |
| Desktop install and identity | B2-001 (taskbar name), B2-011 (Linux dock), installer | Physical Windows, VM | Ubuntu laptop |
| Website downloads | Production page offers the three desktop files with the candidate's SHA-256; links 200 | Hosted (checked live) | — |

### G. Outstanding issues

Every unresolved item in [the tracker](../../BETA-BUG-TRACKER.md) and the [personal register](PERSONAL-BUG-REGISTER.md), IDs preserved. Section 4 below is the register.

## 4. Defect and issue register (unresolved)

| ID | Description | Severity | Reproducibility | Platforms | Status | Blocks Beta 3 exit? | Deferrable? |
| --- | --- | --- | --- | --- | --- | --- | --- |
| **B-061** | Desktop app ended in Skia's native code when Direct3D failed during a resize | **High, provisional** (a crash) | Once, after 11 h 43 min; not reproduced | Windows | Investigating; OD-16 (wait for Skiko, OpenGL, or accept) | Not by itself (one occurrence, cause outside Reflux's code), but it is the most serious open item; a second occurrence would be critical | Owner's decision (OD-16) |
| B-108 | Linux: with the sound server away, libmpv can take the card through `sndio` | Normal | VM | Linux | Investigating; OD-17 | No | Yes, until a physical Linux check |
| B-088 / B2-012 | Android: a film in a small box with black on all sides | Normal (unconfirmed) | Not reproduced; needs the owner's film and phone | Android phone | Blocked (no device, no film) | No | Yes, until evidence |
| B-094 | Fire TV: playback from a chosen path intermittently does not start in an instrumented test | Normal | Intermittent, test only | Fire TV | Open (unattributed) | No | Yes |
| B-101 | Once, a closed Reflux stayed running without a window | Normal | 1 of 2 once; not since (VM 47/47, Windows 50/50) | Linux (VM) | Open (not reproduced) | No | Yes |
| B-107 | `SilentSourceTest` failed once in CI | Low (test) | Not in 54 runs | CI | Open (intermittent) | No | Yes |
| B-121 | A window test cannot minimise its window with this PC's displays | Low (environment) | Always, on this PC's present layout | Windows (test) | Open (environment) | No | Yes |
| B-122 | Link check fails when github.com answers 503 | Low (external) | When GitHub throttles | CI | Open (external) | No | Yes |
| **B-123** | On `main`, a UI shard cannot resolve `app.cash.sqldelight` 2.4.1 after restoring its cached Gradle state | Low (CI only) | 2 of 2 on `main` | CI | Open (investigating; probable cause, not proven) | No (the product's CI is green on `beta-3` and the candidate) | Yes; clearing the cache needs the owner |
| B-006 | Metadata and search latency | Normal | Measured | All | Investigating (search part fixed) | No | Yes |
| B-022 | Windows startup slower than Android | Low | Measured | Windows | Investigating (no optimisation justified) | No | Yes |
| B-056 | Brief blank on closing the mini-player | Low | Seen | Windows | Deferred by the owner | No | Yes (decided) |
| B2-013, B2-014 | The Reflux keyboard and PIN pad (B-085, B-086) | — (acceptance) | — | All | **Open by the owner's word** | Owner's call | Owner's call |
| B2-002, B2-015 | VirtualBox audio; touchpad momentum | — | Not reproduced / needs hardware | Linux VM; Windows, Linux | Blocked on evidence | No | Yes |
| B2-001, 003–011, 016–019 | The owner's other personal issues | — | — | Various | **Implemented in source; acceptance open** (0 of 19 closed with all acceptance evidence; PHASE-STATUS.md) | Their physical acceptance is part of qualification | Partly |
| F-006 | Controller rumble off by default | — | — | All | In source; not accepted (no controller in hand) | No | Yes |
| F-003, F-004, F-005; B-027, B-038, B-040 | Feature requests and V1.1 work | — | — | — | Deferred / not started / V1.1 | No | Yes (decided) |

No open issue is classified blocker or critical under BETA.md's triage. **No Beta 3 tester report exists yet**, so the register cannot yet contain Beta 3's real-world findings.

## 5. Corrections made

**No source or release changes were necessary. The Beta 3 candidate remains unchanged.**

Documents only (one commit, local, not pushed: section 9 of the handover):

| File | Change | Why |
| --- | --- | --- |
| `docs/release/beta-3-execution/BETA-3-FINAL-AUDIT-2026-12-02.md` | New: this report | The mandate |
| `docs/release/beta-3-execution/SESSION-HANDOVER-2026-12-02.md` | New: the fresh-session handover | The mandate |
| `docs/ROADMAP.md` | "Where Reflux is" and "The path" brought to Beta 3; the earlier wording kept | The one source of product status was two releases behind |
| `docs/release/beta-3-execution/PHASE-STATUS.md` | Repository table; OD-11, OD-12 answered by the release | Described the state before the release |
| `docs/BETA-BUG-TRACKER.md` | B-123 entered; B-074's row matched to its entry; F-007/F-008 acceptance; changelog line | Consistency and new evidence |
| `docs/verification/VERIFICATION.md` | The audit's checks | Record of what ran |
| `CLAUDE.md`, `docs/release/BETA.md` | Pointers to the audit and handover; next free ID | Where a new session starts |

## 6. Remaining risks and limitations

1. **No tester exposure yet.** Beta 3 has been available for hours; Play read "Available to 0 users". Everything about real-world behaviour is unknown.
2. **Physical coverage:** Google TV has never been tested on hardware; the Pad 7 and the Nothing Phone were not used for Beta 3's final code; Linux has only VM and container evidence; Fire TV is one stick with instrumented builds; no human-held controller on the final build.
3. **Upgrade in place on Android** (what every tester does) is untested; upgrade keeping profiles and downloads is untested on every platform.
4. **B-061** could recur as a crash on Windows during resizes when Direct3D fails.
5. **The two candidate archives share file names.** A file taken from `0.9.0-beta.3-candidate-46813608139` would carry Beta 3's name and `9b03ce7`'s code (without B-119's fix). Check the hash against the published `SHA256SUMS` before using any archived file. Renaming that folder is the owner's choice; this audit did not touch it.
6. **The run's artifacts expire on 2026-12-16** on GitHub; the local archive and the GitHub release's assets remain.
7. **CI** can turn red without a product fault: github.com for links (B-122) and a restored Gradle cache state (B-123). **`main`'s CI is red now** (B-123); clearing its cache entries is the owner's to approve.
8. **Play production access** needs 12 opted-in testers for 14 continuous days; the count is the console's and was not read in this audit.
9. **Windows builds are unsigned** (G-WIN open): SmartScreen may warn testers.
10. Not verified in this audit: Trakt live; Jellyfin at two addresses (OD-9); Windows 10; Narrator and high contrast; the installer at 150–200 %.

## 7. Beta 3 exit verdict: **FAIL (exit not yet justified)**

Judged against BETA.md's exit ("no open blocker or critical report, the V1.0 criteria hold, and the last beta ran a week without a new critical report") and the mandate's definitions:

- **No blocker or critical defect is known.** On that ground alone a CONDITIONAL PASS would be possible.
- **The evidence the exit needs does not exist yet.** Beta 3 has run for hours, not a week, with no tester report. The V1.0 criteria 7 and 12 (physical hardware on every target), 11 (upgrade keeping profiles and downloads), 15 (physical Linux), and 17 (G-WIN, Watch Next certification, store reviews) do not hold. None of the owner's 19 personal issues is closed with all its acceptance evidence.
- The mandate's FAIL includes "the available evidence is insufficient to justify exit". That is the case, so the verdict is FAIL, and it is not softened to produce a pass.

What the verdict does **not** say: that the build is defective, that the release was wrong, or that a Beta 4 is needed. The release itself (section 3, A to C) passes.

## 8. Recommended next milestone: **RC 1, after Beta 3's testing window**

A recommendation only; the owner decides.

**Why RC 1 rather than Beta 4:**
- BETA.md's rule: "A new beta is cut only when permitted fixes justify one (a blocker, a crash or data loss, security or privacy, a critical playback failure, a serious compatibility defect)". **Today no such fix is waiting.** Every open item is normal, low, external, deferred, or awaiting evidence. A Beta 4 now would have no scope that the rule permits.
- Every V1 function exists (ROADMAP.md, "What 1.0 is not"). What remains is proof (physical qualification, tester exposure, store reviews), which is RC 1's work: feature freeze, blocker fixes only, store submissions, targeted re-qualification.

**What must happen first, in either path (Beta 3's testing window):**
1. At least a week of Beta 3 in testers' hands with no new critical report; triage every report into the tracker.
2. The physical qualification the project can do: the Pad 7, the Nothing Phone, the Fire TV stick with the **released** build from Beta Hub, an upgrade 90032 → 90033 in place, the owner's Ubuntu laptop, a human with a controller.
3. Owner decisions: OD-16 (B-061), G-WIN (signing), the Google TV device question (criterion 12 requires one), OD-9 (Jellyfin at two addresses), B2-013/B2-014 acceptance.

**Beta 4 becomes right if** Beta 3's window produces a blocker or critical fix, or B-061 recurs, or an Android in-place upgrade loses data. Then Beta 4 carries those fixes only.

**RC 1 would need, beyond the window:** G-WIN decided and applied, Play's 12-tester 14-day clock, Watch Next certification, both stores' reviews, a physical Google TV, and the website's 1.0 state (ROADMAP.md, criteria 16 and 17).
