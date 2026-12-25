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
| **Appearance** | Home's rows and their order; Navigation (pins, icons, order, Collections' place); Library presentation; Media Atmosphere; More contrast; Less motion | Interface size; Controller hints; Interface haptics; Controller rumble |
| **Playback** | — | HDR output (Windows and Linux) |
| **Audio** | Languages of the sound; Use the device's languages | Menu sounds and their volume; *Sound for a receiver*, closed: one switch per format (Windows and Linux) |
| **Subtitles** | Languages of the subtitles; When subtitles show; Captions for the hard of hearing; Subtitle appearance | — |
| **Downloads** | Keep what's next ready; When you've watched a copy | Room for what Reflux keeps by itself; Where copies are kept (Windows and Linux); Where the room went |
| **Sources** | — | Your sources (opens Sources); Sources each profile sees; Sources guests see |
| **Notifications** | Notify me of new media; What to be told; Sources to hear about; New in your library | Only on unmetered networks |
| **Privacy** | PIN; Ask for the PIN again; Clear watch history | Online metadata & artwork; Guests; Ask who is watching at start; Who manages this device |
| **About** | — | What's new; Updates; Add Reflux to Steam (Linux); About Reflux |

Notifications is a ninth category beside the eight Beta 5 set out with: its settings belong to none of the others, and it appears only where Reflux can notify.

A row appears only where it means something. A television has no Interface haptics; Android has no HDR output or receiver switches, because Android gives the sound to the television or receiver by itself ([PLAYBACK.md](PLAYBACK.md)).

## Where each setting was

No setting was removed, none changed its stored name, and none became another profile's or the device's. Media Atmosphere was already kept for each profile, though it was shown among the device's.

| Setting | Beta 4 | Now |
| --- | --- | --- |
| Name | Profile page | Profile page; Settings' search leads there |
| PIN, Ask for the PIN again, Clear watch history | Profile page | Privacy |
| Languages of sound; Use the device's languages | Profile page | Audio |
| Languages and showing of subtitles, captions, Subtitle appearance | Profile page | Subtitles |
| Library presentation, More contrast, Less motion | Profile page | Appearance |
| Guests, Ask who is watching, Who manages this device | Profile page | Privacy |
| Sources each profile sees, Sources guests see | Profile page | Sources |
| Home, Navigation, Media Atmosphere, Interface size, Controller hints | Settings: Library, Appearance | Appearance |
| Interface haptics, Controller rumble | Settings: Sound and touch | Appearance |
| Menu sounds and volume | Settings: Sound and touch | Audio |
| Passthrough, one switch per format | Settings: Playback | Audio, in *Sound for a receiver* |
| HDR output | Settings: Playback | Playback |
| Online metadata & artwork | Settings: Library | Privacy |
| Notifications' settings | Settings: Notifications | Notifications |
| Keep what's next, watched copies, room, folder, space used | Downloads page | Downloads; the Downloads page has a button to them |
| Updates, What's new | Settings: Updates | About |
| Add Reflux to Steam | Settings: Advanced | About |
| About Reflux | Settings | About |

## Sound for a receiver

One closed group, not a list of format names among everyday settings. It says in words that Reflux decodes every kind of sound itself, that this is right for most people, that a switch belongs on only for a receiver or soundbar that decodes the format, and that Reflux goes back to decoding where the output does not take it. Every switch is off until turned on.

## Search

The field finds a setting by its name or by everyday words ("captions", "wifi"), and shows each one with its category and whose it is; the setting can be changed there. Clearing the search, or Back, shows the categories again. Search is a shortcut: every setting is reached without it.

## Adding a setting

Put it under its subject, give it one owner (`SettingScope`), add it to `settings(app)` and to the table above. A choice made during playback and remembered for one title is not a setting.

## Tests

`SettingsTest`, `UtilityNavigationTest`, `ProfileSecurityTest`, `PanelFocusTest`, `ProfileCriteriaTest`; rendered at desktop, television and phone sizes.
