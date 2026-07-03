import './App.css'
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import { useAuth } from './hooks/useAuth'

// Auth Pages
import LoginPage from './pages/auth/LoginPage'
import RegisterPage from './pages/auth/RegisterPage'

// Customer Pages
import CustomerEventsList from './pages/customer/EventsList'
import CustomerEventDetails from './pages/customer/EventDetails'
import CustomerBookingHistory from './pages/customer/BookingHistory'

// Organiser Pages
import OrganiserCreateEvent from './pages/organiser/CreateEvent'
import OrganiserEventsList from './pages/organiser/EventsList'
import OrganiserAnalytics from './pages/organiser/Analytics'

// Admin Pages
import AdminVenues from './pages/admin/Venues'
import AdminCreateVenue from './pages/admin/CreateVenue'
import AdminSeatCategories from './pages/admin/SeatCategories'

// Common Components
import Navigation from './components/Navigation'
import ProtectedRoute from './components/ProtectedRoute'

function App() {
  const { isAuthenticated, user, loading } = useAuth()

  if (loading) {
    return <div>Loading...</div>
  }

  return (
    <Router>
      {isAuthenticated && <Navigation />}
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        {/* Customer Routes */}
        <Route element={<ProtectedRoute roles={['CUSTOMER']} />}>
          <Route path="/customer/events" element={<CustomerEventsList />} />
          <Route path="/customer/event/:id" element={<CustomerEventDetails />} />
          <Route path="/customer/bookings" element={<CustomerBookingHistory />} />
        </Route>

        {/* Organiser Routes */}
        <Route element={<ProtectedRoute roles={['ORGANISER']} />}>
          <Route path="/organiser/events" element={<OrganiserEventsList />} />
          <Route path="/organiser/create-event" element={<OrganiserCreateEvent />} />
          <Route path="/organiser/analytics/:id" element={<OrganiserAnalytics />} />
        </Route>

        {/* Admin Routes */}
        <Route element={<ProtectedRoute roles={['ADMIN']} />}>
          <Route path="/admin/venues" element={<AdminVenues />} />
          <Route path="/admin/create-venue" element={<AdminCreateVenue />} />
          <Route path="/admin/seat-categories/:venueId" element={<AdminSeatCategories />} />
        </Route>

        <Route path="/" element={isAuthenticated ? <Navigate to={`/${user?.role.toLowerCase()}/events`} /> : <Navigate to="/login" />} />
        <Route path="*" element={<Navigate to="/" />} />
      </Routes>
    </Router>
  )
}

export default App
