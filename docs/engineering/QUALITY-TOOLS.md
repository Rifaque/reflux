# Quality tools

The checks added in RC 1 Part 1 for the gaps the Beta 3 final audit named (A-10): Kotlin static analysis, dependency vulnerability scanning, coverage, and tests of the developer CLI. Each is here with what it covers, how to run it, what it does not cover, and why it was chosen.

## Kotlin static analysis: detekt

- **What:** [detekt](https://detekt.dev) 1.23.8 (the current stable release), applied from the root `build.gradle.kts` to every shared and desktop module, and part of `check`, so it runs in CI's `check` jobs. Configuration: [config/detekt/detekt.yml](../../config/detekt/detekt.yml).
- **Rules:** detekt's bug-finding rule sets (potential bugs, coroutines, exceptions, performance, empty blocks). The style, naming, complexity and comment sets are off. Turned on, they report hundreds of findings in `:core` alone (631 weighted issues, mostly line length), none of them defects, and adopting them would mean reformatting the repository. `TooGenericExceptionCaught` and `SpreadOperator` are off, with the reasons in the configuration.
- **Baseline:** when detekt was adopted (2026-12-04), the remaining rules found eight kinds of case in six modules (some more than once). Each was read, and each is deliberate:
  - `CancellationException` rethrown from a `finally` (`PlaybackSession`).
  - A cancellation that belongs to another caller, re-asked (`LibraryPipeline`).
  - Exception types told apart inside one handler that must also release waiters (`ProviderGate`).
  - A vanished folder told apart from an unreadable one (`LocalFolderSource`).
  - A commented swallow of a Jellyfin error after the stop was already reported (`JellyfinSource`).
  - A raise with no `else` (`SingleInstance`).
  - Empty test callbacks (`MpvEngineTest`).

  They are in `<module>/detekt-baseline.xml`. Anything new fails `check`.
- **Run:** `./gradlew detektMetadataMain detekt` (or `check`).
- **Limits:** Kotlin Multiplatform modules are analysed in their common code (`detektMetadataMain`), without type resolution. Their `jvmMain` and `androidMain` code is not analysed: detekt 1.23 marks type-resolved KMP analysis experimental. Android's own module has Android lint (CI's Android job). detekt 1.23 is built against Kotlin 2.0 and analyses this Kotlin 2.4 code by parsing it, which is what its untyped rules need. detekt 2.0, which follows newer Kotlin, is in alpha and was not adopted.

## Dependency vulnerability scanning: OSV

- **What:** [tools/ci/dependency_audit.py](../../tools/ci/dependency_audit.py) asks [OSV](https://osv.dev) about every library in the resolved runtime trees of what Reflux ships: the desktop app, the CLI and the Android release. OSV aggregates the GitHub Advisory Database and other sources. It runs in CI as **Dependency audit (OSV)**, one of the jobs **All checks passed** requires.
- **Fails on:** an advisory that [tools/ci/dependency-allow.txt](../../tools/ci/dependency-allow.txt) does not accept. Each accepted advisory needs a reason, and an accepted advisory that no longer matches anything also fails, so the list cannot go stale. If OSV cannot be reached, the job warns and does not fail: an outage of a third-party service is reported as such, never as "no vulnerabilities" (compare B-122).
- **Run:** `./gradlew -q :desktop:app:dependencies --configuration runtimeClasspath > desktop.txt` (the same for `:tools:cli`, and for `:android:app` with `releaseRuntimeClasspath`), then `python3 tools/ci/dependency_audit.py --gradle-output *.txt --allow tools/ci/dependency-allow.txt`. Tests: `tools/ci/test_dependency_audit.py`.
- **Why not a Gradle plugin:** OWASP Dependency-Check needs a large NVD download and an API key to be practical, and has frequent false positives on Kotlin artefacts. OSV's batch API needs no key, no secret and no plugin in the build.
- **Limits:** build-time tools (Gradle plugins, compilers) are not in a runtime classpath and are not checked. libmpv and the other native libraries are pinned in `tools/libmpv` and are not Maven artefacts.
- **First result (2026-12-04):** see [VERIFICATION.md, "RC 1 Part 1"](../verification/VERIFICATION.md#rc-1-part-1-2026-12-04).

## Coverage: Kover

- **What:** [Kover](https://github.com/Kotlin/kotlinx-kover) 0.9.11, line and branch coverage of the JVM tests, applied **only on request**. Ordinary builds and test runs are not instrumented.
- **Run:** `./gradlew koverXmlReport koverHtmlReport -Preflux.coverage=true`. The aggregate report is in `build/reports/kover/` (`html/index.html`, `report.xml`), and each module has its own under `<module>/build/reports/kover/`. `-Preflux.android=false` leaves Android out where no SDK is installed. On Linux, the UI tests need a display (`xvfb-run`) and `FONTCONFIG_FILE=tools/ci/fonts.conf`, as in CI.
- **No threshold:** a number is a baseline to compare against, not a gate. A threshold the code cannot meet today would only be lowered or ignored.
- **Not in CI:** the UI tests are already sharded across jobs, and a coverage run would repeat all of them (about 40 minutes) on every push. Run it when coverage is the question.
- **Baseline (2026-12-04, `935c4d4`, WSL2 Ubuntu 24.04), each module's own tests, lines and branches:**

  | Module | Lines | Branches |
  | --- | --- | --- |
  | core | 87.5 % of 3,433 | 73.5 % |
  | library | 88.8 % of 6,513 | 70.7 % |
  | design | 96.1 % of 406 | 80.3 % |
  | sources: jellyfin / plex / webdav / smb / local | 90.7 / 89.9 / 96.4 / 68.6 / 90.6 % | 67.6 / 60.2 / 68.2 / 45.1 / 64.5 % |
  | playback/mpv | 88.3 % of 608 | 62.8 % |
  | metadata/trakt | 98.6 % of 296 | 63.0 % |
  | desktop/engine | 64.7 % of 351 | 44.9 % |
  | desktop/app | 34.1 % of 1,914 | 32.9 % (its 32 real-window tests were not run) |
  | tools/cli | 51.3 % of 189 | 23.9 % |
  | **The 13 modules** | **81.0 % of 15,393** | **62.3 %** |

  **`ui` is not in the baseline.** Its 649 tests, instrumented under Xvfb in WSL2, did not finish within 90 minutes, so the aggregate report was not produced. Measure it on a faster machine, or one test shard at a time, when its coverage is the question.

## The developer CLI's tests

`tools/cli/src/test/kotlin/dev/reflux/cli/CliTest.kt` runs the CLI's `run` function against the real engine, with a library in a temporary folder. The tests check the help text and its exit code, an unknown command (exit 1, with nothing opened), a library from a newer Reflux (exit 1), usage errors, an empty library, a folder added, scanned, listed, searched and diagnosed (the file left untouched), and something that is not a folder. Nothing reaches the network. They run in `check`.
