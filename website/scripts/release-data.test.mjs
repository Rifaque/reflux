// The build step end to end, over temporary publication records (RELEASE_PUBLISHED_DIR, RELEASE_DATA_OUT): a good record
// is presented, and a stale one stops the build. Nothing is written under release/published/.
import { fill } from './install-scripts.mjs'
import { test } from 'node:test'
import assert from 'node:assert/strict'
import { spawnSync } from 'node:child_process'
import { mkdtempSync, writeFileSync, readFileSync, mkdirSync, existsSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const here = dirname(fileURLToPath(import.meta.url))
const root = join(here, '..', '..')
// The newest released section of the changelog: a version the changelog has notes for and that is not ahead of the repository.
const released = /^## (\d+\.\d+\.\d+(?:-(?:alpha|beta|rc)\.\d+)?) — /m.exec(readFileSync(join(root, 'CHANGELOG.md'), 'utf8'))[1]

const record = (version, over = {}) => ({
  schema: 1, version, tag: 'v' + version, repository: 'https://github.com/Rifaque/reflux', commit: 'b'.repeat(40), builtAt: '2027-01-01T00:00:00Z',
  artifacts: [
    { name: `reflux-${version}-android.apk`, platform: 'android', kind: 'apk', size: 10, sha256: '1'.repeat(64), distribution: 'store' },
    { name: `reflux-${version}-windows-x64.zip`, platform: 'windows', kind: 'zip', size: 94371840, sha256: '3'.repeat(64), distribution: 'github-release' },
  ],
  ...over,
})
const run = (records, { feed = null, advisories = {} } = {}) => {
  const dir = mkdtempSync(join(tmpdir(), 'reflux-published-'))
  for (const [file, r] of Object.entries(records)) writeFileSync(join(dir, file), JSON.stringify(r))
  const out = join(dir, 'out', 'release.json')
  // An update feed, when given, in a folder of its own; and the advisories, which may withdraw a version.
  const feedDir = join(dir, 'feed')
  const advisoriesDir = join(dir, 'advisories')
  mkdirSync(feedDir)
  mkdirSync(advisoriesDir)
  if (feed) for (const [name, text] of Object.entries(feed)) writeFileSync(join(feedDir, name), text)
  for (const [version, a] of Object.entries(advisories)) writeFileSync(join(advisoriesDir, `${version}.json`), JSON.stringify({ version, ...a }))
  const env = { ...process.env, RELEASE_PUBLISHED_DIR: dir, RELEASE_DATA_OUT: out, RELEASE_FEED_DIR: feedDir, RELEASE_FEED_OUT: join(dir, 'served'), RELEASE_SCRIPTS_OUT: join(dir, 'scripts'), RELEASE_ADVISORIES_DIR: advisoriesDir }
  const result = spawnSync(process.execPath, [join(here, 'release-data.mjs')], { env, encoding: 'utf8' })
  return { ...result, served: join(dir, 'served'), scripts: join(dir, 'scripts'), data: result.status === 0 ? JSON.parse(readFileSync(out, 'utf8')) : null }
}

// A feed as release_feed.py writes it: canonical JSON (sorted keys, no space), naming the record's desktop file.
const feedOf = (version, sha256 = '3'.repeat(64)) => {
  const canonical = (v) => Array.isArray(v) ? `[${v.map(canonical).join(',')}]`
    : v && typeof v === 'object' ? `{${Object.keys(v).sort().map((k) => `${JSON.stringify(k)}:${canonical(v[k])}`).join(',')}}` : JSON.stringify(v)
  const file = { arch: 'x64', kind: 'zip', name: `reflux-${version}-windows-x64.zip`, platform: 'windows', sha256, size: 94371840, url: 'https://example.invalid/x' }
  return canonical({ generatedAt: '2027-01-02T00:00:00Z', releases: [{ channel: 'beta', files: [file], notes: '', notesUrl: 'https://example.invalid', publishedAt: '2027-01-01T00:00:00Z', urgency: 'normal', version }], schema: 1, validUntil: '2027-05-01T00:00:00Z' })
}

test('without an update feed none is served', () => {
  const r = run({ [`${released}.json`]: record(released) })
  assert.equal(r.status, 0, r.stderr)
  assert.equal(existsSync(join(r.served, 'releases.json')), false)
  assert.equal(r.data.feed, false, 'and no page may say that Reflux can update itself')
})
test('a feed that agrees with the records is served with its signature, byte for byte (AC-UPD-01-2)', () => {
  const text = feedOf(released)
  const r = run({ [`${released}.json`]: record(released) }, { feed: { 'releases.json': text, 'releases.json.sig': 'ed25519 00000000 AAAA\n' } })
  assert.equal(r.status, 0, r.stderr)
  assert.equal(readFileSync(join(r.served, 'releases.json'), 'utf8'), text)
  assert.ok(existsSync(join(r.served, 'releases.json.sig')))
  assert.equal(r.data.feed, true)
})
test('a feed naming a version without a published record stops the build (AC-UPD-01-2)', () => {
  const r = run({ [`${released}.json`]: record(released) }, { feed: { 'releases.json': feedOf('9.9.9'), 'releases.json.sig': 'x' } })
  assert.notEqual(r.status, 0)
  assert.match(r.stderr, /9\.9\.9 has no published record/)
})
test('a feed whose file differs from the record, or that still offers a withdrawn version, stops the build', () => {
  const changed = run({ [`${released}.json`]: record(released) }, { feed: { 'releases.json': feedOf(released, '4'.repeat(64)), 'releases.json.sig': 'x' } })
  assert.notEqual(changed.status, 0)
  assert.match(changed.stderr, /is not as the record has it/)
  const withdrawn = run({ [`${released}.json`]: record(released) }, {
    feed: { 'releases.json': feedOf(released), 'releases.json.sig': 'x' },
    advisories: { [released]: { withdrawn: { at: '2027-01-03T00:00:00Z', reason: 'Library pages did not open' } } },
  })
  assert.notEqual(withdrawn.status, 0)
  assert.match(withdrawn.stderr, /was withdrawn and is still offered/)
})
test('a feed without its signature stops the build', () => {
  const r = run({ [`${released}.json`]: record(released) }, { feed: { 'releases.json': feedOf(released) } })
  assert.notEqual(r.status, 0)
  assert.match(r.stderr, /no releases.json.sig/)
})

test('a good fixture record becomes the latest release, with no address for the Android package', () => {
  const r = run({ [`${released}.json`]: record(released) })
  assert.equal(r.status, 0, r.stderr)
  assert.equal(r.data.latest.version, released)
  const apk = r.data.latest.artifacts.find((a) => a.kind === 'apk')
  assert.equal(apk.url, undefined)
  assert.match(r.data.latest.artifacts.find((a) => a.kind === 'zip').url, /\/releases\/download\/v.+\/reflux-.+-windows-x64\.zip$/)
})
test('a record whose tag disagrees with its version stops the build', () => {
  const r = run({ [`${released}.json`]: record(released, { tag: 'v0.0.1' }) })
  assert.notEqual(r.status, 0)
  assert.match(r.stderr, /tag/)
})
test('a record naming another version in its artifacts stops the build', () => {
  const stale = record(released)
  stale.artifacts[1].name = 'reflux-0.0.1-windows-x64.zip'
  const r = run({ [`${released}.json`]: stale })
  assert.notEqual(r.status, 0)
  assert.match(r.stderr, /not named reflux-/)
})
test('a record newer than the repository stops the build', () => {
  const r = run({ '99.0.0.json': record('99.0.0') })
  assert.notEqual(r.status, 0)
  assert.match(r.stderr, /newer than the version in development/)
})

test('changelog groups ("### Title") are kept with their items, and every item stays in the flat list too', () => {
  const r = run({})
  assert.equal(r.status, 0, r.stderr)
  // Before a promotion the newest section is Unreleased; at and after it, the version's own.
  const unreleased = r.data.changelog.find((c) => c.version === 'Unreleased') ?? r.data.changelog[0]
  if (!unreleased.groups.length) return
  assert.deepEqual(unreleased.groups.flatMap((g) => g.items), unreleased.items, 'a grouped section has no item outside its groups')
  for (const group of unreleased.groups) assert.ok(group.title && group.items.length, `group ${group.title} has items`)
})

test('a record with a Windows installer is presented with it, and its notes are the newest shown', () => {
  const name = `reflux-${released}-windows-x64-setup.exe`
  const good = record(released)
  good.artifacts.push({ name, platform: 'windows', kind: 'setup', size: 73400320, sha256: '4'.repeat(64), distribution: 'github-release' })
  const r = run({ [`${released}.json`]: good })
  assert.equal(r.status, 0, r.stderr)
  assert.ok(r.data.latest.artifacts.find((a) => a.kind === 'setup').url.endsWith('/' + name))
  assert.equal(r.data.changelog[0].version, released)
})

// The install commands (docs/release/WEBSITE.md, "The install commands"): there from Reflux Setup for Linux on, with this release's files and sums.
const withSetups = () => {
  const r = record(released)
  const file = (name, platform, kind, sum) => ({ name: `reflux-${released}-${name}`, platform, kind, arch: 'x64', size: 104857600, sha256: sum.repeat(64), distribution: 'github-release' })
  r.artifacts.push(file('windows-x64-setup.exe', 'windows', 'setup', '5'), file('linux-x64.tar.gz', 'linux', 'tar.gz', '6'), file('linux-x64-setup.AppImage', 'linux', 'setup', '7'))
  return r
}
test('the install scripts carry the published version, addresses, sizes and sums', () => {
  const r = run({ [`${released}.json`]: withSetups() })
  assert.equal(r.status, 0, r.stderr)
  for (const [name, file, sum] of [['install.sh', 'linux-x64-setup.AppImage', '7'], ['install.ps1', 'windows-x64-setup.exe', '5']]) {
    const script = readFileSync(join(r.scripts, name), 'utf8')
    for (const value of [released, `reflux-${released}-${file}`, `https://github.com/Rifaque/reflux/releases/download/v${released}/reflux-${released}-${file}`, '104857600', sum.repeat(64)]) assert.ok(script.includes(`'${value}'`), `${name}: ${value}`)
    assert.doesNotMatch(script, /@[A-Z0-9_]+@/)
    // Read by shells of every age and locale: plain letters, and Unix line ends, without which sh stops at the first line.
    assert.match(script, /^[\n\x20-\x7e]*$/)
    assert.doesNotMatch(script, /\bhttp:/, 'HTTPS only')
  }
})
test('a release without Reflux Setup for Linux has no install scripts, and one an earlier build wrote is taken away', () => {
  const r = run({ [`${released}.json`]: record(released) })
  assert.equal(r.status, 0, r.stderr)
  assert.equal(existsSync(join(r.scripts, 'install.sh')), false)
  assert.equal(existsSync(join(r.scripts, 'install.ps1')), false)
})
test('an install script takes no value of another shape', () => {
  assert.equal(fill("a='@VERSION@'", { VERSION: '1.0.0' }), "a='1.0.0'")
  for (const [name, value] of [['VERSION', "1.0.0'; rm"], ['LINUX_URL', 'https://example.com/x'], ['LINUX_SHA256', 'abc'], ['LINUX_NAME', undefined]]) assert.throws(() => fill(`@${name}@`, { [name]: value }), /cannot be/)
})
test('the Windows script asks Windows for the Reflux this repository builds', () => {
  const build = readFileSync(join(here, '..', '..', 'desktop', 'app', 'build.gradle.kts'), 'utf8')
  const id = /windowsIdentity = "([0-9a-f-]+)"/.exec(build)[1].toUpperCase()
  assert.ok(readFileSync(join(here, '..', '..', 'tools', 'install', 'install.ps1'), 'utf8').includes(`{${id}}_is1`))
})
