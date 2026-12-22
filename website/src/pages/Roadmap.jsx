import { Link } from 'react-router-dom'
import { useCallback, useEffect, useRef, useState } from 'react'
import { PageHead } from '../components.jsx'
import { Choice } from '../show/Choice.jsx'
import { MarkMotion } from '../motion.jsx'
import release from '../generated/release.json'
import { EXPLORATION, NOT_A_FOCUS, RELEASES, STAGES, STATUS, disclaimer, today } from '../roadmap.js'
import { shortName } from '../patchNotes.js'

const reduced = () => typeof window !== 'undefined' && window.matchMedia('(prefers-reduced-motion: reduce)').matches

const Chip = ({ status }) => <span className={`chip chip-${status}`}>{STATUS[status].label}</span>
const List = ({ items }) => <ul className="changes">{items.map((item) => <li key={item}>{item}</li>)}</ul>

/** Where a release or a feature applies, and what Reflux does about it now. */
const Where = ({ item }) => (
  <>
    {item.platforms?.length > 0 && <p className="muted small"><strong>Screens:</strong> {item.platforms.join(', ')}</p>}
    {item.today && <p className="small"><strong>Today:</strong> {today(item.today, release.published)}</p>}
  </>
)

/** One release: what it is for, what it stands on, and each part of it to open. */
function Version({ entry, next, go }) {
  const current = entry.status === 'foundation' && release.latest
  return (
    <section className="road-stage" aria-labelledby={`${entry.id}-title`}>
      <div className="road-head">
        <p className="road-version" aria-hidden="true">{entry.version}</p>
        <h2 id={`${entry.id}-title`}><span className="visually-hidden">{entry.version}: </span>{entry.identity}</h2>
        <p><Chip status={entry.status} /></p>
        <p>{entry.summary}</p>
        {current && <p className="small">The current release is <Link to="/patch-notes" viewTransition>{shortName(release.latest.version)}</Link>. What each release brought is in the patch notes.</p>}
        {entry.standsOn && <p className="road-link"><strong>How it connects</strong> {entry.standsOn}</p>}
        {entry.platforms?.length > 0 && <p className="muted small">Screens: {entry.platforms.join(', ')}</p>}
      </div>
      <div className="road-body">
        <h3>{entry.status === 'foundation' ? 'What it is made of' : 'What it could bring'}</h3>
        <div className="road-parts">
          {entry.features.map((f) => (
            <details key={f.title}>
              <summary><span>{f.title}</span> {f.status !== 'foundation' && <Chip status={f.status} />}<span className="road-sum">{f.summary}</span></summary>
              {f.details?.length > 0 && <List items={f.details} />}
              <Where item={f} />
            </details>
          ))}
        </div>
        {entry.principles && <details><summary>The principles it keeps to</summary><List items={entry.principles} /></details>}
        {entry.notInScope?.length > 0 && <details><summary>What it leaves out</summary><List items={entry.notInScope} /></details>}
        {go && next && <button type="button" className="button ghost road-next" onClick={go}>Next: {next}</button>}
      </div>
    </section>
  )
}

const STEPS = { desktop: 'On the computer', phoneTablet: 'On a phone or tablet', television: 'On a television' }
const PARTS = [['couldDo', 'What it could do'], ['firstLimits', 'Limits of a first version'], ['security', 'What has to be secure'], ['openQuestions', 'Open questions']]

/** An idea with no release: said in full, so that none of its limits is lost. */
function Idea({ idea }) {
  return (
    <section id={idea.id} className="road-stage road-idea" aria-labelledby={`${idea.id}-title`}>
      <div className="road-head">
        <h2 id={`${idea.id}-title`}>{idea.title}</h2>
        <p><Chip status={idea.status} /></p>
      </div>
      <div className="road-body">
        <p>{idea.summary}</p>
        {idea.details && <List items={idea.details} />}
        {idea.problem && <><h3>The problem</h3><p>{idea.problem}</p></>}
        {idea.steps && (
          <>
            <h3>How it could work</h3>
            <div className="road-steps">
              {Object.entries(idea.steps).map(([key, steps]) => <div key={key}><h4>{STEPS[key] ?? key}</h4><ol>{steps.map((s) => <li key={s}>{s}</li>)}</ol></div>)}
            </div>
          </>
        )}
        {PARTS.map(([key, title]) => idea[key] && <details key={key}><summary>{title}</summary><List items={idea[key]} /></details>)}
        {idea.couldLand && <><h3>When</h3><p>{idea.couldLand}</p></>}
        <Where item={idea} />
      </div>
    </section>
  )
}

