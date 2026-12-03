> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Session handover: Beta 3 released and audited (2026-12-02)

**Status since this handover (2026-12-02):** Beta 3 is qualified for beta distribution and its milestone complete, on the developer's decision ([BETA-3-QUALIFICATION-DECISION.md](BETA-3-QUALIFICATION-DECISION.md)); the testing window below is no longer a condition. RC 1 is in planning only ([RC-1-PLAN.md](../../roadmap/releases/rc-1/README.md)). Where this handover differs, those documents win.

For a completely fresh session. Nothing here needs the earlier chat. The audit this rests on: [BETA-3-FINAL-AUDIT-2026-12-02.md](BETA-3-FINAL-AUDIT-2026-12-02.md). Where a fact has a more authoritative home, that home is linked and wins.

**This session's mandate is complete. All further development happens in a fresh session with its own mandate. No Beta 4 or RC 1 work was started.**

## 1. Project identity

| | |
| --- | --- |
| Product | Reflux: a universal, local-first media player (films and shows from folders, Jellyfin, Plex, SMB, WebDAV), free and open source, GPL-3.0-or-later |
| Repository | https://github.com/Rifaque/reflux (public). Branches: `main` (released state) and `beta-3` (work). No others |
| Version | `0.9.0-beta.3`, Android versionCode 90033, **released 2026-12-02** |
| Stack | Kotlin; Compose Multiplatform UI (`ui`, `design`) on desktop (Windows, Linux; Skiko) and Android (phone, tablet, Android TV / Google TV, Fire TV: one package `dev.rsxdevelops.reflux`); playback: libmpv on desktop (bundled on Windows, the distribution's on Linux), Media3 on Android; SQLDelight/SQLite local state; Trakt for metadata (optional); Gradle; GitHub Actions; the website is a static Vite build in `website/`, deployed by Vercel from `main` |
| Gradle modules | `core`, `library`, `design`, `sources:local`, `sources:jellyfin`, `sources:webdav`, `sources:smb`, `sources:plex`, `playback:mpv`, `metadata:trakt`, `ui`, `desktop:engine`, `desktop:app`, `tools:cli`, `android:app` (settings.gradle.kts). Also: `website/`, `release/` (store and publication records), `store-assets/`, `tools/release`, `tools/ci` |
| Start here | [AGENTS.md](../../../AGENTS.md) (rules for every agent), [CLAUDE.md](../../../CLAUDE.md) (status, machines), [README.md](../../../README.md#documentation) (which document is authoritative for what) |
| Product status | [docs/ROADMAP.md](../../ROADMAP.md) (V1.0 criteria) |
| Beta programme | [docs/release/BETA.md](../../release/BETA.md) (builds, exit, beta operations, triage) |
| Every issue | [docs/BETA-BUG-TRACKER.md](../../BETA-BUG-TRACKER.md); the owner's own issues: [PERSONAL-BUG-REGISTER.md](PERSONAL-BUG-REGISTER.md) |
| Evidence | [docs/verification/VERIFICATION.md](../../verification/VERIFICATION.md) |
| Decisions | [docs/decisions/DECISIONS.md](../../decisions/DECISIONS.md) |
| Release process | [docs/release/RELEASE.md](../../release/RELEASE.md), [VERSIONING.md](../../release/VERSIONING.md), [BETA-3-RELEASE-RUNBOOK.md](BETA-3-RELEASE-RUNBOOK.md), `release/google-play.md`, `release/amazon-appstore.md` |
| Beta 3 programme | [MASTER-PLAN.md](MASTER-PLAN.md), [PHASE-STATUS.md](PHASE-STATUS.md), [PHASE-4-REPORT.md](PHASE-4-REPORT.md) |

## 2. Final Beta 3 state

| | |
| --- | --- |
| Candidate | `7113a046decb23af0d177d244e8c6d77b7ec9f1d`; Release run **46826961179** (candidate); CI **46826944804** (18 of 18 jobs green) |
| Promotion | Release run **46856456836**: no rebuild; tag and candidate the same commit; every file re-verified |
| Tag | `v0.9.0-beta.3` (annotated, `49eb2f0`) → `7113a04` |
| Distributed | Exactly the candidate's files (SHA-256 in the audit, section 3 C). No replacement build exists |
| Corrections | **None to code or release.** The audit changed documents only |
| `origin/main` | `4d795de` "release: record 0.9.0-beta.3" (the candidate plus the publication record and documents) |
| `origin/beta-3` | `c54ba0b` at the audit's start |
| Local `beta-3` | The audit's documents commit on top of `c54ba0b`, **not pushed** (pushing needs the owner's word: the mandate allowed pushes only for a confirmed correction). See section 9 |
| Local `main` | Stale at `0420a79`; unused; do not build from it. `git switch main && git merge --ff-only origin/main` if needed |
| Archives | `Documents/Reflux-release-archives/0.9.0-beta.3-candidate-46826961179/out/` (**the** candidate). `…-candidate-46813608139/` is the **superseded** `9b03ce7` build with the same file names: never use it; verify any file against the published `SHA256SUMS`. Run artifacts expire on GitHub 2026-12-16 |

## 3. Testing and qualification

| What | Where | Kind | Result |
| --- | --- | --- | --- |
| Full Gradle check, Windows | Development PC | Physical | 1,846 / 0 failed (`8a41dcb`); 1,847 / 1 failed, fixed (B-120) |
| Window suite, final code | Development PC | Physical | 139 of 140; B-121 (environment) |
| Hosted CI on the candidate | GitHub | Hosted | 18 of 18 jobs green |
| Linux full check and window suite | Docker Ubuntu 24.04 | Container | Green |
| Linux tarball | Ubuntu 22.04/24.04, Debian 12, Fedora 41, Arch | Container | Starts, menu entry |
| Linux desktop session | `Reflux-QA-Ubuntu-26.04` | VM | Dock, launches 50/50, closes 47/47 with playback |
| Installer and 50 closes | Development PC | Physical | Pass |
| Android walks | `Reflux_TV`, `Reflux_Phone`, `Reflux_Tablet`, `Reflux_Tablet7` | **Emulator** | Green |
| Fire TV | Stick 4K Plus | Physical, instrumented builds | Group B, sounds, B-119, Quick View timing |
| Owner's acceptance | The owner's Windows, candidate installed | Physical, human | Installer, sounds, motion accepted |

**Not tested:** physical Google TV (none exists); Pad 7 and Nothing Phone on the final code; a physical Linux desktop; a human with a controller on the final build; Android upgrade 90032 → 90033 in place; upgrade keeping profiles and downloads; installs through Play's opt-in and Beta Hub; Windows 10; Narrator, high contrast, 150–200 %; Trakt live; Jellyfin at two addresses (OD-9).

## 4. Bug and issue state

- **Next free ID: B-124** (B-123 was entered by the audit). Features: F-009 onward.
- **Open, not blocking:** B-061 (High, provisional: a Windows Skia crash, once; OD-16), B-108, B-088/B2-012, B-094, B-101, B-107, B-121, B-122, B-123, B-006, B-022.
- **Deferred:** B-056 (the owner), F-003 (no release), F-005; **V1.1:** B-027, B-038, B-040 (not to be built without the owner).
- **The owner's personal issues:** 19; 0 closed with all acceptance evidence; B2-013, B2-014 open by the owner's word; B2-002, B2-012, B2-015 blocked on evidence; the rest implemented in source with acceptance open (PHASE-STATUS.md).
- **Feature acceptance:** F-007, F-008 accepted by the owner (2026-12-02); F-006 not.
- **No Beta 3 tester report exists yet.** New reports go into the tracker with the next free ID (BETA.md, "Beta operations", triage levels).
- The full register with severity and disposition: the audit, section 4.

## 5. Release and distribution state

| Channel | Generated | Uploaded | Published / live | Installed by testers |
| --- | --- | --- | --- | --- |
| GitHub | Yes | Yes (7 assets) | **Pre-release**, 2026-12-02 10:13:47 UTC | Downloads 4–6 per asset when read (who: unknown) |
| Website (https://reflux.rsxdevelops.dev/download) | — | — | **Production offers Beta 3** (installer, zip, tarball, SHA-256), links 200 | — |
| Google Play | AAB 90033 | Yes | **Closed testing - Alpha, published** "Released on Dec 2 3:43 PM"; managed publishing **on**; production untouched | "Available to 0 users" when read |
| Amazon Appstore | APK 90033 | Yes | **Live App Test 1 "Test in-progress"**, Fire TV only, tester group Reflux | Not known |
| Owner's Windows PC | — | — | — | **The candidate's installer** (log: `7113a04`) |
| Owner's Android and Fire TV devices | — | — | — | Not checked; development builds were used for walks |

**Pending, the owner's:** announcing Beta 3 to testers (BETA.md, "Beta operations"); recruiting to 12+ opted-in Play testers for the 14-day clock; deleting `C:\rinst-tools`; the two orphaned `emu.sh` scripts (left running by the owner's decision); pushing the audit's documents commit.

## 6. Decisions and constraints

**Decided by the owner (DECISIONS.md is the record):** Beta 3 released (2026-12-02); the installer, sounds and motion accepted; Windows unsigned until G-WIN; a Windows installer beside the zip; Start keeps opening Sources on rails and televisions (OD-3); a second launch brings the existing window forward (OD-2); defaults: interface haptics off, controller rumble off (F-006), video haptics off, statistics off; Trakt as metadata provider; GPL-3.0-or-later; B-056 deferred; F-003 deferred with no release; V1.1's B-027/B-038/B-040 not without the owner.

**Explicitly deferred or open (the owner's):** OD-4 (keyboard and PIN pad requirements), OD-5 (CachyOS acceptance), OD-6, OD-9 (Jellyfin two addresses), OD-10 (device availability), OD-13, OD-16 (B-061), OD-17 (B-108), OD-18, OD-19; G-WIN; Linux formats; a physical Google TV; Watch Next certification; Beta 4 versus RC 1.

**Never without the owner's explicit word for that action:** pushing, merging, pushing `main`, tagging, releasing, publishing, changing a store console or a tester track, changing versions or versionCodes (VERSIONING.md), force-pushing or rewriting history, deleting branches or tags, changing signing keys, secrets or credentials, touching the owner's real data or the Pad 7's PIN. Never add AI attribution to commits or records (CLAUDE.md). Never report emulator, VM or container results as physical. Never drive the owner's desktop or devices while they are in use.

## 7. Next-session starting point

**Recommended next milestone: RC 1, after Beta 3's testing window** (the audit, section 8). Beta 4 only if that window yields a blocker or critical fix (BETA.md's rule for a new beta). **The owner decides**; do not assume.

**Proposed first tasks (once the owner chooses and gives a mandate):**
1. Reconcile again: `git fetch`, compare `beta-3`/`main`/tag to this document; read the tracker for new tester reports; read both consoles (read only).
2. Physical qualification of the **released** build: Play opt-in install and an in-place upgrade 90032 → 90033 on the Nothing Phone and the Pad 7 (keeping library, profiles, sources, downloads); Beta Hub install on the Fire TV stick; the owner's Ubuntu laptop; a controller in a human hand.
3. Triage Beta 3 reports into the tracker.
4. For RC 1: the RC entry list (ROADMAP.md, "Beta maturation", step 3; criteria 16, 17).
5. For Beta 4: only the fixes that justify it; then the release workflow's candidate mode, never a hand build.

**Subsystems to inspect first:** `desktop/app` (window, Skiko: B-061), `playback` (libmpv on Linux: B-108; Media3: B-088), `.github/workflows/ci.yml` and `release.yml` (B-122, B-123 behaviour), `tools/release/` (`release.py`, `release-preflight.sh`), `website/scripts/check-links.mjs`.

**Known risks:** `main`'s CI is red (B-123: a cached Gradle state; clearing it needs the owner); no tester exposure yet; Android in-place upgrade untested; B-061; the look-alike superseded archive; external CI dependencies.

**Questions for the owner:** Beta 4 or RC 1, and when Beta 3's window ends; OD-16 (B-061); G-WIN; whether to acquire a physical Google TV; B2-013/B2-014 acceptance; OD-9; whether to push the audit's documents commit to `origin/beta-3`; whether to clear `main`'s Gradle cache entries for `4d795de` and re-run CI (B-123).

## 8. Machines

As in CLAUDE.md, "Testing environment". At the audit: no Android device attached over USB (`adb devices` empty); the emulators were not running; the two orphaned `emu.sh` processes from the overnight run are left as they are by the owner's decision.

## 9. Session closure

- Code changed: **none**. Candidate: **unchanged**. Releases, store tracks, tester distribution: **untouched by the audit**.
- Commits by the audit: one documents commit on `beta-3`, **not pushed**. Its hash: `git log -1 beta-3`.
- **This session has completed its mandate. All future development is to happen in a fresh session. No Beta 4 or RC 1 implementation was started.**
