import { createContext, ReactNode, useContext, useEffect, useMemo, useState } from 'react';
import {
  apiClient,
  apiErrorMessage,
  clearStoredToken,
  getStoredToken,
  storeToken
} from '../api/client';
import { AuthResponse, LoginPayload, RegisterPayload, UserProfile } from './types';

type AuthContextValue = {
  user: UserProfile | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  error: string | null;
  login: (payload: LoginPayload) => Promise<void>;
  register: (payload: RegisterPayload) => Promise<void>;
  logout: () => void;
  refreshUser: () => Promise<void>;
  clearError: () => void;
};

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null);
  const [isLoading, setIsLoading] = useState(Boolean(getStoredToken()));
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!getStoredToken()) {
      return;
    }
    refreshUser().finally(() => setIsLoading(false));
  }, []);

  async function login(payload: LoginPayload) {
    setError(null);
    try {
      const { data } = await apiClient.post<AuthResponse>('/auth/login', payload);
      storeToken(data.accessToken);
      setUser(data.user);
    } catch (err) {
      setError(apiErrorMessage(err));
      throw err;
    }
  }

  async function register(payload: RegisterPayload) {
    setError(null);
    try {
      const { data } = await apiClient.post<AuthResponse>('/auth/register', payload);
      storeToken(data.accessToken);
      setUser(data.user);
    } catch (err) {
      setError(apiErrorMessage(err));
      throw err;
    }
  }

  async function refreshUser() {
    try {
      const { data } = await apiClient.get<UserProfile>('/auth/me');
      setUser(data);
    } catch (err) {
      clearStoredToken();
      setUser(null);
      setError(apiErrorMessage(err));
    }
  }

  function logout() {
    clearStoredToken();
    setUser(null);
  }

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      isAuthenticated: Boolean(user && getStoredToken()),
      isLoading,
      error,
      login,
      register,
      logout,
      refreshUser,
      clearError: () => setError(null)
    }),
    [user, isLoading, error]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
