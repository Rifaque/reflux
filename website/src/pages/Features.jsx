import { Link } from 'react-router-dom'
import { PageHead, Shot } from '../components.jsx'
import { TopicIndex } from './Topic.jsx'
import { Inputs } from '../inputs.jsx'
import { beta3Out, beta4Out } from '../released.js'

/** One idea: its words beside its heading, its real screens as large as the page allows beneath. */
function Feature({ id, kicker, title, children, figure, shots = [] }) {
  return (
    <section id={id} className="feature" aria-labelledby={`${id}-title`}>
      <div className="feature-copy" data-reveal>
        <div>
          <p className="kicker">{kicker}</p>
          <h2 id={`${id}-title`}>{title}</h2>
        </div>
        <div className="feature-text">{children}</div>
      </div>
      {figure}
      {shots.length > 0 && (
        <div className={`feature-shots shots-${shots.map((s) => s.kind).join('-')}`} data-reveal>
          {shots.map(({ name, alt }) => <Shot key={name} name={name} alt={alt} />)}
        </div>
      )}
    </section>
  )
}

/** What Beta 4 brings (CHANGELOG.md, 0.9.0-beta.4): on the page once its record is published. */
const beta4 = [
  ['Your own places', 'Pin a source, one of its libraries, or a folder, and it has its own place in the navigation: up to six for each profile.'],
  ['Sort and filter', 'Movies, Shows, and each source’s page sort by title, year, date added, rating, or running time, and filter by genre, years, watched, favourites, picture, and where it is.'],
  ['Collections', 'Put films and shows together yourself, or save a filtered page as a collection that gains new titles that fit.'],
  ['Home, your way', 'Up to ten suggestions in turn, and rows you can hide, reorder, or add from your own collections and pins.'],
  ['Search that forgives', 'One mistake in a word of five letters or more still finds the title, after everything that matches as typed.'],
  ['Subtitles your way', 'Size, height, colour, background, outline, and shadow, kept for each profile.'],
  ['Households', 'A guest who keeps nothing, sources hidden from a profile, and a PIN that can be asked again after a time away.'],
  ['New in your library', 'Notifications for new films and episodes, off until you turn them on, with quiet hours.'],
  ['Updates on a computer', 'Windows and Linux can check for a newer Reflux, off until you turn it on. You download and install it yourself.'],
  ['Steam', 'On Windows and Linux, Settings can add Reflux to your Steam library, for Big Picture mode and a Steam Deck.'],
]

const contents = [
  ['library', 'One library'],
  ['versions', 'Versions'],
  ['quick-view', 'Quick View'],
  ['player', 'The player'],
  ['remote', 'Remote and controller'],
  ['also', 'And also'],
]

