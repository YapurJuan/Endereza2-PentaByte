import { Component, OnInit, Output, EventEmitter } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { PersonaService } from '../../services/persona.service';
import { AuthService } from '../../services/auth.service';
import { PasswordRequest } from '../../models/passwordRequest.model';
import { jwtDecode } from 'jwt-decode';

@Component({
  selector: 'app-modificar-password',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './modificar-password.html',
  styleUrl: './modificar-password.css'
})
export class ModificarPassword implements OnInit {

  // Control de visibilidad del modal hacia el componente padre si fuera necesario
  @Output() alCerrar = new EventEmitter<void>();
  
  mostrarContrasenaActual: boolean = false;
  mostrarContrasenaNueva: boolean = false;
  mostrarConfirmacion: boolean = false;


  mostrarModal: boolean = false;
  usuarioLogueadoDni: string = '';

  // Objeto estructurado alineado a tu DTO de Spring Boot
  datosPassword: PasswordRequest = {
    passwordActual: '',
    passwordNueva: ''
  };
  
  repetirPasswordNueva: string = '';

  constructor(
    private authService: AuthService,
    private personaService: PersonaService,
    private toastr: ToastrService
  ) {}

  ngOnInit() {
    this.obtenerDniSesion();
  }

  obtenerDniSesion() {
    try {
      const token = this.authService.obtenerToken(); // O obtenerToken() según tu AuthService
      if (token) {
        const decodedToken: any = jwtDecode(token);
        this.usuarioLogueadoDni = decodedToken.sub;
      }
    } catch (error) {
      console.error('Error al recuperar sesión para cambio de clave:', error);
    }
  }

  abrir() {
    this.mostrarModal = true;
    // Reseteamos el formulario al abrir
    this.datosPassword = { passwordActual: '', passwordNueva: '' };
    this.repetirPasswordNueva = '';
  }

  cerrar() {
    this.mostrarModal = false;
    this.alCerrar.emit();
  }

  onSubmit(formulario: NgForm) {
    if (formulario.invalid) {
      this.toastr.warning('Por favor, completa todos los campos requeridos.', 'Formulario Incompleto');
      return;
    }

    // ✨ Validación fundamental en el Front antes de viajar al Backend
    if (this.datosPassword.passwordNueva !== this.repetirPasswordNueva) {
      this.toastr.error('La nueva contraseña y su repetición no coinciden.', 'Error de Coincidencia');
      return;
    }

    if (!this.usuarioLogueadoDni) {
      this.toastr.error('No se pudo identificar tu sesión de usuario.', 'Error');
      return;
    }

    // Invocamos el servicio apuntando a Spring Boot
    this.personaService.modificarPassword(this.usuarioLogueadoDni, this.datosPassword).subscribe({
      next: () => {
        this.toastr.success('Tu contraseña ha sido actualizada con éxito.', '¡Cambio Exitoso!');
        this.cerrar();
      },
      error: (err) => {
        console.error(err);
        // Captura el RuntimeException que tira tu backend ("La contraseña actual ingresada es incorrecta")
        const mensajeBackend = err.error?.error || 'La contraseña actual ingresada es incorrecta.';
        this.toastr.error(mensajeBackend, 'Error al cambiar contraseña');
      }
    });
  }
}
