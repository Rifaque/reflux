# Platform capability research: playback

Research for the playback-depth items formerly planned as [V1.2](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15), now V1.0 scope. Read-only: nothing here is implemented, and nothing was run on a device or display. Date of research and of every external access: 2026-12-13.

Evidence labels: **[R]** repository, **[O]** official documentation, **[T]** third-party product research, **[I]** engineering inference. Confidence is high, medium or low. Status words follow the project vocabulary (Implemented and verified; Implemented, needs refinement; Partially implemented; Missing; Research required; Blocked by an external dependency; Not applicable). Platform cells: **F** feasible, **FH** feasible, needs hardware to verify, **N** not feasible, **U** unknown (what would settle it is stated).

## 1. Summary

| # | Item | Status now | Windows | Linux | Android phone/tablet | Android TV | Fire TV | Complexity | Risk |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Audio passthrough | Partially implemented (Android: Media3 does it by itself, reported, never heard; desktop: absent) | FH | FH | FH | FH | FH | L | High (no receiver) |
| 2 | Desktop HDR output | Research required (the code claims "never"; the pinned libmpv may already do it on Windows) | FH | N now (XWayland, render API) | n/a | n/a | n/a | M on Windows, XL on Linux | High |
| 3 | Android background audio | Missing by decision (2026-10-13, 2026-11-13) | n/a | n/a | F | F | FH | M | Medium (Play declaration, Android 17) |
| 4 | Android background downloads | Missing by decision (OFFLINE.md) | n/a | n/a | F | F | F (API 28 to 30 constraints) | M | Medium |
| 5 | Desktop media keys and system controls | Partially implemented (Windows keys only while focused; none on Linux) | F | F | n/a | n/a | n/a | M Windows, M Linux | Medium |
| 6 | Multi-part files | Partially implemented (part parsed and stored; nothing joins parts) | F | F | F | F | F | M | Low |
| 7 | Disc structures | Missing (classified and skipped) | FH after a build change | FH (system libmpv) | N | N | N | L | Medium (build, legal, UX) |
| 8 | Subtitle styling | Partially implemented, largely done | Implemented, needs refinement | same | same | same | same | S to M | Low |
| 9 | Picture controls | Missing | F | F | FH (Media3 effects) | FH | FH | M | Medium |
| 10 | Seek-bar space, chapters, track lists | Implemented, needs refinement (chapters, tracks exist; no chapter step keys; no video-track list) | F | F | F | F | F | S | Low |
| 11 | Playback speed | Implemented, needs refinement (7 steps; passthrough interaction unverified) | F | F | F | F | F | S | Low |
| 12 | Accurate capability reporting | Partially implemented | needs HDR fix | needs spdif | passthrough unheard | same | same | S to M | Medium |

Findings that change scope:

1. **HDR on Windows is probably not "never".** The pinned libmpv is 0.42.0 (`tools/libmpv/sources.txt`). From 0.41 `--target-colorspace-hint` defaults to `auto`, and the D3D11 context reads the display's colour space and sets the swapchain accordingly (section 3). Reflux never sets the option, yet `DesktopCapabilities.ENGINE_OUTPUTS_HDR = false` and PLAYBACK.md say HDR is always tone-mapped. One of the two is wrong, and only an HDR display settles which.
2. **The licence reason for several "no" decisions has lapsed.** DECISIONS.md (2026-11-01) rejects the GPL-3.0 FFmpeg decoder for Android because Reflux was proprietary, and the Windows libmpv is built LGPL-only (`build.sh`: no libdvdnav). Reflux has been GPL-3.0-or-later since 2026-11-19. The licence decision of 2026-11-19 kept the Windows libmpv as an LGPL build ("Unchanged: Windows keeps its working LGPL libmpv build"), so adding GPL parts for discs needs that decision reopened.
3. **Android 17 background-audio hardening** makes a foreground service with while-in-use capability a requirement for audio in the background when targeting API 37. Reflux targets 36 today.
4. **UIDT jobs need API 34.** Fire OS 8 (API 29 and 30) and Fire OS 7 (API 28) cannot use them; Reflux's Fire TV is Fire OS 8.
5. **Disc playback cannot reach network sources.** mpv's `bd://` and `dvd://` open a device or path; Reflux's SMB and WebDAV sources are not file paths.

## 2. Audio passthrough

### Status now

- **[R] Android.** `AndroidCapabilities.kt` reads the output's encodings (`AudioFormat.ENCODING_AC3`, `E_AC3`, `E_AC3_JOC`, `DTS`, `DTS_HD`, `DOLBY_TRUEHD`) and Media3's `AudioCapabilities.getCapabilities(...).isPassthroughPlaybackSupported`. An empty `encodings` list leaves passthrough unknown, not none (PLAYBACK.md section 1, defect 4). `Media3Player.create()` builds `ExoPlayer.Builder` with default audio sink options and does not disable passthrough, so Media3 chooses it whenever the output supports the format. [I] medium.
- **[R] Desktop.** `DesktopCapabilities.of` returns `audioPassthrough = emptySet()` and `atmosPassthrough = UNSUPPORTED`; `MpvPlayer.defaultOptions` has no `audio-spdif`, no `audio-exclusive`. On Windows the audio output is libmpv's choice (`AudioOutputTest.windowsLeavesTheChoiceToLibmpv`), on Linux `pipewire,pulse,alsa` (B-108).
- **[R] Evidence.** PLAYBACK.md section 4 and section 17: "all passthrough is unverified, everywhere"; no receiver was available. The real library has no TrueHD or DTS-HD; E-AC-3 has 41 tracks (34 Atmos).
- **Tests that exist:** `AndroidCapabilitiesTest` (encoding mapping), `DesktopCapabilitiesTest`, `AudioOutputTest`, `PlaybackPlannerTest` (planner prefers passthrough where known). **Missing:** any test of what the sink actually did (Media3 `AudioSink` output mode), any heard or measured passthrough, a desktop capability probe.

### Platform facts

