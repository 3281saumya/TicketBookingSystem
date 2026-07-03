import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { eventAPI, seatAPI, seatHoldAPI, bookingAPI, waitlistAPI } from '../../api/endpoints'
import './CustomerPages.css'

const EventDetails = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [event, setEvent] = useState(null)
  const [seats, setSeats] = useState([])
  const [selectedSeats, setSelectedSeats] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [holdingSeats, setHoldingSeats] = useState(false)
  const [bookingSeats, setBookingSeats] = useState(false)
  const [joiningWaitlist, setJoiningWaitlist] = useState(false)
  const [selectedCategory, setSelectedCategory] = useState(null)

  useEffect(() => {
    fetchEventDetails()
  }, [id])

  const fetchEventDetails = async () => {
    try {
      const eventResponse = await eventAPI.getEventById(id)
      setEvent(eventResponse.data)
      
      const seatsResponse = await seatAPI.getAllSeats(eventResponse.data.venueId)
      setSeats(seatsResponse.data)
      
      if (eventResponse.data.seatPrices.length > 0) {
        setSelectedCategory(eventResponse.data.seatPrices[0].categoryId)
      }
      
      setError('')
    } catch (err) {
      setError('Failed to load event details')
    } finally {
      setLoading(false)
    }
  }

  const handleSeatSelect = (seat) => {
    if (seat.status === 'AVAILABLE' || (seat.status === 'HELD' && selectedSeats.some(s => s.id === seat.id))) {
      setSelectedSeats(prev => {
        if (prev.some(s => s.id === seat.id)) {
          return prev.filter(s => s.id !== seat.id)
        } else {
          return [...prev, seat]
        }
      })
    }
  }

  const handleHoldSeats = async () => {
    if (selectedSeats.length === 0) {
      setError('Please select at least one seat')
      return
    }

    setHoldingSeats(true)
    try {
      const seatIds = selectedSeats.map(s => s.id)
      await seatHoldAPI.holdSeats({
        eventId: id,
        seatIds: seatIds
      })
      
      setError('')
      setSelectedSeats([])
      await fetchEventDetails()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to hold seats')
    } finally {
      setHoldingSeats(false)
    }
  }

  const handleBooking = async () => {
    if (selectedSeats.length === 0) {
      setError('Please select at least one seat')
      return
    }

    setBookingSeats(true)
    try {
      const seatIds = selectedSeats.map(s => s.id)
      const response = await bookingAPI.createBooking({
        eventId: id,
        seatIds: seatIds
      })
      
      navigate('/customer/bookings')
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create booking')
    } finally {
      setBookingSeats(false)
    }
  }

  const handleJoinWaitlist = async () => {
    setJoiningWaitlist(true)
    try {
      await waitlistAPI.joinWaitlist({
        eventId: id,
        seatCategoryId: selectedCategory
      })
      
      setError('')
      alert('Successfully joined waitlist!')
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to join waitlist')
    } finally {
      setJoiningWaitlist(false)
    }
  }

  if (loading) return <div className="container"><p>Loading event details...</p></div>
  if (!event) return <div className="container"><p>Event not found</p></div>

  const availableSeats = seats.filter(s => s.status === 'AVAILABLE' || (s.status === 'HELD' && selectedSeats.some(sel => sel.id === s.id)))
  const heldSeats = seats.filter(s => s.status === 'HELD')
  const bookedSeats = seats.filter(s => s.status === 'BOOKED')

  return (
    <div className="container">
      <h2>{event.title}</h2>
      <p>{event.description}</p>
      <p><strong>Venue:</strong> {event.venueName}</p>
      <p><strong>Date & Time:</strong> {new Date(event.eventDateTime).toLocaleString()}</p>

      {error && <div className="alert alert-error">{error}</div>}

      <div className="event-details">
        <div className="seat-selection">
          <h3>Select Seats</h3>
          <div className="seat-legend">
            <span className="legend-item"><span className="seat available"></span> Available</span>
            <span className="legend-item"><span className="seat held"></span> Held</span>
            <span className="legend-item"><span className="seat booked"></span> Booked</span>
          </div>

          <div className="seats-grid">
            {seats.map(seat => (
              <button
                key={seat.id}
                className={`seat ${seat.status.toLowerCase()} ${selectedSeats.some(s => s.id === seat.id) ? 'selected' : ''}`}
                onClick={() => handleSeatSelect(seat)}
                disabled={seat.status === 'BOOKED' || (seat.status === 'HELD' && !selectedSeats.some(s => s.id === seat.id))}
                title={`${seat.seatNumber} - ${seat.status}`}
              >
                {seat.seatNumber}
              </button>
            ))}
          </div>
        </div>

        <div className="booking-summary">
          <h3>Booking Summary</h3>
          <div className="selected-seats-list">
            <h4>Selected Seats ({selectedSeats.length})</h4>
            {selectedSeats.length === 0 ? (
              <p>No seats selected</p>
            ) : (
              <ul>
                {selectedSeats.map(seat => (
                  <li key={seat.id}>{seat.seatNumber} ({seat.categoryName})</li>
                ))}
              </ul>
            )}
          </div>

          <div className="actions">
            <button 
              className="btn"
              onClick={handleHoldSeats}
              disabled={selectedSeats.length === 0 || holdingSeats}
            >
              {holdingSeats ? 'Holding...' : 'Hold Seats (10 min)'}
            </button>
            <button 
              className="btn"
              onClick={handleBooking}
              disabled={selectedSeats.length === 0 || bookingSeats}
            >
              {bookingSeats ? 'Booking...' : 'Complete Booking'}
            </button>
            <button 
              className="btn btn-secondary"
              onClick={handleJoinWaitlist}
              disabled={joiningWaitlist}
            >
              {joiningWaitlist ? 'Joining...' : 'Join Waitlist'}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}

export default EventDetails
