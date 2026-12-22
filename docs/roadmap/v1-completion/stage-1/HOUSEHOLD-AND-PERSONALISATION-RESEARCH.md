# Household and personalisation: research for 1.0 completion

**Date:** 2026-12-13 · **Status:** research, no implementation · **Scope:** what [V1.4](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) and [V1.5](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) planned, now in 1.0's scope. The two plans are partly stale: Home row reorder and hiding per profile, the per-profile subtitle style, the collapsible sidebar and the interface size setting already exist in code (below). Trust the code.

Evidence labels: **[R]** repository, **[O]** official external documentation (accessed 2026-12-13), **[T]** third-party research, **[I]** engineering inference. Confidence is high unless stated. Nothing was run: tests are named, not executed.

## Summary

| Item | Status | Evidence | Recommendation | Priority (suggested) | Complexity |
| --- | --- | --- | --- | --- | --- |
| Settings inventory and information architecture | Partially implemented | Eight device keys, five profile keys, two screens [R] | Adopt the structure in section 12; move four device settings' siblings (below) only where a person, not a device, chooses | P1 | M |
| Profile isolation of data | Implemented and verified for the data listed; gaps are shared-by-design | `ProfileIsolationTest`, `ProfileMigrationTest` [R] | Keep the matrix (section 2) as the contract; extend tests for each new surface | P1 | S per surface |
| Guest mode | Missing; removed from 1.0 on 2026-11-11 [R] | A profile with no accounts is today's closest thing | Ephemeral profile row wiped on leave and at start; no sources of its own; see section 3 | P2 | M |
| Per-profile source visibility | Partially implemented | Account sources are per profile; shared sources and inclusion are global [R] | Add a per-profile hide list for shared sources, folded into `recomputeVisibility` | P2 | M |
| Per-profile download visibility | Partially implemented | `download.profile_id` follows the source's owner [R] | Keep; add owner-of-request and a shared/own storage split | P3 | M |
| Profile-specific playback and interface preferences | Partially implemented | Subtitle style, Home layout, subtitle memory are per profile; language and sub mode are not stored at all [R] | Move subtitle mode and audio/subtitle languages in as new profile settings; leave device-bound settings | P2 | M |
| Faster profile switching | Missing | Switch only from the Profile page [R] | A switcher from the navigation's profile mark on every platform; keep the PIN gate | P2 | M |
| PIN and privacy improvements | Partially implemented | Back-off exists; no idle lock [R] | Lock on idle (opt-in), lock-now action, PIN for sensitive actions; state plainly what a PIN does not protect | P2 | M |
| Parental controls | Missing; research | `contentRating` is stored as free text [R] | A rating ceiling per profile with unrated policy, enforced in Reflux reads, plus the server's own limits; an honest promise (section 8) | P2 | XL |
| Customisable keyboard shortcuts | Missing | Fixed table in `InputMapping.map(key, context)` [R] | Device-level rebinding of a short list, with reserved keys; see section 9 | P3 | M |
| Library presentation and artwork preferences | Missing | No density, card or artwork setting [R] | Profile settings, a handful | P3 | M |
| Advanced playback preferences | Missing | `TrackPreferences.subtitleMode` exists, unexposed [R] | Expose a few, behind Advanced | P3 | M |
| Configurable application behaviour | Missing | None found [R] | Start-up destination and confirmations only | P3 | S |

## 1. Inventory of every existing setting

Two stores [R: `library/src/commonMain/sqldelight/dev/reflux/library/db/Library.sq`]: `setting(key, value)` is the device's ("Reflux's own preferences, and never about media"); `profile_setting(profile_id, key, value)` is the viewer's. A missing row means the default. Both are read through `Library.setting` / `Library.profileSetting` (`Profiles.kt` line 321). "Where in UI" cites the screen.

### Device settings (`setting`)

| Key | Stored value | Default | Where in the UI | Source |
| --- | --- | --- | --- | --- |
| `metadata.online` | `off` when off | On (absent) | Settings, "Online metadata & artwork", only where a provider exists | `LibraryMetadata.kt` line 57; `SettingsScreen.kt` |
| `interface_haptics` | `on` | Off | Settings, only where the device has a vibrator | `Haptics.kt` line 132 |
| `controller_rumble` | `on` or `off` | Off | Settings, only where the shell offers rumble | `Haptics.kt` line 133 |
| `menu_sounds` | `on` or `off` | On (absent or not `off`) | Settings, only where sounds can play | `MenuSounds.kt` line 124; `AppState.kt` line 2131 |
| `navigation_collapsed` | `collapsed` | Expanded | The sidebar's own control, Y on a controller, Start; not in Settings | `AppState.kt` line 2095 |
| `controller_hints` | `hidden` | Shown | LT on a controller; not in Settings | `AppState.kt` line 2094 |
| `appearance.mediaAtmosphere` | `on` | Off | Settings, "Media Atmosphere" | `AppState.kt` line 2160 |
| `appearance.uiScale` | percent | 100 | Settings, "Interface size" (steps) | `AppState.kt` line 2163 |
| `profiles.adopted` | `1` | internal migration flag | none | `SourceConnections.kt` line 441 |

