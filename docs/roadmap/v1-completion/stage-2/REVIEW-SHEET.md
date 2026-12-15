# Page review sheet (UX-22)

One page per page of the application. It is filled in before a new or changed page is accepted, and its renders sit beside the results ([AC-UX-22-1](../stage-1/FEATURE-INVENTORY.md)). The principles it applies are in section 4 of [UX-AND-DESIGN-SPECIFICATION.md](../stage-1/UX-AND-DESIGN-SPECIFICATION.md); how a page is accepted is in its section 13.

Fill in only what was looked at. Write "not reviewed" for the rest; a blank is not a pass. A render made in the JVM harness is a render, not a device result.

## Template

**Page:** &nbsp; **Form factors:** &nbsp; **Reviewed by / date:**

| Question | Answer |
| --- | --- |
| Main action: the one thing most people come here to do. Is it the most prominent thing, and the only `PRIMARY` button? | |
| Fewest steps: how many presses or touches from where the viewer is to the main action done? Could one be removed? | |
| Familiar pattern: which pattern the viewer already knows does this page use? Where does it depart from it, and why? | |
| Feedback: what answers each action, and how soon? What does a screen reader hear? What does motion do, and what is there with motion reduced? | |
| Limits: the longest name, the largest text, no items, one item, thousands; what the page does at each. Does anything clip, overlap or scroll sideways? | |
| Exclusions: what is deliberately not on this page, and where it is instead. | |
| Input: reachable with a remote alone, a controller, a keyboard, a pointer and touch? What does Back do, step by step? | |
| Accessibility: names, states, focus order, contrast, text size. | |

**Renders** (saved beside the results, looked at, not only counted), at the six sizes the developer accepted on 2026-12-13 (D-56). `ReviewSize` in the JVM harness holds them, and a test checks that each gets the layout it is named for.

| Size | dp | Layout it gets | Normal text | Largest text |
| --- | --- | --- | --- | --- |
| Phone, portrait | 360 × 780 | Phone, bottom bar | | |
| Phone, landscape | 780 × 360 | Phone, rail at the side | | |
| Small tablet | 960 × 600 | Tablet, rail | | |
| Large tablet | 1280 × 800 | Desktop, sidebar | | |
| Desktop | 1440 × 900 | Desktop, sidebar | | |
| Television | 960 × 540 at twice the density | Television, rail | | |

What these renders cannot show:

- They are drawn by the toolkit on a computer. They show layout and order, not a device's colours, fonts, refresh rate, speed or touch.
- From 1200 dp wide, a tablet has the desktop's layout: at 1280 × 800 the render differs from a small desktop window only in size. Touch, density and the system's bars are the device's to show.
- The system's bars, a camera cut-out and the on-screen keyboard are absent unless a test passes them in.
- A television is the desktop build told that it is one. Overscan and distance are not shown.

A render is never a device result; phones, tablets and televisions are checked as [PLATFORM-QUALIFICATION.md](../stage-3/PLATFORM-QUALIFICATION.md) says.

**Evidence:** tests that show it; environment of each (JVM harness, emulator, VM, physical device).
**Open points:** what was found and left, with its tracker ID.

## Example: Settings

Filled from `screens/SettingsScreen.kt` and [SettingsTest.kt](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/SettingsTest.kt). Reviewed against the code and the JVM tests only.

