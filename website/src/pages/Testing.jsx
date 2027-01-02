import { Link } from 'react-router-dom'
import release from '../generated/release.json'
import { Out, PageHead, Row, Timeline } from '../components.jsx'
import { desktopFile, installerFile, linuxSetupFile, packageFile } from '../availability.js'
import { beta3Out, beta4Out, beta5Out, beta6Out, updatesWork } from '../released.js'
import NOTES from '../generated/patch-notes.json'
import { noteStatus, shortName } from '../patchNotes.js'
import { JOIN_MAILTO, REPORT_FIELDS, REPORT_MAILTO, SUPPORT, V1_WINDOW } from '../beta.js'

const latest = release.latest
const play = release.stores.googlePlay
const amazon = release.stores.amazonAppstore

/** What each platform's tester does, in order. Store links come from release/stores.json, the files from the record. */
function Platform({ id, name, status, children }) {
  return (
    <section className="join" aria-labelledby={id}>
      <h3 id={id}>{name}</h3>
      <p className="muted small">{status}</p>
      {children}
    </section>
  )
}

// What testers of the published build may meet (docs/release/BETA-NOTES.md, "Known issues").
const knownIssues = [
  'On Fire TV and Android TV the interface can look large, as if zoomed in. It is Reflux’s ten-foot sizing (a safe margin around the screen and slightly larger type), not your TV’s settings; we are reviewing the scale.',
  'On a TV, the focus ring around a poster in the Movies grid can overlap its title.',
  'On Android, a film can sometimes play in a small box with black on every side. It is being investigated: a screenshot and the film’s name help.',
  'On a few Windows machines Reflux can crash after the graphics driver fails to start Direct3D (being investigated), and Windows starts Reflux more slowly than Android does.',
  'Windows builds are not signed by a publisher yet: Windows may warn the first time Reflux opens, and where Smart App Control is on it will not open at all.',
  updatesWork ? 'Beta 5 and earlier on Windows and Linux do not update themselves: download Beta 6 from this site once. From then on Reflux can do it.' : 'Windows and Linux do not update themselves: download each new beta from this site.',
  'Dolby Vision is not claimed on any device (it plays as its HDR10 or SDR base), and HDR on Windows is shown tone-mapped to SDR.',
  'Passing Dolby or DTS sound untouched to a receiver is not verified yet.',
  'Scene previews need your server to have made them; local files have none yet.',
  'Downloads for offline continue only while Reflux is open.',
  'On Linux, Reflux runs on X11 or through XWayland, and needs your distribution’s libmpv (on Ubuntu 22.04, the older libmpv1).',
  'On Linux, on KDE with “Scaled by the system” and with two monitors at different scales, Reflux may look too large.',
  ...(beta3Out ? [] : ['On Linux tiling desktops (Hyprland and others), the player’s controls are a window of their own: the picture can look soft or be covered by a dark panel, and moving the player to another workspace leaves its controls behind.']),
  'A short blank frame can appear when the mini-player closes.',
  'Reflux has not yet been tried on a physical Google TV device, only the Google TV emulator; reports from Google TV owners are especially welcome.',
]

// Once Beta 4 is published its known issues are its patch notes' own, by the platform each one names first.
const PLATFORMS = [
  ['Android', /^(On )?Android(?! and Fire TV)\b/], ['Fire TV', /^(On )?Fire TV\b/], ['Windows', /^(On )?Windows\b/], ['Linux', /^(On )?Linux\b/], ['Everywhere, or on several', /^/],
]
const platformOf = (text) => PLATFORMS.find(([, starts]) => starts.test(text))[0]
const listed = beta4Out && NOTES.find((n) => n.version === latest.version)?.knownIssues?.map((k) => k.text)

