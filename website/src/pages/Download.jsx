// Download (docs/release/WEBSITE.md, "Download"): every platform, where Reflux comes from for it, what it needs, and the one
// thing to do next, with its install guide one step away (src/downloads.jsx; the data is the publication record's).
import { Link } from 'react-router-dom'
import release from '../generated/release.json'
import { Out, PageHead, Row } from '../components.jsx'
import { PlatformList } from '../downloads.jsx'

const latest = release.latest

export default function Download() {
  return (
    <article className="page">
      <PageHead kicker="Download" title="Get Reflux." light="coffee">
        <p>
          {latest ? `Reflux ${latest.version}.` : `Reflux ${release.version} is in development and has not been released yet.`}
          {latest?.version.includes('-') && ' A beta: Reflux 1.0 follows when it is ready (see the roadmap).'} Free on every platform,
          from the places below and nowhere else.
        </p>
      </PageHead>

      <PlatformList full />

      <Row id="more" title="Before and after">
        <ul className="plain">
          <li><Link to="/docs/install/verify">Check a download</Link> against its published SHA-256 and build attestation{latest && <> (<Out href={latest.releaseUrl}>the {latest.version} release on GitHub</Out>)</>}.</li>
          <li><Link to="/releases">Release notes</Link>: what changed in each version.</li>
          <li><Link to="/platforms">Platforms and compatibility</Link>: what each device plays.</li>
          <li><Link to="/testing">The beta</Link>: how to join on Android and Fire TV, and how to report a problem.</li>
        </ul>
        <p className="small quiet">Windows and Linux files are delivered by GitHub's release service directly; this site only links to them. Reflux is free and open source (<Link to="/license">License</Link>).</p>
      </Row>
    </article>
  )
}
