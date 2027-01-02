# Changelog

What changes for people using Reflux, version by version. The rules for versions and for this file are in [docs/release/VERSIONING.md](docs/release/VERSIONING.md). `0.9.0-beta.1` is the first build given to people outside the project (a beta, from 17 November 2026). Each release groups its changes under the same categories, in the same order (docs/release/VERSIONING.md, "Tags, changelog, and promotion").

## 0.9.0-beta.6 — 2027-01-02

### Downloads

- Android: a download goes on when the system stops its background work while Reflux is open. One stopped while Reflux was closed goes on when it is opened again, and says that the system paused it.
- A long download over a connection that keeps breaking is no longer given up while it still gets further.
- A download says about how long it will still take, once there is enough to go by.
- A title's page shows whether it is not downloaded, downloading, paused, stopped or on this device. Its download button opens what you can do: play from this device, remove, pause or try again.
- Removing a download on a title's page no longer deletes it for other profiles that keep it.
- "Keep what you're watching" is beside the download settings. Choosing several downloads keeps the posters, with a box at the left of each.
- The head of Downloads is tidier on every screen.
- Settings, Downloads: what is under "Where copies are kept" has the same space around it as the rest.
- The ring round the Downloads icon is centred on it, and an arrow inside it shows that something is downloading.

### Playback & Media

- On a computer that is too slow for a film, the sound no longer runs further and further ahead of the picture: frames that come too late are skipped.
- On a computer, a change of the volume with the controls hidden shows an upright bar at the right, as on Android.
- Holding the picture for double speed starts and stops almost at once, and works on a paused film. Hold the picture with a finger or the mouse, Space on a keyboard, RT on a controller or OK on a remote. Only the timeline is on the picture, with "2×" on it, and after two and a half seconds it goes too; the film stays at double speed until you let go.
- Android and Fire TV: after a pause, sound and picture go on together.
- Android and Fire TV: a large film on the device plays on after a pause.
- Android: when headphones go or come, the film goes on from where you were instead of some seconds further. While the sound moves, it can fall one to three seconds behind.
- The player's controls stay and work while it waits for data.
- With the controls hidden, a seek key shows only the timeline and how far it went.
- The picture moves evenly to the mini-player and back, on Windows as well.
- The player's controls are smaller and stand at the bottom edge, with the buttons under the timeline. On a phone and a tablet the shade behind them reaches the edges of the screen.
- The player's lists stay inside their panel: long lists of chapters scroll beneath the tabs, long subtitle names fit, and all speeds are in sight at once.
- Android and Fire TV: after a jump into the middle of a subtitle line, the line is shown.
- Subtitle tracks with the same name are numbered, and the one you chose is the one that comes back.
- A menu opens at its button on a very busy computer too, and pages open in the look your profile chose.
- "Play the next episode" in Settings, Playback: turned off, the next episode is offered and waits for you.

### Navigation & Controllers

- The Collections button over Movies and Shows is gone. "Collections page" in Settings, Appearance, Navigation shows or hides the page; on a phone it stands between Shows and Search. Hiding it deletes nothing.
- With the mouse over a watched film or show, the heart stands beside the watched mark, in a circle of the same size.
- With a controller, a remote or the keyboard, what is selected has one clear outline that follows its shape, instead of an outline, a light and a glow together.
- The sidebar and the buttons no longer become so large with a controller, and the Back button's outline is no longer cut off at the top of the window.
- Opening and closing the sidebar moves the whole page with it: no black strip on Home, no posters jumping between rows, and a controller's hints stay where they are.
- Collections can be sorted, filtered and searched like Movies and Shows, and follows the poster size, cards and captions you chose.
- Collections in the sidebar has a menu like your pinned places and can stand anywhere among them. In Settings, Appearance, Navigation you drag places into order.
- Search opens faster on a phone, and without growing across the page on a computer or tablet.
- The sounds of the menus no longer go on after you stop moving.
- In Settings, Left and Right change a value such as Interface size with a controller, a remote and a keyboard. Left no longer jumps to the sidebar.
- While something plays, Up and Down on a controller change the volume. Y and Menu open the player's options, and X skips an intro, a recap or credits. A TV remote works as before.
- On a small tablet held on its side all places of the navigation are in sight.
- On a long page of settings, Tab goes round to the first row again.
- Unpinning the library you are in takes you Home, and an unpinned library leaves nothing behind in the sidebar.
- Pin is beside sort and view on a library's page, and a pinned library's menu says which library it is for.
- On a TV more of the sidebar fits on the screen, and nothing runs over the Reflux name when it scrolls.
- Moving with the remote is much smoother on a Fire TV, most of all along a row and through Movies and Shows.
- Reflux starts sooner on a Fire TV and other Android devices, soon after it was installed or updated.
- Back from a title you found in Search returns to it in the results, not to the search field.
- After a click opens a page, Enter no longer opens something in the sidebar.
- On a phone a season's episodes are easier to look through: picture, title, length and date, without the description between them. What an episode is about is behind its "…" button, and stays open when the phone is turned.

### Home

- On a computer the first row of Home is whole under the picture, and more posters fit beside each other.
- When you arrange Home, the menu of a row near the foot of the window is whole.
- After an update a notice offers what is new, and the notes open over the page. On Android they are part of the app now.
- Posters stay in place when you come back to a page or scroll back, instead of loading again. On a Fire TV Movies and Home scroll much more smoothly.
- With a larger interface size the arrows through the suggestions no longer cover the buttons beside them.
- Arrange Home by dragging its rows. Cards and "Remove from Home" are on each row. With a remote or a controller, pick a row up, move it and put it down.
- Genres on Home can be put in the order you want.
- On a phone the count of suggestions stays beside Resume and Details.
- "Show each title once", in Settings, Appearance, Home, leaves a film or show out of a row when a row above it has it. It is off unless you want it.
- Recently Added fills the width of the page: with little new, the titles added before follow.
- You choose how often the large picture changes by itself, or that it stays: Settings, Appearance, "Change the featured title".
- Swiping from one large picture to the next blends them, without a hard line between.
- Every row can be removed with "Remove from Home". Nothing is deleted, and the row can be put back.

### Stability & Speed

- Windows and Linux: Reflux looks for a newer version when it starts and once a day, and can update itself. Nothing is downloaded or installed until you ask. You can turn the checks off in Settings, About. Reflux from a package manager or as a Flatpak is still updated there.
- Linux: Reflux's window no longer waits for the keyring's question after an update from an early beta.
- Settings: choices stand together in one control, and the texts are shorter.
- On a computer a large library is read at least twice as fast for Home, Movies, Shows and search.
- With a remote, a controller or a keyboard, focus stays with a download as it starts and finishes.
- Phones and tablets: the first tap after opening Reflux no longer makes the buttons grow under the finger.
- Windows: small text is smooth, without jagged edges.
- Windows: Reflux goes on when the graphics driver restarts or the graphics card is switched, where it could close before.

### Sources

- Android 17: Reflux asks for permission to reach your home network, and says why first. This also helps where an early Beta 4 left servers and shares at home out of reach; the switch in Android's settings is no longer needed.
- When a server sends a film or a subtitle on from another address, your sign-in stays with your server.
- A Jellyfin server you are signed in to can be given another address, such as the one for away from home, without its password. Reflux first makes sure that the same server answers there.
- A source's card lights as one under the pointer, its actions have a clear order, and its addresses are easier to read and to take out.
- Removing a source asks in a window that names it.

### Settings

- Settings are grouped in cards that say whether they are this profile's or for everyone on this device.
- Poster size, cards, captions, and what happens to a watched download are chosen from pictures, which show them as they come out on your device.
- Cards, captions and "Open on" do what they say, and every poster size makes a difference on a phone too.
- On a TV the interface is a little smaller, and Interface size has smaller steps, down to 70 %. A size you chose before looks as it did.
- After a change of Interface size the page is laid out for it at once, not from the next start.
- On a phone on its side pages start at the top, and Settings uses the width.
- Audio languages and subtitle languages have a page each, with up to three languages in the order you want.
- Which sources guests and other profiles see is now under Privacy. "Add Reflux to Steam" is under Integrations. About opens at once.
- Settings, Downloads appears whole instead of in parts.

