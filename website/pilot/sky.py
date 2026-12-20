"""Writes sky.html and the pictures it uses, each at the sizes the page shows it (media/small/, AVIF).

    python sky.py [--pictures]

Wing It! is the featured film in all of them. They come from shots/ and explode/wing-it/, unchanged but for their size; browsers without AVIF get those files themselves.
"""
import re, sys
from pathlib import Path
from PIL import Image

here = Path(__file__).parent
small = here / 'media/small'
lockup = re.search(r'<a class="lockup".*?</a>', (here / 'index.html').read_text(encoding='utf8'), re.S)[0]
PHONE, WIDE = '(max-width: 700px)', '(min-width: 701px)'


def made(file, width, quality=62):
    """One picture at one width; its name, for a srcset."""
    source = here / file
    with Image.open(source) as image:
        width = min(width, image.width)
        out = small / f"{'-'.join(Path(file).with_suffix('').parts[-3 if 'wing-it/' in file else -2:]).removeprefix('explode-')}-{width}.avif"
        if '--pictures' in sys.argv or not out.exists():
            small.mkdir(exist_ok=True)
            flat = image.convert('RGBA' if 'A' in image.getbands() else 'RGB')
            flat.resize((width, round(image.height * width / image.width)), Image.LANCZOS).save(out, quality=quality, subsampling='4:4:4', speed=3)
    return f'{out.relative_to(here).as_posix()} {width}w'


def sources(file, widths, sizes, media=None, quality=62):
    m = f' media="{media}"' if media else ''
    return f'<source type="image/avif"{m} srcset="{", ".join(made(file, w, quality) for w in widths)}" sizes="{sizes}">'


def img(file, alt='', cls='', load='lazy'):
    with Image.open(here / file) as image:
        w, h = image.size
    c = f' class="{cls}"' if cls else ''
    return f'<img{c} src="{file}" alt="{alt}" width="{w}" height="{h}" {load}>'.replace(' lazy>', ' loading="lazy">')


def pic(file, widths, sizes, alt='', cls='', load='lazy', quality=62):
    return f'<picture>{sources(file, widths, sizes, None, quality)}{img(file, alt, cls, load)}</picture>'


# The first screen's window, twice: in the page, and at the start of the pinned scene, where it becomes the television.
def first_window(cls, alt, load):
    phone, wide = 'shots/first-phone.webp', 'shots/first-desktop.webp'
    return (f'<picture>{sources(phone, (640, 912), "78vw", PHONE)}<source media="{PHONE}" srcset="{phone}">'
            f'{sources(wide, (1440, 2160, 2880), "96vw")}{img(wide, alt, cls, load)}</picture>')


def tv(name, alt='', cls=None, load='lazy'):
    file = f'shots/{name.replace("tv-", "tv-wing-it-")}.webp'
    return f'<picture>{sources(file, (1280,), "600px", PHONE)}{sources(file, (1280, 1920), "80vw")}{img(file, alt, cls or name, load)}</picture>'


def desk(cls, file, widths=(4000,), sizes='10vw'):
    return pic(file, widths, sizes, cls=cls)


def part(form, name, cls='', more='', widths=(4000,), sizes='10vw'):
    return f'<div class="part {cls or name}">{pic(f"explode/wing-it/{form}/{name}.webp", widths, sizes)}{more}</div>'


D, P = 'explode/wing-it/desktop', 'explode/wing-it/phone'
big = (1224, 2448), '(min-width: 1101px) 56vw, 74vw'
film_d = pic(f'{D}/film.webp', *big, cls='raw')
film_p = pic(f'{P}/film.webp', (720,), '84vw', cls='raw')
slots = ''.join(f'<i class="slot s-{n}"></i>' for n in ('nav', 'art', 'title', 'act', 'head', 'c0', 'c1', 'c2'))
desktop = '\n        '.join([
    f'<div class="part plate">{slots}</div>',
    part('desktop', 'art', more=film_d, widths=big[0], sizes=big[1]), part('desktop', 'nav'), part('desktop', 'marks'),
    part('desktop', 'title', 'title sheet'), part('desktop', 'resume'), part('desktop', 'details'), part('desktop', 'rowhead', 'rowhead sheet'),
    *(part('desktop', f'card{i}', f'card sheet c{i}', pic(f'{D}/cap{i}.webp', (4000,), '10vw', cls='cap')) for i in range(4))])
phone = '\n        '.join([
    '<div class="part plate"></div>', part('phone', 'rest', widths=(720,)),
    part('phone', 'art', more=film_p, widths=(720,), sizes='84vw'), part('phone', 'profile'), part('phone', 'marks'),
    part('phone', 'title', 'title sheet', widths=(720,)), part('phone', 'resume'), part('phone', 'details'), part('phone', 'rowhead', 'rowhead sheet'),
    *(part('phone', f'card{i}', f'card sheet c{i}', pic(f'{P}/cap{i}.webp', (4000,), '10vw', cls='cap'), widths=(400,)) for i in range(2)), part('phone', 'bar')])

