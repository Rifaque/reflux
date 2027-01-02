// The release data's rules as pure functions (docs/release/WEBSITE.md, "Release data"): what a store record and a publication
// record must say before the site may present them. release-data.mjs applies them and fails the build on a violation;
// release-lib.test.mjs holds them to it. Nothing here reads a file.

export const REPOSITORY = 'https://github.com/Rifaque/reflux'
export const STORE_STATES = ['not listed', 'testing', 'available']
export const TESTING_KINDS = ['closed-test-opt-in', 'live-app-testing']
/** Each store the site knows, and the domain its address must be on. */
export const STORES = { googlePlay: 'play.google.com', amazonAppstore: 'amazon.com' }
export const DISTRIBUTIONS = ['github-release', 'store']

const onDomain = (url, domain) => {
  try {
    const u = new URL(url)
    return u.protocol === 'https:' && (u.hostname === domain || u.hostname.endsWith('.' + domain))
  } catch { return false }
}

/** Problems with release/stores.json, as sentences; empty when it is sound. */
export function validateStores(stores, androidPackage) {
  const problems = []
  if (!stores || typeof stores !== 'object') return ['release/stores.json is not an object']
  for (const key of Object.keys(STORES)) if (!(key in stores)) problems.push(`stores.json: no ${key} record`)
  for (const [key, listing] of Object.entries(stores)) {
    const at = `stores.json: ${key}`
    const domain = STORES[key]
    if (!domain) { problems.push(`${at} is not a store the site knows (${Object.keys(STORES).join(', ')})`); continue }
    if (listing.package !== androidPackage) problems.push(`${at} is for ${listing.package}, the app is ${androidPackage}`)
    if (!STORE_STATES.includes(listing.state)) { problems.push(`${at}: state "${listing.state}" is not one of ${STORE_STATES.join(', ')}`); continue }
    if (listing.state === 'not listed') {
      if (listing.url !== null) problems.push(`${at}: "not listed" must have a null url`)
    } else if (listing.state === 'testing' && listing.url === null) {
      // A closed or invite-only test has no public listing to link; it is reached by its tester route alone.
      if (!listing.testing) problems.push(`${at}: "testing" with no public listing needs a tester route`)
    } else if (typeof listing.url !== 'string' || !onDomain(listing.url, domain)) {
      problems.push(`${at}: state "${listing.state}" needs an https url on ${domain}`)
    } else if (key === 'googlePlay' && !listing.url.includes(androidPackage)) {
      problems.push(`${at}: the Google Play url does not name ${androidPackage}`)
    }
    if (!('testing' in listing)) problems.push(`${at}: no "testing" field (null when there is no public tester route)`)
    else if (listing.testing !== null) {
      const t = listing.testing
      if (typeof t !== 'object' || !TESTING_KINDS.includes(t.kind)) problems.push(`${at}: testing.kind must be one of ${TESTING_KINDS.join(', ')}`)
      else {
        if (t.url !== undefined && !onDomain(t.url, domain)) problems.push(`${at}: testing.url must be https on ${domain}`)
        if (t.instructions !== undefined && !/^\/[a-z0-9/-]*$/.test(t.instructions)) problems.push(`${at}: testing.instructions must be a path on the site`)
        if (t.url !== undefined && t.url === listing.url) problems.push(`${at}: a tester route is not the public listing`)
      }
    }
  }
  return problems
}

const semver = /^(\d+)\.(\d+)\.(\d+)(?:-(alpha|beta|rc)\.(\d+))?$/
const rank = { alpha: 0, beta: 1, rc: 2 }
/** Orders two versions (alpha < beta < rc < the release); negative when a is older. */
export function compareVersions(a, b) {
  const x = semver.exec(a), y = semver.exec(b)
  if (!x || !y) throw new Error(`not a version: ${!x ? a : b}`)
  for (let i = 1; i <= 3; i++) if (x[i] !== y[i]) return Number(x[i]) - Number(y[i])
  const px = x[4] === undefined ? 3 : rank[x[4]], py = y[4] === undefined ? 3 : rank[y[4]]
  return px !== py ? px - py : Number(x[5] ?? 0) - Number(y[5] ?? 0)
}

/** Which build of its version a record is: 1, or the further ones (docs/release/VERSIONING.md, "A second build"). */
export const revisionOf = (record) => record.revision ?? 1
/** What a record's tag and file are called: the version, and -r2 onward for a further build of it. */
export const releaseName = (record) => revisionOf(record) === 1 ? record.version : `${record.version}-r${record.revision}`

/** Where an artifact is distributed: its record's word, or, for records that predate the field, Android is a store's. */
export const distributionOf = (a) => a.distribution ?? (a.platform === 'android' ? 'store' : 'github-release')

/** The Windows installer's name in a release that has one (from Beta 3; docs/release/WEBSITE.md, "Release data"). */
export const installerName = (version) => `reflux-${version}-windows-x64-setup.exe`

