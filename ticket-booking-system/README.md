# Ticket Booking System

A complete ticket booking system built with React and Spring Boot, featuring role-based access control for Admin, Organiser, and Customer roles.

## Features

### Admin
- Manage venues
- Create and manage seat categories
- View all system data

### Organiser
- Register and login
- Create and manage events
- Select venues for events
- Set seat categories and pricing
- View booking summary and revenue per event
- View event analytics

### Customer
- Register and login
- Browse and search events
- View seat maps with real-time availability
- Hold seats (10-minute TTL)
- Book seats with automatic QR code generation
- View booking history
- Cancel bookings
- Join waitlist for fully booked events

### Key Features
- JWT-based authentication
- Role-Based Access Control (RBAC)
- Configurable seat hold TTL (default 10 minutes)
- Automatic seat hold expiry with scheduler
- Concurrency control for seat bookings
- Waitlist management with automatic offers
- Email notifications for bookings and waitlist offers
- QR code generation for bookings
- Responsive UI

## Tech Stack

### Backend
- Spring Boot 3.1.5
- Spring Security with JWT
- Spring Data JPA
- Hibernate
- MySQL 8.0
- Maven

### Frontend
- React 18.2
- React Router 6
- Axios for API calls
- Vite for build tool
- CSS3

### Additional Libraries
- ZXing for QR code generation
- JavaMail for email notifications
- JWT (io.jsonwebtoken) for token management

## Project Structure

```
ticket-booking-system/
├── backend/
│   ├── src/main/java/com/ticketbooking/
│   │   ├── config/              (Configuration classes)
│   │   ├── controller/          (REST Controllers)
│   │   ├── dto/                 (Data Transfer Objects)
│   │   ├── entity/              (JPA Entities)
│   │   ├── repository/          (JPA Repositories)
│   │   ├── security/            (Security configuration)
│   │   ├── service/             (Business logic)
│   │   ├── util/                (Utility classes)
│   │   └── TicketBookingSystemApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── api/                 (API endpoints and axios setup)
│   │   ├── components/          (Reusable components)
│   │   ├── hooks/               (Custom React hooks)
│   │   ├── pages/
│   │   │   ├── admin/           (Admin pages)
│   │   │   ├── auth/            (Authentication pages)
│   │   │   ├── customer/        (Customer pages)
│   │   │   └── organiser/       (Organiser pages)
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── index.css
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
└── README.md
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Backend Setup

1. **Create MySQL Database**
```sql
CREATE DATABASE ticket_booking_system;
```

2. **Configure Database Connection**

Edit `backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ticket_booking_system
spring.datasource.username=root
spring.datasource.password=your_password
```

3. **Configure Email Service** (Optional)

For email notifications, add your Gmail credentials:
```properties
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

4. **Build and Run Backend**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Backend will start at `http://localhost:8080`

### Frontend Setup

1. **Install Dependencies**
```bash
cd frontend
npm install
```

2. **Run Development Server**
```bash
npm run dev
```

Frontend will start at `http://localhost:3000`

3. **Build for Production**
```bash
npm run build
```

## Database Schema

### Key Tables
- `users` - User accounts (Admin, Organiser, Customer)
- `roles` - User roles
- `venues` - Event venues
- `seat_categories` - Seat classifications (VIP, Standard, etc.)
- `seats` - Individual seats with status
- `events` - Event details
- `event_seat_prices` - Pricing for each seat category per event
- `seat_holds` - Temporary seat reservations
- `bookings` - Confirmed ticket bookings
- `booking_seats` - Many-to-many relationship for bookings
- `waitlists` - Waitlist queue for events

## API Documentation

### Authentication Endpoints
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Admin Endpoints
- `GET /api/admin/venues` - Get all venues
- `POST /api/admin/venues` - Create venue
- `PUT /api/admin/venues/{id}` - Update venue
- `DELETE /api/admin/venues/{id}` - Delete venue
- `POST /api/admin/seat-categories/venue/{venueId}` - Create seat category
- `GET /api/admin/seat-categories/venue/{venueId}` - Get seat categories

### Organiser Endpoints
- `POST /api/organiser/events` - Create event
- `GET /api/organiser/events` - Get organiser's events
- `POST /api/organiser/events/{eventId}/pricing` - Set event pricing
- `GET /api/organiser/analytics/event/{eventId}/revenue` - Get event revenue

### Customer Endpoints
- `GET /api/events/all` - Get all active events
- `GET /api/events/search` - Search events
- `GET /api/events/{id}` - Get event details
- `GET /api/seats/available` - Get available seats
- `POST /api/customer/seat-holds` - Hold seats
- `GET /api/customer/seat-holds` - Get user's seat holds
- `DELETE /api/customer/seat-holds/{id}` - Release seat hold
- `POST /api/customer/bookings` - Create booking
- `GET /api/customer/bookings` - Get user's bookings
- `DELETE /api/customer/bookings/{id}` - Cancel booking
- `POST /api/customer/waitlist` - Join waitlist
- `DELETE /api/customer/waitlist` - Leave waitlist

## Seat Hold Logic

- Default TTL: 10 minutes (configurable)
- Automatic release: Scheduler checks every 1 minute for expired holds
- Status updates: Seat status changes from AVAILABLE → HELD → BOOKED/CANCELLED
- Duplicate prevention: Two users cannot hold the same seat simultaneously

## Concurrency Control

- Database-level transaction handling with pessimistic locking
- JPA optimistic locking on sensitive entities
- Transactional annotation on all critical operations
- Prevents double booking and seat conflicts

## Waitlist Management

- Queue-based: FIFO queue per event-category combination
- Automatic offers: When seats become available after cancellation
- Time-limited: 5-minute window to accept offer
- Email notifications: Automated offer emails to waitlisted users
- Automatic progression: Next user in queue is automatically offered

## Running the Application

### Terminal 1 - Backend
```bash
cd backend
mvn spring-boot:run
```

### Terminal 2 - Frontend
```bash
cd frontend
npm run dev
```

### Access Application
- Frontend: `http://localhost:3000`
- API: `http://localhost:8080/api`

## Test Credentials

### Admin
- Email: `admin@example.com`
- Password: `admin123`

### Organiser
- Email: `organiser@example.com`
- Password: `organiser123`

### Customer
- Email: `customer@example.com`
- Password: `customer123`

## Deployment

### Backend Deployment (AWS/Azure/Heroku)

1. Build production package:
```bash
cd backend
mvn clean package -DskipTests
```

2. Configure environment variables for database and email

3. Deploy JAR file to your server

### Frontend Deployment (Vercel/Netlify/AWS S3)

1. Build optimized frontend:
```bash
cd frontend
npm run build
```

2. Deploy the `dist` folder to your hosting service

3. Update API base URL in production build

## Troubleshooting

### Port Already in Use
- Backend: Change `server.port` in application.properties
- Frontend: Change port in vite.config.js

### Database Connection Issues
- Verify MySQL is running
- Check credentials in application.properties
- Ensure database exists

### Email Notifications Not Working
- Enable "Less secure app access" in Gmail settings
- Use app-specific password for Gmail
- Check email configuration in application.properties

## Contributing

This is an educational project. For modifications:
1. Follow Spring Boot best practices
2. Keep code modular and testable
3. Maintain security standards
4. Document API changes

## License

This project is for educational purposes.
