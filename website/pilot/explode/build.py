"""Makes the exploded view's parts from captures of one real Home, drawn three times: over the film, over plain black and
over plain white (WebsitePilotCaptureTest; on a phone, the application itself).

    python build.py <desktop|phone> <captures folder> [film, by its name in media/art; wing-it]

A cover that lets T of the picture through and adds C of its own shows T*film + C. Over black that is C; white minus black
gives T. So text and marks get their true transparency, and the artwork is the film itself, which cannot hold a title or a
button. Ends by putting the parts back together and comparing that with the real capture.
"""
import sys
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

here, (form, folder, film_key) = Path(__file__).parent, (sys.argv[1:] + ['wing-it'])[:3]
load = lambda n: np.asarray(Image.open(Path(folder) / f'{n}.png').convert('RGB')).astype(float)
real, black, white = (load(f'home-{n}-{form}') for n in (film_key, 'black', 'white'))
out = here / form if film_key == 'charge' else here / film_key / form  # charge's parts are the first ones made
out.mkdir(parents=True, exist_ok=True)
# The hero's bounds, then each part: bounds in capture pixels, corner radius, and how it is cut.
SPEC = {
    'desktop': dict(hero=(432, 0, 2880, 1130), page=(1790, 2800), parts=dict(
        nav=(0, 0, 432, 1800, 0, 'solid'), title=(500, 585, 1620, 1000, 0, 'clear'), marks=(2270, 1025, 2800, 1100, 0, 'clear'),
        resume=(512, 1028, 766, 1108, 40, 'solid'), details=(790, 1028, 977, 1108, 40, 'solid'), rowhead=(500, 1195, 1000, 1275, 0, 'clear'),
        card0=(512, 1304, 1150, 1663, 24, 'solid'), card1=(1182, 1304, 1820, 1663, 24, 'solid'), card2=(1852, 1304, 2490, 1663, 24, 'solid'), card3=(2522, 1304, 2880, 1663, 24, 'solid'), cap3=(2522, 1670, 2880, 1765, 0, 'clear'),
        cap0=(512, 1670, 1150, 1765, 0, 'clear'), cap1=(1182, 1670, 1820, 1765, 0, 'clear'), cap2=(1852, 1670, 2490, 1765, 0, 'clear'))),
    'phone': dict(hero=(0, 0, 1080, 1320), page=(1390, 500), parts=dict(
        title=(30, 590, 1070, 1005, 0, 'clear'), marks=(50, 1075, 270, 1135, 0, 'clear'), profile=(922, 95, 1038, 211, 58, 'solid'),
        resume=(42, 1183, 397, 1309, 63, 'solid'), details=(429, 1183, 690, 1309, 63, 'solid'), rowhead=(30, 1410, 700, 1490, 0, 'clear'),
        card0=(42, 1541, 541, 1821, 34, 'solid'), card1=(567, 1541, 1066, 1821, 34, 'solid'),
        cap0=(42, 1840, 541, 1925, 0, 'clear'), cap1=(567, 1840, 1066, 1925, 0, 'clear'), rest=(0, 2060, 1080, 2400, 0, 'solid'), bar=(172, 2164, 908, 2311, 73, 'solid'))),
}[form]
page = real[SPEC['page']]
x0, y0, x1, y1 = SPEC['hero']
h, w = y1 - y0, x1 - x0


def mask(size, r):
    m = Image.new('L', (size[0] * 4, size[1] * 4), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, size[0] * 4 - 1, size[1] * 4 - 1), r * 4, fill=255)
    return np.asarray(m.resize(size, Image.LANCZOS)).astype(float) / 255


def save(name, rgb, alpha=None):
    im = Image.fromarray(np.clip(rgb, 0, 255).round().astype('uint8'))
    if alpha is not None:
        im.putalpha(Image.fromarray((np.clip(alpha, 0, 1) * 255).round().astype('uint8')))
    im.save(out / f'{name}.webp', quality=90, alpha_quality=100, method=6)


