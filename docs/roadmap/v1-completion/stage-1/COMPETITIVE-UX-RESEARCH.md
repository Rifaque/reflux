# Patterns from other media applications

Research for Beta 4 (`0.9.0-beta.4`), 2026-12-13, read on `beta-4` at `2d7333a`. Status: research; nothing here is implemented.

## Method and limits

The sources are official documentation, official release notes, official repositories and the platform vendors' design guidance. Every page below was read on 2026-12-13.

Evidence classes used in the tables:

- **Read**: the page was opened and the statement is on it.
- **Summary only**: the page could not be opened (HTTP 403 to the fetcher: `support.plex.tv`, `kodi.wiki`, `forum.kodi.tv`), and the statement comes from a search-result summary of the official page. Treat it as secondary and re-check before it is relied on.
- **Forum**: a vendor-run community forum. Secondary; it records user reports, not product commitments.
- **Not documented / could not verify**: stated plainly, no inference.

No product was run and no layout or branding is copied. "Fits Reflux?" is judged against the product rules: local first, no account, no server of Reflux's own, statistics and notifications opt-in (`PRODUCT-SCOPE.md`). Feature IDs refer to `FEATURE-INVENTORY.md`.

## 1. Home and discovery rows

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Emby | Home is a list of "sections" the user adds, repeats with different settings, drags into order: My Media, Continue Watching, Latest Media, Collections, Playlists, single collection or playlist, Recently Released, and others. Each can be limited to chosen libraries and set to poster or thumb art. An admin can copy a layout to other users. Read: https://emby.media/support/articles/apps/common/User-Prefs-HomeScreen.html | One mechanism covers fixed rows and user-built rows; per-library scope answers "why is my kids' library in my row". | Needs a server-side user model for the copy feature; a long list of types is a lot of settings. | Yes for sections, scope and order. Copy-to-users does not apply (profiles are local; `HOME-04`). | Section list with per-section source and library scope, reorder, and a title the viewer can edit. Extends `HOME-03`, `HOME-01`. |
| Jellyfin | Home sections are chosen and ordered per user in the web client's settings; the official site says sections can be customised per user. A forum moderator reports the web setting applies to other clients, other web settings only to the browser. Not documented on a docs page that names every section. Read: https://jellyfin.org/docs/general/server/users/adding-managing-users/ (only per-user preferences in passing). Forum: https://forum.jellyfin.org/t-how-to-change-home-screen-sections-globally (summary only) | Settings follow the user across clients. | Layout lives on the server, so it cannot work offline or without a server. | Concept yes; storage must be local per profile. | Keep layout in the profile, not per device. `HOME-04`. |
| Infuse | Favourites row on Home, added by default, hideable, with a chosen position and chosen favourites; extended from Apple TV to iPhone, iPad, Mac in 8.4. A library category (for example "By Genre > Action" or "Movies > Unwatched") can be pinned to Home under a typed name. Read: https://firecore.com/blog/infuse-84-extras-intros-and-favorites ; https://support.firecore.com/hc/articles/360003184653 | A saved sort or filter becomes a Home row with no separate "collection" object. | Reorder and library-icon hiding are claimed by release notes (forum summary), the blog text does not use those words. Not verified. | Yes: a local app with saved views fits exactly. | A saved library view (LIB-07) can be pinned as a Home row. Extends `HOME-03`, `LIB-10`. |
| Plex | Pinned sources in the sidebar determine what Home shows, and their order is the order of Home. Continue Watching rows are always shown; recommendation rows are controlled by the server owner. Customisation is per device; a "reset Home customisation" action exists. Summary only: https://support.plex.tv/articles/customizing-plex-web/ (403). Unpin steps read in the official forum: https://forums.plex.tv/t/how-to-change-what-is-pinned-on-the-side-bar/862030 | One gesture (pin) controls both navigation and Home; reset gives a safe way back. | Per-device state means reinstalling loses it; coupling hides why a row vanished. | Pin-drives-Home is attractive but couples two settings that `SRC-01` and `HOME-03` keep separate. | Adopt reset-to-default for Home (new, under `HOME-03`); keep pinning and Home rows separate. |
| Kodi | Default skin has no Home customisation; widgets in other skins do not refresh after a library update unless the skin forces it (forum reports, 2016-2020). Summary only: https://kodi.wiki/view/Library_update | A warning rather than a pattern. | Stale rows after a library change are the common complaint. | Relevant to `HOME-02`. | Rows must refresh on a library change event, not on a visit (test below). |

