"""Makes the website's product images (archive/showcase/*.webp) from the LaunchFrame source captures of a release
(docs/release/WEBSITE.md, "Product images"): real captures only, system bars cropped off, scaled uniformly, never edited.

    python -I website/scripts/make-showcase.py store-assets/release-0.9.0-beta.2/source-screenshots

Writes the images and their sizes into archive/showcase.json ("images"), keeping its "artwork" credits. It also makes the
site's light (archive/showcase/light-*.webp): a piece of a capture's own artwork, blurred until only its colour is left,
as Reflux's Media Atmosphere does in the application. The source PNGs are in the release archive, not in Git.
"""
import json
import pathlib
import sys

from PIL import Image, ImageFilter

SITE = pathlib.Path(__file__).resolve().parent.parent
# name: (source capture, crop box in source pixels (system bars off) or None, output width)
IMAGES = {
    "home-phone": ("phone-home.png", (0, 120, 1080, 2280), 640),
    "details-phone": ("phone-details.png", (0, 120, 1080, 2280), 640),
    "quickview-phone": ("phone-quickview.png", (0, 120, 1080, 2280), 640),
    "miniplayer-phone": ("phone-miniplayer.png", (0, 120, 1080, 2280), 640),
    "home-tablet": ("tablet10-home.png", (0, 64, 2560, 1536), 2000),
    "details-tablet": ("tablet10-details.png", (0, 64, 2560, 1536), 1680),
    "movies-tablet": ("tablet10-movies.png", (0, 64, 2560, 1536), 1680),
    "movies-tv": ("tv-movies-rail.png", None, 1680),
    "focus-tv": ("tv-movies-focus.png", None, 1680),
    "quickview-tv": ("tv-quickview.png", None, 1680),
    "keyboard-tv": ("tv-keyboard.png", None, 1680),
    "player-tv": ("tv-player.png", None, 1920),
    "home-firetv": ("firetv-home.png", None, 1680),
}
# The site's light: name: (source capture, the piece of it that is artwork).
LIGHTS = {
    "coffee": ("tablet10-home.png", (900, 64, 2560, 900)),
    "elephants": ("tv-player.png", (200, 0, 1720, 900)),
    "sintel": ("phone-details.png", (0, 160, 1080, 900)),
    "sprite": ("tablet10-details.png", (520, 470, 950, 1080)),
    "cosmos": ("tablet7-details.png", (350, 290, 720, 800)),
}


def main():
    sources = pathlib.Path(sys.argv[1])
    out = SITE / "archive" / "showcase"
    data_path = SITE / "archive" / "showcase.json"
    data = json.loads(data_path.read_text(encoding="utf-8"))
    for name, (file, box, width) in IMAGES.items():
        im = Image.open(sources / file).convert("RGB")
        if box:
            im = im.crop(box)
        height = round(im.height * width / im.width)
        im = im.resize((width, height), Image.LANCZOS)
        im.save(out / f"{name}.webp", "WEBP", quality=82, method=6)
        data["images"][name] = [width, height]
        print(f"{name}.webp {width}x{height} {(out / f'{name}.webp').stat().st_size // 1024} KB")
    for name, (file, box) in LIGHTS.items():
        im = Image.open(sources / file).convert("RGB").crop(box).resize((480, 270), Image.LANCZOS)
        im = im.filter(ImageFilter.GaussianBlur(44))
        # A dark film and a bright one throw as much light: the same strength, each in its own colour.
        gain = 170 / max(high for _, high in im.getextrema())
        im = im.point(lambda v: min(255, round(v * gain)))
        im.save(out / f"light-{name}.webp", "WEBP", quality=70, method=6)
        print(f"light-{name}.webp {(out / f'light-{name}.webp').stat().st_size} B")
    data_path.write_text(json.dumps(data, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")


if __name__ == "__main__":
    sys.exit(main())