The interface haptics default (off, opt-in), controller rumble (off) and video haptics (deferred, separate; F-003, DECISIONS.md 2026-11-20) are acceptance criteria in CLAUDE.md. A statistics setting is described there ("off, informed opt-in") but **no statistics switch exists in the UI sources searched** [R: `ui/src/commonMain` has no match for "statistics"]; the setting is not built yet.

### Profile settings (`profile_setting`) and profile columns

| Key or column | Meaning | Default | Where in the UI | Source |
| --- | --- | --- | --- | --- |
| `home.layout` | Row order and hidden rows, `v1;a,-b,...` | All rows, default order | Profile, "Home" (`HomeLayoutScreen`) | `Home.kt` `HomeLayout.KEY` |
| `subtitles.style` | Size, colour, edge and similar | `SubtitleStyle.DEFAULT` | The player's "Subtitle appearance" list | `SubtitleStyle.kt` line 55; `AppState.setSubtitleStyle` |
| `subtitles.work:<work>` | What this viewer last chose for a work (off, or language, forced, hearing impaired) | none | Chosen in the player's list; never an automatic choice | `Profiles.kt` lines 330 to 339; WATCH_STATE.md |
| `recent_searches` | Recent search texts, newline separated | empty | Search | `SearchModels.kt` line 118 |
| `profile.name`, `pin_*`, `history_cleared_at` | Name, PIN salt and verifier, failures, lock time, clear time | Main, no PIN | Profile page (Name, PIN rows, Clear watch history) | `Library.sq` line 29; `ProfileSettings.kt` |
| `version_preference` (table) | The version a viewer pinned for a title | none | Details' version picker | `Library.sq` line 359 |
| `favorite`, `user_collection(_item)`, `watch_state`, `watch_sync` (tables) | Favourites, collections, positions, what servers last said | empty | Details, Collections, Home | `Library.sq` |

### Not stored as settings

| What | Where it comes from [R] |
| --- | --- |
| Preferred audio and subtitle languages | `Platform.preferredLanguages`, the system locale (`DesktopPlatform.kt` lines 68 to 69; `AppState.viewer` line 988); `SubtitleMode.AUTO` is fixed |
| Volume and mute | Kept for the run only (`PlaybackSession.rememberVolume`, assigns `app.volume`, `app.muted`) |
| Android Watch Next dismissals | `SharedPreferences` on the device, keyed by profile (`WatchNextPublisher.kt`) |
| Controller mapping and keyboard bindings | Code: `InputMapping.kt`, `Keys.kt` |

**Findings.** (1) The profile page holds name, PIN, Home layout, clear history; the player holds subtitle appearance; Settings holds only device things. That matches the 2026-12-04 decision "one home for each setting" [R: DECISIONS.md line 1579]. (2) There is **no persisted audio or subtitle language preference**: it follows the operating system. For a household that is the biggest missing per-profile item. (3) Four device switches (haptics, rumble, sounds, hints) are about the device hardware and shared screen, and should stay device settings.

## 2. Isolation matrix

