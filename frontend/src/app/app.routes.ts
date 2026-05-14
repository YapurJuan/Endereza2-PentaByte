import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home';
import { ReservaClienteComponent } from './pages/reserva-cliente/reserva-cliente';

export const routes: Routes = [
  // 1. Tus rutas específicas primero
  { path: 'home', component: HomeComponent },
  { path: 'reservar', component: ReservaClienteComponent }, 
  
  // 2. Las redirecciones y comodines 
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '/home' } // Por si escriben cualquier cosa en la URL
];