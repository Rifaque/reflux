# UX and design specification

The design rules, motion requirements, usability principles and exclusions the developer set for the expanded Reflux 1.0 (2026-12-13), each with a stable ID and where it applies. They are requirements: a feature that touches one cites its ID, and a departure needs the developer's decision.

- What the application does today against them, with evidence: [APPLICATION-UX-AUDIT.md](APPLICATION-UX-AUDIT.md).
- What the website does today against them, and its plan: [WEBSITE-REDESIGN-PLAN.md](WEBSITE-REDESIGN-PLAN.md).
- The features that carry them out: [FEATURE-INVENTORY.md](FEATURE-INVENTORY.md), `UX-` and `WEB-`.
- The design system as built, which stays authoritative for tokens and existing motion until a change lands: [DESIGN.md](../../../product/DESIGN.md), [MOTION.md](../../../product/MOTION.md).

**How to read "Applies to".** *Both*: the application and the website, each with its own technique. *App* or *Web*: only there. *Equivalent*: the other surface gets a platform technique with the same effect, never a forced copy (no web-only CSS technique is imitated in Compose for its own sake).

## 1. Direction

Reflux becomes noticeably more expressive and polished as one coherent system, not as a set of effects. Three rules sit above the rest:

1. **Motion explains a change of state.** An icon, a label or a surface moves because something became something else. Nothing is animated for decoration.
2. **Function never waits for motion.** Input is accepted during every transition; focus, screen-reader state and the semantic tree change at once; the picture is never interrupted.
3. **Reduced motion is a complete design.** Each motion below has a still equivalent that carries the same information. Television uses the shorter, smaller variant that [MOTION.md](../../../product/MOTION.md) already defines.

## 2. Icon transitions

States that must be immediately recognisable, with a connected transition (a morph where the two shapes share a structure, otherwise one shape giving way to the other from 0.97 scale with a short crossfade). An abrupt, unrelated swap is not acceptable where the transition would say what changed.

| ID | Transition | Applies to | Where |
| --- | --- | --- | --- |
| IC-01 | Downloading / download complete | App | Navigation indicator, Downloads, Details, offline sheet |
| IC-02 | Play / pause | Both | Player, mini-player; a web player demonstration |
| IC-03 | Watched / unwatched | App | Details, grids, menus, Quick View |
| IC-04 | Favourite / not favourite | App | As IC-03 |
| IC-05 | Expand / collapse | Both | Accordions, sidebar, website disclosure |
| IC-06 | Show / hide password | App | Sign-in and share forms |
| IC-07 | Connect / disconnect | App | Sources |
| IC-08 | Add / remove | App | Collections, pins, downloads, Home sections |
| IC-09 | Enabled / disabled | Both | Switches and toggles |

Not animated: navigation icons on selection beyond the existing selection mark, decorative icons, icons in lists that only scroll past, and anything while focus merely passes over it.

## 3. Interaction and motion requirements

| ID | Requirement | Applies to | Application technique | Website technique |
| --- | --- | --- | --- | --- |
| MO-01 | Never scale from zero; appearing things scale from **0.97** | Both | `graphicsLayer` scale with alpha | `transform: scale(.97)` with opacity |
| MO-02 | A pressed button scales to **0.97** | Both | One press modifier in the shared `Pressable` | `:active` transform |
| MO-03 | A wrong password or PIN gives a red error state and a shake | App (web has no sign-in) | Horizontal offset in `graphicsLayer`, at most 3 cycles, under 400 ms; a still red state under reduced motion | — |
| MO-04 | An invalid field gives suitable expressive feedback | Both | Field outline, message, small shake on submit only | The same, on any form the site has |
| MO-05 | Clearing text dissolves it | Both where a field can be cleared | Outgoing text layer fades and blurs or drifts while the field is already empty | The same |
| MO-06 | A stepper's value slides in the direction of the change, not only fades | App | `AnimatedContent` with direction | Equivalent if used |
| MO-07 | Accordions expand and collapse smoothly, with no janky automatic height | Both | Measured height, clipped; content moved by transform | `grid-template-rows` or `interpolate-size` where supported |
| MO-08 | Overflow is handled deliberately: every container says whether it clips, scrolls, wraps or truncates | Both | Per component | Per component |
| MO-09 | Prefer transforms to animating layout properties (`top`, `left`, width) where appropriate | Both | `graphicsLayer`, offset lambdas | `transform`, `opacity` |
| MO-10 | A change of theme never sets off every transition at once | Both | Colour animations suppressed for the switch; applies today to interface size and high contrast | Transitions off during a colour-scheme change |
| MO-11 | The first tooltip waits; the next ones appear promptly | Both | One shared tooltip timer | One shared timer |
| MO-12 | Spring-based transitions where appropriate (movement a person caused and can interrupt) | Both | `spring` from shared tokens | CSS `linear()` easing or a small script |
| MO-13 | A carousel resists being dragged beyond its ends | Both, wherever a draggable carousel exists | Overscroll with growing resistance and a spring back | The same |
| MO-14 | No unnecessary layout shift | Both | Space reserved before content arrives | Sized media, reserved space |
| MO-15 | Focus and accessibility are kept through every animated change | Both | Focus target stays composed; semantics change at once | `:focus-visible`, `inert`, live regions |

