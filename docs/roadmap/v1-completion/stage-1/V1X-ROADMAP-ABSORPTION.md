# Where every 1.1 to 1.5 item went

By the decision of 2026-12-13 ([D-01](DECISIONS.md#decisions)) the plans of 1.1 to 1.5 belong to 1.0 and are built in Beta 4 ([D-43](DECISIONS.md#decisions)). This table follows each item of each plan to its records. **Absorbed means planned for 1.0, not built.** Each record's criteria are `AC-<ID>-1` and onward in [ACCEPTANCE-CRITERIA.md](ACCEPTANCE-CRITERIA.md); its phase is in the [dependency map](DEPENDENCY-MAP.md#all-records-by-phase). The plans themselves stay unchanged below a note, as the record of what was intended.

Status is the record's, on the starting commit: V verified, R needs refinement, P partial, M missing, ? research required.

## 1.1: your library, your way

| Item in [RC1-REHEARSAL.md](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) | Was | Records | Status today | Note |
| --- | --- | --- | --- | --- |
| Multi-library membership and browsing (B-027) | P1 | LIB-01, LIB-02, SRC-01 to SRC-04 | P, P, M/R/P | Joined with the new requirement for pinned sources |
| Movies: sorting and filtering (B-038) | P1 | LIB-03, LIB-05, LIB-07, LIB-11 | M, P, M, R | "Date added" is the scan's time today |
| Shows: sorting and filtering (B-038) | P1 | LIB-04, LIB-06, LIB-07, LIB-11 | M, P, M, R | A show's values come from its episodes |
| Collections: browsing | P2 | LIB-08 | P | The engine exists |
| Collections: management | P2 | LIB-09, LIB-10 | P, P | |
| Home: varied, deterministic discovery rows (B-040) | P2 | HOME-01, HOME-02, HOME-05 | M, R, M | |
| Open: library entries on phones | — | SRC-01 | — | [D-22](DECISIONS.md#pending-decisions) |

## 1.2: playback depth

| Item in [RC1-REHEARSAL.md](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) | Was | Records | Status today | Note |
| --- | --- | --- | --- | --- |
| Audio passthrough | P1 | PLAY-01, PLAY-02, PLAY-14 | M, P, P | Needs a receiver |
| HDR output on the desktop | P2 | PLAY-03, PLAY-14 | ?, P | Windows may already do it; nobody has looked. Linux: not reachable with the present window |
| Background audio on Android | P1 | PLAY-04 | M | |
| Downloads in the background on Android | P1 | DOWN-01, NOTIF-03 | M, M | |
| Desktop media keys | P2 | PLAY-05 | P | |
| System media controls | P2 | PLAY-06 | P | |
| Multi-part media | P3 | PLAY-07 | P | Recognised, not joined |
| Disc structures | P3 | PLAY-08 | M | Local folders on the desktop only; needs another libmpv build |
| Subtitle styling | P3 | SUB-01 to SUB-04 | V, R, P, R | Mostly built in RC 1 Part 2 |
| Picture controls | P3 | PLAY-09 | M | |
| Research candidate: server-assisted negotiation | Unplaced | None | — | Stays a candidate in [CANDIDATES.md](../../research/CANDIDATES.md): it was never in 1.2's scope |

## 1.3: more sources, easier installs

| Item in [RC1-REHEARSAL.md](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) | Was | Records | Status today | Note |
| --- | --- | --- | --- | --- |
| Emby | P1 | SRC-05 | M | Terms first ([D-31](DECISIONS.md#pending-decisions)) |
| DLNA | P1 | SRC-06 | M | |
| Plex Home managed users | P2 | SRC-07 | M | Undocumented endpoints |
| Flatpak evaluation | P2 | LINUX-02 | V (the evaluation) | Done in RC 1 Part 8, not delivered |
| Desktop update notifications | P2 | UPD-01, UPD-02, UPD-04, UPD-07 | M, M, M, P | Widened by the new update requirement (UPD-03 to UPD-11) |
| Open with Reflux | P3 | SRC-08 | M | |
| Linux sign-ins without a Secret Service | P3 | LINUX-01 | P | B-174 first; then a security review |
| Casting, reassessed | P3 | SRC-09 | M | Reassessed: not recommended ([D-32](DECISIONS.md#pending-decisions)) |

## 1.4: personalisation and power-user customisation

| Item in [RC1-REHEARSAL.md](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) | Was | Records | Status today | Note |
| --- | --- | --- | --- | --- |
| Customisable Home sections | Candidate | HOME-03 | P | Hiding and ordering exist since RC 1 Part 2; the plan says they do not |
| Profile-specific Home layouts | Candidate | HOME-04 | R | The same |
| Library presentation | Candidate | PERS-01 | M | |
| Artwork preferences | Candidate | PERS-02 | P | |
| Customisable keyboard shortcuts | Candidate | PERS-03 | M | Controllers stay out (F-005) |
| Advanced playback preferences | Candidate | PERS-04 | P | |
| Configurable application behaviour | Candidate | PERS-05, PERS-06 | P, R | |

## 1.5: the household

| Item in [RC1-REHEARSAL.md](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) | Was | Records | Status today | Note |
| --- | --- | --- | --- | --- |
| Guest mode | Candidate | PROF-01 | M | Removed from 1.0 in November; back by D-06 |
| Per-profile source visibility | Candidate | PROF-02 | P | |
| Per-profile download visibility | Candidate | PROF-03 | P | Accounts already separate copies; shared sources do not |
| Profile-specific playback preferences | Candidate | PROF-04 | P | |
| Profile-specific interface preferences | Candidate | PROF-05 | P | |
| Profile-specific Home | Candidate | HOME-04 | R | One feature with 1.4's |
| Better profile switching | Candidate | PROF-06 | R | |
| PIN and privacy | Candidate | PROF-07, PROF-09 | R, R | |
| Parental controls research | Research | PROF-08 | ? | The research is done; building is [D-35](DECISIONS.md#pending-decisions) |
| Shared-device experience | Candidate | PROF-10 | P | |

## What was not absorbed

| Item | Where it stays | Reason |
| --- | --- | --- |
| Controller remapping (F-005), video haptics (F-003), intro detection, a television mini-player, server-assisted negotiation, further protocols | [CANDIDATES.md](../../research/CANDIDATES.md) | Never placed in 1.1 to 1.5 |
| Themes, sync between devices, Vega OS, AI recommendations | [V2.0.md](../../releases/V2.0.md) | Placed in 2.0 |
| A transcoder of Reflux's own, Snap, AppImage, an apt repository | Out of scope | Out of scope in the plans themselves |

The tables hold 43 rows: 41 scope items, each with at least one record, one question left open by 1.1's plan and one research candidate that 1.2's plan only mentioned.
