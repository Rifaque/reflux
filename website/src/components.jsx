import { Link, useLocation } from 'react-router-dom'
import { useEffect, useRef } from 'react'
import release from './generated/release.json'
import showcase from './showcase.json'
import { TIMELINE } from './beta.js'
import { channelOf } from './availability.js'
import { FOOTER, PRIMARY, secondary } from './nav.js'

/** The Reflux mark, in the colour of the text around it. Decorative unless given a label. */
export function Mark({ className = 'mark', label }) {
  const { viewBox, d } = release.brand.mark
  return (
    <svg className={className} viewBox={viewBox} role={label ? 'img' : undefined} aria-label={label} aria-hidden={label ? undefined : 'true'} focusable="false">
      <path fill="currentColor" fillRule="evenodd" d={d} />
    </svg>
  )
}

/** Mark and wordmark together: the site's name in the header. */
export function Lockup({ className = 'lockup' }) {
  const { viewBox, d } = release.brand.lockup
  return (
    <svg className={className} viewBox={viewBox} role="img" aria-label="Reflux" focusable="false">
      <path fill="currentColor" fillRule="evenodd" d={d} />
    </svg>
  )
}

/** A real Reflux screen, rendered from the app (docs/release/WEBSITE.md, "Product images"). */
export function Shot({ name, alt, className = '', eager = false, small = false }) {
  const [width, height] = showcase.images[name]
  return (
    <img
      className={`shot ${className}`}
      src={`/showcase/${name}.webp`}
      srcSet={small ? `/showcase/${name}-1000.webp 1000w, /showcase/${name}.webp ${width}w` : undefined}
      sizes={small ? '(max-width: 40rem) 132vw, (max-width: 90rem) 85vw, 1200px' : undefined}
      width={width}
      height={height}
      alt={alt}
      loading={eager ? 'eager' : 'lazy'}
      decoding="async"
      fetchPriority={eager ? 'high' : undefined}
    />
  )
}

/** RSX Develops, the maker and publisher of Reflux: its own wordmark, as its brand guidelines ask (design/brand/publisher). */
export function Publisher({ className = 'publisher' }) {
  return (
    <a className={className} href="https://rsxdevelops.dev" rel="noopener noreferrer">
      <span className="publisher-label">Made by</span>
      <img src="/brand/rsx-develops-wordmark.png" srcSet="/brand/rsx-develops-wordmark.png 1x, /brand/rsx-develops-wordmark-2x.png 2x" width="124" height="17" alt="RSX Develops" loading="lazy" decoding="async" />
    </a>
  )
}

/** An outside link: always HTTPS, never told where it came from. */
export function Out({ href, children, className }) {
  return <a className={className} href={href} rel="noopener noreferrer">{children}</a>
}

/** The bar every page has: four pages, a "More" disclosure, and the one action. Below 62 rem the links are a sheet. Both
 *  disclosures are native `<details>`, so they open without script; script adds Escape, a click outside, and focus's return. */
export function Header() {
  const sheet = useRef(null)
  const more = useRef(null)
  const { pathname } = useLocation()
  const secondaryLinks = secondary(release.latest?.version)
  const within = (to) => pathname === to || pathname.startsWith(`${to}/`)
  const moreCurrent = secondaryLinks.some(([to]) => within(to))
  // A page chosen from either closes it; so does Escape, which gives focus back to the control that opened it.
  useEffect(() => { for (const el of [sheet.current, more.current]) if (el) el.open = false }, [pathname])
  useEffect(() => {
    const close = (el, focus) => { if (el?.open) { el.open = false; if (focus) el.querySelector('summary').focus() } }
    const key = (e) => { if (e.key === 'Escape') { close(sheet.current, true); close(more.current, true) } }
    const outside = (e) => { if (more.current && !more.current.contains(e.target)) close(more.current, false) }
    const leave = (e) => { if (more.current && more.current.open && !more.current.contains(e.relatedTarget) && e.relatedTarget) close(more.current, false) }
    document.addEventListener('keydown', key)
    document.addEventListener('pointerdown', outside)
    more.current?.addEventListener('focusout', leave)
    const detail = more.current
    return () => { document.removeEventListener('keydown', key); document.removeEventListener('pointerdown', outside); detail?.removeEventListener('focusout', leave) }
  }, [])
  // The page itself is marked as the page; a page beneath it marks its section.
  const link = ([to, label]) => <Link key={to} to={to} className={within(to) ? 'active' : undefined} aria-current={pathname === to ? 'page' : within(to) ? 'true' : undefined} viewTransition>{label}</Link>
  return (
    <header className={`site-header${pathname === '/' ? ' over-sky' : ''}`}>
      <div className="site-bar">
        <Link to="/" className="home-link" aria-label="Reflux home" viewTransition><Lockup /></Link>
        <nav className="nav-wide" aria-label="Main">
          {PRIMARY.map(link)}
          <details className={`more-menu${moreCurrent ? ' has-current' : ''}`} ref={more}>
            <summary>More</summary>
            <div className="more-list">{secondaryLinks.map(link)}</div>
          </details>
        </nav>
        <Link to="/download" className="button small nav-cta" viewTransition>Get Reflux</Link>
        <details className="nav-menu" ref={sheet}>
          <summary aria-label="Menu"><span aria-hidden="true" className="burger" /></summary>
          <nav aria-label="Menu">
            {PRIMARY.map(link)}
            {secondaryLinks.map(link)}
            <Link to="/download" className="button big sheet-cta" viewTransition>Get Reflux</Link>
          </nav>
        </details>
      </div>
    </header>
  )
}

