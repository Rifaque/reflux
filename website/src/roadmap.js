// The public roadmap: docs/ROADMAP.md simplified for people using Reflux ("Public roadmap source"). It is changed in the
// same commit as that file. Rules: nothing is shown as done before it is in a downloadable build; no date is promised;
// later stages are marked as plans or exploration, never as commitments; no issue ID, audit finding or research
// candidate is shown; F-003 (video haptics) is not shown until the developer has reviewed its research. RC 1 and 1.4 are
// plans; 1.5 and 2.0 are directions being explored, with no item promised.

import { releasedIn } from '../scripts/release-lib.mjs'

export const STATUS = {
  done: { label: 'Released', note: 'In a build you can download today.' },
  current: { label: 'In progress', note: 'Being finished and tested now.' },
  committed: { label: 'Committed', note: 'Decided; it will be in this version.' },
  planned: { label: 'Planned', note: 'Placed in this version; details can still change.' },
  exploring: { label: 'Exploring', note: 'A direction we are researching, not a promise.' },
}

/**
 * Each stage: id (the anchor), version, theme, status, a sentence, and three to five things it brings. A stage with
 * `since` is on the site only once that version's publication record exists; one with `until` is done from then on.
 */
const ALL = [
  {
    id: 'alpha',
    version: 'Alpha',
    theme: 'The engine',
    status: 'done',
    summary: 'Reflux learned to find, understand and play a normal media folder, on five platforms at once.',
    items: [
      'Films and shows identified from ordinary file names',
      'Folders, Jellyfin, Plex, SMB and WebDAV in one library',
      'Play picks the copy this screen plays best',
      'Downloads for offline, on Android, Windows and Linux',
    ],
  },
  {
    id: 'beta-1',
    version: 'Beta 1',
    theme: 'Into testers’ hands',
    status: 'done',
    summary: 'The first build for people outside the project, through Google Play, Amazon and GitHub.',
    items: [
      'Profiles: everyone’s own history, favourites and accounts',
      'A lighter player with a mini-player and picture-in-picture',
      'Subtitles remembered for each profile',
      'Windows and Linux downloads with checksums',
    ],
  },
  {
    id: 'beta-2',
    version: 'Beta 2',
    theme: 'Controllers, typing and scenes',
    status: 'current',
    until: '0.9.0-beta.3',
    summary: 'Out now for testers, with scene previews, a keyboard of its own, and a quick look at any title.',
    summaryDone: 'Scene previews, a keyboard of its own, and a quick look at any title.',
    items: [
      'Scene previews on the timeline, and the right stick to move through them',
      'One consistent controller layout everywhere, with a quick view on X',
      'Reflux’s own keyboard for controllers and remotes',
      'A featured title chosen for you, not alphabetically',
    ],
  },
  {
    id: 'beta-3',
    version: 'Beta 3',
    theme: 'What testers found',
    status: 'current',
    since: '0.9.0-beta.3',
    summary: 'Out now for testers: Reflux is steadier everywhere, installs more easily, and feels better in the hand.',
    items: [
      'The Linux player is one window, with its controls over the picture',
      'Servers noticed as soon as they answer, and one that hangs holds up nothing',
      'Pages that move the way you are going, and soft menu sounds you can turn off',
      'A smaller, console-style keyboard for controllers',
    ],
  },
  {
    id: 'rc-1',
    version: 'RC 1',
    theme: 'Ready for 1.0',
    status: 'planned',
    summary: 'The release candidate: known issues fixed or listed, and every screen polished. Most of that work is done; what remains is Linux checks, this website and the store listings, and then the build is published.',
    items: [
      'Every known issue checked again and settled',
      'Clearer settings and profiles, and Back that returns where you came from',
      'A player menu that is easier to use, with a list of every episode',
      'A proper installer for Ubuntu, beside the Linux download',
      'Every screen walked on phones, tablets, desktops and TVs',
    ],
  },
  {
    id: 'v1-0',
    version: '1.0',
    theme: 'Stable',
    status: 'committed',
    summary: 'No new features: proof. Reflux 1.0 ships when everything it does works well on every platform, checked on real devices.',
    items: [
      'Tested by beta testers on real TVs, phones, controllers and desktops',
      'Public listings on Google Play and the Amazon Appstore',
      'Signed builds that upgrade without losing anything',
      'Every known issue fixed or written down',
    ],
  },
  {
    id: 'v1-1',
    version: '1.1',
    theme: 'Your library, your way',
    status: 'planned',
    summary: 'Browse a large library the way you think about it.',
    items: [
      'Your server’s own libraries, beside Movies and Shows',
      'Sorting and filters: year, genre, watched, 4K and more',
      'Collections to browse and arrange',
      'More varied, more personal rows on Home',
    ],
  },
  {
    id: 'v1-2',
    version: '1.2',
    theme: 'Playback depth',
    status: 'planned',
    summary: 'The player goes further, where it takes real equipment to get right.',
    items: [
      'Surround sound passed straight to your receiver',
      'Audio and downloads that carry on in the background on Android',
      'Media keys and system media controls on Windows and Linux',
      'Subtitle styles of your own',
    ],
  },
  {
    id: 'v1-3',
    version: '1.3',
    theme: 'More sources, easier installs',
    status: 'planned',
    summary: 'More of the media you have, and less work to install Reflux.',
    items: [
      'Emby and DLNA sources',
      'Plex Home users',
      'A look at Flatpak for Linux beyond Ubuntu',
      'A check for new versions on desktop',
      'Open a video file straight in Reflux',
    ],
  },
  {
    id: 'v1-4',
    version: '1.4',
    theme: 'Make it yours',
    status: 'planned',
    summary: 'Arrange Reflux the way you like it, while it stays great with nothing changed.',
    items: [
      'Home rows you can reorder, hide and choose',
      'A Home of its own for each profile',
      'How your library and artwork look, your choice',
      'Keyboard shortcuts and playback preferences for people who want more control',
    ],
  },
  {
    id: 'v1-5',
    version: '1.5',
    theme: 'The household',
    status: 'exploring',
    summary: 'Reflux shared by everyone at home, each person with their own. What it will include is still being worked out.',
    items: [
      'A guest mode that leaves no trace',
      'Choosing which sources and downloads each profile sees',
      'Quicker switching between profiles, with PINs respected',
      'Whether parental controls can be offered honestly',
    ],
  },
  {
    id: 'v2-0',
    version: '2.0',
    theme: 'Across your devices',
    status: 'exploring',
    summary: 'Your Reflux follows you from one device to the next, still with no account and no Reflux server.',
    items: [
      'Move a profile to a new device, encrypted, over your own network',
      'Start on one screen, carry on on another',
      'Smarter search and suggestions, never required for the basics',
      'Themes, and new platforms by evaluation',
    ],
  },
]

/** The stages the site shows, given what is published. */
export const stagesFor = (published) => ALL
  .filter((s) => !s.since || releasedIn(published, s.since))
  .map((s) => (s.until && releasedIn(published, s.until) ? { ...s, status: 'done', summary: s.summaryDone ?? s.summary } : s))
