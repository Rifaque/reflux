# Capture plan, 0.9.0-beta.6

**Build:** debug, from `8f9d2e3b2` with `-Preflux.trakt.clientId=` (empty), so nothing comes from an online catalogue.

**Library:** six films on a throwaway Jellyfin 10.10.7 in a container, reached only from the development machine. Descriptions come from files beside the films. What plays is the film's own artwork as a still picture. Four films were set to a place in the middle; the places were set again between devices.

**Connection:** by the app's own instrumented helper, with a password made for the run. It was removed from each device after use.

| Target | Device | Captures |
| --- | --- | --- |
| Phone | Emulator, Android 16, 1080 × 2400 at 420 dpi | `phone-*` (9) |
| 10-inch tablet | Emulator, Android 16, 2560 × 1600 at 320 dpi | `tablet10-*` (6) |
| 7-inch tablet | The same emulator at 1920 × 1200, 320 dpi | `tablet7-*` (6) |
| Android TV | Emulator with Google TV, 1920 × 1080 | `tv-*` (7) |
| Fire TV | **Physical stick**, 1920 × 1080 | `firetv-*` (7) |

Pages were reached by touch, and on both TVs with the D-pad and Menu only. On the Fire TV the demo app stood beside the other builds under its own name, its films had no sound, and it was removed afterwards. The other builds and their data were not touched.

**Found on the way:** on a small tablet on its side the last entry of the navigation is cut by the screen's edge ([B-390](../../docs/BETA-BUG-TRACKER.md#b-390)). The 7-inch pictures begin to the right of the navigation.

**Left out:** device names and addresses (`captures.json` says "withheld").
