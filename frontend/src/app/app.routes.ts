import { Routes } from '@angular/router';
import { RegistroClienteComponent } from './components/registro-cliente/registro-cliente';
// import { LoginComponent } from './components/login/login'; // Ejemplo futuro

export const routes: Routes = [
  { path: 'registro', component: RegistroClienteComponent },
  { path: '', redirectTo: '/registro', pathMatch: 'full' }, // Si entrás a la raíz, te manda al registro
];