### Security

- A server's sign-in no longer goes along when that server sends Reflux on to another one.

## 0.9.0-beta.5 — 2026-12-26

### Playback & Media

- Fire TV: a film no longer pauses by itself when the television changes its sound format, and one with Dolby sound no longer stands still after a jump.
- While paused, a jump or a change of subtitles shows the right line at once (Android).
- A file that is cut short is called incomplete instead of moved or deleted (Android).
- The player's timeline has a row of its own at every size, with playback and the volume at the left beneath it, and the lists, speed and fullscreen at the right.
- The speaker shows whether the volume is muted, low, medium or high, and its level opens beside it instead of over the picture.
- Phone and tablet: draw a finger up or down on the right half of the picture for the volume, or hold it still for double speed.
- With a remote or a controller, the volume is one of the player's lists, where the device has a volume of its own (a stick on HDMI leaves it to the television).
- A jump shows on the timeline what it moved by, and quick jumps add up.
- Windows: a click on the player makes Reflux the active window, so the next key goes to it.

### Navigation & Controllers

- Sort, Filter and a magnifier are three icons on Movies, Shows and pinned libraries. The magnifier opens into a field that narrows the page as you type.
- The desktop sidebar is tighter, with your pinned places apart from Reflux's own. Each pinned place has its own menu: right click, long press, Menu, or X.
- A pinned place can show artwork from its own titles.
- Back from a title far along a row comes back to that title on a television.
- On a television, removing a source puts focus on Keep.
- Linux: one press of a controller is one step while Steam runs, and a stick nobody has touched no longer moves the focus.
- A page opened with a controller has something in focus at once, on a computer too.
- The mouse wheel or a finger beside a page's rows scrolls the page.
- Sources and the arrangement of the navigation are calmer: fewer kinds of text, one list of pinned places, the same controls in the same order.

### Library & Metadata

- Collections now come from your Jellyfin or Plex server, or are film series Reflux finds. Those you made before can be opened and removed.
- Recently Added shows everything from the last seven days, and at least eight titles.
- On a phone, why a version cannot be played is read whole.
- A show's episodes use the whole page, with larger pictures, and stand side by side on very wide screens. The panel beside them is gone.
- A long press, X or Menu on an episode shows its whole description and marks it watched. A phone's page for one episode says which one it is.

### Offline

- The Downloads page shows your copies first. What concerns storage is in Settings, Downloads.
- Select several copies and export, share or remove them together.
- Export copies to a folder you choose, with progress and a result for each file. Nothing is written over, and your copies stay in Reflux.
- Windows and Linux: Show in folder. Android: Share a copy with another app.

### Profiles & Privacy

- Settings has a page for each subject, and says what is yours and what is the device's. The settings that were on the Profile page are there too.
- Dolby and DTS for a receiver are one group with an explanation.
- A server's sign-in or a share's password that an early version kept unprotected no longer leaves traces in your library's file once it is in secure storage. Your library is cleaned once, when this version first starts, which can take a few seconds.
- Linux without a keyring: Sources says when an early version left a sign-in unprotected, and offers to set up a keyring or forget it.

### Platforms & Installation

- Linux: Reflux Setup installs, updates and removes Reflux in a window, for you alone or, through your distribution's package manager, for everyone. Your library, settings and downloads are never touched.
- Linux and Windows: one command from the website installs Reflux in a terminal. Run again, it updates, repairs, reinstalls or uninstalls, and asks first.
- Reflux Setup can repair and reinstall. Repair puts back only what is missing or changed.
- Linux: the downloads are now Reflux Setup and the archive. The `.deb`, RPM, Arch package, Flatpak and portable AppImage of Beta 4 are no longer made; Setup says what to do about the one you have.
- Android 17: where a server or share at home does not answer, Reflux says that Android may be blocking the home network and opens the right settings page.
- Linux with niri: Reflux follows the size it is given, down to a third of a screen, and is drawn at the display's own scale.

## 0.9.0-beta.4 — 2026-12-22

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
- On Windows and Linux, the volume slider is now a volume button that changes the computer's own volume; where that cannot be reached, it says it is Reflux's own. Changing the volume no longer brings up all the controls.
- On Android, a film whose hardware decoder fails, or gives no picture for ten seconds, goes on with another decoder from the same place; with none left Reflux says the video can't be decoded, instead of loading without end.
- A Picture list sets aspect and zoom; on Windows and Linux also deinterlacing and colour. A file with several video tracks lets you choose.
- On Windows and Linux, subtitles can be shown earlier or later, and `[` and `]` jump between chapters.
- The sound chosen for a show holds in its next episode.
- On Windows and Linux, Dolby and DTS passthrough to a receiver and HDR output can be turned on in Settings. Both are off until then and have not been tested with that equipment.

### Navigation & Controllers

- With a controller or the arrow keys, Down and Right from Back go into the page, and Up from the films of a collection, a source or a folder comes to Sort and what stands beside it.
- Menu sounds keep up with the focus: moving quickly down a list (a held direction, a fast remote) no longer leaves ticks that play late or together. Only the newest tick waits, one that comes too late is skipped, and a page opening or a choice is always heard.
- With a controller on a computer, up on the D-pad takes "Skip intro" and down opens the player's lists, as on a television; the keyboard's arrows still change the volume.
- "Undo" appears for a few seconds after you remove a favorite or unpin something; with a controller X takes it back, with a remote Menu does.
- With a remote or a controller, Left in an empty Search field (or before the first letter of what is typed) leaves the field toward the navigation; it used to do nothing, so the navigation could only be reached by going down first. A keyboard's Left still moves its caret.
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
- Pin a source, one of its libraries, or a folder, and it has its own place in the navigation beside Movies and Shows: up to six for each profile, in the order you choose. Each pin can have a mark of its own (a film, a star, a heart, kids and others), be hidden from the navigation without being unpinned, and be moved or removed from Settings, "Navigation". With the sidebar shrunk to its icons, pins are told apart by their marks.
- On Windows, an arrow key works again after its release went to another window; it used to be ignored until it was pressed a second time.
- On a phone, the bottom bar holds Home, Movies, Shows and Search, and a fifth place you choose: one of your pins, Collections, or nothing. The other pins are a row across the top of Movies and Shows.
- Menus and sheets grow from the control that opened them, Search's field unfolds from its magnifier, and a choice turned on draws its check. With reduced motion, or on a television, they simply appear.
- A button that cannot be used says why when the mouse rests on it, and a screen reader reads the reason with it.
- The navigation is a solid column at the edge of the screen.
- Back in a computer's full screen only leaves full screen.
- A softer sound for selecting, and a volume setting for menu sounds.
- A fast run of Down presses keeps the column in a grid, and going back from a title on a phone keeps the grid and your place.

### Search & Typing

- On Linux (GNOME), after Reflux is brought back to the front, for example by starting it a second time, the field you were typing in takes your keys again without a click.
- Search offers your recent searches and suggestions as soon as it opens, also on a very large library.
- The "Start with" list is gone from Search. In its place, under your recent searches, are a few suggestions from what you have finished (a person, a decade or a genre you have watched at least two titles of, with how many), leaving out what Home already shows; the same day gives the same suggestions, and a profile that has watched nothing is offered none. Genres come with a picture beside their name, only those of three titles or more, and "All genres" opens the rest.
- Search forgives one mistake in a word of five letters or more ("Gladiater", "Interstelar", "Pulp Fcition"): such a title is listed after everything that matches as typed. A title is also found by its original name where Reflux knows it, and a surname that is one person's in your library lists their titles ("Villeneuve"). A result found by something other than its title says so, for example "Original title: …" or "With …", and a screen reader reads it with the title.
- The Search field stays at the top while you move through the results.
- On a phone, results are a compact list, so several are in sight above the keyboard. Scrolling them puts the keyboard away, and Back clears the search before it leaves the page.
- On a phone, typing in Search with a film in the mini-player no longer shows the film across the page instead of the results. The mini-player steps aside while you type.

### Home & Discovery

