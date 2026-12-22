import { Link } from 'react-router-dom'
import release from '../generated/release.json'
import { Matrix, PageHead, Row, Shot } from '../components.jsx'
import { TopicIndex } from './Topic.jsx'
import { channelOf } from '../availability.js'
import { columns, platformList, rows } from '../platforms.js'
import { PLATFORMS, State } from '../downloads.jsx'

const platforms = platformList(release.latest)

export default function Platforms() {
  return (
    <article className="page">
      <PageHead kicker="Platforms and compatibility" title="Where Reflux runs, and what it plays.">
        <p>One Reflux on every platform below, laid out for each and sharing one idea of your library. What follows is what has been seen working on real devices, and nothing more.</p>
      </PageHead>

      <figure className="page-shots">
        <Shot name="home-firetv" eager alt="Reflux on Fire TV: Home, with the remote’s focus on Resume for Coffee Run." />
        <Shot name="home-phone" eager alt="Reflux on an Android phone: Home, with Coffee Run to resume." />
        <Shot name="details-tablet" eager alt="Reflux on an Android tablet: Sprite Fright’s page, part-watched." />
      </figure>

      <section className="platforms" aria-labelledby="where">
        <h2 id="where" className="visually-hidden">Platforms</h2>
        <ul className="get">
          {platforms.map((p) => (
            <li key={p.name} className="get-row">
              <div className="get-name"><h3><Link to={`/platforms/${p.id}`} viewTransition>{p.name}</Link></h3><p><State state={PLATFORMS.find((x) => x.id === p.id).state} /></p></div>
              <div className="get-facts"><p>{p.needs}</p><p className="muted">{p.from}</p></div>
              <div className="get-note"><p>{p.notes}</p></div>
            </li>
          ))}
        </ul>
        <p className="after"><State state="Unsupported" /> iOS, iPadOS, macOS, and Fire TV devices on Vega OS.</p>
        <p className="muted small">{release.latest ? `The current ${channelOf(release.latest.version)} is ${release.latest.version}; ` : 'Reflux has not been released yet; '}see <Link to="/download">Download</Link> for where each platform stands.</p>
      </section>

      <section className="wide" aria-labelledby="plays">
        <div className="wide-head">
          <h2 id="plays">What it plays</h2>
          <p>Reflux plays your files as they are whenever the device can. When it cannot and the file is on a Jellyfin server, Reflux asks the server to convert only what the device lacks, usually the sound, and keeps the original picture. Local files and shares are played by the device alone, so what the device cannot decode is said, not hidden.</p>
        </div>
        <Matrix label="What each device plays" columns={columns} rows={rows} />
        <p className="muted small after">* Not decoded by that device. When the file is on a Jellyfin server, Reflux asks the server to convert only that part (the sound alone when only the sound is the problem). From a folder, a share, or Plex, Reflux plays what the device can and says what it cannot: a film whose sound the device cannot decode plays without that track, and Reflux says so.</p>
        <p className="muted small">Seen on a Windows 11 laptop, a Fire TV Stick 4K Plus, a Xiaomi Pad 7, a Nothing Phone 2a, and the Google TV emulator (no physical Google TV device yet); other devices differ by their decoders, and Reflux asks each device what it has rather than assuming. Linux plays what its libmpv was built with.</p>
      </section>

      <Row id="hdr" title="HDR, Dolby Vision, and surround sound">
        <ul className="plain">
          <li><strong>HDR10 and HLG</strong> are read from every file and shown as such where the device and display say they can show them. On Windows, Reflux shows HDR video tone-mapped to SDR for now.</li>
          <li><strong>Dolby Vision</strong> is not yet claimed on any device: it plays as its HDR10 or SDR base where the file has one.</li>
          <li><strong>Surround sound</strong> plays to as many channels as your output takes. Passing Dolby or DTS untouched to a receiver is not verified yet.</li>
        </ul>
      </Row>

      <Row id="input" title="Remotes, controllers, and screen readers">
        <p>Reflux is built for touch, mouse, keyboard, TV remotes, and game controllers with Xbox and PlayStation layouts; the first press of a controller turns the interface into one laid out for it. Every control is labelled for screen readers, and Reflux follows the system's text size and reduce-motion settings.</p>
        <p><Link to="/docs" className="more" viewTransition>Installation guides and documentation</Link></p>
      </Row>
      <TopicIndex parent="/platforms" title="One page for each" />
    </article>
  )
}
