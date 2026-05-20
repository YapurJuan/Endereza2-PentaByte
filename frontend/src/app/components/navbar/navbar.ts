import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { CommonModule } from '@angular/common'; // <-- VITAL para poder usar *ngIf en el HTML

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterModule, CommonModule], // <-- Lo sumamos acá
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class NavbarComponent {
  
  isDropdownOpen: boolean = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  /**
   * Cambiamos la variable fija por una función que le pregunta 
   * a tu servicio si el token existe en el navegador.
   * Verifica si hay un token válido en el navegador
   */
  get logged(): boolean {
    return this.authService.estaLogueado();
  }

  /**
   * NUEVO: Extrae el rol directamente del token decodificado
   * Retorna 'ADMINISTRADOR', 'SECRETARIO', 'CLIENTE', o null
   */
get esAdmin(): boolean {
    return this.authService.tieneRol('ROL_ADMIN');
  }

  get esSecretario(): boolean {
    return this.authService.tieneRol('ROL_SECRETARIO');
  }

  get esCliente(): boolean {
    return this.authService.tieneRol('ROL_CLIENTE');
  }

  toggleDropdown(){
    this.isDropdownOpen = !this.isDropdownOpen;
  }

  cerrarSesion(){
    // 1. Borramos el token del localStorage
    this.authService.logout();
    
    // 2. Cerramos el menú visual
    this.isDropdownOpen = false;

    // 3. Mandamos al usuario al login
    console.log('Sesión cerrada, token eliminado.');
    this.router.navigate(['/login']);
  }
}