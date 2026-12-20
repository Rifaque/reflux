# Website pilot

A first screen, an exploded view and a television transition, built apart from the production website: nothing here is
part of its build, and nothing in the rest of `website/` is changed by it.

- `media/manifest.json`: every picture, with its official source, creator, licence, licence evidence, SHA-256 and what
  was changed. `media/build.py <sources>` makes `media/art/` from those sources.
- `shots/`: Reflux's own screens over that library, from `WebsitePilotCaptureTest` (`-Preflux.showcase=<dir>`).
- `index.html`, `pilot.css`: the first screen, as a still composition.

State: artwork and first screen ready for review. Not started: motion, the television, the exploded view, the final
phone composition, the credits page.

To do before the pictures are final: the phone and television captures are drawn with Windows' text face and must be
taken again with Android's.
