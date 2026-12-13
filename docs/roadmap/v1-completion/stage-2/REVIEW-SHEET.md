# Page review sheet (UX-22)

One page per page of the application. It is filled in before a new or changed page is accepted, and its renders sit beside the results ([AC-UX-22-1](../stage-1/FEATURE-INVENTORY.md)). The principles it applies are in section 4 of [UX-AND-DESIGN-SPECIFICATION.md](../stage-1/UX-AND-DESIGN-SPECIFICATION.md); how a page is accepted is in its section 13.

Fill in only what was looked at. Write "not reviewed" for the rest; a blank is not a pass. A render made in the JVM harness is a render, not a device result.

## Template

**Page:** &nbsp; **Form factors:** &nbsp; **Reviewed by / date:**

| Question | Answer |
| --- | --- |
| Main action: the one thing most people come here to do. Is it the most prominent thing, and the only `PRIMARY` button? | |
| Fewest steps: how many presses or touches from where the viewer is to the main action done? Could one be removed? | |
| Familiar pattern: which pattern the viewer already knows does this page use? Where does it depart from it, and why? | |
| Feedback: what answers each action, and how soon? What does a screen reader hear? What does motion do, and what is there with motion reduced? | |
| Limits: the longest name, the largest text, no items, one item, thousands; what the page does at each. Does anything clip, overlap or scroll sideways? | |
| Exclusions: what is deliberately not on this page, and where it is instead. | |
| Input: reachable with a remote alone, a controller, a keyboard, a pointer and touch? What does Back do, step by step? | |
| Accessibility: names, states, focus order, contrast, text size. | |

**Renders** (saved beside the results, looked at, not only counted), at the six sizes the developer accepted on 2026-12-13 (D-56). `ReviewSize` in the JVM harness holds them, and a test checks that each gets the layout it is named for.

| Size | dp | Layout it gets | Normal text | Largest text |
| --- | --- | --- | --- | --- |
| Phone, portrait | 360 × 780 | Phone, bottom bar | | |
| Phone, landscape | 780 × 360 | Phone, rail at the side | | |
| Small tablet | 960 × 600 | Tablet, rail | | |
| Large tablet | 1280 × 800 | Desktop, sidebar | | |
| Desktop | 1440 × 900 | Desktop, sidebar | | |
| Television | 960 × 540 at twice the density | Television, rail | | |

What these renders cannot show:

- They are drawn by the toolkit on a computer. They show layout and order, not a device's colours, fonts, refresh rate, speed or touch.
- From 1200 dp wide, a tablet has the desktop's layout: at 1280 × 800 the render differs from a small desktop window only in size. Touch, density and the system's bars are the device's to show.
- The system's bars, a camera cut-out and the on-screen keyboard are absent unless a test passes them in.
- A television is the desktop build told that it is one. Overscan and distance are not shown.

A render is never a device result; phones, tablets and televisions are checked as [PLATFORM-QUALIFICATION.md](../stage-3/PLATFORM-QUALIFICATION.md) says.

**Evidence:** tests that show it; environment of each (JVM harness, emulator, VM, physical device).
**Open points:** what was found and left, with its tracker ID.

## Example: Settings

Filled from `screens/SettingsScreen.kt` and [SettingsTest.kt](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/SettingsTest.kt). Reviewed against the code and the JVM tests only.

