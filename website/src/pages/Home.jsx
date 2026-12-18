import { Link } from 'react-router-dom'
import { Out, Shot, Status } from '../components.jsx'
import Story from '../story.jsx'
import { PlatformList } from '../downloads.jsx'
import { Inputs } from '../inputs.jsx'
import { Screens } from '../screens.jsx'
import { SOURCES } from '../sources.js'
import { V1_WINDOW } from '../beta.js'
import { beta3Out } from '../released.js'
import { MarkMotion } from '../motion.jsx'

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
  ['What can it play?', <p key="a">What the device can decode. <Link to="/platforms">Platforms</Link> lists what was seen playing on physical devices, and what was not. Dolby Vision is not claimed on any device, and Windows shows HDR tone-mapped for now.</p>],
  ['Why does Windows warn me about it?', <p key="a">Reflux is not yet signed with a publisher certificate. <Link to="/docs/install/verify">Check the download</Link> against its published SHA-256 before you open it. Where Smart App Control is on, Windows will not open it at all.</p>],
  ['Is there an APK? An iPhone or Mac app?', <p key="a">Android and Fire TV builds come only from Google Play and Amazon. There is no app for iPhone, iPad, or Mac, and Fire TV devices on Vega OS cannot run it.</p>],
]

export default function Home() {
  return (
    <>
      <section className="hero" aria-labelledby="hero-title">
        <p className="kicker"><Status /></p>
        <h1 id="hero-title">Your media,<br />played well.</h1>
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
      </section>

      <Story />

      <section id="library" className="chapter library" aria-labelledby="library-title">
        <div className="chapter-head" data-reveal>
          <h2 id="library-title">Every copy of a film is one film.</h2>
          <p className="lead">Point Reflux at a folder, and it knows what is there from ordinary file names. Add a server, and the same film on both is one title, with one place you left off. Play takes the copy this screen plays best.</p>
        </div>
        <figure className="library-shot" data-reveal>
          <Shot name="details-tablet" alt="Reflux on a 10-inch Android tablet: Sprite Fright’s page, part-watched, with Resume and From the start, and its version listed beneath." />
          <figcaption className="caption">A film’s page on a tablet: where you stopped, and every version beneath, each saying what it is.</figcaption>
        </figure>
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
        <div className="chapter-head" data-reveal>
          <h2 id="playback-title">Then everything else gets out of the way.</h2>
          <p className="lead">A title, a timeline, and the way out. They leave while you watch.</p>
        </div>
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
        <div className="chapter-head" data-reveal>
          <h2 id="find-title">A closer look, without losing your place.</h2>
          <p className="lead">Quick View opens over the row you were on: what it is, Play, keep it for later. Back, and you are where you were. Search suggests titles from your own library as you type. Menu on a remote, a long press on a phone, a right-click on a desktop.</p>
        </div>
      </section>

      <section className="chapter inputs" aria-labelledby="inputs-title">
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
        <h2 id="private-title" data-reveal>Nothing leaves your device that you did not ask for.</h2>
        <div className="private-copy" data-reveal>
          <p className="lead">There is no account, no analytics and no ads. Reflux sends nothing to the people who make it. Your library stays on your device, and your servers see only what you play from them. To recognise a title Reflux asks Trakt, with the title and nothing about you, and you can turn that off.</p>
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
        <MarkMotion className="mark-motion closing-mark" />
        <h2>Open a folder, then press Play.</h2>
        <p className="lead">Free and open source. <Out href="https://github.com/Rifaque/reflux">Read the source</Out>, or just watch something.</p>
        <div className="actions center">
          <Link to="/download" className="button big" viewTransition>Get Reflux</Link>
          <Link to="/testing" className="button ghost big" viewTransition>Join the beta</Link>
        </div>
      </section>
    </>
  )
}
