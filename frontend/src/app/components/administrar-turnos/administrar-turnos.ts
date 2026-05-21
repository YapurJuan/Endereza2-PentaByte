import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common';
import { Observable } from 'rxjs';
import { TurnoService } from '../../services/turno.service';
import { ActividadService } from '../../services/actividad.service';
import { Router, RouterModule } from '@angular/router'; // 🚀 AGREGADO: RouterModule aquí
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-administrar-turnos',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule // 🚀 AGREGADO: Lo declaramos acá para blindar el uso del Router
  ],
  templateUrl: './administrar-turnos.html'
})
// Le decimos a la clase que implementa OnInit
export class AdministrarTurnos implements OnInit {

  // Variables para controlar el Modal de Eliminar
  mostrarModalSeleccionEliminar = false;
  mostrarModalEliminar = false;
  seleccionRecurrente = false;
  idAEliminar: number | null = null;
  
  turnos$!: Observable<any[]>; 
  actividades$!: Observable<any[]>;

  // 1. Constructor: Inyectamos los servicios de Penta Byte
  constructor(
    private turnoService: TurnoService, 
    private actividadService: ActividadService,
    private toastr: ToastrService,
    private router: Router
  ) {}

  // 2. ngOnInit: Lo primero que se ejecuta al entrar a la pantalla
  ngOnInit(): void {
    this.cargarActividades();
  }

  // 3. Método para llenar el selector
  cargarActividades(): void {
    // ¡Acá estaba el hueco! Enganchamos la variable con tu servicio
    this.actividades$ = this.actividadService.listarActividades();
  }

  cargarTurnos(event: Event): void {
    const elementoSelect = event.target as HTMLSelectElement;
    const idActividad = Number(elementoSelect.value);

    if (idActividad) {
      // Le asignamos el flujo directamente a la variable turnos$
      this.turnos$ = this.turnoService.listarTurnosPorActividad(idActividad);
    }
  }

  // 5. Métodos de acción
  modificarTurno(turno: any): void {
    this.router.navigate(['/panel-admin/turnos/editar', turno.id])
  }

  // --- LÓGICA PARA ELIMINAR ---
  abrirModalEliminar(): void {
    this.mostrarModalEliminar = true;
  }

  cerrarModalEliminar(): void {
    this.mostrarModalEliminar = false;
    this.idAEliminar = null;
  }

  confirmarEliminacion(): void {
    if (this.seleccionRecurrente) {
      this.confirmarEliminarRecurrentes();
    } else {
      this.confirmarEliminarSoloEste();
    }
    this.mostrarModalEliminar = false; // Solo cerramos la ventana, no limpiamos el ID todavía
  }

  abrirModalSeleccionEliminar(turno: any): void {
    // 1. Guardamos el ID que vamos a eliminar pase lo que pase
    this.idAEliminar = turno.id;

    // 2. Validamos si el groupId existe y es válido
    const tieneGrupoValido = turno.groupId && turno.groupId !== 'null' && turno.groupId.trim() !== '';

    if (tieneGrupoValido) {
      // Caso A: Es un turno recurrente real, mostramos el modal de elección
      this.mostrarModalSeleccionEliminar = true;
    } else {
      // Caso B: Es un turno único (no tiene grupo). 
      // Seteamos que no es recurrente y saltamos directo al segundo modal
      this.seleccionRecurrente = false;
      this.abrirModalEliminar();
    }
  }

  cerrarModalSeleccionEliminar(esRecurrente: boolean): void {
    this.mostrarModalSeleccionEliminar = false;
    this.seleccionRecurrente = esRecurrente;
    setTimeout(() => {
      this.abrirModalEliminar();
    }, 150);
  }

  cancelarSeleccionEliminar(): void {
    this.mostrarModalSeleccionEliminar = false;
    this.seleccionRecurrente = false;
    this.idAEliminar = null;
  }

  confirmarEliminarSoloEste(): void{
    // MODO EDICIÓN: Llamamos al PUT de tu servicio
    if (this.idAEliminar !== null){
      this.turnoService.eliminarTurno(this.idAEliminar).subscribe({
        next: () => {
          this.toastr.success('Turno eliminado con éxito', '¡Excelente!');
          this.refrescarGrillaLuegoDeEliminar();
        },
        error: (err) => this.toastr.error('Error al eliminar el turno')
      });
    }
  }

  confirmarEliminarRecurrentes(): void {
    // Llamamos al método "eliminarRecurrentes" del backend que calcula la diferencia de tiempo
    if (this.idAEliminar !== null){
      this.turnoService.eliminarRecurrentes(this.idAEliminar).subscribe({
        next: (res) => {
          this.toastr.success('Toda la serie de turnos fue eliminada con éxito');
          this.refrescarGrillaLuegoDeEliminar();
        },
        error: (err) => this.toastr.error('Error al eliminar la serie de turnos')
      });
    }
  }

  // Fuerza a Angular a volver a pedir los turnos de la actividad que está en pantalla
  private refrescarGrillaLuegoDeEliminar(): void {
    this.idAEliminar = null;
    // Buscamos el elemento select del HTML para saber qué actividad estaba seleccionada
    const selectElement = document.querySelector('select') as HTMLSelectElement;
    if (selectElement && selectElement.value) {
      const idActividad = Number(selectElement.value);
      this.turnos$ = this.turnoService.listarTurnosPorActividad(idActividad);
    }
  }
}