export interface Cancion {
  titulo: string;
  artista: string;
  album: string;
  anno: string;
  genero: string;
}

export interface Lista {
  nombre: string;
  descripcion: string;
  canciones: Cancion[];
}

export interface AuthRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  username: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
}

export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
}