Legend: **Isolated** (a profile never sees another's), **Shared** (one value for the installation, by design), **Partly**.

| Data | Verdict | Evidence | Test |
| --- | --- | --- | --- |
| Watch history (position, played, counts) | Isolated | `watch_state` primary key `(profile_id, item_id)`; every read bound to the active profile [R: `Library.sq` lines 886 to 925] | `ProfileIsolationTest.noReadGivesAProfileAnotherProfilesTitlesOrViewing`; `everyQueryIsBoundToTheActiveProfile` |
| What servers last said (`watch_sync`) | Isolated | primary key includes `profile_id` | `ProfileIsolationTest`, `ProfileMigrationTest` (fails when a table lacks a decided owner) |
| Favourites, collections, pinned versions | Isolated | `favorite`, `user_collection`, `version_preference` carry `profile_id` | same |
| Subtitle style, subtitle memory, Home layout, recent searches | Isolated | `profile_setting` | `SubtitleMemoryTest`; `ProfileIsolationTest` (subtitle memory); Home layout and recent searches by `profile_setting` keying (no dedicated test found by name) |
| Sources: servers (Jellyfin, Plex) | Isolated per account | `source.profile_id`; `ConnectResult.InAnotherProfile` refuses the same account in two profiles | `ProfileIsolationTest` (two accounts on one server), `ProfilesTest` |
| Sources: folders, SMB, WebDAV, an open Plex server | Shared | `source.profile_id IS NULL` | `ProfileIsolationTest` lists them as installation-wide |
| Sources: whether a source or library takes part in the unified library | Shared | `source.included`, `excluded_section` have no profile column | none for per-profile (the gap) |
| Credentials | Isolated per account; the store is the device's | Connection sealed by `ConfigSeal` per source id; the PIN key is one per device | `CredentialStorageTest` (desktop engine) |
| Downloads | Partly | `download.profile_id` is copied from the source's owner at creation, so an account's copies are its profile's; copies of shared sources have `NULL` and are visible to all [R: `Library.sq` lines 1146 to 1154] | `OfflineTest`, `ProfileIsolationTest` (copies of accounts' media) |
| Playback preferences: languages, mode | Not stored (system locale) | section 1 | n/a |
| Library presentation (sort, filter, density) | Not present | no keys | n/a |
| Metadata, artwork, Identify corrections, pinned metadata | Shared | `metadata`, `artwork`, `identity_override`, `metadata_pin` have no `profile_id`; WATCH_STATE.md lists them as the installation's | `ProfileMigrationTest` (ownership decided per table) |
| Search history | Isolated | `recent_searches` in `profile_setting`; cleared when the viewer changes | `ProfileBoundaryTest` (session state goes with the viewer) |
| Launcher (Android TV Watch Next) | Isolated; empty for a PIN profile | Cards name their profile; dismissals per profile | WatchNext tests (not enumerated here) |
| Diagnostics and support reports | Shared, redacted | `Library.privateWords()` removes every profile's names and titles | `ProfileSecurityTest` (named, not opened) |
| Notifications to come | Not present | none | decide ownership when the table is added; `ProfileMigrationTest` will force it |

```mermaid
flowchart LR
  subgraph Installation["Installation (shared)"]
    W[Works, versions, tracks]
    M[Metadata, artwork, corrections]
    S[Shared sources: folders, SMB, WebDAV]
    E[Server addresses]
    D[Device settings]
    C[Shared copies]
  end
  subgraph ProfileA["Profile A"]
    A1[Watch state and sync]
    A2[Favourites, collections, pinned versions]
    A3[profile_setting: Home, subtitles, searches]
    A4[Account sources and their copies]
    A5[PIN verifier and back-off]
  end
  subgraph ProfileB["Profile B"]
    B1[Watch state and sync]
    B2[Favourites, collections, pinned versions]
    B3[profile_setting]
    B4[Account sources and their copies]
    B5[PIN verifier]
  end
  Installation -->|"version.visible, recomputed for the active profile"| ProfileA
  Installation -->|"version.visible, recomputed for the active profile"| ProfileB
  A4 -. never read by .-> ProfileB
  B4 -. never read by .-> ProfileA
```

**What one profile cannot do to another.** [R: WATCH_STATE.md, "A playback belongs to the profile that started it"] Playback, sync reports and marks are written to the profile that started them; choosing another profile stops playback first.

**Not protected.** The library database is not encrypted [R: WATCH_STATE.md, PIN]; a person with the device's storage can read every profile. See section 8.

## 3. Guest mode

