# Run 3: where to start

**Read this first** when you begin Run 3. It is short; it points at what to read next.

## Reflux, in one paragraph

Reflux is a media player for one's own films and shows (Jellyfin, Plex, folders and network shares) on Windows, Linux, Android phones and tablets, Android TV and Fire TV. It is a Kotlin Multiplatform project with a Compose interface. libmpv plays on the desktop and Media3 on Android, and the library is in SQLDelight. Its rules for every contributor are in [AGENTS.md](../../../../AGENTS.md) and [CLAUDE.md](../../../../CLAUDE.md): read them before anything else.

## Where things stand (2026-12-16)

- **Published:** `0.9.0-beta.3` (tag `v0.9.0-beta.3`). The source declares `0.9.0-beta.4`, not published.
- **Branch:** `feat/beta-4-foundations`, from `beta-4`. Nothing is pushed or merged into `beta-4` or `main`.
- **Run 1** (Phases 0 to 2): closed, [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md).
- **Run 2** (Phases 3 and 4): closed, [RUN-2-CLOSURE.md](RUN-2-CLOSURE.md). 84 of 132 criteria met; what is partly met, open and owed is listed there.
- **Run 3** (Phases 5 to 8 and what Run 2 handed on): researched, not started.

## Read, in this order

1. [RUN-3-RESEARCH.md](RUN-3-RESEARCH.md): scope, how the code works today, and the decisions owed.
2. [RUN-3-IMPLEMENTATION-PLAN.md](RUN-3-IMPLEMENTATION-PLAN.md): the workstreams, their files, order and tests.
3. The map of the workstream you start, under [run-3/](run-3/).
4. [RUN-2-CLOSURE.md](RUN-2-CLOSURE.md), section F, and [OVERNIGHT-EXECUTION-STATE.md](OVERNIGHT-EXECUTION-STATE.md).
5. The records you touch, in [FEATURE-INVENTORY.md](../stage-1/FEATURE-INVENTORY.md), and the issues, in [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md).

## Then

1. Check the branch, HEAD, `git status` and `git worktree list`. Change nothing you did not make.
2. Check that the map's files and symbols still match HEAD; line numbers drift.
3. Begin with **P1** (Back, Escape and fullscreen), or another workstream the developer names. P1 waits for no decision.

## Decided, and not to be reopened

- Movies | TV Shows | Collections as one selector at the head of the library pages; Collections in no sidebar, rail or pin row (B-214).
- Recently Added keeps each title's own date added (D-57).
- Haptics, rumble, video haptics and statistics are off until turned on (CLAUDE.md).
- The Run 2 fixes B-209 to B-214 were checked on the physical Fire TV. Do not reopen them without a regression.

## Under consideration, not decided

Do not build these as if they were decided; read the research and ask.

- **Volume as the system's master volume.** On Windows and Linux, Reflux's volume would set and follow the operating system's master volume instead of its own. The developer wants this direction, but how (an opt-in setting, the default) is open. Android and Fire TV keep the system's own media volume. An application cannot set a television's volume over HDMI. [SYSTEM-VOLUME.md](run-3/SYSTEM-VOLUME.md).
- **A vertical volume slider at the player's right:** under consideration only. The recommendation is to build PLAY-16's indicator first and decide afterwards.
- **The sidebar:** a tester finds that it floats over the page. An integrated layout is being considered (three directions; hybrid C recommended), with no design approved. [SIDEBAR.md](run-3/SIDEBAR.md).
- **HOME-12's subtitles** against AC-HOME-05-1; profiles with a stored default Home order.

## Not verified, so never claimed

- B-203 (menu sounds while moving fast): fixed in code, not yet listened to on the Fire TV.
- The Xiaomi Pad 7's layouts: its debug build has a PIN on Main. Never guess, change or remove it; the developer gives it for a run.
- B-209, B-211 and B-212 on the phone and the tablet.
- HOME-11-1's 1.5 s: not met (3.9 to 4.2 s on the phone).
- A 5 GB download on both Android devices; CI; a signed candidate; an installed Beta 3 updated on Windows and Android.

## Never

- Push, merge into `beta-4` or `main`, tag, publish, or change a store console, without the developer's approval of that action.
- Rewrite history, or touch `wip/*` branches, the history bundle or `clean_history.py`.
- Write a device serial, a network address, a password, a token or a key into a file.
- Drive the desktop or a device while it is in use: check what is in front first, in its own step.
- Call an emulator, VM or container result physical.
