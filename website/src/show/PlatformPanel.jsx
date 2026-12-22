import { Link } from 'react-router-dom'
import { SHOWN } from '../platforms.js'
import { PLATFORMS, State } from '../downloads.jsx'
import { actionsFor } from '../inputs.jsx'
import { Beta4, Shot } from './Shot.jsx'

const SIZES = { wide: '(max-width: 62rem) 90vw, 50rem', second: '(max-width: 62rem) 60vw, 28rem', phone: '(max-width: 48rem) 30vw, 14rem' }

/** Reflux on one platform: its screens, what it is like there, and what to do next. `head` is the heading's element. */
export function PlatformPanel({ platform: p, head: H = 'h2', eager = false, links }) {
  const s = SHOWN[p.id]
  const state = PLATFORMS.find((x) => x.id === p.id).state
  const Sub = H === 'h1' ? 'h2' : 'h3'
  const [first, second] = s.shots
  const phone = second.startsWith('phone')
  return (
    <div className="plat">
      <figure className={`stage ${phone ? 'stage-duo' : 'stage-stack'}`}>
        <Shot name={first} sizes={SIZES.wide} eager={eager} />
        <Shot name={second} sizes={phone ? SIZES.phone : SIZES.second} />
        <figcaption>{s.caption}</figcaption>
      </figure>
      <div className="plat-say">
        <p className="plat-name">{p.name} <State state={state} /></p>
        <H>{s.title}</H>
        <p className="lead">{s.lead}</p>
        <p className="actions">{links}</p>
      </div>
      <div className="plat-facts">
        <section><Sub>What it does here</Sub><ul className="ticks">{s.does.map((x) => <li key={x}>{x}</li>)}{s.later.map((x) => <li key={x}>{x} <Beta4 /></li>)}</ul></section>
        <section><Sub>In your hand</Sub><dl className="hand hand-short">{actionsFor(s.hand).slice(0, 4).map(([to, how]) => <div key={to}><dt>{to}</dt><dd>{how}</dd></div>)}</dl></section>
        <section><Sub>Before you start</Sub><p>{p.needs}. {p.from}.</p><ul className="plain">{s.limits.map((x) => <li key={x}>{x}</li>)}</ul><p><Link to={p.guide} className="more" viewTransition>Installation guide<span className="visually-hidden"> for {p.name}</span></Link></p></section>
      </div>
    </div>
  )
}
