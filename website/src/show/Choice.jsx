import { useEffect, useId, useRef, useState } from 'react'

/**
 * Choose one of several and see it: a list of tabs, and a panel for each. Without script every panel is on the page, one
 * under another (show.css hides the others only under html.js, which public/sky.js sets before the first paint). Arrows, Home
 * and End move between tabs. With [linked], an address that ends in a tab's id opens it, and choosing one changes the address.
 */
export function Choice({ label, items, className = '', linked = false, start = 0, tab, children, onChoose }) {
  const base = useId()
  const [at, setAt] = useState(start)
  const list = useRef(null)
  const panels = useRef(null)
  useEffect(() => {
    if (!linked) return undefined
    // The address may name a tab, or something inside one: its tab is opened, and the page brought to it.
    const read = () => {
      const id = decodeURIComponent(location.hash.slice(1))
      const inside = id && document.getElementById(id)
      const panel = inside && inside.closest('.choice-panel')
      const i = panel && panel.parentElement === panels.current ? [...panels.current.children].indexOf(panel) : -1
      if (i < 0) return
      setAt(i)
      if (inside !== panel) requestAnimationFrame(() => inside.scrollIntoView())
    }
    read()
    addEventListener('hashchange', read)
    return () => removeEventListener('hashchange', read)
  }, [linked, items])
  useEffect(() => { if (!linked || !location.hash) setAt(start) }, [start, linked])
  const choose = (i, focus) => {
    setAt(i)
    onChoose?.(i)
    if (linked) history.replaceState(history.state, '', `#${items[i].id}`)
    const button = list.current?.children[i]
    if (focus) button?.focus()
    // A long row of tabs brings the chosen one into sight, without moving the page.
    if (button && list.current.scrollWidth > list.current.clientWidth) list.current.scrollTo({ left: button.offsetLeft - (list.current.clientWidth - button.offsetWidth) / 2, behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth' })
  }
  const key = (e) => {
    const step = { ArrowRight: 1, ArrowDown: 1, ArrowLeft: -1, ArrowUp: -1 }[e.key]
    const next = step ? (at + step + items.length) % items.length : e.key === 'Home' ? 0 : e.key === 'End' ? items.length - 1 : null
    if (next === null) return
    e.preventDefault()
    choose(next, true)
  }
  return (
    <div className={`choice ${className}`}>
      <div className="choice-tabs" role="tablist" aria-label={label} ref={list} onKeyDown={key}>
        {items.map((x, i) => (
          <button key={x.id} type="button" role="tab" id={`${base}-t${i}`} aria-controls={`${base}-p${i}`} aria-selected={i === at} tabIndex={i === at ? 0 : -1} onClick={() => choose(i)}>
            {tab ? tab(x) : x.label}
          </button>
        ))}
      </div>
      <div className="choice-panels" ref={panels}>
        {items.map((x, i) => (
          <div key={x.id} id={linked ? x.id : undefined} className={`choice-panel${i === at ? ' is-on' : ''}`}>
            <div role="tabpanel" id={`${base}-p${i}`} aria-labelledby={`${base}-t${i}`} tabIndex={-1}>{children(x, i === at, (n) => choose(n))}</div>
          </div>
        ))}
      </div>
    </div>
  )
}
