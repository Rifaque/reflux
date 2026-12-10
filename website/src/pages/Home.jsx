import { Link } from 'react-router-dom'
import { Light, Out, Shot, Status } from '../components.jsx'
import { PlatformList } from '../downloads.jsx'
import { Inputs } from '../inputs.jsx'
import { Screens } from '../screens.jsx'
import { SOURCES } from '../sources.js'
import { V1_WINDOW } from '../beta.js'
import { beta3Out } from '../released.js'
import { MarkMotion } from '../motion.jsx'

/** Two copies of one film, from two places, becoming one film in Reflux: the library's idea, in motion. */
const copies = [
  ['On this laptop', '1080p'],
  ['On your Jellyfin server', '4K · HDR10'],
]

function Convergence() {
  return (
    <figure className="converge" data-reveal>
      <div className="converge-stage">
        {copies.map(([where, what], i) => (
          <div key={where} className={`copy copy-${i}`} aria-hidden="true">
            <img src="/showcase/poster-sintel.webp" width="360" height="509" alt="" loading="lazy" decoding="async" />
            <span className="copy-label"><span>{where}</span><b>{what}</b></span>
          </div>
        ))}
        <div className="converge-result">
          <Shot name="details-desktop" alt="Sintel's page in Reflux on Windows: one film with two versions, the 1080p copy on this laptop recommended as the one that plays best here, and the 4K HDR10 copy on a Jellyfin server, its HDR adapted to this display." />
        </div>
      </div>
      <figcaption className="caption">Two copies, one film. On this laptop Reflux recommends the 1080p one, and says why.</figcaption>
    </figure>
  )
}

const travels = [
  ['Your place in a film', 'Through Jellyfin or Plex. Both devices ask the same server, so the one you pick up next knows where you stopped.'],
  ['What you have watched', 'The same way: Reflux marks it on the server, and reads what other apps marked there.'],
]
const stays = [
  ['Progress from folders and shares', 'Kept on the device you watched on. There is no Reflux account to carry it, by design.'],
  ['Profiles, favourites, and choices', 'On the device they were made on. Moving a profile between devices is a direction for 2.0, not a feature today.'],
]

const highlights = [
  ['Versions', 'Pin the copy Play should always use. Different cuts are never mixed up.'],
  ['Chapters, intros, credits', 'Step by chapter, skip the intro, go on to the next episode.'],
  ['Subtitles', 'In the file or beside it, text or image. Your choice is remembered for each profile.'],
  ['Scene previews', 'On the timeline, from Jellyfin and Plex servers that have made them.'],
  ['Offline', 'Keep a film, an episode, or a season on Android, Windows, and Linux. Your place carries over.'],
  ['Profiles', 'A history, favourites, and server accounts for each person, behind a PIN if they like.'],
  ['Identify', 'When Reflux has a title wrong, say so once. It remembers.'],
  ['Read aloud, or larger', 'Every control has a label for screen readers, and Reflux follows the system’s text size and reduced motion.'],
]

const questions = [
  ['Does Reflux come with films or channels?', <p key="a">No. Reflux plays the films and shows you already have, from your folders, your servers, and your shares. It sells nothing and streams nothing of its own.</p>],
  ['Is it really free?', <p key="a">Yes: no subscription, no paid tier, no ads, and nothing a payment unlocks. It is open source under the GNU GPL, version 3 or later (<Link to="/license">License</Link>).</p>],
  ['Do I need a server, or an account?', <p key="a">Neither. A folder is enough. If you run Jellyfin or Plex, you sign in to your own server; Reflux has no account of its own.</p>],
  ['Will it rename or move my files?', <p key="a">Never. Reflux’s library is its own. Your files are read, and corrections and choices stay in Reflux.</p>],
  ['What can it play?', <p key="a">What the device can decode. <Link to="/platforms">Platforms</Link> lists what was seen playing on real devices, and what was not. Dolby Vision is not claimed on any device, and Windows shows HDR tone-mapped for now.</p>],
  ['Why does Windows warn me about it?', <p key="a">Reflux is not yet signed with a publisher certificate. <Link to="/docs/install/verify">Check the download</Link> against its published SHA-256 before you open it. Where Smart App Control is on, Windows will not open it at all.</p>],
  ['Is there an APK? An iPhone or Mac app?', <p key="a">Android and Fire TV builds come only from Google Play and Amazon. There is no app for iPhone, iPad, or Mac, and Fire TV devices on Vega OS cannot run it.</p>],
]

