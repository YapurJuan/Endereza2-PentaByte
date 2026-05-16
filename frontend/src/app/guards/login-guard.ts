import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const loginGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const roles = authService.getRolesUsuario();

  console.log('-> [LOGIN GUARD] Alguien intenta entrar al login. Roles actuales:', roles);

  if (roles.length > 0) {
    if (authService.tieneRol('ROL_ADMINISTRADOR')) {
      console.log('-> [LOGIN GUARD] Es Admin. Lo obligo a ir a /panel-admin');
      router.navigate(['/panel-admin']);
    } else {
      console.log('-> [LOGIN GUARD] No es Admin. Va al home');
      router.navigate(['/home']);
    }
    return false;
  }
  return true;
};