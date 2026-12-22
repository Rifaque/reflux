# Reflux Diagnostics: a proposal (future planning, not RC 1 scope)

**State:** research proposal, written 2026-12-06. Nothing here is implemented or scheduled; it moves into a release only by the developer's decision ([CANDIDATES.md, rules](CANDIDATES.md#rules)). RC 1 adds no diagnostics or telemetry capability.

**Why now.** B-139 (playback slowing, the sound running ahead) stayed open through RC 1 Part 2 because the one piece of evidence that would settle it, an instrumented log and the system details from the tester's machine, could not be obtained ([PLAYBACK-SYNC-INVESTIGATION.md, section 8](../../engineering/PLAYBACK-SYNC-INVESTIGATION.md#8-status)). Asking a tester to set an environment variable, reproduce, find a log file and describe their GPU is several steps too many.

## 1. What exists today

| Piece | What it does | Where |
| --- | --- | --- |
| Support report | Plain text, made only when the person asks (About → "Save a support report"), never sent by Reflux: build, OS, device, form factor, engine, playback capabilities, sources' kinds and states (no names), the last playback's report, the end of the diagnostics log. `SupportRedaction` removes credentials, tokens, addresses, paths, e-mail addresses and the library's own titles and source names on every line | `core/diagnostics`; DECISIONS.md, 2026-11-08 |
| Diagnostics log | A bounded rolling log per install (`DiagnosticLog`) | desktop engine, Android shell |
| Playback timing (B-139) | Opt-in (`REFLUX_PLAYBACK_TIMING`), every 10 s: A/V offset, drops, delayed and mistimed frames, rates, decoder and outputs, the integrated renderer's draws and longest gap (Linux), memory and processor time; nothing that names a file, a server or a person | `PlaybackTimingLog` (desktop) |
| Statistics groundwork (F-004) | Event schema, consent store, transport interface; **off, nothing can be sent, no provider chosen** (Aptabase evaluated and not selected, 2026-11-19) | `core/telemetry`; docs/release/PRIVACY.md |

The gap is not collection: it is that the person who sees a problem has no single, obvious way to capture the right evidence at the moment it happens and hand it over after reading it.

## 2. Two capabilities, kept apart

| | **Diagnostics report** | **Operational analytics** |
| --- | --- | --- |
| Question it answers | "What happened on *this* machine?" | "How often does X happen across installs?" |
| Trigger | The person, each time | Standing consent, revocable |
| Leaves the device | Only when the person sends it themselves (file, share sheet, attachment) | Automatically, in aggregate, after consent |
| Content | Detailed, specific to one session, reviewed before sharing | Coarse counters and buckets; nothing per session that could identify a person or a library |
| Default | Available, never automatic | **Off** (an acceptance criterion: CLAUDE.md, "statistics off") |
| Recommended order | First | Only if the report proves insufficient, after a provider and privacy review |

The report solves B-139's kind of problem; analytics would not have (one tester, one machine). Analytics are optional and second.

## 3. The diagnostics report

### 3.1 Contents

**System:** OS and version, kernel (Linux), desktop and session type (X11, Wayland, XWayland; compositor name), display count, resolution, refresh rate and scale; CPU model and core count; memory; on Android the device model, SoC, Android and vendor skin version, and form factor.

**Graphics and decoding:** each GPU's vendor, model and driver version; the OpenGL renderer and version string (and Vulkan's where present); the Skiko render API in use; VA-API driver and profiles (`vainfo`-equivalent, read through libva or libmpv), D3D11VA on Windows, MediaCodec decoders and their capabilities on Android; libmpv and FFmpeg versions.

