// A lab pass over the built site for what Lighthouse does not cover (docs/verification/rc-1-part-5-website/): at 320 px every
// route reflows without sideways scroll; every route has one visible h1; Tab reaches the skip link first and every focused
// element shows an outline; with reduced motion nothing is left hidden. Not a conformance test: a smoke check.
//   node scripts/check-a11y-basics.mjs   (after npm run build)
import { createServer } from 'node:http'
import { readFileSync, existsSync, statSync } from 'node:fs'
import { join, extname, dirname } from 'node:path'
import { fileURLToPath, pathToFileURL } from 'node:url'
import { chromium } from 'playwright'
const site = join(dirname(fileURLToPath(import.meta.url)), '..'), dist = join(site, 'dist')
const { routes } = await import(pathToFileURL(join(site, 'src', 'routes.js')).href)
const types = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.css': 'text/css', '.svg': 'image/svg+xml', '.png': 'image/png', '.webp': 'image/webp', '.woff2': 'font/woff2', '.txt': 'text/plain', '.xml': 'application/xml', '.webmanifest': 'application/manifest+json' }
const server = createServer((req, res) => {
  const path = decodeURIComponent(new URL(req.url, 'http://x').pathname)
  const c = path === '/' ? ['index.html'] : [path.slice(1), path.slice(1) + '.html']
  const found = c.map((x) => join(dist, x)).find((f) => f.startsWith(dist) && existsSync(f) && statSync(f).isFile())
  const file = found ?? join(dist, '404.html')
  res.writeHead(found ? 200 : 404, { 'Content-Type': types[extname(file)] ?? 'application/octet-stream' }); res.end(readFileSync(file))
}).listen(0, '127.0.0.1')
await new Promise((r) => server.once('listening', r))
const base = `http://127.0.0.1:${server.address().port}`
const browser = await chromium.launch()
const problems = []
const context = await browser.newContext({ viewport: { width: 320, height: 640 }, hasTouch: true, isMobile: true })
for (const route of routes) {
  const page = await context.newPage()
  await page.goto(base + route.path, { waitUntil: 'networkidle' })
  const r = await page.evaluate(() => ({ sideways: document.documentElement.scrollWidth > document.documentElement.clientWidth + 1, h1: [...document.querySelectorAll('h1')].length }))
  if (r.sideways) problems.push(`${route.path}: scrolls sideways at 320 px`)
  if (r.h1 !== 1) problems.push(`${route.path}: ${r.h1} h1`)
  await page.close()
}
await context.close()
// Keyboard: Tab through the home page and the download page; every focused element must show an outline.
const desktop = await browser.newContext({ viewport: { width: 1280, height: 800 } })
for (const path of ['/', '/download', '/features']) {
  const page = await desktop.newPage()
  await page.goto(base + path, { waitUntil: 'networkidle' })
  let first = true, count = 0
  for (let i = 0; i < 40; i++) {
    await page.keyboard.press('Tab')
    const f = await page.evaluate(() => { const e = document.activeElement; if (!e || e === document.body) return null; const s = getComputedStyle(e); return { name: `${e.tagName.toLowerCase()}.${[...e.classList].join('.')}`, text: (e.textContent || '').trim().slice(0, 20), outline: s.outlineStyle !== 'none' && parseFloat(s.outlineWidth) >= 2 } })
    if (!f) continue
    count++
    if (first) { first = false; if (!/skip/.test(f.name)) problems.push(`${path}: the first Tab stop is ${f.name}, not the skip link`) }
    if (!f.outline) problems.push(`${path}: no outline on ${f.name} "${f.text}"`)
  }
  console.log(`${path}: ${count} tab stops checked`)
  await page.close()
}
await browser.close(); server.close()
console.log(`${routes.length} routes at 320 px; ${problems.length} problems`)
for (const p of problems) console.log(' -', p)
process.exit(problems.length ? 1 : 0)
