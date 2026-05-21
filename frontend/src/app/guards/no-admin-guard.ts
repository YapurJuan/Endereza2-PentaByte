import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service'; // ¡Asegúrate de que la ruta coincida!

export const noAdminGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Verificamos si el usuario actual tiene el rol de Administrador
  if (authService.tieneRol('ROL_ADMIN')) {
    // Si es admin, le bloqueamos el paso y lo redirigimos a su panel
    router.navigate(['/panel-admin']);
    return false;
  }

  // Si no es admin (es un visitante, un cliente o un secretario), lo dejamos pasar a la Home
  return true;
};