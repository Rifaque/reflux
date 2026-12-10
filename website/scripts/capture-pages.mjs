// Full-page screenshots of chosen routes at chosen widths, for design reviews (docs/verification/rc-1-part-5-website/).
// It serves dist/ as Vercel does, or reads a deployed address, and writes <out>/<label>/<route>-<width>.png.
//   node scripts/capture-pages.mjs --out <dir> --label local --widths 1440,390 [--routes /,/download] [--base https://...] [--type png|jpeg]
// Motion is reduced so every element is in its finished state; nothing here ships or is checked.
import { createServer } from 'node:http'
import { readFileSync, existsSync, statSync, mkdirSync } from 'node:fs'
import { join, extname, dirname } from 'node:path'
import { fileURLToPath, pathToFileURL } from 'node:url'
import { chromium } from 'playwright'

const arg = (name, fallback) => { const i = process.argv.indexOf('--' + name); return i > 0 ? process.argv[i + 1] : fallback }
const site = join(dirname(fileURLToPath(import.meta.url)), '..')
const dist = join(site, 'dist')
const { routes } = await import(pathToFileURL(join(site, 'src', 'routes.js')).href)
const out = join(arg('out', join(site, 'test-results', 'capture')), arg('label', 'local'))
const widths = arg('widths', '1440,390').split(',').map(Number)
const wanted = arg('routes', routes.map((r) => r.path).join(',')).split(',')
const type = arg('type', 'png')
let base = arg('base', null)

const types = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.css': 'text/css', '.svg': 'image/svg+xml', '.png': 'image/png', '.webp': 'image/webp', '.woff2': 'font/woff2', '.txt': 'text/plain', '.xml': 'application/xml', '.webmanifest': 'application/manifest+json' }
let server
if (!base) {
  const config = JSON.parse(readFileSync(join(site, 'vercel.json'), 'utf8'))
  server = createServer((req, res) => {
    const path = decodeURIComponent(new URL(req.url, 'http://x').pathname)
    const candidates = path === '/' ? ['index.html'] : [path.slice(1), path.slice(1) + '.html']
    const found = candidates.map((c) => join(dist, c)).find((f) => f.startsWith(dist) && existsSync(f) && statSync(f).isFile())
    const file = found ?? join(dist, '404.html')
    const headers = { 'Content-Type': types[extname(file)] ?? 'application/octet-stream' }
    for (const rule of config.headers) if (!rule.missing && new RegExp('^' + rule.source.replace(/\(\.\*\)/g, '(.*)') + '$').test(path)) for (const h of rule.headers) headers[h.key] = h.value
    res.writeHead(found ? 200 : 404, headers)
    res.end(readFileSync(file))
  }).listen(0, '127.0.0.1')
  await new Promise((ready) => server.once('listening', ready))
  base = `http://127.0.0.1:${server.address().port}`
}

mkdirSync(out, { recursive: true })
const browser = await chromium.launch()
for (const width of widths) {
  const mobile = width < 600
  const context = await browser.newContext({ viewport: { width, height: mobile ? 844 : 900 }, hasTouch: mobile, isMobile: mobile, reducedMotion: 'reduce' })
  for (const path of wanted) {
    const page = await context.newPage()
    await page.goto(base + path, { waitUntil: 'networkidle' })
    // Lazy pictures load as they are scrolled to: walk the page once so the full-page capture shows them.
    await page.evaluate(async () => { for (let y = 0; y < document.body.scrollHeight; y += 600) { window.scrollTo(0, y); await new Promise((r) => setTimeout(r, 60)) } window.scrollTo(0, 0) })
    await page.waitForLoadState('networkidle')
    await page.waitForTimeout(400)
    const name = (path === '/' ? 'home' : path.slice(1).replace(/\//g, '_')) + `-${width}.${type === 'jpeg' ? 'jpg' : 'png'}`
    await page.screenshot({ path: join(out, name), fullPage: true, type, ...(type === 'jpeg' ? { quality: 72 } : {}) })
    await page.close()
  }
  await context.close()
}
await browser.close()
server?.close()
console.log('wrote', out)