- Home appears at once when Reflux starts, from what it showed last time, and is brought up to date in place without moving your place, focus or the suggestion on show. It is kept for each profile on the device, is dropped when the profile, its sources or the library change, and is never kept for a guest.
- Home's top shows up to ten suggestions in turn, with dots to go to any of them, previous and next, and a pause; it never moves by itself with reduced motion or a screen reader, or while you point at it.
- Each profile can hide Home's rows and change their order, from its settings ("Home"), and reset them.
- On a computer, a heart appears on a film's or a show's poster under the mouse, to add it to your favorites or remove it.
- Each suggestion's picture fades into the next.
- On a phone or tablet, swipe Home's top to the left for the next suggestion and to the right for the one before; the picture and its words follow your finger, and a swipe that starts on a button does not press it. Pulling the page down still refreshes it.
- Home's top shows works you can play now first. Works whose source is not connected stay out of it while anything else can be played; when nothing can, it says so and offers Sources instead of Play.
- Each suggestion says why it is there above its title: "Continue watching", "New episode", "Added this week", "High rated, not seen yet", or "One of your favorites".
- Home's suggestions are the same all day and for each profile, instead of a new order at every start.
- Rows of suggestions repeat one another less: no work is in more than two rows or at the head of two. A screen reader reads why each row is there.
- New rows on Home: Latest, New Episodes, Recently Watched, Because You Watched, Favorites Not Yet Watched and Hidden Gems. "Ready to Watch" is now "Highly Rated Unwatched". Genres follow what the profile has watched, worked out on the device, and nothing finished is suggested.
- Recently Added holds only what was added in the last seven days.
- On a phone, Home's top takes about half of the screen so the first row is in view; on a phone held sideways it keeps one line of description. A remote reaches "Next suggestion" from the hero's buttons in one press.
- Home opens faster on a large library: its rows no longer read every film and show again for each of them. A show with many episodes opens its page faster too.
- Home and the library pages come back as you left them, at once, instead of being read again.
- Home can have rows of your own: a collection, a smart collection (a saved view of films or shows) or a library you pinned, each moved, hidden or taken off like the rest. Single genres can be switched on or off, each row can have poster or wide cards, and Reset Home says what it puts back.
- Latest and New Episodes show a series once, with a count of its new episodes.
- Home says when your sources are switched off instead of saying nothing was found.

### Library & Metadata

- Movies, Shows and every source's page can be sorted (title, year, date added, rating, running time) and filtered (genre, years, watched, favorites, picture, where it is). Each page remembers its own choice for each profile, says what is in force, and clears it with one press.
- A source's page, a library's page and a folder's page are full library pages, with "Find on this page". Films and series on one page are told apart, and you can show only one kind.
- A folder or a share lists its folders, each with what is in it, and each opens as a page of its own.
- A film that is in two libraries of a server is in both of them in Reflux.
- Date added is the server's own date, or the file's, instead of the day Reflux first saw it.
- A show's card shows when all of it is watched, and how many of its episodes you have seen.
- A show opened from one source says how many more episodes there are and where.
- Files Reflux is unsure of (a phone's or a camera's recordings, files called "movie") say so on their source's page and can be identified from there; the page also says how many files were left out, and why.
- A Jellyfin server's home videos and music videos are read.
- Collections has a page of its own, in the navigation once a profile has a collection (or turns it on in Settings, "Navigation"), and on a phone as the bottom bar's fifth place if chosen: your collections and the film series Reflux found, with artwork made of their titles, what kind each is and how many titles it holds. A collection opens in the same grid as Movies, with its own sort and filter.
- "Add to collection" is on a film's or show's page and in Quick View, with "New collection". A collection's titles can be arranged with Move up and Move down, no dragging, and taken out; deleting a collection asks, says nothing is deleted from your drive, and can be undone while the notice shows.
- "Save as collection" appears on any filtered Movies, Shows or source page and keeps its filters and order. A smart collection says its rules in words, changes them when you change the order or filters on its page, and gains new films and shows that fit without being touched. Collections saved by an earlier version as a search still open.
- A show's page opens at the season of the episode you watched last, whether or not the seasons before it are marked; the specials are never the first choice.
- On a phone, the season is one button with its name, how many episodes it has and how many you have seen; it opens a list of all the seasons with their pictures, so any season is two taps away even with twenty. On a tablet, a computer and a television, the seasons are a row with their episode counts; on a television, left and right change the season and the list follows after a short pause. Each season keeps its place while the page is open, and the end of a season offers the next one.
- A link to a season or an episode (from a notification or another page) opens that season; one that no longer exists opens the show where it usually opens.
- On a phone, an episode shows its number and title, its length and what is marked, with a button for download, watched and versions; its description is one line that opens in place.
- A film's or show's page offers "More like this" from your own library, each with its reason (same series, same director or actors, shared genres); it is left out when fewer than three works fit.
- "Choose artwork", on the Identify page of a film or a show, lists the posters its sources and the metadata provider offer, numbered and named by who offers them; the one you choose stays through refreshes and restarts, and "Use the automatic poster" takes it back.
- At 1280 dp and wider, a show's page has room beside its episodes for the season shown: its year, how many episodes there are and how many you have seen, its overview, and the show's cast and creators.
- While a library page loads, its posters' places shimmer softly, and the page appears in the same place without a jump.
- A whole season can be marked watched or unwatched.
- A phone's title page has a new header, and choices open in a sheet or panel.
- One tap on Download starts the download.
- A download paused or removed just as its turn came is no longer made all the same.

### Offline

- The Downloads page shows that it is loading, and says when it cannot read your downloads, with Try again; it could stay blank.
- A show's downloaded episodes are gathered under the show, with its poster, how many there are and their size; a film, or a single episode, stays on its own.
- The Downloads page lists what waits in the order it will be made, says in words what each copy waits for (a metered network, a low battery, the limit for automatic downloads, no room), and lets you move a copy up, down or to the front, pause or resume everything, and retry everything that stopped. A copy that did not finish says what to do and whether Reflux will try again.
- A film kept in two versions is one entry, "2 versions", each named by its quality and removed on its own. A show's copies are listed by season, with how many of each season are kept and "Remove season", which says how much room it frees.
- You can switch on keeping what's next ready for a show (off until you do), choose how many, and see what was added or which limit stopped it. You can choose what happens to watched copies: keep them (the default), be asked, or have watched episodes removed after a day with a way to keep them; something not watched to the end is never removed. You can set how much room Reflux may use by itself.
- With more than one profile, the Downloads page says who else keeps a copy, lets you keep it too and make a copy private; you never see another profile's private copy, nor copies of a source hidden from you, and a guest sees only what the sources open to guests have and keeps nothing. Letting go of a copy someone else keeps leaves the file.
- The Downloads icon in the navigation has a thin arc for how far everything has come, and a small mark after a copy did not finish, until you open Downloads. Both are named for a screen reader ("Downloads, downloading 40 percent, one did not finish").
- The line of facts under a download is no longer cut short, and the page explains what being offline means.
- On Android, downloads continue with Reflux closed or the screen off. A notification shows progress with Pause and Cancel download, and names no title when the profile has a PIN. If the system stops the work, the copy is paused with that said and continues from where it was. Downloads Reflux started by itself wait for an unmetered network and a battery that is not low, and stop for those if they change; one you ask for on mobile data asks first. A broken connection is tried again when the network returns and then at growing intervals, and a copy the source no longer has is not tried again.
- On a computer, copies can be kept on another drive or a removable one. A copy on a drive that is unplugged is shown as away, and plays again when the drive is back; nothing is deleted. Moving copies to another folder never loses one, even when it is interrupted.
- A newer version of a downloaded film or episode can be downloaded beside the copy you have; the old copy plays until the new one is finished, and stopping the new one leaves the old one as it was.
- "On this device" in a library page's filters lists exactly the films and shows with a finished copy.
- On a phone, an episode's row shows a ring while its copy is on the way, and its download is started and stopped from the row's sheet without leaving the list.
- On Android, a download that finishes or fails while Reflux is in the background is notified.
- On Android, the notification of a download goes when it has finished, and a paused one is named and shows no moving bar.

### Profiles & Privacy

