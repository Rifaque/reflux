# Sources and distribution: research for 1.0 completion

**Date:** 2026-12-13 · **Status:** research, no implementation · **Scope:** the items [V1.3](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) planned, now in 1.0's scope. Scope is not evidence that anything exists: this document separates what the code and the official documentation show from inference.

Evidence labels: **[R]** repository, **[O]** official external documentation (accessed 2026-12-13), **[T]** third-party product research, **[I]** engineering inference. Confidence is high, medium or low. "Not found" and "could not open" are results.

## Summary

| Item | Status today | Evidence | Recommendation | Priority (suggested) | Complexity |
| --- | --- | --- | --- | --- | --- |
| Emby source | Missing | No Emby code [R]; only Jellyfin and Plex catalogue adapters | Build as its own adapter module, sharing nothing but small pure helpers; first confirm Emby's terms and a test server | P2 | L |
| DLNA/UPnP AV (control point) | Missing | No UPnP code [R]; Android 17 local-network permission applies [O] | Own small implementation (SSDP + SOAP Browse) over a library; browse-and-play only, no watch state | P3 | L |
| Plex Home managed users | Missing; removed from 1.0 on 2026-11-11 [R] | Plex's own developer docs do not cover Home endpoints [O]; only community sources do [T] | Do after Emby; one managed user = one Reflux profile's source sign-in; accept the endpoint risk | P2 | M |
| Flatpak | Not delivered (Part 8.5) | Flathub bars AI-assisted manifests and submissions [R]; specification written | Reassess only the self-hosted route and the three application changes; Flathub stays the developer's personal route | P3 | L |
| "Open with Reflux" | Missing | No `VIEW` intent filter, no file association, `main()` takes no arguments, hand-off carries no payload [R] | Build in one design for the three platforms; ad hoc playback with no library write | P2 | M |
| Persistent Linux sign-ins without a Secret Service | Partially implemented: session-only (A-09) [R] | `SessionSeal`; DECISIONS.md 2026-12-04 | Do not build a store first. Improve the keyring path (B-174), then an opt-in passphrase-derived store after a security review | P3 | L |
| Casting | Missing; closed as V1.x on 2026-11-11 [R] | Cast SDK is part of Google Play services [O] | Recommend: not in 1.0; the developer decides. Smallest honest scope is an Android sender to a Cast receiver | P3 | XL |
| Android 17 local network permission (found during this research) | Not handled; `targetSdk` 36 today [R] | Enforced for `targetSdk` 37 and above [O] | Plan for it before raising `targetSdk`: it affects every LAN source, not only DLNA | P1 for the day `targetSdk` rises | M |

## Common ground: the source contract

[R] `core/src/commonMain/kotlin/dev/reflux/core/source/` holds `MediaSource`, `CatalogSource`, `Connection` (`SourceConnector`), `ScanRules`. A source declares `SourceCapability` values (`PROVIDES_CATALOG`, `WATCH_STATE_SYNC`, `DOWNLOAD`, `SERVER_TRANSCODE` and others); features check for them. Optional interfaces extend it: `CatalogSource.catalog(): Flow<CatalogEntry>`, `SectionedSource`, `WatchStateSyncSource`, `NegotiatingSource` (server-side plans), `DownloadableSource`, `FileEnumeratingSource`, `MultiAddressSource`. A `SourceConnector` turns an address plus optional name and password into a `Connection` (`Established(source, config)` or `Failed(ConnectionProblem)`); `SourceConnections` (in `library`) routes with `route(kind, address)` = first connector of the kind whose `accepts(address)` is true. The experience layer never names an adapter (DECISIONS.md, 2026-10-14). Wiring is two lists: `DesktopEnvironment.kt` (lines 134 to 135) and `AndroidEnvironment.kt` (line 177) construct `JellyfinConnector` and `PlexConnector`.

Consequences for any new adapter [I]: (1) `JellyfinConnector.accepts` returns true for any non-blank address [R: `JellyfinConnector.kt` line 31], so routing today is by order and by the user's choice of product (`products(kind)`), not by probing; a third server product needs the product choice to be explicit, or a probe. (2) The connection configuration is a `key=value` text that is sealed whole by `ConfigSeal` (Windows Credential Manager, Secret Service through `secret-tool`, Android Keystore AES-GCM) [R: `SecretStores.kt`, `KeystoreSeal.kt`]; a new adapter inherits sealing for free if it keeps secrets inside `config`. (3) Per-profile account identity comes from `SourceConnector.account(config)`.

---

## 1. Emby

**Status:** Missing. **Priority:** P2. **Complexity:** L. **Confidence:** medium (official pages on authentication detail could not be read).

### What was opened

