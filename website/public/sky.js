// Home's movement (pilot/sky.js, made to start and stop with the page). Every scene is finished without it (src/home.css),
// and it stays off where less motion is asked for. It reads the scroll and sets transforms; it never takes the scroll over.
// Loaded in the head, so that Home's classes are set before the first paint; window.skyHome() starts it when the page is
// reached without a load, and returns how to stop it.
;(() => {
const root = document.documentElement
root.classList.add('js') // on every page: what only the script can open is folded away from the first paint
const calm = matchMedia('(prefers-reduced-motion: reduce)'), phone = matchMedia('(max-width: 700px)')
const room = matchMedia('(min-width: 701px) and (min-height: 560px)'), bench = matchMedia('(min-width: 1101px) and (min-height: 600px)')
const modes = () => {
  root.classList.toggle('live', !calm.matches)
  root.classList.toggle('pin', !calm.matches && room.matches)
  root.classList.toggle('hold', !calm.matches && bench.matches)
}
if (location.pathname === '/') modes() // before the first paint, so that nothing jumps

const clamp = (v) => Math.min(1, Math.max(0, v)), mix = (a, b, k) => a + (b - a) * k, ease = (k) => k * k * (3 - 2 * k)

let stop = () => {}
const start = () => {
  stop()
  if (!document.querySelector('.sky-home .story')) return
  const gone = new AbortController(), signal = gone.signal
  const $ = (q) => document.querySelector(q)
  const story = $('.story'), words = $('.words'), stage = $('.sofa .sky-scene'), set = $('.set'), talk = $('.sofa .talk'), apart = $('.apart'), sky = $('.sky')
  const names = [...document.querySelectorAll('.names li')], leaves = [0.54, 0.6, 0.6, 0.74, 0.8, 0.93] // when each part has come to rest
  const marks = { sofa: $('#sofa'), apart: $('#apart') }
  let m = {}, drawn = -1

  const top = (e) => e.getBoundingClientRect().top + scrollY
  const put = (e, name, v) => { v = String(Math.round(v * 1e4) / 1e4); if (e.style.getPropertyValue(name) !== v) e.style.setProperty(name, v) }

  function measure() {
    modes()
    const is = (name) => root.classList.contains(name), live = is('live'), pin = is('pin'), hold = is('hold')
    for (const e of [story, set, sky, apart, marks.sofa, marks.apart, ...document.querySelectorAll('.object')]) e.removeAttribute('style')
    set.classList.remove('moving', 'past', 'spoken'); talk.removeAttribute('style')
    m = { live, pin, hold, H: stage.clientHeight, vh: innerHeight }
    if (pin) {
      const H = m.H, W = set.offsetWidth, tall = W * 0.625
      m.from = words.getBoundingClientRect().bottom + scrollY - top(story) + Math.min(44, Math.max(28, H * 0.044))
      m.s1 = Math.min(1, (H - 48) / tall); m.y1 = (H - tall * m.s1) / 2
      // The television and its words are one group, in the middle of the window.
      const space = H - talk.offsetHeight - 72
      m.s2 = Math.min(0.86, (space - 80) / (W * 0.5625)); m.y2 = (space - W * 0.5625 * m.s2) / 2
      talk.style.setProperty('--foot', m.y2 + 'px')
      m.rise = Math.max(60, m.from - m.y1); m.change = m.rise + H * 0.28; m.shape = m.change + H * 0.3; m.tv = m.shape + H * 1.25
      story.style.height = H + m.tv + H * 0.65 + 'px'
      marks.sofa.style.top = m.tv + H * 0.1 + 'px'
    }
    if (hold) {
      m.open = m.vh * 1.5; apart.style.setProperty('--run', m.open + m.vh * 0.6 + 'px')
      marks.apart.style.top = m.open + m.vh * 0.15 + 'px'
    }
    m.story = top(story); m.apart = top(apart); m.last = root.scrollHeight - innerHeight
    m.object = $(phone.matches ? '.object.phone' : '.object.desktop'); m.objectTop = top(m.object); m.objectH = m.object.offsetHeight
    m.setTop = top(set); m.pan = Math.max(0, set.offsetWidth + 40 - innerWidth)
    drawn = -1; draw()
  }

  function draw() {
    const y = scrollY
    if (!m.live || y === drawn) return
    drawn = y
    const s = y - m.story
    if (m.pin) {
      // The window rises, rests with Home whole, and becomes a television with the same film on it.
      const up = clamp(s / m.rise), p = clamp((s - m.shape) / (m.tv - m.shape))
      const shape = ease(clamp((p - 0.25) / 0.45))
      set.classList.toggle('moving', p < 1); set.classList.toggle('past', s > m.change); stage.classList.toggle('told', p > 0.78)
      put(set, '--a', ease(clamp(p / 0.4))); put(set, '--m', shape); put(set, '--b', clamp((p - 0.65) / 0.35)); set.classList.toggle('spoken', p > 0.9)
      const scale = mix(mix(1, m.s1, up), m.s2, shape), at = mix(mix(m.from, m.y1, up), m.y2, shape)
      set.style.transform = `translate3d(0, ${at.toFixed(2)}px, 0) scale(${scale.toFixed(5)})`
    } else if (phone.matches) {
      // The film first; the television's own parts arrive over it as it slides past.
      const k = clamp((y + m.vh * 0.88 - m.setTop) / (m.vh * 0.66)), b = clamp((k - 0.3) / 0.5)
      set.classList.toggle('moving', b < 1); set.classList.toggle('spoken', b > 0.7); put(set, '--b', b)
      set.style.transform = `translate3d(${(-m.pan * (1 - ease(clamp((k - 0.25) / 0.7)))).toFixed(2)}px, 0, 0)`
    }
    const T = m.hold ? clamp((y - m.apart) / m.open) : clamp((y + m.vh * 0.72 - m.objectTop) / (m.vh * 0.22 + m.objectH * 0.5))
    put(m.object, '--T', T)
    names.forEach((li, i) => li.classList.toggle('on', !m.hold || T >= leaves[i]))
    // One slow look across the painting: open sky, the sea of clouds under the television, then the calm of the cloud bank.
    const tv = m.pin ? m.story + m.tv : m.setTop - m.vh * 0.3
    const stops = [[0, 0.02, 0], [tv, 0.3, 0.2], [m.apart, 0.62, 0.36], [Math.max(m.last, m.apart + 1), 0.98, 0.62]]
    let i = 0
    while (i < 2 && y > stops[i + 1][0]) i++
    const k = clamp((y - stops[i][0]) / Math.max(1, stops[i + 1][0] - stops[i][0]))
    put(sky, '--sx', mix(stops[i][1], stops[i + 1][1], k)); put(sky, '--sy', mix(stops[i][2], stops[i + 1][2], k))
  }

  let asked = 0
  addEventListener('scroll', () => { asked ||= requestAnimationFrame(() => { asked = 0; draw() }) }, { passive: true, signal })
  let wide = innerWidth, high = innerHeight
  addEventListener('resize', () => { // a phone's address bar comes and goes: that is not a new layout
    if (innerWidth === wide && phone.matches && Math.abs(innerHeight - high) < 160) return
    wide = innerWidth; high = innerHeight; measure()
  }, { signal })
  calm.addEventListener('change', measure, { signal })
  // The remote waits under the scene until the television has arrived: coming to it by keyboard brings the television.
  stage.addEventListener('focusin', () => { if (m.pin && scrollY < m.story + m.tv) scrollTo(0, m.story + m.tv + m.H * 0.1) }, { signal })
  addEventListener('load', measure, { signal })
  document.fonts.ready.then(() => { if (!signal.aborted) measure() })
  measure()
  stop = () => { gone.abort(); cancelAnimationFrame(asked); root.classList.remove('live', 'pin', 'hold'); stop = () => {} }
}
// On a first visit to Home the application's script is not loaded (scripts/prerender.mjs): the header's two menus,
// native disclosures, still close on Escape, with focus back where it was, and More closes on a click outside.
document.addEventListener('DOMContentLoaded', () => {
  if (document.querySelector('script[type="module"]')) return
  const open = () => [...document.querySelectorAll('.site-header details[open]')]
  addEventListener('keydown', (e) => { if (e.key === 'Escape') for (const d of open()) { d.open = false; d.querySelector('summary').focus() } })
  addEventListener('pointerdown', (e) => { for (const d of open()) if (d.matches('.more-menu') && !d.contains(e.target)) d.open = false })
})
window.skyHome = () => { start(); return () => stop() }
document.addEventListener('DOMContentLoaded', start)
})()
