# RC 1 Part 7: closeout (2026-12-11)

**Part 7 is closed: completed with limitations; release publication postponed.** Part 7 qualified `1.0.0-rc.1`, built and verified a signed candidate, assessed every distribution channel and prepared the execution of a release. It did not execute one. The developer decided on 2026-12-11 to postpone publication until Linux distribution support has been expanded (Part 8) and a fresh release-readiness process has run (Part 9) ([the decision](../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)).

Part 7 did not fail. It produced a verified candidate and a detailed readiness baseline. What changed is the product's distribution scope: Reflux has a Debian-based installer and nothing equivalent for Fedora and RPM-based, Arch-based or immutable distributions, and the developer wants that settled before the authoritative release assessment.

## 1. What Part 7 was

Added by the developer on 2026-12-10 after Part 6, as the part that would release RC 1. Its plan: [PART-7.md](PART-7.md); its index: [README.md](README.md). It was renamed in the roadmap to **RC1 Qualification & Release Preparation Baseline** on closing; its files and anchors keep their names.

| Phase | What | Result | Record |
| --- | --- | --- | --- |
| 7.0 | Environment and release baseline | PASS WITH LIMITATIONS | [PHASE-0-RESULTS.md](PHASE-0-RESULTS.md) |
| 7.1 | Final qualification | PASS WITH LIMITATIONS; the `.deb` lifecycle BLOCKED (no root) | [PHASE-1-RESULTS.md](PHASE-1-RESULTS.md) |
| 7.2 | Candidate build and artifact verification | PASS WITH LIMITATIONS; no device tests | [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md) |
| 7.3 | Distribution readiness assessment | PASS WITH LIMITATIONS; Play production access pending, Amazon captures missing | [PHASE-3-RESULTS.md](PHASE-3-RESULTS.md) |
| 7.4 | Conditional go/no-go | **CONDITIONAL GO** | [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md) |
| 7.5 | Release execution handoff | **Prepared, not executed; superseded for execution** | [PHASE-5-HANDOFF.md](PHASE-5-HANDOFF.md) |

**No release was executed.** No tag, GitHub draft or release, store upload or submission, production deployment, merge to `main` or announcement was made in Part 7. `v1.0.0-rc.1` does not exist.

## 2. What Part 7 established (kept as evidence)

| Item | Value |
| --- | --- |
| Candidate version | `1.0.0-rc.1` (versionCode 1000061; Windows 1.0.61; Debian `1.0.0~rc.1`) |
| Source commit | `77f4aac703545b5b2e00701416171838bb01cabb` on `rc-1` |
| Candidate run | `48641121371` (`release.yml`, `candidate: true`; attempt 2 after a Maven Central HTTP 429 on attempt 1) |
| Hosted CI and rehearsal on that commit | CI 48630191839 (19 of 19 jobs); rehearsal 48630192178 (attempt 2) |
| Verification | Checksums independently recomputed, `release.py verify`, `gh attestation verify` on all seven package files, APK and AAB certificate equal to Beta 3's upload key, package metadata read: [evidence](../../../../verification/rc-1-part-7-release/README.md) |
| Smoke tests | Windows zip (physical, scratch profile) and Linux archive (Ubuntu QA VM): PASS |
| Release automation | Mapped: [RELEASE-TRIGGER-MAP.md](RELEASE-TRIGGER-MAP.md) |
| Risks | [RISK-REGISTER.md](RISK-REGISTER.md) |
| Tools | `tools/qa/deb-lifecycle.sh` (the `.deb` lifecycle, for a person with `sudo`) |

**The candidate's files and their expiry.** The `release` artifact of run 48641121371 was kept until **2026-12-24T20:47:54Z** (about 02:17 IST on 25 December). That is a historical fact about the artifact, not a deadline for anything: nothing in the revised plan needs to happen before it. When this closeout was written (2026-12-11, about 04:50 UTC) the artifact had not expired; after that instant it is gone, and **nobody should assume it is downloadable**. The `linux` and `libmpv` intermediate artifacts expire on other dates.

## 3. What remains incomplete or conditional

Unchanged from [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md) and the earlier reports; nothing was closed, downgraded or reinterpreted by this closeout.

- **The `.deb`'s lifecycle** (install, upgrade, removal, purge, reinstall) was never run on a candidate: it was blocked by the absence of `sudo` in the Ubuntu QA VM, and a throwaway root environment was refused by the session's permission check and not worked around.
- **No Fedora or RPM, Arch or immutable-distribution package exists.** The `.rpm` was excluded from RC 1 by decision (2026-12-04); this closeout's decision reverses that exclusion for the next release.
- **B-161** (NVIDIA-driven 4K HDMI full screen) is open, not reproduced in Part 6, not fixed.
- **B-165** (Linux sound breaking up, seen in a VM) is open; the VM condition was not re-run.
- **B-169** (phone Search with the mini-player open) is open, emulator only.
- **B-159 and B-168** are fixed and verified as Part 6 recorded them (Intel Arrow Lake; KWin nested), with their qualification limits.
- **Not verified physically:** the Windows installer's upgrade over Beta 3, the Android upgrade from Beta 3, Fire TV acceptance and RC 1 captures.
- **Google Play:** production access was pending and Open testing unavailable on 2026-12-11; the intended route for the eventual release is Open testing, not Production.
- **Amazon:** the route (Live App Test upcoming version or Release Tracks) is undecided; App Setup read "Incomplete".
- **Plex, VM suspend and resume, NVIDIA rendering, other Intel generations, physical KDE and CachyOS, sound-card timing, DualSense, B-061:** the limitations the reports list, unchanged.

## 4. Why the conditional go/no-go no longer stands

The CONDITIONAL GO assessed a release of the platforms RC 1 then had. It is **historical**, for three reasons:
1. It was a recommendation under conditions, not an approval, and the conditions were never met.
2. The scope it assessed is no longer the scope to be released: Part 8 will add Linux packages and support claims it never saw.
3. If application or packaging source changes (it will), the candidate it was about is no longer the candidate; the freeze that tied the verdict to `77f4aac` is over.

**Therefore:** the old go/no-go is not current approval; [PHASE-5-HANDOFF.md](PHASE-5-HANDOFF.md) is not current authorisation; the candidate is **not** automatically the candidate for the eventual release, and whether the eventual release is `1.0.0-rc.1`, a later RC or something else is [Part 9's](../part-9/PART-9.md#versioning) decision, from the actual history and source changes.

## 5. What carries forward

| To | What |
| --- | --- |
| [Part 8](../part-8/PART-8.md) | The `.deb` and its static checks and lifecycle script; the Linux archive; the Part 6 and 7 Linux evidence and limitations; the candidate's package facts as the Debian-family baseline; the trigger map for any new packaging jobs |
| [Part 9](../part-9/PART-9.md) | Everything else: the candidate procedure, the verification method (the evidence folder shows what a full check looks like), the store findings, the risk register as a starting point, the handoff as a worked example, the open decisions |

## 6. Repository state at closing

`rc-1` carries `reflux.version=1.0.0-rc.1` (the promotion commit `1b7d871`), while the published build is still `0.9.0-beta.3`. This closeout changes no version, source, workflow or script. Whether `rc-1` keeps that version during Part 8 is Part 8's first question ([PART-8.md](../part-8/PART-8.md#proposed-phases)); it is a documentation matter until then, not an instruction to change it.
