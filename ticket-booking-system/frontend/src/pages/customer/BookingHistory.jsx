import { useState, useEffect } from 'react'
import { bookingAPI } from '../../api/endpoints'
import './CustomerPages.css'

const BookingHistory = () => {
  const [bookings, setBookings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    fetchBookings()
  }, [])

  const fetchBookings = async () => {
    try {
      const response = await bookingAPI.getUserBookings()
      setBookings(response.data)
      setError('')
    } catch (err) {
      setError('Failed to load bookings')
    } finally {
      setLoading(false)
    }
  }

  const handleCancelBooking = async (bookingId) => {
    if (window.confirm('Are you sure you want to cancel this booking?')) {
      try {
        await bookingAPI.cancelBooking(bookingId)
        await fetchBookings()
      } catch (err) {
        setError('Failed to cancel booking')
      }
    }
  }

  if (loading) return <div className="container"><p>Loading bookings...</p></div>

  return (
    <div className="container">
      <h2>My Booking History</h2>
      
      {error && <div className="alert alert-error">{error}</div>}

      {bookings.length === 0 ? (
        <p>No bookings yet</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Booking Reference</th>
              <th>Event</th>
              <th>Seats</th>
              <th>Total Price</th>
              <th>Booking Date</th>
              <th>QR Code</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map(booking => (
              <tr key={booking.id}>
                <td>{booking.bookingReference}</td>
                <td>{booking.eventTitle}</td>
                <td>{booking.seatNumbers.join(', ')}</td>
                <td>${booking.totalPrice}</td>
                <td>{new Date(booking.bookingDate).toLocaleString()}</td>
                <td>
                  {booking.qrCodeBase64 && (
                    <img 
                      src={`data:image/png;base64,${booking.qrCodeBase64}`} 
                      alt="QR Code"
                      style={{ width: '50px', height: '50px' }}
                    />
                  )}
                </td>
                <td>
                  <button 
                    className="btn btn-danger"
                    onClick={() => handleCancelBooking(booking.id)}
                  >
                    Cancel
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

export default BookingHistory