/**
 * The easter egg: the road ahead as a Reflux player. The versions are chapters on a timeline; moving along it shows each
 * one's "scene preview", as Reflux's own Trickplay does, and arrows or the right-stick keys (←/→) step between them, Enter
 * or Space plays through. It is a native dialog: Escape closes it, focus stays inside, and it is fully usable by keyboard.
 */
function Reel({ open, onClose }) {
  const dialog = useRef(null)
  const [at, setAt] = useState(0)
  const [playing, setPlaying] = useState(false)
  const [hover, setHover] = useState(null)
  const last = STAGES.length - 1

  useEffect(() => {
    const d = dialog.current
    if (!d) return
    if (open && !d.open) { setAt(0); setPlaying(false); d.showModal() }
    if (!open && d.open) d.close()
  }, [open])

  useEffect(() => {
    if (!playing) return undefined
    if (at >= last) { setPlaying(false); return undefined }
    const t = setTimeout(() => setAt((i) => Math.min(last, i + 1)), reduced() ? 2600 : 2200)
    return () => clearTimeout(t)
  }, [playing, at, last])

  const key = useCallback((e) => {
    if (e.key === 'ArrowRight') { e.preventDefault(); setPlaying(false); setAt((i) => Math.min(last, i + 1)) }
    else if (e.key === 'ArrowLeft') { e.preventDefault(); setPlaying(false); setAt((i) => Math.max(0, i - 1)) }
    else if (e.key === 'Home') { e.preventDefault(); setAt(0) }
    else if (e.key === 'End') { e.preventDefault(); setAt(last) }
  }, [last])

  const shown = hover ?? at
  const stage = STAGES[shown]
  return (
    <dialog ref={dialog} className="reel" aria-labelledby="reel-title" onClose={onClose} onCancel={onClose}>
      <div className="reel-top">
        <p id="reel-title" className="reel-title">Reflux <span className="muted">· the road ahead</span></p>
        <button type="button" className="reel-close" onClick={onClose} aria-label="Close">×</button>
      </div>
      <div className={`reel-frame reel-${STAGES[at].status}`} aria-live="polite">
        <p className="reel-chapter">Chapter {at + 1} of {STAGES.length}</p>
        <p className="reel-version">{STAGES[at].version}</p>
        <h2 className="reel-theme">{STAGES[at].theme}</h2>
        <p className="reel-status">{STATUS[STAGES[at].status].label}{at === 0 ? ' · you are here' : ''}</p>
        <ul className="reel-items">{STAGES[at].items.map((i) => <li key={i}>{i}</li>)}</ul>
      </div>
      <div className="reel-controls">
        <button type="button" className="reel-play" onClick={() => { if (at >= last) setAt(0); setPlaying((p) => !p) }} aria-label={playing ? 'Pause' : 'Play through the versions'}>
          <span aria-hidden="true">{playing ? '❚❚' : '▶'}</span>
        </button>
        <div className="reel-track-wrap" data-last={last}>
          {hover !== null && (
            <div className="reel-preview" data-pos={hover} aria-hidden="true">
              <span className="reel-preview-version">{stage.version}</span>
              <span className="reel-preview-theme">{stage.theme}</span>
            </div>
          )}
          <div
            className="reel-track"
            role="slider"
            tabIndex={0}
            aria-label="Version"
            aria-valuemin={1}
            aria-valuemax={STAGES.length}
            aria-valuenow={at + 1}
            aria-valuetext={`${STAGES[at].version}: ${STAGES[at].theme}, ${STATUS[STAGES[at].status].label}`}
            onKeyDown={key}
            onPointerLeave={() => setHover(null)}
          >
            <span className="reel-fill" data-at={at} />
            {STAGES.map((s, i) => (
              <button
                key={s.id}
                type="button"
                tabIndex={-1}
                className={`reel-mark reel-mark-${s.status}${i === at ? ' is-at' : ''}`}
                data-pos={i}
                aria-hidden="true"
                onPointerEnter={() => setHover(i)}
                onFocus={() => setHover(i)}
                onClick={() => { setPlaying(false); setAt(i); setHover(null) }}
              ><span className="sr-only">{s.version}</span></button>
            ))}
          </div>
        </div>
        <span className="reel-time" aria-hidden="true">{STAGES[at].version} / {STAGES[last].version}</span>
      </div>
      <p className="reel-hints muted small" aria-hidden="true"><kbd>←</kbd> <kbd>→</kbd> scenes · <kbd>▶</kbd> play · <kbd>Esc</kbd> close</p>
      <p className="sr-only">Use the left and right arrow keys on the timeline to move between versions.</p>
    </dialog>
  )
}

