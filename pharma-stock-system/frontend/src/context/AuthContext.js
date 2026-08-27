import React, { createContext, useContext, useState } from 'react';
import api from '../api/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('pharma_user');
    return stored ? JSON.parse(stored) : null;
  });
  const [error, setError] = useState(null);

  const login = async (username, password) => {
    setError(null);
    try {
      const res = await api.post('/auth/login', { username, password });
      const { token, username: uname, role } = res.data;
      localStorage.setItem('pharma_token', token);
      localStorage.setItem('pharma_user', JSON.stringify({ username: uname, role }));
      setUser({ username: uname, role });
      return true;
    } catch (e) {
      setError(e.response?.data?.message || 'Login failed');
      return false;
    }
  };

  const register = async (payload) => {
    setError(null);
    try {
      const res = await api.post('/auth/register', payload);
      const { token, username: uname, role } = res.data;
      localStorage.setItem('pharma_token', token);
      localStorage.setItem('pharma_user', JSON.stringify({ username: uname, role }));
      setUser({ username: uname, role });
      return true;
    } catch (e) {
      setError(e.response?.data?.message || 'Registration failed');
      return false;
    }
  };

  const logout = () => {
    localStorage.removeItem('pharma_token');
    localStorage.removeItem('pharma_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, register, logout, error }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
