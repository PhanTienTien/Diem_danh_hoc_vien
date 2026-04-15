import { useContext } from 'react';
import { Navigate } from 'react-router-dom';
import { AuthContext } from '../contexts/AuthContext';

export const ProtectedRoute = ({ children }: { children: React.ReactNode }) => {
    const auth = useContext(AuthContext);

    if (auth?.isLoading) return <div>Loading...</div>;

    if (!auth?.isAuthenticated) {
        return <Navigate to="/login" replace />;
    }

    return <>{children}</>;
};