| Platform | Mechanism | Source | What can be observed |
| --- | --- | --- | --- |
| Windows | `--audio-spdif=ac3,eac3,dts,dts-hd,truehd` over WASAPI; `--audio-exclusive=yes` for exclusive mode | [O] mpv manual, https://mpv.io/manual/stable/ (`--audio-spdif`, `--audio-exclusive`, `wasapi`), accessed 2026-12-13 | `audio-device-list`, `audio-out-params`, `current-ao` after a play. Whether a receiver accepts the stream cannot be read beforehand: the manual says "receiver and OS support varies" |
| Linux | Same option; the manual lists exclusive mode for `pipewire`, not for `alsa` or `pulse`; passthrough through PipeWire depends on the sink exposing IEC958 formats | [O] mpv manual (same page); PipeWire sink behaviour [I] low | `audio-device-list` lists `alsa/iec958:` style devices; whether PipeWire offers them is distribution-specific |
| Android TV, Fire TV, phones | Media3 `DefaultAudioSink` plays encoded audio in `OUTPUT_MODE_PASSTHROUGH` when `AudioCapabilities` allows the encoding | [O] Media3 1.11.1 source, `DefaultAudioSink.java` and `AudioCapabilities.java` (raw.githubusercontent.com/androidx/media/1.11.1/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/audio/), accessed 2026-12-13 | `AudioCapabilities.isPassthroughPlaybackSupported(format, attributes)`, HDMI plug broadcast, `AudioManager.getDevices` encodings. On Fire OS the "external surround sound" setting can force encodings (`AudioCapabilities.java`: `external_surround_sound_enabled`) |

mpv itself warns: "There is not much reason to use this. HDMI supports uncompressed multichannel PCM" (same manual page). The case for passthrough is Atmos objects (E-AC-3 JOC, TrueHD Atmos), DTS:X and a receiver's own decoding, and bit-exact output.

**Speed interaction.** [O] Media3: `DefaultAudioSink.shouldApplyAudioProcessorPlaybackParameters()` does not apply speed or pitch to passthrough or offload audio, because it "would require decoding/re-encoding" (1.11.1 source, line about 1739). What the player does with a speed change while passing through is not documented; [I] low. mpv: [O] the manual says speeds other than 1.0 insert `scaletempo2` (a PCM filter), which cannot run on a compressed stream; the behaviour with `audio-spdif` is not documented in the manual (research required).

### Platform matrix

| | Windows | Linux | Phone, tablet | Android TV | Fire TV |
| --- | --- | --- | --- | --- | --- |
| Passthrough possible | FH | FH | FH (HDMI/USB DAC only; speaker N) | FH | FH |
| Atmos (JOC / TrueHD) | FH | FH | FH | FH | U: Fire OS 8 decoder list shows no JOC decoder; passthrough over HDMI needs a receiver |
| Observable beforehand | No (tried at play) | No | Yes (Media3) | Yes | Yes, with the "Dolby Digital Plus" device setting caveat |

### Hardware needed

An HDMI AVR or soundbar that lights its Dolby/DTS indicator (Atmos-capable for JOC), ideally one with TrueHD/DTS-HD; a TOSLINK DAC is not enough for HD formats. The Xiaomi Pad 7 has only speakers. The Fire TV Stick 4K Plus and a Windows PC with HDMI audio are the available sources; the Google TV emulator cannot pass through (emulator result is never physical).

### Risk and complexity

