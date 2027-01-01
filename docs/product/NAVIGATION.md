# Navigation and Source Libraries

The specification of M3 (ROADMAP.md), with the final structure M8 gave it: how the viewer moves through Reflux, and how the sources and libraries the unified library is made of are controlled. What was run to verify it is in VERIFICATION.md; the decisions behind it are in DECISIONS.md, 2026-11-02, "Navigation and source libraries", and 2026-11-11, "The navigation's final structure".

## 1. Global destinations

Four primary destinations, the library itself, and a **utility area**, the same on every platform. M8 settled this structure; M9 changes how it looks, never where anything is.

| Destination | Kind | What it is |
| --- | --- | --- |
| Home | Primary | The unified library's feed: Continue Watching, Next Up, rows. Recently Added holds everything added in the last seven days, however many, and, where those leave room at the end of the row, the newest dated works before them until it is full (HOME-13, B-385) |
| Movies | Primary | Every film in the unified library |
| Shows | Primary | Every show in the unified library |
| Collections | Library page | The servers' collections and Reflux's film series, then any made in an earlier version (LIB-13). Not a destination every profile passes through (D-83): it is in the navigation, among the pinned places where the profile puts it and after them until then (B-348), once a server has given a collection or the profile has one from an earlier version, unless "Collections page" in Settings, Appearance, Navigation is turned off; it can be turned on there too (B-343). Otherwise it is reached from Home's collection rows and a film's page. There is no Movies \| TV Shows \| Collections selector (B-214's, removed by D-83) |
| Search | Primary | Smart Search over the unified library: titles (also by original name, and one mistake in a long word), a surname that is one person's, genres, years and the rest in plain words. Idle, it offers recent searches, a few suggestions from what the viewer has finished that Home does not show, and the genres of three works or more |
| Downloads | Utility | Every copy kept on this device (only where the platform keeps copies) |
| Sources | Utility | Every source, its state, its libraries, inclusion, and the way into each source's own library |
| Settings | Utility | Every setting, by subject: a list of categories, a page for each, and a search over all of them ([SETTINGS.md](SETTINGS.md)) |
| Profiles | Utility | Who is watching: the profiles, switching (choosing another's row), logging out, adding one, deleting another, and the open profile's name (docs/product/WATCH_STATE.md, "Profiles"). On a phone, also the way to Downloads, Sources, and Settings, which open above it (section 2) |

**One home for each setting** ([SETTINGS.md](SETTINGS.md), since Beta 5). A setting is in Settings, under its subject, and its page says whether it is the open profile's or the device's. The Profile page keeps who is watching: the profiles and the open one's name. This replaces RC 1 Part 2, A (2026-12-04), which kept a profile's settings on the Profile page. Another profile's row keeps its menu, which only deletes it. A choice the player remembers for a profile (a work's subtitles) is not a setting and has no row.

**Pinned places** (SRC-01, SRC-11, SRC-12; D-22) come between the two: up to six sources, libraries and folders the open profile has put in its navigation, in its own order. A pin is a section of its own (`Destination.Pinned`): Back from it leads Home, and Sources is not lit. It is made and undone with Pin on a source's page, on a source's card, and beside each library in Sources, where the pins are also moved and unpinned under "Pinned". It is the profile's: another profile has its own, or none.

**Four words, one meaning each** (SRC-12). A *source* is a place Reflux is connected to: a server, a share, or a folder on this device. A *library* is what a server calls one. A *folder* is a folder of a source. A *collection* is works put together in Reflux. Each has an icon of its own, a pinned library's or folder's page names its source, two pins of one name show their sources beside it, and a screen reader hears the name, the kind and the source ("Films, library of Living Room").

Each is a **section** of the navigator: choosing one replaces whatever was stacked above the previous section. Home is the root. Everything else (a work's page, a listing, a source's library, forms) stacks above the section it was opened from.

## 2. The back stack

`Navigator` keeps one stack: `Home`, then at most one other section, then pages opened from there.

- Back pops one page. From a section reached from the navigation it returns to Home. At Home it returns false and the platform leaves the application (Android) or does nothing (desktop).
- **What a phone's Profile opens is stacked above it** (RC 1 Part 2, A): Downloads, Sources, and Settings chosen on the Profile page are opened above Profile (`Navigator.nest`, `AppState.openUtility`), so Back from them, and from what they open (About from Settings), returns one step at a time to Profile and then Home. Such a page shows the Back button in its corner as any stacked page does, and the profile entry, lit. Chosen from the navigation (a rail, a sidebar, the bumpers, a shortcut, Menu for Sources) a utility destination is a section as before, and Back goes Home.
- Choosing a section clears the pages above the previous one. Choosing the section already shown returns to its top (its stacked pages are dropped).
- Panels (the offline sheet, the folder picker) and the player are not pages: Back closes them first, in that order: text field (desktop), folder picker, offline sheet, player (the player owns its own Back), then the stack.
- On a television, Back on a section's own page while focus is in the page moves focus to the navigation's current destination first; Back from the navigation then pops. This is the platform convention, and it means Back never leaves the application from the middle of a row.
- Each page keeps its scroll position, season choice, and the item it was left from (`rememberSaveableStateHolder` keyed by the page, and `rememberFocusReturn`), so returning to it finds it as it was. Back to a phone's Profile finds it scrolled where it was, with focus (for a keyboard, a controller, or a remote) on the link that was chosen (`UtilityNavigationTest`).

## 3. Navigation by platform

The information architecture never changes; where the navigation sits follows the window (`AdaptiveLayout.navigation`):

| Window | Navigation | The utility area |
| --- | --- | --- |
| Phone, portrait | A floating bar along the bottom, as wide as its destinations: Home, Movies, Shows and Search as icons with no permanent words, and between Shows and Search one place the profile chooses (D-83, [B-343](../BETA-BUG-TRACKER.md#b-343)): a pinned source, library or folder, Collections, or none. Unchosen, it is the first pinned place shown, else Collections where that page is on. What is not in the bar is in Profile, under "More"; no page has a row of places across its top | One entry at the top right of each section's page: the profile ("Profile and settings", or the viewer's initial once there are several), which opens Profiles, where Downloads, Sources, and Settings are, under "More"; they open above Profile, and Back returns to it |
| Phone, landscape | A compact rail on the left: the bar's destinations in the bar's order, as icons | One entry at the rail's foot, the profile, as when the phone is upright: a phone's short side has the height for the library and one more, not for eight (found by the M8 architecture challenge) |
| Tablet | A rail on the left, a solid column at the window's edge: icons with their names beneath; fixed at every size | At the rail's foot |
| Desktop | A sidebar on the left, a solid column at the window's edge: the wordmark, then icons with their names beside; shrunk to the mark and the icons alone, and back, by a controller's Start (≡) or by choosing Reflux's name at its head (F-P1; on a tablet's rail the name still goes Home). Shrunk, each icon and the mark name themselves to a resting pointer, beside them rather than above, where a label would cover the icon above (RC 1 Part 2, P2; `SidebarCollapseTest.aShrunkSidebarsIconSaysWhatItIsBesideIt`) | At the sidebar's foot |
| Television | A narrow solid rail on the left, icons only, which widens over the page to show names while it has focus; the page does not move | At the rail's foot |

The profile entry is named after the viewer once there are several profiles, and "Profiles" (or "Profile and settings" on a phone) while there is one. The sidebar shrinks to its icons since the owner's CachyOS audit brief (2026-11-24, F-P1; DECISIONS.md, same date), which replaced "not in 1.0" for it: only the sidebar, not a tablet's or a television's rail nor a phone's bar; focus stays where it is, the page takes the room it gives, every destination keeps its name for a screen reader, and the choice is kept. Not in 1.0: minimizing the phone's bar on scroll, unless M9's accessibility review supports it (DECISIONS.md, 2026-11-11).

**Collections** (LIB-13) is a section of its own, `Destination.Collections`, with one collection's page (`Destination.Collection`) stacked on it. It lists the servers' collections and Reflux's film series together, at first alphabetically, with the order, filters, search and looks of every library page (B-347); a card says the name, the number of titles and the server's name or "By Reflux". A collection opens in the standard grid with sort and filter. Nothing makes, renames, fills or reorders one. Those made by hand or saved from a view in an earlier version follow in a group titled "Made in an earlier version": they open, and have one action, Remove, which asks first, deletes nothing from disk and can be undone while the notice shows. Every read and removal is bound to the open profile.

**Where the pins are.** In a rail or a sidebar they follow Search, under the word "Pinned" and a hairline of their own, so that Reflux's own places and the ones the profile chose are told apart (Beta 5). A pinned row has a **menu of its own**: a right click, a long press, a remote's Menu or a controller's X opens it, with Change icon, Move up, Move down, Hide from navigation, Arrange navigation and Unpin; the pinned page has the same menu behind a visible button, so nothing depends on a gesture nobody was told of. Collections has the same menu without Change icon and Hide: its mark is Reflux's own, and Unpin keeps its place (B-348). **Change icon** offers Reflux's marks, the artwork of the place's own titles, and Default icon, which takes the choice back. The choice is kept with the pin, for the profile; artwork that is no longer there falls back to the kind's mark. With more destinations than the window has height the list scrolls under Reflux's name; what has focus is brought into sight with its whole ring, and a press moves nothing. A phone's bar and compact rail have no room for them: there they are a row across the top of Movies, Shows and every pinned page, and a list in Profile under "Pinned" (D-22). A pin whose source is away, needs signing in to, or no longer has the place stays, with the mark of something that is not there, and its page says why.

How each of these looks (M4, refined in M9): one family of functional material, one lit mark with a leading bar for where the viewer is, which travels to the destination they go to, Reflux's own lockup or mark at the head of a sidebar or rail, and, since D-67, a solid column attached to the window's left edge on a tablet, a desktop and a television, which every page, Home's hero and a work's header included, begins beside. DESIGN.md, "Visual System 2.0 (M4)", "Navigation surfaces" and "Hero artwork and the navigation". None of it changes where the navigation is, what it holds, or how focus moves through it.

- Icons without words always say their names to assistive technology, with the role of a tab and whether they are selected; a pointer resting on one shows its name.
- Pages stacked above a section show a Back button at their top-left on touch and pointer layouts (a remote has its own Back).
- The library-activity sign and, with a controller in hand, the button prompts sit at the top-right of the page on rail and sidebar layouts.
- Directional input, wherever the navigation runs down the side (television, and a keyboard or controller on the others): Left from the page's first column enters the rail, on the current destination. A Left that the toolkit would send only partly left (to a button above, in a centred column) goes to the rail instead. Right from the rail returns to the control focus left from, whether it got there by Left or, on a television, by Back. Up and Down move one destination at a time, through Home, Movies, Shows and Search, the pinned places that are shown and Collections where it is shown, and then the utility area, in that order; there are no other stops in the rail. A controller's bumpers step through the same list.
- Television: the rail widens over the page (from 64 to 216 dp, the page where it was) while it has focus, to show the names; its items stay the same focusable controls, so focus never drops as it widens. A page that arrives, or gains its main action, takes focus unless the viewer is already in the page.
- Desktop: Ctrl+1 to Ctrl+6 go to Home, Movies, Shows, Search, Downloads, and Sources, also from a text field; Escape is Back; the mouse's back button is Back on Windows; `I` puts the player in the mini-player and brings it back (section 8). Tab walks the page in the order it is built, then the sidebar drawn beside it.

### Pinned places and the navigation's arrangement (D-83)

Sources and libraries are the library's organisation; pinning is how a profile puts one in its navigation. A whole source, one of its libraries or one of its folders can be pinned (SRC-01, at most six). On the **Navigation** page (Settings, the Pinned section of Sources, and a phone's Profile) each pin:

- has a **mark**: its kind's (a server, a share, a library, a folder), or one the viewer chooses from twelve (film, television, star, heart, family, kids, music, anime, documentary, sport, archive, travel), so pins stay told apart where the navigation shows icons alone (a shrunk sidebar, a television's closed rail, a phone);
- can be **moved** up or down, **hidden** (it stays pinned and keeps its place, but the navigation leaves it out; it is still listed in Sources and on the Navigation page), or **unpinned** (with Undo).

