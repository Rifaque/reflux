# RC 1 Part 8, Phase 8.0: packaging architecture (recommendation)

**Status: RECOMMENDATION, not an approved decision.** Part of [Phase 8.0](PHASE-0-RESULTS.md). Phase 8.1 turns the approved option into a design; nothing here is implemented.

## 1. What any option must keep

From the repository and Part 8's rules:

1. **One payload, built once per commit**, as the `.deb` is today from the tarball byte for byte ([baseline](PHASE-0-BASELINE.md#2-how-the-linux-build-works-today)).
2. **The pinned Temurin 21 runtime** and the image jpackage made from it.
3. **The release chain's identity**: `reflux.version` → `release-info.json` → artifact names → `SHA256SUMS`, `manifest.json`, provenance, attestation; `release.py verify`; no workflow that can publish (Rule 3).
4. **Explicit libmpv dependencies** in every format ([dependency matrix](PHASE-0-DEPENDENCY-MATRIX.md#b-libmpv)).
5. **User data untouched** by every lifecycle step.
6. **The `installed-by-package` mark** in every packaged image, so Reflux writes no per-user menu entry over the package's.
7. Each package built natively on its family (no cross-compilation, [research F](PHASE-0-DISTRIBUTION-RESEARCH.md#f-build-tools)).

## 2. Options

| | A. Extend the existing system with jpackage per format | B. Compose's own `nativeDistributions` targets (`TargetFormat.Deb`, `.Rpm`) | C. Shared staged payload + native tools per format | D. Flatpak/AppImage only, no system packages |
| --- | --- | --- | --- | --- |
| How | Keep `packageLinuxDeb`; add `packageLinuxRpm` the same way (jpackage `--type rpm --app-image` on the tarball's image, a resource directory with a spec override); write a PKGBUILD and a Flatpak manifest that consume the tarball | Switch to `packageDeb`/`packageRpm` from the Compose plugin | A Gradle task stages one **payload** (the tarball's image + the mark + desktop file + icons + AppStream metainfo + licences) and a **dependency manifest** (libmpv per family); backends: `dpkg-deb` (or jpackage), `rpmbuild` with a written spec, `makepkg` with a PKGBUILD, `flatpak-builder` with a manifest, the tarball | Ship Flatpak (and maybe AppImage) for every non-Debian distribution |
| Payload sharing | Yes (tarball) | No: the plugin builds from its own image; the B-026-style hand-made adjustments and the "byte for byte" rule are lost | Yes, explicitly | Partly |
| Control over spec/scripts | Limited to jpackage's templates and overrides; `/usr/share` files still by scriptlet | Less than A | Full: menu entry and icons shipped as **owned files**; RPM `%__provides_exclude_from`; Arch `!autodeps` | — |
| Dependency derivation | jpackage's host lookup (Debian works today; RPM untested) | Same | `dpkg-shlibdeps`/RPM generators on the payload, plus the hand-written libmpv line | — |
| Arch, Flatpak | Hand-written anyway | Not covered | Hand-written, from the same staged payload | Flatpak only |
| Reproducibility | As today | Unknown | Highest: each backend's inputs are the payload's hashes | — |
| Risk to what works | Lowest | Moderate (replaces the qualified `.deb` path) | Moderate if the `.deb` moves to `dpkg-deb`; low if it stays on jpackage | Abandons the Fedora and Arch packages Part 8 exists for |
| Migration cost | Small: one task and resource directory | Medium | Medium: a staging task, a spec, a PKGBUILD, a manifest, `release.py` changes | — |

## 3. Assessment

- **B** is rejected: Compose's Linux targets are jpackage with fewer hooks than A, and would build the `.deb` from a different image than the tarball, losing the property that the two are the same application.
- **D** is rejected as the whole answer: Bazzite and Atomic need Flatpak, but Fedora, RHEL-family and Arch users expect native packages, and Part 8's objective names them.
- **A** works for RPM quickly but keeps jpackage's limits: no owned `/usr/share` files, no control over automatic Provides (the runtime's `libjava.so` and others would be advertised system-wide unless jpackage's spec template filters them, which is to be established), and nothing for Arch or Flatpak.
- **C** is A's chain made explicit: the tarball's image is already the payload; staging it once with its integration files and a per-family dependency table removes the duplication that four hand-written backends would otherwise have.

## 4. Recommendation

**Option C, introduced incrementally, keeping jpackage for the `.deb` until Phase 8.2 shows a reason to change it.**

1. **Payload** (Phase 8.1): a Gradle task after `packageDesktopArchive` that writes `build/linux-payload/`: the image (unchanged bytes), `lib/installed-by-package` absent (each backend adds its own value: `deb`, `rpm`, `arch`, `flatpak`), `share/applications/reflux.desktop`, `share/icons/hicolor/<size>/apps/reflux.png`, `share/metainfo/dev.rsxdevelops.reflux.metainfo.xml` (new, needed by Flathub and useful to every software centre), licences; and `linux-dependencies` (libmpv per family: `libmpv2`; `libmpv.so.2()(64bit)`; `mpv` or `libmpv.so`; Flatpak: built in).
2. **`.deb`**: unchanged in 8.1. In 8.2, consider shipping the menu entry and icons as package files (jpackage's `--resource-dir` cannot place files outside the install directory; that would mean `dpkg-deb` directly), and dropping jpackage's unused desktop file. Decided on evidence from the lifecycle run.
3. **RPM** (8.3): `rpmbuild` with a spec in `desktop/app/packaging/linux/rpm/`, `/opt/reflux`, owned `/usr/share` files, `%__provides_exclude_from ^/opt/reflux/.*$`, automatic Requires kept for system libraries, `Requires: libmpv.so.2()(64bit)`, no `%post` beyond what file triggers do. Two builds: Fedora (45 container) and EL 10 (Rocky or Alma container). jpackage `--type rpm` is the fallback if the spec route stalls.
4. **Arch** (8.4): a PKGBUILD that takes the release's tarball (a `-bin`-style package, with Java's exception noted) or the payload, `options=(!autodeps !strip)` or files outside `LIB_DIRS`, `depends=(mpv ...)`.
5. **Flatpak** (8.5): a manifest whose app module installs the payload under `/app`, a libmpv module built from pinned mpv and libplacebo sources against the 25.08 runtime, `--socket=x11 --device=dri --share=network --socket=pulseaudio --device=input --talk-name=org.freedesktop.ScreenSaver`, and a reviewed file-access permission. Distributed **outside Flathub** first (a bundle or Reflux's own repository), because Flathub requires source builds without network and forbids AI-assisted manifests and submissions ([research D1](PHASE-0-DISTRIBUTION-RESEARCH.md#d1-flatpak-and-flathub-requirements)).
6. **Release chain**: `release.py` learns `rpm`, `pkg.tar.zst` and `flatpak` kinds and their names (the naming scheme is Phase 8.1's), the manifest records each package's dependency line, `verify` checks each beside the tarball; the Linux job gains a matrix of containers. Each change proposed and rehearsed before approval.

**Version strings per format** (8.1 decides, with `vercmp`/`rpmdev-vercmp` checks): Debian `1.0.0~rc.1` (today); RPM `Version: 1.0.0~rc.1` (RPM's `~` sorts before, as Debian's) **[I]**; Arch `pkgver=1.0.0rc1` or similar, verified with `vercmp` **[?]**; Flatpak takes the AppStream `<release version="1.0.0-rc.1">`.

## 5. What a Flatpak needs from the application

The application is frozen; these are **findings for the developer's decision**, not changes made.

| # | Need | Without the change | Change, if approved |
| --- | --- | --- | --- |
| 1 | Choosing a local media folder | `zenity`/`kdialog` are absent; Swing's chooser sees only what static permissions expose. Workable with `--filesystem=xdg-videos:ro` (or a wider read-only grant), at the cost of Flathub's "portal is mandatory" rule | Call the FileChooser portal (`org.freedesktop.portal.FileChooser`, `directory=true`) over D-Bus when sandboxed; the returned document-portal path is then readable |
| 2 | Credentials | Bundle `secret-tool`; libsecret uses the Secret portal; where no backend exists (possibly KWallet), sign-ins are session-only, as A-09 already handles | None required; libsecret in process would be an optional improvement |
| 3 | Steam shortcuts | Fail without access to Steam's folder | A scoped `--filesystem=~/.steam:create` (or the Steam Flatpak's folder), or the feature hidden in a Flatpak; an accepted limitation is the low-cost answer |
| 4 | Library location | `~/.var/app/<id>/data/reflux`, separate from a tarball's or `.deb`'s library | None; documented. A migration would be an application feature |
| 5 | Desktop entry | Reflux must write none: the image carries `installed-by-package` | None (packaging) |

Static file access is the security question: `home:ro` reaches every file the user owns (SSH keys included) read-only; `xdg-videos:ro` reaches only `~/Videos`; NAS mounts under `/media` or `/run/media` need `--filesystem=/run/media:ro` or similar. **No grant is chosen here**; Phase 8.5 proposes one with its justification, and the portal change (finding 1) is what removes the need.

## 6. What is not recommended

- An AppImage in Part 8 (bundles libmpv and FFmpeg; codec and licence work; [research E](PHASE-0-DISTRIBUTION-RESEARCH.md#e-portable-formats)).
- A distribution JDK instead of the bundled runtime.
- `rpm-ostree` layering on Bazzite or Silverblue.
- One RPM for Fedora, EL and openSUSE.
- Any `%post`/`postinst` that runs network commands, changes system settings, or touches a home folder.
