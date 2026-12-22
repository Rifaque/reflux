import { execFileSync } from 'node:child_process'
export const serial = process.env.SERIAL // from `adb devices`; never written down here
export const adb = (...a) => execFileSync('adb', ['-s', serial, ...a], { maxBuffer: 1e8, env: { ...process.env, MSYS_NO_PATHCONV: '1' } })
export const wait = (ms) => new Promise((r) => setTimeout(r, ms))
export const URL_ = 'http://localhost:8090/sky.html'
export async function page() { // only ever our own tab
  const t = (await (await fetch('http://127.0.0.1:9333/json/list')).json()).find((t) => t.type === 'page' && t.url.startsWith('http://localhost:8090/'))
  if (!t) throw Error('our tab is not open')
  const ws = new WebSocket(t.webSocketDebuggerUrl); await new Promise((r, j) => { ws.onopen = r; ws.onerror = j })
  let n = 0; const waiting = new Map(), on = {}
  ws.onmessage = (m) => { const d = JSON.parse(m.data); if (d.id) { const w = waiting.get(d.id); waiting.delete(d.id); d.error ? w[1](Error(d.error.message)) : w[0](d.result) } else (on[d.method] ||= []).forEach((f) => f(d.params)) }
  const send = (method, params = {}) => new Promise((r, j) => { waiting.set(++n, [r, j]); ws.send(JSON.stringify({ id: n, method, params })) })
  const p = { send, on: (e, f) => (on[e] ||= []).push(f), off: (e) => { on[e] = [] }, close: () => ws.close(),
    once: (e) => new Promise((r) => { const f = (d) => { on[e] = on[e].filter((x) => x !== f); r(d) }; (on[e] ||= []).push(f) }),
    eval: async (f, ...a) => { const r = await send('Runtime.evaluate', { expression: typeof f === 'string' ? f : `(${f})(${a.map((x) => JSON.stringify(x)).join()})`, awaitPromise: true, returnByValue: true }); if (r.exceptionDetails) throw Error(r.exceptionDetails.exception?.description || r.exceptionDetails.text); return r.result.value } }
  await send('Page.enable'); await send('Runtime.enable'); return p }
export const front = () => { const f = adb('shell', 'dumpsys window | grep mCurrentFocus').toString(); if (!f.includes('com.android.chrome')) throw Error('Chrome is not in front: stopping') }
export const med = (a) => [...a].sort((x, y) => x - y)[a.length >> 1]
import { spawn } from 'node:child_process'
export function hands() { // anything a real finger does on the touchscreen; synthetic gestures do not pass through it
  let n = 0; const c = spawn('adb', ['-s', serial, 'shell', 'getevent', '-l', process.env.TOUCH || '/dev/input/event3'], { env: { ...process.env, MSYS_NO_PATHCONV: '1' } }); c.stdout.on('data', (b) => { n += b.toString().split('\n').filter((l) => l.includes('EV_')).length })
  return { get n() { return n }, stop: () => c.kill() } }
