# Settings

Where every setting is, whose it is, and why. Built for Beta 5 (2026-12-25); it replaces the split between Settings and the Profile page described in earlier versions of [NAVIGATION.md](NAVIGATION.md). The decision is in [DECISIONS.md](../decisions/DECISIONS.md#2026-12-25--beta-5-settings-by-subject-with-whose-each-one-is-said).

## The rule

**A setting is under its subject, once, and says whose it is.** Settings opens on a list of categories and a search field. A category is a page of its own; Back returns to the category it was opened from.

On a category's page the settings come in two parts, each under a heading:

- **This profile: *name*** ("This profile" while there is one). Only the open profile's. Another profile has its own.
- **This device.** The same for everyone who uses Reflux here.

A profile that does not manage the device (PROF-10) sees its own settings, and of the device's only Downloads'. A category with nothing for it is not shown. A guest has no settings. Device pages stay closed to such a profile by every route.

## The categories

| Category | This profile | This device |
| --- | --- | --- |
| **Appearance** | Home's rows, their order and cards, and its genres; Navigation (the Collections page, pins, icons, order); Change the featured title; Library presentation (poster size, cards, captions, the page to open on); Media Atmosphere; More contrast; Less motion | Interface size; Controller hints; Interface haptics; Controller rumble |
| **Playback** | Play the next episode | HDR output (Windows and Linux) |
| **Audio** | Audio languages (a page of its own) | Menu sounds and their volume; *Sound for a receiver*, closed: one switch per format (Windows and Linux) |
| **Subtitles** | Subtitle languages (a page of its own); When subtitles show; Captions for the hard of hearing; Subtitle appearance | — |
| **Downloads** | Keep what's next ready; When you've watched a copy | Storage for automatic downloads; Where copies are kept (Windows and Linux); Storage used |
| **Notifications** | Notify me of new media; What to be told; Sources to hear about; New in your library | Only on unmetered networks |
| **Privacy** | PIN; Ask for the PIN again; Clear watch history | Online metadata & artwork; Guests; Sources guests see; Sources each profile sees; Ask who is watching at start; Who manages this device |
| **Integrations** | — | Add Reflux to Steam (Linux, where Steam is there) |
| **About** | — | The version; What's new; Updates; Help and feedback; Save a support report; Privacy; licenses and credits |

Sources is not a category: it is a place of its own in the navigation, and Settings' search leads there. Beta 5 had one, whose first entry only opened Sources (B-329). Notifications appears only where Reflux can notify, and Integrations only where there is something to work with.

A row appears only where it means something. A television has no Interface haptics; Android has no HDR output or receiver switches, because Android gives the sound to the television or receiver by itself ([PLAYBACK.md](PLAYBACK.md)).

## How a page is drawn

Since Beta 6 (B-327). Settings that belong together stand on one card, with a title where the card needs one. Over each of the two parts are a mark and a sentence that says whose it is; on Downloads the sentence says what that means there. A row that leads to another page has an icon and an arrow, like the rows of Settings' first page.

- **A choice of looks is drawn.** Poster size, cards and captions are pictures of what they do, and so is what happens to a watched copy. The one in use has a tick and a white edge, and is told to a screen reader as selected. The drawings have as many columns as this device's library page has, and say what a choice does with this device's input (B-344).
- **A choice of a few short answers is one control** (`Segments`, B-386): a single rounded frame with the answers side by side and the chosen one filled. Where they do not fit on one line they stand in even rows, and long ones in a list with a tick. To a screen reader they are radio buttons in a group named by the setting.
- **Languages** have a page: the chosen ones in their order, which can be changed, then every language by name. Up to three can be chosen; with none, the device's languages are used.
- **A page appears whole.** Downloads waits for one reading of what is kept and is then drawn at once (B-306). A viewer who has gone to the navigation meanwhile is left there.
- About's words about Reflux and about privacy stand on the page itself, not on a card.

## Where each setting was

No setting was removed, none changed its stored name, and none became another profile's or the device's. Media Atmosphere was already kept for each profile, though it was shown among the device's.

| Setting | Beta 4 | Now |
| --- | --- | --- |
| Name | Profile page | Profile page; Settings' search leads there |
| PIN, Ask for the PIN again, Clear watch history | Profile page | Privacy |
| Languages of sound; Use the device's languages | Profile page | Audio, Audio languages |
| Languages and showing of subtitles, captions, Subtitle appearance | Profile page | Subtitles |
| Library presentation, More contrast, Less motion | Profile page | Appearance |
| Guests, Ask who is watching, Who manages this device | Profile page | Privacy |
| Sources each profile sees, Sources guests see | Profile page (Beta 5: Sources) | Privacy; Sources has a way there |
| Home, Navigation, Media Atmosphere, Interface size, Controller hints | Settings: Library, Appearance | Appearance |
| Interface haptics, Controller rumble | Settings: Sound and touch | Appearance |
| Menu sounds and volume | Settings: Sound and touch | Audio |
| Passthrough, one switch per format | Settings: Playback | Audio, in *Sound for a receiver* |
| HDR output | Settings: Playback | Playback |
| Online metadata & artwork | Settings: Library | Privacy |
| Notifications' settings | Settings: Notifications | Notifications |
| Keep what's next, watched copies, room, folder, space used | Downloads page | Downloads; the Downloads page has a button to them |
| Updates, What's new | Settings: Updates | About |
| Add Reflux to Steam | Settings: Advanced (Beta 5: About) | Integrations |
| About Reflux | Settings | About |

## Sound for a receiver

One closed group, not a list of format names among everyday settings. Closed, it says whether it is in use, and that not using it is right for speakers, headphones and most televisions. Opened, it begins with the question that decides it. It says in words that Reflux decodes every kind of sound itself, that this is right for most people, that a switch belongs on only for a receiver or soundbar that decodes the format, and that Reflux goes back to decoding where the output does not take it. Every switch is off until turned on.

## Search

The field finds a setting by its name or by everyday words ("captions", "wifi"), and shows each one with its category and whose it is; the setting can be changed there. Clearing the search, or Back, shows the categories again. Search is a shortcut: every setting is reached without it.

## Adding a setting

Put it under its subject, give it one owner (`SettingScope`), add it to `settings(app)` and to the table above. A choice made during playback and remembered for one title is not a setting.

## Tests

`SettingsPagesUiTest`, `SettingsTest`, `SettingsArrivalFocusTest`, `UtilityNavigationTest`, `ProfileSecurityTest`, `PanelFocusTest`, `ProfileCriteriaTest`; rendered at desktop, television and phone sizes.
