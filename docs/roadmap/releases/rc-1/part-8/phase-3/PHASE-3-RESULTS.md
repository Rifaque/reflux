# RC 1 Part 8, Phase 8.3: RPM (Fedora; Enterprise Linux 10 assessed separately)

**Verdict: PASS WITH LIMITATIONS (2026-12-11).** One RPM, built from the archive, passed the whole lifecycle in Fedora 44, Fedora 45, Rocky Linux 10 and AlmaLinux 10 containers. On EL 10 that needs EPEL and CRB. Reflux starts on each, and libmpv loads and decodes Reflux's own samples. **Fedora and EL decode fewer formats than Debian, Ubuntu or Arch** (§4). That is the distributions' FFmpeg, not the package, and it is documented, not worked around: RPM Fusion is never required. Nothing here ran on a desktop, a VM or physical hardware.

## 1. Changed files

| File | What it is |
| --- | --- |
| `desktop/app/packaging/linux/rpm/reflux.spec` (new) | The recipe. It repackages the archive into `/opt/reflux`, adds the menu entry and icon, and declares libmpv |
| `tools/packaging/linux/build-rpm.sh` (new) | Builds it in a `fedora` container from the archive: `rpmbuild -bb`, `SOURCE_DATE_EPOCH` fixed |
| `tools/packaging/linux/lifecycle.sh` (new) | Families `rpm` (Fedora) and `el` (EPEL and CRB enabled, a headless Xwayland) |

## 2. The package

Built from the `1.0.0-rc.1` archive (`ff92770` plus this work), 2026-12-11:

| Field | Value |
| --- | --- |
| File | `reflux-1.0.0-rc.1-linux-x86_64.rpm`, 85,496,916 bytes, SHA-256 `8edf149e…11d9e0` |
| Name, version, release, arch | `reflux`, `1.0.0~rc.1`, `1`, `x86_64` |
| License | `GPL-3.0-or-later` (SPDX) |
| Files | 264, under `/opt/reflux`, plus `/usr/share/applications/reflux.desktop` and the 512 px hicolor icon |
| Requires | `libmpv.so.2()(64bit)`, `libGL.so.1()(64bit)`, `hicolor-icon-theme`, and RPM's automatic requirements from the runtime's ELF files. Those are only system libraries: glibc's, X11 (`libX11`, `libXext`, `libXi`, `libXrender`, `libXtst`), `libasound`, `libfontconfig`, `libstdc++`. The runtime's own libraries (`libjvm.so`, `libawt.so`…) are filtered out by `%__requires_exclude`, built from the archive's file list |
| Provides | Only `reflux`, `reflux(x86-64)`, `application()` and `application(reflux.desktop)`. Nothing from `/opt/reflux` (`%__provides_exclude_from`), so no other package can come to depend on Reflux's bundled libraries |
| Weak dependencies | `Recommends: /usr/bin/secret-tool`, `xdg-utils`; `Suggests: zenity` |
| Scriptlets | None. Fedora's file triggers update the desktop database and the icon cache |
| `%check` | `desktop-file-validate` and `test -x` on the launcher |
| Digests | `rpm -K`: OK (SHA-256). Not signed (risk R16) |

**One RPM for Fedora and EL 10.** The automatic requirements are glibc-symbol and soname dependencies that both satisfy. EPEL 10 provides `libmpv.so.2()(64bit)` (`mpv-libs` 0.40.0). A second build for EL was proposed in Phase 8.0 and is not needed.

**`rpmlint` 2.9.0** (Fedora 45) reports what a vendor package in `/opt` with a bundled runtime is:
- `dir-or-file-in-opt` (224);
- the runtime's `binary-or-shlib-defines-rpath` (`$ORIGIN`), `shared-library-not-executable`, `invalid-soname`, `incorrect-fsf-address` and `unstripped-binary-or-object`;
- `no-changelogname-tag`, `no-documentation`;
- `non-coherent-filename`: the release names the file `reflux-<version>-linux-x86_64.rpm`, not `reflux-<nevra>.rpm`, on purpose (Phase 8.1).

None is a defect for a package distributed outside Fedora's repositories. Fedora's `/opt` rule applies to Fedora's own packages, and "the vendor's" `/opt/<vendor>` is what the FHS keeps for this. The spec turns off stripping and debug packages (`%global debug_package %{nil}`, `%global __os_install_post %{nil}`), so the runtime is installed byte for byte as jlink made it and as the `.deb` ships it. That is why rpmlint reports unstripped files.

## 3. Lifecycle results

