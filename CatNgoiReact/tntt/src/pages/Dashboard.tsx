import React, { useState, useEffect } from 'react';
import { studentService } from '../services/studentService';
import { classService } from '../services/classService';
import { glvService } from '../services/glvService';
import { attendanceService } from '../services/attendanceService';
import { reportService } from '../services/reportService';
import { Card, CardHeader, CardTitle, CardContent } from '../components/ui/Card';
import { Button } from '../components/ui/Button';
import { Input } from '../components/ui/Input';
import { useToast } from '../components/ui/Toast';
import { usePermissions } from '../hooks/usePermissions';
import { Users, GraduationCap, UserCheck, Calendar, TrendingUp, FileSpreadsheet, FileText } from 'lucide-react';
import type { Student, Class, GLV } from '../types';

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
  const { showToast } = useToast();
  const { isAdmin } = usePermissions();

  useEffect(() => {
    loadDashboardData();
  }, []);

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
      const today = new Date().toISOString().split('T')[0];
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
      icon: <Users className="w-8 h-8 text-blue-600" />,
      color: 'bg-blue-50',
      description: 'Học sinh đang hoạt động',
    },
    {
      title: 'Tổng số lớp',
      value: activeClasses,
      icon: <GraduationCap className="w-8 h-8 text-green-600" />,
      color: 'bg-green-50',
      description: 'Lớp học đang hoạt động',
    },
    {
      title: 'Tổng số GLV',
      value: glvs.length,
      icon: <UserCheck className="w-8 h-8 text-purple-600" />,
      color: 'bg-purple-50',
      description: 'Giáo lý viên',
    },
    {
      title: 'Điểm danh hôm nay',
      value: todayAttendance,
      icon: <Calendar className="w-8 h-8 text-orange-600" />,
      color: 'bg-orange-50',
      description: new Date().toLocaleDateString('vi-VN'),
    },
  ];

  if (isLoading) {
    return (
      <div className="p-6">
        <div className="text-center py-12">Đang tải dữ liệu...</div>
      </div>
    );
  }

  return (
    <div className="p-6">
      <h1 className="text-3xl font-bold text-gray-900 mb-6">Dashboard</h1>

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

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        {stats.map((stat, index) => (
          <Card key={index} className="hover:shadow-lg transition-shadow">
            <CardContent className="p-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 mb-1">{stat.title}</p>
                  <p className="text-3xl font-bold text-gray-900">{stat.value}</p>
                  <p className="text-xs text-gray-500 mt-1">{stat.description}</p>
                </div>
                <div className={`${stat.color} p-4 rounded-full`}>
                  {stat.icon}
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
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

        <Card>
          <CardHeader>
            <CardTitle>Hoạt động gần đây</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              <div className="flex items-start gap-3 p-3 bg-blue-50 rounded-lg">
                <div className="w-2 h-2 bg-blue-600 rounded-full mt-2" />
                <div>
                  <p className="text-sm font-medium">Hệ thống đã sẵn sàng</p>
                  <p className="text-xs text-gray-500">Mọi module đã được kích hoạt</p>
                </div>
              </div>
              <div className="flex items-start gap-3 p-3 bg-green-50 rounded-lg">
                <div className="w-2 h-2 bg-green-600 rounded-full mt-2" />
                <div>
                  <p className="text-sm font-medium">Kết nối API thành công</p>
                  <p className="text-xs text-gray-500">Đồng bộ dữ liệu hoàn tất</p>
                </div>
              </div>
              <div className="flex items-start gap-3 p-3 bg-purple-50 rounded-lg">
                <div className="w-2 h-2 bg-purple-600 rounded-full mt-2" />
                <div>
                  <p className="text-sm font-medium">Chào mừng đến với TNTT Management</p>
                  <p className="text-xs text-gray-500">Hệ thống quản lý Thiếu Nhi Thánh Thể</p>
                </div>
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
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="p-4 border rounded-lg hover:border-blue-500 transition-colors cursor-pointer">
              <h3 className="font-semibold mb-2">👨‍🎓 Quản lý Học sinh</h3>
              <p className="text-sm text-gray-600">Thêm, sửa, xóa và tìm kiếm thông tin học sinh</p>
            </div>
            <div className="p-4 border rounded-lg hover:border-green-500 transition-colors cursor-pointer">
              <h3 className="font-semibold mb-2">📚 Quản lý Lớp</h3>
              <p className="text-sm text-gray-600">Tổ chức và quản lý các lớp học</p>
            </div>
            <div className="p-4 border rounded-lg hover:border-purple-500 transition-colors cursor-pointer">
              <h3 className="font-semibold mb-2">👨‍🏫 Quản lý GLV</h3>
              <p className="text-sm text-gray-600">Quản lý Giáo Lý Viên và phân công</p>
            </div>
            <div className="p-4 border rounded-lg hover:border-orange-500 transition-colors cursor-pointer">
              <h3 className="font-semibold mb-2">📊 Điểm danh</h3>
              <p className="text-sm text-gray-600">Điểm danh thủ công hoặc qua QR Code</p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
};
