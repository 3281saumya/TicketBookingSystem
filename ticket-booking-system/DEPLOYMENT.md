# Deployment Instructions

## Prerequisites

- Java 17 or higher installed
- Node.js 16+ installed
- MySQL 8.0 installed and running
- Git installed

## Backend Deployment

### 1. Production Build

```bash
cd backend
mvn clean package -DskipTests
```

This creates `target/ticket-booking-system-1.0.0.jar`

### 2. Server Setup

#### On Ubuntu/Linux:

```bash
# Create application directory
sudo mkdir -p /opt/ticket-booking
sudo chown $USER:$USER /opt/ticket-booking

# Copy JAR file
cp backend/target/ticket-booking-system-1.0.0.jar /opt/ticket-booking/

# Create application properties
sudo nano /opt/ticket-booking/application-prod.properties
```

#### application-prod.properties

```properties
spring.application.name=ticket-booking-system
spring.profiles.active=prod

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/ticket_booking_system
spring.datasource.username=ticketbooking
spring.datasource.password=SecurePassword123!
spring.jpa.hibernate.ddl-auto=validate

# Server
server.port=8080
server.servlet.context-path=/api

# JWT
jwt.secret=YOUR_VERY_LONG_SECRET_KEY_CHANGE_THIS_IN_PRODUCTION
jwt.expiration=86400000

# Email
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password

# Logging
logging.level.root=WARN
logging.level.com.ticketbooking=INFO
logging.file.name=/var/log/ticket-booking/application.log
logging.file.max-size=10MB
logging.file.max-history=10

# Connection Pool
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
```

### 3. System Service Setup

Create `/etc/systemd/system/ticket-booking.service`:

```ini
[Unit]
Description=Ticket Booking System
After=network.target

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/ticket-booking
ExecStart=/usr/bin/java -jar -Dspring.config.location=file:/opt/ticket-booking/application-prod.properties ticket-booking-system-1.0.0.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### 4. Start Service

```bash
sudo systemctl enable ticket-booking
sudo systemctl start ticket-booking
sudo systemctl status ticket-booking
```

### 5. Nginx Reverse Proxy (Optional)

Install Nginx:
```bash
sudo apt-get install nginx
```

Configure `/etc/nginx/sites-available/ticket-booking`:

```nginx
upstream ticket-booking-backend {
    server localhost:8080;
}

