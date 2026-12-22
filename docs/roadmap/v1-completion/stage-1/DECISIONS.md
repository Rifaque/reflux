# Decisions of the Beta 4 Completion Programme

What has been decided, what the research recommends, and what waits for the developer. The project's decision log is [DECISIONS.md](../../../decisions/DECISIONS.md); the scope decision is recorded there and this document holds its detail. **A recommendation is never a decision**: a row under [Pending decisions](#pending-decisions) becomes one only when the developer takes it and the log says so.

## Decisions

Taken by the developer, 2026-12-13.

| ID | Decision | What it changes | Evidence |
| --- | --- | --- | --- |
| D-01 | Everything planned for 1.1, 1.2, 1.3, 1.4 and 1.5 belongs to 1.0 | Replaces "1.0 adds no features" and the sequence 1.1 to 1.5. It is scope, not a statement that anything is built | [V1X-ROADMAP-ABSORPTION.md](V1X-ROADMAP-ABSORPTION.md) |
| D-02 | Releases after 1.0 are planned separately, later | 1.1 to 1.5 have no content until then; 2.0 stays a long-term vision | [ROADMAP.md](../../../ROADMAP.md) |
| D-03 | The programme has three stages: planning, implementation, qualification. Stage 1 changes no production code, version, dependency or infrastructure | Nothing is built, deployed or released by this stage | [README.md](README.md) |
| D-04 | Scope added beyond the old plans: pinned sources with films, shows and mixed pages; background monitoring and notifications; an update system; the Downloads redesign; the interface and motion requirements; Windows start and resize; the arrow-key investigation; the website's redesign | New records in the [inventory](FEATURE-INVENTORY.md) beside the absorbed ones | [PRODUCT-SCOPE.md](PRODUCT-SCOPE.md) |
| D-05 | Lasting Linux sign-ins are never made by storing credentials in plaintext | Limits LINUX-01 | [SOURCES-AND-DISTRIBUTION-RESEARCH.md](SOURCES-AND-DISTRIBUTION-RESEARCH.md) |
| D-06 | D-01 brings back what earlier decisions had ruled out of 1.0, and so replaces them for 1.0: guest mode and Plex Home managed users (2026-11-11, "not to be reintroduced without a new decision"); playback in the background on Android (2026-10-13); downloads that continue with Reflux closed (2026-10-14) | PROF-01, SRC-07, PLAY-04, DOWN-01. The old entries stay in the log as history | [DECISIONS.md](../../../decisions/DECISIONS.md) |
| D-07 | The interface rules, motion requirements and exclusions are requirements for the application and the website. Among them: nothing scales from zero, 0.97 is the smallest start, and pressed buttons scale to 0.97 | Replaces "Pressed is a dim, not a shrink". The fault that led to that rule must not return (UX-05) | [UX-AND-DESIGN-SPECIFICATION.md](UX-AND-DESIGN-SPECIFICATION.md) |
| D-08 | The website's redesign is a workstream of its own with an exploded view of the real interface. Frames of Sintel, Big Buck Bunny and Elephants Dream are not liked; Tears of Steel is | WEB-01 to WEB-13 | [WEBSITE-REDESIGN-PLAN.md](WEBSITE-REDESIGN-PLAN.md) |
| D-09 | The seventeen criteria of 1.0 are kept and reconciled with the larger scope | QA-04, [RELEASE-GATES.md](../stage-3/RELEASE-GATES.md) | [V1.0.md](../../releases/V1.0.md#criteria) |
| D-10 | The Galaxy Watch is not a target | Nothing to plan | — |

Taken by the developer later on 2026-12-13, with the programme's new identity:

| ID | Decision | What it changes | Evidence |
| --- | --- | --- | --- |
| D-43 | The programme is the **Beta 4 Completion Programme**. Its three stages belong to Beta 4 | Names and headings. Stage 1's work is continued, not started again | [README.md](../README.md) |
| D-44 | The next version is `0.9.0-beta.4`. The first stable version stays `1.0.0` | Answers D-20. The source still declares `1.0.0-rc.1`; it changes on the developer's order (UPD-12) | [VERSIONING.md](../../../release/VERSIONING.md) |
| D-45 | `rc-1` is kept unchanged as history. `beta-4` is the active branch with all of its commits; features are made on branches from it. The fix-only freeze of RC 1 does not govern Beta 4 | Answers D-21 | [RC1-BASELINE.md](RC1-BASELINE.md#the-branches) |
| D-46 | `1.0.0-rc.1` is a later programme of its own with its own freeze, qualification and gates. January is possible, without a commitment | Nothing here is a release candidate's plan | [RELEASE-GATES.md](../stage-3/RELEASE-GATES.md#after-beta-4) |
| D-47 | RC 1's Parts 1 to 8.10 are Beta 4's baseline. Their names, dates and results stay as written | They are history, not results of Beta 4 | [RC1-BASELINE.md](RC1-BASELINE.md) |
| D-48 | The requirement groups A to L are approved: Android's start, pins of single libraries, the smart features, Home, search, the phone, details pages, movement, backgrounds, filters by device, the two Android devices | 32 new records; 12 earlier ones extended | [PRODUCT-SCOPE.md](PRODUCT-SCOPE.md#requirement-groups-a-to-l) |
| D-49 | There is no page for cast or for a person. Other applications are studied for what they do well; their design is not copied | DETAIL-03; the form of the research | [COMPETITIVE-UX-RESEARCH.md](COMPETITIVE-UX-RESEARCH.md) |
| D-50 | The Nothing Phone (2a) and the Xiaomi Pad 7 are used during Stage 2 | QA-05, PERF-04 | [PLATFORM-QUALIFICATION.md](../stage-3/PLATFORM-QUALIFICATION.md#the-physical-android-matrix) |

D-20 and D-21 were questions until then and are no longer pending.

Unchanged: local first with no Reflux account or backend; the versioning policy; GPL-3.0-or-later; statistics off; haptics and rumble off by default; Vega OS, controller remapping (F-005), themes, a television mini-player, a transcoder of Reflux's own, Snap, AppImage and recommendations by AI stay outside 1.0.

### Taken when Stage 2 opened (2026-12-13)

The developer opened Stage 2 and answered the questions of Phases 0 to 2. The log has them as [one entry](../../../decisions/DECISIONS.md).

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-22 | On a phone, pinned entries are a row at the top of Movies and Shows and a list in Profile. Six pins at most; the rest are in Sources. A mixed page orders films and shows together by title, with a choice of All, Films or Shows | As recommended | SRC-01 to SRC-04 |
| D-23 | "Date added" is the server's own date for a server, the file's earliest time for a folder or share, and the newest episode for a show. A date that is missing, zero or in the future is replaced by when Reflux first saw the file, and such a file never comes first | As recommended | LIB-11, HOME-02 |
| D-32 | Casting is not built | As recommended. The evidence: [SOURCES-AND-DISTRIBUTION-RESEARCH.md](SOURCES-AND-DISTRIBUTION-RESEARCH.md) | SRC-09 |
| D-40 | Buttons scale to 0.97 when pressed; cards and televisions keep the dim. A wrong PIN shakes less on a television. Pages move from 0.96 to 0.97; the first arrival stays 1.04. Text in buttons grows step by step towards half the button's height where the label fits | As recommended | UX-05, UX-09 to UX-12 |
| D-53 | Android's status bar stays visible while browsing, drawn over the page, and is hidden only in the full player | As recommended | UX-25 |
| D-55 | The version becomes `0.9.0-beta.4` now; nothing is tagged or published by it | UPD-12 | [VERSIONING.md](../../../release/VERSIONING.md) |

D-11 and D-51 waited for renders. The developer compared four of them side by side (as it was; without the light; without it and a slight or a stronger blue tint) and chose the second the same day: no light, no tint.

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-11 | The neutral colours stay as they are. No blue tint, neither slight nor stronger; cards, surfaces and the sidebar must not look blue | **Against the recommendation** (a trace of blue). It replaces "neutrals are tinted slightly blue" (CO-01) in the requirement. The bound of the saturation test stays at 0.06, and a second test holds the three grounds to today's grey | UX-18 |
| D-51 | The pale light goes from Downloads, Settings, Profiles, Sources and About. It stays on the first-run and empty pages it was made for | As recommended | UX-28 |
| D-56 | The six sizes a page is reviewed at: phone 360 × 780 and 780 × 360, small tablet 960 × 600, large tablet 1280 × 800, desktop 1440 × 900, television 960 × 540 (dp) | "The six sizes" of UX-22 had not been named anywhere | UX-22, [REVIEW-SHEET.md](../stage-2/REVIEW-SHEET.md) |

Taken by the developer, 2026-12-15.

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-57 | Recently Added keeps each work's own date of addition (LIB-11, D-23), and its reading being slower is accepted: 22 ms became 35 ms in the median on 11,000 files, and a study of making it faster found nothing worth its change | The step of Run 1's performance gate that was slower is accepted; the order is not reverted | [RUN-1-CLOSURE.md](../stage-2/RUN-1-CLOSURE.md#e-performance) |

Taken by the developer, 2026-12-16 (Run 3).

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-58 | On Windows and Linux the desktop player's volume is the operating system's master volume: one volume, no separate Reflux volume. Reflux's changes set the master volume and outside changes (keys, the system's controls, the developer's own key mappings) show in Reflux. Where the master volume cannot be reached, Reflux says so and never presents its own volume as the system's. Android and televisions keep their system media volume | PLAY-17 is built as the default, not as an option. Replaces the research's "opt-in setting" recommendation | [SYSTEM-VOLUME.md](../stage-2/run-3/SYSTEM-VOLUME.md) |
| D-59 | The desktop player has no permanent volume slider beside the seek bar. A volume button among the player's controls opens a volume overlay of its own, separate from settings: a horizontal bar just above the speaker button, outside the controls' layout, covering none of them, for pointer and touch. A change by keyboard or controller shows a small indicator, a speaker and a short bar with no background, at the bottom right of the player (refined 2026-12-17; first built as a vertical indicator on the left). Neither is added on Android or televisions | Replaces the bar's Mute and slider (PLAY-16 AC-5 is read against the button) and the vertical slider at the right under research | PLAY-16, PLAY-17 |
| D-60 | The operating system's own volume display is suppressed only by a supported, tested means; no shell manipulation, hooks, registry changes or third-party utility. Where there is none, it stays beside Reflux's indicator | Research 2026-12-16 found no supported means on Windows | PLAY-17 |
| D-61 | Home keeps each row's heading and drops the line of explanation beneath it | HOME-12; the reason stays in the data and in what a screen reader says (AC-HOME-05-1) | HOME-12 |
| D-62 | When Home's default order changes, a profile whose stored order is exactly the old default moves to the new one; a profile that changed its order or hid a row is left untouched. The new order itself waits for the developer's approval of a render | HOME-12 | HOME-12 |
| D-63 | Hidden Gems keeps its rule of more than 30 days in the library (`HomeRules.GEM_DAYS`) | HOME-12 | HOME-12 |
| D-64 | AC-UX-29-2 stays at 50 ms. The 80 ms in the code does not change it; if 50 ms cannot be reached, the measurement comes to the developer before the criterion changes | UX-29, B-203 | UX-29 |
| D-65 | No new picture provider (TMDB) for episode stills for now; Search keeps Jellyfin, Plex and Trakt | AC-SEARCH-07-8 stays not met by this route | SEARCH-07 |
| D-66 | The integrated sidebar (UX-30) is not approved: no redesign is built until the developer has seen real renders, with the material and the tablet's behaviour | UX-30 waits | [SIDEBAR.md](../stage-2/run-3/SIDEBAR.md) |
| D-67 | UX-30 approved after the real renders (2026-12-16): a **solid** column attached to the window's left edge, part of the layout, in the manner of a well-integrated desktop sidebar (inspiration only; Reflux's own look, no platform imitation). No floating card or deck, no glass or frosting, no margin at the window's edge; the page and its artwork begin at the column's right edge and never run under it. Desktop (Windows, Linux): fixed, expanded and shrunk states kept, content reflows. Tablet: a fixed rail, the small tablet included; no automatic collapse. Television: a narrow rail at rest that opens over the page without moving it; remote navigation, focus restoration and safe areas kept; frame times measured before and after (B-200). Phone: unchanged. Refinements of spacing, type, sizes and transitions are allowed within this direction. Supersedes D-66 | The developer reviewed the renders (the frosted variants rejected) | UX-30, [SIDEBAR.md](../stage-2/run-3/SIDEBAR.md) |
| D-68 | Home's recommended default order (HOME-12), approved from the render: Continue Watching, Recently Added, Latest, Because You Watched, Hidden Gems, Highly Rated Unwatched (the row called Ready to Watch until now), New Episodes, Favorites, Favorites Not Yet Watched, Stunning in 4K HDR, Collections, Genres, TV Shows, Movies, Recently Watched (last). The hero stays above. A row still appears only when its own rules and minimum are met | Completes D-62 | HOME-12 |
| D-69 | Hidden Gems: rated **8.0** or higher (7.5 in the code until now), never played, in the library for more than 30 days (D-63 kept), with its existing minimum. The daily shuffle stays, **weighted towards higher ratings**: a higher-rated film tends to come earlier, but the order is not fixed and changes from day to day. The render showed 8.5; the developer set 8.0 and the weighted shuffle afterwards, 2026-12-16 | Approved with D-68, then refined | HOME-12 |
| D-70 | Home is customisable per profile: rows reordered, each row shown or hidden, the recommended order and the recommended visibility restorable. Kept per profile across restarts and upgrades. Hiding a row hides it only; its data and rules are untouched; a shown row with too little still does not appear. One editor for remote, controller, keyboard, pointer and touch, not one for the desktop alone | The developer's requirement, 2026-12-16 | HOME-12, HOME-03 |
| D-71 | The migration of D-62, precisely: a profile whose stored layout is exactly the previous default (order and nothing hidden) moves to the new default; any other stored layout (a changed order, any hidden row) is kept as it is. It runs once, recorded by a layout version, and is tested for the exact default, a custom order, custom visibility, a repeat run, missing and older data, a new profile, restoring the default and a restart | Approved 2026-12-16 | HOME-12 |
| D-72 | **Latest** and **New Episodes** are different rows. Latest is recent releases at the level of works: films released recently and shows with an episode released recently, **each show once** however many of its episodes qualify. New Episodes is episodes: each newly released episode its own landscape (16:9) card with the episode's own still, naming the show and the episode; several from one show are several cards; a show in Latest does not take its episodes out of New Episodes | The developer's clarification, 2026-12-16 (see B-210) | HOME-12 |
| D-73 | The sound disliked in B-203's listening check is the **open** sound (choosing a poster or a navigation item), not the confirm sound. It is replaced by one of several alternatives auditioned on the Fire TV; the developer chooses. The move and close (Back) sounds stay | The developer, 2026-12-16 | B-217, UX-29 |
| D-74 | Desktop master volume on Linux (PLAY-17) is supported across distributions and desktops, not one: GNOME, KDE Plasma, Cinnamon, Xfce and others, on X11 and Wayland; Ubuntu, Fedora, Debian, Arch, Linux Mint, CachyOS, Bazzite and less common distributions; PulseAudio, PipeWire (with or without its PulseAudio layer) and, where that is all there is, ALSA; the packaged forms Reflux ships. Not every combination is tested; the design must not depend on one desktop or one tool being present, and where none can be reached Reflux says so (D-58) | The developer, 2026-12-16 | PLAY-17 |
| D-75 | The Ubuntu and CachyOS QA VMs, whose snapshot disks are missing (found 2026-12-16), are left as they are: configurations, base disks and other files untouched, nothing deleted. Linux master volume is verified meanwhile in WSL2 Ubuntu with a real `pactl` (an adapter result, not a Linux desktop session); desktop-session verification stays owed. No disk-heavy VM work while C: is at 97 %. Recovery of the snapshot files is assessed when the current work is done; a recovery plan comes to the developer before either VM is changed | The developer, 2026-12-16 | VERIFICATION |
| D-76 | The Ubuntu and CachyOS QA VMs were deleted by the developer, deliberately (their snapshots had been removed earlier to reclaim storage). No recovery, reconfiguration or reinstallation during Run 3 or Run 4. Linux is verified meanwhile at the adapter level in WSL2, with its limits stated. **Native Linux desktop-session verification is deferred, by schedule, to Beta 4's final testing after Run 4**, when fresh Ubuntu and CachyOS QA VMs are created for the final device and platform verification. Supersedes D-75's recovery assessment | The developer, 2026-12-16 | VERIFICATION, PLAY-17 |
| D-77 | AC-HOME-10-2 covers the hero's suggestions too, its last-resort "From your library" fill included: a work the profile finished is never suggested again there. A hero with nothing unfinished left shows fewer suggestions, or none | The developer, 2026-12-17 (H3 review, R1) | HOME-10, HOME-06 |
| D-78 | AC-HOME-10-4's "more of the profile's viewing" is the number of distinct works behind a genre or other taste signal, finished or started alike: a higher count always ranks above a lower one, and recency only breaks ties. A started work still weighs less than a finished one when a work is scored | The developer, 2026-12-17 (H3 review, R3) | HOME-10 |
| D-79 | AC-HOME-10-5's rows of suggestions are Because You Watched, Highly Rated Unwatched, Hidden Gems and the genre rows. 4K HDR and the series and other category rows are not suggestions and are not held to the four-of-eight limit | The developer, 2026-12-17 (H3 review, R4) | HOME-10 |
| D-80 | The hero's well-rated suggestions follow the profile's taste first; the day's order only breaks ties between equal scores, deterministically. The same first suggestions may therefore stay from day to day | The developer, 2026-12-17 (H3 review, R5) | HOME-10, HOME-06 |
| D-81 | More Like This stays a list of similar works (series, people, genres and years). It never falls back to the profile's taste; with too few similar works it shows fewer, or none | The developer, 2026-12-17 | B-216, DETAIL |
| D-82 | **The Beta 4 completion plan is adopted** ([BETA-4-COMPLETION-PLAN.md](../BETA-4-COMPLETION-PLAN.md)): four phases replace the runs, and the [criteria register](../BETA-4-CRITERIA-REGISTER.md) is the one operational status record; the run documents stay as history, their figures unchanged. Run 1's eleven unmet criteria and AC-HOME-01-5 and AC-HOME-06-5 are outstanding. AC-HOME-01-5's text now names B-210's rule (a show in Latest does not count towards its two rows); the behaviour is unchanged. AC-SEARCH-07-9 belongs to Batch 2.4, its device checks to Phase 3. Every earlier approved requirement of Phases 5 to 10 stays in scope; what in Phases 9 and 10 is new or ambiguous is brought to the developer, not added or dropped. Release gate C4 stands: D-76's "final testing" is Phase 3, when a clean Ubuntu QA VM is created and Linux is qualified there; not in Phase 2, and the deleted VM is not a waiver. Batches 2.1 to 2.4 are approved; 2.5 to 2.9 wait for their decisions; 2.10 adds no scope. No full regression after each task in Phase 2: targeted checks, with the consolidated run in Phase 3 | The developer, 2026-12-17 | BETA-4-COMPLETION-PLAN.md, the register, HOME-01, SEARCH-07, gate C4 |
| D-83 | **Navigation is organised by sources and libraries, not by Collections.** A profile pins whole sources, libraries or folders; each pin can be given its own mark, reordered, hidden or removed. A phone's bar keeps Home, Movies, Shows and Search, and holds a fifth place the profile chooses (a pinned place, Collections, or none); profile access stays at the top of the page, not in the bar. Tablets, desktops and televisions show every shown pin. Collections is no longer a selector above Movies and TV Shows (B-214's selector is removed, which answers B-218) and not a destination every profile passes through: it is in the navigation once the profile has collections of its own or turns it on, and otherwise reached from Home's rows and a film's page. No collection or pin is deleted or migrated; the new fields are additive and Beta 3 still reads the pins. Implemented as recorded in NAVIGATION.md, "Pinned places and the navigation's arrangement" | The developer, 2026-12-19 (Beta 4 completion brief) | SRC-01, SRC-12, LIB-08, B-214, B-218 |
| D-84 | **The website redesign (WEB-01 to WEB-12) is a Beta 4 deliverable**, not only gate D6's describing site, with an **exploded-view hero on Home** (WEBSITE-REDESIGN-PLAN.md D5) built from real captures; the plan's other recommendations D1 to D11 are adopted as recommended. Motion, reduced motion, accessibility, metadata and truthful claims are required; the site is deployed only with the developer's approval. Also required for Beta 4 from the same brief: a coherent motion system (page transitions, skeleton-to-content handoff, origin-aware menus, search expansion, a drawn checkmark, micro-interactions), empty states that teach the next step, disabled controls that say why, and acknowledgement of input within 400 ms | The developer, 2026-12-19 (Beta 4 completion brief) | WEB-01 to WEB-13, D-42, UX |
| D-85 | **Provisional: the recorded recommendations of D-24, D-25, D-27, D-28, D-29, D-30, D-33, D-35, D-36, D-37, D-39, D-52 and D-54 are adopted so that batches 2.5 to 2.9 can be built** (the Beta 4 completion brief of 2026-12-19 asks for the remaining scope to be implemented, and gives ordinary engineering decisions within approved scope to the implementation). Each is applied exactly as its "Recommendation" column reads, is reversible, and the developer may replace any of them at review; code built on one names it. **Not adopted, still the developer's:** D-26 (engine licences), D-31 (other parties' terms, read before code), D-34 (a security review first), D-38 (equipment), D-41 (Windows signing), D-37's custody of the release key (no key is made or stored; verification is built and tested with test keys only), PROF-08 | Implementation, 2026-12-19, under the brief's authority; for the developer's review | Batches 2.5 to 2.9 |
| D-86 | **Beta 4's scope is closed.** What was not built by 2026-12-20 is deferred to after Beta 4, except what a release gate needs: 50 criteria deferred, 14 kept, 5 on branches awaiting a merge ([register](../BETA-4-CRITERIA-REGISTER.md#totals)). Deferred is not met. Where it concerns criteria not yet built, this replaces D-84's placing of the whole website redesign in Beta 4; gate D6 stays. **SRC-08:** Reflux does not offer to open files from outside the library; the file associations go, and playing such files comes later | Developer, 2026-12-20 | The register; `fix/b4-open-with-off` |
| D-87 | **D-41 and D-37, custody:** the developer makes and holds the Windows signing key and the update key. The build is prepared for them; no key is generated, replaced or committed by anyone else. The developer made the two update keys on 2026-12-22; their public halves are built in | Developer, 2026-12-20 | Signing, UPD-01, UPD-03 |
| D-88 | **Gate B6 stays as written:** a full week of use of the packaged build, not shortened for a date | Developer, 2026-12-20 | Stage 3 |
| D-89 | **B-209's standard on a device is the visible one:** as a chosen card's page arrives, no focus ring is drawn on the navigation and the side navigation stays closed. The check also shows that focus is then in the page, and that directions, Back and the navigation itself still work | Developer, 2026-12-20 | B-209, UX-21 |
| D-90 | **Gate C4 stays, with one new Ubuntu QA VM.** The deletion of the earlier Ubuntu and CachyOS VMs (D-76) was intended; they are not recovered | Developer, 2026-12-20 | C4, AC-PLAY-17-2 |
| D-91 | **Two tracks.** The Android closed test of Beta 4 is its own track with its own entry gate ([CLOSED-TEST-ENTRY.md](../stage-3/CLOSED-TEST-ENTRY.md)), aimed at 24 December with 28 December as the fallback; it does not wait for Windows, Linux, the installer, updates or the website. Everything else stays required where it was, for `1.0.0-rc.1` or 1.0, and goes on beside the test. Gate B6's full week of use is part of the 1.0 track, unshortened, and is not assumed to be covered by Play's fourteen days. No known critical defect is accepted to keep a date | Developer, 2026-12-20 | Stage 3; the schedule |
| D-92 | **The closed test's build has no FFmpeg sound decoders.** The patent review cannot finish in time. The implementation stays in the repository, built only with `-Preflux.softwareAudio=true`; a release build with it does not exist. Temporary, not a removal from 1.0: distribution waits for the four reviews of [2026-12-20](../../../decisions/DECISIONS.md) | Developer, 2026-12-20 | B-230, B-236 |
| D-93 | **An Android-only candidate in the Release workflow.** The closed test's packages are built and signed without the desktop's, so they do not wait for the update keys (D-87), which Android does not read. The upload key and every check stay; desktop builds go on refusing placeholder keys; the other modes are unchanged ([RELEASE.md](../../../release/RELEASE.md#an-android-only-candidate)) | Developer, 2026-12-20 | D-91, the closed test |

## Pending decisions

Each has a recommendation so that the question can be answered quickly. "Needed by" is the phase of [Stage 2](../stage-2/IMPLEMENTATION-PHASES.md) that cannot finish without it.

| ID | Question | Recommendation and reason | Needed by |
| --- | --- | --- | --- |
| D-24 | Do smart collections keep text or a stored view? | A stored view, still reading the old text form | 3 |
| D-25 | Downloads: does the poster grid stand beside the queue lists, and what marks a failure? | Yes: lists for what moves, a grid for what is kept. A neutral mark with a name; DESIGN.md asks for red and the code shows grey ([S1-06](ISSUE-AND-FINDING-REGISTER.md#found-in-this-stage)), so one of the two has to change | 4 |
| D-26 | Three limits of the engines: another Windows libmpv with the disc libraries (GPL parts; the decision of 2026-11-19 keeps the LGPL build); Linux HDR; FFmpeg decoders on Android (rejected 2026-11-01) | Allow the build for discs only if its size, licence record and start-up time are acceptable. State Linux as SDR. Leave Android as decided | 6 |
| D-27 | Background audio: the default, and what may continue? | Off by default, phones and tablets only, for what the viewer was playing when they left | 6 |
| D-28 | Desktop monitoring: short scheduled runs, or a process in the tray? | Scheduled runs, created on opt-in and removed on opt-out. A tray only if a run proves too heavy | 5 |
| D-29 | Who is notified, and what about profiles with a PIN? | Profiles that turned it on. For a profile with a PIN nothing outside Reflux; the history inside has it | 5 |
| D-30 | How often are sources checked, and may WorkManager be added (Apache 2.0)? | Hourly on Android, every 30 minutes on the desktop, unmetered networks; WorkManager yes | 5 |
| D-31 | Emby and Plex Home depend on outside terms: Emby's for other clients, and endpoints Plex does not document | Read Emby's terms and test against a real server before any code. Accept Plex's endpoints only with a clean failure if they change | 7 |
| D-33 | Flatpak: another host, or wait? | Wait. Flathub's submission policy led to the decision in RC 1 Part 8; four Linux formats exist | 7 |
| D-34 | A passphrase store for Linux desktops without a keyring | Fix B-174 first. Build the store only after a written security review, with Argon2id and the passphrase typed at each start | 7 |
| D-35 | Households: how guests reach server sources; whether an age ceiling is built; who manages a shared device and how a lost PIN is recovered | Guests see folders and shares, and servers only through an account chosen for guests. An age ceiling only if enough works carry a usable rating. A manager role that is off by default | 4 |
| D-36 | When does Android's target become 37? | With the store's requirement and not before SRC-10 is done | 7 |
| D-37 | Updates: ask once or only in Settings; hand over to the installer in 1.0 or only link; who keeps the signing key; where urgency is recorded; Google's update library; how many backups | Settings plus one quiet line; link first, then the hand-over in the same release if it passes; a key kept offline with a second one built in; a separate advisory file; no; two backups | 8 |
| D-38 | Equipment: an audio receiver, an HDR display for Windows, an 8BitDo, a DualSense, a Google TV device with its remote | Borrow or buy before phase 6 and phase 10. Criteria 7 and 12 already require a PlayStation controller and a physical Google TV device | 6, 10 |
| D-39 | Targets for start and resize, and changes of the runtime | Cold start: median 5 s, 90th percentile 7 s. Resize: 95 % of frames within 16.7 ms. Set them after PERF-01 has measured. No new runtime before that | 7 |
| D-41 | G-WIN: sign, use the Microsoft Store, or stay unsigned? | Open since RC 1. Decide before phase 8, because it decides how an update looks on Windows | 8 |
| D-42 | The website's eleven questions (accent, navigation, About, topic pages, place of the exploded view, light theme, films, cropped stills, clips, licence page, `/testing`) | As the plan's [section 13](WEBSITE-REDESIGN-PLAN.md#13-pending-decisions-for-the-developer) recommends | 9 |
| D-52 | Discovery beyond the library: is it built, and from which catalogue? | Build the four states and the section, off by default. Read Trakt's terms first; TMDB only if its non-commercial condition fits. If neither does, it leaves Beta 4 | 7 |
| D-54 | What do automatic downloads do without a choice by the viewer: how many episodes, what limit, what about finished copies? | Off; three episodes when turned on for a show; a limit of a tenth of the free space; finished copies are kept | 4 |

### Where the research's own questions went

| Document | Its questions | Here |
| --- | --- | --- |
| [LIBRARY-AND-DOWNLOADS-RESEARCH.md](LIBRARY-AND-DOWNLOADS-RESEARCH.md), section 12 | 1, 2, 3, 8; 4; 5; 6, 7 | D-22; D-23; D-24; D-25 |
| [PLATFORM-CAPABILITY-RESEARCH.md](PLATFORM-CAPABILITY-RESEARCH.md), section 15 | 1, 3; 2; 4 | D-26; D-27; D-38 |
| [BACKGROUND-MONITORING-RESEARCH.md](BACKGROUND-MONITORING-RESEARCH.md) | D1, D6; D2, D5; D3; D4 | D-30; D-29; answered by D-06 (Android continues downloads); D-28 |
| [UPDATE-ARCHITECTURE-RESEARCH.md](UPDATE-ARCHITECTURE-RESEARCH.md) | U1 to U4, U7, U8; U5; U6 | D-37; D-41; winget is not in 1.0's scope |
| [APPLICATION-UX-AUDIT.md](APPLICATION-UX-AUDIT.md), section 10 | Items 4, 7, 8, 9; the failure mark; the heart on cards | D-40; D-25; answered by the requirement for consistent feedback in grids (UX-03) |
| [WEBSITE-REDESIGN-PLAN.md](WEBSITE-REDESIGN-PLAN.md), section 13 | D1 to D11 | D-42 |
| [DETAILS-PHONE-AND-MOTION-RESEARCH.md](DETAILS-PHONE-AND-MOTION-RESEARCH.md), section 8 | The background's light | D-51 |
| [HOME-AND-SEARCH-RESEARCH.md](HOME-AND-SEARCH-RESEARCH.md) | Outside catalogues; status bar | D-52; D-53 |
| [SMART-FEATURES-AUDIT.md](SMART-FEATURES-AUDIT.md) | Defaults of automatic downloads | D-54 |

## Technical recommendations

The approach Stage 2 starts from. Each can be replaced by a better one that meets the same criteria.

| ID | Recommendation | Why | Not chosen |
| --- | --- | --- | --- |
| T-01 | One view model (sort, filters) for Movies, Shows, pinned pages and smart collections, kept in `profile_setting` | Four features, one behaviour and one test | A model for each page |
| T-02 | Membership as a join table in migration 8; the unified reads do not use it | Keeps the reads every page needs as fast as now | A list in one column, which cannot be indexed |
| T-03 | A backup before the first migration (UPD-09) and a Beta 3 library as a fixture (QA-01) | An older build refuses a newer library, so a copy is the only way back | Migrations that can be reversed: costly and rarely tested |
| T-04 | One monitoring engine: compare before and after, write events to an outbox, deliver from there | Exactly one message, also after a crash; the same code everywhere | Server push: needs a backend or Plex Pass |
| T-05 | One writer to the library at a time; a background run gives way to the application | SQLite with two writers is the main risk of monitoring | A permanent service |
| T-06 | System media controls by direct native calls, as the idle inhibitor already does | No new dependency | A global keyboard hook, which would see every key |
| T-07 | A small DLNA client of Reflux's own with a hardened XML reader | Browsing needs little of UPnP; the known library is heavy and little maintained | A general UPnP library |
| T-08 | A signed static release file on the website, the key offline | Protects also if the site or an account is taken over; no backend | GitHub's API: limited requests and no signature of ours |
| T-09 | `IconSwap` instead of free shape morphing; all timings in `Motion` | The shapes library morphs polygons only | One animation for each icon |
| T-10 | The exploded view from layers rendered by the application's own components, moved by scroll-driven CSS | Real components under the strict content policy | Compose for the web (weight, and it needs a looser policy); video |
| T-11 | Measure before optimising start and resize | The recorded 5 s and the reported 7 to 10 s do not agree | A splash screen first |
| T-12 | Keep the last model of each main page for the open profile and read behind it, inside the present `libraryState` | Removes the blank return to Home, Films, Shows and source pages with one change | A second cache beside the library; keeping every page alive |
| T-13 | Ask sources side by side with a limit for each, write one at a time; probing and metadata apart | One slow server no longer holds up the others | Shorter time limits alone |
| T-14 | The source's date of addition in a column of its own, in the migration of LIB-01 | Corrects Recently Added also for existing libraries, with one migration | Using the version's time of change, which a later edit moves |
| T-15 | Suggestions in Search from one read that is kept until the library changes | Eight searches of the whole library become one | A faster search alone |
| T-16 | Extend the present page movement and the poster's travel | It already knows beside, deeper and back | A general shared-element framework, left out before for its cost on televisions |
| T-17 | Next episodes by a rule on top of the present planner | Version choice, space and resuming exist and are tested | A guess from taste |

## Rejected alternatives

| Alternative | Why |
| --- | --- |
| A Reflux server for notifications or updates | Contradicts local first and the privacy promise |
| Exact alarms or a permanent service on Android | Against the system's rules for this purpose and costly to the battery |
| Silent updates on Windows | Removes the moment at which a person sees what is being run |
| Google Play's in-application update library | Proprietary terms in a GPL application; the store updates Reflux anyway |
| Storing Linux tokens in a file with the key beside it | Plaintext with extra steps (D-05) |
| Getting round disc protection | Not legal in many places and not Reflux's purpose |
| Treating parental controls as a security boundary | The data and the platforms cannot hold that promise |
