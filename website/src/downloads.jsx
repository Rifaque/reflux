// Every platform and where Reflux comes from for it (docs/release/WEBSITE.md, "Download"). Every version, file, size,
// checksum and state is the release data's (scripts/release-data.mjs): the publication record and the store records.
// A file is linked only when the published record has it. The site never offers an Android file: Android and Fire TV
// come only from their stores (DECISIONS.md, 2026-11-15).
import { Link } from 'react-router-dom'
import { useEffect, useState } from 'react'
import release from './generated/release.json'
import { Out } from './components.jsx'
import { Code } from './docs/blocks.jsx'
import { Choice } from './show/Choice.jsx'
import { Glyph } from './show/Glyph.jsx'
import { STATES, desktopFile, desktopStateOf, installCommand, installerFile, linuxSetupFile, otherProcessor, packageFile, platformOf, storeState } from './availability.js'

const latest = release.latest
const play = release.stores.googlePlay
const amazon = release.stores.amazonAppstore
const megabytes = (bytes) => `${(bytes / 1048576).toFixed(0)} MB`

/** A platform's state, in one of the site's five words. */
export function State({ state }) {
  const tone = Object.keys(STATES).find((k) => STATES[k] === state)
  return <span className={`chip chip-${tone}`}>{state}</span>
}

const windowsFiles = [
  installerFile(latest) && {
    file: installerFile(latest), name: installCommand(latest, 'windows') ? 'Reflux Setup' : 'Installer (.exe)', label: installCommand(latest, 'windows') ? 'Download Reflux Setup' : 'Download the installer',
    how: 'Open it and follow its steps, then start Reflux from the Start menu. It installs for your account only and needs no administrator.',
    ...(installCommand(latest, 'windows') && { update: 'Close Reflux and open the newer Reflux Setup. Opened again, it also repairs, reinstalls, or uninstalls.', remove: 'Uninstall Reflux in Windows Settings, under Installed apps. Your library is kept.' }),
  },
  desktopFile(latest, 'windows') && {
    file: desktopFile(latest, 'windows'), name: 'Zip', label: 'Download the zip',
    how: 'Extract it to a folder you will keep, then open Reflux.exe inside it. Nothing is installed.',
  },
].filter(Boolean)

const linuxArchive = desktopFile(latest, 'linux')
const linuxPackage = (kind, entry) => {
  const file = packageFile(latest, kind)
  return file && { file, ...entry(file.name) }
}
const linuxSetup = linuxSetupFile(latest)
// A release with Reflux Setup is offered as Setup and the archive (DECISIONS.md, 2026-12-25); an older record keeps the files it has.
const linuxFiles = linuxSetup ? [
  {
    file: linuxSetup, name: 'Reflux Setup', label: 'Download Reflux Setup',
    needs: 'For most people. It installs Reflux for you, updates it, repairs it, and removes it again.',
    how: 'On KDE, open the file, then choose Launch and Continue. Elsewhere, allow it first: in your file manager, open the file’s Properties and turn on “Executable as Program” (on some systems this is under Permissions, as “Allow this file to run as a program”), then open the file. Or, in a terminal:',
    command: `chmod +x ${linuxSetup.name} && ./${linuxSetup.name}`,
    update: 'Close Reflux and open the newer Reflux Setup.',
    remove: 'Right-click Reflux in your applications menu and choose Uninstall Reflux. Your library is kept.',
  },
  linuxArchive && {
    file: linuxArchive, name: 'Archive (.tar.gz)', label: 'Download the .tar.gz',
    needs: 'To install by hand. It uses your distribution’s own libmpv; the Linux guide has the command.',
    command: `tar -xzf ${linuxArchive.name} && ./${linuxArchive.name.replace(/\.tar\.gz$/, '')}/bin/Reflux`,
  },
].filter(Boolean) : [
  linuxPackage('deb', (n) => ({ name: 'Ubuntu package (.deb)', label: 'Download the .deb', needs: 'Ubuntu 24.04 or later, or Debian 13. apt brings libmpv with it.', command: `sudo apt install ./${n}` })),
  linuxPackage('appimage', (n) => ({ name: 'AppImage', label: 'Download the AppImage', needs: 'Your distribution’s libmpv, as for the archive. The Linux guide has the command.', how: 'Make the file executable, then run it.', command: `chmod +x ${n} && ./${n}`, update: 'Download the newer AppImage, make it executable, and delete the old file.', remove: 'Delete the file. Your library is kept.' })),
  linuxPackage('flatpak', (n) => ({ name: 'Flatpak bundle', label: 'Download the Flatpak bundle', needs: 'Flatpak set up on your computer. libmpv comes inside; Flatpak may fetch the runtime it needs.', command: `flatpak install --user ./${n}`, update: 'Download the newer bundle and install it with the same command.', remove: 'flatpak uninstall --user dev.rsxdevelops.reflux removes it and keeps your library.' })),
  linuxPackage('rpm', (n) => ({ name: 'RPM package', label: 'Download the .rpm', needs: 'Fedora. dnf brings libmpv with it.', command: `sudo dnf install ./${n}` })),
  linuxPackage('pacman', (n) => ({ name: 'Arch package', label: 'Download the Arch package', needs: 'Arch Linux. pacman brings libmpv with it.', command: `sudo pacman -U ./${n}` })),
  linuxArchive && {
    file: linuxArchive, name: 'Archive (.tar.gz)', label: 'Download the .tar.gz',
    needs: 'Any x86-64 distribution with its own libmpv installed. The Linux guide has the command.',
    how: 'Extract it and run Reflux. No root access is needed.',
    command: `tar -xzf ${linuxArchive.name} && ./${linuxArchive.name.replace(/\.tar\.gz$/, '')}/bin/Reflux`,
  },
].filter(Boolean)

