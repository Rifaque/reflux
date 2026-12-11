# RC 1 Part 8, Phase 8.8: automation

**Verdict: PASS WITH LIMITATIONS (2026-12-11).** The RPM and the Arch package join the release chain: built, checksummed, attested, lifecycle-tested in containers and verified by `release.py`. The tool's tests, the workflow lint and the scripts' local runs pass. **Rehearsed on GitHub Actions on 2026-12-11** after the developer approved the push of `910c1ec` to `e924366` (decision F): the release rehearsal on `e924366` succeeded (§2).

## 1. What changed

| File | Change |
| --- | --- |
| `.github/workflows/release.yml`, Linux job | After the archive and the `.deb`: `build-rpm.sh` in `fedora@sha256:a7d72ba2…` and `build-arch.sh` in `archlinux@sha256:d4594bb2…` (digests of `fedora:45` and `archlinux:latest` on 2026-12-11), each from the archive. Then `qualify.sh` for Ubuntu 24.04, Fedora 45 and Arch (each package's lifecycle in a container). The new files join the job's `SHA256SUMS`, its rehearsal provenance and verification, and a candidate's `linux` artifact. Timeout 45 → 75 minutes for the lifecycle runs |
| `.github/workflows/release.yml`, release job | `release.py build --add` the RPM and the Arch package. The release's provenance and its verification include `*.rpm` and `*.pkg.tar.zst` |
| `.github/workflows/release.yml`, draft verification | The downloaded release's attestation check and the immutable-release check include the two kinds |
| `tools/release/release.py` | `--add` accepts `reflux-<v>-linux-x86_64.rpm` and `reflux-<v>-linux-x86_64.pkg.tar.zst`. The manifest records kind `rpm` or `pacman`, `package`, `packageVersion` (derived by each format's rule) and `depends`. `verify` checks the name, the format's magic bytes, the package version and the archive beside it (`linux_package_problems`). Kinds are `github-release` like the `.deb` |
| `tools/release/test_release.py` | `LinuxPackages`: six tests (a good release with both, each version rule, a file of the wrong format, a package without the archive, a package recorded under another kind, both on the public release) |
| `tools/packaging/linux/` | `build-rpm.sh`, `build-arch.sh`, `lifecycle.sh`, `portable.sh`, `qualify.sh` (new) |

**What did not change:** no workflow was added; no job gained a publishing path. The rehearsal still uploads no application file and makes no draft, and a draft still needs a tag ([trigger map](../../part-7/RELEASE-TRIGGER-MAP.md)). The candidate and promotion gates, Android signing, the Windows chain and the `.deb`'s Gradle task are unchanged. CI (`ci.yml`) is unchanged: the lifecycle runs where packages are built, in the release workflow.

## 2. Tests

| Check | Environment | Result |
| --- | --- | --- |
| `release.py` and workflow tests (`unittest discover -s tools/release`) | Windows host; Ubuntu 24.04 container (the project's CI image) | **PASS**: 88 tests (82 before, plus 6 new) |
| `tools/ci` tests | Not changed by Part 8 | NOT RE-RUN locally. On the Windows host, 7 bash-based tests fail on path handling. In a container built without the full repository, 8 fail for missing tools. They passed in GitHub CI on `ff92770` (run 48728432339, "Release tools and documentation links") |
| `actionlint` 1.7.7 (CI's version) | Docker | **PASS**, no findings |
| `shellcheck` on the new scripts | Docker | **PASS** after a style fix (SC1007, `CDPATH=''`) |
| `build-rpm.sh`, `build-arch.sh`, `qualify.sh` end to end | Docker on the Windows host, the same images as the workflow (by tag) | **PASS**: [Phases 8.2 to 8.4](../phase-9/PART-8-CLOSEOUT.md#5-test-evidence). The only later change to these scripts is shellcheck's `CDPATH=` → `CDPATH=''`, which changes nothing at run time |
| The changed release workflow in a rehearsal | GitHub Actions, `e924366` | **PASS** (run 48749754276, 08:58 to 09:18 UTC). Linux job: archive and `.deb`, then `reflux-1.0.0-rc.1-linux-x86_64.rpm` and `.pkg.tar.zst` built; the Ubuntu 24.04, Fedora 45 and Arch lifecycles each "all steps passed"; `SHA256SUMS`, rehearsal provenance and its verification over all four Linux files. Windows libmpv and the Android/Windows/provenance jobs: success. Candidate promotion, draft and draft verification: skipped by design (no tag). No artifact uploaded |
| CI on `e924366` | GitHub Actions | **PASS**: 19 of 19 jobs (run 48749754266) |
| The release rehearsal on `bab2975` (documentation only on top of `e924366`) | GitHub Actions | **PASS on the third attempt** (run 48783638181). Attempt 1 stopped in the Linux job when Maven Central returned HTTP 429 for a Gradle plugin's POM, the same artifact as on `ff92770`. Attempt 2 built the RPM and the Arch package and passed the three lifecycles, then "Build provenance (rehearsal)" failed with "error creating tlog entry - (500) unexpected result from transparency log", an error of Sigstore's public log. Attempt 3 (failed jobs only) passed, at 13:18 UTC. Both failures are external; nothing was changed between attempts |
| CI on `bab2975` | GitHub Actions | **PASS**: 19 of 19 jobs (run 48783638111) |
| A candidate or tagged run | — | NOT APPLICABLE in Part 8 (Part 9) |

## 3. Reproducibility

`build-rpm.sh` and `build-arch.sh` set `SOURCE_DATE_EPOCH` to 1980-01-01, matching the archive's own timestamps, so the package metadata has a fixed build date (RPM `Build Date` and pacman `Build Date` both read 1980-01-01). A byte-for-byte comparison of two builds was **not** made. The RPM header includes the build host and the Arch package's `.BUILDINFO` lists the container's installed packages, so identical bytes are not expected without more work. This is recorded as a limitation, not claimed.

## 4. Limitations

- The rehearsal exercises the build, lifecycle and provenance steps only. The release job's `release.py build --add` and `verify` with the two new kinds, and the draft's verification, run on a tagged candidate only (Part 9); until then they are covered by `release.py`'s unit tests.
- The lifecycle logs of a workflow run stay on the runner; the step prints one summary line per container and fails on any failed check.
- The lifecycle images in `qualify.sh` (`ubuntu:24.04`, `fedora:45`, `archlinux:latest`) are tags, not digests: they test against the distributions as they are on the day, on purpose. The *build* images are pinned.
- Rebuilding the RPM and the Arch package for the upgrade test (`qualify.sh`) adds about 10 minutes to the Linux job, through the time each container needs to fetch its packages.

## 5. Handoff

Phase 8.9 records the whole of Part 8. Pushing these commits and watching the rehearsal is the first action of the [recommended next steps](../phase-9/PART-8-CLOSEOUT.md#11-recommended-next-action).
