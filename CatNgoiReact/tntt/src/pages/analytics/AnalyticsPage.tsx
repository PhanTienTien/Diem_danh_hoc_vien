import { useState, useEffect, useRef } from 'react';
import type { FC } from 'react';
import { createPortal } from 'react-dom';
import { reportService } from '../../services/reportService';
import { studentService } from '../../services/studentService';
import { classService } from '../../services/classService';
import type { StudentRanking, AttendanceRate, ClassAttendanceSummary, Class } from '../../types';
import { Calendar, TrendingUp, TrendingDown, Users, BarChart3, Info } from 'lucide-react';
import { toLocalDateString } from '../../utils/date';

// "Vắng (quy đổi)" chỉ hiển thị phần quy đổi từ EXCUSED/LATE — KHÔNG gồm số buổi vắng thật
// (ABSENT), vì số đó đã suy ra được từ "Tổng - Đi học". Số dùng để xếp hạng/tính ngưỡng ở
// backend (absentCount) vẫn là vắng thật + quy đổi, chỉ có cột hiển thị này là khác.
const ABSENT_CONVERTED_EXPLANATION =
  'Vắng (quy đổi) chỉ tính phần quy đổi từ vắng có phép/đi muộn, không gồm số buổi vắng thật (đã thấy qua Tổng - Đi học).\nCứ 2 buổi vắng có phép (được duyệt) = 1 buổi vắng.\nCứ 3 buổi đi muộn liên tiếp = 1 buổi vắng.';

// Custom tooltip instead of the native `title` attribute — native tooltips have a long hover
// delay and the icon hit-target is tiny, so they were effectively invisible to users. Rendered
// via portal directly under <body> (position: fixed, coords from getBoundingClientRect) instead
// of an absolutely-positioned child, because the table headers live inside an
// `overflow-x-auto` scroll container that clips any child overflowing its bounds.
const InfoTooltip: FC<{ text: string }> = ({ text }) => {
  const [coords, setCoords] = useState<{ top: number; left: number } | null>(null);
  const iconRef = useRef<HTMLSpanElement>(null);

  const show = () => {
    const rect = iconRef.current?.getBoundingClientRect();
    if (rect) setCoords({ top: rect.top, left: rect.left + rect.width / 2 });
  };
  const hide = () => setCoords(null);

  return (
    <>
      <span
        ref={iconRef}
        className="inline-flex align-middle cursor-help"
        onMouseEnter={show}
        onMouseLeave={hide}
      >
        <Info className="w-3.5 h-3.5 text-gray-400" />
      </span>
      {coords && createPortal(
        <span
          className="fixed z-[9999] -translate-x-1/2 -translate-y-full w-56 rounded-md bg-gray-800 px-2.5 py-1.5 text-xs font-normal normal-case leading-snug text-white shadow-lg whitespace-pre-line pointer-events-none"
          style={{ top: coords.top - 8, left: coords.left }}
        >
          {text}
        </span>,
        document.body
      )}
    </>
  );
};

