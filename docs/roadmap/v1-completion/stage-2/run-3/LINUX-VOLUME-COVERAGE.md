# Linux master volume (PLAY-17): coverage

How the desktop player's volume reaches the system volume on Linux across distributions, desktops, audio stacks and Reflux's packages (D-74, with D-58 and D-60). The Windows adapter and the port (`SystemVolume`) are unchanged. Desktop-session rows are **deferred to Beta 4 final testing (D-76)**: the Ubuntu and CachyOS QA VMs were removed on purpose and fresh ones are made then. Nothing here is a claim about a Linux desktop session.

## 1. Design in one paragraph

Master volume on Linux is the default sink of the session's **sound server**. A desktop's volume control (GNOME's Settings and shell menu, KDE's Plasma applet, Cinnamon, Xfce, MATE, LXQt, Budgie, a tiling window manager's keybinding running `wpctl` or `pactl`) is a client of that same server, so a change from any of them is a change of the same value that Reflux reads. The desktop therefore does not select a backend; **what answers does**. Reflux asks, in order, and keeps the first that can read the default sink:

| # | Backend | Needs | Events | Used when |
| --- | --- | --- | --- | --- |
| 1 | libpulse through JNA (`libpulse.so.0`) | the client library and a PulseAudio-protocol server (PulseAudio, or PipeWire's `pipewire-pulse`) | server pushes sink and server events | the normal case |
| 2 | `pactl` subprocesses | the `pactl` binary and the same server | `pactl subscribe` | libpulse cannot be loaded or connected but `pactl` can |
| 3 | `wpctl` | WirePlumber on PipeWire | none: polled every 2 s | PipeWire without its PulseAudio layer |
| 4 | `amixer` (`Master`, then `PCM`) | alsa-utils and an ALSA mixer | none: polled every 2 s | no sound server at all |
| 5 | none | | | the port's value is `null`; the interface says "System volume unavailable · Reflux volume" (D-58) |

Libpulse is primary because it needs no subprocess, delivers events without a watcher process, and does not need the `pactl` binary, which is in an optional package on several distributions (section 3). `pactl` stays as the fallback because it is a different failure surface (it works if the JNA binding cannot load). The choice is made at run time by what works, not by a distribution or desktop name; the backend in use is recorded once in the diagnostics ("The system volume is followed through libpulse"), and again only if the working backend changes. A failing backend is replaced by the next one that answers, and the subscription of the old one ends so the adapter follows the new one. A server that restarts is reconnected to by libpulse (a failed context is torn down and rebuilt on the next call) and the adapter's worker looks again every five seconds while unreachable.

Code: `LibPulseTool.kt`, `LinuxVolumeBackends.kt` (wpctl, amixer, the chain), `LinuxMasterVolume.kt` (adapter, pactl), `MasterVolumeSupport.kt` (scale, echo rules). Every backend reports in PulseAudio's scale and goes through the same `PulseSinkVolume` model and `WriteEchoes`, so echo handling is identical.

### Scale and balance

- The port is 0 to 100. A system level above 100 % (PulseAudio and PipeWire allow it) is **shown as 100**. Reflux never writes above 100 %.
- Asking for 100 while the system is above 100 % writes nothing: pressing "up" at the top does not turn a 150 % system down to 100 %. Any other level is written and replaces the amplified one.
- libpulse, `pactl` and `amixer` keep the balance between channels (each channel is scaled in proportion, `amixer` writes one percentage per channel). `wpctl` has one volume for the sink: it writes the channels' average and balance is not kept.
- Writes never throw, nothing is restored on close, and Reflux's own writes are not reported as outside changes (echo window 300 ms, tolerance 1 %, as before).
- Polling (wpctl, amixer): one or two process starts every 2 s (about 0.5 % of one core). An outside change is seen within two seconds; with events it is immediate.

## 2. Acceptance criteria for the chain (PLAY-17, Linux)

The existing criteria are unchanged: Reflux's volume is the default sink's volume and mute; outside changes show in Reflux without touching it; Reflux's writes are not reported back as outside changes; a drag does not jump back (late echoes of older writes are ignored); a changed default output device is an outside change with its own volume; when the volume cannot be reached `volume` is null, nothing is written, and Reflux says so. Added by D-74:

1. L1. No distribution, desktop or tool is assumed: with no libpulse, no `pactl`, no `wpctl` and no `amixer` the value is null and the diagnostics say so once.
2. L2. The first backend that reads the default sink is used; the order is 1, 2, 3, 4; the choice is recorded once.
3. L3. When the chosen backend stops answering, the next one that answers takes over and its events are followed.
4. L4. Echo suppression behaves the same for every backend.
5. L5. A level above 100 % reads as 100 and is not lowered by asking for 100.
6. L6. Each backend's output is parsed tolerantly (see the unit tests: wpctl muted and amplified, amixer mono, stereo, unbalanced, without switch, capture-only, dB lines).
7. L7. A sandbox that grants only the pulse socket works through libpulse without `pactl`.

## 3. Research: audio stack and tools by distribution

"Default" is what the distribution's own documentation or package metadata says for a standard desktop install; it is not read from a machine here. Rows marked (K) rest on package knowledge that this run could not re-open (the Fedora and Arch wiki pages refused automated fetches); they should be re-checked before they are relied on.

| Distribution | Default sound server | `pactl` by default | `libpulse.so.0` | `wpctl` | `amixer` | Backend that applies |
| --- | --- | --- | --- | --- | --- | --- |
| Ubuntu 22.04+ and flavours (Kubuntu, Xubuntu, Lubuntu, Ubuntu MATE, Budgie) | PipeWire with `pipewire-pulse` since 22.10 (K); PulseAudio on 22.04 | usually (`pulseaudio-utils`) (K) | yes (`libpulse0`) | with `wireplumber` (K) | `alsa-utils` common (K) | libpulse |
| Debian 12 / 13 | PipeWire with `pipewire-pulse` is the GNOME default on 12 and the expected default on 13 ([Debian wiki](https://wiki.debian.org/PipeWire)); other desktops may keep PulseAudio on 12 | `pipewire-pulse` only **suggests** `pulseaudio-utils` ([package page](https://packages.debian.org/trixie/pipewire-pulse)): can be absent | yes (`libpulse0` is a dependency of `pulseaudio-utils` and of most audio clients) | `wireplumber` is a **recommends** of `pipewire-pulse`; the package "contains the WirePlumber daemon and command-line utilities" ([page](https://packages.debian.org/trixie/wireplumber)) | `alsa-utils` (K) | libpulse; pactl may not exist |
| Fedora Workstation / KDE spin | PipeWire with `pipewire-pulseaudio` since Fedora 34 (K) | via `pulseaudio-utils` (K) | yes (`pulseaudio-libs`) (K) | `pipewire-utils` / wireplumber (K) | `alsa-utils` (K) | libpulse |
| Bazzite (Fedora Atomic, immutable) | PipeWire, as Fedora (K) | as Fedora, in the image (K) | yes | yes (K) | (K) | libpulse; the host image cannot be changed by the user, which makes a hard dependency on any one tool a risk |
| Arch, CachyOS, Manjaro | PipeWire is the installer default on CachyOS (K); on Arch the user chooses: `pipewire-pulse` provides `pulse-native-provider` and depends on `libpulse` ([page](https://archlinux.org/packages/extra/x86_64/pipewire-pulse/)) | `pactl` ships in `libpulse` (K); not shown by the fetched page | `libpulse` is a required dependency of `pipewire-pulse` | `wireplumber` (K) | `alsa-utils` (K) | libpulse |
| Linux Mint (Cinnamon, MATE, Xfce) | PulseAudio on Mint 21; PipeWire from Mint 22 (K) | yes (K) | yes | only with PipeWire | yes (K) | libpulse |
| openSUSE Tumbleweed / Leap | PipeWire on Tumbleweed and recent Leap (K); PulseAudio before | `pulseaudio-utils` (K) | yes (`libpulse0`) | with `wireplumber` | `alsa-utils` | libpulse |
| Pop!_OS | PipeWire with `pipewire-pulse` (K) | yes (K) | yes | yes (K) | (K) | libpulse |
| elementary OS | PipeWire from 8 (K); PulseAudio before | (K) | yes | with PipeWire | (K) | libpulse |
| NixOS | the user's configuration: `services.pipewire` (with `pulse.enable`), PulseAudio, or neither (K) | whichever `pulseaudio` or `pipewire` package is installed | yes only if the profile includes it; the JNA call may not find `libpulse.so.0` outside a store path | `wpctl` only if `wireplumber` is in the profile | `alsa-utils` if installed | libpulse, else pactl, wpctl, amixer, else none: the chain exists for this case |
| Void | none by default: the user installs PipeWire or PulseAudio and its runit services (K) | no | only if installed | only if installed | `alsa-utils` common | chain; none until a server or mixer exists |
| Gentoo | the user's USE flags: `pipewire-alsa`, `sound-server`, `pulseaudio` (K) | with `media-sound/pulseaudio` or `libpulse` built with tools (K) | if built | if `wireplumber` | `alsa-utils` | chain |
| Alpine (musl) | none by default; `pipewire`, `pipewire-pulse` or `pulseaudio` are optional (K) | `pulseaudio-utils` optional | musl: the bundled Java runtime is glibc, so Reflux's Linux package does not run on stock Alpine without a glibc layer | | | not supported by the packages; out of scope until a musl build exists |

### Desktops (the claim to verify: master volume is independent of the desktop)

The claim holds at the protocol level: GNOME, KDE Plasma, Cinnamon, MATE, Xfce, LXQt, Budgie and the tiling window managers all adjust volume through the sound server (PulseAudio protocol, or WirePlumber's API for `wpctl` keybindings), so the value Reflux reads is the one they set. The PipeWire documentation describes `pipewire-pulse` as "a PulseAudio-compatible daemon … that can directly take the place of PulseAudio's daemon" ([man page](https://docs.pipewire.org/page_man_pipewire-pulse_1.html)), and Debian's wiki gives `pactl info` as how a client tells them apart ([wiki](https://wiki.debian.org/PipeWire)). What is **not** independent is the *route* from the key press: some desktops step the volume by 5 %, KDE can raise above 100 % with a setting, and GNOME's "over-amplification" switch allows up to 150 %. Reflux's mapping above covers these. X11 versus Wayland does not matter for audio. Verified here only with WSLg's PulseAudio (section 5); each desktop's own control was not exercised.

| Desktop | Volume key and applet go through | Affects Reflux |
| --- | --- | --- |
| GNOME (Mutter, X11 and Wayland) | PulseAudio protocol (Mutter / gnome-settings-daemon through libpulse) (K) | none |
| KDE Plasma (X11 and Wayland) | PulseAudio protocol (Plasma PA) (K) | none |
| Cinnamon, MATE, Xfce, LXQt, Budgie | PulseAudio protocol (K) | none |
| Tiling WMs (i3, sway, Hyprland) | the user's keybinding: `pactl`, `wpctl`, `pamixer` or `amixer` | all reach the same server except `amixer`-on-ALSA keybindings on a PipeWire system, which act on the card under the server and may not move the sink Reflux reads |

## 4. Packaging forms ([LINUX-PACKAGES.md](../../../../release/LINUX-PACKAGES.md))

| Form | Audio tools it depends on | Effect |
| --- | --- | --- |
| Archive (`.tar.gz`) | none of its own; libmpv from the distribution | libpulse from the system; the chain probes the rest |
| `.deb`, `.rpm`, Arch package | libmpv; no `pactl`, `wpctl` or `alsa-utils`; no dependency on a sound server | as the archive. libmpv's own audio output needs a server or ALSA, so a machine that plays has one of them |
| Flatpak | not built (2026-12-11) | If it is ever built: `--socket=pulseaudio` gives the pulse socket ([Flatpak docs](https://docs.flatpak.org/en/latest/sandbox-permissions.html)), so libpulse in the runtime connects to the host's server (PipeWire's pulse layer included). The runtime's contents were not checked: libpulse is present in the freedesktop runtime (K), `pactl` is not to be relied on. That is why libpulse is the first backend. `wpctl` and `amixer` would not work in the sandbox. |
| AppImage | not built | libpulse from the host; same as the archive |

## 5. Evidence

All results are from the machines named. None is a native Linux desktop session.

| Evidence | Environment | Result |
| --- | --- | --- |
| Unit tests with fakes: backend order, fallback, throwing backend, no backend, switch on failure, once-only record, wpctl and amixer parsing and writes, amplified levels, echo model through the chain | Windows 11 host, JVM (physical machine; software only) | passes (`LinuxVolumeBackendsTest` 12, `PulseMasterVolumeTest` 9, `MasterVolumeSupportTest` 7) |
| Gated round trips: the chain, libpulse alone, `pactl` alone: own level and mute write, read-back, restore, no own write reported as outside | WSL2 Ubuntu 24.04 (VM) against WSLg's PulseAudio, default sink `RDPSink` (not the Windows volume) | passes; the chain chose libpulse |
| An outside client (`pactl`) changes the level while the adapter runs: seen by libpulse (events) and by `pactl subscribe`; a 120 % sink reads as 100 | same | passes; sink restored to 100 %, unmuted |
| `libpulse.so.0` loaded by soname with no `libpulse.so` development link installed | same | works: only `libpulse.so.0` is present in this WSL |
| `wpctl`, `amixer` round trips | WSL2 | **skipped: neither binary is installed in this WSL** and nothing was installed. Their parsing, writes and polling wiring are covered by fakes only |
| Clean-distribution package checks (which of the four tools a base image has) | Docker | **not done**: Docker Desktop's engine was not running and was not started (disk at 97 %); the table in section 3 is from package pages and knowledge, not from images |

## 6. Not verified

- A native desktop session on any distribution (GNOME, KDE Plasma, Cinnamon, Xfce and the others), X11 or Wayland, and the desktop's own volume keys and applet: **deferred to Beta 4 final testing (D-76)**, with fresh Ubuntu and CachyOS VMs.
- A real PipeWire server (`pipewire-pulse`) and WirePlumber's `wpctl`: WSLg runs PulseAudio, so libpulse against pipewire-pulse is not exercised; the protocol is the same by design, and this is the largest untested assumption.
- Real `wpctl` and `amixer` output on a machine (parsers follow the documented formats and the cases in the tests).
- `wpctl`'s handling of channel balance on write, and `amixer` muting a control that has no switch.
- Server restart and default-device change against a live server (covered by the model tests and the failure paths of the chain, not by killing a real server).
- Bluetooth, USB and HDMI sinks, per-application volumes, and several sound cards.
- Flatpak, AppImage, NixOS, Void, Gentoo, Alpine and Bazzite rows are reasoned from package metadata, not run.
