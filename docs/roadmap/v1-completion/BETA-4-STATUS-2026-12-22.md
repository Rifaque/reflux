# Beta 4: status, remaining work and estimate, 22 December 2026

An audit, not a plan of record: nothing was built, merged, pushed, deployed, submitted or run on a device for it. It is newer than [DECEMBER-26-RESUMPTION-HANDOFF.md](DECEMBER-26-RESUMPTION-HANDOFF.md) and the totals of [BETA-4-CRITERIA-REGISTER.md](BETA-4-CRITERIA-REGISTER.md).

**How facts are marked.** *Checked* was read today from Git, GitHub, a result file, the live site or a store page. *Session* was seen earlier on 22 December and is not yet in VERIFICATION.md. *Record* is taken from an older document. Estimates are judgement.

## 1. Verdict

**Beta 4 is built, not qualified.** 395 of the 421 criteria in scope are in the code; 218 are proven complete. CI has never passed on Beta 4's integrated code, no all-platform signed candidate exists, and none of the 24 release gates is closed on a final build. What remains is mostly proof, repair of what the proof finds, and release work.

| Measure | Value |
| --- | --- |
| **Proven complete**, of 421 criteria in scope (473 less 52 deferred) | **218, 52 %** |
| **Implemented, not verified** as its criterion asks | **182, 43 %** |
| **Open**: partial 13, not started 2, blocked 6 | **21, 5 %** |
| Release gates closed on a final build | **0 of 24** |
| Remaining work | **165 engineering hours** (82 to 305), and 10 of the developer's |
| Android closed test | Submit 28 December: possible, tight |
| Everything qualified and distributed | Expected 2 January; 12 January on the cautious reading |

### Since this audit was written (22 and 23 December)

The rest of this document is the morning's audit. Where it differs from this table, this table holds.

