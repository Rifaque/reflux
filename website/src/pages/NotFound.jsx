import { Link } from 'react-router-dom'
import { Mark, PageHead } from '../components.jsx'

export default function NotFound() {
  return (
    <article className="page not-found">
      <Mark className="mark not-found-mark" />
      <PageHead title="Nothing here." light="coffee">
        <p>There is no page at this address.</p>
        <p><Link to="/" className="button">Back to Reflux’s home</Link></p>
      </PageHead>
    </article>
  )
}
