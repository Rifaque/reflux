// The release notes' files (src/patch-notes/*.json): read, checked, and put newest first. release-data.mjs writes what
// this returns to src/generated/patch-notes.json; a file that is wrong stops the build.
import { existsSync, readFileSync, readdirSync } from 'node:fs'
import { join } from 'node:path'
import { compareVersions } from './release-lib.mjs'

const text = (v) => typeof v === 'string' && v.trim() !== ''
const texts = (v) => Array.isArray(v) && v.every(text)
const groups = (v, name) => Array.isArray(v) && v.every((g) => text(g?.[name]) && texts(g.items))

/** What is wrong with one file's record, as sentences; none when it is right. */
export function noteProblems(file, n) {
  const problems = []
  const bad = (what) => problems.push(`${file}: ${what}`)
  if (!/^[a-z0-9-]+$/.test(n?.slug ?? '') || `${n.slug}.json` !== file) bad('slug must be the file\'s name')
  if (!text(n?.name)) bad('no name')
  if (!/^\d+\.\d+\.\d+(-(alpha|beta|rc)\.\d+)?$/.test(n?.version ?? '')) bad('version is not a version')
  if (!text(n?.summary)) bad('no summary')
  if (n?.builds != null && !text(n.builds)) bad('builds is not a sentence')
  if (n?.releaseDate != null && !/^\d{4}-\d{2}-\d{2}$/.test(n.releaseDate)) bad('releaseDate is not YYYY-MM-DD')
  for (const key of ['overview', 'highlights', 'removed', 'compatibility', 'credits']) if (n?.[key] != null && !texts(n[key])) bad(`${key} is not a list of sentences`)
  for (const key of ['added', 'changed', 'fixed']) if (n?.[key] != null && !groups(n[key], 'title')) bad(`${key} is not a list of { title, items }`)
  if (n?.platformChanges != null && !groups(n.platformChanges, 'platform')) bad('platformChanges is not a list of { platform, items }')
  if (n?.knownIssues != null && !(Array.isArray(n.knownIssues) && n.knownIssues.every((k) => text(k?.text) && text(k.kind)))) bad('knownIssues is not a list of { text, kind }')
  return problems
}

/** Every release's notes in [dir], newest version first. */
export function readNotes(dir) {
  const files = existsSync(dir) ? readdirSync(dir).filter((f) => f.endsWith('.json')) : []
  const notes = files.map((file) => [file, JSON.parse(readFileSync(join(dir, file), 'utf8'))])
  const problems = notes.flatMap(([file, n]) => noteProblems(file, n))
  const versions = notes.map(([, n]) => n.version)
  if (new Set(versions).size !== versions.length) problems.push('two files are for one version')
  if (problems.length) throw new Error(`release notes:\n  ${problems.join('\n  ')}`)
  return notes.map(([, n]) => n).sort((a, b) => compareVersions(b.version, a.version))
}
