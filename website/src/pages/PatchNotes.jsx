import { Link, useParams } from 'react-router-dom'
import release from '../generated/release.json'
import NOTES from '../generated/patch-notes.json'
import { useEffect, useRef, useState } from 'react'
import { PageHead, Row } from '../components.jsx'
import { Choice } from '../show/Choice.jsx'
import { ScreensNote, Shot } from '../show/Shot.jsx'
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
      <span>Version {note.version}{status !== 'upcoming' && (note.builds ?? note.versionCode) ? ` (build ${note.builds ?? note.versionCode})` : ''}</span>
      {status !== 'upcoming' && note.releaseDate && <span><time dateTime={note.releaseDate}>{day(note.releaseDate)}</time></span>}
    </p>
  )
}

const List = ({ items }) => <ul className="changes">{items.map((item) => <li key={item}>{item}</li>)}</ul>

const SHOTS = { 'beta-5': ['desktop-player', 'phone-home'], 'beta-4': ['desktop-home', 'phone-home'] }
const COUNTED = [['added', 'added'], ['changed', 'changed'], ['fixed', 'fixed']]
const count = (groups) => (Array.isArray(groups) ? groups.reduce((n, g) => n + (g.items?.length ?? 0), 0) : 0)

/** How much changed, from the notes themselves. */
const Size = ({ note }) => (
  <ul className="note-size" aria-label="How much changed">
    {COUNTED.filter(([k]) => count(note[k])).map(([k, word]) => <li key={k}><strong>{count(note[k])}</strong> {word}</li>)}
  </ul>
)

