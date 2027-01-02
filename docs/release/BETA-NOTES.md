# Reflux Beta Notes

What's new in each beta, written for the people testing it. The complete list of changes is [CHANGELOG.md](../../CHANGELOG.md) (the stores' "What's new" comes from it); the programme and its gates are [BETA.md](BETA.md); tracker IDs are kept out of these notes on purpose.

## Beta 6 (`0.9.0-beta.6`, 2 January 2027)

**Windows and Linux** are on the website's [Download page](https://reflux.rsxdevelops.dev/download) (a GitHub pre-release). **Google Play and Fire TV:** being prepared for the invited testers; until then they have Beta 5. How to join, install and report: [the guide for testers](https://github.com/Rifaque/reflux/blob/main/docs/release/BETA-6-TESTER-GUIDE.md).

### Highlights

- **Fire TV and Android TV keep up with the remote.** Home, Movies and Shows move much more smoothly, and Reflux starts sooner.
- **Double speed while you hold:** the picture, Space, a controller's right trigger, or a remote's OK. After a moment nothing is over the picture. Let go, and the film is as it was.
- **Arrange Home by dragging its rows.** Recently Added fills the page, and you choose how often the large picture changes, or that it stays.
- **Downloads carry on after a break,** say about how long is left, and each title says where its download stands.
- **One clear outline** shows what is selected with a remote, a controller or the keyboard.
- **The player** is smaller and lower, and its lists stay in their panel.
- **Windows and Linux: updates from inside Reflux.** It looks when it starts and once a day. It downloads and installs only when you ask.
- **Android: sound and picture go on together after a pause,** and headphones that go or come no longer make the film jump. Android 17: Reflux asks before it reaches your home network.

### What to try

- On a phone or a tablet, with its speaker and with Bluetooth: pause a film ten times and go on. Are the lips right each time?
- On a television: hold a direction through Movies. Is the remote quick, and do you always see what is selected?
- Hold for double speed, on a film and on a paused film.
- On a phone: take your earbuds out during a film and put them back. Does it go on from where you were?
- Start a long download, put the device away, and come back.
- Arrange Home, close Reflux, and open it again.
- A film with several subtitles in one language: choose the second, leave, and come back.
- A controller, on any device: the trigger, the volume by Up and Down, and the volume bar.

### Known issues

- **Windows and Linux:** Beta 5 and earlier do not update themselves. Download Beta 6 once. From then on Reflux can do it. Until its list of releases is on the website, "Check for updates" says that it found none.
- **Android and Fire TV:** a download whose only sound is AC-3, E-AC-3, DTS or TrueHD plays without sound on a device that cannot decode it. Reflux says so when the download starts and when it plays. When streaming, a Jellyfin server converts the sound; Reflux does not ask Plex to.
- **Fire TV:** the first way down through Home after a start, and a change of page, can still lag a little. With some stereo Dolby Digital Plus sound, a jump into a film's last seconds ends it.
- **Linux:** Reflux crashed twice in testing as it was closing. Orca cannot read Reflux. Under niri a new window takes keys after the first click. One tester saw playback slow down with the sound ahead: one cause is fixed, and we do not know whether it was that one.
- **Windows:** not signed by a publisher, so Windows may warn. Above 100% scaling the window can be made too small. Narrator cannot read Reflux; NVDA and JAWS can.
- **Android:** when the sound moves to other headphones or a speaker, the film can stand still or fall behind for one to three seconds. Then it goes on from where you were.
- **TalkBack on a tablet** reads a new page from the navigation. Touch the page to go to it.

## Beta 5 (`0.9.0-beta.5`, 26 December 2026)

**Windows and Linux** are on the website's [Download page](https://reflux.rsxdevelops.dev/download) (a GitHub pre-release). **Google Play:** 90038 since 2026-12-27, on Closed testing - Alpha, for invited testers. **Fire TV:** 90038 since 2026-12-27, in Live App Test 1, for invited testers. How to install, the known problems by platform and how to report one: [the guide for testers](https://github.com/Rifaque/reflux/blob/main/docs/release/BETA-5-TESTER-GUIDE.md).

### Highlights

