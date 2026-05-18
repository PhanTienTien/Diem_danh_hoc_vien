import React, { useState } from 'react';
import { Link, useLocation, useNavigate, Outlet } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import {
  LayoutDashboard,
  Users,
  GraduationCap,
  UserCheck,
  Calendar,
  LogOut,
  Menu,
  X,
  Eye,
  Shield,
  BarChart3,
  Settings
} from 'lucide-react';
import { cn } from '../utils/cn';
import { Modal } from './ui/Modal';

export const Layout: React.FC = () => {
  const { user, logout, isAuthenticated } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [showLogoutModal, setShowLogoutModal] = useState(false);

  const handleLogout = async () => {
    setShowLogoutModal(true);
  };

  const confirmLogout = async () => {
    await logout();
    navigate('/login');
    setShowLogoutModal(false);
  };

  const isAdmin = user?.role === 'ADMIN';
  const isQuanLyTNTT = user?.role === 'QUAN_LY_TNTT';
  const isUser = user?.role === 'USER';

  // Menu items: Admin sees all including Users, QUAN_LY_TNTT sees all except Users, User sees all except Dashboard and Users (read-only access)
  const menuItems = [
    ...(isAdmin || isQuanLyTNTT ? [{ path: '/dashboard', label: 'Dashboard', icon: LayoutDashboard }] : []),
    ...(isAdmin ? [{ path: '/users', label: 'Quản lý Người dùng', icon: Shield }] : []),
    ...(isAdmin || isQuanLyTNTT || user?.role === 'GLV' ? [{ path: '/students', label: 'Danh sách Học sinh', icon: Users }] : []),
    { path: '/classes', label: 'Danh sách Lớp học', icon: GraduationCap },
    { path: '/glv', label: 'Danh sách Giáo Lý Viên', icon: UserCheck },
    { path: '/attendance', label: 'Điểm danh', icon: Calendar },
    { path: '/analytics', label: 'Phân tích Điểm danh', icon: BarChart3 },
    ...(isAdmin || isQuanLyTNTT ? [{ path: '/settings', label: 'Cài đặt', icon: Settings }] : []),
  ];

  if (!isAuthenticated) {
    return <Outlet />;
  }

  return (
    <div className="min-h-screen bg-gray-100">
      {/* Mobile menu button */}
      <button
        onClick={() => setIsSidebarOpen(!isSidebarOpen)}
        className="lg:hidden fixed top-4 left-4 z-50 p-2 bg-white rounded-lg shadow-md"
      >
        {isSidebarOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
      </button>

      {/* Sidebar */}
      <aside
        className={cn(
          'fixed left-0 top-0 h-full w-64 bg-white shadow-lg z-40 transition-transform duration-300',
          isSidebarOpen ? 'translate-x-0' : '-translate-x-full',
          'lg:translate-x-0'
        )}
      >
        <div className="p-6 border-b">
          <h1 className="text-xl font-bold text-blue-600">TNTT Management</h1>
          <p className="text-sm text-gray-500 mt-1">Hệ thống quản lý Thiếu Nhi Thánh Thể</p>
        </div>

        <nav className="p-4">
          <ul className="space-y-2">
            {menuItems.map((item) => {
              const Icon = item.icon;
              const isActive = location.pathname === item.path;
              return (
                <li key={item.path}>
                  <Link
                    to={item.path}
                    onClick={() => setIsSidebarOpen(false)}
                    className={cn(
                      'flex items-center gap-3 px-4 py-3 rounded-lg transition-colors',
                      isActive
                        ? 'bg-blue-600 text-white'
                        : 'text-gray-700 hover:bg-gray-100'
                    )}
                  >
                    <Icon className="w-5 h-5" />
                    <span>{item.label}</span>
                  </Link>
                </li>
              );
            })}
          </ul>
        </nav>

        <div className="absolute bottom-0 left-0 right-0 p-4 border-t">
          <div className="flex items-center gap-3 mb-4 px-4">
            <div className="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
              <UserCheck className="w-5 h-5 text-blue-600" />
            </div>
            <div className="flex-1">
              <p className="font-medium text-sm">{user?.username || 'User'}</p>
              <div className="flex items-center gap-2">
                <p className="text-xs text-gray-500">{user?.role || 'USER'}</p>
                {isUser && (
                  <span className="inline-flex items-center gap-1 px-2 py-0.5 bg-yellow-100 text-yellow-700 text-xs rounded-full">
                    <Eye className="w-3 h-3" />
                    Chế độ xem
                  </span>
                )}
              </div>
            </div>
          </div>
          <button
            onClick={handleLogout}
            className="flex items-center gap-3 px-4 py-3 w-full text-red-600 hover:bg-red-50 rounded-lg transition-colors"
          >
            <LogOut className="w-5 h-5" />
            <span>Đăng xuất</span>
          </button>
        </div>
      </aside>

      {/* Main content */}
      <main className="lg:ml-64 min-h-screen">
        <div className="pt-16 lg:pt-0"><Outlet /></div>
      </main>

      {/* Overlay for mobile */}
      {isSidebarOpen && (
        <div
          className="fixed inset-0 bg-black bg-opacity-50 z-30 lg:hidden"
          onClick={() => setIsSidebarOpen(false)}
        />
      )}

      {/* Logout confirmation modal */}
      <Modal
        isOpen={showLogoutModal}
        onClose={() => setShowLogoutModal(false)}
        title="Xác nhận đăng xuất"
        size="sm"
      >
        <div className="space-y-4">
          <p className="text-gray-700">Bạn có chắc chắn muốn đăng xuất?</p>
          <div className="flex justify-end gap-3">
            <button
              onClick={() => setShowLogoutModal(false)}
              className="px-4 py-2 text-gray-700 bg-gray-100 hover:bg-gray-200 rounded-lg transition-colors"
            >
              Hủy
            </button>
            <button
              onClick={confirmLogout}
              className="px-4 py-2 text-white bg-red-600 hover:bg-red-700 rounded-lg transition-colors"
            >
              Đăng xuất
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
};
