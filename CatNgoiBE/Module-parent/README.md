# TNTT Management System

Hê thô'ng qua'n lý Thánh Lè Thánh Thê (TNTT) vó'i kiê'n tru'c Multi-Module Spring Boot

## Overview

Dây' là hê thô'ng qua'n lý TNTT hoàn chi?nh bao gô'm:
- **Authentication & Authorization** vó'i JWT, OTP, Redis
- **Student Management** vó'i QR Code attendance
- **Class Management** và Enrollment
- **Rate Limiting** và Security features
- **Multi-Module Architecture** theo tiêu chuâ'n enterprise

## Architecture

### Module Structure

```
Module-parent/
|-- common/          # Shared logic (Exception, DTO, Enums, Utils)
|-- core/            # Infrastructure (Redis, Rate Limiting)
|-- auth/            # Authentication & Authorization
|-- tntt/            # Business logic (Students, Classes, Attendance)
|-- application/     # Main application & Configuration
```

### Technology Stack

- **Spring Boot 3.5.13**
- **Spring Security 6.x**
- **Spring Data JPA**
- **Redis** (Rate limiting, Token blacklist, OTP)
- **JWT** (Authentication)
- **H2 Database** (In-memory)
- **Maven** (Multi-module build)
- **Lombok** (Code generation)

## Features

### Module Auth - Authentication System

#### Authentication Flow
- **Login** vó'i username/password
- **JWT Access Token** (1 hour) + **Refresh Token** (7 days)
- **Password Hashing** vó'i BCrypt
- **Failed Login Attempts** tracking (>5 times = LOCKED)
- **Token Blacklist** (Redis)

#### Registration Flow
- **Email + Password** registration
- **OTP Verification** (6 digits, 5 minutes TTL)
- **Anti-spam OTP** (Rate limiting: 3 requests/hour, 60s cooldown)
- **Email Notifications** (SMTP)

#### Security Features
- **Role-based Authorization** (ADMIN, GLV, USER)
- **Rate Limiting** (Login brute-force protection)
- **Token Refresh** mechanism
- **Logout** vó'i token blacklist

### Module Core - Infrastructure

#### Redis Service
- **Generic Redis operations** (set, get, delete, expire)
- **TTL management**
- **Connection pooling**

#### Rate Limiting Service
- **Login rate limiting** (5 attempts/hour)
- **OTP rate limiting** (3 requests/hour, 60s cooldown)
- **General purpose rate limiting**

### Module TNTT - Business Logic

#### Student Management
- **Create/Update/Delete** students
- **Unique Student Code** generation (STU+date+random)
- **QR Code** generation (UUID-based)
- **Status management** (ACTIVE, INACTIVE, GRADUATED)
- **Search & Pagination**

#### Attendance System
- **Manual attendance** recording
- **QR Code attendance** scanning
- **Attendance status** (PRESENT, ABSENT, LATE, EXCUSED)
- **Daily attendance** tracking
- **Attendance statistics**

#### Class Management
- **Class creation** vó'i grade levels
- **Academic year** management
- **Student enrollment**
- **Class capacity** limits

## Quick Start

### Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **Redis Server** (localhost:6379)
- **SMTP Server** (for OTP emails)

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd Module-parent
```

2. **Build the project**
```bash
mvn clean install
```

3. **Configure Redis**
```bash
# Start Redis server
redis-server
```

4. **Configure Email** (optional)
```yaml
# application.yml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password
```

5. **Run the application**
```bash
cd application
mvn spring-boot:run
```

### Default Users

| Username | Password | Role |
|----------|----------|------|
| admin | password | ADMIN |
| glv1 | password | GLV |
| user1 | password | USER |

## API Documentation

### Authentication Endpoints

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password"
}
```

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "email": "user@example.com",
  "password": "password123"
}
```

#### Verify OTP
```http
POST /api/auth/verify-otp
Content-Type: application/json

{
  "email": "user@example.com",
  "otp": "123456"
}
```

#### Refresh Token
```http
POST /api/auth/refresh-token
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### Logout
```http
POST /api/auth/logout
Authorization: Bearer <access_token>
```

