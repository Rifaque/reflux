# Website pilot

A first screen, an exploded view and a television transition, built apart from the production website: nothing here is
part of its build, and nothing in the rest of `website/` is changed by it.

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

State: first screen, television, exploded view, phone and credits are ready for review as still compositions. Not started:
movement. When it starts, the television's frame must change shape with transforms, not with width as it does now.

## The sky direction

`sky.html` is the same page with `sky.css` over `pilot.css`: surroundings from Wing It!'s painted banner, the same screens. `python sky.py` writes it again after `index.html` changes; `index.html` and `pilot.css` stay as they were.
