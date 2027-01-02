// What each platform needs, where it comes from, and what it plays: one list for the Platforms page and each platform's own
// page (docs/ROADMAP.md, Platforms; docs/release/RELEASE.md; docs/product/PLAYBACK.md, section 17). Plain data, so the pages and
// their tests share it and the facts are said once.
import { installerFile, packageFile } from './availability.js'
import { beta6Out, updatesWork } from './released.js'

/** From Beta 6 a computer's Reflux looks for a newer one by itself (docs/release/UPDATES.md). */
const updatesItself = updatesWork ? ['Tells you about a newer Reflux, and installs it when you ask'] : []

/** The five platforms. `column` is the column of the compatibility table that stands for it. */
export const platformList = (latest) => [
  { id: 'windows', name: 'Windows', needs: 'Windows 10 or 11, 64-bit (tested on Windows 11)', from: 'GitHub Release, linked from Download', column: 'Windows', guide: '/docs/install/windows', notes: `Everything included, playback engine too${installerFile(latest) ? ', as an installer or a zip' : ''}. Not yet signed by a publisher, so Windows may warn before it first opens.` },
  { id: 'linux', name: 'Linux', needs: '64-bit, with your distribution’s libmpv', from: 'GitHub Release, linked from Download', column: 'Linux', guide: '/docs/install/linux', notes: `Runs on X11 and through XWayland. One command installs libmpv: the Linux guide has it for Ubuntu, Debian, Mint, Fedora, and Arch.${packageFile(latest) ? ' There is also a .deb package for Ubuntu 24.04 or later and Debian 13.' : ''}` },
  { id: 'android', name: 'Android phones and tablets', needs: 'Android 8.0 or later', from: 'Google Play (closed testing until 1.0)', column: 'Android phone and tablet', guide: '/docs/install/android', notes: 'Folders are chosen with the system picker, one at a time, read-only. Picture-in-picture where the device offers it.' },
  { id: 'android-tv', name: 'Android TV and Google TV', needs: 'Android 8.0 or later', from: 'Google Play (closed testing until 1.0)', column: 'Google TV (emulator)', guide: '/docs/install/android-tv', notes: 'Built for the remote. What you are watching and your next episodes appear in the home screen’s Watch Next row.' },
  { id: 'fire-tv', name: 'Fire TV', needs: 'Fire OS 7 or later', from: 'Amazon Appstore (testing by invitation until 1.0)', column: 'Fire TV Stick', guide: '/docs/install/fire-tv', notes: 'Devices on Vega OS do not run Android apps and are not supported.' },
]

// What was seen playing, and nothing more: on physical devices, on the Google TV emulator, and for Linux on an Ubuntu desktop
// and an Ubuntu virtual machine (docs/product/PLAYBACK.md, section 17). "Not decoded*": the device cannot play it; from a
// Jellyfin server that part is converted (see the note under the table on the Platforms page).
export const columns = ['Format', 'Windows', 'Linux', 'Fire TV Stick', 'Android phone and tablet', 'Google TV (emulator)']
export const rows = [
  ['H.264 and HEVC (8-bit) to 1080p', 'Yes', 'Yes', 'Yes', 'Yes', 'Yes'],
  ['HEVC 10-bit to 1080p', 'Yes', 'Yes', 'Yes', 'Yes', 'Not decoded*'],
  ['HEVC 10-bit 4K', 'Yes', 'Yes', 'Yes', 'Yes on the tablet; not tested on the phone', 'Not decoded*'],
  ['H.264 10-bit', 'Yes', 'Not tested', 'A short test film played; no real film tried', 'Yes on the phone; not decoded* on the tablet', 'Not decoded*'],
  ['AV1', 'Yes', 'Yes to 1080p; 4K not tested', 'Yes, in hardware, to 4K', 'To 1080p in software on the tablet; not tested on the phone', 'To 1080p in software'],
  ['VP9', 'Yes', 'Yes', 'Yes', 'Yes on the tablet; not tested on the phone', 'Yes'],
  ['AAC, AC-3, E-AC-3', 'Yes', 'Yes', 'Yes', 'Yes on the tablet; AC-3 and E-AC-3 not decoded* on the phone', 'AAC yes; AC-3 and E-AC-3 not decoded*'],
  ['DTS and TrueHD', 'Yes', 'Yes, in a virtual machine', 'Not decoded*', 'Not decoded*', 'Not decoded*'],
  ['Opus', 'Yes', 'Yes', 'Yes', 'Yes on the tablet; not tested on the phone', 'Yes'],
  ['Text subtitles (SRT, ASS)', 'Yes', 'Not tested', 'Yes', 'Yes', 'Yes'],
  ['Image subtitles (PGS, VobSub)', 'Yes', 'Not tested', 'Yes', 'Yes', 'Yes'],
]

