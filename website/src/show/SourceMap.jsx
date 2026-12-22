import { useState } from 'react'

const PLACES = [
  ['folders', 'A folder', 'This computer', ['gran-dillama', 'llama-drama', 'charge']],
  ['jellyfin', 'Jellyfin', 'Living Room server', ['charge', 'hero']],
  ['plex', 'Plex', 'Study server', ['glass-half']],
  ['smb', 'SMB', 'The NAS', ['wing-it', 'hero']],
  ['webdav', 'WebDAV', 'Web share', ['glass-half']],
]
const FILMS = [['gran-dillama', 'Caminandes: Gran Dillama'], ['llama-drama', 'Caminandes: Llama Drama'], ['charge', 'Charge'], ['glass-half', 'Glass Half'], ['hero', 'Hero'], ['wing-it', 'Wing It!']]
const NUMBERS = ['No', 'One', 'Two', 'Three', 'Four', 'Five']

/**
 * Five places and the one library they make. Each can be taken away and brought back: its films stay, and say that they are
 * away unless another place has them too. It is a picture of how Reflux behaves (docs/product/PRODUCT.md), not the application.
 */
export function SourceMap() {
  const [away, setAway] = useState([])
  const [near, setNear] = useState(null)
  const flip = (id) => setAway((a) => (a.includes(id) ? a.filter((x) => x !== id) : [...a, id]))
  const holds = (film) => PLACES.filter(([, , , films]) => films.includes(film))
  const here = FILMS.filter(([id]) => holds(id).some(([p]) => !away.includes(p))).length
  const connected = PLACES.length - away.length
  const said = connected === 0
    ? 'Everything is away. Your library is still here, waiting with you.'
    : away.length === 0
      ? 'Six films from five places. Three of them are on two places each, and are one film each.'
      : `${NUMBERS[connected]} of five places connected: all six films stay in the library, and ${here === 6 ? 'every one can be played' : `${here} can be played`}.`
  return (
    <div className="map" data-reveal>
      <div className="map-places" role="group" aria-label="Places. Press one to take it away or bring it back.">
        {PLACES.map(([id, name, where, films]) => (
          <button key={id} type="button" className={`map-place${near && films.includes(near) ? ' is-near' : ''}`} aria-pressed={!away.includes(id)} onClick={() => flip(id)}>
            <span><strong>{name}</strong><span className="map-where">{where}</span></span>
            <span className="map-state">{away.includes(id) ? 'Away' : 'Connected'}</span>
          </button>
        ))}
      </div>
      <svg className="map-lines" viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true" focusable="false">
        {PLACES.map(([id], i) => <path key={id} className={away.includes(id) ? 'is-away' : undefined} vectorEffect="non-scaling-stroke" d={`M0 ${10 + i * 20} C 55 ${10 + i * 20}, 45 50, 100 50`} />)}
      </svg>
      <div className="map-library">
        <p className="map-title">One library</p>
        <ul>
          {FILMS.map(([id, title]) => {
            const copies = holds(id)
            const left = copies.filter(([p]) => !away.includes(p))
            return (
              <li key={id} className={left.length ? undefined : 'is-away'} onPointerEnter={() => setNear(id)} onPointerLeave={() => setNear(null)}>
                <picture>
                  <source type="image/avif" srcSet={`/screens/poster-${id}-200.avif 200w, /screens/poster-${id}-360.avif 360w`} sizes="(max-width: 48rem) 28vw, 10rem" />
                  <img src={`/screens/poster-${id}-360.webp`} width="360" height="540" alt="" loading="lazy" decoding="async" />
                </picture>
                <span className="map-film">{title}</span>
                <span className="map-copies">{left.length === 0 ? 'Away' : left.length === 1 ? left[0][0] === 'folders' ? 'In a folder' : `On ${left[0][1]}` : `${left.length} versions`}</span>
              </li>
            )
          })}
        </ul>
      </div>
      <p className="map-said" role="status">{said}</p>
      <p className="demo-note">Try it: press a place to take it away. This is a drawing of how Reflux behaves, not the application.</p>
    </div>
  )
}
