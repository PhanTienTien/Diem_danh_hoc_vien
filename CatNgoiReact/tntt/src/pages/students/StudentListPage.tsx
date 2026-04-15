import React, { useState, useEffect } from 'react';
import { studentService } from '../../services/studentService';
import { useToast } from '../../components/ui/Toast';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { Modal } from '../../components/ui/Modal';
import { usePermissions } from '../../hooks/usePermissions';
import { Search, Plus, Edit, Trash2, QrCode, Eye } from 'lucide-react';
import type { Student, CreateStudentRequest, UpdateStudentRequest, StudentStatus } from '../../types';

export const StudentListPage: React.FC = () => {
  const [students, setStudents] = useState<Student[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState<'ALL' | StudentStatus>('ALL');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [showModal, setShowModal] = useState(false);
  const [editingStudent, setEditingStudent] = useState<Student | null>(null);
  const [viewingStudent, setViewingStudent] = useState<Student | null>(null);
  const { showToast } = useToast();
  const { canCreate, canEdit, canDelete, isUser } = usePermissions();

  useEffect(() => {
    loadStudents();
  }, [page, statusFilter]);

  const loadStudents = async () => {
    setIsLoading(true);
    try {
      const params: any = { page, size: 10 };
      if (statusFilter !== 'ALL') params.status = statusFilter;
      
      const response = await studentService.getAllStudents(params);
      if (response.success) {
        setStudents(response.data.content);
        setTotalPages(response.data.totalPages);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách học sinh');
    } finally {
      setIsLoading(false);
    }
  };

  const handleSearch = async () => {
    if (!searchTerm) {
      loadStudents();
      return;
    }
    
    setIsLoading(true);
    try {
      const params: any = { keyword: searchTerm, page, size: 10 };
      if (statusFilter !== 'ALL') params.status = statusFilter;
      
      const response = await studentService.searchStudents(params);
      if (response.success) {
        setStudents(response.data.content);
        setTotalPages(response.data.totalPages);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tìm kiếm');
    } finally {
      setIsLoading(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Bạn có chắc chắn muốn xóa học sinh này?')) return;

    try {
      await studentService.deleteStudent(id);
      showToast('success', 'Xóa học sinh thành công');
      loadStudents();
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi xóa học sinh');
    }
  };

  const handleSave = async (data: CreateStudentRequest) => {
    try {
      if (editingStudent) {
        await studentService.updateStudent(editingStudent.id, data as UpdateStudentRequest);
        showToast('success', 'Cập nhật học sinh thành công');
      } else {
        await studentService.createStudent(data);
        showToast('success', 'Thêm học sinh thành công');
      }
      setShowModal(false);
      setEditingStudent(null);
      loadStudents();
    } catch (error: any) {
      const responseData = error.response?.data;
      if (responseData?.data && typeof responseData.data === 'object') {
        // Display field-level validation errors
        const fieldErrors = Object.entries(responseData.data)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join('\n');
        showToast('error', `Lỗi xác thực:\n${fieldErrors}`);
      } else {
        showToast('error', responseData?.message || error.message || 'Lỗi khi lưu học sinh');
      }
    }
  };

  return (
    <div className="p-6">
      <Card>
        <CardHeader>
          <CardTitle>Danh Sách Học Sinh</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex gap-4 mb-4">
            <Input
              placeholder="Tìm kiếm theo tên, mã, số điện thoại..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="flex-1"
            />
            <Button onClick={handleSearch}>
              <Search className="w-4 h-4 mr-2" />
              Tìm kiếm
            </Button>
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value as any)}
              className="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">Tất cả trạng thái</option>
              <option value="ACTIVE">Đang hoạt động</option>
              <option value="GRADUATED">Đã tốt nghiệp</option>
              <option value="INACTIVE">Dừng hoạt động</option>
            </select>
            {canCreate && (
              <Button onClick={() => { setEditingStudent(null); setShowModal(true); }}>
                <Plus className="w-4 h-4 mr-2" />
                Thêm mới
              </Button>
            )}
          </div>

          {isLoading ? (
            <div className="text-center py-8">Đang tải...</div>
          ) : (
            <>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="border-b">
                      <th className="text-left p-3">Mã HS</th>
                      <th className="text-left p-3">Họ và tên</th>
                      <th className="text-left p-3">SĐT phụ huynh</th>
                      <th className="text-left p-3">Ngày sinh</th>
                      <th className="text-left p-3">Trạng thái</th>
                      <th className="text-left p-3">Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {students.map((student) => (
                      <tr key={student.id} className="border-b hover:bg-gray-50">
                        <td className="p-3">{student.studentCode}</td>
                        <td className="p-3 font-medium text-blue-700">{student.fullName}</td>
                        <td className="p-3">{student.parentPhone || '-'}</td>
                        <td className="p-3">{student.dateOfBirth || '-'}</td>
                        <td className="p-3">
                          <span className={`px-2 py-1 rounded-full text-xs ${
                            student.status === 'ACTIVE' ? 'bg-green-100 text-green-800' :
                            student.status === 'GRADUATED' ? 'bg-blue-100 text-blue-800' :
                            'bg-red-100 text-red-800'
                          }`}>
                            {student.status === 'ACTIVE' ? 'Đang hoạt động' :
                             student.status === 'GRADUATED' ? 'Đã tốt nghiệp' :
                             'Dừng hoạt động'}
                          </span>
                        </td>
                        <td className="p-3">
                          <div className="flex gap-2">
                            {isUser ? (
                              <Button size="sm" variant="outline" onClick={() => { setViewingStudent(student); setShowModal(true); }}>
                                <Eye className="w-4 h-4" />
                              </Button>
                            ) : (
                              <>
                                <Button size="sm" variant="outline" onClick={() => { setEditingStudent(student); setShowModal(true); }}>
                                  <Edit className="w-4 h-4" />
                                </Button>
                                <Button size="sm" variant="danger" onClick={() => handleDelete(student.id)}>
                                  <Trash2 className="w-4 h-4" />
                                </Button>
                              </>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="flex justify-between items-center mt-4">
                <span className="text-sm text-gray-600">
                  Trang {page + 1} / {totalPages}
                </span>
                <div className="flex gap-2">
                  <Button
                    variant="outline"
                    onClick={() => setPage((p) => Math.max(0, p - 1))}
                    disabled={page === 0}
                  >
                    Trước
                  </Button>
                  <Button
                    variant="outline"
                    onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                    disabled={page >= totalPages - 1}
                  >
                    Sau
                  </Button>
                </div>
              </div>
            </>
          )}
        </CardContent>
      </Card>

      <Modal
        isOpen={showModal}
        onClose={() => { setShowModal(false); setEditingStudent(null); setViewingStudent(null); }}
        title={viewingStudent ? 'Xem chi tiết học sinh' : (editingStudent ? 'Cập nhật học sinh' : 'Thêm học sinh mới')}
        size="lg"
      >
        {viewingStudent ? (
          <StudentView student={viewingStudent} onClose={() => { setShowModal(false); setViewingStudent(null); }} />
        ) : (
          <StudentForm
            student={editingStudent}
            onSave={handleSave}
            onCancel={() => { setShowModal(false); setEditingStudent(null); }}
            readOnly={!canEdit && !!editingStudent}
          />
        )}
      </Modal>
    </div>
  );
};

const StudentForm: React.FC<{
  student?: Student | null;
  onSave: (data: CreateStudentRequest) => void;
  onCancel: () => void;
  readOnly?: boolean;
}> = ({ student, onSave, onCancel, readOnly }) => {
  const [formData, setFormData] = useState<CreateStudentRequest>({
    fullName: student?.fullName || '',
    dateOfBirth: student?.dateOfBirth || '',
    parentPhone: student?.parentPhone || '',
    parentEmail: student?.parentEmail || '',
    address: student?.address || '',
  });

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSave(formData);
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <Input
        label="Họ và tên"
        value={formData.fullName}
        onChange={(e) => setFormData({ ...formData, fullName: e.target.value })}
        required
        disabled={readOnly}
        placeholder="VD: Nguyễn Văn A"
      />
      <div className="grid grid-cols-2 gap-4">
        <Input
          label="Ngày sinh"
          type="date"
          value={formData.dateOfBirth}
          onChange={(e) => setFormData({ ...formData, dateOfBirth: e.target.value })}
          required
          disabled={readOnly}
        />
        <Input
          label="SĐT phụ huynh"
          value={formData.parentPhone}
          onChange={(e) => setFormData({ ...formData, parentPhone: e.target.value })}
          required
          disabled={readOnly}
          placeholder="VD: 0901234567"
        />
      </div>
      <Input
        label="Email phụ huynh"
        type="email"
        value={formData.parentEmail || ''}
        onChange={(e) => setFormData({ ...formData, parentEmail: e.target.value })}
        disabled={readOnly}
        placeholder="VD: phuhuynh@email.com (không bắt buộc)"
      />
      <Input
        label="Địa chỉ"
        value={formData.address || ''}
        onChange={(e) => setFormData({ ...formData, address: e.target.value })}
        disabled={readOnly}
        placeholder="VD: 123 Đường ABC, Quận 1, TP.HCM (không bắt buộc)"
      />
      <div className="flex gap-2 justify-end">
        <Button type="button" variant="outline" onClick={onCancel}>
          {readOnly ? 'Đóng' : 'Hủy'}
        </Button>
        {!readOnly && <Button type="submit">Lưu</Button>}
      </div>
    </form>
  );
};

const StudentView: React.FC<{
  student: Student;
  onClose: () => void;
}> = ({ student, onClose }) => {
  const getStatusLabel = (status: StudentStatus) => {
    const labels = {
      ACTIVE: 'Đang hoạt động',
      GRADUATED: 'Đã tốt nghiệp',
      INACTIVE: 'Dừng hoạt động',
    };
    return labels[status];
  };

  const getStatusColor = (status: StudentStatus) => {
    const colors = {
      ACTIVE: 'bg-green-100 text-green-800',
      GRADUATED: 'bg-blue-100 text-blue-800',
      INACTIVE: 'bg-red-100 text-red-800',
    };
    return colors[status];
  };

  return (
    <div className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="text-sm font-medium text-gray-700">Mã học sinh</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border">{student.studentCode}</p>
        </div>
        <div>
          <label className="text-sm font-medium text-gray-700">Mã QR</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border font-mono text-xs">{student.qrCode}</p>
        </div>
      </div>
      <div>
        <label className="text-sm font-medium text-gray-700">Họ và tên</label>
        <p className="mt-1 p-2 bg-gray-50 rounded border font-medium text-blue-700">{student.fullName}</p>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="text-sm font-medium text-gray-700">Ngày sinh</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border">{student.dateOfBirth || '-'}</p>
        </div>
        <div>
          <label className="text-sm font-medium text-gray-700">Ngày tham gia</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border">{student.joinDate || '-'}</p>
        </div>
      </div>
      <div>
        <label className="text-sm font-medium text-gray-700">SĐT phụ huynh</label>
        <p className="mt-1 p-2 bg-gray-50 rounded border">{student.parentPhone || '-'}</p>
      </div>
      <div>
        <label className="text-sm font-medium text-gray-700">Email phụ huynh</label>
        <p className="mt-1 p-2 bg-gray-50 rounded border">{student.parentEmail || '-'}</p>
      </div>
      <div>
        <label className="text-sm font-medium text-gray-700">Địa chỉ</label>
        <p className="mt-1 p-2 bg-gray-50 rounded border">{student.address || '-'}</p>
      </div>
      <div>
        <label className="text-sm font-medium text-gray-700">Trạng thái</label>
        <p className="mt-1">
          <span className={`px-2 py-1 rounded-full text-xs ${getStatusColor(student.status)}`}>
            {getStatusLabel(student.status)}
          </span>
        </p>
      </div>
      <div className="flex gap-2 justify-end pt-4">
        <Button variant="outline" onClick={onClose}>Đóng</Button>
      </div>
    </div>
  );
};
