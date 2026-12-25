import { Link } from 'react-router-dom'
import release from '../generated/release.json'
import { Matrix, PageHead, Row } from '../components.jsx'
import { Choice } from '../show/Choice.jsx'
import { Glyph } from '../show/Glyph.jsx'
import { PlatformPanel } from '../show/PlatformPanel.jsx'
import { ScreensNote } from '../show/Shot.jsx'
import { TopicIndex } from './Topic.jsx'
import { columns, LINUX_PLAYS, platformList, rows } from '../platforms.js'
import { State } from '../downloads.jsx'

const platforms = platformList(release.latest)

export default function Platforms() {
  return (
    <article className="page">
      <PageHead kicker="Platforms and compatibility" title="Where Reflux runs, and what it plays.">
        <p>One Reflux, laid out for the screen it is on. Choose yours.</p>
      </PageHead>

      <Choice label="Platforms" className="plats" linked items={platforms} tab={(p) => <><Glyph id={p.id} /><span>{p.name}</span></>}>
        {(p) => (
          <PlatformPanel platform={p} eager={p.id === 'windows'} links={(
            <><Link to={`/download#${p.id}`} className="button" viewTransition>Get it<span className="visually-hidden"> for {p.name}</span></Link><Link to={`/platforms/${p.id}`} className="more" viewTransition>More<span className="visually-hidden"> about Reflux on {p.name}</span></Link></>
          )} />
        )}
      </Choice>
      <ScreensNote />
      <p className="muted small plats-not"><State state="Unsupported" /> iOS, iPadOS, macOS, and Fire TV devices on Vega OS.</p>

      <section className="wide" aria-labelledby="plays">
        <div className="wide-head">
          <h2 id="plays">What it plays</h2>
          <p>Reflux plays your files as they are whenever the device can. When it cannot and the file is on a Jellyfin server, Reflux asks the server to convert only what the device lacks, usually the sound, and keeps the original picture. Local files and shares are played by the device alone, so what the device cannot decode is said, not hidden.</p>
        </div>
        <Matrix className="matrix-devices" label="What each device plays" columns={columns} rows={rows} />
        <p className="muted small after">* Not decoded by that device. When the file is on a Jellyfin server, Reflux asks the server to convert only that part (the sound alone when only the sound is the problem). From a folder, a share, or Plex, Reflux plays what the device can and says what it cannot: a film whose sound the device cannot decode plays without that track, and Reflux says so.</p>
        <p className="muted small">Seen on a Windows desktop, an Ubuntu Linux desktop and virtual machine, a Fire TV Stick, an Android phone, an Android tablet, and the Google TV emulator (no physical Google TV device yet); other devices differ by their decoders, and Reflux asks each device what it has rather than assuming. {LINUX_PLAYS}</p>
      </section>

      <Row id="hdr" title="HDR, Dolby Vision, and surround sound">
        <ul className="plain">
          <li><strong>HDR10 and HLG</strong> are read from every file and shown as such where the device and display say they can show them. On Windows, Reflux shows HDR video tone-mapped to SDR for now.</li>
          <li><strong>Dolby Vision</strong> is not yet claimed on any device: it plays as its HDR10 or SDR base where the file has one.</li>
          <li><strong>Surround sound</strong> plays to as many channels as your output takes. Passing Dolby or DTS untouched to a receiver is not verified yet.</li>
        </ul>
      </Row>

      <Row id="input" title="Remotes, controllers, and screen readers">
        <p>Reflux is built for touch, mouse, keyboard, TV remotes, and game controllers with Xbox and PlayStation layouts; the first press of a controller turns the interface into one laid out for it. Reflux names every control for a screen reader. TalkBack reads it on Android; on Windows that reaches NVDA and JAWS but not Narrator, and on Linux Orca cannot read Reflux. Reflux follows the system's text size and reduce-motion settings.</p>
        <p><Link to="/docs" className="more" viewTransition>Installation guides and documentation</Link></p>
      </Row>
      <TopicIndex parent="/platforms" title="One page for each" />
    </article>
  )
}
