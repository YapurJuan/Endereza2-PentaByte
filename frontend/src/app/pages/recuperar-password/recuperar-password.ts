import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { PersonaService } from '../../services/persona.service';
import { RecuperarPasswordRequest } from '../../models/passwordRequest.model'; // Asegurate de apuntar a tu modelo nuevo

@Component({
  selector: 'app-recuperar-password',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './recuperar-password.html',
  styleUrl: './recuperar-password.css'
})
export class RecuperarPassword implements OnInit {

  mostrarContrasenaNueva: boolean = false;
  mostrarConfirmacion: boolean = false;

  tokenUrl: string = '';
  repetirPasswordNueva: string = '';

  // DTO limpio y estructurado que viaja completo al backend
  datosRecuperacion: RecuperarPasswordRequest = {
    token: '',
    passwordNueva: ''
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private personaService: PersonaService,
    private toastr: ToastrService
  ) {}

  ngOnInit() {
    // Escuchamos dinámicamente los parámetros de tipo ?token= de la URL
    this.route.queryParamMap.subscribe(params => {
      this.tokenUrl = params.get('token') || '';
      this.datosRecuperacion.token = this.tokenUrl;
      
      // Si entran directo a la página sin un token asignado, los frena y los saca
      if (!this.tokenUrl) {
        this.toastr.error('Enlace de recuperación inválido o vencido.', 'Error de Acceso');
        this.volver();
      }
    });
  }

  volver() {
    this.router.navigate(['/login']);
  }

  onSubmit(formulario: NgForm) {
    if (formulario.invalid) {
      this.toastr.warning('Por favor, completa los campos correctamente.', 'Formulario Incompleto');
      return;
    }

    if (this.datosRecuperacion.passwordNueva !== this.repetirPasswordNueva) {
      this.toastr.error('Las contraseñas ingresadas no coinciden.', 'Error de Coincidencia');
      return;
    }

    // Le pegamos al backend enviándole directamente el DTO con el token interno
    this.personaService.recuperarPassword(this.datosRecuperacion).subscribe({
      next: () => {
        this.toastr.success('La contraseña ha sido restablecida con éxito.', '¡Recuperación Exitosa!');
        this.volver();
      },
      error: (err) => {
        console.error(err);
        // Captura el Map.of("error", e.getMessage()) que configuramos en el catch del controlador de Java
        const mensajeBackend = err.error?.error || 'Ocurrió un error al intentar restablecer la contraseña.';
        this.toastr.error(mensajeBackend, 'Error al recuperar');
      }
    });
  }
}