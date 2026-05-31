import React, { useState, useEffect, createContext } from 'react';
import { authService } from '../services/authService';
import type { User } from '../types';

export interface AuthContextType {
  user: User | null;
  isLoading: boolean;
  login: (username: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
  isAuthenticated: boolean;
}

export const AuthContext = createContext<AuthContextType | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    checkAuth();
  }, []);

  const checkAuth = () => {
    const token = localStorage.getItem('accessToken');
    const userData = localStorage.getItem('user');
    if (token && userData) {
      setUser(JSON.parse(userData));
    }
    setIsLoading(false);
  };

  const login = async (username: string, password: string) => {
    const response = await authService.login({ username, password });
    if (response.success) {
      const { accessToken, refreshToken, role } = response.data;
      localStorage.setItem('accessToken', accessToken);
      if (refreshToken) {
        localStorage.setItem('refreshToken', refreshToken);
      }

      // Decode user id from JWT payload (sub is username, id in claims if present)
      let userId = 0;
      try {
        const payload = JSON.parse(atob(accessToken.split('.')[1]));
        userId = payload.id ?? payload.sub ?? 0;
      } catch {
        // ignore decode errors, id stays 0
      }

      const userData: User = {
        id: userId,
        username,
        email: '',
        role: role as 'USER' | 'ADMIN' | 'GLV',
        status: 'ACTIVE',
        glvPosition: response.data.glvPosition,
      };
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
    }
  };

  const logout = async () => {
    try {
      await authService.logout();
    } catch (error) {
      console.error('Logout error:', error);
    } finally {
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
      localStorage.removeItem('user');
      setUser(null);
    }
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isLoading,
        login,
        logout,
        isAuthenticated: !!user,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