- Guest: turned on by a profile that manages the device, a Guest appears in Who's watching. A guest sees only the sources marked for guests, has no Continue Watching, cannot open Sources, Settings or the other profiles, keeps nothing, and tells no server anything. Ending the visit, or starting Reflux again after it was cut short, erases it.
- A shared source can be hidden from a profile, and marked for guests, from the Profile page's "Shared device". A hidden source's films and shows are gone for that profile everywhere, search and Home's suggestions included.
- A profile can be told not to manage the device. Only a profile that does can add or remove sources, open Settings, change who sees what, or delete a profile; somebody always manages.
- Each profile has its own audio and subtitle languages, when subtitles show, captions for the hard of hearing, Media Atmosphere, more contrast and less motion. A profile that chose nothing behaves as before.
- Switching profiles lists the one used last first, starts on the profile watching now, and comes back to the page you were on if the new profile may see it. Reflux can ask who is watching at every start.
- The Profile page folds its newer settings under their titles, and says in plain words what a PIN does not protect.
- A profile's own settings (its name, its PIN, clearing its watch history) are on its Profile page, with switching and logging out; Settings holds only this device's settings and About. Each setting is in one place.
- On a phone, Downloads, Sources and Settings opened from your profile now go back to your profile, where you left it, instead of to Home.
- Settings is grouped by what each setting is for, says which are this profile's and which are this device's, and has a search that finds any of them by name or by an everyday word.
- Entering a profile's PIN with the on-screen number pad, the PIN field and Forgot PIN stay in sight above the pad; on a television the pad used to cover the field and show a second one.
- On Linux, a server or share you signed in to stays signed in after a restart when your keyring has no password; its sign-in used to be lost, and Play did nothing. One already lost now says to sign in again, in Sources. Reflux also waits while your keyring asks for a password, and says so when the keyring didn't keep a sign-in.
- On Linux without a keyring that Reflux can reach (Secret Service through `secret-tool`), a server sign-in is kept only until Reflux closes and is never saved unprotected; the sign-in form says so and what to install. Sign-ins saved by an earlier version are left as they are.
- The line that says what Reflux is doing no longer names a server or a download of another profile.
- The diagnostics log leaves out the whole of a password with spaces in it, not only its first word.
- A profile with a PIN can ask for it again after a time without use (15 minutes unless you choose another), never while something plays, and, if chosen, each time Reflux is left. On Android 13 and later, the picture of Reflux in the recent applications shows nothing of a profile with a PIN.
- Each profile can choose its poster size, from its own settings, under "Library".
- Notifications for new films and episodes, off until you turn them on: Reflux checks your sources hourly on Android and every half hour on a computer (a scheduled task on Windows, a timer on Linux), on unmetered networks unless you allow otherwise. Several episodes of a show are one message; each profile chooses for itself, sources can be muted, and quiet hours hold messages back. A profile with a PIN is never told outside Reflux. Everything found is listed in "New in your library", which is cleared with the profile's watch history.
- Reflux can check for updates, off until you turn it on. The release information is signed and checked before anything in it is believed; checks send nothing that identifies you. An update is a quiet line in Settings and under Home's top, never a dialog; the download page opens in your browser. Builds from Google Play and the Amazon Appstore leave updates to their store. After an update, "What's new" shows this list once.

### Look & Feel

- Downloads, Settings, Profiles, Sources and About stand on one even background; the pale light behind their first rows is gone. In a list, a title without a poster shows its first letter.
- Settings has an interface size, from 90 % to 150 %, for everything Reflux shows; the picture and subtitles keep their size.
- Cast pictures are whole: they have the shape the pictures come in, instead of a circle that cut faces.
- A long server address or folder name is shortened in its middle, so its end can still be read.
- Buttons' words are a little larger where the button has room for them, and numbers that change stay in place.
- On a computer with a touch screen, pulling a row or a page past its end gives a little and springs back.
- A page with nothing to show, or that could not be read, says so the same way everywhere, with what to do next.
- Choosing another season fades its episodes in, instead of switching at once.
- A phone held upright shows three posters side by side, and the buttons beside Home's suggestions are all there on a small one.
- On a phone, Quick View comes up from the bottom of the screen, and its buttons keep their whole names.
- A key pressed right after going back is no longer lost.
- The on-screen keyboard's corners follow its keys, and its suggestions are shown whole: a long one scrolls into view instead of being cut short.
- With the largest text, Settings' and Sources' options show their names and descriptions whole instead of cutting them short.
- Movies and Shows no longer open as a blank page while they are read for the first time: the heading is there at once and, if the wait is long, the places of the posters.
- On a television, the arrows beside a setting's value are as large as every other control there.

### Stability & Sources

- On Windows, screen readers that read Java applications, such as NVDA and JAWS, can read Reflux. Narrator cannot. Reflux also starts where such a reader has turned on Java's accessibility, which kept Beta 3 from opening.
- On Windows, Reflux runs as one process that ends however it is closed, so nothing is left running in Task Manager and the installer finds nothing in its way.
- Sources are asked side by side, each with a time limit, so one that does not answer no longer holds up the others. One that misses a single answer is "Checking…"; it is called away only after a second miss.
- A refresh shows one sign and ends with its result in words; what could not be reached is named, with Try again.
- Before an update changes how your library is stored, Reflux keeps a copy of it and returns to that copy if the change fails.
- On Android, Reflux opens its library without holding up the screen, and starts faster with a large library.
- A saved folder or server that Reflux cannot open at start no longer keeps the whole library from opening: it is listed on the Sources page as not connected, with its movies and shows kept, and Try again or Remove.
- On Windows, opening the library again right after Reflux was ended by force no longer fails now and then with a disk error; Reflux waits a moment and tries again.
- On Linux, a source whose keyring is unlocked after Reflux starts now connects without a restart.
- Addresses, links and file lists that come from outside are read more carefully.

### Platforms & Installation

- On Windows, Reflux's first window fits a small screen's work area instead of starting with its title bar above the top edge.
- On Windows, when Setup finds a newer Reflux already installed, its warning has Cancel as the default button; installing the older version over it needs a deliberate choice.
- On a computer, `REFLUX_PLAYBACK_TIMING` in the environment adds how playback keeps time to the diagnostics log, every ten seconds, without file names or addresses, for reporting playback that slows down or goes out of sync.
- Linux packages beside the archive: a `.deb` (Ubuntu 24.04 or later, Debian 13), an RPM (Fedora; Rocky and AlmaLinux 10 with EPEL) and an Arch package. They need the distribution's libmpv and keep your library when removed.
- Linux, KDE Plasma on Wayland: maximising Reflux, restoring it, or resizing it with the window manager now resizes what Reflux shows with it. Before, the content kept its old size and the rest of the window stayed black.
- On Windows and Linux, Settings can add Reflux to your Steam library with its cover, banner, logo and icon, for Big Picture mode and a Steam Deck, and take it out again. Close Steam first; your other games and shortcuts are kept as they were, and Steam's file is backed up before it changes.
- AppImage and Flatpak packages for Linux.

### Known issues