/** Reflux Setup for Linux's name in a release that has one (from Beta 5): of the installer's kind, and an AppImage. */
export const linuxSetupName = (version) => `reflux-${version}-linux-x64-setup.AppImage`

/** The Ubuntu package's name in a release that has one (from RC 1). */
export const debName = (version) => `reflux-${version}-linux-amd64.deb`

/**
 * The Linux packages a record may carry beside the tar.gz (docs/release/LINUX-PACKAGES.md): each one kind, one file name.
 * `called` opens the message about one that does not follow them.
 */
export const LINUX_PACKAGES = {
  deb: { ext: /\.deb$/i, file: debName, a: 'a Debian package', called: 'the Ubuntu package' },
  rpm: { ext: /\.rpm$/i, file: (v) => `reflux-${v}-linux-x86_64.rpm`, a: 'an RPM package', called: 'the RPM package' },
  pacman: { ext: /\.pkg\.tar\.zst$/i, file: (v) => `reflux-${v}-linux-x86_64.pkg.tar.zst`, a: 'an Arch package', called: 'the Arch package' },
  appimage: { ext: /\.appimage$/i, file: (v) => `reflux-${v}-linux-x86_64.AppImage`, a: 'an AppImage', called: 'the AppImage' },
  flatpak: { ext: /\.flatpak$/i, file: (v) => `reflux-${v}-linux-x86_64.flatpak`, a: 'a Flatpak bundle', called: 'the Flatpak bundle' },
}

/**
 * Problems with the publication records ({ file, record } each), against the version in development and the changelog's
 * version headings. The stale-record check: the site presents the newest record, and it must be a record that agrees
 * with itself, with its file name, its tag, and its artifacts' names.
 */
