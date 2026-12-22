// Download (docs/release/WEBSITE.md, "Download"): every platform, where Reflux comes from for it, what it needs, and how
// to install it (src/downloads.jsx; the data is the publication record's).
import { Link } from 'react-router-dom'
import release from '../generated/release.json'
import { Out, PageHead, Row } from '../components.jsx'
import { PlatformList } from '../downloads.jsx'
import { channelOf } from '../availability.js'

const latest = release.latest

export default function Download() {
  return (
    <article className="page download-page">
      <PageHead kicker="Download" title="Get Reflux.">
        <p>
          {latest ? `Reflux ${latest.version}.` : `Reflux ${release.version} is in development and has not been released yet.`}
          {latest && channelOf(latest.version) === 'beta' && ' This is a beta: expect some faults.'}
          {latest && channelOf(latest.version) === 'release candidate' && ' This is a release candidate, still being tested.'}
          {' '}It is free on every platform.
        </p>
      </PageHead>

      <PlatformList />

      <Row id="more" title="Before you install">
        <ul className="plain">
          <li><Link to="/docs/install/verify">Check a download</Link> against its SHA-256 and build attestation.</li>
          {latest && <li><Out href={latest.checksumsUrl}>SHA256SUMS</Out> and <Out href={latest.releaseUrl}>the {latest.version} release on GitHub</Out>.</li>}
          <li><Link to="/patch-notes" viewTransition>Patch notes</Link>: what changed in each version.</li>
          <li><Link to="/docs" viewTransition>Documentation</Link>: installing, adding sources, and playback.</li>
          <li><Link to="/platforms">Platforms</Link>: what each device plays.</li>
        </ul>
        <p className="small muted">Windows and Linux files come from the GitHub release. This site only links to them.</p>
      </Row>
    </article>
  )
}