- **Fire TV: films keep playing.** Reflux no longer pauses when the television changes its sound format, and a film with Dolby sound goes on after a jump.
- **Settings by subject.** Appearance, Playback, Audio, Subtitles, Downloads, Sources, Notifications, Privacy, About. Each page says what is yours and what is the device's. Everything you had set is kept.
- **Downloads you can take along.** Choose several, export them to a folder, or share them with another app on Android. The copies in Reflux stay where they are.
- **Your places in the sidebar** stand apart, with a menu of their own and artwork from their own titles.
- **Sort, filter and find** are three icons on a library's page.
- **Reflux Setup for Linux:** one file that installs, updates and removes Reflux in a window. It and the archive are now the only Linux downloads.
- **Linux with niri:** Reflux takes the size and scale it is given.
- **The player's controls** have a calmer order, a volume you can see, and a sign on the timeline for every jump. On a phone or a tablet, draw a finger up or down the right half of the picture for the volume, and hold the picture for double speed.
- **A controller on Linux** acts once for each press, with Steam running too.
- **Windows:** a click on the player makes Reflux the active window, so the arrows go to it.
- **Collections** come from your Jellyfin or Plex server, or are a film series Reflux knows. Nobody has to make them, and none is there twice. Those you made before are kept.
- **Recently Added** holds everything of the last seven days, and at least eight titles where your library has them.
- **A show's page belongs to its episodes:** larger pictures, their length, date and description, and the next one marked.
- **Sources and pinned places** are easier to read.
- **Sign-ins from early versions** leave no trace in your library's file once they are in secure storage. On Linux without a keyring, Sources says which are unprotected and what you can do.

### What to try

- On a Fire TV: a film with Dolby sound, with many jumps, pauses and a change of the television's sound output.
- Export to a USB drive or a card, and stop one halfway.
- The largest text size on Settings and Downloads.
- A controller on Linux: say which controller, which desktop and which package you use.
- The volume by finger and the hold for double speed, on a phone and on a tablet.
- Collections with your own server: are its names and films right, and is anything there twice?

### Known issues

- **Several apps with sound at once** (some Xiaomi tablets): with that setting on, the tablet does not tell Reflux that another app began to play, so the film goes on.
- **Android 17:** if you had one of the first builds of Beta 4, Android may still block your home network. Reflux now says so and opens its settings page: Permissions, Nearby devices, Allow, once.
- **Linux, from a Beta 4 Flatpak:** its library is in the Flatpak's own folder and is not brought over; Reflux from Setup starts with a new one.
- **Linux under niri:** a new window takes keys only after the first click in it.
- Export is not offered on Fire TV, which has no folder picker.
- A Fire TV Stick on HDMI has no volume of its own to set, so the player offers none there: the remote's volume keys work as before.
- Subtitle files kept beside a film are not exported with it.
- Fire TV plays DTS and TrueHD without sound where nothing connected takes them, and says so.

## Beta 4 (`0.9.0-beta.4`, 24 December 2026)

**Out for testers since 24 December 2026.** Windows and Linux are on the website's Download page (a GitHub pre-release). Android, Google TV and Android TV are on Google Play's closed test, build 90037. Fire TV is on Amazon's Live App Test, build 90036. How to install, the known problems by platform and how to report one: [the guide for testers](https://github.com/Rifaque/reflux/blob/beta-4/docs/release/BETA-4-TESTER-GUIDE.md).

**Where Google Play stands (20 December 2026).** Google looked at Reflux's application for production on 12 December and did not grant it: the app needs more testing first. It asks for at least 12 testers for 14 more days; 12 are opted in, and 8 of the 14 days are done. Staying opted in, using Reflux and saying what you find is what moves this forward. The next application waits until Beta 4 has been tested and there is feedback, and changes made because of it, to report.

### Highlights

- **Navigation by your own places.** Pin whole sources, libraries or folders, give each a mark, reorder, hide or remove them in Settings > Navigation. On a phone the bar keeps Home, Movies, Shows and Search and gives its fifth place to the pin you choose, to Collections, or to nothing.
- **Downloads keep going** with Reflux out of sight, and "On this device" in a library's filter shows what you can watch without a connection.
- **New in your library.** Turn notifications on and Reflux tells you, in your own profile, when new films and episodes arrive; quiet hours keep it silent when you want. It is off until you turn it on.
- **Updates on the desktop.** Home and Settings say quietly when a new Reflux is out, and what changed.
- **Motion that explains itself.** Menus grow from what opened them, pages arrive from where you went, and posters come in from their placeholders. With reduced motion on, nothing moves.

### What else to try