Not documented / could not verify: how Plex or Infuse choose the items of a "recommended" row; Jellyfin's exact list of section names on a docs page.

## 2. Search, suggestions and external discovery

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Plex | Discover search returns the user's servers plus streaming services; a title with no server opens a "universal" details page listing where it can be watched; a watchlist uses the same page; a setting hides "more ways to watch"; Discover is unavailable to managed accounts. Summary only: https://support.plex.tv/articles/discover/ ; https://support.plex.tv/articles/universal-watchlist/ | One search answers "do I have it, and if not where is it". | Needs Plex's account and catalogue service. Not offline. | No. Needs an account and a hosted catalogue. A local-first player has none. | Avoid. Search only what the profile's sources hold; say so in the empty state (`UX-19`). |
| Infuse | Settings offer "Up Next" / "Watching" lists on top of Home; Trakt sync is user-linked. A forum user reports the next episode is not offered when marked watched through Trakt sync (one report). Forum: https://community.firecore.com/t/sync-trakt-watchlists-with-infuse-next-up-and-playlists/35728 (summary only) | Optional external account, never required. | Behaviour of Trakt-driven next-up not documented officially: could not verify. | Optional linking already exists in Reflux (Trakt); keep optional. | No new item; record that "next up" must not depend on a linked account. |
| Jellyfin / Emby | Search is a server function; clients send a query. Not documented on the pages read (`jellyfin.org` libraries and tasks pages do not cover search). | n/a | Could not verify. | n/a | None. |

