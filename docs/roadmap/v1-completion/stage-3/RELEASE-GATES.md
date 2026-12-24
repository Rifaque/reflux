# Release gates of Beta 4

What must hold before `0.9.0-beta.4` is given to testers. **These are Beta 4's own gates.** Those of `1.0.0-rc.1` and `1.0.0` are separate, stricter, and not opened by passing these.

They are Stage 1's proposal, made from the developer's requirements and the project's rules, and become binding when the developer opens Stage 2 or changes them before that. On 2026-12-13 none of them has been examined. The boxes are filled in Stage 3 with a link to the evidence.

## A. Features

| Gate | Evidence |
| --- | --- |
| A1. Every record of the [inventory](../stage-1/FEATURE-INVENTORY.md) is finished by [Stage 2's rule](../stage-2/COMPLETION-CRITERIA.md#a-feature), or has a disposition by the developer in the decision log | The inventory's statuses; the log |
| A2. No pending decision is left that concerns something in the build | [DECISIONS.md](../stage-1/DECISIONS.md) |
| A3. Nothing unfinished can be reached in the interface | A walk of every page |
| A4. What could not be proven (equipment) is named in the known issues and, where it concerns a capability, in the product | BETA-NOTES.md |

## B. Stability

| Gate | Evidence |
| --- | --- |
| B1. No open blocker and no open critical issue | The tracker |
| B2. The whole CI passes on the commit of the build, with no test skipped that the [strategy](TEST-STRATEGY.md) requires | The run's link |
| B3. A Beta 3 library updates on every platform with nothing lost; an interrupted migration and the way back from the backup are tested | QA-01, UPD-09 |
| B4. The isolation test covers every query; the security and privacy review has no open finding of high severity | SEC-05 |
| B5. No step of PERF-01 and PERF-04 is slower than before Stage 2, and the targets of D-39 are met or their miss is accepted | VERIFICATION.md |
| B6. **Not a gate of Beta 4: 1.0's** ([D-94](../stage-1/DECISIONS.md#decisions)). The packaged build ran for a week on the developer's phone, tablet, television and computer without a new critical fault | The developer's record, before `1.0.0` |

## C. Platforms

| Gate | Evidence |
| --- | --- |
| C1. The [physical Android matrix](PLATFORM-QUALIFICATION.md#the-physical-android-matrix) is complete on the Nothing Phone (2a) and the Xiaomi Pad 7 | Sessions by date |
| C2. Fire TV qualification: PASS, with the signed candidate ([D-95, D-96](../stage-1/DECISIONS.md#decisions)); the physical stick before 1.0. **Now: tested on 2026-12-24, with two failures** | The same |
| C3. Windows: complete on a physical computer, and installation in a clean VM | The same |
| C4. Linux: complete in the Ubuntu VM, each package in its own system | The same, called VM |
| C5. Google TV: complete on the emulator, called that | The same |
| C6. Every gap is listed and accepted by the developer | The decision log |

## D. Publication

| Gate | Evidence |
| --- | --- |
| D1. Version `0.9.0-beta.4`, changelog, notes for testers and known issues are right | The release check |
| D2. The candidate run on `beta-4`, of every platform (an Android-only one does not pass this gate), is signed and verified; its checksums are recorded | The run; the published record's form |
| D3. Versions and numbers are above Beta 3's on every platform | UPD-12 |
| D4. Licences and notices match what is inside | `legal/` |
| D5. The stores' forms match the build: data safety, foreground service, permissions | Checked by the developer in the consoles |
| D6. The website that describes Beta 4 is ready and is deployed only together with it | WEB-13 |
| D7. The way back is written: how to stop the distribution, and what testers do | RELEASE.md |
| D8. **The developer approves the publication.** Merge to `main`, tag, stores and website are separate steps, each with its own word | The decision log |

## Where each gate stands (2026-12-23)

A gate is **closed** only on the final build. **Ready** has all of its evidence and only waits for that build. **Open** says what is missing.

| Gate | State | Missing |
| --- | --- | --- |
| A1 | Open | 8 criteria in scope that are partial, not started or not adequately tested, all of them about Android, Fire TV, the deployed site or this qualification itself. Of the 6 blocked ones, the two about Windows signing are accepted (D-101), and the four about HDR output and passthrough need equipment and are in the known issues |
| A2 | Ready | — |
| A3 | Ready | The walk of every page, on the candidate |
| A4 | Ready | — |
| B1 | Ready, with an accepted risk | B-251 is open and unexplained; the developer accepts it for the closed test ([D-97](../stage-1/DECISIONS.md#decisions)) |
| B2 | **Closed** for `36d845f6`, the candidate's commit: [run 51215397693](https://github.com/Rifaque/reflux/actions/runs/51215397693), 27 of 27. Another commit opens it again | — |
| B3 | Open | Android: done through Google Play on the Pad 7 (23 December) and the phone (24 December). Fire TV: done through the Appstore, to 90036 (24 December). The updates to 90036 and 90037 through Google Play are done on both (24 December). Windows and Linux are done with the candidate (VMs) |
| B4 | Ready | — |
| B5 | Ready, accepted | No start is slower than Beta 3's. D-39's target is met with the files in the cache, and missed in the VM right after a restart, by Beta 3 too; the cause is named, and the developer accepts it or not |
| B6 | Not Beta 4's | — |
| C1 | Open | Done with test builds of the candidate's commit ([results](../../../verification/VERIFICATION.md#the-phone-and-the-pad-7-physical-2026-12-23)). The signed build was then put over Beta 3 by Google Play on both. Missing: what those tables mark FAIL, PARTIAL or NOT TESTED; and B-290 on Android 17, which 90037 does not lift after 90035 or 90036. B-287 is closed with the signed builds (25 December) |
| C2 | Accepted (D-103) | The signed 90036 on a physical Fire TV Stick ([results](../../../verification/VERIFICATION.md#the-signed-build-on-the-fire-tv-from-the-appstore-physical-2026-12-24)): PASS but for B-288 and B-289, both about focus. Both are accepted for Beta 4 and go to Beta 5; what was not tested is in the results. B-251 stays open |
| C3 | Accepted | The candidate's setup in the clean VM stands for it (D-101). It was not installed on a physical Windows computer |
| C4 | Ready | Repeated with the candidate's packages |
| C5 | Ready | The candidate installs, updates and plays (emulator). The rest of the matrix's rows are the debug build's |
| C6 | Accepted | The gaps in [the matrix](PLATFORM-QUALIFICATION.md#results-so-far-2026-12-23), accepted by the developer (D-101) |
| D1 | Ready | — |
| D2 | **Closed** for `36d845f6`: [run 51218941057](https://github.com/Rifaque/reflux/actions/runs/51218941057), every platform, signed, verified, with its checksums in VERIFICATION.md | — |
| D3 | Ready | 90035 is above every number used |
| D4 | **Closed** for `36d845f6`: the licence, the notices and the third-party texts are in the Windows zip and in all six Linux packages | — |
| D5 | Open | Read in the consoles on 25 December: Google Play, closed testing, 90037 active; Amazon, Live App Test 1, 90036 in progress. Production on Google Play is not open: 12 testers, 12 of 14 days; it is asked for after Beta 4 has been tested |
| D6 | Open | The website is ready, and was built and checked with the candidate's manifest as Beta 4's record; deployed with the GitHub release on 24 December, and every address answers. Home lay under a dark frame until 25 December ([what it was](../../../verification/VERIFICATION.md#the-website-with-home-uncovered-2026-12-25)) |
| D7 | Ready | — |
| D8 | Given on 2026-12-23, on the condition that the gates are met | — |

**The Windows and Linux packages** are published on the developer's word of 2026-12-24 (D-101, D-102), with the gates that concern them met or accepted: B2, B5, C3, C4, C6, D1 to D4, D7. What stays open above (B3 and C2 for Fire TV, C1, D5) concerns Android and Fire TV, which are given out by their stores and are followed on their own.

## The seventeen criteria of 1.0

They stay as written in [V1.0.md](../../releases/V1.0.md#criteria). Beta 4 is measured against each; two cannot be fulfilled with the equipment there is.

| # | Criterion | In Beta 4 | Gate of Beta 4? |
| --- | --- | --- | --- |
| 1 | Core experience | Holds as a whole: LIB-12, LIB-11 | Yes |
| 2 | Playback | Holds; "why" is extended by PLAY-14 | Yes |
| 3 | Reliability | Holds, with every migration and offline state | Yes |
| 4 | Integration (Watch Next) | Holds; emulator for Google TV | Yes, as far as a physical Google TV is not needed |
| 5 | Offline | Holds, extended by DOWN-01 to DOWN-12 | Yes |
| 6 | Sources and security | Holds for the five present kinds and for each new one that ships | Yes |
| 7 | Input | Physical evidence for all but a PlayStation controller and the Google TV remote | In part; **open for 1.0** |
| 8 | Playback quality | Holds; HDR and passthrough as observed, or stated as unproven | Yes |
| 9 | Accessibility | Holds: UX-20, UX-21 | Yes |
| 10 | Legal and privacy | Holds, with the new dependencies and requests | Yes |
| 11 | Updates | The upgrade from Beta 3 on every platform | Yes |
| 12 | Verified for real | All but the physical Google TV and a PlayStation controller | In part; **open for 1.0** |
| 13 | Out of the box | Holds: nothing new has to be switched on for the old functions | Yes |
| 14 | Profiles | Holds for every new query | Yes |
| 15 | Installation | Holds for every published format | Yes |
| 16 | Support | The website’s help covers what Beta 4 changes; the final state belongs to 1.0 | In part |
| 17 | Platform decisions | G-WIN decided (D-41). The stores’ reviews of 1.0 come later | In part |

## After Beta 4

Passing these gates allows one thing: giving Beta 4 to testers. The release candidates begin when the developer opens their programme. It has to bring a freeze of the scope, its own qualification on all platforms, the whole regression, a review of security and speed, installation and upgrade, the readiness of stores and distribution, a rule for faults from candidate to candidate, and the gates of publication ([outline](../../../history/RC1-REHEARSAL.md#after-beta-4)). January was named as possible; there is no commitment to a date.
