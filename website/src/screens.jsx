// One library, five kinds of screen: the same Reflux laid out for each, chosen from a rail drawn as Reflux's own is (one
// lit shape that moves to where you are, with a bar at its leading edge). ARIA tabs; without script the first is shown
// and the Platforms page has the rest. Every picture is a capture of the platform it stands for.
import { useId, useState } from 'react'
import { Shot } from './components.jsx'

const icons = {
  desktop: 'M3 5h18v11H3zM9 20h6M12 16v4',
  phone: 'M8 3h8a1.5 1.5 0 0 1 1.5 1.5v15A1.5 1.5 0 0 1 16 21H8a1.5 1.5 0 0 1-1.5-1.5v-15A1.5 1.5 0 0 1 8 3zM11 18.2h2',
  tablet: 'M4.5 4.5h15A1.5 1.5 0 0 1 21 6v12a1.5 1.5 0 0 1-1.5 1.5h-15A1.5 1.5 0 0 1 3 18V6a1.5 1.5 0 0 1 1.5-1.5zM10.5 16.5h3',
  tv: 'M3 4.5h18v12H3zM8 20h8',
  fire: 'M3 4.5h18v12H3zM8 20h8M10.5 8l4 2.5-4 2.5z',
}

const SCREENS = [
  {
    id: 'tv', label: 'Android TV', title: 'Everything from the remote.',
    text: 'Left for the navigation, Menu for a quick view. What you are watching is in the home screen’s Watch Next row too. This picture is from the Google TV emulator.',
    shots: [{ name: 'focus-tv', alt: 'Reflux on a TV: the Movies grid, with the remote’s focus on Sintel.' }],
  },
  {
    id: 'fire', label: 'Fire TV', title: 'At home on Fire OS.',
    text: 'The same Reflux as on every other television, through Amazon. This picture is from a Fire TV Stick 4K Plus.',
    shots: [{ name: 'home-firetv', alt: 'Reflux on Fire TV: Home, with the remote’s focus on Resume for Coffee Run.' }],
  },
  {
    id: 'desktop', label: 'Windows and Linux', title: 'A sidebar, a pointer, and every key you expect.',
    text: 'Right-click for a quick view, F for fullscreen, Ctrl+1 to 6 to go anywhere. It is the same application on both; this picture is from Windows.',
    shots: [{ name: 'home-desktop', alt: 'Reflux on Windows: Home, with the sidebar, Coffee Run to resume, and a Continue Watching row.' }],
  },
  {
    id: 'tablet', label: 'Android tablet', title: 'Room for the whole page.',
    text: 'A rail on a small tablet, the full sidebar on a large one. Resume, or go from the start, with every version beneath. This picture is from Android’s emulator.',
    shots: [{ name: 'details-tablet', alt: 'Reflux on a 10-inch Android tablet: Sprite Fright’s page, part-watched, with Resume and From the start.' }],
  },
  {
    id: 'phone', label: 'Android phone', title: 'A bar under your thumb.',
    text: 'Keep browsing while a film plays on in the mini-player, or leave Reflux and it carries on in picture-in-picture. These pictures are from Android’s emulator.',
    shots: [
      { name: 'home-phone', alt: 'Reflux on an Android phone: Home, with Coffee Run to resume.' },
      { name: 'details-phone', alt: 'Reflux on an Android phone: Sintel’s page, with its 4K HDR10 version from a home server.' },
      { name: 'miniplayer-phone', alt: 'Reflux on an Android phone: Home, with Elephants Dream still playing in the mini-player.' },
    ],
  },
]

export function Screens() {
  const base = useId()
  const [at, setAt] = useState(0)
  const onKey = (e) => {
    const step = { ArrowRight: 1, ArrowDown: 1, ArrowLeft: -1, ArrowUp: -1 }[e.key]
    const next = step ? (at + step + SCREENS.length) % SCREENS.length : e.key === 'Home' ? 0 : e.key === 'End' ? SCREENS.length - 1 : null
    if (next === null) return
    e.preventDefault()
    setAt(next)
    document.getElementById(`${base}-tab-${next}`)?.focus()
  }
  return (
    <div className="screens">
      <div className="rail" role="tablist" aria-label="Kinds of screen" data-at={at} onKeyDown={onKey}>
        <span className="rail-lit" aria-hidden="true" />
        {SCREENS.map((s, i) => (
          <button key={s.id} type="button" role="tab" id={`${base}-tab-${i}`} aria-controls={`${base}-panel-${i}`} aria-selected={i === at} tabIndex={i === at ? 0 : -1} onClick={() => setAt(i)}>
            <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d={icons[s.id]} /></svg>
            <span>{s.label}</span>
          </button>
        ))}
      </div>
      <div className="stage-area">
        {SCREENS.map((s, i) => (
          <div key={s.id} className={`screen screen-${s.id}`} role="tabpanel" id={`${base}-panel-${i}`} aria-labelledby={`${base}-tab-${i}`} hidden={i !== at} tabIndex={0}>
            <div className="screen-shots">{s.shots.map((shot) => <Shot key={shot.name} {...shot} />)}</div>
            <div className="screen-copy"><h3>{s.title}</h3><p>{s.text}</p></div>
          </div>
        ))}
      </div>
    </div>
  )
}
