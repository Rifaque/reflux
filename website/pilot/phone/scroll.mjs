// node full.mjs <runs> <out> : whole page down and up with Android's own swipes; "before" undoes only the layer rule
import { page, wait, med, front, hands, serial, adb } from './lib.mjs'; import { spawn } from 'node:child_process'; import { writeFileSync } from 'node:fs'
const [runs, out] = process.argv.slice(2), p = await page(), H = hands(); front()
const l = p.once('Page.loadEventFired'); await p.send('Page.reload', { ignoreCache: true }); await l; await wait(1200)
const g = await p.eval(() => { const t = (q) => Math.round(document.querySelector(q).getBoundingClientRect().top + scrollY); return { max: Math.round(document.documentElement.scrollHeight - innerHeight), vh: innerHeight, tv: t('.sofa .set'), object: t('.object.phone') } })
const n = Math.ceil(g.max / 620), one = (a, b) => `input swipe 540 ${a} 540 ${b} 220; sleep 0.25`, temp = () => adb('shell', "dumpsys battery | grep temperature; dumpsys thermalservice | grep 'Thermal Status'").toString().replace(/\s+/g, ' ').trim()
const R = { before: [], after: [] }, st = temp()
await p.send('Performance.enable')
for (let i = 0; i < runs * 2; i++) { const name = ['after', 'before', 'before', 'after'][i % 4]; front()
  await p.eval((css) => { let s = document.getElementById('ab') || document.head.appendChild(Object.assign(document.createElement('style'), { id: 'ab' })); s.textContent = css; scrollTo(0, 0) }, name === 'before' ? '.live .part::before,.live .part::after,.live .part .raw{will-change:auto!important}' : ''); await wait(300)
  await p.eval(() => { window.F = { f: [], loaf: [], shift: 0, ev: [] }; F.o = [['long-animation-frame', (e) => F.loaf.push([Math.round(scrollY), Math.round(e.duration), Math.round(e.blockingDuration)])], ['layout-shift', (e) => { F.shift += e.value }], ['event', (e) => F.ev.push(e.duration)]].map(([type, f]) => { const o = new PerformanceObserver((l) => l.getEntries().forEach(f)); o.observe({ type, durationThreshold: 16 }); return o }); window.on = true; requestAnimationFrame(function s(t) { F.f.push([t, scrollY]); if (on) requestAnimationFrame(s) }) })
  const swipe = (a, b) => new Promise((r) => spawn('adb', ['-s', serial, 'shell', `input swipe 540 ${a} 540 ${b} 220; sleep 0.2`]).on('exit', r)), at = () => p.eval(() => scrollY)
  for (let k = 0; k < 8 && await at() < g.max - 5; k++) await swipe(1850, 950)
  for (let k = 0; k < 8 && await at() > 900; k++) await swipe(950, 1850) // not to the very top: there the browser would reload
  const F = await p.eval(() => { on = false; F.o.forEach((o) => o.disconnect()); return { f: F.f, loaf: F.loaf, shift: F.shift, ev: F.ev } }); F.top = Math.max(...F.f.map((v) => v[1]))
  F.m = F.f.map((v, j) => j > 1 && F.f[j - 1][1] !== v[1] && F.f[j - 2][1] !== F.f[j - 1][1] ? [v[0] - F.f[j - 1][0], v[1]] : 0).filter(Boolean); F.heap = Math.round((await p.send('Performance.getMetrics')).metrics.find((m) => m.name === 'JSHeapUsedSize').value / 1e5) / 10; R[name].push(F) }
await p.eval(() => { document.getElementById('ab')?.remove(); scrollTo(0, 0) })
const s = (d) => { d = [...d].sort((a, b) => a - b); const q = (x) => d[Math.min(d.length - 1, Math.floor(d.length * x))]?.toFixed(1), o = (x) => (100 * d.filter((v) => v > x).length / d.length).toFixed(1); return `n ${d.length} mean ${(d.reduce((a, b) => a + b, 0) / d.length).toFixed(1)} p95 ${q(.95)} p99 ${q(.99)} worst ${d.at(-1)?.toFixed(0)} | >20 ms ${o(20)} % | >34 ms ${o(34)} %` }
console.log(JSON.stringify(g), 'start', st, '| end', temp())
for (const k of ['before', 'after']) { const r = R[k]; console.log(`\n${k}: all  ${s(r.flatMap((x) => x.m.map((v) => v[0])))}`); r.forEach((x, i) => console.log(`  run ${i + 1} (to ${Math.round(x.top)})  ${s(x.m.map((v) => v[0]))} | shift ${x.shift.toFixed(4)} | loaf ${JSON.stringify(x.loaf)} | heap ${x.heap} MB | event max ${Math.max(0, ...x.ev)}`))
  for (const [name, a, b] of [['first screen', 0, g.tv - g.vh], ['television', g.tv - g.vh, g.tv + 60], ['exploded view', g.tv + 60, g.object + 900], ['end', g.object + 900, 1e5]]) console.log(`  ${name.padEnd(14)} ${s(r.flatMap((x) => x.m.filter((v) => v[1] >= a && v[1] < b).map((v) => v[0])))}`) }
writeFileSync(out, JSON.stringify({ g, R })); p.close(); console.log(H.n ? 'INVALID: touched ' + H.n : 'no finger touched the screen'); H.stop()
