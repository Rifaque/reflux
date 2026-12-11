# RC 1 Part 8, Phase 8.6: portable formats

**Verdict: PASS (2026-12-11)** for the archive. AppImage is **not built**, by scope, and is recorded below as a decision with its reasons.

## 1. The archive is not changed by Part 8

The RPM and the Arch package are made *from* the archive, without changing it: `build-rpm.sh` and `build-arch.sh` read it and write elsewhere. The archive's Gradle task (`packageDesktopArchive`), its contents and its name are unchanged. The `.deb`'s only change is a `Recommends:` line in its control file.

## 2. Revalidation in containers

`tools/packaging/linux/portable.sh` follows the archive's own instructions ([RELEASE.md, "Desktop artifacts"](../../../../../release/RELEASE.md#desktop-artifacts)):

1. Install the distribution's libmpv by the name Reflux gives for that family.
2. Extract the archive as an ordinary user in their home.
3. Start Reflux on a virtual display. Its log must show that it started and probed libmpv.
4. Check that Reflux wrote a per-user menu entry naming the extracted launcher.
5. Run `bin/install-desktop-entry --remove`, then delete the folder.
6. Check that nothing of Reflux is left but the user's own data.

A bare container lacks what every desktop has: the X11 client libraries the runtime links, and a font. So the script installs those in a separate step, labelled as such. Without that step, Debian 12 and openSUSE Tumbleweed failed to start Reflux on `libXtst.so.6` (recorded below).

| Container (2026-12-11) | libmpv installed | Result | Software decoders Reflux's probe found |
| --- | --- | --- | --- |
| Ubuntu 22.04.5 | `libmpv1` | **PASS** 10/10 | H264 HEVC AV1 VP9 VP8 MPEG2 MPEG4_PART2 VC1 |
| Ubuntu 26.04.1 | `libmpv2` | **PASS** 10/10 | the same |
| Debian 12 | `libmpv2` | **PASS** 10/10 | the same |
| Fedora 45 | `mpv-libs` | **PASS** 10/10 | H264 AV1 VP9 VP8 MPEG2 MPEG4_PART2 (no HEVC, no VC1) |
| Arch | `mpv` | **PASS** 10/10 | H264 HEVC AV1 VP9 VP8 MPEG2 MPEG4_PART2 VC1 |
| openSUSE Tumbleweed | `libmpv2` | **PASS** 10/10 | H264 AV1 VP9 VP8 MPEG2 MPEG4_PART2 (no HEVC, no VC1) |

Logs: [`docs/verification/rc-1-part-8-linux/`](../../../../../verification/rc-1-part-8-linux/README.md). The archive under test was the local build of `ff92770` plus the uncommitted Part 8 work (`modified: true` in its `release-info.json`). It is the same application as the candidate's: Part 8 changed no application file.

**Findings, both limitations, not defects:**

- **On a bare system**, the archive needs the X11 client libraries (`libXtst`, `libXi`, `libXrender`, `libXext`, `libX11`) and a TrueType font. Every desktop installation has them. The archive's instructions name only libmpv, and that is unchanged; the troubleshooting table in [LINUX-PACKAGES.md](../../../../../release/LINUX-PACKAGES.md#troubleshooting) gains nothing for it, because no desktop user meets it.
- **Ubuntu 22.04 and Debian 12** cannot use the `.deb` (Phase 8.2), and the archive is their route. Both pass here.

## 3. AppImage: not built

| Consideration | Finding |
| --- | --- |
| Scope | Decision 9 recommends no AppImage in Part 8. The Part 8 brief allows one only if the existing Part 8 scope or a recorded decision of the developer's approves it, and neither does |
| What it would add | One file to download and run. The archive already runs anywhere libmpv exists, from one folder, with a menu entry written on first start |
| What it would need to be better than the archive | Bundling libmpv and FFmpeg, which means GPL licence work, the developer's codec exclusion and a reproducible Linux libmpv build (RELEASE.md, "Native runtime: libmpv"). Without them it is the archive in another wrapper, and still needs the distribution's libmpv |
| Runtime requirement | AppImages need FUSE (`libfuse2`) or extraction, which some current distributions no longer install by default |
| Maintenance | A fifth Linux artifact to build, verify, attest and document |

**Recommendation**: unchanged. Re-evaluate only if a bundled Linux libmpv is ever built, for a Flatpak or otherwise.

## 4. Changed files

`tools/packaging/linux/portable.sh` (new); this document.

## 5. Handoff

Phase 8.7 sets out the evidence of every format side by side.
