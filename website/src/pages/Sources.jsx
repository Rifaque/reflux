import { Link } from 'react-router-dom'
import { PageHead, Row } from '../components.jsx'
import { Choice } from '../show/Choice.jsx'
import { ScreensNote, Shot } from '../show/Shot.jsx'
import { SourceMap } from '../show/SourceMap.jsx'
import { SOURCES } from '../sources.js'

const HALF = '(max-width: 62rem) 92vw, 42rem'

export default function Sources() {
  return (
    <article className="page sources-page">
      <PageHead kicker="Sources" title="Wherever your media lives, one library.">
        <p>A source is a place your films and shows already are. Add as many as you like: Reflux makes one library of them, and leaves every file where it is.</p>
      </PageHead>
      <SourceMap />

      <section className="scene scene-inner" aria-labelledby="kinds">
        <div className="scene-copy"><h2 id="kinds">Five kinds of place.</h2><div className="scene-text"><p>What each needs, what Reflux reads from it, and what stays in its hands.</p></div></div>
        <Choice label="Kinds of source" className="kinds" linked items={SOURCES} tab={(s) => s.short}>
          {(s) => (
            <div className="kind">
              <div className="kind-say"><h3>{s.name}</h3><p className="lead">{s.what}</p><p><Link to={`/sources/${s.id}`} className="more" viewTransition>{s.short} in Reflux</Link></p></div>
              <dl className="kind-facts">
                <div><dt>Adding it</dt><dd>{s.how}</dd></div>
                <div><dt>What Reflux reads</dt><dd>{s.reads}</dd></div>
                <div><dt>What stays its own</dt><dd>{s.keeps}</dd></div>
                <div><dt>Good to know</dt><dd>{s.limits}</dd></div>
              </dl>
            </div>
          )}
        </Choice>
      </section>

      <section className="scene scene-side" aria-labelledby="control">
        <div className="scene-copy" data-reveal>
          <h2 id="control">You decide what is in it.</h2>
          <div className="scene-text">
            <p>Leave a source, or one library on a server, out of your library without disconnecting it. It stays under Sources, where you can still open it and play from it, and what you watched is kept.</p>
            <p>Reflux never renames, moves, or changes your files.</p>
            <p><Link to="/docs/sources" className="more" viewTransition>Adding and managing sources</Link></p>
          </div>
        </div>
        <div className="scene-figure" data-reveal><figure className="stage stage-stack"><Shot name="desktop-sources" sizes={HALF} /><Shot name="desktop-add" sizes="(max-width: 62rem) 60vw, 26rem" /></figure></div>
      </section>
      <ScreensNote />

      <Row id="trakt" title="And Trakt?" note="An integration, not a source">
        <p>Trakt is not a place your media lives: it is an online film and TV database. Your servers describe their own titles, and files bring the artwork kept beside them. Trakt fills in what neither has. Reflux asks it with the title alone, uses no Trakt account, and you can turn it off.</p>
        <p><Link to="/docs/library" className="more" viewTransition>How titles are recognised</Link></p>
      </Row>
      <Row id="follows" title="What follows you, and what stays">
        <p><strong>Through Jellyfin or Plex</strong>, your place in a film and what you have watched follow you: every device asks the same server.</p>
        <p><strong>From folders and shares</strong>, progress stays on the device you watched on, as do profiles, favourites, and choices. There is no Reflux account to carry them.</p>
      </Row>
    </article>
  )
}
