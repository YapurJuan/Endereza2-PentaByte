import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service'; // Ajustá la ruta si es necesario

export const guestGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Si el usuario YA ESTÁ logueado...
  if (authService.estaLogueado()) {
    // Lo pateamos de vuelta al Home
    router.navigate(['/home']);
    return false; // Le cerramos la puerta del login
  }

  // Si no está logueado, lo dejamos pasar al formulario
  return true; 
};