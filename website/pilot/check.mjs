// Checks sky.html as it would be served: the site's own security headers, compressed text, an empty cache.
//   node check.mjs weight|contrast|keys|motion [width ...]      PLAYWRIGHT=<a package.json beside a Playwright install>
// weight    five cold loads on a phone (390 x 844, 3 pixels a point) over Lighthouse's slow 4G (1.6 Mbit/s, 150 ms, processor
//           slowed four times), nothing scrolled: bytes received until the network has been quiet for 2 s, largest picture,
//           layout shift; then the bytes after scrolling to the end. One more on a 1440 x 900 desktop.
// contrast  stops every sixth of a window down the page; at each, every line of the page's own text that is in view is
//           measured against what is really behind it (the worst hundredth), and must not lie under anything.
// keys      Tab from the top: every stop in view, unhidden, with an outline; the remote answers to the arrow keys.
// motion    the scroll, down and up in 8 s: the share of frames over 20 ms, and which graphics processor drew them. At a
//           phone's width the processor is slowed four times. It stands in for no real phone.
import { createRequire } from 'node:module'
import { createServer } from 'node:http'
import { readFileSync } from 'node:fs'
import { gzipSync } from 'node:zlib'
import { join, extname, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'

const here = dirname(fileURLToPath(import.meta.url))
const { chromium } = createRequire(process.env.PLAYWRIGHT ?? join(here, '../package.json'))('playwright')
const headers = Object.fromEntries(JSON.parse(readFileSync(join(here, '../vercel.json'))).headers[0].headers.map((h) => [h.key, h.value.replace('; upgrade-insecure-requests', '')]))
delete headers['Strict-Transport-Security']
const types = { '.html': 'text/html; charset=utf-8', '.css': 'text/css', '.js': 'text/javascript', '.webp': 'image/webp', '.avif': 'image/avif', '.jpg': 'image/jpeg', '.woff2': 'font/woff2' }
const server = createServer((req, res) => {
  const path = new URL(req.url, 'http://x').pathname, type = types[extname(path)]
  try {
    let body = readFileSync(join(here, path)); const h = { ...headers, 'Content-Type': type }
    if (/^text/.test(type)) { body = gzipSync(body); h['Content-Encoding'] = 'gzip' }
    res.writeHead(200, { ...h, 'Content-Length': body.length }); res.end(body)
  } catch { res.writeHead(404).end() }
}).listen(0, '127.0.0.1')
await new Promise((r) => server.on('listening', r))
const page = `http://127.0.0.1:${server.address().port}/sky.html`
const [what, ...only] = process.argv.slice(2)
const browser = await chromium.launch(what === 'motion' ? { channel: 'chromium', headless: !process.env.WINDOW, args: ['--enable-gpu', '--use-angle=d3d11', '--ignore-gpu-blocklist'] } : {})
const sizes = [[390, 844], [320, 640], [844, 390], [768, 1024], [1024, 768], [1180, 700], [1440, 900], [1920, 1080]].filter(([w]) => !only.length || only.includes(String(w)))
const each = (list, n, job) => { const left = [...list]; return Promise.all(Array.from({ length: n }, async () => { while (left.length) await job(left.shift()) })) }
let bad = 0

if (what === 'weight') {
  const load = async (w, h, scale, slow) => {
    const context = await browser.newContext({ viewport: { width: w, height: h }, deviceScaleFactor: scale }), p = await context.newPage(), net = await context.newCDPSession(p)
    let bytes = 0; const files = new Map(), names = new Map()
    await net.send('Network.enable'); await net.send('Network.setCacheDisabled', { cacheDisabled: false })
    if (slow) { await net.send('Network.emulateNetworkConditions', { offline: false, latency: 150, downloadThroughput: 1.6e6 / 8, uploadThroughput: 750e3 / 8 }); await net.send('Emulation.setCPUThrottlingRate', { rate: 4 }) }
    net.on('Network.requestWillBeSent', (e) => names.set(e.requestId, e.request.url.split('/').pop()))
    net.on('Network.loadingFinished', (e) => { bytes += e.encodedDataLength; files.set(names.get(e.requestId), Math.round(e.encodedDataLength / 1024)) })
    await p.addInitScript(() => { window.lcp = 0; window.cls = 0; new PerformanceObserver((l) => { for (const e of l.getEntries()) window.lcp = e.startTime }).observe({ type: 'largest-contentful-paint', buffered: true }); new PerformanceObserver((l) => { for (const e of l.getEntries()) if (!e.hadRecentInput) window.cls += e.value }).observe({ type: 'layout-shift', buffered: true }) })
    await p.goto(page, { waitUntil: 'load' })
    let seen = -1; while (seen !== bytes) { seen = bytes; await p.waitForTimeout(2000) }
    const first = bytes / 1024, got = [...files], vitals = await p.evaluate(() => [window.lcp, window.cls])
    if (slow) { await net.send('Network.emulateNetworkConditions', { offline: false, latency: 0, downloadThroughput: -1, uploadThroughput: -1 }); await net.send('Emulation.setCPUThrottlingRate', { rate: 1 }) }
    await p.evaluate(async () => { for (let y = 0; y < document.documentElement.scrollHeight; y += 300) { scrollTo(0, y); await new Promise((r) => setTimeout(r, 50)) } }); await p.waitForTimeout(1500)
    const shift = await p.evaluate(() => window.cls); await context.close()
    return { first, all: bytes / 1024, lcp: vitals[0], cls: shift, got }
  }
  const runs = []; for (let i = 0; i < 5; i++) runs.push(await load(390, 844, 3, true))
  const middle = (k) => runs.map((r) => r[k]).sort((a, b) => a - b)[2]
  console.log('phone, each run:', runs.map((r) => `${r.first.toFixed(0)} KB, ${(r.lcp / 1000).toFixed(2)} s`).join(' | '))
  console.log(`phone, median of 5: first load ${middle('first').toFixed(0)} KB (limit 450), largest picture ${(middle('lcp') / 1000).toFixed(2)} s (limit 2.5), shift ${middle('cls').toFixed(3)} (limit 0.05), whole page ${middle('all').toFixed(0)} KB`)
  console.log('phone, first load:', runs[0].got.map(([n, k]) => `${n} ${k}`).join(', '))
  const desk = await load(1440, 900, 1, false); console.log(`desktop: first load ${desk.first.toFixed(0)} KB, whole page ${desk.all.toFixed(0)} KB, shift ${desk.cls.toFixed(3)}`)
  if (middle('first') > 450 || middle('lcp') > 2500 || middle('cls') > 0.05) bad++
}

if (what === 'contrast') await each(sizes, 3, async ([w, h]) => {
  const p = await (await browser.newContext({ viewport: { width: w, height: h }, bypassCSP: true })).newPage(), errors = []; p.on('console', (m) => errors.push(m.text())); p.on('pageerror', (e) => errors.push(e.message))
  await p.goto(page, { waitUntil: 'networkidle' })
  const end = await p.evaluate(() => document.documentElement.scrollHeight - innerHeight), wide = await p.evaluate(() => document.documentElement.scrollWidth - innerWidth)
  const low = [], under = []; let lines = 0, stops = 0
  for (let y = 0; y <= end; y += h / 6) {
    await p.evaluate((y) => { document.getElementById('hide')?.remove(); scrollTo(0, y) }, y); await p.waitForTimeout(620); stops++ // past every timed change
    const found = await p.evaluate(() => {
      const out = []
      for (const e of document.querySelectorAll('h1,h2,p,li,b,label,nav a,p a,.act span,.remote span')) {
        if (!e.checkVisibility({ opacityProperty: true }) || ![...e.childNodes].some((n) => n.nodeType === 3 && n.data.trim())) continue
        const range = document.createRange(), style = getComputedStyle(e)
        for (const n of e.childNodes) if (n.nodeType === 3 && n.data.trim()) { range.selectNodeContents(n); for (const r of range.getClientRects()) {
          const x0 = Math.max(0, r.left), x1 = Math.min(innerWidth, r.right), y0 = Math.max(0, r.top), y1 = Math.min(innerHeight, r.bottom)
          if (x1 - x0 < 4 || y1 - y0 < 6) continue
          out.push({ text: n.data.trim().slice(0, 34), x: x0, y: y0, w: x1 - x0, h: y1 - y0, colour: style.color.match(/[\d.]+/g).slice(0, 3).map(Number), big: parseFloat(style.fontSize) >= 24 || (parseFloat(style.fontSize) >= 18.66 && style.fontWeight >= 700) })
        } }
      }
      const s = document.createElement('style'); s.id = 'hide'; s.textContent = '*{color:transparent!important;text-decoration-color:transparent!important;transition:none!important}.names li::before{visibility:hidden}'
      // What lies over a line: every element may be hit for a moment, whatever it says about the pointer.
      const t = document.createElement('style'); t.textContent = '*{pointer-events:auto!important}.sky,.mark{pointer-events:none!important}'; document.head.append(t)
      for (const o of out) o.over = [0.1, 0.5, 0.9].map((k) => document.elementFromPoint(o.x + o.w * k, o.y + o.h / 2)).filter((hit) => hit && (hit.tagName === 'IMG' || hit.closest('.part,.set'))).length
      t.remove(); document.head.append(s); return out
    })
    const shot = (await p.screenshot()).toString('base64')
    const ratios = await p.evaluate(async ({ shot, found }) => {
      const i = new Image(); i.src = 'data:image/png;base64,' + shot; await i.decode(); const c = document.createElement('canvas'); c.width = i.width; c.height = i.height; const g = c.getContext('2d', { willReadFrequently: true }); g.drawImage(i, 0, 0)
      const L = (c) => { const f = c.map((v) => { v /= 255; return v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4 }); return 0.2126 * f[0] + 0.7152 * f[1] + 0.0722 * f[2] }
      return found.map((t) => { const d = g.getImageData(t.x, t.y, Math.max(1, t.w), Math.max(1, t.h)).data, a = L(t.colour), v = []; for (let k = 0; k < d.length; k += 4 * 7) { const z = L([d[k], d[k + 1], d[k + 2]]); v.push((Math.max(a, z) + 0.05) / (Math.min(a, z) + 0.05)) } v.sort((x, y) => x - y); return v[Math.floor(v.length * 0.01)] })
    }, { shot, found })
    found.forEach((t, k) => { lines++; low.push({ y: Math.round(y), r: ratios[k], need: t.big ? 3 : 4.5, text: t.text }); if (t.over && t.text) under.push(`${t.text} @${Math.round(y)}`) })
  }
  low.sort((a, b) => a.r / a.need - b.r / b.need); const fails = low.filter((t) => t.r < t.need); bad += fails.length + errors.length + (wide > 0)
  console.log(`${w}x${h}: ${stops} stops, ${lines} lines; lowest ${low.slice(0, 2).map((t) => `${t.r.toFixed(1)} "${t.text}" @${t.y}`).join(', ')}; under the limit ${fails.length}; sideways ${wide}; covered ${[...new Set(under)].slice(0, 6).join(', ') || 'none'}; console ${errors.slice(0, 2).join() || 'clean'}`)
  if (fails.length) console.log('   ', fails.slice(0, 8).map((t) => `${t.r.toFixed(1)} "${t.text}" @${t.y}`).join(' | '))
  await p.context().close()
})

if (what === 'keys') for (const calm of [false, true]) for (const [w, h] of [[1440, 900], [390, 844]]) {
  const p = await (await browser.newContext({ viewport: { width: w, height: h }, reducedMotion: calm ? 'reduce' : 'no-preference' })).newPage(); await p.goto(page, { waitUntil: 'networkidle' }); const stops = []
  for (let i = 0; i < 14; i++) {
    await p.keyboard.press('Tab'); await p.waitForTimeout(650)
    const at = await p.evaluate(() => { const e = document.activeElement; if (e === document.body) return null; const seen = e.closest('label') ?? e, r = seen.getBoundingClientRect(), s = getComputedStyle(seen); return { name: (seen.textContent || seen.getAttribute('aria-label') || '').trim().slice(0, 24) || seen.getAttribute('aria-label'), inView: r.top >= 0 && r.bottom <= innerHeight && r.left >= 0 && r.right <= innerWidth + 1, outline: s.outlineStyle !== 'none' && parseFloat(s.outlineWidth) >= 2 } })
    if (!at) break; stops.push(at); if (!at.inView || !at.outline) bad++
    if (at.name === 'Home') { const shown = []; for (const key of ['ArrowRight', 'ArrowRight', 'ArrowRight']) { await p.keyboard.press(key); await p.waitForTimeout(250); shown.push(await p.evaluate(() => [...document.querySelectorAll('.tv img')].filter((i) => i.checkVisibility()).map((i) => i.className).join('+'))) } stops.push({ name: 'arrows: ' + shown.join(' > '), inView: true, outline: true }) }
  }
  console.log(`${w}x${h}${calm ? ', less motion' : ''}:`, stops.map((s) => s.name + (s.inView ? '' : ' [OUT OF VIEW]') + (s.outline ? '' : ' [NO OUTLINE]')).join(' · ')); await p.context().close()
}

if (what === 'motion') for (const [w, h] of sizes.filter(([w]) => only.length || w === 1440 || w === 390)) {
  const p = await (await browser.newContext({ viewport: { width: w, height: h } })).newPage(); await p.goto(page, { waitUntil: 'networkidle' })
  const pass = (ms) => p.evaluate((ms) => new Promise((done) => { const end = document.documentElement.scrollHeight - innerHeight, t = []; let from, last; requestAnimationFrame(function step(now) { from ??= now; if (last) t.push(now - last); last = now; const k = (now - from) / ms; scrollTo(0, end * (k < 0.5 ? 2 * k : 2 - 2 * k)); k < 1 ? requestAnimationFrame(step) : done(t) }) }), ms)
  console.log(await p.evaluate(() => { const g = document.createElement('canvas').getContext('webgl'), e = g?.getExtension('WEBGL_debug_renderer_info'); return e ? g.getParameter(e.UNMASKED_RENDERER_WEBGL) : 'no graphics processor' }))
  if (w < 700) await (await p.context().newCDPSession(p)).send('Emulation.setCPUThrottlingRate', { rate: 4 }) // a phone's processor, roughly
  await pass(4000)
  for (let run = 1; run <= (process.env.WINDOW ? 5 : 2); run++) { const t = (await pass(8000)).sort((a, b) => a - b); console.log(`${w}x${h} run ${run}: ${t.length} frames, median ${t[t.length >> 1].toFixed(1)} ms, 95 % under ${t[Math.floor(t.length * 0.95)].toFixed(1)} ms, worst ${t.at(-1).toFixed(1)} ms, over 20 ms ${(100 * t.filter((v) => v > 20).length / t.length).toFixed(1)} %`) }
  await p.context().close()
}
await browser.close(); server.closeAllConnections(); server.close()
console.log(bad ? `${bad} problems` : 'passed'); process.exitCode = bad ? 1 : 0
