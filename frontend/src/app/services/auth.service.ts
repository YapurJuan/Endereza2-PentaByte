import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { jwtDecode } from 'jwt-decode'; // <-- 1. Importamos el decodificador

// 1. Las Interfaces (Nuestros DTOs del lado de Angular)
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

  // La dirección exacta de tu recepcionista en Spring Boot
  private apiUrl = 'http://localhost:8080/api/auth';

  // Inyectamos el HttpClient para poder hacer peticiones web
  constructor(private http: HttpClient) { }

  /**
   * MÉTODO PRINCIPAL: Enviar credenciales y atrapar el token
   */
  login(credenciales: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credenciales).pipe(
      // La función 'tap' nos permite "espiar" la respuesta que llegó del backend 
      // y hacer algo con ella antes de devolvérsela al componente visual.
      tap((respuesta) => {
        // Guardamos el token en la memoria permanente del navegador
        localStorage.setItem('token_endereza2', respuesta.token);
      })
    );
  }

  /**
   * MÉTODO NUEVO: Decodifica el token para saber qué rol tiene el usuario logueado
   */
  getRolesUsuario(): string[] {
    const token = localStorage.getItem('token_endereza2'); 
    if (token) {
      try {
        const decodedToken: any = jwtDecode(token);
        // Intentar leer de 'roles' o de 'rol' para ser compatibles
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

  /**
   * MÉTODO ÚTIL 1: Verifica si el usuario tiene un token guardado
   */
  estaLogueado(): boolean {
    const token = this.obtenerToken();
    return token !== null && !this.tokenExpirado();
  }

  /**
   * MÉTODO ÚTIL 2: Borra el token para cerrar la sesión
   */
  logout(): void {
    localStorage.removeItem('token_endereza2');
  }

  /**
   * MÉTODO ÚTIL 3: Recupera el token guardado para enviarlo al backend
   */
  obtenerToken(): string | null {
    return localStorage.getItem('token_endereza2');
  }

  /**
   * MÉTODO ÚTIL 4: Extrae el rol del payload del JWT
   */
  obtenerRol(): string | null {
    const token = this.obtenerToken();
    if (!token) return null;

    try {
      // El token es: cabecera.payload.firma. El payload es el índice [1]
      const base64Url = token.split('.')[1];
      const payloadDecodificado = JSON.parse(window.atob(base64Url));
      return payloadDecodificado.rol || null; // Retorna 'ROL_ADMIN', 'ROL_CLIENTE', etc.
    } catch (error) {
      return null;
    }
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