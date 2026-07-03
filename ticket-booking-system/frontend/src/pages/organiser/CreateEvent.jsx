import { useState, useEffect } from 'react'
import { eventAPI, venueAPI, seatCategoryAPI } from '../../api/endpoints'
import './OrganiserPages.css'

const CreateEvent = () => {
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    eventDateTime: '',
    venueId: ''
  })
  const [pricing, setPricing] = useState([])
  const [venues, setVenues] = useState([])
  const [categories, setCategories] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    fetchVenues()
  }, [])

  const fetchVenues = async () => {
    try {
      const response = await venueAPI.getAllVenues()
      setVenues(response.data)
    } catch (err) {
      setError('Failed to load venues')
    }
  }

  const handleVenueChange = async (venueId) => {
    setFormData(prev => ({ ...prev, venueId }))
    
    if (venueId) {
      try {
        const response = await seatCategoryAPI.getSeatCategories(venueId)
        setCategories(response.data)
        setPricing(response.data.map(cat => ({ seatCategoryId: cat.id, price: 0 })))
      } catch (err) {
        setError('Failed to load seat categories')
      }
    }
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
  }

  const handlePriceChange = (categoryId, price) => {
    setPricing(prev => prev.map(p => 
      p.seatCategoryId === categoryId ? { ...p, price: parseFloat(price) } : p
    ))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    setError('')
    setSuccess('')

    try {
      const eventResponse = await eventAPI.createEvent(formData)
      
      const validPricing = pricing.filter(p => p.price > 0)
      if (validPricing.length > 0) {
        await eventAPI.setEventPricing(eventResponse.data.id, validPricing)
      }
      
      setSuccess('Event created successfully!')
      setFormData({
        title: '',
        description: '',
        eventDateTime: '',
        venueId: ''
      })
      setPricing([])
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create event')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="container">
      <h2>Create Event</h2>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Event Title *</label>
          <input
            type="text"
            name="title"
            value={formData.title}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Description</label>
          <textarea
            name="description"
            value={formData.description}
            onChange={handleChange}
          />
        </div>

        <div className="form-group">
          <label>Event Date & Time *</label>
          <input
            type="datetime-local"
            name="eventDateTime"
            value={formData.eventDateTime}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Venue *</label>
          <select
            value={formData.venueId}
            onChange={(e) => handleVenueChange(e.target.value)}
            required
          >
            <option value="">Select a venue</option>
            {venues.map(venue => (
              <option key={venue.id} value={venue.id}>
                {venue.name} - {venue.city}
              </option>
            ))}
          </select>
        </div>

        {categories.length > 0 && (
          <div className="pricing-section">
            <h3>Set Pricing by Seat Category</h3>
            {categories.map(category => (
              <div key={category.id} className="form-group">
                <label>{category.name} ({category.totalSeats} seats)</label>
                <input
                  type="number"
                  step="0.01"
                  min="0"
                  placeholder="Price"
                  value={pricing.find(p => p.seatCategoryId === category.id)?.price || ''}
                  onChange={(e) => handlePriceChange(category.id, e.target.value)}
                />
              </div>
            ))}
          </div>
        )}

        <button type="submit" className="btn" disabled={loading}>
          {loading ? 'Creating...' : 'Create Event'}
        </button>
      </form>
    </div>
  )
}

export default CreateEvent
