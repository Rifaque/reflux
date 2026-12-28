# Beta 6 in development: checks on physical devices, and everyday use

What tests, emulators and virtual machines cannot show, listed by device. It is for the everyday use of Beta 6, which has to show [two days in a row without a new bug](../roadmap/releases/BETA-6.md#stability) before a release is prepared, and for the day it is qualified.

## Which Reflux is which

| | Beta 5 (released) | Beta 6 in development |
| --- | --- | --- |
| Android and Fire TV | "Reflux", from the store | "Reflux (debug)", beside it, with a library, settings and downloads of its own |
| Windows and Linux | Installed; opens the everyday library | A folder that is started with `REFLUX_HOME` set ([how](RELEASE.md#a-development-build-beside-the-everyday-reflux)) |
| Settings, About | `0.9.0-beta.5` and the commit `641bd198` | `0.9.0-beta.5` too, since the version has not changed, and **another commit** in brackets. "modified" means it was built from uncommitted work |

Never open the everyday library with Beta 6: it may change the library's form, and Beta 5 then refuses it. A debug build is slower than a released one, most of all in its first minutes, so its speed is not to be judged against Beta 5's.

What both reach is shared: media folders, and the watch state on a server when both are signed in to the same account.

## When something goes wrong

1. Note the time, the device and what was pressed last. A photo or a screenshot of the whole screen helps.
2. In that Reflux: Settings, About, **Save a support report**, soon after and before it is restarted. It holds the version with its commit, the device, how the last playback went and recent problems; no passwords, addresses, paths or titles.
   - A phone or tablet offers to share it. A television puts it in Download/Reflux on the device.
3. For a crash, a hang or a download that stops, connect the device within a few hours, since its own log is overwritten soon: `adb -s <device> logcat -d > reflux-log.txt`. The log can hold titles and addresses: look through it before it goes anywhere.
4. Copy this:

```
Date and time:
Device and system version:
Build (Settings, About):
What I did:
What happened:
What I expected:
Happens again? (always / sometimes / once)
Beta 5 too? (yes / no / not tried)
Report or picture:
```

Something new is entered in the [tracker](../BETA-BUG-TRACKER.md) under its next free ID. A wish or a preference is written down apart from the bugs.

## Tablet

| Check | How | It is right when | Issue |
| --- | --- | --- | --- |
| The update keeps everything | Install over the debug build that is there; do not remove it | Library, settings and the downloaded film are there | — |
| Downloads after the update | Open Downloads; play the kept film with the network off | It plays, and the page says how much is kept | [B-310](../BETA-BUG-TRACKER.md#b-310) |
| A download moves on the page | Start one and stay on the page with a keyboard or a controller | Focus goes with the line when the copy is finished | [B-337](../BETA-BUG-TRACKER.md#b-337) |
| Finger, then keyboard, then finger | Tap a button in Settings right after using the keyboard | The button does not move from under the finger | [B-297](../BETA-BUG-TRACKER.md#b-297) |
| Search and back | Open a title far down the results, then Back | The results stand where they stood, and no keyboard comes up | [B-339](../BETA-BUG-TRACKER.md#b-339) |
| Upright and on its side | Home, Movies, a title, Settings in both | Nothing cut off or on top of something else | — |
| Subtitles through a whole film | A film with several tracks, from beginning to end, with a few jumps | They stay. If they go, note the time and the film, and connect the device the same day | [B-363](../BETA-BUG-TRACKER.md#b-363) |
| The mini-player | Full player to mini-player and back, upright and on its side | One even movement both ways | [B-370](../BETA-BUG-TRACKER.md#b-370) |
| Mark a film unwatched | Leave, come back, refresh, restart | It stays unwatched | [B-202](../BETA-BUG-TRACKER.md#b-202) |

## Phone

| Check | How | It is right when | Issue |
| --- | --- | --- | --- |
| The home network on Android 17 | Open the new debug build, add or open a server or share at home | Reflux says why it asks, Android asks once, and the server answers. "Not now" is respected | [B-290](../BETA-BUG-TRACKER.md#b-290) |
| The same after a refusal | Refuse, then use the button Reflux shows | It opens Android's settings, and it works after "Allow" | [B-290](../BETA-BUG-TRACKER.md#b-290) |
| One hand | Home, Movies, Shows, Collections, Search, Profile, every page of Settings, upright and on its side | Everything can be reached and read; Collections stands between Shows and Search | [B-343](../BETA-BUG-TRACKER.md#b-343), [B-344](../BETA-BUG-TRACKER.md#b-344) |
| Movement | Scroll Home and Movies, open and close titles, for a few minutes | Smooth. If not: which page, and whether it is better after a day, when Android has compiled the build | [B-206](../BETA-BUG-TRACKER.md#b-206), [B-221](../BETA-BUG-TRACKER.md#b-221) |
| The hero's line | Home with something half watched and something new | The count and the pause are beside the buttons for both | [B-351](../BETA-BUG-TRACKER.md#b-351) |
| Arranging Home | Settings, Appearance, Home: drag a row by its handle, also to the page's edge; tap a row | It follows the finger, the others make room, and Home has the new order after a restart | [B-349](../BETA-BUG-TRACKER.md#b-349), [B-350](../BETA-BUG-TRACKER.md#b-350) |
| Search | Open and close it a few times, upright and on its side | The field opens evenly and can be typed in at once | [B-353](../BETA-BUG-TRACKER.md#b-353) |
| Sharp text | Look at headings and small text on every page | Sharp. If not, a screenshot at full size and the page's name | item 8 of the [backlog](../roadmap/releases/BETA-6.md#the-backlog) |
| A long download, screen off | Start a large one, lock the phone | It goes on, or says why it waits | [B-310](../BETA-BUG-TRACKER.md#b-310) |
| Hold for double speed | Hold anywhere on the picture, playing and paused; let go | It starts and stops at once, only the timeline shows, and a paused film is paused again | [B-365](../BETA-BUG-TRACKER.md#b-365) |
| Hold for double speed, other inputs | Hold Space, a controller's right trigger, a remote's OK, playing and paused; then press each shortly | As with a finger; a short Space or OK pauses, a short trigger does nothing | [B-375](../BETA-BUG-TRACKER.md#b-375) |
| Volume and brightness by finger | In the player, at both edges | As in Beta 5 | [B-316](../BETA-BUG-TRACKER.md#b-316) |

## Television stick

| Check | How | It is right when | Issue |
| --- | --- | --- | --- |
| Movement by remote | Hold a direction along a row and down Movies | Even, without stops. The sidebar's opening and a change of page are known to be a little behind | [B-200](../BETA-BUG-TRACKER.md#b-200) |
| Focus | Every page of the navigation, in and Back | There is always one highlight, and Back goes to where it was | [B-337](../BETA-BUG-TRACKER.md#b-337), [B-339](../BETA-BUG-TRACKER.md#b-339) |
| Playback | A film of an hour or more; options, subtitles, sound, pause, Back, Resume | It plays through, and Resume begins at the right place | — |
| After sleep | Let the stick sleep with Reflux open, wake it | Reflux is where it was, or at Home, and answers | — |
| Size | From the usual seat, Settings, Appearance, Interface size: 100 % (what 90 % was), then 90, 80 and 70 | 100 % is right for the room; at 70 % the text can still be read from the seat | [B-342](../BETA-BUG-TRACKER.md#b-342) |
| Arranging Home | Settings, Appearance, Home: choose a row, Move, a few steps, OK; again, and Back | OK keeps the place, Back puts the row back | [B-349](../BETA-BUG-TRACKER.md#b-349) |
| The outline | Sit where you usually sit; move through Home, Movies, Settings and a title | You always see at once where you are, also on bright pictures | [B-356](../BETA-BUG-TRACKER.md#b-356) |
| Collections in the sidebar | Menu on it | Its menu opens; Move up moves it past a pinned place | [B-348](../BETA-BUG-TRACKER.md#b-348) |
| Home and Movies | Down and up the whole page, away and back | Posters stay; the first way down Home may still catch now and then | [B-340](../BETA-BUG-TRACKER.md#b-340), [B-341](../BETA-BUG-TRACKER.md#b-341) |
| Menu sounds | One press at a time, then hold a direction and let go | A tick for each press; silence soon after letting go | [B-345](../BETA-BUG-TRACKER.md#b-345) |

## Computer

| Check | How | It is right when | Issue |
| --- | --- | --- | --- |
| Sizes on a 27-inch screen | Home, Movies, a title, Settings | Home's first row is whole; the text is large enough | [sizes](../roadmap/releases/BETA-6.md#sizes-at-a-desk-and-on-a-television) |
| The sidebar opening and closing | Home, Movies and Shows, scrolled too: Reflux's name with the mouse, Start with a controller; also again before it has finished | One movement: no black strip, no poster that jumps, and the hints stay | [B-360](../BETA-BUG-TRACKER.md#b-360), [B-361](../BETA-BUG-TRACKER.md#b-361), [B-362](../BETA-BUG-TRACKER.md#b-362) |
| Text | The menus, Settings and the sidebar, on each screen that is used | Curves are smooth, without steps | [B-352](../BETA-BUG-TRACKER.md#b-352) |
| Arranging | Drag rows on Home's page and on Navigation, Collections among them | They go where they are dropped and are there after a restart | [B-348](../BETA-BUG-TRACKER.md#b-348), [B-349](../BETA-BUG-TRACKER.md#b-349) |
| Sizes and outline with a controller | Sidebar open and shrunk, Settings, Search, the Back button of a title | Sizes suit you; the outline is whole and easy to find; mouse and controller never show at the same time | [B-356](../BETA-BUG-TRACKER.md#b-356), [B-357](../BETA-BUG-TRACKER.md#b-357), [B-358](../BETA-BUG-TRACKER.md#b-358) |
| Volume over the picture | Wheel, keys and a controller | The upright bar at the right, as on Android | [B-317](../BETA-BUG-TRACKER.md#b-317) |
| The mini-player | Full player to mini-player and back, in a window and fullscreen, on each screen | One movement both ways, no black or empty frame | [B-370](../BETA-BUG-TRACKER.md#b-370) |
| Hold for double speed, arrow keys | Hold the left mouse button on the picture; with the controls away press Left and Right | 2× at once, back at once; the arrows show the timeline alone | [B-365](../BETA-BUG-TRACKER.md#b-365), [B-366](../BETA-BUG-TRACKER.md#b-366) |
| A controller in the player | Left stick and D-pad: Left and Right, Up and Down; Y and Menu; X during an intro | Seek; volume; options; skip | [B-316](../BETA-BUG-TRACKER.md#b-316) |
| The next episode | Settings, Playback, "Play the next episode" off; watch an episode to its end | The next one is offered and waits | item 25 of the [backlog](../roadmap/releases/BETA-6.md#the-backlog) |
| A long film | Two hours, windowed and fullscreen, with a change of screen or a sleep between | Picture and sound stay together, and Reflux stays open | [B-139](../BETA-BUG-TRACKER.md#b-139), [B-061](../BETA-BUG-TRACKER.md#b-061) |

## Everyday use

Reflux is used for what would be watched anyway. A new build is installed only when a fix is worth having; the commit in Settings, About says which it is.

- Worth doing once: a whole film on the television and on the computer; a season kept on the tablet or the phone and watched away from home; a server switched off and on, another network, a refresh.
- For each thing that is wrong: the device, the page, what was done, what happened, and a picture where one helps. It is entered in the [tracker](../BETA-BUG-TRACKER.md#current-status), put right at once if it is small and safe, or kept for the last fixes before the freeze.

## Known, and not to be reported again

- On the television stick the sidebar's opening and a change of page are a little behind ([B-200](../BETA-BUG-TRACKER.md#b-200)).
- A start is slower until Android has compiled the build, which it does overnight.
- Linux: a crash in the graphics library as Reflux ends, rarely ([B-300](../BETA-BUG-TRACKER.md#b-300)); under niri a new window has to be clicked first ([B-298](../BETA-BUG-TRACKER.md#b-298)).
- Everything in the [Beta 5 guide's known problems](BETA-5-TESTER-GUIDE.md#known-problems) that the [changelog](../../CHANGELOG.md) does not name as put right.