| Item | State | Commit or run |
| --- | --- | --- |
| Push of `integrate/beta-4`, with its private preview | **Approved and done**; read back from GitHub | `9e52de12` |
| Linux packages (G1) | **Merged.** The Release rehearsal passed on GitHub with every package: Windows, Linux, AppImage, Flatpak, Android | `3d2c98e5`; run 51090398757 |
| Gate B6's week | Belongs to 1.0 | D-94 |
| Fire TV | NOT TESTED; the physical stick before 1.0 | D-95 |
| CI on `9e52de12` | **Red.** Passed: Website, Android, Check on Windows, audits. Failed: Check on Linux, window tests, interface group 6 on Linux | run 51090399045 |
| Linux Check: menu entry; a picture libmpv 0.37 cannot decode | Product defects, fixed; pass under WSL (VM). CI owed | `60b27b0a` (B-255), `fd269b4f` (B-249) |
| Window tests: focus gone after a quick Back; "What's new" unreadable without a pointer | Product defects, fixed; pass under WSL (VM). CI owed | `8d4a86b5` (B-254), `3acda83a` (B-253) |
| Window tests: a favorite's name, Search's old idle page | Outdated expectations, corrected against the decided design | `0504addb`, `ec2a45a5` |
| Interface group 6 on Linux | Infrastructure: the system packages did not download in ten minutes. No test ran | repeat |
| Fire TV: paused playback (B-251) | **Open.** Losing the sound to another application gives the same state (Google TV emulator); that this is the stick's cause is not proven. Playback now logs who paused it | `0ea7e3e0` |
| Fire TV: Search's mini-player | Outdated condition: a phone's test ran on a television | `ed8d390d` |
| Website checks (W1) | **Done:** all seven sizes, unit, page, link, roadmap and accessibility checks, no problem | on `9e52de12` |
| Update keys (D-87) | Both public keys match the source and pass the gate; the whole flow passes with throwaway keys (`UpdateFlowTest`); no key in the history. Owed: the first feed signature, by the developer, after publication | Checked |
| CI on `b20f2f06` | **Every job that runs tests passed**, all sixteen interface groups included. The run is red by one bookkeeping check, whose plan did not name four pictures made on request; corrected. The Release rehearsal passed | runs 51114077699, 51114077696 |
| Linux packages in the Ubuntu VM | `.deb`, AppImage and Flatpak installed, upgraded from Beta 3 with the library kept, and played. **Found there and fixed in source: B-259, B-260, B-262 to B-265, B-268, B-269.** B-264, B-265, B-268 and B-269 since shown corrected by the packages of `2679a001`; so are AC-BG-04-2 and AC-LINUX-01-1. B-270, found on the way, waits for CI | VERIFICATION.md |
| Keyboard alone (UX-20), focus during movement (UX-21) | Tested by 27 tasks and by first frames; B-266 and B-267 found and fixed. CI owed | register |
| Security and privacy review (SEC-05) | **Written:** six findings, none of high severity left uncorrected in source | [SECURITY-REVIEW-BETA-4.md](../../release/SECURITY-REVIEW-BETA-4.md) |
| CI on `36d845f6` (23 December) | **Green**, all 27 jobs. The Release rehearsal beside it stopped once, when a packaging tool did not download; no test or build had failed. The run for the tag `v0.9.0-beta.4` is green only after one job was repeated: a build plugin had not downloaded, and none of that job's tests had run (B-123) | runs 51215397693, 51215397675, 51276202762 |
| Signed candidate | **Built, signed and verified** from `36d845f6`, versionCode 90035: twelve files. An earlier one, of `b58ec02d`, was stopped for B-282. Not published, in no store | run 51218941057 |
| The candidate's packages | Windows (VM): update from Beta 3, playback, removal pass. Linux (VM): `.deb`, AppImage and Flatpak pass; the tar.gz starts. Android (emulators): the signed update from Beta 1 passes. On the phone and the Pad 7 the signed APK cannot replace Google Play's Beta 3, whose key is Play's | VERIFICATION.md |
| Gates | B2 and D2 closed for `36d845f6`. Open for want of devices or the stores: B1, B3, C1, C2, C3, C6, D5 | RELEASE-GATES.md |
| Found and fixed on 23 December | B-282: a finished download's notification stayed on Android | `36d845f6` |
| Background checks on Android | On emulators: what is added is told, a forced stop is caught up, and Google TV shows no notification. On the phone and the Pad: owed | VERIFICATION.md |
| Phone and Pad 7, physical (23 December) | The suite with the candidate's commit: phone 103 passed, 35 skipped, 1 failed; Pad 7 103, 33 and 3. Playback, rotation, tracks, going out of sight and downloads checked by hand. Found: B-283 to B-285 | VERIFICATION.md |
| Fire TV (23 December) | Test build of the candidate's commit: PASS. Signed candidate: NOT TESTED. B-251 not seen again, its cause not proven | RELEASE-GATES.md |
| Linux packages, exact files (23 December) | `.deb`, `.rpm`, Arch's package and the tar.gz pass on every distribution they are meant for (containers); the tar.gz plays the nine test films in the Ubuntu VM | VERIFICATION.md |
| Beta 3 to Beta 4 through Google Play (23 and 24 December) | **PASS on the Pad 7 and on the phone**: 185 films, 42 shows, places, sign-in and settings kept, and the Pad's downloads | VERIFICATION.md |
| Downloads with Reflux out of sight (24 December) | **FAIL on the phone when a VPN is on** (B-287): the download stops and is resumed later. Without a VPN: passes | VERIFICATION.md |
| New media told with Reflux closed (23 December) | PASS on the Pad 7, 2 h 7 min after the film arrived. The phone is not tested | VERIFICATION.md |
| Google Play's closed test | **90035 is in the closed test since 23 December, 12:58 IST.** Tag `v0.9.0-beta.4` on `36d845f6`. Nothing else is published: no GitHub release, no website, no Amazon. B-251 accepted for it, and B-283 to B-285 deferred to Beta 5 (D-97, D-98) | google-play.md |
| Windows setup, website addresses, screen readers | The setup answers a folder it cannot use; every address of the published site answers on the new one; which screen readers can read Reflux is said | VERIFICATION.md, B-273, B-281 |
| **The three measures now** | **Proven complete 232 (55 %)**; implemented, not verified 174 (41 %); open 8 (2 %); blocked 6 (1 %), of 420 | register |

### Fire TV

**Fire TV qualification: NOT TESTED.** The five failures found on 21 December stay open. No physical Fire TV is tested for Beta 4; the Fire TV Stick is, before 1.0.

### What the brief said, and what is so now

