import React, { useState, useEffect } from 'react';
import { studentService } from '../services/studentService';
import { classService } from '../services/classService';
import { glvService } from '../services/glvService';
import { attendanceService } from '../services/attendanceService';
import { reportService } from '../services/reportService';
import { attendanceConfigService, type AttendanceConfig } from '../services/attendanceConfigService';
import { attendanceWarningService } from '../services/attendanceWarningService';
import { Card, CardHeader, CardTitle, CardContent } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { Modal } from '../components/ui/Modal';
import { useToast } from '../components/ui/Toast';
import { usePermissions } from '../hooks/usePermissions';
import { Users, GraduationCap, UserCheck, Calendar, TrendingUp, FileSpreadsheet, FileText, AlertCircle, Clock, AlertTriangle } from 'lucide-react';
import type { Student, Class, GLV, AttendanceWarningDTO, WarningStatsDTO, WarningLevel } from '../types';
import { toLocalDateString } from '../utils/date';

const DAYS_OF_WEEK = ['Chủ nhật', 'Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7'];

export const Dashboard: React.FC = () => {
  const [students, setStudents] = useState<Student[]>([]);
  const [classes, setClasses] = useState<Class[]>([]);
  const [glvs, setGlvs] = useState<GLV[]>([]);
  const [todayAttendance, setTodayAttendance] = useState<number>(0);
  const [isLoading, setIsLoading] = useState(true);
  const [selectedMonth, setSelectedMonth] = useState(() => {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  });
  const [isExporting, setIsExporting] = useState<'excel' | 'pdf' | null>(null);
  const [unmarkedClasses, setUnmarkedClasses] = useState<Class[]>([]);
  const [showAttendanceWarning, setShowAttendanceWarning] = useState(false);
  const [attendanceConfig, setAttendanceConfig] = useState<AttendanceConfig | null>(null);
  const [unacknowledgedWarnings, setUnacknowledgedWarnings] = useState<AttendanceWarningDTO[]>([]);
  const [showAllWarningsModal, setShowAllWarningsModal] = useState(false);
  const [warningStats, setWarningStats] = useState<WarningStatsDTO | null>(null);
  const { showToast } = useToast();
  const { isAdmin, isAdminOrQuanLy } = usePermissions();

  useEffect(() => {
    loadDashboardData();
    loadAttendanceConfig();
    loadWarningData();
  }, []);

  useEffect(() => {
    if (attendanceConfig) {
      checkAndLoadUnmarkedClasses();
    }
  }, [attendanceConfig]);

  const loadDashboardData = async () => {
    setIsLoading(true);
    try {
      const [studentsRes, classesRes, glvsRes] = await Promise.all([
        studentService.getAllStudents({ size: 1000 }),
        classService.getAllClasses({ size: 100 }),
        glvService.getAllGlvs({ size: 100 }),
      ]);

      if (studentsRes.success) {
        setStudents(studentsRes.data.content);
      }
      if (classesRes.success) {
        setClasses(classesRes.data.content);
      }
      if (glvsRes.success) {
        setGlvs(glvsRes.data);
      }

      // Get today's attendance count
      const today = toLocalDateString(new Date());
      const attendanceRes = await attendanceService.getAttendanceByDate(today);
      if (attendanceRes.success) {
        setTodayAttendance(attendanceRes.data.length);
      }
    } catch (error) {
      console.error('Error loading dashboard data:', error);
    } finally {
      setIsLoading(false);
    }
  };

  const loadAttendanceConfig = async () => {
    try {
      const response = await attendanceConfigService.getCurrentConfig();
      if (response.success && response.data) {
        setAttendanceConfig(response.data);
      }
    } catch (error) {
      console.error('Error loading attendance config:', error);
    }
  };

  const checkAndLoadUnmarkedClasses = async () => {
    if (!attendanceConfig) return;

    const now = new Date();
    const currentDayOfWeek = now.getDay(); // 0=Sunday, 1=Monday, ..., 6=Saturday
    const hours = now.getHours();
    const minutes = now.getMinutes();

    // Parse config times
    const [startHour, startMinute] = attendanceConfig.startTime.split(':').map(Number);
    const currentTimeInMinutes = hours * 60 + minutes;
    const startTimeInMinutes = startHour * 60 + startMinute;

    // Check if today is the configured day and current time is after start time
    const isConfiguredDay = currentDayOfWeek === attendanceConfig.dayOfWeek;
    const isAfterStartTime = currentTimeInMinutes >= startTimeInMinutes;

    if (isConfiguredDay && isAfterStartTime) {
      try {
        const response = await classService.getClassesWithoutAttendanceForToday();
        if (response.success) {
          setUnmarkedClasses(response.data);
          setShowAttendanceWarning(response.data.length > 0);
        }
      } catch (error) {
        console.error('Error loading unmarked classes:', error);
      }
    }
  };

  const loadWarningData = async () => {
    try {
      const [warningsRes, statsRes] = await Promise.all([
        attendanceWarningService.getUnacknowledgedWarnings(),
        attendanceWarningService.getWarningStats(),
      ]);

      if (warningsRes.success) {
        setUnacknowledgedWarnings(warningsRes.data);
      }
      if (statsRes.success) {
        setWarningStats(statsRes.data);
      }
    } catch (error) {
      console.error('Error loading warning data:', error);
    }
  };

  const getWarningLevelColor = (level: WarningLevel) => {
    switch (level) {
      case 'WARNING':
        return 'bg-yellow-100 text-yellow-700 border-yellow-300';
      case 'CRITICAL':
        return 'bg-red-100 text-red-700 border-red-300';
      default:
        return 'bg-gray-100 text-gray-700 border-gray-300';
    }
  };

  const getWarningLevelLabel = (level: WarningLevel) => {
    switch (level) {
      case 'WARNING':
        return 'Cảnh báo';
      case 'CRITICAL':
        return 'Nghiêm trọng';
      default:
        return level;
    }
  };

  const handleExportExcel = async () => {
    setIsExporting('excel');
    try {
      const blob = await reportService.exportMonthlyReportToExcel(selectedMonth);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `BaoCaoDiemDanh_${selectedMonth}.xlsx`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
      showToast('success', 'Xuất Excel thành công');
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi xuất Excel');
    } finally {
      setIsExporting(null);
    }
  };

  const handleExportPdf = async () => {
    setIsExporting('pdf');
    try {
      const blob = await reportService.exportMonthlyReportToPdf(selectedMonth);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `BaoCaoDiemDanh_${selectedMonth}.pdf`;
      document.body.appendChild(a);
      a.click();
      window.URL.revokeObjectURL(url);
      document.body.removeChild(a);
      showToast('success', 'Xuất PDF thành công');
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi xuất PDF');
    } finally {
      setIsExporting(null);
    }
  };

  const activeStudents = students.filter(s => s.status === 'ACTIVE').length;
  const activeClasses = classes.length;
  const leaderCount = glvs.filter(g => g.position === 'TRUONG_GLV').length;

  const stats = [
    {
      title: 'Tổng số học sinh',
      value: activeStudents,
      icon: <Users className="w-5 h-5 sm:w-8 sm:h-8 text-blue-600" />,
      color: 'bg-blue-50',
      description: 'Học sinh đang hoạt động',
    },
    {
      title: 'Tổng số lớp',
      value: activeClasses,
      icon: <GraduationCap className="w-5 h-5 sm:w-8 sm:h-8 text-green-600" />,
      color: 'bg-green-50',
      description: 'Lớp học đang hoạt động',
    },
    {
      title: 'Tổng số GLV',
      value: glvs.length,
      icon: <UserCheck className="w-5 h-5 sm:w-8 sm:h-8 text-purple-600" />,
      color: 'bg-purple-50',
      description: 'Giáo lý viên',
    },
    {
      title: 'Điểm danh hôm nay',
      value: todayAttendance,
      icon: <Calendar className="w-5 h-5 sm:w-8 sm:h-8 text-orange-600" />,
      color: 'bg-orange-50',
      description: new Date().toLocaleDateString('vi-VN'),
    },
  ];

  if (isLoading) {
    return (
      <div className="p-3 sm:p-6">
        <div className="text-center py-12">Đang tải dữ liệu...</div>
      </div>
    );
  }

  return (
    <div className="p-6">
      <h1 className="text-2xl sm:text-3xl font-bold text-gray-900 mb-4 sm:mb-6">Dashboard</h1>

      {showAttendanceWarning && unmarkedClasses.length > 0 && (
        <Card className="mb-6 border-red-300 bg-red-50">
          <CardHeader>
            <CardTitle className="flex items-center gap-2 text-red-700">
              <AlertCircle className="w-5 h-5" />
              Cảnh báo: Lớp học chưa điểm danh
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="flex items-center gap-2 mb-3 text-red-600">
              <Clock className="w-4 h-4" />
              <span className="text-sm font-medium">
                Hiện tại đã sau {attendanceConfig?.startTime || '7:30'} {DAYS_OF_WEEK[attendanceConfig?.dayOfWeek || 0]}, các lớp sau chưa điểm danh:
              </span>
            </div>
            <div className="space-y-2">
              {unmarkedClasses.map((cls) => (
                <div
                  key={cls.id}
                  className="flex items-center justify-between p-3 bg-white rounded-lg border border-red-200"
                >
                  <div>
                    <span className="font-medium text-gray-900">{cls.className}</span>
                    <span className="text-sm text-gray-500 ml-2">(Niên khóa: {cls.academicYear})</span>
                  </div>
                  {isAdminOrQuanLy && (
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => window.location.href = `/attendance?classId=${cls.id}`}
                    >
                      Điểm danh ngay
                    </Button>
                  )}
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      )}

      {isAdminOrQuanLy && unacknowledgedWarnings.length > 0 && (
        <Card className="mb-6 border-orange-300 bg-orange-50">
          <CardHeader>
            <div className="flex items-center justify-between gap-2">
              <CardTitle className="flex items-center gap-2 text-orange-700">
                <AlertTriangle className="w-5 h-5" />
                Cảnh báo điểm danh học sinh ({unacknowledgedWarnings.length})
              </CardTitle>
              <button
                type="button"
                onClick={() => setShowAllWarningsModal(true)}
                className="text-sm text-orange-700 font-medium hover:underline whitespace-nowrap"
              >
                Xem tất cả
              </button>
            </div>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {(() => {
                const criticalWarnings = unacknowledgedWarnings.filter((w) => w.level === 'CRITICAL');
                const previewWarnings = criticalWarnings.slice(0, 5);
                const hiddenCount = unacknowledgedWarnings.length - previewWarnings.length;

                if (previewWarnings.length === 0) {
                  return (
                    <p className="text-sm text-gray-600">
                      Không có cảnh báo nghiêm trọng nào. Còn {unacknowledgedWarnings.length} cảnh báo mức nhẹ hơn — bấm "Xem tất cả" để xem.
                    </p>
                  );
                }

                return (
                  <>
                    {previewWarnings.map((warning) => (
                      <div
                        key={warning.id}
                        className="p-3 bg-white rounded-lg border border-orange-200"
                      >
                        <div className="flex items-center gap-2 mb-1">
                          <span className="font-medium text-gray-900">{warning.studentName}</span>
                          <span className="text-sm text-gray-500">({warning.studentCode})</span>
                          <span
                            className={`px-2 py-0.5 text-xs font-medium rounded-full border ${getWarningLevelColor(warning.level)}`}
                          >
                            {getWarningLevelLabel(warning.level)}
                          </span>
                        </div>
                        <p className="text-sm text-gray-600 mb-1">{warning.reason}</p>
                        <p className="text-xs text-gray-400">
                          Ngày: {new Date(warning.warningDate).toLocaleDateString('vi-VN')}
                        </p>
                      </div>
                    ))}
                    {hiddenCount > 0 && (
                      <p className="text-center text-sm text-gray-500">
                        Và {hiddenCount} cảnh báo khác...
                      </p>
                    )}
                  </>
                );
              })()}
            </div>
          </CardContent>
        </Card>
      )}

      <Modal
        isOpen={showAllWarningsModal}
        onClose={() => setShowAllWarningsModal(false)}
        title={`Tất cả cảnh báo điểm danh (${unacknowledgedWarnings.length})`}
        size="lg"
      >
        <div className="space-y-3">
          {unacknowledgedWarnings.map((warning) => (
            <div
              key={warning.id}
              className="p-3 bg-orange-50 rounded-lg border border-orange-200"
            >
              <div className="flex items-center gap-2 mb-1">
                <span className="font-medium text-gray-900">{warning.studentName}</span>
                <span className="text-sm text-gray-500">({warning.studentCode})</span>
                <span
                  className={`px-2 py-0.5 text-xs font-medium rounded-full border ${getWarningLevelColor(warning.level)}`}
                >
                  {getWarningLevelLabel(warning.level)}
                </span>
              </div>
              <p className="text-sm text-gray-600 mb-1">{warning.reason}</p>
              <p className="text-xs text-gray-400">
                Ngày: {new Date(warning.warningDate).toLocaleDateString('vi-VN')}
              </p>
            </div>
          ))}
        </div>
      </Modal>

      {warningStats && isAdminOrQuanLy && (
        <Card className="mb-6">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <AlertTriangle className="w-5 h-5" />
              Thống kê cảnh báo
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-2 sm:gap-4">
              <div className="p-2.5 sm:p-4 bg-blue-50 rounded-lg">
                <p className="text-xs sm:text-sm text-gray-600 mb-0.5 sm:mb-1">Tổng cảnh báo</p>
                <p className="text-lg sm:text-2xl font-bold text-blue-700">{warningStats.totalWarnings}</p>
              </div>
              <div className="p-2.5 sm:p-4 bg-red-50 rounded-lg">
                <p className="text-xs sm:text-sm text-gray-600 mb-0.5 sm:mb-1">Chưa xác nhận</p>
                <p className="text-lg sm:text-2xl font-bold text-red-700">{warningStats.unacknowledgedWarnings}</p>
              </div>
              <div className="p-2.5 sm:p-4 bg-yellow-50 rounded-lg">
                <p className="text-xs sm:text-sm text-gray-600 mb-0.5 sm:mb-1">Cảnh báo</p>
                <p className="text-lg sm:text-2xl font-bold text-yellow-700">{warningStats.warningCount}</p>
              </div>
              <div className="p-2.5 sm:p-4 bg-orange-50 rounded-lg">
                <p className="text-xs sm:text-sm text-gray-600 mb-0.5 sm:mb-1">Nghiêm trọng</p>
                <p className="text-lg sm:text-2xl font-bold text-orange-700">{warningStats.criticalCount}</p>
              </div>
            </div>
          </CardContent>
        </Card>
      )}

      {isAdmin && (
        <Card className="mb-6">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <FileSpreadsheet className="w-5 h-5" />
              Xuất Báo Cáo Điểm Danh
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="flex gap-4 items-end flex-wrap">
              <div className="flex-1 min-w-[200px]">
                <label className="block text-sm font-medium text-gray-700 mb-1">Chọn tháng</label>
                <Input
                  type="month"
                  value={selectedMonth}
                  onChange={(e) => setSelectedMonth(e.target.value)}
                  className="w-full"
                />
              </div>
              <Button
                onClick={handleExportExcel}
                disabled={isExporting === 'excel'}
              >
                <FileSpreadsheet className="w-4 h-4 mr-2" />
                {isExporting === 'excel' ? 'Đang xuất...' : 'Xuất Excel'}
              </Button>
              <Button
                variant="outline"
                onClick={handleExportPdf}
                disabled={isExporting === 'pdf'}
              >
                <FileText className="w-4 h-4 mr-2" />
                {isExporting === 'pdf' ? 'Đang xuất...' : 'Xuất PDF'}
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-2 sm:gap-6 mb-4 sm:mb-8">
        {stats.map((stat, index) => (
          <Card key={index} className="hover:shadow-lg transition-shadow">
            <CardContent className="p-3 sm:p-6">
              <div className="flex items-center justify-between gap-2">
                <div className="min-w-0">
                  <p className="text-xs sm:text-sm text-gray-600 mb-0.5 sm:mb-1 truncate">{stat.title}</p>
                  <p className="text-xl sm:text-3xl font-bold text-gray-900">{stat.value}</p>
                  <p className="text-[11px] sm:text-xs text-gray-500 mt-0.5 sm:mt-1 truncate">{stat.description}</p>
                </div>
                <div className={`${stat.color} p-2 sm:p-4 rounded-full shrink-0`}>
                  {stat.icon}
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      <div className="mb-8">
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <TrendingUp className="w-5 h-5" />
              Thống kê nhanh
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-4">
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-sm text-gray-600">Học sinh đang hoạt động</span>
                <span className="font-semibold text-blue-600">{activeStudents}</span>
              </div>
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-sm text-gray-600">Lớp đang hoạt động</span>
                <span className="font-semibold text-green-600">{activeClasses}</span>
              </div>
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-sm text-gray-600">GLV trưởng nhóm</span>
                <span className="font-semibold text-purple-600">{leaderCount}</span>
              </div>
              <div className="flex justify-between items-center p-3 bg-gray-50 rounded-lg">
                <span className="text-sm text-gray-600">Tỷ lệ điểm danh hôm nay</span>
                <span className="font-semibold text-orange-600">
                  {students.length > 0 ? `${Math.round((todayAttendance / students.length) * 100)}%` : '0%'}
                </span>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Hướng dẫn sử dụng nhanh</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-2 lg:grid-cols-4 gap-2 sm:gap-4">
            <div className="p-2.5 sm:p-4 border rounded-lg hover:border-blue-500 transition-colors cursor-pointer">
              <h3 className="text-sm sm:text-base font-semibold mb-1 sm:mb-2">👨‍🎓 Quản lý Học sinh</h3>
              <p className="text-xs sm:text-sm text-gray-600">Thêm, sửa, xóa và tìm kiếm thông tin học sinh</p>
            </div>
            <div className="p-2.5 sm:p-4 border rounded-lg hover:border-green-500 transition-colors cursor-pointer">
              <h3 className="text-sm sm:text-base font-semibold mb-1 sm:mb-2">📚 Quản lý Lớp</h3>
              <p className="text-xs sm:text-sm text-gray-600">Tổ chức và quản lý các lớp học</p>
            </div>
            <div className="p-2.5 sm:p-4 border rounded-lg hover:border-purple-500 transition-colors cursor-pointer">
              <h3 className="text-sm sm:text-base font-semibold mb-1 sm:mb-2">👨‍🏫 Quản lý GLV</h3>
              <p className="text-xs sm:text-sm text-gray-600">Quản lý Giáo Lý Viên và phân công</p>
            </div>
            <div className="p-2.5 sm:p-4 border rounded-lg hover:border-orange-500 transition-colors cursor-pointer">
              <h3 className="text-sm sm:text-base font-semibold mb-1 sm:mb-2">📊 Điểm danh</h3>
              <p className="text-xs sm:text-sm text-gray-600">Điểm danh thủ công hoặc qua QR Code</p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
};
