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

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <Routes>
            {/* Public routes */}
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            
            {/* Protected routes */}
            <Route path="/" element={
              <Layout>
                <Navigate to="/dashboard" replace />
              </Layout>
            } />
            <Route path="/dashboard" element={
              <Layout>
                <Dashboard />
              </Layout>
            } />
            <Route path="/students" element={
              <Layout>
                <StudentListPage />
              </Layout>
            } />
            <Route path="/classes" element={
              <Layout>
                <ClassListPage />
              </Layout>
            } />
            <Route path="/glv" element={
              <Layout>
                <GlvListPage />
              </Layout>
            } />
            <Route path="/attendance" element={
              <Layout>
                <AttendancePage />
              </Layout>
            } />
            
            {/* Fallback */}
            <Route path="*" element={<Navigate to="/dashboard" replace />} />
          </Routes>
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
