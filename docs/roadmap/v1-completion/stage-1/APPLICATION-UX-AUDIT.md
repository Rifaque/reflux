# Application UX audit: design system, components and motion

Stage 1 research for the 1.0 completion. Scope: the application's design system (`design`), shared components and theme (`ui/.../components`, `ui/.../theme`), the shell (`RefluxApp.kt`), and the usages in `ui/.../screens` and `ui/.../player`. Not the website, not the playback engines. Read-only: nothing was changed, run, or captured.

Evidence labels: **[R]** repository (path:line, read on 2026-12-13 at `97617b7` plus this branch), **[O]** official documentation (URL, accessed 2026-12-13), **[I]** engineering inference. Confidence is stated where it is not high. Status vocabulary: Implemented and verified / Implemented, needs refinement / Partially implemented / Missing / Research required / Not applicable. Paths are under `ui/src/commonMain/kotlin/dev/reflux/ui/` unless they start with `design/`.

Sources read: [MOTION.md](../../../product/MOTION.md), [DESIGN.md](../../../product/DESIGN.md), [SOUND.md](../../../product/SOUND.md), the table of [UI-COVERAGE-MAP.md](../../releases/rc-1/UI-COVERAGE-MAP.md), and in [DECISIONS.md](../../../decisions/DECISIONS.md) "Visual reset" (2026-10-14, line 478), "Visual System 2.0" (2026-11-07, line 1032), "The Reflux motion language" (2026-11-09, line 1181), and the F-008 authorisation (2026-11-30). Rendered images looked at: `docs/verification/rc-1-part-2-windows-vm/10-settings.png` and `09-sources.png` (Windows VM, 1024 x 768, 0.9.0-beta.3).

## 1. Summary of what matters

| # | Finding | Evidence | Effect |
| --- | --- | --- | --- |
| 1 | The design system is coherent and token-driven (roles, state layers, radius, type, motion specs), but **motion is almost entirely `tween` with fades**. Springs appear only in the Reflux keyboard. No shake, no dissolve, no directional stepper, no icon transitions, no switch-thumb travel, no tooltip warm-up. | `components/RefluxKeyboard.kt:156,343,385`; `theme/Theme.kt:171` | Most of the new motion requirements are Missing, not refinements. |
| 2 | **Press is a dim, not a scale, by decision.** The requirement (press scales to 0.97) reverses DECISIONS.md 2026-11-07 ("Pressed is a dim, not a shrink", line 1045) and DESIGN.md line 110. The cause recorded was a focus-in-view scroll under the press. | `components/Controls.kt:202,216-222,259` | Developer decision needed (section 2.1). A `graphicsLayer` scale is feasible but must be tested against that scroll failure. |
| 3 | **Page motion already scales from below 1 and above 1**: depth 0.96 (desktop) or 0.985 (TV), back 1.02, across 0.98, arrival 1.04, panels 0.96 in and 0.97 out. Nothing scales from zero. | `RefluxApp.kt:799-815,850-851`; `design/.../Motion.kt:65,71` | "Never from zero" is met. "From 0.97" and "arrival from 104 %" conflict (section 2.1). |
| 4 | **Sidebar collapse reading is partly confirmed**: the icons do jump, but through the item row's `Arrangement`, not only the Column's `horizontalAlignment`; the page is re-measured every frame; the page bar, notice and mini-player offsets use the target width and jump. The icon axis also differs by 6 dp between full and shrunk at rest. | `RefluxApp.kt:582,704,870,953,1224,1254-1263,1417`; `design/.../Layout.kt:37,46` | A coordinated redesign is proposed (section 5). Frame-by-frame test only checks the page heading today. |
| 5 | **Watched and favourite are inconsistent**: Details' heart has no `selected` state, Quick View's has; watched exists only on Details and as a card badge; no haptic, no confirmation, no undo; Details marks watched with a bare check. | `screens/DetailsScreen.kt:366-377`; `screens/QuickView.kt:117-124`; `components/Artwork.kt:300` | Specification in section 4. |
| 6 | **Icons are drawn as Compose `Path`s on a 24-unit grid; the set has no eye, no connect/disconnect, no watched-specific glyph.** Path morphing between arbitrary icons is not supported by the official shapes library (polygon only). Crossfade with scale 0.97 is the feasible primitive. | `components/Icons.kt:25-38,88`; [O] shapes page | One `IconSwap` primitive proposed (section 3). |
| 7 | **Several design rules are not met**: no middle truncation for file names, no tabular numerals, button text is 31 to 38 % of button height, an unused `success` role, red only on field edges and one dot, layered shadows not verified (`Glass.kt` not read line by line), 39 middle-dot separator lines. Neutrals are slightly blue-tinted already. | section 7 | Mostly low cost. |
| 8 | **Reduced motion has two gates**: `MotionPolicy` (via `MotionSpec.tween()`) and `LocalAccessibility.reduceMotion` read by hand in about six places. Raw `tween(...)` calls bypass the first: the hint Crossfade, the hero Crossfade, the keyboard. | `theme/Theme.kt:166-172`; `components/Focus.kt:440-456`; `screens/HomeScreen.kt:359` | New motion must go through one gate (section 8). |

## 2. Motion requirement audit

### 2.0 How motion is built today

