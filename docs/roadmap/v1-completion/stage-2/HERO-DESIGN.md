# The Home hero: proposals and decisions

Design work for HOME-06 and HOME-08, 2026-12-14. Starting points: [section 3.4 of the research](../stage-1/HOME-AND-SEARCH-RESEARCH.md), the requirements of 2026-12-14 (a finger swipes the hero on phones and tablets; works that can be played now come first), and a reading of `HomeScreen.kt` and `Home.kt`. Decisions marked **Taken** are within the records' requirements; anything that goes beyond them waits for the developer.

## What is wrong today

1. A finger can press the arrows and the marks, and cannot swipe.
2. The order is shuffled again at every start, against AC-HOME-06-1.
3. Works that are away sort last, but with a small library or a source that has just gone they still fill the hero beside works that could be played, and nothing says why they are there. What is being continued wins even when it is away and nothing else is.
4. The hero does not say why a work is shown.
5. Nothing tells a person whose whole library is away what happened; the hero offers "Details" and a disabled "Play".

## Proposals

| # | Proposal | The person's problem | Behaviour | Platforms | Effort | Performance and accessibility | Verdict |
| --- | --- | --- | --- | --- | --- | --- | --- |
| H1 | Swipe | The expected gesture does nothing | The picture and the words follow the finger; past a third of the width, or on a quick flick, the next one comes; otherwise it goes back. It wraps around, as the arrows do. A drag that starts mostly up or down belongs to the page. A swipe never presses a button under the finger. Every swipe starts the wait again | Phone, tablet, and a touch screen on a computer | Medium | Only the picture on show and the one beside it are drawn. With reduced motion the next one simply replaces it. A screen reader uses the arrows and marks, which stay | **Taken**, HOME-06 |
| H2 | What can be played first | The first thing on Home cannot be played | Works that can be played now fill the hero. Works that are away are left out while at least one can be played. If none can, up to three are shown as a fallback, marked "Not connected", with "Sources" as the way out beside "Details" | All | Small | Uses the availability the library already has; no new network call | **Taken**, HOME-06 |
| H3 | The same order all day | The hero is different after each start | The seed is the profile and the day | All | Small | None | **Taken**, HOME-06, AC-HOME-06-1 |
| H4 | A reason | "Why this one?" | One quiet line above the title: "Continue watching", "New episode", "Added this week", "High rated, not seen yet", "One of your favorites" | All | Small | Read with the title; true by construction, because the rule that chose the work writes it (HOME-05) | **Taken**, HOME-05 and HOME-06 |
| H5 | A better mix | Ten highly rated films every day | Order of claims: what is being continued (one), a new episode of a show that was started (at most two), recently added with a backdrop (at most two), then best rated and not seen. At most ten together, each once | All | Small | Read from lists Home already has | **Taken**, HOME-06 |
| H6 | Change when a source goes or comes back | The hero keeps a work that has just gone away | The list is made again when availability changes, as Home is today; the work on show stays if it is still in the list, otherwise the first one is shown. It never jumps while a finger is on it | All | Small | One read that happens already | **Taken**, HOME-06 |
| H7 | A hero for each size | On a phone on its side the hero fills the screen | Phone upright: at most 55 % of the height; phone on its side and other low windows: at most 58 % and one line of description or none; tablet and desktop as today; television as today. The title of the first row is always in view | All | Small | Text at 200 % makes the hero taller, never overlapping | **Taken**, HOME-08, AC-HOME-06-3 |
| H8 | Fewer controls for a finger | Arrows, marks and a pause crowd a small phone | With a finger the marks become small and take one strip; the arrows and the pause stay, as required, at 48 dp targets | Phone | Small | Keeps a way without a gesture (WCAG 2.5.1, 2.5.7) | **Taken**, HOME-06 |
| H9 | Moving pictures or trailers behind the hero | More "life" | A clip plays after a pause | All | Large | Data use, battery, sound, reduced motion; local files have no trailer | **Not in Beta 4**: cost without a need anyone has stated |
| H10 | The logo of a work instead of its title | Looks like a streaming service | Uses a logo picture where the source has one | All | Medium | Text in a picture needs the same name for a screen reader; uneven between sources | **Not in Beta 4**; worth a record of its own later |
| H11 | Colour taken from the artwork for the whole page | Atmosphere | Stronger wash | All | Small | Against D-11 and D-51 | **Rejected** |
| H12 | Parallax while scrolling | Depth | The picture moves slower than the page | Touch, desktop | Small | One more layer to draw; B-200 shows that a television has no room for it | **Rejected** |
| H13 | A remote steps with one press | On a television the marks are several presses away | Right from "Details" reaches "Next" directly; pressing it steps; the marks are passed after it | TV, controller | Small | Fewer stops | **Taken**, HOME-06, to be checked on the Fire TV |

## Criteria added to HOME-06

- **AC-HOME-06-5** On a phone and a tablet a swipe left shows the next suggestion and a swipe right the one before; marks, picture and words always name the same work; a swipe that begins on a button does not press it; a mostly vertical drag scrolls the page.
- **AC-HOME-06-6** While at least one work with a backdrop can be played now, no work that is away is in the hero. When none can, the hero shows works that are away, says so in words, and offers a way to Sources.
- **AC-HOME-06-7** When a source goes away or comes back, the hero follows without a restart, and the work on show stays if it still qualifies.
- **AC-HOME-06-8** Every suggestion carries a reason that its rule makes true.

## What is measured before it is called done

Renders at 360 × 780, 780 × 360, 960 × 600, 1280 × 800, 1440 × 900 and 960 × 540 dp, for: normal, loading, empty, all away, some away, long title, 100 % and 200 % text, and focus on a television. A gesture test with fast repeated swipes. The Fire TV for the remote. The feel of the swipe on a real phone and tablet is **not** shown by any of these and stays on the list for those devices.
