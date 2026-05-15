import { Routes } from '@angular/router';
import { RegistroClienteComponent } from './pages/registro-cliente/registro-cliente';
import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { loginGuard } from './guards/login-guard';

export const routes: Routes = [
  // 1. Ruta para el Home de tu compañero
  { path: 'home', component: HomeComponent },
  
  // 2. Ruta para tu formulario de Registro
  { path: 'registro', component: RegistroClienteComponent },
  { path: 'login', component: LoginComponent, canActivate: [loginGuard] },
  
  // 3. Redirección por defecto: Si alguien entra a localhost:4200 sin escribir nada más, lo mandamos al Home
  { path: '', redirectTo: '/home', pathMatch: 'full' }, 

  // 4. (Opcional pero recomendado) Ruta comodín: Si escriben una URL que no existe (ej: localhost:4200/sarasa), los manda al Home
  { path: '**', redirectTo: '/home' },

];