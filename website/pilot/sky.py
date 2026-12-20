"""Writes sky.html, the sky direction, from index.html: the same page and screens with sky.css over pilot.css.

    python sky.py
"""
from pathlib import Path

here = Path(__file__).parent
page = (here / 'index.html').read_text(encoding='utf8')
for old, new in (
    ('data-film="charge">\n<head>', 'data-film="wing-it">\n<head>'),
    ('<link rel="stylesheet" href="pilot.css">', '<link rel="stylesheet" href="pilot.css">\n<link rel="stylesheet" href="sky.css">'),
    ('srcset="shots/home-charge-phone.webp" data-film="charge"', 'srcset="shots/home-wing-it-phone.webp"'),
    ('<img src="shots/home-charge-desktop.webp" alt="Reflux\'s Home: Charge, ready', '<img src="shots/home-wing-it-desktop.webp" alt="Reflux\'s Home: Wing It!, ready'),
    ('<a href="credits.html">Charge</a>, a Blender', '<a href="credits.html">Wing It!</a>, a Blender'),
    ('    <div class="glow" aria-hidden="true"></div>\n', ''.join(f'    <img class="cloud {side}" src="media/art/cloud.webp" alt="" loading="lazy" width="1300" height="367">\n' for side in ('left', 'right'))),
):
    assert page.count(old) == 1, old
    page = page.replace(old, new)
(here / 'sky.html').write_text(page, encoding='utf8', newline='\n')