export default function Features() {
  return (
    <article className="page features-page">
      <PageHead kicker="Features" title="What Reflux does.">
        <p>
          It plays the films and shows you already have, and makes them easy to find, understand, and enjoy on every
          screen in the house. Everything here works without a Reflux account, and nothing about what you watch is sent
          to the people who make it.
        </p>
      </PageHead>
      <nav className="jump" aria-label="On this page">{contents.map(([id, label]) => <a key={id} href={`#${id}`}>{label}</a>)}</nav>

      <Feature
        id="library"
        kicker="One library"
        title="Every source, one library."
        shots={[{ name: 'movies-tablet', kind: 'wide', alt: 'Reflux on a 10-inch Android tablet: the Movies grid, with the sidebar.' }]}
      >
        <p>Folders on your devices, Jellyfin and Plex servers, Windows and NAS shares (SMB), and web shares (WebDAV) become one library. Reflux recognises films, shows, seasons, and episodes from ordinary file names, brings every copy of the same work together, and keeps the library useful while a source is away.</p>
        <p><Link to="/sources" className="more" viewTransition>About each source</Link></p>
      </Feature>

      <Feature
        id="versions"
        kicker="Versions"
        title="Know what you are about to play."
       
        shots={[
          { name: 'details-desktop', kind: 'wide', alt: 'Sintel’s page in Reflux on Windows: two versions, the 1080p copy on this laptop recommended, and the 4K HDR10 copy on a Jellyfin server.' },
          { name: 'details-phone', kind: 'tall', alt: 'Sintel’s page in Reflux on a phone, with its 4K HDR10 version from a home server.' },
        ]}
      >
        <p>A film’s page shows each of its versions with its resolution, HDR, codecs, sound, and where it lives. Play chooses the one this device plays best and can say why; you can pin another. Resume works from any copy of the same cut.</p>
        <p><Link to="/docs/playback" className="more" viewTransition>How playback works</Link></p>
      </Feature>

      <Feature
        id="quick-view"
        kicker="Quick View"
        title="A closer look without leaving the row."
        shots={[
          { name: 'quickview-tv', kind: 'wide', alt: 'Reflux on a TV: a quick view of Sintel over the Movies grid, opened with the remote’s Menu button.' },
          { name: 'quickview-phone', kind: 'tall', alt: 'Reflux on a phone: a quick view of Sintel over the Movies grid, with Play, Favorite, Download, and Details.' },
        ]}
      >
        <p>Long-press a film or show, right-click it, press X on a controller, or Menu on a TV remote: Reflux shows what it is, with Play or Resume, Favorite, Download, and Details. Back closes it.</p>
      </Feature>

      <Feature
        id="player"
        kicker="The player"
        title="The picture comes first."
       
        figure={<figure className="cinema"><Shot name="player-tv" alt="Reflux’s player on a TV: Elephants Dream playing, with its title and timeline." /></figure>}
      >
        <p>The controls are a title, the way out, and one row with the timeline, and they step aside while you watch. Back puts what you are watching in a mini-player while you browse; on Android phones and tablets it continues in picture-in-picture when you leave Reflux.</p>
        <ul className="plain">
          <li>Chapters, skip intro and credits, the next episode</li>
          <li>Audio and subtitle tracks, with your subtitle choice remembered for each profile</li>
          <li>Scene previews on the timeline from Jellyfin and Plex</li>
        </ul>
      </Feature>

      <Feature
        id="remote"
        kicker="Remote and controller"
        title="Made for the couch, too."
       
        figure={<div className="feature-matrix" data-reveal><Inputs /></div>}
        shots={[beta3Out
          ? { name: 'movies-tv', kind: 'wide', alt: 'Reflux on a TV: the navigation rail opened with Left over the Movies grid.' }
          : { name: 'keyboard-tv', kind: 'wide', alt: 'Reflux’s own on-screen keyboard on a TV, with “si” typed and the title Sintel suggested.' }]}
      >
        <p>TV remotes and Xbox and PlayStation controllers reach everything, with one consistent layout: Y goes to the navigation and back, the bumpers move between sections, LT hides the button hints, and the right stick moves through scenes in the player. Reflux has its own keyboard for remotes and controllers, which suggests titles from your library as you type.</p>
        {beta3Out && <p>Soft menu sounds go with you as you move, never while something plays, and pages move the way you are going. Both can be muted: the sounds in Settings, the motion by your system’s reduced-motion setting.</p>}
      </Feature>

      <section id="also" className="also" aria-labelledby="also-title">
        <h2 id="also-title" data-reveal>And also.</h2>
        <dl className="highlights" data-reveal>
          <div><dt>Offline</dt><dd>Keep a film, an episode, or a whole season for watching without its source, on Android, Windows, and Linux. Copies are versions of the same film, so your place carries over.{beta4Out ? ' On Android they carry on with Reflux closed.' : ''}</dd></div>
          {beta4Out && beta4.map(([name, text]) => <div key={name}><dt>{name}</dt><dd>{text}</dd></div>)}
          <div><dt>Profiles</dt><dd>Everyone who watches on a device can have their own history, favourites, and server accounts, with an optional PIN. One profile never sees another’s.</dd></div>
          <div><dt>Private</dt><dd>No Reflux account, no analytics, no ads. Your library stays on your device; to recognise titles Reflux can ask Trakt with the title alone, and you can turn that off. <Link to="/privacy">Privacy</Link>.</dd></div>
          <div><dt>Everywhere</dt><dd>Android phones and tablets, Android TV and Google TV, Fire TV, Windows, and Linux, laid out for each. <Link to="/platforms">Platforms</Link>.</dd></div>
        </dl>
        <p className="after">{beta4Out ? 'What comes next is on the roadmap.' : 'Sorting and filters, collections, pinned places, and more for households are in progress for Beta 4, and are not in a build you can download yet.'} <Link to="/roadmap" className="more" viewTransition>See the roadmap</Link></p>
      </section>
      <TopicIndex parent="/features" title="Each part, in detail" />
    </article>
  )
}