| Question | Answer |
| --- | --- |
| Main action | Find a setting and change it. There is no `PRIMARY` button; the page is a list, and each row is its own control. Focus starts on the first device row ("online"). |
| Fewest steps | A visible row: one press to change it. A hidden one: type a word in the search at the top, then one press on the row found, which is changed where it is found. A part of Advanced: one press to open it first. |
| Familiar pattern | A grouped settings list with a search field over it: Library, Appearance, Sound and touch, then Advanced, closed until opened. Each setting is found by its name or an everyday word ("text size", "vibration", "captions"). |
| Feedback | The search says how many it found ("2 settings") or "No setting matches ...", also to a screen reader. A found setting says whose it is ("This device: Appearance"). A switch's thumb travels, a value steps, Advanced opens under its heading (see [MOTION.md](../../../product/MOTION.md), "Changes in place"). Motion reduced: no travel. |
| Limits | At the largest text nothing is cut or outside the window, on a phone and at a desk (`AccessibilityTest.everyOtherPageSurvivesTheLargestTextSize`, JVM). Long profile names: not reviewed. The search with no match is tested (`zzqx`). |
| Exclusions | No profile rows (name, PIN, history, switch, log out): under "This profile" there is one way to the profile's page, and a profile setting found by the search leads to its row there. A setting only a device has is left out where the device has none ([NAVIGATION.md](../../../product/NAVIGATION.md)). |
| Input | A remote reaches every row (`aRemoteReachesEveryRow`, on a television in the harness). Back: the first press lets go of the search field, the next clears the search, the next leaves the page (`aSearchSaysItsCountChangesTheSettingWhereItIsFoundAndBackClearsIt`; [INPUT_MODEL.md](../../../product/INPUT_MODEL.md)). Touch, pointer and controller: not reviewed. |
| Accessibility | Group headings are headings; Advanced says "Expanded" (tested). Contrast, text size and focus order: not reviewed. |

| Size | Normal text | Largest text |
| --- | --- | --- |
| All six | Rendered by `PlainPagesTest` (`plain-settings-…`) and looked at on 2026-12-13: nothing cut, one even background; in a landscape phone the first group is in sight and the rest is below it | not rendered at the six sizes |

**Evidence:** `SettingsTest` (JVM harness): every setting has its place and its name finds it first; the page says whose a setting is and keeps Advanced closed; the search's count and Back; a remote reaches every row. No device result.

## Example: Search on a phone

Filled from `screens/SearchScreen.kt` and [PhoneSearchTest.kt](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/PhoneSearchTest.kt). Reviewed against the code and the JVM tests only; the test lays out a 360 × 740 dp phone with a keyboard 290 dp high.

| Question | Answer |
| --- | --- |
| Main action | Find a film or show by typing its name. The field is the page's lead and has focus on arrival. There is no `PRIMARY` button. |
| Fewest steps | Open Search (the bar's fourth icon, after Home, Movies and Shows), type: results follow each letter, one press opens one. The keyboard is the system's. |
| Familiar pattern | A search field with a clear button inside it, and a list of rows, each a small poster, its name and what it is, as phones' own search pages are. Back puts the keyboard away, then clears the search, then leaves. |
| Feedback | Results follow typing at once. "Clear search" empties the field at once; the old words fade over 180 ms and a screen reader hears "Search cleared". A word typed in the next frame is there at once (`whatIsTypedRightAfterClearingIsThereAtOnce`). Nothing found keeps the query in the field and offers ways on. |
| Limits | At least three whole results are in sight between the field and the keyboard, also with the mini-player open (`threeResultsAreInSightWhileTypingWithTheMiniPlayerOpen`). The field stays where it is while the results scroll under it; moving the results by hand puts the keyboard away and keeps what was typed (`theFieldStaysInReachAndAScrollPutsTheKeyboardAway`). Longest names, largest text, a landscape phone: not reviewed. |
| Exclusions | Posters in a grid: a phone has rows instead, so more of them are in sight above a keyboard. The on-screen Reflux keyboard button is for a desk with a mouse only. |
| Input | Back as above (`backClearsTheSearchAndThenLeaves`). A touch scroll hides the keyboard. A controller or remote on a phone, and a hardware keyboard: not reviewed. |
| Accessibility | The field is named "Search your library"; a row is one stop with a full description. TalkBack's order and contrast: not reviewed. |

| Size | Normal text | Largest text |
| --- | --- | --- |
| All six | not reviewed (the tests save `phone-search-typing` and `phone-search-typing-playing` at 360 × 740 dp only) | not reviewed |

**Evidence:** `PhoneSearchTest` (JVM harness, with the system keyboard simulated). Not run on a physical phone.

## The other changed pages

Each sheet below was filled from the page's code and from the renders of `ReviewRendersTest` (JVM harness): every page at the six sizes, saved as `review-<page>-<size>.png`, and at the largest text (twice the system's size) as `review-<page>-<size>-text.png`. The renders were looked at as contact sheets of the six sizes side by side, on 2026-12-14; where a size was not looked at, the sheet says so. Nothing here is a device result. "Rebuilt next" marks Home, Details, Search, Downloads and Profiles: for those the sheet records what is wrong and nothing was redesigned.

