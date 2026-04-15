import React, { useState, useEffect } from 'react';
import { attendanceService } from '../../services/attendanceService';
import { studentService } from '../../services/studentService';
import { useToast } from '../../components/ui/Toast';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { Modal } from '../../components/ui/Modal';
import { usePermissions } from '../../hooks/usePermissions';
import { Search, QrCode, Calendar, CheckCircle, XCircle, Clock, AlertCircle, Eye } from 'lucide-react';
import QRCode from 'react-qr-code';
import type { Attendance, AttendanceStatus, Student } from '../../types';

export const AttendancePage: React.FC = () => {
  const [attendances, setAttendances] = useState<Attendance[]>([]);
  const [students, setStudents] = useState<Student[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [selectedDate, setSelectedDate] = useState(new Date().toISOString().split('T')[0]);
  const [statusFilter, setStatusFilter] = useState<'ALL' | AttendanceStatus>('ALL');
  const [showModal, setShowModal] = useState(false);
  const [showQrModal, setShowQrModal] = useState(false);
  const [selectedStudent, setSelectedStudent] = useState<Student | null>(null);
  const [qrInput, setQrInput] = useState('');
  const { showToast } = useToast();
  const { isUser } = usePermissions();

  useEffect(() => {
    loadStudents();
  }, []);

  useEffect(() => {
    if (selectedDate) {
      loadAttendanceByDate();
    }
  }, [selectedDate, statusFilter]);

  const loadStudents = async () => {
    try {
      const response = await studentService.getAllStudents({ status: 'ACTIVE', size: 100 });
      if (response.success) {
        setStudents(response.data.content);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách học sinh');
    }
  };

  const loadAttendanceByDate = async () => {
    setIsLoading(true);
    try {
      const response = await attendanceService.getAttendanceByDate(selectedDate);
      if (response.success) {
        let filteredData = response.data;
        if (statusFilter !== 'ALL') {
          filteredData = filteredData.filter(att => att.status === statusFilter);
        }
        setAttendances(filteredData);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách điểm danh');
    } finally {
      setIsLoading(false);
    }
  };

  const handleRecordAttendance = async (studentId: number, status: AttendanceStatus, notes?: string) => {
    try {
      await attendanceService.recordAttendance({ studentId, status, notes });
      showToast('success', 'Điểm danh thành công');
      loadAttendanceByDate();
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi điểm danh');
    }
  };

  const handleQrScan = async () => {
    if (!qrInput.trim()) {
      showToast('warning', 'Vui lòng nhập mã QR');
      return;
    }

    try {
      const response = await attendanceService.recordAttendanceByQr({ qrCode: qrInput });
      if (response.success) {
        showToast('success', `Điểm danh thành công: ${response.data.student.firstName} ${response.data.student.lastName}`);
        setQrInput('');
        loadAttendanceByDate();
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Mã QR không hợp lệ');
    }
  };

  const getStatusIcon = (status: AttendanceStatus) => {
    switch (status) {
      case 'PRESENT':
        return <CheckCircle className="w-5 h-5 text-green-600" />;
      case 'ABSENT':
        return <XCircle className="w-5 h-5 text-red-600" />;
      case 'LATE':
        return <Clock className="w-5 h-5 text-yellow-600" />;
      case 'EXCUSED':
        return <AlertCircle className="w-5 h-5 text-blue-600" />;
    }
  };

  const getStatusLabel = (status: AttendanceStatus) => {
    const labels: Record<AttendanceStatus, string> = {
      PRESENT: 'Có mặt',
      ABSENT: 'Vắng mặt',
      LATE: 'Đi muộn',
      EXCUSED: 'Có phép',
    };
    return labels[status];
  };

  const getStatusColor = (status: AttendanceStatus) => {
    const colors: Record<AttendanceStatus, string> = {
      PRESENT: 'bg-green-100 text-green-800',
      ABSENT: 'bg-red-100 text-red-800',
      LATE: 'bg-yellow-100 text-yellow-800',
      EXCUSED: 'bg-blue-100 text-blue-800',
    };
    return colors[status];
  };

  return (
    <div className="p-6">
      <Card>
        <CardHeader>
          <CardTitle>Quản Lý Điểm Danh</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex gap-4 mb-4 flex-wrap">
            <Input
              type="date"
              value={selectedDate}
              onChange={(e) => setSelectedDate(e.target.value)}
              className="w-48"
            />
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value as any)}
              className="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">Tất cả trạng thái</option>
              <option value="PRESENT">Có mặt</option>
              <option value="ABSENT">Vắng mặt</option>
              <option value="LATE">Đi muộn</option>
              <option value="EXCUSED">Có phép</option>
            </select>
            {!isUser && (
              <>
                <Button onClick={() => setShowModal(true)}>
                  <Search className="w-4 h-4 mr-2" />
                  Điểm danh thủ công
                </Button>
                <Button onClick={() => setShowQrModal(true)} variant="outline">
                  <QrCode className="w-4 h-4 mr-2" />
                  Quét QR Code
                </Button>
              </>
            )}
          </div>

          {isLoading ? (
            <div className="text-center py-8">Đang tải...</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead>
                  <tr className="border-b">
                    <th className="text-left p-3">Mã HS</th>
                    <th className="text-left p-3">Họ tên</th>
                    <th className="text-left p-3">Ngày</th>
                    <th className="text-left p-3">Trạng thái</th>
                    <th className="text-left p-3">Ghi chú</th>
                  </tr>
                </thead>
                <tbody>
                  {attendances.map((attendance) => (
                    <tr key={attendance.id} className="border-b hover:bg-gray-50">
                      <td className="p-3">{attendance.student.studentCode}</td>
                      <td className="p-3 font-medium">
                        {attendance.student.firstName} {attendance.student.lastName}
                      </td>
                      <td className="p-3">{attendance.attendanceDate}</td>
                      <td className="p-3">
                        <div className="flex items-center gap-2">
                          {getStatusIcon(attendance.status)}
                          <span className={`px-2 py-1 rounded-full text-xs ${getStatusColor(attendance.status)}`}>
                            {getStatusLabel(attendance.status)}
                          </span>
                        </div>
                      </td>
                      <td className="p-3">{attendance.notes || '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {attendances.length === 0 && (
                <div className="text-center py-8 text-gray-500">
                  Chưa có dữ liệu điểm danh cho ngày này
                </div>
              )}
            </div>
          )}
        </CardContent>
      </Card>

      {!isUser && (
        <Modal
          isOpen={showModal}
          onClose={() => setShowModal(false)}
          title="Điểm danh thủ công"
        >
          <ManualAttendanceForm
            students={students}
            onRecord={handleRecordAttendance}
            onCancel={() => setShowModal(false)}
          />
        </Modal>
      )}

      {!isUser && (
        <Modal
          isOpen={showQrModal}
          onClose={() => setShowQrModal(false)}
          title="Quét QR Code"
        >
        <div className="space-y-4">
          <Input
            label="Nhập mã QR Code"
            value={qrInput}
            onChange={(e) => setQrInput(e.target.value)}
            placeholder="Nhập mã QR từ học sinh"
          />
          <Button onClick={handleQrScan} className="w-full">
            <QrCode className="w-4 h-4 mr-2" />
            Xác nhận điểm danh
          </Button>
          <div className="border-t pt-4">
            <p className="text-sm text-gray-600 mb-2">Hoặc chọn học sinh để xem QR Code:</p>
            <select
              value={selectedStudent?.id || ''}
              onChange={(e) => {
                const student = students.find(s => s.id === parseInt(e.target.value));
                setSelectedStudent(student || null);
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="">Chọn học sinh</option>
              {students.map((student) => (
                <option key={student.id} value={student.id}>
                  {student.studentCode} - {student.firstName} {student.lastName}
                </option>
              ))}
            </select>
            {selectedStudent && (
              <div className="mt-4 flex flex-col items-center">
                <QRCode value={selectedStudent.qrCode} size={200} />
                <p className="mt-2 text-sm text-gray-600">{selectedStudent.qrCode}</p>
              </div>
            )}
          </div>
        </div>
        </Modal>
      )}
    </div>
  );
};

const ManualAttendanceForm: React.FC<{
  students: Student[];
  onRecord: (studentId: number, status: AttendanceStatus, notes?: string) => void;
  onCancel: () => void;
}> = ({ students, onRecord, onCancel }) => {
  const [selectedStudentId, setSelectedStudentId] = useState<number>(0);
  const [status, setStatus] = useState<AttendanceStatus>('PRESENT');
  const [notes, setNotes] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (selectedStudentId === 0) {
      return;
    }
    onRecord(selectedStudentId, status, notes);
    setSelectedStudentId(0);
    setStatus('PRESENT');
    setNotes('');
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Học sinh</label>
        <select
          value={selectedStudentId}
          onChange={(e) => setSelectedStudentId(parseInt(e.target.value))}
          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
          required
        >
          <option value={0}>Chọn học sinh</option>
          {students.map((student) => (
            <option key={student.id} value={student.id}>
              {student.studentCode} - {student.firstName} {student.lastName} ({student.className})
            </option>
          ))}
        </select>
      </div>
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Trạng thái</label>
        <select
          value={status}
          onChange={(e) => setStatus(e.target.value as AttendanceStatus)}
          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
          required
        >
          <option value="PRESENT">Có mặt</option>
          <option value="ABSENT">Vắng mặt</option>
          <option value="LATE">Đi muộn</option>
          <option value="EXCUSED">Có phép</option>
        </select>
      </div>
      <Input
        label="Ghi chú"
        value={notes}
        onChange={(e) => setNotes(e.target.value)}
        placeholder="Ghi chú (tùy chọn)"
      />
      <div className="flex gap-2 justify-end">
        <Button type="button" variant="outline" onClick={onCancel}>
          Hủy
        </Button>
        <Button type="submit">Điểm danh</Button>
      </div>
    </form>
  );
};
