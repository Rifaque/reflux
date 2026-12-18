# Beta 4 UI and UX requirements map (D-83, D-84)

The developer's Beta 4 completion brief of 2026-12-19 added navigation, interaction and website requirements to Beta 4. This
maps each to what existed, what was built, where, and how it is verified. Status words follow AGENTS.md: *implemented*,
*tested (automated)*, *device check owed*.

## Navigation and information architecture (D-83)

| Requirement | What existed (2026-12-19) | Built | Files | Verified by | Status |
| --- | --- | --- | --- | --- | --- |
| Pin a whole source, or one of its libraries | SRC-01 / SRC-12: sources, libraries and folders, at most six, per profile, in Sources | Kept | `library/Pins.kt` | `PinsAndFoldersTest`, `PinsUiTest` | Tested (automated) |
| Pins in the navigation, identifiable with labels hidden | Pins drawn with their kind's icon | Each pin can carry one of twelve marks; drawn everywhere a pin is (rail, sidebar, shrunk sidebar, TV rail, phone bar, phone row, Sources) | `library/Pins.kt` (`PinIcon`, fifth stored field), `components/PinMarks.kt`, `state/PinModels.kt` (`pinIcon`) | `NavigationChoicesTest`, `PinsUiTest.theNavigationPageGivesAPinItsMarkHidesItAndShowsCollections` | Tested (automated); look on devices owed |
| Reorder, remove, visibility | Reorder and unpin in Sources | Hide from the navigation without unpinning; a Navigation page with mark, order, visibility, unpin | `screens/NavigationLayoutScreen.kt`, `state/AppState.kt` (`setPinIcon`, `setPinHidden`, `navigationDestinations`) | same | Tested (automated) |
| Phone: Home, Movies, Shows, Search + one configurable place | Four, pins in a row on Movies | A fifth place: a pin (first shown by default), Collections, or none; the phone's landscape rail follows | `library/NavigationChoices.kt`, `RefluxApp.kt` (bar, compact rail), `screens/BrowseScreen.kt` (`PinsRow`: the rest) | `NavigationChoicesTest`, `PinsUiTest.aPhonesBarHoldsTheFifthPlaceTheProfileChoosesOrNone`; render `navigation-phone-bar-five` | Tested (automated); phone walk owed |
| Profile access without a bar slot | Top-right profile entry on a phone | Kept; with several profiles the viewer's mark fills the circle (36 dp in 44 dp) | `RefluxApp.kt` (`ProfileButton`) | `HandheldLayoutTest` renders | Implemented; look on the phone owed |
| Tablet and desktop: multiple pins, consistent with focus | Pins in rail and sidebar | Hidden pins left out; Collections after the pins where shown; bumpers and Up/Down follow the drawn list | `RefluxApp.kt`, `AppState.step` | `NavigationTest` (14), `PinsUiTest` | Tested (automated) |
| Remove Movies / Shows / Collections selector | B-214's selector at the head of Movies, TV Shows and Collections | Removed; headings restored (B-218 answered) | `BrowseScreen.kt`, `CollectionsScreen.kt` | `NavigationTest`, `ScreensTest` | Tested (automated); Fire TV look owed |
| Collections not a universal destination; keep data | Destination drawn as selector tab | In the navigation only once the profile has collections or turns it on; reachable from Home rows, details, Navigation page. No data changed | `NavigationChoices.kt`, `Navigator.kt`, `state/Collections.kt` | `NavigationChoicesTest.collectionsIsInTheNavigation...`, `NavigationTest.aRemoteReachesCollectionsInTheRailOnceTheProfileHasSome` | Tested (automated) |
| Migration | Pins stored `v1;kind|source|place|name` | No migration needed: a fifth optional field, written only when set; Beta 3 reads the same pins | `Pins.kt` | `NavigationChoicesTest.aPinWithNothingChosen...`, `...Beta3ReadsTheRestAsItWas` | Tested (automated) |

The information architecture: **sources** (where media comes from), **libraries and folders** (their parts), **pinned places**
(a profile's shortcuts to either, in its navigation), **collections** (a profile's own lists and the series Reflux found,
an optional destination). Recorded in `docs/product/NAVIGATION.md`.

## Motion and interaction (D-84)

| Requirement | What existed | Workstream | Status |
| --- | --- | --- | --- |
| Page and sidebar transitions with direction, scale, easing | F-008 page relations: along / deeper / back, `pageTransition`, travelling selection mark | Kept; pins and Collections take their place in the order (`RefluxApp.place`) | Implemented, covered by `PageMotionTest` |
| Skeleton to content handoff | `LoadingPosters`, `TitlePlaceholder` | `feat/b4-motion` | See its report, below |
| Origin-aware menus | Popups and sheets without a trigger origin | `feat/b4-motion` | See its report |
| Search expansion (phone first) | Search field on its page | `feat/b4-motion` | See its report |
| Checkmark drawing | Static `Icon.CHECK` | `feat/b4-motion` | See its report |
| Micro-interactions, disabled reasons | `Pressable` press scale, focus ring and glow (B-219) | `feat/b4-motion` | See its report |
| Loading without flicker | Mixed | `feat/b4-motion` | See its report |
| Empty states teach the next step | UX-19: every library, Downloads, Sources, search, collections and identify state names why and the next action | Audited 2026-12-19: no gap found; the new Navigation page's empty state leads to Sources | Done (audit) |
| Disabled controls say why | Disabled while their own operation runs (with progress), or at a list's end | Audited 2026-12-19: no unexplained case found; component support for a reason from `feat/b4-motion` | Audit done |
| Visible acknowledgement within 400 ms | Press feedback 90 ms (`Motion.press`), selection 260 ms | Kept; checked by the motion workstream | See its report |

## Website (D-84)

`feat/b4-website`: see [WEBSITE-OVERHAUL.md](WEBSITE-OVERHAUL.md) for each AC-WEB criterion.