- Android 17: after an earlier Beta 4 (builds 90035 and 90036), Reflux cannot reach servers and shares on the home network, and an update does not lift it. In Android's Settings, Apps, Reflux, Permissions, Nearby devices, choose Allow, once. A new installation and an update from Beta 3 are not affected with build 90037.
- Android and Fire TV: a downloaded or local file whose only sound is AC-3, E-AC-3, DTS or TrueHD plays without sound on a device that has no decoder for it; Reflux says so when the download starts. Streamed from Jellyfin or Plex, the server converts the sound.
- Android: subtitle timing cannot be moved earlier or later yet; on the desktop it can.
- Linux without a keyring service (Secret Service): Reflux still asks you to sign in to a server again after a restart.
- Windows: Reflux has closed once in the graphics library's native code (Skia, after Direct3D failed while the window was being resized, in a session that had run almost twelve hours). It has been seen once, and the cause is not confirmed; it is not fixed. If it happens, starting Reflux again is enough; the diagnostics log helps if you report it.
- Windows: the installer and the zip are not publisher-signed, so Windows (SmartScreen) may warn before you run them. Each file's SHA-256 and its build provenance are published with the release.
- Linux: the `.deb` needs Ubuntu 24.04 or later, or Debian 13. Ubuntu 22.04 and Debian 12 use the archive (`.tar.gz`). Which formats play depends on the distribution's FFmpeg.
- Linux, Flatpak: H.264 and HEVC come from the runtime's codec extension, which Flatpak installs by itself. Without it those formats show no picture; `flatpak update` brings it back.
- Linux, full screen on a 4K HDMI screen: on one laptop, where the screen is driven by a different graphics chip from the one that draws Reflux, about one frame in 90 was dropped; it has not been measured on other hardware.
- Linux: in a virtual machine (CachyOS in VirtualBox) the sound broke up while Reflux played, most on its first film after signing in. On a physical Ubuntu laptop it did not: the sound was continuous in every play measured, apart from one single 21-millisecond gap in one play. The virtual machine's cause is not known.
- A film at 60 frames a second on a 60 Hz display (59.95 Hz in practice) drops a few frames a minute, which the difference between the two rates requires; on a display faster than the film nothing drops.
- Screen readers: TalkBack reads Reflux on Android. On Windows, NVDA and JAWS are given every control, and Narrator is not. On Linux, Orca cannot read Reflux. The interface toolkit offers no way in for Narrator and Orca.
- PlayStation DualSense controllers have not been tried on a physical controller; the PlayStation symbols and button layout were checked in software and with other controllers only.
- Sound passthrough and HDR output have not been tested with a receiver or an HDR display.
- Fire TV: movement and page changes can lag, most when a direction is held; with some stereo E-AC-3 sound, a jump into the last seconds of a film can end it.
- Fire TV: Back from a title far along a row on Home can come back to another card of the row.
- Fire TV: when you remove a source, the highlight moves to Add media instead of the question. Nothing is removed until you confirm.
- Fire TV: playback has stayed paused by itself after a start, a jump or near the end. It was seen in tests, did not come back in later ones, and is not explained.
- Android: after a jump or a change of subtitles while paused, no subtitle shows until playback goes on.
- Android: a file that is cut short is said to have been moved or deleted.
- Linux: one tester reported playback slowing and the sound running ahead during a film; it has not been reproduced.
- Windows: above 100 % display scaling, the window can be dragged smaller than intended.
- Reflux does not open video files from outside its library.

## 0.9.0-beta.3 — 2026-12-02

### Playback & Media