export default function Home() {
  return (
    <>
      <section className="hero">
        <Light name="coffee" />
        <div className="hero-copy">
          <p className="kicker"><Status /></p>
          <h1>Your media,<br />played well.</h1>
          <div className="hero-row">
            <p className="lead">Reflux is a free, open-source player that makes one library of the films and shows you already have, wherever you keep them, and plays the best copy for the screen you are at.</p>
            <div className="hero-act">
              <div className="actions">
                <Link to="/download" className="button big" viewTransition>Get Reflux</Link>
                <a href="#library" className="button ghost big">Look around</a>
              </div>
              <p className="platform-line">Windows, Linux, Android, Android TV, and Fire TV</p>
            </div>
          </div>
        </div>
        <figure className="hero-stage">
          <Shot className="hero-wide" name="home-tablet" eager small alt="Reflux on a 10-inch Android tablet: Home, with Coffee Run to resume, two minutes left, and a Continue Watching row." />
          <Shot className="hero-tall" name="home-phone" eager alt="Reflux on an Android phone: the same Home, with the same two minutes of Coffee Run left." />
        </figure>
        <p className="caption hero-caption">A tablet and a phone (Android emulators) on one Jellyfin server. The same film, the same two minutes left.</p>
      </section>

      <section id="library" className="chapter library" aria-labelledby="library-title">
        <Light name="sintel" />
        <div className="chapter-head" data-reveal>
          <h2 id="library-title">Every copy of a film is one film.</h2>
          <p className="lead">Point Reflux at a folder, and it knows what is there from ordinary file names. Add a server, and the same film on both is one title, with one place you left off. Play takes the copy this screen plays best.</p>
        </div>
        <Convergence />
      </section>

      <section className="chapter sources" aria-labelledby="sources-title">
        <div className="chapter-head" data-reveal>
          <h2 id="sources-title">Wherever it lives.</h2>
          <p className="aside">Descriptions and artwork come from your servers, the files beside your videos, and, unless you turn it off, <Link to="/docs/library">Trakt</Link>. A source that is away keeps its titles in your library until it comes back.</p>
        </div>
        <ul className="index" data-reveal>
          {SOURCES.map((s) => (
            <li key={s.id}><Link to={`/sources#${s.id}`} viewTransition><span className="index-name">{s.short}</span><span className="index-line">{s.line}</span></Link></li>
          ))}
        </ul>
      </section>

      <section className="chapter" aria-labelledby="screens-title">
        <div className="chapter-head" data-reveal>
          <h2 id="screens-title">One Reflux, laid out for where you are.</h2>
        </div>
        <Screens />
      </section>

      <section className="chapter playback" aria-labelledby="playback-title">
        <Light name="elephants" />
        <div className="chapter-head" data-reveal>
          <h2 id="playback-title">Then everything else gets out of the way.</h2>
          <p className="lead">A title, a timeline, and the way out. They leave while you watch.</p>
        </div>
        <figure className="cinema"><Shot name="player-tv" alt="Reflux’s player on a TV: Elephants Dream filling the screen, with its title and timeline at the foot." /></figure>
        <div className="facts" data-reveal>
          <div>
            <h3>The original, whenever it can be.</h3>
            <p>Reflux knows what this device decodes and plays your file as it is. When it cannot, and the file is on Jellyfin, it asks the server to change only the part that needs it: the sound, not the picture, if the sound is the problem.</p>
            <p><Link to="/docs/playback" className="more" viewTransition>How playback works</Link></p>
          </div>
          <dl>
            <div><dt>Video</dt><dd>H.264, HEVC, AV1, VP9, in hardware where the device has it</dd></div>
            <div><dt>Sound</dt><dd>AAC, AC-3, E-AC-3, DTS, TrueHD, Opus, decoded where the device can</dd></div>
            <div><dt>Subtitles</dt><dd>Text and image, in the file or beside it</dd></div>
            <div><dt>HDR</dt><dd>HDR10 and HLG, shown as HDR only where the device says it can</dd></div>
          </dl>
        </div>
      </section>

      <section className="chapter find" aria-labelledby="find-title">
        <Light name="cosmos" />
        <div className="chapter-head" data-reveal>
          <h2 id="find-title">A closer look, without losing your place.</h2>
          <p className="lead">Quick View opens over the row you were on: what it is, Play, keep it for later. Back, and you are where you were. Search suggests titles from your own library as you type.</p>
        </div>
        <div className="find-shots" data-reveal>
          <figure className="find-wide"><Shot name="quickview-tv" alt="Reflux on a TV: a quick view of Sintel over the Movies grid, with Play, Favorite, Download, and Details." /><figcaption className="caption">Menu on a remote</figcaption></figure>
          <figure className="find-tall"><Shot name="quickview-phone" alt="Reflux on a phone: the same quick view of Sintel over the Movies grid." /><figcaption className="caption">A long press on a phone</figcaption></figure>
        </div>
      </section>

      <section className="chapter inputs" aria-labelledby="inputs-title">
        <Light name="sprite" />
        <div className="chapter-head" data-reveal>
          <h2 id="inputs-title">Use whatever is in your hand.</h2>
          <p className="lead">Nothing in Reflux needs a mouse, and nothing is a phone app stretched over a television. Pick up a controller and the interface is laid out for it at the first press, with that controller’s own symbols.</p>
        </div>
        <div data-reveal><Inputs /></div>
        <figure className="input-shot" data-reveal>
          {/* The on-screen keyboard changes in Beta 3: its Beta 2 picture is not shown as the current one. */}
          {beta3Out
            ? <Shot name="movies-tv" alt="Reflux on a TV: the navigation rail opened with Left over the Movies grid." />
            : <Shot name="keyboard-tv" alt="Reflux’s own on-screen keyboard on a TV: “si” typed, and the title Sintel suggested from the library." />}
          <figcaption className="caption">{beta3Out ? 'Everything is one press of Left away on a TV.' : 'Reflux has its own keyboard for remotes and controllers, which suggests titles from your library.'}</figcaption>
        </figure>
      </section>

      <section className="chapter across" aria-labelledby="across-title">
        <div className="chapter-head" data-reveal>
          <h2 id="across-title">What follows you, and what stays.</h2>
        </div>
        <div className="two" data-reveal>
          <div><h3>Follows you</h3><dl>{travels.map(([t, d]) => <div key={t}><dt>{t}</dt><dd>{d}</dd></div>)}</dl></div>
          <div><h3>Stays where it is</h3><dl>{stays.map(([t, d]) => <div key={t}><dt>{t}</dt><dd>{d}</dd></div>)}</dl></div>
        </div>
      </section>

      <section className="chapter private" aria-labelledby="private-title">
        <h2 id="private-title" data-reveal><span>No account. </span><span>No analytics. </span><span>No ads.</span></h2>
        <div className="private-copy" data-reveal>
          <p className="lead">Reflux sends nothing to the people who make it. Your library stays on your device, and your servers see only what you play from them. To recognise a title Reflux asks Trakt, with the title and nothing about you, and you can turn that off.</p>
          <p><Link to="/privacy" className="more" viewTransition>Read the privacy page</Link></p>
        </div>
      </section>

      <section className="chapter" aria-labelledby="more-title">
        <div className="chapter-head" data-reveal>
          <h2 id="more-title">Small things, done properly.</h2>
        </div>
        <dl className="highlights" data-reveal>{highlights.map(([t, d]) => <div key={t}><dt>{t}</dt><dd>{d}</dd></div>)}</dl>
        <p className="after"><Link to="/features" className="more" viewTransition>Everything Reflux does</Link></p>
      </section>

      <section className="chapter" id="get" aria-labelledby="get-title">
        <div className="chapter-head" data-reveal>
          <p className="kicker"><Status /></p>
          <h2 id="get-title">Get Reflux.</h2>
          <p className="lead">{V1_WINDOW}</p>
        </div>
        <PlatformList />
        <p className="after"><Link to="/roadmap" className="more" viewTransition>The whole roadmap</Link></p>
      </section>

      <section className="chapter faq" aria-labelledby="faq-title">
        <div className="chapter-head" data-reveal><h2 id="faq-title">Questions, answered plainly.</h2></div>
        <div className="answers">
          {questions.map(([q, a]) => <details key={q}><summary><h3>{q}</h3></summary>{a}</details>)}
        </div>
      </section>

      <section className="closing" data-reveal>
        <Light name="coffee" />
        <MarkMotion className="mark-motion closing-mark" />
        <h2>Open a folder. Press Play.</h2>
        <p className="lead">Free and open source. <Out href="https://github.com/Rifaque/reflux">Read the source</Out>, or just watch something.</p>
        <div className="actions center">
          <Link to="/download" className="button big" viewTransition>Get Reflux</Link>
          <Link to="/testing" className="button ghost big" viewTransition>Join the beta</Link>
        </div>
      </section>
    </>
  )
}
