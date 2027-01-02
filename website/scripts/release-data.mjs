// Builds the website's release data from the repository (docs/release/WEBSITE.md, "Release data"). The site never types a
// version, an artifact name, a checksum, or a download address: they come from here.
//
//   gradle.properties          the product version in development (reflux.version)
//   CHANGELOG.md               release notes: "Unreleased" and each "## <version> — <date>" section
//   release/published/*.json   manifests of published versions (tools/release/release.py), newest first
//   release/stores.json        store listings and their state (schema: release-lib.mjs)
//   legal/components.txt       third-party components, for the notices page
//   NOTICE, LICENSE            Reflux's notice (copyright, GPL-3.0-or-later, source) and the GNU GPL text, for the license page
//   release/feed/              the signed update feed for desktops (releases.json and releases.json.sig), when one is published
//
// Writes src/generated/release.json. Fails the build if a source is missing or malformed, rather than publishing a
// page that says something untrue.
import { readFileSync, readdirSync, writeFileSync, mkdirSync, existsSync, rmSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'
import { spawnSync } from 'node:child_process'
import { readNotes } from './patch-notes.mjs'
import { installScripts } from './install-scripts.mjs'
import { presentChangelog, presentPublished, validatePublished, validateStores } from './release-lib.mjs'

const here = dirname(fileURLToPath(import.meta.url))
const root = join(here, '..', '..')
const read = (path) => readFileSync(join(root, path), 'utf8')

const version = /^reflux\.version=(.+)$/m.exec(read('gradle.properties'))?.[1]?.trim()
if (!version || !/^\d+\.\d+\.\d+(-(alpha|beta|rc)\.\d+)?$/.test(version)) throw new Error('reflux.version missing or malformed')

// Release notes: the changelog's sections, each a list of plain-language items.
const changelog = []
let current = null
for (const line of read('CHANGELOG.md').split(/\r?\n/)) {
  const heading = /^## (.+?)(?: — (\d{4}-\d{2}-\d{2}))?$/.exec(line)
  if (heading) {
    current = { version: heading[1], date: heading[2] ?? null, items: [], groups: [] }
    changelog.push(current)
  } else if (current && line.startsWith('### ')) {
    // A section may sort its notes into groups for people reading them (Playback & Media, …): each "### Title" starts one.
    current.groups.push({ title: line.slice(4).trim(), items: [] })
  } else if (current && line.startsWith('- ')) {
    const item = line.slice(2).trim()
    current.items.push(item)
    current.groups.at(-1)?.items.push(item)
  }
}

// Published releases: the manifests release.py wrote, copied byte for byte into release/published/<version>.json when a
// release is published. Their rules are release-lib.mjs's: the build fails on a record that disagrees with itself or
// with the repository (a stale record), rather than present it. RELEASE_PUBLISHED_DIR names another folder of records;
// it exists for the website's own tests and is never set in a build that is deployed.
const publishedDir = process.env.RELEASE_PUBLISHED_DIR ?? join(root, 'release', 'published')
const entries = existsSync(publishedDir)
  ? readdirSync(publishedDir).filter((f) => f.endsWith('.json')).sort().map((file) => ({ file, record: JSON.parse(readFileSync(join(publishedDir, file), 'utf8')) }))
  : []
const publishedProblems = validatePublished(entries, { version, changelogVersions: changelog.map((c) => c.version) })
if (publishedProblems.length) throw new Error(`published releases:\n  ${publishedProblems.join('\n  ')}`)
// The download address is the GitHub release asset, and only for what GitHub distributes; a store's package gets none.
const published = presentPublished(entries)

// The desktop update feed (docs/release/UPDATES.md): signed on an offline computer and placed in release/feed/ at release
// time, then served as /releases/. It is checked against the records and the advisories first (AC-UPD-01-2): a feed that
// names a version without a published record, a file the record does not have, or a version withdrawn since, stops the
// build. No feed there, none is published, and the application finds nothing newer. RELEASE_FEED_DIR is for the tests.
const feedDir = process.env.RELEASE_FEED_DIR ?? join(root, 'release', 'feed')
const feedOut = process.env.RELEASE_FEED_OUT ?? join(here, '..', 'public', 'releases')
const feedFile = join(feedDir, 'releases.json')
let feed = false
// What an earlier build put there is never served again unchecked.
rmSync(feedOut, { recursive: true, force: true })
if (existsSync(feedFile)) {
  if (!existsSync(feedFile + '.sig')) throw new Error('release/feed/releases.json has no releases.json.sig beside it')
  const python = process.env.RELEASE_PYTHON ?? (process.platform === 'win32' ? 'python' : 'python3')
  const check = spawnSync(python, ['-I', join(root, 'tools', 'release', 'release_feed.py'), 'check', feedFile,
    '--published', publishedDir, '--advisories', process.env.RELEASE_ADVISORIES_DIR ?? join(root, 'release', 'advisories')], { encoding: 'utf8' })
  if (check.error) throw new Error(`the update feed could not be checked: ${check.error.message}`)
  if (check.status !== 0) throw new Error(`release/feed/releases.json:\n  ${(check.stderr || check.stdout).trim().split(/\r?\n/).join('\n  ')}`)
  mkdirSync(feedOut, { recursive: true })
  for (const name of ['releases.json', 'releases.json.sig']) writeFileSync(join(feedOut, name), readFileSync(join(feedDir, name)))
  feed = true
}

// The install commands' scripts, served from the site itself. RELEASE_SCRIPTS_OUT is for the tests.
const scriptsOut = process.env.RELEASE_SCRIPTS_OUT ?? join(here, '..', 'public')
const scripts = installScripts(published[0] ?? null, { 'install.sh': read('tools/install/install.sh'), 'install.ps1': read('tools/install/install.ps1') })
mkdirSync(scriptsOut, { recursive: true })
for (const name of ['install.sh', 'install.ps1']) {
  // What an earlier build wrote is never served for a release that has none.
  rmSync(join(scriptsOut, name), { force: true })
  if (scripts[name]) writeFileSync(join(scriptsOut, name), scripts[name])
}

const stores = JSON.parse(read('release/stores.json'))
// The store listings are for the one Android identity the build declares (DECISIONS.md, "The permanent Android identity").
const androidPackage = /^reflux\.android\.applicationId=(.+)$/m.exec(read('gradle.properties'))?.[1]?.trim()
const storeProblems = validateStores(stores, androidPackage)
if (storeProblems.length) throw new Error(`release/stores.json:\n  ${storeProblems.join('\n  ')}`)

// The brand's mark and lockup (design/brand), drawn inline so they take the page's colour.
const brandPath = (file) => {
  const svg = read(`design/brand/${file}`)
  return { viewBox: /viewBox="([^"]+)"/.exec(svg)[1], d: / d="([^"]+)"/.exec(svg)[1] }
}
const stroke = read('design/brand/reflux-mark-stroke.svg')
const pass = (id) => new RegExp(`id="${id}"[^>]* d="([^"]+)"`).exec(stroke)[1]
// The centreline the mark is drawn from, for its motion (DESIGN.md, "Motion language").
const brand = {
  mark: brandPath('reflux-mark.svg'), lockup: brandPath('reflux-lockup.svg'),
  stroke: { first: pass('first'), return: pass('return'), width: Number(/stroke-width="([\d.]+)"/.exec(stroke)[1]) },
}

// Third-party components: name, license, and the platforms they ship on.
const components = read('legal/components.txt').split(/\r?\n/)
  .filter((l) => l.trim() && !l.startsWith('#'))
  .map((l) => l.split('|').map((s) => s.trim()))
  .map(([name, license, , targets]) => ({ name, license, targets }))

const notice = read('NOTICE').trim()
// The license itself is served whole as /license.txt, the repository's LICENSE byte for byte, rather than carried in
// every page's script: it is 36 KB that only the license page links to.
writeFileSync(join(here, '..', 'public', 'license.txt'), read('LICENSE'))

// What this website itself ships to browsers: its production dependencies, with the license each declares.
const lock = JSON.parse(readFileSync(join(here, '..', 'package-lock.json'), 'utf8'))
const site = Object.entries(lock.packages)
  .filter(([path, p]) => path.startsWith('node_modules/') && !p.dev)
  .map(([path, p]) => ({ name: path.slice('node_modules/'.length), version: p.version, license: p.license ?? 'unknown' }))
  .sort((a, b) => a.name.localeCompare(b.name))
if (site.some((p) => p.license === 'unknown')) throw new Error('a website dependency declares no license')
// Their license texts, verbatim from each package, served beside the site as /third-party-licenses.txt.
const texts = site.map((p) => {
  const dir = join(here, '..', 'node_modules', p.name)
  const file = readdirSync(dir).find((f) => /^licen[cs]e/i.test(f))
  if (!file) throw new Error(`${p.name} ships no license file`)
  return `===== ${p.name} ${p.version} (${p.license}) =====

${readFileSync(join(dir, file), 'utf8').trim()}
`
})
mkdirSync(join(here, '..', 'public'), { recursive: true })
writeFileSync(join(here, '..', 'public', 'third-party-licenses.txt'), texts.join('\n'))
const data = { version, feed, androidPackage, changelog: presentChangelog(changelog, published), published, latest: published[0] ?? null, stores, components, notice, site, brand }
// RELEASE_DATA_OUT, like RELEASE_PUBLISHED_DIR, is for the website's own tests.
const out = process.env.RELEASE_DATA_OUT ?? join(here, '..', 'src', 'generated', 'release.json')
mkdirSync(dirname(out), { recursive: true })
writeFileSync(out, JSON.stringify(data, null, 2) + '\n')
// PATCH_NOTES_DIR, like RELEASE_PUBLISHED_DIR, is for the website's own tests and rehearsals.
const notes = readNotes(process.env.PATCH_NOTES_DIR ?? join(here, '..', 'src', 'patch-notes'))
writeFileSync(join(here, '..', 'src', 'generated', 'patch-notes.json'), JSON.stringify(notes, null, 2) + '\n')
console.log(`release data: Reflux ${version}, ${published.length} published, ${feed ? 'update feed checked' : 'no update feed'}, ${changelog.length} changelog sections, ${components.length} components, ${notes.length} release notes`)