export const PLATFORMS = [
  {
    id: 'windows', name: 'Windows', state: desktopStateOf(latest, 'windows'), guide: '/docs/install/windows',
    needs: 'Windows 10 or 11, 64-bit (x64). The playback engine and Java runtime are included.',
    files: windowsFiles, command: installCommand(latest, 'windows'), terminal: 'PowerShell',
    // Said until the release data says the files are signed.
    unsigned: windowsFiles.length > 0 && windowsFiles.some((f) => f.file.signed !== true),
  },
  {
    id: 'linux', name: 'Linux', state: desktopStateOf(latest, 'linux'), guide: '/docs/install/linux',
    needs: '64-bit x86 (x86-64), on X11 or XWayland.',
    files: linuxFiles, command: installCommand(latest, 'linux'), terminal: 'a terminal',
  },
  {
    id: 'android', name: 'Android phones and tablets', state: storeState(play), guide: '/docs/install/android',
    needs: 'Android 8.0 or later.',
    facts: play?.state === 'available' ? ['From Google Play.'] : ['A closed test on Google Play, for invited Google accounts.', 'Reflux is not on public Google Play yet, and there is no APK to download.'],
    listing: play, beta: 'android', store: 'Google Play',
  },
  {
    id: 'android-tv', name: 'Android TV and Google TV', state: storeState(play), guide: '/docs/install/android-tv',
    needs: 'Android 8.0 or later.',
    facts: play?.state === 'available' ? ['From Google Play on the TV.'] : ['The same closed test on Google Play, installed on the TV.'],
    listing: play, beta: 'android', store: 'Google Play',
  },
  {
    id: 'fire-tv', name: 'Fire TV', state: storeState(amazon), guide: '/docs/install/fire-tv',
    needs: 'Fire OS 7 or later. Fire TV devices on Vega OS are not supported.',
    facts: amazon?.state === 'available' ? ['From the Amazon Appstore.'] : ['Amazon Live App Testing, by invitation, through Appstore Beta Hub.', 'Reflux is not in the public Amazon Appstore yet.'],
    listing: amazon, beta: 'fire-tv', store: 'the Amazon Appstore',
  },
]

/** A store-delivered platform: the listing once public, the beta while testing. */
function StoreAction({ platform }) {
  const { listing, beta, store, name } = platform
  if (listing?.state === 'available' && listing.url) return <Out className="button" href={listing.url}>Get it on {store}</Out>
  if (listing?.state === 'testing') return <Link className="button ghost" to={`/testing#${beta}`} viewTransition>Join the beta<span className="visually-hidden"> for {name}</span></Link>
  return <p className="muted">Not in a store yet.</p>
}

