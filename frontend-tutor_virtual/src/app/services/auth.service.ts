import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface UsuarioAutenticado {
  id?: number;
  email: string;
  nombre_usuario?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/api/usuarios';

  constructor(private http: HttpClient) {}

  login(data: { email: string; contraseña: string }): Observable<any> {
    return this.http.post(`${this.apiUrl}/login`, data);
  }
register(data: any): Observable<any> {
  return this.http.post(`${this.apiUrl}/register`, data);
}

  forgotPassword(email: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/forgot-password`, { email });
  }

  resetPassword(data: { token: string; nuevaContraseña: string; confirmarContraseña: string }): Observable<any> {
    return this.http.post(`${this.apiUrl}/reset-password`, data);
  }

  saveToken(token: string) {
    localStorage.setItem('token', token);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  // ✅ NUEVO: guardar/leer datos del usuario logueado (para Mi Perfil)
  saveUser(user: UsuarioAutenticado) {
    localStorage.setItem('usuario', JSON.stringify(user));
  }

  getUser(): UsuarioAutenticado | null {
    const data = localStorage.getItem('usuario');
    return data ? JSON.parse(data) : null;
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}