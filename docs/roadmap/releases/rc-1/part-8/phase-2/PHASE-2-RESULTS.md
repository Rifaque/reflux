# RC 1 Part 8, Phase 8.2: the Debian family

**Verdict: PASS WITH LIMITATIONS (2026-12-11).** The existing `.deb` passed the whole lifecycle in Ubuntu 24.04, Ubuntu 26.04 and Debian 13 containers: install, verification, start, upgrade, downgrade, reinstall, removal, purge, and a clean system afterwards. Its only change is `Recommends: libsecret-tools`. Debian 12 refuses it, as Phase 8.0 predicted, and the archive is the route there (Phase 8.6). Nothing here ran on a desktop, a VM or physical hardware.

## 1. Changed files

| File | Change |
| --- | --- |
| `desktop/app/packaging/linux/deb/control` | `Recommends: libsecret-tools` (decision 19), so that `secret-tool` is installed by default and sign-ins can be kept in the keyring (A-09) |
| `tools/packaging/linux/lifecycle.sh` (new) | The lifecycle test, used for every format (family `deb` here) |
| `docs/release/RELEASE.md` | The `.deb` section records the recommendation and the lifecycle |

jpackage's control template, the maintainer scripts (`postinst`, `prerm`, `postrm`), the computed `Depends`, the package name and the version rule are unchanged.

## 2. What was tested

The package under test is the local build of `1.0.0-rc.1` from `ff92770` plus this work, made in the project's `reflux-linux-check` image (Ubuntu 24.04, JDK 21) by `:desktop:app:packageLinuxDeb`. It was 85,519,084 bytes, SHA-256 `e978a5e9…0fbb5853`. The upgrade target is the same contents relabelled `1.0.0~rc.2` by `qualify.sh` (`dpkg-deb -R`, then `Version:` rewritten). The test changes the version, not the payload.

`lifecycle.sh deb` (27 checks) runs in a fresh container as root, with the distribution's repositories only:

| # | Check |
| --- | --- |
| 1 | Prepare: Xvfb, `xauth`, `desktop-file-utils` |
| 2 | `apt-get install ./reflux…deb`: dependencies resolved from the distribution's repositories |
| 3 | `dpkg --verify reflux` |
| 4 | Files: `/opt/reflux/bin/Reflux`, `lib/installed-by-package`, `/usr/share/applications/reflux.desktop`, the icon |
| 5 | `desktop-file-validate` on the menu entry |
| 6 | `ldd` on every bundled ELF file: no "not found" outside the runtime's own libraries |
| 7 | `ldconfig -p` lists `libmpv.so.2` |
| 8 | Start as the user `tester` on Xvfb, wait up to 55 s. The log must say "started" and must probe libmpv ("Hardware decoding (…"), and Reflux must write no per-user `reflux.desktop` |
| 9–13 | Upgrade to `~rc.2`, the version changed, files, verification, start again |
| 14–16 | Downgrade to `~rc.1` (`--allow-downgrades`), the version restored, files |
| 17–18 | Reinstall the same version, files |
| 19–22 | Remove (`/opt/reflux`, the menu entry and the icon go; `~tester/.local/share/reflux` stays), purge |
| 23–26 | Reinstall after removal, files, final removal, final purge |
| 27 | `find / -xdev` finds nothing named Reflux outside home, caches and the package databases, and nothing the package owned is left |

## 3. Results

Containers on the Windows 11 development machine (Docker Desktop, WSL2 backend), 2026-12-11. These are **container** results: no desktop session, GPU, sound or keyring.

| Distribution (image) | libmpv from the distribution | Result | Software decoders found by Reflux's probe | `secret-tool` |
| --- | --- | --- | --- | --- |
| Ubuntu 24.04.5 (`ubuntu:24.04`) | `libmpv2` 0.37.0-1ubuntu4 | **PASS** 27/27 | H264 HEVC AV1 VP9 VP8 MPEG2 MPEG4_PART2 VC1 | installed (Recommends) |
| Ubuntu 26.04.1 (`ubuntu:26.04`) | `libmpv2` 0.41.0-2ubuntu4 | **PASS** 27/27 | the same | installed |
| Debian 13 (`debian:13`) | `libmpv2` 0.40.0-3+deb13u1 | **PASS** 27/27 | the same | installed |
| Debian 12 (`debian:12`) | — | **FAIL, as expected** 1/3: `apt` cannot satisfy the `t64` library names (`libasound2t64`…) | — | — |

With `secret-tool` present, Reflux's log reads "Sign-ins cannot be kept securely: no Secret Service … answers in this session". That is correct for a container, which runs no keyring daemon. Without `secret-tool` the message names the missing tool instead. A keyring was not exercised (it needs a desktop session; Phase 8.7).

Logs: [`lifecycle-ubuntu-24.04.log`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-ubuntu-24.04.log), [`-ubuntu-26.04`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-ubuntu-26.04.log), [`-debian-13`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-debian-13.log), [`-debian-12`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-debian-12.log).

**Not tested in this phase:** Ubuntu 22.04 with the `.deb` (it refuses it for the same reason as Debian 12; its route is the archive, PASS in Phase 8.6), Linux Mint, Pop!_OS and Zorin. No containers were run for those; they are Ubuntu-based and expected to behave like their base, which is *compatible but not qualified*, never claimed.

## 4. Defects

None in the `.deb`. The first run's "`/.` is still there" failure was the test's: the package's file list includes the root directory `/.`, and the leftover check now skips it.

## 5. Limitations

- Debian 12 and Ubuntu 22.04 cannot install the `.deb` (documented in [LINUX-PACKAGES.md](../../../../../release/LINUX-PACKAGES.md#troubleshooting)). A second `.deb` built against pre-`t64` names was not made: Phase 8.0 recommended the archive for them, and the developer has not asked for one.
- The upgrade target has the same payload. An upgrade across a real content change (for example files removed between versions) is first seen in Part 9, between two candidates.
- Debian's `lintian` was not run: jpackage's package is not a Debian-policy package (it installs in `/opt` and bundles a runtime), and its findings would mostly restate that.

## 6. Risks and decisions

Decision 19 is applied as a reversible default. Against [Phase 8.0's register](../phase-0/PHASE-0-RISK-REGISTER.md):

- **R7** (Secret Service): reduced. `secret-tool` now comes with the package by default, but a keyring round trip on a desktop is still not done.
- **R18** (maintenance): partly covered. The release workflow runs the Ubuntu 24.04 lifecycle on every push (Phase 8.8), so an update to Ubuntu 24.04 that breaks the `.deb` shows in CI. Other releases are checked by the local matrix only.

## 7. Handoff

Phase 8.3 applies the same test to the RPM.
