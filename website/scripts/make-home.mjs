// Home is the accepted showcase, pilot/sky.html (written by pilot/sky.py from media/manifest.json's pictures and the
// captures in shots/ and explode/). This makes the site's copy of it: the markup, with the site's own addresses, in
// src/generated/home.html, and only the pictures it names in public/home/. Both are built, never committed or edited.
// Change pilot/sky.py for the words and structure, src/home.css for the look and public/sky.js for the movement.
import { copyFileSync, mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'
import { noteStatus, shortName } from '../src/patchNotes.js'

const site = join(dirname(fileURLToPath(import.meta.url)), '..')
const pilot = join(site, 'pilot')
const out = join(site, 'public', 'home')
const page = readFileSync(join(pilot, 'sky.html'), 'utf8')

const cut = (from, to) => {
  const a = page.indexOf(from)
  const b = page.indexOf(to, a)
  if (a < 0 || b < 0) throw new Error(`pilot/sky.html has no ${from} … ${to}`)
  return page.slice(a, b + to.length)
}

let markup = [
  cut('<a class="skip"', '</a>'),
  cut('<div class="sky"', '</div>'),
  cut('<main>', '</main>').replace(/^<main>/, '<div>').replace(/<\/main>$/, '</div>'),
  cut('<footer id="end"', '</footer>').replace(/^<footer/, '<div class="demo"').replace(/<\/footer>$/, '</div>'),
].join('\n')

const replace = (from, to) => {
  if (!markup.includes(from)) throw new Error(`pilot/sky.html no longer has ${from}`)
  markup = markup.replaceAll(from, to)
}
replace('href="#g"', 'href="/download"')
replace('href="credits.html"', 'href="/credits"')
replace('class="mark"', 'class="anchor"')
// The site draws a navy frame on .stage (src/show/show.css); Home's scenes fill the window, and it would cover the sky.
replace('class="stage"', 'class="sky-scene"')

// The announcement by the headline: the current release, from the publication records, and what changed in it.
const read = (name) => JSON.parse(readFileSync(join(site, 'src', 'generated', name), 'utf8'))
const { latest, published } = read('release.json')
const note = read('patch-notes.json').find((n) => noteStatus(n.version, published) === 'current')
const actions = latest
  ? `<a class="button" href="/download">Download ${shortName(latest.version)}</a><a class="whats-new" href="${note ? `/patch-notes/${note.slug}` : '/patch-notes'}">What’s new in ${shortName(latest.version)}</a>`
  : '<a class="button" href="/download">Get Reflux</a>'
replace('<p class="act"><a class="button" href="/download">Get Reflux</a><span>Free and open source</span></p>', `<p class="act">${actions}</p>\n      <p class="free">Free and open source</p>`)

rmSync(out, { recursive: true, force: true })
mkdirSync(out, { recursive: true })
const copied = new Set()
markup = markup.replace(/(?:media|shots|explode)\/[\w./-]+\.(?:avif|webp)/g, (path) => {
  const name = path.replace(/^media\/(?:small|art)\//, '').replace(/^explode\//, '').replaceAll('/', '-')
  if (!copied.has(name)) copyFileSync(join(pilot, path), join(out, name))
  copied.add(name)
  return `/home/${name}`
})

mkdirSync(join(site, 'src', 'generated'), { recursive: true })
writeFileSync(join(site, 'src', 'generated', 'home.html'), markup + '\n')
console.log(`home: ${copied.size} pictures`)
