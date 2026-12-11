# Ubuntu 26.04 desktop, `.deb` (RC 1 Part 8, 2026-12-11)

**Environment: VM.** A disposable VirtualBox 7.2.22 guest, `Reflux-P8-ubuntu-26.04-disposable`, made from Ubuntu's official cloud image `ubuntu-26.04-server-cloudimg-amd64.img` (SHA-256 checked against Ubuntu's `SHA256SUMS`) by `tools/qa/rc-1-part-8-desktop/create-vm.sh`, and deleted after the run with `destroy-vm.sh`. It had 4 vCPU, 6 GB, VMSVGA with 3D (Mesa SVGA3D, OpenGL 4.1), and NAT. `prepare-guest.sh` installed `ubuntu-desktop-minimal`, with GDM automatic login for a `tester` account that has no password. The session ran Ubuntu 26.04.1 LTS, kernel 7.0.0-44-generic, and GNOME Shell 50.1 on Wayland; Reflux runs through XWayland. Not a physical machine. No hardware decoding: VirtualBox has no VA-API.

Packages: `reflux-1.0.0-rc.1-linux-amd64.deb` (`ff92770`, the same file as the Phase 8 lifecycle runs, SHA-256 `e978a5e9…fbb5853`), `reflux-1.0.0-rc.2-linux-amd64.deb` (the rehearsal's upgrade candidate), and the `1.0.0-rc.1` archive. Server: the project's throwaway Jellyfin 12.4.0 in Docker (`tools/ci/jellyfin-test-server.sh`, the documented test account), reached from the guest at `10.0.2.2:8096`.

`desktop-check.log` is the output of `tools/qa/rc-1-part-8-desktop/desktop-check.sh`, run over SSH inside the logged-in session. The screenshots are the VM's own screen (`VBoxManage controlvm … screenshotpng`). The UI was driven with `keyboardputscancode` and `keyboardputstring`.

## Results

| Check | Result |
| --- | --- |
| Install from nothing (`apt`, dependencies from the archive) | PASS: `libmpv2`, `libsecret-tools` (Recommends), and the rest came in; `dpkg --verify` clean |
| Menu entry | PASS: `desktop-file-validate` clean; GIO sees it; `gtk-launch reflux` starts `/opt/reflux/bin/Reflux`; a window of class `reflux` on the desktop; no per-user entry written (01) |
| libmpv at run time | PASS: the distribution's `libmpv.so.2` loaded; the probe decoded every bundled sample in software |
| Folder chooser | PASS: "Choose a folder" opened `zenity --file-selection --directory` (GNOME's chooser) (02); the chosen folder became a source and its film was in the library (03) |
| Local playback, integrated renderer | PASS: `linux-mpv-gl-integrated` (libmpv render API in Skiko's OpenGL context); the test pattern's frame counter advanced, from frame 178 to 306 in 5 s (04); the mini-player kept playing after Esc |
| Sound | Routed, not heard: mpv's PipeWire stream connected to the VM's sound card (`STAC9221 A1 Analog`, `[active]`). On VirtualBox's null audio driver the device never consumed samples (its pointer stayed at 0), so the first play stood at frame 1. With the sound card removed, PipeWire's Dummy Output paced playback normally. A VM limitation, not a Reflux result; nothing was heard |
| Secret Service | GNOME Keyring owns `org.freedesktop.secrets`; `secret-tool` installed by the package's Recommends |
| First sign-in with no keyring yet | FAIL: GNOME Keyring asked for a new keyring's password (05), and Reflux's 10 s limit ended the sign-in ([B-172](../../../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password)). The keyring was then made with an empty password (an unencrypted keyring in a throwaway VM; no password was typed) |
| Jellyfin sign-in with a keyring | PASS: connected, 2 films (06); one Reflux item in the keyring, labelled `Reflux (Reflux/<scope>/jellyfin-…)` |
| Jellyfin playback in the same session | PASS: "Night Drive", DIRECT_PLAY, video and audio preserved, H.264 software decode, authenticated (07) |
| Sign-in kept across a restart | **FAIL**: after a restart Play on either Jellyfin film did nothing and no request reached the server (08); the keyring item held only the connection's first line ([B-171](../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts)). Reproduced twice |
| Library and local source across restarts | PASS |
| Upgrade rc.1 → rc.2, downgrade rc.2 → rc.1 | PASS: menu start, window and log after each |
| Remove, purge | PASS: `/opt/reflux` and the menu entry gone; the user's data kept; nothing named reflux left outside home, caches and package databases |
| Archive, then package | PASS for the package itself, but the menu kept opening the archive's copy ([B-173](../../../BETA-BUG-TRACKER.md#b-173-linux-packagesmd-after-an-archive-reflux-the-menu-keeps-opening-the-archives-copy), documentation fixed). One direct start of `/opt/reflux/bin/Reflux` removed the per-user entry, and the menu then opened the packaged Reflux |
| SELinux | Not applicable (Ubuntu uses AppArmor; no denial seen) |

Not done here: HEVC playback from Jellyfin (blocked by B-171 after the restart; the probe shows HEVC 8- and 10-bit software decoding), a screen reader, a controller, and anything that needs real graphics or sound hardware.