The page also turns **Collections** on or off in the navigation, and on a phone chooses the bar's place **between Shows and Search**. Turned off, Collections leaves the navigation and nothing is deleted; Home's collection rows and a film's page still lead to them. Everything is the profile's own and kept across restarts. A pin's mark and hiding are stored as an optional fifth field of its entry, written only when set: Beta 3 reads such a list as the same pins in the same order, and a list with nothing chosen is stored exactly as Beta 3 stored it (`NavigationChoicesTest`).

### The toolbar of a library page

Movies, Shows and a pinned library have three icons beside their name: Sort, Filter, and a magnifier. None has a word beside it; each says its name to a screen reader and to a resting pointer. The magnifier opens into a field in its place: the icon stays at its head as the button that goes on to what was found, the works narrow while it is typed in, and a cross closes it. The field shows no label and no placeholder. Closing it, or Back, shows everything again with the sort and the filters as they were. It finds within the page; the Search destination finds everywhere.

### A page scrolls wherever it is touched

A page's scrolling surface is as wide as the page; its content keeps to its column inside it. The wheel or a finger in the empty space beside the rows moves the page. A list within a page still takes what is over it first, and the navigation scrolls by itself. New pages use `Page`, never a narrow scrolling column.

## 4. The unified library and source libraries

- **The unified library** ("show me my media") is Home, Movies, Shows, Search, Continue Watching, Next Up, Watch Next, collections, and every work's page reached from them. It is made of the versions that are **included** (section 5).
- **A source library** ("show me what is on this source") is a page under Sources: one source, or one library of a source, its films and shows, whatever its inclusion. It reads the same index; nothing is copied into another store.

