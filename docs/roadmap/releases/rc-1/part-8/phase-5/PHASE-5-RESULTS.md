# RC 1 Part 8, Phase 8.5: Flatpak and immutable systems

**Verdict: BLOCKED (2026-12-11), on the developer's decisions C and D ([Phase 8.1](../phase-1/PHASE-1-RESULTS.md#4-decisions-that-remain-the-developers)).** No manifest was written and no Flatpak was built. Bazzite, Silverblue and Kinoite were not tested. What a Flatpak needs from Reflux is established below, so the developer can write the manifest themselves when they decide.

## 1. Why no manifest was written

Flathub's Generative AI policy was read on 2026-12-11, and the quotes are in [Phase 8.1, §2](../phase-1/PHASE-1-RESULTS.md#flathubs-rules-that-bind-reflux-verbatim-2026-12-11). It forbids AI-generated or AI-assisted content in a Flathub manifest, and disclosure does not lift that. It also forbids AI tools to open or automate the submission or to write its review replies. A manifest written here could therefore never be submitted to Flathub. A developer's own Flathub manifest derived from it would carry the same problem. A self-hosted Flatpak (decision 7) is not covered by Flathub's policy, but it still needs three decisions that are the developer's:

| Decision | Why it is needed |
| --- | --- |
| 15: the runtime's `codecs-extra` | Reflux's own libmpv module is built without the decoders the developer excludes. The Freedesktop runtime's codec extension supplies them as the platform's, not Reflux's |
| 16: the FileChooser portal | Local folders reach a sandboxed Reflux only through the portal or a static grant. Using the portal is an application change, and the application is frozen |
| 7: the channel | GitHub-release bundle, a repository of Reflux's own, or Flathub led by the developer |

The Part 8 brief also asks for an "acceptable alternative" where Flathub's rules restrict the proposed workflow. The alternative recorded here is that the developer writes the manifest personally, using the specification in §2. Bazzite users meanwhile have the archive and the RPM, the latter through `rpm-ostree` layering (§4).

## 2. What a Reflux Flatpak needs (specification, not a manifest)

| Area | Requirement | Source |
| --- | --- | --- |
| Application ID | Reverse-DNS, matching the AppStream ID exactly; `dev.rsxdevelops.Reflux` fits the Android ID `dev.rsxdevelops.reflux` (case is the developer's choice) | Flathub MetaInfo guidelines: "The ID must be exactly the same as the Application-ID" |
| Runtime | `org.freedesktop.Platform` 25.08 (current at writing), its `codecs-extra` extension, and `org.freedesktop.Sdk.Extension.openjdk21` to build, or a JDK module | Phase 8.0 research |
| Built from source | The whole application from source, offline; Gradle's dependencies as manifest sources (a generated sources list) | Flathub: "All source available submissions must be built entirely from source code"; "No network access during build" |
| libmpv | A module built from mpv's source (with libplacebo and libass), linking the runtime's FFmpeg; X11 enabled (Reflux's Linux picture is GLX through XWayland) | Phase 8.0 dependency matrix |
| Display | `--socket=x11` (Reflux is an X11 client; Wayland goes through XWayland), `--share=ipc`, `--device=dri` for OpenGL and VA-API | Reflux's renderer (`linux-mpv-gl-integrated`) |
| Sound | `--socket=pulseaudio` (PipeWire serves it) | libmpv's `ao=pipewire,pulse,alsa` |
| Network | `--share=network` (media servers, metadata) | — |
| Controllers | `--device=input` (Flatpak 1.15.6 or later) rather than `--device=all` | Least privilege; Phase 8.0 |
| Local media | The FileChooser portal (decision 16). Until then, `--filesystem=xdg-videos:ro` and nothing broader. `--filesystem=home` is not acceptable | Flathub: "using the portal becomes mandatory instead of static permissions" |
| Credentials | libsecret through the Secret portal (inside the sandbox `secret-tool` must be bundled; without it Reflux keeps sign-ins for the session only, A-09) | Phase 8.0 |
| Screen saver | `--talk-name=org.freedesktop.ScreenSaver` | Reflux's inhibition (D-Bus) |
| Desktop entry | The ID-named `.desktop` file with `StartupWMClass=reflux` | Flathub: "All graphical applications must include a desktop file" |
| MetaInfo | `id`, `name`, `summary`, `description`, `developer` (with `id`), `launchable`, `releases`, `content_rating` (OARS), `url type="homepage"`, `metadata_license`, `project_license` (`GPL-3.0-or-later`), screenshots | Flathub MetaInfo guidelines (each "must") |
| What Reflux itself must change | (1) the folder picker through the portal (decision 16); (2) `installed-by-package` (or `FLATPAK_ID`) so that Reflux writes no per-user menu entry inside a sandbox; (3) the `LinuxPlaybackSetup` hint is meaningless in a Flatpak, since libmpv is bundled. None of these was made: the application is frozen | Phase 8.0 architecture, §5 |
| Submission | Opened by the developer through the GitHub web interface, against `new-pr`; AI-generated material disclosed; reviewers' questions answered personally | Flathub submission page |

## 3. Tests

| Test | Status |
| --- | --- |
| Manifest build (`flatpak-builder`, privileged container or VM) | NOT STARTED: no manifest (decision C) |
| Launch, playback, GPU, codecs, credentials, folder access in the sandbox | NOT STARTED |
| Bazzite, Silverblue, Kinoite | NOT STARTED: no VM exists (decision D), and there is no Flatpak to test |

## 4. Immutable systems without a Flatpak

Bazzite, Silverblue and Kinoite are Fedora Atomic systems. Two routes exist without a Flatpak, and neither was tested in Part 8:

- **The archive**, extracted in the home folder. It needs libmpv on the host, which on an Atomic system means layering `mpv-libs` (`rpm-ostree install mpv-libs`, then a reboot). Bazzite's documentation discourages layering.
- **The RPM**, layered with `rpm-ostree install ./reflux-<version>-linux-x86_64.rpm`. It is the same package Phase 8.3 qualified on Fedora. Its payload is in `/opt`, which on Atomic systems is a symlink to `/var/opt`. Layering packages that install into `/opt` has historically been a known problem for `rpm-ostree`, and nothing here tested it. It is a risk (R25 in the [closeout](../phase-9/PART-8-CLOSEOUT.md#8-risk-register-update)), not a route to recommend.

Neither route is claimed: both are NOT STARTED. Bazzite stays *not qualified* in the matrix.

## 5. Changed files

`docs/roadmap/releases/rc-1/part-8/phase-5/PHASE-5-RESULTS.md` (new). Nothing else.

## 6. Handoff

Decisions C and D are in Phase 8.1's register. When the developer has written a manifest, the tests in §3 become Part 9's or a later Part's work. Phase 8.6 continues with the portable formats.
