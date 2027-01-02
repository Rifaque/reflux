import { Link } from 'react-router-dom'
import { PageHead } from '../components.jsx'
import { Beta4, ScreensNote, Shot } from '../show/Shot.jsx'
import { Choice } from '../show/Choice.jsx'
import { TopicIndex } from './Topic.jsx'
import { actionsFor } from '../inputs.jsx'
import { beta4Out, beta5Out, beta6Out, updatesWork } from '../released.js'

const HALF = '(max-width: 62rem) 92vw, 48rem'
const WIDE = '(max-width: 48rem) 92vw, (max-width: 90rem) 78vw, 68rem'

/** One idea: what it does for the person watching, and the real screens that show it. [once]: what links to it may still call it. */
function Feature({ id, once, kicker, title, children, side = false, flip = false, figure }) {
  return (
    <section id={id} className={`scene${side ? ' scene-side' : ''}${flip ? ' scene-flip' : ''}`} aria-labelledby={`${id}-title`}>
      <div className="scene-copy" data-reveal>
        <p className="kicker">{kicker}</p>
        {once && <span id={once} />}
        <h2 id={`${id}-title`}>{title}</h2>
        <div className="scene-text">{children}</div>
      </div>
      <div className="scene-figure" data-reveal>{figure}</div>
    </section>
  )
}

/** The parts of one version's line, as Reflux writes it on a film's page. */
const PARTS = [
  { id: 'picture', label: '4K · HDR10', says: 'How sharp the picture is, and whether it is HDR. It is the version’s name, because it is what you choose by.' },
  { id: 'why', label: 'Recommended', says: 'The copy Reflux will play when you press Play, with the reason beneath it. On another device it can be another copy.' },
  { id: 'where', label: 'Living Room', says: 'Where the copy lives: here a Jellyfin server. The other one is in a folder. Your place in the film is the same in both.' },
  { id: 'made', label: 'HEVC · AAC Stereo', says: 'How the picture and sound are made. Reflux checks these against what your device can decode, so that you need not.' },
  { id: 'always', label: 'Always play this', says: 'Pin a copy, and Reflux plays that one from then on. The choice is yours, and is kept for your profile.' },
]

const FIND = [
  { id: 'quick', label: 'Quick View', shot: 'desktop-quick-view', says: 'Hold a poster, right-click it, press X on a controller or Menu on a remote. What it is, and Resume, without leaving the page.' },
  { id: 'search', label: 'Search', shot: 'desktop-search', says: 'Results as you type, from everything in the library, wherever it lives.' },
  { id: 'filter', label: 'Filter', shot: 'desktop-filter', next: true, says: 'By genre, years, watched or not, picture, and which source it is on.' },
  { id: 'sort', label: 'Sort', shot: 'desktop-sort', next: true, says: 'By title, year, date added, running time, or what you watched last.' },
  { id: 'collections', label: 'Collections', shot: 'desktop-collection', next: true, says: beta5Out ? 'Your server’s collections, and the film series Reflux finds, each once and with nothing to arrange.' : 'Put films together yourself, or save a filtered page as a collection that gains the titles that fit.' },
]

const PLAYER = [
  { id: 'playing', label: 'Playing', shot: 'desktop-player', says: 'A title, the way out, and one row of controls. Stop moving and they leave you with the film.' },
  { id: 'subtitles', label: 'Subtitles', shot: 'desktop-player-subtitles', says: 'Choose a track once; Reflux remembers it for each profile.' },
  { id: 'chapters', label: 'Chapters', shot: 'desktop-player-chapters', says: 'Every chapter the film names, with the one you are in marked.' },
  { id: 'tv', label: 'On a television', shot: 'tv-player', says: 'The same player from the sofa: OK pauses, Left and Right move through the film.' },
]

const HOLDING = [
  { id: 'remote', label: 'TV remote', shot: 'tv-movies', column: 1 },
  { id: 'controller', label: 'Controller', shot: 'tv-quick-view', column: 2 },
  { id: 'keyboard', label: 'Keyboard and mouse', shot: 'desktop-quick-view', column: 3 },
  { id: 'touch', label: 'Touch', shot: 'phone-quick-view', column: 4 },
]

