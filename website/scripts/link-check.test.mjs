// How a link is asked (link-check.mjs), against a server on this machine: nothing here asks the network.
import test from 'node:test'
import assert from 'node:assert/strict'
import { createServer } from 'node:http'
import { checkAll, described, retryAfter, DELAYS, LONGEST } from './link-check.mjs'

/** A server whose answers are given in order for each path (the last one again after that), and what was asked of it. */
async function serving(answers, body) {
  const asked = {}
  const server = createServer((req, res) => {
    const n = (asked[req.url] = (asked[req.url] ?? 0) + 1)
    const list = answers[req.url] ?? [404]
    const answer = list[Math.min(n, list.length) - 1]
    if (answer === 'reset') return void req.socket.destroy()
    if (answer === 'silence') return
    const [status, headers = {}] = Array.isArray(answer) ? answer : [answer]
    res.writeHead(status, headers).end('x')
  })
  await new Promise((ok) => server.listen(0, '127.0.0.1', ok))
  const root = `http://127.0.0.1:${server.address().port}`
  const waits = []
  const logs = []
  const check = (...paths) => checkAll(paths.map((p) => p.startsWith('/') ? root + p : p), { wait: async (ms) => void waits.push(ms), log: (line) => logs.push(line), timeout: 400 })
  try { await body({ root, asked, waits, logs, check }) } finally { server.closeAllConnections(); await new Promise((ok) => server.close(ok)) }
}

test('503, then 200, passes, and says so', () => serving({ '/a': [503, 200] }, async ({ check, waits, logs, asked }) => {
  const [a] = await check('/a')
  assert.equal(a.good, true)
  assert.deepEqual(a.history, ['503', '200'])
  assert.deepEqual(waits, [10_000])
  assert.equal(asked['/a'], 2)
  assert.match(logs.join('\n'), /asking again in 10 s \(1 of 3\): .*\/a said 503/)
  assert.match(logs.join('\n'), /answered .*\/a: 503, then 200/)
}))

test('503 every time fails after 10, 30 and 60 seconds, with all it said', () => serving({ '/a': [503] }, async ({ check, waits, asked, root }) => {
  const [a] = await check('/a')
  assert.equal(a.good, false)
  assert.deepEqual(waits, [10_000, 30_000, 60_000])
  assert.deepEqual(DELAYS, waits)
  assert.equal(asked['/a'], 4)
  assert.equal(described(a), `broken ${root}/a: 503, then 503, then 503, then 503 (4 attempts)`)
}))

for (const status of [404, 410, 400, 401, 403, 451, 501]) {
  test(`${status} fails at once`, () => serving({ '/a': [status, 200] }, async ({ check, waits, asked, root }) => {
    const [a] = await check('/a')
    assert.equal(a.good, false)
    assert.deepEqual(waits, [])
    assert.equal(asked['/a'], 1)
    assert.equal(described(a), `broken ${root}/a: ${status}`)
  }))
}

for (const status of [429, 500, 502, 504]) {
  test(`${status} is asked again`, () => serving({ '/a': [status, 200] }, async ({ check, waits }) => {
    assert.equal((await check('/a'))[0].good, true)
    assert.deepEqual(waits, [10_000])
  }))
}

test('a failure that passes and becomes a 404 is a 404', () => serving({ '/a': [503, 404, 200] }, async ({ check, asked }) => {
  const [a] = await check('/a')
  assert.equal(a.good, false)
  assert.deepEqual(a.history, ['503', '404'])
  assert.equal(asked['/a'], 2)
}))

test('429 with a Retry-After is left as long as it asks, and no longer than two minutes', () => serving({
  '/a': [[429, { 'Retry-After': '45' }], 200], '/b': [[429, { 'Retry-After': '86400' }], 200], '/c': [[429, { 'Retry-After': '2' }], 200],
}, async ({ check, waits }) => {
  assert.equal((await check('/a'))[0].good, true)
  assert.equal((await check('/b'))[0].good, true)
  assert.equal((await check('/c'))[0].good, true)
  assert.deepEqual(waits, [45_000, LONGEST, 10_000])
}))

test('429 every time fails', () => serving({ '/a': [429] }, async ({ check }) => {
  const [a] = await check('/a')
  assert.equal(a.good, false)
  assert.equal(a.history.length, 4)
}))

test('Retry-After is seconds or a date', () => {
  const now = Date.parse('2026-11-30T10:00:00Z')
  assert.equal(retryAfter('7', now), 7_000)
  assert.equal(retryAfter('Mon, 30 Nov 2026 10:00:20 GMT', now), 20_000)
  assert.equal(retryAfter('Mon, 30 Nov 2026 09:00:00 GMT', now), 0)
  assert.equal(retryAfter('Mon, 30 Nov 2027 09:00:00 GMT', now), LONGEST)
  assert.equal(retryAfter('soon', now), 0)
  assert.equal(retryAfter(null, now), 0)
})

