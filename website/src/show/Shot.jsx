import screens from '../screens.json'
import { beta4Out, beta5Out } from '../released.js'

const at = (name, w, ext) => `/screens/${name}-${w}.${ext}`

/**
 * A real Reflux screen (src/screens.json lists every one: what it shows, how it was taken, of which version). [frame] is
 * what stands around it: a window's or a tablet's hairline, a phone's edge, or a television's. [sizes] is how wide the
 * page draws it, so that the browser takes the smallest file that is sharp there.
 */
export function Shot({ name, alt, sizes = '(max-width: 48rem) 92vw, 60rem', eager = false, className = '' }) {
  const s = screens.images[name]
  if (!s) throw new Error(`no screen named ${name} in src/screens.json`)
  return (
    <span className={`shot shot-${s.form} ${className}`}>
      <picture>
        <source type="image/avif" srcSet={s.widths.map((w) => `${at(name, w, 'avif')} ${w}w`).join(', ')} sizes={sizes} />
        <img src={at(name, s.width, 'webp')} width={s.width} height={s.height} alt={alt ?? s.alt} loading={eager ? 'eager' : 'lazy'} decoding="async" fetchPriority={eager ? 'high' : undefined} />
      </picture>
    </span>
  )
}

/** Screens of a build that is not out yet are said to be that, on every page that shows them. */
export function ScreensNote({ children }) {
  return (
    <p className="screens-note">
      {beta5Out ? 'The screens are Reflux Beta 5.' : 'The screens are Reflux Beta 5, which is not released yet.'} {children}
      {' '}The films on them are Blender open movies (<a href="/credits">credits</a>); Reflux comes with no films.
    </p>
  )
}

/** What Beta 4 adds is marked as that until its record is published. */
export const Beta4 = () => <span className={`chip ${beta4Out ? 'chip-beta' : 'chip-coming'}`}>{beta4Out ? 'New in Beta 4' : 'Coming in Beta 4'}</span>