/** What to know before reading Linux's column: said under every table that has it. */
export const LINUX_PLAYS = 'Linux plays with your distribution’s own libmpv, and the Linux results are from Ubuntu’s. Others may decode less: Fedora’s has no HEVC and no 10-bit H.264, and Rocky Linux and AlmaLinux’s has no H.264.'

/**
 * How each platform is shown: what it is like there, what it does there and nowhere else, what is in your hand, and what it
 * cannot do. Every line is one the product's documents or the table below already state. `later` is said only as Beta 4's.
 */
export const SHOWN = {
  windows: {
    title: 'A desk, a window, a whole library.',
    lead: 'The full sidebar, a wide grid, and a player that fills the window. Use it with a mouse, from the keyboard, or lean back with a controller.',
    shots: ['desktop-home', 'desktop-versions'], caption: 'Reflux’s desktop interface.',
    does: ['Plays everything in the table below, sound included: the playback engine comes with it', 'Mouse, keyboard, and Xbox or PlayStation controllers', 'A mini-player while you browse, and fullscreen when you do not', ...updatesItself],
    later: [...(beta6Out ? [] : ['Can check for a newer Reflux, off until you turn it on']), 'Can add itself to your Steam library'],
    hand: 3, limits: ['HDR films are shown tone-mapped to SDR for now', 'Not signed by a publisher yet, so Windows may warn before it first opens'],
  },
  linux: {
    title: 'At home on your desktop.',
    lead: 'The same library and the same player as on Windows, in a window your desktop draws. It uses your distribution’s own libmpv to play.',
    shots: ['desktop-movies', 'desktop-player'], caption: 'Reflux’s desktop interface, the same on Linux and Windows.',
    does: ['Runs on X11, and on Wayland through XWayland', 'Mouse, keyboard, and Xbox or PlayStation controllers', 'Needs no root access when run from the archive', ...updatesItself],
    later: [...(beta6Out ? [] : ['Can check for a newer Reflux, off until you turn it on']), 'Can add itself to your Steam library'],
    hand: 3, limits: ['What it plays follows how your distribution built libmpv: Fedora’s, for one, has no HEVC', 'x86-64 only'],
  },
  android: {
    title: 'In your pocket, and on the tablet beside you.',
    lead: 'On a phone, one hand reaches everything. On a tablet the sidebar comes back and the posters spread out.',
    shots: ['tablet-home', 'phone-home'], caption: 'Reflux’s interface on a tablet and a phone.',
    does: ['Picture-in-picture where the device offers it', 'Keep films and seasons on the device for the train', 'Folders chosen with Android’s own picker, read-only'],
    later: ['Downloads carry on with Reflux closed'],
    hand: 4, limits: ['Not every phone decodes AC-3 or E-AC-3, and DTS and TrueHD were not decoded on either device tested', 'There is no APK to download: Reflux comes from Google Play only'],
  },
  'android-tv': {
    title: 'Made for the other side of the room.',
    lead: 'Big posters, a bright ring around what you are on, and a menu that is always one press to the left.',
    shots: ['tv-home', 'tv-quick-view'], caption: 'Reflux’s television interface.',
    does: ['Everything by remote: no pointer, no phone needed', 'What you are watching, and your next episodes, in the home screen’s Watch Next row', 'Its own on-screen keyboard, which suggests titles as you type'],
    later: [],
    hand: 1, limits: ['Tested on the Google TV emulator, not yet on a physical Google TV device', 'Dolby Vision is not claimed on any device'],
  },
  'fire-tv': {
    title: 'The same sofa, a different stick.',
    lead: 'The television interface, tuned on a Fire TV Stick: Back closes what is open, Menu looks closer.',
    shots: ['tv-movies', 'tv-details'], caption: 'Reflux’s television interface, the same on Fire TV and Google TV.',
    does: ['HEVC and AV1 decoded by the stick itself, to 4K', 'AC-3 and E-AC-3 sound decoded by the stick', 'Its own on-screen keyboard, which suggests titles as you type'],
    later: [],
    hand: 1, limits: ['Devices on Vega OS do not run Android apps and are not supported', 'DTS and TrueHD are not decoded by the stick; a Jellyfin server can convert the sound'],
  },
}

/** The rows of the table for one platform: format and what that device plays. */
export function playsOn(platform) {
  const i = columns.indexOf(platform.column)
  return { columns: ['Format', platform.column], rows: rows.map((r) => [r[0], r[i]]) }
}
