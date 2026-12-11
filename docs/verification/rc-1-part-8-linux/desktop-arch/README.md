# Arch Linux desktop, Arch package (RC 1 Part 8, 2026-12-11)

**Environment: VM.** A disposable VirtualBox 7.2.22 guest, `Reflux-P8-arch-disposable`. It was made from Arch's official `Arch-Linux-x86_64-cloudimg.qcow2` (SHA-256 `5f4797b1…`, matching Arch's published `.SHA256`) by `tools/qa/rc-1-part-8-desktop/create-vm.sh`, and deleted after the run. It had 4 vCPU, 6 GB, VMSVGA with 3D and no sound card, so PipeWire's Dummy Output was the sink. `prepare-guest.sh` installed GNOME Shell, GDM and GNOME Keyring, with automatic login for a `tester` account that has no password. The session ran kernel 7.3.8-arch1-1 and GNOME Shell 51.2 on Wayland; Reflux runs through XWayland. Versions: `mpv` 0.42.0, libsecret 0.21.8.2, gnome-keyring 51.1. Not a physical machine, and no hardware decoding.

Packages: `reflux-1.0.0-rc.1-linux-x86_64.pkg.tar.zst` (SHA-256 `9414bfb9…`, with B-170's `ttf-dejavu` dependency) and the `rc.2` package for the upgrade.

## Results

| Check | Result |
| --- | --- |
| Install from nothing (`pacman -U`, dependencies from Arch) | PASS; `pacman -Qkk` clean |
| Menu entry | PASS: valid, seen by GIO, started by `gtk-launch`, a window of class `reflux`, no per-user entry |
| libmpv and codecs | PASS: Arch's `libmpv.so.2`; the probe decoded every bundled sample (H.264, HEVC, AV1, VP9, 8 and 10-bit) in software |
| Folder chooser | PASS: zenity's folder chooser (01); the film in the library (02) |
| Local playback, integrated renderer | PASS: H.264 through `linux-mpv-gl-integrated`; frame counter 179 → 297 in about 5 s (03) |
| Keyring | GNOME Keyring; the default keyring was made with an empty password through the prompt (throwaway VM; no password typed) |
| `secret-tool` and multi-line secrets | A three-line value (23 bytes) stored with `secret-tool store` read back as its first line (7 bytes): B-171's cause, on Arch's newer libsecret too |
| Jellyfin sign-in | PASS: connected, 2 films (04) |
| Jellyfin playback in the same session | PASS: "Snow Field", HEVC Main10 1080p, DIRECT_PLAY, HEVC software decode, authenticated (05) |
| Sign-in kept across a restart | **FAIL** ([B-171](../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts)): Reflux's keyring item held 27 bytes, one `key=value` line, `server`; after the restart Play did nothing and Reflux logged no playback (06) |
| Upgrade rc.1 → rc.2, downgrade | PASS, menu start after each |
| Remove | PASS: `/opt/reflux` and the menu entry gone, user data kept, nothing left |

`glxinfo` was not installed, so the log's renderer line is empty; Reflux's own log names the integrated renderer. Not done: the archive-to-package path (the Ubuntu run covers the mechanism), a KDE Plasma session or KWallet, and anything needing real graphics or sound hardware.
