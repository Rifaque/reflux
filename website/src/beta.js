// The beta season and the road to 1.0, as docs/release/BETA.md states them. Dates are a plan, not a promise: the site always
// says what 1.0 depends on. The version, artifacts, and store states come from the release
// data (scripts/release-data.mjs), never from here.

import release from './generated/release.json'
import { ABOUT, beta3Out, beta4Out, beta5Out, beta6Out } from './released.js'

export const SUPPORT = 'support@rsxdevelops.dev'

/** The steps from the beta to 1.0 (docs/release/BETA.md): what has happened, and a plan with no date. */
export const TIMELINE = [
  ['Done', 'Beta 1', 'The first build for testers on Android, Fire TV, Windows, and Linux.', true],
  ['Done', 'Beta 2', 'Scene previews, one controller layout everywhere, and Reflux’s own keyboard.', true],
  ...(beta3Out ? [[beta4Out ? 'Done' : 'Now', 'Beta 3', 'What testers found, fixed: a steadier player on Linux, servers noticed sooner, and easier installs.', true]] : []),
  beta4Out
    ? [beta5Out ? 'Done' : 'Now', 'Beta 4', 'Pinned places, sorting and filters, new pages, and profiles for a household.', true]
    : ['In progress', 'Beta 4', 'Being built and tested. It is not out yet.'],
  ...(beta5Out ? [[beta6Out ? 'Done' : 'Now', 'Beta 5', 'Steadier films on Fire TV, clearer player controls, downloads to take along, and one Setup for Linux.', true]] : []),
  ...(beta6Out ? [['Now', 'Beta 6', 'A smoother Fire TV, double speed by holding, a Home you arrange by dragging, and downloads that carry on.', true]] : beta5Out ? [['In progress', 'Beta 6', 'Built and being tested. It is not out yet.']] : []),
  ['Planned', 'The release candidate', 'No new features: everything tested again, and only faults fixed.'],
  ['Planned', 'Reflux 1.0', 'Published once it works well on every platform and Google and Amazon have approved it.'],
]

export const V1_WINDOW =
  `Reflux 1.0 comes after ${beta5Out ? 'Beta 6' : 'Beta 4'} and a release candidate, when everything it does works well on every platform and both stores have approved it. ` +
  'No date is promised: it depends on what testers find and on each platform’s checks. The roadmap says what comes after.'

/** A bug report's skeleton, for the e-mail link and the page alike. */
export const REPORT_FIELDS = [
  ['Platform and device', 'For example: Fire TV Stick 4K, a Windows laptop, Pixel 8.'],
  ['System version', 'For example: Android 17, Fire OS 8, Windows 11, Ubuntu 26.04.'],
  ['Reflux version', `${ABOUT}.${release.latest ? ` Today it is ${release.latest.version}.` : ''}`],
  ['Media source', 'Folder, Jellyfin, Plex, SMB share, or WebDAV, and roughly what the file was (for example, a 4K HEVC film with DTS sound).'],
  ['Area', 'Setup, library, search, playback, subtitles, downloads, profiles, navigation, or something else.'],
  ['Steps to reproduce', 'What you did, one step at a time.'],
  ['What you expected', 'What should have happened.'],
  ['What happened', 'What happened instead, with any message Reflux showed.'],
  ['How often', 'Every time, sometimes, or once.'],
  ['Screenshot or support report', `If you can: a photo or screenshot, and the support report from ${ABOUT} → Save a support report.`],
]

const body = REPORT_FIELDS.map(([name]) => `${name}:\n`).join('\n')
export const REPORT_MAILTO = `mailto:${SUPPORT}?subject=${encodeURIComponent('Reflux beta: ')}&body=${encodeURIComponent(body)}`
export const JOIN_MAILTO = `mailto:${SUPPORT}?subject=${encodeURIComponent('Join the Reflux beta')}&body=${encodeURIComponent(
  'Devices (model and system version):\n\nMedia sources (folders, Jellyfin, Plex, SMB, WebDAV):\n\nGame controller (yes or no, which):\n\n' +
  'Google account e-mail (Android) or Amazon account e-mail (Fire TV):\n')}`
