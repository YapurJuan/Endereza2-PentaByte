import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { PersonaService } from '../../services/persona.service';
import { RecuperarPasswordRequest } from '../../models/passwordRequest.model';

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

  dniUsuario: string = '';

  // Contrato explícito alineado a tu RecuperarPasswordDTO
  datosRecuperacion: RecuperarPasswordRequest = {
    passwordNueva: ''
  };
  
  repetirPasswordNueva: string = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private personaService: PersonaService,
    private toastr: ToastrService
  ) {}

  ngOnInit() {
    // Capturamos el DNI desde el parámetro de la URL asignada en las rutas
    this.dniUsuario = this.route.snapshot.paramMap.get('dni') || '';
    
    if (!this.dniUsuario) {
      this.toastr.error('No se especificó un DNI válido para restablecer la clave.', 'Error');
      this.volver();
    }
  }

  volver() {
    // Redireccioná a donde consideren más cómodo (ej. al login o panel de administración)
    this.router.navigate(['/login']);
  }

  onSubmit(formulario: NgForm) {
    if (formulario.invalid) {
      this.toastr.warning('Por favor, completa los campos correctamente.', 'Formulario Incompleto');
      return;
    }

    // Validación estricta antes de ir al servidor
    if (this.datosRecuperacion.passwordNueva !== this.repetirPasswordNueva) {
      this.toastr.error('Las contraseñas ingresadas no coinciden.', 'Error de Coincidencia');
      return;
    }

    // Llamamos a tu servicio mapeado con el DTO nuevo
    this.personaService.recuperarPassword(this.dniUsuario, this.datosRecuperacion).subscribe({
      next: () => {
        this.toastr.success('La contraseña ha sido restablecida con éxito.', '¡Blanqueo Exitoso!');
        this.volver();
      },
      error: (err) => {
        console.error(err);
        // Atrapa el Map.of("error", e.getMessage()) enviado desde el catch de Spring
        const mensajeBackend = err.error?.error || 'Ocurrió un error al intentar restablecer la contraseña.';
        this.toastr.error(mensajeBackend, 'Error al recuperar');
      }
    });
  }
}