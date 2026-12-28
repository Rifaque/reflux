# Motion and transitions (F-008)

The audit of every change on screen, what each is now, and how it is tested. The vocabulary's kinds and the brand's motion are in [DESIGN.md](DESIGN.md), "Motion language"; the values are in `design/.../Motion.kt`. Authorised: DECISIONS.md, 2026-11-30. **Nobody has judged it by eye on a device yet.** "Tested by" names what would fail if the way through broke; the motion itself is followed frame by frame only where it says so.

## The language

What one thing is to the one it replaces is what its motion says. Six relations of pages (`PageRelation`), and they run both ways:

| Relation | When | Motion | Television |
| --- | --- | --- | --- |
| Deeper | A page opened from this one | It comes up from 97 % and fades in; the one before passes the viewer (to 101.5 %) and is gone in 120 ms | From 98.8 % |
| Back | Out of it | The same, undone | The same |
| Onward, backward | Along the navigation's own list (Home, Movies, Shows, Search; Downloads, Sources, Settings, Profiles) | 28 dp the way that list runs (down beside a sidebar or rail, sideways over a phone's bar), with a fade | In place |
| Across | Between the two lists, or between two pages of one depth | One is gone, then the other is there (fade through, 60 ms between) | The same |
| Arrival | Home, or Sources, at the end of a way in (a server connected, a source added; turning back from it is Back) | It settles from 104 %, 420 ms | From 101.6 % |

Families: **focus** 140 ms; **leaving** 120 ms; **rail** 180 to 220 ms; **panel** 260 in, 200 out; **page** 320 (television 240); **arrival and poster** 420, the longest there is. Curves: standard for what moves in place, emphasized for what arrives, exit for what goes.

Rules: an input is answered at once and never waits for motion; a new one takes over from the one under way; layout and focus are where they will be from the first frame, and motion is drawn, not laid out. The sidebar is the exception (B-360): the page beside it begins at the sidebar's edge and ends at the window's in every frame, by one value read while measuring (`LocalBesideSidebar`, `startsAt`), and what it composes for its width is chosen once, for the last one (`SettledRoom`). A grid whose columns change draws each card between its two places by the same value (`GridReflow`). What belongs to the window, a controller's hints for one, does not move; nothing slides across a television; with motion reduced there is none (2026-12-01: one of no length was still drawn once where it began, a page 28 dp from its place; the keyboard's panel and a key's press moved too).

## Changes in place (UX-02 to UX-10)

Things that change where they are, from `components/Changes.kt` and the values in `Motion.kt`. What a screen reader hears is the new state at once; only the drawing takes its time, and a change on the way to another is taken over from where it is.

| What | Motion | Value |
| --- | --- | --- |
| A button held down | Dimmed and drawn at 0.97 of its size; layout and focus never see the size (D-40, `Motion.PRESS`). Not on a television and not with motion reduced; cards only dim | 90 ms |
| An icon swapped for another (`IconSwap`) | The old one leaves as the new one arrives from 0.97, in one place. A heart that fills goes to 1.16 and settles on a spring | 160 ms |
| A switch's thumb, a key arriving | A spring (`Motion.settle`) | |
| A value stepping (`StepValue`) | Up comes from below, down from above, half its height, faded and from 0.97; steps that follow take over from one another | 160 ms |
| A part of a page opening (`Disclosure`) | Its height is measured once and uncovered, so what is below moves with it; its chevron turns over. Closing around focus gives focus to the heading first | 220 ms |
| A field's refused entry (`TextInput`) | The field shakes, at most three swings (8 dp; 4 dp on a television), and takes focus again. With motion reduced it does not move | 320 ms |
| A row or a page pulled past its end | On Android the system's own effect. On a desktop's touch screen (`DragOverscroll`) it gives at most half as far as the finger moves, less the further it goes and never more than 18 % of its length, and springs back (`Motion.follow`). A wheel, keys and a remote simply stop. Off with motion reduced | |
| Search text that was cleared | The field is empty at once; a picture of the words rises 6 dp and fades while the placeholder comes in | 180 ms |

## Beta 4 additions: handoff, origin, unfolding, confirming, waiting (2026-12-19)

Values are in `Motion.kt`; every one is off, or whole at once, with motion reduced. Tested by `MotionPiecesTest` (the rules as functions, the drawing frame by frame) unless it says otherwise. Not yet judged by eye on a device.

