import { useAuth } from './useAuth';

export const usePermissions = () => {
  const { user } = useAuth();

  const isAdmin = user?.role === 'ADMIN';
  const isQuanLyTNTT = user?.role === 'QUAN_LY_TNTT';
  const isUser = user?.role === 'USER';
  const isGlv = user?.role === 'GLV';
  const isAdminOrGlv = isAdmin || isGlv;
  const isAdminOrQuanLy = isAdmin || isQuanLyTNTT;
  
  // Check if user has leadership position (ADMIN, QUAN_LY_TNTT, or GLV with leadership position)
  const hasLeadershipPosition = isAdmin || isQuanLyTNTT;
  
  const canEdit = isAdmin || isQuanLyTNTT;
  const canDelete = isAdmin || isQuanLyTNTT;
  const canCreate = isAdmin || isQuanLyTNTT;

  return {
    isAdmin,
    isQuanLyTNTT,
    isUser,
    isGlv,
    isAdminOrGlv,
    isAdminOrQuanLy,
    hasLeadershipPosition,
    canEdit,
    canDelete,
    canCreate,
    role: user?.role,
    glvPosition: user?.glvPosition,
  };
};