/** What Beta 4 brings besides (CHANGELOG.md, 0.9.0-beta.4): on the page once its record is published. */
const beta4 = [
  ['Your own places', 'Pin a source, one of its libraries, or a folder, and it has its own place in the navigation: up to six for each profile.'],
  ['Subtitles your way', 'Size, height, colour, background, outline, and shadow, kept for each profile.'],
  ['Search that forgives', 'One mistake in a word of five letters or more still finds the title, after everything that matches as typed.'],
  ['New in your library', 'Notifications for new films and episodes, off until you turn them on, with quiet hours.'],
  ['Updates on a computer', updatesWork ? 'Reflux tells you about a newer version and, when you say so, downloads and installs it. Reflux that came as a package is still updated by its package manager.' : beta6Out ? 'You download and install a newer Reflux yourself. Updating from inside Reflux is built, and does not work yet.' : 'Windows and Linux can check for a newer Reflux, off until you turn it on. You download and install it yourself.'],
  ['Steam', 'On Windows and Linux, Settings can add Reflux to your Steam library, for Big Picture mode and a Steam Deck.'],
]

/** And Beta 5, in the same way. */
const beta5 = [
  ['Take your downloads along', 'Export several copies to a folder of your choice, or share them with another app on Android. The copies in Reflux stay.'],
  beta6Out
    ? ['Volume by finger', 'On a phone or a tablet, draw a finger up or down the right half of the picture.']
    : ['Volume and speed by finger', 'On a phone or a tablet, draw a finger up or down the right half of the picture for the volume, or hold it for double speed.'],
  ['One Setup', 'On Windows and Linux, Reflux Setup installs, updates, repairs and removes Reflux, in a window or with one command.'],
]

/** And Beta 6. */
const beta6 = [
  ['Double speed while you hold', 'Hold the picture, Space, a controller’s right trigger or a remote’s OK. Let go, and the film is as it was.'],
  ['Home in your order', 'Drag its rows, and the genres under them, or pick them up with a remote. Any row can be removed and put back.'],
  ['Collections, sorted', 'Sort, filter and search them like Movies and Shows, and put the page where you want it in the navigation.'],
  ['Downloads that carry on', 'After a break they go on, and say about how long is left.'],
  ['Your languages, in order', 'Up to three for the sound and three for the subtitles, for each profile.'],
  ['One server, two addresses', 'Give a Jellyfin server the address you use away from home, without its password. Reflux first makes sure that it is the same server.'],
]

const contents = [['library', 'One library'], ['versions', 'Versions'], ['find', 'Finding things'], ['home', 'Home'], ['player', 'The player'], ['remote', 'In your hand'], ['offline', 'Offline'], ['profiles', 'Profiles']]

