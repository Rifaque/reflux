# RC 1 Part 6: the environments built on the laptop

The physical laptop is inventoried in [inventory-physical.txt](inventory-physical.txt). The QA VMs could not be run in Part 6 ([baseline, section 2.2](../../../history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation)). In their place, the following ran as the developer's ordinary user. Each stayed private to the test processes, and each was stopped at the end of Part 6. `<scratch>` is a temporary folder of the session; `~/.cache/reflux-part6` held the downloaded and generated files.

## Nested GNOME (off-screen, the physical Intel GPU)

```sh
export GSETTINGS_BACKEND=memory XDG_SESSION_TYPE=wayland; unset DISPLAY
dbus-run-session -- gnome-shell --headless --wayland --wayland-display=reflux-qa-0 --virtual-monitor 1920x1080@60
```

- **Its Xwayland:** `:2`, reached with the `.mutter-Xwaylandauth.*` file named on that Xwayland's command line.
- **Renderer:** `glxinfo` there reports "Mesa Intel(R) Graphics (ARL)", Mesa 26.0.8.
- **Settings:** GNOME's settings are in memory, so the developer's are neither read nor changed.
- **The scale tests:** a second instance at 3840 × 2160.

## Nested KWin 6.6.7 (off-screen)

- **The packages:** `kwin-wayland 4:6.6.7-0ubuntu0.1` and its dependencies, 125 packages. Each was fetched with `apt-get download`, which needs no root, and unpacked with `dpkg-deb -x` into `~/.cache/reflux-part6/kde/root`. Nothing was installed on the system.
- **Its environment:** `LD_LIBRARY_PATH`, `QT_PLUGIN_PATH`, `QML_IMPORT_PATH`, `XDG_DATA_DIRS` and `XDG_CONFIG_DIRS` point into that folder, with private `XDG_CONFIG_HOME`, `XDG_STATE_HOME`, `XDG_CACHE_HOME`, `XDG_DATA_HOME` and `XDG_RUNTIME_DIR`.
- **Its Xwayland:** `:4`. KWin manages it as its window manager (`_NET_WM_NAME` "KWin"), as on Plasma.

```sh
KWIN_COMPOSE=Q dbus-run-session -- kwin_wayland --virtual --xwayland --socket wayland-kde --width 1920 --height 1200
```

## Private sound

**PipeWire 1.6.2:** Ubuntu's stock `pipewire.conf` plus one object, a null sink, which is the graph's driver:

```
{ factory = adapter
    args = {
        factory.name     = support.null-audio-sink
        node.name        = reflux-qa-sink
        node.description = "Reflux QA sink (private)"
        media.class      = Audio/Sink
        audio.rate       = 48000
        audio.position   = [ FL FR ]
        node.driver      = true
        priority.driver  = 1000
        priority.session = 1000
        monitor.channel-volumes = true
    }
}
```

**WirePlumber 0.5.13:** with every device monitor disabled, so no hardware is ever opened:

```
wireplumber.profiles = { main = {
  monitor.alsa = disabled  monitor.alsa-midi = disabled  monitor.bluez = disabled  monitor.bluez-midi = disabled
  monitor.v4l2 = disabled  monitor.libcamera = disabled  support.reserve-device = disabled  support.portal-permissionstore = disabled
} }
```

**How they ran:**
- Both ran in one `dbus-run-session`, with private `XDG_STATE_HOME`, `XDG_CONFIG_HOME` and runtime folder.
- Test processes reached it through `PIPEWIRE_RUNTIME_DIR=<scratch>/pw/rt` and `PIPEWIRE_REMOTE=pipewire-0`, with `PULSE_SERVER` pointed at a socket that does not exist.
- The graph's data loop ran with real-time scheduling (`data-loop.0`, round-robin, priority 20), as the session's does.
- Recording: `pw-record --target reflux-qa-sink -P '{ stream.capture.sink=true }' --format f32 --rate 48000 --channels 2`.

## Throwaway Jellyfin server

| Item | Value |
| --- | --- |
| Download | `https://repo.jellyfin.org/files/server/linux/latest-stable/amd64/jellyfin_12.4-amd64.tar.gz` |
| Archive SHA-256 | `e835e224571ac9186eed1d2239eeb0e972ab31eb61ade44594289afc94c15875`. **Recorded here, not checked against a published checksum** (none was found beside the file), so it identifies the file used but does not prove its authenticity |
| Contents | 466 entries, all under `jellyfin/`, no setuid or setgid file. One executable: `jellyfin`, a .NET 10 application host (ELF x86-64), SHA-256 `ce32ad6108f262fd0d49922b321d2a085157b14eafbe1ebb77f244592b86bf86` |
| Version | Server 12.4.0, as the server reports (`/System/Info/Public`); its `Jellyfin.Api` assembly is 12.0.0 |
| Run as | The developer's user, unprivileged; `--datadir`, `--configdir`, `--cachedir` and `--logdir` inside `~/.cache/reflux-part6/jellyfin`; `--ffmpeg /usr/bin/ffmpeg --nowebclient` |
| Network | `network.xml`: `LocalNetworkAddresses` 127.0.0.1, IPv6 off, auto-discovery, UPnP and remote access off. Checked with `ss`: one listener, TCP `127.0.0.1:8096`; no UDP |
| Library | One "Movies" library whose folder holds only symbolic links: to the Part 3 copy of a 10-bit HEVC film, two synthetic files and a generated 40-minute test film. Nothing else of the developer's |
| Account | A throwaway account made in the server's set-up, used only here |
| The first attempt | The session's permission policy refused to run the downloaded server. It ran after the developer's instructions for it (inspect the archive and binary first, unprivileged, localhost only) |
| Ended | Stopped at the end of Part 6, and its folder removed (`~/.cache/reflux-part6/jellyfin`) |

## Media made for Part 6 (outside the repository)

Each tone film is the video stream of an existing synthetic file, copied unchanged, with a continuous 997 Hz sine (AAC, 256 kb/s, stereo, 48 kHz) as its sound:

| File | Video | SHA-256 |
| --- | --- | --- |
| `tone-hevc10-2160p.mkv` | HEVC Main 10, 3840 × 2160, 23.976 (from `hevc10-2160p23976-aac48k-5min.mp4`) | `1dd7ff4d…9120` |
| `tone-hevc10-1080p.mkv` | The same, re-encoded at 1920 × 1080 (x265, Main 10) | `418e2eb33ebd69c3fc7afed06736a4ff24cf8575faccfccbdbde56e23cbe75c2` |
| `tone-h264-1080p.mkv` | H.264 1080p (from the synthetic set) | `34cfb5b9…6085` |
| `tone.wav` | The tone alone | `832a61fb…a26085` |