[R] `design/.../Motion.kt:13-72` defines named specs (focusChange 140 ms, controlsShow 180, controlsHide 240, navigation 320, pageLeave 120, fadeThrough 210 + 60 gap, arrival and posterToDetails 420, inputMorph 360, railExpand 220 (TV 180), materialChange 200, artworkReveal 240, sheetEnter 260, sheetExit 200, playerDock 280, selectionTravel 260) and three cubic-bezier curves: standard (0.2, 0, 0, 1), emphasized (0.05, 0.7, 0.1, 1), exit (0.3, 0, 1, 1). `MotionSpec.tween()` (`theme/Theme.kt:171`) returns a zero-length tween while `MotionPolicy.reduced`. The television profile (`Motion.kt:71`) travels nowhere and scales 1.5 %. Reduced motion draws end states with no travel (`RefluxApp.kt:782`). [O] Compose documents that `spring` keeps velocity when the target changes, which `tween` does not (https://developer.android.com/develop/ui/compose/animation/customize).

### 2.1 Requirement table

Verdicts: met / partly / not met / not applicable. "Technique" names the Compose API; each was checked against the official page given. TV and reduced-motion columns are the proposal.

| # | Requirement | Current behaviour (file:line) | Verdict | Proposed technique | TV / reduced motion |
| --- | --- | --- | --- | --- | --- |
| 1 | Never scale from zero; start from 0.97 | No scale-from-zero exists. Page depth 0.96 in, 1.02 out (`RefluxApp.kt:799-801`); back 1.02 in, 0.96 out (`:802-807`); across 0.98 (`:808-813`); arrival 1.04 (`:814-815`); panels 0.96 in, 0.97 out (`:850-851`); profile gate leaves to 1.04 (`:978`) | Met for zero; partly for 0.97 | Keep `scaleIn(initialScale = ...)` / `scaleOut` inside `AnimatedContent` and `AnimatedVisibility` [O: composables-modifiers]. Move depth 0.96 to 0.97 only if the developer wants one number; it is a `Motion.profile` constant (`Motion.kt:65`, `pageDepth = 0.04f`) | TV already 0.985 (`Motion.kt:71`). Reduced: `EnterTransition.None` (`RefluxApp.kt:782`) |
| 2 | Pressed buttons scale to 0.97 | **Dim only**: scrim at 16 % while pressed, no size change (`Controls.kt:202,216-222,259`). Focus/hover lift is separate, 1.04 pointer, 1.08 directional, 1.0 touch (`design/.../Layout.kt:188-192`; `Controls.kt:199`). The keyboard's keys do scale to 0.93 (`RefluxKeyboard.kt:514`) | Not met, by decision | In `Pressable`, multiply the existing `graphicsLayer { scaleX; scaleY }` (`Controls.kt:207-210`) by a pressed factor animated with `spring(dampingRatio = 0.9f, stiffness = 500f)` (the keyboard's values) read inside the lambda, so no recomposition or relayout [O: performance/bestpractices on lambda modifiers]. Alternative: a custom `IndicationNodeFactory` on `Modifier.indication` [O: migrate-indication-ripple] | Needs the developer's decision against DECISIONS.md line 1045. Must be proven by a test that the focus-in-view scroll (the recorded failure) does not return; `bringsAllIntoView` (`Focus.kt:353`) already carries a lift allowance. TV: no press scale (a remote has no held state). Reduced: dim only, as the keyboard does (`RefluxKeyboard.kt:514`) |
| 3 | Wrong password/PIN: red error state and shake | Red 1.5 dp field edge via `RefluxColors.error` (`TextInput.kt:137-144`); a one-sentence message in **grey** `contentSecondary` (`ProfilesScreen.kt:394`, `ProfileSettings.kt:170,202`); haptic ERROR and REFUSED sound (`state/AppState.kt:289,1812-1816,2028`); field cleared by re-keying on `attempt` (`ProfilesScreen.kt:380`). No shake. Screen reader: `error("Check this field")` (`TextInput.kt:115`) and `announces(it)` | Partly | `Animatable(0f)` for x offset, `launch { repeat(3) { animateTo(+6f, spring(dampingRatio = 0.5f, stiffness = 1500f)); animateTo(-6f, ...) }; animateTo(0f) }` keyed on `attempt`; apply with `graphicsLayer { translationX = x.value }` (transform, not layout) [O: value-based; performance/bestpractices]. Add the message in `error` red at body size, not only the edge | TV: shake of 4 dp is still a small in-place move; the existing "nothing slides across a television" rule is about travel, so decide (developer). Reduced: no shake; keep the red edge, the sound and haptic, and the live-region message |
| 4 | Invalid fields get expressive feedback | Only the edge colour, instant when `error` flips (`TextInput.kt:137`); `lit` is animated but the error edge is not. Sources shows a red 6 dp dot beside a sentence (`SourcesScreen.kt:611`) | Partly | Animate the edge with `animateColorAsState(edge, Motion.focusChange.tween())`; on the error rising edge run the shake above and fade the sentence in beneath the field (`AnimatedVisibility` exists at `SourcesScreen.kt:609`) | As row 3 |
| 5 | Clearing text dissolves | None. Clear search sets the query to empty (`SearchScreen.kt:261-264`); PIN fields re-key to `""`; `TextInput` draws the new value at once | Not met | Keep the previous non-empty string in state; when the value goes from length greater than 1 to 0 in one change, draw the old text in an overlay with `Animatable` alpha 1 to 0 over `focusChange` (140 ms), in the `decorationBox` (`TextInput.kt:136`). Not for single-character deletes | Reduced and TV: none or alpha only |
| 6 | Steppers slide in the direction of change | `StepRow` swaps a `Text(value)` at once (`SettingsScreen.kt:156`); arrows are `IconButton`s that take no focus (`:155,157`). Phone interface size, haptics etc. use it | Not met | `AnimatedContent(targetState = value, transitionSpec = { slideIntoContainer(if (next) Left else Right, ...) + fadeIn togetherWith slideOutOfContainer(...) + fadeOut })` [O: composables-modifiers lists `slideIntoContainer` and `SizeTransform`]. Direction is not in the model, so `StepRow` remembers which lambda ran last. Fixed-width box, `clipToBounds` | TV: crossfade only (no travel). Reduced: swap. The row's `stateDescription = value` (`:141`) must stay on the parent so the node is not recreated |
| 7 | Accordions expand and collapse smoothly, no janky automatic height | Sources card: `AnimatedVisibility(expanded, fadeIn + expandVertically, fadeOut + shrinkVertically)` at `SourcesScreen.kt:265` with controlsShow 180 ms (hide 240); chevron is swapped icon (`:248,251`) | Partly | Keep one transition: `animateContentSize(spring(...))` before size modifiers, or the existing `AnimatedVisibility`, but (a) rotate one chevron with `graphicsLayer { rotationZ }` instead of swapping `CHEVRON_UP/DOWN`; (b) keep contents composed (`Modifier.layout` clipping to an `Animatable` fraction) to avoid composing the card on the first frame; (c) fade content in after 40 % of the height. Where the jank comes from (first-frame composition or per-frame relayout of the `LazyColumn` below) is **research required**: a frame-time trace on the Pad 7 settles it | TV: same, no spring. Reduced: instant. Focus: the row stays focused; do not re-key |
| 8 | Overflow handled deliberately | `Text` always ellipsises at the end (`Theme.kt:185-192`); titles `maxLines = 1`; no marquee, no fade edge, no middle truncation (section 7) | Partly | A `Modifier.fadeEdge` via `graphicsLayer(compositingStrategy = Offscreen)` + `drawWithContent` gradient mask for rows that scroll; a middle-ellipsis `Text` for file names | TV: static; no marquee. Reduced: unchanged |
| 9 | Transform-based, not layout-property, animation | Good: `Pressable` scale is `graphicsLayer` (`Controls.kt:207`); card caption lift is `Modifier.offset { }` (`Artwork.kt:410,441`); ArtworkImage alpha in `graphicsLayer` (`Artwork.kt:129`). Layout-property: rail `width` (`RefluxApp.kt:1190`), page `padding(start=)` (`:704`), poster width and target size morph (`:354-356`), keyboard width and height springs (`RefluxKeyboard.kt:156,343-344`), hero dot width (`HomeScreen.kt:413`), Slider thickness (draw only) | Partly | Rule: motion is `graphicsLayer`, `offset {}` or draw-phase; layout animation only where the model needs the neighbours to move. Keep the input morph (signature) and the sidebar (section 5) as the two sanctioned layout animations | TV: the same |
| 10 | Theme/size changes must not fire every transition | One theme. Interface size and contrast change `LocalDensity` and `AppearancePolicy.roles` (`RefluxApp.kt:350,359-365`, `theme/Theme.kt:45`); every `animateColorAsState` and `animateFloatAsState` keyed on `States.layer(...)` sees a new target in the same frame and animates at once | Partly [I, medium] | Add `MotionPolicy.settling`, set for one frame by a `SideEffect` when roles or density scale change, and have `MotionSpec.tween()` return the zero-length tween while it is set; one gate, no per-site edits. Order of the effect against the animation start must be proven by a test | Same on TV. Reduced: already zero |
| 11 | First tooltip delayed, later ones prompt | `HoverLabel`: every label waits 600 ms (`Controls.kt:454-457,468`); no memory of the last one; only for a pointer (`:432`) | Not met | A `TooltipWarmth` singleton holding the time the last label was dismissed; `delay(if (now - last < 1000) 40 else 600)`. [O] The official `TooltipBox` page gives no delay API or warm-up (https://developer.android.com/develop/ui/compose/components/tooltip), so this stays Reflux's own | TV and touch: no labels (unchanged). Reduced: label still shows, without the fade |
| 12 | Springs where appropriate | Tween with cubic-bezier everywhere except the keyboard (`RefluxKeyboard.kt:156,343,385`, damping 0.9, stiffness 500). `selectionMark` travel uses `bounds.animateTo(target, selectionTravel.tween())` (`Selection.kt:78`) | Partly | Springs for user-driven, interruptible values: press scale, switch thumb, stepper, selection-mark travel, shake. [O] "spring can handle interruptions more smoothly ... guarantees the continuity of velocity" (customize). Keep tween for page and sheet relations (they are choreographed). Damping 0.9 or higher keeps the calm tone | TV: spring allowed but no overshoot. Reduced: snap |
| 13 | Carousels resist dragging beyond bounds | Hero carousel is a `Crossfade` with dots and buttons, **no drag** (`HomeScreen.kt:359,413,432`); Home rows are `LazyRow` with the toolkit's default overscroll and `RowPager` buttons for a pointer (`HomeScreen.kt:474,502-503`) | Hero: not applicable (nothing to drag); rows: research required | Whether `LazyRow` shows resistance on desktop and Android 12 and later depends on the toolkit's default overscroll effect, which no official page read here states. Settle with a drag test on each target. If a hero swipe is wanted, `AnchoredDraggable` with spring and a resistance factor; not read in official docs in this pass | TV: none (focus only). Reduced: no effect |
| 14 | No unnecessary layout shifts | Reserved lines on cards (`Artwork.kt` two-line caption, `Text(" ")`); fixed aspect artwork; overlays for the heart and badges. Shifts: main content reflows each frame in a sidebar change (section 5); the page bar and the notice jump (`RefluxApp.kt:870,953`); accordions push siblings; Settings `StepRow` value width (`min 52 dp`, `SettingsScreen.kt:156`) | Partly | Section 5 for the sidebar; fixed-width value boxes; chevron rotation in place | The same |
| 15 | Focus and accessibility preserved during animated changes | A leaving page is `inert` and a focus group (`RefluxApp.kt:703-709`); notices are live regions from a node that is always there (`components/Accessibility.kt:72`); panels have `pane` titles; the mark and glow are drawn, not nodes (`Selection.kt:59`); tests: `PageMotionTest`, `HomeFocusTest` | Met for what exists | Rules for new motion: never wrap a focused control in `AnimatedContent`; animate a sibling or a draw layer; state text stays on a stable parent node; no animation may delay a semantic update | TV: focus must be where it will be on the first frame (MOTION.md "Rules") |

### 2.2 Conflicts with existing decisions

| Existing decision | Requirement it meets | Needs the developer's decision? |
| --- | --- | --- |
| "Pressed is a dim, not a shrink" (DECISIONS.md line 1045; DESIGN.md line 110) | Press scales to 0.97 (row 2) | **Yes.** Either reverse it with a regression test, or keep dim and scale only the icon inside a button. |
| Pages come up from 96 %; the one before leaves to 102 % (MOTION.md "The language") | Scale from 0.97 (row 1) | Yes, only if one number is wanted. 0.96 versus 0.97 is not visible; leaving it is defensible. |
| Arrival settles from 104 % (MOTION.md) | Scale from below 1 | Yes. 104 % shrinks into place (nearness), it does not grow from small; it is a deliberate reverse of "deeper". Decide whether the "from 0.97" rule applies to arrivals. |
| "No status colour": chrome has no hue, only `error` is red (DECISIONS.md 2026-10-14; DESIGN.md "Palette") | Red error state (row 3) | The red field edge is within the rule. Red message text and red ring also use `error`; `success` and `warning` roles exist (`design/.../Roles.kt:38-39,72-73`) but `success` is unused and `warning` only tints two info icons (`player/MiniPlayer.kt:151`, `player/SystemWindow.kt:49`). Do not add green for watched or favourite. |
| "One accent" (2026-10-13, superseded 2026-10-14) | Not a live rule | No. It was replaced by "no chrome token has a hue". Cited in the brief, kept here so nobody revives it. |
| "Nothing moves on its own: no per-card animation, no staggering" (DESIGN.md "Motion") | Icon transitions, shake, dissolves | No, if each runs once from an action. |
| "Layout and focus are where they will be from the first frame" (MOTION.md "Rules") | Sidebar redesign (section 5) | The sidebar is the one named exception; the redesign narrows it. |
| Press dims 16 % (DESIGN.md) versus Material 3 state layers | None | No. |

## 3. Icon transitions

### 3.1 How icons are drawn

[R] `Icon` is an enum of 43 glyphs (`components/Icons.kt:25-31`). `Icon(icon, size, tint)` is a `Canvas` that scales a 24-unit grid (`Icons.kt:33-38`), and `draw()` builds a new `Path` per call with `moveTo/lineTo/cubicTo`, `drawRoundRect`, `drawCircle`, `drawArc` (`:88-239`). Strokes are 1.9 units, round caps; filled shapes also take a 1.4 unit stroke (`:40-52`). There is no vector asset, no `ImageVector`, no shared point count between glyphs.

**Path morphing: not feasible in general.** [O] The official shapes library morphs `RoundedPolygon`s only and says it "is not for morphing between arbitrary paths", recommending `AnimatedVectorDrawable` for those (https://developer.android.com/develop/ui/compose/graphics/draw/shapes). The Reflux glyphs mix open strokes, arcs and circles. Morph is possible only for pairs authored with identical segment structure (play to pause as two bars is not one: PLAY is one triangle, PAUSE two bars). Confidence high for the library; a hand-authored interpolation of two `Path`s with equal command lists is possible but is new work and not checked in an official page.

### 3.2 The primitive

One composable, `IconSwap(icon, ...)`, built on `AnimatedContent(targetState = icon)` or `Crossfade`. [O] Both exist and are documented (composables-modifiers). Transition: fade 140 ms (`focusChange`) with the entering glyph scaling from 0.97 to 1 and the leaving glyph to 0.97, via `graphicsLayer`; no travel. A second mode, `fill`: for a glyph and its filled twin (heart, download) draw the outline always and animate a fill alpha 0 to 1 over the same path, so the shape does not change. The primitive replaces the direct `Icon(...)` calls where the glyph is state, never where it is decoration. It must take no part in semantics (the control's `contentDescription` changes at once), so a screen reader hears the new state while the eye still crossfades.

### 3.3 Per icon

| Change | Where in code | How it changes now | Proposed | Do NOT animate |
| --- | --- | --- | --- | --- |
| Download states (none, downloading, kept, failed) | `DetailsScreen.kt:385,618-642`; episode mark `ProgressRing` + icon swap; card caption `Artwork.kt:452-453`; Downloads lines `DownloadsScreen.kt:254-267`; offline panel `OfflinePanel.kt:127-136` | Instant swap `DOWNLOAD` to `DOWNLOADED`; ring is drawn when `busy` (`Controls.kt:545`, no spin, only fraction); lit disc 0.18 alpha. Failed is `unavailable` grey (`DetailsScreen.kt:640`) though DESIGN.md line 229 says red | Crossfade+0.97 between arrow and check; the check **draws itself** (path `PathMeasure` `getSegment` over 0..1 in a `Canvas`) once on completion; ring fades into the check | The ring's fraction (it moves only with the download, DESIGN.md "Kept on this device"); an animated spinner |
| Play and pause | `PlayerOverlay.kt:485,506`; `MiniPlayer.kt:101-102`; hero `HomeScreen.kt:432` | Instant swap | Crossfade+0.97, 100 ms (the picture is the answer; the glyph is secondary) | Player transport on TV (nothing is shown); the two paused-state frames while seeking |
| Watched | `DetailsScreen.kt:366` (`CHECK`, `selected = card.watched`); card badge `Artwork.kt:300`; episode row `DetailsScreen.kt:714` | Check appears instantly; the lit surface is `StateLayers.ON` (`Controls.kt:437`) | Section 4: check draws itself, disc tone eases | Episode rows while scrolling or when the list loads |
| Favourite | `Artwork.kt:397-409`, `DetailsScreen.kt:374`, `QuickView.kt:119` | `HEART` to `HEART_FILLED` swap | `fill` mode: the heart's fill alpha rises 0 to 1 over 140 ms with a 0.97 to 1 settle | A heart that appears on card hover (the button itself fades in with the pointer, `Artwork.kt:397`) |
| Expand and collapse | `SourcesScreen.kt:248,251` (`CHEVRON_UP/DOWN` swap); `PlayerOverlay.kt:595` | Instant swap | One chevron, `graphicsLayer { rotationZ = animated 0..180 }` | The player's "Minimize" (`CHEVRON_DOWN`, `PlayerOverlay.kt:447`) is an action, not a state |
| Show or hide password | **Does not exist.** `SECRET` fields only mask (`TextInput.kt:122`) | n/a | New `EYE` and `EYE_OFF` glyphs (not in the enum) plus a trailing button; `IconSwap` crossfade; the masked text switches without animation | The masking itself |
| Connect and disconnect | No toggle exists. Source state is a text line and a grey dot; Connect is a PRIMARY button, "Sign in again" an action (`SourcesScreen.kt`) | Text only | None until a connection toggle exists; if one is added, `IconSwap` on a link glyph (not in the enum) | Availability changes driven by the background (they must not draw attention) |
| Add and remove | `SettingsScreen.kt:183` (`PLUS` / `CLOSE` for Steam); Add media `SourcesScreen.kt:147` | Instant swap after the async result | Rotate 45 degrees: PLUS to CLOSE is one shape rotated, so `graphicsLayer { rotationZ }` is exact and needs no morph | Remove buttons in lists (the row leaves instead: `Modifier.animateItem`) |
| Enabled and disabled | `Controls.kt:352,440` (tint `contentTertiary`, `States.disabled`) | Instant | `animateColorAsState` for the tint, `focusChange` | Disabled on TV (focus lands elsewhere) |
| Switch (on and off) | `SourcesScreen.kt:399-421,423-448` | **Thumb jumps** via `contentAlignment` (`:410,440`) | Thumb offset as `Animatable` with spring; track fill by `animateColorAsState`; haptic TOGGLE (`state/Haptics.kt`) exists but `SwitchRow` never calls it | Reduced motion: snap |

Where not to animate in general: anything inside a list that scrolls, the navigation icons while selected (the travelling mark is the cue), the controller glyphs in the hint bar (they already use a fade, `Focus.kt:437-456`), and any glyph in the player while the controls hide.

## 4. Watched and favourite feedback specification

### 4.1 Today

| Surface | Favourite | Watched | Evidence |
| --- | --- | --- | --- |
| Poster card (pointer) | Heart button over the poster while hovered; screen reader has a custom action | Check badge at top end; words "watched" in the card description | `Artwork.kt:300,371-373,397-409` |
| Poster card (touch, controller, remote) | Only the custom action; no heart (it is pointer-only, `canFocus = false`) | Badge | `Artwork.kt:397` |
| Details | Heart `IconButton`, glass, **not** `selected`; the label changes | Check `IconButton`, `selected = card.watched` | `DetailsScreen.kt:366-377` |
| Quick View | Heart, `selected = favorite` | **None** | `QuickView.kt:117-124` |
| Episode row | n/a | Check icon and `stateDescription = "Watched"` | `DetailsScreen.kt:682,714` |
| Menu (context) | None; X or long press opens Quick View (`Controls.kt:160`) | None | n/a |
| Feedback | No haptic, no sound beyond the generic press sound for directional input (`state/AppState.kt:1506-1512`), no notice. `removeFavorite` alone notifies ("Removed from your favorites.", `AppState.kt:777-782`) | `setWatched` is silent (`AppState.kt:800-803`) | |
| Undo | None anywhere in the application except Identify's "Let Reflux identify it" (`IdentifyScreen.kt:100`) | None | |

### 4.2 Specification

| Aspect | Favourite | Watched |
| --- | --- | --- |
| States | not a favourite, favourite | unwatched, in progress (progress bar, unchanged), watched |
| Glyph | `HEART` outline to `HEART_FILLED` (fill mode, section 3) | `CHECK` in a circle outline to the same filled with the check (new `WATCHED` glyph pair), so "watched" is not the same mark as "done" or "downloaded" |
| Label | "Add to favorites" to "Remove from favorites" (keep, sentence case, `DetailsScreen.kt:375`) | "Mark as watched" to "Mark as unwatched" (`DetailsScreen.kt:367`) |
| Colour under the neutral system | None. On state is the lit surface `StateLayers.ON` 0.18 plus the filled glyph; shape and light, never hue (DESIGN.md "Navigation surfaces"). Do not use red for the heart or green for the check | Same |
| Component | One `ToggleIconButton(onGlyph, offGlyph, labels, on)` over `IconButton` that always sets `selected` and `stateDescription` ("On"/"Off" words: "In favorites", "Watched") | Same component |
| Confirmation | Glyph fill, tone ease, one 0.97 to 1 settle; a notice only when the result is not visible where the viewer is (Quick View closed, grid card with a pointer gone) | Same; for a show, "Marked 8 episodes as watched" |
| Haptic and sound | `app.feel(HapticEvent.TOGGLE)` (exists, `Haptics.kt`, never called by these buttons). Sound: the existing CONFIRM through `LocalPressed` for directional input only (SOUND.md: never for a pointer or finger) | Same |
| Screen reader | Control name changes at once; `stateDescription`; a live-region announcement through `announces` only if the control left the screen | Same |
| Undo | A notice with one action "Undo" for 4.5 s (`NOTICE_MS`, `AppState.kt:2106`) only for watched on a show or a season (many items). The notice component has no action slot today (`RefluxApp.kt:956-973` is text only) | Same |
| Consistency | Details, Quick View and the card's heart all read one `ToggleIconButton`; the card shows it for touch and focus as well, as a second target only where not already a custom action (decision: the current pointer-only heart is deliberate, `Artwork.kt:395-396`) | Watched added to Quick View and, as a context action, to cards |
| Reduced motion, TV | No fill animation; the state change is a swap. TV shows the focus ring and the surface tone | Same |

## 5. Sidebar collapse

### 5.1 Reading checked

| Claim | Verdict | Evidence |
| --- | --- | --- |
| `horizontalAlignment` switches the same frame `collapsed` changes while `width` animates | Confirmed, with a nuance | `RefluxApp.kt:1224` flips on `collapsed`; `width` animates with `animateDpAsState` over `railExpand` 220 ms (`:1190`). Items are `fillMaxWidth`, so the Column's alignment moves only the brand mark and anything not full width; the icons are moved by the item row's own arrangement |
| Icons jump to the centre of the still-wide column | Confirmed, on collapse | `NavigationItem`'s row uses `Arrangement.Center` when `shown == HIDDEN` (`:1417`), flipped in the same frame as `collapsed` (`:1256`) while the row is still about 200 dp wide; they then travel back as the width falls |
| And on expand | The reverse, and worse | The label returns at once (`:1421-1423`) in a 76 dp column: the row has no room for it, so it shows ellipsed or empty and widens to fit [I, medium: needs the frame test] |
| Animating width re-measures the main content each frame | Confirmed | `navigationWidth` (`:582`) feeds `chromeInsets(... navigationWidth ...)` (`:286`) and the page `padding(start = own.start - own.contentStart)` (`:704`); `PosterGrid` columns come from `EqualColumns.calculateCrossAxisCellSizes(availableSize)` (`BrowseScreen.kt:149-153`), so the column count and every poster width can change mid-transition. `PageMotionTest.theSidebarAndThePageMoveTogether` asserts the heading moves monotonically but not the grid (`PageMotionTest.kt:246-266`) |

### 5.2 What else moves

| Element | Behaviour | Evidence |
| --- | --- | --- |
| Labels | Present or absent per frame, not clipped or faded | `RefluxApp.kt:1421` |
| Lockup versus mark | `if (collapsed)` swaps a lockup (22 dp tall) for the 26 dp mark in one frame, centred or start-aligned by the Column alignment | `:1233-1239` |
| Icon x at rest | Full: 8 (rail padding) + 6 + 10 = icon left 24 dp (centre 34). Shrunk: row 52 dp wide, icon centred, left 30 dp (centre 40). A 6 dp horizontal move between two resting states | `:1216,1220,1415,1417`; `Layout.kt:46` (76 dp) |
| `selectionMark` | Redraws with `bounds.snapTo(target)` each frame as the item moves, so the lit shape and its bar follow the width (correct) but restart a `LaunchedEffect` each frame | `Selection.kt:60-83` |
| Page bar, notice, dock | Use `layout.navigationWidthDp` (the target) at once, not the animated width: they jump at the start | `RefluxApp.kt:870,953`; MOTION.md "Open" already notes the Back bar |
| Focus | Items keep their nodes (`shown == HIDDEN` is a parameter, not a new tree) and the tests keep focus on the item (`SidebarCollapseTest.startShrinksTheSidebarToItsIconsAndBackWithoutMovingFocus`) | good |
| Sound | OPEN sound for widening, `collapsed` is part of `Surface` (`AppState.kt:1515-1520`) | fine |

### 5.3 Coordinated design

1. **One driver.** `val t by animateFloatAsState(if (collapsed) 1f else 0f, railExpand, ...)`, or an `Animatable` for a spring with damping 0.9. Everything below derives from `t` inside draw or layout lambdas.
2. **Icons on a fixed leading axis.** Pick one axis for both states (for example icon left at 30 dp: increase the full row's leading padding by 6 dp, or reduce the shrunk width to 64 dp). The row never changes its `Arrangement` between states; it is always `Start`.
3. **Labels clip and fade.** The label stays composed while `t < 1`, in a box with `clipToBounds()`, alpha from `(1 - t)` squared (so it is gone before it is clipped), and `Text` laid out with unbounded width so it never re-wraps (`Modifier.wrapContentWidth(unbounded = true)`, already used for the television lockup at `RefluxApp.kt:1249`).
4. **Lockup and mark crossfade** in one box that has the lockup's width; the mark sits on the same icon axis.
5. **Main content: reflow once or translate.** Two options. (a) Lay the page out at the final width at the first frame and animate only a `graphicsLayer { translationX }` of the sidebar's edge (the page keeps its final layout; there is a gap or an overlap during 220 ms; on BASIC tiers the sidebar is opaque, so overlap must be clipped). (b) Keep the page's final measure and animate its `translationX` by `-(1 - t) * delta`, with the sidebar moving over it. Both are transform-only. [I] Lookahead (`LookaheadScope`) would let the page be measured at the target and drawn at the interpolated position; **no official page read here describes it** (the layout and shared-element pages do not mention it), so this is research required, and options (a) and (b) need no lookahead. The poster grid then changes its column count once, at the first frame, instead of up to ten times.
6. **Page bar and notice** read the same `t`, so they stop jumping.
7. **Focus.** No node is created or removed during the transition; focus never leaves the item. A `focusProperties` is not touched.
8. **TV** has its own rail (`TV_RAIL`, 64 to 208 dp, overlay over the page, no reflow): unchanged.
9. **Reduced motion:** `t` snaps; the same final state.

### 5.4 Test to prove it

In the JVM UI harness (`ui/src/jvmTest`, `PageMotionTest.theSidebarAndThePageMoveTogether` is the model, `mainClock.autoAdvance = false`, `advanceTimeByFrame()`): at 4 ms frames for 24 frames after `toggleNavigationCollapsed()`, record `boundsInRoot` of (a) each destination icon (by content description), (b) the lockup or mark, (c) the first poster card, (d) the page heading, (e) the sidebar's right edge. Assert: each icon's `left` is constant (within 0.5 px) across all frames and equal in both resting states; no label bounds exceed the item's clip; the poster grid's column count (count distinct `left` of the first row) changes at most once; the heading is monotone; no frame has a bounds jump larger than 0.6 of the total move (the existing check). Add the same with `reduceMotion` (final state from frame 1) and with `television = true` (no change to the page).

## 6. Downloading indicator in the navigation

| Item | Now | Evidence | Proposal |
| --- | --- | --- | --- |
| Marker | A 14 dp white disc with a 10 dp download arrow in the page background colour at the icon's top end; it does not move; the name adds ", downloading" and `stateDescription = "Downloading"` | `RefluxApp.kt:1388,1401,1420,1431,1446-1449`; `DESIGN.md` "Kept on this device" | Keep the static badge as the reduced-motion and TV form. |
| Appear and disappear | Instant | `:1420` | `AnimatedVisibility` with fade and scale 0.97 to 1 (140 ms). |
| Progress | None in the navigation (progress is on the Downloads page) | | An optional thin ring around the badge from the aggregate fraction, drawn in `drawBehind`, moving only with the download (same rule as `ProgressRing`, `Controls.kt:545`). No spinner: DESIGN.md "Nothing moves on its own". |
| Completion | Badge vanishes | | A single check settle (the draw-in from section 3) before it fades, once. |
| Phone upright | `CompactNavigation` has its own item; `BusyDot` on Profile entry (`:1355,1517`) | | Same primitive, same rules. |

## 7. Design-rule audit

Verdicts: met / partly / not met / not applicable. Colour values are from `design/.../Tokens.kt:10-26`.

| # | Rule | Verdict | Evidence |
| --- | --- | --- | --- |
| 1 | Left-aligned paragraphs | Met (centre only for short blocks: empty states, gates, notices) | `Text` default is `TextAlign.Unspecified` (`theme/Theme.kt:188`); centred at `HomeScreen.kt:563-564`, `ProfilesScreen.kt:340,382-383,394,412-450`, `SearchScreen.kt:486-510`, `DetailsScreen.kt:245-253`, `RefluxApp.kt:966` |
| 2 | Regular body weight | Met | `TypeScale.body` 400, `bodyStrong` 600 (`design/.../Scale.kt:31-32`) |
| 3 | No layout shift from bold | Met | Selected and unselected tabs, navigation and rows use one weight (`Controls.kt:572`, `Scale.kt:45,48`); selection is a pill |
| 4 | Tighter headline line height | Met | display 1.04, pageTitle 1.12, sectionTitle 1.25 against body 1.55 (`Scale.kt:22,26,29,31`) |
| 5 | Room for descenders | Partly [I, medium] | 1.04 on a two-line 54 sp title may clip a descender in a `maxLines` box; no test seen. A glyph-bounds check with "gjpqy" in the harness settles it |
| 6 | Responsive headline sizes | Partly | Display steps by form factor only (40, 48, 54: `Scale.kt:16-23`); pageTitle is a fixed 30 sp (`:26`); neither follows window width continuously |
| 7 | Middle truncation of file names | Not met | `Text` always ends with `TextOverflow.Ellipsis` (`Theme.kt:185-192`). File and folder names appear in the folder picker (`FolderPickerPanel.kt:69,111`, `maxLines = 1`, end ellipsis) and in source names; no middle-ellipsis helper exists. Version rows show quality, not file names |
| 8 | Line clamp for titles | Met | Titles `maxLines = 1`, overviews 2 to 5 (`DetailsScreen.kt:330`, `QuickView.kt:103-108`) |
| 9 | Baseline alignment of mixed sizes | Not met | No `alignByBaseline` or `FirstBaseline` anywhere in `ui` (grep); rows use `CenterVertically` |
| 10 | Sentence-case labels | Met | No uppercasing transform in labels (`uppercase()` appears only for initials and codes); `TypeScale.utility` is "sentence case" (`Scale.kt:41`) |
| 11 | More horizontal than vertical padding | Met | Button 22 h (14 quiet) against a 40 dp minimum height (`Controls.kt:364`); field 16 h (`TextInput.kt:145`); notice 22 x 13 (`RefluxApp.kt:964`); chip 8 x 3 (`Controls.kt:523`) |
| 12 | Heading space above larger than below | Met | `Section()` top 14, bottom 2 (`SettingsScreen.kt:166`); Downloads sections top 12 (`DownloadsScreen.kt:146`) |
| 13 | No everything-in-cards | Partly | Settings draws every row on a 3 % surface (`SourcesScreen.kt:427`, image `10-settings.png`); Sources cards are deliberate. Details, Home and Downloads sit on the page |
| 14 | Delete away from Save | Met | Delete is a quiet "Delete X…" button that opens a question with "Keep" first and focused (`ProfilesScreen.kt:237,296-297`); Save sits in the rename row with Cancel (`ProfileSettings.kt:83-84`). The confirm button is `GLASS`, same as any secondary: no distinct destructive style |
| 15 | Empty states with a call to action | Partly | Table below |
| 16 | Neutrals tinted slightly blue | Met | background `#0A0A0B`, surface `#141416`, raised `#1D1D20`, text `#F5F5F6`, `#B2B2B8`, `#85858C`: blue channel 1 to 6 above red and green, never pure grey. Hairline, state layer and scrim are pure white or black with alpha (`Tokens.kt:23`, `Roles.kt:74-75`) |
| 17 | Consistent hue | Met | One cool near-neutral axis; a test holds chrome tokens to near-zero saturation (DESIGN.md "Implemented foundations") |
| 18 | Text tinted on coloured backgrounds | Not applicable | The chrome has no coloured background by decision; text on artwork uses scrims. `onPrimaryAction` is `#0A0A0B` on `#F5F5F6` |
| 19 | Toned-down brand colour | Not applicable | No brand colour in the interface (DECISIONS.md 2026-10-14) |
| 20 | Layered shadows | Research required | `Elevation` adds tone, a hairline, then one shadow per level (`Scale.kt:95-107`); `theme/Glass.kt` was not read for its shadow layering in this pass |
| 21 | Button text about half of button height | Not met | Body strong 15 sp on a minimum 40 dp (37.5 %), 48 dp touch (31 %), 56 dp directional (27 %), TV 16.5 sp on 46 dp (36 %) (`Scale.kt:32`, `Controls.kt:347`, `Layout.kt:193-199`). Half needs 20 sp at 40 dp. A developer decision: raise to 16 sp and reduce the minimum, or accept |
| 22 | No generic labels such as "Submit" | Mostly met | Actions are verbs with objects ("Choose a folder", "Add another folder", "Keep what you're watching"). Generic labels remain: "Done" (`OfflinePanel.kt:183,185`), "Cancel" (`ProfilesScreen.kt:283,344,374,397`, `ProfileSettings.kt:84,179`, `IdentifyScreen.kt:103`), "Save" (`ProfileSettings.kt:83`) |
| 23 | Primary and secondary hierarchy | Met | `ButtonStyle.PRIMARY` once per screen, `GLASS`, `QUIET` (`Controls.kt:331`); one primary per screen is a rule, not enforced by a test that was seen |
| 24 | Labels above inputs, not placeholder-only | Met except Search | Every `TextInput` has its label above (`TextInput.kt:99-106`; 12 call sites); Search is a placeholder-only field (`SearchScreen.kt:238,255`, "Search your library") and carries the accessible name |
| 25 | Understandable errors | Partly | Sentences are plain ("That's not the PIN. Try again.", `AppState.kt:1811`); the field label is not repeated; error text is grey, not red, and "Check this field" is the only semantic name (`TextInput.kt:115`) |
| 26 | Right-aligned numbers in tables | Not applicable, partly | No tables. Player clocks are right-aligned and fixed width (`PlayerOverlay.kt:706,807`); no tabular figures (`fontFeatureSettings` unset in `Theme.kt:111-116`), so sizes and percentages in the downloads text can wobble [I] |
| 27 | Middle dots between words as separators | Present in 39 code lines | Count and places below |
| 28 | Arrows on buttons | Not present | No arrow glyph on any button; `CHEVRON_*` only as disclosure (`SourcesScreen.kt:248`) and the skip button's `CHEVRON_UP` for a remote (`PlayerOverlay.kt:360`). Arrow characters appear in shortcut hints "←" and "→" (`PlayerOverlay.kt:504,513`) |

### 7.1 Empty states

| Surface | Text | Call to action | Verdict |
| --- | --- | --- | --- |
| Home, no library | "Point Reflux at your media", "Building your library", "Your media isn't connected", "Nothing to watch here yet" (`HomeScreen.kt:547-555`) | "Choose a folder" or "Add another folder", "Connect a server or share", "Media sources" (`:566-582`) | Met |
| Search, empty query | "Search your whole library" (`SearchScreen.kt:486`) | Suggestions | Partly |
| Search, no results | "No matches for ..." (`:506`) | Clear search, Search everything, Browse movies, alternatives (`:513-523`) | Met |
| Movies, Shows | "Nothing here yet" as the count under the title (`BrowseScreen.kt:177`) | None | Not met |
| A source's library | "Nothing here yet" (`SourceLibraryScreen.kt:129`) | Back to Sources only | Not met |
| Sources, none added | "Nothing has been added yet..." (`SourcesScreen.kt:151`) | "Add media" button above it (`:147`) | Met |
| Downloads, none | "Nothing is downloaded. Use Download on a movie..." (`DownloadsScreen.kt:111`) | "Keep what you're watching" only when there is a suggestion (`:98-104`) | Partly |
| Downloads unavailable | message | "Try again" (`:129`) | Met |
| Offline panel, nothing to keep | "Nothing you are part-way through needs keeping..." (`OfflinePanel.kt:145`) | Done (generic) | Partly |
| Notices (About) | "Reflux does not include it..." (`AboutScreen.kt:310-313`) | Focusable text only | Not applicable |
| Favourites, collections | No such page exists | | Missing (Stage 1 scope question) |

There is no shared `EmptyState` component; each is bespoke. One is proposed in section 9.

### 7.2 Middle dots (`·`) in `ui` code (not comments)

39 lines: components 1 (`Controls.kt:432`, shortcut label), player 1 (`PlayerOverlay.kt:1011`), `RefluxApp.kt:1554` (hint "Back · hold to close player"), screens 16 (About 119; Details 322, 329, 528, 546, 711, 746; Home 380; Identify 139; Quick View 105-106; SourceLibrary 87; Sources 237, 280, 311, 376), state 20 (`Formatting.kt:90,273`, `Models.kt:89`, `OfflineModels.kt:105,171-172,187,189,204,207,264,310,313,342,365,374`, `PlaybackSession.kt:795,895,1336`, `Sources.kt:128`). Metadata joins use `"  ·  "` (two spaces). The rule asks for fewer separators between words; the metadata line (year, runtime, rating) is the legitimate use and `joinToString` makes it one decision to change.

## 8. Accessibility implications

| Topic | Today | Implication of this audit |
| --- | --- | --- |
| Reduced motion | `AccessibilityState.reduceMotion` from the shell (`state/Platform.kt:31`); gate 1 `MotionPolicy.reduced` in `MotionSpec.tween()` (`theme/Theme.kt:166-172`); gate 2 read by hand: keyboard (`RefluxKeyboard.kt:156,334,514,525`), brand (`Brand.kt:92,122`), Home hero (`HomeScreen.kt:339,359,413`). Raw `tween` bypassing both: hint Crossfade (`Focus.kt:440-456`) | Every new motion goes through gate 1 or a new helper. Add a test that scans for `tween(` and `animate*AsState(` outside `Motion` (the way `HapticsTest` guards haptics). Shake, dissolve, thumb travel, icon crossfades: all off |
| Screen readers | One rule set (`components/Accessibility.kt`); live regions only on nodes that already exist (`announces`, line 72); [O] semantics page: `stateDescription`, `liveRegion` (Polite in most cases; not on fast-updating content) (https://developer.android.com/develop/ui/compose/accessibility/semantics) | Animated changes must not delay the semantic change. Error text appears in `announces` (already); the shake adds nothing to speech. Undo is a notice action: it needs an accessible action and a longer time when a screen reader is on |
| Large text | Fixed heights are minimums; navigation limited to 1.5x (`Accessibility.kt:85-88`) | Button text/height rule (7.21) moves in the wrong direction at large text: the button grows, the ratio falls. Sidebar redesign: label clipping must not hide a label from the tree (the name stays on the item) |
| Focus on TV | Focus first-frame rule; `inert` for the leaving page; the rail is a focus group | Do not wrap focusable controls in `AnimatedContent`. Stepper and switch animate inner nodes only. A shake on a focused field must not move the focus ring separately: apply `graphicsLayer` to the same node as the ring (`Pressable` already draws ring and glow behind the layer scale) |
| Pointer | HoverLabel is for the eye only (`clearAndSetSemantics`, `Controls.kt:462`) | Warm-up changes timing only |
| Contrast | High contrast replaces roles and thickens the ring to 3 dp (`Controls.kt:282,298`) | The 0.97 press scale and fills must not rely on the dim for visibility at high contrast; keep the stronger state layer |

Known, not fixed here: B-044 intermittents (the player's chrome mixes the test clock and the wall clock) mean frame-by-frame tests of new player motion need the clock fix first (CLAUDE.md, "Known intermittents").

## 9. Component inventory

Columns: Exists, File and composable, Variants, States covered, Motion today (exact), Gaps, Improvement, Priority (P1 before 1.0 candidates, P2 should, P3 could).

| Component | Exists | File and composable | Variants | States covered | Motion today | Gaps | Improvement | Pri |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Buttons | Yes | `Controls.kt:335` `Button` | PRIMARY, GLASS, QUIET; icon optional | rest, hover/focus (lift 0.6 of 1.04 or 1.08, ring, glow), pressed (dim 16 %), disabled | `focusChange` 140 ms for lift, dim and glow (`:199-204`) | No loading state, no destructive style, no press scale (decision), no arrow | Add `loading` (label stays, spinner replaces icon) and `destructive` role if the developer wants one; press per row 2 | P2 |
| Icon buttons | Yes | `Controls.kt:376` `IconButton` | round, pill (`width`), glass, `selected`, `compact`, `drawn` | as above plus selected (`ON` 0.18) and expanded | 140 ms; glyph swap instant | Heart on Details lacks `selected`; no toggle primitive | `ToggleIconButton` (section 4), `IconSwap` (section 3) | P1 |
| Text input | Yes | `TextInput.kt:76` `TextInput` | name, address, search, secret, PIN | rest, focus (edge 12 % to 70 %, bg 6 % to 11 %), error (red 1.5 dp), disabled | `lit` 140 ms (`:94`) | No error animation, no counter, no clear, no password reveal; Search is separate | Rows 3 to 5; reveal button; share the Search field's chrome | P1 |
| Search field | Yes | `SearchScreen.kt:238` (`BasicTextField`) | one | focus, clear and keyboard buttons | none beyond focus | Placeholder only | Keep; label via `contentDescription`; add dissolve on clear | P3 |
| Dropdown or select | **Does not exist** | n/a | n/a | n/a | n/a | Choices are `StepRow`, `Tab`, `Button` rows, and player option lists | Not needed unless a settings model asks for one | P3 |
| Menus | Partly | `PlayerOverlay.kt:842` `MenuPanel`, `:925` `AdjustLine`, `:970` `SpeedChoice` | player only | highlighted, selected | Fade (`controlsShow` 180, `controlsHide` 240) | No general context menu; X, Menu and right-click open Quick View (`Controls.kt:160`) | A shared context menu is needed for watched and favourite on cards | P2 |
| Dialogues | Partly | `ProfilesScreen.kt:290` `Confirm`, `ClosesOnBack` (`:303`) | inline panel, not modal | safe answer first | None; appears in place | No modal scrim or focus trap component; each flow builds its own (`ProfileSettings.kt:146` `PinPanel`) | One `Dialog` over `pane()` and `inert` | P2 |
| Drawers and sheets | Yes | `RefluxApp.kt:925-948` (offline sheet), `OfflinePanel.kt`, `RefluxKeyboard.kt`, `FolderPickerPanel.kt` | top-hung, bottom sheet on phone, keyboard dock | open, closed | `sheetEnter` 260 / `sheetExit` 200, travel 1/8 of height (TV fade only, `Motion.kt:71`) | No drag to dismiss | Drag-to-dismiss with spring settle (touch only) | P3 |
| Tooltips | Yes, pointer only | `Controls.kt:451` `HoverLabel` | above or below, beside | one | Appears after 600 ms every time (`:468`); popup glass `MODAL`; no fade written (a `Popup` with no transition) | No warm-up, no fade | Row 11 | P2 |
| Accordions | One | `SourcesScreen.kt:188` `SourceItem`, `:265` | one | expanded, collapsed | 180 ms in, 240 ms out, `expandVertically` | Section 2 row 7; chevron swap | Rotate chevron; avoid first-frame compose | P2 |
| Tabs | Yes | `Controls.kt:560` `Tab`; navigation items `RefluxApp.kt:1378` | pill, compact | selected 0.12, hover 0.06 | Mark travels 260 ms (`Selection.kt:78`); fill 140 ms | Tab surface itself switches instantly when not in a navigation | Share `selectionMark` for season tabs | P3 |
| Steppers | Yes | `SettingsScreen.kt:129` `StepRow` | one | enabled, disabled arrows | none | Row 6 | `AnimatedContent` with direction | P2 |
| Switches | Yes | `SourcesScreen.kt:399` `InlineSwitch`, `:423` `SwitchRow` | inline, row | on, off, dimmed | none (thumb jumps) | No thumb travel; no TOGGLE haptic | Spring thumb, haptic | P1 |
| Sliders | Yes | `Controls.kt:616` `Slider` | volume, timeline | rest, hover, drag, disabled | track 4 to 6 dp and thumb 0 to 14 dp by `focusChange` (`:636-637`) | None noted | Keep | P3 |
| Cards, artwork | Yes | `Artwork.kt:341` `PosterCard`, `:465` `WideCard`, `:106` `ArtworkImage` | poster, wide | hover, focus, offline dim, watched, progress | lift 140 ms; artwork fades in 240 ms (`:122`) | Heart pointer-only; no loading skeleton (placeholder is a title tile) | Section 4 | P2 |
| Progress | Yes | `Controls.kt:534` `ProgressBar`, `:545` `ProgressRing`; `Brand.kt:82` `RefluxLoader` | bar, ring, loader | fraction | Bar and ring unanimated (steps); loader 1.5 s loop after 400 ms | A bar that jumps on update | `animateFloatAsState` on the fraction, spring-free tween 140 ms | P3 |
| Notifications and toasts | Yes | `RefluxApp.kt:942-973` (page); `PlayerOverlay.kt:337-348` (player) | one text line | one at a time, replaced | page: fade and 1/3-height slide, `controlsShow` in, `controlsHide` out (`:956-958`); player: fade only. Duration 4.5 s + 45 ms per character past a short length (`AppState.kt:991-998`, `2106,2111`) | No action (undo), no type, no queue | Action slot; the live region exists (`announces`) | P1 |
| Empty states | Bespoke | section 7.1 | n/a | n/a | none | No shared component, 2 without action | `EmptyState(title, body, action)` | P1 |
| Loading states | Yes | `RefluxLoader` (5 uses), `Brand.kt:82` | n/a | n/a | 1.5 s loop, 240 ms appear, still mark under reduced motion (`:92`) | No skeletons; Home waits 400 ms then shows | Keep the loader for waits only (decision 2026-11-09) | P3 |
| Error states | Partly | `DownloadsUnavailable` (`DownloadsScreen.kt:122`), `Failure` (`PlayerOverlay.kt:1036`), `NoticeScreen`; `Notice` (`:1048`) | page, player | retry where possible | none | No common error layout; colour grey | Share with `EmptyState` | P2 |
| Focus states | Yes | `Controls.kt:279` `focusRing`, `:312` `focusGlow`, `Selection.kt` | ring 2 dp (3 dp high contrast), gap 3 dp, glow 6 rings | focus, directional | 140 ms | Ring is not animated in or out; it appears with the lift | Keep | P3 |
| Hover states | Yes | `Pressable` `hovered && layout.hoverShows` (`Controls.kt:179`) | pointer only | hover lift 1.04 | 140 ms | Hover and focus are separate states by decision (B-042) | Keep | P3 |
| Chips and badges | Yes | `Controls.kt:516` `Chip`; `Artwork.kt:313` `StateMark` | outline, emphasised | static | none | n/a | none | P3 |
| Section header | Yes | `Controls.kt:582` | with action | | | | | P3 |
| Navigation | Yes | `RefluxApp.kt:1175` `NavigationRail`, `CompactNavigation` | bottom bar, compact rail, rail, sidebar, TV rail | selected, hover, busy | section 5 | section 5 | section 5 | P1 |
| Carousel | One | `HomeScreen.kt:335-437` hero; `HeroDots` | auto rotate after a dwell, off with a screen reader or reduced motion (`:346`) | | picture crossfade 600 ms; dot width 200 ms | No drag | none | P3 |

## 10. Recommended order and open decisions

| Order | Item | Needs a decision |
| --- | --- | --- |
| 1 | `MotionPolicy` as the single gate, plus the scan test (section 8); `settling` for size and contrast changes (row 10) | No |
| 2 | `IconSwap`, `ToggleIconButton`, switch thumb, watched and favourite spec (sections 3, 4) | Whether the heart appears on touch and focus (today a pointer-only choice) |
| 3 | Sidebar redesign and its frame test (section 5) | Option (a) or (b) for the page; axis position |
| 4 | Shake, red message, dissolve on clear, stepper direction (rows 3 to 6) | Shake on TV; red message text |
| 5 | Shared `EmptyState` and a call to action for Movies, Shows and a source's library (7.1) | No |
| 6 | HoverLabel warm-up; accordion chevron | No |
| 7 | Press scale (row 2) | **Yes**: against DECISIONS.md line 1045 |
| 8 | 0.97 and the 104 % arrival (row 1) | **Yes**, cosmetic |
| 9 | Button text ratio (7.21) | **Yes**: type scale versus control height |

## 11. Limits of this audit

- Nothing was run: no frame traces, no screenshots of the current build, no device. Two Windows VM images from 2026-12-06 were read. Verdicts on motion are from code, with MOTION.md's own statement that nobody has judged it by eye on a device.
- Not checked in official documentation: `LookaheadScope` and `approachLayout`, `AnchoredDraggable`, default overscroll on each target, a Compose reduced-motion API (none found on the Android Compose accessibility index; `MotionDurationScale` is not on the pages read), `Modifier.overscroll`. Where these matter the row says research required.
- `theme/Glass.kt` was listed but not read line by line; layered shadows (7.20) are therefore unverified.
- The count of 39 middle-dot lines includes lines with several dots; the number of dots is higher.
