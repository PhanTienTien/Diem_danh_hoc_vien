import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Layout } from './components/Layout';
import { AuthProvider } from './contexts/AuthContext';
import { ToastProvider } from './components/ui/Toast';
import { LoginPage, RegisterPage } from './pages/auth';
import { Dashboard } from './pages/Dashboard';
import { StudentListPage } from './pages/students';
import { ClassListPage } from './pages/classes';
import { GlvListPage } from './pages/glv';
import { AttendancePage } from './pages/attendance';
import { ReportPage } from './pages/reports';
import { UserListPage } from './pages/users';
import AnalyticsPage from './pages/analytics/AnalyticsPage';
import { SettingsPage } from './pages/settings';
import { ProtectedRoute } from './components/ProtectedRoute';
import { AdminOnlyRoute } from './components/AdminOnlyRoute';

function App() {
    return (
        <BrowserRouter>
            <AuthProvider>
                <ToastProvider>
                    <Routes>

                        {/* ===== Public Routes ===== */}
                        <Route path="/login" element={<LoginPage />} />
                        <Route path="/register" element={<RegisterPage />} />

                        {/* ===== Protected Routes ===== */}
                        <Route
                            element={
                                <ProtectedRoute>
                                    <Layout />
                                </ProtectedRoute>
                            }
                        >
                            <Route path="/dashboard" element={<Dashboard />} />
                            <Route path="/students" element={<AdminOnlyRoute><StudentListPage /></AdminOnlyRoute>} />
                            <Route path="/classes" element={<ClassListPage />} />
                            <Route path="/glv" element={<GlvListPage />} />
                            <Route path="/attendance" element={<AttendancePage />} />
                            <Route path="/reports" element={<ReportPage />} />
                            <Route path="/users" element={<UserListPage />} />
                            <Route path="/analytics" element={<AnalyticsPage />} />
                            <Route path="/settings" element={<SettingsPage />} />
                        </Route>

                        {/* ===== Default Route ===== */}
                        <Route path="/" element={<Navigate to="/login" replace />} />

                        {/* ===== Fallback ===== */}
                        <Route path="*" element={<Navigate to="/login" replace />} />

                    </Routes>
                </ToastProvider>
            </AuthProvider>
        </BrowserRouter>
    );
}

export default App;