export function validatePublished(entries, { version, changelogVersions = [] }) {
  const problems = []
  const seen = new Set()
  for (const { file, record: m } of entries) {
    const at = `release/published/${file}`
    if (!semver.test(m.version ?? '')) { problems.push(`${at}: version "${m.version}" is malformed`); continue }
    if (!Number.isInteger(revisionOf(m)) || revisionOf(m) < 1 || revisionOf(m) > 9) { problems.push(`${at}: revision "${m.revision}" is not 1 to 9`); continue }
    const name = releaseName(m)
    if (file !== `${name}.json`) problems.push(`${at}: names version ${name}, so the file must be ${name}.json`)
    if (seen.has(name)) problems.push(`${at}: version ${name} is published twice`)
    seen.add(name)
    if (revisionOf(m) > 1 && !entries.some((e) => e.record.version === m.version && revisionOf(e.record) === revisionOf(m) - 1)) problems.push(`${at}: the build before it has no record`)
    if (m.tag !== 'v' + name) problems.push(`${at}: tag "${m.tag}" is not v${name}`)
    if (m.repository !== REPOSITORY) problems.push(`${at}: repository "${m.repository}" is not ${REPOSITORY}`)
    if (!/^[0-9a-f]{40}$/.test(m.commit ?? '')) problems.push(`${at}: names no full commit`)
    if (!Array.isArray(m.artifacts) || !m.artifacts.length) { problems.push(`${at}: no artifacts`); continue }
    if (compareVersions(m.version, version) > 0) problems.push(`${at}: ${m.version} is newer than the version in development (${version})`)
    if (!changelogVersions.includes(m.version)) problems.push(`${at}: CHANGELOG.md has no "## ${m.version}" section for the release notes`)
    for (const a of m.artifacts) {
      const what = `${at}: ${a.name}`
      if (!/^[0-9a-f]{64}$/.test(a.sha256 ?? '')) problems.push(`${what} has no SHA-256`)
      if (!Number.isInteger(a.size) || a.size <= 0) problems.push(`${what} has no size`)
      if (!a.name?.startsWith(`reflux-${m.version}-`)) problems.push(`${what} is not named reflux-${m.version}-...`)
      const d = distributionOf(a)
      if (!DISTRIBUTIONS.includes(d)) problems.push(`${what}: distribution "${d}" is not one of ${DISTRIBUTIONS.join(', ')}`)
      if (/^(apk|aab)$/.test(a.kind) && d !== 'store') problems.push(`${what}: an Android package is never distributed from GitHub`)
      // Reflux Setup for Linux: one name, one kind, one place, as the Windows installer.
      if (/-setup\.appimage$/i.test(a.name ?? '') || (a.kind === 'setup' && a.platform === 'linux' && !/\.exe$/i.test(a.name ?? ''))) {
        if (a.kind !== 'setup' || a.platform !== 'linux') problems.push(`${what}: Reflux Setup for Linux must be of kind "setup", for Linux`)
        if (a.name !== linuxSetupName(m.version)) problems.push(`${what}: Reflux Setup for Linux must be named ${linuxSetupName(m.version)}`)
        if (d !== 'github-release') problems.push(`${what}: Reflux Setup is distributed from GitHub only`)
        continue
      }
      // The Windows installer: one name, one kind, one place. An .exe under any other kind or name is a mistake, not a download.
      if (a.kind === 'setup' || /\.exe$/i.test(a.name ?? '')) {
        if (a.kind !== 'setup') problems.push(`${what}: an installer must be of kind "setup"`)
        if (a.name !== installerName(m.version)) problems.push(`${what}: the Windows installer must be named ${installerName(m.version)}`)
        if (a.platform !== 'windows') problems.push(`${what}: a setup artifact is for Windows, not ${a.platform}`)
        if (d !== 'github-release') problems.push(`${what}: the Windows installer is distributed from GitHub only`)
      }
    }
    // A Linux package: one name, one kind, from GitHub, beside the Linux archive.
    const archive = m.artifacts.some((a) => a.kind === 'tar.gz' && a.platform === 'linux')
    for (const [kind, spec] of Object.entries(LINUX_PACKAGES)) {
      for (const a of m.artifacts.filter((a) => a.kind !== 'setup' && !/-setup\.appimage$/i.test(a.name ?? '') && (a.kind === kind || spec.ext.test(a.name ?? '')))) {
        const what = `${at}: ${a.name}`
        if (a.kind !== kind) problems.push(`${what}: ${spec.a} must be of kind "${kind}"`)
        if (a.name !== spec.file(m.version)) problems.push(`${what}: ${spec.called} must be named ${spec.file(m.version)}`)
        if (a.platform !== 'linux') problems.push(`${what}: ${spec.a} is for Linux, not ${a.platform}`)
        if (distributionOf(a) !== 'github-release') problems.push(`${what}: ${spec.called} is distributed from GitHub only`)
      }
      if (m.artifacts.some((a) => a.kind === kind) && !archive) problems.push(`${at}: ${spec.called} without the Linux archive`)
    }
    // The installer comes beside the archive, never instead of it: the site always offers both.
    const linuxSetups = m.artifacts.filter((a) => a.kind === 'setup' && a.platform === 'linux')
    if (linuxSetups.length > 1) problems.push(`${at}: more than one Reflux Setup for Linux`)
    if (linuxSetups.length && !archive) problems.push(`${at}: Reflux Setup without the Linux archive`)
    const setups = m.artifacts.filter((a) => a.kind === 'setup' && a.platform !== 'linux')
    if (setups.length > 1) problems.push(`${at}: more than one Windows installer`)
    if (setups.length && !m.artifacts.some((a) => a.kind === 'zip' && a.platform === 'windows')) problems.push(`${at}: a Windows installer without the Windows zip`)
  }
  const valid = entries.filter((e) => semver.test(e.record.version ?? ''))
  const byVersion = [...valid].sort((a, b) => compareVersions(b.record.version, a.record.version))
  const byTime = [...valid].sort((a, b) => (b.record.builtAt ?? '').localeCompare(a.record.builtAt ?? ''))
  if (byVersion[0] && byTime[0] && byVersion[0].record.version !== byTime[0].record.version) {
    problems.push(`release/published: the newest build (${byTime[0].record.version}) is not the highest version (${byVersion[0].record.version})`)
  }
  return problems
}

/** Published records, newest version first, of a version built again only its newest build, each artifact given the address it is offered at (store ones get none). */
export function presentPublished(entries) {
  const records = entries.map(({ record }) => structuredClone(record))
    .filter((m, _, all) => !all.some((other) => other.version === m.version && revisionOf(other) > revisionOf(m)))
  for (const m of records) {
    for (const a of m.artifacts) {
      a.distribution = distributionOf(a)
      if (a.distribution === 'github-release') a.url = `${m.repository}/releases/download/${m.tag}/${a.name}`
    }
    for (const [key, file] of [['checksumsUrl', 'SHA256SUMS'], ['manifestUrl', 'manifest.json'], ['provenanceUrl', 'provenance.intoto.json']]) {
      m[key] = `${m.repository}/releases/download/${m.tag}/${file}`
    }
    m.releaseUrl = `${m.repository}/releases/tag/${m.tag}`
  }
  return records.sort((a, b) => compareVersions(b.version, a.version))
}

/** True when one of these publication records is this version or newer (the site's "is it out yet", src/released.js). */
export const releasedIn = (published, version) => (published ?? []).some((r) => compareVersions(r.version, version) >= 0)

/**
 * The release notes the site may show: with a build published, its own and those before it. Notes for what is not in a
 * downloadable build (Unreleased, or a version cut but not yet published) stay in CHANGELOG.md until the record exists.
 * With nothing published at all, everything is shown, named for what it is.
 */
export function presentChangelog(changelog, published) {
  const newest = published[0]?.version
  if (!newest) return changelog
  return changelog.filter((c) => semver.test(c.version) && compareVersions(c.version, newest) <= 0)
}
