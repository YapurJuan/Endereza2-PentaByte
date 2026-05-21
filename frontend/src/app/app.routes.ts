import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home';
import { RegistroClienteComponent } from './pages/registro-cliente/registro-cliente';
import { LoginComponent } from './pages/login/login';
import { PanelAdmin } from './pages/panel-admin/panel-admin';
import { AdministrarActividad } from './components/administrar-actividad/administrar-actividad';
import { OpcionesReservas } from './pages/opciones-reservas/opciones-reservas';
import { RealizarSuscripcion } from './pages/realizar-suscripcion/realizar-suscripcion';
import { ReservaClienteComponent } from './pages/reserva-cliente/reserva-cliente';
import { HistorialReservasComponent } from './pages/historial-reservas/historial-reservas';
import { CrearActividad } from './pages/crear-actividad/crear-actividad';
import { authCrearActividadGuard } from './guards/auth-crear-actividad.guard';
import { RegistrarPagosReservas } from './pages/registrar-pagos-reservas/registrar-pagos-reservas';
import { Component } from '@angular/core';
import { TurnoFormComponent } from './components/turno-form/turno-form';
import { AdministrarTurnos } from './components/administrar-turnos/administrar-turnos';
import { TurnoFormComponent } from './components/turno-form/turno-form';
import { Component } from '@angular/core';

// Guards integrados de tu rama de pruebas
import { loginGuard } from './guards/login-guard';
import { authGuard } from './guards/auth-guard';
import { adminGuard } from './guards/admin-guard';
import { authCrearActividadGuard } from './guards/auth-crear-actividad.guard';
import { noAdminGuard } from './guards/no-admin-guard'; // Lo conservamos por si lo necesitas

export const routes: Routes = [
  // 1. Rutas de navegación general
  { path: 'home', component: HomeComponent },
  { path: 'registro', component: RegistroClienteComponent, canActivate: [loginGuard] },
  { path: 'login', component: LoginComponent, canActivate: [loginGuard] },

  // 2. Rutas del Cliente (Protegidas con authGuard)
  { path: 'opciones-reservas', component: OpcionesReservas, canActivate: [authGuard] },
  { path: 'realizar-suscripcion', component: RealizarSuscripcion, canActivate: [authGuard] },
  { path: 'reservar', component: ReservaClienteComponent, canActivate: [authGuard] },
  { path: 'historial-reservas', component: HistorialReservasComponent, canActivate: [authGuard] },

  // 3. Panel de Administrador (Protegido con adminGuard)
  {
    path: 'panel-admin',
    component: PanelAdmin,
    canActivate: [adminGuard],
    children: [
      // Al entrar a /panel-admin, redirigimos automáticamente a la sub-ruta por defecto
      { path: '', redirectTo: 'crear-actividad', pathMatch: 'full' },
      
      // Conservamos las rutas hijas avanzadas que venían de HEAD (main)
      { path: 'administrar-turnos', component: AdministrarTurnos },
      { path: 'crear-actividad', component: CrearActividad }, 
      { path: 'turnos/crear', component: TurnoFormComponent },          
      { path: 'turnos/editar/:id', component: TurnoFormComponent },      
      { path: 'administrar-actividad', component: AdministrarActividad }, 
      { path: 'registrar-secretario', component: HomeComponent },  
      { path: 'registrar-encargado', component: HomeComponent },   
      { path: 'estadisticas', component: HomeComponent }      
    ]
  },
  
  // 4. Redirecciones y comodines (SIEMPRE AL FINAL)
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '/home' } 
];