- **Risk: High.** Wrong passthrough gives silence or noise (Plex's own article warns of "silence, noise, and playback stuttering", [T] https://support.plex.tv/articles/audio-configuration/, accessed 2026-12-13). Needs a per-device opt-in, never an automatic default on desktop.
- **Complexity: L.** Desktop: an observed-capability probe (try, listen is impossible; read `audio-out-params` after start and record `spdif-*` format), a setting per output device, fallback when the output refuses, speed and volume interaction (volume and mute do not work on a compressed stream), and capabilities wired to `DeviceCapabilities.audioPassthrough`. Android: mostly verification, plus the speed rule.

### Recommended direction

1. Android first: it already exists, so verify it (no code) and add the speed rule: if passthrough is active and speed is not 1.0, restrict the player to PCM for that playback (a track-selection constraint) or refuse the speed with a stated reason. Never silently ignore.
2. Desktop: opt-in "Pass through" in Audio settings, off by default (consistent with the project's off-by-default stance for felt features), per codec, set per playback from the plan; capabilities derive from what `audio-out-params` reported on a play that used it, never from the setting alone ("observed, never declared").
3. Exclusive mode is a separate, off-by-default choice with its warning (locks out other applications).

### Acceptance criteria (measurable)

- With an AVR, a Fire TV Stick 4K Plus (Fire OS 8) and a Windows PC: for AC-3, E-AC-3 5.1, E-AC-3 JOC, DTS, plus TrueHD and DTS-HD MA files where available, the receiver's display shows the native format (photographed), recorded in VERIFICATION.md with the device model.
- `PlaybackReport` shows delivery "passthrough" only when the engine reported an encoded output (`audio-out-params` or `AudioSink` output mode), never from the setting.
- A device whose output refuses the format plays the same file as PCM within 3 s with a notice and the capability recorded as unsupported for that output.
- Speed change during passthrough: a test fixes the rule (PCM fallback or refusal); the audio never drifts from the picture over 10 minutes at 1.25x (A/V offset logged by `REFLUX_PLAYBACK_TIMING` within 50 ms).
- Unit tests: capability mapping per output list; `DesktopCapabilitiesTest` for observed passthrough; no test passes on a declared value.

## 3. Desktop HDR output

### Status now

- **[R]** `DesktopCapabilities.ENGINE_OUTPUTS_HDR = false`; the display's HDR state is read (`WindowsDisplays` via `DisplayConfigGetDeviceInfo` advanced colour; `ObservedCapabilities` logs "on (played as SDR: the engine does not output HDR)"); `canToneMap = true`. PLAYBACK.md section 4: "HDR10, HLG: tone-mapped to SDR always"; Dolby Vision "tone-mapped; never output". The Windows decision of 2026-10-09 chose a native child window (`wid`) precisely to keep HDR output possible.
- **[R]** `MpvPlayer.defaultOptions`: `vo=gpu-next,gpu` on Windows, `gpu-next,gpu,xv,x11` on Linux; no `target-colorspace-hint`, `target-colorspace-hint-mode`, `target-trc`, `target-peak` or `tone-mapping` option anywhere in `playback/mpv`.
- **Tests:** none for HDR output. Fixture `hevc-2160p-hdr10.mkv` proves signalling is read (PLAYBACK.md section 11). There is no HDR or Dolby Vision media in the real library.

### Windows: what the pinned build allows

- **[R]** `tools/libmpv/sources.txt`: mpv 0.42.0, libplacebo 7.387.0, FFmpeg 9.0.2. `build.sh` configures `-Dd3d11=enabled -Dgl-win32=enabled -Dvulkan=disabled -Degl-angle=disabled`, libplacebo `-Dd3d11=enabled -Dlibdovi=disabled`.
- **[O]** mpv 0.42.0 source, `DOCS/interface-changes.rst`: under 0.41.0, "change `--target-colorspace-hint` to `auto` by default. Auto mode will also enable hint for SDR formats if target metadata is reported by current output context" (https://raw.githubusercontent.com/mpv-player/mpv/v0.42.0/DOCS/interface-changes.rst, accessed 2026-12-13). The 0.40.0 `options.rst` still said "Default: no" (same repo, tag v0.40.0).
- **[O]** `video/out/vo_gpu_next.c` (v0.42.0): with `target_hint == -1` the hint is applied when the context reports a target transfer function; `video/out/d3d11/context.c` (v0.42.0) `d3d11_target_color_space` reads the output description from the window handle (`mp_dxgi_output_desc_from_hwnd`) unless the context is in composition mode, and `d3d11_target_ref_luma` reads the SDR white level.
- **[O]** manual: "Currently, this is supported on Wayland, D3D11 and winvk contexts" and "Requires a supporting driver and `--vo=gpu-next`" (https://mpv.io/manual/stable/).
- **[I] (medium):** with Windows HDR switched on, the pinned libmpv in Reflux's `wid` child window very likely already sets an HDR10 swapchain, so HDR plays as HDR while `ENGINE_OUTPUTS_HDR` says otherwise. Not observed. Unknowns: whether DWM composes the layered, transparent controls window (the overlay, DECISIONS.md 2026-10-09) over an HDR swapchain without altering colours; how `vo=gpu-next` falls back to `gpu` on a driver without gpu-next support (then no hint); behaviour of SDR content with the hint on an HDR desktop (the 0.41 change "will also enable hint for SDR formats"), which could change how SDR looks.
- **Dolby Vision:** libplacebo's Dolby Vision reshaping is a build option (`dovi`, `libdovi`, v7.351.0 `meson_options.txt`); Reflux builds `-Dlibdovi=disabled`. [I] medium: profile 5 (no HDR10 base layer) will show wrong colours without RPU reshaping; profile 7 and 8 play their base layer. Reflux already treats profile 5 as unsupported in the planner ("a profile with no decoder was counted as DV; it now counts as its base layer, and profile 5 as unsupported", PLAYBACK.md section 13). **Honest wording:** Dolby Vision is never output as Dolby Vision on desktop; at best an HDR10 base layer (profiles 7, 8.1) is shown.
- **Tests and tools needed:** an HDR display with Windows HDR on; mpv's `stats` or `video-out-params` / `video-target-params` properties (`colormatrix`, `gamma` = `pq`) read through libmpv to prove what was sent; a photographed or measured luminance is not required to prove the colour space, only the swapchain parameters.

### Linux

- **[R]** the integrated renderer (`MpvGlRender`, `LinuxGlVideo`, `linux-mpv-gl-integrated`) renders into a texture in Skiko's OpenGL context; Reflux runs through XWayland on GNOME and Plasma (CLAUDE.md, Ubuntu QA VM).
- **[O]** GNOME 48 introduced system-level HDR for Wayland apps that support it (https://release.gnome.org/48/, accessed 2026-12-13). Wayland's colour-management protocol is the mechanism ("HDR is supported by Wayland's Color management and HDR protocol", [T] https://wiki.archlinux.org/title/HDR, accessed 2026-12-13, which also states "X.org has no plans to support HDR"). mpv's Wayland HDR path is `--gpu-context=waylandvk` (Arch wiki, [T]).
- **[I] (high):** HDR is not reachable with the current Linux design for three independent reasons: (1) Reflux's window is an X11 client under XWayland, which has no HDR; (2) the integrated renderer draws into an SDR OpenGL framebuffer owned by Skia, so mpv has no swapchain to hint; (3) the fallback native window (`wid`) is also X11. HDR would need a native Wayland client with a colour-management surface and a Vulkan or Wayland-EGL video path owned by libmpv, i.e. abandoning the integrated renderer (B-084) for HDR content, or a native Wayland toolkit. Whether the JDK and Skiko in use offer a Wayland toolkit is not established.
- **Distribution variance:** Ubuntu 24.04 ships mpv 0.37 (hint option default `no`; CLAUDE.md, PLAYBACK.md section 20), Ubuntu 26.04 ships 0.41 (`auto`).

### Platform matrix

| | Windows | Linux X11/XWayland | Linux native Wayland |
| --- | --- | --- | --- |
| HDR10 output | FH (likely already working) | N | U: needs a native Wayland path |
| HLG | FH | N | U |
| HDR10+ | Tone-mapped from static layer; dynamic only via `source-dynamic`, experimental | N | U |
| Dolby Vision | Base layer only, or tone-mapped | N | N |
| Tone-mapped to SDR | Implemented (libplacebo) | Implemented | Implemented |

### Risk, complexity, direction

- **Risk: High** (display and driver variance; layered overlay; a wrong auto-hint would change SDR playback for everyone).
- **Complexity: M on Windows** (set `target-colorspace-hint` deliberately, read back `video-target-params`, make `displayShowsHdr` follow the observed target, add a setting "HDR output: automatic / always tone-map"); **XL on Linux** (a different rendering architecture).
- **Direction:** (1) Obtain an HDR display session on Windows before deciding anything: log `video-params`, `video-target-params`, `current-vo` with Windows HDR on and off, with and without the overlay. (2) If auto already works, make the capability follow the observation (`ENGINE_OUTPUTS_HDR` becomes an observed value) and add a "tone-map to SDR" opt-out. (3) Linux: report "tone-mapped" honestly; do not promise HDR until a native Wayland path is chosen.

### Acceptance criteria

- On a Windows 11 HDR display (model recorded), playing `hevc-2160p-hdr10.mkv`: `video-target-params/gamma` is `pq` and `primaries` is `bt.2020` while Windows HDR is on; `sdr` when it is off; SDR content looks unchanged (a frame capture of a test card with the hint on and off differs by under 2 on an 8-bit channel, or the difference is explained).
- The controls overlay (translucent bar, subtitles lift) over HDR video: a capture shows no colour shift of the picture outside the bar.
- Capabilities report HDR only when `video-target-params` said so in a play; a unit test fixes this.
- Dolby Vision profile 5 file: reported unsupported or tone-mapped with a stated limit; never "Dolby Vision" output.
- Linux: no HDR claim; the capability and Playback details say "tone-mapped to SDR".

## 4. Android background audio

### Status now

- **[R]** `AndroidManifest.xml`: no `<service>`, no `FOREGROUND_SERVICE*` permission; targetSdk 36, minSdk 26. `MainActivity.onStop` pauses and `Media3Player.standBy()` releases decoders and focus. The player's `MediaSession` is activity-owned (`Media3Player.create`, `media3-session` dependency). DECISIONS.md 2026-10-13 ("No playback in the background"), 2026-10-18 ("Out of sight, Play is not obeyed"), 2026-11-13 ("No `MediaSessionService`"; "A service is the background-playback feature, which is not approved") record that this was a decision, not an omission.
- **Tests:** `SurfaceContinuityOnDeviceTest`, `PlayerWalkOnDeviceTest`, and the standBy rules in `PlaybackOnDeviceTest` exist. No test of a service, notification or background audio.

### Platform rules

- **[O]** Media3 documents `MediaSessionService` as the way to play in the background; it needs `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK` permissions and `android:foregroundServiceType="mediaPlayback"`, and creates the media notification (https://developer.android.com/media/media3/session/background-playback, accessed 2026-12-13).
- **[O]** Service type `mediaPlayback`: "Continue audio or video playback from the background"; no runtime prerequisites; not allowed to launch from `BOOT_COMPLETED` on API 35+; no 6-hour timeout (the timeout applies only to `dataSync` and `mediaProcessing`) (https://developer.android.com/develop/background-work/services/fgs/service-types and .../timeout, accessed 2026-12-13).
- **[O]** Play Console: apps targeting Android 14+ declare each foreground-service type on the App content page, with a description, the user impact of deferral or interruption, and a video; for `mediaPlayback` the video must show "a user starting video or audio playback ... user-initiated" (https://support.google.com/googleplay/android-developer/answer/13392821, accessed 2026-12-13).
- **[O]** Android 17: "Background audio hardening": audio playback, focus requests and volume changes from a background app fail silently (focus returns `AUDIOFOCUS_REQUEST_FAILED`); for apps targeting API 37 a foreground service with while-in-use capability is required (https://developer.android.com/about/versions/17/behavior-changes-17, accessed 2026-12-13). A visible activity or picture-in-picture is valid (DECISIONS.md 2026-11-13 cites the same exemption; not re-verified on that page).
- **Fire OS.** [O] Fire OS 7 is API 28, Fire OS 8 API 29 and 30, Fire OS 14 API 34, Fire OS 16 API 35 and 36 (https://developer.amazon.com/docs/fire-tv/fire-os-overview.html, accessed 2026-12-13). `FOREGROUND_SERVICE_*` typed permissions are API 34; on API 28 to 33 a plain `FOREGROUND_SERVICE` applies. [R] Fire OS pauses the session on Home (DECISIONS.md 2026-10-18) and Amazon asks apps not to hold decoders out of sight. Amazon's Appstore review rules for background playback were not opened: **not established**.

### Platform matrix

| | Phone, tablet | Android TV / Google TV | Fire TV |
| --- | --- | --- | --- |
| Audio continues with the screen off or another app | F | F, but little demand: a television has no "other app" use besides music | FH: Home pauses the session, Fire OS policy; needs a device walk |
| Notification and lock-screen controls | F | N (no lock screen; TV shows no media notification the same way) | U |
| Video continues in background | N by design (audio only) | N | N |

### Risk, complexity, direction

- **Risk: Medium.** Play declaration review; a notification that must be dismissible; battery and focus behaviour; interplay with the "Play is not obeyed out of sight" rule, which would flip for audio-only background mode; sessions of films with video must not keep a decoder.
- **Complexity: M.** A `MediaSessionService` hosting the existing player and its `MediaSession`; moving the player's lifetime from the activity to the service; the activity binds to it; surface detach (audio only when the surface goes); resume rules; the session's `SystemControls` unchanged. The existing "one engine, one session" rule (DECISIONS.md 2026-11-12) is the main design constraint.
- **Direction:** the scope decision of 2026-12-13 brings background audio in and so reverses that of 2026-10-13; its behaviour is still to be confirmed. Recommended: audio continues only when the viewer left with playback running and chose it (a setting "Keep playing audio when I leave", off by default, consistent with the project's defaults), video track disabled while no surface (Media3 `setTrackTypeDisabled`), stops after a timeout when paused, and TV excluded.

### Acceptance criteria

- Phone (Nothing Phone 2a, Android 17) and tablet (Pad 7, Android 16): start playback, press Home, the audio continues, a media notification with play/pause/next shows, tapping it returns to the player at the same position; screen off for 10 minutes: audio continues without a gap over 1 s.
- With the setting off (default): leaving pauses, as today (existing tests unchanged).
- Android 17 target: a build at targetSdk 37 plays in the background without `AUDIOFOCUS_REQUEST_FAILED` (test with `am` and logcat).
- Fire TV Stick: Home pauses (recorded); no decoder held after 10 s (system resource manager listing).
- The Play foreground-service declaration and video are prepared before submission; the declaration text states what the user does, not that the app "keeps running".
- A test that no service starts when playback is not user-initiated.

## 5. Android background downloads

### Status now

- **[R]** OFFLINE.md, "Android supplies where the copies go and when they are made": copies are made "while Reflux is running, in a scope that outlives any one screen. Reflux does not run a foreground service or show a notification". `library/.../Offline.kt` owns the transfer; no WorkManager dependency (`gradle/libs.versions.toml` lists none). A cut transfer resumes next launch (`.part` file, `Offline.kt`). Tests: `OfflineOnDeviceTest`, library offline tests (not enumerated here).

### Platform rules (all [O], accessed 2026-12-13)

| Option | Rule | Fit |
| --- | --- | --- |
| WorkManager | "scheduling tasks with duration less than 10 minutes", resumable; `setForeground` can promote a worker to a foreground service | Good for the queue and retries, poor alone for multi-GB downloads (https://developer.android.com/develop/background-work/background-tasks/data-transfer-options) |
| `dataSync` foreground service | From Android 15 (targeting 15+) limited to 6 hours in 24 hours in the background, then `Service.onTimeout`; the service has seconds to stop (https://developer.android.com/develop/background-work/services/fgs/timeout). Play: use for user-initiated features (answer 13392821) | Works on API 28 to 36; a film is not 6 hours of transfer, but a library of films can be |
| User-initiated data transfer (UIDT) job | API 34+; needs `RUN_USER_INITIATED_JOBS`, a notification, scheduled while the app is visible, runs as long as conditions allow; Google recommends it over `dataSync` for user-requested network transfers (https://developer.android.com/develop/background-work/background-tasks/uidt; Play answer 13392821) | Best fit on API 34+ |

Fire OS: UIDT needs API 34, so only Fire OS 14 and later; Fire OS 7 and 8 (including the developer's Fire TV Stick 4K Plus) need the foreground service route (typed `dataSync` is API 29+ attribute; on API 28 untyped).

### Platform matrix

| | Phone, tablet | Android TV | Fire OS 7/8 | Fire OS 14+ |
| --- | --- | --- | --- | --- |
| UIDT job | F (API 34+) | F (API 34+) | N | FH (device list unknown) |
| `dataSync` foreground service | F | F | F | F |
| WorkManager-only | F, fragile for large files | F | F | F |

### Recommendation

One transfer engine (existing `Offline.kt`) driven by a small platform host: UIDT job on API 34+, a `dataSync` foreground service (with `onTimeout` that parks and resumes) below it, WorkManager for the deferred queue (retry, constraints such as unmetered). The notification shows progress and a Cancel. Smart Offline (automatic copies) is not user-initiated and must use WorkManager within its limits, never a foreground service. [I] medium.

### Risk, complexity, acceptance

- **Risk: Medium** (Play declaration, battery, doze, per-OEM kills such as HyperOS on the Pad 7). **Complexity: M** (engine already resumable; the work is hosting, notification, timeout handling, tests).
- **Acceptance:** a 4 GB download started, Reflux swiped from recents on the phone and the Pad 7: the transfer finishes with the screen off, notification visible, file size and hash equal to the source; kill the process during transfer: it resumes without restarting from zero; `dataSync` timeout simulated (`am` timeout command or a unit seam): service stops within the platform's seconds and the transfer resumes next opportunity; on the Fire TV Stick (Fire OS 8): the foreground-service path completes a 1 GB download with Home pressed; no notification or service exists when no download is queued; Smart Offline does not start a foreground service.

## 6. Desktop media keys and system media controls

### Status now

- **[R]** `Keys.kt` reads Windows media keys from the event's `rawCode` only while a Reflux window has focus; INPUT_MODEL.md: "Media keys while Reflux is not the focused window (the system's transport controls) and on Linux are V1.x". `LinuxIdleInhibitor.kt` already talks D-Bus (`org.freedesktop.ScreenSaver`) through JNA over libdbus ("libdbus is already in every process that plays"). No MPRIS, no SMTC. `tools/libmpv/build.sh` builds mpv with `-Dwin32-smtc=disabled`, noted in `tools/libmpv/README.md`. Tests: `Keys` mapping tests; none for system controls.

### Windows

- **[O]** `ISystemMediaTransportControlsInterop::GetForWindow(HWND, REFIID, void**)` "gets an instance of the `ISystemMediaTransportControls` interface for the specified window"; "The appWindow parameter must refer to a top-level window that belongs to the calling process" (https://learn.microsoft.com/en-us/windows/win32/api/systemmediatransportcontrolsinterop/nf-systemmediatransportcontrolsinterop-isystemmediatransportcontrolsinterop-getforwindow, accessed 2026-12-13). The page states no package-identity requirement.
- **[O]** mpv ships an unpackaged implementation (`win32-smtc`, `meson.options` in v0.42.0: "Enable Media Control support"), which shows the API works from a plain Win32 executable [I] medium (the source file `osdep/win32-smtc.c` was not opened on the tag tried).
- **For Reflux:** the top-level HWND is the Compose window (not mpv's child, which is not top-level). Called through JNA, this needs WinRT activation (`RoGetActivationFactory`), COM vtables for `ISystemMediaTransportControls` (button events, `DisplayUpdater`), and a message pump on the thread that owns the registration. No Java or JNA library in the build does WinRT. [I] medium: feasible but hand-written; artwork needs a file or stream reference. The `win32-smtc` option cannot serve Reflux as-is, because libmpv would register for its own window and not the app window.
- Alternative: a keyboard hook (`RegisterHotKey` / low-level hook) catches media keys when unfocused but does not give the system overlay. [I] low risk, lower value.

### Linux

- **[O]** MPRIS v2.2 is a D-Bus interface: `org.mpris.MediaPlayer2` and `org.mpris.MediaPlayer2.Player` (Play, Pause, PlayPause, Next, Previous, Seek, SetPosition; properties PlaybackStatus, Metadata, Position, CanControl...) on a bus name `org.mpris.MediaPlayer2.<name>` and object path `/org/mpris/MediaPlayer2` (https://specifications.freedesktop.org/mpris-spec/latest/, accessed 2026-12-13).
- **[R]** The build has JNA and the libdbus pattern, but no dbus-java. Implementing the service side through libdbus needs object-path registration with vtable callbacks, property `Get`/`GetAll`/`PropertiesChanged`, and a dispatch thread. [I] medium. Adding a pure-Java D-Bus library is a dependency review (licence, size, native transport) not done here.
- Desktop keys (GNOME, KDE) go to the MPRIS player; without MPRIS the keys do nothing for Reflux when unfocused.

### Platform matrix

| | Windows | Linux |
| --- | --- | --- |
| Media keys unfocused | F (SMTC, or hook) | F (MPRIS) |
| System overlay with title and artwork | F (SMTC) | F (MPRIS Metadata, `mpris:artUrl`) |
| Needs hardware | No | Needs a real desktop session: the Ubuntu QA VM and CachyOS VM suffice (VM results, not physical) |

### Risk, complexity, acceptance

- **Risk: Medium** (hand-written COM and D-Bus code in a JVM; crashes there kill the app; must be isolated and fail soft as `LinuxIdleInhibitor` does). **Complexity: M** each.
- **Acceptance:** Windows: with another app focused, the keyboard Play/Pause, Next, Previous toggle Reflux's playback; the volume flyout shows title, season/episode and artwork; hardware or Bluetooth headset buttons act; `Win+` lock screen controls too. Linux (Ubuntu VM GNOME and CachyOS KDE): `playerctl status`, `play-pause`, `next`, `position` work; GNOME and Plasma media widgets show metadata; the name disappears when Reflux exits (no stale bus name); with no session bus Reflux plays as before (recorded once). Unit tests of the MPRIS property mapping from `PlayerState`; no key is acted on while no playback exists.

## 7. Multi-part files

- **[R]** `NameParser.kt` parses `cd|disc|disk|pt` plus digits as `part` (`partPattern`), `MediaVersion.part` carries it, `PlanApplier` and `Mapping.kt` store it (`MediaPathParserTest.editionsAndParts`: `cd2.avi`). Nothing joins the parts: `PlaybackRequest` has one `target`; the versions of a film with two parts are two versions (or two works if the names differ). Tests for joining: **none**.
- **Engines.** [O] mpv can play several files as one timeline through `edl://` (listed as a path scheme in the manual; "edl://[edl specification as in edl-mpv.rst]", https://mpv.io/manual/stable/). [O] Media3 `ConcatenatingMediaSource2` "concatenates multiple MediaSources, combining everything in one single Timeline.Window" (1.11.1 source, `.../exoplayer/source/ConcatenatingMediaSource2.java`).
- **Design points.** Chapters and the seek bar then span the whole film; resume and watch state need one position over the sum; audio and subtitle track lists must match across parts (a part with different tracks breaks the single timeline); subtitles sidecars per part need offsets; server sources (Jellyfin, Plex) already merge parts server-side ("multi-part" in Jellyfin) and are not affected.
- **Matrix:** all platforms F. **Risk: Low to Medium** (mis-grouping: `Part 1` in titles, miniseries "Part.01", see `miniseriesPart` rules). **Complexity: M** (grouping rule with a strict match: same folder, same stem apart from the token, consecutive numbers starting at 1, same container and codecs; duration probe per part; a joined version shown as one; `PlaybackRequest` carrying a list; position mapping).
- **Direction:** group only when certain; show the parts as one version with "2 parts" detail; fall back to separate versions otherwise.
- **Acceptance:** fixtures: a two-part film (`Film (2001) cd1.mkv`, `cd2.mkv`) shows one version; playback crosses the boundary with a gap under 1 s on mpv and under 2 s on Media3 (measured), total duration is the sum, seeking across the boundary lands within 1 s, resume position round-trips, chapters concatenate; a pair that differ in codec stays two versions; `Part 1` and `Part 2` of different films ("Dune Part Two") never group (existing parser test pins the title).

## 8. Disc structures

- **[R]** `MediaPathParser.parse`: any path under `bdmv`, `video_ts`, `stream`, `certificate`, `audio_ts`, `playlist` becomes `ParsedKind.DISC_STRUCTURE` ("whole-disc playback, which is not supported yet"); `ScanRules.videoExtensions` includes `m2ts` and `vob` but not `iso`, `ifo` or `mpls`. `MediaPathParserTest` pins `Heat (1995)/BDMV/STREAM/00001.m2ts` as a disc structure. Nothing is playable.
- **Engines.** [O] mpv: `bd://[title][/device] --bluray-device=PATH` and `dvd://[title][/device] --dvd-device=PATH`, ISO images detected and opened; `--disc-menu`; BD-J discs need a Java runtime and libbluray's BD-J jar; AACS keys come from a user-supplied `KEYDB.cfg` (https://mpv.io/manual/stable/, accessed 2026-12-13).
- **[R] Build.** `tools/libmpv/build.sh` passes `-Dlibbluray=disabled -Ddvdnav=disabled` and its README says Blu-ray and DVD are left out; Windows libmpv is LGPL-only. Linux uses the distribution's libmpv (varies: Debian/Ubuntu libmpv links libbluray and libdvdnav in most builds; not verified per distribution).
- **Android.** [R] Media3 has no disc support; `m2ts` is an MPEG-TS container only. Individual `.m2ts` or `.vob` files play as files. [I] N for menus and playlists.
- **Network.** [I] high: mpv's disc schemes need a device path or ISO file path (libbluray/libdvdread do their own file IO); Reflux's SMB and WebDAV sources stream bytes through Reflux's source layer and do not expose paths. Local folders and mounted shares are the only feasible case.
- **Encryption boundary.** AACS and CSS-protected discs need decryption keys or libraries (libdvdcss, a key database). Reflux plays unencrypted structures (ripped folders, many DVD rips use CSS-removed VOBs) and never ships, fetches or implements circumvention; an encrypted disc reports "protected" and stops. mpv's own manual lists `libdvdcss` options: Reflux does not enable them. [I] This is a legal boundary to confirm with the developer; no legal opinion was sought.
- **Matrix:** Windows FH (needs libbluray and libdvdnav added; libdvdnav/libdvdread are GPL, now compatible with a GPL application but changing the DLL's licence statement in `legal/components.txt` and THIRD-PARTY.md); Linux FH (verify `mpv` capabilities with `protocol-list` property); Android N; Fire TV N.
- **Risk: Medium** (licence and notices, BD-J needs Java, menus on a TV without a mouse, identification of a disc as one work). **Complexity: L.**
- **Direction:** (1) a title per disc folder recognised by `BDMV`/`VIDEO_TS`, one version "Disc", main title by longest playlist; (2) play through `bd://`/`dvd://` on desktop only, menus out of scope initially; (3) the capability observed through `protocol-list`, not assumed; (4) iso accepted by extension.
- **Acceptance:** an unencrypted BDMV folder and a DVD VIDEO_TS folder (generated or public-domain content) appear as one film each on Windows and Linux, play the main title with chapters and audio and subtitle selection (PGS, VobSub); the same folder on SMB shows "can't play from a network location" rather than failing silently; Android shows the folder as unsupported with a reason; an encrypted disc image reports protected; `MediaPathParserTest` updated; the libmpv build record lists libbluray and libdvdnav versions and licences.

## 9. Subtitle styling

### What exists (exactly)

- **[R]** `core/.../playback/SubtitleStyle.kt`: size 60 to 200 %, position (lowest or raised 2 to 30 %), text colour (white, yellow, cyan, green), background (none, black, grey) with opacity 25 to 100 %, outline (none, thin, normal, thick), shadow, "styled subtitles" (keep their look or restyle). Per profile (`subtitles.style`). PLAYBACK.md section 20.
- **[R] mpv** (`MpvPlayer.subtitleProperties`, lines ~424 to 435): `sub-scale`, `sub-ass-override` (`scale` or `force`), `sub-color`, `sub-border-style` (`background-box` or `outline-and-shadow`), `sub-back-color`, `sub-outline-size`, `sub-outline-color`, `sub-shadow-offset`, `sub-shadow-color`, with the 0.37 names (`sub-border-*`); `sub-pos` for place with the controls (`setSubtitleClearance`).
- **[R] Android:** the shell's own subtitle layer (`MainActivity.Subtitles`) draws Media3 cues: size, colour, shadow, outline as a stroked copy, a rounded background box; picture subtitles scaled and moved about their bottom centre.
- **Movement with controls and dialogs (B-137):** the bar's measured height plus 8 dp, `SubtitleStyle.lift` = max(viewer's position, bar clearance), capped at 35 %; open lists never move subtitles. Fixed in RC 1 Part 2 (tracker: [B-137](../../../BETA-BUG-TRACKER.md)); status "Fixed (automated, rendered)", not walked on a physical device or in the Linux VM.
- **Per kind:**

| Kind | mpv (desktop) | Media3 (Android) |
| --- | --- | --- |
| Text (SRT, WebVTT) | All settings | All settings |
| ASS/SSA | Own look kept unless "restyle"; size and place change either way | Plain cues: style applies; no animation, fonts, positions beyond Media3's parser ([R] PLAYBACK.md section 4) |
| PGS / VobSub / DVB | Not recoloured; `sub-pos` and `sub-scale` apply to the bitmap [R] "scaled and moved" is stated for Android; for mpv see below | Scaled and moved about bottom centre; never recoloured |

- **Tests:** `SubtitleStyleTest`, `SubtitleAppearanceTest`, `SubtitlePlacementTest` (rendered, 1440 x 900), `MpvEngineTest` (reads `sub-pos` back, real libmpv 0.42 on Windows), `SubtitleSeekOnDeviceTest`, `PgsAttachmentOnDeviceTest`. **Missing:** an on-device test that the Android layer's style settings render (pixel check); a physical-device or VM walk of B-137; a test of PGS position on mpv.

### Gaps against the requested list

| Wanted | State |
| --- | --- |
| Background | Done (colour none/black/grey, opacity). No colour choice beyond those |
| Size | Done (60 to 200 %). Applies to picture subtitles on Android by scaling; mpv bitmap scaling not stated: verify |
| Position | Done (vertical only; no horizontal; no per-kind position) |
| Movement when controls appear | Done (B-137); not verified on a device |
| Movement when settings dialogs open | Done by rule: dialogs do not move subtitles; verify that a lift is stable when the dialog covers the bar |
| Per kind (text, ASS, PGS) | Partly: "not this subtitle" is shown for settings that do not reach the current kind. No separate style per kind; PGS cannot be restyled at all (it is an image) |
| Font family, bold, outline colour | Missing (mpv fixed black outline; Android fixed) |
| Subtitle delay | Missing: no `sub-delay` control found in `MpvPlayer` or the menus (grep) |

- **Complexity: S to M** (font and delay controls are S each; per-kind rules M). **Risk: Low.** **Direction:** subtitle delay and a PGS brightness/opacity control (mpv `sub-visibility`, `sub-pos`; for Media3 bitmap opacity in the layer) are the remaining real-use gaps; do not add fonts without a licensing decision for bundled fonts.
- **Acceptance:** per kind, one automated render check per engine (SRT, ASS, PGS) with a settings matrix; subtitle delay +/-0.1 s steps move cues by that amount (cue time measured on mpv with `sub-delay`; Media3 offset applied in the cue source); the lift on bar show or hide stays within 1 px frame to frame (existing placement test) on both engines, and the Linux VM walk of B-137 is recorded.

## 10. Picture controls

- **[R]** None: grep for brightness, contrast, saturation, gamma, hue, `video-zoom`, `panscan`, `deinterlace`, `ResizeMode`, `VIDEO_SCALING` in `ui`, `playback`, `android/app/src/main` finds only an accessibility "high contrast". The player has one fit mode (`VideoStage`, `VideoGeometryOnDeviceTest` tests the Android geometry).
- **[O] mpv** (manual, accessed 2026-12-13): `--deinterlace=<yes|no|auto>` ("auto" inserts a filter if FFmpeg detects interlacing; may need `--hwdec-extra-frames` at runtime), `--panscan`, `--video-aspect-override`, `--video-zoom`; colour properties brightness, contrast, saturation, gamma, hue exist as `video` properties. [I] the five colour properties were not individually re-read on the manual page: confirm before specifying.
- **Android:** [I] medium. Media3 `ExoPlayer.setVideoEffects` (GL effects through the `Effect` API) can apply a colour matrix, but it routes frames through OpenGL (cost, and HDR or Dolby Vision are not preserved: not verified in the docs opened; research required). Aspect and zoom are the `SurfaceView`'s size: Reflux already lays the surface out itself (`VideoStage`, `holder.setFixedSize`), so crop and zoom are layout, not effects. Deinterlacing on Android is the hardware decoder's; no control.
- **Matrix:** Windows F, Linux F (mpv colour properties act in the render API path too), Android: aspect and zoom F; brightness, contrast, saturation: FH, with an HDR-off rule; TV: F for aspect and zoom (TVs have their own picture settings and usually better ones).
- **Risk: Medium** (colour properties on HDR content and with passthrough of HDR to the display; per-profile storage; a way to find the reset). **Complexity: M.**
- **Direction:** aspect (auto, 16:9, 4:3, fill/zoom) and deinterlace auto first; brightness/contrast/saturation/gamma/hue on desktop as an Advanced panel, off by default and reset in one action; on Android only where measured acceptable.
- **Acceptance:** each control's effect measured on a test card frame capture (values at 0 identical to no control, bit-exact on desktop); HDR content: controls disabled with a stated reason or proven correct; Android effect path: dropped frames on a 4K60 file stays under 1 % on the Pad 7 versus without effects (logged), else the control is not offered; deinterlace: an interlaced fixture (generated with FFmpeg `-flags +ildct`) shows no combing in a capture with it on.

## 11. Seek bar space, chapters, tracks, speed

- **Seek bar and density.** [R] PLAYBACK.md section 21 and `PlayerChromeLayoutTest.theTimelineKeepsRealWidthAtEverySizeAndNextEpisodeTakesNoneOfIt`: six window sizes (600 x 400 to 1920 x 1080), timeline at least half the window and 320 dp, nothing overlapping. Implemented and verified (automated, rendered). Not walked on a physical phone in landscape beyond the recorded measurements.
- **Chapters.** [R] A Chapters list (`PlayerMenu.CHAPTERS` in `PlaybackSession`, shown only with more than one chapter); choosing seeks to its start; skip intro/recap/credits from chapter names (`SkipSegment`, `SkipSegmentsTest`); marks on the timeline (DESIGN.md); Android chapters from Matroska, WebM, MP4 `chpl` and QuickTime tracks (`ChaptersOnDeviceTest`); desktop from `chapter-list`. **Missing:** next/previous chapter keys or buttons (`MEDIA_NEXT` maps to the next episode; no chapter step); chapter thumbnails; chapters for converted HLS (none). Status: Partially implemented. Complexity S. Acceptance: a key or action steps to the previous or next chapter start (within 100 ms of the chapter time on mpv and 500 ms on Media3), tested on a three-chapter fixture; first-chapter "previous" restarts it.
- **Audio and video tracks.** [R] Audio list with language, codec, channels (`PlayerTrack`); selection `aid` on mpv, `TrackSelectionOverride` on Media3; choice remembered per profile and work (`SubtitleChoice` for subtitles; audio via `TrackDirective`). Video tracks: `MpvPlayer.selectVideo("vid")` exists, `PlaybackSession` has no video-track menu (`PlayerMenu` lists no Video); multi-angle or alternate video tracks are rare. Status: audio Implemented and verified (planner tests), video track list Missing, low value.
- **Speed.** [R] `PlaybackController.SPEEDS` = 0.5, 0.75, 1.0, 1.25, 1.5, 1.75, 2.0; mpv `speed` property (pitch corrected by default, `--audio-pitch-correction` [O] manual); Media3 `setPlaybackSpeed` (pitch preserved by Sonic for PCM; [O] source line above for passthrough). Missing: finer or larger range (0.25 to 4), a hold-to-boost gesture, and the passthrough rule (section 2). Complexity S. Acceptance: each speed's measured duration equals duration/speed within 1 %; pitch unchanged (FFT peak of a 440 Hz fixture within 1 %); passthrough behaviour per section 2.

## 12. Accurate capability reporting

- **[R]** Declared where observed is wanted: `ENGINE_OUTPUTS_HDR = false` (section 3); `audioPassthrough = emptySet()` and `atmosPassthrough = UNSUPPORTED` on desktop as a statement rather than an observation (section 2); containers and subtitle formats declared per engine (accepted, `AndroidCapabilities` comment); `canToneMap` false on Android; frame rate, level and profile not assessed (PLAYBACK.md section 13).
- **Direction:** every capability carries its provenance (observed on this device, declared by the engine, unknown) and the Playback details panel shows it; unknown is shown as unknown. HDR and passthrough become observed outputs after a playback (from `video-target-params`, `audio-out-params`, `AudioSink` mode).
- **Acceptance:** no capability field is `true` or `UNSUPPORTED` without an observation or a stated engine fact; tests assert provenance; the support report lists the observed values.

## 13. Comparison with other players (third-party)

| Fact | Product, platform | Source (accessed 2026-12-13) |
| --- | --- | --- |
| Infuse sends audio as uncompressed LPCM by default ("Auto (recommended)", up to 7.1, 24-bit); Dolby Atmos only for E-AC3 tracks, with an Apple TV and an Atmos device | Infuse on Apple TV (Apple platforms only) | [T] https://support.firecore.com/hc/en-us/articles/217735707-Audio-Options-Capabilities |
| Firecore staff say TrueHD Atmos cannot be passed through on Apple TV because of tvOS (community statement, not official documentation) | Infuse, Apple TV | [T] https://community.firecore.com/t/dolby-dts-passthrough/12402 (search result only; thread not opened in full) |
| Plex desktop and HTPC: passthrough is chosen per codec after selecting a specific audio device; its own page warns of silence, noise or stuttering if the device cannot decode; Windows "Exclusive" option | Plex HTPC and desktop apps | [T] https://support.plex.tv/articles/audio-configuration/ |
| Plex: with playback speed changed "passthrough of audio will not be available in most cases" | Plex apps with speed controls | [T] https://support.plex.tv/articles/video-playback-speed-controls/ |
| Plex's HDR-to-SDR page describes server-side tone mapping (Plex Pass); no page on HDR output of the desktop or HTPC player was found | Plex Media Server | [T] https://support.plex.tv/articles/hdr-to-sdr-tone-mapping/ (search result summary; HDR player output not established) |
| Jellyfin Desktop (Qt WebEngine and libmpv) lists audio passthrough and accepts an `mpv.conf`; an HDR request is open with conflicting reports | Jellyfin Desktop, Windows/Linux/macOS | [T] https://github.com/jellyfin/jellyfin-desktop (README); issue 523 (not opened) |
| Subtitle appearance in Jellyfin Desktop: via `mpv.conf`; no native styling page found in the official repository (a fork adds one, unreleased) | Jellyfin Desktop | [T] https://github.com/jellyfin/jellyfin-desktop; fork PR https://github.com/DevLn737/jellyfin-desktop-next/pull/62 (search result summary) |

No Infuse feature is assumed to exist on Windows, Linux or Android: Infuse is an Apple-platform product. Infuse subtitle styling and Infuse HDR were not opened and are not claimed.

## 14. Sources opened

All accessed 2026-12-13. mpv manual (https://mpv.io/manual/stable/, stable release at the time; mpv 0.42.0 source files from raw.githubusercontent.com/mpv-player/mpv/v0.42.0: `video/out/vo_gpu_next.c`, `video/out/d3d11/context.c`, `DOCS/interface-changes.rst`, `meson.options`; v0.37.0, v0.40.0 and v0.41.0 `DOCS/man/options.rst`); libplacebo v7.351.0 `meson_options.txt`; Media3 1.11.1 `DefaultAudioSink.java`, `AudioCapabilities.java`, `ConcatenatingMediaSource2.java`; developer.android.com pages cited in sections 4 and 5, including https://developer.android.com/about/versions/17/behavior-changes-all (same Android 17 statement); Play Console answer 13392821; https://developer.amazon.com/docs/fire-tv/fire-os-overview.html; https://learn.microsoft.com/en-us/windows/win32/api/systemmediatransportcontrolsinterop/nf-systemmediatransportcontrolsinterop-isystemmediatransportcontrolsinterop-getforwindow; https://specifications.freedesktop.org/mpris-spec/latest/; https://release.gnome.org/48/; https://wiki.archlinux.org/title/HDR; the Firecore, Plex and Jellyfin pages in section 13.

Not opened or not established: Amazon Appstore rules for background playback and Fire OS foreground services; the `win32-smtc.c` source; Wayland colour-management compositor support list (the Wayland Explorer page opened carried no per-compositor table in its text); KDE Plasma's HDR status; Plex or Infuse desktop HDR; whether Skiko or the bundled JDK offers a Wayland toolkit; any measurement on a receiver or HDR display.

## 15. Open questions for the developer

1. Is the LGPL-only libmpv build still required now that Reflux is GPL-3.0-or-later (it blocks libdvdnav and the disc work)? Is the Android FFmpeg-decoder rejection of 2026-11-01 (GPL, "proprietary Reflux") to be reopened with the same measurements and legal review it names?
2. Background audio: is the recommended behaviour right (off by default, a film's soundtrack continues only when the viewer asked for it)?
3. Linux HDR: accept "tone-mapped only" for 1.0, or open a native Wayland rendering path (large)?
4. Hardware: an AVR (with Atmos), an HDR monitor or TV for Windows, and a Fire OS 14+ device, are the three purchases or loans on which section 2, 3 and 5 acceptance depends.