- A show's page at 1280 pixels and wider: the season and the show's facts stay beside the episodes as you scroll.
- Identify > Choose artwork: pick a work's poster from what its sources and the catalog offer; it stays through refreshes.
- Chapters: `[` and `]` jump between them on a keyboard.
- A profile with a PIN can ask for it again after 15 minutes without use (or the time you choose), never while something plays; on Android 13 and later the recent apps' picture shows nothing of it.

### Known issues

- **Android 17:** if you had an earlier Beta 4 and Reflux cannot find your server at home, allow it once: Android's Settings, Apps, Reflux, Permissions, Nearby devices.
- By platform and severity: [the guide for testers](https://github.com/Rifaque/reflux/blob/beta-4/docs/release/BETA-4-TESTER-GUIDE.md#known-problems). Complete: CHANGELOG.md, 0.9.0-beta.4.

## Beta 3 (`0.9.0-beta.3`, 2 December 2026)

**Released on 2 December 2026**, through the same channels as Beta 2. Windows and Linux are on the website's Download page (a GitHub pre-release), Fire TV is on Amazon's Live App Test, and Android, Google TV and Android TV are on Google Play's closed test. Your version is under Settings → About Reflux.

### Highlights

- **A Windows installer.** It installs for you alone, with no administrator, puts Reflux in the Start menu and updates it in place. It never touches your library. The zip is still there if you prefer it.
- **Moving feels like moving.** Pages show where you are going: deeper and back, along the sidebar, a poster carried to its page. With reduced motion turned on in your system, nothing moves at all.
- **A keyboard like a console's.** The controller's on-screen keyboard has a long Space, Enter, Shift and symbols along the foot, with the buttons shown on the keys they press. The PIN pad matches, and with large system text every key grows to stay readable.
- **Soft sounds as you move** with a controller, a remote or the arrow keys. They never play while something plays, and Settings turns them off.
- **One Reflux.** Launching it again brings the open one forward, even if it is stuck, and closing it always closes it.

### What else to try

- Quick View: open it with the mouse, then use a controller or the arrows. On a TV, Back returns you to the title you opened it on.
- Linux: the picture is drawn in Reflux's own window, with the controls over it. Reflux names its windows so docks show its icon, and `bin/install-desktop-entry` adds it to your applications menu.
- Jellyfin: what you watch on one device continues where you left it on another.
- Controller rumble is now off until you turn it on in Settings. If you had it on, turn it on again.

### Known issues

- Windows: the installer and the zip are not publisher-signed yet, so Windows may warn once.
- Linux: Reflux needs your distribution's libmpv (one command, given when you first play).
- The complete list of changes is in CHANGELOG.md under 0.9.0-beta.3.

## Beta 2 (`0.9.0-beta.2`, 22 November 2026)

**Out for testers.** Windows and Linux: the website's Download page (a GitHub pre-release). Fire TV: Amazon's Live App Test (live since 22 November; update through your invitation). Android, Google TV and Android TV: Google Play's closed test, once the build is uploaded and Google's review passes; until then Play still offers Beta 1. Your version is under Settings → About Reflux.

### Highlights

- **See where you're going.** Move along the timeline, hold a seek key, or push the right stick, and Reflux shows the scene at that moment, wherever your Jellyfin (10.9 or later) or Plex server has made scene previews.
- **One way to use a controller, everywhere.** The same buttons do the same things on every screen, with your controller's own symbols on the hints, and a quick view of any film or show on X.
- **Typing without a keyboard.** Reflux has its own on-screen keyboard for controllers and remotes, and on Windows and Linux it turns into a full keyboard in your own layout when you pick up the mouse.
- **A Home that's yours.** The featured title is what you're watching or one of your best unwatched titles, changing day by day, instead of the first one alphabetically.

### Playback

- Scene previews on the timeline, with the time, from Jellyfin and Plex; where a video has none, the time is shown alone.
- With a controller, the right stick moves through scenes: A jumps there, B stays where you are; without previews it skips ten seconds at a time.
- Android: starting another film straight after one no longer leaves the last one's picture frozen on screen.
- Linux: playback starts whatever your system's number format, and the controls stay above the picture on Wayland.
- Windows: the player's controls stay in place when you move the window to another monitor.
- A version's details no longer show a resolution or HDR guessed from the file name beside the measured one.

### Navigation and controllers

- **Quick view:** X on a controller, a right-click, a long press, or a remote's Menu shows what a film or show is, with Play or Resume, Favorite, Download and Details.
- **Y** goes to the navigation and back to exactly where you were; the bumpers move between sections; **Start** opens Sources; **LT** hides or shows every button hint, and Reflux remembers your choice.
- With the mini-player up, **RT** (or holding B) closes it, and pressing the right stick brings back the full player.
- A film's or show's page opens on Play, so pressing again plays.
- Returning Home, See all, and moving between rows no longer leave focus stuck or skip items.
- A mouse resting over a poster no longer lifts it while you use a controller.
- Rumble is on where your controller supports it (you can turn it off). Vibration for touches on phones and tablets stays off until you turn it on.

### Search and typing

- Search is redesigned: suggestions from your own library, real filters, results in sections, and a clearer empty state.
- As you type, matching titles from your library are offered.
- A real keyboard never presses the on-screen keyboard's keys, and Backspace in a text field never leaves the page.
- Phones and tablets: the system keyboard no longer pushes the navigation out of place.

### Home and discovery

- The featured title is chosen for you, not alphabetically.
- Pull down on Home, Movies or Shows on a phone or tablet to look for new media.
- Search is much faster in large libraries.

### Profiles and privacy

- Reflux opens the profile you used last, on every device.
- With several profiles, Settings has Switch profile and Log out.
- Deleting a profile with a PIN asks for that PIN; Forgot PIN lets you keep the profile or reset it.
- Reflux still sends nothing to the people who make it.

### Interface

- Media Atmosphere now visibly tints the page around the artwork when you turn it on.
- The "finding titles" sign and poster badges no longer cover headings, the search field, or titles.

### Stability and sources

- The same Jellyfin server at two addresses (at home and through a VPN) keeps both; Reflux uses whichever answers.
- Windows: switching a controller off and on no longer closes Reflux.
- Linux without libmpv: Reflux tells you the exact command for your distribution.

### Platform notes

| Platform | Note |
| --- | --- |
| Android phone and tablet, Google TV, Android TV | From Google Play's closed test (an invitation) |
| Fire TV | From Amazon's Live App Test (an invitation), Fire OS only; Vega OS devices can't run Reflux |
| Windows | A zip, unsigned: Windows may warn before it first opens; check the SHA-256 on the Download page |
| Linux | An x64 tarball; it needs your distribution's libmpv (Reflux tells you how) |

### Known issues

- Windows: on a few machines Reflux can crash after the graphics driver fails to start Direct3D (being investigated).
- Linux: on KDE with "Scaled by the system", and with two monitors at different scales, Reflux may look too large.
- Linux on Hyprland and other tiling desktops: in Beta 2 the player's controls are a window of their own, so the picture can look soft, see-through or covered by a dark panel, and moving the player to another workspace leaves its controls behind. Builds after Beta 2 draw the player as one window. With Beta 2, a window rule for Reflux helps on desktops that blur or dim windows, for example in Hyprland's Lua configuration `hl.window_rule({ match = { class = "^(dev-reflux-desktop-MainKt)$" }, opacity = "1.0 override", no_blur = true })`, but it cannot help where windows lose their transparency (some hybrid-graphics laptops).
- Android: a film can sometimes play in a small box with black on every side (being investigated; a screenshot and the film's name help).
- A short blank frame can appear when the mini-player closes.
- Windows starts more slowly than Android.
- Scene previews need your server to have made them; local files have none yet.

### What to test

- Scene previews and the right stick on your own Jellyfin or Plex server.
- The controller everywhere: Home, rows, Search with Reflux's keyboard, Quick view, the player.
- Upgrading from Beta 1: your library, profiles, sources and downloads should all still be there.

Report problems to support@rsxdevelops.dev with your device, the build (Settings → About Reflux) and, if you can, the support report from About Reflux.

## Beta 1 (`0.9.0-beta.1`, 16 November 2026)

The first build for testers. Highlights: **profiles** (each viewer's own history, favourites and server accounts, with optional PINs); the navigation's final layout; a lighter **player** with a mini-player on every platform and picture-in-picture on Android; subtitles remembered per profile; chapters on Android; Reflux recognising films online with Trakt (optional, nothing else sent); a support report you can attach to a bug report; Windows and Linux downloads that need no installation. The full list is CHANGELOG.md, "0.9.0-beta.1".
