import type { AuthRequest, AuthResponse, RegisterRequest } from '../models/types';

const BASE_URL = '/api/auth';

export const AuthService = {
  async login(credentials: AuthRequest): Promise<AuthResponse> {
    const res = await fetch(`${BASE_URL}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(credentials),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Error de autenticación' }));
      throw new Error(err.message || 'Credenciales inválidas');
    }
    return res.json();
  },

  async register(data: RegisterRequest): Promise<string> {
    const res = await fetch(`${BASE_URL}/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Error al registrar' }));
      throw new Error(err.message || 'Error al registrar usuario');
    }
    return res.text();
  },

  saveToken(token: string, username: string): void {
    localStorage.setItem('jwt_token', token);
    localStorage.setItem('username', username);
  },

  getToken(): string | null {
    return localStorage.getItem('jwt_token');
  },

  getUsername(): string | null {
    return localStorage.getItem('username');
  },

  isAuthenticated(): boolean {
    return !!localStorage.getItem('jwt_token');
  },

  logout(): void {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('username');
  },
};
