import { Routes } from '@angular/router';
import { RegistroClienteComponent } from './pages/registro-cliente/registro-cliente';
import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { loginGuard } from './guards/login-guard';
import { PanelAdmin } from './pages/panel-admin/panel-admin';
import { adminGuard } from './guards/admin-guard';
import { noAdminGuard } from './guards/no-admin-guard';
import { AdministrarActividad } from './components/administrar-actividad/administrar-actividad';
import { OpcionesReservas } from './pages/opciones-reservas/opciones-reservas';
import { RealizarSuscripcion } from './pages/realizar-suscripcion/realizar-suscripcion';
import { ReservaClienteComponent } from './pages/reserva-cliente/reserva-cliente';
import { DetalleReservaComponent } from './pages/detalle-reserva/detalle-reserva';
import { CrearActividad } from './pages/crear-actividad/crear-actividad';
import { authCrearActividadGuard } from './guards/auth-crear-actividad.guard';
import { RegistrarPagosReservas } from './pages/registrar-pagos-reservas/registrar-pagos-reservas';
import { Component } from '@angular/core';
import { TurnoFormComponent } from './components/turno-form/turno-form';
import { AdministrarTurnos } from './components/administrar-turnos/administrar-turnos';

export const routes: Routes = [
  { path: 'home', component: HomeComponent, canActivate: [noAdminGuard] },
  { path: 'registro', component: RegistroClienteComponent },
  { path: 'login', component: LoginComponent, canActivate: [loginGuard] },
  {path:'opciones-reservas',component:OpcionesReservas},
  {path:'realizar-suscripcion',component:RealizarSuscripcion},
  {path:'reserva-cliente',component:ReservaClienteComponent},
  {path:'registrar-pagos-reservas',component:RegistrarPagosReservas},
  {
    path: 'panel-admin',
    component: PanelAdmin,
    canActivate: [adminGuard],
    children: [
      // Al entrar a /panel-admin, redirigimos automáticamente a la sub-ruta por defecto (ej: crear-actividad)
      //{ path: '', redirectTo: 'crear-actividad', pathMatch: 'full' },
      
      // Declaramos las rutas hijas que coinciden con los routerLink de tu HTML
      { path: 'reservar', component: ReservaClienteComponent },
      { path:'administrar-turnos',component:AdministrarTurnos},
      { path: 'detalle-reserva/:id', component: DetalleReservaComponent }, 
      { path: 'crear-actividad', component: CrearActividad }, // <-- Reemplazá por tu CrearActividadComponent
      { path: 'turnos/crear', component: TurnoFormComponent },          // Creación pura
      { path: 'turnos/editar/:id', component: TurnoFormComponent },      // Edición pasándole el ID
      { path: 'administrar-actividad', component: AdministrarActividad }, // <-- Reemplazá por tu AdministrarActividadComponent
      { path: 'registrar-secretario', component: HomeComponent },  // <-- Reemplazá por tu RegistrarSecretarioComponent
      { path: 'registrar-encargado', component: HomeComponent },   // <-- Reemplazá por tu RegistrarEncargadoComponent
      { path: 'estadisticas', component: HomeComponent }      // <-- Reemplazá por tu VerEstadisticasComponent
    ]
  },

  { path: '', redirectTo: '/home', pathMatch: 'full' }, 
  { path: '**', redirectTo: '/home' }
];


