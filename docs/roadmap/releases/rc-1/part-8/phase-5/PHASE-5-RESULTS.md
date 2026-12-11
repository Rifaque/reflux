# RC 1 Part 8, Phase 8.5: Flatpak and immutable systems

**Final result (2026-12-11): NOT DELIVERED, a documented limitation.** No Flatpak manifest was written and no Flatpak was built. Bazzite, Silverblue and Kinoite were not tested. This phase was first recorded as BLOCKED on decisions C and D ([Phase 8.1](../phase-1/PHASE-1-RESULTS.md#4-decisions-that-remain-the-developers)). Under the authority delegated for Part 8's completion, decision C was settled as follows. Flathub's policy was read again on 2026-12-11 (§1), and it still forbids what this work would need. Flatpak therefore stays a limitation of RC 1. The specification in §2 is the input for a manifest the developer writes personally, which is the legitimate route.

## 1. Why no manifest was written

**Re-read on 2026-12-11 (completion pass).** These pages were read again: Flathub's [requirements](https://docs.flathub.org/docs/for-app-authors/requirements) (section "Generative AI policy"), [submission](https://docs.flathub.org/docs/for-app-authors/submission), [MetaInfo guidelines](https://docs.flathub.org/docs/for-app-authors/metainfo-guidelines), [linter](https://docs.flathub.org/docs/for-app-authors/linter) and [maintenance](https://docs.flathub.org/docs/for-app-authors/maintenance). The policy is unchanged and is verified word for word: "Flathub manifests must not contain AI-generated or AI-assisted content. Disclosure does not exempt manifests from this restriction." and "AI tools or agents must not open or automate Flathub submission pull requests, or generate their commit messages, descriptions, review comments, or replies." The submission page adds that pull requests that "contain excessive AI-generated content may be closed without a review", and the linter page asks that LLMs not be used "in any way to handle exceptions PRs". Two other rules bear on Reflux:

- **Submitter.** A third party may submit an application, but where upstream ships its own Flatpak elsewhere, third-party submissions "will be rejected". The submission should therefore be the developer's own.
- **Permissions.** "Moderators approve or reject permissions on the Flathub website", separately from the pull request. Where a portal covers the use case, "using the portal becomes mandatory instead of static permissions". That makes the FileChooser portal (decision 16) a precondition, not an option.

The text from the first reading follows.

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
| Credentials | libsecret through the Secret portal (inside the sandbox `secret-tool` must be bundled; without it Reflux keeps sign-ins for the session only, A-09). [B-171](../../../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts) applies there too: `secret-tool store` keeps only the first line | Phase 8.0; desktop qualification 2026-12-11 |
| Screen saver | `--talk-name=org.freedesktop.ScreenSaver` | Reflux's inhibition (D-Bus) |
| Desktop entry | The ID-named `.desktop` file with `StartupWMClass=reflux` | Flathub: "All graphical applications must include a desktop file" |
| MetaInfo | `id`, `name`, `summary`, `description`, `developer` (with `id`), `launchable`, `releases`, `content_rating` (OARS), `url type="homepage"`, `metadata_license`, `project_license` (`GPL-3.0-or-later`), screenshots | Flathub MetaInfo guidelines (each "must") |
| What Reflux itself must change | (1) the folder picker through the portal (decision 16); (2) `installed-by-package` (or `FLATPAK_ID`) so that Reflux writes no per-user menu entry inside a sandbox; (3) the `LinuxPlaybackSetup` hint is meaningless in a Flatpak, since libmpv is bundled. None of these was made: the application is frozen | Phase 8.0 architecture, §5 |
| Submission | Opened by the developer through the GitHub web interface, against `new-pr`; AI-generated material disclosed; reviewers' questions answered personally | Flathub submission page |

## 3. Tests

| Test | Status |
| --- | --- |
| Manifest build (`flatpak-builder`, privileged container or VM) | NOT DONE: no manifest, by policy (§1) |
| Launch, playback, GPU, codecs, credentials, folder access in the sandbox | NOT DONE: no Flatpak |
| Bazzite, Silverblue, Kinoite | NOT DONE: there is no Flatpak to test. The RPM's `rpm-ostree` layering was not tested either (§4) |

## 4. Immutable systems without a Flatpak

Bazzite, Silverblue and Kinoite are Fedora Atomic systems. Two routes exist without a Flatpak, and neither was tested in Part 8:

- **The archive**, extracted in the home folder. It needs libmpv on the host, which on an Atomic system means layering `mpv-libs` (`rpm-ostree install mpv-libs`, then a reboot). Bazzite's documentation discourages layering.
- **The RPM**, layered with `rpm-ostree install ./reflux-<version>-linux-x86_64.rpm`. It is the same package Phase 8.3 qualified on Fedora. Its payload is in `/opt`, which on Atomic systems is a symlink to `/var/opt`. Layering packages that install into `/opt` has historically been a known problem for `rpm-ostree`, and nothing here tested it. It is a risk (R25 in the [closeout](../phase-9/PART-8-CLOSEOUT.md#8-risk-register-update)), not a route to recommend.

Neither route is claimed: both are NOT STARTED. Bazzite stays *not qualified* in the matrix.

## 5. Changed files

`docs/roadmap/releases/rc-1/part-8/phase-5/PHASE-5-RESULTS.md` (new; updated in the completion pass with the policy re-read and the final result). Nothing else: no manifest, no Flatpak file, no submission.

## 6. Handoff

Flatpak is a limitation of RC 1 ([closeout](../phase-9/PART-8-CLOSEOUT.md)). The route that complies with Flathub's policy is for the developer to write the manifest personally from §2, make the application changes listed there (outside Part 8's packaging scope), and open and conduct the submission personally. A self-hosted Flatpak is not bound by Flathub's policy, but it needs the same application changes and decisions 7, 15 and 16. Nothing was submitted.