export function Footer() {
  const status = release.latest ? `Reflux ${release.latest.version}${{ beta: ', in beta', 'release candidate': ', a release candidate', release: '' }[channelOf(release.latest.version)]}` : `Reflux ${release.version}, in development`
  return (
    <footer className="site-footer">
      <div className="footer-grid">
        <div className="footer-brand">
          <Lockup className="lockup footer-lockup" />
          <p>Your media, played well.</p>
          <p className="muted small">{status}.</p>
          <Publisher />
        </div>
        {FOOTER.map(([title, links]) => (
          <nav key={title} aria-label={title}>
            <h2>{title}</h2>
            {links.map(([to, label]) => <Link key={to} to={to} viewTransition>{label}</Link>)}
            {title === 'Help' && <Out href="https://github.com/Rifaque/reflux">Source code</Out>}
          </nav>
        ))}
      </div>
      <p className="footer-fine muted small">
        Copyright © 2026 RSX Develops. Reflux is free and open-source software under the <Link to="/license">GNU GPL, version 3 or later</Link>; the
        components it is built with keep their own licenses. Film artwork shown on this site is from the Blender Foundation's open films, used
        under Creative Commons licenses (<Link to="/credits">film credits</Link>, <Link to="/legal/third-party#artwork">other artwork</Link>).
      </p>
    </footer>
  )
}

/** A page's opening: what it is, in the biggest words on it, and one paragraph. */
export function PageHead({ kicker, title, children }) {
  return (
    <header className="page-head">
      {kicker && <p className="kicker">{kicker}</p>}
      <h1>{title}</h1>
      {children && <div className="lead">{children}</div>}
    </header>
  )
}

/** A section of a page: its heading to one side, what it says to the other, a hairline above both. */
export function Row({ id, title, note, children, className = '' }) {
  return (
    <section className={`row ${className}`} aria-labelledby={id}>
      <div className="row-head"><h2 id={id}>{title}</h2>{note && <p className="muted small">{note}</p>}</div>
      <div className="row-body">{children}</div>
    </section>
  )
}

/** A table that becomes a list of its rows where it would not fit. The roles keep it a table to a screen reader either way. */
export function Matrix({ label, columns, rows, className = '' }) {
  return (
    <table className={`matrix ${className}`} role="table" aria-label={label}>
      <thead role="rowgroup"><tr role="row">{columns.map((c) => <th key={c} scope="col" role="columnheader">{c}</th>)}</tr></thead>
      <tbody role="rowgroup">
        {rows.map(([name, ...cells]) => (
          <tr key={name} role="row">
            <th scope="row" role="rowheader">{name}</th>
            {cells.map((cell, i) => <td key={columns[i + 1]} role="cell" data-label={columns[i + 1]}>{cell}</td>)}
          </tr>
        ))}
      </tbody>
    </table>
  )
}

/** The project's current state, said the same way everywhere. */
export function Status() {
  const latest = release.latest
  if (!latest) return <span className="status">In development, beta coming</span>
  // A pre-release (x.y.z-beta.n) is a beta in testing, never presented as the release.
  return latest.version.includes('-')
    ? <Link to="/testing" className="status" viewTransition>{`${channelOf(latest.version) === 'beta' ? 'Beta' : 'Release candidate'} ${latest.version}, testing now`}</Link>
    : <span className="status">{`Reflux ${latest.version} is available`}</span>
}

/** The steps from the beta to 1.0 (src/beta.js): those done have happened, the rest are a plan. */
export function Timeline() {
  return (
    <ol className="timeline">
      {TIMELINE.map(([when, what, text, done]) => (
        <li key={what} className={done ? 'done' : undefined}>
          <span className="timeline-when">{when}</span>
          <h3>{what}</h3>
          <p>{text}</p>
        </li>
      ))}
    </ol>
  )
}
