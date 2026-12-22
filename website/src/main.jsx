import { StrictMode } from 'react'
import { createRoot, hydrateRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App.jsx'
import './styles.css'

// Motion is the script's to start (src/motion.jsx): without it, every page is shown as it is.
document.documentElement.classList.add('motion')

const root = document.getElementById('root')
const app = (
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>
)

// Every built page is prerendered (scripts/prerender.mjs), and the script takes over the page that is already there. The
// development server's page is empty: there is nothing to take over, so it is drawn.
if (root.firstElementChild) hydrateRoot(root, app)
else createRoot(root).render(app)
