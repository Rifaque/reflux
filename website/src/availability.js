// Where each platform stands, from the data the build read (docs/release/WEBSITE.md, "Release data"): the store records and
// the newest publication record. Plain and free of React, so the page and its tests share it.

/** The only words a platform's state is said in, everywhere on the site. */
export const STATES = { available: 'Available', beta: 'Beta testing', progress: 'In progress', planned: 'Planned', unsupported: 'Unsupported' }

/** A store platform's state, from its record in release/stores.json. */
export const storeState = (listing) => ({ available: STATES.available, testing: STATES.beta })[listing?.state] ?? STATES.progress

/** A desktop platform's state: a published pre-release is beta testing; without a file it is still in progress. */
export const desktopStateOf = (latest, platform) =>
  !desktopFile(latest, platform) ? STATES.progress : channelOf(latest.version) === 'release' ? STATES.available : STATES.beta

/** What a version is: a beta, a release candidate, or the release. Only the publication record's version decides it. */
export const channelOf = (version) => (/-rc\./.test(version) ? 'release candidate' : version.includes('-') ? 'beta' : 'release')

/** The desktop archive a record offers for a platform: a GitHub-distributed one, never a store package. */
export const desktopFile = (latest, platform) =>
  latest?.artifacts.find((a) => a.platform === platform && a.distribution === 'github-release' && (a.kind === 'zip' || a.kind === 'tar.gz')) ?? null

/** The Windows installer, in a record that has one (from Beta 3): beside the zip, never instead of it. */
export const installerFile = (latest) =>
  latest?.artifacts.find((a) => a.platform === 'windows' && a.kind === 'setup' && a.distribution === 'github-release') ?? null

/** Reflux Setup for Linux, in a record that has it (from Beta 5). Then it and the archive are what Linux is offered. */
export const linuxSetupFile = (latest) =>
  latest?.artifacts.find((a) => a.platform === 'linux' && a.kind === 'setup' && a.distribution === 'github-release') ?? null

/**
 * The command that does in a terminal what Setup does in a window, in a release whose Setup can be asked there (from Beta 5; scripts/install-scripts.mjs):
 * the first line, and how an operation is named after it.
 */
export const installCommand = (latest, platform) => {
  if (!installerFile(latest) || !linuxSetupFile(latest)) return null
  const at = 'https://reflux.rsxdevelops.dev/install'
  return platform === 'linux'
    ? { run: `curl -fsSL ${at}.sh | sh`, wget: `wget -qO- ${at}.sh | sh`, with: (words) => `curl -fsSL ${at}.sh | sh -s -- ${words}` }
    : { run: `irm ${at}.ps1 | iex`, with: (words) => `$setup = irm ${at}.ps1\n& ([scriptblock]::Create($setup)) ${words}` }
}

/**
 * The platform a browser is most likely on, by what it calls itself, or null. A television is told from a phone only where it says so by name;
 * a screen's size decides nothing. A Chromebook says X11, and is no Linux desktop.
 */
export const platformOf = (ua) =>
  /\bAFT[A-Z0-9]|Silk/.test(ua) ? 'fire-tv'
    : /Android/.test(ua) ? (/Android TV|Google ?TV|GoogleTV|Smart-?TV|BRAVIA|\bTV\b/i.test(ua) ? 'android-tv' : 'android')
      : /Windows NT/.test(ua) ? 'windows'
        : /CrOS/.test(ua) ? null
          : /Linux|X11/.test(ua) ? 'linux' : null

/** Whether a Linux browser says its processor is one Reflux for Linux is not built for. */
export const otherProcessor = (ua) => platformOf(ua) === 'linux' && /aarch64|arm64|armv|i[3-6]86|riscv/i.test(ua) && !/x86_64/.test(ua)

/** A Linux package of one kind (deb, rpm, pacman, appimage, flatpak), in a record that has it: beside the tar.gz. */
export const packageFile = (latest, kind = 'deb') =>
  latest?.artifacts.find((a) => a.platform === 'linux' && a.kind === kind && a.distribution === 'github-release') ?? null

/** The rows of the availability table: name, channel, state, and the address once there is one. */
export function availability({ stores, latest }) {
  const store = (channel, listing) => ({ channel, state: listing.state, url: listing.state === 'available' ? listing.url : null })
  const desktop = (name, platform) => {
    const file = (platform === 'windows' ? installerFile(latest) : linuxSetupFile(latest)) ?? desktopFile(latest, platform)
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
