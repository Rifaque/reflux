// What a release is now, from the publication records only: the files of src/patch-notes never say it themselves.
import { releasedIn } from '../scripts/release-lib.mjs'

export const NOTE_STATUS = { current: 'Current release', earlier: 'Earlier release', upcoming: 'Not released yet' }

export function noteStatus(version, published) {
  if (published[0]?.version === version) return 'current'
  return releasedIn(published, version) ? 'earlier' : 'upcoming'
}

/** "Beta 3", as a button says it. */
export function shortName(version) {
  const stage = /-(beta|rc)\.(\d+)$/.exec(version)
  return stage ? `${stage[1] === 'rc' ? 'RC' : 'Beta'} ${stage[2]}` : version
}

/** A sentence short enough for a search result (40 to 170 characters, as check-dist holds every description to). */
export function describe(note, status) {
  const said = note.summary.length < 40 ? `${note.summary} What changed in Reflux ${note.version}.` : note.summary
  const full = status === 'upcoming' ? `${NOTE_STATUS.upcoming}. ${said}` : said
  if (full.length <= 170) return full
  const cut = full.slice(0, 168)
  return `${cut.slice(0, cut.lastIndexOf(' ')).replace(/[,;:.]$/, '')}…`
}
