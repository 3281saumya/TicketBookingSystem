import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { eventAPI } from '../../api/endpoints'
import './OrganiserPages.css'

const EventsList = () => {
  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    fetchEvents()
  }, [])

  const fetchEvents = async () => {
    try {
      const response = await eventAPI.getOrganizerEvents()
      setEvents(response.data)
      setError('')
    } catch (err) {
      setError('Failed to load events')
    } finally {
      setLoading(false)
    }
  }

  if (loading) return <div className="container"><p>Loading events...</p></div>

  return (
    <div className="container">
      <h2>My Events</h2>
      
      {error && <div className="alert alert-error">{error}</div>}

      <button 
        className="btn"
        onClick={() => navigate('/organiser/create-event')}
        style={{ marginBottom: '20px' }}
      >
        + Create New Event
      </button>

      {events.length === 0 ? (
        <p>No events created yet</p>
      ) : (
        <div className="events-list">
          {events.map(event => (
            <div key={event.id} className="event-item">
              <div className="event-info">
                <h3>{event.title}</h3>
                <p>{event.description}</p>
                <p><strong>Venue:</strong> {event.venueName}</p>
                <p><strong>Date & Time:</strong> {new Date(event.eventDateTime).toLocaleString()}</p>
              </div>
              <div className="event-actions">
                <button 
                  className="btn"
                  onClick={() => navigate(`/organiser/analytics/${event.id}`)}
                >
                  View Analytics
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export default EventsList