page = f"""<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="robots" content="noindex">
<title>Reflux: your media, played well</title>
<!-- sky.py writes this page: change that, not this. -->
<link rel="preload" href="fonts/manrope-latin-wght-normal.woff2" as="font" type="font/woff2" crossorigin>
<link rel="stylesheet" href="sky.css">
<script src="sky.js"></script>
</head>
<body>
<a class="skip" href="#end">Skip the demonstration</a>
<div class="sky" aria-hidden="true"><picture><source media="(max-aspect-ratio: 1/1)" type="image/avif" srcset="media/art/sky-tall.avif"><source media="(max-aspect-ratio: 1/1)" srcset="media/art/sky-tall.webp"><source type="image/avif" srcset="media/art/sky-wide.avif"><img src="media/art/sky-wide.webp" alt=""></picture></div>
<header class="bar">
  {lockup}
  <nav aria-label="Main"><a href="#apart">Features</a><a href="#sofa">Platforms</a><a href="#d">Docs</a><a class="get" href="#g">Get Reflux</a></nav>
</header>
<main>
<div class="story">
<section class="first" aria-labelledby="t">
  <div class="words">
    <h1 id="t">Your media, played&nbsp;well.</h1>
    <div class="say">
      <p>Reflux makes one library of the films and shows you already have, wherever you keep them, and plays the best copy for the screen you are at.</p>
      <p class="act"><a class="button" href="#g">Get Reflux</a><span>Free and open source</span></p>
      <p class="credit">On screen: <a href="credits.html">Wing It!</a>, a Blender open movie. Reflux comes with no films.</p>
    </div>
  </div>
  <div class="window">{first_window('', "Reflux's Home: Wing It!, ready to resume, above a row of films being watched", 'fetchpriority="high"')}</div>
</section>
<section class="sofa" aria-labelledby="s">
  <span class="mark" id="sofa"></span>
  <div class="stage">
    <div class="set">
      <div class="shade"></div>
      <div class="screen"><div class="cut"><div class="inner">
        <picture>{sources('shots/film-wing-it.webp', (1080,), '660px', PHONE, 55)}{sources('shots/film-wing-it.webp', (1280, 1920), '96vw', None, 55)}{img('shots/film-wing-it.webp', '', 'film')}</picture>
        <div class="desk" aria-hidden="true">
          {desk('veil', f'{D}/art.webp', big[0], '80vw')}
          <i class="floor"></i>{desk('below', 'shots/first-desktop.webp', (1440, 2160, 2880), '96vw')}
          {desk('d-nav', f'{D}/nav.webp')}{desk('d-title', f'{D}/title.webp')}{desk('d-marks', f'{D}/marks.webp')}{desk('d-resume', f'{D}/resume.webp')}{desk('d-details', f'{D}/details.webp')}
        </div>
        <div class="tv">
          {tv('tv-home', 'Reflux on a television: Wing It! fills the screen, the menu is a strip of icons, and a bright ring is round Resume')}
          {tv('tv-home', cls='piece p-words')}{tv('tv-home', cls='piece p-rail')}{tv('tv-home', cls='piece p-rows')}
          {tv('tv-row', 'Down on the remote: the ring is round Wing It! in Continue Watching, with Highly Rated Unwatched below')}
          {tv('tv-menu', 'Left on the remote: the strip of icons has opened into the menu, with the ring round Home')}
        </div>
        <div class="start">{first_window('', '', 'fetchpriority="high"')}</div>
      </div></div></div>
      <div class="bezel"></div>
    </div>
    <div class="talk">
      <h2 id="s">Made again for the&nbsp;sofa.</h2>
      <div>
        <p>The same library, laid out for a television: bigger words, a menu that folds away, and one bright ring that shows where the remote is.</p>
        <p class="remote" role="radiogroup" aria-label="On the remote"><span aria-hidden="true">On the remote</span><label><input type="radio" name="remote" id="r-home" checked>Home</label><label><input type="radio" name="remote" id="r-row"><b aria-hidden="true">&#9660;</b> Down</label><label><input type="radio" name="remote" id="r-menu"><b aria-hidden="true">&#9664;</b> Left</label></p>
      </div>
    </div>
  </div>
</section>
</div>
<section class="apart" aria-labelledby="a">
  <span class="mark" id="apart"></span>
  <div class="stage">
    <div class="talk"><h2 id="a">Nothing between you and the&nbsp;film.</h2>
    <p>This is Home, taken apart. Six kinds of thing, each with one job.</p></div>
    <div class="bench">
      <div class="object desktop" aria-hidden="true"><div class="cam">
        {desktop}
      </div></div>
      <div class="object phone" aria-hidden="true"><div class="cam">
        {phone}
      </div></div>
      <ol class="names">
        <li class="n-art"><b>Artwork</b> The film&rsquo;s own picture, with nothing written on it</li>
        <li class="n-nav"><b>Menu</b> The same few places, always</li>
        <li class="n-title"><b>Title and details</b> What it is, and how much is left</li>
        <li class="n-act"><b>Actions</b> Carry on, or look closer</li>
        <li class="n-head"><b>Row heading</b> Why these films are here</li>
        <li class="n-card"><b>Cards</b> One for each film, and how far you got</li>
      </ol>
    </div>
  </div>
</section>
</main>
<footer id="end" tabindex="-1">
  <p>The films on screen are Blender open movies, shown as a demonstration. Reflux does not include or distribute them. <a href="credits.html">Film credits</a></p>
</footer>
</body>
</html>
"""
(here / 'sky.html').write_text(page, encoding='utf8', newline='\n')
used = set(re.findall(r'media/small/[\w.-]+', page))
for file in sorted(small.glob('*')):
    if f'media/small/{file.name}' not in used:
        print('not used:', file.name)
print(len(used), 'pictures', sum((here / f).stat().st_size for f in used) // 1024, 'KB')