export default function Testing() {
  const windows = desktopFile(latest, 'windows')
  const linux = desktopFile(latest, 'linux')
  const setup = installerFile(latest)
  const linuxSetup = linuxSetupFile(latest)
  return (
    <article className="page">
      <PageHead kicker="Beta" title="The Reflux beta.">
        <p>
          The beta is on Android phones and tablets, Android TV, Fire TV, Windows, and Linux.
          {latest ? ` The newest build testers can install is Reflux ${latest.version}.` : ''}{beta4Out ? '' : ' Beta 4 comes next; it is being built, and is not out yet.'} This
          page is how to join, what to expect, and how to tell us what happened.
        </p>
      </PageHead>

      <Row id="what" title="What the beta is">
        <p>What each build changed is in its patch notes:{' '}
          {NOTES.filter((n) => noteStatus(n.version, release.published) !== 'earlier').map((n, i) => <span key={n.slug}>{i > 0 && ', '}<Link to={`/patch-notes/${n.slug}`} viewTransition>{shortName(n.version)}{noteStatus(n.version, release.published) === 'upcoming' ? ' (not released yet)' : ''}</Link></span>)}.
        </p>
        <p>
          A beta is Reflux as we intend to release it, before it has been tried on as many devices, libraries, and networks as it will meet.
          You may find bugs. Your library, progress, and settings are meant to carry over into each newer beta and into 1.0; if a build ever
          cannot keep them, its release notes will say so first.
        </p>
        <p>
          During the beta, fixes come first: crashes, lost data, playback that fails, and problems on a platform. A new beta build
          comes only when it is worth installing.
        </p>
      </Row>

      <section className="wide" aria-labelledby="join">
        <div className="wide-head">
        <h2 id="join">How to join, platform by platform</h2>
        <p>
          Windows and Linux builds can be downloaded by anyone. Android and Fire TV builds go through Google’s and Amazon’s test programmes,
          which only reach the accounts we add, so those need an invitation first: e-mail <a href={JOIN_MAILTO}>{SUPPORT}</a> with your devices,
          the sources you use (folders, Jellyfin, Plex, SMB, WebDAV), whether you use a game controller, and the e-mail address of your Google
          account (Android) or Amazon account (Fire TV). We choose testers to cover as many setups as possible, so not every request can be taken.
        </p>
        </div>
        <div className="join-grid">
          <Platform id="android" name="Android phones, tablets, and Android TV" status={`Google Play closed testing${play.state === 'testing' ? ', invited testers only' : ''}. Android 8.0 or later.`}>
            <ol className="plain numbered small">
              <li>Ask to join (above), giving the Google account you use on the device. We add it to the tester list.</li>
              <li>On the device or in a browser, signed in to that same Google account, open the opt-in page and choose “Become a tester”.</li>
              <li>Install Reflux from Google Play as usual (the opt-in page links to it). Updates arrive through Google Play.</li>
              <li>Please stay opted in for at least 14 days: Google requires a two-week closed test before Reflux can be published to everyone.</li>
            </ol>
            {play.testing?.url && <p><Out className="button" href={play.testing.url}>Open the opt-in page</Out></p>}
            <p className="small muted">The opt-in page only works for accounts on the tester list. Reflux is not on public Google Play yet.</p>
            {beta4Out && !beta6Out && <p className="small">
              <strong>Android 17:</strong> if you had an earlier Beta 4 and Reflux cannot find your server at home, open Android’s Settings → Apps → Reflux →
              Permissions → Nearby devices and choose Allow. Once is enough.{beta5Out && ' Beta 5 says so itself, and opens that page.'}
            </p>}
          </Platform>

          <Platform id="fire-tv" name="Fire TV" status={`Amazon Live App Testing${amazon.state === 'testing' ? ', by invitation' : ''}. Fire TV on Fire OS 7 or later.`}>
            <ol className="plain numbered small">
              <li>Ask to join (above), giving your Amazon account’s e-mail. Amazon sends that address an invitation.</li>
              <li>On the Fire TV, signed in to that Amazon account, install <strong>Appstore Beta Hub</strong> from the Appstore.</li>
              <li>Open Beta Hub: Reflux is under “Beta Apps Not Installed”. Installing it accepts the invitation. Updates arrive through Beta Hub.</li>
              <li>If Reflux or an update does not appear: Settings → Account &amp; Profile Settings → Sync Amazon Content.</li>
            </ol>
            <p className="small muted">
              Reflux is not in the public Amazon Appstore yet, and there is no download link: only invited accounts can install it. It is built
              for Fire TV devices running Fire OS; devices on Vega OS cannot run it, even though Beta Hub exists there.
            </p>
          </Platform>

          <Platform id="windows" name="Windows" status="A public beta download. Windows 10 or 11, 64-bit.">
            <ol className="plain numbered small">
              <li>Download {setup ? 'the installer (or the zip)' : 'the zip'} from <Link to="/download#windows">Download</Link> and check its SHA-256 there.</li>
              <li>{setup ? 'Run the installer, and open Reflux from the Start menu. With the zip instead, extract it' : 'Extract it'} to a folder you will keep (for example, Documents\Reflux) and open <code>Reflux.exe</code>.</li>
              <li>If Windows says “Windows protected your PC”, choose More info → Run anyway, once.</li>
              <li>{updatesWork ? 'From Beta 6, Reflux updates itself when you ask it to. By hand: ' : 'To update, '}{setup ? 'run the newer installer; or ' : ''}download the newer zip, extract it to a new folder, and delete the old one. Your library is kept.</li>
            </ol>
            {windows && <p className="small muted">{setup ? `${setup.name}, or ${windows.name}.` : `${windows.name}. There is no installer yet.`}</p>}
          </Platform>

          <Platform id="linux" name="Linux" status="A public beta download. 64-bit x86 (x86-64), X11 or XWayland.">
            {linuxSetup ? (
              <ol className="plain numbered small">
                <li>Download Reflux Setup from <Link to="/download#linux">Download</Link> and check its SHA-256.</li>
                <li>Allow it to run (<code>chmod +x</code>, or in the file’s properties) and open it. It installs Reflux, and says what is missing.</li>
                <li>{updatesWork ? 'From Beta 6, Reflux updates itself when you ask it to. By hand: ' : 'To update, '}open the newer Setup. It also repairs, reinstalls and uninstalls. Your library is kept.</li>
                <li>One command in a terminal does the same, and the tar.gz runs without installing: see the <Link to="/docs/install/linux">Linux guide</Link>.</li>
              </ol>
            ) : <ol className="plain numbered small">
              <li>Install libmpv with your distribution's command, from the <Link to="/docs/install/linux">Linux guide</Link>.</li>
              <li>Download the tar.gz from <Link to="/download#linux">Download</Link> and check its SHA-256.</li>
              <li>Extract it (<code>tar -xzf</code>) and run <code>bin/Reflux</code> inside it. No root access is needed.</li>
              <li>To update, extract the newer archive to a new folder and delete the old one. Your library is kept.</li>
            </ol>}
            {linux && <p className="small muted">{linuxSetup ? `${linuxSetup.name}, or ${linux.name}` : linux.name}.{packageFile(latest) ? ' The Download page also has a .deb, an .rpm, an Arch package, a Flatpak and an AppImage.' : ''}</p>}
          </Platform>
        </div>
      </section>

      <Row id="report" title="Reporting a problem">
        <p>
          E-mail <a href={REPORT_MAILTO}>{SUPPORT}</a>: one e-mail per problem, with the details below (the link fills them in as headings).
          You need no account anywhere, and you do not need to know how Reflux is built.
        </p>
        <dl className="steps">{REPORT_FIELDS.map(([name, help]) => <div key={name}><dt>{name}</dt><dd>{help}</dd></div>)}</dl>
        <p>Please leave out passwords, sign-in codes, server addresses, private films or pictures, and account details.</p>
        <p className="small muted">
          The support report holds your version, device, the kinds of sources you use, the last playback, and recent problems, with passwords,
          addresses, file paths, and titles taken out. Reflux never sends it by itself; you attach it. Security problems go privately through
          <Link to="/security"> Security</Link>, never in a public issue.
        </p>
      </Row>

      <Row id="known" title="Known issues in this beta">
        {listed
          ? PLATFORMS.map(([name]) => [name, listed.filter((k) => platformOf(k) === name)]).filter(([, items]) => items.length > 0).map(([name, items]) => (
            <section key={name}><h3>{name}</h3><ul className="plain">{items.map((k) => <li key={k}>{k}</li>)}</ul></section>
          ))
          : <ul className="plain">{knownIssues.map((k) => <li key={k}>{k}</li>)}</ul>}
        <p className="small muted">More on what each device plays: <Link to="/platforms">Platforms and compatibility</Link>. Common questions: <Link to="/docs/troubleshooting">Troubleshooting and FAQ</Link>.</p>
      </Row>

      <Row id="privacy" title="Privacy while testing">
        <p>
          The beta collects nothing more than 1.0 will: Reflux sends nothing to its makers, and nothing about your library leaves your device
          unless you attach a support report yourself. The e-mail addresses you give us are used only to add you to Google’s or Amazon’s tester
          lists and to reply to you. The details are on <Link to="/privacy">Privacy</Link>.
        </p>
      </Row>

      <Row id="schedule" title="From the beta to 1.0">
        <Timeline />
        <p>{V1_WINDOW}</p>
        <p className="small muted">
          Each platform is released on its own: Google Play, the Amazon Appstore, and the Windows and Linux downloads each have their own review
          or release step, and approval on one does not publish the others. Until 1.0, Reflux is not in the public Google Play or Amazon Appstore.
        </p>
      </Row>
    </article>
  )
}