### Student Management Endpoints

#### Create Student
```http
POST /api/students
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "fullName": "Nguyen Van A",
  "dateOfBirth": "2010-01-01",
  "parentPhone": "0123456789",
  "parentEmail": "parent@example.com",
  "address": "123 Street, City"
}
```

#### Get Students
```http
GET /api/students?page=0&size=10&status=ACTIVE&keyword=nguyen
Authorization: Bearer <access_token>
```

#### Update Student
```http
PUT /api/students/{id}
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "fullName": "Nguyen Van B",
  "status": "ACTIVE"
}
```

### Attendance Endpoints

#### Record Attendance (Manual)
```http
POST /api/attendance
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "studentId": 1,
  "status": "PRESENT",
  "notes": "On time"
}
```

#### Record Attendance (QR Code)
```http
POST /api/attendance/qr
Authorization: Bearer <access_token>
Content-Type: application/json

{
  "qrCode": "AB12CD34EF56GH78IJ90KL12MN34OP56"
}
```

#### Get Attendance by Student
```http
GET /api/attendance/student/{studentId}?startDate=2024-01-01&endDate=2024-12-31
Authorization: Bearer <access_token>
```

## Configuration

### Application Configuration

```yaml
# application.yml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:mem:tnttdb
    username: sa
    password: password
  
  redis:
    host: localhost
    port: 6379
  
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com
    password: your-app-password

# JWT Configuration
jwt:
  secret: mySecretKey123456789012345678901234567890
  access-token-expiration: 3600  # 1 hour
  refresh-token-expiration: 604800  # 7 days

# OTP Configuration
otp:
  ttl: 300  # 5 minutes
  length: 6
```

## Security

### Authentication Flow
1. **Login** -> Validate credentials -> Generate JWT tokens
2. **API Request** -> JWT Filter -> Token validation -> Authorization
3. **Logout** -> Token blacklist -> Cleanup

### Rate Limiting
- **Login**: 5 failed attempts per hour
- **OTP**: 3 requests per hour, 60s cooldown
- **General**: Configurable limits

### Role-based Access Control
- **ADMIN**: Full access
- **GLV** (Giáo Lý Viên): Student management, attendance
- **USER**: Read-only access

## Development

### Module Dependencies

```
application
  |-- tntt
  |-- auth
  |-- core
  |-- common
```

### Running Tests
```bash
mvn test
```

### Building for Production
```bash
mvn clean package -Pprod
```

## Database Schema

### Users Table
- `id`, `username`, `password`, `email`
- `status` (ACTIVE, LOCKED, DISABLED)
- `role` (ADMIN, GLV, USER)
- `failed_login_attempts`, `locked_until`

### Students Table
- `id`, `student_code`, `qr_code`, `full_name`
- `date_of_birth`, `parent_phone`, `parent_email`
- `status` (ACTIVE, INACTIVE, GRADUATED)

### Attendance Table
- `id`, `student_id`, `attendance_date`
- `status` (PRESENT, ABSENT, LATE, EXCUSED)
- `check_in_time`, `notes`, `recorded_by`

## Troubleshooting

### Common Issues

1. **Redis Connection Failed**
   - Ensure Redis server is running on localhost:6379
   - Check Redis configuration in application.yml

2. **Email Not Sending**
   - Verify SMTP credentials
   - Check network connectivity
   - Enable "Less secure apps" in Gmail settings

3. **JWT Token Invalid**
   - Check JWT secret configuration
   - Verify token expiration time
   - Ensure token is not blacklisted

4. **OTP Not Working**
   - Check Redis connection
   - Verify email configuration
   - Check OTP TTL settings

## Contributing

1. Fork the repository
2. Create feature branch
3. Make changes
4. Add tests
5. Submit pull request

## License

This project is licensed under the MIT License.

## Support

For support and questions, please contact the development team.

---

**Note**: This is a production-ready system with enterprise-level security features. Please ensure proper configuration before deploying to production.
