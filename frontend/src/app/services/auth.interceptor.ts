import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { catchError, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const toastr = inject(ToastrService); // 👈 1. Inyectamos el servicio de Toasts
  const token = authService.obtenerToken();

  // Si tenemos un token, clonamos la petición y le agregamos el header
  if (token) {
    const cloned = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    
    return next(cloned).pipe(
      catchError((error: HttpErrorResponse) => {
        // Agregamos el 403 por si Spring Security lo rebota por ese lado
        if (error.status === 401 || error.status === 403) {
          
          // Limpiamos y al login
          authService.logout();
          
          // 👈 2. Disparamos la alerta flotante para que el paciente entienda qué pasó
          toastr.warning('Tu sesión ha expirado por inactividad. Por favor, volvé a ingresar.', 'Sesión cerrada');
          
          router.navigate(['/login']);
        }
        return throwError(() => error);
      })
    );
  }

  // Si no hay token (ej: en el login), la petición sigue tal cual
  return next(req);
};