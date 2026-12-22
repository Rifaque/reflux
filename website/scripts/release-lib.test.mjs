// Tests for the release data's rules (node --test; `npm test`). A record that disagrees must fail, and a good one pass.
import { test } from 'node:test'
import assert from 'node:assert/strict'
import { compareVersions, distributionOf, presentChangelog, presentPublished, LINUX_PACKAGES, validatePublished, validateStores } from './release-lib.mjs'
import { STATES, availability, desktopFile, desktopStateOf, installerFile, packageFile, storeState } from '../src/availability.js'
import { stagesFor } from '../src/roadmap.js'

const PKG = 'dev.rsxdevelops.reflux'
const store = (over = {}) => ({ package: PKG, state: 'not listed', url: null, testing: null, ...over })
const stores = (play = {}, amazon = {}) => ({ googlePlay: store(play), amazonAppstore: store(amazon) })
const PLAY = `https://play.google.com/store/apps/details?id=${PKG}`
const AMAZON = 'https://www.amazon.com/dp/B0EXAMPLE'

test('the committed shape (nothing listed) is valid', () => assert.deepEqual(validateStores(stores(), PKG), []))
test('available stores with urls on their own domains are valid', () => {
  assert.deepEqual(validateStores(stores({ state: 'available', url: PLAY }, { state: 'available', url: AMAZON }), PKG), [])
})
test('a store for another package fails', () => assert.match(validateStores(stores({ package: 'com.example' }), PKG)[0], /com\.example/))
test('an unknown state fails', () => assert.match(validateStores(stores({ state: 'beta' }), PKG)[0], /state "beta"/))
test('"not listed" with a url fails', () => assert.match(validateStores(stores({ url: PLAY }), PKG)[0], /null url/))
test('a listed state without a url fails', () => {
  assert.equal(validateStores(stores({ state: 'testing', url: null }), PKG).length, 1)
  assert.equal(validateStores(stores({ state: 'testing', url: 'https://example.com/?id=' + PKG }), PKG).length, 1)
  assert.equal(validateStores(stores({ state: 'available' }), PKG).length, 1)
})
test('a url off the store domain, or not https, fails', () => {
  assert.equal(validateStores(stores({ state: 'available', url: 'https://example.com/?id=' + PKG }), PKG).length, 1)
  assert.equal(validateStores(stores({ state: 'available', url: 'http://play.google.com/?id=' + PKG }), PKG).length, 1)
  assert.equal(validateStores(stores({ state: 'available', url: 'https://play.google.com.evil.example/?id=' + PKG }), PKG).length, 1)
  assert.equal(validateStores(stores({}, { state: 'available', url: 'https://play.google.com/x' }), PKG).length, 1)
})
test('a Play url that does not name the package fails', () => {
  assert.equal(validateStores(stores({ state: 'available', url: 'https://play.google.com/store/apps/details?id=com.other' }), PKG).length, 1)
})
test('a missing store record, an unknown store, and a missing testing field fail', () => {
  assert.equal(validateStores({ googlePlay: store() }, PKG).length, 1)
  assert.equal(validateStores({ ...stores(), huawei: store() }, PKG).length, 1)
  const { testing, ...bare } = store()
  assert.equal(validateStores({ googlePlay: bare, amazonAppstore: store() }, PKG).length, 1)
})
test('a closed test with no public listing is valid only with its tester route', () => {
  const play = { kind: 'closed-test-opt-in', url: 'https://play.google.com/apps/testing/' + PKG, instructions: '/testing' }
  const amazon = { kind: 'live-app-testing', instructions: '/testing' }
  assert.deepEqual(validateStores(stores({ state: 'testing', url: null, testing: play }, { state: 'testing', url: null, testing: amazon }), PKG), [])
  assert.match(validateStores(stores({ state: 'testing', url: null, testing: null }), PKG)[0], /tester route/)
})
test('testing routes: valid kinds pass, bad ones fail', () => {
  const ok = { kind: 'closed-test-opt-in', url: 'https://play.google.com/apps/testing/' + PKG, instructions: '/testing' }
  assert.deepEqual(validateStores(stores({ state: 'testing', url: PLAY, testing: ok }), PKG), [])
  assert.equal(validateStores(stores({ testing: { kind: 'telegram' } }), PKG).length, 1)
  assert.equal(validateStores(stores({ testing: { ...ok, url: 'https://example.com/join' } }), PKG).length, 1)
  assert.equal(validateStores(stores({ testing: { ...ok, instructions: 'https://example.com' } }), PKG).length, 1)
  assert.equal(validateStores(stores({ state: 'available', url: PLAY, testing: { ...ok, url: PLAY } }), PKG).length, 1)
})

