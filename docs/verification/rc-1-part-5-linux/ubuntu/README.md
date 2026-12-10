# RC 1 Part 5, Phase 1: the Ubuntu QA VM

**Environment: VM.** `Reflux-QA-Ubuntu-26.04`:

- VirtualBox 7.2.22, running through Hyper-V ([`../env/`](../env/)).
- Ubuntu 26.04, GNOME on Wayland; Reflux runs through XWayland.
- VMSVGA, no VA-API, audio output off.

The VM was started on 2026-12-10 at 10:43 IST, in the state it was in when its process was ended. That was 10:33 the same morning, after a live snapshot of it had run for 17 hours and was abandoned; no snapshot was used. The file system check replayed the journal, cleared six orphaned inodes and reported the disk clean (`dumpe2fs`: clean).

**Packages:** the `1.0.0-rc.1` qualification build ([`../deb/`](../deb/), SHA-256 `b4b0a67d…3a320`, identical after copying into the guest). For the upgrade from one `.deb` to the next, an older package was built from the same tree, labelled `0.9.0-beta.3` (`3b2f3926…59941`, qualification only). The published Beta 3 tarball (`reflux-0.9.0-beta.3-linux-x64.tar.gz`) was also used; its SHA-256 `af2c0e4a…a974` matches the release's `SHA256SUMS`.

**Data used.** The guest's existing Reflux data (from Parts 2 and 3) was kept in place as the user's library. It holds 2 sources, 1 profile, 1,172 items, 26 watch states, 603 metadata records and 2,491 pieces of artwork. A copy was taken before anything was installed (`prior-data.tar`, in the guest only).