Answers shared by the library pages (Movies, Shows, a source, a folder): **Input** is reachable with a remote, a controller, a keyboard, a pointer and touch (`LibraryPagesUiTest.theSameThreeChoicesGiveTheSameViewInEveryForm` drives all six forms); Back closes an open panel, then leaves the page. **Accessibility**: the heading is a heading, a card is one stop with its title and year, a panel is named and takes focus (`GalleryTest.aMenuAndADrawerOpenHoldFocusAndGiveItBack`); contrast and TalkBack's order are not reviewed.

### Movies and Shows

| Question | Answer |
| --- | --- |
| Main action | Open a title. The posters are the page; there is no `PRIMARY` button. Focus starts on the first poster. |
| Fewest steps | One press from the page to a title's page; two to change the order or a filter (the button, the choice). From Home, one press on the navigation. |
| Familiar pattern | A poster grid under a heading with its count, and a Title and Filter button beside it that open a menu and a sheet; a television has one "Sort and filter" button. |
| Feedback | A read that takes long shows the heading at once and the posters' places after 400 ms (`PageStatesTest`, "Movies - loading"); a quick read shows none (`aQuickReadDrawsNoPlaceholders`). "11 titles" or "3 of 10 titles" follows the filters. No movies: "No movies yet" with Add media (`PageStatesTest`). |
| Limits | Eleven titles in the render; thousands are a lazy grid. At the largest text on a phone the three posters stay and a long title ends in an ellipsis on one line ("Blade ..."), whole to a screen reader. A landscape phone has the heading and controls in sight and the first row of posters just below. |
| Exclusions | Source and folder views are on their own pages; pinning is on those pages, not here. |
| Input / Accessibility | As above. |

Renders: all six sizes looked at (Movies); Shows is the same page and was rendered at all sizes but looked at only through the shared code. Largest text looked at on the phone. **Evidence:** `LibraryPagesUiTest`, `PageStatesTest`, `KeptPageUiTest`, `ReviewRendersTest` (JVM harness). **Open points:** none found.

### A source's page and a folder's page

| Question | Answer |
| --- | --- |
| Main action | Open a title held by this source. No `PRIMARY` button. |
| Fewest steps | From Sources, one press on the card, one on "Open library" (or a folder chip); then one press on a title. |
| Familiar pattern | The library page's grid with, above it, All, Films and Shows, then folders as chips; a folder is a page of its own with a Back button. |
| Feedback | Reading, away, gone, signed out and empty each say what happened and offer a way on (`everyStateOfASourcesPageHasItsWordsAndItsAction`). Pin and the sort and filter buttons answer at once. |
| Limits | On a landscape phone the folders push the first poster row below the fold. At the largest text on a phone the folder's name was cut to "Breaking ..." on one line; it now takes two lines (`TypographyRulesTest.aFolderPageNamesItselfWholeAtTheLargestTextOnAPhone`, fixed here). |
| Exclusions | The source's own settings (switch, refresh, remove) are on Sources. |
| Input / Accessibility | As the library pages. The pin button says "Pin" on a phone and "Pin to sidebar" elsewhere: the phone pins to a row at the top of Movies, not to a sidebar. |

Renders: source and folder looked at at all six sizes, folder at the largest text on a phone. **Evidence:** `LibraryPagesUiTest`, `TypographyRulesTest`. **Open points:** none left; the heading fix above.

### Sources

