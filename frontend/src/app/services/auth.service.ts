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
    const token = this.obtenerToken();
    return token !== null && !this.tokenExpirado();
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
  /**
   * EXTRAE EL DNI DEL PAYLOAD DEL JWT (Mapeado a 'sub')
   */
  obtenerDni(): string | null {
    const token = this.obtenerToken();
    if (!token) return null;

    try {
      // Decodificamos el token usando jwtDecode
      const decodedToken: any = jwtDecode(token);
      
      // Ya confirmamos en el log que el DNI viaja en 'sub' (ej: "34555212")
      const dni = decodedToken.sub;
      
      // Lo convertimos a número antes de enviarlo
      return dni || null;
    } catch (error) {
      console.error('Error al extraer el DNI del token:', error);
      return null;
    }
  }
  tokenExpirado(): boolean {
    const token = this.obtenerToken();
    if (!token) return true; // Si no hay token, cuenta como expirado

    try {
      const decodedToken: any = jwtDecode(token);
      // Date.now() da milisegundos, el token viene en segundos. Hay que dividir por 1000.
      const tiempoActual = Math.floor(Date.now() / 1000); 
      
      return decodedToken.exp < tiempoActual;
    } catch (error) {
      return true; // Ante la duda o si el token está corrupto, lo damos por expirado
    }
  }

}