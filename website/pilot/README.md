# Website pilot

The sources of Home's sky showcase: a first screen, an exploded view and a television transition. The production build takes the
page and its pictures from here (`scripts/make-home.mjs`); the stylesheet and the motion it serves are `src/home.css` and
`public/sky.js`, derived from `sky.css` and `sky.js` (docs/release/WEBSITE.md, "Home").

- `media/manifest.json`: every picture, with its official source, creator, licence, licence evidence, SHA-256 and what
  was changed. `media/build.py <sources>` makes `media/art/` from those sources.
- `shots/`: Reflux's own screens over that library.
  - `home-*-desktop`: the real experience layer, from `WebsitePilotCaptureTest` (`-Preflux.showcase=<dir>`).
  - `home-*-phone`, `tv-home`, `tv-row`, `tv-menu`: the Android application itself on the phone and Google TV emulators,
    with Android's own typeface. The phone's status bar is cropped off.
  - `details-*` and `home-*-tv` are older captures with Windows' typeface on phone and television. Not used by the page.
- `explode/build.py`: cuts the exploded view's parts from one Home drawn over the film, over black and over white, and
  compares the closed view with the real screen: 0.01 % of pixels clearly different on desktop, 0.16 % on a phone.
- `credits.html`: written by `media/credits.py` from the manifest. Change those, not the page.
- `review.js`: for review only. `?tv=0` to `1` and `?apart=0` to `1` set how far each transition is. Remove it when the
  page follows the scroll.

State, 2026-12-20: `sky.html` is accepted, after a check on a real phone (below), and is Home's showcase. It is not yet part
of the site. Next: moving it into `website/src/`, and Features, Platforms, Sources, Roadmap, Beta and Download in the same
direction. Where the whole project stands: `docs/roadmap/v1-completion/DECEMBER-26-RESUMPTION-HANDOFF.md` on
`feat/b4-sheets`.

## The sky direction

`sky.html` is the approved direction, with its movement. `index.html`, `pilot.css` and `review.js` are the earlier dark
version, kept as they were.

- `sky.py` writes `sky.html`, and the pictures at the sizes the page shows them (`media/small/`). Change it, not the page.
- `sky.css`: every scene finished, without a script or where less motion is asked for. `sky.js` then follows the scroll:
  the first screen's window rises and becomes the television with the same film on it; Home comes apart in turn; one
  painting (`media/art/sky-wide`, `sky-tall`) is looked across from the top of the page to the end.
- Wing It! is the featured film on every screen; the other films are in the rows. One library, with Wing It! watched last:
  `shots/first-desktop` (`WebsitePilotCaptureTest.wingItLatest`), `shots/first-phone` and `shots/tv-wing-it-*` (the
  application on the phone and Google TV emulators), and the parts in `explode/wing-it/`. The same names without `first-`
  or `wing-it`, and `explode/desktop` and `explode/phone`, belong to the earlier version, with Charge.
- `check.mjs`: `weight`, `contrast`, `keys` and `motion`; what each does and its conditions are at the top of the file.
  On Windows: `PLAYWRIGHT=<main checkout>/website/package.json node check.mjs weight`.

Measured 2026-12-20, Windows 11 laptop, Chromium without a window:

| | Result | Limit |
| --- | --- | --- |
| Phone, first load, empty cache, slow 4G, median of 5 | 231 KB | 450 KB |
| Phone, largest picture | 1.50 s | 2.5 s |
| Layout shift, whole page scrolled | 0.000 | 0.05 |
| Desktop, first load / whole page | 289 / 358 KB | |
| Lowest text contrast, 8 sizes, every sixth of a window | 5.9 to 1 | 4.5 to 1 |
| 1440 x 900, 95 % of frames under | 7.1 ms | 20 ms |
| 390 x 844, processor slowed four times, 95 % under | 7.1 ms | 20 ms |

Those frame times are from a laptop with an RTX 5060, not from a phone. The closed exploded view against the real capture:
2.8 % (desktop) and 4.1 % (phone) of pixels differ by more than 16 of 255, all of them outlines, from scaling the parts
and the capture separately; the parts themselves, unscaled, differ by 0.01 % and 0.31 % (`explode/build.py`).
Not checked: Safari. Playwright's WebKit on Windows draws neither perspective nor font weights.

### On a phone

Nothing Phone (2a), model A142, Android 17, Chrome 159.0.8154.109, 1084 x 2412 at 120 Hz (Chrome gives a page 60 frames a
second on it), page 413 px wide, on USB power, thermal status 0. 2026-12-20. Scrolls are Android's own `input swipe`, the whole
page down and up, five runs each, "before" and "after" in turn; a run counts only if no finger touched the screen.

| Moving frames | Before | After |
| --- | --- | --- |
| Over 20 ms, whole page | 9.0 % | 3.2 % |
| Over 34 ms, whole page | 0.8 % | 0.3 % |
| Over 20 ms, exploded view | 12.8 % | 2.3 % |
| Over 34 ms, exploded view | 1.4 % | 0.4 % |

| Load, median (measured before the fixes, which add no request) | Largest picture | Transferred |
| --- | --- | --- |
| Empty cache, slow 4G (5) | 2.12 s | 316 KB |
| Empty cache, USB (5) | 0.28 s | 230 KB |
| Warm cache, USB (5) | 0.23 s | 0 KB |

Layout shift 0.000 in every load and scroll. "Before" takes away only the layers the shadows and sheets now have of their
own; with them, a fade no longer draws its part and the blur again. Gestures sent through DevTools miss Android's touch boost
and give far worse frames (over 20 ms: 78 % before, 19 to 33 % after, in the exploded view): use `input swipe`.

To repeat it: `python -m http.server 8090`, `adb reverse tcp:8090 tcp:8090`, `adb forward tcp:9333
localabstract:chrome_devtools_remote`, open `http://localhost:8090/sky.html` in Chrome, then `SERIAL=... node phone/load.mjs`
and `SERIAL=... node phone/scroll.mjs 5 frames.json`. Only the page's own tab is attached to.

Not checked on it: turning the phone (871 x 360 was laid out by emulation on it), battery power, a hot phone.

Final version, the same evening, five more runs (`phone/final.mjs`, 1,582 moving frames, 1,144 of them in the exploded view):

| Moving frames | Whole page | Exploded view | Television |
| --- | --- | --- | --- |
| Missed a 60 Hz deadline (every one was also over 20 ms) | 3.5 % (55) | 2.4 % (27) | 6.7 % (24) |
| Over 34 ms | 0.8 % (13) | 0.3 % (4) | 1.9 % (7) |
| Worst | 58.2 ms | 58.2 ms | 50.1 ms |

Frames come every 16.67 ms and their timestamps jitter by a few hundredths, so a bare "over 16.7 ms" counts 37.7 % of
frames that were on time; nothing lies between 17.5 and 20 ms. The same places are slow in every run: the television's
picture arriving (about 780 to 970 px down) and the first step of the exploded view (about 1,600 px).

On slow 4G, flicked to the bottom at once, the second card and the bar arrive about 0.7 s late. They now wait as empty
surfaces in Reflux's own colour, at their final size; no request was added and nothing shifts.
