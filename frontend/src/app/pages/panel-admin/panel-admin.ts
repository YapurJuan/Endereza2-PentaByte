import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service'; // Verificá que la ruta sea la correcta
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-panel-admin',
  standalone: true,
  imports: [CommonModule, RouterModule], // Necesario para los routerLink del menú lateral
  templateUrl: './panel-admin.html',
  styleUrl: './panel-admin.css' // O .scss, según como lo tengas
})
export class PanelAdmin { // O PanelAdminComponent, dejale el nombre que ya tenías

  // Inyectamos nuestro servicio de autenticación y el enrutador de Angular
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  // ¡Acá está la función que Angular estaba buscando!
  cerrarSesion() {
    // 1. Llamamos a tu método útil que borra el 'token_endereza2' del localStorage
    this.authService.logout();
    
    // 2. Redirigimos al usuario de vuelta a la pantalla de login
    this.router.navigate(['/login']); // Asegurate de que '/login' sea la ruta correcta en tu app-routing
  }
}