export default function Features() {
  return (
    <article className="page features-page">
      <PageHead kicker="Features" title="What Reflux does.">
        <p>It plays the films and shows you already have, and makes them easy to find and enjoy on every screen in the house. No Reflux account, and nothing about what you watch is sent to the people who make it.</p>
      </PageHead>
      <nav className="jump" aria-label="On this page">{contents.map(([id, label]) => <a key={id} href={`#${id}`}>{label}</a>)}</nav>
      <ScreensNote />

      <Feature id="library" kicker="One library" title="Stop remembering where you put it."
        figure={(
          <div className="stage stage-duo">
            <ul className="feeds" aria-label="Where a library can come from">{['Folders', 'Jellyfin', 'Plex', 'SMB', 'WebDAV'].map((n) => <li key={n}>{n}</li>)}</ul>
            <Shot name="desktop-movies" sizes={WIDE} eager />
            <Shot name="phone-movies" sizes="(max-width: 48rem) 28vw, 15rem" />
          </div>
        )}>
        <p>Films in a folder, on a media server and on a NAS stand side by side. The same film in two places is one poster, not two. When a place is switched off, its titles stay.</p>
        <p><Link to="/sources" className="more" viewTransition>See how sources come together</Link></p>
      </Feature>

      <Feature id="versions" side kicker="Versions" title="Two copies? Press Play."
        figure={(
          <div className="stage stage-tight">
            <Shot name="desktop-versions" sizes={HALF} />
            <Choice label="The parts of a version" className="parts" items={PARTS}>{(x) => <p>{x.says}</p>}</Choice>
          </div>
        )}>
        <p>Reflux plays the copy that suits the screen in front of you, and says why. On a phone that may be the small one; on the television, the one in 4K.</p>
        <p>The film’s page shows every copy in plain words. Press the parts of the line to see what each one tells you.</p>
        <p><Link to="/docs/playback" className="more" viewTransition>How playback works</Link></p>
      </Feature>

      <Feature id="find" once="quick-view" kicker="Finding things" title="From “something funny” to the film."
        figure={(
          <Choice label="Ways to find something" className="swap" items={FIND}>
            {(x) => (
              <figure className="stage">
                <Shot name={x.shot} sizes={WIDE} />
                <figcaption>{x.next && <Beta4 />}<span>{x.says}</span></figcaption>
              </figure>
            )}
          </Choice>
        )}>
        <p>Look closer without losing your place, search as you type, or narrow the whole library down to what fits tonight.</p>
      </Feature>

      <Feature id="home" side flip kicker="Home" title="Carry on where you stopped."
        figure={<div className="stage stage-stack"><Shot name="desktop-home" sizes={HALF} /><Shot name="desktop-home-layout" sizes="(max-width: 62rem) 60vw, 26rem" /></div>}>
        <p>What you are in the middle of comes first, on every device that can see the same server. Below it, rows made from your own library: what is new, what you loved, what you have not got to yet.</p>
        <p className="tagged"><Beta4 /> Choose which rows Home shows, and in what order.</p>
      </Feature>

      <Feature id="player" kicker="The player" title="The picture comes first."
        figure={(
          <Choice label="The player" className="swap" items={PLAYER}>
            {(x) => <figure className="stage stage-dark"><Shot name={x.shot} sizes={WIDE} /><figcaption><span>{x.says}</span></figcaption></figure>}
          </Choice>
        )}>
        <p>Everything steps aside while you watch. Go back, and the film carries on in a small player while you browse; on Android it can follow you out of Reflux in picture-in-picture.</p>
        <p className="muted small">The buttons above each picture are this page’s. The controls inside it are Reflux’s, as captured.</p>
      </Feature>

      <Feature id="remote" kicker="In your hand" title="Made for the sofa, the desk and the train."
        figure={(
          <Choice label="What you are holding" className="swap holding" items={HOLDING}>
            {(x) => (
              <div className={`stage stage-hand${x.id === 'touch' ? ' stage-hand-tall' : ''}`}>
                <Shot name={x.shot} sizes={x.id === 'touch' ? '16rem' : HALF} />
                <dl className="hand">{actionsFor(x.column).map(([to, how]) => <div key={to}><dt>{to}</dt><dd>{how}</dd></div>)}</dl>
              </div>
            )}
          </Choice>
        )}>
        <p>Pick up a controller and Reflux is laid out for it at the first press. Nothing needs a mouse, and nothing is a phone app stretched over a television.</p>
        <p><Link to="/features/input" className="more" viewTransition>Every control, compared</Link></p>
      </Feature>

      <Feature id="offline" side kicker="Offline" title="Take it with you."
        figure={<div className="stage"><Shot name="desktop-downloads" sizes={HALF} /></div>}>
        <p>Keep a film, an episode or a season on the device and watch it with no network and no server. Reflux picks the copy that suits the device and the room on it, and your place carries over when you are back.</p>
        <p>On Android, Windows, and Linux.{beta4Out ? ' On Android, downloads carry on with Reflux closed.' : ''}</p>
        <p><Link to="/features/downloads" className="more" viewTransition>How downloads work</Link></p>
      </Feature>

      <Feature id="profiles" side flip kicker="Profiles" title="Your history. Not theirs."
        figure={<div className="stage"><Shot name="desktop-profiles" sizes={HALF} /></div>}>
        <p>Everyone who watches on a device can have their own history, favourites, and server accounts, with a PIN if they want one. One profile never sees another’s.</p>
        <p><Link to="/features/profiles" className="more" viewTransition>More about profiles</Link></p>
      </Feature>

      <section id="also" className="also" aria-labelledby="also-title">
        <h2 id="also-title" data-reveal>And also.</h2>
        <dl className="highlights" data-reveal>
          {beta5Out && beta5.map(([name, text]) => <div key={name}><dt>{name}</dt><dd>{text}</dd></div>)}
          {beta6Out && beta6.map(([name, text]) => <div key={name}><dt>{name}</dt><dd>{text}</dd></div>)}
          {beta4Out && beta4.map(([name, text]) => <div key={name}><dt>{name}</dt><dd>{text}</dd></div>)}
          <div><dt>Private</dt><dd>No Reflux account, no analytics, no ads. To recognise titles Reflux can ask Trakt with the title alone, and you can turn that off. <Link to="/privacy">Privacy</Link>.</dd></div>
          <div><dt>Everywhere</dt><dd>Android phones and tablets, Android TV and Google TV, Fire TV, Windows, and Linux, laid out for each. <Link to="/platforms">Platforms</Link>.</dd></div>
          <div><dt>Open source</dt><dd>Free software under the GNU GPL. Read it, build it, change it. <Link to="/license">License</Link>.</dd></div>
        </dl>
        <p className="after">{beta4Out ? 'What comes next is on the roadmap.' : 'What is marked as coming in Beta 4 is not in a build you can download yet.'} <Link to="/roadmap" className="more" viewTransition>See the roadmap</Link></p>
      </section>
      <TopicIndex parent="/features" title="Each part, in detail" />
    </article>
  )
}
