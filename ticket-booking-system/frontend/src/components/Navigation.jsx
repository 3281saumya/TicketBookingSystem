import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth'
import './Navigation.css'

const Navigation = () => {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-brand">
          🎫 Ticket Booking System
        </Link>

        <ul className="nav-menu">
          {user?.role === 'CUSTOMER' && (
            <>
              <li className="nav-item">
                <Link to="/customer/events" className="nav-link">Browse Events</Link>
              </li>
              <li className="nav-item">
                <Link to="/customer/bookings" className="nav-link">My Bookings</Link>
              </li>
            </>
          )}

          {user?.role === 'ORGANISER' && (
            <>
              <li className="nav-item">
                <Link to="/organiser/events" className="nav-link">My Events</Link>
              </li>
              <li className="nav-item">
                <Link to="/organiser/create-event" className="nav-link">Create Event</Link>
              </li>
            </>
          )}

          {user?.role === 'ADMIN' && (
            <>
              <li className="nav-item">
                <Link to="/admin/venues" className="nav-link">Venues</Link>
              </li>
              <li className="nav-item">
                <Link to="/admin/create-venue" className="nav-link">Create Venue</Link>
              </li>
            </>
          )}

          <li className="nav-item">
            <span className="user-info">{user?.email}</span>
          </li>
          <li className="nav-item">
            <button onClick={handleLogout} className="btn btn-secondary">Logout</button>
          </li>
        </ul>
      </div>
    </nav>
  )
}

export default Navigation
