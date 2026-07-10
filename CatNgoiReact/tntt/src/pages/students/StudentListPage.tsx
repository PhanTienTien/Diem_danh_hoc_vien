import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useLocation } from 'react-router-dom';
import { studentService } from '../../services/studentService';
import { classService } from '../../services/classService';
import { useToast } from '../../components/ui/Toast';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { Modal } from '../../components/ui/Modal';
import { usePermissions } from '../../hooks/usePermissions';
import { Search, Plus, Edit, Trash2, QrCode, Eye, RefreshCw, Download } from 'lucide-react';
import type { Student, CreateStudentRequest, UpdateStudentRequest, StudentStatus, Class } from '../../types';
import QRCode from 'qrcode';

export const StudentListPage: React.FC = () => {
  const [students, setStudents] = useState<Student[]>([]);
  const [classes, setClasses] = useState<Class[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState<'ALL' | StudentStatus>('ALL');
  const [classFilter, setClassFilter] = useState<number | 'ALL'>('ALL');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [showModal, setShowModal] = useState(false);
  const [editingStudent, setEditingStudent] = useState<Student | null>(null);
  const [viewingStudent, setViewingStudent] = useState<Student | null>(null);
  const [preselectedClass, setPreselectedClass] = useState<Class | null>(null);
  const { showToast } = useToast();
  const { canCreate, canEdit, canDelete, isUser, isGlv } = usePermissions();
  const location = useLocation();
  const canManageStudents = canCreate || isGlv;
  const canUpdateStudents = canEdit || isGlv;

  // Single effect for all data fetching to avoid double load on mount
  const debounceRef = useRef<NodeJS.Timeout | undefined>(undefined);
  useEffect(() => {
    loadClasses();

    // Handle preselected class from navigation state (e.g., from ClassListPage)
    const navState = location.state as { preselectedClass?: Class } | null;
    if (navState?.preselectedClass && canManageStudents) {
      setPreselectedClass(navState.preselectedClass);
      setShowModal(true);
      // Clear the state so it doesn't reopen on refresh
      window.history.replaceState({}, document.title);
    }
  }, [canManageStudents, location.state]);

  // Reset to page 0 when filters change
  useEffect(() => {
    setPage(0);
  }, [classFilter, statusFilter]);

  // Auto-search with debounce when searchTerm/page/statusFilter/classFilter changes
  useEffect(() => {
    if (debounceRef.current) {
      clearTimeout(debounceRef.current);
    }
    debounceRef.current = setTimeout(() => {
      if (searchTerm) {
        handleSearch();
      } else {
        loadStudents();
      }
    }, 300); // 300ms debounce
    return () => {
      if (debounceRef.current) {
        clearTimeout(debounceRef.current);
      }
    };
  }, [searchTerm, page, statusFilter, classFilter]);

  const loadClasses = async () => {
    try {
      const response = await classService.getAllClasses({ size: 100 });
      if (response.success) {
        setClasses(response.data.content);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách lớp');
    }
  };

  const loadStudents = async () => {
    setIsLoading(true);
    try {
      if (classFilter !== 'ALL') {
        const selectedClass = classes.find(c => c.id === classFilter);
        const response = await studentService.getStudentsByClass(classFilter as number, selectedClass?.academicYear);
        if (response.success) {
          let data = response.data;
          if (statusFilter !== 'ALL') data = data.filter(s => s.status === statusFilter);
          setTotalPages(Math.max(1, Math.ceil(data.length / 10)));
          setStudents(data.slice(page * 10, (page + 1) * 10));
        }
      } else {
        const params: any = { page, size: 10 };
        if (statusFilter !== 'ALL') params.status = statusFilter;
        const response = await studentService.getAllStudents(params);
        if (response.success) {
          setStudents(response.data.content);
          setTotalPages(response.data.totalPages);
        }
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
      if (classFilter !== 'ALL') {
        const selectedClass = classes.find(c => c.id === classFilter);
        const response = await studentService.getStudentsByClass(classFilter as number, selectedClass?.academicYear);
        if (response.success) {
          const kw = searchTerm.toLowerCase();
          let data = response.data.filter(s =>
            s.fullName.toLowerCase().includes(kw) ||
            s.studentCode.toLowerCase().includes(kw) ||
            (s.christianName?.toLowerCase().includes(kw)) ||
            (s.parentPhone?.includes(kw))
          );
          if (statusFilter !== 'ALL') data = data.filter(s => s.status === statusFilter);
          setTotalPages(Math.max(1, Math.ceil(data.length / 10)));
          setStudents(data.slice(page * 10, (page + 1) * 10));
        }
      } else {
        const params: any = { keyword: searchTerm, page, size: 10 };
        if (statusFilter !== 'ALL') params.status = statusFilter;
        const response = await studentService.searchStudents(params);
        if (response.success) {
          setStudents(response.data.content);
          setTotalPages(response.data.totalPages);
        }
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

  const handleDownloadQR = async (student: Student) => {
    try {
      // Generate QR code as data URL
      const qrDataUrl = await QRCode.toDataURL(student.qrCode, {
        width: 400,
        margin: 2,
        color: {
          dark: '#000000',
          light: '#ffffff',
        },
      });

      // Create a canvas to add text below the QR code
      const canvas = document.createElement('canvas');
      const ctx = canvas.getContext('2d');
      if (!ctx) return;

      const img = new Image();
      img.onload = () => {
        // Set canvas size (QR + space for text)
        canvas.width = 400;
        canvas.height = 480; // 400 for QR + 80 for text

        // Fill white background
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(0, 0, canvas.width, canvas.height);

        // Draw QR code
        ctx.drawImage(img, 0, 0, 400, 400);

        // Add student info text
        ctx.fillStyle = '#000000';
        ctx.font = 'bold 16px Arial';
        ctx.textAlign = 'center';
        ctx.fillText(`Mã: ${student.studentCode}`, 200, 425);
        ctx.font = '14px Arial';
        ctx.fillText(student.fullName, 200, 450);
        if (student.christianName) {
          ctx.fillText(`(${student.christianName})`, 200, 470);
        }

        // Download the image
        const link = document.createElement('a');
        link.download = `QR_${student.studentCode}_${student.fullName.replace(/\s+/g, '_')}.png`;
        link.href = canvas.toDataURL('image/png');
        link.click();

        showToast('success', 'Đã tải mã QR thành công');
      };
      img.src = qrDataUrl;
    } catch (error) {
      showToast('error', 'Lỗi khi tạo mã QR');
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

  const renderActions = (student: Student) => (
    <>
      <Button size="sm" variant="outline" onClick={() => handleDownloadQR(student)} title="Tải mã QR">
        <Download className="w-4 h-4" />
      </Button>
      {isUser ? (
        <Button size="sm" variant="outline" onClick={() => { setViewingStudent(student); setShowModal(true); }}>
          <Eye className="w-4 h-4" />
        </Button>
      ) : (
        <>
          {canUpdateStudents ? (
            <Button size="sm" variant="outline" onClick={() => { setEditingStudent(student); setShowModal(true); }}>
              <Edit className="w-4 h-4" />
            </Button>
          ) : (
            <Button size="sm" variant="outline" onClick={() => { setViewingStudent(student); setShowModal(true); }}>
              <Eye className="w-4 h-4" />
            </Button>
          )}
          {canDelete && (
            <Button size="sm" variant="danger" onClick={() => handleDelete(student.id)}>
              <Trash2 className="w-4 h-4" />
            </Button>
          )}
        </>
      )}
    </>
  );

  const statusBadge = (status: StudentStatus) => (
    <span className={`px-2 py-1 rounded-full text-xs ${
      status === 'ACTIVE' ? 'bg-green-100 text-green-800' :
      status === 'GRADUATED' ? 'bg-blue-100 text-blue-800' :
      'bg-red-100 text-red-800'
    }`}>
      {status === 'ACTIVE' ? 'Đang hoạt động' :
       status === 'GRADUATED' ? 'Đã tốt nghiệp' :
       'Dừng hoạt động'}
    </span>
  );

  return (
    <div className="p-3 sm:p-6">
      <Card>
        <CardHeader>
          <CardTitle>Danh Sách Học Sinh</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex gap-4 mb-4 flex-wrap">
            <div className="relative flex-1 min-w-[200px]">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
              <Input
                placeholder="Tìm kiếm theo tên, mã, số điện thoại..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="pl-10"
              />
            </div>
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value as any)}
              className="flex-1 min-w-[140px] sm:flex-none px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">Tất cả trạng thái</option>
              <option value="ACTIVE">Đang hoạt động</option>
              <option value="GRADUATED">Đã tốt nghiệp</option>
              <option value="INACTIVE">Dừng hoạt động</option>
            </select>
            <select
              value={classFilter}
              onChange={(e) => setClassFilter(e.target.value === 'ALL' ? 'ALL' : parseInt(e.target.value))}
              className="flex-1 min-w-[140px] sm:flex-none px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">Tất cả lớp</option>
              {classes.map(cls => (
                <option key={cls.id} value={cls.id}>
                  {cls.className} ({cls.academicYear})
                </option>
              ))}
            </select>
            {canManageStudents && (
              <Button className="w-full sm:w-auto" onClick={() => { setEditingStudent(null); setShowModal(true); }}>
                <Plus className="w-4 h-4 mr-2" />
                Thêm mới
              </Button>
            )}
          </div>

          {isLoading ? (
            <div className="text-center py-8">Đang tải...</div>
          ) : (
            <>
              {/* Mobile: card list */}
              <div className="md:hidden space-y-2">
                {students.map((student) => (
                  <div key={student.id} className="border rounded-lg p-3 bg-white shadow-sm">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <p className="font-semibold text-gray-900">{student.fullName}</p>
                        {student.christianName && (
                          <p className="text-sm text-blue-700 font-medium">{student.christianName}</p>
                        )}
                        <p className="text-xs text-gray-500 mt-0.5">Mã: {student.studentCode}</p>
                      </div>
                      {statusBadge(student.status)}
                    </div>
                    <div className="mt-2 grid grid-cols-2 gap-1.5 text-sm">
                      <div>
                        <span className="text-gray-500 block text-xs">Lớp</span>
                        {student.classInfo ? (
                          <span className="inline-block mt-0.5 px-2 py-0.5 bg-purple-100 text-purple-800 rounded text-xs">
                            {student.classInfo.className}
                          </span>
                        ) : (
                          <span className="text-gray-400">-</span>
                        )}
                      </div>
                      <div>
                        <span className="text-gray-500 block text-xs">Ngày sinh</span>
                        <span>{student.dateOfBirth || '-'}</span>
                      </div>
                      <div className="col-span-2">
                        <span className="text-gray-500 block text-xs">SĐT phụ huynh</span>
                        <span>{student.parentPhone || '-'}</span>
                      </div>
                    </div>
                    <div className="mt-2 flex gap-2 flex-wrap border-t pt-2">
                      {renderActions(student)}
                    </div>
                  </div>
                ))}
              </div>

              {/* Desktop: table */}
              <div className="hidden md:block overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="border-b">
                      <th className="text-left p-3">Mã HS</th>
                      <th className="text-left p-3">Tên Thánh</th>
                      <th className="text-left p-3">Họ và tên</th>
                      <th className="text-left p-3">Lớp</th>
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
                        <td className="p-3 font-medium text-blue-700">{student.christianName || '-'}</td>
                        <td className="p-3">{student.fullName}</td>
                        <td className="p-3">
                          {student.classInfo ? (
                            <span className="px-2 py-1 bg-purple-100 text-purple-800 rounded text-xs">
                              {student.classInfo.className}
                            </span>
                          ) : (
                            <span className="text-gray-400">-</span>
                          )}
                        </td>
                        <td className="p-3">{student.parentPhone || '-'}</td>
                        <td className="p-3">{student.dateOfBirth || '-'}</td>
                        <td className="p-3">{statusBadge(student.status)}</td>
                        <td className="p-3">
                          <div className="flex gap-2">
                            {renderActions(student)}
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
            allStudents={students}
            classes={classes}
            preselectedClass={preselectedClass}
            onSave={handleSave}
            onCancel={() => { setShowModal(false); setEditingStudent(null); setPreselectedClass(null); }}
            readOnly={!canUpdateStudents && !!editingStudent}
          />
        )}
      </Modal>
    </div>
  );
};

const QrCodeDisplay: React.FC<{ student: Student }> = ({ student }) => {
  const [qrUrl, setQrUrl] = useState<string>('');
  const { showToast } = useToast();

  useEffect(() => {
    const generateQR = async () => {
      try {
        const url = await QRCode.toDataURL(student.qrCode, {
          width: 200,
          margin: 2,
        });
        setQrUrl(url);
      } catch (error) {
        console.error('Failed to generate QR code', error);
      }
    };
    generateQR();
  }, [student.qrCode]);

  const handleDownload = async () => {
    try {
      const qrDataUrl = await QRCode.toDataURL(student.qrCode, {
        width: 400,
        margin: 2,
      });

      const canvas = document.createElement('canvas');
      const ctx = canvas.getContext('2d');
      if (!ctx) return;

      const img = new Image();
      img.onload = () => {
        canvas.width = 400;
        canvas.height = 480;
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(0, 0, canvas.width, canvas.height);
        ctx.drawImage(img, 0, 0, 400, 400);
        ctx.fillStyle = '#000000';
        ctx.font = 'bold 16px Arial';
        ctx.textAlign = 'center';
        ctx.fillText(`Mã: ${student.studentCode}`, 200, 425);
        ctx.font = '14px Arial';
        ctx.fillText(student.fullName, 200, 450);
        if (student.christianName) {
          ctx.fillText(`(${student.christianName})`, 200, 470);
        }

        const link = document.createElement('a');
        link.download = `QR_${student.studentCode}_${student.fullName.replace(/\s+/g, '_')}.png`;
        link.href = canvas.toDataURL('image/png');
        link.click();
        showToast('success', 'Đã tải mã QR thành công');
      };
      img.src = qrDataUrl;
    } catch (error) {
      showToast('error', 'Lỗi khi tải mã QR');
    }
  };

  return (
    <div className="border rounded-lg p-4 bg-gray-50">
      <label className="text-sm font-medium text-gray-700 block mb-2">Mã QR</label>
      <div className="flex flex-col items-center gap-3">
        {qrUrl ? (
          <img src={qrUrl} alt="QR Code" className="w-48 h-48" />
        ) : (
          <div className="w-48 h-48 bg-gray-200 rounded flex items-center justify-center">
            <span className="text-gray-500 text-sm">Đang tạo...</span>
          </div>
        )}
        <Button size="sm" variant="outline" onClick={handleDownload}>
          <Download className="w-4 h-4 mr-2" />
          Tải mã QR
        </Button>
      </div>
    </div>
  );
};

const generateNextStudentCode = (existingStudents: Student[]): string => {
  // Extract all CN codes from existing students
  const codes = existingStudents
    .map(s => s.studentCode)
    .filter(code => code?.startsWith('CN'))
    .map(code => {
      const match = code.match(/CN(\d+)/);
      return match ? parseInt(match[1], 10) : 0;
    });

  const maxNum = codes.length > 0 ? Math.max(...codes) : 0;
  const nextNum = maxNum + 1;
  return `CN${String(nextNum).padStart(3, '0')}`;
};

const StudentForm: React.FC<{
  student?: Student | null;
  allStudents?: Student[];
  classes?: Class[];
  preselectedClass?: Class | null;
  onSave: (data: CreateStudentRequest) => void;
  onCancel: () => void;
  readOnly?: boolean;
}> = ({ student, allStudents = [], classes = [], preselectedClass, onSave, onCancel, readOnly }) => {
  const { showToast } = useToast();
  // School year runs Aug -> Jul (matches ReportServiceImpl.academicYearRange's fallback
  // on the backend), so before August the active year still started the previous
  // calendar year — otherwise this defaults new students into a not-yet-started year.
  const now = new Date();
  const currentYear = (now.getMonth() >= 7 ? now.getFullYear() : now.getFullYear() - 1).toString();
  const [allStudentsForCode, setAllStudentsForCode] = useState<Student[]>(allStudents);
  const [isLoadingAllStudents, setIsLoadingAllStudents] = useState(false);
  const [formData, setFormData] = useState<CreateStudentRequest & { status?: StudentStatus }>({
    studentCode: student?.studentCode || generateNextStudentCode(allStudents),
    christianName: student?.christianName || '',
    fullName: student?.fullName || '',
    dateOfBirth: student?.dateOfBirth || '',
    parentPhone: student?.parentPhone || '',
    classId: student?.classInfo?.id || preselectedClass?.id,
    academicYear: student?.classInfo?.academicYear || preselectedClass?.academicYear || `${currentYear}-${parseInt(currentYear) + 1}`,
    status: student?.status || 'ACTIVE',
  });

  // Fetch all students from database for accurate code generation
  useEffect(() => {
    if (!student) {
      fetchAllStudentsForCode();
    }
  }, []);

  const fetchAllStudentsForCode = async () => {
    setIsLoadingAllStudents(true);
    try {
      const response = await studentService.getAllStudents({ size: 1000 });
      if (response.success) {
        setAllStudentsForCode(response.data.content);
        // Update the initial code with the correct value
        setFormData(prev => ({
          ...prev,
          studentCode: generateNextStudentCode(response.data.content)
        }));
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách học sinh');
    } finally {
      setIsLoadingAllStudents(false);
    }
  };

  const regenerateCode = () => {
    if (!readOnly) {
      setFormData({ ...formData, studentCode: generateNextStudentCode(allStudentsForCode) });
    }
  };

  const validateForm = (): boolean => {
    // Validation khi tạo học sinh mới
    if (!student) {
      if (!formData.studentCode || formData.studentCode.trim().length === 0) {
        showToast('error', 'Mã học sinh không được để trống');
        return false;
      }

      if (formData.studentCode.length > 20) {
        showToast('error', 'Mã học sinh không được quá 20 ký tự');
        return false;
      }

      if (!formData.fullName || formData.fullName.trim().length === 0) {
        showToast('error', 'Họ và tên không được để trống');
        return false;
      }

      if (formData.fullName.length > 100) {
        showToast('error', 'Họ và tên không được quá 100 ký tự');
        return false;
      }

      if (!formData.parentPhone || formData.parentPhone.trim().length === 0) {
        showToast('error', 'SĐT phụ huynh không được để trống');
        return false;
      }

      if (formData.parentPhone.length > 20) {
        showToast('error', 'SĐT phụ huynh không được quá 20 ký tự');
        return false;
      }

      // Validation format SĐT Việt Nam: bắt đầu bằng 0, đúng 10 số
      const phoneRegex = /^0\d{9}$/;
      if (!phoneRegex.test(formData.parentPhone)) {
        showToast('error', 'SĐT không đúng định dạng (bắt đầu bằng 0, đúng 10 số)');
        return false;
      }

      if (!formData.classId) {
        showToast('error', 'Lớp không được để trống');
        return false;
      }
    } else {
      // Validation khi cập nhật học sinh (validate nếu field được điền)
      if (formData.studentCode && formData.studentCode.length > 20) {
        showToast('error', 'Mã học sinh không được quá 20 ký tự');
        return false;
      }

      if (formData.fullName && formData.fullName.trim().length > 0) {
        if (formData.fullName.length > 100) {
          showToast('error', 'Họ và tên không được quá 100 ký tự');
          return false;
        }
      }

      if (formData.parentPhone && formData.parentPhone.trim().length > 0) {
        if (formData.parentPhone.length > 20) {
          showToast('error', 'SĐT phụ huynh không được quá 20 ký tự');
          return false;
        }

        const phoneRegex = /^0\d{9}$/;
        if (!phoneRegex.test(formData.parentPhone)) {
          showToast('error', 'SĐT không đúng định dạng (bắt đầu bằng 0, đúng 10 số)');
          return false;
        }
      }
    }

    // Validation tên Thánh (optional)
    if (formData.christianName && formData.christianName.length > 50) {
      showToast('error', 'Tên Thánh không được quá 50 ký tự');
      return false;
    }

    // Validation ngày sinh (optional, nhưng nếu có thì phải đúng format)
    if (formData.dateOfBirth && !/^\d{2}\/\d{2}\/\d{4}$/.test(formData.dateOfBirth)) {
      showToast('error', 'Ngày sinh phải có định dạng DD/MM/YYYY');
      return false;
    }

    return true;
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    if (!validateForm()) {
      return;
    }

    // Khi tạo mới, không gửi status field
    // Khi cập nhật, không gửi classId và academicYear vì UpdateStudentRequest không có các field này
    const dataToSave = student ? { ...formData } : { ...formData };
    if (!student && 'status' in dataToSave) {
      delete (dataToSave as any).status;
    }
    if (student) {
      delete (dataToSave as any).classId;
      delete (dataToSave as any).academicYear;
    }

    onSave(dataToSave);
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <div className="flex gap-2 items-end">
        <div className="flex-1">
          <Input
            label="Mã học sinh"
            value={formData.studentCode}
            onChange={(e) => setFormData({ ...formData, studentCode: e.target.value })}
            disabled={readOnly || isLoadingAllStudents}
            placeholder="VD: CN001"
          />
        </div>
        {!readOnly && (
          <Button type="button" variant="outline" onClick={regenerateCode} disabled={isLoadingAllStudents} title="Tạo mã mới">
            <RefreshCw className={`w-4 h-4 ${isLoadingAllStudents ? 'animate-spin' : ''}`} />
          </Button>
        )}
      </div>
      <Input
        label="Tên Thánh"
        value={formData.christianName || ''}
        onChange={(e) => setFormData({ ...formData, christianName: e.target.value })}
        disabled={readOnly}
        placeholder="VD: Giuse, Maria, Phaolô... (không bắt buộc)"
      />
      <Input
        label="Họ và tên"
        value={formData.fullName}
        onChange={(e) => setFormData({ ...formData, fullName: e.target.value })}
        disabled={readOnly}
        placeholder="VD: Nguyễn Văn A"
      />
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Lớp <span className="text-red-500">*</span></label>
        <select
          value={formData.classId || ''}
          onChange={(e) => {
            const selectedClass = classes.find(c => c.id === parseInt(e.target.value));
            setFormData({
              ...formData,
              classId: e.target.value ? parseInt(e.target.value) : undefined,
              academicYear: selectedClass?.academicYear || `${currentYear}-${parseInt(currentYear) + 1}`
            });
          }}
          disabled={readOnly}
          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-100"
        >
          <option value="">-- Chọn lớp --</option>
          {classes.map((cls) => (
            <option key={cls.id} value={cls.id}>
              {cls.className} ({cls.academicYear})
            </option>
          ))}
        </select>
      </div>
      <Input
        label="Năm học"
        value={formData.academicYear || ''}
        onChange={(e) => setFormData({ ...formData, academicYear: e.target.value })}
        disabled={readOnly}
        placeholder="VD: 2024-2025"
      />
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <Input
          label="Ngày sinh"
          type="text"
          value={formData.dateOfBirth}
          onChange={(e) => setFormData({ ...formData, dateOfBirth: e.target.value })}
          disabled={readOnly}
          placeholder="VD: 26/04/2026"
        />
        <Input
          label="SĐT phụ huynh"
          value={formData.parentPhone}
          onChange={(e) => setFormData({ ...formData, parentPhone: e.target.value })}
          disabled={readOnly}
          placeholder="VD: 0901234567"
        />
      </div>
      {student && (
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Trạng thái</label>
          <select
            value={formData.status || 'ACTIVE'}
            onChange={(e) => setFormData({ ...formData, status: e.target.value as StudentStatus })}
            disabled={readOnly}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-100"
          >
            <option value="ACTIVE">Đang hoạt động</option>
            <option value="INACTIVE">Dừng hoạt động</option>
            <option value="GRADUATED">Đã tốt nghiệp</option>
          </select>
        </div>
      )}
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
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label className="text-sm font-medium text-gray-700">Mã học sinh</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border">{student.studentCode}</p>
        </div>
        <div>
          <label className="text-sm font-medium text-gray-700">Mã QR</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border font-mono text-xs">{student.qrCode}</p>
        </div>
      </div>
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label className="text-sm font-medium text-gray-700">Tên Thánh</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border font-medium text-blue-700">{student.christianName || '-'}</p>
        </div>
        <div>
          <label className="text-sm font-medium text-gray-700">Họ và tên</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border">{student.fullName}</p>
        </div>
      </div>
      <div>
        <label className="text-sm font-medium text-gray-700">Lớp</label>
        <p className="mt-1 p-2 bg-gray-50 rounded border">
          {student.classInfo ? (
            <span className="px-2 py-1 bg-purple-100 text-purple-800 rounded text-sm">
              {student.classInfo.className} ({student.classInfo.academicYear})
            </span>
          ) : (
            <span className="text-gray-400">Chưa xếp lớp</span>
          )}
        </p>
      </div>
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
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
        <label className="text-sm font-medium text-gray-700">Trạng thái</label>
        <p className="mt-1">
          <span className={`px-2 py-1 rounded-full text-xs ${getStatusColor(student.status)}`}>
            {getStatusLabel(student.status)}
          </span>
        </p>
      </div>
      <QrCodeDisplay student={student} />
      <div className="flex gap-2 justify-end pt-4">
        <Button variant="outline" onClick={onClose}>Đóng</Button>
      </div>
    </div>
  );
};