**Audio:** the output in use (libmpv's `current-ao`, the device name *class* not its user label), sample rate and channel layout; on Linux the sound server (PipeWire, PulseAudio, ALSA).

**Playback capture (opt-in, per session):** a "Record playback diagnostics" switch next to the player's details, on for the next playback only, recording what `PlaybackTimingLog` records today, plus the media's *technical* description (container, codecs, profile, bit depth, resolution, frame rate, CFR or VFR, audio format), never its title, path or source. Also: seeks, pauses, buffering events, renderer changes (B-099's context replacement), window state (full screen, mini-player), and dropped-frame and A/V-offset summaries (minimum, maximum, trend).

**Application:** version and commit, settings that affect playback (hardware decoding, renderer overrides, interface size), the last N warnings and errors from the diagnostics log, and the most recent crash (the JVM's uncaught exception or Android's `ApplicationExitInfo`), stack trace only.

### 3.2 What it never contains

Credentials, tokens, cookies; server addresses (URLs, host names, IP addresses, ports); file names and paths; media titles, library contents, watch history; source, profile and account names; device serials, MAC addresses, advertising or hardware identifiers; e-mail addresses. Redaction stays two-layered as today: these are not collected, and `SupportRedaction` still runs over every line, including lines believed clean.

### 3.3 Review and export

- The report is shown in full before it is saved or shared; the person can see every line, and copy or discard it.
- Export is the existing outlets: a file in Downloads (desktop), the share sheet (phone, tablet), `Download/Reflux` (television).
- One report is a single text file (or a zip with the text and the timing CSV), named by date only.
- A "Copy system details" action for issue reports that need only section 3.1.

### 3.4 Storage and retention

- Playback captures are kept on the device for at most 7 days or the last 5 sessions, whichever is smaller, then deleted; the diagnostics log keeps its existing bound.
- Nothing is kept after the person turns the capture off, except the capture they chose to save.
- The capture costs at most one sample per second while enabled, off the render thread (B-139's log uses 10 s), so it does not change what it measures.

### 3.5 Effort and risk

The pieces exist (report, redaction, timing log, outlets); the new work is the system and GPU probes per platform, the per-session switch, and the review screen. Risks: probes that load optional libraries (libva, Vulkan) must fail closed, as the timing log does without `java.management` (found 2026-12-05); probes must not run at start-up.

## 4. Operational analytics (optional, later)

If the developer wants population-level signals (crash-free sessions, how often hardware decoding falls back, renderer use by platform), F-004's foundation is the place: event schema, consent, transport.

- **Consent:** off by default; asked once, in plain words, with what is sent and an example payload; withdrawable at any time, after which nothing more is sent and the install's random ID is discarded.
- **Content:** counters and coarse buckets only (platform, version, form factor, renderer kind, decoder kind, a crash's exception class without message); no per-session timelines, no device or hardware identifiers, no IP address retained by the receiver.
- **Provider:** self-hosted or a provider whose processing is documented and acceptable; Aptabase's salted IP hash was not accepted (2026-11-19). A provider and any SDK need a review before use, and the privacy policy and store declarations are updated before collection starts.
- **Not in scope:** advertising, cross-app tracking, fingerprinting, session replay.

## 5. Recommendation

1. Plan the **diagnostics report** (section 3) for a release after V1.0, starting with a per-session playback capture and system and GPU details on desktop, where B-139 was reported.
2. Keep **analytics** (section 4) a research candidate; revisit only if reports prove insufficient.
3. Until then, B-139's request to a tester stays the documented procedure: `REFLUX_PLAYBACK_TIMING=1`, then "Save a support report" ([PLAYBACK-SYNC-INVESTIGATION.md, section 8](../../engineering/PLAYBACK-SYNC-INVESTIGATION.md#8-status)).

## 6. Open questions for the developer

- Which release: V1.1 (alongside library work) or V1.2? (Written before 2026-12-13. It is not in Beta 4's scope; releases after 1.0 are not planned yet.)
- Whether a "send to the developer" outlet (an e-mail draft or a GitHub issue template that the person completes) is wanted beside saving and sharing.
- Whether analytics are wanted at all.