- **A folder** of a folder source or a share is a page too (SRC-11): the source's page lists the folders at its top with what each holds. "A/B" is what is in "A/B" and below it, and nothing of "A/Bc".

**A library page** (`LibraryGrid`) is the same thing for Movies, Shows, a source, a library and a folder: the count, the order, the filters, and the works.

- Orders and filters come from one model (`LibraryView`, library layer), kept for each profile and page. Only filters that would change something are offered. Films and shows together can be shown as All, Films or Shows; a show then says "Series" in its caption, and a screen reader hears "Film" or "Series".
- The choices are the same everywhere and their form follows the window (UX-26): a sheet from the bottom on a phone and a tablet held upright, a panel at the right on their side, a menu beneath its button on a desktop, and on a television one step at a time, with one button for both. The page behind follows each choice at once.
- What is in force is above the works, each gone with one press, with Clear all. Where nothing is left the page says which filters did it and offers the way back.
- A source's, library's or folder's page has "Find on this page", which finds nothing outside it.
- A show opened from such a page lists the episodes that place has, and says how many more there are and where.
- Every state has its own words and its own way out: being read (Sources), away (Try again), signed out (Sign in again), a library or folder that is gone (Unpin, or the whole source by choice, never in its place), nothing there (Check again), and works Reflux is unsure of (Identify). What the last reading left out is counted with its reason (samples, trailers and extras, disc copies).

