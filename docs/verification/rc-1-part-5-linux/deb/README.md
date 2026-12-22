# RC 1 Part 5, Phase 1: the `1.0.0-rc.1` qualification packages (L5, M1)

A **qualification-only** build: `rc-1` at `1b421f5` with Phase 1's working-tree changes, packaged on 2026-12-10 in the CI container (`tools/ci/linux-check.sh package`, image `reflux-linux-check`, Ubuntu 24.04, with `fakeroot` added as the release workflow adds it) with the version given for this build only (`GRADLE_OPTS=-Dorg.gradle.project.reflux.version=1.0.0-rc.1`). The project's version stays `0.9.0-beta.3`; nothing here was published or signed. The packages themselves are not committed.

| File | SHA-256 |
| --- | --- |
| `reflux-1.0.0-rc.1-linux-amd64.deb` | `b4b0a67d095e8f71a7b52a19100c86e01132b8823f487a05757714b5b6d3a320` |
| `reflux-1.0.0-rc.1-linux-x64.tar.gz` | `853790e58bfd4b2ada3f9ed34a2739237a788f4dbee055ae3748def89f21a79b` |

Its build record: [release-info.json](reflux-1.0.0-rc.1-linux-amd64.deb.release-info.json) (version `1.0.0-rc.1`, versionCode 1000061, Linux version `1.0.0~rc.1`, channel `rc`, commit `1b421f5`, `modified: true`).

## Checks (container, reading the package; no install)

From [deb-checks.txt](deb-checks.txt) and [menu-entry.txt](menu-entry.txt):

| Check | Result |
| --- | --- |
| Package, version, architecture | `reflux`, `1.0.0~rc.1`, `amd64` only: PASS |
| File name | `reflux-1.0.0-rc.1-linux-amd64.deb`, as `release.py` requires: PASS |
| Version order | `0.9.0~beta.3` < `1.0.0~rc.1` < `1.0.0` (`dpkg --compare-versions`): PASS |
| `Depends` | the runtime's own libraries (with Ubuntu 24.04+ `t64` names) and `libmpv2`: PASS (installing it is M2, on Ubuntu) |
| Menu entry (`postinst` installs `/opt/reflux/lib/share/applications/reflux.desktop` as `/usr/share/applications/reflux.desktop`) | `Name=Reflux`, `Exec=/opt/reflux/bin/Reflux`, `Icon=reflux`, `StartupWMClass=reflux`, `Categories=AudioVideo;Video;Player;`; `desktop-file-validate`: no errors. Icons at 48, 64, 128, 256 and 512 in hicolor: PASS. (jpackage also leaves its own `reflux-Reflux.desktop` inside `/opt/reflux/lib`, with `Categories=Unknown`; it is not installed into the menu) |
| lintian (Ubuntu 24.04's) | the tags RELEASE.md accepts (`dir-or-file-in-opt`, `unstripped-binary-or-object`, `embedded-library`, `codeless-jar`, `maintainer-script-empty`, `shared-library-is-executable`, `no-changelog`), and four it does not name: `jar-not-in-usr-share` (73, the jars in `/opt`, the same cause as `dir-or-file-in-opt`), `no-copyright-file` (the copyright is at `/opt/reflux/share/doc/copyright`, not `/usr/share/doc/reflux/copyright`), `unknown-java-class-version` (1, a Bouncy Castle class for Java 25 inside a multi-release jar) and `embedded-library` for `lcms2` and `expat` beside the named three. Not a gate (RELEASE.md); RELEASE.md's list is to be brought up to date in Phase 2 |

Install, upgrade, removal and the entry in the menu (M2, M3, M6, M7) are Ubuntu VM rows; see the [Phase 1 results](../../../history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness).

The tarball from the same build was installed per user on CachyOS (M5) and used for the manual rows there ([matrix](../matrix/README.md)).
