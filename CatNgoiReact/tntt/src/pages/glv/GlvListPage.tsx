import React, {useEffect, useState} from 'react';
import {Search, Plus, Edit, Trash2, Eye} from 'lucide-react';
import {Button} from '../../components/ui/Button';
import {Card, CardContent, CardHeader, CardTitle} from '../../components/ui/Card';
import {Input} from '../../components/ui/Input';
import {Modal} from '../../components/ui/Modal';
import {useToast} from '../../components/ui/Toast';
import {usePermissions} from '../../hooks/usePermissions';
import {classService} from '../../services/classService';
import {glvService} from '../../services/glvService';
import type {Class, CreateGlvRequest, GLV, TeacherPosition, TruongNghanh} from '../../types';

export const GlvListPage: React.FC = () => {
    const PAGE_SIZE = 10;
    const [glvs, setGlvs] = useState<GLV[]>([]);
    const [classes, setClasses] = useState<Class[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [searchTerm, setSearchTerm] = useState('');
    const [positionFilter, setPositionFilter] = useState<'ALL' | TeacherPosition>('ALL');
    const [classFilter, setClassFilter] = useState<string>('ALL');
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [showModal, setShowModal] = useState(false);
    const [editingGlv, setEditingGlv] = useState<GLV | null>(null);
    const [viewingGlv, setViewingGlv] = useState<GLV | null>(null);
    const {showToast} = useToast();
    const {hasLeadershipPosition} = usePermissions();

    useEffect(() => {
        loadClasses();
    }, []);

    useEffect(() => {
        setPage(0);
    }, [searchTerm, positionFilter, classFilter]);

    useEffect(() => {
        const delayDebounceFn = setTimeout(() => {
            if (searchTerm) {
                handleSearch();
            } else {
                loadGlvs();
            }
        }, 300);

        return () => clearTimeout(delayDebounceFn);
    }, [searchTerm, page, positionFilter, classFilter]);

    const loadGlvs = async () => {
        setIsLoading(true);
        try {
            const response = await glvService.getAllGlvs({page: 0, size: 1000});
            if (response.success) {
                let filteredData = response.data;
                if (positionFilter !== 'ALL') {
                    filteredData = filteredData.filter((glv) => glv.position === positionFilter);
                }
                if (classFilter !== 'ALL') {
                    filteredData = filteredData.filter((glv) => glv.responsibleClass === classFilter);
                }

                const totalPageCount = Math.max(1, Math.ceil(filteredData.length / PAGE_SIZE));
                setTotalPages(totalPageCount);

                const startIndex = page * PAGE_SIZE;
                const endIndex = startIndex + PAGE_SIZE;
                setGlvs(filteredData.slice(startIndex, endIndex));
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
                    filteredData = filteredData.filter((glv) => glv.position === positionFilter);
                }
                if (classFilter !== 'ALL') {
                    filteredData = filteredData.filter((glv) => glv.responsibleClass === classFilter);
                }

                const totalPageCount = Math.max(1, Math.ceil(filteredData.length / PAGE_SIZE));
                setTotalPages(totalPageCount);

                const startIndex = page * PAGE_SIZE;
                const endIndex = startIndex + PAGE_SIZE;
                setGlvs(filteredData.slice(startIndex, endIndex));
            }
        } catch (error: any) {
            showToast('error', error.response?.data?.message || 'Lỗi khi tìm kiếm');
        } finally {
            setIsLoading(false);
        }
    };

    const handleDelete = async (id: number) => {
        if (!window.confirm('Bạn có chắc chắn muốn xóa GLV này?')) {
            return;
        }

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
        const cls = classes.find((c) => c.className === className);
        return cls ? `${cls.className} (${cls.academicYear})` : className || '-';
    };

    const getTruongNghanhLabel = (truongNghanh?: TruongNghanh) => {
        const labels: Record<TruongNghanh, string> = {
            CHIEN: 'Trưởng ngành Chiên',
            AU: 'Trưởng ngành Ấu',
            THIEU: 'Trưởng ngành Thiếu',
            NGHIA: 'Trưởng ngành Nghĩa',
        };
        return truongNghanh ? labels[truongNghanh] : '-';
    };

    const renderActions = (glv: GLV) => (
        hasLeadershipPosition ? (
            <>
                <Button
                    size="sm"
                    variant="outline"
                    onClick={() => {
                        setEditingGlv(glv);
                        setShowModal(true);
                    }}
                >
                    <Edit className="h-4 w-4"/>
                </Button>
                <Button
                    size="sm"
                    variant="danger"
                    onClick={() => handleDelete(glv.id)}
                >
                    <Trash2 className="h-4 w-4"/>
                </Button>
            </>
        ) : (
            <Button
                size="sm"
                variant="outline"
                onClick={() => {
                    setViewingGlv(glv);
                    setShowModal(true);
                }}
            >
                <Eye className="h-4 w-4"/>
            </Button>
        )
    );

    return (
        <div className="p-3 sm:p-6">
            <Card>
                <CardHeader>
                    <CardTitle>Danh Sách Giáo Lý Viên</CardTitle>
                </CardHeader>
                <CardContent>
                    <div className="mb-4 flex flex-wrap gap-4">
                        <div className="relative flex-1 min-w-[200px]">
                            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 transform text-gray-400"/>
                            <Input
                                placeholder="Tìm kiếm theo tên, email, số điện thoại..."
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                                className="pl-10"
                            />
                        </div>
                        <select
                            value={positionFilter}
                            onChange={(e) => setPositionFilter(e.target.value as 'ALL' | TeacherPosition)}
                            className="flex-1 min-w-[140px] sm:flex-none rounded-lg border border-gray-300 px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                        >
                            <option value="ALL">Tất cả vị trí</option>
                            <option value="TRUONG_GLV">Trưởng GLV</option>
                            <option value="GLV">GLV</option>
                            <option value="HUYNH_TRUONG">Huynh trưởng</option>
                            <option value="TRUONG_XU_DOAN">Trưởng Xứ đoàn</option>
                        </select>
                        <select
                            value={classFilter}
                            onChange={(e) => setClassFilter(e.target.value)}
                            className="flex-1 min-w-[140px] sm:flex-none rounded-lg border border-gray-300 px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                        >
                            <option value="ALL">Tất cả lớp</option>
                            {classes.map(cls => (
                                <option key={cls.id} value={cls.className}>
                                    {cls.className} ({cls.academicYear})
                                </option>
                            ))}
                        </select>
                        {hasLeadershipPosition && (
                            <Button
                                className="w-full sm:w-auto"
                                onClick={() => {
                                    setEditingGlv(null);
                                    setShowModal(true);
                                }}
                            >
                                <Plus className="mr-2 h-4 w-4"/>
                                Thêm mới
                            </Button>
                        )}
                    </div>

                    {isLoading ? (
                        <div className="py-8 text-center">Đang tải...</div>
                    ) : (
                        <>
                            {/* Mobile: card list */}
                            <div className="md:hidden space-y-2">
                                {glvs.map((glv) => (
                                    <div key={glv.id} className="border rounded-lg p-3 bg-white shadow-sm">
                                        <div className="flex items-start justify-between gap-2">
                                            <div>
                                                <p className="font-semibold text-gray-900">{glv.fullName}</p>
                                                <p className="text-sm text-blue-700 font-medium">{glv.christianName}</p>
                                            </div>
                                            <span className={`rounded-full px-2 py-1 text-xs whitespace-nowrap ${getPositionColor(glv.position)}`}>
                                                {getPositionLabel(glv.position)}
                                            </span>
                                        </div>
                                        <div className="mt-1.5 text-sm space-y-0.5">
                                            <p className="text-gray-600">{glv.email}</p>
                                            <p className="text-gray-600">{glv.phoneNumber}</p>
                                        </div>
                                        <div className="mt-1.5 grid grid-cols-2 gap-1.5 text-sm">
                                            <div>
                                                <span className="text-gray-500 block text-xs">Lớp phụ trách</span>
                                                {glv.responsibleClass ? (
                                                    <span className="inline-block mt-0.5 rounded bg-purple-100 px-2 py-0.5 text-xs text-purple-800">
                                                        {getClassName(glv.responsibleClass)}
                                                    </span>
                                                ) : (
                                                    <span className="text-gray-400">-</span>
                                                )}
                                            </div>
                                            <div>
                                                <span className="text-gray-500 block text-xs">Môn phụ trách</span>
                                                <span>{glv.responsibleSubject || '-'}</span>
                                            </div>
                                        </div>
                                        {glv.truongNghanh && (
                                            <p className="mt-1.5 text-sm font-medium text-blue-700">{getTruongNghanhLabel(glv.truongNghanh)}</p>
                                        )}
                                        <div className="mt-2 flex gap-2 flex-wrap border-t pt-2">
                                            {renderActions(glv)}
                                        </div>
                                    </div>
                                ))}
                            </div>

                            {/* Desktop: table */}
                            <div className="hidden md:block overflow-x-auto">
                                <table className="w-full">
                                    <thead>
                                    <tr className="border-b">
                                        <th className="p-3 text-left">Tên Thánh</th>
                                        <th className="p-3 text-left">Họ tên</th>
                                        <th className="p-3 text-left">Email</th>
                                        <th className="p-3 text-left">SĐT</th>
                                        <th className="p-3 text-left">Vị trí</th>
                                        <th className="p-3 text-left">Lớp phụ trách</th>
                                        <th className="p-3 text-left">Môn phụ trách</th>
                                        <th className="p-3 text-left">Trưởng ngành</th>
                                        <th className="p-3 text-left">Thao tác</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {glvs.map((glv) => (
                                        <tr key={glv.id} className="border-b hover:bg-gray-50">
                                            <td className="p-3 font-medium text-blue-700">{glv.christianName}</td>
                                            <td className="p-3">{glv.fullName}</td>
                                            <td className="p-3">{glv.email}</td>
                                            <td className="p-3">{glv.phoneNumber}</td>
                                            <td className="p-3">
                                                <span className={`rounded-full px-2 py-1 text-xs ${getPositionColor(glv.position)}`}>
                                                    {getPositionLabel(glv.position)}
                                                </span>
                                            </td>
                                            <td className="p-3">
                                                {glv.responsibleClass ? (
                                                    <span className="rounded bg-purple-100 px-2 py-1 text-xs text-purple-800">
                                                        {getClassName(glv.responsibleClass)}
                                                    </span>
                                                ) : (
                                                    <span className="text-gray-400">-</span>
                                                )}
                                            </td>
                                            <td className="p-3">{glv.responsibleSubject || '-'}</td>
                                            <td className="p-3">
                                                <span className="font-medium text-blue-700">
                                                    {getTruongNghanhLabel(glv.truongNghanh)}
                                                </span>
                                            </td>
                                            <td className="p-3">
                                                <div className="flex gap-2">
                                                    {renderActions(glv)}
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>

                            <div className="mt-4 flex items-center justify-between">
                                <span className="text-sm text-gray-600">
                                    Trang {page + 1} / {totalPages || 1}
                                </span>
                                <div className="flex gap-2">
                                    <Button
                                        variant="outline"
                                        onClick={() => setPage((currentPage) => Math.max(0, currentPage - 1))}
                                        disabled={page === 0}
                                    >
                                        Trước
                                    </Button>
                                    <Button
                                        variant="outline"
                                        onClick={() => setPage((currentPage) => Math.max(0, currentPage + 1))}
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
                title={viewingGlv ? 'Xem chi tiết GLV' : editingGlv ? 'Cập nhật GLV' : 'Thêm GLV mới'}
                size="lg"
            >
                {viewingGlv ? (
                    <GlvView
                        glv={viewingGlv}
                        classes={classes}
                        onClose={() => {
                            setShowModal(false);
                            setViewingGlv(null);
                        }}
                    />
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
        glv
            ? {
                christianName: glv.christianName,
                fullName: glv.fullName,
                email: glv.email,
                phoneNumber: glv.phoneNumber,
                position: glv.position,
                responsibleClass: glv.responsibleClass,
                responsibleSubject: glv.responsibleSubject,
                truongNghanh: glv.truongNghanh,
            }
            : {
                christianName: '',
                fullName: '',
                email: '',
                phoneNumber: '',
                position: 'HUYNH_TRUONG',
                responsibleClass: '',
                responsibleSubject: '',
                truongNghanh: undefined,
            }
    );

    useEffect(() => {
        if (glv) {
            setFormData({
                christianName: glv.christianName,
                fullName: glv.fullName,
                email: glv.email,
                phoneNumber: glv.phoneNumber,
                position: glv.position,
                responsibleClass: glv.responsibleClass,
                responsibleSubject: glv.responsibleSubject,
                truongNghanh: glv.truongNghanh,
            });
            return;
        }

        setFormData({
            christianName: '',
            fullName: '',
            email: '',
            phoneNumber: '',
            position: 'HUYNH_TRUONG',
            responsibleClass: '',
            responsibleSubject: '',
            truongNghanh: undefined,
        });
    }, [glv]);

    const validateForm = (): boolean => {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        const phoneRegex = /^0\d{9}$/;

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

            if (!formData.email || formData.email.trim().length === 0) {
                showToast('error', 'Email không được để trống');
                return false;
            }

            if (!emailRegex.test(formData.email.trim())) {
                showToast('error', 'Email không đúng định dạng');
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

            if (!phoneRegex.test(formData.phoneNumber)) {
                showToast('error', 'SĐT không đúng định dạng (bắt đầu bằng 0, đúng 10 số)');
                return false;
            }

            if (!formData.position) {
                showToast('error', 'Vị trí không được để trống');
                return false;
            }
        } else {
            if (formData.christianName && formData.christianName.trim().length > 0 && formData.christianName.length > 100) {
                showToast('error', 'Tên Thánh không được quá 100 ký tự');
                return false;
            }

            if (formData.fullName && formData.fullName.trim().length > 0 && formData.fullName.length > 100) {
                showToast('error', 'Họ và tên không được quá 100 ký tự');
                return false;
            }

            if (formData.email && formData.email.trim().length > 0 && !emailRegex.test(formData.email.trim())) {
                showToast('error', 'Email không đúng định dạng');
                return false;
            }

            if (formData.phoneNumber && formData.phoneNumber.trim().length > 0) {
                if (formData.phoneNumber.length > 20) {
                    showToast('error', 'Số điện thoại không được quá 20 ký tự');
                    return false;
                }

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
                placeholder="VD: Giuse, Maria, Phaolô..."
            />
            <Input
                label="Họ tên"
                value={formData.fullName}
                onChange={(e) => setFormData({...formData, fullName: e.target.value})}
                disabled={readOnly}
                placeholder="VD: Nguyễn Văn A"
            />
            <Input
                label="Email"
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({...formData, email: e.target.value})}
                disabled={readOnly}
                placeholder="VD: glv1@tntt.com"
            />
            <Input
                label="Số điện thoại"
                value={formData.phoneNumber}
                onChange={(e) => setFormData({...formData, phoneNumber: e.target.value})}
                disabled={readOnly}
                placeholder="VD: 0901234567"
            />
            <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">Vị trí</label>
                <select
                    value={formData.position}
                    onChange={(e) => setFormData({...formData, position: e.target.value as TeacherPosition})}
                    className="w-full rounded-lg border border-gray-300 px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    disabled={readOnly}
                >
                    <option value="TRUONG_GLV">Trưởng GLV</option>
                    <option value="GLV">GLV</option>
                    <option value="HUYNH_TRUONG">Huynh trưởng</option>
                    <option value="TRUONG_XU_DOAN">Trưởng Xứ đoàn</option>
                </select>
            </div>
            <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">Lớp phụ trách</label>
                <select
                    value={formData.responsibleClass}
                    onChange={(e) => setFormData({...formData, responsibleClass: e.target.value})}
                    className="w-full rounded-lg border border-gray-300 px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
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
                placeholder="VD: Giáo lý"
            />
            <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">Trưởng ngành</label>
                <select
                    value={formData.truongNghanh || ''}
                    onChange={(e) => setFormData({
                        ...formData,
                        truongNghanh: e.target.value ? e.target.value as TruongNghanh : undefined,
                    })}
                    className="w-full rounded-lg border border-gray-300 px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    disabled={readOnly}
                >
                    <option value="">-- Không phải trưởng ngành --</option>
                    <option value="CHIEN">Trưởng ngành Chiên</option>
                    <option value="AU">Trưởng ngành Ấu</option>
                    <option value="THIEU">Trưởng ngành Thiếu</option>
                    <option value="NGHIA">Trưởng ngành Nghĩa</option>
                </select>
            </div>
            <div className="flex justify-end gap-2">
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
        const cls = classes.find((c) => c.className === className);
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
            CHIEN: 'Trưởng ngành Chiên',
            AU: 'Trưởng ngành Ấu',
            THIEU: 'Trưởng ngành Thiếu',
            NGHIA: 'Trưởng ngành Nghĩa',
        };
        return truongNghanh ? labels[truongNghanh] : '-';
    };

    return (
        <div className="space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label className="text-sm font-medium text-gray-700">Tên Thánh</label>
                    <p className="mt-1 rounded border bg-gray-50 p-2">{glv.christianName}</p>
                </div>
                <div>
                    <label className="text-sm font-medium text-gray-700">Họ tên</label>
                    <p className="mt-1 rounded border bg-gray-50 p-2">{glv.fullName}</p>
                </div>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label className="text-sm font-medium text-gray-700">Email</label>
                    <p className="mt-1 rounded border bg-gray-50 p-2">{glv.email}</p>
                </div>
                <div>
                    <label className="text-sm font-medium text-gray-700">Số điện thoại</label>
                    <p className="mt-1 rounded border bg-gray-50 p-2">{glv.phoneNumber}</p>
                </div>
            </div>
            <div>
                <label className="text-sm font-medium text-gray-700">Vị trí</label>
                <p className="mt-1 rounded border bg-gray-50 p-2">{getPositionLabel(glv.position)}</p>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div>
                    <label className="text-sm font-medium text-gray-700">Lớp phụ trách</label>
                    <p className="mt-1 rounded border bg-gray-50 p-2">{getClassName(glv.responsibleClass)}</p>
                </div>
                <div>
                    <label className="text-sm font-medium text-gray-700">Môn phụ trách</label>
                    <p className="mt-1 rounded border bg-gray-50 p-2">{glv.responsibleSubject || '-'}</p>
                </div>
            </div>
            <div>
                <label className="text-sm font-medium text-gray-700">Trưởng ngành</label>
                <p className="mt-1">
                    <span className="font-medium text-blue-700">{getTruongNghanhLabel(glv.truongNghanh)}</span>
                </p>
            </div>
            <div className="flex justify-end gap-2 pt-4">
                <Button variant="outline" onClick={onClose}>Đóng</Button>
            </div>
        </div>
    );
};