Removed from 1.0 on 2026-11-11 ("a special Guest profile type; a guest wiped on leaving is V1.x") [R: DECISIONS.md line 1203]; brought back by the scope decision of 2026-12-13, which is the new decision that entry asked for ([D-06](DECISIONS.md#decisions)).

### Design [I]

| Question | Proposal |
| --- | --- |
| What it is | A `profile` row flagged `ephemeral` (a new migration; `ProfileMigrationTest` forces every table's owner to be decided, and a guest reuses the existing ownership). At most one guest. Named "Guest", no PIN, no accounts |
| Entering | From the profile chooser: "Guest". Offered only when it has been turned on in the Profile page (default off, so a one-profile household never sees it: "one profile is never mentioned") |
| What a guest may see | The shared sources (`profile_id IS NULL`) and their shared copies, exactly what a profile with no accounts sees today through `recomputeVisibility`. Never another profile's accounts, watch state, favourites, searches, Watch Next |
| What it may do | Play, search, browse, favourite for the session. Not: sign in to a server, add a source, delete anything, change Home, download, identify, clear history of others, set a PIN, open Sources' management. Settings shows the device's only |
| Server sync | None. Without accounts there is nothing to report to; `WatchSync` reconciles accounts, and a guest has none. Enforce it: `SyncingWatchReporter` must refuse when the profile is ephemeral, as a belt to the braces |
| Wipe on leaving | Delete the guest's `watch_state`, `watch_sync`, favourites, collections, `profile_setting` (searches, subtitle memory, Home), version preferences, in one transaction (the same statements as `resetProfile` [R: `Profiles.kt` line 161], which already does this for a profile) and stop playback first as switching does |
| Crash recovery | At start, any profile with `ephemeral = 1` is wiped before the interface appears; the last-active profile logic (B-016, every device opens the profile it had) must not open a guest: fall back to the previous real profile |
| What wiping does not do | SQLite does not overwrite freed pages and the WAL may retain old content until checkpointed; a wipe hides, it does not erase forensically. Say so, and run a checkpoint and `incremental_vacuum` on wipe if the database supports it. Mark as an open measurement |
| Lock | A guest cannot unlock another profile; the PIN gate and back-off apply unchanged. Switching away needs no PIN (it is leaving); switching to a PIN profile asks |
| Library effects | The mini-player, resume dialogs and Watch Next must never list a guest's viewing (nothing is published for it) |

**Acceptance criteria.** After leaving or a forced kill and restart, no table holds a row for the guest (a sweep over every table with a `profile_id`); guest viewing never reaches any server (a fake server records zero calls); a guest sees no account source; `ProfileIsolationTest` run with a third, guest profile; the guest is never the profile a device opens at start.

**Complexity M.** Risk: the ownership of any *future* table must be decided (already enforced).

## 4. Per-profile source visibility and download visibility

### Source visibility

What exists: account sources belong to one profile and are invisible to others; shared sources are visible to all; `version.visible` is recomputed from the active profile when it changes [R: `Library.sq` lines 465 to 477; `Inclusion.kt` `recomputeVisibility`, `recomputeInclusion`]. Whether a source or library is *included in the unified library* is the installation's (`source.included`, `excluded_section`: no profile column [R]), so a child's profile cannot hide a shared folder that the household's adult profile wants shown.

Proposal [I]: a table `profile_hidden_source(profile_id, source_id, section_id NULLABLE)`; `recomputeVisibility` adds `AND NOT EXISTS (SELECT 1 FROM profile_hidden_source ...)` for the active profile. UI in the Profile page ("Sources this profile uses"), default all on. Because `version.visible` is a stored column recomputed on every switch, **the cost of a switch is an UPDATE over all versions**; for large libraries this must be measured (no benchmark exists in this research; the existing path already does it on every switch). A hidden source's items disappear from every read that requires `visible`, including search, which `ProfileIsolationTest.everyQueryIsBoundToTheActiveProfile` already proves for visibility.

Open point: "hide for this profile" is a convenience, not a security boundary, unless the profile has a PIN and the other profile cannot unhide: the unhide control must live in the profile's own settings, and another profile with no PIN can open it. State that plainly.

### Download visibility and storage

What exists [R: `Library.sq` lines 1146 to 1157]: `download.profile_id` is `(SELECT profile_id FROM source WHERE id = ?)` at creation, so an account's copy is its profile's, and a copy of a shared source is `NULL`: visible to every profile and stored once. `visibleDownloads` returns `NULL` or the active profile's.

| Issue | Consequence | Proposal |
| --- | --- | --- |
| A shared source's copy made by profile A is visible to B | It reveals what A chose to keep | Add `requested_by` beside `profile_id`: the copy is stored once and visible in the Downloads page to everyone, or only to the requester, per a profile setting; the *file* is one |
| Storage accounting | Per-profile totals double count shared copies | Show "Yours", "Shared with the household", "Total on this device"; deleting a shared copy asks, since another viewer may rely on it |
| Removal when a profile is deleted | Account copies go with the account (exists); shared copies stay | Keep; say so in the deletion dialog |

**Complexity M. Acceptance:** two profiles, one shared source, one account source each: downloads page lists per rule; totals add to the file system's; deletion rules tested in `OfflineTest` and `ProfileIsolationTest` extensions.

## 5. Profile-specific playback and interface preferences

Which remaining device settings should move to the profile, and which must not:

| Setting | Move? | Reason |
| --- | --- | --- |
| Preferred audio language, preferred subtitle language, subtitle mode (auto, forced only, off) | New profile settings | Today the system locale decides for all (section 1); a household speaks several languages. Defaults unchanged: the system locale |
| Subtitle style | Already profile | `subtitles.style` |
| Home layout | Already profile | `home.layout` |
| Interface size (`appearance.uiScale`) | Stay device | It compensates the display, not the person; a television and a phone differ. A person-level "text size" is the operating system's [I] |
| Media Atmosphere | Candidate to move | It is a taste more than a display fact; low harm either way. Recommend profile, default off, migrate the device value to every existing profile once |
| Menu sounds, haptics, rumble, controller hints, sidebar collapsed | Stay device | Hardware and shared-screen behaviours (CLAUDE.md defaults are criteria for the *device*) |
| Online metadata | Stay device | A privacy decision for what leaves the device, which is the installation's (PRIVACY.md) |
| Volume | Neither | Session only today; keep |

A migration rule [I]: moving a setting writes the old device value to each existing profile on first start of the new version, then removes the device row; `ProfileMigrationTest` must show it.

## 6. Faster profile switching

Today: Profile page, choose a row (switch), "Log out of X" beside the list; with a PIN the gate asks; every device opens the last-used profile (B-016, B-017) [R: DECISIONS.md line 2008; `AppState.chooseProfile`, `becomeProfile`]. Settings no longer offers switching (2026-12-04).

Options [I]: (a) the navigation's profile mark opens a small switcher on desktop, tablet and phone (a long press or the mark itself); (b) on a television, a held Menu on the profile mark; (c) a keyboard shortcut with a conflict check (section 9); (d) a "Who's watching?" key on the controller is **not** proposed (the mapping is crowded, see INPUT_MODEL.md). The switcher shows each profile's initial, not titles; a PIN profile shows a lock and asks.

Constraints: switching must stop playback and record it for its profile (exists); must rewrite the Watch Next row (exists); cost is the `visible` recompute (section 4) and the sync scan of all profiles' accounts is already independent of who is active. **Acceptance:** at most two actions from any page; the PIN gate unchanged; `ProfileBoundaryTest` extended: while the switcher or the gate is open nothing behind it is reachable. **Complexity M.**

## 7. PIN and privacy

### What exists [R]

Four-digit PIN (`PinPolicy.LENGTH`), a salt and an HMAC-SHA256 verifier under a key in the platform secure store (`SealedPinKey`); five free attempts, then 30 s, 1, 2, 4, 8, then 15 min, kept with the profile across restarts (`PinPolicy.lockAfter`); a PIN's removal needs the current PIN (B-049); deleting a profile needs the PIN (`deleteProfile(id, pin, key)`, B-018); "Forgot PIN" resets the profile after a confirmation, losing everything the PIN kept private (`resetProfile`); a PIN profile opens locked at start and whenever chosen; a PIN profile publishes nothing to the launcher. Without a Secret Service on Linux the PIN key stays as before and the PIN locks the interface only (A-09's exception).

### What a PIN does not protect

The library database is not encrypted; four digits are ten thousand values; someone who can read the device's storage and the key can read any profile [R: WATCH_STATE.md, PIN]. The honest promise is: a privacy lock between people sharing a device and its screen, not a credential. Any new feature must not claim more (parental controls, section 8, depend on this).

### Candidate improvements

| Improvement | Notes | Complexity |
| --- | --- | --- |
| Lock after inactivity | Per-profile, off by default; choices 5, 15, 30 minutes, "when the screen turns off" (Android) or the session locks (desktop, where observable). Playback in progress is not idle; a locked mini-player pauses and hides the title. On a television a timeout during a film must not interrupt it | M |
| "Lock now" | One action in the profile switcher; today "Log out" does it and also asks who is watching | S |
| PIN for sensitive actions | Ask the profile's PIN to: change or remove sources, clear history, delete downloads in bulk, change parental limits. Already for removing the PIN and deleting the profile | S to M |
| Longer PIN or passphrase | Optional six digits or alphanumeric; with ten thousand values the back-off is the only guard; the database is unencrypted so a longer PIN adds little against the storage attacker | S |
| Back-off tuning | The schedule exists. Whether to count wrong entries across profiles (an attacker rotating profiles) is not needed: counts are per profile | none |
| Database encryption | Out of scope: it would need a key the person does not type, which brings back "a key beside the data" (A-09) | XL, not recommended |

**Acceptance:** an idle lock test with the clock injected (no real waiting); no title or poster of a locked profile is composed (`ProfileBoundaryTest`'s rule); the lock never fires during playback.

## 8. Parental controls

**Status:** missing; V1.5 calls it research with high risk. **Priority:** P2. **Complexity:** XL. **Confidence:** medium.

### Rating data [R, O, T]

| Source | Field | Notes |
| --- | --- | --- |
| Jellyfin | `OfficialRating` (read at `JellyfinSource.kt` line 579) | [O] Jellyfin's per-user parental settings (`https://jellyfin.org/docs/general/server/users/adding-managing-users/`): maximum allowed parental rating, block unrated items, block items with tags, allow only items with tags, access schedule, per-library access. The server enforces them for the signed-in user |
| Plex | `contentRating` (`PlexSource.kt` line 206) | [T] (Plex support pages returned 403; summary from search results only): restriction profiles for managed users limit by content rating; Plex Pass adds label-based rules; only managed users can be restricted. The server enforces them for that user's token. managed users are covered in the sources research, section 3 |
| Trakt | `certification` (`TraktProvider.kt` lines 149, 179) | A free string, mostly US-style; coverage and consistency not checked |
| Local files | none | Reflux's own metadata resolver fills `content_rating` from Trakt only where online lookup is on; with it off, local files have no rating |
| Emby, DLNA | Emby has similar fields [I]; DLNA none | |

Stored as free text: `metadata.content_rating`, `source_metadata.content_rating`, `Description.contentRating` [R]. **No normalisation exists.**

### Regional systems [I]

MPAA (G, PG, PG-13, R, NC-17), TV Parental Guidelines (TV-Y to TV-MA), BBFC (U, PG, 12A, 15, 18), FSK (0, 6, 12, 16, 18), and others (CNC, Kijkwijzer, ACB). Labels differ, equivalences are approximate, and TV and film schemes coexist. A server such as Jellyfin keeps a country mapping table (not read here). A comparable table in Reflux would be a maintained dataset, which is an ongoing cost.

### What is honest to promise

1. Reflux can hide **items whose stored rating is above a profile's ceiling**. It cannot know a rating that no source or provider gave.
2. **Unrated items** (no data): the profile's policy decides, default "hide" for a child profile, "show" for an adult one; say how many are affected.
3. A server's own limit is stronger when the child's profile signs in with its own server account that the server restricts: Reflux's limit is then a second layer. Recommend this in the profile setup text.
4. A ceiling is not a safeguard against someone who can open Settings, the database or another profile; it relies on the profile PIN and the other profile's PIN, and the database is unencrypted (section 7). Say "helps keep titles out of a child's profile", never "safe".
5. Ratings mismatches (a region's different rating for the same film) cannot be solved; the ceiling uses the stored text mapped through a table, with an "unknown label" bucket treated as unrated.

### Enforcement points

| Point | Today [R, I] | Needed |
| --- | --- | --- |
| Library reads (movies, shows, episodes, Home rows, Continue Watching, Next Up, collections) | Bound to `version.visible` | A rating predicate alongside `visible` in every read query; `ProfileIsolationTest.everyQueryIsBoundToTheActiveProfile` is the template for a sweep that proves it |
| Search and suggestions | Same reads | Same predicate; the recent-search strings of the profile are the profile's |
| Details deep links, Watch Next links (`reflux://watch/...`), Open with Reflux | `seenByActiveProfile` stops a profile opening what it cannot see | Extend `seenByActiveProfile` with the rating rule; "open with" for a file outside the library has **no rating**: apply the unrated policy |
| Downloads and Smart Offline | Downloads follow visibility | Refuse to start a copy of a hidden title; existing copies hide |
| Server's own limits | Server returns only what the account may read | Reflux must not widen: it never signs in as another account |
| Recommendations, collections, "more like this" | Derived from visible items | Same predicate |
| Artwork, descriptions, search suggestions of hidden titles | Read models | A suggestion built from titles must not leak a hidden title |
| Diagnostics | Redacted | Never include a hidden title; `privateWords` removes all anyway |

### Recommended scope

A per-profile **maximum rating** and an **unrated policy**, defaults off, set by someone who passes the profile's PIN (or by the adult profile's PIN for a child profile), enforced in the library reads; no schedules, no tags in the first version (Jellyfin and Plex provide their own); a rating mapping table covering MPAA, TV Parental Guidelines, BBFC and FSK. **Acceptance criteria:** a table-driven test of the ceiling over every rating label (including unknown, empty, mixed case, "Not Rated"); the isolation sweep passes with a child ceiling; hidden titles absent from search, Home, details by id, Watch Next, downloads, Open with; the unrated policy is stated in the UI; no network call is added.

## 9. Customisable keyboard shortcuts

**Status:** missing. **Priority:** P3. **Complexity:** M. Keyboard only; controller remapping is not included (a research candidate).

### Current bindings [R: `core/.../input/InputMapping.kt` lines 79 to 135; `desktop/app/.../Keys.kt`]

| Key | Browse | Player | Text entry (Reflux keyboard open) |
| --- | --- | --- | --- |
| Arrows | Navigate | Left and right seek; up and down navigate (volume on a desk) | Navigate |
| Enter | Select | Play or pause | Select |
| Space, K | Select | Play or pause | no |
| Escape, Backspace, Back | Back | Back | Escape and Back only |
| F, F11 | Fullscreen | Fullscreen | no |
| M | Mute | Mute | no |
| J, L | none | Seek back, forward | no |
| `,` and `.` | none | Speed down, up | no |
| O | none | The player's lists | no |
| I | Mini-player | Mini-player | no |
| Page Up and Page Down | Navigate up, down | Previous, next | no |
| Media keys, volume keys | Mapped directly | Mapped directly | Play, stop, volume |
| Menu | Menu | Menu | no |
| Ctrl or Command + 1 to 6 | Home, Movies, Shows, Search, Downloads, Sources | not from the player | not applicable |
| Tab | The toolkit's focus traversal | same | same |

Other combinations with Ctrl, Alt or Meta held are left alone so system and toolkit shortcuts keep working (`Keys.kt` comment, lines 10 and 26).

### Design [I]

| Topic | Proposal |
| --- | --- |
| Model | `Key` to `SemanticAction` is already a pure function with a context. A user table overrides entries; the default table is the code's. Bindings are `(context, keyChord) -> action`, one action per chord per context |
| Reserved, not rebindable | Escape and Back (the way out), arrows and Enter for navigation (so the interface is always recoverable), Tab, all keys while text entry is active (typing), the system's media and volume keys' defaults (adding is allowed), `Alt+F4`, `Alt+Tab`, the Windows key, and Ctrl+C/V/A (text fields) |
| Conflicts | One chord per action per context is the rule: assigning an used chord asks to swap or cancel; the same chord may be used in different contexts only where the existing table already does (J in the player, unused in browse); never a chord already reserved |
| Text entry | Unaffected: `typingOnKeyboard` ignores user bindings. The physical keyboard never presses the Reflux keyboard's keys (F-P4, D5) [R: CLAUDE.md] |
| Layouts | `Keys.kt` maps AWT virtual key codes, which depend on the layout (`,` `.` `O` `I` sit elsewhere on other layouts). Store the character's virtual code plus a human label, and show it as the key is named by the system. Whether to key on scan codes is a research question: AWT does not expose them portably [I] |
| Storage | Device-level (`setting`, one key such as `keyboard.bindings`): a physical keyboard belongs to the device and the capture UI exists only where a keyboard does. A profile-level alternative is possible, since habits are personal, but it hides bindings when someone else logs in on a shared desk. Recommend device, decided by the developer |
| Reset | "Reset to defaults" per action and for all; reachable without a keyboard (pointer, controller, touch) so a bad binding never locks someone out |
| Hints | Existing hover labels take a `shortcut` string (`Controls.kt` line 388); feed it from the live table, never from literals. A "Keyboard" help list in About or Settings generated from the same table |
| Where | Settings, "Keyboard shortcuts", desktop only (Windows, Linux); not shown where there is no hardware keyboard; Android TV keyboards: no |
| Testing | Table tests per context, conflict rules, a fixed vector from every default to its action (the default table must equal today's mapping: a regression test against `InputMapping`), persistence, reset |

**Acceptance:** with no bindings changed the mapping is byte-for-byte today's; a conflict is refused; reserved chords cannot be assigned; typing is unaffected; reset restores defaults; the hints show current chords.

## 10. Library presentation and artwork preferences

**Status:** missing [R: no keys in section 1]. **Priority:** P3. **Complexity:** M. Candidates from V1.4 and the V1.1 dependency (sorting and filtering persisted per profile) [R: V1.4.md]:

| Preference | Scope | Default | Notes |
| --- | --- | --- | --- |
| Grid density, card style, title display (always, on focus, never), per destination | Profile | Today's | Per destination means Movies, Shows, Collections, Search; store as one `library.presentation` key |
| Sort order and filters persisted per destination | Profile | Today's | Prerequisite named by V1.4 |
| Preferred artwork kind and language; backdrops on or off | Profile | Source then provider order | Artwork choice and metadata corrections are shared today (section 2); a viewer-level artwork preference ranks first per METADATA.md's precedence [R: V1.4.md says so; not re-verified]. Keep corrections shared, preferences personal |
| Spoiler protection (hide unwatched episode thumbnails and descriptions) | Profile | Off | A frequent household request [I]; it needs the watch state, which is already per profile |
| Poster versus thumbnail for Continue Watching | Profile | Today's | |

**Acceptance:** defaults unchanged for a viewer who customises nothing (V1.0 criterion 13); each preference reset with the profile; reachable and reversible by every input; UI tests under controller and touch. **Isolation:** presentation keys are in `profile_setting`, so `resetProfile` clears them (it deletes all of a profile's settings [R]).

## 11. Advanced playback preferences and configurable behaviour

### Playback (behind "Advanced")

| Candidate | Exists? | Recommendation |
| --- | --- | --- |
| Preferred audio, subtitle languages and subtitle mode | `TrackPreferences(languages, subtitleMode)` exists; mode fixed at AUTO; languages from the locale [R] | Expose as profile settings (section 5) |
| Autoplay next episode and its countdown | Not found in settings [R] | Profile setting; default today's behaviour |
| Skip behaviour (intro, recap, credits) | Offers appear in the player (D-pad up takes the offer) [R: INPUT_MODEL.md] | Per profile: always offer, never, auto-skip. Defaults offer only; auto-skip off |
| Version rules (prefer local, prefer highest quality) | Best Version chooses; `version_preference` pins per title [R] | Expose a coarse "prefer this device's copy" switch; do not weaken the planner's honesty (V1.4 states this) |
| Resume threshold, mark-played threshold | `WatchStateSyncSource.marksPlayedPast` is a source property [R] | Not a user setting in the first release |
| Default playback speed, seek step | Not found | Skip until asked |

### Application behaviour

Start-up destination (Home, last page), confirmation prompts (delete download, clear history), and "close to tray" (desktop; not found in the repository). Scope item by item; each must come with a default equal to today's behaviour.

## 12. Settings information architecture and defaults

Principles: excellent defaults (AGENTS.md); one home for each setting (decided 2026-12-04); reachable by every input; **basic first, advanced behind one entry**; nothing sent until opted in.

| Area | Level | Scope (device or profile) | Platforms | Contents (existing in plain, new in italics) |
| --- | --- | --- | --- | --- |
| Settings, "This device" | Basic | Device | All | Online metadata and artwork; Interface size; Menu sounds; Interface haptics (phone and tablet); Controller rumble (where offered); Controller hints; Media Atmosphere *(move to profile)* |
| Settings, "This device", Advanced | Advanced | Device | Desktop | *Keyboard shortcuts*; *Close behaviour and start-up destination*; *Statistics (off, informed opt-in)*; *Diagnostics and support report* (exists under About) |
| Profile, "Your settings" | Basic | Profile | All | Name; PIN; Home; Clear watch history; *Sources this profile uses*; *Languages*; *Library presentation* |
| Profile, Advanced | Advanced | Profile | All | *Idle lock*; *Parental limits (needs PIN)*; *Autoplay and skip behaviour*; *Version preference* |
| Player lists | In context | Profile | All | Subtitle appearance; audio and subtitle choice; Advanced tab (playback details) |
| About | Info | Device | All | Version, privacy, help, licences |

Defaults that are criteria and must not change [R: CLAUDE.md]: phone and tablet interface haptics off; controller rumble off; video haptics off and separate (deferred, F-003); statistics off, informed opt-in, nothing sent before it. New settings default to today's behaviour. A migration of a moved setting (section 5) is tested.

Per platform: television and controller reach every setting through the same list rows; keyboard-only items hide where no keyboard exists; touch-only items (haptics) hide where there is no motor (existing rule: "offered only where it means something").

## 13. Risks across the area

- The `version.visible` recompute on every switch (sections 4, 6) may become slow in large libraries; measure before adding more predicates.
- Features that rely on a PIN promise more than the unencrypted database allows (sections 7, 8).
- Moving settings needs migrations that are tested per profile.
- Scope pull: guest mode was removed from 1.0 on 2026-11-11 and returns with the scope decision of 2026-12-13; parental controls return as research, and building them is a separate decision.
- `ProfileMigrationTest` fails when a table is added without deciding its owner: this is the safety net for every new surface above, and the reason none of them should add a table without a `profile_id` decision.

## Evidence and limits

Opened: the repository files named above; Jellyfin's user management page (parental control settings). Not opened or not readable: Plex's restriction articles (HTTP 403, so only search summary used, labelled [T]); regional rating tables (written from general knowledge, [I]); Jellyfin's country rating mapping. No test was run; test names come from file listing and one file's function names (`ProfileIsolationTest`).
