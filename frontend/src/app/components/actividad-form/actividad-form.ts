import { Component } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActividadService } from '../../services/actividad.service'; // Asegurate de que la ruta coincida
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-actividad-form', //usar este formulario en otra página, vas a escribir <app-actividad-form></app-actividad-form>
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './actividad-form.html',
  styleUrl: './actividad-form.css',
})
export class ActividadForm {
  // 1. Declaramos el grupo del formulario
  actividadForm: FormGroup;
  mensajeError: string | null = null;

  // 2. Inyectamos FormBuilder y tu ActividadService 
  constructor(
    private fb: FormBuilder,
    private actividadService: ActividadService,
    private toastr: ToastrService
  ) {
    // 3. Definimos los campos y sus validaciones (igual a las restricciones de tu Entity en Java)
    this.actividadForm = this.fb.group({
      nombre: ['', [Validators.required, Validators.minLength(3)]],
      descripcion: [''],
      costo: [0, [Validators.required, Validators.min(0)]],
      costoSuscripcion: [0, [Validators.required, Validators.min(0)]]
    });
  }

  onSubmit() {
    if (this.actividadForm.valid) {
      const nuevaActividad = this.actividadForm.value;

      // Llamamos al service y nos "suscribimos" a la respuesta del backend
      this.actividadService.crearActividad(nuevaActividad).subscribe({
        next: (response) => {
          this.toastr.success('¡Actividad guardada con éxito!', 'Buenísimo');
          this.actividadForm.reset(); // Limpia el formulario
        },
        error: (err) => {
          const msg = err.error?.message || 'Error al guardar';
          this.toastr.error(msg, 'Error');
        }
      });
    } else {
      this.toastr.warning('Completá bien los campos', 'Atención');
    }
  }
}
