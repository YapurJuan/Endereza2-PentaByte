import { Component, OnInit } from '@angular/core'; // <-- Importamos OnInit
import { CommonModule } from '@angular/common';
import { Observable } from 'rxjs';
import { TurnoService } from '../../services/turno.service';
import { ActividadService } from '../../services/actividad.service';

@Component({
  selector: 'app-administrar-turnos',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './administrar-turnos.html'
})
// Le decimos a la clase que implementa OnInit
export class AdministrarTurnos implements OnInit {
  
  turnos$!: Observable<any[]>; 
  actividades$!: Observable<any[]>;

  // 1. Constructor: Inyectamos los servicios de Penta Byte
  constructor(
    private turnoService: TurnoService, 
    private actividadService: ActividadService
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
    console.log('Turno a modificar:', turno);
  }

  eliminarTurno(idTurno: number): void {
    console.log('Eliminando turno ID:', idTurno);
  }
}