| Question | Answer |
| --- | --- |
| Main action | Add media: the one `PRIMARY` button, top of the page, focused at the first run. |
| Fewest steps | One press to Add media; one on a card to open it, one more on what to do with it. |
| Familiar pattern | A list of cards, each folding open, with a switch for "In your library" and Refresh, as an accounts list does. |
| Feedback | Each source says its kind, whether it is there and whether it is in the library; updating and connecting are said. Empty: "Nothing has been added yet" with Add media. |
| Limits | At the largest text on a phone a card's line ("Folder · 10 movies · 2 shows") was cut to one line; it now takes two (`TypographyRulesTest.aSourcesCardSaysWhatItHoldsWholeAtTheLargestText`, fixed here). Many sources scroll. |
| Exclusions | What a source holds is on its own page; the global switches are in Settings. |
| Input / Accessibility | A remote reaches every card; on a phone the cards are closed and show only a chevron, on wider screens the switch and Refresh are beside each card. Not reviewed: TalkBack order. |

Renders: all six sizes and, at the largest text, all six sizes looked at. **Evidence:** `SourcesUiTest`, `PageStatesTest`, `TypographyRulesTest`. **Open points:** at the largest text on a phone on its side, a small tablet and the large tablet, the card's own controls (the switch and Refresh, beside the card) leave its name and description a narrow column: "Living Room" ends in an ellipsis and "10 movies" reads "10 mo...". Not fixed here: the controls would have to go beneath the name as on an upright phone.

### Profile (the open profile's settings and a profile's menu)

The profile's own settings are on the Profiles page, under "Main's settings" (name, PIN, Home layout, clear history), and each other profile has a menu ("Manage Sam"). There is no separate page, so this sheet is for that part of the page.

| Question | Answer |
| --- | --- |
| Main action | Change the open profile (its name or its PIN). No `PRIMARY` button. |
| Fewest steps | One press on a row opens its form; Save is in the form. A PIN is typed twice. |
| Familiar pattern | A settings list of rows with a value and a chevron; a menu of one entry ("Delete Sam...") for another profile, which asks "Keep" first. |
| Feedback | A wrong PIN is said at its field and shakes it; deleting asks first (`ProfilesUiTest`, `FieldsTest`). |
| Limits | A profile name's length and the largest text: the page scrolls; the profile menu render at the largest text was not reached (the "Manage" button was not found in that run), so it is not reviewed. |
| Exclusions | Switching and logging out are in the profile list above, not in Settings. |
| Input / Accessibility | Reached by every input in `ProfilesUiTest`. Not reviewed: contrast. |

Renders: the menu looked at at all six sizes; settings rows were in sight on the tablets and the desktop only below the list on a phone. **Open points:** the menu at the largest text.

### About

| Question | Answer |
| --- | --- |
| Main action | Read what Reflux is and what it sends where (none of it needs doing). The rows that open licences and notices are the only actions. |
| Fewest steps | From Settings, one press. Licences are one more. |
| Familiar pattern | An about page: name, version, maker, then a privacy statement and a list of rows. |
| Feedback | Rows open pages with Back. |
| Limits | Long privacy text wraps to the page width; at the largest text on a phone it scrolls. Not cut at any size looked at. |
| Exclusions | Credits and notices are their own pages. |
| Input / Accessibility | A remote reaches the text as focusable stops (`AboutUiTest`). Not reviewed: contrast. |

Renders: all six sizes looked at. **Evidence:** `AboutUiTest`, `PlainPagesTest`. **Open points:** none.

### Quick View

| Question | Answer |
| --- | --- |
| Main action | Play: the one `PRIMARY` button. |
| Fewest steps | X on a card (or a right press) opens it; one more press plays. From a card, Details is one press away. |
| Familiar pattern | A preview card over the grid on a desk and a television; a sheet from the bottom on a phone. |
| Feedback | It opens over the page and Back returns to the card it came from (`QuickViewUiTest`). |
| Limits | It covers the row it was opened from on tablets and the desktop; the title and its facts fit at every size looked at. Largest text on a phone: not reviewed beyond the render. |
| Exclusions | The cast, versions and episodes are on the work's page. |
| Input / Accessibility | Every input; the sheet is named and takes focus. |

