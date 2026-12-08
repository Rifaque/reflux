# RC 1, Part 4: results

The record of Part 4, Windows qualification ([the plan](RC1-PART-4-WINDOWS-QUALIFICATION.md)). Every result says its environment: **physical** (the Windows 11 development machine), **VM** (`Reflux-QA-Windows-11`, VirtualBox; never physical) or **hosted CI** (GitHub's runners, named by run). No serials, network addresses, user names or credentials.

Results are one of: **PASS** (acceptance met, with evidence), **FAIL** (tested and failed), **BLOCKED** (could not be run, with the reason), **NOT RUN** (not run, with the reason), **INCOMPLETE** (started; acceptance not yet met).

**Verdict:** in progress.

## 0. P4-0: starting point, environment and plan

### Starting point

| | |
| --- | --- |
| Branch | `rc-1`, fast-forwarded from `b338c38` to `origin/rc-1` (8 commits, no local changes) |
| Starting commit | `a0ff9a5` "docs: close RC 1 Part 3 administratively and hand over to Part 4" |
| Hosted CI on it | CI 48087328685, green on attempt 3; Release 48087328549, green. Attempt 1: Linux UI shards 1 and 2 cancelled at their 75-minute limit, having spent 65 and 75 minutes in "Install libmpv, FFmpeg, and a virtual desktop" (Ubuntu's mirror answering slowly); attempt 2: Linux shard 2 spent 51 minutes there, then Gradle could not resolve the Kover plugin (`UnknownPluginException`). No test failed in any attempt |
| Official version | `0.9.0-beta.3` (`gradle.properties`), unchanged |

### Environment

| | |
| --- | --- |
| Development machine (physical) | Windows 11 Home 10.0.26300; Intel Core Ultra 7 255HX, 31.4 GB; hybrid graphics: Intel Graphics (driver 32.0.101.8860, the laptop panel 2560 × 1600 at 165 Hz) and NVIDIA GeForce RTX 5060 Laptop GPU (32.0.16.2135, an external 2560 × 1440 at 143 Hz); a virtual display driver also installed; 122 GB free on C: |
| Build tools | Gradle 9.7.1 (wrapper), launcher JDK Temurin 22.0.2, the build's JDK 21 toolchain; JDK 25 present (B-026's launcher); Android SDK at the user's default location; libmpv in `.reflux/native/` (engine tests run) |
| Android devices | **None attached** (`adb devices`, 2026-12-09) |
| Steam | Installed on the development machine |
| Windows QA VM | `Reflux-QA-Windows-11`: powered off, current snapshot "clean, before Reflux" (Windows 11 Home 10.0.26300, Guest Additions 7.2.22, no Reflux; taken 2026-12-06); 4 vCPU, 8 GB, VBoxSVGA, 3D acceleration off; VirtualBox 7.2.22 |

### Plan corrections made

- **The RC's number:** `1.0.0-rc.1`, never `0.9.0-rc.1` (the developer, 2026-12-09; DECISIONS.md). Corrected in VERSIONING.md's stage table and examples, the RC 1 plan, ROADMAP.md and BETA.md. Historical records keep what they said.
- **Status:** the RC 1 plan's status line still said Part 3 was next; ROADMAP.md and BETA.md likewise. Corrected, with Part 3's closure and handover.
- **The Part 4 plan:** the starting commit and Part 3's handover (section 14, not only 10); 2.1's command (`check` already includes `:ui:jvmTest` locally); 2.3 now runs `tools/ci`'s tests as CI does; 2.5 (Android unit tests and lint are hosted CI's Android job, not in 2.1); 2.6 only if Android or shared code changed (nothing did since Part 2); the installer is a local build (the rehearsal keeps none); the version-dependent checks use the qualification-only `1.0.0-rc.1` build as Part 2 did; B-026's physical confirmation spelled out.

### What Part 3 changed that Windows runs

`git diff 3c4a875 a0ff9a5`, outside `docs/`: only `desktop/app` (`DesktopPlatform.kt`, `LinuxGlVideo.kt`, `LinuxIdleInhibitor.kt`, `Main.kt` and their tests, `WindowHarness.kt`) and `tools/qa/linux-inventory.sh`. Nothing under `core`, `library`, `ui`, `playback`, `sources` or `android`.
