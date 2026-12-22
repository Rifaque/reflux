// Home: the accepted showcase (pilot/sky.html), put into the page as scripts/make-home.mjs writes it, with its own
// stylesheet (home.css) and movement (public/sky.js). React does not look inside it, so the movement owns it.
import { useLayoutEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import markup from '../generated/home.html?raw'
import '../home.css'

export default function Home() {
  const navigate = useNavigate()
  useLayoutEffect(() => window.skyHome?.(), [])
  // The showcase's links to other pages change the page in place, as every other link on the site does.
  const follow = (event) => {
    const link = event.target.closest?.('a[href^="/"]')
    if (!link || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return
    event.preventDefault()
    navigate(link.getAttribute('href'), { viewTransition: true })
  }
  return <div className="sky-home" onClick={follow} dangerouslySetInnerHTML={{ __html: markup }} />
}