- [O] Emby REST API overview, `https://dev.emby.media/doc/restapi/index.html`: the API base is `http[s]://host:port/emby/{apipath}`; format is selected by `Content-Type`; API-key authentication is "a static token" for integrations, user authentication is for interactive clients.
- [O] Emby wiki page on API authentication (`https://github.com/MediaBrowser/Emby/wiki/Emby-Server-API-Authentication`): names two methods (user and API key) only; the header format, the endpoint and the token header are on subpages that were not opened.
- [O] Emby terms, `https://emby.media/terms.html`: personal, non-commercial, revocable licence to Emby's software; no reverse engineering; the page does not mention third-party clients, API use or Premiere feature gating.

### What is not established

The exact authentication header names for Emby, the Premiere-gated server features that a third-party client meets (for example whether a client may use sync, live TV or playback without a Premiere subscription), and any client-developer agreement were **not found in the pages opened**. They would be settled by opening Emby's API browser on a running server and its Premiere feature table. Below, items marked [I] come from the shared ancestry of the two servers, not from a page opened here.

### API against Jellyfin's

| Area | Jellyfin in Reflux [R] | Emby | Confidence |
| --- | --- | --- | --- |
| URL root | Server root, no prefix (`JellyfinApi.url`) | `/emby` prefix on every path [O] | high |
| Auth header | `Authorization: MediaBrowser Client=, Device=, DeviceId=, Version=, Token=` | Same family. Whether the header is `Authorization` or `X-Emby-Authorization`, and `X-Emby-Token`, not read; [I] Emby historically uses the `X-Emby-*` names | low |
| Sign-in | `POST Users/AuthenticateByName`; `GET System/Info/Public` for identity | Same ancestry [I]; verify names, body casing and the returned `ServerId` | medium |
| Libraries | `UserViews`, falling back to `Users/{id}/Views` | `Users/{id}/Views` [I] | medium |
| Catalogue | `Items` with fields, paged | Same ancestry [I]; field names and `Fields` values differ in places | medium |
| Playback | `Items/{id}/PlaybackInfo` with a device profile (`JellyfinProfile.of`), transcode through `NegotiatingSource` | `PlaybackInfo` exists [I]; the device-profile shape differs in places (Jellyfin changed it after the fork) | low |
| Images | `Items/{id}/Images/Primary` with tags | Same ancestry [I] | medium |
| User data and watch state | `Sessions/Playing*`, `UserItems/{id}/UserData`, `UserPlayedItems/{id}` | Older routes (`Users/{userId}/PlayedItems/{id}`, `UserData`) [I] | low |
| Trickplay | `Videos/{id}/Trickplay/...` (Jellyfin 10.9) | Not present [I] | low |

Jellyfin forked from Emby in 2018 and has since diverged [T: general knowledge, no page opened]; Reflux's adapter targets "Jellyfin 10.9+" (`JellyfinApi.kt` header comment), which is after many Jellyfin-only changes. Treat Emby as a different product with a similar shape.

### Sharing with the Jellyfin adapter

[R] `JellyfinSource.kt` is 916 lines and `JellyfinProfile.kt` 183. Parts that are product-neutral already live elsewhere (`EndpointSelector`, `HttpFetcher`, `WatchReconciler`, `CatalogEntry`). Parts that are Jellyfin's: path strings, header, `PlaybackInfo` parser (`JellyfinPlaybackAnswer`), device profile JSON, trickplay. Recommendation [I]: a separate `sources/emby` module with its own API client; at most extract tiny pure helpers (JSON accessors such as `JsonObject.string`, `TICKS_PER_MS`, endpoint ordering use) after the second adapter exists. Do not create an abstract "Jellyfin-like" base class: the divergences above are exactly where a shared base breaks, and the repository's rule is capabilities, not a lowest common denominator.

### Security

Same token class as Jellyfin: store inside the sealed `config`; never in a URL (the Jellyfin adapter keeps the token in a header and `PlaybackTarget.toString` redacts). Emby's `api_key` query parameter is a known convenience [I]; do not use it for playback URLs that a player may log. Cleartext HTTP is permitted on LAN servers (DECISIONS.md, 2026-11-08) [R: RELEASE.md line 111].

### Risks and recommendation

Risks: a third product multiplies the qualification matrix (V1.3 says so); Emby behaviour cannot be verified without a server; terms for clients unknown. **Recommendation:** treat a terms and server-availability check as the gate before any code. If Emby's server can be run for testing at no cost and nothing in its terms bars an independent client, build an adapter for catalogue, playback (direct play first), watch state; transcoding negotiation later. **Test server availability:** not established. What would settle it: whether the server's free tier covers the endpoints Reflux uses, and whether a disposable container image exists; to be confirmed on emby.media.

**Acceptance criteria:** the adapter passes the source contract's tests and a `FakeEmby` equivalent of `FakePlex`; live check against a real server recorded in VERIFICATION.md with its environment; sign-in, library list, catalogue paging, direct play, resume, mark played, remove-source sign-out; token never in logs (Redaction test); profile isolation (one Emby account per profile).

