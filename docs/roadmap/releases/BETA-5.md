# Beta 5: scope and criteria

**Planned, not started.** Nothing here is implemented. A release between Beta 4 and RC 1. No date. A workstream begins when the developer opens it; what Beta 4's testers report is weighed first and can change the order.

The faults are described in [BETA-BUG-TRACKER.md](../../BETA-BUG-TRACKER.md), the feature in [FEATURE-INVENTORY.md](../v1-completion/stage-1/FEATURE-INVENTORY.md#down-10-share-export-and-manage-several-downloads).

## Workstreams

Fixes and the feature are separate branches and separate commits. Fixes come first and can be released without the feature.

| Order | Workstream | Kind | Holds | Depends on |
| --- | --- | --- | --- | --- |
| 1 | Testers' reports from Beta 4 | Fixes | What they find, by severity | Beta 4's test |
| 2 | Playback on the television | Fix | B-251 | The physical Fire TV Stick, and a television whose sound output can be changed |
| 3 | The home network on Android | Fix | B-290: the permission asked for in Reflux | A decision on the target SDK; the notes for Google Play |
| 4 | Focus on the television | Fixes | B-288, B-289 | The physical Fire TV Stick |
| 5 | Small faults on Android | Fixes | B-283, B-284, B-285 | — |
| 6 | Downloads, first part | Feature | DOWN-10: share and export one copy | 3 is not needed; the store's download path stays as it is |
| 7 | Downloads, second part | Feature | DOWN-10: several at once, on every platform | 6 |
| 8 | Downloads: speed | Improvement | Measured first, then decided | — |
| 9 | Playback by touch | Improvement | Small points, to be listed by the developer | — |

Also owed since Beta 4: a 5 GB copy with the screen off (AC-DOWN-01-1), and the Fire TV cases not tried ([VERIFICATION.md](../../verification/VERIFICATION.md)).

## Fixes: done when

| Issue | Done when | Tested on |
| --- | --- | --- |
| B-251 | Dolby and DTS films start, jump and end 20 times of 20 without a pause nobody asked for; a change of the television's sound output during a film does not leave it paused; headphones pulled out still pause it | Fire TV Stick (physical), the Google TV emulator, a phone |
| B-288 | From a card at least 15 places along a row, Back returns to that card, 10 of 10, in three rows | Fire TV Stick, by remote; `RunTwoFindingsWalkOnDeviceTest` |
| B-289 | Remove puts the focus on Keep, 10 of 10 | Fire TV Stick, by remote |
| B-290 | On Android 17, Reflux says why and asks when a home address is added; allowed, the source is added without a restart; refused, it says how to allow it later. Shown from a new installation, from Beta 3, and **from 90036 and 90037 with the refusal still recorded** | A phone with Android 17 (physical), by the store's own update; Android 16 is not asked |
| B-283 | Reproduced and fixed, or 50 of 50 presses open the show | Nothing Phone (2a) |
| B-284 | Paused, a jump into a line and a change of track each show the right line within a second | Phone and tablet; `SubtitleSeekOnDeviceTest`, paused |
| B-285 | A file that is cut short is called incomplete; one that is gone is still called gone | Unit test, one phone |

## The feature: sharing, export and several at once

The criteria are AC-DOWN-10-1 to 10-12. What holds for all of them:

- **Where copies are kept does not change.** They stay in Reflux's own storage, and none is moved.
- **Android, one copy:** Play; Share, through a content address with a permission that ends; Export, to a place chosen in Android's own file picker (Storage Access Framework).
- **Several at once:** films and episodes are chosen together, with one action to share, export or delete, progress for the whole and a result for each file.
- **Windows and Linux:** show a copy in the file manager, and export to a chosen folder.
- **Television:** export and delete by remote, where the system has a picker; where it has none, the action is not offered.

Risks: a file system that refuses files over 4 GB; an application that cannot take what is shared; a drive pulled out during an export; Fire OS without a file picker. Each is looked at before the screens are designed.

## Gates

1. Every fix above meets its line, or is deferred by name by the developer.
2. The feature meets its criteria on each platform it is offered on, or is left out of the release there.
3. CI is green on the release commit at the first attempt, with a test for each fix that fails without it.
4. The regression pass: update from Beta 4 **from every build a store has published**, library and downloads kept; B-287's cases (Reflux left, Wi-Fi cut, opened again) with the signed build; playback, subtitles, search and profiles.
5. The signed build is updated through the stores on the phone, the tablet and the Fire TV Stick. A test build does not stand for it.
6. Known issues, patch notes and the website agree with the tracker.