const AnalyticsPage = () => {
  const [startDate, setStartDate] = useState(() => {
    const now = new Date();
    return toLocalDateString(new Date(now.getFullYear(), now.getMonth(), 1));
  });
  const [endDate, setEndDate] = useState(() => {
    const now = new Date();
    return toLocalDateString(new Date(now.getFullYear(), now.getMonth() + 1, 0));
  });
  const [academicYear, setAcademicYear] = useState(() => {
    const now = new Date();
    // School year runs Aug -> Jul (matches ReportServiceImpl.academicYearRange's fallback
    // on the backend), so before August the active year still started the previous
    // calendar year — otherwise this defaults to a not-yet-started, dataless year and the
    // Top/Low rankings (which key off academicYear, not the date pickers) come back empty.
    const startYear = now.getMonth() >= 7 ? now.getFullYear() : now.getFullYear() - 1;
    return `${startYear}-${startYear + 1}`;
  });
  const [selectedClassId, setSelectedClassId] = useState<number | undefined>();
  const [classes, setClasses] = useState<Class[]>([]);
  
  const [topStudents, setTopStudents] = useState<StudentRanking[]>([]);
  const [lowStudents, setLowStudents] = useState<StudentRanking[]>([]);
  const [classSummary, setClassSummary] = useState<ClassAttendanceSummary | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadClasses();
  }, []);

  useEffect(() => {
    loadAnalyticsData();
  }, [startDate, endDate, academicYear, selectedClassId]);

  const loadClasses = async () => {
    try {
      const response = await classService.getAllClasses({ size: 100 });
      if (response.success) {
        setClasses(response.data.content);
      }
    } catch (error) {
      console.error('Error loading classes:', error);
    }
  };

  const loadAnalyticsData = async () => {
    setLoading(true);
    try {
      const [topRes, lowRes] = await Promise.all([
        reportService.getTopAttendanceStudents(startDate, endDate, academicYear, selectedClassId, 10),
        reportService.getLowAttendanceStudents(startDate, endDate, academicYear, selectedClassId),
      ]);
      
      // Top and "needs improvement" now measure different things (fewest effective
      // absences vs. having at least one), computed independently by the backend over
      // the whole school year — a student can legitimately appear in both, so neither
      // list is filtered against the other here anymore.
      setTopStudents(topRes.success ? topRes.data : []);
      setLowStudents(lowRes.success ? lowRes.data : []);
      
      if (selectedClassId) {
        const classRes = await classService.getClassAttendanceSummary(selectedClassId, startDate, endDate);
        if (classRes.success) setClassSummary(classRes.data);
      } else {
        setClassSummary(null);
      }
    } catch (error) {
      console.error('Error loading analytics:', error);
    } finally {
      setLoading(false);
    }
  };

  const getAttendanceRateColor = (rate: number | null | undefined) => {
    if (!rate) return 'text-gray-600';
    if (rate >= 90) return 'text-green-600';
    if (rate >= 70) return 'text-yellow-600';
    return 'text-red-600';
  };

  const getAttendanceRateBg = (rate: number | null | undefined) => {
    if (!rate) return 'bg-gray-100';
    if (rate >= 90) return 'bg-green-100';
    if (rate >= 70) return 'bg-yellow-100';
    return 'bg-red-100';
  };

  return (
    <div className="p-3 sm:p-6">
      <div className="mb-4 sm:mb-6">
        <h1 className="text-2xl sm:text-3xl font-bold text-gray-900 mb-2">Phân Tích Điểm Danh</h1>
        <p className="text-sm sm:text-base text-gray-600">Thống kê và phân tích chuyên cần học sinh</p>
      </div>

      {/* Filters */}
      <div className="bg-white rounded-lg shadow p-3 sm:p-4 mb-4 sm:mb-6">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Từ ngày</label>
            <input
              type="date"
              value={startDate}
              onChange={(e) => setStartDate(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Đến ngày</label>
            <input
              type="date"
              value={endDate}
              onChange={(e) => setEndDate(e.target.value)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Năm học</label>
            <input
              type="text"
              value={academicYear}
              onChange={(e) => setAcademicYear(e.target.value)}
              placeholder="2024-2025"
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Lớp (tùy chọn)</label>
            <select
              value={selectedClassId || ''}
              onChange={(e) => setSelectedClassId(e.target.value ? Number(e.target.value) : undefined)}
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">-- Chọn lớp --</option>
              {classes.map((cls) => (
                <option key={cls.id} value={cls.id}>
                  {cls.className} ({cls.academicYear})
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {loading ? (
        <div className="flex justify-center items-center h-64">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
        </div>
      ) : (
        <div className="space-y-6">
          {/* Class Summary */}
          {classSummary && (
            <div className="bg-white rounded-lg shadow p-3 sm:p-6">
              <div className="flex items-center gap-2 mb-4">
                <BarChart3 className="w-6 h-6 text-blue-600" />
                <h2 className="text-lg sm:text-xl font-semibold">Tổng Kết Lớp: {classSummary.className}</h2>
              </div>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-2 sm:gap-4 mb-4 sm:mb-6">
                <div className="bg-blue-50 rounded-lg p-2.5 sm:p-4">
                  <p className="text-xs sm:text-sm text-gray-600">Tỷ lệ đi học trung bình</p>
                  <p className={`text-lg sm:text-2xl font-bold ${getAttendanceRateColor(classSummary.averageAttendanceRate)}`}>
                    {(classSummary.averageAttendanceRate ?? 0).toFixed(1)}%
                  </p>
                </div>
                <div className="bg-green-50 rounded-lg p-2.5 sm:p-4">
                  <p className="text-xs sm:text-sm text-gray-600">Tổng số học sinh</p>
                  <p className="text-lg sm:text-2xl font-bold text-green-600">{classSummary.totalStudents}</p>
                </div>
                <div className="bg-purple-50 rounded-lg p-2.5 sm:p-4">
                  <p className="text-xs sm:text-sm text-gray-600">Khối</p>
                  <p className="text-lg sm:text-2xl font-bold text-purple-600">{classSummary.gradeLevel}</p>
                </div>
                <div className="bg-orange-50 rounded-lg p-2.5 sm:p-4">
                  <p className="text-xs sm:text-sm text-gray-600">Năm học</p>
                  <p className="text-lg sm:text-2xl font-bold text-orange-600">{classSummary.academicYear}</p>
                </div>
              </div>
              
              <h3 className="font-semibold mb-3">Chi tiết từng học sinh</h3>

              {/* Mobile: card list */}
              <div className="md:hidden space-y-2">
                {classSummary.studentSummaries.map((student) => (
                  <div key={student.studentId} className="border rounded-lg p-3">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <p className="font-medium text-gray-900">{student.fullName}</p>
                        <p className="text-xs text-gray-500">{student.studentCode}</p>
                      </div>
                      <span className={`px-2 py-1 text-sm font-medium rounded-full whitespace-nowrap ${getAttendanceRateBg(student.attendanceRate)} ${getAttendanceRateColor(student.attendanceRate)}`}>
                        {(student.attendanceRate ?? 0).toFixed(1)}%
                      </span>
                    </div>
                    <p className="mt-1 text-sm text-gray-600">Đi học: {student.attendedSessions}/{student.totalSessions}</p>
                  </div>
                ))}
              </div>

              {/* Desktop: table */}
              <div className="hidden md:block overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Mã HV</th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Họ tên</th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Tổng buổi</th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Đi học</th>
                      <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Tỷ lệ</th>
                    </tr>
                  </thead>
                  <tbody className="bg-white divide-y divide-gray-200">
                    {classSummary.studentSummaries.map((student) => (
                      <tr key={student.studentId}>
                        <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.studentCode}</td>
                        <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.fullName}</td>
                        <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.totalSessions}</td>
                        <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.attendedSessions}</td>
                        <td className="px-4 py-3 whitespace-nowrap">
                          <span className={`px-2 py-1 text-sm font-medium rounded-full ${getAttendanceRateBg(student.attendanceRate)} ${getAttendanceRateColor(student.attendanceRate)}`}>
                            {(student.attendanceRate ?? 0).toFixed(1)}%
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* Top Attendance Students */}
          <div className="bg-white rounded-lg shadow p-3 sm:p-6">
            <div className="flex items-center gap-2 mb-4">
              <TrendingUp className="w-6 h-6 text-green-600" />
              <h2 className="text-xl font-semibold">Top Đi Học Nhiều Nhất</h2>
            </div>
            <p className="text-sm text-gray-500 mb-4">
              Xếp theo số buổi vắng (quy đổi) ít nhất trong năm học {academicYear} — cứ 2 buổi có phép hoặc
              3 buổi đi muộn tính bằng 1 buổi vắng, không phụ thuộc khoảng ngày đã chọn ở trên.
            </p>
            {/* Mobile: card list */}
            <div className="md:hidden space-y-2">
              {topStudents.map((student) => (
                <div key={student.studentId} className="border rounded-lg p-3 flex items-start gap-3">
                  <span className="inline-flex items-center justify-center w-8 h-8 rounded-full bg-green-100 text-green-800 font-bold shrink-0">
                    {student.rank}
                  </span>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <p className="font-medium text-gray-900">{student.fullName}</p>
                        <p className="text-xs text-gray-500">{student.studentCode} · {student.className}</p>
                      </div>
                      <span className="px-2 py-1 text-sm font-medium rounded-full whitespace-nowrap bg-green-100 text-green-800">
                        {(student.attendanceRate ?? 0).toFixed(1)}%
                      </span>
                    </div>
                    <p className="mt-1 text-sm text-gray-600 inline-flex items-center gap-1 flex-wrap">
                      <span>Đi học: {student.attendedSessions}/{student.totalSessions} · Vắng (quy đổi): {student.convertedAbsentCount}</span>
                      <InfoTooltip text={ABSENT_CONVERTED_EXPLANATION} />
                    </p>
                  </div>
                </div>
              ))}
            </div>

            {/* Desktop: table */}
            <div className="hidden md:block overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Hạng</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Mã HV</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Họ tên</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Lớp</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Tỷ lệ</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Đi học/Tổng</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                      <span className="inline-flex items-center gap-1">
                        Vắng (quy đổi)
                        <InfoTooltip text={ABSENT_CONVERTED_EXPLANATION} />
                      </span>
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {topStudents.map((student) => (
                    <tr key={student.studentId}>
                      <td className="px-4 py-3 whitespace-nowrap">
                        <span className="inline-flex items-center justify-center w-8 h-8 rounded-full bg-green-100 text-green-800 font-bold">
                          {student.rank}
                        </span>
                      </td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.studentCode}</td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.fullName}</td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.className}</td>
                      <td className="px-4 py-3 whitespace-nowrap">
                        <span className="px-2 py-1 text-sm font-medium rounded-full bg-green-100 text-green-800">
                          {(student.attendanceRate ?? 0).toFixed(1)}%
                        </span>
                      </td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">
                        {student.attendedSessions}/{student.totalSessions}
                      </td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.convertedAbsentCount}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>

          {/* Low Attendance Students */}
          <div className="bg-white rounded-lg shadow p-3 sm:p-6">
            <div className="flex items-center gap-2 mb-4">
              <TrendingDown className="w-6 h-6 text-red-600" />
              <h2 className="text-xl font-semibold">Cần Cải Thiện Chuyên Cần</h2>
            </div>
            <p className="text-sm text-gray-500 mb-4">
              Học sinh có từ 1 buổi vắng (quy đổi) trở lên trong năm học {academicYear} — tối đa cho phép 3 buổi.
              Cứ 2 buổi có phép hoặc 3 buổi đi muộn tính bằng 1 buổi vắng.
            </p>
            {/* Mobile: card list */}
            <div className="md:hidden space-y-2">
              {lowStudents.map((student) => (
                <div key={student.studentId} className="border rounded-lg p-3 flex items-start gap-3">
                  <span className="inline-flex items-center justify-center w-8 h-8 rounded-full bg-red-100 text-red-800 font-bold shrink-0">
                    {student.rank}
                  </span>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <p className="font-medium text-gray-900">{student.fullName}</p>
                        <p className="text-xs text-gray-500">{student.studentCode} · {student.className}</p>
                      </div>
                      <span className={`px-2 py-1 text-sm font-medium rounded-full whitespace-nowrap ${getAttendanceRateBg(student.attendanceRate)} ${getAttendanceRateColor(student.attendanceRate)}`}>
                        {(student.attendanceRate ?? 0).toFixed(1)}%
                      </span>
                    </div>
                    <p className="mt-1 text-sm text-gray-600 inline-flex items-center gap-1 flex-wrap">
                      <span>Đi học: {student.attendedSessions}/{student.totalSessions} · Vắng (quy đổi): {student.convertedAbsentCount}</span>
                      <InfoTooltip text={ABSENT_CONVERTED_EXPLANATION} />
                    </p>
                  </div>
                </div>
              ))}
            </div>

            {/* Desktop: table */}
            <div className="hidden md:block overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Hạng</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Mã HV</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Họ tên</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Lớp</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Tỷ lệ</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">Đi học/Tổng</th>
                    <th className="px-4 py-3 text-left text-xs font-medium text-gray-500 uppercase">
                      <span className="inline-flex items-center gap-1">
                        Vắng (quy đổi)
                        <InfoTooltip text={ABSENT_CONVERTED_EXPLANATION} />
                      </span>
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {lowStudents.map((student) => (
                    <tr key={student.studentId}>
                      <td className="px-4 py-3 whitespace-nowrap">
                        <span className="inline-flex items-center justify-center w-8 h-8 rounded-full bg-red-100 text-red-800 font-bold">
                          {student.rank}
                        </span>
                      </td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.studentCode}</td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.fullName}</td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.className}</td>
                      <td className="px-4 py-3 whitespace-nowrap">
                        <span className={`px-2 py-1 text-sm font-medium rounded-full ${getAttendanceRateBg(student.attendanceRate)} ${getAttendanceRateColor(student.attendanceRate)}`}>
                          {(student.attendanceRate ?? 0).toFixed(1)}%
                        </span>
                      </td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">
                        {student.attendedSessions}/{student.totalSessions}
                      </td>
                      <td className="px-4 py-3 whitespace-nowrap text-sm text-gray-900">{student.convertedAbsentCount}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default AnalyticsPage;
