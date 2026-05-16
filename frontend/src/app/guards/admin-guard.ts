import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const adminGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService); // o tu forma de inyectar
  const router = inject(Router);
  
  console.log('-> [ADMIN GUARD] Alguien intenta pisar el Panel Admin');

  if (authService.tieneRol('ROL_ADMINISTRADOR')) {
    console.log('-> [ADMIN GUARD] ¡Acceso PERMITIDO!');
    return true;
  }

  console.log('-> [ADMIN GUARD] ¡Acceso DENEGADO! Pateando al usuario al home...');
  router.navigate(['/home']); // <-- ¡Ojo! Mirá si acá tenés puesto el home
  return false;
};