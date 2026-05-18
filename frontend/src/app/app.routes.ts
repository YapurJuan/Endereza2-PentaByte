import { Routes } from '@angular/router';
import { RegistroClienteComponent } from './pages/registro-cliente/registro-cliente';
import { HomeComponent } from './pages/home/home';
import { CrearActividad } from './pages/crear-actividad/crear-actividad';
import { ReservaClienteComponent } from './pages/reserva-cliente/reserva-cliente';
import { DetalleReservaComponent} from './pages/detalle-reserva/detalle-reserva';
import { LoginComponent } from './pages/login/login';
import { loginGuard } from './guards/login-guard';
import { authCrearActividadGuard } from './guards/auth-crear-actividad.guard';

export const routes: Routes = [
  // 1. Tus rutas específicas primero
  { path: 'home', component: HomeComponent },
  { path: 'reservar', component: ReservaClienteComponent },
  { path: 'detalle-reserva/:id', component: DetalleReservaComponent }, 
  { 
    path: 'crear-actividad', 
    component: CrearActividad, 
    canActivate: [authCrearActividadGuard],        // <--- Activamos el guard
    data: { rol: 'ROL_ADMIN' }       // <--- Definimos que solo el admin entra
  },
  { path: 'registro', component: RegistroClienteComponent },
  { path: 'login', component: LoginComponent, canActivate: [loginGuard] },
  // 2. Las redirecciones y comodines 
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '/home' } // Por si escriben cualquier cosa en la URL
];
