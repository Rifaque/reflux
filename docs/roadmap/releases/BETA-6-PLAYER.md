# Beta 6: the player's interface and the last playback faults

What was found in the code before anything was changed (2026-12-28), and the plan that follows from it. Results are in the [tracker](../../BETA-BUG-TRACKER.md) and [VERIFICATION.md](../../verification/VERIFICATION.md), not here.

## How the player is built

| Part | Where | What it decides |
| --- | --- | --- |
| Controls over the picture | `ui/…/player/PlayerOverlay.kt` | Gestures, scrims, top row, transport, timeline, buttons, the panel of lists, offers |
| Which controls a device has | `ui/…/player/PlayerControls.kt` | Transport in the middle (touch), in the bar (pointer, keys) or none (television) |
| Their sizes | `design/…/PlayerChrome.kt` | Four tiers: handheld and television, and three sizes of desktop window |
| Smallest target | `design/…/Layout.kt`, `minTargetDp` | 32 dp pointer, 44 controller, 46 television, 48 touch |
| When they show | `ui/…/player/ChromeModel.kt` | One derived mode |
| Where the picture is | `ui/…/player/VideoStage.kt`, `MiniPlayer.kt` | Whole window, dock, and the way between |
| The shells | Android `MainActivity`, desktop `Main.kt` | Surface, insets; on Windows the controls are a window of their own over the video's |

## Causes

| Problem | Cause |
| --- | --- |
| Large controls and margins on a large desktop window (B-377) | Shared sizes: the largest tier has 60 and 68 dp buttons, a 44 dp timeline row, and 64 dp of side margin **added to** the page's own 40, above 40 dp of empty space |
| Timeline high on a phone, tablet and television (B-377) | Several: 8 to 20 dp of padding beneath a 48 dp row of targets, the page's margins, and on a television a 28 dp row meant for a pointer |
| The scrim ends before the cutout (B-378) | `MainActivity` insets the whole overlay by the safe area, scrims and gestures included |
| Chapters are drawn over the tabs; a selected tab runs past the panel (B-379) | `focusRoom` widens what a scroller may draw by 22 dp, to leave room for a focus glow. Around the panel's list and tabs there is no such room |
| The panel covers the top and pushes the bar off a phone's screen (B-379) | The panel and the bar are in one column, the panel is measured first and has a height of its own (312 dp of list and its tabs), whatever is left |
| Large tabs (B-379) | A tab's lit pill is its whole 48 dp target |
| A menu in the corner (B-359) | `TriggerOrigin` forgets the pressed control after 1.5 s of clock time, measured when the panel is composed. A busy computer composes it later than that |
| A line missing after a jump (B-371) | Lines inside a Matroska file lie between its pictures. The engine reads from the key frame before the place; a line that began earlier is never read. Files beside the film are read whole and are not affected |
| The way to and from the mini-player | Android moves one surface (B-370). On Windows a still travels while the native surface changes place beneath it; whether that still comes in time, and what each frame takes, has to be measured |

Coverage today: sizes and order of the bar (`PlayerChromeLayoutTest`), tiers (`PlayerChromeTest`), lists (`PlayerMenusTest`), hold and feedback (`PlayerFeedbackTest`), the mini-player (`MiniPlayerTest`, `MiniPlayerWindowTest`). Missing: anything drawn outside the panel, the panel's height on a phone, the overlay's insets, a line that began before the key frame.

## Plan

| Change | Intended | By platform | Risk | Shown by |
| --- | --- | --- | --- | --- |
| New tier sizes, with a side margin of their own | A compact bar at the window's foot; the largest window's buttons are 44 and 48 dp | Desktop: smaller buttons. Touch: smaller glyphs in 48 dp targets, no space beneath them. Television: the overscan margins stay, the timeline's row is lower | Targets too small; subtitles covered | Layout tests at every size, pictures, devices |
| Scrims and gestures reach the edges, controls stay inside | No edge in the shade | Android's insets are handed to the overlay; others have none | Controls under a cutout | A test with insets; phone, tablet |
| The bar is measured first; the panel has what is left, beneath the top row | Bar and buttons stay; the list scrolls inside | All | Too little room at 600 × 400 | Tests on a phone's and a small window's size |
| No widened drawing in the panel; room for the ring inside it | Nothing over the tabs or past the edge | All | A cut focus ring | A test that compares drawn pixels, the focus audits |
| Tab pill smaller than its target; one row of speeds; long names cut | Restrained tabs, all speeds at once | Touch keeps 48 dp targets | The remote's way along the tabs | `PlayerMenusTest`, television walk |
| The trigger ages only once a frame was drawn after the press | The menu opens at its button however busy the computer is | All | A panel that opens by itself growing from an old button | A test without a clock |
| After a jump, reading starts a little earlier for the lines alone | The line in progress shows | Android, only with an embedded track chosen, and only as far as the connection reads in a moment | Slower jumps | A device test with a line longer than the key frames, and the time of a jump |
| Two unreliable tests (B-372, B-376) | Cause found, coverage kept | | Hiding a fault | Repeated runs under load |
| Mini-player, both ways | Measured first; changed only where a frame is late | Windows, phone, tablet | The phone's improvement | Frame times before and after |