- When a film ends or you close the player, the page is yours at once; it used to stay covered for a moment, and a click could be lost. The mini-player's picture no longer covers Quick View.
- On Android, a film recorded turned keeps its shape when you choose an audio track or subtitles; it used to fall into a narrow band with black around it.
- On Linux, the picture is drawn in Reflux's own window, with the player's controls, title and timeline over the moving picture under a soft gradient, as on the other platforms, instead of beside black bands; decoding stays in hardware (copied back through memory on Intel and AMD graphics; without a copy on NVIDIA's). The previous native video window is kept only as a fallback, named in the diagnostics log.
- On Linux, the player is one window: the picture and its controls stay together whatever the desktop does with windows (tiling, floating, moving to another workspace), and the controls no longer appear on a black panel over the picture on desktops whose windows have no transparency.
- On Linux without OpenGL drawing, the mini-player's picture has rounded corners too, and what a player button is, shown while the mouse rests on it, is above the picture instead of behind it.
- On Linux laptops with two GPUs, video is decoded by the one that draws Reflux, whichever comes first, so playing no longer wakes the other.

### Navigation & Controllers

- Quick View opened with the mouse takes a controller's or keyboard's first move, instead of something behind it, and keeps it until you go back.
- On a TV, Back from Quick View returns you to the title you opened it on, instead of to the menu at the side.
- With reduced motion turned on in your system, pages, the on-screen keyboard and its keys no longer move at all.
- Stopping the mini-player no longer covers the page for a moment, so a click right after it is not lost.
- Home takes a Right from the sidebar while a large library is still loading, and puts you back on what you left: a Continue Watching card, a See all, or the featured title's own buttons.
- A card you move to is shown whole, with its title and details, and a Continue Watching card, its words and its outline are one.
- The controller's on-screen keyboard is laid out like a console's: a long Space, Enter, Shift and symbols along the foot, and buttons shown on the keys they press. The PIN pad is drawn the same way.
- Moving between pages now shows where you are going: deeper and back, along the sidebar, or somewhere else; a poster goes with you to its page, and the sidebar and the page move together. Turned off by your system's reduced-motion setting.
- Soft menu sounds of Reflux's own as you move with a controller, a remote or the arrow keys; never while something plays. Turn them off in Settings.
- Controller rumble is now off until you turn it on in Settings. If you had it on, turn it on once more.
- Quick view opens at once on shows with many seasons; it used to wait for every episode's details first.
- On a controller, Start (≡) now shrinks the sidebar to its icons and back, without moving where you are; Y still only takes you into the sidebar and back. With a mouse, a finger or a keyboard, choose the Reflux name at the top of the sidebar to do the same, and Reflux remembers your choice. Where there is no sidebar (a tablet's or TV's rail, a phone), Start still opens Sources.

### Search & Typing

- With large system text, the on-screen keyboard and PIN pad grow so that every key can be read.
- The on-screen keyboard is smaller and only as wide as its keys, so search results stay in sight. It no longer repeats the search field above it, and keeps its title suggestions.
- As on an Xbox keyboard, press the left stick for capitals and LT for numbers and symbols. While the keyboard is open, only its own button hints are shown.
- The PIN pad is a compact number pad of its own instead of a small pad in a wide panel.

### Stability & Sources

- A server you have just connected is read even while your library is being updated; its films could stay missing until the next check.
- On Windows and Linux, refreshing the library no longer fails now and then because something else (a playback's progress, a mark, a check of a source) was being saved at the same moment.
- A media server that answers is no longer shown as not connected when Reflux starts, because it was away last time, is slow to list its library, or did not answer once; one that comes back is noticed within seconds, and one source that hangs no longer holds up the others.
- What you watch on one device is where another one continues without restarting it: Reflux asks a Jellyfin server for what was watched last while it runs, and where a film or episode stands as you play it.

### Platforms & Installation

- On Windows there is now an installer: it needs no administrator, adds Reflux to the Start menu, updates it in place, and never touches your library; the zip is still there.
- Launching Reflux again opens it even if the one that is running is stuck, and bringing it forward no longer moves the cursor out of where you were typing. Closing Reflux always closes it.
- On Linux, typing in the basic folder chooser no longer triggers Reflux's shortcuts.
- On Linux, Reflux's windows are named `reflux`, so docks and task bars can show Reflux's icon and group its window, and `bin/install-desktop-entry` in the download adds Reflux to your applications menu with its icon (`--remove` takes it away).

## 0.9.0-beta.2 — 2026-11-21

### Playback & Media

- In the player, moving the mouse along the timeline shows the scene at that place with its time, and holding a seek key or dragging shows it too, wherever your Jellyfin server (10.9 or later) or Plex server has made scene previews. Where a video has none, the time is shown alone.
- With a controller in the player, the right stick moves through those scenes: A goes there, B stays where you are. Without previews it moves ten seconds at a time.
- On Android, starting another film right after one (from the mini-player, after closing, or after one ended) no longer leaves the last film's picture frozen on screen while the new one's sound plays.
- On Linux, playback works whatever the system's numeric format (most desktops, en_US.UTF-8 included, used to make it refuse to start), and on a Wayland desktop the player's controls are no longer hidden behind the picture.
- On Windows, the player's controls stay where they belong when you move its window to another monitor.
- A version's page no longer shows a resolution or HDR from its file name beside the one Reflux measured; a version's details give its exact picture size when it was measured.

### Navigation & Controllers

- On a film or show, X on a controller, a right-click, a long press, or a remote's Menu opens a quick view: what it is, Play or Resume, Favorite, Download where possible, and Details. Back closes it, the Back gesture on a phone included.
- Controllers work across the whole app with one consistent set of buttons: Y takes you to the navigation and back to exactly where you were, the bumpers move between sections, and a controller's Start opens Sources. Button hints use your controller's own symbols, and LT hides them.
- With the mini-player up, RT (or holding B) closes it.
- A film's or show's page opens on Play, so pressing again plays.
- Returning Home, See all, and moving between rows no longer leave focus stuck or skip items; panels opened in place (a confirmation, a PIN) take focus and close first on Back.
- With a controller in hand, a mouse pointer resting over a poster no longer lifts that poster beside the one the controller is on.
- On a TV, Home starts on the featured title's buttons even when it can't be played right now.
- Controller rumble is on where your controller supports it (you can turn it off); vibration for touches on phones and tablets is off until you turn it on.

### Search & Typing

- Search has been redesigned: suggestions from your own library, real filters, and results in sections, with a clearer empty state and a shorter search box on phones.
- With a controller or a remote, Reflux has its own keyboard: a QWERTY grid laid out for a controller. On Windows and Linux it becomes a full keyboard in your own layout (AZERTY, QWERTZ, and so on) when you use the mouse, its keys moving into place; nothing you typed is lost when you switch.
- While you type a search, matching titles from your library are offered; choosing one fills in the search.
- Typing on a real keyboard never presses the on-screen keyboard's keys, and Backspace in a text field never takes you to another page.
- On phones and tablets, the system keyboard no longer pushes the navigation or Back out of place in Search.

### Home & Discovery

- Home's featured title is no longer the first in alphabetical order: it is what you're in the middle of, or one of your best unwatched films and shows, changing from day to day.
- Pulling down on Home, Movies, or Shows on a phone or tablet looks for new media.
- Search answers much faster in large libraries (about 18 times faster on 11,000 episodes and films on a desktop).

### Profiles & Privacy

- Reflux opens the profile you used last on every device, a TV included. With more than one profile, Settings has Switch profile and Log out; logging out keeps everything the profile has and asks for its PIN again.
- Deleting a profile that has a PIN now asks for that profile's PIN; a PIN can be removed with it, and Forgot PIN offers to keep the profile or reset it (on Android, your device's own screen lock can remove it).
- A favourite whose source was removed can be removed from Favorites on its page, without bringing the source back.
- Reflux still sends nothing to the people who make it: no analytics, no account.

### Look & Feel

- Media Atmosphere, when you turn it on, now visibly tints the page around the artwork.
- The sign that Reflux is finding titles no longer covers a page's heading or the search field on phones and TVs, and posters' badges and focus outlines no longer cover their titles.

### Stability & Sources

- Adding the same Jellyfin server again at another address (at home, then through Tailscale) keeps both, and Reflux uses whichever answers.
- On Windows, switching a controller off and on no longer closes Reflux.
- On Linux without libmpv, Reflux tells you the exact command to install it for your distribution, including those built on an older Ubuntu or Debian.
- On the desktop, a problem that repeats is written to the diagnostics log once and counted, instead of filling it.

### Licence

- Reflux is now free and open-source software under the GNU GPL, version 3 or later. About Reflux says so and shows the full licence; the source is at github.com/Rifaque/reflux.

## 0.9.0-beta.1 — 2026-11-16

### Playback & Media

- Dragging the player's timeline lands where you let go: the times on either side of it no longer change the bar's width as they count, so the thumb stays under the pointer or finger.
- The player is lighter: the controls are a title and the way out, a play button and ten-second skips that are plain symbols, and one row with the timeline and the actions, and they go away while you watch. While a film is opening or waiting for data you see only Reflux's loader and the way out, never a pause button beside it.
- Phones and tablets have a mini-player. Back (or the Minimize button) in the player puts what you're watching in a small player above the navigation while you browse; on Android 14 and later the back gesture shows the picture shrinking, and taking the gesture back leaves the player as it was. Tap the mini-player to bring the player back. The player's Close button, at the top right, is what ends playback.
- On Android phones and tablets, pressing Back at the top of Reflux while something is playing in the mini-player keeps it going in a small floating window, as leaving Reflux does; paused, finished, or failed playback is left alone and Back does what it does in any app. Closing the floating window ends playback and remembers where you were.
- Playback that stops with an error while it's in the mini-player says so there, with Try again where it can help and Close, without taking over the screen. A next episode that can't be played now says so too, instead of quietly ending.
- The mini-player's picture has rounded corners that follow the dock's, on Android and on Windows, not only in the layout around it; the player's menu options share the corner of other rows.
- On a large desktop window or fullscreen (and as you drag a window's edge, live) the player's controls, times, title, and timeline are larger and the timeline is easier to see and to grab (a thumb at rest, a stronger track); a small window keeps its sizes, and phones, tablets, and televisions are unchanged.
- On the desktop, Escape in the player puts it in the mini-player instead of ending playback; Stop is the mini-player's button.
- Reflux remembers the subtitles you chose for a film or a show, separately for each profile: the next episode, or another copy of the film, starts with the same language.
- On Android, a film's own chapters (from Matroska and MP4 files) are in the player's Chapters list and marked on the timeline.
- Holding a seek key (a remote's left and right, or the keyboard's arrows) now speeds up the longer you hold it, shows where it will land, and makes one jump when you let go.
- On Windows, the keyboard's play/pause, next, previous, and stop keys control playback while Reflux is the window you're using.
- On a TV, the subtitles list says "Subtitle files beside videos can't be read on this TV" when a local video has none of its own, instead of being empty.
- Fixed: on Android, if the app was recreated while something was playing (changing the text size was one way), playback could carry on unseen and its place was not saved. Changing the text size no longer restarts the app at all.
- Reflux for Windows and Linux has a mini-player. In the player, "Minimize player" (or the I key) puts what you're watching in a corner of the window so you can keep browsing while it plays; click the picture, press I again, or press Play on the same title to go back to the full player. Its stop button ends playback and keeps your place. Playing something else replaces it.
- On Android, a subtitle line that is already showing where you skip to now appears straight away, instead of only from the next line.
- The player's new Info list says how something is playing and why: the original file or what a server converts, the decoder, the sound, the subtitles, and whether that is what was planned.
- On Android, choosing image subtitles (PGS) on a film whose sound a server converts no longer re-encodes the picture: the subtitles arrive beside the stream, and the original video plays.
- On Android, a few video files that can't be skipped through no longer go back to the beginning when you try, and no longer lose your place. With a Jellyfin server, Reflux carries on from where you asked. Otherwise it tells you.
- On Windows and Linux, quitting right after leaving the player no longer takes the video window away while the player is still shutting down. On Linux that could crash Reflux.
- Changing audio or subtitles on a converted stream now always carries on from the exact place, including in the first minute.
- If subtitles a server was preparing never arrive, Reflux says so and keeps playing.
- On Android, image subtitles on a cropped film are no longer cut off at the bottom of the picture.
- On Android, a server stream that doesn't match its own description is no longer reported as a moved or deleted file.
- The player no longer says Paused while it is loading.
- With a Jellyfin server, Reflux now asks for what your device needs. When only the audio can't play here, the server converts the audio and the original video is kept. Video is converted only when your device can't decode it.
- Reflux keeps the audio track you chose. If it can't play and can't be converted, you're told, rather than hearing another language.
- Subtitles a Jellyfin server has to prepare no longer hold up the picture: they appear when they're ready.
- Changing audio or subtitles on a converted stream works, from where you were.
- On Android, connecting a receiver or television while Reflux is running is noticed, instead of waiting for a restart.
- Best Version no longer counts Dolby Vision or Atmos on a device that would lose them.
- On Windows and Linux, surround sound counts for what a playback showed your speakers take, rather than always stereo.
- When a video's audio can't be decoded on your device, Reflux now says so instead of playing the picture in silence with no explanation.
- On Windows and Linux, Reflux now sends your Jellyfin sign-in with video streams. Before, it was cut off on the way, which went unnoticed only because the server doesn't ask for it there.
- Your Jellyfin server now shows Reflux as Direct Play, which is what it's doing, rather than Direct Stream.
- The player's controls now suit the device. On tablets the play and skip buttons are in the middle of the picture, where your hands are, and the volume slider is gone (your tablet's volume keys do it). Fullscreen is offered only where it does something: on a desktop window, or on a phone or tablet held upright. Previous only appears when there is an episode before this one.
- The skip buttons show "10", so they read as ten seconds back or ahead rather than as reload.
- On phones the player's bar keeps Audio and Subtitles, and the other lists (chapters, speed, episodes) are one tap away under More.

### Navigation & Controllers

- On a tablet or a computer, the Reflux name at the top of the navigation takes you Home, as on the website.
- On a TV, after Back takes you to the navigation, a page whose first item changes a moment later (a download you removed finishing its removal) no longer pulls focus back into the page.
- With a keyboard, remote, or controller, the first arrow on a page goes to that page's first item even when you left the page before it had finished loading; it could go to the page's Back button instead.
- The navigation is tidier and moves: the highlight for where you are slides to the destination you choose, the phone's bar is only as wide as its four buttons, the desktop sidebar and the TV and tablet rails carry the Reflux mark, and your profile's initial shows in the navigation once there are several profiles. With reduce motion on, nothing slides.
- The navigation has its final layout: Home, Movies, Shows, and Search, then Downloads, Sources, Settings, and your profile. On a phone, held upright or on its side, there is one button for your profile, which leads to Downloads, Sources, and Settings. Online metadata, Media Atmosphere, and About Reflux moved from Sources to the new Settings page.
- Reflux has one navigation everywhere: Home, Movies, Shows, Search, Downloads, and Sources. On a phone held upright, Home, Movies, Shows, and Search are icons along the bottom; on its side, and on tablets, they are in a rail on the left; on Windows and Linux, in a sidebar; on a TV, in a rail you reach with Left on the remote, which shows their names while you are in it.
- On a TV, Back on Home, Movies, Shows, Search, Downloads, or Sources first goes to the navigation, so it never leaves Reflux from the middle of a row.
- On Windows and Linux, Ctrl+1 to Ctrl+6 go straight to each place. With a controller, the bumpers step through them.
- With a remote, asking to remove a source puts focus on Keep, and Keep returns to Remove, instead of focus falling to the navigation.
- On a desktop, O opens the player's audio, subtitle, and speed lists, on any keyboard. Tab no longer wanders through the page hidden behind the video.
- When a sheet closes, focus goes straight back to the button that opened it, without waiting for the next key.
- On a desktop, resting the mouse on a button says what it does, and in the player which key does the same.
- On a TV, the navigation no longer shows a Back arrow: the remote's Back button is the way back.
- On a phone held sideways, the navigation is a compact bar in the middle instead of stretching across the screen; and a message no longer covers the offline sheet's buttons.

### Search & Typing

- On a tablet, opening the on-screen keyboard (in Search, for one) no longer switches Reflux to a phone's layout: the navigation keeps the Reflux mark and all its destinations, and only the page moves above the keyboard.

### Library & Metadata

- In a build that cannot look anything up online, Settings says "Online metadata is unavailable in this build." where the switch for it would be, instead of leaving placeholders unexplained.
- Reflux recognises your films and shows online with Trakt, and fetches their descriptions and artwork, alongside what your servers and files provide. Only a title (or an ID such as an IMDb number) and, when it isn't English, your language are sent to Trakt, straight from your device; no Trakt account is needed. Turn it off with "Online metadata & artwork" in Settings, and Reflux uses only your servers and files. About Reflux credits Trakt.
- Titles from a Jellyfin or Plex server now come with what the server knows about them: what a film, show, season, or episode is about, its genres, rating, runtime, air dates, and network or studio. Plex's cast and directors too. No internet lookup is needed for any of it.
- A show's page says the years it aired and on what network. A season with a name or a story of its own says so beside its poster, and each episode shows its date beside its length.
- Episodes are pictured by their own stills wherever your server or the online catalog has them, including on an episode's own page; an episode without one shows its show's picture instead of a blank.
- An episode's page shows its air date, rating, and guest cast.
- When two servers describe the same title differently, Reflux shows one consistent description: the server you added first, filled in by the other and by the online catalog. It no longer depends on which was scanned last.
- A title you identified yourself keeps your choice through rescans and refreshes, even when a server has it matched to something else.
- Identify has "Refresh details", to fetch a title's details and artwork again. If the catalog can't be reached, nothing changes.
- "Online metadata & artwork", in Settings: turn it off and Reflux looks nothing up online, using what your servers provide and what it already has.
- Pictures from a Jellyfin server are fetched at the size Reflux shows them, so they take a fraction of the space on your device.
- Show pages open faster.

### Profiles & Privacy

- Profiles: everyone who watches on one device can have their own. Each profile keeps its own watch history, Continue Watching, favorites, collections, chosen versions, and its own Jellyfin and Plex accounts, and never sees another's. One profile is never mentioned; add a second from the profile entry in the navigation. Your existing library becomes the first profile, "Main", with everything it had.
- A server is entered once: another profile signs in to the same Jellyfin or Plex server by choosing it, with its own account. An account already signed in in one profile can't be signed in from another, and signing in to a server as someone new in your own profile tells you so first.
- Each Jellyfin and Plex account now signs in as a device of its own, so two accounts on one server never get each other's sessions.
- A profile can have a 4-digit PIN. It is asked for when the profile opens, wrong guesses slow down, and the PIN itself is never stored. A TV with several profiles asks who's watching each time it starts.
- Forgot a profile's PIN? "Forgot PIN" resets that profile after asking: its PIN, watch history, favorites, collections, downloads, and server sign-ins on this device are removed, and nothing changes on your servers, in your media, or in other profiles.
- Two people who each use a Plex token on the same server now each get their own source, in their own profile.
- Settings: clear a profile's watch history on this device. Continue Watching starts empty, and nothing changes on your servers, which keep their own history, or in your media and downloads; the cleared history doesn't come back from your servers either.
- Something playing keeps counting for the profile that started it, even if someone switches profiles; switching stops it first.
- On Android TV and Google TV, the launcher's continue row shows the profile you're in, and a card opens Reflux in that profile, straight to the title. A profile with a PIN keeps its viewing off the launcher.
- Reflux keeps its library out of Android's cloud backup and device-to-device transfer, since it holds your servers' sign-ins.

### Look & Feel

- On a tablet or a computer, what scrolls up under a page's Back button (a show's season tabs, for one) no longer shows through beside and behind it, down to the button's lower edge; the shade fades out softly just below the bar.
- On a TV, the Reflux mark at the top of the closed side menu is shown whole; its loop was cut off on the right.
- On a work's page, the watched and favorite buttons (and download) are one group that moves together, so a lone heart is never left on a second line; on a phone with a half-watched film, Resume, From the start (now a quiet text button), watched, and favorite share one line.
- Reflux opens with its mark drawing itself on Android 12 and later, greets a first run with it, and shows it flowing while a library is being built or read, or a video is loading, instead of an empty page. With reduce motion on, it stays still.
- A refreshed look across Reflux. The navigation on every device is a calm frosted layer that floats over your media, with where you are shown by a lit pill and a small bar, not by color. On tablets, desktops, and Google TV, Home's featured title and a title's page now run their artwork under the navigation.
- On a TV, the navigation rail stays out of the way until you go to it, then widens into a frosted panel with the names.
- On Android phones and tablets, artwork now reaches the top of the screen, under the status bar, and the navigation sits clear of the gesture area.
- Media Atmosphere, in Settings: let a title's artwork tint the space around it on Home and on its page. It is off unless you turn it on.
- If you've asked your system for high contrast (Android's high-contrast text or contrast setting, a Windows contrast theme, GNOME's high contrast), or turned off transparency effects on Windows, Reflux uses solid surfaces instead of frosted ones, and high contrast also brightens secondary text, edges, and the focus ring.
- Buttons and cards now dim briefly while you press them.

