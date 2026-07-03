import api from '../api/axios'

export const authAPI = {
  login: (email, password) => api.post('/auth/login', { email, password }),
  register: (email, password, firstName, lastName, role) => 
    api.post('/auth/register', { email, password, firstName, lastName, role })
}

export const venueAPI = {
  getAllVenues: () => api.get('/admin/venues'),
  createVenue: (data) => api.post('/admin/venues', data),
  updateVenue: (id, data) => api.put(`/admin/venues/${id}`, data),
  deleteVenue: (id) => api.delete(`/admin/venues/${id}`)
}

export const seatCategoryAPI = {
  getSeatCategories: (venueId) => api.get(`/admin/seat-categories/venue/${venueId}`),
  createSeatCategory: (venueId, data) => api.post(`/admin/seat-categories/venue/${venueId}`, data)
}

export const eventAPI = {
  getAllEvents: () => api.get('/events/all'),
  searchEvents: (keyword) => api.get('/events/search', { params: { keyword } }),
  getEventById: (id) => api.get(`/events/${id}`),
  createEvent: (data) => api.post('/organiser/events', data),
  getOrganizerEvents: () => api.get('/organiser/events'),
  setEventPricing: (eventId, data) => api.post(`/organiser/events/${eventId}/pricing`, data)
}

export const seatAPI = {
  getAvailableSeats: (venueId, categoryId) => 
    api.get('/seats/available', { params: { venueId, categoryId } }),
  getAllSeats: (venueId) => api.get(`/seats/venue/${venueId}`)
}

export const seatHoldAPI = {
  holdSeats: (data) => api.post('/customer/seat-holds', data),
  getUserHolds: () => api.get('/customer/seat-holds'),
  releaseSeat: (id) => api.delete(`/customer/seat-holds/${id}`)
}

export const bookingAPI = {
  createBooking: (data) => api.post('/customer/bookings', data),
  getUserBookings: () => api.get('/customer/bookings'),
  getBookingById: (id) => api.get(`/customer/bookings/${id}`),
  cancelBooking: (id) => api.delete(`/customer/bookings/${id}`)
}

export const waitlistAPI = {
  joinWaitlist: (data) => api.post('/customer/waitlist', data),
  removeFromWaitlist: (eventId, categoryId) => 
    api.delete('/customer/waitlist', { params: { eventId, categoryId } })
}

export const analyticsAPI = {
  getEventRevenue: (eventId) => api.get(`/organiser/analytics/event/${eventId}/revenue`)
}
