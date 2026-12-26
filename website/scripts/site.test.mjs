// The redesign's own rules (docs/release/WEBSITE.md): the navigation reaches every page, the exploded view's layers are
// pieces of one capture and stay within budget, and nothing in the source breaks the content security policy.
import test from 'node:test'
import assert from 'node:assert/strict'
import { execFileSync } from 'node:child_process'
import { readFileSync, readdirSync, statSync, existsSync, mkdtempSync, writeFileSync } from 'node:fs'
import { join, dirname } from 'node:path'
import { tmpdir } from 'node:os'
import { fileURLToPath } from 'node:url'
import { routes } from '../src/routes.js'
import { TOPICS, FEATURES, topicsOf } from '../src/topics.js'
import { SOURCES } from '../src/sources.js'
import { platformList, SHOWN, playsOn, rows as formatRows, columns as formatColumns } from '../src/platforms.js'
import { privateIn } from './privacy.mjs'
import { PRIMARY, FOOTER, reachable, secondary } from '../src/nav.js'

const site = join(dirname(fileURLToPath(import.meta.url)), '..')
const read = (...p) => readFileSync(join(site, ...p), 'utf8')

test('every page is reached from the bar, its More list or the footer (documentation pages from the documentation rail)', () => {
  const reached = reachable('0.9.0-beta.4')
  const inTopics = new Set(TOPICS.map((t) => t.path))
  const missing = routes.filter((r) => !r.path.startsWith('/docs/') && !r.path.startsWith('/patch-notes/') && !inTopics.has(r.path) && !reached.has(r.path)).map((r) => r.path)
  assert.deepEqual(missing, [])
})

test('the bar has five primary links, and no link points at a page that does not exist', () => {
  assert.equal(PRIMARY.length, 5)
  const known = new Set(routes.map((r) => r.path))
  for (const [to] of [...PRIMARY, ...secondary('0.9.0-beta.4'), ...FOOTER.flatMap(([, l]) => l)]) assert.ok(known.has(to), `${to} is not a route`)
})

test('the testing page is named for the newest build’s channel', () => {
  const label = (v) => secondary(v).find(([to]) => to === '/testing')[1]
  assert.equal(label('0.9.0-beta.3'), 'Beta')
  assert.equal(label('1.0.0-rc.1'), 'Release candidate')
  assert.equal(label('1.0.0'), 'Testing')
})

test('exploded view: layers are cut from the capture, placed by generated CSS, and within the 900 KB budget', () => {
  const m = JSON.parse(read('src', 'layers.json'))
  const css = read('src', 'layers.css')
  assert.ok(m.layers.length >= 6, 'at least six components')
  assert.ok(existsSync(join(site, 'archive', 'showcase', `${m.source}.webp`)))
  for (const l of m.layers) {
    const [a, b, c, d] = l.box
    assert.ok(a >= 0 && b >= 0 && c <= m.width && d <= m.height && c > a && d > b, `${l.id} lies inside the capture`)
    assert.ok(existsSync(join(site, 'archive', 'showcase', 'layers', `${l.id}.webp`)), `${l.id} file`)
    assert.ok(css.includes(`.layer-${l.id} {`), `${l.id} has a position`)
    assert.ok(l.bytes <= 90 * 1024, `${l.id} is at most 90 KB`)
    const left = Number(new RegExp(`\\.layer-${l.id.replace('-', '\\-')} \\{ left: ([\\d.]+)%`).exec(css)[1])
    assert.ok(Math.abs(left - (a / m.width) * 100) < 0.001, `${l.id} is where it was cut`)
  }
  assert.ok(m.totalBytes <= 900 * 1024)
})

