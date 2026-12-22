import { Link, useParams } from 'react-router-dom'
import release from '../generated/release.json'
import NOTES from '../generated/patch-notes.json'
import { PageHead, Row } from '../components.jsx'
import { NOTE_STATUS, noteStatus, shortName } from '../patchNotes.js'
import NotFound from './NotFound.jsx'

const published = release.published
const statusOf = (note) => noteStatus(note.version, published)
const current = NOTES.find((n) => statusOf(n) === 'current')
const released = (version) => ['current', 'earlier'].includes(noteStatus(version, published))
const day = (iso) => new Date(`${iso}T00:00:00Z`).toLocaleDateString('en-GB', { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC' })

/** Version, date and state: a date and a version code only once the build exists. */
function Facts({ note }) {
  const status = statusOf(note)
  return (
    <p className="note-facts">
      <span className={`chip chip-${status === 'current' ? 'beta' : status === 'upcoming' ? 'planned' : 'done'}`}>{NOTE_STATUS[status]}</span>
      <span>Version {note.version}{status !== 'upcoming' && note.versionCode ? ` (build ${note.versionCode})` : ''}</span>
      {status !== 'upcoming' && note.releaseDate && <span><time dateTime={note.releaseDate}>{day(note.releaseDate)}</time></span>}
    </p>
  )
}

const List = ({ items }) => <ul className="changes">{items.map((item) => <li key={item}>{item}</li>)}</ul>

export function PatchNotes() {
  return (
    <article className="page notes-page">
      <PageHead kicker="What’s New" title="Patch notes.">
        <p>What changed in each release of Reflux, newest first. What may come next is on the <Link to="/roadmap" viewTransition>roadmap</Link>, and how to join testing is on the <Link to="/testing" viewTransition>Beta page</Link>.</p>
      </PageHead>
      {NOTES.length === 0 && <p className="lead">No release notes are here yet. Each build’s notes are on its <a href="https://github.com/Rifaque/reflux/releases" rel="noopener noreferrer">GitHub release</a>.</p>}
      <ol className="note-list">
        {NOTES.map((note) => (
          <li key={note.slug} className={`note-entry is-${statusOf(note)}`}>
            <div>
              <h2><Link to={`/patch-notes/${note.slug}`} viewTransition>{note.name}</Link></h2>
              <Facts note={note} />
            </div>
            <div>
              <p>{note.summary}</p>
              {note.highlights?.length > 0 && <List items={note.highlights.slice(0, 3)} />}
              <Link to={`/patch-notes/${note.slug}`} className="more" viewTransition>Read {shortName(note.version)} patch notes</Link>
            </div>
          </li>
        ))}
      </ol>
    </article>
  )
}

const KINDS = { release: 'Known issues', platform: 'Platform restrictions', unsupported: 'Not supported yet' }

/** A fix that is made but not yet published is said as that, never as done. */
const coming = (issue) => issue.fixedIn ? <> <span className="muted">Fixed in the next {issue.fixedIn.includes('-beta.') ? 'beta' : 'release'}.</span></> : null

/** Still open, by what it is; and apart from them, what a later published release has fixed. */
function KnownIssues({ issues }) {
  const fixed = issues.filter((i) => i.fixedIn && released(i.fixedIn))
  const open = issues.filter((i) => !fixed.includes(i))
  const kinds = [...new Set(open.map((i) => i.kind))]
  return (
    <>
      {kinds.map((kind) => <div key={kind}><h3>{KINDS[kind] ?? 'Good to know'}</h3><ul className="changes">{open.filter((i) => i.kind === kind).map((i) => <li key={i.text}>{i.text}{coming(i)}</li>)}</ul></div>)}
      {fixed.length > 0 && <div><h3>Fixed since this release</h3><ul className="changes">{fixed.map((i) => <li key={i.text}>{i.text} <span className="muted">Fixed in {shortName(i.fixedIn)}.</span></li>)}</ul></div>}
    </>
  )
}

const Groups = ({ groups, name }) => groups.map((g) => <div key={g[name]}><h3>{g[name]}</h3><List items={g.items} /></div>)

export function PatchNote() {
  const { slug } = useParams()
  const at = NOTES.findIndex((n) => n.slug === slug)
  if (at < 0) return <NotFound />
  const note = NOTES[at]
  const status = statusOf(note)
  const newer = NOTES[at - 1]
  const older = NOTES[at + 1]
  const sections = [
    ['highlights', 'Highlights', note.highlights?.length && <List items={note.highlights} />],
    ['added', 'New features', note.added?.length && <Groups groups={note.added} name="title" />],
    ['changed', 'Improvements and changes', note.changed?.length && <Groups groups={note.changed} name="title" />],
    ['fixed', 'Bug fixes', note.fixed?.length && <Groups groups={note.fixed} name="title" />],
    ['removed', 'Removed or replaced', note.removed?.length && <List items={note.removed} />],
    ['platforms', 'By platform', note.platformChanges?.length && <Groups groups={note.platformChanges} name="platform" />],
    ['known', 'Known issues and limitations', note.knownIssues?.length && <KnownIssues issues={note.knownIssues} />],
    ['compatibility', 'Compatibility and upgrading', note.compatibility?.length && <List items={note.compatibility} />],
    ['credits', 'Credits', note.credits?.length && <List items={note.credits} />],
  ].filter(([, , body]) => body)
  return (
    <article className="page note-page">
      <PageHead kicker="Patch notes" title={note.name}>
        <p>{note.summary}</p>
      </PageHead>
      <Facts note={note} />
      {status === 'upcoming' && <p className="notice">{note.name} is not released yet. It cannot be downloaded, and what is described here can still change.{current && <> The current release is <Link to={`/patch-notes/${current.slug}`} viewTransition>{current.name}</Link>.</>}</p>}
      <p className="note-actions">
        {status === 'current' && <Link to="/download" className="button" viewTransition>Download {shortName(note.version)}</Link>}
        {status !== 'current' && release.latest && <Link to="/download" className="button ghost" viewTransition>Download the current release</Link>}
        <Link to="/testing" className="more" viewTransition>About the beta</Link>
        <Link to="/docs" className="more" viewTransition>Documentation</Link>
      </p>
      {note.overview?.length > 0 && <div className="note-overview">{note.overview.map((p) => <p key={p}>{p}</p>)}</div>}
      {sections.length > 1 && <nav className="jump" aria-label="On this page">{sections.map(([id, title]) => <a key={id} href={`#${id}`}>{title}</a>)}</nav>}
      {sections.map(([id, title, body]) => <Row key={id} id={id} title={title}>{body}</Row>)}
      <nav className="note-pager" aria-label="Other releases">
        <Link to="/patch-notes" viewTransition>All patch notes</Link>
        {older && <Link to={`/patch-notes/${older.slug}`} rel="prev" viewTransition>Previous: {older.name}</Link>}
        {newer && <Link to={`/patch-notes/${newer.slug}`} rel="next" viewTransition>Next: {newer.name}</Link>}
      </nav>
    </article>
  )
}
