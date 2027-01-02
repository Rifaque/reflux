# Reflux Input Model

## Goal

Reflux must understand **semantic actions**, not individual controller brands.

Physical input is normalized into actions before reaching product UI.

## Semantic actions

Core navigation:

- NavigateUp
- NavigateDown
- NavigateLeft
- NavigateRight
- Select
- Back
- Menu

Playback:

- PlayPause
- SeekForward
- SeekBackward
- Next
- Previous
- Stop
- SpeedUp
- SpeedDown

System/media:

- VolumeUp
- VolumeDown
- Mute
- Fullscreen

Additional actions may be introduced as features require them.

## Controller families

First-class targets include:

- PlayStation: DualShock 4, DualSense, DualSense Edge
- Xbox: Xbox One / Series controllers
- Nintendo: Switch Pro and other supported devices where practical
- Generic Bluetooth/USB HID controllers
- Android TV remotes
- Keyboard and media keys
- Handheld controls

## Button terminology

Never hard-code Xbox-only button names into the product model.

The same semantic action may be displayed as:

- Xbox A/B/X/Y,
- PlayStation Cross/Circle/Square/Triangle,
- Nintendo A/B/X/Y,
- keyboard keys,
- TV remote symbols.

When the platform can identify the controller family, user-facing prompts should use the appropriate glyphs.

## Adaptive UI

The first meaningful controller input should be able to shift the active interaction mode into a controller-optimized state.

This should be a smooth state transition rather than a destructive mode switch.

Touch/pointer/keyboard interaction should still remain possible.

## Implemented defaults (`core/input`)

