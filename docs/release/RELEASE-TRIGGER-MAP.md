# Release automation trigger map

> **Status (2026-12-11):** this map describes the release automation as it was read on 2026-12-11 and stays accurate as a description of what each workflow can do. Its operational use is **subordinate to [Part 9](../roadmap/releases/V1.0.md#the-release-candidates)'s release specification**: no operation is to be run from it alone, and any workflow change in [Part 8](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers) requires it to be re-read first.


> **Changed since (2026-12-27):** the Release workflow is **switched off on GitHub**, so none of its modes can run until the developer has it switched on again ([RELEASE.md](RELEASE.md#the-release-workflow-is-switched-off)). `packaging.yml` was added for `beta-6`. A candidate is no longer built from `beta-3`; the beta branches build betas only. `main` and the beta branches can be neither deleted nor force-pushed. The rows below say so where it matters; the rest is as it was read.

What can build, sign, draft, publish or deploy Reflux, what triggers each, and what it touches outside the repository. Read on 2026-12-11 (Phase 7.0) from `.github/workflows/` at `710312a`, the scripts they call, the repository's settings as `gh` shows them, and GitHub's commit statuses. Re-read before Phase 7.2 and 7.5 if any workflow changes.

## Summary

- **Nothing in the repository publishes.** No workflow listens to `release` events, uploads to a store, deploys the website or publishes a GitHub release. The only GitHub release action in any workflow is `gh release create --draft`, and it runs only when `release.yml` is dispatched by hand **with an existing tag**.
- **The website deploys outside the workflows,** through Vercel's GitHub integration: every push to a branch other than `main` makes a team-only preview; a push or merge to `main` deploys production at reflux.rsxdevelops.dev.
- **Store uploads are manual,** in the Play Console and the Amazon Developer Console, using the store files from a release or candidate run's artifacts. No Play or Amazon API is called anywhere in `tools/` or `.github/` (searched for `androidpublisher`, `play.googleapis`, Amazon's submission API and Vercel tokens: no match).
- **Every push runs a rehearsal** while the Release workflow is switched on (it is off since 2026-12-27), and that creates signed build-provenance attestations for its throwaway-key artifacts (below). That is an external, durable record, but not a publication of any file.

## Workflows

### `ci.yml` (CI)

| Item | Value |
| --- | --- |
| Triggers | `push` (every branch **and tag**, no filter), `pull_request`, `workflow_dispatch` (no inputs) |
| Concurrency | `ci-<ref>`, **cancel-in-progress**: a new push to a branch cancels the branch's running CI |
| Jobs | Check (Ubuntu, Windows); UI tests (4 shards × 2 OSes); UI tests, every one once; Desktop window tests; Android (unit tests, lint, minified release); Website (audit, build, production checks, links, layout); Release tools and documentation links; Workflow lint; Secret scan; Dependency audit (OSV); All checks passed: 19 jobs |
| Secrets | None ("nothing here holds a secret"); `contents: read` |
| External effects | Workflow artifacts only (test reports, layout screenshots); OSV queried |
| Can publish or deploy | **No** |
| A tag, draft or pre-release triggers it | A tag push runs it, harmlessly. Release events do not |

### `release.yml` (Release)

Four modes, chosen by the event and the inputs.

| Mode | Trigger and inputs | Branch rules | Secrets | Jobs that run | External effects |
| --- | --- | --- | --- | --- | --- |
| **Rehearsal** | `push` to any branch **or tag** (no inputs) | None | **None**: Android signed by a throwaway key made in the runner ("Reflux internal dry run (not for distribution)") | Windows libmpv; Linux archive and Ubuntu package; Android, Windows, and provenance. Promote, Draft, Verify skipped | **Build-provenance attestations** for every artifact (GitHub's attestation store; for a public repository, signed through Sigstore's public-good instance, whose transparency log is public: it names the digest, repository, workflow and commit). No artifact uploaded, nothing tagged, drafted or published |
| **Candidate** | `workflow_dispatch`, `candidate: true`, no tag, no `candidate_run` | `main` (any version); `beta-4`, `beta-5` and `beta-6` **only for a `*-beta.N` version**; `rc-1` **only for a `*-rc.N` version**. Refused if `v<version>` exists, `release/published/<version>.json` exists, or `CHANGELOG.md` has no `## <version> ` section | **Upload keystore** (`REFLUX_UPLOAD_KEYSTORE_BASE64`, `…_STORE_PASSWORD`, `…_KEY_ALIAS`, `…_KEY_PASSWORD`); variables `REFLUX_TRAKT_CLIENT_ID`, `REFLUX_UPLOAD_CERT_SHA256` | Libmpv, Linux, Android/Windows/provenance | Attestations; the `release` (APK, AAB, desktop files, records) and `release-notes` artifacts, **kept 14 days**. No tag, no draft |
| **Release** | `workflow_dispatch` with `tag` (no `candidate_run`) | The tag must exist, be annotated, equal `v<reflux.version>`, be on the checked-out commit, and that commit on `main`, `hotfix/<version>`, or (for `*-rc.N` only) `rc-1` | As the candidate | Libmpv, Linux, Android/Windows/provenance, **Draft**, **Verify** | Attestations; artifacts (14 days); **a draft GitHub release** with the public files (never the APK or AAB), and its publication record as an artifact (30 days) |
| **Promotion** | `workflow_dispatch` with `tag` **and** `candidate_run` | As the release; and the candidate run must be this workflow, `workflow_dispatch`, `completed success`, on the tag's commit | None for signing (files are the candidate's); `REFLUX_UPLOAD_CERT_SHA256` to check them | Promote, **Draft**, **Verify** | **A draft GitHub release** from the candidate's own files, no rebuild |

Other facts:
- **Concurrency:** `release-<event>-<ref>`, cancel-in-progress only for `push`: a push cancels an earlier rehearsal of the same ref, never a dispatched candidate or release.
- **Draft and Verify jobs** have `contents: write` (the draft) and only run with a tag. **Neither publishes**: `gh release create --draft`; the verify job reads the draft and uploads nothing to it.
- **Publishing the draft is manual** (the GitHub web interface or `gh release edit`). No workflow follows it.
- **Immutable releases:** the verify job checks the release attestation only on a published, immutable release. Whether the repository has immutable releases on could not be read through the API in Phase 7.0 (the field is not returned). **Unknown**; to be read in the repository settings before 7.5.
- **The candidate's files expire after 14 days.** The promotion run downloads them from the candidate run, so the tag and promotion must follow the candidate run within 14 days, or the candidate is built again.

### `packaging.yml` (Packaging)

| Item | Value |
| --- | --- |
| Triggers | `push` to `beta-6`, and nothing else |
| Concurrency | One run for the branch, cancel-in-progress |
| Jobs | Windows libmpv from source; Linux archive and Reflux Setup; Windows and Android packages; Packaging passed |
| Secrets | None, and no repository variable; `contents: read`; Android signed by a throwaway key made in the runner |
| External effects | Workflow artifacts only: Reflux's own libmpv for the Windows job (1 day), checksums, the manifest and crash reports (7 days). No package is uploaded, nothing is attested |
| Can publish or deploy | **No**; `tools/release/test_packaging_workflow.py` fails CI on a change that would let it |

### `libmpv.yml` (Windows libmpv)

| Item | Value |
| --- | --- |
| Triggers | `push` touching `tools/libmpv/**`, `desktop/app/packaging/libmpv-windows.properties`, `tools/ci/fetch_libmpv_sources.py` or the workflow; `workflow_dispatch` |
| Jobs | Build the libmpv DLL and source bundle in Docker; compare byte for byte with the pin |
| Secrets | None |
| External effects | A workflow artifact |
| Can publish or deploy | **No** |

## Outside the workflows

| Integration | Trigger | Effect | Evidence |
| --- | --- | --- | --- |
| **Vercel's GitHub integration** (project `reflux`, root `website`) | Any push to a branch other than `main` | **Preview deployment**, team-only (Vercel Authentication) | WEBSITE.md, "Deployment"; a "Vercel" commit status (success) and the "Vercel Preview Comments" check on `710312a` |
| The same | A push or merge to `main` | **Production deployment** of reflux.rsxdevelops.dev | WEBSITE.md (not exercised since Beta 3; `origin/main` is `d034c05`, 2026-12-03) |
| Google Play Console | Manual upload of the AAB | Release on a track after Google's review | `release/google-play.md` |
| Amazon Developer Console | Manual upload of the APK | Live App Test version, or a Release Tracks submission | `release/amazon-appstore.md` |
| Repository webhooks and installed apps | — | **Not readable** with the local token (`gh api …/hooks` answers 404 without the `admin:repo_hook` scope) | To be checked in the repository settings by the developer if needed |

## GitHub release events

No workflow has an `on: release` trigger, so `created`, `published`, `prereleased` and `released` start nothing in this repository. The draft the workflow creates, publishing it as a pre-release, and marking it Latest are all inert as far as the repository's automation goes. The website shows a release only once its publication record (`release/published/<version>.json`) is committed and the commit reaches `main`.

## Guards and their limits

| Guard | Where | Limit |
| --- | --- | --- |
| A candidate cannot be built on `rc-1` for a non-RC version | `release.yml`, candidate step | Today `reflux.version` is `0.9.0-beta.3`, so a candidate dispatch on `rc-1` fails at that step; on `main` it fails because `v0.9.0-beta.3` exists |
| A tag must be annotated, `v<version>`, on the built commit, on an allowed branch | `release.yml` release and promote jobs | Only checked when the workflow runs, not when the tag is pushed |
| Store files never reach the public release | `stage-public`, and the verify job | — |
| Branch protection | Since 2026-12-27 the ruleset "Keep main and the beta branches" refuses to delete or force-push `main` and every `beta-*` branch. Until then there was none | An ordinary push to `main` (production deploy) is still allowed, and stopped only by procedure |
| The local GitHub CLI | Token scopes `repo`, `workflow`, `read:org`, `gist` | It can push tags, dispatch workflows and publish releases: Part 7's rules, not permissions, keep these to 7.5 |

## The safe way to build and rehearse RC 1

1. **Rehearsal (no approval beyond the push):** any push to `rc-1` runs the full release build with a throwaway key. It is the evidence that the release chain builds; it signs nothing with the upload key and keeps no files.
2. **Local rehearsal:** `release.py build` with the dry-run key in a scratch worktree carrying a local, unpushed promotion commit, as Part 5 did (`rehearsal/1.0.0-rc.1`, `ecb70a1`). Never distributed.
3. **Candidate (Phase 7.2, on the developer's word):** the promotion commit pushed to `rc-1`, then `release.yml` dispatched on `rc-1` with `candidate: true` only. It signs with the upload key and keeps the files 14 days; **it creates no tag, draft or release**.
4. **What must not happen before 7.5:** pushing any `v*` tag; dispatching `release.yml` with `tag` (it creates a draft); publishing a draft; merging or pushing to `main`; any console upload.

A tag push by itself publishes nothing (it runs CI and a rehearsal), but the tag is public and RC 1's tag is never moved once pushed, so it stays a 7.5 step.
