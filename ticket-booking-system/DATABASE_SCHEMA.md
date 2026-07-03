# Database Schema

## Overview
The Ticket Booking System uses MySQL 8.0 with InnoDB engine for ACID compliance.

## Tables

### roles
```sql
CREATE TABLE roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) UNIQUE NOT NULL
);
```

### users
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(50) NOT NULL,
  last_name VARCHAR(50) NOT NULL,
  active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### user_roles (Many-to-Many)
```sql
CREATE TABLE user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (role_id) REFERENCES roles(id)
);
```

### venues
```sql
CREATE TABLE venues (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  city VARCHAR(50) NOT NULL,
  address VARCHAR(255) NOT NULL,
  total_seats INT NOT NULL,
  active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### seat_categories
```sql
CREATE TABLE seat_categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  total_seats INT NOT NULL,
  venue_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (venue_id) REFERENCES venues(id)
);
```

### seats
```sql
CREATE TABLE seats (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  seat_number VARCHAR(20) NOT NULL,
  status ENUM('AVAILABLE', 'HELD', 'BOOKED', 'CANCELLED') DEFAULT 'AVAILABLE',
  venue_id BIGINT NOT NULL,
  seat_category_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY unique_seat (venue_id, seat_number),
  FOREIGN KEY (venue_id) REFERENCES venues(id),
  FOREIGN KEY (seat_category_id) REFERENCES seat_categories(id)
);
```

### events
```sql
CREATE TABLE events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  description VARCHAR(500),
  event_date_time TIMESTAMP NOT NULL,
  organizer_id BIGINT NOT NULL,
  venue_id BIGINT NOT NULL,
  active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (organizer_id) REFERENCES users(id),
  FOREIGN KEY (venue_id) REFERENCES venues(id),
  INDEX idx_event_date (event_date_time),
  INDEX idx_organizer (organizer_id),
  INDEX idx_venue (venue_id)
);
```

### event_seat_prices
```sql
CREATE TABLE event_seat_prices (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  price DECIMAL(10, 2) NOT NULL,
  event_id BIGINT NOT NULL,
  seat_category_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY unique_event_category (event_id, seat_category_id),
  FOREIGN KEY (event_id) REFERENCES events(id),
  FOREIGN KEY (seat_category_id) REFERENCES seat_categories(id)
);
```

### seat_holds
```sql
CREATE TABLE seat_holds (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  seat_id BIGINT NOT NULL,
  event_id BIGINT NOT NULL,
  hold_expiry_time TIMESTAMP NOT NULL,
  active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (seat_id) REFERENCES seats(id),
  FOREIGN KEY (event_id) REFERENCES events(id),
  INDEX idx_user (user_id),
  INDEX idx_event (event_id),
  INDEX idx_expiry (hold_expiry_time)
);
```

### bookings
```sql
CREATE TABLE bookings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  booking_reference VARCHAR(50) UNIQUE NOT NULL,
  total_price DECIMAL(10, 2) NOT NULL,
  qr_code LONGBLOB,
  user_id BIGINT NOT NULL,
  event_id BIGINT NOT NULL,
  cancelled BOOLEAN DEFAULT FALSE,
  cancelled_at TIMESTAMP NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (event_id) REFERENCES events(id),
  INDEX idx_user (user_id),
  INDEX idx_event (event_id),
  INDEX idx_reference (booking_reference)
);
```

### booking_seats (Many-to-Many)
```sql
CREATE TABLE booking_seats (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  booking_id BIGINT NOT NULL,
  seat_id BIGINT NOT NULL,
  FOREIGN KEY (booking_id) REFERENCES bookings(id),
  FOREIGN KEY (seat_id) REFERENCES seats(id)
);
```

### waitlists
```sql
CREATE TABLE waitlists (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  event_id BIGINT NOT NULL,
  seat_category_id BIGINT NOT NULL,
  queue_position INT NOT NULL,
  offer_expiry_time TIMESTAMP NULL,
  active BOOLEAN DEFAULT TRUE,
  offered BOOLEAN DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (event_id) REFERENCES events(id),
  FOREIGN KEY (seat_category_id) REFERENCES seat_categories(id),
  INDEX idx_event_category (event_id, seat_category_id),
  INDEX idx_user (user_id)
);
```

## Indexes

Key indexes for performance optimization:
- `users(email)` - Fast user lookup
- `events(event_date_time)` - Filter future events
- `events(organizer_id)` - Get organizer's events
- `seat_holds(hold_expiry_time)` - Find expired holds
- `bookings(booking_reference)` - Retrieve booking by reference
- `waitlists(event_id, seat_category_id)` - Get waitlist queue

## Entity Relationships

```
Role -------- User (Many-to-Many)
                |
                |-- Admin
                |-- Organiser -------- Event -------- Venue -------- SeatCategory
                |-- Customer                            |                   |
                                                        |                   |-- Seat
                                                        |                   |-- EventSeatPrice
                                                        |-- SeatHold
                                                        |-- Booking -------- BookingSeat
                                                        |-- Waitlist
```

## Concurrency & Locking

- Pessimistic locking on seat holds and bookings
- Row-level locking for seat status updates
- Transaction isolation level: REPEATABLE READ
- All critical operations wrapped in @Transactional

## Backup & Recovery

Recommended backup strategy:
```bash
mysqldump -u root -p ticket_booking_system > backup.sql
```

Restore from backup:
```bash
mysql -u root -p ticket_booking_system < backup.sql
```