| Row | What was done | Result |
| --- | --- | --- |
| A8, M6 (Beta 3 tarball → `.deb`) | Beta 3 tarball extracted, its per-user menu entry installed (`X-Reflux-Managed`) and started (log: `Reflux 0.9.0-beta.3 (7113a04) started`); then `apt-get install` of the rc.1 `.deb` and a start from `/opt/reflux` ([10-tarball-to-deb.txt](10-tarball-to-deb.txt)) | PASS. `Setting up reflux (1.0.0~rc.1)`, exit 0; log `Reflux 1.0.0-rc.1 (1b421f5, modified) started`. The per-user entry is gone after the first start; every table's row count is unchanged. Library and Continue Watching shown, one dock icon ([screen](screens/10-rc1-after-upgrade.png)) |
| M2, M3 | `dpkg -s`, menu entry, icons ([10-tarball-to-deb.txt](10-tarball-to-deb.txt)) | PASS. `install ok installed`, `1.0.0~rc.1`, `amd64`, `Depends` ending in `libmpv2` (already installed); one `/usr/share/applications/reflux.desktop`, 5 icons, `installed-by-package` marker. Launched from the dock with the Reflux icon. It was launched by command, not typed into Activities' search |
| M7, remove | `apt-get remove` ([11-lifecycle.txt](11-lifecycle.txt)) | PASS. `deinstall ok config-files`; `/opt/reflux`, the menu entry and all 5 icons gone; no `mimeinfo.cache` line; data unchanged |
| M7, purge | install, then `apt-get purge` | PASS. Not installed, no `rc` line; data unchanged |
| M6, `.deb` → `.deb` | `0.9.0~beta.3` installed and started, then the rc.1 `.deb` over it | PASS. `Unpacking reflux (1.0.0~rc.1) over (0.9.0~beta.3)`, exit 0; one menu entry, 5 icons, no per-user entry; started, data unchanged |
| M7, reinstall | start after the upgrade | PASS. One process, log normal, data unchanged |
| M9, scaling | `gdctl` at 1920 × 1200 × 1.0, × 1.25, × 1.5 and 2560 × 1600 × 2.0, Reflux restarted at each ([09-scaling.txt](09-scaling.txt)) | PASS (keyboard only). Ubuntu 26.04 enables `scale-monitor-framebuffer` and `xwayland-native-scaling`, so at 125 % and 150 % XWayland reports `Xft.dpi` 192: Reflux draws at ×2.0 and GNOME scales the window down. At every scale the window is laid out like the shell around it ([100](screens/09-scale-100.png), [125](screens/09-scale-125.png), [150](screens/09-scale-150.png), [200](screens/09-scale-200.png)). Pointer targets were not checked (no pointer input into the VM) |
| M16, Secret Service | gnome-keyring running, `secret-tool` store, lookup and clear of a throwaway value; Reflux's log ([16-keyring.txt](16-keyring.txt)) | PASS, with two facts recorded. (1) Stock Ubuntu 26.04 has no `secret-tool`. Reflux then keeps sign-ins for the session only and says so in the log (A-09); the `.deb` does not pull in `libsecret-tools`. (2) With automatic sign-in, the login keyring is locked, and the first use opens GNOME's "Authentication required" prompt ([screen](screens/16-keyring-prompt.png)). With `libsecret-tools` installed and the keyring unlocked, the round trip worked and Reflux's start no longer logged the warning |
| B-160, test | `ChooserKeysWindowTest`, 3 runs in the session, at 1920 × 1200, the working tree's fix ([b160-chooser/](b160-chooser/)) | PASS, 3 of 3 (2 tests each, 0 failures) |
| B-160, a person's steps | packaged rc.1: Search, "abc", minimised (Super+H), Reflux launched again, "xyz" typed | PASS. The field reads "abcxyz" ([abc](screens/17-1-search-abc.png), [minimised](screens/17-2-minimised.png), [forward](screens/17-3-forward.png), [xyz](screens/17-4-typed-xyz.png)). Ubuntu's "System program problem detected" dialog was in front while Reflux was minimised: the crash reports are systemd's, from the stalls on 2026-12-09, not Reflux's. The typing still reached Reflux's field |
| M12, native-window fallback | `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` with `REFLUX_NATIVE_VIDEO_WINDOW=1` ([m12-native/](m12-native/)) | PASS, 2 of 2. The log has none of the integrated renderer's `linux-mpv-gl-integrated` lines (that renderer is skipped when the variable is set, `DesktopPlatform.kt`) |
| M18, window suite | `tools/ci/desktop-window-tests.sh --rerun` in the session at 1920 × 1200, the working tree ([window-suite/](window-suite/), SHA-256 list beside the XML) | 175 tests, **1 failed**, 18 skipped. The failure is `FirstRunTest`: the GTK look's folder chooser does not take the harness's answer. It is the same on CachyOS GNOME and passes there with the Metal look, so it is a test limitation. `PlayerChromeResizeTest` passed and `ChooserKeysWindowTest` passed 2 of 2. GNOME's Remote Desktop prompt was left open at the end ([screen](screens/18-remote-desktop-prompt-refused-left-open.png)); it was not granted, and was closed by restarting `xdg-desktop-portal-gnome`. One guest stall (VirtualBox: unresponsive) fell inside the run; a stall can only fail a test, never pass one, and the one failure is the known limitation |

<a id="m18"></a>
**Not run on Ubuntu:**
- **M11 and M15 (server playback, downloads):** the throwaway Jellyfin was not reachable from this guest. The same code passed on CachyOS: `JellyfinLiveTest`, `DesktopOfflineTest`, and 60 streamed plays.
- **Activities typed search for M3:** not done.
- **Pointer targets for M9:** not checked (no pointer input).

**Afterwards ([99-cleanup.txt](99-cleanup.txt)):**
- Screen lock and idle delay were reset to Ubuntu's defaults.
- The display is back at 1280 × 800.
- The temporary passwordless sudo drop-in is removed; sudo asks for the password again.
- The rc.1 qualification package, `sqlite3` and `libsecret-tools` were left installed.
- The VM was powered off.
