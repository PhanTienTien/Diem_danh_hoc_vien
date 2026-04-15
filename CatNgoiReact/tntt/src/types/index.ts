// API Response Types
export interface ApiResponse<T = any> {
  success: boolean;
  message: string;
  data: T;
}

// Authentication Types
export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface VerifyOtpRequest {
  email: string;
  otp: string;
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export interface CreateUserRequest {
  username: string;
  email: string;
  password: string;
  role: 'USER' | 'ADMIN';
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  role: string;
}

// User Types
export type UserRole = 'USER' | 'ADMIN';
export type UserStatus = 'ACTIVE' | 'DISABLED' | 'LOCKED';

export interface User {
  id: number;
  username: string;
  email: string;
  role: UserRole;
  status: UserStatus;
}

// Student Types
export type StudentStatus = 'ACTIVE' | 'INACTIVE' | 'GRADUATED';

export interface Student {
  id: number;
  studentCode: string;
  qrCode: string;
  christianName?: string;
  fullName: string;
  dateOfBirth?: string;
  parentPhone?: string;
  parentEmail?: string;
  address?: string;
  status: StudentStatus;
  joinDate?: string;
  classInfo?: {
    id: number;
    className: string;
    academicYear: string;
  };
}

export interface CreateStudentRequest {
  studentCode: string;
  christianName?: string;
  fullName: string;
  dateOfBirth: string;
  parentPhone: string;
  parentEmail?: string;
  address?: string;
  classId?: number;
  academicYear?: string;
}

export interface UpdateStudentRequest {
  studentCode?: string;
  christianName?: string;
  fullName?: string;
  dateOfBirth?: string;
  parentPhone?: string;
  parentEmail?: string;
  address?: string;
  status?: StudentStatus;
}

// Class Types
export interface Class {
  id: number;
  className: string;
  academicYear: string;
  gradeLevel: number;
  leaderGlvId: number;
  leaderGlv?: {
    id: number;
    christianName: string;
    fullName: string;
    phoneNumber: string;
  };
}

export interface CreateClassRequest {
  className: string;
  academicYear: string;
  gradeLevel: number;
  leaderGlvId: number;
}

// GLV Types
export type TeacherPosition = 'MAIN_TEACHER' | 'ASSISTANT' | 'COORDINATOR';

export interface GLV {
  id: number;
  christianName: string;
  fullName: string;
  phoneNumber: string;
  position: TeacherPosition;
  responsibleClass: string;
  responsibleSubject: string;
  isLeader: boolean;
}

export interface CreateGlvRequest {
  christianName: string;
  fullName: string;
  phoneNumber: string;
  position: TeacherPosition;
  responsibleClass: string;
  responsibleSubject: string;
  isLeader: boolean;
}

// Attendance Types
export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED';

export interface Attendance {
  id: number;
  student: {
    id: number;
    studentCode: string;
    christianName?: string;
    fullName: string;
    firstName?: string;
    lastName?: string;
  };
  attendanceDate: string;
  status: AttendanceStatus;
  notes: string;
  checkInTime?: string;
}

export interface CreateAttendanceRequest {
  studentId: number;
  status: AttendanceStatus;
  notes?: string;
}

export interface QrAttendanceRequest {
  qrCode: string;
}

// Pagination Types
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
