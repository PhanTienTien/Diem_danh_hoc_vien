import React, {useState, useEffect, useCallback} from 'react';
import {glvService} from '../../services/glvService';
import {classService} from '../../services/classService';
import {useToast} from '../../components/ui/Toast';
import {Button} from '../../components/ui/Button';
import {Input} from '../../components/ui/Input';
import {Card, CardHeader, CardTitle, CardContent} from '../../components/ui/Card';
import {Modal} from '../../components/ui/Modal';
import {usePermissions} from '../../hooks/usePermissions';
import {Search, Plus, Edit, Trash2, User, Eye} from 'lucide-react';
import type {GLV, CreateGlvRequest, TeacherPosition, TruongNghanh, Class} from '../../types';

export const GlvListPage: React.FC = () => {
    const [glvs, setGlvs] = useState<GLV[]>([]);
    const [classes, setClasses] = useState<Class[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [searchTerm, setSearchTerm] = useState('');
    const [positionFilter, setPositionFilter] = useState<'ALL' | TeacherPosition>('ALL');
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [showModal, setShowModal] = useState(false);
    const [editingGlv, setEditingGlv] = useState<GLV | null>(null);
    const [viewingGlv, setViewingGlv] = useState<GLV | null>(null);
    const {showToast} = useToast();
    const {canCreate, canEdit, canDelete, hasLeadershipPosition} = usePermissions();

    useEffect(() => {
        loadGlvs();
        loadClasses();
    }, [page, positionFilter]);

    // Debounced auto-search when searchTerm changes
    useEffect(() => {
        const delayDebounceFn = setTimeout(() => {
            if (searchTerm) {
                handleSearch();
            } else {
                loadGlvs();
            }
        }, 500);

        return () => clearTimeout(delayDebounceFn);
    }, [searchTerm, page, positionFilter]);

    const loadGlvs = async () => {
        setIsLoading(true);
        try {
            const response = await glvService.getAllGlvs();
            if (response.success) {
                let filteredData = response.data;
                if (positionFilter !== 'ALL') {
                    filteredData = filteredData.filter(glv => glv.position === positionFilter);
                }
                // Calculate total pages based on filtered data length
                const totalPageCount = Math.ceil(filteredData.length / 10);
                setTotalPages(totalPageCount);

                // Slice data based on current page (client-side pagination)
                const startIndex = page * 10;
                const endIndex = startIndex + 10;
                const paginatedData = filteredData.slice(startIndex, endIndex);
                setGlvs(paginatedData);
            }
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách GLV');
        } finally {
            setIsLoading(false);
        }
    };

    const loadClasses = async () => {
        try {
            const response = await classService.getAllClasses();
            if (response.success) {
                setClasses(response.data.content);
            }
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách lớp');
        }
    };

    const handleSearch = async () => {
        if (!searchTerm) {
            loadGlvs();
            return;
        }

        setIsLoading(true);
        try {
            const response = await glvService.searchGlvs(searchTerm);
            if (response.success) {
                let filteredData = response.data;
                if (positionFilter !== 'ALL') {
                    filteredData = filteredData.filter(glv => glv.position === positionFilter);
                }
                // Calculate total pages based on filtered data length
                const totalPageCount = Math.ceil(filteredData.length / 10);
                setTotalPages(totalPageCount);

                // Slice data based on current page (client-side pagination)
                const startIndex = page * 10;
                const endIndex = startIndex + 10;
                const paginatedData = filteredData.slice(startIndex, endIndex);
                setGlvs(paginatedData);
            }
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi tìm kiếm');
        } finally {
            setIsLoading(false);
        }
    };

    const handleDelete = async (id: number) => {
        if (!window.confirm('Bạn có chắc chắn muốn xóa GLV này?')) return;

        try {
            await glvService.deleteGlv(id);
            showToast('success', 'Xóa GLV thành công');
            loadGlvs();
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi xóa GLV');
        }
    };

    const handleSave = async (data: CreateGlvRequest) => {
        try {
            if (editingGlv) {
                await glvService.updateGlv(editingGlv.id, data);
                showToast('success', 'Cập nhật GLV thành công');
            } else {
                await glvService.createGlv(data);
                showToast('success', 'Thêm GLV thành công');
            }
            setShowModal(false);
            setEditingGlv(null);
            loadGlvs();
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi lưu GLV');
        }
    };

    const getPositionLabel = (position: TeacherPosition) => {
        const labels: Record<TeacherPosition, string> = {
            TRUONG_GLV: 'Trưởng GLV',
            GLV: 'GLV',
            HUYNH_TRUONG: 'Huynh trưởng',
            TRUONG_XU_DOAN: 'Trưởng Xứ đoàn',
        };
        return labels[position];
    };

    const getPositionColor = (position: TeacherPosition) => {
        const colors: Record<TeacherPosition, string> = {
            TRUONG_GLV: 'bg-red-100 text-red-800',
            GLV: 'bg-blue-100 text-blue-800',
            HUYNH_TRUONG: 'bg-purple-100 text-purple-800',
            TRUONG_XU_DOAN: 'bg-orange-100 text-orange-800',
        };
        return colors[position];
    };

    const getClassName = (className: string) => {
        const cls = classes.find(c => c.className === className);
        return cls ? `${cls.className} (${cls.academicYear})` : className || '-';
    };

    const getTruongNghanhLabel = (truongNghanh?: TruongNghanh) => {
        const labels: Record<TruongNghanh, string> = {
            CHIEN: 'Trưởng nghành Chiên',
            AU: 'Trưởng nghành Ấu',
            THIEU: 'Trưởng nghành Thiếu',
            NGHIA: 'Trưởng nghành Nghĩa',
        };
        return truongNghanh ? labels[truongNghanh] : '-';
    };

    return (
        <div className="p-6">
            <Card>
                <CardHeader>
                    <CardTitle>Danh Sách Giáo Lý Viên</CardTitle>
                </CardHeader>
                <CardContent>
                    <div className="flex gap-4 mb-4">
                        <div className="relative flex-1">
                            <Search
                                className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4"/>
                            <Input
                                placeholder="Tìm kiếm theo tên, mã, số điện thoại..."
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                                className="pl-10"
                            />
                        </div>
                        <select
                            value={positionFilter}
                            onChange={(e) => setPositionFilter(e.target.value as any)}
                            className="px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                        >
                            <option value="ALL">Tất cả vị trí</option>
                            <option value="TRUONG_GLV">Trưởng GLV</option>
                            <option value="GLV">GLV</option>
                            <option value="HUYNH_TRUONG">Huynh trưởng</option>
                            <option value="TRUONG_XU_DOAN">Trưởng Xứ đoàn</option>
                        </select>
                        {hasLeadershipPosition && (
                            <Button onClick={() => {
                                setEditingGlv(null);
                                setShowModal(true);
                            }}>
                                <Plus className="w-4 h-4 mr-2"/>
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
                                        <th className="text-left p-3">Tên Thánh</th>
                                        <th className="text-left p-3">Họ tên</th>
                                        <th className="text-left p-3">SĐT</th>
                                        <th className="text-left p-3">Vị trí</th>
                                        <th className="text-left p-3">Lớp phụ trách</th>
                                        <th className="text-left p-3">Môn phụ trách</th>
                                        <th className="text-left p-3">Trưởng nhóm</th>
                                        <th className="text-left p-3">Thao tác</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {glvs.map((glv) => (
                                        <tr key={glv.id} className="border-b hover:bg-gray-50">
                                            <td className="p-3 font-medium text-blue-700">{glv.christianName}</td>
                                            <td className="p-3">{glv.fullName}</td>
                                            <td className="p-3">{glv.phoneNumber}</td>
                                            <td className="p-3">
                          <span className={`px-2 py-1 rounded-full text-xs ${getPositionColor(glv.position)}`}>
                            {getPositionLabel(glv.position)}
                          </span>
                                            </td>
                                            <td className="p-3">
                                                {glv.responsibleClass ? (
                                                    <span
                                                        className="px-2 py-1 bg-purple-100 text-purple-800 rounded text-xs">
                              {getClassName(glv.responsibleClass)}
                            </span>
                                                ) : (
                                                    <span className="text-gray-400">-</span>
                                                )}
                                            </td>
                                            <td className="p-3">{glv.responsibleSubject || '-'}</td>
                                            <td className="p-3">
                                                <span
                                                    className="text-blue-700 font-medium">{getTruongNghanhLabel(glv.truongNghanh)}</span>
                                            </td>
                                            <td className="p-3">
                                                <div className="flex gap-2">
                                                    {hasLeadershipPosition ? (
                                                        <>
                                                            <Button size="sm" variant="outline" onClick={() => {
                                                                setEditingGlv(glv);
                                                                setShowModal(true);
                                                            }}>
                                                                <Edit className="w-4 h-4"/>
                                                            </Button>
                                                            <Button size="sm" variant="danger"
                                                                    onClick={() => handleDelete(glv.id)}>
                                                                <Trash2 className="w-4 h-4"/>
                                                            </Button>
                                                        </>
                                                    ) : (
                                                        <Button size="sm" variant="outline" onClick={() => {
                                                            setViewingGlv(glv);
                                                            setShowModal(true);
                                                        }}>
                                                            <Eye className="w-4 h-4"/>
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
                  Trang {page + 1} / {totalPages || 1}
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
                                        onClick={() => setPage((p) => Math.max(0, p + 1))}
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
                onClose={() => {
                    setShowModal(false);
                    setEditingGlv(null);
                    setViewingGlv(null);
                }}
                title={viewingGlv ? 'Xem chi tiết GLV' : (editingGlv ? 'Cập nhật GLV' : 'Thêm GLV mới')}
                size="lg"
            >
                {viewingGlv ? (
                    <GlvView glv={viewingGlv} classes={classes} onClose={() => {
                        setShowModal(false);
                        setViewingGlv(null);
                    }}/>
                ) : (
                    <GlvForm
                        glv={editingGlv}
                        classes={classes}
                        onSave={handleSave}
                        onCancel={() => {
                            setShowModal(false);
                            setEditingGlv(null);
                        }}
                        readOnly={!hasLeadershipPosition && !!editingGlv}
                    />
                )}
            </Modal>
        </div>
    );
};

const GlvForm: React.FC<{
    glv?: GLV | null;
    classes: Class[];
    onSave: (data: CreateGlvRequest) => void;
    onCancel: () => void;
    readOnly?: boolean;
}> = ({glv, classes, onSave, onCancel, readOnly}) => {
    const {showToast} = useToast();
    const [formData, setFormData] = useState<CreateGlvRequest>(
        glv || {
            christianName: '',
            fullName: '',
            phoneNumber: '',
            position: 'HUYNH_TRUONG',
            responsibleClass: '',
            responsibleSubject: '',
            truongNghanh: undefined,
        }
    );

    const validateForm = (): boolean => {
        // Validation khi tạo GLV mới
        if (!glv) {
            if (!formData.christianName || formData.christianName.trim().length === 0) {
                showToast('error', 'Tên Thánh không được để trống');
                return false;
            }

            if (formData.christianName.length > 100) {
                showToast('error', 'Tên Thánh không được quá 100 ký tự');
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

            if (!formData.phoneNumber || formData.phoneNumber.trim().length === 0) {
                showToast('error', 'Số điện thoại không được để trống');
                return false;
            }

            if (formData.phoneNumber.length > 20) {
                showToast('error', 'Số điện thoại không được quá 20 ký tự');
                return false;
            }

            // Validation format SĐT Việt Nam: bắt đầu bằng 0, đúng 10 số
            const phoneRegex = /^0\d{9}$/;
            if (!phoneRegex.test(formData.phoneNumber)) {
                showToast('error', 'SĐT không đúng định dạng (bắt đầu bằng 0, đúng 10 số)');
                return false;
            }

            if (!formData.position) {
                showToast('error', 'Vị trí không được để trống');
                return false;
            }
        } else {
            // Validation khi cập nhật GLV (validate nếu field được điền)
            if (formData.christianName && formData.christianName.trim().length > 0) {
                if (formData.christianName.length > 100) {
                    showToast('error', 'Tên Thánh không được quá 100 ký tự');
                    return false;
                }
            }

            if (formData.fullName && formData.fullName.trim().length > 0) {
                if (formData.fullName.length > 100) {
                    showToast('error', 'Họ và tên không được quá 100 ký tự');
                    return false;
                }
            }

            if (formData.phoneNumber && formData.phoneNumber.trim().length > 0) {
                if (formData.phoneNumber.length > 20) {
                    showToast('error', 'Số điện thoại không được quá 20 ký tự');
                    return false;
                }

                const phoneRegex = /^0\d{9}$/;
                if (!phoneRegex.test(formData.phoneNumber)) {
                    showToast('error', 'SĐT không đúng định dạng (bắt đầu bằng 0, đúng 10 số)');
                    return false;
                }
            }
        }

        return true;
    };

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();

        if (!validateForm()) {
            return;
        }

        onSave(formData);
    };

    return (
        <form onSubmit={handleSubmit} className="space-y-4">
            <Input
                label="Tên Thánh"
                value={formData.christianName}
                onChange={(e) => setFormData({...formData, christianName: e.target.value})}
                disabled={readOnly}
                placeholder="VD: Giuse, Maria, Phaolô... (không bắt buộc)"
            />
            <Input
                label="Họ tên"
                value={formData.fullName}
                onChange={(e) => setFormData({...formData, fullName: e.target.value})}
                disabled={readOnly}
                placeholder="VD: Nguyễn Văn A"
            />
            <Input
                label="Số điện thoại"
                value={formData.phoneNumber}
                onChange={(e) => setFormData({...formData, phoneNumber: e.target.value})}
                disabled={readOnly}
                placeholder="VD: 0901234567"
            />
            <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Vị trí</label>
                <select
                    value={formData.position}
                    onChange={(e) => setFormData({...formData, position: e.target.value as TeacherPosition})}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    disabled={readOnly}
                >
                    <option value="TRUONG_GLV">Trưởng GLV</option>
                    <option value="GLV">GLV</option>
                    <option value="HUYNH_TRUONG">Huynh trưởng</option>
                    <option value="TRUONG_XU_DOAN">Trưởng Xứ đoàn</option>
                </select>
            </div>
            <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Lớp phụ trách</label>
                <select
                    value={formData.responsibleClass}
                    onChange={(e) => setFormData({...formData, responsibleClass: e.target.value})}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    disabled={readOnly}
                >
                    <option value="">-- Không phụ trách lớp --</option>
                    {classes.map((cls) => (
                        <option key={cls.id} value={cls.className}>
                            {cls.className} ({cls.academicYear})
                        </option>
                    ))}
                </select>
            </div>
            <Input
                label="Môn phụ trách"
                value={formData.responsibleSubject}
                onChange={(e) => setFormData({...formData, responsibleSubject: e.target.value})}
                disabled={readOnly}
                placeholder="VD: Giáo Lý"
            />
            <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Trưởng nghành</label>
                <select
                    value={formData.truongNghanh || ''}
                    onChange={(e) => setFormData({...formData, truongNghanh: e.target.value as TruongNghanh})}
                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    disabled={readOnly}
                >
                    <option value="">-- Không phải trưởng nghành --</option>
                    <option value="CHIEN">Trưởng nghành Chiên</option>
                    <option value="AU">Trưởng nghành Ấu</option>
                    <option value="THIEU">Trưởng nghành Thiếu</option>
                    <option value="NGHIA">Trưởng nghành Nghĩa</option>
                </select>
            </div>
            <div className="flex gap-2 justify-end">
                <Button type="button" variant="outline" onClick={onCancel}>
                    {readOnly ? 'Đóng' : 'Hủy'}
                </Button>
                {!readOnly && <Button type="submit">Lưu</Button>}
            </div>
        </form>
    );
};

const GlvView: React.FC<{
    glv: GLV;
    classes: Class[];
    onClose: () => void;
}> = ({glv, classes, onClose}) => {
    const getClassName = (className: string) => {
        const cls = classes.find(c => c.className === className);
        return cls ? `${cls.className} (${cls.academicYear})` : className || '-';
    };
    const getPositionLabel = (position: TeacherPosition) => {
        const labels: Record<TeacherPosition, string> = {
            TRUONG_GLV: 'Trưởng GLV',
            GLV: 'GLV',
            HUYNH_TRUONG: 'Huynh trưởng',
            TRUONG_XU_DOAN: 'Trưởng Xứ đoàn',
        };
        return labels[position];
    };

    const getTruongNghanhLabel = (truongNghanh?: TruongNghanh) => {
        const labels: Record<TruongNghanh, string> = {
            CHIEN: 'Trưởng nghành Chiên',
            AU: 'Trưởng nghành Ấu',
            THIEU: 'Trưởng nghành Thiếu',
            NGHIA: 'Trưởng nghành Nghĩa',
        };
        return truongNghanh ? labels[truongNghanh] : '-';
    };

    return (
        <div className="space-y-4">
            <div className="grid grid-cols-2 gap-4">
                <div>
                    <label className="text-sm font-medium text-gray-700">Tên Thánh</label>
                    <p className="mt-1 p-2 bg-gray-50 rounded border">{glv.christianName}</p>
                </div>
                <div>
                    <label className="text-sm font-medium text-gray-700">Họ tên</label>
                    <p className="mt-1 p-2 bg-gray-50 rounded border">{glv.fullName}</p>
                </div>
            </div>
            <div>
                <label className="text-sm font-medium text-gray-700">Số điện thoại</label>
                <p className="mt-1 p-2 bg-gray-50 rounded border">{glv.phoneNumber}</p>
            </div>
            <div>
                <label className="text-sm font-medium text-gray-700">Vị trí</label>
                <p className="mt-1 p-2 bg-gray-50 rounded border">{getPositionLabel(glv.position)}</p>
            </div>
            <div className="grid grid-cols-2 gap-4">
                <div>
                    <label className="text-sm font-medium text-gray-700">Lớp phụ trách</label>
                    <p className="mt-1 p-2 bg-gray-50 rounded border">{getClassName(glv.responsibleClass)}</p>
                </div>
                <div>
                    <label className="text-sm font-medium text-gray-700">Môn phụ trách</label>
                    <p className="mt-1 p-2 bg-gray-50 rounded border">{glv.responsibleSubject || '-'}</p>
                </div>
            </div>
            <div>
                <label className="text-sm font-medium text-gray-700">Trưởng nhóm</label>
                <p className="mt-1">
                    <span className="text-blue-700 font-medium">{getTruongNghanhLabel(glv.truongNghanh)}</span>
                </p>
            </div>
            <div className="flex gap-2 justify-end pt-4">
                <Button variant="outline" onClick={onClose}>Đóng</Button>
            </div>
        </div>
    );
};
