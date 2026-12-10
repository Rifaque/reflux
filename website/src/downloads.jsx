// Where Reflux comes from for each platform, said once for the home page's chooser and the Download page. Every version,
// file, size, and state is the release data's (scripts/release-data.mjs): the publication record and the store records.
// The site never offers an Android file: Android and Fire TV come only from their stores (DECISIONS.md, 2026-11-15).
import { Link } from 'react-router-dom'
import { useEffect, useState } from 'react'
import release from './generated/release.json'
import { Out } from './components.jsx'
import { STATE_LABELS, channelOf, desktopFile, installerFile, packageFile } from './availability.js'

const latest = release.latest
const play = release.stores.googlePlay
const amazon = release.stores.amazonAppstore
const megabytes = (bytes) => `${Math.round(bytes / 1048576)} MB`
const desktopState = (platform) => (desktopFile(latest, platform) ? ({ beta: 'beta', 'release candidate': 'rc', release: 'available' }[channelOf(latest.version)]) : 'not listed')
// The installer is offered only when the published record has one; the zip is always beside it.
const setup = installerFile(latest)
// The Ubuntu package likewise: offered when the record has one, with the tar.gz for every other distribution.
const deb = packageFile(latest)

export const PLATFORMS = [
  {
    id: 'windows', name: 'Windows', state: desktopState('windows'), guide: '/docs/install/windows',
    needs: 'Windows 10 or 11, 64-bit (x64)',
    facts: [
      setup ? 'An installer, or a zip if you would rather not install anything' : 'A zip: extract it and open Reflux',
      'The playback engine and Java runtime included',
      'Not yet publisher-signed: Windows may warn once',
    ],
    files: [
      { file: setup, label: 'Download for Windows', what: 'Installer' },
      { file: desktopFile(latest, 'windows'), label: setup ? 'Download the zip' : 'Download for Windows', what: 'Zip' },
    ],
  },
  {
    id: 'linux', name: 'Linux', state: desktopState('linux'), guide: '/docs/install/linux',
    needs: '64-bit x86, on X11 or XWayland',
    facts: deb
      ? ['A .deb for Ubuntu 26.04, which brings libmpv with it', 'A tar.gz for other distributions, with its own Java runtime']
      : ['A tar.gz with its own Java runtime', 'Needs your distribution’s libmpv: one command, in the guide'],
    files: [
      { file: deb, label: 'Download for Ubuntu', what: '.deb' },
      { file: desktopFile(latest, 'linux'), label: deb ? 'Download the tar.gz' : 'Download for Linux', what: 'tar.gz' },
    ],
  },
  {
    id: 'android', name: 'Android phones and tablets', state: play?.state ?? 'not listed', guide: '/docs/install/android',
    needs: 'Android 8.0 or later',
    facts: ['From Google Play; it updates there', 'Closed test: invited Google accounts'],
    listing: play, beta: 'android', store: 'Google Play',
  },
  {
    id: 'android-tv', name: 'Android TV and Google TV', state: play?.state ?? 'not listed', guide: '/docs/install/android-tv',
    needs: 'Android 8.0 or later',
    facts: ['From Google Play on the TV', 'Closed test: invited Google accounts'],
    listing: play, beta: 'android', store: 'Google Play',
  },
  {
    id: 'fire-tv', name: 'Fire TV', state: amazon?.state ?? 'not listed', guide: '/docs/install/fire-tv',
    needs: 'Fire OS 7 or later (not Vega OS)',
    facts: ['From the Amazon Appstore, through Beta Hub', 'Live App Testing, by invitation: Amazon accounts'],
    listing: amazon, beta: 'fire-tv', store: 'the Amazon Appstore',
  },
]

/** A store-delivered platform: the listing once public, the beta while testing. */
function StoreAction({ platform }) {
  const { listing, beta, store, name } = platform
  if (listing?.state === 'available' && listing.url) return <Out className="button ghost" href={listing.url}>Get it on {store}</Out>
  if (listing?.state === 'testing') return <Link className="button ghost" to={`/testing#${beta}`} viewTransition>Join the beta<span className="visually-hidden"> for {name}</span></Link>
  return <span className="quiet small">Not listed yet</span>
}

/** A GitHub-delivered file, straight from the release (never through this site), with its size and, in full, its hash. */
function FileAction({ file, label, what, ghost, full }) {
  return (
    <div className="file">
      <Out className={`button${ghost ? ' ghost' : ''}`} href={file.url}>{label}</Out>
      <p className="small quiet file-facts">{full ? file.name : what} · {megabytes(file.size)}</p>
      {full && <p className="small quiet checksum">SHA-256 <code title={file.sha256}>{file.sha256.slice(0, 16)}…</code> · <Out href={latest.checksumsUrl}>SHA256SUMS</Out> · <Link to="/docs/install/verify">How to check</Link></p>}
    </div>
  )
}

/** The platform this browser is most likely on, known only once the script runs. Only a label: nothing is hidden by it. */
function useHere() {
  const [here, setHere] = useState(null)
  useEffect(() => {
    const ua = navigator.userAgent
    setHere(/AFT|Silk/.test(ua) ? 'fire-tv' : /Android/.test(ua) ? 'android' : /Windows/.test(ua) ? 'windows' : /Linux|X11/.test(ua) ? 'linux' : null)
  }, [])
  return here
}

/** Every platform, one under another: what it needs, where it stands, and the one thing to do next. */
export function PlatformList({ full = false }) {
  const here = useHere()
  const Heading = full ? 'h2' : 'h3'
  return (
    <ul className={`get${full ? ' get-full' : ''}`}>
      {PLATFORMS.map((p) => {
        const files = p.files?.filter((f) => f.file)
        return (
          <li key={p.id} id={full ? p.id : undefined} className="get-row">
            <div className="get-name">
              <Heading>{p.name}</Heading>
              <p className="small quiet">{STATE_LABELS[p.state] ?? p.state}{here === p.id && ' · this device'}</p>
            </div>
            <div className="get-facts">
              <p>{p.needs}</p>
              {full && <ul>{p.facts.map((f) => <li key={f}>{f}</li>)}</ul>}
              {full && <p><Link to={p.guide} className="more" viewTransition>Installation guide<span className="visually-hidden"> for {p.name}</span></Link></p>}
            </div>
            <div className="get-action">
              {!p.files && <StoreAction platform={p} />}
              {p.files && files.length === 0 && <span className="quiet small">No public build yet</span>}
              {p.files && (full ? files : files.slice(0, 1)).map((f, i) => <FileAction key={f.file.name} {...f} ghost={i > 0} full={full} />)}
            </div>
          </li>
        )
      })}
    </ul>
  )
}
