// Where each platform stands, from the data the build read (docs/release/WEBSITE.md, "Release data"): the store records and
// the newest publication record. Plain and free of React, so the page and its tests share it.

export const STATE_LABELS = { 'not listed': 'Not listed yet', testing: 'Test version, by invitation', available: 'Available', beta: 'Beta download', rc: 'Release candidate download' }

/** What a version is: a beta, a release candidate, or the release. Only the publication record's version decides it. */
export const channelOf = (version) => (/-rc\./.test(version) ? 'release candidate' : version.includes('-') ? 'beta' : 'release')

/** The desktop archive a record offers for a platform: a GitHub-distributed one, never a store package. */
export const desktopFile = (latest, platform) =>
  latest?.artifacts.find((a) => a.platform === platform && a.distribution === 'github-release' && (a.kind === 'zip' || a.kind === 'tar.gz')) ?? null

/** The Windows installer, in a record that has one (from Beta 3): beside the zip, never instead of it. */
export const installerFile = (latest) =>
  latest?.artifacts.find((a) => a.platform === 'windows' && a.kind === 'setup' && a.distribution === 'github-release') ?? null

/** The Ubuntu package, in a record that has one (from RC 1): beside the tar.gz, never instead of it. */
export const packageFile = (latest) =>
  latest?.artifacts.find((a) => a.platform === 'linux' && a.kind === 'deb' && a.distribution === 'github-release') ?? null

/** The rows of the availability table: name, channel, state, and the address once there is one. */
export function availability({ stores, latest }) {
  const store = (channel, listing) => ({ channel, state: listing.state, url: listing.state === 'available' ? listing.url : null })
  const desktop = (name, platform) => {
    const file = (platform === 'windows' ? installerFile(latest) : null) ?? desktopFile(latest, platform)
    if (file) return { name, channel: 'GitHub Release', state: 'available', label: channelOf(latest.version) === 'release' ? 'available' : channelOf(latest.version) === 'beta' ? 'beta' : 'rc', url: file.url, version: latest.version }
    return { name, channel: 'GitHub Release', state: 'not listed', note: latest ? `Not in Reflux ${latest.version}` : 'No public build yet', url: null }
  }
  return [
    { name: 'Android phones and tablets', ...store('Google Play', stores.googlePlay) },
    { name: 'Android TV and Google TV', ...store('Google Play', stores.googlePlay) },
    { name: 'Fire TV', ...store('Amazon Appstore', stores.amazonAppstore) },
    desktop('Windows', 'windows'),
    desktop('Linux', 'linux'),
  ]
}
