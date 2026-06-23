import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode';

export interface LoginRequest {
  dni: string;
  password: string;
}

export interface AuthResponse {
  token: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) { }

  login(credenciales: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credenciales).pipe(
      tap((respuesta) => {
        localStorage.setItem('token_endereza2', respuesta.token);
      })
    );
  }

  getRolesUsuario(): string[] {
    const token = this.obtenerToken(); 
    if (token) {
      try {
        const decodedToken: any = jwtDecode(token);
        return decodedToken.roles || (decodedToken.rol ? [decodedToken.rol] : []);
      } catch (error) {
        console.error('Error al decodificar', error);
        return [];
      }
    }
    return [];
  }

  tieneRol(rolBuscado: string): boolean {
    const roles = this.getRolesUsuario();
    return roles.includes(rolBuscado);
  }


  obtenerDniUsuarioLogueado(): string | null {
    const token = this.obtenerToken();
    
    if (token) {
      try {
        const decodedToken: any = jwtDecode(token);
        return decodedToken.sub || null; // 'sub' suele guardar el usuario/DNI en Spring Security
      } catch (error) {
        console.error('Error al extraer el DNI del token:', error);
        return null;
      }
    }
    return null;
  }

  estaLogueado(): boolean {
    return this.obtenerToken() !== null;
  }

  logout(): void {
    localStorage.removeItem('token_endereza2');
  }

  obtenerToken(): string | null {
    return localStorage.getItem('token_endereza2');
  }

  obtenerRol(): string | null {
    const roles = this.getRolesUsuario();
    // Si tienes un array de roles, devolvemos el primero, o null si está vacío
    return roles.length > 0 ? roles[0] : null; 
  }
}