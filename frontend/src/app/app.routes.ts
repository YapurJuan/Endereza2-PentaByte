import { Routes } from '@angular/router';
import { RegistroClienteComponent } from './pages/registro-cliente/registro-cliente';
import { HomeComponent } from './pages/home/home';
import { ReservaClienteComponent } from './pages/reserva-cliente/reserva-cliente';
import { HistorialReservasComponent } from './pages/historial-reservas/historial-reservas';
import { LoginComponent } from './pages/login/login';
import { guestGuard } from './guards/login-guard';
import { authGuard } from './guards/auth-guard';

export const routes: Routes = [
  // 1. Rutas de navegación general
  { path: 'home', component: HomeComponent },
  { path: 'registro', component: RegistroClienteComponent, canActivate: [guestGuard] },
  { path: 'login', component: LoginComponent, canActivate: [guestGuard] },

  // 2. Rutas de reservas (Protegidas)
  { path: 'reservar', component: ReservaClienteComponent, canActivate: [authGuard] },
  { path: 'historial-reservas', component: HistorialReservasComponent, canActivate: [authGuard] },



  // 3. Redirecciones y comodines (SIEMPRE AL FINAL)
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '/home' } 
];