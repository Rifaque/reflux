// Walks the built site with the keyboard alone, at every width, with script and without it (docs/release/WEBSITE.md,
// "Responsive"; AC-WEB-02-1): from the home page, Tab reaches every link of the bar, opening the menu with Enter where the
// bar is folded; each bar link opens with Enter; and going on by Tab from there reaches every page of the site. What has
// focus must be on the screen. Nothing here clicks or moves a pointer. Run after npm run build:
//   node scripts/check-keyboard.mjs [--sizes=phone,tablet]
import { spawn } from 'node:child_process'
import { dirname, join } from 'node:path'
import { fileURLToPath, pathToFileURL } from 'node:url'
import { chromium } from 'playwright'

const site = join(dirname(fileURLToPath(import.meta.url)), '..')
const { routes } = await import(pathToFileURL(join(site, 'src', 'routes.js')).href)
const pages = routes.map((r) => r.path)
const SIZES = [['large-display', 2560, 1440], ['desktop', 1440, 900], ['laptop', 1280, 720], ['tablet-landscape', 1180, 820], ['tablet', 820, 1180], ['phone-landscape', 844, 390], ['phone', 390, 844]]
const named = process.argv.find((a) => a.startsWith('--sizes='))?.slice(8).split(',')
const sizes = SIZES.filter(([name]) => !named || named.includes(name))
if (sizes.length === 0) { console.error('no such size'); process.exit(2) }

const port = 4300 + Math.floor(Math.random() * 500)
const server = spawn(process.execPath, [join(site, 'scripts', 'serve.mjs'), String(port)], { stdio: ['ignore', 'pipe', 'inherit'] })
await new Promise((ready) => server.stdout.once('data', ready))
const base = `http://127.0.0.1:${port}`

/** What has focus: its page of the site if it is a link to one, whether it is in the bar, and whether it can be seen. */
const focused = (page) => page.evaluate(() => {
  const e = document.activeElement
  if (!e || e === document.body) return null
  const r = e.getBoundingClientRect()
  const url = e.tagName === 'A' ? new URL(e.href) : null
  return {
    tag: e.tagName, name: (e.textContent || e.getAttribute('aria-label') || '').trim().slice(0, 30), bar: !!e.closest('header'),
    path: url && url.origin === location.origin ? url.pathname : null, folded: e.tagName === 'SUMMARY' && !e.parentElement.open,
    seen: r.width > 0 && r.height > 0 && r.bottom > 0 && r.top < innerHeight && r.right > 0 && r.left < innerWidth,
  }
})

/** Every Tab stop of a page from its top, folded menus of the bar opened with Enter as they are met. */
async function stops(page, onlyBar) {
  const found = []
  for (let i = 0; i < 400; i++) {
    await page.keyboard.press('Tab')
    const at = await focused(page)
    if (!at) break
    if (onlyBar && !at.bar && found.some((f) => f.bar)) break
    if (at.folded && at.bar) await page.keyboard.press('Enter')
    found.push(at)
  }
  return found
}

const browser = await chromium.launch()
const problems = []
async function walk([size, width, height], script) {
  const where = `${size}, ${script ? 'with' : 'without'} script`
  const context = await browser.newContext({ viewport: { width, height }, javaScriptEnabled: script, reducedMotion: 'reduce' })
  const page = await context.newPage()
  await page.goto(base + '/', { waitUntil: 'load' })
  const bar = await stops(page, true)
  for (const s of bar) if (!s.seen && s.tag !== 'A') problems.push(`${where}: "${s.name}" in the bar has focus and is not on the screen`)
  const inBar = [...new Set(bar.filter((s) => s.bar && s.path).map((s) => s.path))]
  const drawn = await page.evaluate(() => [...document.querySelectorAll('header a[href]')].filter((a) => a.checkVisibility()).map((a) => new URL(a.href)).filter((u) => u.origin === location.origin).map((u) => u.pathname))
  for (const path of new Set(drawn)) if (!inBar.includes(path)) problems.push(`${where}: Tab does not reach ${path} in the bar`)

  // Each page of the bar opens with Enter on its link.
  for (const path of inBar.filter((p) => p !== '/')) {
    await page.goto(base + '/', { waitUntil: 'load' })
    for (let i = 0; i < 60; i++) {
      await page.keyboard.press('Tab')
      const at = await focused(page)
      if (at?.folded && at.bar) await page.keyboard.press('Enter')
      if (at?.bar && at.path === path) { if (!at.seen) problems.push(`${where}: the link to ${path} has focus and is not on the screen`); await page.keyboard.press('Enter'); break }
    }
    await page.waitForURL(base + path, { timeout: 5000 }).catch(() => problems.push(`${where}: Enter on the link to ${path} does not open it`))
  }

  // On from there, by Tab, until every page of the site has been met.
  const met = new Set(['/', ...inBar]), queue = [...inBar, '/']
  while (queue.length > 0 && pages.some((p) => !met.has(p))) {
    await page.goto(base + queue.shift(), { waitUntil: 'load' })
    for (const s of await stops(page, false)) if (s.path && pages.includes(s.path) && !met.has(s.path)) { met.add(s.path); queue.push(s.path) }
  }
  for (const path of pages) if (!met.has(path)) problems.push(`${where}: ${path} is not reached by keyboard`)
  console.log(`${where}: ${inBar.length} pages in the bar, ${pages.filter((p) => met.has(p)).length} of ${pages.length} pages reached`)
  await context.close()
}
for (const size of sizes) await Promise.all([walk(size, true), walk(size, false)])
await browser.close()
server.kill()
if (problems.length > 0) { console.error(problems.map((p) => `✗ ${p}`).join('\n')); process.exit(1) }
console.log('Every page is reached by keyboard at every width, with script and without it.')