### Accessibility

- On Android, the mini-player can be reached by a screen reader: its title and status are the way back to the player.
- Screen readers: while a video plays, or a sheet is open, only what is in front can be reached, not the page behind it. Pages, sheets, the player, and its lists say their name as they open; notices, failures, and how many results a search found are spoken; every control says what it is and whether it is on, open, or selected.
- Screen readers: cards and the player's speed button say their title or value once, an open player list comes right after its button, and a question that appears in place is announced.
- With a screen reader on, the player's controls stay on screen instead of fading away, and the timeline and volume can be moved from it. On a TV, play, pause, and the ten-second seeks are offered as actions.
- Reflux follows the system's reduce-motion setting (Remove animations on Android, Show animations on Windows, Animations in GNOME), and says "Loading…" in words when it does.
- Reflux follows the system's text size on Windows and Linux as it already did on Android, and buttons, fields, and Home's opening title grow with large text rather than cutting it off.
- On touch screens, tabs, the player's lists, and its timeline are comfortably large enough for a finger.

### Stability & Sources

- On a tablet or a computer, each source in Sources has In your library and Refresh on its card, with a clearer arrow for opening it; opening it shows its libraries, Open, Sign in again or Change, and Remove. Phones and TVs work as before.
- Reflux for Windows and Linux won't open a library made by a newer Reflux; it says so and leaves the library untouched.
- Plex servers can be added, by your Plex account, a Plex token, or nothing at all where the server lets your network in. Their films and shows join your library like any other source's, play directly, can be downloaded, and keep what you watched in step with Plex.
- Every source has its own page under Sources: everything on it, or on one of its libraries, whether or not it is in your library, with what you watched and the same Play, versions, and downloads.
- A source, and each of a server's libraries, can be switched out of your library without disconnecting it. It stays under Sources, where you can still open and play it; what you watched is kept; switching it back on brings it all back at once, with nothing to scan.
- Libraries you left out of a server before are kept out of your library, and can now be opened from its page.
- A server that no longer accepts Reflux's sign-in says so, and asks you to sign in again, instead of only saying it can't be reached.

