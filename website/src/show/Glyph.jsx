const DRAWN = {
  windows: 'M3 4h18v12H3zM9 20h6M12 16v4',
  linux: 'M3 5h18v14H3zM3 9h18M6 7h.01M8.5 7h.01',
  android: 'M7 3h7v18H7zM17 6h4v12h-4',
  'android-tv': 'M2 5h20v12H2zM8 20h8',
  'fire-tv': 'M9 2h6v13H9zM12 5h.01M11 19h2v3h-2zM12 15v4',
}

/** The kind of thing Reflux is on there, in one line: a screen, a window, a phone, a television, a stick. No one's logo. */
export const Glyph = ({ id }) => (
  <svg className="glyph" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true" focusable="false"><path d={DRAWN[id]} /></svg>
)
