import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { eventAPI } from '../../api/endpoints'
import './CustomerPages.css'

const EventsList = () => {
  const [events, setEvents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [searchKeyword, setSearchKeyword] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    fetchEvents()
  }, [])

  const fetchEvents = async () => {
    try {
      const response = await eventAPI.getAllEvents()
      setEvents(response.data)
      setError('')
    } catch (err) {
      setError('Failed to load events')
    } finally {
      setLoading(false)
    }
  }

  const handleSearch = async (e) => {
    e.preventDefault()
    setLoading(true)

    try {
      const response = await eventAPI.searchEvents(searchKeyword)
      setEvents(response.data)
    } catch (err) {
      setError('Search failed')
    } finally {
      setLoading(false)
    }
  }

  if (loading) return <div className="container"><p>Loading events...</p></div>

  return (
    <div className="container">
      <h2>Browse Events</h2>
      
      {error && <div className="alert alert-error">{error}</div>}

      <form onSubmit={handleSearch} className="search-form">
        <input
          type="text"
          placeholder="Search events..."
          value={searchKeyword}
          onChange={(e) => setSearchKeyword(e.target.value)}
        />
        <button type="submit" className="btn">Search</button>
        <button type="button" className="btn btn-secondary" onClick={fetchEvents}>Clear</button>
      </form>

      <div className="events-grid">
        {events.length === 0 ? (
          <p>No events available</p>
        ) : (
          events.map(event => (
            <div key={event.id} className="event-card">
              <h3>{event.title}</h3>
              <p>{event.description}</p>
              <p><strong>Venue:</strong> {event.venueName}</p>
              <p><strong>Date & Time:</strong> {new Date(event.eventDateTime).toLocaleString()}</p>
              <div className="seat-prices">
                {event.seatPrices.map(price => (
                  <span key={price.categoryId} className="price-badge">
                    {price.categoryName}: ${price.price}
                  </span>
                ))}
              </div>
              <button 
                className="btn"
                onClick={() => navigate(`/customer/event/${event.id}`)}
              >
                View & Book
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  )
}

export default EventsList