A work's page and playback know the scope they were opened in (`LibraryScope`):

| Scope | Versions considered | Seasons and episodes listed |
| --- | --- | --- |
| Unified | Included versions | Those with an included version |
| A source (or one of its libraries or folders) | That source's versions (in that library, or below that folder), and copies kept on this device of them | Those with such a version |

Both scopes use the same Media Core identity, Best Version, planner, and engines. The same film on two included sources is one work in the unified library with two versions; on each source's page it is the same work with only that source's version. Watch state belongs to the work in every scope.

## 5. The source model

Four independent questions about every source:

| Concept | Stored as | Changed by |
| --- | --- | --- |
| **Connection**: can Reflux sign in? | `source.sign_in_required` | A scan the server refuses (its credentials no longer work); signing in again clears it |
| **Availability**: is it reachable now? | `source.availability` | Every check and scan |
| **Inclusion**: does it take part in the unified library? | `source.included`, `excluded_section` | Only the viewer |
| **Browsing**: can it be opened on its own? | — | Always, for every source; its library page says when it is away |

None of them changes another. A source that is away stays included; a source excluded stays connected and browsable; a source that needs signing in keeps its inclusion and its library.

### Inclusion rules

A version takes part in the unified library when:

```text
its source is included
and its library is not excluded (a source without libraries has one, implicitly)
```

