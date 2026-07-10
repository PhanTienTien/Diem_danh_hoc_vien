import React, { useState } from 'react';
import { reportService } from '../../services/reportService';
import { classService } from '../../services/classService';
import { useToast } from '../../components/ui/Toast';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { usePermissions } from '../../hooks/usePermissions';
import { FileSpreadsheet, FileText, Download, Calendar } from 'lucide-react';
import type { MonthlyReport, WeeklyStudentReport, Class } from '../../types';

export const ReportPage: React.FC = () => {
  const [selectedMonth, setSelectedMonth] = useState(() => {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  });
  const [selectedClass, setSelectedClass] = useState<number | undefined>(undefined);
  const [classes, setClasses] = useState<Class[]>([]);
  const [report, setReport] = useState<MonthlyReport | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isExporting, setIsExporting] = useState<'excel' | 'pdf' | null>(null);
  const { showToast } = useToast();
  const { isAdminOrGlv } = usePermissions();

  React.useEffect(() => {
    loadClasses();
  }, []);

  const loadClasses = async () => {
    try {
      const response = await classService.getAllClasses();
      if (response.success) {
        setClasses(response.data.content || []);
      }
    } catch (error: any) {
      showToast('error', 'Lỗi khi tải danh sách lớp');
    }
  };

  const handleGenerateReport = async () => {
    setIsLoading(true);
    try {
      const response = await reportService.generateMonthlyReport(selectedMonth, selectedClass);
      if (response.success) {
        setReport(response.data);
        showToast('success', 'Tạo báo cáo thành công');
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tạo báo cáo');
    } finally {
      setIsLoading(false);
    }
  };

  const handleExportExcel = async () => {
    setIsExporting('excel');
    try {
      const blob = await reportService.exportMonthlyReportToExcel(selectedMonth, selectedClass);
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
      showToast('error', 'Lỗi khi xuất Excel');
    } finally {
      setIsExporting(null);
    }
  };

  const handleExportPdf = async () => {
    setIsExporting('pdf');
    try {
      const blob = await reportService.exportMonthlyReportToPdf(selectedMonth, selectedClass);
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
      showToast('error', 'Lỗi khi xuất PDF');
    } finally {
      setIsExporting(null);
    }
  };

  const renderWeeklyTable = (weekData: WeeklyStudentReport[] | undefined, weekNum: number) => {
    if (!weekData || weekData.length === 0) return null;

    return (
      <div key={weekNum} className="mb-6">
        <h3 className="text-lg font-semibold mb-3">Tuần {weekNum}</h3>

        {/* Mobile: card list */}
        <div className="md:hidden space-y-2">
          {weekData.map((student) => (
            <div key={student.stt} className="border rounded-lg p-3 bg-white shadow-sm">
              <div className="flex items-start justify-between gap-2">
                <div>
                  <p className="font-medium text-gray-900">{student.stt}. {student.fullName}</p>
                  {student.christianName && <p className="text-sm text-blue-700">{student.christianName}</p>}
                  <p className="text-xs text-gray-500">{student.studentCode}</p>
                </div>
                <span className="text-sm font-semibold whitespace-nowrap">{student.attendanceRate}%</span>
              </div>
              <div className="mt-2 flex gap-4 text-sm">
                <span className="text-gray-500">Tổng: {student.totalSessions}</span>
                <span className="text-green-600">Có mặt: {student.present}</span>
                <span className="text-red-600">Vắng: {student.absent}</span>
                <span className="text-yellow-600">Muộn: {student.late}</span>
              </div>
            </div>
          ))}
        </div>

        {/* Desktop: table */}
        <div className="hidden md:block overflow-x-auto">
          <table className="w-full border-collapse border border-gray-300">
            <thead>
              <tr className="bg-gray-100">
                <th className="border border-gray-300 px-3 py-2 text-left">STT</th>
                <th className="border border-gray-300 px-3 py-2 text-left">Mã HV</th>
                <th className="border border-gray-300 px-3 py-2 text-left">Tên Thánh</th>
                <th className="border border-gray-300 px-3 py-2 text-left">Họ tên</th>
                <th className="border border-gray-300 px-3 py-2 text-center">Tổng buổi</th>
                <th className="border border-gray-300 px-3 py-2 text-center">Có mặt</th>
                <th className="border border-gray-300 px-3 py-2 text-center">Vắng</th>
                <th className="border border-gray-300 px-3 py-2 text-center">Muộn</th>
                <th className="border border-gray-300 px-3 py-2 text-center">Tỷ lệ (%)</th>
              </tr>
            </thead>
            <tbody>
              {weekData.map((student) => (
                <tr key={student.stt} className="hover:bg-gray-50">
                  <td className="border border-gray-300 px-3 py-2">{student.stt}</td>
                  <td className="border border-gray-300 px-3 py-2">{student.studentCode}</td>
                  <td className="border border-gray-300 px-3 py-2">{student.christianName}</td>
                  <td className="border border-gray-300 px-3 py-2">{student.fullName}</td>
                  <td className="border border-gray-300 px-3 py-2 text-center">{student.totalSessions}</td>
                  <td className="border border-gray-300 px-3 py-2 text-center text-green-600">{student.present}</td>
                  <td className="border border-gray-300 px-3 py-2 text-center text-red-600">{student.absent}</td>
                  <td className="border border-gray-300 px-3 py-2 text-center text-yellow-600">{student.late}</td>
                  <td className="border border-gray-300 px-3 py-2 text-center font-semibold">{student.attendanceRate}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {report?.weeklySummaries[weekNum - 1] && (
          <div className="mt-3 p-3 bg-blue-50 rounded-lg">
            <p className="font-semibold">Tổng kết tuần:</p>
            <p>Trung bình có mặt: <span className="text-green-600 font-semibold">{report.weeklySummaries[weekNum - 1].avgPresent}</span></p>
            <p>Trung bình vắng: <span className="text-red-600 font-semibold">{report.weeklySummaries[weekNum - 1].avgAbsent}</span></p>
            <p>Trung bình muộn: <span className="text-yellow-600 font-semibold">{report.weeklySummaries[weekNum - 1].avgLate}</span></p>
          </div>
        )}
      </div>
    );
  };

  if (!isAdminOrGlv) {
    return (
      <div className="p-3 sm:p-6">
        <Card>
          <CardContent className="p-6">
            <p className="text-center text-gray-500">Bạn không có quyền truy cập trang này</p>
          </CardContent>
        </Card>
      </div>
    );
  }

  return (
    <div className="p-3 sm:p-6">
      <Card>
        <CardHeader>
          <CardTitle>Báo Cáo Điểm Danh Theo Tháng</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex flex-col sm:flex-row gap-4 mb-6 sm:flex-wrap">
            <div className="flex-1 min-w-[200px]">
              <label className="block text-sm font-medium text-gray-700 mb-1">Chọn tháng</label>
              <Input
                type="month"
                value={selectedMonth}
                onChange={(e) => setSelectedMonth(e.target.value)}
                className="w-full"
              />
            </div>
            <div className="flex-1 min-w-[200px]">
              <label className="block text-sm font-medium text-gray-700 mb-1">Chọn lớp (tùy chọn)</label>
              <select
                value={selectedClass || ''}
                onChange={(e) => setSelectedClass(e.target.value ? Number(e.target.value) : undefined)}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option value="">Tất cả lớp</option>
                {classes.map((cls) => (
                  <option key={cls.id} value={cls.id}>
                    {cls.className} - {cls.academicYear}
                  </option>
                ))}
              </select>
            </div>
            <div className="flex flex-wrap items-end gap-2">
              <Button onClick={handleGenerateReport} disabled={isLoading} className="flex-1 sm:flex-none">
                <Calendar className="w-4 h-4 mr-2" />
                {isLoading ? 'Đang tạo...' : 'Tạo báo cáo'}
              </Button>
              <Button
                variant="outline"
                onClick={handleExportExcel}
                disabled={!report || isExporting === 'excel'}
                className="flex-1 sm:flex-none"
              >
                <FileSpreadsheet className="w-4 h-4 mr-2" />
                {isExporting === 'excel' ? 'Đang xuất...' : 'Xuất Excel'}
              </Button>
              <Button
                variant="outline"
                onClick={handleExportPdf}
                disabled={!report || isExporting === 'pdf'}
                className="flex-1 sm:flex-none"
              >
                <FileText className="w-4 h-4 mr-2" />
                {isExporting === 'pdf' ? 'Đang xuất...' : 'Xuất PDF'}
              </Button>
            </div>
          </div>

          {report && (
            <div>
              <h2 className="text-lg sm:text-2xl font-bold mb-3 sm:mb-4">
                Báo Cáo Tháng {report.monthName} {report.year}
              </h2>

              {/* Weekly Reports */}
              {renderWeeklyTable(report.week1, 1)}
              {renderWeeklyTable(report.week2, 2)}
              {renderWeeklyTable(report.week3, 3)}
              {renderWeeklyTable(report.week4, 4)}
              {renderWeeklyTable(report.week5, 5)}

              {/* Monthly Summary */}
              <div className="mt-6 sm:mt-8 p-3 sm:p-6 bg-green-50 rounded-lg">
                <h3 className="text-lg sm:text-xl font-bold mb-3 sm:mb-4">Tổng Kết Tháng</h3>
                {report.monthlySummary && (
                  <div className="grid grid-cols-2 md:grid-cols-3 gap-2 sm:gap-4">
                    <div className="bg-white p-2.5 sm:p-4 rounded-lg shadow">
                      <p className="text-gray-600 text-xs sm:text-sm">Tổng số học viên</p>
                      <p className="text-lg sm:text-2xl font-bold text-blue-600">{report.monthlySummary.totalStudents}</p>
                    </div>
                    <div className="bg-white p-2.5 sm:p-4 rounded-lg shadow">
                      <p className="text-gray-600 text-xs sm:text-sm">Tổng buổi học</p>
                      <p className="text-lg sm:text-2xl font-bold text-green-600">{report.monthlySummary.totalSessions}</p>
                    </div>
                    <div className="bg-white p-2.5 sm:p-4 rounded-lg shadow">
                      <p className="text-gray-600 text-xs sm:text-sm">Tỷ lệ đi học TB</p>
                      <p className="text-lg sm:text-2xl font-bold text-purple-600">{report.monthlySummary.avgAttendanceRate}%</p>
                    </div>
                    <div className="bg-white p-2.5 sm:p-4 rounded-lg shadow">
                      <p className="text-gray-600 text-xs sm:text-sm">Học viên tốt nhất</p>
                      <p className="text-sm sm:text-lg font-bold text-green-600">{report.monthlySummary.bestStudent}</p>
                    </div>
                    <div className="bg-white p-2.5 sm:p-4 rounded-lg shadow">
                      <p className="text-gray-600 text-xs sm:text-sm">Học viên kém nhất</p>
                      <p className="text-sm sm:text-lg font-bold text-red-600">{report.monthlySummary.worstStudent}</p>
                    </div>
                  </div>
                )}
              </div>

              {/* Weekly Summaries Table */}
              <div className="mt-8">
                <h3 className="text-xl font-bold mb-4">Tổng Kết Các Tuần</h3>

                {/* Mobile: card list */}
                <div className="md:hidden space-y-2">
                  {report.weeklySummaries.map((summary) => (
                    <div key={summary.weekNumber} className="border rounded-lg p-3 bg-white shadow-sm">
                      <div className="flex items-center justify-between">
                        <span className="font-semibold">Tuần {summary.weekNumber}</span>
                        <span className="text-xs text-gray-500">{summary.startDate} - {summary.endDate}</span>
                      </div>
                      <div className="mt-2 flex flex-wrap gap-x-4 gap-y-1 text-sm">
                        <span className="text-green-600">TB Có mặt: {summary.avgPresent}</span>
                        <span className="text-red-600">TB Vắng: {summary.avgAbsent}</span>
                        <span className="text-yellow-600">TB Muộn: {summary.avgLate}</span>
                        <span className="text-gray-600">Số HV: {summary.totalStudents}</span>
                      </div>
                    </div>
                  ))}
                </div>

                {/* Desktop: table */}
                <div className="hidden md:block overflow-x-auto">
                  <table className="w-full border-collapse border border-gray-300">
                    <thead>
                      <tr className="bg-gray-100">
                        <th className="border border-gray-300 px-3 py-2 text-left">Tuần</th>
                        <th className="border border-gray-300 px-3 py-2 text-left">Từ ngày</th>
                        <th className="border border-gray-300 px-3 py-2 text-left">Đến ngày</th>
                        <th className="border border-gray-300 px-3 py-2 text-center">TB Có mặt</th>
                        <th className="border border-gray-300 px-3 py-2 text-center">TB Vắng</th>
                        <th className="border border-gray-300 px-3 py-2 text-center">TB Muộn</th>
                        <th className="border border-gray-300 px-3 py-2 text-center">Số HV</th>
                      </tr>
                    </thead>
                    <tbody>
                      {report.weeklySummaries.map((summary) => (
                        <tr key={summary.weekNumber} className="hover:bg-gray-50">
                          <td className="border border-gray-300 px-3 py-2 font-semibold">Tuần {summary.weekNumber}</td>
                          <td className="border border-gray-300 px-3 py-2">{summary.startDate}</td>
                          <td className="border border-gray-300 px-3 py-2">{summary.endDate}</td>
                          <td className="border border-gray-300 px-3 py-2 text-center text-green-600">{summary.avgPresent}</td>
                          <td className="border border-gray-300 px-3 py-2 text-center text-red-600">{summary.avgAbsent}</td>
                          <td className="border border-gray-300 px-3 py-2 text-center text-yellow-600">{summary.avgLate}</td>
                          <td className="border border-gray-300 px-3 py-2 text-center">{summary.totalStudents}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
};
