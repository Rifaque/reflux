// Who made the films on Home, from pilot/media/manifest.json, the record of every picture's source and licence.
import manifest from '../../pilot/media/manifest.json'
import { Out, PageHead } from '../components.jsx'
import { Link } from 'react-router-dom'

const licence = (name) => <Out href={manifest.terms.licences[name]}>{name.replace('CC BY', 'Creative Commons Attribution')}</Out>
const time = (seconds) => `${Math.floor(seconds / 60)}:${String(Math.floor(seconds % 60)).padStart(2, '0')}`

export default function Credits() {
  return (
    <article className="page">
      <PageHead kicker="Film credits" title="The films on screen.">
        <p>Reflux plays the films and shows you already have. It does not include, sell or distribute any. The films on this site are open movies from the Blender Foundation and the people named below, shown to demonstrate the application.</p>
      </PageHead>
      <p>They are free to use, with credit, under Creative Commons licences. Reflux cropped, scaled or cut out each picture. Inside the application’s screens, Reflux also shades them and sets its own text over them, as it does with any film. None of these people or organisations endorses Reflux. The films’ logos are not used; titles are Reflux’s own text.</p>
      {manifest.films.map((film) => (
        <section key={film.key} className="credits-film" aria-labelledby={film.key}>
          <h2 id={film.key}><Out href={film.page}>{film.title}</Out> <span className="muted small">{film.year}</span></h2>
          <p className="muted">{film.attribution}</p>
          <ul>
            {manifest.art.filter((art) => manifest.sources[art.source].film === film.key).map((art) => {
              const source = manifest.sources[art.source]
              return (
                <li key={art.file}>
                  <p><strong>{source.title}</strong>{'at' in art && `, at ${time(art.at)}`}</p>
                  <p>By {source.creator}. Rights: {source.rightsHolder}. {licence(source.licence)}.</p>
                  <p><Out href={source.page}>Source</Out>. {art.changes} by Reflux.{art.excluded && ` ${art.excluded}.`}</p>
                </li>
              )
            })}
          </ul>
        </section>
      ))}
      <p className="after">The other pictures of Reflux on this site show more open films; their credits are on <Link to="/legal/third-party#artwork">Third-party notices</Link>.</p>
    </article>
  )
}
