import React, { useState, useEffect } from 'react';
import { userService } from '../../services/userService';
import { useToast } from '../../components/ui/Toast';
import { Button } from '../../components/ui/Button';
import { Input } from '../../components/ui/Input';
import { Card, CardHeader, CardTitle, CardContent } from '../../components/ui/Card';
import { Modal } from '../../components/ui/Modal';
import { usePermissions } from '../../hooks/usePermissions';
import { Search, Plus, Edit, Trash2, User as UserIcon } from 'lucide-react';
import type { User, UpdateUserRequest, CreateUserRequest, UserRole, UserStatus } from '../../types';

export const UserListPage: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [allUsers, setAllUsers] = useState<User[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [roleFilter, setRoleFilter] = useState<'ALL' | UserRole>('ALL');
  const [statusFilter, setStatusFilter] = useState<'ALL' | UserStatus>('ALL');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [itemsPerPage] = useState(10);
  const [showModal, setShowModal] = useState(false);
  const [editingUser, setEditingUser] = useState<User | null>(null);
  const { showToast } = useToast();
  const { isAdmin } = usePermissions();

  useEffect(() => {
    loadUsers();
  }, []);

  useEffect(() => {
    filterUsers();
  }, [searchTerm, roleFilter, statusFilter, allUsers, page]);

  const filterUsers = () => {
    let filteredData = [...allUsers];
    
    if (searchTerm) {
      const term = searchTerm.toLowerCase();
      filteredData = filteredData.filter(user =>
        user.username.toLowerCase().includes(term) ||
        user.email.toLowerCase().includes(term)
      );
    }
    
    if (roleFilter !== 'ALL') {
      filteredData = filteredData.filter(user => user.role === roleFilter);
    }
    
    if (statusFilter !== 'ALL') {
      filteredData = filteredData.filter(user => user.status === statusFilter);
    }
    
    // Client-side pagination
    const startIndex = page * itemsPerPage;
    const endIndex = startIndex + itemsPerPage;
    setUsers(filteredData.slice(startIndex, endIndex));
    setTotalPages(Math.ceil(filteredData.length / itemsPerPage));
  };

  const loadUsers = async () => {
    setIsLoading(true);
    try {
      const response = await userService.getAllUsers();
      if (response.success) {
        setAllUsers(response.data || []);
      }
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi tải danh sách user');
      setAllUsers([]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('Bạn có chắc chắn muốn xóa user này?')) return;

    try {
      await userService.deleteUser(id);
      showToast('success', 'Xóa user thành công');
      loadUsers();
    } catch (error: any) {
      showToast('error', error.response?.data?.message || 'Lỗi khi xóa user');
    }
  };

  const handleSave = async (data: UpdateUserRequest | CreateUserRequest) => {
    try {
      if (editingUser) {
        await userService.updateUser(editingUser.id, data as UpdateUserRequest);
        showToast('success', 'Cập nhật user thành công');
      } else {
        await userService.createUser(data as CreateUserRequest);
        showToast('success', 'Tạo user thành công');
      }
      setShowModal(false);
      setEditingUser(null);
      loadUsers();
    } catch (error: any) {
      console.error('Lỗi chi tiết khi lưu user:', error);
      console.error('Response data:', error.response?.data);
      console.error('Response status:', error.response?.status);
      console.error('Response headers:', error.response?.headers);

      const responseData = error.response?.data;
      let errorMessage = 'Lỗi khi lưu user';

      if (responseData?.message) {
        errorMessage = responseData.message;
      } else if (error.message) {
        errorMessage = error.message;
      }

      // Hiển thị chi tiết lỗi nếu có field errors
      if (responseData?.data && typeof responseData.data === 'object') {
        const fieldErrors = Object.entries(responseData.data)
          .map(([field, msg]) => `${field}: ${msg}`)
          .join('\n');
        errorMessage = `Lỗi xác thực:\n${fieldErrors}`;
      }

      showToast('error', errorMessage);
    }
  };

  const getRoleLabel = (role: UserRole) => {
    const labels: Record<UserRole, string> = {
      ADMIN: 'Admin',
      QUAN_LY_TNTT: 'Quản lý TNTT',
      USER: 'User',
      GLV: 'GLV',
    };
    return labels[role];
  };

  const getRoleColor = (role: UserRole) => {
    const colors: Record<UserRole, string> = {
      ADMIN: 'bg-red-100 text-red-800',
      QUAN_LY_TNTT: 'bg-purple-100 text-purple-800',
      USER: 'bg-blue-100 text-blue-800',
      GLV: 'bg-green-100 text-green-800',
    };
    return colors[role];
  };

  const getStatusLabel = (status: UserStatus) => {
    const labels: Record<UserStatus, string> = {
      ACTIVE: 'Hoạt động',
      DISABLED: 'Vô hiệu hóa',
      LOCKED: 'Khóa',
    };
    return labels[status];
  };

  const getStatusColor = (status: UserStatus) => {
    const colors: Record<UserStatus, string> = {
      ACTIVE: 'bg-green-100 text-green-800',
      DISABLED: 'bg-gray-100 text-gray-800',
      LOCKED: 'bg-red-100 text-red-800',
    };
    return colors[status];
  };

  if (!isAdmin) {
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
          <CardTitle>Quản Lý User</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex flex-wrap gap-4 mb-4">
            <div className="relative flex-1 min-w-[200px]">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-4 h-4" />
              <Input
                placeholder="Tìm kiếm theo tên, email..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                className="pl-10"
              />
            </div>
            <select
              value={roleFilter}
              onChange={(e) => setRoleFilter(e.target.value as any)}
              className="flex-1 min-w-[140px] sm:flex-none px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">Tất cả vai trò</option>
              <option value="ADMIN">Admin</option>
              <option value="QUAN_LY_TNTT">Quản lý TNTT</option>
              <option value="USER">User</option>
              <option value="GLV">GLV</option>
            </select>
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value as any)}
              className="flex-1 min-w-[140px] sm:flex-none px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">Tất cả trạng thái</option>
              <option value="ACTIVE">Hoạt động</option>
              <option value="DISABLED">Vô hiệu hóa</option>
              <option value="LOCKED">Khóa</option>
            </select>
            <Button className="w-full sm:w-auto" onClick={() => { setEditingUser(null); setShowModal(true); }}>
              <Plus className="w-4 h-4 mr-2" />
              Thêm mới
            </Button>
          </div>

          {isLoading ? (
            <div className="text-center py-8">Đang tải...</div>
          ) : (
            <>
              {/* Mobile: card list */}
              <div className="md:hidden space-y-2">
                {users.map((user) => (
                  <div key={user.id} className="border rounded-lg p-3 bg-white shadow-sm">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <p className="font-semibold text-gray-900">{user.username}</p>
                        <p className="text-sm text-gray-500">{user.email}</p>
                      </div>
                    </div>
                    <div className="mt-1.5 flex gap-2 flex-wrap">
                      <span className={`px-2 py-1 rounded-full text-xs ${getRoleColor(user.role)}`}>
                        {getRoleLabel(user.role)}
                      </span>
                      <span className={`px-2 py-1 rounded-full text-xs ${getStatusColor(user.status)}`}>
                        {getStatusLabel(user.status)}
                      </span>
                    </div>
                    <div className="mt-2 flex gap-2 flex-wrap border-t pt-2">
                      <Button size="sm" variant="outline" onClick={() => { setEditingUser(user); setShowModal(true); }}>
                        <Edit className="w-4 h-4" />
                      </Button>
                      <Button size="sm" variant="danger" onClick={() => handleDelete(user.id)}>
                        <Trash2 className="w-4 h-4" />
                      </Button>
                    </div>
                  </div>
                ))}
              </div>

              {/* Desktop: table */}
              <div className="hidden md:block overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="border-b">
                      <th className="text-left p-3">Username</th>
                      <th className="text-left p-3">Email</th>
                      <th className="text-left p-3">Vai trò</th>
                      <th className="text-left p-3">Trạng thái</th>
                      <th className="text-left p-3">Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {users.map((user) => (
                      <tr key={user.id} className="border-b hover:bg-gray-50">
                        <td className="p-3 font-medium">{user.username}</td>
                        <td className="p-3">{user.email}</td>
                        <td className="p-3">
                          <span className={`px-2 py-1 rounded-full text-xs ${getRoleColor(user.role)}`}>
                            {getRoleLabel(user.role)}
                          </span>
                        </td>
                        <td className="p-3">
                          <span className={`px-2 py-1 rounded-full text-xs ${getStatusColor(user.status)}`}>
                            {getStatusLabel(user.status)}
                          </span>
                        </td>
                        <td className="p-3">
                          <div className="flex gap-2">
                            <Button size="sm" variant="outline" onClick={() => { setEditingUser(user); setShowModal(true); }}>
                              <Edit className="w-4 h-4" />
                            </Button>
                            <Button size="sm" variant="danger" onClick={() => handleDelete(user.id)}>
                              <Trash2 className="w-4 h-4" />
                            </Button>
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
        onClose={() => { setShowModal(false); setEditingUser(null); }}
        title={editingUser ? 'Cập nhật User' : 'Thêm User'}
        size="lg"
      >
        <UserForm
          user={editingUser}
          onSave={handleSave}
          onCancel={() => { setShowModal(false); setEditingUser(null); }}
        />
      </Modal>
    </div>
  );
};

const UserForm: React.FC<{
  user?: User | null;
  onSave: (data: UpdateUserRequest | CreateUserRequest) => void;
  onCancel: () => void;
}> = ({ user, onSave, onCancel }) => {
  const { showToast } = useToast();
  const [formData, setFormData] = useState<UpdateUserRequest | CreateUserRequest>(
    user ? {
      username: user.username,
      email: user.email,
      role: user.role,
      status: user.status,
    } : {
      username: '',
      email: '',
      password: '',
      role: 'USER' as UserRole,
    }
  );

  const validateForm = (): boolean => {
    // Validation khi tạo user mới
    if (!user) {
      const data = formData as CreateUserRequest;

      if (!data.username || data.username.trim().length === 0) {
        showToast('error', 'Username không được để trống');
        return false;
      }

      if (data.username.length < 3 || data.username.length > 50) {
        showToast('error', 'Username phải từ 3 đến 50 ký tự');
        return false;
      }

      if (!data.email || data.email.trim().length === 0) {
        showToast('error', 'Email không được để trống');
        return false;
      }

      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(data.email)) {
        showToast('error', 'Email không đúng định dạng');
        return false;
      }

      if (!data.password || data.password.trim().length === 0) {
        showToast('error', 'Password không được để trống');
        return false;
      }

      if (data.password.length < 6) {
        showToast('error', 'Password phải có ít nhất 6 ký tự');
        return false;
      }

      if (!data.role) {
        showToast('error', 'Vai trò không được để trống');
        return false;
      }
    }

    // Validation khi cập nhật user (validate nếu field được điền)
    if (user) {
      if ('username' in formData && formData.username) {
        if (formData.username.length < 3 || formData.username.length > 50) {
          showToast('error', 'Username phải từ 3 đến 50 ký tự');
          return false;
        }
      }

      if ('email' in formData && formData.email) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(formData.email)) {
          showToast('error', 'Email không đúng định dạng');
          return false;
        }
      }

      if ('password' in formData && formData.password) {
        if ((formData.password as string).length < 6) {
          showToast('error', 'Password phải có ít nhất 6 ký tự');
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
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Username</label>
        <Input
          value={'username' in formData ? formData.username : ''}
          onChange={(e) => setFormData({ ...formData, username: e.target.value })}
          placeholder="Nhập username"
        />
      </div>
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Email</label>
        <Input
          type="email"
          value={'email' in formData ? formData.email : ''}
          onChange={(e) => setFormData({ ...formData, email: e.target.value })}
          placeholder="Nhập email"
        />
      </div>
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">
          {user ? 'Mật khẩu (để trống nếu không đổi)' : 'Mật khẩu'}
        </label>
        <Input
          type="password"
          value={'password' in formData ? formData.password : ''}
          onChange={(e) => setFormData({ ...formData, password: e.target.value })}
          placeholder={user ? 'Để trống nếu không đổi mật khẩu' : 'Nhập mật khẩu (tối thiểu 6 ký tự)'}
        />
      </div>
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Vai trò</label>
        <select
          value={formData.role || ''}
          onChange={(e) => setFormData({ ...formData, role: e.target.value as UserRole })}
          className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        >
          <option value="">{user ? '-- Giữ nguyên --' : '-- Chọn vai trò --'}</option>
          <option value="ADMIN">Admin</option>
          <option value="QUAN_LY_TNTT">Quản lý TNTT</option>
          <option value="USER">User</option>
          <option value="GLV">GLV</option>
        </select>
      </div>
      {user && (
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Trạng thái</label>
          <select
            value={(formData as UpdateUserRequest).status || ''}
            onChange={(e) => setFormData({ ...formData, status: e.target.value as UserStatus })}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
          >
            <option value="">-- Giữ nguyên --</option>
            <option value="ACTIVE">Hoạt động</option>
            <option value="DISABLED">Vô hiệu hóa</option>
            <option value="LOCKED">Khóa</option>
          </select>
        </div>
      )}
      <div className="flex gap-2 justify-end">
        <Button type="button" variant="outline" onClick={onCancel}>
          Hủy
        </Button>
        <Button type="submit">{user ? 'Cập nhật' : 'Tạo mới'}</Button>
      </div>
    </form>
  );
};
