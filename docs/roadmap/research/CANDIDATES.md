# Research candidates (unassigned)

Ideas kept **apart from committed release scope**. None has a release; each needs research and then the developer's decision before it is placed in a version. Nothing here is on the public roadmap as a promise. Each candidate's issue, where it has one, stays in the [tracker](../../BETA-BUG-TRACKER.md).

| Candidate | What exists today | What research must answer | Tracker | State |
| --- | --- | --- | --- | --- |
| **Controller remapping** | One default mapping for every controller family (B-039; [INPUT_MODEL.md](../../product/INPUT_MODEL.md), "Controller mapping"); keyboard shortcuts are a separate [V1.4](../releases/V1.4.md) candidate | Whether players need it once the default mapping has met testers; conflicts with text entry, playback, dialogs and remotes; hints that follow a remapped button; reset; accessibility | F-005 (Not Started, unassigned) | Research first. Previously suggested for V1.5; no longer placed |
| **Video-synchronised haptics** | Nothing; video haptics are a separate default, off ([CLAUDE.md](../../../CLAUDE.md), defaults) | Signal sources (audio energy, transients, haptic tracks, platform APIs), synchronisation, intensity ceilings and cooldowns, hardware detection, safety controls, a test plan | F-003 (Deferred by the developer, 2026-11-20) | Research first; not on the public roadmap until the developer has reviewed that research |
| **Whether controller rumble is worth keeping** | Controller rumble is implemented (F-002: felt on Windows with a physical controller; Linux tested against a faked kernel) and off until turned on (F-006, 2026-11-30) | Whether it adds enough to justify its code, settings and testing across platforms | F-002, F-006 | Research; keep as it is until decided |
| **Automatic intro detection** | Chapter-based skipping: chapters named intro, recap or credits give Skip buttons (`SkipSegment`); its audit is [RC 1 Part 2, section B](../releases/rc-1/PART-2.md#b-player-ux) | Detecting intros without chapters (audio fingerprints across a season, server markers such as Jellyfin's or Plex's intro data), cost, accuracy, local-first constraints | — | Research first; separate from the chapter-based skip refinement |
| **Server-assisted playback negotiation** | Jellyfin negotiation through `PlaybackInfo` (remux, audio conversion, video transcode as a last resort), read back from the server (DECISIONS.md, 2026-11-01); none for Plex; no Reflux transcoder | Plex's decision endpoint; finer per-stream choices; bandwidth and quality limits; how it is explained to the viewer | — | Research; [V1.2](../releases/V1.2.md) notes it |
| **A TV mini-player** | A mini-player on desktop, phones and tablets; none on television layouts ([NAVIGATION.md](../../product/NAVIGATION.md), "The mini-player") | Whether a TV layout benefits, and how it fits the remote's focus model | — | Unassigned (moved out of V1.5, 2026-12-04) |
| **Further source protocols and expansion ideas** | Folders, Jellyfin, Plex, SMB, WebDAV; Emby and DLNA are [V1.3](../releases/V1.3.md) | Which protocols users ask for (NFS, FTP/SFTP, cloud drives), and what each adds to qualification | — | Collected as they come |

## Rules

- A candidate moves into a release only by the developer's decision, recorded in [DECISIONS.md](../../decisions/DECISIONS.md) and in [ROADMAP.md](../../ROADMAP.md).
- Research written for a candidate goes in this folder, one file per candidate, linked from this table.
