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

**Renders** (saved beside the results, looked at, not only counted). The six sizes are not listed in the programme's documents: section 13 of the specification names phone, tablet, desktop and television, "normal and largest text", and the test strategy says "renders by form factor". The only set of six in the repository is the player's layout test (600 × 400 to 1920 × 1080, `PlayerChromeLayoutTest`). The set for pages is to be fixed by the developer and written here before the first sheet is accepted.

| Size | Normal text | Largest text |
| --- | --- | --- |
| 1 (to be set) | | |
| 2 (to be set) | | |
| 3 (to be set) | | |
| 4 (to be set) | | |
| 5 (to be set) | | |
| 6 (to be set) | | |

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
| All six | not reviewed (the test saves one render, `settings-groups`, at the harness's default size; `settings-found` for a search) | not reviewed |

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
