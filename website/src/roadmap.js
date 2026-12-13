// The public roadmap: docs/ROADMAP.md simplified for people using Reflux ("Public roadmap source"). It is changed in the
// same commit as that file. Rules: nothing is shown as done before it is in a downloadable build; no date is promised;
// later stages are marked as plans or exploration, never as commitments; no issue ID, audit finding or research
// candidate is shown; F-003 (video haptics) is not shown until the developer has reviewed its research. 1.1 to 1.5 were
// taken into 1.0 on 2026-12-13 and have no stage; 2.0 is a direction being explored, with no item promised.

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
 * `since` is on the site only once that version's publication record exists; one with `until` is done from then on;
 * one with `current` is a plan until its own record exists, and the current stage after.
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
    until: '0.9.0-beta.4',
    summaryDone: 'A steadier Reflux everywhere, easier installs, and a better feel in the hand.',
    summary: 'Out now for testers: Reflux is steadier everywhere, installs more easily, and feels better in the hand.',
    items: [
      'The Linux player is one window, with its controls over the picture',
      'Servers noticed as soon as they answer, and one that hangs holds up nothing',
      'Pages that move the way you are going, and soft menu sounds you can turn off',
      'A smaller, console-style keyboard for controllers',
    ],
  },
  {
    id: 'beta-4',
    version: 'Beta 4',
    theme: 'The complete product',
    status: 'planned',
    current: '0.9.0-beta.4',
    summary: 'Everything once planned for later versions, brought into the first one. It is being built now; nothing here is in a build you can download yet.',
    summaryDone: 'Out now for testers: everything once planned for later versions, brought into the first one.',
    items: [
      'Your server’s own libraries, sorting, filters and collections',
      'A Home that settles in place, and search that answers as you type',
      'New pages for films, episodes and seasons, and a layout made for phones',
      'More sources, and downloads that carry on in the background',
      'Profiles for a household, and updates that copy your library first',
    ],
  },
  {
    id: 'rc-1',
    version: 'Release candidate',
    theme: 'Ready for 1.0',
    status: 'planned',
    summary: 'No new features. The beta is frozen, everything is tested again, and only faults are fixed.',
    items: [
      'Every feature tested again, on every platform',
      'Updating from each beta without losing anything',
      'Store listings on Google Play and the Amazon Appstore prepared',
    ],
  },
  {
    id: 'v1-0',
    version: '1.0',
    theme: 'Stable',
    status: 'committed',
    summary: 'The complete product, working well on every platform and checked on real devices. No date is promised.',
    items: [
      'Tested by beta testers on real TVs, phones, controllers and desktops',
      'Public listings on Google Play and the Amazon Appstore',
      'Signed builds that upgrade without losing anything',
      'Every known issue fixed or written down',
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
  .map((s) => {
    if (s.until && releasedIn(published, s.until)) return { ...s, status: 'done', summary: s.summaryDone ?? s.summary }
    if (s.current && releasedIn(published, s.current)) return { ...s, status: 'current', summary: s.summaryDone ?? s.summary }
    return s
  })