---

## 2. DLNA / UPnP AV

**Status:** Missing. **Priority:** P3. **Complexity:** L. **Confidence:** medium.

**Scope:** Reflux as a control point only (discover media servers, browse, play); not a renderer, not a server.

### Facts

- [O] UPnP ContentDirectory:1 is a standardised service (`Browse` at section 2.7.4 and `Search` at 2.7.5 of the template, hosted by Open Connectivity). Discovery is an SSDP M-SEARCH for `urn:schemas-upnp-org:service:ContentDirectory:1`. If a server's service description lacks `Search`, a client must use `Browse` (Microsoft's DLNA notes). The ContentDirectory PDF itself was not opened: BrowseFlag values and SearchCapabilities wording are [I] from memory and must be read before design.
- [O] Android: Wi-Fi drops multicast by default; `WifiManager.MulticastLock.acquire()` lets the stack receive multicast, costs battery, is released when the app exits. Android 17 (API 37) enforces a runtime permission `ACCESS_LOCAL_NETWORK` (NEARBY_DEVICES group) for apps targeting 37 or higher: outgoing TCP, incoming TCP, and UDP unicast, multicast and broadcast to or from local addresses are blocked without it, in every networking API, including `.local` resolution. Apps targeting 36 or lower keep implicit access. `NsdManager` offers a system picker (`FLAG_SHOW_PICKER`) that needs no permission, but it is mDNS-based, not SSDP.
- [R] Reflux today: `targetSdk = 36` (`android/app/build.gradle.kts`), `INTERNET` only, no multicast permission. Desktop has no discovery.
- [R] Reflux already has the shape: a `CatalogSource` yields entries with `CatalogVersion` (path, size, `StreamInfo`) and `CatalogEntry.identity` as a `ParsedMedia`.

### Design notes [I]

| Topic | Notes |
| --- | --- |
| Discovery | SSDP M-SEARCH over UDP 239.255.255.250:1900 plus listening for `NOTIFY`. Desktop: a plain `DatagramSocket`/`MulticastSocket` on each interface. Android: `MulticastLock` while the Add Source screen is open; after raising `targetSdk` to 37, `ACCESS_LOCAL_NETWORK` is needed and a denial must degrade to "type the address" |
| Source kind | A new `ConnectionKind` is not needed if the connector accepts a description URL (`http://host:port/desc.xml`); discovery fills it in |
| Browse | SOAP over HTTP: `Browse(ObjectID, BrowseDirectChildren, Filter, StartingIndex, RequestedCount)`; paged. Results are DIDL-Lite XML |
| Search | Optional: `GetSearchCapabilities`, fall back to browse (Microsoft notes [O]) |
| Metadata quality | Servers vary widely: many give only a file name as `dc:title`, a `res` with protocol info, sometimes `upnp:class`, date, genre, a thumbnail `albumArtURI`. Treat it as a file-enumerating source whose files Reflux parses and identifies, not as a catalogue [I]. This reuses the filename parser |
| Accounts and watch state | None. No `WATCH_STATE_SYNC`; Reflux's canonical watch state is the only one. Capability absence is already representable |
| Playback | `res` URL is plain HTTP, often `http-get:*:video/mp4:DLNA.ORG_PN=...`; hand the URL to the player; some servers need range requests; transcoded "profiles" are the server's |
| Availability | Servers go offline often; `availability()` is the device description fetch |
| Files vs catalogue | Whether DLNA implements `FileEnumeratingSource` (walk containers, a path = object ID chain) is the natural fit, and `ScanRules` applies |

### Library or own implementation

| Option | Licence | Fit |
| --- | --- | --- |
| jUPnP | CDDL-1.0 [T: `https://github.com/jupnp/jupnp`, forked from the unmaintained Cling, "actively maintained", Android support not mentioned there] | A full stack (control, eventing, servers). Large dependency, CDDL is file-level copyleft; compatibility with GPL-3.0-or-later needs the licence review RELEASE.md asks for. Also drags in eventing/subscriptions that a control point does not need |
| Own implementation | GPL, Reflux's | SSDP (about two hundred lines), device-description fetch, one SOAP action, a DIDL-Lite parser. Fits `core`'s `HttpFetcher` for HTTP. Smaller attack surface; kept in `sources/dlna` |

**Recommendation:** an own implementation of discovery, `Browse` (and `GetSearchCapabilities` only if search is wanted) with no eventing and no SUBSCRIBE, which also avoids the family of UPnP eventing weaknesses (CallStranger, CVE-2020-12695) [T: not opened here; confirm before citing].

### Security

