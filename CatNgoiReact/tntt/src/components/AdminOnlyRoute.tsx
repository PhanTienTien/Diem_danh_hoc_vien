import { useContext } from 'react';
import { Navigate } from 'react-router-dom';
import { AuthContext } from '../contexts/AuthContext';

export const AdminOnlyRoute = ({ children }: { children: React.ReactNode }) => {
    const auth = useContext(AuthContext);

    if (auth?.isLoading) return <div>Loading...</div>;

    if (!auth?.isAuthenticated) {
        return <Navigate to="/login" replace />;
    }

    if (auth.user?.role !== 'ADMIN' && auth.user?.role !== 'QUAN_LY_TNTT') {
        return <Navigate to="/attendance" replace />;
    }

    return <>{children}</>;
};