test('no answer in time, then one, passes', () => serving({ '/a': ['silence', 200] }, async ({ check, waits }) => {
  const [a] = await check('/a')
  assert.equal(a.good, true)
  assert.match(a.history[0], /Timeout/)
  assert.deepEqual(waits, [10_000])
}))

test('no answer ever fails, four times the timeout and no more', () => serving({ '/a': ['silence'] }, async ({ check, asked }) => {
  const began = Date.now()
  const [a] = await check('/a')
  assert.equal(a.good, false)
  assert.equal(asked['/a'], 4)
  assert.ok(Date.now() - began < 4 * 400 + 2_000)
}))

test('a connection reset, then an answer, passes', () => serving({ '/a': ['reset', 200] }, async ({ check }) => {
  const [a] = await check('/a')
  assert.equal(a.good, true)
  assert.equal(a.history.length, 2)
}))

test('a connection refused is asked again, and fails', () => serving({}, async ({ check, waits }) => {
  const [a] = await check('http://127.0.0.1:1/')
  assert.equal(a.good, false)
  // Port 1 is one that fetch will not ask at all; another that nobody listens on is refused.
  const free = createServer()
  await new Promise((ok) => free.listen(0, '127.0.0.1', ok))
  const { port } = free.address()
  await new Promise((ok) => free.close(ok))
  const [b] = await check(`http://127.0.0.1:${port}/`)
  assert.equal(b.good, false)
  assert.deepEqual(waits, DELAYS)
}))

test('what is not a URL, and what is not asked over the web, fail at once', () => serving({}, async ({ check, waits }) => {
  for (const link of ['https://', 'https://exa mple.org/', 'nothing', 'gopher://example.org/']) assert.equal((await check(link))[0].good, false, link)
  assert.deepEqual(waits, [])
}))

test('a name that does not exist fails at once; one that cannot be looked up now is asked again', async () => {
  for (const [code, waited] of [['ENOTFOUND', 0], ['EAI_AGAIN', 3], ['CERT_HAS_EXPIRED', 0]]) {
    const waits = []
    const fetch = async () => { throw new TypeError('fetch failed', { cause: Object.assign(new Error(code), { code }) }) }
    const [a] = await checkAll(['https://example.org/'], { fetch, wait: async (ms) => void waits.push(ms), log: () => {} })
    assert.equal(a.good, false)
    assert.equal(waits.length, waited, code)
    assert.match(described(a), new RegExp(code))
  }
})

test('a host whose every address failed is judged by them', async () => {
  const cause = Object.assign(new AggregateError([Object.assign(new Error('a'), { code: 'ETIMEDOUT' }), Object.assign(new Error('b'), { code: 'ENETUNREACH' })]), { code: 'ETIMEDOUT' })
  let n = 0
  const fetch = async () => { if (n++) return new Response('', { status: 200 }); throw new TypeError('fetch failed', { cause }) }
  assert.equal((await checkAll(['https://example.org/'], { fetch, wait: async () => {}, log: () => {} }))[0].good, true)
})

test('a redirect is followed, and where it ended is kept', () => serving({ '/a': [[302, { Location: '/b' }]], '/b': [200] }, async ({ check, root }) => {
  const [a] = await check('/a')
  assert.equal(a.good, true)
  assert.equal(a.url, `${root}/b`)
}))

test('a redirect to nothing fails at once, with where it ended', () => serving({ '/a': [[301, { Location: '/gone' }]] }, async ({ check, root, waits }) => {
  const [a] = await check('/a')
  assert.equal(a.good, false)
  assert.equal(described(a), `broken ${root}/a (at ${root}/gone): 404`)
  assert.deepEqual(waits, [])
}))

test('a redirect without end fails at once', () => serving({ '/a': [[302, { Location: '/a' }]] }, async ({ check, waits }) => {
  assert.equal((await check('/a'))[0].good, false)
  assert.deepEqual(waits, [])
}))

test('many links wait together, the good are asked once, and each has its own result', () => serving({ '/a': [503, 200], '/b': [200], '/c': [503], '/d': [404] }, async ({ check, waits, asked }) => {
  const results = await check('/a', '/b', '/c', '/d')
  assert.deepEqual(results.map((r) => r.good), [true, true, false, false])
  assert.deepEqual(waits, DELAYS)
  assert.deepEqual(asked, { '/a': 2, '/b': 1, '/c': 4, '/d': 1 })
}))

test('nothing to ask is nothing wrong', async () => assert.deepEqual(await checkAll([]), []))
