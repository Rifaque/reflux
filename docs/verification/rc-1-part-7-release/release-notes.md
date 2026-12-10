## What's new in Reflux 1.0.0-rc.1

### Playback & Media

- The player's Episodes list shows the whole season, with the episode playing marked, and lets you change season; on a phone, Previous moved there to make room.
- The technical playback details are no longer one of the player's lists: they are under Advanced, the last tab, as "Playback details", with every input.
- On a phone or tablet, the speeds are a compact grid of choices instead of a long list, and the player's lists are grouped more clearly.
- More chapter names offer Skip intro or Skip credits (such as "Opening Titles", "End Titles", "OP1", or a numbered "01 - Intro").
- On Linux, a film started while the sound server (PipeWire or PulseAudio) is not running now plays without sound instead of not starting, and Reflux no longer takes the sound card for itself in that moment; sound returns with the next playback once the server is back.
- Subtitles can be made larger or smaller, raised, and given another colour, a background, an outline or a shadow, from the last line of the player's Subtitles list; each profile keeps its own. Picture subtitles keep their colours, and styled subtitles keep their own look.
- Subtitles stay where they are when one of the player's lists opens; they used to jump up.
- When the player's buttons leave the timeline too little room beside them (a small window, a long title's episode with Next episode), the timeline gets its own row above the buttons, always at least half the bar wide.
- On Linux, the screen no longer dims, blanks or locks during a film nobody touches; it may again once the film is paused or has ended.
- On Linux with KDE Plasma, full screen fills the whole screen; the picture and the player's controls used to keep the window's size, leaving a strip at the right and bottom edges.
- On Linux, a film paused and then moved to another point no longer leaves the picture black until it plays on.
- Linux with Intel graphics: black dashes and coloured specks no longer appear in the picture. They came in about half of all plays, in films and episodes alike, and stayed for the whole play. Frames in the layout Intel's hardware decoding gives were drawn wrongly on Intel's graphics. Reflux now rearranges those frames, losslessly, before drawing them. Hardware decoding stays on.

### Navigation & Controllers

- With a controller on a computer, up on the D-pad takes "Skip intro" and down opens the player's lists, as on a television; the keyboard's arrows still change the volume.
- With a controller, X takes "Skip intro" (or recap, or credits) while it is shown; elsewhere X still opens Quick View.
- The focus ring of the Search field's buttons and of the mini-player's buttons keeps to the button instead of reaching past the field.
- 8BitDo and other controllers that call themselves a "Wireless Controller" are shown with Xbox letters, and their X and Y do what the letters say; PlayStation symbols are kept for PlayStation controllers.
- Holding B to close the mini-player now fills a ring around its Close button, also while LT hides the hints; let go early and it stays open.
- The mini-player's Play/Pause and Close show focus and the mouse with a slim outline that keeps to the button.
- PlayStation symbols sit in the middle of their circles, in the hints and on the on-screen keyboard, and the keyboard's letters and symbols are sized to their keys.
- With the sidebar shrunk to its icons, resting the mouse on an icon names it beside the icon, and the sidebar's own button says Expand or Shrink.
- On Linux, an 8BitDo pad that reports its buttons only by number reads them as it does on Windows, so its X and Y do what the letters say on both.
- With a controller or a keyboard, the focus outline is whole everywhere and never runs into the control beside it: on a phone's bottom bar, Search's filters, the Sources page, a title's icons and versions. On a phone, what has focus no longer stops under the profile button, and on a television with a controller, Search's field is no longer under the button hints.
- A mouse's click on a button just above a phone's bottom bar no longer goes astray: the page used to move the button out from under the pointer while it was pressed.
- On Android, a controller's D-pad and stick work again after you have touched the screen, and the left stick moves one step for each push instead of two; holding it repeats at the pace of a computer's.
- On a phone, Left or Right at the end of a row no longer drops the focus into the top or the bottom bar.

### Search & Typing

- On Linux (GNOME), after Reflux is brought back to the front, for example by starting it a second time, the field you were typing in takes your keys again without a click.

### Home & Discovery

- Home's top shows up to ten suggestions in turn, with dots to go to any of them, previous and next, and a pause; it never moves by itself with reduced motion or a screen reader, or while you point at it.
- Each profile can hide Home's rows and change their order, from its settings ("Home"), and reset them.
- On a computer, a heart appears on a film's or a show's poster under the mouse, to add it to your favorites or remove it.
- Each suggestion's picture fades into the next.
- Home opens faster on a large library: its rows no longer read every film and show again for each of them. A show with many episodes opens its page faster too.

### Offline

- The Downloads page shows that it is loading, and says when it cannot read your downloads, with Try again; it could stay blank.
- A show's downloaded episodes are gathered under the show, with its poster, how many there are and their size; a film, or a single episode, stays on its own.

### Profiles & Privacy