| Reported | Checked |
| --- | --- |
| 2 of 16 interface groups passed, 14 running | The run ended at 06:12 UTC: **9 passed, 7 failed** ([run 50978852755](https://github.com/Rifaque/reflux/actions/runs/50978852755), `4d256d41`) |
| Four window tests failed, three updated and not rerun | That run had **three** failures in 238 tests. Two failed again when repeated under WSL (Session) |
| Device suites about halfway | They ended. Nothing drives a device from this computer |
| Phone: no failures | **Two failures** on 22 December, both new. "None" was 20 December's run |
| Fire TV: one sound-format failure | **Five** tests failed twice, and one of them failed again on the newest code |
| FFmpeg is not bundled with desktop packages | **It is in the Windows packages**: `libmpv-2.dll` holds FFmpeg 9.0.2 and dav1d (LGPL build). The Linux packages use the system's or the Flatpak runtime's |
| `feat/b4-notif-03`, `fix/b4-feed-withdrawal`, `fix/b4-site-feed-check` pending | All three are merged into `integrate/beta-4` |

## 2. Repository (Checked)

| | |
| --- | --- |
| Working branch | `integrate/beta-4` at `9db13a02`; GitHub has `4d256d41`, 39 commits behind |
| `main`, `beta-3` | `193721b6`. `beta-4` is at `afcc56ed` and has none of 22 December's work |
| Tags and releases | `v0.9.0-beta.3` is the newest; no Beta 4 tag, release or draft |
| Local branches | 73: 51 fully contained in `integrate/beta-4`, 22 not |
| Still to merge | **`feat/b4-packages`** only (8 commits, 27 files, no textual conflict) |
| Not contained, same changes already in | `backup/b4-fit-wip`, `feat/beta-4-bgdl`, `-bgdl-2`, `-fixes`, `-home11`, `-sounds`, `-store`, `verify/b97c3438-walks` |
| Not contained, own changes to review before retiring | `feat/beta-4-coll-2`, `-details`, `-downloads`, `-home`, `-profiles`, `-search`, four `wip/` branches, `proto/run3-previews`, `rehearsal/1.0.0-rc.1` |
| `fit` | 8 changed files, each identical to `backup/b4-fit-wip-2026-12-19`; plus four output files |
| `coll` | 13 changed files, each identical to `wip/beta-4-coll-2026-12-14`, which is on GitHub. Not touched |
| Rehearsal worktree in the temporary folder | Its files were cleared by Windows; the branch is whole on GitHub |

No branch should be deleted yet. The 51 contained ones can go once `integrate/beta-4` is on GitHub; until then a local bundle is the only copy of its last 39 commits. A push does make a Vercel preview: GitHub shows one completed for `4d256d41`.

## 3. Application and criteria

Counted from the register's rows (Checked). The totals printed in its heading are two behind on three lines, since the notification branch was merged.

| Level | Criteria |
| --- | --- |
| Complete (9, 10) | 218 |
| Implemented, evidence owed (7, 8) | 141 |
| Implemented, no test or check names it (6) | 36 |
| Partial (4) | 15 |
| Not started (1): the website's release content, WEB-13 | 2 |
| Blocked (12) | 9 |
| Deferred by decision, outside the scope (11) | 52 |
| **All** | **473** |

- **Best proven:** Library (32 of 33), Sources, Home, Search, Details, interface.
- **Built and thinly proven:** background checks (0 of 15 complete), notifications (0 of 15), playback additions (1 of 25 in scope outside the blocked ones), updates (5 of 21), security (1 of 8).
- **Partial:** outside files (SRC-08, now not offered), security review, accessibility, start-up time, the platform sessions, three website criteria, the feed check in the website build. Two of these (UPD-01-2, WEB-12-1) name a merge that has since happened and need rereading, not building.
- **Blocked:** four need a receiver or an HDR display; two wait on Windows signing (D-41); three waited only for a push and can move now.
- **Still to be implemented:** nothing large. The website's release content is all that is not started.

**Open defects.** No entry is marked as an open blocker. Open: B-139, B-152, B-174, B-206 (cold start), B-221, B-229, B-230, B-231 (not reproduced), B-237 (known issue), B-240. Fixed and waiting for GitHub or a device: B-193, B-241, B-243 to B-248, and about ten older ones. The Fire TV and phone failures below have no entry yet, nor do the installer finding (B-249) and the undecodable-picture fix.

## 4. Desktop defects and CI

Run 50978852755 on `4d256d41` (Checked). Passed: both `Check` jobs (unit and integration tests), Android, website, secret scan, dependency audit, documentation links, workflow lint, 9 of 16 interface groups. The Release rehearsal and Windows libmpv workflows passed too.

| Failure | Kind | State |
| --- | --- | --- |
| Linux tag height (group 5) and clock digits (group 8), B-247, B-248 | **Product defects**, small | Fixed `550ee3f6`; Linux not rerun |
| Linux `FocusRoomTest`, `KeptPageUiTest`, `ResponsiveLabelsTest`, `HeroPhoneLayoutTest`, `DetailsPhoneCriteriaTest` (groups 4, 6, 8) | Tests bound to Windows' font or timing | Changed `e12490d2`; Linux not rerun |
| Windows `MenuSoundsTest` (group 2) | Test race | Changed `531872de`; not rerun on GitHub |
| Linux groups 2 and 7, ended after 25 s | Infrastructure (a build plugin did not download) | Repeat |
| `AboutWindowTest`: focus gone after a licence closes | **Unresolved, probably a product fault** | Repeats under WSL |
| `BrowsingWindowTest`: place not found after returning | **Unresolved, probably a product fault** | Repeats under WSL |
| `EmbeddedPlaybackTest`: wheel volume | Unresolved; its Resume wait was corrected in `7308049e` | Fails later in the same test |

- **B-193** (Windows library retry): fixed, and GitHub's Windows check passed with it. The tracker still says "to confirm"; it can be updated. Why Windows holds the file remains unknown.
- **B-245** (squeezed pictures on libmpv 0.37): fixed; GitHub's Linux check passed. The check in the Ubuntu VM is owed.
- **The 39 commits since that run have no CI result.** They change the picture-failure handling of both players, so green is not to be assumed.
- **Must be settled before qualification:** every row above, in one run with every job passed (gate B2).

## 5. Devices (all physical, 22 December, debug builds)

| | Phone (2a) | Pad 7 | Fire TV Stick 4K Plus |
| --- | --- | --- | --- |
| Whole suite | 134 tests, **2 failed** | 134 tests, **2 failed** | Stopped by a crash at the storage-permission test; the rest was run separately |
| Failures | Picture up to 87 ms from the sound (limit 80); a folder chosen by its path timed out | The D-pad's way to a film; "most episodes have a still" | **5 of 7 repeated tests failed again**: a sound format, a film's end, seeking, the mini-player in Search, focus after Back |
| Codec tests on `6177ec44` | 29 of 29 without a failure | 29 of 29 without a failure | 28 of 29 |

- **Pad: understood.** The same two failed on 20 December from invented clips and passed or skipped without them.
- **Phone: not understood.** The first passed on 20 December; other load is possible, not shown.
- **Fire TV: not understood, and the largest open product question.** Four of the five end with the player *paused* when it should play. One cause is likely, and it touches ordinary playback. An idle or sleeping stick is not excluded.
- About 30 tests skip on each device because they are for another form factor or need a server.
- The whole suites ran before the last playback changes, so they **must be repeated on the candidate**. The debug build is not the signed one.
- **Owed:** the platform matrix, sound heard by a person, the update from the store's Beta 3, a day each of background checks.
- **Time once the cause is known:** a suite takes 24 to 28 minutes per device; the matrix is what takes the hours (Q4).

## 6. Codecs

| Platform | Decoding | Verified | Not verified |
| --- | --- | --- | --- |
| Windows | Hardware through the system, else software in the bundled FFmpeg and dav1d | Engine tests, 29 of 29 (Session, physical) | The packaged application on a clean Windows |
| Linux `.deb`, archive | The distribution's libmpv and FFmpeg (`.deb` declares `libmpv2`) | Decode probes in containers (Record) | Beta 4's `.deb` in the VM |
| AppImage | The same libmpv, **not** inside | Clean Ubuntu VM: says what to install without it; AV1 plays with it, in software (Session) | Other formats, undecodable files, a server |
| Flatpak | Own mpv; the runtime's FFmpeg and its codec extension | Clean Ubuntu VM: H.264 with AAC, picture and sound, in software (Session) | The same, and hardware decoding, which a VM cannot show |
| Phone, Pad 7 | MediaCodec. **No software fallback for AC-3, E-AC-3, DTS, TrueHD** (D-92) | Pad decodes AC-3 and E-AC-3; the phone none of the four. Missing sound is said; an undecodable picture now fails with a reason (Session) | Listening |
| Fire TV | MediaCodec | AC-3, E-AC-3, MPEG-2, MPEG-4 and H.264 10-bit play; TrueHD, ProRes, FFV1 do not (Session) | The failing seek; DTS |
| Google TV | Emulator only | Earlier builds (Record) | Final code |

A Jellyfin or Plex server can convert what a device lacks; a folder, share or finished download cannot, so there the device's own decoders decide. Files opened directly and from a local HTTP server behaved alike. Playing through Jellyfin's conversion was not repeated on the newest code. PLAYBACK.md contradicts the Fire TV result for H.264 10-bit.

## 7. Packages

"Built" means built once from `4d256d41` by the rehearsal, with throwaway keys and no files kept, or locally from `93040955`.

| Package | Implemented | Built | Dependencies | Install | Upgrade | Uninstall | Automated release | Blockers |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Windows EXE | Yes | Rehearsal | All inside | Not on Beta 4 (Beta 3 and RC 1 builds: Record, VM) | Not tested | Fix unmerged (notification identity left behind) | Yes | P1; unsigned, so Windows warns |
| Windows ZIP | Yes | Rehearsal | All inside | Not on Beta 4 | — | — | Yes | P1 |
| `.deb` | Yes | Rehearsal, with an install, upgrade and removal check in a container | `libmpv2` declared | VM owed | Container only | Container only | Yes | P2 |
| AppImage | On `feat/b4-packages` | Locally | System libmpv | **Started and played in a clean VM** (Session) | Not tested | Not tested | Written, **never run on GitHub** | G1, P2 |
| Flatpak | On `feat/b4-packages` | Locally | Inside, or the Flathub runtime (about 1 GB once) | **Started, chose a folder, played in a clean VM** (Session) | Not tested | Not tested | Written, **never run on GitHub** | G1, P2, P3 |

**Flatpak in one command:** `flatpak install --user ./<file>.flatpak` works from a downloaded file. A command that needs no download needs a signed repository (a key and a host) or Flathub. The manifest cannot go to Flathub as it is: Flathub requires a build from source and a manifest written by the developer.

**Update keys (D-87)**

| Step | State |
| --- | --- |
| Infrastructure (signing tool, check, refusal, rotation, withdrawal) | Implemented |
| With test keys | Each part tested; not yet as one flow |
| Real keys | **Made by the developer.** Both public halves in `ReleaseKeys.kt` match the supplied files (Checked) |
| Packaging with real keys | The rehearsal passed the key gate; no package was kept or verified |
| A feed signed with the real key | **Not done.** It can only follow publication |

D-87 is therefore *implementation complete, first production signature pending*. It no longer blocks building desktop packages. Beta 3 has no update check, so the feed first matters for the release after Beta 4.

## 8. Website

| Stage | State |
| --- | --- |
| Local implementation | Complete: Features, Platforms, Sources, What's New and patch notes, Roadmap, Download, type, interactions |
| Local QA | **Nearly.** 47 routes loaded three times each in Chromium, Firefox and WebKit, interactions in all three with both motion settings, 4 of 7 layout sizes: no problem. Owed: large display, tablet and phone landscape; the unit, page, link, roadmap and accessibility checks once more after the last style change |
| GitHub CI | Not for these commits (the older site passed on `4d256d41`) |
| Vercel preview | Not for these commits |
| Public | **Still Beta 3's site** (Checked). Right until release day |

Known gaps: Fire TV's page shows captures from Google TV, labelled so; no capture of a show with episodes; the released state (downloads, sizes, checksums) exists only as a labelled local simulation.

## 9. Documentation

| Document | Finding |
| --- | --- |
| VERIFICATION.md | **Has nothing from 22 December.** Every Session result here exists only in local notes |
| BETA-BUG-TRACKER.md | No entry yet for B-249, the Fire TV pauses or the phone's two failures; "next free ID" says B-247 |
| Criteria register | Totals out of date; three criteria still "blocked" by a push that happened |
| `release/google-play.md`, CLOSED-TEST-ENTRY.md, PHASE-4-READINESS.md | Still name 90034, which is used up; the next is 90035 |
| DECEMBER-26 handoff | Superseded: says a new Android build must be Beta 5 (VERSIONING.md now allows 90035), lists three merged branches as pending |
| ROADMAP.md | Says production access is pending (refused on 12 December) and names an old branch |
| RELEASE-GATES.md and D-91 | Disagree on gate B6 (section 11) |
| PLAYBACK.md | Fire TV, H.264 10-bit |
| LINUX-PACKAGES.md | Complete, on the unmerged branch |
| Beta 1 to 4 patch notes, beta history, RC 1 rehearsal | Consolidated. Beta 4's notes are marked not released; its known issues need a last reading on the final build |

## 10. Stores

**Google Play (Checked today, dashboard only).** Beta 3 is on the closed test, last updated 2 December. **12 testers have been opted in for 10 days in a row**; 14 are asked for from the review of 12 December, so 26 December at the earliest, with nobody to spare. Production access is refused for now. 7 active devices and 1 new one in 28 days: low use was the likely reason, and fourteen days alone will not answer it. Google decides after an application that asks what testers said and what changed.

Needed for Beta 4: build 90035 signed; the update from Beta 3 seen on an internal test with an account **outside** the closed test; the data-sync declaration and its video; new screenshots; text for 90035; the developer's word.

**Amazon (Checked today, list only).** The public release reads "Not submitted". Read on 20 December: Beta 3 "Test in-progress", and "App Setup information is incomplete" (Record). Known gaps: the account-creation answer, tablet screenshots, and the privacy questionnaire, which reads as saved for review (Session). App Setup **blocks a public release, not a Live App Test**. The form was not opened again, because it saves by itself.

## 11. Remaining work

Hours are for one experienced engineer who knows the project. The estimate is the likeliest value. **Elapsed** is how long the task is expected to take as the work is being done now, including builds, test runs and CI; it is the column the dates rest on. Lead takes merges, releases and stores; "parallel help" marks independent parts that can be given out.

| # | Workstream | Task | Status | After | Min | Est. | Max | Elapsed | Who | Blocks | Evidence |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| W1 | Website | Run the owed checks (3 layout sizes; unit, page, link, roadmap, accessibility once more), refresh the released-state preview, close the report | Built; checks partly run | — | 0.5 | **1** | 2 | 0.4 | Lead | Beta 4 | 0 problems at all 7 sizes, suites repeated on the final commit |
| W2 | Website | Release content: claims against evidence, install guides followed on the candidate, Lighthouse, Beta 4 record and downloads, deploy | WEB-07, 11, 12, 13 open | R1, R4 | 3 | **6** | 10 | 1.8 | Lead | Beta 4 | Gate D6; `check-dist` on the released state; live site read back |
| G1 | Integration | Merge `feat/b4-packages` (8 commits), rerun its tests, enter B-249 | No textual conflict; never run on GitHub | Push approval | 1 | **2** | 4 | 0.7 | Lead | Beta 4 | Release rehearsal builds every Linux file |
| G2 | Integration | CI to green: confirm the Linux and Windows fixes, then the three window tests (two may be product faults) | Red; fixes unproven on GitHub | Push approval | 4 | **10** | 20 | 4 | Lead | Android test and Beta 4 | One run with every job passed (gate B2) |
| G3 | Integration | Bring `beta-4` forward, disposition of old branches, merge to `main` after qualification | 51 of 73 local branches contained | G2; Q6 | 2 | **4** | 7 | 1 | Lead | Beta 4 | Disposition table; `main` contains the tagged commit |
| A1 | Application | Fire TV: playback left paused after a start or a seek (5 tests), focus after Back | Fails twice, cause unknown | Stick awake | 3 | **8** | 16 | 2.5 | Lead | Android test and Beta 4 | The five tests pass twice; tracker entry with the cause |
| A2 | Application | Phone: picture 80 ms from sound, and a chosen folder that times out | New on 22 December, not investigated | Phone | 2 | **4** | 9 | 1.2 | Lead | Android test and Beta 4 | Both pass, or a proven test fault |
| A3 | Application | Look at the fixes still owed on devices (B-183, 185, 205, 207, 208, 218 to 220, 223, 225, 243, 244 and others) | Fixed, automated only | Devices | 3 | **6** | 10 | 2 | Lead | Beta 4 | Tracker entries moved with device evidence |
| C1 | Criteria | The 36 criteria no test or check names | Built, not checked against the criterion | — | 8 | **16** | 28 | 4 | Lead, parallel help | Beta 4 | Register level 7 or higher |
| C2 | Criteria | The 141 at levels 7 and 8: read what each owes, move those a consolidated run settles, do the rest | 67 name nothing owed; about 74 name a device, a VM or a person | Q1, devices | 6 | **12** | 22 | 4 | Lead, parallel help | Beta 4 | Register reconciled row by row |
| C3 | Criteria | Security and privacy review (SEC-05), accessibility (UX-20, UX-21), start-up time (PERF-02, B5) | Partial | — | 8 | **16** | 30 | 4.5 | Lead, parallel help | Beta 4 | Gates B4, B5 and criterion 9 |
| D1 | Codecs | Undecodable, streamed and downloaded media in the `.deb`, AppImage and Flatpak, and in the packaged Windows application | Engine tests done; packages partly | G1 | 3 | **6** | 12 | 2.5 | Lead | Beta 4 | A table per package in VERIFICATION.md |
| P1 | Packaging | Windows installer and zip in the clean VM: install, options, upgrade from Beta 3, reinstall, uninstall, data kept | No Beta 4 file is kept; nothing run on one | G1 | 3 | **5** | 10 | 2 | Lead | Beta 4 | Acceptance table; gate C3 (VM) |
| P2 | Packaging | `.deb`, AppImage and Flatpak: server, permissions, upgrade, uninstall, reinstall | First start and playback seen for two of three | G1 | 4 | **8** | 14 | 3 | Lead | Beta 4 | Acceptance table; gate C4 (VM) |
| P3 | Packaging | Flatpak: licence, source and patent review pack for its libmpv; signed repository or bundle only | Reviews not started | Developer's review | 2 | **4** | 8 | 1 | Lead | Beta 4 | Review record; the release may publish the file |
| P4 | Packaging | Updates end to end: throwaway keys, a published-shaped feed, offer, refusal, withdrawal | Parts tested; never as one flow | G1 | 2 | **4** | 8 | 1.2 | Lead | Beta 4 | UPD rehearsal recorded |
| Q1 | Qualification | Full regression on the frozen commit | Last clean one was `0b220a00`, before 110 changed source files | G2, A1, A2 | 1.5 | **3** | 5 | 1.5 | Lead | Android test and Beta 4 | 0 failed, one run |
| Q2 | Qualification | Linux acceptance in the Ubuntu VM: background checks, keyring locked, window behaviour, SDR statement | Not started on Beta 4 | P2 | 3 | **6** | 12 | 2.5 | Lead | Beta 4 | Gate C4 |
| Q3 | Qualification | Google TV on the emulator | Not started on the final code | Q1 | 1.5 | **3** | 6 | 1.2 | Lead, parallel help | Beta 4 | Gate C5, called emulator |
| Q4 | Qualification | Final instrumented runs and the physical matrix on the phone, Pad 7 and Fire TV | Full suites run on earlier code | Q1 | 5 | **10** | 18 | 4 | Lead | Android test and Beta 4 | Gates C1, C2 |
| Q5 | Qualification | Beta 3 to Beta 4 as Google Play delivers it | Not run | R1, S1, D3 | 2 | **3** | 6 | 1 | Lead, Developer | Android test and Beta 4 | Comparison table in `google-play.md` filled in |
| Q6 | Qualification | Gate review: 24 gates and the 17 criteria, each with a statement | None closed on a final build | All Q | 2 | **4** | 6 | 0.8 | Lead | Beta 4 | RELEASE-GATES.md filled in |
| R1 | Release | Signed candidate, versionCode 90035, all platforms, downloaded and verified | Workflow proven at `4d256d41` without the new formats | G1, G2, Q1 | 1.5 | **3** | 6 | 1.2 | Lead | Android test and Beta 4 | Hashes, signer, provenance (gate D2) |
| R2 | Release | Tag, draft, independent verification, GitHub release, records | Not started | Q6, developer's approval | 2 | **3** | 6 | 1.2 | Lead | Beta 4 | Published files match the record |
| R4 | Documentation | VERIFICATION.md for 22 December, tracker, register totals, 90035 sweep, playback tables, ROADMAP.md, notes | None of today's results is recorded | — | 4 | **8** | 12 | 1.5 | Lead, parallel help | Beta 4 | Links and facts checked |
| S1 | Stores | Google Play: text, foreground-service video, screenshots, internal then closed test | Drafted for 90034 | R1 | 3 | **6** | 10 | 2 | Lead, Developer | Android test and Beta 4 | Release live on the track |
| S2 | Stores | Amazon: Beta 4 as the upcoming Live App Test version; App Setup gaps | Beta 3 in test; App Setup incomplete | R1, A1 | 2 | **4** | 8 | 1 | Lead, Developer | Beta 4 | Test in progress with 90035 |
| | | **Total** | | | **82** | **165** | **305** | **53.7** | | | |

| Workstream | Min | Est. | Max | Elapsed |
| --- | --- | --- | --- | --- |
| Website | 3.5 | **7** | 12 | 2.2 |
| Integration | 7 | **16** | 31 | 5.7 |
| Application | 8 | **18** | 35 | 5.7 |
| Criteria | 22 | **44** | 80 | 12.5 |
| Codecs | 3 | **6** | 12 | 2.5 |
| Packaging | 11 | **21** | 40 | 7.2 |
| Qualification | 15 | **29** | 53 | 11 |
| Release | 3.5 | **6** | 12 | 2.4 |
| Documentation | 4 | **8** | 12 | 1.5 |
| Stores | 5 | **10** | 18 | 3 |

Of the 165 hours, 47 are on the way to the Android closed test (17 elapsed).

**The developer's own work**

| # | Action | Min | Est. | Max |
| --- | --- | --- | --- | --- |
| O1 | Decisions: push and preview; whether gate B6's week applies; Windows unsigned; the final approvals | 0.5 | **1** | 2 |
| O2 | Sign the update feed offline after publication, and hand back only the feed and its signature | 0.2 | **0.5** | 1 |
| O3 | Google Play: an account outside the closed test, the data-sync declaration, dragging in the bundle (over the 10 MB tool limit), roll-outs | 1 | **2** | 4 |
| O4 | Amazon: account-creation answer, privacy questionnaire, submission | 0.5 | **1** | 2 |
| O5 | Listening on the phone, Pad 7 and Fire TV; a remote in the hand | 1 | **2** | 3 |
| O6 | Look through the Windows installer | 0.2 | **0.5** | 1 |
| O7 | Licence and patent review for the Flatpak's libmpv (time with an adviser not included) | 1 | **3** | 8 |
| | **Total** | **4.5** | **10** | **21** |

**Waiting on others, not work:** Google's review of the first internal release and of the closed test (Beta 3's took minutes; a week is possible); Amazon's (minutes for Beta 3); each full CI run, about an hour; each release run, about half an hour.

**Not blocking:** Flathub; a Flatpak repository of our own; Fire TV captures for the website; the storage clean-up report; software sound decoders on Android; Windows signing, if it stays unsigned by decision.

### Basis and limits

- Measured: CI 60 minutes, release rehearsal 27, full regression 73, device suite 24 to 28, codec suite 4 to 5.
- 22 December's work between 10:09 and 12:23 made 68 commits. Writing is fast; runs, devices and unknown causes set the pace.
- Least certain: A1 (cause unknown), G2 (39 commits never on CI), C1 to C3 (what the checks will find).

### Three scenarios

| | Optimistic | Expected | Cautious |
| --- | --- | --- | --- |
| Engineering hours | 82 | **165** | 305 |
| The same in 8-hour days, one person | 10 | 21 | 38 |
| Elapsed at the present way of working | about 30 h | **about 54 h** | about 100 h |
| Working days, at about 9 to 10 elapsed hours a day | 3 to 4 | **6** | 11 |
| Android candidate, 90035 | 24 December | **26 December** | 31 December |
| Closed test submitted | 26 December | **28 December** | 4 January |
| Beta 4 qualified | 27 December | **30 December** | 6 January |
| Distributed and confirmed | 29 December | **2 January** | 12 January |
| Assumes | No product fault behind A1; CI green on the second run; stores answer in hours | Two or three CI rounds; one real playback fix; package faults of the usual kind | A deep playback fault; a second candidate (90036); a store review of a week |

The elapsed totals add tasks one after another; overlapping runs are the reserve, not deducted. Usage limits are allowed for only through the 9 to 10 hours a day. One long interruption moves every date by as much.

**Gate B6 is not Beta 4's.** The week of the packaged build on the developer's devices belongs to 1.0 ([D-94](stage-1/DECISIONS.md#decisions), confirmed again on 23 December), so it moves none of these dates.

### Milestones

| Milestone | State | Prevented by | Target |
| --- | --- | --- | --- |
| 1. Engineering complete | Close | A1, A2, two window faults, merge of the packages | **25 December** |
| 2. Qualification complete | Far | CI, 194 criteria still short of complete and not blocked, devices, VM sessions, 24 gates | **30 December** |
| 3. Packaging complete | Half | No kept or verified Beta 4 desktop file; installer, upgrade and uninstall untested; Flatpak review | **29 December** |
| 4. Website ready | Close | Owed checks; release content needs the published files | Design 23 December; content **31 December** |
| 5. Store submission ready | Not | 90035, internal update test, declaration and video, captures; Amazon's App Setup for a public release | Google **28 December**; Amazon test **29 December** |
| 6. Distribution complete | Not | All of the above, approvals, reviews | **2 January** |

### Critical path

```
push approved ─► G1 packages merged ─► G2 CI green ─┐
                 A1 Fire TV, A2 phone ──────────────┴─► Q1 regression ─► R1 candidate 90035
                                                                             │
      ┌──────────────────────────────────────────────────────────────────────┤
      ▼                                                                      ▼
 internal test ─► Q5 update from Beta 3 ─► closed test          Q4 devices · P1 P2 packages · Q2 VM
 (Google's first review)                                                     │
                                                                             ▼
                                             Q6 gates ─► merge, tag, R2 release ─► O2 feed ─► W2 website
```

- **D-87** does not block package builds. Signing the feed comes after publication.
- **AppImage and Flatpak** go on independently until the candidate. The Flatpak's review can hold back that one file, but a required format missing means the desktop release is not complete.
- **Desktop faults** block desktop qualification. They do not block the Android closed test in themselves (D-91), but gate B2 wants one green CI, and both share the code.
- **Device tests** block the store submission: A1 above all.
- **The website** is independent until release day.
- **Google's 14 days** do not hold back Beta 4's closed test. They hold back production, which is later than Beta 4.
- **Amazon's App Setup** blocks only a public listing.
- **At the same time:** C1, C2, C3, R4 and the VM sessions beside CI and device runs. **Not at the same time:** two Gradle builds.

## 12. The three measures

| Measure | Register levels | Criteria | Of 421 |
| --- | --- | --- | --- |
| Proven complete | 9, 10 | 218 | 52 % |
| Implemented, not verified | 8 (30), 7 (116), 6 (36) | 182 | 43 % |
| Open | 4 (13), 1 (2), 12 (6) | 21 | 5 % |

No figure is weighted. A criterion counts as complete only when the evidence it asks for exists. The morning's weighted figure (76 %) is withdrawn.

## 13. The five largest risks

1. **Playback pausing on the Fire TV.** Unknown cause, ordinary use, on a store platform.
2. **CI has not been green on Beta 4.** 39 commits and the package jobs are untried there.
3. **Nothing signed has been qualified.** Installing, upgrading and removing the final files is where late faults appear, and each Android fix costs a new number and a repeat.
4. **Twelve testers, twelve needed, little use.** One person leaving restarts the count, and low use may bring a second refusal.
5. **Results held in one place.** 22 December's results are not in the records, and 39 commits are on one computer.

## 14. What only the developer can do

1. Make Fire TV's qualification possible. **This is the first blocker** of gate C2.
2. Settled on 22 December: the push, and gate B6 (D-94).
3. Name a Google account and device outside the closed test; make the data-sync declaration; drag in the bundle.
4. Decide whether the Flatpak ships in Beta 4 as a file once its review is done, and do that review.
5. Confirm that Windows stays unsigned for Beta 4 (D-41).
6. Answer Amazon's account-creation question and the privacy questionnaire.
7. Listen on the three devices; look through the installer.
8. Sign the feed after publication; approve merge, tag, stores and website.

## 15. Order of work on resuming

1. Record 22 December's results (R4, first part); run the website's owed checks (W1).
2. Merge the packages (G1); push once allowed; let CI and the rehearsal run.
3. Meanwhile find the Fire TV's cause (A1), then the phone's two (A2).
4. The window faults and whatever CI brings, until one run is green (G2).
5. Beside the runs: C1, C3, and the package sessions in the VMs (P1, P2, P4, D1), then the installer opened for review.
6. Freeze; full regression (Q1); candidate 90035 (R1).
7. Internal test and update from Beta 3 (Q5); devices (Q4, A3); closed test, 28 December (S1); Amazon's test (S2).
8. Linux and Google TV sessions (Q2, Q3); the register and gates (C2, Q6).
9. Merge to `main`, tag, GitHub release (G3, R2); feed signature; website (W2); confirm every channel.

## 16. Not inspected

- Amazon's App Setup and Live App Testing pages today; Google Play beyond the account home and dashboard.
- The devices themselves, on purpose. Their state is from result files.
- The Ubuntu and Windows VMs (stopped).
- The rehearsal's packages: it keeps none.
- The website redesign was judged from its commits, its checks and its captures, not reviewed again line by line.
