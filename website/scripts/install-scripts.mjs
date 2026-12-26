// The install commands (docs/release/WEBSITE.md, "The install commands"): tools/install/install.sh and install.ps1 with the newest
// published release's version, files, sizes and checksums written in, the same the download page shows. A release has them
// from Reflux Setup for Linux on (Beta 5); before it, Setup has no such way of being asked, and nothing is written.
import { installerFile, linuxSetupFile } from '../src/availability.js'

/** What each value may look like: they become part of a script that people run. */
const SHAPES = { VERSION: /^\d+\.\d+\.\d+(-(alpha|beta|rc)\.\d+)?$/, NAME: /^reflux-[A-Za-z0-9._-]+$/, URL: /^https:\/\/github\.com\/Rifaque\/reflux\/releases\/download\/v[A-Za-z0-9._-]+\/[A-Za-z0-9._-]+$/, SIZE: /^\d+$/, SHA256: /^[0-9a-f]{64}$/ }

/** A template with its values in place. Every one it names must be known and of the right shape, and none may be left. */
export function fill(template, values) {
  return template.replace(/@([A-Z]+_)?(VERSION|NAME|URL|SIZE|SHA256)@/g, (whole, system, what) => {
    const value = String(values[(system ?? '') + what] ?? '')
    if (!SHAPES[what].test(value)) throw new Error(`the install script's ${whole} cannot be "${value}"`)
    return value
  })
}

/** The scripts of a release by the name they are served under, from the two templates; none for a release without Setup on both. */
export function installScripts(latest, templates) {
  const windows = installerFile(latest), linux = linuxSetupFile(latest)
  if (!windows || !linux) return {}
  const of = (system, a) => ({ [`${system}_NAME`]: a.name, [`${system}_URL`]: a.url, [`${system}_SIZE`]: a.size, [`${system}_SHA256`]: a.sha256 })
  const values = { VERSION: latest.version, ...of('WINDOWS', windows), ...of('LINUX', linux) }
  return Object.fromEntries(['install.sh', 'install.ps1'].map((name) => [name, fill(templates[name].replaceAll('\r\n', '\n'), values)]))
}
