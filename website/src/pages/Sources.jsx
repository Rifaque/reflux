import { Link } from 'react-router-dom'
import { PageHead, Row } from '../components.jsx'
import { SOURCES } from '../sources.js'
import { TopicIndex } from './Topic.jsx'

export default function Sources() {
  return (
    <article className="page">
      <PageHead kicker="Sources" title="Wherever your media lives, one library.">
        <p>Add as many sources as you like. The same film on two of them is one film in Reflux, with every copy as a version. A source that goes away keeps its titles in your library until it comes back.</p>
      </PageHead>
      <div className="source-list">
        {SOURCES.map((s) => (
          <section key={s.id} className="source" aria-labelledby={s.id}>
            <h2 id={s.id}><Link to={`/sources/${s.id}`} viewTransition>{s.name}</Link></h2>
            <div className="source-body">
              <p className="source-what">{s.what}</p>
              <dl>
                <div><dt>Adding it</dt><dd>{s.how}</dd></div>
                <div><dt>Good to know</dt><dd>{s.limits}</dd></div>
              </dl>
            </div>
          </section>
        ))}
      </div>
      <Row id="metadata" title="Names, descriptions, and artwork">
        <p>Your servers describe their own titles, and files bring the artwork kept beside them. Trakt, an online film and TV database, fills in what neither has: Reflux asks it with the title alone, uses no Trakt account, and you can turn it off.</p>
        <p><Link to="/docs/library" className="more" viewTransition>How titles are recognised</Link></p>
      </Row>
      <Row id="control" title="You decide what is in your library">
        <p>Each source, and each library on a server, can be left out of your library without disconnecting it: it stays under Sources, where you can still open it and play from it, and what you watched is kept. Reflux never renames, moves, or changes your files.</p>
        <p><Link to="/docs/sources" className="more" viewTransition>Adding and managing sources</Link></p>
      </Row>
      <TopicIndex parent="/sources" title="One page for each" />
    </article>
  )
}
