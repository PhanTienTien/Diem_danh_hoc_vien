import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { classService } from '../../services/classService';
import { useToast } from '../../components/ui/Toast';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { Modal } from '../../components/ui/Modal';
import { usePermissions } from '../../hooks/usePermissions';
import { Search, Plus, Edit, Trash2, Users, Eye, UserPlus } from 'lucide-react';
import type { Class, CreateClassRequest } from '../../types';

export const ClassListPage: React.FC = () => {
  const [classes, setClasses] = useState<Class[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [yearFilter, setYearFilter] = useState('');
  const [gradeFilter, setGradeFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [showModal, setShowModal] = useState(false);
  const [editingClass, setEditingClass] = useState<Class | null>(null);
  const [viewingClass, setViewingClass] = useState<Class | null>(null);
  const { showToast } = useToast();
  const { canCreate, canEdit, canDelete, isUser } = usePermissions();
  const navigate = useNavigate();

  // Single effect with debounce for all data fetching
  useEffect(() => {
    const delayDebounceFn = setTimeout(() => {
      if (searchTerm) {
        handleSearch();
      } else {
        loadClasses();
      }
    }, 300);

    return () => clearTimeout(delayDebounceFn);
  }, [searchTerm, page, yearFilter, gradeFilter]);

  const loadClasses = async () => {
    setIsLoading(true);
    try {
      const params: any = { page, size: 10 };
      if (yearFilter) params.academicYear = yearFilter;
      if (gradeFilter) params.gradeLevel = parseInt(gradeFilter);
      
      const response = await classService.getAllClasses(params);
      if (response.success) {
        setClasses(response.data.content);
        setTotalPages(response.data.totalPages);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách lớp');
    } finally {
      setIsLoading(false);
    }
  };

  const handleSearch = async () => {
    if (!searchTerm) {
      loadClasses();
      return;
    }
    
    setIsLoading(true);
    try {
      const params: any = { keyword: searchTerm, page, size: 10 };
      if (yearFilter) params.academicYear = yearFilter;
      if (gradeFilter) params.gradeLevel = parseInt(gradeFilter);
      
      const response = await classService.searchClasses(params);
      if (response.success) {
        setClasses(response.data.content);
        setTotalPages(response.data.totalPages);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tìm kiếm');
    } finally {
      setIsLoading(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Bạn có chắc chắn muốn xóa lớp này?')) return;

    try {
      await classService.deleteClass(id);
      showToast('success', 'Xóa lớp thành công');
      loadClasses();
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi xóa lớp');
    }
  };

  const handleSave = async (data: CreateClassRequest) => {
    try {
      if (editingClass) {
        await classService.updateClass(editingClass.id, data);
        showToast('success', 'Cập nhật lớp thành công');
      } else {
        await classService.createClass(data);
        showToast('success', 'Thêm lớp thành công');
      }
      setShowModal(false);
      setEditingClass(null);
      loadClasses();
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi lưu lớp');
    }
  };

  return (
    <div className="p-6">
      <Card>
        <CardHeader>
          <CardTitle>Danh Sách Lớp</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex gap-4 mb-4 flex-wrap">
            <Input
              placeholder="Tìm kiếm theo tên lớp..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="flex-1 min-w-[200px]"
            />
            <Input
              placeholder="Năm học (ví dụ: 2023-2024)"
              value={yearFilter}
              onChange={(e) => setYearFilter(e.target.value)}
              className="w-48"
            />
            <Input
              placeholder="Khối (1-12)"
              value={gradeFilter}
              onChange={(e) => setGradeFilter(e.target.value)}
              className="w-24"
              type="number"
              min={1}
              max={12}
            />
            <Button onClick={handleSearch}>
              <Search className="w-4 h-4 mr-2" />
              Tìm kiếm
            </Button>
            {canCreate && (
              <Button onClick={() => { setEditingClass(null); setShowModal(true); }}>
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
                      <th className="text-left p-3">Tên lớp</th>
                      <th className="text-left p-3">Năm học</th>
                      <th className="text-left p-3">Khối</th>
                      <th className="text-left p-3">GLV Trưởng</th>
                      <th className="text-left p-3">Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {classes.map((cls) => (
                      <tr key={cls.id} className="border-b hover:bg-gray-50">
                        <td className="p-3 font-medium">{cls.className}</td>
                        <td className="p-3">{cls.academicYear}</td>
                        <td className="p-3">{cls.gradeLevel}</td>
                        <td className="p-3">
                          {cls.leaderGlv ? (
                            <div className="flex flex-col">
                              <span className="font-medium text-blue-700">{cls.leaderGlv.christianName || ''} {cls.leaderGlv.fullName}</span>
                              <span className="text-xs text-gray-500">{cls.leaderGlv.email}</span>
                            </div>
                          ) : (
                            <span className="text-gray-400">-</span>
                          )}
                        </td>
                        <td className="p-3">
                          <div className="flex gap-2">
                            {!isUser && (
                              <Button
                                size="sm"
                                variant="outline"
                                onClick={() => navigate('/students', { state: { preselectedClass: cls } })}
                                title="Thêm học sinh vào lớp"
                              >
                                <UserPlus className="w-4 h-4" />
                              </Button>
                            )}
                            {canEdit ? (
                              <>
                                <Button size="sm" variant="outline" onClick={() => { setEditingClass(cls); setShowModal(true); }}>
                                  <Edit className="w-4 h-4" />
                                </Button>
                                <Button size="sm" variant="danger" onClick={() => handleDelete(cls.id)}>
                                  <Trash2 className="w-4 h-4" />
                                </Button>
                              </>
                            ) : (
                              <Button size="sm" variant="outline" onClick={() => { setViewingClass(cls); setShowModal(true); }}>
                                <Eye className="w-4 h-4" />
                              </Button>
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
        onClose={() => { setShowModal(false); setEditingClass(null); setViewingClass(null); }}
        title={viewingClass ? 'Xem chi tiết lớp' : (editingClass ? 'Cập nhật lớp' : 'Thêm lớp mới')}
      >
        {viewingClass ? (
          <ClassView classData={viewingClass} onClose={() => { setShowModal(false); setViewingClass(null); }} />
        ) : (
          <ClassForm
            classData={editingClass}
            onSave={handleSave}
            onCancel={() => { setShowModal(false); setEditingClass(null); }}
            readOnly={!canEdit && !!editingClass}
          />
        )}
      </Modal>
    </div>
  );
};

const ClassForm: React.FC<{
  classData?: Class | null;
  onSave: (data: CreateClassRequest) => void;
  onCancel: () => void;
  readOnly?: boolean;
}> = ({ classData, onSave, onCancel, readOnly }) => {
  const [formData, setFormData] = useState<CreateClassRequest>({
    className: classData?.className || '',
    academicYear: classData?.academicYear || '',
    gradeLevel: classData?.gradeLevel || 1,
    leaderGlvEmail: classData?.leaderGlv?.email || '',
  });

  useEffect(() => {
    if (classData) {
      setFormData({
        className: classData.className,
        academicYear: classData.academicYear,
        gradeLevel: classData.gradeLevel,
        leaderGlvEmail: classData.leaderGlv?.email || '',
      });
      return;
    }

    setFormData({
      className: '',
      academicYear: '',
      gradeLevel: 1,
      leaderGlvEmail: '',
    });
  }, [classData]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSave(formData);
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <Input
        label="Tên lớp"
        value={formData.className}
        onChange={(e) => setFormData({ ...formData, className: e.target.value })}
        required
        placeholder="Ví dụ: 6A, 7B"
        disabled={readOnly}
      />
      <Input
        label="Năm học"
        value={formData.academicYear}
        onChange={(e) => setFormData({ ...formData, academicYear: e.target.value })}
        required
        placeholder="Ví dụ: 2023-2024"
        disabled={readOnly}
      />
      <Input
        label="Khối"
        type="number"
        value={formData.gradeLevel}
        onChange={(e) => setFormData({ ...formData, gradeLevel: parseInt(e.target.value) })}
        required
        min={1}
        max={12}
        disabled={readOnly}
      />
      <Input
        label="Email GLV Trưởng"
        type="email"
        value={formData.leaderGlvEmail || ''}
        onChange={(e) => setFormData({ ...formData, leaderGlvEmail: e.target.value })}
        placeholder="Nhập email GLV trưởng (nếu có)"
        disabled={readOnly}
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

const ClassView: React.FC<{
  classData: Class;
  onClose: () => void;
}> = ({ classData, onClose }) => {
  return (
    <div className="space-y-4">
      <div>
        <label className="text-sm font-medium text-gray-700">Tên lớp</label>
        <p className="mt-1 p-2 bg-gray-50 rounded border">{classData.className}</p>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="text-sm font-medium text-gray-700">Năm học</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border">{classData.academicYear}</p>
        </div>
        <div>
          <label className="text-sm font-medium text-gray-700">Khối</label>
          <p className="mt-1 p-2 bg-gray-50 rounded border">{classData.gradeLevel}</p>
        </div>
      </div>
      <div>
        <label className="text-sm font-medium text-gray-700">GLV Trưởng</label>
        <p className="mt-1 p-2 bg-gray-50 rounded border">
          {classData.leaderGlv ? (
            <span>{classData.leaderGlv.christianName || ''} {classData.leaderGlv.fullName} ({classData.leaderGlv.email})</span>
          ) : (
            <span className="text-gray-400">-</span>
          )}
        </p>
      </div>
      <div className="flex gap-2 justify-end pt-4">
        <Button variant="outline" onClick={onClose}>Đóng</Button>
      </div>
    </div>
  );
};