const sha = (c) => c.repeat(64)
const record = (version = '1.0.0', over = {}) => ({
  version, tag: 'v' + version, repository: 'https://github.com/Rifaque/reflux', commit: 'a'.repeat(40), builtAt: '2027-01-01T00:00:00Z',
  artifacts: [
    { name: `reflux-${version}-android.apk`, platform: 'android', kind: 'apk', size: 10, sha256: sha('1'), distribution: 'store' },
    { name: `reflux-${version}-android.aab`, platform: 'android', kind: 'aab', size: 10, sha256: sha('2') },
    { name: `reflux-${version}-windows-x64.zip`, platform: 'windows', kind: 'zip', size: 1048576 * 90, sha256: sha('3'), distribution: 'github-release' },
    { name: `reflux-${version}-linux-x64.tar.gz`, platform: 'linux', kind: 'tar.gz', size: 1048576 * 80, sha256: sha('4') },
    { name: `reflux-${version}-libmpv-source.tar.xz`, platform: 'source', kind: 'source', size: 5, sha256: sha('5') },
  ],
  ...over,
})
const entry = (r) => ({ file: `${r.version}.json`, record: r })
const ctx = { version: '1.0.0', changelogVersions: ['Unreleased', '1.0.0'] }
const check = (r, c = ctx) => validatePublished([entry(r)], c)

test('no records is valid (the repository today)', () => assert.deepEqual(validatePublished([], ctx), []))
test('a good record is valid', () => assert.deepEqual(check(record()), []))
test('a record whose tag is not v + version fails (stale)', () => assert.match(check(record('1.0.0', { tag: 'v0.9.0' }))[0], /tag/))
test('a record whose file is named for another version fails', () => {
  assert.match(validatePublished([{ file: '0.9.0.json', record: record() }], ctx)[0], /must be 1\.0\.0\.json/)
})
test('a record naming artifacts of another version fails', () => {
  const r = record(); r.artifacts[2].name = 'reflux-0.9.0-windows-x64.zip'
  assert.match(check(r)[0], /not named reflux-1\.0\.0-/)
})
test('a record newer than the version in development fails', () => assert.match(check(record(), { ...ctx, version: '0.9.0' })[0], /newer than/))
test('a record without release notes in the changelog fails', () => assert.match(check(record(), { ...ctx, changelogVersions: ['Unreleased'] })[0], /CHANGELOG/))
test('a record without a commit, a checksum, or a repository fails', () => {
  assert.match(check(record('1.0.0', { commit: 'abc1234' }))[0], /commit/)
  const r = record(); r.artifacts[2].sha256 = 'x'
  assert.match(check(r)[0], /SHA-256/)
  assert.match(check(record('1.0.0', { repository: 'https://example.com/x' }))[0], /repository/)
})
test('an Android package marked as a GitHub distribution fails', () => {
  const r = record(); r.artifacts[0].distribution = 'github-release'
  assert.match(check(r)[0], /never distributed from GitHub/)
})
test('an unknown distribution fails', () => {
  const r = record(); r.artifacts[2].distribution = 'cdn'
  assert.match(check(r)[0], /distribution "cdn"/)
})
test('two records where the newer build is the lower version fail', () => {
  const a = record('1.0.0', { builtAt: '2027-01-01T00:00:00Z' }), b = record('0.9.0', { builtAt: '2027-02-01T00:00:00Z' })
  assert.match(validatePublished([entry(a), entry(b)], { version: '1.0.0', changelogVersions: ['1.0.0', '0.9.0'] })[0], /highest version/)
})
test('versions order alpha < beta < rc < release', () => {
  assert.ok(compareVersions('1.0.0-alpha.2', '1.0.0-beta.1') < 0)
  assert.ok(compareVersions('1.0.0-rc.1', '1.0.0') < 0)
  assert.ok(compareVersions('0.10.0', '0.9.0') > 0)
})
test('a missing distribution means a store for Android and GitHub for the rest', () => {
  assert.equal(distributionOf({ platform: 'android' }), 'store')
  assert.equal(distributionOf({ platform: 'windows' }), 'github-release')
  assert.equal(distributionOf({ platform: 'source' }), 'github-release')
})