**Shared tokens.** Durations, curves and springs come from `design/.../Motion.kt` only; a literal duration in a screen is a defect. New tokens needed: `press` (0.97), `appear` (from 0.97), `shake`, `morph`, and two springs (*settle* for things that arrive, *follow* for things under a finger or pointer).

## 4. Usability principles

Design considerations, not formulas. Each is used where it improves a screen and left out where it does not.

| ID | Principle | What it asks of Reflux |
| --- | --- | --- |
| PS-01 | Aesthetic-usability effect | Polish earns patience, never replaces function: no visual work hides a slow or unclear action |
| PS-02 | Von Restorff effect | One primary action stands out per screen (Play); nothing else competes |
| PS-03 | Zeigarnik effect | Unfinished things stay visible: Continue Watching, a paused download, an interrupted sign-in |
| PS-04 | Tesler's law | Reflux absorbs complexity (version choice, address choice); what remains is shown once |
| PS-05 | Law of proximity | Distance carries meaning: related controls together, sort beside filter, Delete apart |
| PS-06 | Law of Prägnanz | The simplest reading of a layout is the right one; one structure per screen |
| PS-07 | Serial position effect | First and last places of a menu hold what matters most; advanced items sit in the middle or behind a step |
| PS-08 | Progressive disclosure | Basic first, advanced one step away (settings, filters, playback details) |
| PS-09 | Law of common region | A shared surface groups; used before a line or a card is added |
| PS-10 | Goal-gradient effect | Progress is shown towards an end: season progress, download totals, setup steps |
| PS-11 | Law of similarity | The same thing looks the same everywhere: one watched mark, one favourite mark |
| PS-12 | Recognition over recall | Active filters, pins and choices are shown, not remembered; names beside icons where there is room |
| PS-13 | Pareto principle | Effort and prominence go to the few things most people do: find, play, resume |
| PS-14 | Occam's razor | Of two designs that work, the one with fewer parts |
| PS-15 | Parkinson's law | Work fills the time given: setup and sign-in ask for the least and end quickly; long tasks state their scope |
| PS-16 | Uniformity/correctness paradox | Consistency gives way where it would be wrong for a form factor; the exception is written down |
| PS-17 | Paradox of the active user | People start without reading: every screen teaches by use, and first use needs no guide |
| PS-18 | Cognitive load | Few choices at once, in plain words, with defaults chosen |
| PS-19 | Default effect | Most people keep the default, so it is the honest best choice; nothing that sends data is on by default |
| PS-20 | Peak-end rule | The best moment and the last are designed: the first scan's result, the start of playback, the end of a film |

## 5. Typography and hierarchy

