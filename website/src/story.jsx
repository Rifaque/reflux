// The exploded view of Reflux's Home (docs/roadmap/v1-completion/stage-1/WEBSITE-REDESIGN-PLAN.md, section 5; AC-WEB-04-*).
// Every layer is a rectangle cut from one capture of the application (scripts/make-layers.py), so the layers placed
// where they were cut are the capture itself. Scroll takes them apart (CSS scroll-driven animation, no script) and puts
// them back; script only adds a small pointer parallax. Without scroll timelines, with reduced motion, or without
// script, the whole section is the assembled picture and the steps in writing, each with its part of the capture.
import './story.css'
import { useEffect, useRef } from 'react'
import { Link } from 'react-router-dom'
import manifest from './layers.json'
import { Shot } from './components.jsx'

/** What each part is, in the order the page walks through them; `layers` are the manifest layers that make the part. */
export const STEPS = [
  {
    id: 'whole', title: 'Reflux, as it opens.', layers: [],
    text: 'This is Home on a tablet: a sidebar, the film you were watching, and the row you left. Scroll, and it comes apart into the pieces it is made of.',
  },
  {
    id: 'nav', title: 'Navigation', layers: ['nav'], picture: 'step-nav',
    text: 'Everywhere you go, in one place. On a desktop or a large tablet it is a sidebar that shrinks to icons with a click or a controller’s Start; on a phone it is a bar under your thumb, and on a television the rail opens with Left.',
  },
  {
    id: 'art', title: 'Artwork', layers: ['art'], picture: 'step-art',
    text: 'The backdrop is the film’s own artwork, from your server or the files beside your video. Reflux fills the screen with it and keeps the words on top readable.',
  },
  {
    id: 'details', title: 'Title, details and actions', layers: ['title', 'meta', 'actions'], picture: 'step-details',
    text: 'What it is, when it was made, how long it runs and how much is left, a line about it, and the one thing to do next: here, Resume.',
  },
  {
    id: 'cards', title: 'Media cards', layers: ['row', 'card-1', 'card-2', 'card-3'], picture: 'step-cards',
    text: 'Posters and stills, with a line showing where you stopped. The row is the same on a remote, a controller, a mouse and a finger; only the way you move through it changes.',
  },
  {
    id: 'together', title: 'One Reflux.', layers: [],
    text: 'Put back together, it is the same Reflux on every screen, laid out for the one you are at.',
  },
]

const owner = (layerId) => STEPS.find((s) => s.layers.includes(layerId))?.id

/** Tilts the stack's layers a little with the pointer, by depth: a flat parallax that is exactly the capture at rest. */
function usePointerDepth(ref) {
  useEffect(() => {
    const el = ref.current
    if (!el || !window.matchMedia('(hover: hover) and (prefers-reduced-motion: no-preference)').matches) return undefined
    let frame = 0
    const move = (e) => {
      const box = el.getBoundingClientRect()
      const x = Math.max(-0.5, Math.min(0.5, (e.clientX - box.left) / box.width - 0.5))
      const y = Math.max(-0.5, Math.min(0.5, (e.clientY - box.top) / box.height - 0.5))
      cancelAnimationFrame(frame)
      frame = requestAnimationFrame(() => { el.style.setProperty('--px', x.toFixed(3)); el.style.setProperty('--py', y.toFixed(3)) })
    }
    const leave = () => { cancelAnimationFrame(frame); el.style.setProperty('--px', '0'); el.style.setProperty('--py', '0') }
    el.addEventListener('pointermove', move)
    el.addEventListener('pointerleave', leave)
    return () => { cancelAnimationFrame(frame); el.removeEventListener('pointermove', move); el.removeEventListener('pointerleave', leave) }
  }, [ref])
}

/** The exploded view: heading, the stage (stack and steps) and, on a phone, the phone's own capture. */
export default function Story() {
  const stack = useRef(null)
  usePointerDepth(stack)
  const { width, height } = manifest
  return (
    <section className="story" aria-labelledby="story-title">
      <div className="story-intro">
        <h2 id="story-title">Home, taken apart.</h2>
        <p className="lead">Every picture here is Reflux itself, cut into the parts it is made of. Nothing is drawn for this page.</p>
      </div>
      <div className="story-track">
        <div className="story-stage">
          <div className="story-phone"><Shot name="home-phone" alt="Reflux on an Android phone: Home, with Coffee Run to resume, two minutes left." /></div>
          <div className="story-stack" ref={stack}>
            <div className="stack-box">
              <div className="stack-3d" role="img" aria-label="Reflux’s Home on a tablet, shown whole and then taken apart: the sidebar, the artwork, the title with its details and actions, and a row of media cards.">
                <img className="layer layer-screen" src="/showcase/home-tablet.webp" srcSet="/showcase/home-tablet-1000.webp 1000w, /showcase/home-tablet.webp 2000w" sizes="(max-width: 62rem) 92vw, 64vw" width={width} height={height} alt="" fetchPriority="high" decoding="async" />
                {manifest.layers.map((l) => (
                  <span key={l.id} className={`layer layer-${l.id} owner-${owner(l.id)}`} aria-hidden="true">
                    <img src={`/showcase/layers/${l.id}.webp`} width={l.box[2] - l.box[0]} height={l.box[3] - l.box[1]} alt="" loading="lazy" decoding="async" />
                    <span className="tag">{l.label}</span>
                  </span>
                ))}
              </div>
            </div>
          </div>
          <ol className="story-steps">
            {STEPS.map((s) => (
              <li key={s.id} className={`step step-${s.id}`}>
                {s.picture && <img className="step-picture" src={`/showcase/layers/${s.picture}.webp`} width={manifest.steps[s.picture].box[2] - manifest.steps[s.picture].box[0]} height={manifest.steps[s.picture].box[3] - manifest.steps[s.picture].box[1]} alt="" loading="lazy" decoding="async" />}
                <div><h3>{s.title}</h3><p>{s.text}</p></div>
              </li>
            ))}
          </ol>
        </div>
      </div>
      <p className="story-after"><Link to="/features" className="more" viewTransition>Everything Reflux does</Link></p>
    </section>
  )
}
