import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router'; // Importamos el Router
import { AuthService } from '../../services/auth.service'; // Importamos TU servicio

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterModule], 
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
   */
  get logged(): boolean {
    return this.authService.estaLogueado();
  }

  get esAdmin(): boolean{
    return this.authService.obtenerRol() === 'ROL_ADMIN';
  }

  toggleDropdown(){
    this.isDropdownOpen = !this.isDropdownOpen;
  }

  cerrarSesion(){
    // 1. Borramos el token del localStorage
    this.authService.logout();
    
    // 2. Cerramos el menú visual
    this.isDropdownOpen = false;

    // 3. Mandamos al paciente al login
    console.log('Sesión cerrada, token eliminado.');
    this.router.navigate(['/login']);
  }
}