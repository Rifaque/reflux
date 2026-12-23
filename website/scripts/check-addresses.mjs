// Asks a site for every address the published one had before it (scripts/addresses-beta-3.json): each must answer, itself
// or by a redirect within the site, and each place on a page that was linked to must still be there. The privacy and terms
// addresses are the stores' and must be their own page or lead to one.
// node scripts/check-addresses.mjs [https://reflux.rsxdevelops.dev | http://127.0.0.1:4180]
// To make the list from the site that is up: node scripts/check-addresses.mjs --record <site>
import { readFileSync, writeFileSync } from 'node:fs'
import { join, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'

const LIST = join(dirname(fileURLToPath(import.meta.url)), 'addresses-beta-3.json')
const FILES = ['/robots.txt', '/sitemap.xml', '/site.webmanifest', '/og-image.png', '/favicon.svg', '/favicon-32.png', '/apple-touch-icon.png', '/icon-192.png', '/icon-512.png', '/mark.svg', '/lockup.svg']
const KEPT = ['/terms', '/beta'] // answered by the site before, though in no list of its own
// Places that are not on the new pages; their page answers, and opens at its top.
const GONE = [
  [/^\/#library$/, 'Home’s own “Look around” button was the only link to it'],
  [/^\/releases#\d/, 'the headings within one version; each version has a page of its own, and its place in the list is kept'],
  [/^\/releases#v-0\.9\.0-alpha\.2$/, 'the patch notes begin with Beta 1'],
]
const record = process.argv.includes('--record')
const site = (process.argv.slice(2).find((a) => a.startsWith('http')) ?? 'https://reflux.rsxdevelops.dev').replace(/\/$/, '')

/** Follows redirects by hand, so that one that leaves the site, or goes in a circle, is seen. */
async function ask(path) {
  let at = path
  for (let step = 0; step < 4; step++) {
    const answer = await fetch(site + at, { redirect: 'manual' })
    const next = answer.headers.get('location')
    if (!next || answer.status < 300 || answer.status > 399) return { status: answer.status, at, text: await answer.text() }
    const to = new URL(next, site + at)
    if (to.origin !== new URL(site).origin) return { status: answer.status, at: to.href, text: '' }
    at = to.pathname
  }
  return { status: 'too many redirects', at, text: '' }
}

if (record) {
  const map = await (await fetch(site + '/sitemap.xml')).text()
  const pages = [...map.matchAll(/<loc>([^<]+)<\/loc>/g)].map((m) => new URL(m[1]).pathname)
  const places = new Set()
  for (const page of pages) {
    const { text } = await ask(page)
    for (const [, href] of text.matchAll(/href="([^"]*#[^"]+)"/g)) {
      const to = new URL(href.replaceAll('&amp;', '&'), 'https://site.invalid' + page)
      if (to.origin === 'https://site.invalid') places.add(to.pathname + to.hash)
    }
  }
  const addresses = []
  for (const path of [...pages, ...KEPT, ...FILES]) if ((await ask(path)).status === 200) addresses.push(path)
  writeFileSync(LIST, JSON.stringify({ addresses, places: [...places].sort() }, null, 2) + '\n')
  console.log(`${addresses.length} addresses and ${places.size} places recorded`)
} else {
  const { addresses, places } = JSON.parse(readFileSync(LIST, 'utf8'))
  let failed = 0
  for (const path of addresses) {
    const got = await ask(path)
    if (got.status !== 200) { console.log('no answer', path, got.status, got.at); failed++ } else if (got.at !== path) console.log('moved', path, '->', got.at)
  }
  const asked = places.filter((p) => !GONE.some(([gone]) => gone.test(p)))
  for (const place of asked) {
    const [path, id] = place.split('#')
    const got = await ask(path)
    if (got.status !== 200 || !got.text.includes(`id="${id}"`)) { console.log('no such place', place, got.at); failed++ }
  }
  console.log(`${addresses.length} addresses and ${asked.length} places asked of ${site}, ${failed} failed; ${places.length - asked.length} places known to be gone`)
  process.exit(failed ? 1 : 0)
}
