// What each platform needs, where it comes from, and what it plays: one list for the Platforms page and each platform's own
// page (docs/ROADMAP.md, Platforms; docs/release/RELEASE.md; docs/product/PLAYBACK.md, section 17). Plain data, so the pages and
// their tests share it and the facts are said once.
import { installerFile, packageFile } from './availability.js'

/** The five platforms. `column` is the device column of the compatibility table that stands for it (none for Linux). */
export const platformList = (latest) => [
  { id: 'windows', name: 'Windows', needs: 'Windows 10 or 11, 64-bit (tested on Windows 11)', from: 'GitHub Release, linked from Download', column: 'Windows', guide: '/docs/install/windows', capture: { name: 'home-desktop', alt: 'Reflux on Windows: Home, with the sidebar, Coffee Run to resume, and a Continue Watching row.' }, notes: `Everything included, playback engine too${installerFile(latest) ? ', as an installer or a zip' : ''}. Not yet signed by a publisher, so Windows may warn before it first opens.` },
  { id: 'linux', name: 'Linux', needs: '64-bit, with your distribution’s libmpv', from: 'GitHub Release, linked from Download', column: null, guide: '/docs/install/linux', capture: null, notes: `Runs on X11 and through XWayland. One command installs libmpv: the Linux guide has it for Ubuntu, Debian, Mint, Fedora, and Arch.${packageFile(latest) ? ' There is also a .deb package for Ubuntu 24.04 or later and Debian 13.' : ''}` },
  { id: 'android', name: 'Android phones and tablets', needs: 'Android 8.0 or later', from: 'Google Play (closed testing until 1.0)', column: 'Android phone and tablet', guide: '/docs/install/android', capture: { name: 'home-phone', alt: 'Reflux on an Android phone: Home, with Coffee Run to resume.' }, notes: 'Folders are chosen with the system picker, one at a time, read-only. Picture-in-picture where the device offers it.' },
  { id: 'android-tv', name: 'Android TV and Google TV', needs: 'Android 8.0 or later', from: 'Google Play (closed testing until 1.0)', column: 'Google TV (emulator)', guide: '/docs/install/android-tv', capture: null, notes: 'Built for the remote. What you are watching and your next episodes appear in the home screen’s Watch Next row.' },
  { id: 'fire-tv', name: 'Fire TV', needs: 'Fire OS 7 or later', from: 'Amazon Appstore (testing by invitation until 1.0)', column: 'Fire TV Stick 4K Plus', guide: '/docs/install/fire-tv', capture: { name: 'home-firetv', alt: 'Reflux on Fire TV: Home, with the remote’s focus on Resume for Coffee Run.' }, notes: 'Devices on Vega OS do not run Android apps and are not supported.' },
]

// What was seen playing on physical devices and the Google TV emulator, and nothing more. "Not decoded*": the device cannot
// play it; from a Jellyfin server that part is converted (see the note under the table on the Platforms page).
export const columns = ['Format', 'Windows', 'Fire TV Stick 4K Plus', 'Android phone and tablet', 'Google TV (emulator)']
export const rows = [
  ['H.264 and HEVC (8-bit) to 1080p', 'Yes', 'Yes', 'Yes', 'Yes'],
  ['HEVC 10-bit to 1080p', 'Yes', 'Yes', 'Yes', 'Not decoded*'],
  ['HEVC 10-bit 4K', 'Yes', 'Yes', 'Yes on the Pad 7; not tested on the phone', 'Not decoded*'],
  ['H.264 10-bit', 'Yes', 'Not decoded*', 'Yes on the Phone 2a; not decoded* on the Pad 7', 'Not decoded*'],
  ['AV1', 'Yes', 'Yes, in hardware, to 4K', 'To 1080p in software on the Pad 7; not tested on the phone', 'To 1080p in software'],
  ['VP9', 'Yes', 'Yes', 'Yes on the Pad 7; not tested on the phone', 'Yes'],
  ['AAC, AC-3, E-AC-3', 'Yes', 'Yes', 'Yes on the Pad 7; AC-3 and E-AC-3 not decoded* on the Phone 2a', 'AAC yes; AC-3 and E-AC-3 not decoded*'],
  ['DTS and TrueHD', 'Yes', 'Not decoded*', 'Not decoded*', 'Not decoded*'],
  ['Opus', 'Yes', 'Yes', 'Yes on the Pad 7; not tested on the phone', 'Yes'],
  ['Text subtitles (SRT, ASS)', 'Yes', 'Yes', 'Yes', 'Yes'],
  ['Image subtitles (PGS, VobSub)', 'Yes', 'Yes', 'Yes', 'Yes'],
]

/** The rows of the table for one platform: format and what that device plays. Null for Linux, which has no column. */
export function playsOn(platform) {
  const i = columns.indexOf(platform.column)
  return i < 0 ? null : { columns: ['Format', platform.column], rows: rows.map((r) => [r[0], r[i]]) }
}
