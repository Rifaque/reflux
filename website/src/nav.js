// The site's navigation, as data: the bar, its "More" disclosure, the mobile sheet and the footer all read this one list,
// and a test fails when a page is in routes.js but in none of them (docs/release/WEBSITE.md, "Navigation"; AC-WEB-02-1).
import { channelOf } from './availability.js'

/** What a visitor looks for first: always in the bar from 62 rem up, beside the download. */
export const PRIMARY = [
  ['/features', 'Features'],
  ['/platforms', 'Platforms'],
  ['/sources', 'Sources'],
  ['/patch-notes', 'What’s New'],
  ['/roadmap', 'Roadmap'],
]

/** What is for people who already use it, one step away. The testing page is named for the newest build's channel. */
export function secondary(version) {
  const channel = version ? channelOf(version) : 'beta'
  return [
    ['/docs', 'Docs'],
    ['/testing', channel === 'release' ? 'Testing' : channel === 'release candidate' ? 'Release candidate' : 'Beta'],
    ['/support', 'Support'],
  ]
}

/** The footer's groups. */
export const FOOTER = [
  ['Product', [['/features', 'Features'], ['/platforms', 'Platforms'], ['/sources', 'Sources'], ['/download', 'Download'], ['/patch-notes', 'What’s New'], ['/roadmap', 'Roadmap']]],
  ['Help', [['/docs', 'Documentation'], ['/docs/troubleshooting', 'FAQ'], ['/support', 'Support'], ['/testing', 'Beta'], ['/security', 'Security']]],
  ['Legal', [['/privacy', 'Privacy'], ['/license', 'License'], ['/legal/third-party', 'Third-party notices'], ['/credits', 'Film credits']]],
]

/** Every path the navigation reaches: the bar, the disclosure, the footer, the action, and the lockup. */
export function reachable(version) {
  return new Set([...PRIMARY, ...secondary(version), ...FOOTER.flatMap(([, links]) => links), ['/download'], ['/']].map(([path]) => path))
}
