# TNTT Management System - Frontend

Hệ thống quản lý Thiếu Nhi Thánh Thể (TNTT) - Frontend Application

## 📋 Overview

Đây là ứng dụng React frontend cho hệ thống quản lý TNTT, bao gồm:
- Quản lý học sinh
- Quản lý lớp học
- Quản lý Giáo Lý Viên (GLV)
- Quản lý điểm danh (bao gồm QR Code)
- Dashboard với thống kê

## 🛠️ Tech Stack

- **Framework**: React 19 + TypeScript
- **Build Tool**: Vite
- **Routing**: React Router DOM
- **HTTP Client**: Axios
- **Styling**: Tailwind CSS
- **Icons**: Lucide React
- **QR Code**: react-qr-code

## 🚀 Getting Started

### Prerequisites

- Node.js 18+ 
- npm or yarn

### Installation

```bash
# Install dependencies
npm install
```

### Configuration

Tạo file `.env` dựa trên `.env.example`:

```env
VITE_API_BASE_URL=http://localhost:8080
```

### Running the Application

```bash
# Development mode
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

## 📁 Project Structure

```
src/
├── components/       # Reusable UI components
│   ├── ui/          # Basic UI components (Button, Input, Card, Modal, Toast)
│   └── Layout.tsx   # Main layout with navigation
├── contexts/        # React contexts
│   └── AuthContext.tsx  # Authentication context
├── pages/           # Page components
│   ├── auth/        # Authentication pages (Login, Register)
│   ├── students/    # Student management
│   ├── classes/     # Class management
│   ├── glv/         # GLV management
│   ├── attendance/  # Attendance management
│   └── Dashboard.tsx  # Dashboard page
├── services/        # API services
│   ├── api.ts       # Axios instance with interceptors
│   ├── authService.ts
│   ├── studentService.ts
│   ├── classService.ts
│   ├── glvService.ts
│   └── attendanceService.ts
├── types/           # TypeScript type definitions
├── utils/           # Utility functions
├── App.tsx          # Main app with routing
└── main.tsx         # Entry point
```

## 🔐 Authentication

Hệ thống sử dụng JWT tokens với cơ chế refresh token:
- Access token: 1 hour
- Refresh token: 7 days
- Token được lưu trong localStorage
- Tự động refresh khi access token hết hạn

## 📝 Features

### Authentication
- Login với username/password
- Register với OTP verification
- OTP verification flow
- Resend OTP với cooldown
- Change password
- Logout

### Student Management
- Xem danh sách học sinh (pagination)
- Tìm kiếm học sinh
- Thêm/Sửa/Xóa học sinh
- Lọc theo trạng thái (ACTIVE/INACTIVE)

### Class Management
- Xem danh sách lớp (pagination)
- Tìm kiếm lớp
- Thêm/Sửa/Xóa lớp
- Lọc theo năm học và khối
- Xem GLV của lớp

### GLV Management
- Xem danh sách GLV
- Tìm kiếm GLV
- Thêm/Sửa/Xóa GLV
- Lọc theo vị trí (MAIN_TEACHER, ASSISTANT, COORDINATOR)
- Xem GLV theo lớp

### Attendance Management
- Điểm danh thủ công
- Điểm danh hàng loạt
- Điểm danh qua QR Code
- Xem lịch sử điểm danh
- Thống kê điểm danh
- Lọc theo ngày và trạng thái

### Dashboard
- Thống kê tổng quan
- Số lượng học sinh, lớp, GLV
- Điểm danh hôm nay
- Hoạt động gần đây

## 🔗 API Documentation

Backend API documentation được cung cấp riêng. Base URL được cấu hình trong file `.env`.

## 🎨 UI Components

Các component UI cơ bản đã được tạo:
- **Button**: Nút với các variant (primary, secondary, danger, outline)
- **Input**: Input với label và error handling
- **Card**: Card với header và content
- **Modal**: Modal với các kích thước khác nhau
- **Toast**: Toast notifications với các loại (success, error, warning, info)

## 📱 Responsive Design

Ứng dụng hỗ trợ responsive design:
- Mobile: Sidebar có thể đóng/mở
- Tablet và Desktop: Sidebar luôn hiển thị
- Grid layout tự động điều chỉnh

## 🔒 Security

- JWT token authentication
- Automatic token refresh
- Role-based access control
- Input validation
- Error handling

## 🐛 Error Handling

Hệ thống có cơ chế error handling toàn diện:
- Toast notifications cho user feedback
- Error messages từ API được hiển thị
- Rate limiting handling
- Network error handling

## 📦 Dependencies

```json
{
  "axios": "^1.x",
  "react": "^19.x",
  "react-dom": "^19.x",
  "react-router-dom": "^6.x",
  "react-qr-code": "^3.x",
  "lucide-react": "^0.x",
  "clsx": "^2.x",
  "tailwind-merge": "^2.x",
  "tailwindcss": "^3.x"
}
```

## 🚧 Development Notes

- Sử dụng TypeScript cho type safety
- ESLint cho code quality
- Tailwind CSS cho styling
- React hooks cho state management
- Context API cho global state

## 📝 License

Proprietary - TNTT Management System
