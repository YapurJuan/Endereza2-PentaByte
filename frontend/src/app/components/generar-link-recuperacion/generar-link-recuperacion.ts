import { Component, Output, EventEmitter } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ToastrService } from 'ngx-toastr';
import { PersonaService } from '../../services/persona.service';

@Component({
  selector: 'app-solicitar-recuperacion',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './generar-link-recuperacion.html'
})
export class SolicitarRecuperacion {

  @Output() alCancelar = new EventEmitter<void>();
  @Output() alEnviarExitoso = new EventEmitter<void>();

  emailInput: string = '';

  constructor(
    private personaService: PersonaService,
    private toastr: ToastrService
  ) {}

  onSubmit(formulario: NgForm) {
    if (formulario.invalid) return;

    this.personaService.solicitarRecuperacion(this.emailInput).subscribe({
      next: (res) => {
        const mensajeExito = res.mensaje || 'Si el correo existe, se ha enviado el enlace de recuperación.';
        this.toastr.success(mensajeExito, 'Correo Despachado');
        this.alEnviarExitoso.emit(); // Le avisa al login que cierre la vista
      },
      error: (err) => {
        console.error(err);
        const mensajeError = err.error?.error || 'No se pudo procesar la solicitud.';
        this.toastr.error(mensajeError, 'Error');
      }
    });
  }

  cancelar() {
    this.alCancelar.emit(); // Le avisa al login que el usuario tocó "Volver"
  }
}