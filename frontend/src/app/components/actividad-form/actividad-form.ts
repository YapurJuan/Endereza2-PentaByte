import { Component } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActividadService } from '../../services/actividad.service'; // Asegurate de que la ruta coincida
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';
import { Router } from '@angular/router';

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
    private toastr: ToastrService,
    private router: Router
  ) {
    // 3. Definimos los campos y sus validaciones (igual a las restricciones de tu Entity en Java)
    this.actividadForm = this.fb.group({
      nombre: ['', [Validators.required, Validators.minLength(3)]],
      descripcion: ['', [Validators.required, Validators.minLength(3)]],
      costo: [0, [Validators.required, Validators.min(0)]],
      costoSuscripcion: [0, [Validators.required, Validators.min(0)]]
    });
  }

  // Getters para acceder fácilmente a los controles desde el HTML
  get nombreCtrl() { return this.actividadForm.get('nombre'); }
  get descripcionCtrl() { return this.actividadForm.get('descripcion'); }
  get costoCtrl() { return this.actividadForm.get('costo'); }
  get costoSuscripcionCtrl() { return this.actividadForm.get('costoSuscripcion'); }

  onSubmit() {
    if (this.actividadForm.valid) {
      const nuevaActividad = this.actividadForm.value;

      // Llamamos al service y nos "suscribimos" a la respuesta del backend
      this.actividadService.crearActividad(nuevaActividad).subscribe({
        next: (response) => {
          this.toastr.success('¡Actividad guardada con éxito!', 'Creación Exitosa');
          this.actividadForm.reset(); // Limpia el formulario
          
          // Esperamos 1.5 segundos para que el usuario vea el mensaje antes de redirigir
          setTimeout(() => {
            this.router.navigate(['/panel-admin']);
          }, 1500);
        },
        error: (err) => {
          const msg = err.error?.message || 'Error al guardar';
          this.toastr.error(msg, 'Error');
        }
      });
    } else {
      this.toastr.warning('Revisá los campos marcados en rojo antes de continuar.', 'Formulario Incompleto');
      
      Object.values(this.actividadForm.controls).forEach(control => {
        control.markAsTouched();
      });
      
      return; 
    }
  }

  cancelarYVolver() {
    this.actividadForm.reset();
    this.router.navigate(['/panel-admin']);
  }
}