def smooth(field, known):
    """The veil is a soft gradient: under the text it is what surrounds the text, blurred in."""
    def blur(a):
        im = Image.fromarray(a.astype('float32')).resize((w // 8, h // 8), Image.BOX)
        k = np.exp(-np.arange(-24, 25) ** 2 / 100); k /= k.sum(); v = np.asarray(im)
        for axis in (0, 1):
            v = np.apply_along_axis(lambda line: np.convolve(np.pad(line, 24, mode='edge'), k, 'valid'), axis, v)
        return np.asarray(Image.fromarray(v.astype('float32')).resize((w, h), Image.BICUBIC))
    return np.where(known, field, blur(field * known) / np.maximum(blur(known.astype(float)), 1e-3))


H = np.s_[y0:y1, x0:x1]
through, own = (white - black)[H].mean(2) / 255, black[H]
known = np.asarray(Image.fromarray(((own.max(2) > page.max() + 6) * 255).astype('uint8')).filter(ImageFilter.MaxFilter(15))) == 0
for name, (a, b, c, d, r, kind) in SPEC['parts'].items():  # a button's own plate hides the veil too
    if b < y1 and kind == 'solid':
        known[max(b - y0 - 6, 0):d - y0 + 6, max(a - x0 - 6, 0):max(c - x0 + 6, 0)] = False
T, C = smooth(through, known), np.stack([smooth(own[..., i], known) for i in range(3)], 2)

# The film, scaled to cover the hero as the application does; where it sits is found, not assumed.
source = Image.open(here.parent / f'media/art/backdrop-{film_key}.jpg').convert('RGB')
scale = max(w / source.width, h / source.height)
film = np.asarray(source.resize((round(source.width * scale), round(source.height * scale)), Image.LANCZOS)).astype(float)
seen, weight, best = (real[H] - own)[::6, ::6], (through * known)[::6, ::6, None], None
for oy in range(film.shape[0] - h + 1):
    for ox in range(0, film.shape[1] - w + 1):
        e = np.abs(film[oy:oy + h:6, ox:ox + w:6] * weight - seen * known[::6, ::6, None]).mean()
        if best is None or e < best[0]:
            best = (e, oy, ox)
print(f'film found at {best[2]}, {best[1]}; mean difference {best[0]:.2f} of 255')
film = film[best[1]:best[1] + h, best[2]:best[2] + w]
veiled = film * T[..., None] + C
save('film', film)
save('art', veiled)

rebuilt = np.empty_like(real); rebuilt[:] = page; rebuilt[H] = veiled
for name, (a, b, c, d, r, kind) in SPEC['parts'].items():
    R = np.s_[b:d, a:c]
    if kind == 'solid':
        alpha, rgb = mask((c - a, d - b), r), real[R].copy()
        if name == 'card3':  # cut by the window's edge, so round on the left only
            alpha = mask((c - a + r, d - b), r)[:, :c - a]
        if name == 'rest':  # the row behind the bar, without the bar
            p, q, s, t, k, _ = SPEC['parts']['bar']
            alpha[q - b:t - b, p - a:s - a] = 1 - mask((s - p, t - q), k)
    else:
        if b < y1:
            alpha = 1 - ((white - black)[R].mean(2) / 255) / np.maximum(T[b - y0:d - y0, a - x0:c - x0], .02)
            base = C[b - y0:d - y0, a - x0:c - x0]
        else:
            alpha = np.clip((black[R] - page).max(2) / (255 - page.max()), 0, 1); base = np.broadcast_to(page, black[R].shape)
            # Grey text on the plain page: take the brightest ink near by as its colour.
            ink = np.asarray(Image.fromarray(black[R].max(2).astype('uint8')).filter(ImageFilter.MaxFilter(21))).astype(float)
            alpha = np.clip((black[R].max(2) - page.max()) / np.maximum(ink - page.max(), 30), 0, 1)
        alpha = np.where(alpha < .06, 0, np.clip(alpha, 0, 1))
        rgb = np.where(alpha[..., None] > 0, (black[R] - base * (1 - alpha[..., None])) / np.maximum(alpha[..., None], .06), 255)
    save(name, rgb, None if kind == 'solid' and not r and name != 'rest' else alpha)
    rebuilt[R] = rgb.clip(0, 255) * alpha[..., None] + rebuilt[R] * (1 - alpha[..., None])
off = np.abs(rebuilt - real).max(2)
cover = np.ones(off.shape, bool)
if form == 'phone':
    cover[:80, :] = False  # the system's status bar
print(f'closed view against the real screen: {(off[cover] > 12).mean():.2%} of pixels clearly different, mean {off[cover].mean():.2f} of 255')
Image.fromarray(np.where(cover, np.clip(off * 4, 0, 255), 0).astype('uint8')).save(Path(folder) / f'diff-{form}.png')
Image.fromarray(rebuilt.clip(0, 255).astype('uint8')).save(Path(folder) / f'rebuilt-{form}.png')
print(sum(f.stat().st_size for f in out.glob('*.webp')) // 1024, 'KB')
