# Reflux Versioning Protocol

The authoritative rules for Reflux's version numbers, build numbers, and release promotion. Every person and every AI agent changing a version, a build number, a tag, a changelog release heading, or store/package metadata follows this document. If something here conflicts with another document, this one wins for versioning; fix the other document.

## One version, one place

- Reflux has **one product version** for every platform in a release: the Android package (phones, tablets, Android TV, Fire TV), the Windows and Linux desktop packages, and the developer CLI all report the same version.
- It is declared **once**, as `reflux.version` in the root `gradle.properties`. Every build reads it from there; nothing else declares a version. Derived numbers (Android `versionCode`, desktop package versions) are computed from it by the build, never typed by hand.
- The build fails if `reflux.version` does not match the grammar below.

## Grammar

Versions follow [Semantic Versioning 2.0.0](https://semver.org/):

```text
MAJOR.MINOR.PATCH[-STAGE.N][+BUILD]
STAGE = alpha | beta | rc        N = 1..29
```

- `alpha`, `beta`, and `rc` are the only pre-release stages, and each always carries a number (`-beta.1`, never `-beta`). They sort correctly as SemVer requires: `alpha < beta < rc < (release)`.
- `+BUILD` is build metadata (below). It never takes part in ordering or comparisons and never appears in `reflux.version`.

## Stages

| Stage | Version | Who gets it | Meaning |
| --- | --- | --- | --- |
| Development (alpha) | `0.9.0-alpha.N` | The developer's own devices, internal test installs | Pre-beta work towards the beta line. N increases whenever a build is installed anywhere other than an emulator or CI, and at the completion of each roadmap milestone |
| Beta | `0.9.0-beta.N` | Testers through Google Play closed testing, Amazon's testing, and the website's desktop downloads | Feature-complete for V1 per the roadmap; N increases for every build given to testers |
| Release candidate | `1.0.0-rc.N` | Testers and store review | Feature freeze. N increases only for fixes |
| 1.0 | `1.0.0` | Everyone | Built from the final `rc.N` commit with **only** `reflux.version` changed. Any code change after the final release candidate means a new `rc.N+1` |
| After 1.0 | `1.MINOR.PATCH` | Everyone | See below |

The alpha and beta builds share one line (`0.9.0`), and the release candidates are pre-releases of the version they lead to (`1.0.0-rc.N`, decided 2026-12-09), so every build from the first alpha to 1.0 orders correctly in both stores, in Windows Setup and in package managers: `0.9.0-beta.3` (90033) < `0.9.0-beta.4` (90035; 90034 was a signed candidate that was not published) < `1.0.0-rc.1` (1000061) < `1.0.0` (1000099).

**The version declared is `0.9.0-beta.6`** (ordered and released for Windows and Linux on 2027-01-02; with the step left at 3 its `versionCode` is 90039). The source now makes its [second build](#a-second-build), whose step is 4: 90040, a number that goes to no store. `0.9.0-beta.5` before it was ordered and released on 2026-12-26 (`versionCode` 90038, since 90035 to 90037 were Beta 4's). `0.9.0-beta.4` before it was decided on 2026-12-13 and released on 2026-12-24. The source declared `1.0.0-rc.1` from 2026-12-11 until 2026-12-13, but that version was never tagged or given to anyone outside the project, so it was not used up. Going back to the beta line is therefore not a reuse or a published downgrade. Two consequences: a private test install of `1.0.0-rc.1` must be removed before a Beta 4 build is installed over it, because its number is higher; and the changelog's `1.0.0-rc.1` section, never released, became Beta 4's. Until Beta 4 is tagged, what is made for it goes into that section, and the date in its heading is set again on the day it is released.

## SemVer rules after 1.0

- **PATCH** (`1.0.1`): bug fixes, security fixes, compatibility fixes, translations, store-metadata corrections. No new user-visible feature, no change to stored data that an older version cannot read.
- **MINOR** (`1.1.0`): new features, new sources or platforms, schema migrations (forward-only, as today), new settings.
- **MAJOR** (`2.0.0`): a deliberate break the user notices: a data migration that cannot be downgraded *and* changes behavior people rely on, a dropped platform, or a dropped source. Requires a decision in DECISIONS.md.
- A MINOR or MAJOR release may have its own pre-releases (`1.1.0-beta.1`, `1.1.0-rc.1`), with the same stage rules as above.

## Hotfixes

- A hotfix is a PATCH release made from the tag of the release it fixes, on a branch named `hotfix/<version>` (`hotfix/1.0.1`).
- Only the fix goes on it; the fix is also brought to the main line (cherry-pick or merge) in the same session.
- A hotfix to a beta or release candidate is not a patch: it is the next `beta.N` or `rc.N`.
- A version, once given to anyone outside CI, is never rebuilt with different contents. Fix it with the next number. There are two exceptions: an Android package replaced within Google Play's closed test (D-99, D-104, below), and [a second build](#a-second-build) the developer has ordered.

### A second build

A version can be built again for the desktop, by the developer's decision for that version alone. So far only `0.9.0-beta.6` ([why](../decisions/DECISIONS.md#2027-01-02--beta-6-is-built-a-second-time-with-new-update-keys)). Nothing of the first build is changed, moved or taken away:

- `reflux.release.revision=2` in `gradle.properties` declares it. Without the line a source makes the first build. The version, and every file's name, stay the same.
- Its tag is `v<version>-r2`, on its own commit, and its GitHub release is that tag's. Its record is `release/published/<version>-r2.json`, with `"revision": 2`.
- The website and the signed list of releases offer the newest build of a version only.
- `reflux.android.versionCodeStep` goes up by one, since the run signs Android packages too and a number is never used twice.
- Two builds of one version are told apart by the commit in Settings, About, by the release they came from, and by their SHA-256. Reflux offers no update between them, and Setup calls the second "already installed": a person chooses **Reinstall**.

## Android `versionCode`

Computed by the build from `reflux.version`:

```text
versionCode = MAJOR * 1_000_000 + MINOR * 10_000 + PATCH * 100 + S

S = N          for alpha.N   (1..29)
S = 30 + N     for beta.N    (31..59)
S = 60 + N     for rc.N      (61..89)
S = 99         for a release
```

| Version | `versionCode` |
| --- | --- |
| `0.9.0-alpha.1` | 90001 |
| `0.9.0-beta.1` | 90031 |
| `0.9.0-beta.5` | 90035, and with the step of 3 it carries 90038 |
| `0.9.0-beta.6` | 90036, and with the step of 3 it carries 90039; the second build's packages, for no store, 90040 |
| `1.0.0-rc.1` | 1000061 |
| `1.0.0` | 1000099 |
| `1.0.1` | 1000199 |
| `1.1.0-beta.1` | 1010031 |

- It increases with every version, which Google Play and the Amazon Appstore both require, and both stores receive the same `versionCode` for the same version.
- **A second Android package of one version** (a candidate that was signed and not published, then changed) gets the next number through `reflux.android.versionCodeStep` in `gradle.properties`, 0 to 9, added to the formula's. A number once given to a signed package is used up, also when no store saw it. The desktop's numbers do not move. The step stays for the following versions of the same line, so that they stay higher, and goes back to 0 where the formula's number is higher by itself (`1.0.0-rc.1`). `0.9.0-beta.4` has 90035 in Google Play's closed test: 90034 was a candidate of 2026-12-20 that went to no store. By D-99 (2026-12-24) the same also covers a package replaced within Google Play's closed test before anything of the version is public. 90036, which fixes B-287, is such a package. By D-104 it also covers 90037, which fixes B-290, though the version's Windows and Linux files are public by now: those are not rebuilt, and Android is not among the public release's files. The tag `v0.9.0-beta.4` stays on the commit of 90035 and is not moved.
- N above 29 is not allowed; a stage that needs more builds than that is a sign to move to the next stage or the next PATCH.
- MINOR and PATCH stay below 100.
- `versionName` is `reflux.version` exactly.

## Desktop package versions

Windows installers need a numeric `MAJOR.MINOR.BUILD` that increases for upgrades to work; Linux packages can express pre-releases directly.

- Windows: `MAJOR.MINOR.(PATCH * 100 + S)`, with S as for Android. `0.9.0-beta.1` is `0.9.31`; `1.0.0` is `1.0.99`; `1.0.1` is `1.0.199`. The application itself still shows the SemVer version.
- Linux (deb/rpm): the SemVer version with `~` before the stage (`0.9.0~beta.1`), which sorts before `0.9.0`. Flatpak and AppImage use the SemVer version as it is.

## Build metadata

- A build records the Git commit it was built from (short hash) and whether the tree was clean. It is shown, with the version, on the About page and at the top of the diagnostics log, as `0.9.0-beta.1 (abc1234)`, or `0.9.0-beta.1 (abc1234, modified)` for a tree with uncommitted changes.
- Release and beta builds are made from a clean tree in CI. A `modified` build is never given to testers or a store.
- Build metadata is not part of `reflux.version`, `versionName`, `versionCode`, or any store field.

## Tags, changelog, and promotion

- Each version given to anyone outside CI has an annotated Git tag `v<version>` (`v0.9.0-beta.1`) on the commit it was built from. The release workflow accepts the tag only on `main` or `hotfix/<version>`; a release candidate (`1.0.0-rc.N`) may instead be tagged on `rc-1`, the branch its candidate is built on, and a stable version never is. The same applies to where the workflow builds a candidate: `beta-4`, `beta-5` and `beta-6` build betas only, `rc-1` release candidates only; `main` builds any version. `beta-3` builds none since 2026-12-27.
- `CHANGELOG.md` keeps an `Unreleased` section. User-visible changes are added there as they are made, in plain words (what a person notices, not commit messages). Cutting a version moves `Unreleased` under a heading `## <version> — <date>`. Within a release, items sit under `###` categories, always these names in this order, each used only when it has items (decided in Phase 4, 2026-11-21, and applied to every release): Playback & Media · Navigation & Controllers · Search & Typing · Home & Discovery · Library & Metadata · Offline · Profiles & Privacy · Look & Feel · Accessibility · Stability & Sources · Platforms & Installation · About & Support · Website · Licence · Known issues (what is known not to work yet, last). The website's Releases page and the store notes read them; tracker IDs never appear in an item.
- Promotion is a single commit, `release: <version>`, that changes `reflux.version` and the changelog heading and nothing else.
- Promotion order is always alpha → beta → rc → release. Skipping a stage (alpha straight to rc, beta straight to release) needs a decision recorded in DECISIONS.md.
- Entering beta requires the beta checklist in RELEASE.md; entering rc requires the beta exit criteria in ROADMAP.md (M12); releasing requires the release checklist in RELEASE.md and the V1 acceptance criteria.

## The distribution chain (M11)

A version is one chain, never retyped: `reflux.version` → the `release: <version>` commit → the annotated tag `v<version>` → `release-info.json` → the artifacts → `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` → the GitHub release → `release/published/<version>.json` and the website → the store listings. No link may carry an independently typed version, `versionCode`, or checksum; M11 turns the two hand-copied links (the published record, the store record) into checked steps ([BETA-1.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md), "Milestones", M11). The package identity is part of the chain: the permanent Android package is `dev.rsxdevelops.reflux`, carried only by release builds; debug builds are `dev.rsxdevelops.reflux.debug` and never collide with it (2026-11-15). A dry-run-signed or older debug-signed install of the permanent ID must still be uninstalled before a store-delivered build is installed. The published record is written by `release.py publish-record` and the store "What's new" by `release.py notes`, both from the chain (RELEASE.md, "Distribution (M11)").

## Rules for AI agents

1. Read this document before changing `reflux.version`, `CHANGELOG.md` headings, Git tags, store listings, package metadata, or anything that computes a version.
2. Do not change `reflux.version` unless the user explicitly asks for a build or release to be cut. Ordinary development never changes it, including when a milestone is completed; say in the report that a new `alpha.N` would be due instead.
3. Never type a `versionCode` or a desktop package version by hand; change `reflux.version` and let the build compute them.
4. Never reuse a version or a `versionCode`, and never rebuild a publicly published version with different contents, but for [a second build](#a-second-build) the developer has ordered.
5. Do add user-visible changes to `CHANGELOG.md` under `Unreleased` as part of the change that makes them.
6. Do not create, move, or push tags, and do not push branches, unless the user explicitly asks.
7. Make a promotion its own `release: <version>` commit containing only the version and changelog changes.
8. If a request conflicts with this protocol (a hand-written `versionCode`, skipping a stage, an untagged tester build), stop and say so rather than working around it.
9. Do not add a second place that declares a version (a constant in code, a property in a module build file). Code that needs the version reads what the build provides.
