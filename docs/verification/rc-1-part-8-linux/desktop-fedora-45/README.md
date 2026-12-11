# Fedora 45 desktop, RPM (RC 1 Part 8, 2026-12-11)

**Environment: VM.** A disposable VirtualBox 7.2.22 guest, `Reflux-P8-fedora-45-disposable`. It was made from Fedora's official `Fedora-Cloud-Base-Generic-45-1.4.x86_64.qcow2` (SHA-256 checked against Fedora's CHECKSUM file) by `tools/qa/rc-1-part-8-desktop/create-vm.sh`, and deleted after the run. It had 4 vCPU, 6 GB, VMSVGA with 3D (Mesa SVGA3D, OpenGL 4.1) and no sound card, so PipeWire's Dummy Output was the sink. `prepare-guest.sh` installed `@workstation-product-environment` and GDM automatic login for a `tester` account with no password. The session ran kernel 7.3.8-300.fc45 and GNOME Shell 51.1 on Wayland; Reflux runs through XWayland. **SELinux was enforcing** throughout. The Secret Service is Fedora 45's default, `oo7-daemon` 0.7.3 (with `pam_oo7`); libsecret is 0.21.8.2. Not a physical machine, and no hardware decoding.

Packages: `reflux-1.0.0-rc.1-linux-x86_64.rpm` (SHA-256 `8edf149e…`, the file Phase 8.3 qualified), the `rc.2` RPM for the upgrade, and the `1.0.0-rc.1` archive.

## Results

| Check | Result |
| --- | --- |
| Install from nothing (`dnf`, dependencies from Fedora) | PASS: `mpv-libs` 0.41 and its dependencies came in; `rpm -V` clean. The first scripted attempt failed with its error not captured. A `dnf install` run straight after succeeded and printed "Pending offline transaction has been invalidated", which points to GNOME Software's background transaction holding dnf. The check now retries and prints dnf's error |
| Menu entry | PASS: valid, seen by GIO, `gtk-launch reflux` starts the packaged Reflux, a window of class `reflux`, no per-user entry (01) |
| libmpv and codecs | PASS, with Fedora's codecs as documented in Phase 8.3: the probe decoded H.264 8-bit, AV1 (8 and 10-bit) and VP9 (8 and 10-bit); no HEVC and no 10-bit H.264 |
| Folder chooser | PASS: `zenity --file-selection --directory` (02); the folder's film in the library (03) |
| Local playback, integrated renderer | PASS: a VP9 film through `linux-mpv-gl-integrated`; frame counter 189 → 314 in about 5 s (04); mpv's PipeWire stream `[active]` on the Dummy Output (nothing heard) |
| SELinux | PASS: enforcing, and `ausearch` finds no AVC naming Reflux or Java after start, playback, upgrade, downgrade and removal. Reflux runs as `unconfined_t`, as a user's applications do on Fedora; `/opt/reflux/bin/Reflux` is `bin_t`. This shows nothing was denied, not that Reflux is confined |
| Server sign-in | **FAIL**: under automatic login there is no default keyring, and `oo7-daemon` refuses the store with no prompt ("CLI prompter failed … Destination does not exist"); Reflux shows "That couldn't be connected" (05) ([B-172](../../../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password)). A password login, where `pam_oo7` opens the login keyring, was not tested: the account has no password and none was set |
| Sign-in kept across a restart (B-171) | Not tested: nothing could be stored |
| Upgrade rc.1 → rc.2, downgrade | PASS, menu start after each |
| Remove | PASS: `/opt/reflux` and the menu entry gone, user data kept, nothing left. A first "FAIL remove" in the log was the check script reading `rpm -q`'s "not installed" message as a version; the script was fixed and the step rerun |

Not done: Jellyfin playback and HEVC transcoding (blocked by the sign-in), the archive-to-package path (Ubuntu's run covers the mechanism, which is the same), and anything needing real graphics or sound hardware.