const ROAD = [...RELEASES, { id: 'future-exploration', version: 'Future exploration', short: 'Ideas with no release', status: 'exploring', ideas: true }]

export default function Roadmap() {
  const [ready, setReady] = useState(false)
  const [reel, setReel] = useState(false)
  useEffect(() => setReady(true), [])
  return (
    <article className="page roadmap-page">
      <PageHead kicker="Roadmap" title="Where Reflux is going.">
        <p>What 1.0 is meant to be, what could follow it, and ideas with no release yet. What has already changed is in the <Link to="/patch-notes" viewTransition>patch notes</Link>.</p>
      </PageHead>
      <p className="notice">{disclaimer}</p>
      <Choice label="The road ahead" className="road" linked items={ROAD} tab={(r) => <><span className="road-dot" data-status={r.status} aria-hidden="true" /><span className="road-tab">{r.version}</span><span className="road-says">{r.short}</span></>}>
        {(r, on, choose) => r.ideas
          ? (
            <div className="road-future">
              <h2 className="road-version">{r.version}</h2>
              <p className="lead">Ideas with no release. They are here because they are being thought about, not because they are coming.</p>
              {EXPLORATION.map((idea) => <Idea key={idea.id} idea={idea} />)}
            </div>
          )
          : <Version entry={r} next={ROAD[ROAD.indexOf(r) + 1]?.version} go={ready ? () => choose(ROAD.indexOf(r) + 1) : null} />}
      </Choice>

      <ul className="legend" aria-label="What the labels mean">
        {Object.entries(STATUS).map(([k, s]) => <li key={k}><Chip status={k} /> <span className="muted small">{s.note}</span></li>)}
      </ul>

      <section id="not-a-focus" className="road-stage-after" aria-labelledby="not-a-focus-title">
        <div className="road-head"><h2 id="not-a-focus-title">Not a focus</h2></div>
        <dl className="road-body">{NOT_A_FOCUS.map((f) => <div key={f.title}><dt>{f.title}</dt><dd>{f.reason}</dd></div>)}</dl>
      </section>

      <section className="roadmap-close">
        <p className="lead">How to try the current build: <Link to="/testing">the beta</Link>. Ideas and requests: <Link to="/support">Support</Link>.</p>
        {/* The easter egg: the mark that ends the page plays the road ahead. Shown only once the script runs. */}
        <button type="button" className="egg" hidden={!ready} onClick={() => setReel(true)} aria-label="Play the road ahead">
          <MarkMotion className="mark-motion egg-mark" />
          <span className="egg-hint" aria-hidden="true">▶</span>
        </button>
      </section>
      {ready && <Reel open={reel} onClose={() => setReel(false)} />}
    </article>
  )
}