test('presented records give GitHub artifacts an address and store ones none', () => {
  const [m] = presentPublished([entry(record())])
  const urls = Object.fromEntries(m.artifacts.map((a) => [a.kind, a.url]))
  assert.equal(urls.apk, undefined)
  assert.equal(urls.aab, undefined)
  assert.equal(urls.zip, 'https://github.com/Rifaque/reflux/releases/download/v1.0.0/reflux-1.0.0-windows-x64.zip')
  assert.ok(urls['tar.gz'] && urls.source)
  assert.equal(m.checksumsUrl, 'https://github.com/Rifaque/reflux/releases/download/v1.0.0/SHA256SUMS')
})

test('availability: nothing published, nothing listed', () => {
  const rows = availability({ stores: stores(), latest: null })
  assert.equal(rows.length, 5)
  assert.ok(rows.every((r) => r.state === 'not listed' && !r.url))
  assert.equal(rows[3].note, 'No public build yet')
})
test('availability: stores come from stores.json, desktop from the record', () => {
  const [latest] = presentPublished([entry(record())])
  const rows = availability({ stores: stores({ state: 'testing', url: PLAY }, { state: 'available', url: AMAZON }), latest })
  assert.deepEqual(rows.map((r) => r.state), ['testing', 'testing', 'available', 'available', 'available'])
  assert.equal(rows[0].url, null) // a testing listing is not a public link
  assert.equal(rows[2].url, AMAZON)
  assert.match(rows[3].url, /windows-x64\.zip$/)
  assert.match(rows[4].url, /linux-x64\.tar\.gz$/)
})
test('availability: a desktop platform missing from the record is not claimed', () => {
  const r = record(); r.artifacts = r.artifacts.filter((a) => a.platform !== 'linux')
  const [latest] = presentPublished([entry(r)])
  const rows = availability({ stores: stores(), latest })
  assert.equal(rows[4].state, 'not listed')
  assert.equal(rows[4].note, 'Not in Reflux 1.0.0')
})

// The site's "is this version out" (src/released.js), from publication records only.
test('a version counts as released only once it or a newer one is published', async () => {
  const { releasedIn } = await import('./release-lib.mjs')
  const beta1 = [{ version: '0.9.0-beta.1' }]
  assert.equal(releasedIn(beta1, '0.9.0-beta.2'), false)
  assert.equal(releasedIn(beta1, '0.9.0-beta.1'), true)
  assert.equal(releasedIn([{ version: '1.0.0' }], '0.9.0-beta.2'), true)
  assert.equal(releasedIn([], '0.9.0-beta.2'), false)
})

// The Windows installer (from Beta 3): presented when the record has one, beside the zip, and only then.
const setup = (version = '1.0.0', over = {}) => ({ name: `reflux-${version}-windows-x64-setup.exe`, platform: 'windows', arch: 'x64', kind: 'setup', size: 1048576 * 70, sha256: sha('6'), distribution: 'github-release', ...over })
const withSetup = (over = {}) => { const r = record(); r.artifacts.push(setup('1.0.0', over)); return r }

