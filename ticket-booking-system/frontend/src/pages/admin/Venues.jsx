import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { venueAPI } from '../../api/endpoints'
import './AdminPages.css'

const Venues = () => {
  const [venues, setVenues] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  useEffect(() => {
    fetchVenues()
  }, [])

  const fetchVenues = async () => {
    try {
      const response = await venueAPI.getAllVenues()
      setVenues(response.data)
      setError('')
    } catch (err) {
      setError('Failed to load venues')
    } finally {
      setLoading(false)
    }
  }

  if (loading) return <div className="container"><p>Loading venues...</p></div>

  return (
    <div className="container">
      <h2>Venues Management</h2>
      
      {error && <div className="alert alert-error">{error}</div>}

      <button 
        className="btn"
        onClick={() => navigate('/admin/create-venue')}
        style={{ marginBottom: '20px' }}
      >
        + Create New Venue
      </button>

      {venues.length === 0 ? (
        <p>No venues available</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Name</th>
              <th>City</th>
              <th>Address</th>
              <th>Total Seats</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {venues.map(venue => (
              <tr key={venue.id}>
                <td>{venue.name}</td>
                <td>{venue.city}</td>
                <td>{venue.address}</td>
                <td>{venue.totalSeats}</td>
                <td>
                  <button 
                    className="btn btn-secondary"
                    onClick={() => navigate(`/admin/seat-categories/${venue.id}`)}
                  >
                    Manage Seat Categories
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

export default Venues