/** A GitHub-delivered file, straight from the release (never through this site), with its size, hash and steps. */
function File({ file, name, label, needs, how, command, update, remove, first }) {
  return (
    <li className="file">
      <div className="file-head">
        <h3>{name}</h3>
        <Out className={`button${first ? '' : ' ghost'}`} href={file.url}>{label}</Out>
      </div>
      <p className="file-facts"><code>{file.name}</code> <span className="muted">{megabytes(file.size)} · {file.arch === 'x64' ? 'x86-64' : file.arch}</span></p>
      {needs && <p>{needs}</p>}
      {how && <p>{how}</p>}
      {command && <Code>{command}</Code>}
      {update && <p className="small"><strong>Update:</strong> {update}</p>}
      {remove && <p className="small"><strong>Remove:</strong> {remove}</p>}
      <p className="checksum muted small">SHA-256 <code>{file.sha256}</code></p>
    </li>
  )
}

/** The other way in: the same Setup, in a terminal. */
function InTerminal({ platform }) {
  return (
    <li className="file" id={`command-${platform.id}`}>
      <div className="file-head"><h3>In {platform.terminal}</h3></div>
      <p>One command, and nothing to download first{platform.id === 'linux' && '. It needs no desktop'}. It fetches Reflux Setup {latest.version} from Reflux’s release on GitHub, checks its SHA-256, and runs it there.</p>
      <Code>{platform.command.run}</Code>
      {platform.command.wget && <><p>Ubuntu’s desktop comes without curl. There, use wget:</p><Code>{platform.command.wget}</Code></>}
      <p className="small">Run it again to update, repair, reinstall, or uninstall: it says what is installed and asks first. Reflux Setup and the command do the same things, and your library is kept by all of them. <Link to={`${platform.guide}#${platform.terminal === 'PowerShell' ? 'in-powershell' : 'in-a-terminal'}`} className="more" viewTransition>More about the command</Link></p>
    </li>
  )
}

/** The platform this browser is most likely on, known only once the script runs. Only a label: nothing is hidden by it. */
function useHere() {
  const [here, setHere] = useState({ id: null, other: false })
  useEffect(() => setHere({ id: platformOf(navigator.userAgent), other: otherProcessor(navigator.userAgent) }), [])
  return here
}

/** Every platform to choose from, the one this browser is on first in view: where it stands, what it needs, what to do. */
export function PlatformList() {
  const { id: here, other } = useHere()
  return (
    <Choice label="Platforms" className="plats get-choice" linked start={Math.max(0, PLATFORMS.findIndex((p) => p.id === here))} items={PLATFORMS} tab={(p) => <><Glyph id={p.id} /><span>{p.name}</span></>}>
      {(p) => (
        <div className="get-card">
          <div className="get-name">
            <h2>{p.name}</h2>
            <p><State state={p.state} />{here === p.id && <span className="muted small"> This device</span>}</p>
            <p>{p.needs}</p>
            {p.facts?.map((f) => <p key={f} className="muted">{f}</p>)}
            <p><Link to={p.guide} className="more" viewTransition>Installation guide<span className="visually-hidden"> for {p.name}</span></Link></p>
            <p><Link to={`/platforms/${p.id}`} className="more" viewTransition>What it is like there<span className="visually-hidden">, on {p.name}</span></Link></p>
          </div>
          <div className="get-body">
            {p.files && p.files.length === 0 && <p className="muted">No public build yet.</p>}
            {p.files && p.files.length > 0 && <ul className="files">{p.files.flatMap((f, i) => [<File key={f.file.name} {...f} first={i === 0} />, i === 0 && p.command && <InTerminal key="command" platform={p} />])}</ul>}
            {p.unsigned && (
              <p className="notice">
                The Windows {installerFile(latest) ? 'installer and zip are' : 'zip is'} not code-signed, so Windows SmartScreen may say “Windows protected your PC”. After checking the SHA-256, choose More info, then Run anyway. Where Smart App Control is on, Windows will not open it.
              </p>
            )}
            {p.id === 'linux' && other && <p className="notice">This computer does not seem to have a 64-bit Intel or AMD processor. Reflux for Linux is built for those only.</p>}
            {p.id === 'linux' && p.files.length === 1 && <p className="muted">Reflux {latest.version} for Linux comes as this archive only.</p>}
            {!p.files && <div className="get-action"><StoreAction platform={p} /></div>}
          </div>
        </div>
      )}
    </Choice>
  )
}
