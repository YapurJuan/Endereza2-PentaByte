import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authCrearActividadGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // 1. Extraemos el rol necesario de la configuración de la ruta (app.routes.ts)
  const rolEsperado = route.data['rol'];

  // 2. Verificamos primero si el usuario está logueado
  if (!authService.estaLogueado()) {
    // Si no hay token, lo mandamos a loguearse
    router.navigate(['/login']);
    return false;
  }

  // 3. Si la ruta exige un rol (como ROL_ADMIN) y el usuario NO lo tiene
  const rolUsuario = authService.obtenerRol();
  if (rolEsperado && rolUsuario !== rolEsperado) {
    // Si es un cliente queriendo entrar a zona admin, lo mandamos al home
    router.navigate(['/home']);
    return false;
  }

  // Si está logueado y tiene el rol correcto (o la ruta no pide rol), lo dejamos pasar
  return true;
};