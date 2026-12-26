// The pages beneath Features: one topic each, said from the product's documents (docs/product/*.md) and the claims the Features
// page already makes, each with its screens (src/screens.json). A topic is here only for a feature the published build has.
// Platform and source pages are built from platforms.js and sources.js, so every fact is stated once.
import { SOURCES } from './sources.js'
import { platformList } from './platforms.js'

/** Topics under /features. `matrix` names a table the page shows beneath its sections. */
export const FEATURES = [
  {
    slug: 'library', title: 'One library from every source', short: 'One library',
    description: 'How Reflux makes one library from folders, Jellyfin, Plex, SMB, and WebDAV: recognised titles, versions it explains, and Identify.',
    lead: 'Folders on your devices, Jellyfin and Plex servers, Windows and NAS shares, and web shares become one library. The same film on two of them is one film.',
    shots: ['desktop-movies', 'phone-movies'],
    sections: [
      { h: 'Recognised from ordinary file names', p: ['Reflux recognises films, shows, seasons, and episodes from the names your files already have, brings every copy of the same work together, and keeps the library useful while a source is away: its titles stay until it comes back.'] },
      { h: 'Versions, explained', p: ['A film’s page shows each of its versions with its resolution, HDR, codecs, sound, and where it lives. Play chooses the one this device plays best and can say why; you can pin another. Resume works from any copy of the same cut.'] },
      { h: 'When a title is wrong', p: ['Open its page and choose Identify: search, pick the right one, and Reflux remembers it through rescans, keeping your progress, favourites, and chosen version. “Let Reflux identify it” undoes it.'] },
      { h: 'You decide what is in it', p: ['Each source, and each library on a server, can be left out of your library without disconnecting it. Reflux never renames, moves, or changes your files.'] },
    ],
    links: [['/sources', 'About each source'], ['/docs/library', 'How titles are recognised'], ['/docs/sources', 'Adding and managing sources']],
  },
  {
    slug: 'playback', title: 'A player that puts the picture first', short: 'Playback',
    description: 'How the Reflux player works: the original whenever the device can play it, conversion of only what is needed, subtitles, HDR, and a mini-player.',
    lead: 'The controls are a title, the way out, and one row with the timeline, and they step aside while you watch.',
    shots: ['desktop-player'],
    sections: [
      { h: 'The original, whenever it can be', p: ['Reflux knows what this device decodes and plays your file as it is. When it cannot, and the file is on Jellyfin, it asks the server to change only the part that needs it: the sound, not the picture, if the sound is the problem. Plex and local files are played by the device alone, and what it cannot play is said.'] },
      { h: 'While you watch', list: ['Chapters, skip intro and credits, the next episode', 'Audio and subtitle tracks, with your subtitle choice remembered for each profile', 'Scene previews on the timeline from Jellyfin and Plex servers that have made them', 'What is being played, and why, a press away'] },
      { h: 'Browse while it plays', p: ['Back puts what you are watching in a mini-player while you browse; on Android phones and tablets it continues in picture-in-picture when you leave Reflux.'] },
      { h: 'HDR and sound', p: ['HDR10 and HLG are shown as HDR only where the device and display say they can show them; Windows shows HDR video tone-mapped for now. Dolby Vision is not claimed on any device. What each device plays is on the Platforms page.'] },
    ],
    links: [['/docs/playback', 'How playback works'], ['/platforms', 'What each device plays']],
  },
  {
    slug: 'input', title: 'Remote, controller, keyboard, and touch', short: 'Input',
    description: 'How Reflux is used with a TV remote, an Xbox or PlayStation controller, a keyboard and mouse, or a touchscreen, and its own on-screen keyboard.',
    lead: 'Nothing in Reflux needs a mouse, and nothing is a phone app stretched over a television.',
    shots: ['tv-movies'], matrix: 'inputs',
    sections: [
      { h: 'Laid out for what is in your hand', p: ['Pick up a controller and the interface is laid out for it at the first press, with that controller’s own symbols. TV remotes and Xbox and PlayStation controllers reach everything, with one consistent layout: Y goes to the navigation and back, the bumpers move between sections, LT hides the button hints, and the right stick moves through scenes in the player.'] },
      { h: 'Its own keyboard', p: ['Reflux has its own on-screen keyboard for remotes and controllers, which suggests titles from your library as you type.'] },
      { h: 'Read aloud, or larger', p: ['Reflux names every control for a screen reader. TalkBack reads it on Android; on Windows that reaches NVDA and JAWS but not Narrator, and on Linux Orca cannot read Reflux.', 'Reflux follows the system’s text size and reduced-motion setting.'] },
    ],
    links: [['/platforms', 'Platforms'], ['/docs/getting-started', 'Quick start']],
  },
  {
    slug: 'downloads', title: 'Offline: keep the right copy', short: 'Offline',
    description: 'How Reflux keeps a film, an episode, or a season on the device so it plays without its source: on Android, Windows, and Linux.',
    lead: 'Reflux can keep the right copy of something on the device, so that it plays without its source. It is not a download manager: you say that you want it, and Reflux works out which version.',
    shots: ['desktop-downloads'],
    sections: [
      { h: 'One action, where the thing is', p: ['Download sits beside a film’s or an episode’s page, on each episode of a show, and on a season. A sheet shows what Reflux would keep and why; Download confirms it, Not now does nothing.'] },
      { h: 'The right version for this device', p: ['Reflux ranks versions as Play does, and among those that play equally well keeps the smallest. If the first choice does not fit the room on the device, it keeps the best version of the same cut that does, and says so. A version you pinned is downloaded or nothing is.'] },
      { h: 'A copy is a version', p: ['A finished download is one more version of the same film, so your place carries over between the copy and its source, and Play prefers the copy when the source is away. A downloaded file is the file as it is, never converted.'] },
      { h: 'What can be kept', p: ['Titles from Jellyfin, WebDAV, and SMB sources can be downloaded; a folder on the same device is already there. Downloads exist on Android, Windows, and Linux. Everything kept is listed on the Downloads page.'] },
    ],
    links: [['/platforms', 'Platforms'], ['/sources', 'Sources']],
  },
  {
    slug: 'profiles', title: 'A profile for each person', short: 'Profiles',
    description: 'How Reflux profiles keep each person’s history, favourites, and server accounts apart, with an optional PIN on each.',
    lead: 'Everyone who watches on a device can have their own history, favourites, and server accounts. One profile never sees another’s.',
    shots: ['desktop-profiles'],
    sections: [
      { h: 'What a profile keeps', p: ['Its own watch history, favourites, collections, chosen versions, preferences, and its own Jellyfin and Plex accounts. Folders and shares are shared by everyone on the device.'] },
      { h: 'Who is watching', p: ['With one profile, Reflux never asks. With several, every device, a TV included, opens the profile used last, and you can switch or log out at any time.'] },
      { h: 'A PIN', p: ['A profile can have a four-digit PIN, asked before it opens, and wrong entries make it wait, longer each time. It keeps a profile private from the others sharing the device; it is not encryption. A forgotten PIN cannot be read back: Forgot PIN lets you keep the profile without its PIN or start it over, and on an Android phone or tablet your screen lock can remove the PIN instead.'] },
      { h: 'Moving between devices', p: ['Profiles live on the device they were made on. Moving a profile between devices is a direction for 2.0, not a feature today.'] },
    ],
    links: [['/docs/profiles', 'Profiles, in the documentation'], ['/privacy', 'Privacy']],
  },
].map((t) => ({ ...t, path: `/features/${t.slug}`, parent: '/features' }))

// Routes and index entries need only a platform's name and id; its page reads the full facts, with the release data (Topic.jsx).
export const PLATFORMS = platformList(null).map((p) => ({
  slug: p.id, path: `/platforms/${p.id}`, parent: '/platforms', title: `Reflux on ${p.name}`, short: p.name,
  description: `Reflux on ${p.name}: what it needs, where it comes from, and what it plays there.`.slice(0, 170),
  platformId: p.id,
}))

export const SOURCE_TOPICS = SOURCES.map((s) => ({
  slug: s.id, path: `/sources/${s.id}`, parent: '/sources', title: `${s.short} as a source`, short: s.short,
  description: `${s.name} in Reflux: ${s.what.replace(/\.$/, '')}, how to add it, and what is good to know.`.slice(0, 170),
  source: s,
}))

export const TOPICS = [...FEATURES, ...PLATFORMS, ...SOURCE_TOPICS]
export const topicsOf = (parent) => TOPICS.filter((t) => t.parent === parent)