test('no source file sets an inline style or loosens the content security policy', () => {
  const walk = (d) => readdirSync(d).flatMap((n) => { const p = join(d, n); return statSync(p).isDirectory() ? walk(p) : [p] })
  for (const f of walk(join(site, 'src')).filter((p) => /\.jsx$/.test(p))) assert.ok(!/\sstyle=\{/.test(readFileSync(f, 'utf8')), `${f} has a style prop`)
  const csp = JSON.parse(read('vercel.json')).headers[0].headers.find((h) => h.key === 'Content-Security-Policy').value
  assert.match(csp, /script-src 'self';/)
  assert.match(csp, /style-src 'self';/)
  assert.ok(!/unsafe-|wasm/.test(csp))
})

test('only motion-safe properties move in the exploded view, and reduced motion leaves the finished picture', () => {
  const css = read('src', 'story.css')
  const block = css.slice(css.indexOf('Home: the opening, and the exploded view'))
  assert.ok(!/@keyframes (explode|tilt|ghost|ring|step)[^{]*\{[^]*?(width|height|top|left|filter|box-shadow)\s*:/.test(block.slice(block.indexOf('@keyframes stage-rise'), block.indexOf('@media (forced-colors'))))
  assert.match(read('src', 'styles.css'), /@media \(prefers-reduced-motion: reduce\) \{ \*, \*::before, \*::after \{ animation: none !important/)
  assert.ok(block.includes('(prefers-reduced-motion: no-preference)'))
})

test('topic pages: every one is a route under an index the navigation reaches, with a title and description the checks accept', () => {
  const paths = new Set(routes.map((r) => r.path))
  for (const t of TOPICS) {
    assert.ok(paths.has(t.path), `${t.path} is a route`)
    assert.ok(reachable('0.9.0-beta.4').has(t.parent), `${t.parent} is in the navigation`)
    const route = routes.find((r) => r.path === t.path)
    assert.ok(`${route.title} | Reflux`.length <= 65, `${t.path} title length`)
    assert.ok(route.description.length >= 40 && route.description.length <= 170, `${t.path} description length`)
  }
  assert.equal(topicsOf('/platforms').length, 5)
  assert.equal(topicsOf('/sources').length, SOURCES.length)
})

test('source and platform pages say what the index pages say, from the same data', () => {
  assert.deepEqual(topicsOf('/sources').map((t) => t.slug), SOURCES.map((s) => s.id))
  const list = platformList(null)
  for (const p of list) {
    const plays = playsOn(p)
    const i = formatColumns.indexOf(p.column)
    assert.ok(i > 0, `${p.id} has a column in the table`)
    assert.deepEqual(plays.rows, formatRows.map((r) => [r[0], r[i]]))
  }
})

test('no page for a source or a feature the product does not have (Emby, DLNA)', () => {
  assert.ok(!routes.some((r) => /emby|dlna/i.test(r.path)))
})

// The inventory of screens (src/screens.json) is the only way a picture of Reflux reaches a page.
test('every screen is listed with its form, its version and its films, and every film on one is approved and licensed', () => {
  const { version, how, images } = JSON.parse(read('src', 'screens.json'))
  const manifest = JSON.parse(read('pilot', 'media', 'manifest.json'))
  const approved = manifest.films.map((f) => f.key)
  assert.equal(version, '0.9.0-beta.5')
  assert.deepEqual([...approved].sort(), ['charge', 'glass-half', 'gran-dillama', 'hero', 'llama-drama', 'wing-it'])
  for (const [name, s] of Object.entries(images)) {
    assert.ok(how[s.form], `${name} says how it was taken`)
    assert.ok(s.alt.length > 20, `${name} is described`)
    for (const film of s.films) assert.ok(approved.includes(film), `${name} shows ${film}`)
    for (const w of s.widths) assert.ok(existsSync(join(site, 'public', 'screens', `${name}-${w}.avif`)), `${name} at ${w}`)
    assert.ok(existsSync(join(site, 'public', 'screens', `${name}-${s.width}.webp`)), `${name} without AVIF`)
  }
  for (const f of FEATURES) for (const name of f.shots) assert.ok(images[name], `${f.slug}: ${name}`)
  for (const s of Object.values(SHOWN)) for (const name of s.shots) assert.ok(images[name], name)
})

test('no page, component or stylesheet names a film the site does not use, or a retired picture', () => {
  const walk = (d) => readdirSync(d, { withFileTypes: true }).flatMap((e) => e.isDirectory() ? walk(join(d, e.name)) : [join(d, e.name)])
  // The exploded view is kept, on no page (archive/README.md).
  const kept = /[\\/](story\.(jsx|css)|layers\.(json|css))$|[\\/]generated[\\/]/
  const pages = walk(join(site, 'src')).filter((f) => !kept.test(f)).map((f) => [f, readFileSync(f, 'utf8')])
  for (const [f, text] of pages) assert.doesNotMatch(text, /sintel|elephant|bunny|coffee run|sprite fright|cosmos laundromat|tears of steel|agent 327|\/showcase\//i, f)
  for (const f of walk(join(site, 'public'))) assert.doesNotMatch(f, /sintel|elephant|bunny|coffee|sprite|showcase/i)
})

test('the chevron on every text link, and the coloured left border, are gone', () => {
  const css = read('src', 'styles.css')
  assert.ok(!/\.more::after/.test(css))
  assert.ok(!/border-left:\s*[23]px/.test(css))
})

test('Home is the showcase: only the pictures it names are made, and the excluded film is nowhere in it', () => {
  execFileSync(process.execPath, [join(site, 'scripts', 'make-home.mjs')], { stdio: 'ignore' })
  const home = read('src', 'generated', 'home.html')
  const named = new Set([...home.matchAll(/\/home\/([\w.-]+)/g)].map((m) => m[1]))
  assert.deepEqual(readdirSync(join(site, 'public', 'home')).sort(), [...named].sort())
  assert.doesNotMatch(home, /agent|327/i)
  assert.match(home, /href="\/download"/)
  assert.match(home, /href="\/credits"/)
  const manifest = JSON.parse(read('pilot', 'media', 'manifest.json'))
  for (const art of manifest.art) assert.ok(manifest.sources[art.source].licence, `${art.file} has a licence`)
})

// The painting sits behind the page (z-index -1). Without a stacking context the showcase's own background hides it.
test('the showcase keeps its painting in front of its own background', () => {
  assert.match(read('src', 'home.css'), /\.sky-home \{ position: relative; z-index: 0; \}/)
})

// Release notes: the schema, the order, and what a release is by the publication records alone.
const fixture = (n) => ({ slug: `beta-${n}`, name: `Reflux Beta ${n}`, version: `0.9.0-beta.${n}`, summary: `A test record for beta ${n}, never published.`, added: [{ title: 'Playback', items: ['One thing.'] }], knownIssues: [{ text: 'One limit.', kind: 'limitation', fixedIn: '0.9.0-beta.10' }] })
const folder = (records) => { const dir = mkdtempSync(join(tmpdir(), 'reflux-notes-')); for (const r of records) writeFileSync(join(dir, `${r.slug}.json`), JSON.stringify(r)); return dir }

test('release notes are ordered by version, not by name, and a wrong file stops the build', async () => {
  const { readNotes } = await import('./patch-notes.mjs')
  assert.deepEqual(readNotes(folder([fixture(2), fixture(10), fixture(1)])).map((n) => n.slug), ['beta-10', 'beta-2', 'beta-1'])
  assert.deepEqual(readNotes(folder([])), [])
  for (const wrong of [{ summary: '' }, { version: 'Beta 3' }, { releaseDate: 'soon' }, { added: ['loose'] }, { knownIssues: [{ text: 'x' }] }]) {
    assert.throws(() => readNotes(folder([{ ...fixture(3), ...wrong }])), /release notes/, JSON.stringify(wrong))
  }
})

test('a release is current, earlier or not yet released by the publication records only', async () => {
  const { noteStatus, describe: clip, shortName } = await import('../src/patchNotes.js')
  const three = [{ version: '0.9.0-beta.3' }, { version: '0.9.0-beta.2' }]
  assert.equal(noteStatus('0.9.0-beta.4', three), 'upcoming')
  assert.equal(noteStatus('0.9.0-beta.3', three), 'current')
  assert.equal(noteStatus('0.9.0-beta.1', three), 'earlier')
  assert.equal(noteStatus('0.9.0-beta.4', [{ version: '0.9.0-beta.4' }, ...three]), 'current')
  assert.equal(noteStatus('0.9.0-beta.3', [{ version: '0.9.0-beta.4' }, ...three]), 'earlier')
  assert.equal(shortName('0.9.0-beta.4'), 'Beta 4')
  for (const summary of ['Short.', 'long words '.repeat(30)]) { const d = clip({ ...fixture(3), summary }); assert.ok(d.length >= 40 && d.length <= 170, d) }
})

test('the published betas have their notes, and each note has something to say', async () => {
  const { readNotes } = await import('./patch-notes.mjs')
  const notes = readNotes(join(site, 'src', 'patch-notes'))
  for (const file of readdirSync(join(site, '..', 'release', 'published')).filter((f) => f.endsWith('.json'))) assert.ok(notes.some((n) => `${n.version}.json` === file), `no patch notes for ${file}`)
  for (const n of notes) assert.ok(['added', 'changed', 'fixed'].some((key) => n[key]?.length), n.slug)
})

// AC-WEB-08-1: what the site says a device plays is what docs/product/PLAYBACK.md, section 17, has as verified on it.
test('the compatibility table claims nothing PLAYBACK.md has not verified', () => {
  const text = readFileSync(join(site, '..', 'docs', 'product', 'PLAYBACK.md'), 'utf8')
  const lines = text.split(/\r?\n/)
  const head = lines.findIndex((l) => l.startsWith('| Capability | Windows | Fire TV | Pad 7 | Phone 2a | Google TV emulator |'))
  assert.ok(head > 0, 'the table is there')
  const verified = {}
  for (const l of lines.slice(head + 2)) { if (!l.startsWith('|')) break; const c = l.split('|').slice(1, -1).map((x) => x.trim()); verified[c[0]] = c.slice(1) }
  const from = {
    'H.264 and HEVC (8-bit) to 1080p': ['H.264 8-bit, HEVC Main and Main 10 to 1080p'], 'HEVC 10-bit to 1080p': ['H.264 8-bit, HEVC Main and Main 10 to 1080p'],
    'HEVC 10-bit 4K': ['HEVC Main 10 4K'], 'H.264 10-bit': ['H.264 High 10'], AV1: ['AV1 1080p, 8 and 10-bit'], VP9: ['VP9 Profile 0'],
    'AAC, AC-3, E-AC-3': ['AAC to 7.1, AC-3, E-AC-3, Atmos bed'], 'DTS and TrueHD': ['DTS', 'TrueHD'], Opus: ['Opus'],
    'Text subtitles (SRT, ASS)': ['SRT, ASS in the file'], 'Image subtitles (PGS, VobSub)': ['PGS in the file', 'VobSub in the file'],
  }
  const seen = (cell) => /verified/i.test(cell)
  for (const [format, windows, linux, fire, android, google] of formatRows) {
    assert.ok(from[format], `${format} is tied to a row of PLAYBACK.md`)
    for (const source of from[format]) {
      const v = verified[source]
      assert.ok(v, `PLAYBACK.md has "${source}"`)
      const [win, stick, pad, phone, emulator, desktop] = v
      if (windows.startsWith('Yes')) assert.ok(seen(win), `${format}, Windows: ${win}`)
      if (linux.startsWith('Yes')) assert.ok(seen(desktop), `${format}, Linux: ${desktop}`)
      if (fire.startsWith('Yes')) assert.ok(seen(stick), `${format}, Fire TV: ${stick}`)
      if (/^(AAC y|Y)es|^To 1080p/.test(google) && !google.startsWith('AAC')) assert.ok(seen(emulator), `${format}, Google TV: ${emulator}`)
      if (android === 'Yes') assert.ok(seen(pad) && seen(phone), `${format}, both Android devices: ${pad}; ${phone}`)
      if (/Yes on the tablet|on the tablet; not tested/.test(android)) assert.ok(seen(pad), `${format}, Pad 7: ${pad}`)
      if (/Yes on the phone/.test(android)) assert.ok(seen(phone), `${format}, Phone 2a: ${phone}`)
    }
  }
})

test('the oldest Android the platform pages name is the one the app is built for', () => {
  const gradle = readFileSync(join(site, '..', 'android', 'app', 'build.gradle.kts'), 'utf8')
  assert.match(gradle, /minSdk = 26\b/, 'Android 8.0 is API 26')
  for (const id of ['android', 'android-tv']) assert.match(platformList(null).find((p) => p.id === id).needs, /Android 8\.0/)
})

test('no other stylesheet reaches into Home: every page shares one, and a navy .stage once covered the whole sky', () => {
  // Home's own class names, read from the markup the site ships, so a name it has again in common with the other pages is
  // found by the rule below and not by a list kept here.
  execFileSync(process.execPath, [join(site, 'scripts', 'make-home.mjs')], { stdio: 'ignore' })
  const markup = read('src', 'generated', 'home.html')
  const own = new Set([...markup.matchAll(/class="([^"]*)"/g)].flatMap((m) => m[1].split(/\s+/)))
  assert.ok(own.has('sofa') && own.has('sky'), 'the markup is Home\u2019s')
  for (const name of ['button', 'skip']) own.delete(name) // meant for both: the buttons and the skip link every page has
  const sheets = readdirSync(join(site, 'src'), { recursive: true }).filter((f) => f.endsWith('.css') && !/home\.css$|story\.css$/.test(f)) // story.css is not loaded
  assert.ok(sheets.length >= 2)
  const found = []
  for (const sheet of sheets) for (const [, selectors] of read('src', sheet).replace(/\/\*[^]*?\*\//g, '').matchAll(/([^{}]+)\{[^{}]*\}/g)) for (const selector of selectors.split(',')) {
    const names = [...selector.matchAll(/\.([a-z][\w-]*)/g)].map((m) => m[1])
    if (names.length && names.every((name) => own.has(name))) found.push(`${sheet}: ${selector.trim()}`)
  }
  assert.deepEqual(found, [])
})

test('the check of the built site knows a tested machine\u2019s name and a private address, and lets the general words by', () => {
  for (const s of ['Seen on a Nothing Phone 2a', 'phone-2a.webp', 'on a Xiaomi Pad 7', 'Yes on the Pad 7', 'Fire TV Stick 4K Plus', 'AFTMA08C15', 'http://192.168.1.20:8096', '10.0.0.5', '172.20.1.1', 'C:\\Users\\someone\\Videos', '/home/someone/films', 'Reflux-QA-Ubuntu-26.04', 'tested in Dev-Ubuntu', 'dev-windows.png']) assert.ok(privateIn(s).length, s)
  for (const s of ['an Android phone and an Android tablet', 'a Fire TV Stick', 'a Windows desktop', 'Ubuntu 26.04', 'version 1.2.10.4', '/home/user/Videos', 'https://github.com/Rifaque/reflux', 'Fire TV Stick 4K', 'a dev build for Windows', 'Ubuntu and Windows developers']) assert.deepEqual(privateIn(s), [], s)
})
