"""Writes credits.html from manifest.json, so that what the page says is what the manifest records.

    python credits.py
"""
import json, re
from html import escape
from pathlib import Path

here = Path(__file__).parent
m = json.loads((here / 'manifest.json').read_text(encoding='utf8'))
lockup = re.search(r'<a class="lockup".*?</a>', (here.parent / 'index.html').read_text(encoding='utf8'), re.S)[0].replace('href="/"', 'href="index.html"')
link = lambda url, text: f'<a href="{escape(url)}">{escape(text)}</a>'
licence = lambda name: link(m['terms']['licences'][name], name.replace('CC BY', 'Creative Commons Attribution'))
used, films = set(), []
for film in m['films']:
    rows = []
    for art in (a for a in m['art'] if m['sources'][a['source']]['film'] == film['key']):
        used.add(art['file'])
        s = m['sources'][art['source']]
        at = f", at {int(art['at'] // 60)}:{int(art['at'] % 60):02}" if 'at' in art else ''
        left_out = f" {escape(art['excluded'])}." if 'excluded' in art else ''
        rows.append(f'''<li><img src="media/art/{art['file']}" alt="" loading="lazy"><div>
<p><b>{escape(s['title'])}</b>{at}</p>
<p>By {escape(s['creator'])}. Rights: {escape(s['rightsHolder'])}. {licence(s['licence'])}.</p>
<p>{link(s['page'], 'Source')}. {escape(art['changes'])} by Reflux.{left_out}</p></div></li>''')
    films.append(f'''<section><h2>{link(film['page'], film['title'])} <small>{film['year']}</small></h2>
<p class="line">{escape(film['attribution'])}</p>
<ul>{''.join(rows)}</ul></section>''')
missing = {a['file'] for a in m['art']} - used
assert not missing, missing
(here.parent / 'credits.html').write_text(f'''<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="robots" content="noindex">
<title>Reflux: film credits</title>
<link rel="stylesheet" href="pilot.css">
</head>
<body class="plain">
<!-- Written by media/credits.py from media/manifest.json. Change those, not this. -->
<header class="bar">{lockup}<nav aria-label="Main"><a class="get" href="index.html">Back</a></nav></header>
<main class="credits">
<h1>The films on screen</h1>
<p class="lead">Reflux plays the films and shows you already have. It does not include, sell or distribute any. The ones on this site are open movies from the Blender Foundation and the people named below, shown to demonstrate the application.</p>
<p>They are free to use, with credit, under Creative Commons licences. Reflux cropped, scaled or cut out each picture. Inside the application's screens, Reflux also shades them and sets its own text over them, as it does with any film. None of these people or organisations endorses Reflux. The films' logos are not used; titles are Reflux's own text.</p>
{''.join(films)}
</main>
</body>
</html>
''', encoding='utf8', newline='\n')
print(len(used), 'pictures credited')
