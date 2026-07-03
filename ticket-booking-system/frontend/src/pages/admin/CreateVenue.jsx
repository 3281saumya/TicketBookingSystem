import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { venueAPI } from '../../api/endpoints'
import './AdminPages.css'

const CreateVenue = () => {
  const [formData, setFormData] = useState({
    name: '',
    city: '',
    address: '',
    totalSeats: ''
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const navigate = useNavigate()

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')

    try {
      await venueAPI.createVenue({
        ...formData,
        totalSeats: parseInt(formData.totalSeats)
      })
      
      navigate('/admin/venues')
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create venue')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="container">
      <h2>Create New Venue</h2>

      {error && <div className="alert alert-error">{error}</div>}

      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Venue Name *</label>
          <input
            type="text"
            name="name"
            value={formData.name}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>City *</label>
          <input
            type="text"
            name="city"
            value={formData.city}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Address *</label>
          <input
            type="text"
            name="address"
            value={formData.address}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Total Seats *</label>
          <input
            type="number"
            name="totalSeats"
            value={formData.totalSeats}
            onChange={handleChange}
            required
          />
        </div>

        <button type="submit" className="btn" disabled={loading}>
          {loading ? 'Creating...' : 'Create Venue'}
        </button>
      </form>
    </div>
  )
}

export default CreateVenue
