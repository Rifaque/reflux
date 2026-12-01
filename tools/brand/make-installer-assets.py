#!/usr/bin/env python3
"""Renders the Windows installer's backgrounds from Reflux's master brand geometry (design/brand/README.md).

    python -I tools/brand/make-installer-assets.py

Reads design/brand/reflux-mark.svg and reflux-lockup.svg (polygons: absolute M/L/Z, even-odd), and writes into
desktop/app/packaging/windows/assets/, one file per display scale (the wizard's client area at that scale, see
reflux.iss; between two scales Setup takes the nearest and fits it):

  hero-<width>.png   the welcome and finished pages: the lockup, and the mark on graphite lit from the top left
  page-<width>.png   the other pages: the lockup on the plain page

Everything the script paints on (the text's column and the row of buttons) is exactly the page's own colour, #0A0A0B.
Needs Pillow. The same inputs give the same pixels: supersampled 4x, box filter, an ordered dither and no randomness.
"""
import pathlib
import re

from PIL import Image, ImageChops, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parents[2]
BRAND = ROOT / "design" / "brand"
OUT = ROOT / "desktop" / "app" / "packaging" / "windows" / "assets"
INK, PAGE, LIGHT = (0xF5, 0xF5, 0xF6), (0x0A, 0x0A, 0x0B), (0x2C, 0x2C, 0x33)
SS = 4
# The page is laid out in 745 x 540 units (reflux.iss), and so is this.
UNITS = (745, 540)
WIDTHS = (745, 995, 1243, 1590, 2038)  # 100, 125, 150, 200 and 250 %
LOCKUP = (56, 46, 30)                  # left, top, height
MARK = (456, 118, 244)                 # left, top, side
BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


def rings(svg):
    text = svg.read_text(encoding="utf-8")
    view = [float(v) for v in re.search(r'viewBox="([^"]+)"', text).group(1).split()]
    out = []
    for ring in re.search(r' d="([^"]+)"', text).group(1).split("Z"):
        nums = [float(n) for n in re.findall(r"-?\d+(?:\.\d+)?", ring)]
        if len(nums) >= 6:
            out.append(list(zip(nums[0::2], nums[1::2])))
    return view, out


def mask(size, polygons, left, top, scale):
    """The even-odd fill of [polygons], at [scale] from ([left], [top]), as coverage."""
    big = Image.new("1", (size[0] * SS, size[1] * SS))
    for ring in polygons:
        one = Image.new("1", big.size)
        ImageDraw.Draw(one).polygon([((left + x * scale) * SS, (top + y * scale) * SS) for x, y in ring], fill=1)
        big = ImageChops.logical_xor(big, one)
    return big.convert("L").resize(size, Image.BOX)


def smooth(t):
    t = min(1.0, max(0.0, t))
    return t * t * (3 - 2 * t)


def ground(size, unit):
    """The page, with graphite light behind the mark, from above it and to its left; gone before the row of buttons."""
    image = Image.new("RGB", size, PAGE)
    pixels = image.load()
    for y in range(size[1]):
        for x in range(size[0]):
            away = (((x / unit - 540) / 330) ** 2 + ((y / unit - 110) / 320) ** 2) ** 0.5
            amount = 1 - smooth(away)
            if amount <= 0:
                continue
            threshold = (BAYER[y % 4][x % 4] + 0.5) / 16
            pixels[x, y] = tuple(int(p + (l - p) * amount + threshold) for p, l in zip(PAGE, LIGHT))
    return image


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    mark_view, mark = rings(BRAND / "reflux-mark.svg")
    lockup_view, lockup = rings(BRAND / "reflux-lockup.svg")
    for width in WIDTHS:
        unit = width / UNITS[0]
        size = (width, round(width * UNITS[1] / UNITS[0]))
        lock = mask(size, lockup, LOCKUP[0] * unit, LOCKUP[1] * unit, LOCKUP[2] * unit / lockup_view[3])
        page = Image.new("RGB", size, PAGE)
        page.paste(Image.new("RGB", size, INK), (0, 0), lock)
        page.save(OUT / ("page-%d.png" % width), optimize=True)
        hero = ground(size, unit)
        hero.paste(Image.new("RGB", size, INK), (0, 0), lock)
        hero.paste(Image.new("RGB", size, INK), (0, 0), mask(size, mark, MARK[0] * unit, MARK[1] * unit, MARK[2] * unit / mark_view[2]))
        hero.save(OUT / ("hero-%d.png" % width), optimize=True)
    for file in sorted(OUT.glob("*.png")):
        print("%8d  %s" % (file.stat().st_size, file.relative_to(ROOT).as_posix()))


if __name__ == "__main__":
    main()
