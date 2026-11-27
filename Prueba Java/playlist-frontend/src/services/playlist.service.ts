import type { Lista } from '../models/types';
import { AuthService } from './auth.service';

const BASE_URL = '/lists';

function getAuthHeaders(): HeadersInit {
  const token = AuthService.getToken();
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function handleResponse<T>(res: Response): Promise<T> {
  if (res.status === 401) {
    AuthService.logout();
    window.location.hash = '#/login';
    throw new Error('Sesión expirada. Por favor inicia sesión nuevamente.');
  }
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: `Error ${res.status}` }));
    throw new Error(err.message || `Error ${res.status}`);
  }
  if (res.status === 204) return undefined as T;
  return res.json();
}

export const PlaylistService = {
  async getAll(): Promise<Lista[]> {
    const res = await fetch(BASE_URL, { headers: getAuthHeaders() });
    return handleResponse<Lista[]>(res);
  },

  async getByName(nombre: string): Promise<Lista> {
    const res = await fetch(`${BASE_URL}/${encodeURIComponent(nombre)}`, {
      headers: getAuthHeaders(),
    });
    return handleResponse<Lista>(res);
  },

  async create(lista: Lista): Promise<Lista> {
    const res = await fetch(BASE_URL, {
      method: 'POST',
      headers: getAuthHeaders(),
      body: JSON.stringify(lista),
    });
    return handleResponse<Lista>(res);
  },

  async delete(nombre: string): Promise<void> {
    const res = await fetch(`${BASE_URL}/${encodeURIComponent(nombre)}`, {
      method: 'DELETE',
      headers: getAuthHeaders(),
    });
    return handleResponse<void>(res);
  },
};