XML from the LAN is untrusted: parse with a parser that forbids DTDs and external entities (XXE) and caps size and depth; limit the number of devices and items; never follow `res` URLs to other hosts silently (a server may name any URL: warn or restrict to the server's host or private ranges; do not fetch artwork from arbitrary hosts without limits); SSDP replies can be spoofed, so show the device name and address and let the user choose, never connect automatically. Logs must not print full URLs with credentials (Redaction).

### Risks

No watch state means resume works only by Reflux's own record; servers differ in range and seeking; a flood of tiny files (music servers) pollutes the library: filter by `upnp:class` video. Android 17's permission makes discovery a consent step.

**Acceptance criteria:** discovery on desktop and Android finds a test server (MiniDLNA or Jellyfin's DLNA plugin [I]; none is installed in the repository's environments, so a container image is to be chosen); browse of nested containers; paging 5,000 items; a malformed or hostile DIDL (billion-laughs, DTD) is rejected without memory growth; discovery denied by permission degrades to manual entry; no watch-state write is attempted.

---

## 3. Plex Home managed users

**Status:** Missing. DECISIONS.md, 2026-11-11 removed "Plex Home managed-user selection" from 1.0 [R]; the scope decision of 2026-12-13 reinstates it. **Priority:** P2. **Complexity:** M. **Confidence:** medium for the model, low for the endpoints.

### What Reflux does today

[R] `PlexConnector.kt`: sign-in is `POST api/v2/users/signin` (name, password, `rememberMe`) at plex.tv, reading `authToken`; a server shared with the account gets the token plex.tv lists in `api/v2/resources` for that server (`accessToken`, `owned == false`); a bare token is also accepted; the password is never kept. One Reflux identity per account (`account(config)`: the plex.tv name, or the digest of a bare token). `PlexCredentials` keeps `server`, `machine`, `token`, `device`, `account`.

### What is documented

- [O] Plex's developer documentation (`https://developer.plex.tv/pms/`) documents the server API and, under "Authenticating with Plex", the PIN flow: `POST https://plex.tv/api/v2/pins?strong=true`, `GET https://plex.tv/api/v2/pins/{id}` returning `authToken`, and a JWT-based variant at `clients.plex.tv`; `GET https://plex.tv/api/v2/user` validates a token. The pages read did not mention Plex Home, home users, `users/signin` or user switching (the second half of the page was read; the first 100,000 characters were summarised for the server API only).
- [T] python-plexapi source (`https://raw.githubusercontent.com/pkkid/python-plexapi/master/plexapi/myplex.py`), a widely used community client: `GET https://plex.tv/api/home/users` lists Home users; `POST https://plex.tv/api/home/users/{id}/switch` with an optional `pin` returns an `authenticationToken` for that user; PINs are set on `https://plex.tv/api/home/users/{id}` and, for managed users, `https://plex.tv/api/v2/home/users/restricted/{id}`; the account object carries `home`, `homeAdmin`, `guest`, `restricted`, `protected`, `homeSize`. Responses are XML in v1 paths.
- [T] Plex support (via search results; the articles themselves returned HTTP 403 and were not read): restriction profiles apply to managed users only; they limit by content rating, Plex Pass adds label-based restrictions; a PIN can be set on any Home account, a Home admin can set a managed user's, and a PIN must be entered when switching to that account in a supported app. A managed user is a Plex Home concept; Plex has since also introduced accounts that are not Home users [T: forum title only].

**Conclusion:** the Home endpoints are community-known, not officially documented in the pages opened here. They may change without notice. A plex.tv switch needs the admin's token and the target user id, plus the PIN if set.

### Mapping to Reflux's model

Reflux: one profile can own several sources; a source belongs to one profile; a connection's identity is an account (WATCH_STATE.md, "Profiles"; DECISIONS.md, 2026-11-11). [I] Plex Home maps cleanly:

- The Home admin signs in once (as now). Reflux lists Home users. For each, the person picks which Reflux profile should use it.
- Reflux asks for the managed user's PIN if `protected`; it keeps the resulting user token (sealed in `config` like any token) and **never keeps the PIN** (a Plex PIN is the user's, not Reflux's; Reflux's own profile PIN is separate and must not be reused).
- `account(config)` returns the managed user's identity, so two profiles using two managed users on one server are two connections with separate watch state. The server's own restrictions then apply to what the token can read, because the server enforces the managed user's rating limits [T].
- A token for a managed user may be rotated or revoked by Plex; the existing sign-in-again path (`SourceSignInRequiredException`) covers it.

### Risks