A copy kept on this device follows the version it was copied from: it is included when that version's source and library are. A copy whose origin source has been removed is included.

- **Source switch (master).** Off excludes all of the source's libraries. Each library's own switch is kept as it was and shown dimmed, with "Off because the source is off", so turning the source on again restores exactly what was chosen.
- **Library switch.** Off excludes only that library. Every library may be off while the source is on: the source then contributes nothing, and its row says "No libraries included" rather than leaving it to be wondered about.
- **A newly found library** is included (automatic by default). A library that disappears from the server leaves the list and its works leave the library at the next scan, as any removed file does; its switch is remembered, so a library that comes back with the same identity keeps the viewer's choice.
- **A source with no libraries** (a folder, an SMB or WebDAV share) has only the source switch. A source with one library shows that library, with its switch, under the source switch.
- **Removing and adding again.** Removal forgets the source's inclusion with the source. Adding it again is an explicit act of wanting it, so it starts included, with every library on. Watch history is kept either way.
- **Changing inclusion** is not a rescan and touches nothing: no credential, cached metadata, artwork, watch state, file, or download changes. The index already holds every version; inclusion is recomputed in the same transaction and every screen reloads.
- Libraries left out before M3 (the earlier "Libraries" choice, which stopped reading them) become excluded libraries at start, and are read again so that they can be browsed (DECISIONS.md).

### Edge cases

| Case | Behavior |
| --- | --- |
| Connected but unavailable | Listed with "Can't be reached"; its works stay in the unified library if included (dimmed where unplayable); its library page lists its works with the same note |
| Excluded, opened from Sources | Its library page lists and plays its works; the unified library does not show them |
| Included, temporarily unreachable | Stays included; nothing about inclusion changes |
| No libraries (server with none of films or shows) | "No libraries with movies or shows" on its page; source switch still shown |
| One library / many libraries | Library rows under the source switch, each with its own switch and a way into its library |
| Source off with libraries on | Libraries shown dimmed and kept; restored by the source switch |
| Source on, every library off | "No libraries included" on its row; nothing in the unified library from it |
| Newly found library | Included |
| Removed library | Leaves the list and the library; its choice is remembered |
| Same work on several included sources | One work, several versions (unchanged Best Version) |
| Removed and added again | Starts included; watch history intact |
| Offline local folder | As unavailable above; "Its drive or folder isn't there right now" |
| Empty source | Its page says it has no movies or shows yet |
| Credentials no longer accepted | "Sign in again" on its row and its page; availability is unavailable; inclusion kept |

## 6. Sources

| Source | Kind | Libraries | Watch state | Plays through |
| --- | --- | --- | --- | --- |
| Local folder | Folder | None | Reflux's | Its files |
| Jellyfin | Server | The account's film and series libraries, and its home videos and music videos, as mixed ones | Two-way | `PlaybackInfo` negotiation |
| Plex | Server | The server's film and show libraries | Two-way | Its files, direct (no server conversion in M3) |
| SMB | Share | None | Reflux's | The loopback stream server |
| WebDAV | Share | None | Reflux's | Its files |

**Extension point.** A new adapter implements `MediaSource` and one of `FileEnumeratingSource` or `CatalogSource`; if it has libraries, `SectionedSource` and `CatalogEntry.section`; if it is reached by address, a `SourceConnector`; and it is registered in each platform's factories and connectors. Inclusion, source pages, navigation, Best Version, and playback need nothing from it.

### Plex

