> **Historical (archived 2026-12-03).** The entry checklist for `0.9.0-beta.1`, moved from [RELEASE.md](../../release/RELEASE.md) unchanged apart from its links. Its open boxes were not carried forward as they stand: what 1.0 still needs is [ROADMAP.md](../../ROADMAP.md#v10-stable) and the [release checklist](../../release/RELEASE.md#release-checklist-every-build-given-to-anyone-outside-ci). Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Beta 1 entry checklist

## Beta entry checklist (`0.9.0-beta.1`)

- [ ] Every V1 item in ROADMAP.md (the product-completeness record and M3 to M7) is Done, or decided out of V1 in DECISIONS.md.
- [x] Reflux's own terms are in the repository: `LICENSE` (the GNU GPL, version 3, unmodified) and `NOTICE` (copyright, GPL-3.0-or-later, section 7 terms), since 2026-11-19 (DECISIONS.md; before then, a proprietary notice, 2026-10-19); third-party notices are done (`legal/`, checked by the build, below).
- [ ] The legal review below is done, or each item decided as not needed for the beta.
- [ ] About page with version and build, Reflux's copyright, third-party licenses, the metadata provider's attribution (Trakt's notice since 2026-11-15), privacy and support links (done 2026-10-19 apart from the privacy policy and support links, which wait for the website to have them).
- [ ] Android: signed release build from CI; R8 on, keep rules validated by a release build on a device; upgrade from the last alpha keeps library, watch state, sources, and downloads.
- [ ] Fire TV: the developer's devices inspected (model, Fire OS, API level) and the release build run on them.
- [ ] Desktop: the Windows ZIP and the Linux tarball, verified (checksum, provenance), installed, updated, and removed on a clean machine each (M11.5, M11.6; the 2026-11-13 decision replaced "installer and package" with the archives, see history/milestones/M11-DISTRIBUTION-PLAN.md).
- [x] Metadata provider decided (D5, 2026-11-15): **Trakt** (DECISIONS.md, "Trakt is the metadata provider"); TMDB is no longer used. The production Client ID comes from the repository variable `REFLUX_TRAKT_CLIENT_ID` ("Metadata provider", below).
- [x] Trakt's production Client ID set as the repository variable `REFLUX_TRAKT_CLIENT_ID`, and one live lookup made with the development Client ID (owner). Done 2026-11-16; the production ID is in every `0.9.0-beta.1` artifact (VERIFICATION.md).
- [ ] At least one physical phone, one physical Google TV / Android TV device, one Fire TV device, and one physical controller verified (VERIFICATION.md).
- [x] CI green on GitHub, including Android (43911248247 on `2113fb5`, the `0.9.0-beta.1` commit).
- [x] Google Play closed testing track and Amazon Appstore testing set up with the current store requirements read and recorded here. (2026-11-17: Play closed track sent for review; Amazon Live App Test submitted; VERIFICATION.md, 2026-11-17. The owner decided the same day that `0.9.0-beta.1` goes to selected testers before the rest of this checklist is done, DECISIONS.md.)
- [ ] The website meets the ten conditions in ROADMAP.md, M12, "The website before the beta" (HTTPS on a stable domain, tester routing and instructions, known limitations, feedback, privacy and legal, the current version), with the demo video, signup, install instructions, changelog, and support.
- [ ] Feedback path in the app (link and diagnostics export) works on every platform.
- [x] `CHANGELOG.md` has the beta's entry; the `release: 0.9.0-beta.1` commit and tag exist (`2113fb5`, `v0.9.0-beta.1`, release run 43920389594, draft not published; DECISIONS.md, 2026-11-16: no tester receives it before this checklist is complete).

