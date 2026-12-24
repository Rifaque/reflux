# Reflux documentation

One home for each fact; other documents link to it. **[ROADMAP.md](ROADMAP.md) is the one status document.**

## Lifecycle

- **The version in progress** (Beta 4) keeps several focused documents: research and scope, decisions, the criteria register, the completion plan, handoffs and qualification ([which are current](roadmap/v1-completion/README.md#which-documents-are-current)).
- **A closed version has one historical document** under [history/](history/README.md). When a version closes, its plans, handoffs and reports are folded into it and removed; Git keeps the originals.
- **Instructions still in use** do not live in history: they move to `release/`, `engineering/`, `product/` or `verification/`.
- **Raw evidence** stays under `verification/`.

## The documents

| Area | Document | Authoritative for |
| --- | --- | --- |
| Status and issues | [docs/ROADMAP.md](ROADMAP.md) | **The one statement of product status**, the release sequence, the public roadmap's source |
| | [roadmap/](roadmap/README.md) | The current plan, the [Beta 4 Completion Programme](roadmap/v1-completion/README.md); the [V1.0 criteria](roadmap/releases/V1.0.md#criteria); the [proposals after 1.0](roadmap/AFTER-1.0.md); research and the unassigned candidates |
| | [docs/BETA-BUG-TRACKER.md](BETA-BUG-TRACKER.md) | **Every issue's status** and evidence (B-001 onward, F-001 onward); the index of the personal issues B2-001 to B2-019 and the open decisions carried from Beta 3 |
| Product | [product/PRODUCT.md](product/PRODUCT.md) | Positioning, pillars, the default-experience requirement |
| | [product/PLAYBACK.md](product/PLAYBACK.md) | Capabilities, the planner, execution, diagnostics, Trickplay |
| | [product/INPUT_MODEL.md](product/INPUT_MODEL.md) | Semantic actions, controller mapping, text entry, haptics |
| | [product/NAVIGATION.md](product/NAVIGATION.md) | Destinations, back stack, source libraries, the player's presentations |
| | [product/METADATA.md](product/METADATA.md) | Identification, providers, artwork |
| | [product/WATCH_STATE.md](product/WATCH_STATE.md) | Watch state, versions, handoff, profiles |
| | [product/OFFLINE.md](product/OFFLINE.md) | Smart Offline |
| | [product/DESIGN.md](product/DESIGN.md) | The visual system and motion |
| | [product/MOTION.md](product/MOTION.md) | Motion between pages: the audit and the matrix |
| | [product/SOUND.md](product/SOUND.md) | The menu sounds |
| Engineering | [engineering/ARCHITECTURE.md](engineering/ARCHITECTURE.md) | Layers, Media Core, local-first state, sources, the module layout |
| | [engineering/CI-PERFORMANCE-AUDIT.md](engineering/CI-PERFORMANCE-AUDIT.md) | The CI workflows' performance baseline, bottleneck analysis and optimisation record: what was measured, changed and deferred, and why |
| | [engineering/QUALITY-TOOLS.md](engineering/QUALITY-TOOLS.md) | Static analysis (detekt), the dependency audit (OSV), coverage (Kover) and the CLI's tests: what each covers, how to run it, its limits |
| Beta and release | [release/BETA.md](release/BETA.md) | The beta programme: builds, where the known issues are, what the beta must still prove for 1.0, beta operations (Beta 2's scope and gate are archived) |
| | [release/BETA-NOTES.md](release/BETA-NOTES.md) | What testers read about each beta |
| | [release/BETA-4-TESTER-GUIDE.md](release/BETA-4-TESTER-GUIDE.md) | Beta 4: installing, known problems by platform, reporting a problem |
| | [release/RELEASE.md](release/RELEASE.md) | The release process, platform matrix, signing, artifacts, checklists |
| | [release/VERSIONING.md](release/VERSIONING.md) | Version numbers, tags, the changelog (mandatory before any version change) |
| | [release/PRIVACY.md](release/PRIVACY.md) | What is kept and sent; store disclosures |
| | [release/THIRD-PARTY.md](release/THIRD-PARTY.md) | What each artifact ships and under which licence |
| | [release/WEBSITE.md](release/WEBSITE.md) | How the site is built, checked and deployed |
| | [release/](../release/README.md) (repository root) | Store runbooks, store listing text, publication records |
| | [CHANGELOG.md](../CHANGELOG.md) | User-visible changes per version: the release notes' source |
| | [SECURITY.md](../SECURITY.md) | Reporting vulnerabilities |
| | [store-assets/](../store-assets/release-0.9.0-beta.3/README.md) | Store screenshots and listing graphics per release, with provenance |
| Decisions | [decisions/DECISIONS.md](decisions/DECISIONS.md) | Durable product and architecture decisions (append-only; superseded entries say so in place) |
| Verification | [verification/VERIFICATION.md](verification/VERIFICATION.md) | **The verification log**: what was run, on what, with what result (Beta 2 onward) |
| | [verification/LINUX-PLAYBACK-ACCEPTANCE.md](verification/LINUX-PLAYBACK-ACCEPTANCE.md) | **The Linux playback acceptance procedure**: the checks every Linux desktop must pass, and what depends on the distribution, desktop and GPU |
| | [verification/CACHYOS-FINAL-AUDIT-LEDGER.md](verification/CACHYOS-FINAL-AUDIT-LEDGER.md) | Historical: the CachyOS audit of 2026-11-24 and 25 (kept at this path because code cites it) |
| History | [history/](history/README.md) | Archived plans, milestone and phase records, **the Beta 3 programme** (its plans, reviews, the B2 register's detail, the qualification decision), Beta 1 and 2 release records, dated validation reports, handovers, older verification, the commit maps (historical, never current) |

## When documents disagree

The more specific record wins: an issue's status is the tracker's; a run's result is VERIFICATION.md's (a report's detail is the report's); a decision is DECISIONS.md's latest entry on it; product status is ROADMAP.md's; anything under `history/` is the past. Fix the other document rather than live with the disagreement.

## Checking the documentation

`python -I tools/docs/check_links.py` checks every relative link and `#anchor` in the repository's Markdown (CI runs it). The website has its own link check (WEBSITE.md, "Checks").
