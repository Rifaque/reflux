// How an external link is asked (check-links.mjs; OD-21, the owner's decision of 2026-11-30, docs/release/WEBSITE.md).
//
// Every link is asked once. Those whose failure may pass are asked again after 10, then 30, then 60 seconds, together: the waits
// are the same for each link, and a host that refuses many of them costs them once. A link that still fails is broken.
// What will not pass by waiting (404, 410, any other 4xx, a name that does not exist, a bad certificate, too many redirects) is
// broken at once.

export const DELAYS = [10_000, 30_000, 60_000]
/** The longest a server's own Retry-After is waited for. */
export const LONGEST = 120_000
/** For one answer, all of it: connecting (which Node gives up on after 10 s by itself), redirects, and the headers. */
export const TIMEOUT = 20_000

// The last five are Cloudflare's own, for an origin it cannot reach or that does not answer it.
const PASSING_STATUS = new Set([429, 500, 502, 503, 504, 520, 521, 522, 523, 524])
const PASSING_ERROR = new Set(['ECONNRESET', 'ECONNREFUSED', 'ECONNABORTED', 'EPIPE', 'ETIMEDOUT', 'EHOSTUNREACH', 'ENETUNREACH', 'ENETDOWN',
  'EAI_AGAIN', 'UND_ERR_CONNECT_TIMEOUT', 'UND_ERR_HEADERS_TIMEOUT', 'UND_ERR_BODY_TIMEOUT', 'UND_ERR_SOCKET'])

/** The codes of an error and of what caused it; several where a host's addresses each failed in their own way. */
const codes = (e) => e ? [e.code, e.name === 'TimeoutError' ? 'ETIMEDOUT' : undefined, ...codes(e.cause), ...(e.errors ?? []).flatMap(codes)].filter(Boolean) : []
const why = (e) => [e?.name, e?.message, e?.cause?.code ?? e?.cause?.message].filter(Boolean).join(': ')

/** Seconds, or a date; nothing for what is neither. */
export function retryAfter(header, now = Date.now()) {
  if (!header) return 0
  const ms = /^\d+$/.test(header.trim()) ? Number(header) * 1_000 : Date.parse(header) - now
  return Number.isFinite(ms) ? Math.min(Math.max(ms, 0), LONGEST) : 0
}

/** One answer: whether it is good, whether another may differ, what was said, where it ended, and how long it asks to be left. */
async function ask(link, { fetch, timeout, now }) {
  let url
  try { url = new URL(link) } catch { return { good: false, passing: false, said: 'not a URL', url: link, wait: 0 } }
  try {
    const r = await fetch(url, { redirect: 'follow', headers: { 'User-Agent': 'reflux-website-link-check' }, signal: AbortSignal.timeout(timeout) })
    await r.body?.cancel().catch(() => {})
    return { good: r.status < 400, passing: PASSING_STATUS.has(r.status), said: String(r.status), url: r.url || link, wait: retryAfter(r.headers.get('retry-after'), now()) }
  } catch (e) {
    return { good: false, passing: codes(e).some((c) => PASSING_ERROR.has(c)), said: why(e), url: link, wait: 0 }
  }
}

/** Asks every link. What each came to, in the order given: { link, good, url, history }, history being what each attempt said. */
export async function checkAll(links, { fetch = globalThis.fetch, wait = (ms) => new Promise((ok) => setTimeout(ok, ms)), log = console.log, timeout = TIMEOUT, delays = DELAYS, now = Date.now } = {}) {
  const results = links.map((link) => ({ link, good: false, url: link, history: [] }))
  let pending = results
  for (let round = 0; pending.length; round++) {
    const again = []
    let longest = 0
    for (const result of pending) {
      const answer = await ask(result.link, { fetch, timeout, now })
      result.good = answer.good
      result.url = answer.url
      result.history.push(answer.said)
      if (answer.good) {
        if (round) log(`answered ${result.link}: ${result.history.join(', then ')}`)
      } else if (answer.passing && round < delays.length) {
        again.push(result)
        longest = Math.max(longest, answer.wait)
      }
    }
    if (again.length) {
      const delay = Math.max(delays[round], longest)
      for (const { link, history } of again) log(`asking again in ${delay / 1_000} s (${round + 1} of ${delays.length}): ${link} said ${history.at(-1)}`)
      await wait(delay)
    }
    pending = again
  }
  return results
}

/** What is said of a broken link: every attempt, and where it ended if that is elsewhere. */
export const described = ({ link, url, history }) => `broken ${link}${url === link ? '' : ` (at ${url})`}: ${history.join(', then ')}${history.length > 1 ? ` (${history.length} attempts)` : ''}`
