# Dependencies of Stage 2

What holds up what, and why. The complete list by record, checked by a script, is [DEPENDENCY-MAP.md](../stage-1/DEPENDENCY-MAP.md); this page explains the ones that shape the order.

## Inside the code

| First | Then | Why |
| --- | --- | --- |
| Backup and the Beta 3 library (UPD-09, QA-01) | Every migration | An older build refuses a newer library, so a copy is the only way back |
| Membership (LIB-01) | Pinned server libraries (SRC-01 to SRC-04), visibility by profile (PROF-02), monitoring (BG-01), new sources | A work that is in two libraries is kept in one only today |
| Classification (LIB-12) | Folders as pages (SRC-11) | Which page opens depends on what is in the folder |
| The source's date (LIB-11) | Recently Added (HOME-02), sorting by date (LIB-03, LIB-04), "new" in notifications (NOTIF-02) | Today all works of a scan have one time |
| The view model (LIB-07) | Sort, filter, pins, smart collections, the Downloads page, controls by form factor (UX-26) | Six users of one thing |
| The kept page model (HOME-07) | Films, Shows and source pages without a blank return | One mechanism, written for Home |
| One read for suggestions (SEARCH-01) | New suggestions and tolerance (SEARCH-02, SEARCH-04) | More features on the present reads would make the wait longer |
| Motion and components (UX-14, UX-16) | Details, phone pages, transitions, settings | Pages are built from finished parts |
| Transfers in the background (DOWN-01) and rules (DOWN-10) | Next episodes by themselves (DOWN-08) | Automation without limits costs people money |
| The identity of a work across sources (exists) | No duplicates in Home, search and notifications | Built on, not changed |
| The profile on every query (PROF-09) | Guests, visibility, personal rows, history of notifications | A leak is the worst fault this programme could bring in |
| Preferences (NOTIF-06) | Delivery on each system (BG-02 to BG-04) | Nothing is sent before the viewer agreed |
| The signed release file (UPD-01) | Notice, hand-over, the download page | All three read it |
| Measurement (PERF-01, PERF-04) | Improvement (PERF-02, PERF-05) | Otherwise nobody knows whether it helped |

## Not a dependency

- Home's new rows do not wait for collections; a collection as a row does.
- Details and Search do not wait for discovery beyond the library (SEARCH-05).
- The backup of the library does not wait for the update system.
- Playback depth waits for equipment, and for nothing in the library.

## Outside the code

| What | Holds up | Recommendation if it does not come |
| --- | --- | --- |
| The two Android devices connected | PERF-04, QA-05, the end of phases 1 to 5 | Work goes on with emulators; the results are called that, and the phase stays open on this point |
| Receiver, HDR display, 8BitDo, DualSense, Google TV device (D-38) | PLAY-01 to PLAY-03, LINUX-03, criteria 7 and 12 | The features are built with what can be tested, and the limit is recorded. Criteria 7 and 12 stay open for 1.0 |
| Emby's terms and a server, Plex's endpoints (D-31) | SRC-05, SRC-07 | The record goes back to the developer |
| A catalogue's terms (D-52) | SEARCH-05 | It is left out of Beta 4 by decision, not by silence |
| Signing for Windows (D-41) | WIN-02 | Updates on Windows keep the system's warning and explain it |
| Store declarations | DOWN-01, PLAY-04, SRC-10 | Prepared in Stage 2, handed in only on the developer's word |

## Decisions and the phase that waits for them

The table in [DECISIONS.md](../stage-1/DECISIONS.md#pending-decisions) has a column "Needed by". Each row has a recommendation. Work starts on it only if the developer has accepted it, or if it can be changed later without loss; which of the two applies is written in the record.