## 3. Library sort and filter on phone, tablet, desktop and TV

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Infuse | Sort is chosen per library category; users report there is no filtering and ask for Jellyfin-style filters (forum: https://community.firecore.com/t/multiple-filters-at-the-same-time-from-library/19001 , summary only). Official: browsing is organised as categories such as By Genre and Movies > Unwatched (https://support.firecore.com/hc/articles/360003184653, Read). | Category browsing is fast on a remote. | Filters cannot be combined (forum). | Partly. Categories are a good TV entry point. | Offer ready-made views (Unwatched, By genre) on TV, combined filters elsewhere. `LIB-05` to `LIB-07`. |
| Findroid / Swiftfin | README lists neither sort nor filter features. Findroid: https://github.com/jarnedemeulemeester/findroid ; Swiftfin: https://github.com/jellyfin/Swiftfin (Read). Their behaviour is not documented in the READMEs: could not verify. | n/a | n/a | n/a | None. |
| Plex, Emby, Kodi | Library sort and filter UI not documented on any page opened. Could not verify. | n/a | n/a | n/a | None. |

Finding: no opened official page documents combined filters on a phone. The requirement set in `LIB-03` to `LIB-07` therefore rests on Reflux's own acceptance criteria, not on a reference pattern. Platform guidance on TV (section 12) is the only reference for how a filter control is reached with four keys.

## 4. Sources, libraries and folders; pinning to navigation

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Jellyfin | A library is "a virtual collection of media" that can draw from several folders (paths); libraries can be added or removed at any time; the mixed content type is discouraged for unreliable metadata. Read: https://jellyfin.org/docs/general/server/libraries/ | Clear split between where files are (folders) and how they are presented (library). | Server-side only. | The split fits `SRC-02` to `SRC-04` (a pinned page is a presentation of one source or library). | State in the UI whether a pin is a source or a library; discourage mixed pages as Jellyfin does, and name the mixed case (`SRC-04`) as films and shows. |
| Plex | Pinned libraries form the sidebar; hover menu offers Reorder and Unpin; "More" lists unpinned sources; per-device. Read (unpin only): https://forums.plex.tv/t/how-to-change-what-is-pinned-on-the-side-bar/862030 ; summary only: https://support.plex.tv/articles/customizing-plex-web/ | Pin, reorder, unpin and "everything else one step away" is the model `SRC-01` and `LIB-02` ask for. | Pins are lost on reinstall (summary). | Yes, with pins stored per profile. | `SRC-01` acceptance already covers pin, reorder, unpin and the "More" equivalent; add a reset action. |
| Emby | Library order list is separate from Home section order; a community answer says section order affects only the vertical layout while library order sets the menu order in the horizontal layout (Forum, summary only). Read for the lists: https://emby.media/support/articles/apps/common/User-Prefs-HomeScreen.html | Two lists, two jobs: navigation order and Home order. | Easy to confuse. | Supports keeping navigation pins and Home rows separate. | As in section 1. |
| Kodi | Library mode versus file mode: the wiki page for it could not be opened. Could not verify. | n/a | n/a | n/a | None. |

## 5. Details page and related content

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Infuse | Extras (deleted scenes, interviews, trailers) appear with a film or show in the Library, from a server or scanned locally; edition tags show only in the Library. Read: https://support.firecore.com/hc/en-us/articles/215090947-Infuse-Settings (the article is about file naming and metadata). | Related material sits on the item's own page. | Depends on file naming. | Yes for local extras. | Extras and editions as sections of the details page. New, not in the inventory (suggest `UX-*` or a `LIB-*` item). |
| Plex | Universal details page lists where a title can be watched (Discover). Summary only. | Single page per title. | Needs the hosted catalogue. | No (see section 2). | Avoid. |
| Others | "More like this" or cast-based related rows: not documented on any page opened. Could not verify. | n/a | n/a | n/a | None. |

## 6. Mobile episode lists and season switching

Not documented on any official page that could be opened for Plex, Infuse, Jellyfin, Emby or Kodi. The Findroid and Swiftfin READMEs name seasons and episodes only as supported media types (Findroid README, Read). No pattern is recorded here. Reflux's own requirements (`DOWN-07` shows by season; `LIB-06`) stand without a reference; the design is for `UX-AND-DESIGN-SPECIFICATION.md` to decide, and it must be checked on a 360 dp phone and a remote.

## 7. Downloads and offline organisation

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Emby | Series download jobs have: "Unwatched Videos Only" (watched items are removed from the device), "Automatically Download New Content", and an item limit. The app fetches by a periodic background sync. Offline, the app shows a button to view downloads. Read: https://emby.media/support/articles/Sync-Jobs.html ; https://emby.media/support/articles/Offline-Access.html | A series rule (keep N unwatched, take new ones) is the organising idea, not a flat list. | A server converts and queues the files; sync is periodic, not instant. | The rule fits a local player that downloads direct files from a source. Server conversion does not apply. | Per-show rules: keep next N unwatched, remove watched, take new episodes. New (extends `DOWN-07`, `DOWN-04`). Each rule off by default, with storage shown (`DOWN-05`). |
| Plex | Downloads screen from the user menu with in-progress and completed items; storage location and limit; only movies and episodes; Plex Pass gating. Transfers need the app in the foreground. Summary only: https://support.plex.tv/articles/download-ios-android/ (403). | One screen for the queue. | Foreground-only transfer is the pattern to avoid; `DOWN-01` asks for background downloads on Android. | Screen yes; foreground limit no. | `DOWN-03`, `DOWN-05` as written; no change. |
| Findroid | README lists "Offline playback / downloads" and nothing on organisation: could not verify further. Read: https://github.com/jarnedemeulemeester/findroid | n/a | n/a | n/a | None. |

## 8. Background library monitoring and new-episode notifications

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Jellyfin | "Scan Library" is a scheduled task that can be run manually; its interval and any real-time monitoring switch are not on the pages read. Read: https://jellyfin.org/docs/general/server/tasks/ ; https://jellyfin.org/docs/general/server/libraries/ (no mention). Not documented: could not verify. | Manual run next to a schedule. | Server job; a client has no equivalent. | The scan-now plus schedule pairing fits `NOTIF-02`. | Provide "check now" next to the interval setting. |
| Kodi | "Update library on startup" scans for new content at each start; widgets may not refresh afterwards (forum). Summary only: https://kodi.wiki/view/Library_update | Simple and predictable. | Stale rows afterwards; nothing while closed. | Startup check is the cheap floor, with no permissions. | A startup check is the baseline; background checks are additive (`NOTIF-01`). |
| Android platform | `PeriodicWorkRequest` minimum repeat interval is 15 minutes; the interval is a minimum, not exact; constraints (network type, battery not low, charging) can delay or skip a run. Read: https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work | A documented, battery-aware way to poll a source with no server of Reflux's own. | No instant push; no equivalent on Windows or Linux in this page. | Yes on Android only. | Polling with battery and network constraints; desktop checks run at start and while running. State the delay to the viewer. Extends `NOTIF-01`. |
| Android notifications | Group notifications that are complete on their own and benefit from individual actions; otherwise update one notification. Four or more ungrouped notifications are grouped automatically; the summary id must stay constant and be updated. Read: https://developer.android.com/develop/ui/views/notifications/group | Rule for when to group and when to merge. | Behaviour differs on some device types. | Yes. | New episodes of one show merge into one updated notification; separate shows group under a summary (`NOTIF-05`). |

Not documented / could not verify: whether Plex, Emby or Infuse notify a client about new episodes without a server push.

## 9. Phone-specific patterns

Only platform guidance was readable; no media application's phone-specific pattern is documented on a page that opened. Findroid lists picture-in-picture, chapter gestures, trickplay and a skip button for media segments (README, Read), which are playback features outside this note's scope and already tracked elsewhere. Phone requirements for Home, libraries and downloads remain Reflux's own.

## 10. TV remote navigation

| App | Observed pattern (source) | Benefit | Limitation | Fits Reflux? | Proposed adaptation |
| --- | --- | --- | --- | --- | --- |
| Android TV guidance | Four-way D-pad is the primary input; categories on the vertical axis and items in a category on the horizontal axis; avoid nested hierarchies; Back goes to the previous destination and eventually to the launcher, never gated by a confirmation or loop; with left navigation Back moves focus to the active menu item, with top navigation it scrolls to top and focuses the menu; no on-screen back button; show Cancel where the only actions confirm or destroy; deep links simulate manual navigation so Back reaches the app's start destination; place controls so each has a straight D-pad path. Read: https://developer.android.com/design/ui/tv/guides/foundations/navigation-on-tv (fetched as `/guides/foundations/navigation-on-tv`) | A checkable rule set for every TV page. | Platform guidance, not a product. | Yes. | Use as the review checklist for `UX-20` on TV, notification deep links (`NOTIF-08`) and pinned pages (`SRC-01`). |
| Infuse | Category browsing with long-press on the select button to add a favourite or list (Read: https://support.firecore.com/hc/articles/360003184653). | Uses the remote's one extra gesture. | Hidden gesture. | Reflux already maps X and Menu to quick view; keep one discoverable path. | Offer "pin this view" on the long-press menu and in a visible action. `LIB-07`, `SRC-01`. |
| Kodi, Plex, Emby, Jellyfin TV | Remote behaviour not documented on any page opened (the Jellyfin Android TV README only states its platforms and branches). Could not verify. | n/a | n/a | n/a | None. |

## 11. Motion and transitions with meaning

No media application's motion rules were found in the pages opened. The Android predictive-back page returned HTTP 404 and was not read. The only motion-relevant finding is behavioural: a back or focus movement must land where the viewer expects (section 10). Reflux's motion work stays governed by its own rules (`UX-14`, `UX-21`); no external pattern is adopted. Not documented / could not verify.

## 12. Cross-cutting findings

1. Where documentation exists, the shared model is: a small set of navigation entries the viewer chooses and orders, a separate Home layout the viewer chooses and orders, and a reset to default. This is Emby (two lists), Plex (pins) and Infuse (pinned views).
2. The strongest local-first idea is Infuse's: any saved sort or filter can be pinned as a Home row, so no new object type is needed.
3. Emby's per-series download rule (unwatched only, take new, item limit) is the only documented organising principle for offline content among the sources read.
4. Plex Discover, the universal details page and hosted recommendations all depend on an account and a hosted catalogue, so they are outside Reflux's rules.
5. Documentation for sort and filter on phone, season switching, related content, phone gestures and motion is absent from the readable official sources. Nothing was invented to fill the gap.

## Adopt / adapt / avoid

**Adopt**

- Reset-to-default for Home and navigation customisation.
- Back-button and focus rules from the Android TV guidance, as a review checklist.
- Group-or-merge rule for notifications, with a constant summary id.
- A "check now" action beside a polling interval.

**Adapt**

- Emby's section list (type, library scope, reorder, title) with local per-profile storage and no copy-to-users.
- Infuse's pin-a-saved-view-to-Home, with the view defined by `LIB-07`.
- Plex's pin, reorder, unpin and "more" list, stored per profile.
- Emby's series download rules, off by default, with storage shown, no server conversion.
- Jellyfin's library-versus-folder split, shown as source versus library in pinned pages.
- Android periodic work for new-episode checks on Android; start-up and while-running checks on desktop.

**Avoid**

- Hosted discovery: Plex Discover, universal details, watchlists that need an account.
- Foreground-only transfers (Plex mobile downloads).
- Pins that silently drive Home (Plex), because two settings change at once.
- Hidden long-press gestures as the only way to pin.
- Home rows that refresh only on a visit (Kodi widgets).

## Adopted patterns mapped to the inventory

| Adopted pattern | Feature ID | Change to the existing record |
| --- | --- | --- |
| Home sections with source scope, order and editable titles | `HOME-03` | Add per-section library scope and a title the viewer can edit |
| Saved library view pinned as a Home row | `HOME-03`, `LIB-07`, `LIB-10` | Add pin-as-row; stored view must be addressable by ID |
| Reset Home and navigation customisation | new (under `HOME-03`, `SRC-01`) | A reset action with a confirmation that names what returns to default |
| Pin, reorder, unpin, "more" list | `SRC-01`, `LIB-02` | Already specified; add reset and the pin kind (source or library) |
| Source versus library shown on pinned pages | `SRC-02` to `SRC-04` | Name the kind in the page header |
| Per-show download rules (keep next N, remove watched, take new) | `DOWN-07`, `DOWN-04` | Add rules, default off; show storage used (`DOWN-05`) |
| Extras and editions on the details page | new | Not in the inventory; local extras only |
| Group-or-merge notification rule | `NOTIF-05` | Add the merge-per-show and constant summary id criteria |
| Check now next to the interval; delay stated | `NOTIF-01`, `NOTIF-02` | Add the manual action; state the 15-minute minimum on Android |
| Start-up check as baseline | `NOTIF-02` | Document that a start-up check runs without any permission |
| TV back and focus rules as a review checklist | `UX-20`, `NOTIF-08`, `SRC-01` | Add as acceptance criteria for TV pages |
| Row refresh on library change, not on visit | `HOME-02` | Add a test that a new item appears without leaving Home |
| Search limited to the profile's sources, stated in the empty state | `UX-19` | Add the text requirement |

## Gaps that need other evidence

- Combined filters on a phone, season switching, mobile episode lists, related content and phone gestures: no official reference was readable. If these matter, the developer can supply screenshots or a local trial of the applications, and the design can be reviewed against Reflux's own criteria.
- Plex pages (`support.plex.tv`) and the Kodi wiki returned HTTP 403 to automated fetching. Their entries above are summary only and should be re-read in a browser before any is quoted in a decision.
