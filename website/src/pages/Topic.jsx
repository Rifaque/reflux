import { Link } from 'react-router-dom'
import { Matrix, PageHead, Row } from '../components.jsx'
import { PlatformPanel } from '../show/PlatformPanel.jsx'
import { ScreensNote, Shot } from '../show/Shot.jsx'
import { Inputs } from '../inputs.jsx'
import release from '../generated/release.json'
import { platformList, playsOn } from '../platforms.js'
import { TOPICS, topicsOf } from '../topics.js'

/** The pages beside this one, under the same index. */
function Siblings({ topic }) {
  const parent = { '/features': 'Features', '/platforms': 'Platforms', '/sources': 'Sources' }[topic.parent]
  return (
    <nav className="jump siblings" aria-label={`More under ${parent}`}>
      <Link to={topic.parent} viewTransition>All {parent.toLowerCase()}</Link>
      {topicsOf(topic.parent).filter((t) => t.path !== topic.path).map((t) => <Link key={t.path} to={t.path} viewTransition>{t.short}</Link>)}
    </nav>
  )
}

/** The topics under an index, as a list of links with what each says: the index pages end with it. */
export function TopicIndex({ parent, title }) {
  return (
    <Row id="pages" title={title}>
      <ul className="index topic-index">
        {topicsOf(parent).map((t) => (
          <li key={t.path}><Link to={t.path} viewTransition><span className="index-name">{t.short}</span><span className="index-line">{t.description}</span></Link></li>
        ))}
      </ul>
    </Row>
  )
}

function FeatureBody({ topic }) {
  return (
    <>
      <PageHead kicker="Features" title={topic.title}><p>{topic.lead}</p></PageHead>
      <figure className={`stage topic-stage${topic.shots.some((n) => n.startsWith('phone')) ? ' stage-duo' : ''}`}>
        {topic.shots.map((name, i) => <Shot key={name} name={name} eager={i === 0} sizes={name.startsWith('phone') ? '(max-width: 48rem) 28vw, 15rem' : '(max-width: 62rem) 92vw, 60rem'} />)}
      </figure>
      <ScreensNote />
      {topic.sections.map((s, i) => (
        <Row key={s.h} id={`t${i}`} title={s.h}>
          {s.p?.map((text) => <p key={text}>{text}</p>)}
          {s.list && <ul className="plain">{s.list.map((x) => <li key={x}>{x}</li>)}</ul>}
        </Row>
      ))}
      {topic.matrix === 'inputs' && <div className="feature-matrix"><Inputs /></div>}
      <p className="after">{topic.links.map(([to, label]) => <span key={to} className="topic-link"><Link to={to} className="more" viewTransition>{label}</Link></span>)}</p>
    </>
  )
}

function PlatformBody({ topic }) {
  const p = platformList(release.latest).find((x) => x.id === topic.platformId)
  const plays = playsOn(p)
  return (
    <>
      <PlatformPanel platform={p} head="h1" eager links={<><Link to={`/download#${p.id}`} className="button" viewTransition>Get it</Link><Link to={p.guide} className="more" viewTransition>Installation guide</Link></>} />
      <ScreensNote />
      <Row id="notes" title="Good to know"><p>{p.notes}</p></Row>
      <Row id="plays" title="What it plays">
        {plays
          ? <><Matrix label={`What ${p.name} plays`} columns={plays.columns} rows={plays.rows} /><p className="muted small after">* Not decoded by that device. When the file is on a Jellyfin server, Reflux asks the server to convert only that part. This is what was seen playing on physical devices and the Google TV emulator, and nothing more.</p></>
          : <p>Linux plays what its libmpv was built with, so it varies by distribution. Reflux does not claim a format on Linux that has not been seen playing.</p>}
      </Row>
      <p className="after">
        <span className="topic-link"><Link to={p.guide} className="more" viewTransition>Install guide</Link></span>
        <span className="topic-link"><Link to="/download" className="more" viewTransition>Download</Link></span>
        <span className="topic-link"><Link to="/platforms" className="more" viewTransition>All platforms</Link></span>
      </p>
    </>
  )
}

function SourceBody({ topic }) {
  const s = topic.source
  return (
    <>
      <PageHead kicker="Sources" title={s.name}><p>{s.what}</p></PageHead>
      <figure className="stage topic-stage"><Shot name="desktop-add" eager sizes="(max-width: 62rem) 92vw, 60rem" /></figure>
      <ScreensNote />
      <Row id="adding" title="Adding it"><p>{s.how}</p></Row>
      <Row id="reads" title="What Reflux reads"><p>{s.reads}</p><p>{s.keeps}</p></Row>
      <Row id="know" title="Good to know"><p>{s.limits}</p></Row>
      <Row id="library" title="In your library"><p>Its titles join your one library: the same film here and on another source is one film, with every copy a version. Left out of your library, it stays under Sources, and what you watched is kept. Reflux never renames, moves, or changes your files.</p></Row>
      <p className="after">
        <span className="topic-link"><Link to="/docs/sources" className="more" viewTransition>Adding and managing sources</Link></span>
        <span className="topic-link"><Link to="/sources" className="more" viewTransition>All sources</Link></span>
      </p>
    </>
  )
}

/** One page beneath Features, Platforms, or Sources. */
export default function Topic({ path }) {
  const topic = TOPICS.find((t) => t.path === path)
  return (
    <article className="page topic-page">
      <Siblings topic={topic} />
      {topic.platformId ? <PlatformBody topic={topic} /> : topic.source ? <SourceBody topic={topic} /> : <FeatureBody topic={topic} />}
    </article>
  )
}
