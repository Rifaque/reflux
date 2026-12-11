# RC 1 Part 8, Phase 8.0: risk register

**Status: opened 2026-12-11.** Part of [Phase 8.0](PHASE-0-RESULTS.md); carried and updated by each later phase. Severity and likelihood: High, Medium, Low. "Decision" names what the developer must decide, and by when.

| # | Risk | Severity | Likelihood | Impact | Mitigation | Decision needed |
| --- | --- | --- | --- | --- | --- | --- |
| R1 | **libmpv not detected by package tools** (loaded by JNA `dlopen`) | High | Certain without action | A package installs without libmpv; playback unavailable | Declare it by hand in every format, from one table in the payload; Layer 1 check per format | None |
| R2 | **libmpv ABI differences** between distributions (0.35 to 0.42) | Medium | Low | A property or option missing on an old build | Depend on the SONAME (`libmpv.so.2`), not a name; floor client API 2.x; options already tolerate absence | Floor version (8.1) |
| R3 | **Codec availability**: Fedora's `ffmpeg-free` lacks H.264 and HEVC; openSUSE needs Packman | High | Certain on Fedora | Most films do not play on a default Fedora | Document RPM Fusion; or detect and explain in the app (an application change); or depend on RPM Fusion (third-party repository) | **Policy: allow RPM Fusion/EPEL/Packman or not** (8.1, blocks 8.3) |
| R4 | **Hardware acceleration inside Flatpak** | Medium | Medium | Software decoding only on some hosts | Runtime GL and VA-API extensions; `--device=dri`; test on the physical laptop | None until 8.5 |
| R5 | **Flatpak local-media access**: the folder dialog uses `zenity`/`kdialog`, not the portal | High | Certain | No local folders without a static grant | A justified read-only grant, or the portal change | **Static grant vs application change** (8.5; blocks Flathub) |
| R6 | **Flatpak persistent file permissions**: document-portal paths and their persistence | Medium | Medium | Folders lost after restart | Test with the grant chosen in R5 | With R5 |
| R7 | **Secret Service** (`secret-tool` not installed by default on Ubuntu; never round-tripped on a Linux desktop) | Medium | Medium | Sign-ins session-only | Recommend (not require) `libsecret-tools` in the `.deb` (`Recommends:`) and equivalents; layer 4 test | Whether to declare it (8.1) |
| R8 | **KDE Wallet**: only as a Secret Service provider; its Secret portal backend for Flatpak uncertain | Medium | Medium | Flatpak on Kinoite/Bazzite KDE keeps sign-ins for the session only | Accept with the existing fallback; record | Accept as limitation (8.5) |
| R9 | **RHEL's older stack** (EPEL 9's mpv 0.35, EL's libraries) | Medium | Medium | EL 9 unsupported; EL 10 needs its own build | EL 10 only, separate build; EL 9 tarball | EL scope (8.0) |
| R10 | **Arch rolling breakage** (soname bumps of FFmpeg, libplacebo inside mpv) | Medium | Medium | `mpv` rebuilt by Arch; Reflux unaffected unless `libmpv.so.2` changes | Depend on `libmpv.so=2`; snapshot recorded per result | None |
| R11 | **Manjaro/CachyOS divergence** (lag; own binaries) | Low | Medium | A result on one does not carry to the other | Test or label "compatible"; never assume | Targets (8.0) |
| R12 | **SELinux** (JVM `execmem`, run-time unpacked libraries in `~/.cache` or `/tmp`) | Medium | Low (Workstation runs users unconfined) | Start failure on a confined user or `noexec` mounts | Enforcing-mode test; consider shipping JNA's and SQLite's natives unpacked (a build change) | None until 8.3 |
| R13 | **AppImage native-library compatibility** | Medium | High if built | GPU, glibc, codec failures | Not built in Part 8 | AppImage yes/no (8.0) |
| R14 | **Packaging pipeline duplication** (four backends drifting) | Medium | High without a shared payload | Packages differ in content or dependencies | Option C: one staged payload, one dependency table ([architecture](PHASE-0-ARCHITECTURE-DECISION.md)) | Architecture (8.1) |
| R15 | **Reproducibility** (rpmbuild and makepkg timestamps, Flatpak OSTree) | Low | Medium | Provenance weaker | `SOURCE_DATE_EPOCH`; record rebuild differences | None |
| R16 | **Package signing** absent (`.deb`, `.rpm`, Arch, Flatpak bundle) | Medium | Certain today | Integrity only by SHA-256 and attestation; repositories need keys | Keep attestations; a signing key (and its custody) only with a repository decision | Repositories and signing (8.1 to 8.5) |
| R17 | **Privileged lifecycle scripts** | Medium | Low | Root scripts doing more than needed | Ship files instead of creating them; file triggers; review in Layer 5 | None |
| R18 | **Maintenance burden** (Fedora every 6 months, Arch rolling, AUR, Flatpak runtime every year) | High | Certain | Broken packages after a distribution release | CI lifecycle matrix; limit Supported rows; external repositories only by decision | Matrix and repositories (8.0) |
| R19 | **Flathub policy**: source builds without network; no AI-assisted manifest or submission | High | Certain | A Flathub listing needs an offline Gradle build and a manifest the developer writes and submits personally | Distribute the Flatpak outside Flathub first; Flathub a separate, developer-led step | **Flathub or own repository** (8.5) |
| R20 | **Owner's codec exclusion** vs a bundled libmpv (Flatpak, AppImage) | Medium | Certain if bundled | The exclusion (no H.264, HEVC, AAC, AC-3, DTS, TrueHD software decoders in a build Reflux distributes) conflicts with playing common files | In a Flatpak, decoders come from the runtime's `codecs-extra` extension, not Reflux's build; whether that satisfies the exclusion is the developer's call | **Codec exclusion applies to the runtime's codecs or not** (8.5) |
| R21 | **Separate libraries per format** (Flatpak's data in `~/.var/app`) | Low | Certain | A user switching formats sees an empty library | Document; migration only as a feature | None |
| R22 | **Upstream pages not readable** (Fedora docs, Arch wiki behind bot challenges) | Low | Certain today | Some rules rest on mirrors or inference | Re-read in a browser before 8.3 and 8.4 rely on them | None |
| R23 | **Release-chain changes** (`release.py`, manifest, workflow) for new kinds | High | Certain | A mistake could break the existing chain or let a workflow publish | Proposed, rehearsed, approved; trigger map updated | Each change (8.1, 8.8) |
| R24 | **Disk and VM capacity** (77 GB free; new Fedora, Debian, Bazzite VMs) | Medium | Medium | Not every VM fits | Containers for lifecycle; one Fedora VM with both desktops; Bazzite only if Kinoite does not stand for it | VMs to keep (8.0) |

## Highest-risk decisions to settle before Phase 8.1 implementation

1. **R3, libmpv and codec policy per family** (RPM Fusion, EPEL, Packman, or nothing beyond the distribution).
2. **R14/R23, the architecture and the release-chain changes it implies.**
3. **R5/R19, Flatpak file access and channel** (static grant or portal change; Flathub or own repository). Needed before 8.5, but it decides whether 8.5 is feasible without an application change, so it is better known early.
4. **R18, how many rows are Supported**: the matrix's size is the maintenance burden.
