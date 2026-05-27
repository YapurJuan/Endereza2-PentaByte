import { Component } from '@angular/core';
import { ActividadService } from '../../services/actividad.service';
import { Observable } from 'rxjs';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-administrar-actividad',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './administrar-actividad.html',
  styleUrl: './administrar-actividad.css',
})
export class AdministrarActividad {
  actividades!: Observable<any[]>;

  // Variables para controlar el Modal de Eliminar
  mostrarModalEliminar = false;
  idAEliminar: number | null = null;

  // Variables para controlar el Modal de Editar
  mostrarModalEditar = false;
  editarForm: FormGroup;
  idAEditar: number | null = null;

  constructor(
    private actividadService : ActividadService,
    private toastr: ToastrService,
    private fb: FormBuilder
  ){
    // Inicializamos el formulario de edición con sus validaciones
    this.editarForm = this.fb.group({
      nombre: ['', [Validators.required, Validators.minLength(3)]],
      descripcion: ['', Validators.required],
      costo: [0, [Validators.required, Validators.min(0)]],
      costoSuscripcion: [0, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit(){
    this.cargarActividades();
  }

  cargarActividades():void{
    this.actividades = this.actividadService.listarActividades();
  }

  // --- LÓGICA PARA ELIMINAR ---
  abrirModalEliminar(id: number): void {
    this.idAEliminar = id;
    this.mostrarModalEliminar = true;
  }

  cerrarModalEliminar(): void {
    this.mostrarModalEliminar = false;
    this.idAEliminar = null;
  }

  confirmarEliminacion(): void {
    if (this.idAEliminar !== null) {
      this.actividadService.eliminarActividad(this.idAEliminar).subscribe({
        next: () => {
          this.cerrarModalEliminar();
          this.cargarActividades(); // Recargamos la lista automáticamente
        },
        error: (err) => this.toastr.error(err.error?.message ,'Error')
      });
    }
  }

  // --- LÓGICA PARA EDITAR ---
  abrirModalEditar(actividad: any): void {
    this.idAEditar = actividad.id;
    // Rellenamos el formulario automáticamente con los datos actuales
    this.editarForm.patchValue({
      nombre: actividad.nombre,
      descripcion: actividad.descripcion,
      costo: actividad.costo,
      costoSuscripcion: actividad.costoSuscripcion
    });
    this.mostrarModalEditar = true;
  }

  cerrarModalEditar(): void {
    this.mostrarModalEditar = false;
    this.idAEditar = null;
    this.editarForm.reset();
  }

  guardarEdicion(): void {
    if (this.editarForm.valid && this.idAEditar !== null) {
      this.actividadService.actualizarActividad(this.idAEditar, this.editarForm.value).subscribe({
        next: () => {
          this.cerrarModalEditar();
          this.cargarActividades(); // Refrescamos la vista con los nuevos datos
        },
        error: (err) => this.toastr.error(err.error?.message ,'Error')
      });
    }
  }


}
