# Backend API Documentation - TNTT Management System
**Dành cho Flutter Frontend Team**

---

## 📋 Table of Contents
1. [Overview](#overview)
2. [Authentication & Security](#authentication--security)
3. [API Endpoints](#api-endpoints)
4. [Request/Response Models](#requestresponse-models)
5. [Error Handling](#error-handling)
6. [Important Notes](#important-notes)

---

## Overview

**Base URL:** `http://localhost:8080` (cần cấu hình theo môi trường)

**Authentication:** JWT Bearer Token

**Content-Type:** `application/json`

---

## Authentication & Security

### 🔐 Authentication Flow

#### 1. Login (Public)
```http
POST /api/auth/login
```

**Request Body:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Response:**
```json
{
  "success": true,
  "message": "string",
  "data": {
    "accessToken": "string",
    "refreshToken": "string"
  }
}
```

**Note:** 
- Access token expires in 1 hour
- Refresh token expires in 7 days
- Store refresh token securely (SharedPreferences/SecureStorage)

---

#### 2. Register (Public - OTP Flow)
```http
POST /api/auth/register
```

**Request Body:**
```json
{
  "username": "string (3-50 chars)",
  "email": "string (valid email)",
  "password": "string (min 6 chars)"
}
```

**Response:**
```json
{
  "success": true,
  "message": "OTP sent to your email for verification",
  "data": "OTP sent"
}
```

**Note:** 
- OTP được gửi qua email
- OTP có hiệu lực trong 5 phút
- User chưa được tạo cho đến khi verify OTP

---

#### 3. Verify OTP (Public)
```http
POST /api/auth/verify-otp
```

**Request Body:**
```json
{
  "email": "string",
  "otp": "string (6 digits)"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User created successfully",
  "data": "string"
}
```

---

#### 4. Resend OTP (Public)
```http
POST /api/auth/resend-otp?email=string
```

**Response:**
```json
{
  "success": true,
  "message": "OTP resent successfully",
  "data": "string"
}
```

**Note:** Có cooldown 60 giây giữa các lần gửi OTP

---

#### 5. Refresh Token (Public)
```http
POST /api/auth/refresh-token
```

**Request Body:**
```json
{
  "refreshToken": "string"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Token refreshed successfully",
  "data": {
    "accessToken": "string",
    "refreshToken": "string"
  }
}
```

---

#### 6. Logout (Requires Authentication)
```http
POST /api/auth/logout
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:**
```json
{
  "success": true,
  "message": "Logout successful",
  "data": "string"
}
```

**Note:** Token được thêm vào blacklist

---

#### 7. Change Password (Requires Authentication)
```http
POST /api/auth/change-password
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "currentPassword": "string",
  "newPassword": "string (min 6 chars)"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Password changed successfully",
  "data": "string"
}
```

---

#### 8. Create User (Requires ADMIN Role)
```http
POST /api/auth/create-user
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "username": "string (3-50 chars)",
  "email": "string",
  "password": "string (min 6 chars)",
  "role": "USER | ADMIN"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User created successfully",
  "data": "string"
}
```

---

### 🛡️ Security Changes (Important!)

#### Endpoint Restrictions
Các endpoints sau đây **CÓ THỂ TRUY CẬP KHÔNG CẦN TOKEN**:
- `POST /api/auth/login`
- `POST /api/auth/register`
- `POST /api/auth/verify-otp`
- `POST /api/auth/resend-otp`
- `POST /api/auth/refresh-token`

Các endpoints khác **CẦN AUTHENTICATION**:
- `POST /api/auth/logout`
- `POST /api/auth/change-password`

Các endpoints cần **ADMIN ROLE**:
- `POST /api/auth/create-user`
- `DELETE /api/classes/{id}`
- `DELETE /api/students/{id}`
- `DELETE /api/glv/{id}`

---

## API Endpoints

### 👨‍🎓 Student Management

#### Get All Students (Public)
```http
GET /api/students
```

**Query Parameters:**
- `status` (optional): `ACTIVE | INACTIVE`
- `page` (default: 0)
- `size` (default: 10)

**Response:**
```json
{
  "success": true,
  "message": "string",
  "data": {
    "content": [
      {
        "id": "number",
        "studentCode": "string",
        "firstName": "string",
        "lastName": "string",
        "dateOfBirth": "YYYY-MM-DD",
        "phoneNumber": "string",
        "address": "string",
        "className": "string",
        "status": "ACTIVE | INACTIVE",
        "qrCode": "string"
      }
    ],
    "totalElements": "number",
    "totalPages": "number",
    "size": "number",
    "number": "number"
  }
}
```

---

#### Get Student by ID (Public)
```http
GET /api/students/{id}
```

**Response:**
```json
{
  "success": true,
  "message": "string",
  "data": {
    "id": "number",
    "studentCode": "string",
    "firstName": "string",
    "lastName": "string",
    "dateOfBirth": "YYYY-MM-DD",
    "phoneNumber": "string",
    "address": "string",
    "className": "string",
    "status": "ACTIVE | INACTIVE",
    "qrCode": "string"
  }
}
```

---

#### Get Student by Code (Public)
```http
GET /api/students/code/{studentCode}
```

**Response:** Same as Get Student by ID

---

#### Create Student (Requires ADMIN or GLV Role)
```http
POST /api/students
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "studentCode": "string",
  "firstName": "string",
  "lastName": "string",
  "dateOfBirth": "YYYY-MM-DD",
  "phoneNumber": "string",
  "address": "string",
  "className": "string"
}
```

**Response:** Same as Get Student by ID

---

#### Update Student (Requires ADMIN or GLV Role)
```http
PUT /api/students/{id}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "studentCode": "string",
  "firstName": "string",
  "lastName": "string",
  "dateOfBirth": "YYYY-MM-DD",
  "phoneNumber": "string",
  "address": "string",
  "className": "string",
  "status": "ACTIVE | INACTIVE"
}
```

**Response:** Same as Get Student by ID

---

#### Delete Student (Requires ADMIN Role)
```http
DELETE /api/students/{id}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:**
```json
{
  "success": true,
  "message": "Student deleted successfully",
  "data": "string"
}
```

---

#### Search Students (Public)
```http
GET /api/students/search
```

**Query Parameters:**
- `keyword` (optional): search in name, code, phone
- `status` (optional): `ACTIVE | INACTIVE`
- `page` (default: 0)
- `size` (default: 10)

**Response:** Same as Get All Students

---

### 📚 Class Management

#### Get All Classes (Public)
```http
GET /api/classes
```

**Query Parameters:**
- `academicYear` (optional): e.g., "2023-2024"
- `gradeLevel` (optional): e.g., 6, 7, 8, 9, 10, 11, 12
- `page` (default: 0)
- `size` (default: 10)

**Response:**
```json
{
  "success": true,
  "message": "string",
  "data": {
    "content": [
      {
        "id": "number",
        "className": "string",
        "academicYear": "string",
        "gradeLevel": "number",
        "leaderGlvId": "number"
      }
    ],
    "totalElements": "number",
    "totalPages": "number",
    "size": "number",
    "number": "number"
  }
}
```

---

#### Get Class by ID (Public)
```http
GET /api/classes/{id}
```

**Response:** Same as Get All Classes (single object)

---

#### Create Class (Requires ADMIN or GLV Role)
```http
POST /api/classes
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "className": "string",
  "academicYear": "string",
  "gradeLevel": "number",
  "leaderGlvId": "number"
}
```

**Response:** Same as Get Class by ID

---

#### Update Class (Requires ADMIN or GLV Role)
```http
PUT /api/classes/{id}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "className": "string",
  "academicYear": "string",
  "gradeLevel": "number",
  "leaderGlvId": "number"
}
```

**Response:** Same as Get Class by ID

---

#### Delete Class (Requires ADMIN Role)
```http
DELETE /api/classes/{id}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:**
```json
{
  "success": true,
  "message": "Class deleted successfully",
  "data": "string"
}
```

---

#### Search Classes (Public)
```http
GET /api/classes/search
```

**Query Parameters:**
- `academicYear` (optional)
- `gradeLevel` (optional)
- `keyword` (optional): search in className
- `page` (default: 0)
- `size` (default: 10)

**Response:** Same as Get All Classes

---

#### Get Class GLVs (Requires ADMIN or GLV Role)
```http
GET /api/classes/{id}/glv
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:**
```json
{
  "success": true,
  "message": "string",
  "data": [
    {
      "id": "number",
      "christianName": "string",
      "fullName": "string",
      "phoneNumber": "string",
      "position": "MAIN_TEACHER | ASSISTANT | COORDINATOR",
      "responsibleClass": "string",
      "responsibleSubject": "string",
      "isLeader": "boolean"
    }
  ]
}
```

---

#### Get Class Leader (Requires ADMIN or GLV Role)
```http
GET /api/classes/{id}/leader
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:** Same as GLV object (single)

---

### 👨‍🏫 GLV (Giáo Lý Viên) Management

#### Get All GLVs (Requires ADMIN or GLV Role)
```http
GET /api/glv
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Query Parameters:**
- `page` (default: 0)
- `size` (default: 10)

**Response:**
```json
{
  "success": true,
  "message": "string",
  "data": [
    {
      "id": "number",
      "christianName": "string",
      "fullName": "string",
      "phoneNumber": "string",
      "position": "MAIN_TEACHER | ASSISTANT | COORDINATOR",
      "responsibleClass": "string",
      "responsibleSubject": "string",
      "isLeader": "boolean"
    }
  ]
}
```

---

#### Get GLV by ID (Requires ADMIN or GLV Role)
```http
GET /api/glv/{id}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:** Same as GLV object (single)

---

#### Create GLV (Requires ADMIN or GLV Role)
```http
POST /api/glv
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "christianName": "string",
  "fullName": "string",
  "phoneNumber": "string",
  "position": "MAIN_TEACHER | ASSISTANT | COORDINATOR",
  "responsibleClass": "string",
  "responsibleSubject": "string",
  "isLeader": "boolean"
}
```

**Response:** Same as GLV object

---

#### Update GLV (Requires ADMIN or GLV Role)
```http
PUT /api/glv/{id}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:** Same as Create GLV

**Response:** Same as GLV object

---

#### Delete GLV (Requires ADMIN Role)
```http
DELETE /api/glv/{id}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:**
```json
{
  "success": true,
  "message": "GLV deleted successfully",
  "data": "string"
}
```

---

#### Get GLVs by Position (Requires ADMIN or GLV Role)
```http
GET /api/glv/position/{position}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameter:** `position` = `MAIN_TEACHER | ASSISTANT | COORDINATOR`

**Response:** Array of GLV objects

---

#### Get GLVs by Class (Requires ADMIN or GLV Role)
```http
GET /api/glv/class/{className}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:** Array of GLV objects

---

#### Get Leader by Class (Requires ADMIN or GLV Role)
```http
GET /api/glv/class/{className}/leader
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:** Single GLV object

---

#### Search GLV (Requires ADMIN or GLV Role)
```http
GET /api/glv/search
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Query Parameter:** `keyword` - search in name, phone

**Response:** Array of GLV objects

---

#### Get All Leaders (Requires ADMIN or GLV Role)
```http
GET /api/glv/leaders
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Response:** Array of GLV objects (only leaders)

---

### 📊 Attendance Management

#### Record Attendance (Requires ADMIN or GLV Role)
```http
POST /api/attendance
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "studentId": "number (required)",
  "status": "PRESENT | ABSENT | LATE | EXCUSED (required)",
  "notes": "string (optional)"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Attendance recorded successfully",
  "data": {
    "id": "number",
    "student": {
      "id": "number",
      "studentCode": "string",
      "firstName": "string",
      "lastName": "string"
    },
    "attendanceDate": "YYYY-MM-DD",
    "status": "PRESENT | ABSENT | LATE | EXCUSED",
    "notes": "string"
  }
}
```

**Note:** 
- Không thể điểm danh 2 lần cho cùng student trong cùng ngày
- Race condition đã được xử lý - nếu 2 request cùng lúc sẽ trả về attendance đã tồn tại

---

#### Record Batch Attendance (Requires ADMIN or GLV Role)
```http
POST /api/attendance/batch
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
[
  {
    "studentId": "number",
    "status": "PRESENT | ABSENT | LATE | EXCUSED",
    "notes": "string"
  }
]
```

**Response:** Array of Attendance objects

---

#### Record Attendance by QR Code (Requires Authentication)
```http
POST /api/attendance/qr
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Request Body:**
```json
{
  "qrCode": "string"
}
```

**Response:** Same as Record Attendance

**Note:** 
- Student được điểm danh tự động với status = PRESENT
- Nếu đã điểm danh trong ngày sẽ trả về attendance đã tồn tại

---

#### Get Student Attendance (Public)
```http
GET /api/attendance/student/{studentId}
```

**Query Parameters:**
- `startDate` (optional): YYYY-MM-DD
- `endDate` (optional): YYYY-MM-DD

**Response:** Array of Attendance objects

---

#### Get Attendance by Date (Requires ADMIN or GLV Role)
```http
GET /api/attendance/date/{date}
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Path Parameter:** `date` = YYYY-MM-DD

**Response:** Array of Attendance objects

---

#### Search Attendance (Requires ADMIN or GLV Role)
```http
GET /api/attendance/search
```

**Headers:**
```
Authorization: Bearer {accessToken}
```

**Query Parameters:**
- `studentId` (optional)
- `startDate` (optional): YYYY-MM-DD
- `endDate` (optional): YYYY-MM-DD
- `status` (optional): `PRESENT | ABSENT | LATE | EXCUSED`
- `page` (default: 0)
- `size` (default: 10)

**Response:** Paginated Attendance objects

---

#### Get Attendance Stats (Public)
```http
GET /api/attendance/stats/{studentId}
```

**Query Parameters:**
- `startDate` (required): YYYY-MM-DD
- `endDate` (required): YYYY-MM-DD

**Response:**
```json
{
  "success": true,
  "message": "Attendance count retrieved successfully",
  "data": "number (count of PRESENT attendance)"
}
```

---

## Request/Response Models

### ApiResponse Structure
```json
{
  "success": "boolean",
  "message": "string",
  "data": "any (object, array, string, number, or null)"
}
```

### Role Enum
- `USER`
- `ADMIN`

### UserStatus Enum
- `ACTIVE`
- `DISABLED`
- `LOCKED`

### StudentStatus Enum
- `ACTIVE`
- `INACTIVE`

### TeacherPosition Enum
- `MAIN_TEACHER`
- `ASSISTANT`
- `COORDINATOR`

### AttendanceStatus Enum
- `PRESENT`
- `ABSENT`
- `LATE`
- `EXCUSED`

---

## Error Handling

### Error Response Format
```json
{
  "success": false,
  "message": "Error message",
  "data": "Error code or details"
}
```

### Common Error Codes

| Error Code | HTTP Status | Description |
|------------|-------------|-------------|
| USER_NOT_FOUND | 400 | User không tồn tại |
| EMAIL_ALREADY_EXISTS | 400 | Email đã được sử dụng |
| USERNAME_ALREADY_EXISTS | 400 | Username đã được sử dụng |
| INVALID_CREDENTIALS | 400 | Sai username hoặc password |
| USER_LOCKED | 400 | User đã bị khóa |
| USER_DISABLED | 400 | User đã bị vô hiệu hóa |
| LOGIN_ATTEMPTS_EXCEEDED | 400 | Quá số lần đăng nhập sai |
| OTP_RATE_LIMIT_EXCEEDED | 400 | Quá số lần gửi OTP |
| STUDENT_NOT_FOUND | 400 | Student không tồn tại |
| ATTENDANCE_ALREADY_RECORDED | 400 | Đã điểm danh trong ngày |
| QR_CODE_INVALID | 400 | QR code không hợp lệ |
| INTERNAL_SERVER_ERROR | 500 | Lỗi server |

### Rate Limiting
- **Login:** Tối đa 5 lần sai trong 1 giờ
- **OTP:** Tối đa 3 lần trong 1 giờ, cooldown 60 giây giữa các lần gửi

---

## Important Notes for Flutter Team

### 1. Token Management
- **Access Token:** 1 hour expiration
- **Refresh Token:** 7 days expiration
- Lưu refresh token trong `flutter_secure_storage` hoặc `SharedPreferences` (cho development)
- Tự động refresh token khi access token hết hạn
- Khi refresh token hết hạn, redirect user về login screen

### 2. OTP Flow
- OTP có hiệu lực 5 phút
- Cooldown 60 giây giữa các lần gửi OTP
- User chưa được tạo cho đến khi verify OTP
- Hiển thị countdown timer cho cooldown

### 3. QR Code Attendance
- QR code được lưu trong `Student.qrCode` field
- Scan QR code và gửi tới `/api/attendance/qr`
- Không cần chọn student - QR code tự động identify student
- Attendance được tự động set là PRESENT

### 4. Validation Rules
- **Username:** 3-50 ký tự
- **Password:** Tối thiểu 6 ký tự
- **OTP:** Chính xác 6 chữ số
- **Email:** Phải đúng format email

### 5. Pagination
- Mọi endpoint trả về list đều có pagination
- Query parameters: `page` (default 0), `size` (default 10)
- Response bao gồm: `content`, `totalElements`, `totalPages`, `size`, `number`

### 6. Date Format
- Sử dụng format ISO: `YYYY-MM-DD`
- Trong Flutter: `DateTime.now().toIso8601String().split('T')[0]`

### 7. Role-Based Access
- **USER:** Có thể xem thông tin public
- **GLV:** Có thể tạo/sửa/xóa Student, Class, Attendance
- **ADMIN:** Full quyền truy cập

### 8. Error Handling
- Luôn kiểm tra `success` field trong response
- Hiển thị `message` cho user
- Handle rate limiting errors (hiển thị retry countdown)

### 9. Security
- **QUAN TRỌNG:** Không hardcode sensitive values trong app
- Token nên được lưu trong secure storage
- Validate input trên client trước khi gửi
- Sử dụng HTTPS trong production

### 10. Environment Configuration
- **Development:** `http://localhost:8080`
- **Production:** Cần cấu hình URL production
- Sử dụng environment variables hoặc config file

---

## Testing Checklist cho Flutter Team

### Authentication
- [ ] Login với username/password đúng
- [ ] Login với username/password sai
- [ ] Register với email mới
- [ ] Verify OTP thành công
- [ ] Verify OTP sai
- [ ] Resend OTP (kiểm tra cooldown)
- [ ] Refresh token khi access token hết hạn
- [ ] Logout
- [ ] Change password

### Student Management
- [ ] Get all students (pagination)
- [ ] Get student by ID
- [ ] Get student by code
- [ ] Create student (với quyền GLV/ADMIN)
- [ ] Update student
- [ ] Delete student (với quyền ADMIN)
- [ ] Search students

### Class Management
- [ ] Get all classes (filter by academicYear, gradeLevel)
- [ ] Get class by ID
- [ ] Create class
- [ ] Update class
- [ ] Delete class
- [ ] Search classes
- [ ] Get class GLVs
- [ ] Get class leader

### GLV Management
- [ ] Get all GLVs
- [ ] Get GLV by ID
- [ ] Create GLV
- [ ] Update GLV
- [ ] Delete GLV
- [ ] Get GLVs by position
- [ ] Get GLVs by class
- [ ] Search GLV

### Attendance
- [ ] Record attendance (manual)
- [ ] Record batch attendance
- [ ] Record attendance by QR code
- [ ] Get student attendance (filter by date range)
- [ ] Get attendance by date
- [ ] Search attendance
- [ ] Get attendance stats

---

## Contact
Nếu có thắc mắc về API, vui lòng liên hệ Backend Team.

**Last Updated:** 2026-04-14