| What | Motion | Where |
| --- | --- | --- |
| Placeholders (`Skeleton`, `ShimmerHost`) | The shape of what will be there, with one soft band (6 % lighter, 1.6 s a lap) passing over all of them from one clock; each only draws its part. Still with motion reduced and on a television. A placeholder is the size of what replaces it, so nothing moves when content arrives. Used by `LoadingPosters` (Movies, Shows, a source's page) | `components/Skeleton.kt` |
| Artwork over its placeholder | Unchanged: cross-fades in 240 ms over the title tile, which stays until the picture is whole | `ArtworkImage` |
| A menu, a popup or a sheet (`growsFrom`) | Grows from 90 % to its size about the control that opened it, in 200 ms: a menu about the button's place on it, a sheet from its foot at the button's place along it. The control is whichever `Pressable` was activated last, by any input (`TriggerOrigin`, valid for 1.5 s), or the explicit anchor of the sort and filter panel. A side panel still comes from its edge; a television only fades | `components/Origin.kt`; the sort and filter menu and sheet (`LibraryControls.kt`), the season and episode sheet (`DetailsSheet.kt`), Quick View (`QuickView.kt`) |
| Search unfolding | The field arrives as wide as its magnifier and grows to its own width in 280 ms, the magnifier at its leading edge; what is in the field, and the scope line below it, come in once it is wide enough. A phone's only: there the page under it stays still, so that one thing moves. Whole at once on every larger screen, with motion reduced, and when Search is come back to (B-353) | `components/Unfold.kt`, `SearchScreen.kt` |
| Arranging (`ArrangeState`) | What is held follows the hand at once, over the others; they make room on the spring `Motion.follow`, and let go it settles into its place on the same. With motion reduced the others change places at once (B-349) | `components/Arrange.kt`; Home's rows and genres, the Navigation page |
| A choice or completion confirmed (`ConfirmCheck`) | A circle closes (first half of 480 ms), then the check draws itself (a trimmed path). Where one is on as the page comes it is drawn whole, and with motion reduced it is whole at once | A filter chip turned on, a row of the sort and filter panel turned on, the chosen season |
| A wait (`LoadingTiming`, `LoadingGate`) | Nothing for a load shorter than 150 ms; one that was shown stays 300 ms; the content then replaces it by a cross-fade in the same place. The posters' places keep the longer 400 ms (`LOADER_DELAY_MS`) because their page holds nothing back once its content is there | `components/Loading.kt` |
| A control that cannot be used (`disabledReason`) | A pointer is told why in a label beside it; a screen reader hears the reason as its state. Button, icon button, choice chip and tab take `enabled` and `disabledReason`; a disabled one is not lit and its words are in the disabled colour | `components/Controls.kt` |

## What was learned, and from whom

| Source | Taken | Not taken |
| --- | --- | --- |
| [Material, the motion system](https://material.io/design/motion/the-motion-system.html) and its [Android codelab](https://developer.android.com/codelabs/material-motion-android) | Choose by relationship: a container transform when one thing becomes another, a shared axis for a place or a hierarchy, fade through for no relation | Its components and its look |
| [Apple, Motion](https://developer.apple.com/design/human-interface-guidelines/motion) and [Focus and selection](https://developer.apple.com/design/human-interface-guidelines/focus-and-selection) | Motion for a purpose; minimised when asked; focus is what people steer, and nothing moves it for them | tvOS's parallax |
| [Reduced Motion criteria](https://developer.apple.com/help/app-store-connect/manage-app-accessibility/reduced-motion-evaluation-criteria) | What to turn off, and that nothing runs on by itself | — |
| [Android TV, Focus system](https://developer.android.com/design/ui/tv/guides/styles/focus-system) and [Design for TV](https://developer.android.com/design/ui/tv/guides/foundations/design-for-tv) | Focus is the state a television lives by | — |
| [Compose, Shared elements](https://developer.android.com/develop/ui/compose/animation/shared-elements) | Considered for posters and left: a work's page is read before it is composed, so the two are not drawn together, and one work can be on a page twice | `SharedTransitionLayout` |
| Steam's Big Picture | Controller first; a system menu over the page. Searches gave nothing primary on its motion, so nothing is claimed of it | — |

No source gave durations to rely on; these are Reflux's own.

## The matrix

**Was**, before F-008: every page faded in and rose 1/40 of its height, whatever it was to the one before; every panel faded.

| From | To | Relation | Was | Now | Interrupted, focus | Tested by |
| --- | --- | --- | --- | --- | --- | --- |
| Home | Movies, Shows, Search (and between) | Onward, backward | Generic | Axis | Taken over; focus stays in the navigation | `PageMotionTest` |
| Home, Movies, ... | Downloads, Sources, Settings, Profiles | Across | Generic | Fade through | The same | `PageMotionTest` |
| Downloads, Sources, Settings, Profiles | Each other | Onward, backward | Generic | Axis | The same | `PageMotionTest` |
| A card | Details | Deeper; the poster travels | Generic, unconnected | Depth; the poster goes from its card to its place, the page's own nearness taken out of its way | Page's main action | `PageMotionTest` (frame by frame) |
| Details | Back | Back | The same as in | Depth undone; **the poster does not travel back** (a row clips what leaves it) | The card it was opened from | `PageMotionTest`, `HomeFocusTest` |
| Continue Watching | Player | — | At once | Unchanged: the picture is the arrival | Player | `PlayerControlsTest`, window tests |
| Details | Another Details (a season's episode) | Across or deeper | Generic | By depth | Main action | `PageMotionTest` |
| See all | Listing and back | Deeper, back | Generic | Depth | See all, found again (B2-018) | `HomeEntryMatrixTest` (focus) |
| Search | Results | — | In place | Unchanged: results follow typing at once | Field | `SearchDesignTest`, `KeyboardTest` |
| Settings | Its pages, About, notices | Deeper, back | Generic | Depth | Row left | `PageMotionTest` |
| Sources | Add, Connect, a source's library | Deeper, back | Generic | Depth | Row left | `PageMotionTest` |
| Connect, Add media | Home or Sources, when it was finished | Arrival | Generic | Arrival, 420 ms | Home's main action | `PageMotionTest` (relation) |
| Profile question | Home | — | Fade | The question passes the viewer (200 ms) | Home's start | `ProfilesUiTest` |
| Sidebar full | Icons, and back | — | The page jumped, the sidebar slid over | One motion: the page fills its room at every frame, a grid's rows move like belts, the hints stay (B-360 to B-362); frame by frame | Where it was | `SidebarTransitionTest`, `PageMotionTest`, `SidebarCollapseTest` |
| Page | Sidebar, and back (focus) | — | Focus change | Unchanged | Exactly the item left | `HomeFocusTest`, `HomeEntryMatrixTest` |
| Page | Quick View (a phone: a sheet), folder picker | Panel | Fade | Comes up from 97 %, goes to 97 %; the page only dims; on a phone Quick View rises from the bottom as the filter does | Back to the card | `PageMotionTest`, `PhonePagesTest` |
| Details | A show's season | Same page, other rows | Instant swap | The rows cross-fade where they are (150 ms), nothing slides; with motion reduced the fade is all there is | The season's tab | `PageMotionTest` |
| Page | Offline sheet | Sheet | Slid in, faded out | Leaves the way it came | Back to its opener | `OfflineUiTest` |
| Field | Reflux keyboard and PIN pad | Sheet | Slid in, faded out | Slides in and out; a chosen key comes up as it is lit | The field | `TypingWalkTest`, `PageMotionTest` |
| Keyboard | Its other presentation or page | — | Keys travel (F-P4) | Unchanged | The key | `AdaptiveKeyboardTest` |
| Player | Mini-player, and back | — | The picture travels: the surface itself on Android, a still of it on Windows; on Linux it is put there in one step (B-370) | One movement that a new layout does not restart | Player | `MiniPlayerTest`, window tests |
| Mini-player | Closed | — | Fade | Unchanged (B-056 is deferred) | Page | `MiniPlayerTest` |
| Player | Its controls, menus, notices | Overlay | Fade | Unchanged: they report their place to a native window frame by frame, and moving them costs it | Player | `PlayerControlsTest`, `ChromeModelTest` |
| Card | Focused, hovered | Focus | Lift; Continue Watching's words apart | One card (B2-019); brought whole into view (B2-017) | — | `CardFocusTest` |
| Tabs, chips, switches, navigation's mark | — | Focus | Travelling mark, 260 ms | Unchanged | — | `ShellSurfaceTest` |
| Notices | — | — | Rise and fade | Unchanged | None taken | `AccessibilityTest` |
| Hints bar | — | — | Opens and closes in place (B-055) | Unchanged | — | `HintsTest` |
| Loader, empty, error | Content | — | Loader after 400 ms, then the page | Unchanged | Page's start | `StartupAvailabilityTest`, `HomeLoadingUiTest` |
| Tooltips, hover | — | Focus | Fade | Unchanged | — | `PointerTest` |
| Window resized, modality | — | Morph | 360 ms (inputMorph) | Unchanged; a change of navigation is at once | Kept | `VisualSystemTest` |
| Artwork | — | Reveal | 240 ms | Unchanged | — | `VisualSystemTest` |

30 routes or categories audited: 16 changed, 14 looked at and left as they were. **Open:** the poster's way back; the Back bar over a page, which jumps while the sidebar moves; panels that scale over a docked native picture (Linux's and Windows' cut-outs not checked); the mini-player on Windows; the player's overlays; judgement by eye, frame times on a Fire TV and Pad 7.

**Phase 3 (2026-12-01).** Every relation of pages is followed frame by frame and timed by `PageMotionTest.everyChangeOfPageIsSeenAndEndsInTime` (Windows, the harness: what leaves is gone in 176 ms of a 120 ms fade and its last frames; what arrives rests after 240 to 448 ms), and with motion reduced by `withMotionReducedEveryPageIsThereAtOnce` (gone in two frames, in its place from the first). Both fail where a transition is missing. Nothing of the language changed; the open points above are as they were.