| ID | Rule | Applies to |
| --- | --- | --- |
| TY-01 | Paragraphs are left-aligned, never centred | Both |
| TY-02 | Body text is regular weight | Both |
| TY-03 | Not everything is bold | Both |
| TY-04 | Where a state adds bold or an underline, its room is reserved so a row never shifts | Both |
| TY-05 | Headlines have tighter line height than body text | Both |
| TY-06 | Fonts leave room for descenders; nothing clips g, y, p, q, j | Both |
| TY-07 | Text-box trimming where it is appropriate and supported | Web (`text-box`, with a fallback); App: equivalent through `LineHeightStyle` trim |
| TY-08 | Underlines have an offset, so g and y are not struck | Web; App wherever text is underlined |
| TY-09 | Line height zero for suitable decorative subtags, so they add no uneven spacing | Web; App: equivalent through baseline placement |
| TY-10 | Headline sizes are fluid (`clamp`), not abrupt jumps at breakpoints | Web; App: equivalent by interpolating the type scale with the window |
| TY-11 | Small caps for acronyms that are too loud in capitals | Web; App only if the typeface's small caps are available |
| TY-12 | Curly quotes in editorial text | Both |
| TY-13 | File names are truncated in the middle, never so that the extension is lost | App; Web for release file names |
| TY-14 | Hyphenation in narrow columns where it helps reading | Both |
| TY-15 | Long titles are clamped to a line count, so cards keep one height | Both |
| TY-16 | Mixed text sizes on a line align on the baseline, not the centre | Both |
| TY-17 | Stacked text is spaced in relation to the smaller text's height | Both |
| TY-18 | Labels use sentence case, not title case | Both |

## 6. Spacing and layout

| ID | Rule | Applies to |
| --- | --- | --- |
| SP-01 | More horizontal padding than vertical | Both |
| SP-02 | More space above a heading than below it | Both |
| SP-03 | Paragraphs left-aligned (TY-01, kept here as it was given) | Both |
| SP-04 | No narrow columns with wide gaps between words; text is never justified in them | Both |
| SP-05 | Overflow is chosen, not accidental (MO-08) | Both |
| SP-06 | Not everything goes in a card | Both |
| SP-07 | Related content is grouped by proximity | Both |
| SP-08 | Delete is far away from Save | Both |
| SP-09 | Empty states have a designed layout | Both |
| SP-10 | Every empty state has a suitable call to action | Both |
| SP-11 | Landing-page calls to action are significantly larger than ordinary buttons | Web |

## 7. Colour and depth

| ID | Rule | Applies to |
| --- | --- | --- |
| CO-01 | Neutrals are tinted slightly blue; pure grey looks dull. **Not applied in the application** (D-11, 2026-12-13): its greys stay as they are | Website |
| CO-02 | One hue is kept across a colour's shades | Both |
| CO-03 | Text on a coloured background is tinted with it, not pure black | Both |
| CO-04 | Brand colours are toned down in dark mode | Both |
| CO-05 | Several small layered shadows, never one oversized shadow | Both |
| CO-06 | Visual consistency across themes | Both. One theme exists; user themes stay [V2.0](../../releases/V2.0.md)'s. Until then it covers normal and high contrast |

**Error colour.** The application already has a red `error` role (`design/.../Roles.kt`, `ColorRoles.error`); it is the only hue its chrome uses, and MO-03 and BI-07 use it, always with words. The website has no status colour ([WEBSITE.md](../../../release/WEBSITE.md), "Design system") and needs none for its present content.

