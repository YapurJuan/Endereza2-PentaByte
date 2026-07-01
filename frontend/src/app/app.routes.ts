import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home';
import { RegistroClienteComponent } from './pages/registro-cliente/registro-cliente';
import { LoginComponent } from './pages/login/login';
import { PanelAdmin } from './pages/panel-admin/panel-admin';
import { AdministrarActividad } from './components/administrar-actividad/administrar-actividad';
import { AdministrarSecretarios } from './components/administrar-secretarios/administrar-secretarios';
import { AdministrarEncargados } from './components/administrar-encargados/administrar-encargados';
import { OpcionesReservas } from './pages/opciones-reservas/opciones-reservas';
import { RealizarSuscripcion } from './pages/realizar-suscripcion/realizar-suscripcion';
import { ReservarPack } from './components/reservar-pack/reserva-pack';
import { ReservaClienteComponent } from './pages/reserva-cliente/reserva-cliente';
import { HistorialReservasComponent } from './pages/historial-reservas/historial-reservas';
import { CrearActividad } from './pages/crear-actividad/crear-actividad';
import { RegistrarPagosReservas } from './pages/registrar-pagos-reservas/registrar-pagos-reservas';
import { RegistroAsistencia} from './pages/registro-asistencia/registro-asistencia';
import { Component } from '@angular/core';
import { RealizarPackReservas } from './pages/realizar-pack-reservas/realizar-pack-reservas';
import { TurnoFormComponent } from './components/turno-form/turno-form';
import { AdministrarTurnos } from './components/administrar-turnos/administrar-turnos';
import { ModificarDatos } from './components/modificar-datos/modificar-datos';
import { MiPerfil } from './pages/mi-perfil/mi-perfil';

import { VerResenasComponent } from './pages/ver-resenas/ver-resenas';

import { RecuperarPassword } from './pages/recuperar-password/recuperar-password';
import {ListarReembolsos} from './pages/listar-reembolsos/listar-reembolsos'
import { Resenas } from './pages/resenas/resenas';
// Guards integrados de tu rama de pruebas
import { loginGuard } from './guards/login-guard';
import { authGuard } from './guards/auth-guard';
import { adminGuard } from './guards/admin-guard';
import { authCrearActividadGuard } from './guards/auth-crear-actividad.guard';
import { noAdminGuard } from './guards/no-admin-guard'; // Lo conservamos por si lo necesitas
import { Estadisticas } from './pages/estadisticas/estadisticas';
import { BajaLogicaComponent } from './pages/baja-cliente/baja-cliente';

export const routes: Routes = [
  // 1. Rutas de navegación general
  { path: 'home', component: HomeComponent, canActivate: [noAdminGuard] },
  { path: 'registro', component: RegistroClienteComponent, canActivate: [loginGuard] },
  { path: 'login', component: LoginComponent, canActivate: [loginGuard] },
  { path: 'recuperar-password', component: RecuperarPassword },
  // 2. Rutas Protegidas de Usuario / Cliente (Cualquier usuario logueado entra acá) ✨
  { path: 'perfil', component: MiPerfil, canActivate: [authGuard] },
  { path: 'perfil/editar', component: ModificarDatos, canActivate: [authGuard] },
  // 2. Rutas del Cliente (Protegidas con authGuard)
  { path: 'opciones-reservas', component: OpcionesReservas, canActivate: [authGuard] },
  { path: 'realizar-suscripcion', component: RealizarSuscripcion, canActivate: [authGuard] },
  { path: 'reservar', component: ReservaClienteComponent, canActivate: [authGuard] },
  { path: 'historial-reservas', component: HistorialReservasComponent, canActivate: [authGuard] },
  { path: 'registrar-pagos', component: RegistrarPagosReservas, canActivate: [authGuard] },
  { path: 'registro-asistencia', component: RegistroAsistencia, canActivate: [authGuard] },
  { path: 'reservar-pack', component: RealizarPackReservas, canActivate: [authGuard] },
  { path:'historial-reseñas',component : Resenas,canActivate:[authGuard]},
  { path: 'baja-logica', component : BajaLogicaComponent, canActivate:[authGuard]},

  // 3. Panel de Administrador (Protegido con adminGuard)
  {
    path: 'panel-admin',
    component: PanelAdmin,
    canActivate: [adminGuard],
    children: [

      // Conservamos las rutas hijas avanzadas que venían de HEAD (main)
      { path: 'administrar-turnos', component: AdministrarTurnos },
      { path: 'crear-actividad', component: CrearActividad },
      { path: 'turnos/crear', component: TurnoFormComponent },
      { path: 'turnos/editar/:id', component: TurnoFormComponent },
      { path: 'administrar-actividad', component: AdministrarActividad },
      { path: 'administrar-secretarios', component: AdministrarSecretarios },
      { path: 'administrar-encargados', component: AdministrarEncargados }, 
      { path: 'estadisticas', component: Estadisticas },
      { path: 'ver-resenas', component: VerResenasComponent},
      { path: 'registrar-asistencia', component: HomeComponent},
      { path: 'estadisticas', component:Estadisticas },
      { path: 'registrar-asistencia', component: HomeComponent},
      { path: 'reembolsos', component: ListarReembolsos},
    ]
  },

  // 4. Redirecciones y comodines (SIEMPRE AL FINAL)
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '/home' }
];