test('a record with a Windows installer is valid, and the installer gets its GitHub address', () => {
  assert.deepEqual(check(withSetup()), [])
  const [m] = presentPublished([entry(withSetup())])
  assert.equal(installerFile(m).url, 'https://github.com/Rifaque/reflux/releases/download/v1.0.0/reflux-1.0.0-windows-x64-setup.exe')
  assert.match(desktopFile(m, 'windows').name, /windows-x64\.zip$/) // the zip is still offered beside it
})
test('a record without an installer presents none', () => {
  const [m] = presentPublished([entry(record())])
  assert.equal(installerFile(m), null)
  assert.equal(installerFile(null), null)
})
test('an installer of another name, kind, platform, or distribution fails', () => {
  assert.match(check(withSetup({ name: 'reflux-1.0.0-setup.exe' }))[0], /must be named reflux-1\.0\.0-windows-x64-setup\.exe/)
  assert.match(check(withSetup({ kind: 'exe' }))[0], /kind "setup"/)
  assert.match(check(withSetup({ platform: 'linux' }))[0], /for Windows/)
  assert.match(check(withSetup({ distribution: 'store' }))[0], /GitHub only/)
})
test('an installer without the zip, or two installers, fail', () => {
  const alone = withSetup(); alone.artifacts = alone.artifacts.filter((a) => a.kind !== 'zip')
  assert.match(check(alone)[0], /without the Windows zip/)
  const two = withSetup(); two.artifacts.push(setup())
  assert.match(check(two)[0], /more than one Windows installer/)
})
test('availability: Windows points at the installer when there is one, the zip otherwise', () => {
  const [a] = presentPublished([entry(withSetup())]), [b] = presentPublished([entry(record())])
  assert.match(availability({ stores: stores(), latest: a })[3].url, /-windows-x64-setup\.exe$/)
  assert.match(availability({ stores: stores(), latest: b })[3].url, /-windows-x64\.zip$/)
})

const deb = (version = '1.0.0', over = {}) => ({ name: `reflux-${version}-linux-amd64.deb`, platform: 'linux', arch: 'x64', kind: 'deb', size: 1048576 * 80, sha256: sha('7'), distribution: 'github-release', ...over })
const withDeb = (over = {}) => { const r = record(); r.artifacts.push(deb('1.0.0', over)); return r }
test('the Ubuntu package is checked: its name, kind, platform and place, beside the tar.gz', () => {
  assert.deepEqual(check(withDeb()), [])
  assert.match(check(withDeb({ name: 'reflux-1.0.0-ubuntu.deb' }))[0], /must be named reflux-1\.0\.0-linux-amd64\.deb/)
  assert.match(check(withDeb({ kind: 'package' }))[0], /kind "deb"/)
  assert.match(check(withDeb({ distribution: 'store' })).join(' '), /GitHub only/)
  const alone = withDeb(); alone.artifacts = alone.artifacts.filter((a) => a.kind !== 'tar.gz')
  assert.match(check(alone).join(' '), /without the Linux archive/)
})
test('the Ubuntu package is found when the record has one, and not otherwise', () => {
  const [a] = presentPublished([entry(withDeb())]), [b] = presentPublished([entry(record())])
  assert.match(packageFile(a).url, /\/reflux-1\.0\.0-linux-amd64\.deb$/)
  assert.equal(packageFile(b), null)
})