**The blue tint.** CO-01 meets an existing rule: "No chrome token has a hue", held by a test on near-zero saturation ([DESIGN.md](../../../product/DESIGN.md), "Implemented foundations"). The developer compared renders on 2026-12-13 and kept the neutral greys ([D-11](DECISIONS.md#taken-when-stage-2-opened-2026-12-13)), so the existing rule and its test stay. The website's colours are decided with its own redesign.

## 8. Buttons and inputs

| ID | Rule | Applies to |
| --- | --- | --- |
| BI-01 | Button text is about half the button's height | Both |
| BI-02 | No button is called "Submit" or anything as generic | Both |
| BI-03 | A button says what its action does | Both |
| BI-04 | Primary and secondary actions are clearly ranked | Both |
| BI-05 | Field labels are above their inputs | Both |
| BI-06 | A placeholder is never the only label | Both. A single search field may show its purpose as a placeholder when it also has an accessible name |
| BI-07 | Errors are understandable and expressive: what happened, what to do | Both |
| BI-08 | Destructive actions are separate from save flows | Both |

## 9. Tables and information

| ID | Rule | Applies to |
| --- | --- | --- |
| TA-01 | Numbers in tables are right-aligned (with tabular figures) | Both |
| TA-02 | Metadata stays readable (size, contrast, order) | Both |
| TA-03 | Alignment is consistent | Both |
| TA-04 | Recognition over recall (PS-12) | Both |
| TA-05 | No unnecessary decoration | Both |

## 10. Exclusions

Patterns that must not appear, interpreted sensibly: they forbid the generic visual pattern, not meaning. Technical documentation may number its sections, and a directional icon that really says where something goes may stay.

| ID | Excluded | Applies to | Note |
| --- | --- | --- | --- |
| AP-01 | Arrows on every button | Both | |
| AP-02 | Little dots between words | Both | Metadata lines are separated by space, order or weight |
| AP-03 | An eyebrow above every headline | Both | |
| AP-04 | One italic word in a headline | Both | |
| AP-05 | Sparkle icons | Both | |
| AP-06 | Everything inside a card | Both | |
| AP-07 | "Quiet" as a repeated copy pattern | Both | Copy, not identifiers in code |
| AP-08 | Numbered sections as landing-page decoration | Web | |
| AP-09 | Pulsing green dots | Both | |
| AP-10 | Blurry glows behind the hero | Web | Includes the site's artwork light where it reads as a glow |
| AP-11 | Instrument Serif | Both | |
| AP-12 | Coloured left borders as repeated card decoration | Both | A selection mark in navigation is a state, not decoration |
| AP-13 | Three icon cards in a row | Web | |
| AP-14 | Pills above headlines | Both | |
| AP-15 | "Real" as a repeated copy pattern | Both | |
| AP-16 | Made-up statistics | Both | Every number names its measurement |
| AP-17 | Two-word sentences as artificial marketing copy | Both | |
| AP-18 | Sections fading in on scroll as a repeated pattern | Web | Scroll-linked explanation (the exploded view) is different: it carries content |
| AP-19 | Dithering | Both | |

## 10a. Rules added for Beta 4

| ID | Rule | Applies to | Record |
| --- | --- | --- | --- |
| NV-01 | Sections move a short way in the order of the navigation; deeper and back are opposites | App | UX-24 |
| NV-02 | A work opens from its poster. Back undoes the depth; the picture travels back only where its row does not cut it. Nowhere else is an element shared between pages | App | UX-24 |
| NV-03 | A change within a page (season, tab, filter) crossfades in place, and nothing around it moves | App | UX-24, DETAIL-05 |
| NV-04 | Sheets and dialogs come from their edge. Settings and lists have a short fade or none | App | UX-24 |
| NV-05 | Input acts on the new page from its first frame; a device that cannot keep its frames leaves the movement out | App | UX-24 |
| LO-01 | One thing that happens has one moving sign. The logo stands only for a start with nothing stored | App | UX-23 |
| LO-02 | Content that is known stays on screen while it is renewed | App | HOME-07 |
| LO-03 | Start, connecting again, refresh by hand, refresh by itself, metadata, background check and failure each have their own words | App | UX-23 |
| LO-04 | A source that has not been asked yet is "checking". It is "away" only when that is known | App | PERF-05 |
| PH-01 | On a phone main actions are in the lower half, secondary ones in a sheet from the bottom, lists in one column | Phone | UX-25 |
| PH-02 | Targets are at least 48 dp with 8 dp between them; nothing needs a long press or a hidden gesture | Phone, tablet | UX-25 |
| PH-03 | While browsing the system's bars stay and the page is drawn beneath them; in the full player they are hidden | Phone, tablet | UX-27 |
| FI-01 | Sort and filter: sheet on a phone, side panel or sheet on a tablet, menus with chips on a desktop, side panel with one choice per step on a television | App | UX-26 |
| FI-02 | Active filters are always visible or counted, and can be cleared in one action | App | UX-26 |
| BG-R1 | Pages with lists have one even background. A light behind the page belongs to first-run and empty pages | App | UX-28, D-51 |
| AV-01 | Only what can be played offers Play. Everything else says why, or that it is not in the library | App | DETAIL-01, SEARCH-05 |
| AV-02 | A recommendation gives its reason in a few plain words | App | HOME-01, HOME-06, DETAIL-02 |

**When each kind of movement is used:**

| Kind | Used for | Not for |
| --- | --- | --- |
| Fade | Tooltips; leaving a list page or Settings; what is left with reduced motion | Every change of page |
| Slide | Sections beside each other in the navigation; sheets from their edge | Televisions' pages, where focus already moves; a change of season |
| Shared element | The poster of the work that is opened | Rows, titles, several elements at once |
| Transform | The mini-player becoming the full player, where the toolkit draws the picture (phone, tablet) | Windows and Linux, where the picture is a native window |
| Scale | Going deeper and back, beside a fade, from 0.97 (D-40); a pressed button | Anything from zero |
| Crossfade | New content in the same place: season, sort, filter, the hero, watched and favourite marks | Pages |
| None | Anything over a native video window; typing; focus moves; what happens many times a minute; a device that misses its frames | |

Which movement belongs to which step, with durations and the plain form: [DETAILS-PHONE-AND-MOTION-RESEARCH.md](DETAILS-PHONE-AND-MOTION-RESEARCH.md). What was taken from other applications and what was not: [COMPETITIVE-UX-RESEARCH.md](COMPETITIVE-UX-RESEARCH.md).

## 11. Component inventory to refine

Buttons, inputs, text fields, search, dropdowns, menus, dialogues, drawers, tooltips, accordions, tabs, steppers, cards, artwork, progress indicators, notifications, empty states, loading states, error states, focus states and hover states. Each one's present state, gaps and proposed change is in [APPLICATION-UX-AUDIT.md](APPLICATION-UX-AUDIT.md). A component is finished when it has every state it can be in, on every form factor and input, with its motion from shared tokens, its semantics, and a test.

## 12. Specific experiences

| Experience | Specified in | Feature |
| --- | --- | --- |
| Sidebar collapse and expansion: icons keep one leading axis, labels clip and fade, the content moves with the sidebar, focus stays | [APPLICATION-UX-AUDIT.md](APPLICATION-UX-AUDIT.md) | UX-01 |
| Watched and favourite feedback | [APPLICATION-UX-AUDIT.md](APPLICATION-UX-AUDIT.md), [LIBRARY-AND-DOWNLOADS-RESEARCH.md](LIBRARY-AND-DOWNLOADS-RESEARCH.md) | UX-02, UX-03 |
| Downloads page and the navigation's download indicator | [LIBRARY-AND-DOWNLOADS-RESEARCH.md](LIBRARY-AND-DOWNLOADS-RESEARCH.md) | DOWN-02, DOWN-03 |
| Subtitles, seek bar and player density | [PLATFORM-CAPABILITY-RESEARCH.md](PLATFORM-CAPABILITY-RESEARCH.md) | SUB-01 to SUB-04, PLAY-15 |
| Settings information architecture | [HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md](HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md) | PERS-06 |
| Window resizing | [PERFORMANCE-AND-INPUT-RESEARCH.md](PERFORMANCE-AND-INPUT-RESEARCH.md) | PERF-03 |
| The website's exploded view | [WEBSITE-REDESIGN-PLAN.md](WEBSITE-REDESIGN-PLAN.md) | WEB-04 |

## 13. How it is accepted

- **Automated:** press and appear scales, durations and token use in `design` tests; the sidebar's icon positions frame by frame in the JVM interface harness; focus and semantics during each transition; contrast of the error role; a check that no screen uses a literal duration.
- **Rendered and looked at:** every component in each state, normal and high contrast, normal and largest text, phone, tablet, desktop and television.
- **The developer's judgement**, by eye on devices, for feel. MOTION.md's motion has not been judged on a device yet; that is carried into Stage 3.
- Criteria per feature: [ACCEPTANCE-CRITERIA.md](ACCEPTANCE-CRITERIA.md).
