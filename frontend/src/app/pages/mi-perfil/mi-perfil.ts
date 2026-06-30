import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common'; 
import { ToastrService } from 'ngx-toastr';
import { Router, RouterLink } from '@angular/router';
import { ClienteService } from '../../services/Cliente.service';
import { PersonaService } from '../../services/persona.service';
import { AuthService } from '../../services/auth.service';
import { jwtDecode } from 'jwt-decode';
import { ModificarPassword } from '../../components/modificar-password/modificar-password';
import { BajaLogicaComponent } from '../baja-cliente/baja-cliente'; 

@Component({
  selector: 'app-mi-perfil',
  standalone: true,
  imports: [CommonModule, RouterLink, ModificarPassword, BajaLogicaComponent], 
  templateUrl: './mi-perfil.html',
})
export class MiPerfil implements OnInit {

  perfil: any = {
    id: 0,
    fechaNacimiento: '',
    obraSocial: '',
    historialClinico: '',
    persona: { id: 0, nombre: '', apellido: '', dni: '', email: '', telefono: '' }
  };

  esCliente: boolean = false;
  usuarioLogueadoDni!: string; 
  
  
  mostrarModalBaja: boolean = false; 

  constructor(
    private authService: AuthService,
    private clienteService: ClienteService,
    private personaService: PersonaService,
    private toastr: ToastrService,
    private router: Router
  ) {}

  ngOnInit() {
    this.obtenerPerfilSesion();
  }

  abrirModalBaja() {
    this.mostrarModalBaja = true;
  }

  cerrarModalBaja() {
    this.mostrarModalBaja = false;
  }

  obtenerPerfilSesion() {
    // ... tu código existente se mantiene intacto ...
    if (!this.authService.estaLogueado()) {
      this.router.navigate(['/login']);
      return;
    }

    try {
      this.esCliente = this.authService.tieneRol('ROL_CLIENTE');
      
      const token = this.authService.obtenerToken();
      if (token) {
        const decodedToken: any = jwtDecode(token);
        this.usuarioLogueadoDni = decodedToken.sub; 
      }

      if (this.usuarioLogueadoDni) {
        this.cargarDatosVista();
      } else {
        this.toastr.error('No se pudo identificar el DNI en la sesión.', 'Error');
      }

    } catch (error) {
      console.error('Error de sesión:', error);
      this.router.navigate(['/login']);
    }
  }

  cargarDatosVista() {
    // ... tu código existente se mantiene intacto ...
    if (this.esCliente) {
      this.clienteService.obtenerPorDni(this.usuarioLogueadoDni).subscribe({
        next: (data) => this.perfil = data,
        error: () => this.toastr.error('No se pudo traer tu ficha médica.', 'Error de Red')
      });
    } else {
      this.personaService.obtenerPorDni(this.usuarioLogueadoDni).subscribe({
        next: (data) => {
          this.perfil.persona = data;
        },
        error: () => this.toastr.error('No se pudieron obtener tus datos personales.', 'Error de Red')
      });
    }
  }
}