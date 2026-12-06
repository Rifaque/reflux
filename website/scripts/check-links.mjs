// Checks every link on the built pages (docs/release/WEBSITE.md, "Checks"): internal links must reach a page or a file of
// the site (and an #anchor an element on it), external links must be HTTPS and answer. Run after npm run build:
// node scripts/check-links.mjs [--offline]
import { readFileSync, existsSync, readdirSync } from 'node:fs'
import { join, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'
import { checkAll, described } from './link-check.mjs'

const dist = join(dirname(fileURLToPath(import.meta.url)), '..', 'dist')
const pages = []
const walk = (d, base = '') => readdirSync(d, { withFileTypes: true }).forEach((e) => e.isDirectory() ? walk(join(d, e.name), base + '/' + e.name) : e.name.endsWith('.html') && pages.push([base + '/' + e.name, join(d, e.name)]))
walk(dist)
const route = (file) => file === '/index.html' ? '/' : file.replace(/\.html$/, '')
const html = Object.fromEntries(pages.map(([f, p]) => [route(f), readFileSync(p, 'utf8')]))
const exists = (path) => path in html || (existsSync(join(dist, path)) && !path.endsWith('/'))
let failed = 0
const external = new Set()
for (const [page, s] of Object.entries(html)) {
  for (const [, href] of s.matchAll(/(?:href|src)="([^"]+)"/g)) {
    if (/^https?:/.test(href)) { if (!href.startsWith('https://')) { console.log(page, 'not https', href); failed++ } else if (!href.startsWith('https://reflux.rsxdevelops.dev')) external.add(href); continue }
    if (!href.startsWith('/') && !href.startsWith('#')) continue
    const [path, anchor] = href.split('#')
    const target = path || page
    if (!exists(target)) { console.log(page, 'broken', href); failed++; continue }
    if (anchor && html[target] && !html[target].includes(`id="${anchor}"`)) { console.log(page, 'no anchor', href); failed++ }
  }
}
// How a link is asked, and what is asked again: link-check.mjs.
// Hosts not asked from CI, each by the owner's decision, with the reason (B-098). Only these exact hosts; every other external
// link is checked as above. gnu.org: GitHub-hosted runners cannot connect to it (ETIMEDOUT on every attempt, on fresh runners
// too, 2026-11-25) while it answers 200 from the owner's machine; the site serves the GPL's full text itself at /license.
// trakt.tv (decided 2026-12-06): it answers 403 to automated requests, from GitHub-hosted runners and from the development
// machine alike, while the pages are up for a person in a browser; the Legal page names it as the metadata service.
const NOT_ASKED = new Map([['gnu.org', 'unreachable from GitHub-hosted runners (B-098)'], ['www.gnu.org', 'unreachable from GitHub-hosted runners (B-098)'], ['trakt.tv', 'refuses automated requests (403), 2026-12-06']])
let notAsked = 0
if (!process.argv.includes('--offline')) {
  const asked = [...external].filter((link) => {
    const reason = URL.canParse(link) && NOT_ASKED.get(new URL(link).hostname)
    if (reason) { console.log('not asked', link, '-', reason); notAsked++ }
    return !reason
  })
  for (const result of await checkAll(asked)) if (!result.good) { console.log(described(result)); failed++ }
}
console.log(`${Object.keys(html).length} pages, ${external.size - notAsked} external links checked, ${notAsked} not asked (listed above), ${failed} broken`)
process.exit(failed ? 1 : 0)
