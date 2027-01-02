// The public roadmap. What it says is src/roadmap.json, the site's reading of docs/roadmap/AFTER-1.0.md, the release pages beside it (and of
// docs/ROADMAP.md for 1.0): change them together. Releases already made are not stages here; what each brought is in
// the patch notes. What is released is never typed in the data: it follows the publication records.
import data from './roadmap.json' with { type: 'json' }
import { releasedIn } from '../scripts/release-lib.mjs'

export const { disclaimer, statuses: STATUS, releases: RELEASES, exploration: EXPLORATION, focus: NOT_A_FOCUS } = data

/** "Beta 4 adds …" reads as done only once Beta 4 is published. */
export const today = (text, published) => text.replace(/\bBeta (\d+) (?=(adds|lets|can|has|keeps)\b)/g,
  (said, n) => (releasedIn(published, `0.9.0-beta.${n}`) ? said : `Beta ${n}, not released yet, `))

/** The releases as the reel's chapters. */
export const STAGES = RELEASES.map((r) => ({ id: r.id, version: r.version, theme: r.identity, status: r.status, items: r.features.map((f) => f.title) }))
