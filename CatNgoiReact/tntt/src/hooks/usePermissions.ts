import { useAuth } from './useAuth';

export const usePermissions = () => {
  const { user } = useAuth();

  const isAdmin = user?.role === 'ADMIN';
  const isUser = user?.role === 'USER';
  const isGlv = user?.role === 'GLV';
  const isAdminOrGlv = isAdmin || isGlv;
  
  // Check if GLV has leadership position
  const hasLeadershipPosition = isAdmin || (isGlv && 
    (user?.glvPosition === 'TRUONG_GLV' || user?.glvPosition === 'TRUONG_XU_DOAN'));
  
  const canEdit = isAdmin;
  const canDelete = isAdmin;
  const canCreate = isAdmin;

  return {
    isAdmin,
    isUser,
    isGlv,
    isAdminOrGlv,
    hasLeadershipPosition,
    canEdit,
    canDelete,
    canCreate,
    role: user?.role,
    glvPosition: user?.glvPosition,
  };
};
