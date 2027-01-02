// What each thing you would do is, on each thing you might be holding (docs/product/INPUT_MODEL.md, "Controller mapping").
// It describes the published build: what a beta changes is here only once its record is (src/released.js).
import { Matrix } from './components.jsx'
import { beta3Out, beta6Out } from './released.js'

const columns = ['To', 'TV remote', 'Controller', 'Keyboard and mouse', 'Touch']
const rows = [
  ['Choose', 'OK', 'A or Cross', 'Enter, or click', 'Tap'],
  ['Go back', 'Back', 'B or Circle', 'Esc', 'The Back gesture'],
  ['Reach the navigation', 'Left', 'Y or Triangle, and again to return', 'Ctrl+1 to Ctrl+6', 'The bar, or the rail'],
  ['Look closer at a title', 'Menu', 'X or Square', 'Right-click', 'Long press'],
  ['Move through a film', 'Left and Right', 'Right stick, scene by scene', 'J and L, or the timeline', 'Drag the timeline'],
  ...(beta6Out ? [['Double speed, while held', 'OK', 'RT or R2', 'Space, or the mouse on the picture', 'A finger on the picture']] : []),
  ...(beta3Out ? [['Shrink the sidebar', 'A TV has a rail instead', 'Start (≡)', 'Click the Reflux name', 'Tap the Reflux name']] : []),
]

export const Inputs = () => <Matrix label="What each action is on a remote, a controller, a keyboard and mouse, and a touchscreen" columns={columns} rows={rows} />

/** The same actions for one thing you might be holding: `column` counts the table's columns after the first. */
export const actionsFor = (column) => rows.filter((r) => !r[column].startsWith('A TV')).map((r) => [r[0], r[column]])
