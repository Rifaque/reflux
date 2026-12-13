# RC 1, Part 9: Final Release Readiness, Documentation Consolidation & Publication

> **Moved, 2026-12-13.** Part 9 does not follow Part 8 directly any more: [Beta 4](../../../v1-completion/README.md) comes first. This outline is kept for the later release-candidate programme ([After Beta 4](../README.md#after-beta-4)). Not started.

**Status: Planned. Not started.** Added by the developer's decision of 2026-12-11 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)). Part 9 starts only after [Part 8](../part-8/PART-8.md) is closed and the developer says so. It is the **authoritative release milestone**: this document is the release specification's outline, and Part 9 fills it in. Nothing here is done; nothing in it authorises a release.

## Why Part 9 does not reuse Part 7's assessment

[Part 7](../part-7/PART-7-CLOSEOUT.md) ended in a CONDITIONAL GO for a candidate of `77f4aac`. That verdict is **historical**: its conditions were not met, and the scope it judged (no RPM, Arch or immutable-distribution support) is not the scope to be released. Part 9 starts from Part 7's evidence and procedures, repeats what the changes invalidate, and reaches its own verdict.

**The Part 7 candidate and the old handoff are not release material.** Run `48641121371` and its files (kept until 2026-12-24T20:47:54Z, then gone) are not promoted, tagged or reused unless Part 9 shows by evidence that nothing they contain has changed, and the developer approves. [PHASE-5-HANDOFF.md](../part-7/PHASE-5-HANDOFF.md) is superseded for execution.

## Versioning

- The stable release is **`1.0.0`**. Release candidates are `1.0.0-rc.N`, never `0.9.0-rc.N` (DECISIONS.md, 2026-12-09); betas keep `0.9.0-beta.x` ([VERSIONING.md](../../../../release/VERSIONING.md)). Those decisions stand unless the developer changes them.
- **Part 9 decides what the next candidate is called.** It does not assume `1.0.0-rc.1`. It reads the actual state: that `rc-1` carries `reflux.version=1.0.0-rc.1` and its promotion commit `1b7d871`; that `v1.0.0-rc.1` was never tagged and nothing named RC 1 was ever published (so the name is unused); that source and packaging will have changed since `77f4aac`; and what a published candidate's immutability rule means ([Part 5, "After RC 1"](../part-5/README.md#after-rc-1-the-release-decision): a published candidate is never replaced). It then records which of these is right and why: reuse `1.0.0-rc.1` for the new candidate because nothing was published under it, move to `1.0.0-rc.2`, or something else. The Android versionCode (1000061 for `rc.1`, a function of the version) and the Windows and Debian versions follow from that decision, and no number is changed to get around a problem.
- Beta 3's records stay as they are.

## Responsibilities (in order)

| # | Work | Output |
| --- | --- | --- |
| 1 | **Consolidate the documentation after Parts 7 and 8**: one authoritative document per topic, indexes linking to it, no duplicate sources of truth | A consolidated roadmap, RC 1 plan and release documents |
| 2 | **Audit** the roadmap, tracker, decisions, changelog, release notes, workflows and installer documentation | An audit record |
| 3 | **Audit version references and release metadata** (`reflux.version`, derived versions, changelog heading, store metadata, website, documentation) | A version audit on the frozen source |
| 4 | **Reassess every open bug and every previously accepted limitation** against the tracker and the new scope: B-161, B-165, B-169, B-061 and the Part 6 and 7 limitations among them | A disposition for each, with evidence; nothing carried silently |
| 5 | **Reassess Part 7's evidence** and list what must be repeated and what stands | A "repeat or keep" table |
| 6 | **Qualify the final Linux support matrix** from Part 8 (every claim it makes, on its environment) | The matrix, signed off |
| 7 | **Requalify Windows and Android artifacts** (installer, zip, AAB, APK), including the physical upgrade from Beta 3 on the developer's devices | Results by environment |
| 8 | **Requalify Amazon Fire TV** if it is in the release: the physical stick, fresh captures, acceptance | Results, captures |
| 9 | **Reassess Google Play:** production access, Open testing availability, the intended Open testing route (not Production) | The console's actual state |
| 10 | **Build a fresh candidate** from the final approved source, one commit, `candidate: true` on `rc-1` on the developer's word | A run and its artifacts |
| 11 | **Verify every artifact:** checksums, signatures, attestations, provenance, package metadata, smoke tests, including each Part 8 package | An evidence folder like Part 7's |
| 12 | **A new distribution-readiness assessment:** GitHub, Google Play, Amazon, the website | Channel records |
| 13 | **A fresh risk register and go/no-go recommendation** (GO, CONDITIONAL GO or NO-GO), from Part 9's own evidence | The readiness report |
| 14 | **The developer's explicit approval** | A recorded decision |
| 15 | **Publication, through separately authorised steps**, each with its own word and a check afterwards | The execution record |

## Release specification (outline for Part 9 to complete)

The authoritative record of the release, written in Part 9 and frozen with the candidate:

1. Release identity: version, tag, source commit, branch, channel, what it is called and why.
2. Scope: platforms, distributions and formats included; what is explicitly out.
3. Artifacts: names, sizes, SHA-256, signing, attestation, which channel takes which file.
4. Support matrix: every distribution and platform, with its status and evidence kind.
5. Known issues and accepted limitations, each with the developer's acceptance.
6. Qualification summary: what ran, where, with what result, from which part.
7. Channel plans: GitHub, Google Play (Open testing), Amazon (the chosen route), the website, any package repository.
8. Execution order, with the approval each step needs and the check after it.
9. Rollback and "what if" rules (a published candidate is never moved or rebuilt).
10. Records to update at closeout.

## Rules

1. Nothing is tagged, released, uploaded, submitted, deployed, merged to `main` or announced before the developer's explicit word for that action, and an approval for one action is not approval for the next.
2. The old candidate's go/no-go, handoff and expiry date are not inputs to any decision; its evidence is.
3. The fix-only freeze and the evidence rules of Parts 5 to 8 continue ([RC 1 plan](../README.md#scope-lifecycle-and-the-fix-only-freeze)); the trigger map ([RELEASE-TRIGGER-MAP.md](../part-7/RELEASE-TRIGGER-MAP.md)) stays an accurate description of the automation but is **subordinate** to this part's release specification for any operation.
4. A published release is the end of this part only if the developer closes it; further parts are added only by the developer's decision, and the plan is not capped at Part 9.

## Handed over by Part 8.10 (2026-12-12)

Linux sign-ins in the keyring (B-171, B-172) are fixed from `ead7b52` on; [its closeout](../part-8/phase-10/CLOSEOUT.md#handoff-to-part-9) lists what Part 9 takes over: a candidate built from that commit or later, what the release notes and the support matrix have to say, B-174's priority, and the desktops not run.

## Open decisions

| Decision | Where |
| --- | --- |
| The candidate's version and name | [Versioning](#versioning) |
| The Amazon route; whether Fire TV is in the release | Responsibilities 8 and 12 |
| The Google Play track once production access is decided | Responsibility 9 |
| The website's design and video direction (open since Part 5) | Responsibility 12 |
| The DualSense gap; G-WIN's route | [RC 1 plan](../README.md#g-win) |
| After the release: Path A or B | [Part 5](../part-5/README.md#after-rc-1-the-release-decision) |

## Related

[Part 7 closeout](../part-7/PART-7-CLOSEOUT.md) · [Part 7 go/no-go (historical)](../part-7/PHASE-4-RESULTS.md) · [Part 7 handoff (superseded)](../part-7/PHASE-5-HANDOFF.md) · [Part 7 evidence](../../../../verification/rc-1-part-7-release/README.md) · [Part 8](../part-8/PART-8.md) · [RELEASE.md](../../../../release/RELEASE.md) · [VERSIONING.md](../../../../release/VERSIONING.md)