- Connecting: the server's address, and either a plex.tv account (name and password: Reflux signs in once at plex.tv and keeps only the token), a Plex token in the password field with the name left empty, or nothing, for a server that lets the local network in without signing in.
- Identity: the server's machine identifier and the account, so adding it again is the same source.
- Libraries: the server's `movie` and `show` sections. Catalog: films and episodes per library, with their media, parts, and streams; shows for their names, years, and external identifiers.
- Playback: the part's file, direct, with the token in a header. Downloads: the same file.
- Watch state: viewed and position read on every scan and reconciled; progress, stop, played, and unplayed reported back (`/:/progress`, `/:/scrobble`, `/:/unscrobble`). Plex marks an item played past 90%, and keeps no position in an item about a minute long (seen on a real server).
- Titles: an item a server has no metadata agent for is titled after its folder ("Heat (1995)"); a trailing year is read as the year, as for Jellyfin, so the work unifies with other copies. A server in a container that calls itself by its container id is named "Plex".
- Not in M3: server-side conversion (the planner states what this device cannot play), plex.tv server discovery, PIN sign-in, and ending the device's plex.tv token on removal (the token is forgotten on the device). Recorded in ROADMAP.md.

## 7. Show, season, episode

A show's page lists its seasons as tabs and the chosen season's episodes; on a very wide window they stand side by side and the directions move across and down. An episode plays from its row; one with several versions also opens its own page, with its versions, from the row. The page opens on the season of the episode to watch next. The season shown is the page's state: it survives the player, an episode's page, and Back. Play on a show plays its Next Up episode (or the first). Continue Watching and Next Up on Home open the show's page on that episode's season, and Play there continues it; Watch Next, from outside Reflux, opens the episode's own page and plays it. Next-episode autoplay and the player's episode list follow the scope the show was opened in.

## 8. The player

The player is a takeover above the current page, never a page itself. While it is open everything behind it is inert to touch, pointer, focus, and assistive technology. Closing it returns to the page it was opened from, which was never left: its scroll position and the focused item are where they were. Playback opened from a source library plays within that source's scope.

### The mini-player (M9)

Where a device has one, what is playing can step aside into the **mini-player** while the viewer browses: the same session, shown in the navigation's dock (docs/product/PLAYBACK.md, section 18; DECISIONS.md, 2026-11-12). It is on the desktop and, since M10, on phones and tablets; a television has none.

| Window | The dock |
| --- | --- |
| Phone, portrait | A row above the bar: the picture, what is playing, play or pause, stop |
| Phone, landscape | The same row, in the page's bottom corner |
| Tablet, desktop | A card in the page's bottom corner: the picture above what is playing and its controls. A tablet window too narrow to give a card half its page (one of two side by side) has the row |
| Television | None |

- **Into it:** Back, the player's "Minimize player" button (top left), or `I`; where Back is a gesture, its progress previews the picture shrinking and a cancelled gesture changes nothing. A player showing a failure stays. Fullscreen is left for the window the viewer had. Ending playback is its own button in the player ("Stop playing", top right), and the dock's.
- **Out of it:** a click on the picture or on what is playing, the picture activated with a keyboard or a controller (it is a button), `I`, or Play on the same title. "Stop playing" ends playback and records the place.
- **While it plays there the page is the viewer's.** Navigation, focus, Back, and every key mean what they mean while browsing; nothing is inert. Media keys, mute, the volume keys, and `I` still reach what is playing. Back never ends it. At the root (nothing left to go back to), Back with it playing takes it into the system's window on a handheld (Android's picture-in-picture) instead of leaving it behind; paused, ended, failed, or with a question showing, Back is the system's own and the session waits in the dock.
- **A failure does not take the screen.** The dock says "Playback stopped" (announced), its picture is taken away, and it offers Try again where that can help, and Close; its picture, or the key, opens the player with the failure.
- **Its place is the navigation's.** Pages end clear of it and notices are said beside or above it. What covers the page (the offline sheet, a folder picker, the question of who is watching) covers it too, and takes its picture out of sight while the sound goes on.
- **One session.** Playing something else ends it first and the new playback has the screen. A profile switch, or removing the source it plays from, ends it first.
- **To assistive technology** it is one named part of the screen, "Mini player", with three stops in the page's focus order after the page: what is playing and how it stands (activating it returns to the player), play or pause, and stop. A failure and "Still watching?" are announced when they happen; nothing takes the screen to say them.

**Note (2026-11-13).** On the desktop, Escape in the full player puts it in the dock; it ends playback only from a failure or the dock's Stop.
