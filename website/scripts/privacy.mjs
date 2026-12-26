// What the public site must never say (docs/release/WEBSITE.md, "Security"): the models and names of the machines Reflux is
// developed and tested on, paths from them, and addresses on a private network. The site says "Android phone", "Android
// tablet", "Fire TV Stick", "Windows desktop" and "Linux desktop" instead. check-dist.mjs runs this over the built site.

/** Names of hardware, hosts and accounts: looked for in every file, images and their metadata included, and in file names. */
export const NAMES = [
  [/Nothing[\s_-]*Phone|\bPhone[\s_-]*\(?2a\b/i, 'a phone model'],
  [/Xiaomi|HyperOS|\bPad[\s_-]*7\b/i, 'a tablet model'],
  [/\b4K[\s_-]*Plus\b|\bAFTMA\w{3,}/i, 'a streaming stick model'],
  [/\bRTX[\s_-]*\d{4}\b|\bArrow Lake\b/i, 'a computer’s hardware'],
  [/\bRS-X1\b|\brs-vm\b|Reflux-QA-|\bDev-(?:Ubuntu|Windows)\b/i, 'a private machine name'],
  [/[A-Za-z]:\\+Users\\+\w|\/(?:home|Users)\/(?!you\b|user\b)[a-z][\w.-]*\//, 'a path into someone’s home folder'],
]

/** Addresses of a private network: looked for in text. */
export const ADDRESSES = [
  [/\b192\.168\.\d{1,3}\.\d{1,3}\b|\b10\.\d{1,3}\.\d{1,3}\.\d{1,3}\b|\b172\.(?:1[6-9]|2\d|3[01])\.\d{1,3}\.\d{1,3}\b|\b169\.254\.\d{1,3}\.\d{1,3}\b/, 'a private network address'],
]

/** What in `text` is private; `binary` looks for names only, since an image's bytes can spell an address by chance. */
export function privateIn(text, { binary = false } = {}) {
  return (binary ? NAMES : [...NAMES, ...ADDRESSES]).flatMap(([pattern, what]) => {
    const m = pattern.exec(text)
    return m ? [`${what} (${m[0].slice(0, 60)})`] : []
  })
}
