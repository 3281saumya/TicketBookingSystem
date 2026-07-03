# API Documentation

## Base URL
All API endpoints are prefixed with `/api/`

## Authentication

### Login
```
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGc...",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

### Register
```
POST /auth/register
Content-Type: application/json

{
  "email": "newuser@example.com",
  "password": "password123",
  "firstName": "Jane",
  "lastName": "Doe",
  "role": "CUSTOMER"
}

Response:
{
  "token": "eyJhbGc...",
  "email": "newuser@example.com",
  "firstName": "Jane",
  "lastName": "Doe",
  "role": "CUSTOMER"
}
```

## Venue Management (Admin Only)

### Get All Venues
```
GET /admin/venues
Authorization: Bearer {token}

Response:
[
  {
    "id": 1,
    "name": "Grand Theater",
    "city": "New York",
    "address": "123 Broadway",
    "totalSeats": 500
  }
]
```

### Create Venue
```
POST /admin/venues
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Grand Theater",
  "city": "New York",
  "address": "123 Broadway",
  "totalSeats": 500
}
```

### Update Venue
```
PUT /admin/venues/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Grand Theater",
  "city": "New York",
  "address": "123 Broadway",
  "totalSeats": 550
}
```

### Delete Venue
```
DELETE /admin/venues/{id}
Authorization: Bearer {token}
```

## Seat Category Management (Admin Only)

### Get Seat Categories for Venue
```
GET /admin/seat-categories/venue/{venueId}
Authorization: Bearer {token}

Response:
[
  {
    "id": 1,
    "name": "VIP",
    "totalSeats": 100
  }
]
```

### Create Seat Category
```
POST /admin/seat-categories/venue/{venueId}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "VIP",
  "totalSeats": 100
}
```

## Event Management (Organiser)

### Create Event
```
POST /organiser/events
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Concert 2024",
  "description": "Live music concert",
  "eventDateTime": "2024-12-25T19:00:00",
  "venueId": 1
}

Response:
{
  "id": 1,
  "title": "Concert 2024",
  "description": "Live music concert",
  "eventDateTime": "2024-12-25T19:00:00",
  "venueId": 1,
  "venueName": "Grand Theater",
  "seatPrices": []
}
```

### Set Event Pricing
```
POST /organiser/events/{eventId}/pricing
Authorization: Bearer {token}
Content-Type: application/json

[
  {
    "seatCategoryId": 1,
    "price": 150.00
  },
  {
    "seatCategoryId": 2,
    "price": 100.00
  }
]
```

### Get Organiser's Events
```
GET /organiser/events
Authorization: Bearer {token}

Response:
[
  {
    "id": 1,
    "title": "Concert 2024",
    "description": "Live music concert",
    "eventDateTime": "2024-12-25T19:00:00",
    "venueId": 1,
    "venueName": "Grand Theater",
    "seatPrices": [
      {
        "categoryId": 1,
        "categoryName": "VIP",
        "price": 150.00
      }
    ]
  }
]
```

## Event Browsing (Customer)

### Get All Active Events
```
GET /events/all

Response:
[
  {
    "id": 1,
    "title": "Concert 2024",
    ...
  }
]
```

### Search Events
```
GET /events/search?keyword=concert

Response:
[
  {
    "id": 1,
    "title": "Concert 2024",
    ...
  }
]
```

### Get Event Details
```
GET /events/{id}

Response:
{
  "id": 1,
  "title": "Concert 2024",
  "description": "Live music concert",
  "eventDateTime": "2024-12-25T19:00:00",
  "venueId": 1,
  "venueName": "Grand Theater",
  "seatPrices": [...]
}
```

## Seat Management

### Get Available Seats
```
GET /seats/available?venueId={venueId}&categoryId={categoryId}

Response:
[
  {
    "id": 1,
    "seatNumber": "A1",
    "status": "AVAILABLE",
    "categoryName": "VIP"
  }
]
```

### Get All Seats for Venue
```
GET /seats/venue/{venueId}

Response:
[
  {
    "id": 1,
    "seatNumber": "A1",
    "status": "AVAILABLE",
    "categoryName": "VIP"
  }
]
```

## Seat Hold Management (Customer)

### Hold Seats
```
POST /customer/seat-holds
Authorization: Bearer {token}
Content-Type: application/json

{
  "eventId": 1,
  "seatIds": [1, 2]
}

Response:
[
  {
    "id": 1,
    "seatId": 1,
    "seatNumber": "A1",
    "holdExpiryTime": "2024-12-25T19:10:00"
  }
]
```

### Get User's Seat Holds
```
GET /customer/seat-holds
Authorization: Bearer {token}

Response:
[
  {
    "id": 1,
    "seatId": 1,
    "seatNumber": "A1",
    "holdExpiryTime": "2024-12-25T19:10:00"
  }
]
```

### Release Seat Hold
```
DELETE /customer/seat-holds/{holdId}
Authorization: Bearer {token}
```

## Booking Management (Customer)

### Create Booking
```
POST /customer/bookings
Authorization: Bearer {token}
Content-Type: application/json

{
  "eventId": 1,
  "seatIds": [1, 2]
}

Response:
{
  "id": 1,
  "bookingReference": "BK-1234567890-abc1234",
  "totalPrice": 250.00,
  "eventTitle": "Concert 2024",
  "bookingDate": "2024-12-25T18:55:00",
  "seatNumbers": ["A1", "A2"],
  "qrCodeBase64": "iVBORw0KGgoAAAANSUhEUg..."
}
```

### Get User's Bookings
```
GET /customer/bookings
Authorization: Bearer {token}

Response:
[
  {
    "id": 1,
    "bookingReference": "BK-1234567890-abc1234",
    "totalPrice": 250.00,
    "eventTitle": "Concert 2024",
    "bookingDate": "2024-12-25T18:55:00",
    "seatNumbers": ["A1", "A2"],
    "qrCodeBase64": "..."
  }
]
```

### Cancel Booking
```
DELETE /customer/bookings/{bookingId}
Authorization: Bearer {token}
```

## Waitlist Management (Customer)

### Join Waitlist
```
POST /customer/waitlist
Authorization: Bearer {token}
Content-Type: application/json

{
  "eventId": 1,
  "seatCategoryId": 1
}
```

### Leave Waitlist
```
DELETE /customer/waitlist?eventId={eventId}&categoryId={categoryId}
Authorization: Bearer {token}
```

## Analytics (Organiser)

### Get Event Revenue
```
GET /organiser/analytics/event/{eventId}/revenue
Authorization: Bearer {token}

Response:
15000.00
```

## Error Responses

### 400 Bad Request
```json
{
  "message": "Invalid request data",
  "timestamp": "2024-12-25T18:55:00"
}
```

### 401 Unauthorized
```json
{
  "message": "Unauthorized access",
  "timestamp": "2024-12-25T18:55:00"
}
```

### 403 Forbidden
```json
{
  "message": "Access denied",
  "timestamp": "2024-12-25T18:55:00"
}
```

### 404 Not Found
```json
{
  "message": "Resource not found",
  "timestamp": "2024-12-25T18:55:00"
}
```

### 500 Internal Server Error
```json
{
  "message": "Internal server error",
  "timestamp": "2024-12-25T18:55:00"
}
```
