# Reflux Beta Roadmap

The beta programme from `0.9.0-beta.1` to the release candidate: what each beta contains, its gate, its known issues, and what 1.0 still needs from it. The product plan is [ROADMAP.md](../ROADMAP.md); each issue's full record (report, investigation, fix, tests, evidence) is the [tracker](../BETA-BUG-TRACKER.md); what testers read is [BETA-NOTES.md](BETA-NOTES.md). Statuses live only in the tracker; this file links to them.

Written on 2026-11-21.

## Builds

| Build | Contents | State |
| --- | --- | --- |
| `0.9.0-beta.1` (`versionCode` 90031, tag `v0.9.0-beta.1`, 2026-11-16) | M8 to M11: profiles, the navigation's final structure, Player 2.0, the mini-player, distribution | **Superseded** by Beta 2 (2026-11-22) and Beta 3 (2026-12-02) on Play and Amazon; its GitHub **pre-release** (Windows zip, Linux tarball) remains |
| `0.9.0-beta.2` (`versionCode` 90032, tag `v0.9.0-beta.2` on `ff98a0d`, 2026-11-22) | Beta 2's three phases (below) and the release fixes B-076, B-078, B-079 | **Released 2026-11-22**: GitHub **pre-release** (desktop); Amazon Live App Test 1 (**Test in-progress**); Google Play closed testing: **upload pending (the owner)**, corrected 2026-12-02: the console showed 90032 live on Closed testing - Alpha, last published 2026-11-22 (release/google-play.md). Superseded on both stores' tracks by Beta 3 (2026-12-02). See [Beta 2 testing](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md#testing) |
| `0.9.0-beta.3` (`versionCode` 90033; candidate Release run 46826961179 on `7113a04`, 2026-12-02) | The Beta 3 programme: Phases 1 to 3 (Groups A, B, C) and Phase 4's installer, website and store material ([BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#the-programme)) | **Released 2026-12-02** on the owner's word, the candidate promoted unchanged (tag `v0.9.0-beta.3` on `7113a04`, promotion run 46856456836): GitHub **pre-release** (Windows installer and zip, Linux tarball); the website offers it; Google Play **Closed testing - Alpha, published** ("Available to selected testers"); Amazon Live App Test 1, `0.9.0-beta.3` **live** ("Test in-progress", 2026-12-02). The [runbook's record](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#release). No tester announcement (the developer's decision). **Qualified for beta distribution by the developer (2026-12-02); the Beta 3 milestone is complete** ([decision](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#qualification-decision)); physical follow-up optional; open issues tracked |
| `0.9.0-beta.4` (90035 desktop, 90036 Amazon, 90037 Google Play; tag `v0.9.0-beta.4` on `36d845f6`) | Everything made since Beta 3, and the [Beta 4 programme](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md) | **Released 2026-12-24** to testers on every channel. Its files stay on GitHub |
| `0.9.0-beta.5` (90035 desktop, 90038 on both stores; tag `v0.9.0-beta.5` on `641bd198`; candidate run 51975036596, promotion run 51982662575, CI run 51975037555) | [Its scope](../roadmap/releases/BETA-5.md) | **Released 2026-12-26** as a GitHub **pre-release** (Windows and Linux) and on the website. Google Play: 90038 since 2026-12-27, on Closed testing - Alpha, for invited testers. Amazon: 90038 since 2026-12-27, in Live App Test 1, for invited testers. |
| `0.9.0-beta.6` (90039 on every channel; tag `v0.9.0-beta.6` on `0245d4a94`; candidate run 53285261429, promotion run 53304587633, CI run on the tag 53303881096) | [Its page](../roadmap/releases/BETA-6.md) | **Released 2027-01-02** as a GitHub [**pre-release**](https://github.com/Rifaque/reflux/releases/tag/v0.9.0-beta.6) (Windows and Linux) and on the website. Google Play: 90039 sent for review on Closed testing - Alpha, not available yet. Amazon: 90039 uploaded to a draft of Live App Test 1, not submitted. Neither store has a public listing |
| `1.0.0-rc.N` | Fixes only, full regression, store submissions | **Planned** after the last beta, as [a programme of its own](../roadmap/releases/V1.0.md#the-release-candidates). The RC 1 programme of December 2026 published nothing |

## Known issues

Every open issue and its state is the [tracker's current status](../BETA-BUG-TRACKER.md#current-status); what testers are told is [BETA-NOTES.md](BETA-NOTES.md).

## Closed versions

What a closed version decided, found and left is in the documents that are in force: [decisions](../decisions/DECISIONS.md), the [tracker](../BETA-BUG-TRACKER.md), the [verification log](../verification/VERIFICATION.md), the [published records](../../release/README.md) and the [table above](#builds). Their programmes are not kept beside them. Each record as it last stood is in Git:

| Record | What it holds |
| --- | --- |
| [Beta 1](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md) | Milestones M0 to M13, which older sections name; distribution and launch; the entry checklist |
| [Beta 2](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md) | Three phases, the held release attempt of 2026-11-21, the release |
| [Beta 3](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md) | The programme, its decisions OD-1 to OD-21, the release, the qualification and its matrix |
| [The RC 1 rehearsal](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md) | Parts 1 to 8.10, which published nothing; the candidate that is not release material; the plans once called V1.1 to V1.5 |
| [Beta 4](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md) | Stages and gates |
| [The first verification log](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/verification/VERIFICATION-ALPHA-TO-BETA-1.md) | Every run from the first slice to Beta 1 |

### What they taught, still in force

- A milestone is judged by its own gate; 1.0's exit is 1.0's. A go/no-go belongs to its commit and scope.
- A device or a person that is not available is named as a limitation, never turned into a pass. An emulator, a container, a virtual machine and an off-screen run are each called what they are.
- Reproduce before fixing. A fix made only in a test keeps a case that must still fail. A fault that comes and goes needs a count before and after in the same conditions.
- A wait counted in frames depends on the screen's rate: count time.
- A test that fails only on a slower machine is part of the gate. One that mixes two clocks is not made weaker: both runs are recorded.
- Every release is checked from the published files, on another machine. A signature check is rehearsed with a pinned signer.
- Files of a superseded candidate share names with the real ones: name their folder so they cannot be taken for them.
- A secret is stored as one line and read back. A stand-in that keeps everything whole hides what a real service drops.
- A picture that a script marks as wrong is looked at, not only counted.

## From Beta 3 to 1.0

What the beta still has to prove for the [V1.0 criteria](../roadmap/releases/V1.0.md#criteria), in order:

1. **Testers on real hardware** (a beta-testing target, not a V1.0 release gate: 15–20 testers, at least 3 on Google TV, 3 on Fire TV, 2 with controllers). The project holds no physical Google TV device and one Fire TV stick.
2. **Play's production access:** 12 testers opted in for 14 continuous days on an approved closed-track build ([Beta operations](#beta-operations)).
3. **An upgrade test** from one beta to the next keeping library, profiles, and downloads (criterion 11): first possible with Beta 2 over Beta 1.
4. **Platform decisions:** G-WIN (Windows signing; the installer exists since Beta 3), the Linux formats (the Ubuntu `.deb` is RC 1 Part 2's, for 26.04 first; the tarball stays; an RPM and an Arch package since Part 8), Watch Next certification.
5. **Beta 5:** what Beta 4's use showed, and Reflux Setup for Linux ([its gates](../roadmap/releases/BETA-5.md#gates)).
6. **Beta 6:** released on 2027-01-02 for Windows and Linux; the stores' tests follow ([scope, state and stability record](../roadmap/releases/BETA-6.md)). It is the last beta ([decided on 2027-01-02](../decisions/DECISIONS.md#2027-01-02--beta-6-released-on-this-day-what-goes-in-with-it)).
7. **The release candidates:** a freeze, store reviews, a full regression, the website's 1.0 state ([the steps](../roadmap/releases/V1.0.md#the-release-candidates)).

**Exit:** no open blocker or critical report, the V1.0 criteria hold, and the last beta ran a week without a new critical report.

This is the exit from the beta to 1.0, judged at the release candidate. It is not the gate of a single beta. Beta 6 has a rule of its own, [its checks passed and no serious bug open](../roadmap/releases/BETA-6.md#stability), which does not replace the week asked for here. Beta 3 was qualified for beta distribution on the developer's decision ([BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#qualification-decision)).

## Beta operations

The texts and trackers are under "Tester texts and trackers" below.

- **Channels:** Play closed testing (testers' Google accounts; the opt-in link appears on the website only once `release/stores.json` records it); Amazon Live App Testing (testers' Amazon e-mails; installed through Appstore Beta Hub, `release/amazon-appstore.md`); Windows and Linux from the website's Download page, from the verified release record only.
- **Feedback:** one route, support@rsxdevelops.dev, with the device, the build (Settings → About Reflux) and the support report; GitHub issues stay open but are public and secondary.
- **Triage:** *blocker* (data loss, a crash on launch, playback impossible on a supported target, a privacy breach) → fixed before the next build; *critical* (a main flow broken for a form factor, source, or input) → fixed in the cycle; *normal* → a known issue, fixed when it fits; *later* → ROADMAP.md. Each report gets a level, a device and build, and a link to its fix or known-issue entry.
- **The Play clock:** starts when an owner-approved build is on the closed track and 12 testers are opted in (counted from the console, never from replies); recruit 15 or more so a drop-out does not reset it.
- **Release notes per build:** the version's CHANGELOG.md section through `release.py notes` (both stores' "What's new" and the GitHub draft); BETA-NOTES.md adds highlights, known issues, and what to test.
- **A new beta** is cut only when permitted fixes justify one (a blocker, a crash or data loss, security or privacy, a critical playback failure, a serious compatibility defect), never for a cosmetic issue. Beta 4 is the exception, by the developer's decision of 2026-12-13: it carries the larger scope of 1.0.

### Tester texts and trackers

Prepared on 2026-11-16 for `0.9.0-beta.1`; change the version and links for a later beta.

**Tester invitation** (for the developer to send to accepted testers, once their channel is live; plain text):

> Thanks for testing Reflux 0.9.0-beta.1. Android phone, tablet, Google TV, or Android TV: open https://play.google.com/apps/testing/dev.rsxdevelops.reflux while signed in to the Google account you gave us, tap "Become a tester", then install Reflux from Google Play, and please stay opted in for at least 14 days. Fire TV: Amazon e-mails your Amazon account an invitation; install Amazon Appstore Beta Hub (Amazon Appstore Testers) on the Fire TV, accept the invitation, and install Reflux from it. Report problems to support@rsxdevelops.dev with your device, the build (Settings, About Reflux), and what happened, and attach Settings' diagnostics export if you can. Reflux sends nothing to its makers: https://reflux.rsxdevelops.dev/privacy.

**14-day tracker** (Play; filled from the console only):

| Day | Date | Opted-in testers (console) | Approved build on the track | Notes |
| --- | --- | --- | --- | --- |
| 0 | (the first day with 12 or more opted in on an approved track) | | | |

The clock restarts if opt-ins fall below 12.

**Desktop testers** need no invitation: on 2026-11-17 the developer authorised publishing the `0.9.0-beta.1` GitHub release as a **pre-release** (not "Latest"), and the Download page offers its Windows zip and Linux tar.gz from the published record. The website's Beta page (/testing, also reached at /beta) holds every platform's instructions, the report template, and the known issues; the one feedback route is support@rsxdevelops.dev (GitHub issues stay open but are public and secondary).

**Recruitment text** (for the developer to post; plain text):

> Reflux is looking for about 15 to 20 beta testers. Reflux is a media player for the films and shows you already have: folders, Jellyfin, Plex, and network shares, on Android phones and tablets, Google TV and Android TV, Fire TV, Windows, and Linux. We are choosing testers to cover devices and sources, not first come first served. Tell us: your devices (model and OS), your media sources (folders, Jellyfin, Plex, SMB, WebDAV), whether you use a game controller, and the e-mail address of your Google account (Android) or Amazon account (Fire TV). Android testers must stay opted in to the test for at least 14 days. Reflux sends nothing to its makers; see reflux.rsxdevelops.dev/privacy. Contact: support@rsxdevelops.dev.

**Coverage tracker** (one row per accepted tester; filled from replies only, never invented):

| Tester (initials) | Channel (Play / Amazon LAT / desktop) | Devices | Sources | Controller | Opted in (console date) | Active this build |
| --- | --- | --- | --- | --- | --- | --- |

The coverage target is about 15 to 20 testers chosen for coverage: phones and tablets, at least three Google TV or Android TV devices, at least three Fire TV devices, Windows and Linux desktops, folders, Jellyfin and SMB, and at least two using controllers; a gap stays a gap until a real tester fills it.
