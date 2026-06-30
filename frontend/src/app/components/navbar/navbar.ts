import { Component, HostListener, ElementRef, ViewChild, OnInit } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { CommonModule } from '@angular/common'; 
import { PersonaService } from '../../services/persona.service';
import { FormsModule } from '@angular/forms';
import { jwtDecode } from 'jwt-decode';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterModule, CommonModule, FormsModule], // Limpiamos SolicitarRecuperacion de acá
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class NavbarComponent implements OnInit {
  isDropdownOpen: boolean = false;
  datosUsuario: any = null;

  // Nuevo estado para el switch de roles
  modoActivo: 'CLIENTE' | 'SECRETARIO' = 'CLIENTE';

  @ViewChild('dropdownMenu') dropdownMenu!: ElementRef;

  constructor(
    private authService: AuthService,
    private personaService: PersonaService,
    public router: Router
  ) {}

  ngOnInit() {
    if (this.logged) {
      this.cargarDatosUsuario();

      // Si el usuario tiene ambos roles, definimos el modo inicial
      if (this.tieneAmbosRoles) {
        this.modoActivo = 'SECRETARIO';
      }
    }
  }

  cargarDatosUsuario() {
    const token = this.authService.obtenerToken();
    if (token) {
      try {
        const decodedToken: any = jwtDecode(token);
        const dni = decodedToken.sub;
        
        if (dni) {
          this.personaService.obtenerPorDni(dni).subscribe({
            next: (data) => {
              this.datosUsuario = data;
            },
            error: (err) => {
              console.error('No se pudieron cargar los datos del usuario en la barra:', err);
            }
          });
        }
      } catch (e) {
        console.error('Error al decodificar token en navbar', e);
      }
    }
  }

  @HostListener('document:click', ['$event'])
  clickAfuera(event: Event) {
    if (this.isDropdownOpen && this.dropdownMenu) {
      if (!this.dropdownMenu.nativeElement.contains(event.target)) {
        this.isDropdownOpen = false;
      }
    }
  }

  get inicialesUsuario(): string {
    if (this.datosUsuario && this.datosUsuario.nombre) {
      const nombre = this.datosUsuario.nombre.trim().charAt(0).toUpperCase();
      const apellido = this.datosUsuario.apellido ? this.datosUsuario.apellido.trim().charAt(0).toUpperCase() : '';
      return `${nombre}${apellido}`;
    }
    return 'U'; 
  }

  get logged(): boolean {
    return this.authService.estaLogueado();
  }

  get esAdmin(): boolean {
    return this.authService.tieneRol('ROL_ADMIN');
  }

  get esSecretario(): boolean {
    return this.authService.tieneRol('ROL_SECRETARIO');
  }

  get esCliente(): boolean {
    return this.authService.tieneRol('ROL_CLIENTE');
  }

  // ------ LÓGICA PARA EL SWITCH ------
  get tieneAmbosRoles(): boolean {
    return this.esCliente && this.esSecretario;
  }

  get mostrarOpcionesSecretario(): boolean {
    if (this.tieneAmbosRoles) return this.modoActivo === 'SECRETARIO';
    return this.esSecretario;
  }

  get mostrarOpcionesCliente(): boolean {
    if (this.tieneAmbosRoles) return this.modoActivo === 'CLIENTE';
    return this.esCliente;
  }
  // -----------------------------------

  toggleDropdown(){
    this.isDropdownOpen = !this.isDropdownOpen;
  }

  cerrarSesion(){
    this.authService.logout();
    this.isDropdownOpen = false;
    this.datosUsuario = null;
    console.log('Sesión cerrada, token eliminado.');
    this.router.navigate(['/home']);
  }
}