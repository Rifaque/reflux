# Reflux documentation

One home for each fact; other documents link to it. **[ROADMAP.md](ROADMAP.md) is the one status document.**

## Rules

- **Update the document that owns the subject.** A new one is made only for a distinct, lasting reference, and is added to the table below.
- **No reports, handoffs or status pages** for a phase, a run, a feature or a workstream. Status goes to ROADMAP.md and the release's page, results to VERIFICATION.md, decisions to DECISIONS.md, issues to the tracker.
- **A closed version has one record** under [history/](history/README.md). Its plans are folded into it and removed; Git keeps them.
- **Raw evidence** (logs, screenshots) is not committed. VERIFICATION.md says what was run and what it showed.

## The documents

| Area | Document | Authoritative for |
| --- | --- | --- |
| Status and issues | [docs/ROADMAP.md](ROADMAP.md) | **The one statement of product status**, the release sequence, the public roadmap's source |
| | [roadmap/releases/BETA-6.md](roadmap/releases/BETA-6.md) | The version in development: scope, state, next steps, the stability rule and its record |
| | [roadmap/releases/BETA-5.md](roadmap/releases/BETA-5.md) | The newest release: scope, criteria, state, what is left |
| | [roadmap/releases/V1.0.md](roadmap/releases/V1.0.md) | The criteria of 1.0. After it: the [proposals](roadmap/AFTER-1.0.md) |
| | [docs/BETA-BUG-TRACKER.md](BETA-BUG-TRACKER.md) | **Every issue's status** and evidence (B-001 onward, F-001 onward); the index of the personal issues B2-001 to B2-019 and the open decisions carried from Beta 3 |
| Product | [product/PRODUCT.md](product/PRODUCT.md) | Positioning, pillars, the default-experience requirement |
| | [product/FEATURES.md](product/FEATURES.md) | Every feature with its acceptance criteria, by ID |
| | [product/CRITERIA.md](product/CRITERIA.md) | How far each criterion of Beta 4 is shown |
| | [product/SETTINGS.md](product/SETTINGS.md), [KEYBOARD.md](product/KEYBOARD.md), [MONITORING.md](product/MONITORING.md), [LINUX-SIGN-INS.md](product/LINUX-SIGN-INS.md) | Settings; the Reflux keyboard; background checks; sign-ins on Linux |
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
| | [engineering/PLAYER-SPEC.md](engineering/PLAYER-SPEC.md) | The player, in detail |
| | [engineering/ENVIRONMENTS.md](engineering/ENVIRONMENTS.md) | Test machines, emulators and containers: what each is for, and when it goes |
| | [engineering/PERFORMANCE-AUDIT.md](engineering/PERFORMANCE-AUDIT.md), [PLAYBACK-SYNC-INVESTIGATION.md](engineering/PLAYBACK-SYNC-INVESTIGATION.md) | What was measured, and how to measure it again |
| | [engineering/CI-PERFORMANCE-AUDIT.md](engineering/CI-PERFORMANCE-AUDIT.md) | The CI workflows' performance baseline, bottleneck analysis and optimisation record: what was measured, changed and deferred, and why |
| | [engineering/QUALITY-TOOLS.md](engineering/QUALITY-TOOLS.md) | Static analysis (detekt), the dependency audit (OSV), coverage (Kover) and the CLI's tests: what each covers, how to run it, its limits |
| Beta and release | [release/BETA.md](release/BETA.md) | The beta programme: builds, where the known issues are, what the beta must still prove for 1.0, beta operations (Beta 2's scope and gate are archived) |
| | [release/BETA-NOTES.md](release/BETA-NOTES.md) | What testers read about each beta |
| | [release/BETA-5-TESTER-GUIDE.md](release/BETA-5-TESTER-GUIDE.md) | Beta 5: installing, known problems by platform, reporting a problem |
| | [roadmap/releases/BETA-6-PLAYER.md](roadmap/releases/BETA-6-PLAYER.md) | Beta 6: how the player is built, what its last faults came from, and the plan for them |
| | [release/BETA-6-RELEASE.md](release/BETA-6-RELEASE.md) | Beta 6: the release as prepared: what could stop it, the day's order, the stores' texts, a proposal for the open issues |
| | [release/BETA-6-TESTER-GUIDE.md](release/BETA-6-TESTER-GUIDE.md) | Beta 6: finding testers, joining, and what they are asked; for use after the release |
| | [release/BETA-6-DEVICE-CHECKS.md](release/BETA-6-DEVICE-CHECKS.md) | Beta 6 in development: what physical devices still have to show, telling the builds apart, reporting, and use until 1 January |
| | [release/RELEASE.md](release/RELEASE.md) | The release process, platform matrix, signing, artifacts, checklists |
| | [release/VERSIONING.md](release/VERSIONING.md) | Version numbers, tags, the changelog (mandatory before any version change) |
| | [release/UPDATES.md](release/UPDATES.md) | How Reflux learns of an update, and its keys |
| | [release/LINUX-SETUP.md](release/LINUX-SETUP.md) | **Linux installation**: Reflux Setup, what it does and what was shown where |
| | [release/LINUX-PACKAGES.md](release/LINUX-PACKAGES.md) | The Linux packages of Beta 4, retired in Beta 5; the archive |
| | [release/RELEASE-TRIGGER-MAP.md](release/RELEASE-TRIGGER-MAP.md), [SECURITY-REVIEW-BETA-4.md](release/SECURITY-REVIEW-BETA-4.md) | What starts each release step; the last security review |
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
| History | [history/](history/README.md) | One record for each closed version: Beta 1, 2, 3 and 4, and the RC 1 rehearsal |

## When documents disagree

The more specific record wins: an issue's status is the tracker's; a run's result is VERIFICATION.md's (a report's detail is the report's); a decision is DECISIONS.md's latest entry on it; product status is ROADMAP.md's; anything under `history/` is the past. Fix the other document rather than live with the disagreement.

## Checking the documentation

`python -I tools/docs/check_links.py` checks every relative link and `#anchor` in the repository's Markdown (CI runs it). The website has its own link check (WEBSITE.md, "Checks").