Undocumented endpoints; XML v1 versus JSON v2 mix; PIN lockout behaviour unknown; restricted users on shared (not owned) servers behave differently per forum reports [T]; testing needs a Plex account with a Home and a PIN-protected managed user (a developer account is not in the repository's test environments). Reflux's `FakePlex` would be extended for the Home calls.

**Recommendation:** implement after Emby, reading Home users only on explicit request (never at start), keeping the dependency on community endpoints documented in the tracker, and writing a contract test with recorded responses. Do not scrape the Plex web app.

**Acceptance criteria:** list Home users; sign in as a PIN-less and a PIN-protected managed user; wrong PIN reports `AUTHENTICATION` and stores nothing; each user's watch state is separate; profile isolation tests pass with two managed users on one server; removing a profile removes its token; no PIN or token in logs.

---

## 4. Flatpak

**Status:** Not delivered (RC 1 Part 8, Phase 8.5, 2026-12-11) [R: `docs/roadmap/releases/rc-1/part-8/phase-5/PHASE-5-RESULTS.md`, closeout row 8.5 in `PART-8-CLOSEOUT.md`]. **Priority:** P3. **Complexity:** L.

### What Phase 8.5 found

- No manifest was written and nothing was built or tested (Bazzite, Silverblue, Kinoite untested).
- Flathub's pages were re-read on 2026-12-11 (requirements, submission, MetaInfo, linter, maintenance). The generative-AI policy forbids AI-generated or AI-assisted manifests (disclosure does not exempt) and AI tools opening or automating submissions or writing review replies; pull requests with excessive AI content "may be closed without a review". Third-party submission is rejected where upstream ships its own Flatpak. Permissions are approved by moderators separately, and a portal is mandatory where one covers the use case.
- The specification for a manifest is in §2 of the results file: runtime `org.freedesktop.Platform` 25.08 with `codecs-extra`, libmpv built from source with libplacebo and libass, `--socket=x11`, `--device=dri`, `--socket=pulseaudio`, `--share=network`, `--device=input`, FileChooser portal for local folders, Secret portal and a bundled `secret-tool` for sign-ins, the ScreenSaver D-Bus name, a desktop entry and MetaInfo.
- The route that complies with Flathub's policy: the developer writes the manifest personally and conducts the submission. A self-hosted Flatpak is not bound by Flathub's policy but needs the same application changes.
- The decisions still open: 15 (the runtime's `codecs-extra` as the platform's codecs), 16 (the folder picker through the portal, an application change), 7 (the channel: release bundle, repository of Reflux's own, or Flathub).

### What remains to reassess

| Question | Why it matters |
| --- | --- |
| Is a self-hosted channel worth it? | Updates need a repository host; the project has no server (principle). A bundle attached to a GitHub release avoids a server but has no update path [I] |
| Portal folder picker | `FileChooser` returns document-portal paths; Reflux's library stores absolute paths, so a portal path may not survive restarts or may need a persistent grant. This is the real application work |
| Secret in the sandbox | `secret-tool` must be bundled; B-171's single-line encoding covers GNOME Keyring [R: Part 8.10 DESIGN.md]. The Secret portal [O: `https://flatpak.github.io/xdg-desktop-portal/docs/doc-org.freedesktop.portal.Secret.html`] returns a per-application master secret for sandboxed apps, which could key a local store (see §6) |
| AI policy applies to the developer's own route? | The developer must write and submit personally; Reflux's project documents must not claim otherwise |
| Demand | None recorded; the `.deb`, RPM and Arch package exist (Part 8) |

**Recommendation:** keep Flatpak out of the must-have list unless the developer chooses to write the manifest. Do the portal folder-picker design as research only; it is also the precondition for any sandboxed format. **Acceptance if pursued:** a manifest by the developer; build offline; launch, playback with `linux-mpv-gl-integrated`, a folder through the portal surviving restart, a sign-in surviving restart, in a VM on three distributions, recorded as VM results.

---

## 5. "Open with Reflux"

**Status:** Missing. **Priority:** P2. **Complexity:** M. **Confidence:** high for the gaps, medium for design.

### Evidence of the current state [R]

| Platform | State |
| --- | --- |
| Android | `AndroidManifest.xml` has one activity filter, `MAIN` with `LAUNCHER` and `LEANBACK_LAUNCHER`; no `VIEW` filter. Permissions: `INTERNET`, `READ_MEDIA_VIDEO` (up to maxSdk behaviour), `READ_EXTERNAL_STORAGE` to API 32. |
| Windows | `reflux.iss` has `[Tasks]` for the Start menu and desktop icon only; no `[Registry]` section and no file association. |
| Linux | `desktop/app/packaging/linux/deb/reflux.desktop` has `Exec=/opt/reflux/bin/Reflux` with no `%f` or `%U`, no `MimeType=`. |
| Desktop arguments | `Main.kt` `fun main()` takes no arguments. `SingleInstance` listens on `127.0.0.1` on a random port with a secret in a file beside the lock; it accepts one secret check and answers with a state byte (`HERE`, `STUCK`, `LEAVING`, `STARTING`): it carries **no payload**, so a second launch cannot pass a path. |
| Playback | Playback starts from library items: `PlaybackSession` plans from an `itemId` and `versionId` (`planPlayback(itemId, ..., versionId = ...)`). No path for a file that is not in the library. |

### Design

[I]
1. **Ad hoc item.** Represent a one-off as a transient `PlaybackTarget` (`file:` or `content:` URI already allowed by the type) with a probed `StreamInfo`, never inserted into the library's tables. The player takes an item that is not a library row. This is the main change, in `ui` state, not in an adapter.
2. **Watch state policy.** Not recorded in the library by default: no row to attach to; Reflux does not modify user files. Position resume for the session only (or by path hash in a small bounded device setting, off by default). If the file is later found inside a source's library, the existing version-identity rules apply on the next scan; do not guess a match at open time. For network URLs: same, no write.
3. **Hand-off.** Extend the single-instance protocol to carry one payload line (still loopback, still secret-gated), or have the second process write to a small spool beside the lock and ping. The second instance quits after an acknowledged hand-off. Because the first process is unauthenticated beyond the secret in a file with `posix` permissions, the payload must be treated as untrusted input from any local process that can read that file (same user).
4. **Registration.** Windows: an installer `[Registry]` entry per extension under `Applications\Reflux.exe` and `OpenWithProgids`, so Reflux appears under "Open with" without taking the default (the user chooses); Linux: `MimeType=video/*;` and `Exec=... %F` (or `%U` for URLs) in `reflux.desktop`; Android: `ACTION_VIEW` filters with `video/*` for `content` and `file`, `CATEGORY_DEFAULT`, and `BROWSABLE` only if http(s) links are wanted (the official filter documentation requires `CATEGORY_DEFAULT` to receive implicit intents [O: `https://developer.android.com/training/basics/intents/filters`]). On Android, a `content:` URI is read through the grant that comes with the intent (`FLAG_GRANT_READ_URI_PERMISSION`), valid for that activity's lifetime: a service or the mini-player must hold the URI as long as playback lasts, and the player (Media3) must open it with a `ContentResolver`-capable data source; mpv on desktop is not involved on Android.
5. **Fire TV / Android TV:** a file-open intent is rare there; filters stay but are low value.

### Security [I]

Paths and URLs are untrusted: accept only `file`, `content` and (if decided) `http`/`https`; reject others (`smb://` credentials, `javascript:`, device nodes, `\\.\pipe\...`, mpv's own `edl://`, `lavf` protocols such as `concat:` or `file:` with `subfile`): resolve and open through Reflux's own player wrapper with a protocol allow-list rather than passing the string to libmpv; cap length; normalise and refuse non-existent paths with a clear message; never log the full path in diagnostics without the redaction rules; no cleartext credentials in URLs (strip userinfo). A malicious local process that can already write the lock-side secret file can do what the user can, so hand-off adds no new privilege, but it must not accept payloads from a process that lacks the secret.

### Risks and acceptance

Risks: mpv's protocol surface (a path beginning with a protocol prefix); a profile PIN lock screen interplay (a hand-off while locked must not start playback before the PIN; decide: queue it until unlock); profile choice (plays in the current profile, which determines subtitle style and language preferences, but records nothing).

**Acceptance criteria:** "Open with" lists Reflux on Windows and Linux for common containers without changing defaults; a second launch with a path hands it to the running instance and exits; Android opens `content:` URIs from a file manager and from a share sheet; a file outside the library plays, writes nothing to the library (a table-diff test), resumes within the session; hostile strings are refused (a table of cases); while a profile is locked, nothing plays before the PIN; works with the interface closed to the tray/background (if any).

---

## 6. Persistent Linux sign-ins without a Secret Service

**Status:** Partially implemented. Without a Secret Service a new sign-in is kept in memory only (`SessionSeal`); the database holds `session:v1:<id>`; after a restart the source asks to be signed in to again [R: `SecretStores.kt` `DesktopSecrets.seal`; DECISIONS.md, 2026-12-04, A-09]. With a Secret Service, `secret-tool` stores a single-line `reflux-b64:v1:` value (B-171 fix) and a locked or unavailable keyring is told apart from a lost connection (Part 8.10) [R: `SecretStores.kt`, DESIGN.md]. Open: B-174 (a keyring unlocked after start is read at the next start). **Priority:** P3. **Complexity:** L. **Confidence:** medium.

### Constraints already decided [R]

"No encryption scheme of Reflux's own: a key kept beside the database protects nothing and would look as if it did" (A-09). No plaintext fallback. The profile PIN key is exempt and stays as before without a store (the interface lock only). V1.3 says an encrypted local store ships only after a security review.

### Options and threat models

Attackers considered: (a) another local user; (b) someone with a copy of the data directory or a backup (stolen disk, cloud backup); (c) malware running as the same user; (d) root or physical access with the session unlocked.

| Option | How it works | (a) | (b) | (c) | (d) | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| Keep session-only (today) | Memory only | protects | protects | partly (memory read) | no | Safe; costs a sign-in per start |
| Key file beside the data | Encrypt with a key stored in the same tree | no | **no** | no | no | Rejected by A-09: security theatre |
| Passphrase-derived key (Argon2id) | A user passphrase (asked at start, or tied to the profile PIN) derives the key; ciphertext in the database | yes | **yes**, bounded by passphrase strength and cost parameters | no once unlocked, yes while locked | no once unlocked | Needs an Argon2id implementation (the JDK ships PBKDF2, not Argon2 [I]; a library such as Bouncy Castle or a JNA binding adds a dependency and a licence check). Needs a prompt at every start; cannot be unattended; a forgotten passphrase loses the sign-ins (acceptable: sign in again). Parameters stored with the ciphertext; memory-hard cost chosen for the slowest supported machine |
| `systemd-creds --user` | The user service manager encrypts a credential with the host key and/or TPM2 | partly (host key readable by root only [O]) | host key: protects a copied home directory but not a copied whole disk; TPM2: binds to the machine | no | no | [O: `https://www.freedesktop.org/software/systemd/man/latest/systemd-creds.html`] `--user` was added in v256; the key mixes uid, user name and machine id; `auto` uses TPM2 and host key where available; `null` key gives "no confidentiality nor authenticity". Not a library: Reflux would shell out; availability depends on the distribution's systemd version (not verified for Reflux's supported distributions) |
| TPM2-sealed key (directly) | Seal a key to the TPM | yes | **yes** (not portable to another machine) | no | no | Per [O], TPM2-bound credentials decrypt only on the original hardware. Fails on a hardware change, in VMs without a vTPM, and many desktops; a recovery path is "sign in again" |
| XDG Secret portal | `RetrieveSecret` returns a per-app master secret | n/a | n/a | n/a | n/a | [O] intended for sandboxed apps; backends usually keep the secret in the user's keyring, so it needs the same Secret Service Reflux already uses. Useful only inside a Flatpak, as a key for a local file |
| `pass` / KeePassXC through the Secret Service | The password manager exposes `org.freedesktop.secrets` | per tool | per tool | per tool | no | [I] KeePassXC can provide the Secret Service API; `pass` needs a bridge (`pass-secret-service`). Reflux's existing `secret-tool` path then works unchanged: documentation, not code. Not verified in this research |

### Recommendation

1. Finish what is cheap and safe: B-174 (reopen sources when the keyring answers late), and in the connect screen's message and LINUX-PACKAGES.md, name KeePassXC's Secret Service integration and KWallet as ways to get a store without GNOME Keyring (verify each first).
2. Decide whether a Reflux-owned store is worth it at all. If yes, the only option here that protects a copied data directory without a system component is the **passphrase-derived (Argon2id)** store, as an explicit opt-in, with the unlock prompt at start. `systemd-creds` is a candidate second path where available, as an optional key source behind the same interface.
3. Keep `ConfigSeal` as the seam: a `PassphraseSeal` would implement it; `KeychainSeal`, `SessionSeal` and `ConfigSeal.None` stay.

### Questions for the security review

1. What is the supported attacker: a copied backup only, or malware as the same user?
2. Who sets the passphrase, and may it be the profile PIN? (A short PIN is a weak KDF input; the database is unencrypted, so a PIN is not a secret that protects anything else, see the household research.)
3. Argon2id parameters and the lowest supported hardware; where parameters are stored; rotation.
4. Failure semantics: wrong passphrase, forgotten passphrase, corrupt ciphertext: never plaintext, never partial.
5. Does an in-memory key get zeroed? The JVM gives no guarantee (Part 8.10 makes the same statement).
6. Interaction with the PIN key exception and with B-171's single-line encoding.
7. Dependency and licence of the KDF implementation.

**Acceptance criteria:** no secret in the database, logs or diagnostics in any state; a copied data directory without the passphrase yields nothing (test with a fixed vector); wrong passphrase leaves everything as is; upgrade from `session:v1:` and `keychain:v1:` references is non-destructive; Linux VM run on the Ubuntu QA VM recorded as a VM result.

---

## 7. Casting reassessment

**Status:** Missing. The developer's gate closed on 2026-11-11 as V1.x (DECISIONS.md 2026-10-17 and 2026-11-11; the later states "a handoff between Reflux devices is a Reflux 2.0 pillar") [R]. **Priority:** P3. **Complexity:** XL. **Confidence:** medium. **A recommendation for the developer to decide.**

### Facts

- [O] The Google Cast Android sender SDK "is part of Google Play services", added as `play-services-cast-framework` (`https://developers.google.com/cast/docs/android_sender`). The page does not state licence terms or Application ID registration.
- [O] Receivers (`https://developers.google.com/cast/docs/developers`): the Default Media Receiver needs no registration and is "not for production" in the page's description; Styled Media and Custom Receivers must be registered; an Android TV Receiver adds Cast Connect. Web senders run on Chrome-class browsers without the full Cast UI. The page states nothing on fees or on sender SDK terms.
- [O] Android 17's local-network documentation names `output switcher` as the privacy-preserving way for Cast senders to avoid `ACCESS_LOCAL_NETWORK`, and says casting scenarios depend on local network access.
- [R] The decision of 2026-10-17 already records the issues: the Cast SDK needs Google Play services, so not Fire TV or desktop; local files need a stream server on the local network. Reflux has an SMB loopback range server today (`sources:smb`), bound to loopback, which is deliberately not reachable from the LAN.

### Analysis [I]

| Question | Finding |
| --- | --- |
| GPL app and the Cast SDK | The SDK is proprietary Google Play services code. Reflux is GPL-3.0-or-later. Linking proprietary system libraries from a GPL app is a licence question the developer must review (the "system library" position is arguable, F-Droid-style distribution would exclude it, and RELEASE.md's licence rules apply). Not decided here; no legal conclusion. A Play-services-free build flavour would be needed for F-Droid-style channels |
| Receiver | The Default Media Receiver plays a URL with standard formats only; subtitles, HDR, DTS and Reflux's own player logic are out of reach. A custom receiver is a hosted web application (infrastructure and registration), against "no Reflux server" |
| Reachable URL | Cast receivers fetch media themselves. Local files and SMB files need a LAN HTTP server on the phone (range support, authentication tokens in URLs on the LAN, cleartext, `ACCESS_LOCAL_NETWORK` after targetSdk 37). Jellyfin and Plex URLs carry tokens that would be handed to the receiver and Google's infrastructure paths |
| Watch state | Reflux must observe the receiver's progress (Cast's media status) to write watch state: a second playback-evidence source beside `PlaybackEvidenceSource` |
| Desktop sender | No Reflux SDK for a desktop sender; Chrome's own casting is not Reflux. Desktop casting would be a different protocol (DLNA renderer control, or Cast's undocumented protocol): out of scope |
| Versus the TV apps | Reflux already runs on Android TV, Google TV and Fire TV; the user can run the app on the television with the same sources. A phone-to-TV "handoff" between two Reflux instances (resume where I left off) needs no Cast, but needs discovery and a trust model (a Reflux 2.0 pillar per the decision) |
| Android 17 | Cast through the output switcher avoids the permission; a Reflux-run LAN server does not |

### Options for the developer

| Option | Scope | Cost | Verdict |
| --- | --- | --- | --- |
| A. Not in 1.0 (status quo) | None | None | Consistent with the 2026-11-11 decision and "no Reflux server" |
| B. Android sender to Default Media Receiver, server sources only (Jellyfin, Plex, Emby direct play) | Play-services-only build; the URL is the server's | L to XL; licence review; subtitles and codecs limited; tokens leave the device | Possible but feature-poor |
| C. Add local and SMB files with a LAN stream server | B plus server | XL; new attack surface | Not recommended |
| D. Reflux-to-Reflux handoff | Own protocol over the LAN | XL, new product pillar | Belongs to 2.0 |

**Recommendation:** A, unless the developer accepts the Play-services dependency and its licence review; if casting is wanted, B as a first slice with a stated limitation list. In every case the first deliverable is the licence review and a spike on a physical Chromecast (none is in the testing table in CLAUDE.md: the Google TV emulator is an emulator, so a Cast receiver result would be a limitation).

**Acceptance criteria (if B):** cast a Jellyfin direct-play film with resume and watch state written back; stop and disconnect behave; no token in logs; disabled on Fire TV, desktop and builds without Play services; the Play-services dependency and licence review recorded; result recorded as "Verified on a physical receiver" only if one is used.

---

## 8. Android 17's local-network permission

Found while researching §2 and §7; it is not in V1.3. **Status:** not handled. [R] `targetSdk = 36`; RELEASE.md (line 108) says Google Play requires 36 since 2026-08-31, and `compileSdk` is 37. [O] For `targetSdk` 37 and above, all LAN traffic (TCP to a Jellyfin or Plex server at a private address, SMB, WebDAV, the loopback SMB server's LAN side if any, SSDP) is blocked until `ACCESS_LOCAL_NETWORK` is granted; targets at 36 or lower get an implicit grant. [I] When the store next requires 37, every LAN source stops working unless Reflux declares and requests the permission with a rationale, handles denial (TCP times out, UDP gets `EPERM`) and shows a plain message. Also affects Fire TV only if Fire OS adopts it (not established). **Recommendation:** a small research-and-design item before the target bump; add a denied-permission state to the Sources screen; test on an Android 17 emulator with `targetSdk` 37 (a device result for the Nothing Phone (2a), which runs Android 17 per CLAUDE.md, would be physical).

## Sources and limits of this research

Opened: the pages cited above. Returned an error or no content: Plex support articles (HTTP 403), the Arcanemagus Plex.tv-Home wiki page, Emby authentication subpages, and the ContentDirectory PDF (not opened). Nothing here was run, installed or contacted besides reading pages; no Emby, DLNA or Plex Home test server exists in the repository's environments.
