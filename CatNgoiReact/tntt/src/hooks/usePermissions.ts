import { useAuth } from './useAuth';

export const usePermissions = () => {
  const { user } = useAuth();

  const isAdmin = user?.role === 'ADMIN';
  const isUser = user?.role === 'USER';
  const isGlv = user?.role === 'GLV';
  const isAdminOrGlv = isAdmin || isGlv;
  const canEdit = isAdmin;
  const canDelete = isAdmin;
  const canCreate = isAdmin;

  return {
    isAdmin,
    isUser,
    isGlv,
    isAdminOrGlv,
    canEdit,
    canDelete,
    canCreate,
    role: user?.role,
  };
};