export function PatchNotes() {
  return (
    <article className="page notes-page">
      <PageHead kicker="What’s New" title="The story so far.">
        <p>What each release of Reflux made better, newest first. What may come next is on the <Link to="/roadmap" viewTransition>roadmap</Link>, and how to join testing is on the <Link to="/testing" viewTransition>Beta page</Link>.</p>
      </PageHead>
      {!current && <p className="notice">The published build’s notes are on its <a href="https://github.com/Rifaque/reflux/releases" rel="noopener noreferrer">GitHub release</a>.</p>}
      <ol className="releases">
        {NOTES.map((note) => {
          const status = statusOf(note)
          const shots = SHOTS[note.slug]
          return (
            <li key={note.slug} id={`v-${note.version}`} className={`rel is-${status}${shots ? ' has-shots' : ''}`} data-reveal>
              <div className="rel-body">
                <Facts note={note} />
                <h2><Link to={`/patch-notes/${note.slug}`} viewTransition>{note.name.replace('Reflux ', '')}</Link></h2>
                <p className="lead">{note.summary}</p>
                {note.highlights?.length > 0 && <ul className="ticks">{note.highlights.slice(0, 3).map((h) => <li key={h}>{h}</li>)}</ul>}
                <div className="rel-foot"><Link to={`/patch-notes/${note.slug}`} className={status === 'earlier' ? 'more' : 'button ghost'} viewTransition>Read {shortName(note.version)} patch notes</Link><Size note={note} /></div>
              </div>
              {shots && <div className="stage stage-duo rel-shots"><Shot name={shots[0]} sizes="(max-width: 62rem) 90vw, 42rem" eager /><Shot name={shots[1]} sizes="(max-width: 62rem) 26vw, 12rem" /></div>}
            </li>
          )
        })}
      </ol>
      <ScreensNote />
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

/** One kind of change, by the part of Reflux it is in: each opens and closes on its own, and all of them at once. */
function Groups({ groups, open }) {
  const box = useRef(null)
  const [all, setAll] = useState(open)
  const [ready, setReady] = useState(false)
  useEffect(() => setReady(true), [])
  const every = () => { for (const d of box.current.querySelectorAll('details')) d.open = !all; setAll(!all) }
  return (
    <div ref={box} className="groups">
      {ready && groups.length > 1 && <button type="button" className="groups-all" onClick={every}>{all ? 'Close all' : 'Open all'}</button>}
      {groups.map((g) => (
        <details key={g.title} open={open}>
          <summary><h3>{g.title}</h3><span className="groups-count">{g.items.length} {g.items.length === 1 ? 'change' : 'changes'}</span></summary>
          <List items={g.items} />
        </details>
      ))}
    </div>
  )
}

/** Words that name a platform in an open issue, for the platform's own list of them. */
const NAMED = { 'Android phones': /android|phone/i, 'Android tablets': /android|tablet/i, 'Android TV and Google TV': /android tv|google tv|television|TVs?\b/i, 'Fire TV': /fire tv/i, Windows: /windows/i, Linux: /linux/i }

/** What changed on one platform alone, and the open issues that name it. */
function ByPlatform({ note }) {
  const items = note.platformChanges.map((g) => ({ ...g, id: g.platform.toLowerCase().replaceAll(' ', '-'), label: g.platform }))
  return (
    <Choice label="Platforms" className="by-platform" items={items}>
      {(g) => {
        const issues = (note.knownIssues ?? []).filter((i) => NAMED[g.platform]?.test(i.text) && !(i.fixedIn && released(i.fixedIn)))
        return (
          <>
            <h3>Only on {g.platform}</h3>
            <List items={g.items} />
            {issues.length > 0 && <><h3>Open issues that name it</h3><List items={issues.map((i) => i.text)} /></>}
          </>
        )
      }}
    </Choice>
  )
}

export function PatchNote() {
  const { slug } = useParams()
  const at = NOTES.findIndex((n) => n.slug === slug)
  if (at < 0) return <NotFound />
  const note = NOTES[at]
  const status = statusOf(note)
  const newer = NOTES[at - 1]
  const older = NOTES[at + 1]
  const sections = [
    ['highlights', 'Highlights', note.highlights?.length && <ol className="note-high">{note.highlights.map((h) => <li key={h}>{h}</li>)}</ol>],
    ['added', 'New features', note.added?.length && <Groups groups={note.added} open />],
    ['changed', 'Improvements and changes', note.changed?.length && <Groups groups={note.changed} open={false} />],
    ['fixed', 'Bug fixes', note.fixed?.length && <Groups groups={note.fixed} open={false} />],
    ['removed', 'Removed or replaced', note.removed?.length && <List items={note.removed} />],
    ['platforms', 'By platform', note.platformChanges?.length && <ByPlatform note={note} />],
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
      <Size note={note} />
      {status === 'upcoming' && <p className="notice">{note.name} is not released yet. It cannot be downloaded, and what is described here can still change.{current && <> The current release is <Link to={`/patch-notes/${current.slug}`} viewTransition>{current.name}</Link>.</>}</p>}
      <p className="note-actions">
        {status === 'current' && <Link to="/download" className="button" viewTransition>Download {shortName(note.version)}</Link>}
        {status !== 'current' && release.latest && <Link to="/download" className="button ghost" viewTransition>Download the current release</Link>}
        <Link to="/testing" className="more" viewTransition>About the beta</Link>
        <Link to="/docs" className="more" viewTransition>Documentation</Link>
      </p>
      {SHOTS[note.slug] && <><figure className="stage stage-duo topic-stage"><Shot name={SHOTS[note.slug][0]} eager sizes="(max-width: 62rem) 92vw, 60rem" /><Shot name={SHOTS[note.slug][1]} sizes="(max-width: 48rem) 28vw, 15rem" /></figure><ScreensNote /></>}
      {note.overview?.length > 0 && <div className="note-overview">{note.overview.map((p) => <p key={p}>{p}</p>)}</div>}
      {sections.length > 1 && <nav className="jump" aria-label="On this page">{sections.map(([id, title]) => <a key={id} href={`#${id}`}>{title}</a>)}</nav>}
      {sections.map(([id, title, body]) => <Row key={id} id={id} title={title} note={count(note[id]) && id !== 'platforms' ? `${count(note[id])} changes` : undefined}>{body}</Row>)}
      <nav className="note-pager" aria-label="Other releases">
        <Link to="/patch-notes" viewTransition>All patch notes</Link>
        {older && <Link to={`/patch-notes/${older.slug}`} rel="prev" viewTransition>Previous: {older.name}</Link>}
        {newer && <Link to={`/patch-notes/${newer.slug}`} rel="next" viewTransition>Next: {newer.name}</Link>}
      </nav>
    </article>
  )
}
