// The redesign's own rules (docs/release/WEBSITE.md): the navigation reaches every page, the exploded view's layers are
// pieces of one capture and stay within budget, and nothing in the source breaks the content security policy.
import test from 'node:test'
import assert from 'node:assert/strict'
import { execFileSync } from 'node:child_process'
import { readFileSync, readdirSync, statSync, existsSync } from 'node:fs'
import { join, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'
import { routes } from '../src/routes.js'
import { TOPICS, FEATURES, topicsOf } from '../src/topics.js'
import { SOURCES } from '../src/sources.js'
import { platformList, playsOn, rows as formatRows, columns as formatColumns } from '../src/platforms.js'
import { PRIMARY, FOOTER, reachable, secondary } from '../src/nav.js'

const site = join(dirname(fileURLToPath(import.meta.url)), '..')
const read = (...p) => readFileSync(join(site, ...p), 'utf8')

test('every page is reached from the bar, its More list or the footer (documentation pages from the documentation rail)', () => {
  const reached = reachable('0.9.0-beta.4')
  const inTopics = new Set(TOPICS.map((t) => t.path))
  const missing = routes.filter((r) => !r.path.startsWith('/docs/') && !inTopics.has(r.path) && !reached.has(r.path)).map((r) => r.path)
  assert.deepEqual(missing, [])
})

test('the bar has four primary links, and no link points at a page that does not exist', () => {
  assert.equal(PRIMARY.length, 4)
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
  assert.ok(existsSync(join(site, 'public', 'showcase', `${m.source}.webp`)))
  for (const l of m.layers) {
    const [a, b, c, d] = l.box
    assert.ok(a >= 0 && b >= 0 && c <= m.width && d <= m.height && c > a && d > b, `${l.id} lies inside the capture`)
    assert.ok(existsSync(join(site, 'public', 'showcase', 'layers', `${l.id}.webp`)), `${l.id} file`)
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
    if (!p.column) { assert.equal(plays, null); continue }
    const i = formatColumns.indexOf(p.column)
    assert.ok(i > 0, `${p.id} has a column in the table`)
    assert.deepEqual(plays.rows, formatRows.map((r) => [r[0], r[i]]))
  }
})

test('no page for a source or a feature the product does not have (Emby, DLNA), and no capture of the three excluded films on a new page', () => {
  assert.ok(!routes.some((r) => /emby|dlna/i.test(r.path)))
  const excluded = /sintel|elephants|bunny|movies-|quickview|player-tv|miniplayer|details-desktop|details-phone|focus-tv|keyboard-tv/
  const used = [...FEATURES.map((f) => f.capture?.name), ...platformList(null).map((p) => p.capture?.name)].filter(Boolean)
  for (const name of used) {
    assert.ok(!excluded.test(name), `${name} shows an excluded film`)
    assert.ok(existsSync(join(site, 'public', 'showcase', `${name}.webp`)), `${name} exists`)
  }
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