The same 27 checks as [Phase 8.2](../phase-2/PHASE-2-RESULTS.md#2-what-was-tested), with `dnf` (`install`, `downgrade`, `reinstall`, `remove`) and `rpm -V`. RPM has no purge, so the purge steps check that removal left nothing. Containers on the Windows 11 development machine (Docker Desktop), 2026-12-11:

| Distribution (image) | libmpv | Result |
| --- | --- | --- |
| Fedora 44 (`fedora:44`) | `mpv-libs` 0.41.0-5.fc44 | **PASS** 27/27 |
| Fedora 45 (`fedora:45`) | `mpv-libs` 0.41.0-10.fc45 | **PASS** 27/27 |
| Rocky Linux 10.3 (`rockylinux/rockylinux:10`), EPEL and CRB | `mpv-libs` 0.40.0-1.el10_2 (EPEL) | **PASS** 27/27 |
| AlmaLinux 10.3 (`almalinux:10`), EPEL and CRB | the same | **PASS** 27/27 |

In every case `secret-tool` was installed by the weak dependency. On EL 10 the start runs under `xwfb-run` (`xwayland-run`, AppStream), because EL 10 ships no Xorg server and so no Xvfb.

Logs: [`lifecycle-fedora-44.log`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-fedora-44.log), [`-fedora-45`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-fedora-45.log), [`-rocky-10`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-rocky-10.log), [`-almalinux-10`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-almalinux-10.log).

## 4. Codecs

At start, Reflux's probe (`MpvDecodeProbe`) asks libmpv to decode a bundled sample (a small still picture) for each codec and bit depth. The log records which decoded and which decoders the engine was built with. In these containers every decode is in software: there is no GPU.

| Distribution | Samples decoded | Decoders the engine has |
| --- | --- | --- |
| Ubuntu, Debian, Arch (for comparison) | H.264 8/10-bit, HEVC 8/10-bit, AV1 8/10-bit, VP9 8/10-bit | H264 HEVC AV1 VP9 VP8 MPEG2 MPEG4_PART2 VC1 |
| **Fedora 44, 45** (`ffmpeg-free`) | H.264 **8-bit only**, AV1 8/10-bit, VP9 8/10-bit | H264 AV1 VP9 VP8 MPEG2 MPEG4_PART2: **no HEVC, no VC-1** |
| **Rocky, Alma 10** (EPEL) | **no H.264**, AV1 8/10-bit, VP9 8/10-bit | the same as Fedora |
| openSUSE Tumbleweed (archive, Phase 8.6) | as Fedora | as Fedora |

What this means for a viewer, from the evidence above:

- **HEVC** (most 4K and HDR films) does not play on Fedora or EL with the distribution's packages.
- **10-bit H.264** does not play on Fedora.
- On **EL 10**, no H.264 sample decodes, although the engine lists an H.264 decoder. That decoder is OpenH264. With `mpv-libs` installed, Fedora 45 has `openh264` 2.6.0 (Cisco's binary, from the `fedora-cisco-openh264` repository Fedora enables by default). Rocky 10 with EPEL has `noopenh264` 0.1.0, a stub with no decoder in it (both checked 2026-12-11). Installing Cisco's OpenH264 on EL is the user's choice, like RPM Fusion on Fedora, and is not documented as a requirement.
- Where a server can convert, Reflux's planner already asks it to: it sees which decoders exist. That a sample *failed* to decode is not yet a reason Reflux gives.

None of this is new in Part 8: the archive on Fedora behaves the same, and Phase 8.0 predicted it (risk R3). [LINUX-PACKAGES.md, "Codecs"](../../../../../release/LINUX-PACKAGES.md#codecs) states it, and links Fedora's own instructions for RPM Fusion as the user's choice.

## 5. Defects

None in the package. While the test was written it failed on EL for two test faults: EL 10 has no Xvfb, and minimal EL images have no `runuser`. Both were fixed in `lifecycle.sh`.

## 6. Limitations

- **Codecs on Fedora and EL** (§4): an accepted limitation of the distributions, never fixed by requiring RPM Fusion.
- **SELinux**: containers run without the host's SELinux policy, so the JVM's `execmem` under an enforcing Fedora desktop was not exercised (R12). Fedora Workstation runs users unconfined, so a problem is not expected, but it is not tested.
- **RHEL** itself was not tested: Rocky and Alma are its rebuilds, and RHEL needs a subscription and `codeready-builder` in place of CRB. EL 9 is not covered: EPEL 9's mpv is 0.35, and nothing was tested there (R9).
- **openSUSE**: the RPM is not claimed (decision 4). Tumbleweed's `libmpv2` works with the archive.
- **Unsigned**: integrity is the release's SHA-256 and build provenance (R16).
- **The upgrade target has the same payload** (Phase 8.2, §5).

## 7. Risks and decisions

- **R1** (libmpv not seen by the package tools): closed for the RPM by the explicit `Requires`.
- **R3** (codecs): confirmed and measured (§4).
- **R9** (EL's stack): EL 10 works with EPEL; EL 9 stays out.
- Decision 14 (no RPM Fusion) is applied. Decision 2 (EL 10's level) remains the developer's.

## 8. Handoff

Phase 8.4 makes the Arch package from the same archive.
