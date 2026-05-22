import { Component, HostListener, ElementRef, ViewChild } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { CommonModule } from '@angular/common'; // <-- VITAL para poder usar *ngIf en el HTML

import { FormsModule } from '@angular/forms';
import { jwtDecode } from 'jwt-decode';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterModule, CommonModule, FormsModule ], // <-- Lo sumamos acá
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class NavbarComponent {
  
  isDropdownOpen: boolean = false;

  // Nueva variable para el Modal de Login
  mostrarModalLogin: boolean = false;

  // Esta "cajita" guardará lo que el usuario escriba en vivo
  credenciales = {
    dni: '',
    password: ''
  };
  
  // Para mostrar un cartel rojo si se equivocan
  mensajeError = '';


  // Capturamos la caja del menú desde el HTML
  @ViewChild('dropdownMenu') dropdownMenu!: ElementRef;

  constructor(
    private authService: AuthService,
    public router: Router
  ) {}

  // Creamos el escuchador global de clics
  @HostListener('document:click', ['$event'])
  clickAfuera(event: Event) {
    // Verificamos que el menú esté abierto y que la caja HTML exista
    if (this.isDropdownOpen && this.dropdownMenu) {
      // Si el clic del usuario NO ocurrió adentro de nuestro dropdownMenu, lo cerramos
      if (!this.dropdownMenu.nativeElement.contains(event.target)) {
        this.isDropdownOpen = false;
      }
    }
  }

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
    this.router.navigate(['/home']);
  }

  // Funciones para controlar el Modal
  abrirModalLogin() {
    this.mostrarModalLogin = true;
    this.isDropdownOpen = false; // Cerramos el dropdown por si estaba abierto
  }

  cerrarModalLogin() {
    this.mostrarModalLogin = false;
  }

  iniciarSesion() {
      // Limpiamos el error previo si lo hubiera
      this.mensajeError = '';
  
      // Mandamos al cadete a hablar con Spring Boot
      this.authService.login(this.credenciales).subscribe({
        next: (respuesta) => {
          console.log('1. Token bruto recibido:', respuesta.token);
          
          try {
            // Decodificamos el token acá mismo en caliente
            const tokenDecodificado: any = jwtDecode(respuesta.token);
            console.log('2. Token decodificado en vivo:', tokenDecodificado);

            // ✨ 2. AQUÍ ESTÁ LA CLAVE: Cerramos el modal
            this.mostrarModalLogin = false;
  
            // Sacamos la lista de roles del token recién llegado
            const roles: string[] = tokenDecodificado.roles || [];
            console.log('3. Lista de roles extraída:', roles);
  
            // Hacemos el chequeo directo sobre la variable local
            if (roles.includes('ROL_ADMIN')) {
              console.log('4. ¡COINCIDENCIA DETECTADA! Redirigiendo a /panel-admin');
              this.router.navigate(['/panel-admin'], { replaceUrl: true });        
            } else {
              console.log('4. Usuario normal. Redirigiendo a /home');
              this.router.navigate(['/home'], { replaceUrl: true });
            }
  
          } catch (error) {
            console.error('Error fatal al procesar el token en el login:', error);
            this.router.navigate(['/home']);
          }
        },
        error: (err) => {
          console.error('El Guardia nos rebotó:', err);
          this.mensajeError = 'DNI o contraseña incorrectos. Intentá de nuevo.';
        }
      });
    }
}