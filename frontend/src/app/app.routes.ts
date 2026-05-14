import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home';
import { CrearActividad } from './pages/crear-actividad/crear-actividad';
export const routes: Routes = [
    { path: 'home', component: HomeComponent },
    { path: 'crear-actividad', component: CrearActividad },
    { path: '', redirectTo: '/home', pathMatch: 'full' }
];
    