- Gamepad buttons are modeled by **position** (`FACE_SOUTH`, `FACE_EAST`, ...). Confirm is south on PlayStation/Xbox and east on Nintendo; cancel is the other one.
- Mappings depend on context: in `PLAYBACK`, confirm is Play/Pause and left/right seek; in `BROWSE` they select and navigate. An open player menu is a browsing context.
- The view/create button (`SELECT`) toggles fullscreen in every context; start/options (or north) is Menu: Sources while browsing, the player's menus while playing. While browsing, the bumpers step through the global destinations (`PREVIOUS_SECTION`, `NEXT_SECTION`; docs/product/NAVIGATION.md). The whole mapping, with its conflict matrix, is under "Controller mapping" below.
- Keyboard: arrows, Enter, Space, Escape/Backspace, `F` fullscreen, `M` mute, `J`/`K`/`L` seek and pause, `,`/`.` speed, `O` the player's lists (a keyboard need not have a Menu key; outside the player it opens the order of a page that has one, as `L` opens its filters, and is only a letter elsewhere), `I` the mini-player and back (`MINI_PLAYER`; with nothing playing, or on a device without a mini-player, it does nothing). In the player, `[` and `]` step to the previous and next chapter (`CHAPTER_PREVIOUS`, `CHAPTER_NEXT`, PLAY-10): the chapter's name is said, Previous within 3 s of a chapter's start goes to the one before, and the last chapter has no next (Next episode keeps its own control). No controller button is given to them. Media and remote keys map directly. Ctrl with `1` to `6` goes to Home, Movies, Shows, Search, Downloads, and Sources (`Key.SHORTCUT_n` → `GO_*`), also from a text field; never from inside the player.
- Modality tracking: a controller button or a stick deflection of at least 50% switches to `DIRECTIONAL`; pointer input must travel 24 dp continuously to leave it; media keys never switch modality. The last controller family is remembered for glyphs.
- A television starts out `DIRECTIONAL` with the `TV_REMOTE` family, and its arrow keys are its remote's (they never make it a keyboard). A controller used on a television is still told apart from the remote, in both directions.
- A remote's keys are named for what they do (OK, Back, Menu), so prompts are only shown for controllers.
- Where loudness is the device's own (`Platform.systemVolume`: Android's volume keys, a television's remote), up and down in the player are not the volume: down opens the player's lists, and up takes what is offered on screen (skip intro, recap, credits). A controller is not a remote (B-316, Beta 6; before that B-132 gave it the remote's map): its D-pad and left stick, up and down, are the volume on every device, its lists are on Y and Menu, and X takes the offer. Where the volume cannot be changed from here (a stick on HDMI) its up and down do nothing. A desk keyboard's arrows are the volume. A desk keyboard has no key for the offer; it is a button for the pointer.
- The volume by moving focus (PLAY-21): with a remote or a controller the lists have one named Volume (Louder, Quieter, Mute), which stays open for the next press. A device whose volume is fixed has none, and nor has a stick or a box on HDMI: there the television does the volume, by the keys of its own remote. With headphones on the stick the list is there.
- A finger on the picture (PLAY-20, PLAY-22): drawn up or down on the right half it is the device's media volume; held still for 200 ms, or pressed with a mouse's first button for 250, it plays at 2× until it is let go, a paused film too, and the speed and the pause there were come back (B-365). After 2.5 s the timeline leaves the picture and the speed stays (B-393). [Every other input](#held-keys-m10) has the same hold. A drag that begins within 32 dp of a side or 56 dp of the top or bottom is the system's; a hold may be anywhere. There is no brightness gesture.
- A jump (PLAY-23) is shown on the timeline where it lands, for every input: "+10", adding up while presses follow within a second, and never more than the position moved.
- A television shows no Back arrow: the remote's Back is the way back, and an arrow for it would only be one more stop.

## Event priority (Beta 2 Phase 2, B-025)

An input goes to the first of these that wants it (the interaction contract; [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md), "Interaction contract"):

1. **The active text editor.** This is a field with focus, or the Reflux keyboard bound to one.
   - It takes every key that types or edits: characters, Backspace, Delete, Enter, Space, Left/Right, Home/End. The one exception is a remote's or a controller's Left with the caret before the first letter (or the field empty): it has nothing to move, so it leaves the field as from any other control, toward the navigation (`SearchFieldLeftTest`). A keyboard's Left stays the caret's.
   - Every field reports its own focus through `Modifier.textEntry`, and no screen sets `textInputActive` (B-019 to B-021).
2. **The active modal**: the Reflux keyboard, the profile gate, the folder picker, the offline sheet, a confirmation. Back closes it, or steps back inside it, and no destination, section or Menu acts while it is open.
3. **The focused control.** Select activates it.
4. **The destination.** This covers its own meaning for a direction or Back.
5. **Global.** Destination shortcuts, sections, Menu, fullscreen and the mini-player.

These keys have stated exceptions:
- **Escape** (or a controller's cancel) in a focused field lets go of the field. The next press is Back. This is not so on a television, whose Back has already put the on-screen keyboard away, nor for touch.
- On a **touchscreen**, the system keyboard takes the first Back. The next Back navigates, rather than letting go of a field the viewer cannot see has focus (B-036).
- **Phone, in Search:** Back puts the keyboard away (the system's), then clears the search, then leaves. Moving the results by hand puts the keyboard away too and keeps what was typed. Settings' search is cleared by Back before the page is left.
- **Undo:** while a notice offers Undo (a favourite removed, an entry unpinned), a controller's X, a remote's or keyboard's Menu and Ctrl+Z (Command+Z on a Mac) take it back; in a text field Ctrl+Z is the field's, for as long as it is offered. They do what they did before when nothing is on offer. A controller's Start never undoes.
- **Up and Down** leave a one-line field.
- **A value among steps** (Interface size, Menu sounds volume, Update channel) has Left and Right to itself, from a keyboard, a remote and a controller, and stays focused at its first and last step (B-311). Up, Down, Back and Y leave it. A control says that it has steps with `Modifier.stepsWithDirections`; a key handler of its own is never reached.
- **Ctrl+1 to 6** stay global while typing.
- **Tab in a panel** goes round: from the last control to the first, and back with Shift. A direction stops at its edge.
- **Media keys** always reach what plays.

## Text entry by input (B-023)

- **Touch:** the system keyboard.
- **Physical keyboard:** typing into the field.
- **A mouse on a Windows or Linux desk (B-051):** the keyboard button beside Search's field opens the Reflux keyboard; keys are clicked. No other platform shows the button.
- **Controller, or any remote (television included):** the **Reflux keyboard**. Confirm on a focused field opens it; a remote opens it with OK, on release. The system keyboard is kept away under directional input and on a television, so a remote never depends on its lifecycle (B-004).

The Reflux keyboard's layout and controls:

| | |
| --- | --- |
| Layouts | General text and search; a name (its first letter capitalised); an address (`:` `/` `.` `-` and `http://` on its first page); a password (masked); a PIN (a number pad) |
| Keys | A controller's grid (B2-013), in an Xbox keyboard's order: digits and letters in ten columns; at their right Backspace, Clear, the cursor, Close; along the foot Shift, &123, a long Space (an address has `http://` and `.com` beside it) and Enter. A remote, which has no buttons for these, reaches them there. Down goes to the key that is under the one chosen |
| Controller | As on an Xbox's keyboard (the owner's CachyOS audit brief, 2026-11-24): D-pad: choose a key. A: type it. B: close (the text stays). X: erase. Y: space. LB/RB: move the cursor. **Left stick pressed (LS): Shift** (once, then locked, then off). **LT: numbers and symbols** (&123) and back. Start: Enter, which is the field's own action. RT has no meaning here. Each is marked on the key it presses; on a phone, whose keys have no room, and for the PIN pad's Close, beneath the keys. The page's hints step aside while it is open |
| Above the keys | Title suggestions while searching, each title whole, in a strip that scrolls sideways when they do not all fit and brings the one a controller lights into sight, divided from the keys by a hairline (RC 1 Part 2, Q2; `AdaptiveKeyboardTest.longSuggestionsStayWholeAndTheLitOneIsBroughtIntoSight`). The panel's corners are concentric with its keys' (a key's 8 dp radius plus the panel's 10 dp padding, 18 dp), and the text preview takes the keys' radius (Q1). The text with its cursor (masked for a secret) only where the keyboard would cover the field typed into; where the field is in sight (Search's own field at the top) it is not repeated, and is only said to a screen reader (CACHY-005). A physical keyboard still types into the field underneath |
| Large text | Keys grow with the system's text size, as wide as the window and to a little over half its height. Where a word does not fit beside its button's picture, the buttons are said beneath (B-111) |
| Size and place | Docked at the foot of the window, as console and television keyboards are, and as wide as its keys (about 690 dp at a desk, 620 dp on a television), so the results above and beside it stay in sight. A dropdown under the field was considered and not taken: on Search it would cover the first results, and fields lower down (sign-in) would leave it no room (DECISIONS.md, 2026-11-24). The PIN pad is its own three-key-wide pad, never a share of a full keyboard's width (CACHY-006); over the profile gate, the gate keeps its field and buttons in the room above the pad, so the pad never repeats the field (B-134). Placing the keyboard under its field was prototyped and measured again in RC 1 Part 2 (C1, test-only); docked stays unless the developer decides otherwise |
| The cursor | Where LB/RB (or the cursor keys) put it, in the keyboard's box and as the field's own caret; it goes to the end only when the field shows other text (a refused character, a physical keyboard's edit) (B-054). Held X erases on, held LB/RB move on |
| By modality | Under directional input or on a television the chosen key is lit (white). A pointer or a finger lights none: a pressed key sinks and brightens briefly, and a hovered one brightens a little (B-051). Picking up a controller lights its key again |

## Controller mapping (B-039, B-012)

What each button means in each context. A button gets a meaning only where one is useful and conflicts with nothing. Hints name only what is available now: while browsing, Select, Back (where there is somewhere to go back to), Y Sidebar (where the navigation is beside the page), Start Shrink sidebar or Expand sidebar (where there is a sidebar), with the mini-player up RS Full player, RT Close player and Back · hold to close player (B marked to hold: its circle fills as a ring while held, a small ▼ above it), and last LT Hide hints. The player's hints end with LT Hide hints too. Hidden, no hint stays, LT's own included (B-067, the owner's walk of 2026-11-20); LT brings them back, and the choice is kept, for browsing and the player alike. Keys are drawn outlined in their controller shapes; hints that come and go open or close in place on one short ease (B-055).

| Button | Browsing | Player | Reflux keyboard | Profile gate, panels |
| --- | --- | --- | --- | --- |
| A (south; east on Nintendo) | Select | Play/pause | Type the chosen key | Select |
| B (east; south on Nintendo) | Back; **held** (700 ms) with the mini-player up: close the player (B-052) | Back (to the mini-player where there is one) | Close the keyboard | Back / close |
| **X (west)** | **Undo**, while a notice offers it; otherwise **Media Quick View** of the focused film or show (F-P3); nothing where no film or show has focus | Takes the skip on offer (intro, recap, credits); otherwise nothing | Erase | Closes Quick View |
| Y (north) | **Sidebar and back** to the exact item left (F-P2) | The player's lists (Menu) | Space | Nothing |
| Start / Options / Menu (≡) | A controller's Start: **the sidebar between its full width and its icons alone**, focus staying where it is (F-P1, the owner's CachyOS audit brief, 2026-11-24); where there is no sidebar (a tablet's rail, a television's, a phone) it opens Sources, as before. A **remote's or keyboard's** Menu: Undo while a notice offers it, otherwise Quick View on a focused film or show (F-P3), and nothing elsewhere: it never leaves the page (B-212) | The player's lists | Done | Closes Quick View |
| View / Create / Select | Fullscreen | Fullscreen | Nothing | Nothing |
| LB / RB | Previous / next destination | Previous / next item | Cursor back / forward | Nothing |
| LT / RT | **LT hides or shows the hints** (B-055); **RT closes the mini-player** while it is up (B-052), else nothing | **LT hides or shows the hints** (B-067); **RT held is double speed** (B-375) | LT: numbers and symbols; RT nothing | Nothing |
| D-pad, left stick | Move focus | Up/down: volume (a remote's: the offer to skip, and the lists); left/right: seek | Choose a key; **the left stick pressed is Shift** | Move focus |
| Right stick | Nothing; **pressed** (RS / R3) with the mini-player up, the full player again, from wherever focus is (B-068) | **Scenes** (B-029): left/right past a dead zone moves through the version's previews, a picture a step (10 s a step where it has none), faster held and further pushed; **A goes there, B stays** (no hint spells it out: B-069); left/right then fine-tune; idle for 8 s or the controller lost, it ends without seeking | Nothing | Nothing |

**Conflicts checked:**
- **Text input:** no browsing or player meaning reaches a focused field; the keyboard is its own context.
- **Playback:** the player's meanings are unchanged.
- **Back:** B is Back everywhere, and closes the innermost thing first.
- **Remotes:** a remote has no X, Y, bumpers or triggers, so everything above is also reachable with the D-pad, OK and Back (the keyboard's bottom row; Sources from the navigation).
- **Platform conventions:** confirm and cancel follow each family's own.
- **F-P2 (decided on the Windows walk, 2026-11-19):** Y toggles the sidebar. With a phone's bottom bar there is no sidebar, and Y does nothing.
- **F-P1 (the owner's CachyOS audit brief and correction, 2026-11-24):** Start (≡) shrinks the sidebar to its icons and back, without moving focus. **Y never shrinks it:** Y only moves focus into the sidebar and back to the item that was left. With a pointer, a finger or a keyboard, **Reflux's name at the head of the sidebar** is the toggle ("Reflux, shrink sidebar" / "Reflux, expand sidebar"); shrunk, the mark alone stays there to bring the sidebar back, and there is no other button for it. Only the sidebar shrinks: a tablet's rail already shows its names beneath small icons (and its name still goes Home), a television's rail is icons until it has focus, and a phone keeps its bar or compact rail; there Start still opens Sources, which a remote's Menu also does off a card. The choice is kept across restarts. Sources is always in the navigation.
- **The mini-player (B-052):** while it is up and nothing is over it, B waits for its release (a short B is Back, a held one closes the player, never both), and RT closes it. View stays fullscreen (the owner's choice). A remote's Back held, and its Stop key, close it too.
- **Held buttons:** directions repeat; on the Reflux keyboard so do Erase (X) and the cursor (LB/RB) (B-054). A, B and the rest never repeat on the desktop; Android repeats held keys itself.
- **Arrival focus (B-053):** a page opened from an item (Details) arrives on its main action (Play, Resume, Play episode; the first action beside it where nothing can play) under directional input or on a television, never for a pointer or a finger, and never playing by itself.
- **Phase 3 (implemented):**
  - **Quick View (F-P3)** opens from a focused film or show's card with X, a remote's or keyboard's Menu, a pointer's right-click, or a long touch. It opens on Play (or Resume), and Back, X, Menu or a click outside closes it, focus returning to the card. With nothing to show (a setting, a button) X and Menu do what they did: nothing, and Sources.
  - **Menu and Sources, reconciled:** a controller's Start is never a context key: it shrinks the sidebar where there is one (F-P1) and opens Sources where there is none (OD-3, 2026-12-01); a remote has no Start, and its Menu on a card is the card's context. Sources stays reachable from a remote through the navigation and from Menu anywhere else.
  - **Long press of OK** is not a Quick View trigger: Reflux acts on OK when it is pressed (the interaction contract, B-025), so a long press would first open the card. A remote's Menu is its way in.
  - **The right stick (B-029)** has a meaning only in the full player. A scene navigation never moves playback until A; the D-pad's seeking and the player's other buttons are unchanged outside it. Its Up and Down have none, and are not to be given one: they are kept for the brightness planned for 1.1.

## Haptics (F-001, F-002)

Everything felt goes through one gateway (`Haptics`). Its events are `CONFIRM`, `TOGGLE`, `BOUNDARY`, `NAVIGATE` and `ERROR`, and each has a minimum interval.

- **Interface haptics:**
  - **Off by default.** They act only on a touch, and only once the viewer has turned them on in Settings.
  - The toolkit's own haptics (text selection) go through the gateway as well.
  - A controller never makes the device vibrate.
- **Controller rumble:**
  - **Off by default** (F-006, the owner's decision of 2026-11-30; on by default from 2026-11-19 until then). The viewer turns it on in Settings, and the choice is kept both ways. A choice never made is off; an earlier version kept "on" as nothing at all, so a viewer who had turned it off and on again has to turn it on once more.
  - Only on a controller with motors: XInput on Windows; on Linux the kernel's force feedback (`FF_RUMBLE` on the controller's event device, where the session may write to it); an `InputDevice` vibrator on Android.
  - Its events: a light tick on each move (`NAVIGATE`, at most every 300 ms), a confirmation when Select takes effect, a firmer tick at a boundary (at most every 450 ms), and an error (a wrong PIN).
  - It stops at once when the controller disconnects, when Reflux is no longer the application in use, when it is turned off, and on close.
- A test fails if anything reaches a vibrator, a controller's motors or the toolkit's haptics outside the gateway's platform halves.

## Television remote

A remote has a D-pad, OK, Back, and sometimes play/pause, rewind, and fast-forward. Everything is reachable with the first three.

- Browsing: the D-pad moves focus, OK activates, Back goes back one step. The navigation is a rail on the left: Left from the page's first column enters it on the current destination, Up and Down move one destination at a time with no other stops, OK goes there, and Right returns to where focus was in the page. Back on a destination's own page goes to the rail first, then to Home, and from Home leaves the app.
- Player: OK plays and pauses (or accepts the next episode, or answers "still watching?"); left and right seek; down opens the lists, where left and right change list, up and down move, OK chooses, and Back closes; up skips an offered intro; Back leaves. The season's episodes, the one playing marked, are in the first list (Episodes), since a remote has no key for the episode before or after. The last list, Advanced, leads to the playback details with OK, and Back returns from them to Advanced (docs/product/PLAYBACK.md, section 19). Media keys do what they say.
- Home's hero: with focus on its buttons, Right from the last one reaches "Next suggestion" in one press and OK steps to the next; the marks are not stops on the way, and Left from "Next suggestion" goes back along them.
- Search: the field has focus on arrival and OK opens the Reflux keyboard (since Beta 2 Phase 2; before, the system's television keyboard); Back puts the keyboard away, down reaches the results, and Back from the field goes back.
- Choosing a folder: OK goes into a folder or uses the open one, Back goes up one folder and out from the top.
- Connecting a server or a share: a page arrives on its first field. Up and down move between the fields and down from the last one goes to Connect; a field's keyboard (the Reflux keyboard, since Beta 2 Phase 2) opens only when OK is pressed on it (on release, so the keyboard never receives the press), and Back puts it away. Done goes on to the next field, or connects from the last.
- The mini-player (a handheld's): Back held closes what plays, and so does Stop (B-052).
- Sources: Menu opens them from anywhere while browsing. Down from an open source goes to its first control (its switch), never straight to Remove.

## Desktop shell

- Keys are taken once, at the application level, normalized to `Key`, and handed to the experience layer. This works whichever native window has focus, including the video surface.
- While browsing, navigation actions move toolkit focus and Back unwinds navigation; while playing, the same keys are playback actions. With what is playing in the mini-player the viewer is browsing: the keys are the page's, and only what a page has no use for (media keys, mute, the volume keys, `I`) still reaches the session. While a text field has focus, only Escape and Down are taken, so typing is never read as shortcuts.
- The player is operated by its keys: on a desktop its controls are in a window that never takes keyboard focus (that is what keeps keys working over the video surface), so its buttons are not Tab stops, and every one of them has a key. Tab does nothing while playing, or it would walk the page behind the video. An open list takes the arrows, Enter, and Escape.
- Tab walks a page in the order it is built, the page before the sidebar drawn beside it; an open panel holds Tab until it closes, and hands focus back to what opened it at once.
- Keys with Ctrl, Alt, or Meta held are left to the system, but for Reflux's destination shortcuts (Ctrl or Command with `1` to `6`) and Undo (with `Z`). `F11` is fullscreen alongside `F`.
- The pointer: hover and focus are one "active" state; rows page with arrows that appear under the pointer; the wheel scrolls pages and is the volume in the player; a click on the video pauses and a double click toggles fullscreen; on Windows the mouse's back button is Back. An icon the pointer rests on says what it is, and in the player which key does the same ("Pause · Space"); the label goes once the icon is pressed, and is never shown for touch, a remote, or a controller.
- Controllers are read by the shell and enter the same semantic path as keys (decision log, "Desktop controllers through platform APIs"):
  - Windows: XInput (Xbox family) and the joystick API (PlayStation, Switch Pro, generic HID pads).
  - Linux: the kernel joystick interface, with button meanings taken from each device's capabilities. A stick is at rest where it was found until it is moved; controllers Steam asks a program to leave alone are left alone.
  - One press is one step, however many say it (B-293): a second controller or a key that says the same within 90 ms is an echo, compared by meaning (confirm, cancel, a direction).
  - A page opened with a controller starts focused, as on a television; with a keyboard the first arrow starts it.
  - A press acts once; a held direction repeats; the left stick is a D-pad once clearly deflected.
  - Buttons act only while a Reflux window is the active window.
  - Only devices with buttons and a stick count as controllers, and whatever is held when one appears is not a press.
- With a controller in use the navigation bar and the player show what the buttons do, labelled for that controller's family (Cross/Circle, A/B, ...). The first directional press on a screen focuses its main action; coming back to a screen returns focus to the item that was opened from it; focus that scrolls a page stays clear of the navigation bar; the sources panel keeps focus until it is closed.
- Confirm on a controller activates the focused control through the experience layer, because there is no key for the toolkit to handle.
- Media keys (play or pause, next, previous, stop) are read on Windows while a Reflux window has focus: the toolkit gives them no key code and the system's virtual-key in an event's `rawCode`, which the shell normalizes to `Key.MEDIA_*` (probe P3, VERIFICATION.md); `InputMapping` already says what they mean, and they reach what plays in the mini-player as before. The volume keys are the system's and are not read. Media keys while Reflux is not the focused window (the system's transport controls) and on Linux are V1.x. Controller support is exercised from the reader interface upward and against the platform APIs; real hardware has so far only supplied devices that are *not* controllers (which found two defects). A session with a physical Xbox or PlayStation controller is still owed, and `PhysicalControllerTest` walks a person through it.

## Back (M10)

Back is one semantic action with one derivation (`AppState.backRoute`; docs/product/PLAYBACK.md, section 18). A panel opened in place on a page closes first: a confirmation, a rename, a PIN panel, or adding or deleting a profile. Its first control took focus as it opened, for input that shows focus, and focus goes back to what opened it (B-060). With a keyboard, Escape in such a panel's field first lets go of the field, then closes the panel, then leaves the page. On Android the shell enables one handler to match it and none at the root, so the system's own Back runs there; a controller's cancel button at the root is given to the system's Back as a remote's is; Escape, Backspace, a mouse's back button and a controller's cancel are the same action on a desktop.

## Held keys (M10)

A held seek key (a remote's, a keyboard's) is one seek: down is the ten-second seek at once; repeats move a shown target faster the longer the key is held (10, 30, then 60 media seconds per second); one seek is made on release. The shells say which presses are repeats and when a key is let go (`AppState.onKey(key, repeat)`, `onKeyReleased`); the semantic actions are unchanged. With the controls away a seek shows the timeline alone and what it moved (B-366).

**Double speed is one hold** (B-375, 2026-12-28), whatever holds it:

| Input | Held in the full player | Pressed |
| --- | --- | --- |
| Finger | The picture, 200 ms | Shows or hides the controls |
| Mouse | The first button on the picture, 250 ms | Play and pause |
| Keyboard | Space, 200 ms | Play and pause, as it is let go |
| Controller | RT, 200 ms; pulled at 40 % of its way, let go at 25 % | Nothing |
| Remote | OK, 200 ms | Play and pause, as it is let go |

- The film plays at 2×, a paused one too. Only the timeline is on the picture, with one sign on it.
- What there was comes back when the last of them lets go, or at once with another command, another window, the mini-player, a device that is gone, the end or a failure. A speed chosen during the hold ends it and stays; a pause then is of the film as it was before.
- It begins only over a bare picture. In a list, over a failure, in the scenes and with Up Next on screen the same keys are what they always are, at once.
- K, Enter at a desk and a controller's confirm button play and pause as they go down.

## Configuration

Users may eventually override mappings, but sensible controller mappings must work without configuration.

Controller support is a product capability, not a compatibility checkbox.

**Note (2026-11-13).** Back in the player on a device with a mini-player is "step aside", not "stop"; held seek on a physical remote is still unqualified (none was available).
