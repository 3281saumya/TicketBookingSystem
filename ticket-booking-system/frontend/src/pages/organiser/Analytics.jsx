import { useState, useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { analyticsAPI } from '../../api/endpoints'
import './OrganiserPages.css'

const Analytics = () => {
  const { id } = useParams()
  const [revenue, setRevenue] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    fetchRevenue()
  }, [id])

  const fetchRevenue = async () => {
    try {
      const response = await analyticsAPI.getEventRevenue(id)
      setRevenue(response.data)
      setError('')
    } catch (err) {
      setError('Failed to load analytics')
    } finally {
      setLoading(false)
    }
  }

  if (loading) return <div className="container"><p>Loading analytics...</p></div>

  return (
    <div className="container">
      <h2>Event Analytics</h2>
      
      {error && <div className="alert alert-error">{error}</div>}

      <div className="analytics-card">
        <h3>Total Revenue</h3>
        <p className="revenue-amount">${revenue || '0.00'}</p>
      </div>
    </div>
  )
}

export default Analytics