// What the site says about a version waits for its record.
test('release notes newer than the newest published build are not shown', () => {
  const notes = ['Unreleased', '0.9.0-beta.3', '0.9.0-beta.2', '0.9.0-beta.1'].map((version) => ({ version }))
  assert.deepEqual(presentChangelog(notes, [{ version: '0.9.0-beta.2' }]).map((c) => c.version), ['0.9.0-beta.2', '0.9.0-beta.1'])
  assert.deepEqual(presentChangelog(notes, [{ version: '0.9.0-beta.3' }]).map((c) => c.version), ['0.9.0-beta.3', '0.9.0-beta.2', '0.9.0-beta.1'])
  assert.deepEqual(presentChangelog(notes, []), notes)
})
test('a roadmap stage waits for its record, and the one before it is then released', () => {
  const before = stagesFor([{ version: '0.9.0-beta.2' }]), after = stagesFor([{ version: '0.9.0-beta.3' }, { version: '0.9.0-beta.2' }])
  assert.ok(!before.some((s) => s.id === 'beta-3'))
  assert.equal(before.find((s) => s.id === 'beta-2').status, 'current')
  assert.equal(after.find((s) => s.id === 'beta-3').status, 'current')
  assert.equal(after.find((s) => s.id === 'beta-2').status, 'done')
  const beta4 = stagesFor([{ version: '0.9.0-beta.4' }, { version: '0.9.0-beta.3' }, { version: '0.9.0-beta.2' }])
  assert.equal(after.find((s) => s.id === 'beta-4').status, 'planned', 'Beta 4 is a plan until its record exists')
  assert.equal(beta4.find((s) => s.id === 'beta-4').status, 'current')
  assert.equal(beta4.find((s) => s.id === 'beta-3').status, 'done')
  for (const stages of [before, after, beta4]) assert.equal(stages.filter((s) => s.status === 'current').length, 1)
})
test('the public roadmap shows no issue IDs, nothing ahead released, and the stages in order', () => {
  const stages = stagesFor([{ version: '0.9.0-beta.3' }, { version: '0.9.0-beta.2' }])
  const text = stages.flatMap((s) => [s.version, s.theme, s.summary, s.summaryDone ?? '', ...s.items]).join('\n')
  assert.doesNotMatch(text, /\b(?:B2?|F|OD|CACHY)-P?\d+\b/, 'an internal issue or decision ID')
  const ahead = stages.slice(stages.findIndex((s) => s.id === 'beta-4'))
  assert.deepEqual(ahead.map((s) => s.id), ['beta-4', 'rc-1', 'v1-0', 'v2-0'])
  for (const s of ahead) assert.ok(!['done', 'current'].includes(s.status), s.id)
  for (const s of stages) assert.ok(s.items.length >= 3 && s.items.length <= 5, `${s.id}: three to five items`)
  const status = Object.fromEntries(stages.map((s) => [s.id, s.status]))
  assert.deepEqual([status['beta-4'], status['rc-1'], status['v1-0'], status['v2-0']], ['planned', 'planned', 'committed', 'exploring'])
  assert.doesNotMatch(text, /\b1\.[1-5]\b/, 'the releases 1.0 absorbed are not stages')
  assert.doesNotMatch(text, /mini-player on (?:the )?TV|TV mini-player/i, 'the TV mini-player has no release')
})

test('every Linux package has one kind and one name, comes beside the archive, and is offered only from a record', () => {
  for (const [kind, spec] of Object.entries(LINUX_PACKAGES)) {
    const file = { name: spec.file('1.0.0'), platform: 'linux', arch: 'x64', kind, size: 1, sha256: sha('5'), distribution: 'github-release' }
    const good = record(); good.artifacts.push(file)
    assert.deepEqual(check(good), [], kind)
    const [m] = presentPublished([entry(good)])
    assert.equal(packageFile(m, kind).name, file.name)
    assert.equal(packageFile(presentPublished([entry(record())])[0], kind), null)
    const named = record(); named.artifacts.push({ ...file, name: `reflux-1.0.0-other-${file.name.split('.').slice(-1)}` })
    assert.ok(check(named).some((p) => p.includes('must be')), `${kind} under another name`)
    const alone = record(); alone.artifacts = alone.artifacts.filter((a) => a.kind !== 'tar.gz'); alone.artifacts.push(file)
    assert.ok(check(alone).some((p) => p.includes('without the Linux archive')), `${kind} alone`)
  }
})

test('a platform state is one of the five words', () => {
  const [beta] = presentPublished([entry(record('0.9.0-beta.4'))])
  assert.equal(desktopStateOf(beta, 'windows'), 'Beta testing')
  assert.equal(desktopStateOf(presentPublished([entry(record())])[0], 'windows'), 'Available')
  assert.equal(desktopStateOf(null, 'windows'), 'In progress')
  assert.equal(storeState({ state: 'testing' }), 'Beta testing')
  assert.equal(storeState({ state: 'available' }), 'Available')
  assert.equal(storeState({ state: 'not listed' }), 'In progress')
  assert.deepEqual(Object.values(STATES), ['Available', 'Beta testing', 'In progress', 'Planned', 'Unsupported'])
})
