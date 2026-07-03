import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { seatCategoryAPI } from '../../api/endpoints'
import './AdminPages.css'

const SeatCategories = () => {
  const { venueId } = useParams()
  const [categories, setCategories] = useState([])
  const [formData, setFormData] = useState({
    name: '',
    totalSeats: ''
  })
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    fetchCategories()
  }, [venueId])

  const fetchCategories = async () => {
    try {
      const response = await seatCategoryAPI.getSeatCategories(venueId)
      setCategories(response.data)
      setError('')
    } catch (err) {
      setError('Failed to load seat categories')
    } finally {
      setLoading(false)
    }
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({ ...prev, [name]: value }))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setSubmitting(true)
    setError('')
    setSuccess('')

    try {
      await seatCategoryAPI.createSeatCategory(venueId, {
        name: formData.name,
        totalSeats: parseInt(formData.totalSeats)
      })
      
      setSuccess('Seat category created successfully!')
      setFormData({ name: '', totalSeats: '' })
      await fetchCategories()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create seat category')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) return <div className="container"><p>Loading seat categories...</p></div>

  return (
    <div className="container">
      <h2>Manage Seat Categories</h2>

      {error && <div className="alert alert-error">{error}</div>}
      {success && <div className="alert alert-success">{success}</div>}

      <form onSubmit={handleSubmit} className="form">
        <div className="form-group">
          <label>Category Name *</label>
          <input
            type="text"
            name="name"
            value={formData.name}
            onChange={handleChange}
            placeholder="e.g., VIP, Standard, Economy"
            required
          />
        </div>

        <div className="form-group">
          <label>Number of Seats *</label>
          <input
            type="number"
            name="totalSeats"
            value={formData.totalSeats}
            onChange={handleChange}
            required
          />
        </div>

        <button type="submit" className="btn" disabled={submitting}>
          {submitting ? 'Creating...' : 'Create Category'}
        </button>
      </form>

      <h3 style={{ marginTop: '40px' }}>Existing Categories</h3>

      {categories.length === 0 ? (
        <p>No seat categories created yet</p>
      ) : (
        <table className="table">
          <thead>
            <tr>
              <th>Category Name</th>
              <th>Total Seats</th>
            </tr>
          </thead>
          <tbody>
            {categories.map(category => (
              <tr key={category.id}>
                <td>{category.name}</td>
                <td>{category.totalSeats}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

export default SeatCategories