- A profile's own settings (its name, its PIN, clearing its watch history) are on its Profile page, with switching and logging out; Settings holds only this device's settings and About. Each setting is in one place.
- On a phone, Downloads, Sources and Settings opened from your profile now go back to your profile, where you left it, instead of to Home.
- Entering a profile's PIN with the on-screen number pad, the PIN field and Forgot PIN stay in sight above the pad; on a television the pad used to cover the field and show a second one.
- On Linux without a keyring that Reflux can reach (Secret Service through `secret-tool`), a server sign-in is kept only until Reflux closes and is never saved unprotected; the sign-in form says so and what to install. Sign-ins saved by an earlier version are left as they are.

### Look & Feel

- Settings has an interface size, from 90 % to 150 %, for everything Reflux shows; the picture and subtitles keep their size.
- The on-screen keyboard's corners follow its keys, and its suggestions are shown whole: a long one scrolls into view instead of being cut short.
- With the largest text, Settings' and Sources' options show their names and descriptions whole instead of cutting them short.

### Stability & Sources

- On Windows, Reflux runs as one process that ends however it is closed, so nothing is left running in Task Manager and the installer finds nothing in its way.

### Platforms & Installation

- On Windows, Reflux's first window fits a small screen's work area instead of starting with its title bar above the top edge.
- On Windows, when Setup finds a newer Reflux already installed, its warning has Cancel as the default button; installing the older version over it needs a deliberate choice.
- On a computer, `REFLUX_PLAYBACK_TIMING` in the environment adds how playback keeps time to the diagnostics log, every ten seconds, without file names or addresses, for reporting playback that slows down or goes out of sync.
- An Ubuntu package (`.deb`) for Ubuntu 26.04, beside the Linux archive: it installs Reflux in the menu and dock with its icon, needs `libmpv2` from Ubuntu, and keeps your library when removed.
- Linux, KDE Plasma on Wayland: maximising Reflux, restoring it, or resizing it with the window manager now resizes what Reflux shows with it. Before, the content kept its old size and the rest of the window stayed black.
- On Windows and Linux, Settings can add Reflux to your Steam library with its cover, banner, logo and icon, for Big Picture mode and a Steam Deck, and take it out again. Close Steam first; your other games and shortcuts are kept as they were, and Steam's file is backed up before it changes.

### Known issues

- Windows: Reflux has closed once in the graphics library's native code (Skia, after Direct3D failed while the window was being resized, in a session that had run almost twelve hours). It has been seen once, and the cause is not confirmed; it is not fixed. If it happens, starting Reflux again is enough; the diagnostics log helps if you report it.
- Windows: the installer and the zip are not publisher-signed, so Windows (SmartScreen) may warn before you run them. Each file's SHA-256 and its build provenance are published with the release.
- Linux: the Ubuntu package (`.deb`) is for Ubuntu 26.04 only. On other distributions use the Linux archive (`.tar.gz`), which needs your distribution's libmpv.
- Linux, full screen on a 4K HDMI screen: on one laptop, where the screen is driven by a different graphics chip from the one that draws Reflux, about one frame in 90 was dropped; it has not been measured on other hardware.
- Linux: in a virtual machine (CachyOS in VirtualBox) the sound broke up while Reflux played, most on its first film after signing in. On a physical Ubuntu laptop it did not: the sound was continuous in every play measured, apart from one single 21-millisecond gap in one play. The virtual machine's cause is not known.
- A film at 60 frames a second on a 60 Hz display (59.95 Hz in practice) drops a few frames a minute, which the difference between the two rates requires; on a display faster than the film nothing drops.
- Android phone: with a film in the mini-player, typing in Search can show the video as a strip above the keyboard and no results. It was seen twice on an emulator and has not been tried on a physical phone; closing the mini-player first, or pressing Back, brings the normal Search page back.
- PlayStation DualSense controllers have not been tried on a physical controller; the PlayStation symbols and button layout were checked in software and with other controllers only.

## Install

- Windows: download and run `reflux-1.0.0-rc.1-windows-x64-setup.exe`, or extract the zip and run Reflux.exe; both are the same app.
- Linux: on Ubuntu 26.04, download `reflux-1.0.0-rc.1-linux-amd64.deb` and run `sudo apt install ./reflux-1.0.0-rc.1-linux-amd64.deb`; on other distributions, download the archive and follow https://reflux.rsxdevelops.dev/docs/getting-started (all downloads: https://reflux.rsxdevelops.dev/download).
- Android, Google TV, and Fire TV: from Google Play and the Amazon Appstore; this release has no Android file. See https://reflux.rsxdevelops.dev/download.
- The Windows installer and archive are not code-signed, so Windows may warn before they run. `reflux-1.0.0-rc.1-libmpv-source.tar.xz` is the complete source of the libmpv inside it.

## Verify what you downloaded

```
sha256sum -c SHA256SUMS
gh attestation verify <file> -R Rifaque/reflux --signer-workflow Rifaque/reflux/.github/workflows/release.yml
```

More: https://reflux.rsxdevelops.dev/security