Renders: all six sizes looked at. **Evidence:** `QuickViewUiTest`, `QuickViewFocusTest`, `PhonePagesTest`. **Open points:** none.

### The view panel (Sort and filter)

| Question | Answer |
| --- | --- |
| Main action | Choose how the page is ordered or narrowed; "Show N titles" closes it. |
| Fewest steps | One press for the button, one for a choice. The sheet's own "Show 11 titles" is the `PRIMARY` button. |
| Familiar pattern | A menu under the Title button; a filter sheet from the bottom of a phone or a panel at a desk; on a television a list of kinds, then one kind's choices. |
| Feedback | The page narrows as choices are made and says "3 of 10 titles"; the count is on the button. |
| Limits | All the filters fit a phone's sheet and scroll in it; the sheet never leaves the window (`PhonePagesTest`). |
| Exclusions | Searching by name is the "Find on this page" field, not a filter. |
| Input / Accessibility | Focus goes in, Back closes it and puts focus back on its button (`GalleryTest.aMenuAndADrawerOpenHoldFocusAndGiveItBack`, on a desk and a phone). |

Renders: all six sizes looked at. **Open points:** none.

### Home (rebuilt next)

| Question | Answer |
| --- | --- |
| Main action | Play what is featured or continue what is part-way: Play is the `PRIMARY` button. |
| Fewest steps | One press from arrival. |
| Familiar pattern | A hero with rows of posters under it. |
| Feedback | A first run, a library being built, a library read slowly, sources away and an empty library each have their words and action (`PageStatesTest`). |
| Limits | **Wrong:** on a phone upright the floating bar covers the first row's captions at rest; on a phone on its side the hero fills the window and no row is in sight; at the largest text the hero's title is cut to "Mad Max: F...". |
| Exclusions | The whole library is on Movies and Shows. |
| Input / Accessibility | Every input (`HomeFocusTest`). |

Renders: all six sizes and the phone at the largest text looked at. **Open points:** the three faults above, for the rebuild.

### Details (rebuilt next)

| Question | Answer |
| --- | --- |
| Main action | Play (a film) or Play the next episode (a show): `PRIMARY`. |
| Fewest steps | One press from the page; two from a card. |
| Familiar pattern | A header with the poster, title, facts and a row of buttons; versions or seasons and episodes under it. |
| Feedback | The heart, watched and download buttons change state in place with a name for a screen reader (`MarksAndUndoTest`). |
| Limits | **Wrong:** on a phone, upright or on its side, the top third of the window is the backdrop alone and the title and buttons start below the middle; the versions and seasons are below the fold. The render has no artwork, so how it looks with a backdrop was not seen. |
| Exclusions | Identify is a link on the page, not on the header's buttons. |
| Input / Accessibility | Every input (`DetailsFocusTest`). |

Renders: film and show at all six sizes looked at. **Open points:** the phone header, for the rebuild.

### Downloads (rebuilt next)

