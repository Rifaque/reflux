# Website: product showcase proposal

**Replaced, 2026-12-20.** The art direction below (invented films, one ground of colour per chapter) was not taken. Built and accepted instead: Blender's open films under Wing It!'s sky, on `feat/website-pilot` ([state](../DECEMBER-26-RESUMPTION-HANDOFF.md#c-website)). The audit in section 1 and the research in section 2 still hold.

2026-12-20. **Proposal. Nothing here is implemented, and no asset has been removed.** If approved it replaces the presentation described in [WEBSITE-REDESIGN-PLAN.md](../stage-1/WEBSITE-REDESIGN-PLAN.md) (D1, D5, D6, D7 and its rule against purpose-made artwork) and built in [WEBSITE-OVERHAUL.md](WEBSITE-OVERHAUL.md). The infrastructure that plan kept, and its criteria for access, speed and truth, stay.

Evidence: **[R]** this repository, **[O]** a page read on 2026-12-20, **[K]** general knowledge, not observed here, **[J]** design judgement. Sections 3 to 9 are the version after the self-critique; section 10 says what it changed.

## The proposal in short

**Reflux's site takes its colour from what is playing.** The application already holds that artwork is the colour on screen and the interface stays calm. The present site copied the calm half and left out the colour.

- The site has a small library of its own: eight invented films with purpose-made, strongly coloured artwork. They are loaded into the actual Beta 4 application and captured there.
- Each major chapter is set on the ground of one of those films: deep tide, ember orange, orchard green, dusk violet, warm paper. Two are light. The page is no longer one dark sheet.
- One product stage runs through Home. The window in the hero does not scroll away: it becomes the television, then the tablet, then the phone, while the film on it carries on.
- Each main page is built around one thing to do or see, and no two share a layout.

**The largest risk is the artwork, not the motion.** Phase 1 is therefore a pilot of three films and one hero, to be accepted or refused before anything else is built.

## 1. Current-state audit

Pictures taken on 2026-12-20 from a local build of `feat/b4-sheets`: [Home, desktop](pictures/website-showcase/site-home-desktop.jpg), [Home, phone](pictures/website-showcase/site-home-phone.jpg), [six other pages](pictures/website-showcase/site-other-pages.jpg), [every product image](pictures/website-showcase/site-images.jpg).

### 1.1 The design

| Finding | Evidence |
| --- | --- |
| One tone everywhere. Background `#090a0d`, surfaces `#131519` and `#1c1e24`, white as the only accent, by rule | `website/src/styles.css`, `:root` and its first comment, "No colour of its own" |
| The first screen of Home shows no product. It holds a headline, a paragraph, two buttons, a second headline, and then the top edge of a picture | Home, desktop, first frame |
| The exploded view has a fault. The artwork layer was cut from a finished capture, so it still contains the title and buttons; "Coffee Run" and Resume appear twice through five of its six steps | `story.jsx`, `make-layers.py`; frames 3 to 7 |
| On a phone that section is a stack of crops. The sidebar crop is enlarged past its own resolution, is blurred, and takes about two screens. The text beside it says "This is Home on a tablet … Scroll, and it comes apart", and nothing does | Home, phone, frames 2 to 4 |
| Large empty stretches: "Everything Reflux does" stands alone in most of a screen | Home, desktop, frame 8 |
| Every page opens the same way: small label, headline, grey paragraph at the left, empty right half, hairline. Platforms, Sources, Docs and Download then become rows between hairlines | `PageHead` in `components.jsx`; the six pages |
| Features repeats one component five times, words above and a screenshot below | `Feature()` in `pages/Features.jsx` |
| Sources shows no picture at all. Platforms shows three small captures, then a table | `pages/Sources.jsx`, `pages/Platforms.jsx` |
| Motion is mostly one effect: a fade with an 18 px rise on chapter heads, lists and tables | `[data-reveal]`, `useReveal` |

### 1.2 The product pictures are of an older Reflux

![The site's picture of Home, left; a show's page in the application today, right](pictures/website-showcase/navigation-then-and-now.jpg)

| On the site | In the application now |
| --- | --- |
| A floating glass card with rounded corners, inset from the edge, over the artwork | A solid column attached to the window's edge; the page begins beside it (D-67) |
| On a tablet, the desktop sidebar | An 88 dp rail, icons with names beneath |
| A hero for one film, with Resume and Details | A carousel of up to ten, each with a line saying why it is there, position marks, Previous, Next and pause |
| Rows with a title alone | Rows with a reason beneath the title |
| Details with poster, text and versions on a flat page | Full-width artwork, with Identify and Add to collection; redesigned seasons and episodes |
| Nothing for collections, sorting and filtering, the Home layout, the new search | All have screens in `ui/src/commonMain/kotlin/dev/reflux/ui/screens/` |

**All 15 product captures are outdated.** They were made for the Beta 3 site or earlier. The repository has no capture set of Beta 4 either: `store-assets/` ends at `release-1.0.0-rc.1`, and the stage 2 picture `home-normal.jpg` predates D-67. The right-hand picture above is a test walk on a physical Pad 7 with generated placeholder art. It proves the layout and is not website material.

### 1.3 Why Elephants Dream is still there

D-08 and D-84 (through D7) said to drop Sintel, Big Buck Bunny and Elephants Dream. [WEBSITE-OVERHAUL.md](WEBSITE-OVERHAUL.md) records AC-WEB-06-1 as **not met**: only the uses in Home's own sections were removed, because no replacement captures existed. The test meant to hold the rule (`site.test.mjs`, "no capture of the three excluded films on a new page") reads only the topic and platform lists. It does not look at `screens.jsx`, `Features.jsx`, `Home.jsx` or `styles.css`, so it passes while the films are on the page, including in Home's platform picker.

| Film | Seen in | Named in |
| --- | --- | --- |
| Elephants Dream | `player-tv`, `miniplayer-phone`, `focus-tv`, `movies-tv`, `movies-tablet`, dimmed behind `quickview-tv` and `quickview-phone`, and blurred in `light-elephants` (the roadmap reel's background) | `Features.jsx:90`, `showcase.json` (two credits), `styles.css:569`, `make-showcase.py`, `WebsiteShowcaseTest.kt` |
| Sprite Fright | `details-tablet`, `home-desktop`, `home-tablet`, `home-firetv`, `focus-tv`, `movies-*`, layer `card-3`, `step-cards` | `Home.jsx:68`, `Platforms.jsx:20`, `screens.jsx:34`, `topics.js:13`, `showcase.json`, `WebsiteShowcaseTest.kt` |
| Sintel | `details-desktop`, `details-phone`, `poster-sintel`, `quickview-*`, `keyboard-tv`, `focus-tv`, `movies-*` | `Features.jsx` (five), `Home.jsx:129`, `screens.jsx:19`, `showcase.json` |
| Coffee Run, Cosmos Laundromat | Every Home capture, the exploded view's layers, the grids | `story.jsx`, `screens.jsx`, `platforms.js`, `Platforms.jsx`, `showcase.json` |
| Big Buck Bunny, Tears of Steel | The grids and Quick View backgrounds | `showcase.json`, `WebsiteShowcaseTest.kt` |

`miniplayer-phone` and `poster-sintel` are used by no page but are published with the site.

### 1.4 What is worth keeping

Prerendered pages that work without script; the strict content security policy; release facts read from the publication record; the checks for links, layout and truth; the plain, specific copy; the one navigation list; keyboard and screen-reader groundwork; the roadmap's five statuses; the roadmap reel.

## 2. Research findings

Read on 2026-12-20: Apple TV app, iPad Pro (first part), Linear, Raycast, Stripe, Infuse, Nothing's UK store, and three articles by the people who made such sites. Plex refused the request. Arc's page now only announces its closing. The pages were read as text, so what is said of their structure and wording is observed, and anything about how they move is general knowledge.

| # | Insight | Source | What it means for Reflux |
| --- | --- | --- | --- |
| 1 | Feature pages are chapters with one idea each, in headlines of two to eight words. iPad Pro opens with highlights, then goes deep | Apple [O] | Home is six chapters. A section that cannot say its idea in eight words moves to Features |
| 2 | Infuse, the nearest product, uses a montage, three alternating text-and-image blocks and a feature grid, with no demonstration | firecore.com [O] | Today's Reflux site is that same pattern. A demonstration is how to be different from the category |
| 3 | Raycast draws its keyboard as keys in the page, not as a picture | raycast.com [O] | Let the visitor use the product's own idea: press a remote key, pick a copy, change the film |
| 4 | Stripe's cards hold small working interfaces with particular values in them | stripe.com [O] | Demonstrations use particular facts, "4K HDR10, Home Server", never grey placeholder bars |
| 5 | Linear reduced a theme to three inputs: base, accent, contrast | Linear's article [O] | Each ground is one small set of tokens, so colour varies without becoming several designs |
| 6 | Motion is chosen in order: CSS first, script last; only transform and opacity; most under 500 ms | Stripe's article [O] | Section 5's budget and rules |
| 7 | Animate from where a thing came from; do not animate what people do constantly | Rauno Freiberg [O] | A film travels from its card to its page. Menus and tabs respond at once |
| 8 | Try the direction on the main views before building it | Linear's article [O] | Phase 1 is a pilot, judged on its own |
| 9 | Pinned scenes where one object changes while text passes | Widely used [K] | Used twice on the whole site (Home's stage, the player), because each one takes the scroll from the visitor |

**Not taken:** a 3D device turning in space, scroll-driven frame sequences (megabytes, and nothing a visitor can touch), walls of testimonials or numbers that Reflux does not have, cursor effects, and gradient-mesh backgrounds.

## 3. Visual direction: "lit by what's playing"

### 3.1 Colour

A **ground** is a film's colour world: background, two text colours, one accent. A chapter sets its ground with one attribute, and every component reads the tokens. Contrast measured (WCAG ratio against the ground):

| Ground | Background | Text | Second text | Accent | Used for |
| --- | --- | --- | --- | --- | --- |
| Tide | `#0b3b46` | `#f3f7f4`, 11.2 | `#b9d3d0`, 7.7 | `#ff8a5c`, 5.2 | Home's hero, Platforms |
| Ember | `#f26b3a` | `#1b0d08`, 6.3 | `#3d1a0e`, 5.1 | the text colour | Versions, Download |
| Orchard | `#1f3d2b` | `#f5f5e9`, 10.9 | `#c0d0b8`, 7.4 | `#f4c84a`, 7.5 | Sources |
| Dusk | `#3a2156` | `#f8f2fb`, 12.5 | `#cdbbdd`, 7.7 | `#ff9db0`, 7.0 | Roadmap |
| Paper | `#f2eadc` | `#1d1a17`, 14.5 | `#5c5249`, 6.4 | `#b23a1c`, 5.0 | Privacy, Releases, reading |
| Ink | `#0c0d12` | `#f4f5f8`, 17.8 | `#b8bbc6`, 10.1 | `#ff8a5c`, 8.4 | Only while something plays: the player, the closing |

All pass 4.5:1. These are starting values: once the artwork exists, each ground is taken from its film and measured again.

- **Constant everywhere:** the mark (never coloured, as `design/brand/README.md` requires), the typeface, the product's own neutral interface, and the main button, which is the ground's text colour and so always the strongest thing on the page.
- **Flat grounds, not gradients.** Depth comes from the film's artwork, whose layers may run past the product window onto the page. No glow, no mesh, no glass outside the bar.
- **The application is never recoloured.** Reflux's interface is neutral, and captures show it so.

### 3.2 Type, shape and space

- Manrope stays, with more range: display from `clamp(3rem, 9vw, 8.5rem)` at weight 700 with tight spacing for one line per page, against calm text at 1.0625 rem. Today's largest is 4 rem.
- The film titles have lettering of their own inside their artwork, as posters do. That gives contrast without a second interface face.
- A 12-column grid that chapters break on purpose: full-bleed stage, a poster larger than the screen, a column of text set against it.
- Corners are the application's: 8, 12, 16, 24.
- **The line.** The mark is one stroke that flows out, turns and returns. That stroke is the site's recurring figure: it joins sources into one library, it is the player's timeline, and it is the road on the roadmap. It is drawn in those three places only, never as decoration.

### 3.3 The library on screen

Eight works, seven films and one show, in one illustrated manner: **paper-cut scenes with light behind them**, like a small lit theatre. The manner is chosen for four reasons: it is warm and recognisable at card size; it has no faces filling a frame; it is made of separate planes, so depth and motion are true to the picture; and it cannot be mistaken for a commercial film.

| Working title | Scene | Ground |
| --- | --- | --- |
| Harbour Signals (show, two seasons) | Lamps answering each other across a bay | Tide |
| Cinder Road | A red road over a volcanic plain at sunrise | Ember |
| The Glass Orchard | Greenhouses in a valley, gold light inside | Orchard |
| Paper Lanterns | Lanterns over a night river | Dusk |
| Little Lighthouse | White cliffs, pale morning | Paper |
| Quiet Orbit | A small station above a blue planet | Ink |
| Snowline | A cable car climbing out of cloud | Tide |
| Night Ferry | A lit boat crossing black water | Ink |

Titles must be checked against existing films before use. Every page that shows them says once, in the caption, that the films were made for the demonstration, and that Reflux comes with no films.

## 4. Page by page

Each interaction is stated as: what the visitor gets, why it is there, how it is built, and what happens on a phone and with reduced motion.

### 4.1 Home: one film, every screen

| Chapter | Ground | Composition and idea |
| --- | --- | --- |
| 1. Hero, "Your media, played well." | The current film's, Tide first | The Beta 4 Home fills the lower two thirds of the first screen, wider than the page's margins. The film's far planes continue behind the headline. Below: Get Reflux, the platforms, and the film's position marks |
| 2. Every screen | Same, continuing | The same window becomes television, tablet, phone; the film on it never leaves |
| 3. "Two copies. One film." | Ember | One poster at full height. Three file labels (a folder's 1080p, a server's 4K HDR10, a share's 720p) slide beneath it and become Reflux's Versions list |
| 4. "Wherever it lives." | Orchard | Five sources as five strokes that meet in one grid of posters |
| 5. "Then it gets out of the way." | Ink | The window opens to the full width, the film plays, the controls leave |
| 6. "Nothing leaves that you did not ask for." | Paper | No picture. Large type, and the short list of what Reflux does send, with a link to Privacy |
| Close | Film's own | Get Reflux, with the visitor's platform first |

The questions, the input table and the small features leave Home for Features and Docs, where they are already covered or will be. Nothing is dropped from the site.

**Choosing the film.** *Gets:* Previous, Next, the marks, a swipe or the arrow keys change the film in the hero; the captured Home changes with it, and so does the page's colour. *Why:* it is Reflux's own hero, usable, and it shows the site's idea in one press. *How:* three films; a full capture each; a root attribute selects the ground; the old and new pictures cross-fade, and the colour changes with a 400 ms opacity change on a ground layer. It does not change by itself. *Phone:* swipe, with the phone capture. *Reduced motion:* immediate change.

**The window that changes screen.** *Gets:* scrolling reshapes the hero's window to each device while the film stays. *Why:* it proves "one Reflux, laid out for each" without saying it. *How:* section 5.2. *Phone:* not pinned; a row of device pictures to swipe, the next one showing at the edge. *Reduced motion or no script:* the four captures in a composed still group.

**Choosing a copy.** *Gets:* three buttons, "On this laptop", "On the living-room TV", "On the phone", mark a different copy as Recommended, with Reflux's reason. *Why:* this is Reflux's most particular feature, and reading about it does not explain it. *How:* three captures of the same Versions list, each taken on that kind of device; HTML buttons around them. The recommendation is the application's own output, never invented. *Phone:* the same. *Reduced motion:* no slide.

### 4.2 Features: a walk through one evening

One film from finding it to finishing it, in seven places, with a slim progress line naming them. Each has its own form:

| Step | Form |
| --- | --- |
| Find | Search: the visitor picks one of three typed phrases ("4k hdr", "unwatched", "under 2 hours") and sees that captured result |
| Look | Quick View opening over the row, from the card that was chosen |
| Know | The film's page at full width, its poster having travelled from the card |
| Watch | The player: pinned for one screen; chapters, skip and subtitles appear along the timeline as it is scrubbed |
| Carry on | The mini-player: the picture shrinks into its dock while the page behind returns |
| Keep | Downloads, then the same film with its source away |
| Arrange | Collections and the Home layout, as two large overlapping captures |

Then input devices (the remote, a controller, keys and touch), drawn as one large interactive controller and remote: press a button and it says what it does, from the same data as today's table, which remains beneath it. The five topic pages under Features keep their text and gain one current capture each.

*Phone:* the steps are separate screens in normal flow. *Reduced motion:* each step shows its finished state.

### 4.3 Platforms: a room for each

A full-width scene for each, chosen from a bar of six and also reached by scrolling: **Windows, Linux, Android phone, tablet, Android TV, Fire TV.** Each has its own composition: a window among nothing else for Windows and Linux; a phone larger than the screen, cropped; a tablet lying at the fold; a television as the light source in a dark room, with three metres of space before it. Beside each: what it needs, where it comes from, what is different there (the rail, the thumb bar, Watch Next, the remote), and what has not been tested.

- Linux gets its own capture. Today it borrows "Windows and Linux" text with a Windows picture.
- Android TV's says "from Google's TV emulator"; Fire TV's is from the physical stick.
- The compatibility table stays, under the scenes, as reference: the visitor picks a device and reads one column, with the whole table a press away. Its facts do not change.

*Phone:* scenes stack, and the bar of six scrolls sideways under the header. *Reduced motion:* scenes change at once.

### 4.4 Sources: build a library

*Gets:* a library that starts empty. The visitor turns on Folder, Jellyfin, Plex, SMB and WebDAV; posters arrive along the stroke from each; when the same film arrives twice, the two posters become one, marked "2 versions". Turning one off says it is away, and the posters stay, dimmed, with what Reflux says in that state. *Why:* merging and "away keeps its titles" are the two ideas of this page, and both are changes over time. *How:* HTML switches, the library's poster files and a small state table; positions animate with the Web Animations API. It is labelled "A demonstration with sample films". Below it stands a capture of the application's own Sources page. *Phone:* switches in a row above the grid. *Reduced motion:* posters appear in place.

Only the five sources in `sources.js` are offered. The requirements and limits of each follow as readable panels, with their own pages as now.

### 4.5 Releases: what changed, seen

Set on Paper, as something to read. The newest published version opens the page with its number at display size, one sentence and one picture. Earlier versions follow as a shelf; choosing one brings it to the front with two or three highlights, then the full notes from `CHANGELOG.md`, unchanged. Beta 4 appears as the newest only once its publication record exists. "Then and now" compares Home in Beta 2, Beta 3 and Beta 4 with a slider; it uses archived captures, which show the old films, so it is **left out unless each version is recaptured with the new library**.

### 4.6 Roadmap: one line

The mark's stroke runs down the page. It is solid to where Reflux is, outlined for committed and planned work, and dotted where things are only being explored; past 1.0 the dots spread and fade. The status is always written as well as drawn. "In progress" holds one large card; the rest stay small. The text, the five statuses and the rules in `roadmap.js` are unchanged: no dates and no issue numbers, and exploration is never a promise. The reel stays, with a new background in place of `light-elephants`.

### 4.7 Download: one press

The visitor's platform is detected on their own device (as now) and fills the first screen: its interface, one button, the version, size and checksum. The other platforms follow as compact tiles. Android and Fire TV say plainly that they are test programmes, and what joining involves. Warnings (Windows' unsigned notice, Linux's libmpv) stand beside the button they concern. Every figure still comes from the publication record. Without script, all platforms are shown equally.

### 4.8 Everything else

Docs, support, legal, security and privacy use Paper for reading, with the new type and one accent. They get no scenes and no scroll effects. Docs keep their rail and search.

## 5. Motion

### 5.1 Language

Three verbs, taken from the mark: **carry** (a thing moves to its next place and stays itself), **turn** (the ground changes), **settle** (it comes to rest without bounce). If a movement is none of these, it is not added. Arrival fades on headings and lists are removed.

| Token | Value | For |
| --- | --- | --- |
| `--t-press` | 90 ms | Press, matching the application |
| `--t-quick` | 160 ms | Hover, focus, tabs, menus |
| `--t-carry` | 420 ms | Card to page, a film changing; the application's `posterToDetails` |
| `--t-turn` | 400 ms | The ground |
| `--ease-flow` | `cubic-bezier(.2,.7,.2,1)` | Arriving |
| `--ease-settle` | `cubic-bezier(.65,0,.35,1)` | Moving between two places |

### 5.2 Each movement

| Name | Trigger and range | What moves | Phone | Reduced motion |
| --- | --- | --- | --- | --- |
| Hero opening | Load, once, 700 ms in all | The film's planes settle 12 to 40 px by depth; text is already in place, so it costs nothing in loading | Same, half distance | None |
| Depth | Scroll through the hero | Three planes at 0.9, 0.95 and 1.0 of scroll speed, 60 px apart at most | Two planes | None |
| **Window to screens** (shared) | Sticky stage, 3 screens tall; each device holds 60 % of its step and changes in 40 % | One wrapper: `transform` for size and place, `clip-path: inset(… round …)` for shape; four captures cross-fade inside, over **one continuous artwork layer** | Swipe row | Still group |
| **Window to player** (shared) | The player chapter entering, 10 % to 45 % | The wrapper opens to full width; controls fade out at the end | Full width from the start | Still, controls shown |
| **Poster to labels to list** | The versions chapter in view, once, 600 ms | Three labels move under the poster; the list fades in where they stop | Same | Finished state |
| **Card to page** (shared) | Pressing a film; moving from Home to Features | A named view transition between the two posters | Same | Immediate |
| Page to page | A link between pages | The bar stays; the ground turns; the page's lead picture is carried when both pages have it | Same, without the carry | Immediate |
| Sources merge | A switch | Posters along a stroke, 420 ms, 30 ms apart, eight at most | 4 posters | Appear |
| Stroke drawing | Scroll, on Sources and Roadmap | `stroke-dashoffset`, on one path | Same | Drawn |
| Platform scene | Choosing or scrolling | Cross-fade with a 24 px move; the television's light rises | Cross-fade | Immediate |
| Hover and focus | Pointer or keys | A card lifts 4 px and gains the application's focus ring; focus is never less visible than hover | Press only | Ring only |

**What makes the window read as one object** is the artwork. The captures differ by device, so a plain cross-fade would look like a slide show. The film's artwork is therefore its own file beneath, aligned to each capture, and only the interface above it changes. This needs captures of the interface without artwork. The capture harness can produce them by giving the film a flat backdrop; whether it can write transparency has to be settled in Phase 1. If it cannot, the fallback is a cross-fade of full captures with matched framing: simpler, still continuous, and less striking.

### 5.3 Limits

At most two pinned scenes on the site and none above three screens; nothing loops, and nothing starts by itself except the hero's opening and a muted clip of ten seconds at most that has a pause button; scroll speed is never altered; keyboard focus never enters a hidden state; every pinned chapter can be skipped with its next heading; text is never inside a picture that moves.

## 6. Assets

### 6.1 Where the new artwork comes from

| Route | For | Against |
| --- | --- | --- |
| **A. Purpose-made scenes, modelled and rendered for Reflux (recommended, subject to the pilot)** | Exact palettes, true planes, the same world as still and moving picture, no third-party licence, nobody else's film | Quality has to be earned; it is the largest single piece of work |
| B. A commissioned illustrator | Likely the best result | Cost, time, a rights agreement; a decision only the developer can make |
| C. Other openly licensed films | Finished work at once | Attribution, mixed styles, no planes, and again somebody else's films. The Blender films in use are ruled out |
| D. Stock or generated pictures | Fast | Looks like it. Not proposed |

Blender is proposed for A: scenes are kept as source files, and planes, posters, backdrops and short clips come from the same scene. If the pilot is refused, B is the next choice, not a lower bar for A.

Per work: backdrop 3840 × 2160 in 3 to 5 planes and flattened; poster 2000 × 3000 with lettering; a title logo; for two films a 20-second seamless clip, so the player shows a film actually playing. The show also needs episode stills.

### 6.2 Capture plan

One library, the same on every device: 8 works, a few in several copies, some part-watched, one source away, two collections, two profiles. **Never a personal library, name, address or server.** The application build, its commit and the device are written into the image manifest.

| # | Screen | From | Used on |
| --- | --- | --- | --- |
| 1 to 3 | Home with three different films, desktop | Windows, the release build | Hero |
| 4 to 7 | Home, one film | Android TV emulator; physical Fire TV; Pad 7; phone | Home, Platforms |
| 8 | Home | Ubuntu virtual machine | Platforms |
| 9 to 11 | Versions, with three different recommendations | Windows, television, phone | Home, Features |
| 12, 13 | Details: film, and show with seasons | Desktop, tablet | Features |
| 14 to 16 | Search, three phrases | Desktop | Features |
| 17, 18 | Quick View | Television, phone | Features |
| 19 to 21 | Player: controls, chapters, subtitles | Desktop, television | Home, Features |
| 22 | Mini-player | Phone | Features |
| 23, 24 | Downloads; a title whose source is away | Phone, tablet | Features |
| 25, 26 | Collections; Home layout | Tablet | Features |
| 27, 28 | Sources; sort and filter | Desktop, tablet | Sources, Features |
| 29 | Reflux's keyboard | Television | Features |

Clean composition captures come first from the offscreen harness (`WebsiteShowcaseTest`), which draws the application's own interface and can be repeated with one command. Pictures said to be from a device are taken on that device. Physical devices are used only when they are free.

### 6.3 What happens to each present file

| Files in `website/public/showcase/` | Action, in Phase 5 and only with approval |
| --- | --- |
| `home-desktop`, `home-phone`, `home-tablet`, `home-tablet-1000`, `home-firetv` | Recapture (1 to 8) |
| `details-desktop`, `details-phone`, `details-tablet` | Recapture (9 to 13) |
| `movies-tv`, `movies-tablet`, `focus-tv` | Recapture (4, 28) |
| `quickview-tv`, `quickview-phone`, `keyboard-tv`, `player-tv`, `miniplayer-phone` | Recapture (17 to 22, 29) |
| `light-elephants`, `poster-sintel` | Remove |
| `layers/` (13 files), `src/layers.json`, `src/layers.css`, `story.jsx`, `make-layers.py` | Remove with the exploded view |
| `og-image.png` | Remake from the new hero |
| `lockup.svg`, `mark.svg`, icons, `brand/` | Keep |
| `showcase.json` credits; `Legal.jsx` artwork section | Replace with the new artwork's record |
| Film list in `WebsiteShowcaseTest.kt`, `make-showcase.py` | Replace with the new library |

**A check that can fail:** a test reads every source and built file of the site for the seven films' names, and compares published image names with the manifest, which must list the works visible in each picture. A name check alone would miss a film *inside* a picture, which is how this happened before; the manifest entry is written by whoever looks at the picture. Store listings still show these films and are a separate job, not covered here.

## 7. Technical plan

### 7.1 What is there [R]

React 19.3.1, React Router 7.18.5, Vite 8.3.8; every page prerendered; no animation or style library; 524 KB script and 53 KB styles before compression, 1.1 MB of showcase images over all pages; policy `default-src 'self'` with no inline styles or scripts; checks by Node's test runner and Playwright. **It is enough. The site is extended, not rebuilt, and no run-time dependency is added.**

### 7.2 How each kind of motion is built

| Need | Options | Choice |
| --- | --- | --- |
| Scroll-linked scenes | CSS scroll timelines: off the main thread, no weight; MDN lists them as newly available across browsers since October 2026 [O]. GSAP ScrollTrigger: mature, but it pins with inline styles and adds weight. Motion: between 5 KB and 38 KB by its own figures [O] | **CSS timelines**, already used here. Older browsers get an IntersectionObserver that sets a step attribute, with CSS transitions between steps |
| One object through several sections | Moving an element between places in the document; a copy that flies; **one sticky stage spanning the chapters** | **The sticky stage.** Nothing is moved or copied, so it works in both directions and at any scroll speed |
| A thing carried between pages | React's `<ViewTransition name>`; React Router's `viewTransition` property, used today | React 19.3's component. Router's documentation now calls its property deprecated and says not to combine the two [O]. That page may describe a later version than 7.18.5, so **checked first**. Back and Forward may not animate [O]; that is accepted |
| Elements moving within a page | FLIP with the Web Animations API; a library | The Web Animations API, in one small helper |
| Grounds | Registered custom properties animated; a cross-faded layer | A layer: opacity costs less than repainting every text colour. Text changes at the midpoint |

Two facts shape the code. Names for view transitions must be unique on a page, or the whole transition is skipped [O]. Under this policy `style=` attributes are blocked, while setting single properties from script is allowed [O]; the site already does so.

### 7.3 Structure

- `src/grounds.css` (tokens per ground), `src/stage/` (the stage, its devices, its fallback), `src/library.js` (the eight works: title, ground, files), `src/demos/` (copies, sources, remote), and one file per page for its own composition. `styles.css` loses `PageHead`'s single layout, `data-reveal` and the exploded view.
- `src/captures.json`: each picture's size, build, commit, device, works shown, and alternative text in one place.
- Pictures as AVIF with WebP behind it, at three widths; the first hero picture preloaded; everything below the first screen loaded late. Demonstrations are separate script chunks, loaded when near.

### 7.4 Budgets, held by checks

| Measure | Limit |
| --- | --- |
| Home, first screen, phone | 450 KB in all; largest paint within 2.5 s in the existing lab check |
| Home, scrolled to the end | 2.0 MB desktop, 1.0 MB phone, clip excluded and loaded only when wanted |
| Added script | 15 KB compressed on first load; 25 KB more in demonstrations |
| Layout shift | 0.05 at most |
| Scrolling the pinned stage | No long task over 50 ms with the processor slowed four times; a mid-range phone looked at by eye |

`clip-path` is painted, not only composited, so the window's change of shape is the one movement that could miss frames. If it does, the shape snaps at each step and only size and place move.

### 7.5 Truth about versions

The site describes Beta 3 as current, and Beta 4 is not published. **The new site shows Beta 4's interface, so it goes live only with Beta 4's publication record, or with every such picture labelled as the coming version.** The first is recommended. Until then it lives on a branch and a preview.

Features that are in the code but not yet accepted, Collections among them, are used only once their criteria are recorded as met; each step in 4.2 can be left out without breaking the page.

## 8. Phases

| Phase | Work | Depends on | Ends with |
| --- | --- | --- | --- |
| 0. Decisions | Section 11 | This review | Answers recorded |
| 1. **Pilot** | Three works (Harbour Signals, Cinder Road, Little Lighthouse), loaded into the application; the hero and its change to a television, on a preview, desktop and phone; the three technical questions: interface without artwork, view transitions on this router, smoothness of the shape | 0 | **The developer accepts or refuses the look.** Nothing later starts before that |
| 2. Foundations | Grounds, type, the stage, the manifest, the film check, the new navigation states | 1 | Checks pass; no page has changed publicly |
| 3. Artwork and captures | The other five works, the clips, the 29 captures | 1; a Beta 4 interface that is no longer changing | Manifest complete, each picture looked at |
| 4. Pages | Home; then Platforms and Sources; then Features; then Download, Releases, Roadmap; then the reading pages | 2, 3 | Each looked at in four widths, with and without motion |
| 5. Clean-up | Old images, layers and code removed; WEBSITE.md, credits and tests updated | 4, approval to delete | No trace of the seven films |
| 6. Qualification | Section 9, on real browsers and a phone | 5 | Results recorded |
| 7. Publishing | Preview, then production | Beta 4 published; separate approval | Live, with the way back tried |

The order protects Beta 4's test. Phases 0 and 1 touch nothing the release needs, and none of this is a reason to move the closed test. No calendar is given, because the artwork's pace is unknown until the pilot.

## 9. Acceptance criteria

1. No frame, name, credit or blurred remnant of the seven present films in `website/` or its build, shown by the check in 6.3 **and** by looking at every picture.
2. Every product picture comes from the released Beta 4 build or its harness, with build, commit and device in the manifest. Emulator and virtual-machine pictures say so where a device is claimed.
3. On opening Home at 1440 × 900 and 390 × 844, the current Reflux interface is visible without scrolling.
4. Placed side by side with their text hidden, Home, Features, Platforms, Sources, Releases, Roadmap and Download can be told apart by layout alone.
5. Home uses at least four grounds, one of them light; all text holds 4.5:1 and interface parts 3:1, measured by a check.
6. The hero's window reaches the platform chapter without disappearing, scrolled forwards, backwards, quickly, and from a link into the middle.
7. Film choice, copies, sources, platforms and remote work by touch, mouse, keys and screen reader, and each states its result in text.
8. With reduced motion, and separately without script, every page is complete and nothing is hidden.
9. Every claim maps to an accepted feature; the roadmap's statuses, the sources and the compatibility table match their data.
10. The budgets in 7.4 hold in a production build; the content policy is not loosened; existing checks pass, none weakened.
11. No sideways scrolling from 320 px up, or at 200 % text size.
12. The developer has accepted the pilot and each page from renders.

## 10. Self-critique, and what it changed

The first version of this proposal was reviewed against the ten questions in the brief.

| Question | Verdict on the first version | Change made |
| --- | --- | --- |
| Distinctive, or another polished dark site? | **Failed.** It kept a dark background and let a film tint it: the same site with mood lighting | Full grounds, two of them light. Ink only where something plays |
| A memorable first impression? | Partly. The film choice was below the fold | The choice moved into the first screen, with the interface taking two thirds of it |
| Are the interactions meaningful? | Two were not: a 3D tilt that followed the pointer, and the exploded view kept "because it exists" | Both removed. The exploded view explained the layout of a page to someone who wanted to know what the product does |
| Does every page have a purpose of its own? | Releases and Roadmap were the same timeline twice | Releases is a shelf to read from; only Roadmap has the line |
| Accurate to the product? | Risky. Sources drew interface that Reflux does not have, and a Beta 4 site could go live before Beta 4 | Labelled as a demonstration and paired with the true page; publishing tied to the record |
| Is the motion achievable? | Overconfident. It took for granted that interface and artwork can be captured apart | Made a question for the pilot, with a plainer fallback that still works |
| Does it work on a phone? | Poorly: the pinned stage had only been made smaller | No pinning on phones; their own swipe row and captures |
| Unnecessary effects? | Yes: five pinned scenes, sound in the player chapter, eight films in the hero | Two pinned scenes, no sound, three films |
| Are the assets strong enough? | **Unknown, and the first version hid it** in the last phase | Artwork is now Phase 1, with a refusal built in |
| Enough of Reflux's personality? | The films had it, Reflux did not | The mark's stroke given three jobs; motion named after it; timings taken from the application |

**Weaknesses that remain:**

- **Invented films prove less than known ones.** A visitor may find a library of unfamiliar titles less immediate. Commercial artwork is not an option, so strong scenes have to make up for it.
- **Strong grounds can look like a children's brand** if the artwork is weak. Ember, with dark text, is the most exposed; if it fails in the pilot it becomes an accent.
- **A neutral interface on a saturated ground may look detached from it.** The artwork spilling past the window is the answer proposed, and it is unproven until seen.
- **Three captures per demonstration age with every interface change.** The harness makes them repeatable; the device ones still take hands.
- **The site research saw text, not movement.** It supports structure and wording, not timing. Timing comes from the application and has to be judged on the pilot.

## 11. Decisions needed

| # | Question | Recommendation |
| --- | --- | --- |
| 1 | The direction: grounds taken from films, two of them light, in place of one dark neutral page | Yes |
| 2 | The artwork: purpose-made paper-cut scenes, tried on three works first | Yes; a commissioned illustrator if the pilot is refused |
| 3 | Retire the exploded view | Yes |
| 4 | Show Beta 4 only once Beta 4 is published | Yes |
| 5 | Start the pilot now, or after Beta 4 enters closed testing | After, unless the test is waiting on something else |

Approval of this document would start Phase 1 only. Deleting present assets, committing, pushing and publishing each stay separate approvals.
