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
  fullName: string;
  phoneNumber: string;
  password: string;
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
  role: 'USER' | 'ADMIN' | 'GLV' | 'QUAN_LY_TNTT';
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  role: string;
  glvPosition?: string;
}

// User Types
export type UserRole = 'USER' | 'ADMIN' | 'GLV' | 'QUAN_LY_TNTT';
export type UserStatus = 'ACTIVE' | 'DISABLED' | 'LOCKED';

export interface User {
  id: number;
  username: string;
  email: string;
  role: UserRole;
  status: UserStatus;
  glvPosition?: string;
}

export interface UpdateUserRequest {
  username?: string;
  email?: string;
  password?: string;
  role?: UserRole;
  status?: UserStatus;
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
  classId?: number;
  academicYear?: string;
}

export interface UpdateStudentRequest {
  studentCode?: string;
  christianName?: string;
  fullName?: string;
  dateOfBirth?: string;
  parentPhone?: string;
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
    email: string;
    phoneNumber: string;
  };
}

export interface CreateClassRequest {
  className: string;
  academicYear: string;
  gradeLevel: number;
  leaderGlvEmail?: string;
}

// GLV Types
export type TeacherPosition = 'TRUONG_GLV' | 'GLV' | 'HUYNH_TRUONG' | 'TRUONG_XU_DOAN';
export type TruongNghanh = 'CHIEN' | 'AU' | 'THIEU' | 'NGHIA';

export interface GLV {
  id: number;
  christianName: string;
  fullName: string;
  email: string;
  phoneNumber: string;
  position: TeacherPosition;
  responsibleClass: string;
  responsibleSubject: string;
  truongNghanh?: TruongNghanh;
}

export interface CreateGlvRequest {
  christianName: string;
  fullName: string;
  email: string;
  phoneNumber: string;
  position: TeacherPosition;
  responsibleClass: string;
  responsibleSubject: string;
  truongNghanh?: TruongNghanh;
}

// Attendance Types
export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED';

export interface Attendance {
  id: number;
  student: {
    id: number;
    studentCode: string;
    qrCode: string;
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
  attendanceDate?: string;
  checkInTime?: string;
}

export interface QrAttendanceRequest {
  qrCode: string;
  classId?: number;
  checkInTime?: string;
}

// Pagination Types
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

// Report Types
export interface WeeklyStudentReport {
  stt: number;
  studentCode: string;
  christianName: string;
  fullName: string;
  totalSessions: number;
  present: number;
  absent: number;
  late: number;
  attendanceRate: number;
}

export interface WeeklySummary {
  weekNumber: number;
  startDate: string;
  endDate: string;
  avgPresent: number;
  avgAbsent: number;
  avgLate: number;
  totalStudents: number;
}

export interface MonthlySummary {
  totalStudents: number;
  totalSessions: number;
  avgAttendanceRate: number;
  bestStudent: string;
  bestStudentRate: number;
  worstStudent: string;
  worstStudentRate: number;
}

export interface MonthlyReport {
  year: number;
  month: number;
  monthName: string;
  week1?: WeeklyStudentReport[];
  week2?: WeeklyStudentReport[];
  week3?: WeeklyStudentReport[];
  week4?: WeeklyStudentReport[];
  week5?: WeeklyStudentReport[];
  weeklySummaries: WeeklySummary[];
  monthlySummary: MonthlySummary;
}

// Analytics Types
export interface AttendanceRate {
  studentId: number;
  studentCode: string;
  fullName: string;
  attendanceRate: number;
  totalSessions: number;
  attendedSessions: number;
  absentSessions: number;
  lateSessions: number;
  excusedSessions: number;
  startDate: string;
  endDate: string;
}

export interface ClassAttendanceSummary {
  classId: number;
  className: string;
  academicYear: string;
  gradeLevel: number;
  averageAttendanceRate: number;
  totalStudents: number;
  startDate: string;
  endDate: string;
  studentSummaries: StudentAttendanceSummary[];
}

export interface StudentAttendanceSummary {
  studentId: number;
  studentCode: string;
  fullName: string;
  attendanceRate: number;
  attendedSessions: number;
  totalSessions: number;
}

export interface StudentRanking {
  studentId: number;
  studentCode: string;
  fullName: string;
  className: string;
  academicYear: string;
  attendanceRate: number;
  attendedSessions: number;
  totalSessions: number;
  // Effective absences for the school year (2 excused absences count as 1)
  absentCount: number;
  // Just the converted portion of absentCount (excused/2 + late/3) — excludes real ABSENT,
  // which is already implied by totalSessions - attendedSessions.
  convertedAbsentCount: number;
  rank: number;
}

// Attendance Warning Types
export type WarningLevel = 'WARNING' | 'CRITICAL';

export interface AttendanceWarning {
  id: number;
  studentId: number;
  student: {
    id: number;
    studentCode: string;
    christianName?: string;
    fullName: string;
  };
  level: WarningLevel;
  reason: string;
  warningDate: string;
  acknowledged: boolean;
  acknowledgedBy?: string;
  acknowledgedAt?: string;
  notes?: string;
}

export interface AttendanceWarningDTO {
  id: number;
  studentId: number;
  studentCode: string;
  studentName: string;
  level: WarningLevel;
  reason: string;
  warningDate: string;
  acknowledged: boolean;
  acknowledgedBy?: string;
  acknowledgedAt?: string;
  notes?: string;
}

export interface WarningStatsDTO {
  totalWarnings: number;
  unacknowledgedWarnings: number;
  warningCount: number;
  criticalCount: number;
}

export interface AcknowledgeWarningRequest {
  notes?: string;
}
