import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

// 1. Las Interfaces (Nuestros DTOs del lado de Angular)
export interface LoginRequest {
  dni: string;
  contrasenia: string;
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
   * MÉTODO ÚTIL 1: Verifica si el usuario tiene un token guardado
   */
  estaLogueado(): boolean {
    return localStorage.getItem('token_endereza2') !== null;
  }

  /**
   * MÉTODO ÚTIL 2: Borra el token para cerrar la sesión
   */
  logout(): void {
    localStorage.removeItem('token_endereza2');
  }
}