| Question | Answer |
| --- | --- |
| Main action | See and manage what is kept on the device; no `PRIMARY` button. |
| Fewest steps | One press on a line's remove (an "x"); whether it asks first was not reviewed. |
| Familiar pattern | A list under "On this device" with an "x" at the end of each line. |
| Feedback | Empty, loading and unreadable have their words and actions (`DownloadsUiTest`). |
| Limits | **Wrong:** at the largest text on a phone the facts line is cut ("1080p · 64 KB..." and the episode's name); the page title nearly touches the profile button. |
| Exclusions | Starting a download is on the work's page. |
| Input / Accessibility | The "x" is a bare glyph on every size; its name for a screen reader is its only label. |

Renders: all six sizes and the phone at the largest text looked at. **Open points:** the cut line, the bare "x".

### Profiles (rebuilt next)

| Question | Answer |
| --- | --- |
| Main action | Choose who is watching; no `PRIMARY` button. |
| Fewest steps | One press on a profile. |
| Familiar pattern | A list of profiles with an add and a log-out row, as a streaming service's profile list. |
| Feedback | A PIN gate, a wrong PIN and a delete question each say what happened. |
| Limits | **Wrong:** on a phone the page carries the open profile's settings and then a "More" list (Downloads, Sources), a long page for a choice of who. At the largest text the heading wraps to two lines beside the profile button. |
| Exclusions | Switching is only here. |
| Input / Accessibility | Every input (`ProfilesUiTest`). |

Renders: all six sizes and the phone at the largest text looked at. **Open points:** the length of the page on a phone.

## Home: the hero and its rows

Filled from `screens/HomeScreen.kt`, `library/.../Home.kt` and `HomeRules.kt`, and [HeroRendersTest.kt](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/HeroRendersTest.kt), [HeroSwipeTest.kt](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/HeroSwipeTest.kt) and [HeroStatesTest.kt](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/HeroStatesTest.kt). The decisions are in [HERO-DESIGN.md](HERO-DESIGN.md). Reviewed against the code, the JVM tests and the renders below; no device.

| Question | Answer |
| --- | --- |
| Main action | Play what the hero shows (Resume where it is under way). It is the only `PRIMARY` button and holds focus on arrival; with every work away, Details takes the focus and the way to Sources sits beside it. |
| Fewest steps | One press from Home to playing the featured work. Another suggestion: swipe on a phone or tablet, or one press on an arrow or a dot. On a remote, one press right from the last button reaches the arrow. |
| Familiar pattern | A featured picture with dots, as streaming apps have it; the swipe follows the finger and a flick moves on. Departure: each suggestion says why it is there (for example "Continue watching", "Added this week"), and so does each row under its title. |
| Feedback | The picture and words slide with the finger and settle (`Motion.heroSwipe`); a short or slow drag goes back. Dots keep step; a screen reader hears the suggestion on show from them. With motion reduced or a screen reader on, nothing moves by itself, a swipe still steps but does not follow. |
| Limits | Long title: two lines, then cut, one line in a low window. Largest text: the hero grows instead of running under the navigation; on a phone on its side the buttons are then below the first screen (scrolls). Nothing found: a plain page with "Add another folder". Every work away: a sentence and Sources, never a blank hero. Some away: those works are left out while one can play. |
| Exclusions | Row order and hiding are in Home layout; "recently downloaded" and "found in one source" rows wait for the download and source readings. |
| Input | Touch: swipe, vertical drag belongs to the page and to pull to refresh, a swipe that starts on Play or Details presses nothing (`HeroSwipeTest`). Pointer: unchanged, hover pauses. Remote: unchanged except that the arrow is one press from the last button (H13; not tried on a Fire TV). Controller: as the remote. |
| Accessibility | Reason lines are read with their heading; the hero's neighbours drawn while a drag is on are hidden from screen readers; controls are 48 dp on a phone. Contrast and TalkBack order: not reviewed. |

Renders (JVM harness, saved by `HeroRendersTest`; each sheet has the six sizes: top row phone upright, phone on its side, small tablet; bottom row large tablet, desktop, television):

| State | Sheet |
| --- | --- |
| Normal text | [home-normal.jpg](pictures/home-normal.jpg) |
| Largest text (200 %) | [home-text200.jpg](pictures/home-text200.jpg) |
| Some sources away | [home-some-away.jpg](pictures/home-some-away.jpg) |
| Every source away | [home-all-away.jpg](pictures/home-all-away.jpg) |
| A very long title, no backdrops | [home-long-title.jpg](pictures/home-long-title.jpg) |
| Nothing found | [home-empty.jpg](pictures/home-empty.jpg) |

Looked at on 2026-12-15: in every state at the normal text size the title of the first row is in view at all six sizes (measured, `HeroRendersTest`). Found and fixed from the renders: on a phone on its side the dots under the words made the hero taller than the window, so no row showed (the dots now sit beside the buttons there); on a phone upright at the largest text the reason line ran under the profile button (the words now start below it); at the largest text on a phone on its side the dots overlapped Details (they stay under the words from 1.3 times). The floating bar of a phone upright covers the next row's title below the posters' captions; that is the page's scroll, as before. Loading is covered by `HomeLoadingUiTest` (logic), not rendered at the six sizes.

**Evidence:** `HeroRendersTest`, `HeroSwipeTest`, `HeroStatesTest`, `HeroFocusTest`, `HomeChoicesTest`, `HomeFocusTest` (JVM harness), `FeaturedTest`, `HomeRulesTest`, `SmartLibraryTest` (library). No device, no Fire TV.
**Open points:** the buttons at the largest text on a phone on its side start below the first screen; a Fire TV run of the one-press arrow (H13) and of the swipe on a finger.

## Search (SEARCH-02, SEARCH-04)

**Page:** Search, idle, results and nothing found. **Form factors:** phone portrait, phone landscape, large tablet (sidebar), television (960 × 540 dp at 2x). **Reviewed by / date:** the developer's JVM harness, 2026-12-15; renders looked at, not a device.

| Question | Answer |
| --- | --- |
| Main action | Find a title by typing. The field leads and has focus on arrival; there is no `PRIMARY` button. |
| Fewest steps | Idle: one press on a recent search, a suggestion or a genre asks it. Typing: results follow each letter. |
| Familiar pattern | A search field, then an index in type. Recent searches, "Suggested" (a person, decade or genre the viewer has finished at least two titles of, each with its reason, for example "You watched 3 of 6"), then genres with a small picture, name and count. "All genres" opens genres without a picture only where there are more than the first six. |
| Feedback | Nothing found keeps the query and offers "Clear search", "Browse movies" and "Or try" with suggestions that find something. A result found by something other than its title says so in its line ("Original title: ...", "With ..."), and a screen reader reads it. |
| Limits | A new profile has no suggestions and sees genres only. A genre with fewer than three works is left to search. Same day, same suggestions (`SearchDesignTest`). Phone portrait: recent, suggested and the first genres are on the first screen with nothing past either side (`aPhoneShowsRecentSuggestionsAndGenresOnOneScreen`). Phone landscape: the genres are below the first screen and scroll; this is a render finding, not hidden. On the television a result's line "With Denis Villeneuve" is cut to "With Denis Villeneuv..." (seen in the render, open). Largest text and the longest names: not reviewed. |
| Exclusions | "Start with" and its quality, length and decade shortcuts (the filters of the library pages have them). Nothing Home already shows as a genre row is suggested again. |
| Input | A remote's or controller's Left in an empty field, or before the first letter, goes to the navigation (`SearchFieldLeftTest`); a keyboard's Left stays the caret's. Down from the field reaches the index. |
| Accessibility | A genre's name is text beside its picture, and the picture has no name of its own. A suggestion is one stop with its reason. Contrast and TalkBack's order: not reviewed. |

| Size | Idle | Results | Nothing found |
| --- | --- | --- | --- |
| Four sizes | ![idle](pictures/search-idle-sheet.png) | ![results](pictures/search-results-sheet.png) | ![nothing found](pictures/search-empty-sheet.png) |

Each sheet is, left to right: phone 360 × 780, phone 780 × 360, large tablet 1280 × 800, television 960 × 540. The test library has no artwork, so a genre's picture is the letter tile. Made by `SearchRendersTest`; JVM render, not a device result.

## Collections

Renders (JVM harness, saved by `CollectionsRenderTest`; each sheet has the six sizes in one row: phone upright, phone on its side, small tablet, large tablet, desktop, television):

| Page | Sheet |
| --- | --- |
| Collections (a manual and a smart collection) | [collections.jpg](pictures/collections.jpg) |
| A smart collection's page, its rules in words | [collection-smart.jpg](pictures/collection-smart.jpg) |
| Add to collection, over Details | [add-to-collection.jpg](pictures/add-to-collection.jpg) |
| Home's rows (arrange, cards, genres, reset) | [home-layout.jpg](pictures/home-layout.jpg) |

Looked at on 2026-12-15: Collections stands after Shows in the sidebar, the rail and the television's rail; on a phone upright it is the first chip of the row of pins above the page, not a fifth place in the bottom bar. A collection's cover is a 2 by 2 of its posters from four works, one poster below that, and each card says its kind and its count. The smart collection's page says what it keeps ("Films, From the 1990s, Ordered by year, newest first") and that changing the filters changes the rules. The dialog's choices, the focus ring on the television and the sidebar highlight are right at all six sizes. Nothing needed a fix from the sheets. Home's layout page is a long list; the sheets show its top, and the first row is focused on the television. The controls to move a row are small beside the switch on a phone, as drawn, but are 48 dp targets (checked by the phone target test).

**Evidence:** `CollectionsUiTest`, `CollectionsRenderTest`, `HomeRowsChosenUiTest`, `HomeChoicesTest`, `ProfileWalkTest` (JVM harness), `CollectionsTest`, `HomeRowsChosenTest`, `ProfileIsolationTest` (library). No device, no Fire TV.
**Open points:** arranging by up and down instead of dragging, and the place of Collections in the navigation, wait for review; the sheets do not show a collection of several hundred works or a very long name.
## Details: season choice, episodes on a phone, More like this

Filled from `screens/DetailsScreen.kt`, `SeasonSwitch.kt`, `PhoneEpisodes.kt`, `DetailsSimilar.kt` and the tests `SeasonSwitchTest`, `SeasonChoiceTest`, `PhoneEpisodesTest`, `DetailsSimilarUiTest`, `MoreLikeThisTest`. Rendered by `DetailsRenderTest` in the JVM harness (film, show, a work whose source is away, twenty seasons with long titles), at the six sizes, at 100 % and 200 % text; the contact sheets are `sheet-details-<page>[-text].png` in the screenshots folder. The renders are the top of each page only: they were looked at, and the lower parts are covered by the assertions of the tests, not by pictures.

| Question | Answer |
| --- | --- |
| Main action | Play, which says where it picks up. A show opens at the season of the episode watched last, or at the season a link names. |
| Fewest steps | On a phone: one button with the season, then one tap in a sheet (two taps from any season, also with twenty). With a pointer: one tap on a season. On a television: left and right, then down for the first episode not seen. |
| Familiar pattern | A sheet of choices from a button at the end of a row (the phone's episode), a segmented row of seasons elsewhere. |
| Feedback | The chosen season is selected and said with its count; each season keeps its place; a season rests under a remote's focus for a moment before the page follows it. |
| Limits | At 360 dp the episode's text has at least 160 dp beside the 112 dp picture and the 48 dp button (`PhoneEpisodesTest`). Not measured: the text at 200 % on a 320 dp phone. |
| Exclusions | Tablets, desktops and televisions keep the wide episode row. "More like this" is not on an episode's page, and has no works from outside the library. |
| Input | Remote: down from the seasons arrives on the chosen season and then the first episode not seen; focus entering the row from above lands on the chosen season. Controller and keyboard as the remote. Touch: tested with semantic clicks on the lower rows; a pointer click on a row under the floating bottom bar was not reached by the test. |
| Accessibility | "Season 18, 2 episodes" is said as selected; an episode says its number, title, length, then Watched or kept; "More for 3. Title" is 48 dp. TalkBack not run. |

| Size | Normal text | Largest text |
| --- | --- | --- |
| 360 × 780 | looked at: the header fits, Play with its two icons and Identify on one line; the first episode is under the floating bar until scrolled | looked at: the title takes five lines, the actions stay on one line |
| 780 × 360 | looked at: header only in sight, as before | looked at: header only |
| 960 × 600, 1280 × 800, 1440 × 900 | looked at: seasons as a row with counts, wide episode rows | looked at: the row of seasons keeps the chosen season in view |
| 960 × 540 (television) | looked at: the seasons row and the first episodes in sight | looked at: the title wraps to three lines, one season in the row is cut at its right edge (a scroll row; the chosen one is whole) |

**Not reviewed:** a physical phone, a television or a tablet; rotation with an open description (the state is kept with `rememberSaveable`, no test turns the screen); "More like this" with works that have no pictures.