server {
    listen 80;
    server_name your-domain.com;

    # Redirect HTTP to HTTPS (if SSL is configured)
    # return 301 https://$server_name$request_uri;

    location /api {
        proxy_pass http://ticket-booking-backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 90;
    }

    location / {
        proxy_pass http://localhost:3000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

Enable site:
```bash
sudo ln -s /etc/nginx/sites-available/ticket-booking /etc/nginx/sites-enabled/
sudo systemctl restart nginx
```

## Frontend Deployment

### 1. Build Production Bundle

```bash
cd frontend
npm install
npm run build
```

This creates `dist/` folder with static files.

### 2. Deploy to Static Hosting

#### Option A: Nginx on Same Server

```bash
sudo cp -r dist/* /var/www/ticket-booking/
sudo chown -R www-data:www-data /var/www/ticket-booking/
```

Configure Nginx:
```nginx
server {
    listen 80;
    server_name your-domain.com;

    root /var/www/ticket-booking;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080/api;
    }
}
```

#### Option B: AWS S3 + CloudFront

```bash
# Upload to S3
aws s3 sync dist/ s3://your-bucket-name/

# Invalidate CloudFront cache
aws cloudfront create-invalidation --distribution-id YOUR_DIST_ID --paths "/*"
```

#### Option C: Vercel

```bash
# Install Vercel CLI
npm i -g vercel

# Deploy
cd frontend
vercel --prod
```

#### Option D: Netlify

```bash
# Install Netlify CLI
npm i -g netlify-cli

# Deploy
cd frontend
netlify deploy --prod --dir=dist
```

### 3. Environment Configuration

Create `.env.production` in frontend after build:

```
VITE_API_URL=https://your-domain.com/api
VITE_API_TIMEOUT=10000
```

## Database Setup

### 1. Create Database User

```sql
CREATE USER 'ticketbooking'@'localhost' IDENTIFIED BY 'SecurePassword123!';
GRANT ALL PRIVILEGES ON ticket_booking_system.* TO 'ticketbooking'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Create Database

```sql
CREATE DATABASE ticket_booking_system 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci;
```

### 3. Initialize Schema

The Spring Boot application will automatically create tables using Hibernateif `ddl-auto=create` or `ddl-auto=update` is set.

For production, use `ddl-auto=validate` and manually manage schema.

## SSL Certificate Setup

### Using Let's Encrypt with Certbot

```bash
sudo apt-get install certbot python3-certbot-nginx
sudo certbot certonly --nginx -d your-domain.com
```

Update Nginx:
```nginx
listen 443 ssl http2;
ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;
```

## Monitoring & Logging

### Check Logs

```bash
# Backend logs
sudo tail -f /var/log/ticket-booking/application.log

# Nginx logs
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

### Health Check

```bash
# Backend health
curl -I http://localhost:8080/api

# Frontend
curl -I http://localhost:3000
```

## Performance Optimization

### Backend

1. Enable caching headers in properties
2. Use connection pooling (HikariCP configured)
3. Enable Gzip compression
4. Use CDN for static assets

### Frontend

1. Code splitting enabled in Vite
2. Minification automatic
3. Lazy loading for routes
4. Image optimization

## Backup Strategy

### Database Backup (Automated Daily)

```bash
# Create backup script
sudo nano /usr/local/bin/backup-ticket-booking.sh
```

```bash
#!/bin/bash
BACKUP_DIR="/backups/ticket-booking"
DATE=$(date +%Y%m%d_%H%M%S)
mkdir -p $BACKUP_DIR

mysqldump -u ticketbooking -p'SecurePassword123!' ticket_booking_system | \
  gzip > $BACKUP_DIR/ticket_booking_$DATE.sql.gz

# Keep only last 30 days
find $BACKUP_DIR -name "*.gz" -mtime +30 -delete
```

```bash
sudo chmod +x /usr/local/bin/backup-ticket-booking.sh

# Add to crontab
sudo crontab -e
# Add: 0 2 * * * /usr/local/bin/backup-ticket-booking.sh
```

## Troubleshooting

### Application won't start

```bash
# Check logs
sudo journalctl -u ticket-booking -n 50

# Check if port is in use
sudo lsof -i :8080

# Check database connection
mysql -u ticketbooking -p ticket_booking_system -e "SELECT 1"
```

### High memory usage

```bash
# Modify JVM options in service file
ExecStart=/usr/bin/java -Xmx512m -Xms256m -jar ...
```

### Slow queries

1. Enable query logging in MySQL
2. Analyze slow queries
3. Add appropriate indexes

## Scaling Considerations

### Horizontal Scaling

- Use load balancer (AWS ELB, Nginx)
- Deploy multiple backend instances
- Use shared database
- Use Redis for session management

### Vertical Scaling

- Increase server resources
- Optimize JVM heap size
- Database query optimization

## Security Considerations

1. Always use HTTPS in production
2. Rotate JWT secret regularly
3. Implement rate limiting
4. Use strong database passwords
5. Keep dependencies updated
6. Regular security audits
7. Implement WAF (Web Application Firewall)
8. Use environment variables for sensitive data

## Post-Deployment Checks

- ✅ Health check endpoints working
- ✅ Database connectivity verified
- ✅ Authentication/Login working
- ✅ Email notifications sending
- ✅ QR code generation working
- ✅ File uploads working
- ✅ SSL certificate valid
- ✅ Performance acceptable
- ✅ Logging configured
- ✅ Backup automated
