import { page, wait, URL_, med, front } from './lib.mjs'
const p = await page(); await p.send('Network.enable'); front()
console.log(JSON.stringify(await p.eval(() => ({ ua: navigator.userAgentData?.mobile, inner: [innerWidth, innerHeight], dpr: devicePixelRatio, reduce: matchMedia('(prefers-reduced-motion: reduce)').matches, mem: navigator.deviceMemory, cores: navigator.hardwareConcurrency, cls: document.documentElement.className }))))
await p.send('Page.addScriptToEvaluateOnNewDocument', { source: `window.__={cls:0,lcp:0,long:[],shifts:[]};new PerformanceObserver(l=>{for(const e of l.getEntries()){if(!e.hadRecentInput)__.cls+=e.value;__.shifts.push([e.value,e.startTime])}}).observe({type:'layout-shift',buffered:true});new PerformanceObserver(l=>{for(const e of l.getEntries()){__.lcp=e.startTime;__.lcpUrl=(e.url||e.element?.tagName||'').split('/').pop()}}).observe({type:'largest-contentful-paint',buffered:true});new PerformanceObserver(l=>{for(const e of l.getEntries())__.long.push(Math.round(e.duration))}).observe({type:'long-animation-frame',buffered:true})` })
const slow = { offline: false, latency: 562.5, downloadThroughput: 1.44e6 / 8 , uploadThroughput: 675000 / 8 }, fast = { offline: false, latency: 0, downloadThroughput: -1, uploadThroughput: -1 }
for (const [name, cold, net, n] of [['cold, slow 4G', true, slow, 5], ['cold, USB', true, fast, 5], ['warm, USB', false, fast, 5], ['warm, slow 4G', false, slow, 3]]) {
  await p.send('Network.setCacheDisabled', { cacheDisabled: cold }); await p.send('Network.emulateNetworkConditions', net)
  const rows = []
  for (let i = 0; i < n; i++) { let bytes = 0, cached = 0, reqs = 0; p.off('Network.loadingFinished'); p.off('Network.responseReceived')
    p.on('Network.loadingFinished', (e) => { bytes += e.encodedDataLength; reqs++ }); p.on('Network.responseReceived', (e) => { if (e.response.fromDiskCache) cached++ })
    const l = p.once('Page.loadEventFired'); await p.send('Page.navigate', { url: URL_ }); await l; await wait(1100)
    rows.push({ ...(await p.eval(() => { const t = performance.getEntriesByType('navigation')[0]; return { fcp: performance.getEntriesByName('first-contentful-paint')[0]?.startTime, dcl: t.domContentLoadedEventEnd, load: t.loadEventEnd, y: scrollY, ...__ } })), kb: bytes / 1024, reqs, cached }) }
  const m = (k) => Math.round(med(rows.map((r) => r[k])))
  console.log(`${name}: FCP ${m('fcp')} | LCP ${m('lcp')} (${rows.map((r) => Math.round(r.lcp))}) ${rows[0].lcpUrl} | load ${m('load')} ms | ${m('kb')} KB, ${m('reqs')} requests, ${m('cached')} from disk | CLS max ${Math.max(...rows.map((r) => r.cls)).toFixed(4)} | long frames ${JSON.stringify(rows.map((r) => r.long))}`)
}
await p.send('Network.setCacheDisabled', { cacheDisabled: false }); await p.send('Network.emulateNetworkConditions', fast); front(); p.close()