### Platforms & Installation

- Development builds of the Android app install as a separate app, "Reflux (debug)", beside the one from a store.
- Reflux for Android has its permanent identity for Google Play and the Amazon Appstore. Development builds installed before this one are a separate app and can be uninstalled.
- Reflux for Windows comes as a zip and Reflux for Linux as a tar.gz, each with everything it needs to run (on Linux, apart from your distribution's libmpv). Extract it and run Reflux; nothing is installed. The Windows build is not yet signed by a publisher, so Windows may warn before it first opens; each download has a SHA-256 checksum to check it against.

### About & Support

- About Reflux has "Credits and technology": what Reflux is built on and the media servers it works with.
- About Reflux now has "Help and feedback", which opens Reflux's support page (on a TV it shows the address), and "Save a support report": a short text file with your Reflux version, your device, what it can play, your sources' kinds and states, how the last playback went, and recent problems, to attach to a bug report. Passwords, tokens, server addresses, file paths, and titles are taken out of it, and Reflux never sends it anywhere: on a computer it is saved in your Downloads folder, on a phone or tablet you choose where to share it, and on a TV it is saved in the device's Download folder, under Reflux.

### Website

- Reflux's website shows Reflux as it is today, captured from real phones, tablets, TVs, and Windows; it names the support address (support@rsxdevelops.dev), credits Trakt, Jellyfin, and Plex as their owners ask, and says exactly what is sent to Trakt.
- The website's page titles read "Page | Reflux", and its pages tell search engines what Reflux is and when each page last changed. Small links (the logo, the RSX Develops credit, the documentation list) are easier to tap. Its pages no longer jump as they finish loading: the text is drawn once, in its final typeface.
- Reflux's website, reflux.rsxdevelops.dev: what Reflux is and how it looks on each device, where it runs and what it plays, its sources, downloads, how testing will work, documentation, the changelog, support, privacy, terms, and third-party notices.

## 0.9.0-alpha.2 — 2026-10-20

### Playback & Media

- "From the start" no longer loses your place: leaving within the first minute keeps where you were, in Reflux and on your Jellyfin server.
- A film's version can be made the one Play always uses ("Always play this"), and given back to Reflux ("Let Reflux choose"), from its versions on the details page.
- On a television, pressing Home while something plays pauses it and keeps your place, instead of leaving a frozen picture in a corner of the home screen on Fire TV.
- While Reflux is out of sight, it gives back the video decoder and sound to other apps, and picks up where it was when you come back.
- On Android, a Play button pressed while Reflux is in the background (a remote, a headset, a Bluetooth device) no longer starts the sound with nothing on screen; your film waits, paused, for you to come back.
- An episode in more than one copy shows "2 versions" beside it on its show's page: see each copy, play the one you want, or make one the copy Play always uses for that episode. If your choice can't be used right now (its source is away, or this device can't play it), Reflux says so and keeps it.
- A version that is a different cut from the recommended one now says so, with its running time.
- On Windows and Linux, the recommended version of a film or episode now follows what your computer actually does: which formats its graphics hardware decodes (found out shortly after Reflux starts, and confirmed by what you play), and the screen Reflux's window is on, including a second monitor. Before, Reflux assumed every computer decoded the same formats in hardware and judged by the main screen.

### Navigation & Controllers

- With a keyboard, a controller, or a remote, going back from several pages in now returns to what you chose on each page, instead of the top of the page.

### Search & Typing

- Searching with a Fire TV remote no longer starts with a stray letter.

### Home & Discovery

- On Android TV and Google TV, what you are watching and the next episode of your shows are offered on the home screen's Watch Next row, and choosing one opens Reflux and plays it from where you were. It follows your progress in Reflux, and something you remove from that row stays off until you play it again.
- Choosing an episode from the TV home screen's Watch Next row opens that episode's page in Reflux, instead of a page saying it was no longer in your library.

### Library & Metadata

- Identify: when Reflux has a movie or show wrong, or isn't sure, tell it what it is from its page. Search, choose from results with their year, poster, and summary, and Reflux remembers it, keeping your progress, favorites, and chosen version. "Let Reflux identify it" takes it back.
- Episodes in a folder with no show name (just `S01E01.mkv`) are a show of their own folder, instead of one show mixing every such folder, and Reflux offers to identify them.

### Offline

- Keep a single episode for offline from the mark beside it on its show's page, or from the episode's own page, and a whole season with "Download season". A show is only shown as downloaded once every episode is; until then it says how many are ("3 of 30 episodes on this device").
- A Downloads page, from the download button in the navigation, lists everything kept on the device, on its way, or that didn't finish, with pause, continue, try again, cancel, and remove.
- Watch offline on Windows and Linux: films, episodes, and seasons are kept in Reflux's own data folder and play without their source, as on Android.
- Asking again to keep something whose download was paused or didn't finish picks it up again.
- When the version you chose can't be downloaded right now, the offline sheet says so before keeping another one.

### Accessibility

- Screen readers no longer briefly find the page you are leaving alongside the one you are opening.

### Stability & Sources

- Fire TV and Android 8 to 13: artwork and WebDAV shares no longer fail, which they did on every system before Android 14.
- A Windows or NAS share left idle no longer shows as "Not connected" until the next check: Reflux now reconnects first when the connection it kept went stale.
- Web shares (WebDAV: a NAS, Nextcloud, a web server) can now be added on Android phones and tablets, Android TV, Google TV, and Fire TV. Before, connecting one failed with "Nothing answered at that address".
- Removing a Jellyfin server now also signs this device out of it, so the server stops accepting Reflux's old sign-in. Your other devices and apps stay signed in, and the server is removed from Reflux at once even when it can't be reached.
- Web shares are only ever asked about their own address: a share whose listing names another server or a folder outside the share no longer sends your sign-in there.

### Platforms & Installation

- Fire TV and Android 8 to 11: panels and the navigation bar are solid where the system cannot blur, instead of showing the screen behind them through their glass.
- On Fire TV, Reflux no longer writes what you are watching into the system's TV listings, where Fire TV's home screen never showed it.

### About & Support

- About Reflux, at the end of the Media sources page, says which version you have, what Reflux keeps on your device and what it sends where, credits Trakt for titles and artwork, and lists the software Reflux is built with, each with its license.
- About Reflux says who owns Reflux: it is proprietary software by RSX Develops, all rights reserved, under "Copyright and ownership". The software Reflux is built with keeps its own licenses, listed separately under "Third-party software".
