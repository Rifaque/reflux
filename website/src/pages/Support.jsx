import { ABOUT } from '../released.js'
import { Link } from 'react-router-dom'
import { Out, PageHead, Row } from '../components.jsx'

export default function Support() {
  return (
    <article className="page">
      <PageHead kicker="Support" title="Help and feedback.">
        <p>Reflux is made by RSX Develops. Questions, problems, and ideas are all welcome.</p>
      </PageHead>
      <Row id="first" title="Start here">
        <p>Most questions are answered in the <Link to="/docs">documentation</Link>, and the common problems in <Link to="/docs/troubleshooting">Troubleshooting and FAQ</Link>.</p>
      </Row>
      <Row id="problem" title="Report a problem or send feedback">
        <p className="support-mail"><a href="mailto:support@rsxdevelops.dev">support@rsxdevelops.dev</a></p>
        <p>It is the one place every report is read, it needs no account, and store listings name the same address. Say what you were doing and on which device, and attach a support report: in Reflux, <strong>{ABOUT} → Save a support report</strong>. It has passwords, addresses, file paths, and titles taken out, and Reflux never sends it by itself. Beta testers: <Link to="/testing#report">what to include</Link>. If you prefer GitHub, an <Out href="https://github.com/Rifaque/reflux/issues">issue</Out> works too, but it is public.</p>
      </Row>
      <Row id="security" title="Security problems">
        <p>Please report them privately, never in a public issue: through GitHub’s private vulnerability reporting, as <Link to="/security">Security</Link> explains.</p>
      </Row>
      <Row id="contribute" title="Contribute">
        <p>Reflux is open source under the GNU GPL, version 3 or later. Its source, issues, and how to contribute are on GitHub: <Out href="https://github.com/Rifaque/reflux">the repository</Out> and its <Out href="https://github.com/Rifaque/reflux/blob/main/CONTRIBUTING.md">contribution guide</Out>.</p>
      </Row>
    </article>
  )
}