| Question | Answer |
| --- | --- |
| Main action | Find a setting and change it. There is no `PRIMARY` button; the page is a list, and each row is its own control. Focus starts on the first device row ("online"). |
| Fewest steps | A visible row: one press to change it. A hidden one: type a word in the search at the top, then one press on the row found, which is changed where it is found. A part of Advanced: one press to open it first. |
| Familiar pattern | A grouped settings list with a search field over it: Library, Appearance, Sound and touch, then Advanced, closed until opened. Each setting is found by its name or an everyday word ("text size", "vibration", "captions"). |
| Feedback | The search says how many it found ("2 settings") or "No setting matches ...", also to a screen reader. A found setting says whose it is ("This device: Appearance"). A switch's thumb travels, a value steps, Advanced opens under its heading (see [MOTION.md](../../../product/MOTION.md), "Changes in place"). Motion reduced: no travel. |
| Limits | At the largest text nothing is cut or outside the window, on a phone and at a desk (`AccessibilityTest.everyOtherPageSurvivesTheLargestTextSize`, JVM). Long profile names: not reviewed. The search with no match is tested (`zzqx`). |
| Exclusions | No profile rows (name, PIN, history, switch, log out): under "This profile" there is one way to the profile's page, and a profile setting found by the search leads to its row there. A setting only a device has is left out where the device has none ([NAVIGATION.md](../../../product/NAVIGATION.md)). |
| Input | A remote reaches every row (`aRemoteReachesEveryRow`, on a television in the harness). Back: the first press lets go of the search field, the next clears the search, the next leaves the page (`aSearchSaysItsCountChangesTheSettingWhereItIsFoundAndBackClearsIt`; [INPUT_MODEL.md](../../../product/INPUT_MODEL.md)). Touch, pointer and controller: not reviewed. |
| Accessibility | Group headings are headings; Advanced says "Expanded" (tested). Contrast, text size and focus order: not reviewed. |

| Size | Normal text | Largest text |
| --- | --- | --- |
| All six | Rendered by `PlainPagesTest` (`plain-settings-…`) and looked at on 2026-12-13: nothing cut, one even background; in a landscape phone the first group is in sight and the rest is below it | not rendered at the six sizes |

**Evidence:** `SettingsTest` (JVM harness): every setting has its place and its name finds it first; the page says whose a setting is and keeps Advanced closed; the search's count and Back; a remote reaches every row. No device result.

## Example: Search on a phone

Filled from `screens/SearchScreen.kt` and [PhoneSearchTest.kt](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/PhoneSearchTest.kt). Reviewed against the code and the JVM tests only; the test lays out a 360 × 740 dp phone with a keyboard 290 dp high.

| Question | Answer |
| --- | --- |
| Main action | Find a film or show by typing its name. The field is the page's lead and has focus on arrival. There is no `PRIMARY` button. |
| Fewest steps | Open Search (the bar's fourth icon, after Home, Movies and Shows), type: results follow each letter, one press opens one. The keyboard is the system's. |
| Familiar pattern | A search field with a clear button inside it, and a list of rows, each a small poster, its name and what it is, as phones' own search pages are. Back puts the keyboard away, then clears the search, then leaves. |
| Feedback | Results follow typing at once. "Clear search" empties the field at once; the old words fade over 180 ms and a screen reader hears "Search cleared". A word typed in the next frame is there at once (`whatIsTypedRightAfterClearingIsThereAtOnce`). Nothing found keeps the query in the field and offers ways on. |
| Limits | At least three whole results are in sight between the field and the keyboard, also with the mini-player open (`threeResultsAreInSightWhileTypingWithTheMiniPlayerOpen`). The field stays where it is while the results scroll under it; moving the results by hand puts the keyboard away and keeps what was typed (`theFieldStaysInReachAndAScrollPutsTheKeyboardAway`). Longest names, largest text, a landscape phone: not reviewed. |
| Exclusions | Posters in a grid: a phone has rows instead, so more of them are in sight above a keyboard. The on-screen Reflux keyboard button is for a desk with a mouse only. |
| Input | Back as above (`backClearsTheSearchAndThenLeaves`). A touch scroll hides the keyboard. A controller or remote on a phone, and a hardware keyboard: not reviewed. |
| Accessibility | The field is named "Search your library"; a row is one stop with a full description. TalkBack's order and contrast: not reviewed. |

| Size | Normal text | Largest text |
| --- | --- | --- |
| All six | not reviewed (the tests save `phone-search-typing` and `phone-search-typing-playing` at 360 × 740 dp only) | not reviewed |

**Evidence:** `PhoneSearchTest` (JVM harness, with the system keyboard simulated). Not run on a physical phone.
