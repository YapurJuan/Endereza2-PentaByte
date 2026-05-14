import { Component } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActividadService } from '../../services/actividad.service'; // Asegurate de que la ruta coincida
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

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
    private actividadService: ActividadService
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
      this.mensajeError = null;
      const nuevaActividad = this.actividadForm.value;

      // Llamamos al service y nos "suscribimos" a la respuesta del backend
      this.actividadService.crearActividad(nuevaActividad).subscribe({
        next: (response) => {
          alert('¡Actividad creada con éxito!');
          this.actividadForm.reset(); // Limpia el formulario
        },
        error: (err) => {
          console.error(err);
          this.mensajeError = err.error?.message || 'Hubo un problema al conectar con el servidor.';
        }
      });
    } else {
      this.mensajeError = 'Por favor, completá todos los campos requeridos correctamente.';
    }
  }
}
