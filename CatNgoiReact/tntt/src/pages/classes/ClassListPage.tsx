import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { classService } from '../../services/classService';
import { glvService } from '../../services/glvService';
import { useToast } from '../../components/ui/Toast';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { Modal } from '../../components/ui/Modal';
import { usePermissions } from '../../hooks/usePermissions';
import { Search, Plus, Edit, Trash2, Users, Eye, UserPlus, UserCheck } from 'lucide-react';
import type { Class, CreateClassRequest, GLV } from '../../types';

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
  const [assigningClass, setAssigningClass] = useState<Class | null>(null);
  const [showAssignModal, setShowAssignModal] = useState(false);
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

  const renderActions = (cls: Class) => (
    <>
      {!isUser && (
        <>
          <Button
            size="sm"
            variant="outline"
            onClick={() => navigate('/students', { state: { preselectedClass: cls } })}
            title="Thêm học sinh vào lớp"
          >
            <UserPlus className="w-4 h-4" />
          </Button>
          <Button
            size="sm"
            variant="outline"
            onClick={() => { setAssigningClass(cls); setShowAssignModal(true); }}
            title="Phân công GLV quản lý lớp"
          >
            <UserCheck className="w-4 h-4" />
          </Button>
        </>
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
    </>
  );

  return (
    <div className="p-3 sm:p-6">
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
              className="w-full sm:w-48"
            />
            <Input
              placeholder="Khối (1-12)"
              value={gradeFilter}
              onChange={(e) => setGradeFilter(e.target.value)}
              className="w-full sm:w-24"
              type="number"
              min={1}
              max={12}
            />
            <Button className="w-full sm:w-auto" onClick={handleSearch}>
              <Search className="w-4 h-4 mr-2" />
              Tìm kiếm
            </Button>
            {canCreate && (
              <Button className="w-full sm:w-auto" onClick={() => { setEditingClass(null); setShowModal(true); }}>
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
                {classes.map((cls) => (
                  <div key={cls.id} className="border rounded-lg p-3 bg-white shadow-sm">
                    <div className="flex items-start justify-between gap-2">
                      <p className="font-semibold text-gray-900">{cls.className}</p>
                      <span className="text-xs text-gray-500">Khối {cls.gradeLevel}</span>
                    </div>
                    <p className="text-sm text-gray-500 mt-0.5">Năm học: {cls.academicYear}</p>
                    <div className="mt-2 text-sm">
                      <span className="text-gray-500 block text-xs">GLV Trưởng</span>
                      {cls.leaderGlv ? (
                        <div>
                          <span className="font-medium text-blue-700">{cls.leaderGlv.christianName || ''} {cls.leaderGlv.fullName}</span>
                          <span className="block text-xs text-gray-500">{cls.leaderGlv.email}</span>
                        </div>
                      ) : (
                        <span className="text-gray-400">-</span>
                      )}
                    </div>
                    <div className="mt-2 flex gap-2 flex-wrap border-t pt-2">
                      {renderActions(cls)}
                    </div>
                  </div>
                ))}
              </div>

              {/* Desktop: table */}
              <div className="hidden md:block overflow-x-auto">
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
                            {renderActions(cls)}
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

      {assigningClass && (
        <GlvAssignModal
          isOpen={showAssignModal}
          classData={assigningClass}
          onClose={() => { setShowAssignModal(false); setAssigningClass(null); }}
          onSaved={loadClasses}
        />
      )}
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

const GlvAssignModal: React.FC<{
  isOpen: boolean;
  classData: Class;
  onClose: () => void;
  onSaved: () => void;
}> = ({ isOpen, classData, onClose, onSaved }) => {
  const [allGlvs, setAllGlvs] = useState<GLV[]>([]);
  const [assignedIds, setAssignedIds] = useState<Set<number>>(new Set());
  const [originalIds, setOriginalIds] = useState<Set<number>>(new Set());
  const [isLoading, setIsLoading] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const { showToast } = useToast();

  useEffect(() => {
    if (!isOpen) return;
    setIsLoading(true);
    Promise.all([
      glvService.getAllGlvs({ size: 1000 }),
      classService.getClassGlvs(classData.id),
    ])
      .then(([glvsRes, assignedRes]) => {
        if (glvsRes.success) setAllGlvs(glvsRes.data as GLV[]);
        if (assignedRes.success) {
          const ids = new Set<number>(assignedRes.data.map((g: GLV) => g.id));
          setAssignedIds(ids);
          setOriginalIds(new Set(ids));
        }
      })
      .catch(() => showToast('error', 'Lỗi khi tải danh sách GLV'))
      .finally(() => setIsLoading(false));
  }, [isOpen, classData.id]);

  const handleToggle = (glvId: number) => {
    setAssignedIds(prev => {
      const next = new Set(prev);
      if (next.has(glvId)) next.delete(glvId);
      else next.add(glvId);
      return next;
    });
  };

  const handleSave = async () => {
    setIsSaving(true);
    try {
      const toAssign = [...assignedIds].filter(id => !originalIds.has(id));
      const toRemove = [...originalIds].filter(id => !assignedIds.has(id));

      await Promise.all([
        ...toAssign.map(id => classService.assignGlv(classData.id, id)),
        ...toRemove.map(id => classService.removeGlv(classData.id, id)),
      ]);

      showToast('success', 'Cập nhật phân công GLV thành công');
      onSaved();
      onClose();
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi phân công GLV');
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={`Phân công GLV - ${classData.className} (${classData.academicYear})`}
    >
      {isLoading ? (
        <div className="text-center py-8">Đang tải...</div>
      ) : (
        <>
          <p className="text-sm text-gray-500 mb-3">
            Chọn các GLV có thể quản lý lớp này. GLV được chọn sẽ thấy lớp này khi đăng nhập.
          </p>
          <div className="space-y-1 max-h-80 overflow-y-auto border rounded p-2">
            {allGlvs.length === 0 ? (
              <p className="text-center text-gray-400 py-4">Không có GLV nào trong hệ thống</p>
            ) : (
              allGlvs.map(glv => (
                <label
                  key={glv.id}
                  className="flex items-start gap-3 p-2 rounded hover:bg-gray-50 dark:hover:bg-gray-800 cursor-pointer"
                >
                  <input
                    type="checkbox"
                    checked={assignedIds.has(glv.id)}
                    onChange={() => handleToggle(glv.id)}
                    className="mt-1 h-5 w-5 accent-blue-600"
                  />
                  <div className="min-w-0">
                    <div className="font-medium text-sm">
                      {glv.christianName ? `${glv.christianName} ` : ''}{glv.fullName}
                    </div>
                    <div className="text-xs text-gray-500">{glv.email}</div>
                    {glv.responsibleClass && glv.responsibleClass !== classData.className && (
                      <div className="text-xs text-orange-500">
                        Hiện phụ trách: {glv.responsibleClass}
                      </div>
                    )}
                  </div>
                </label>
              ))
            )}
          </div>
          <div className="flex gap-2 justify-end mt-4">
            <Button variant="outline" onClick={onClose} disabled={isSaving}>Hủy</Button>
            <Button onClick={handleSave} disabled={isSaving}>
              {isSaving ? 'Đang lưu...' : 'Lưu'}
            </Button>
          </div>
        </>
      )}
    </Modal>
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
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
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
