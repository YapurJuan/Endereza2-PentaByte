import { Component, OnInit } from '@angular/core'; 
import { CommonModule } from '@angular/common';
import { Observable, BehaviorSubject, combineLatest, of } from 'rxjs';
import { map, switchMap, shareReplay } from 'rxjs/operators'; // 🚀 Importamos switchMap y shareReplay
import { TurnoService } from '../../services/turno.service';
import { ActividadService } from '../../services/actividad.service';
import { Router, RouterModule } from '@angular/router'; 
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-administrar-turnos',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule 
  ],
  templateUrl: './administrar-turnos.html'
})
export class AdministrarTurnos implements OnInit {

  mostrarModalSeleccionEliminar = false;
  mostrarModalEliminar = false;
  seleccionRecurrente = false;
  idAEliminar: number | null = null;
  
  actividades$!: Observable<any[]>;
  
  // Convertimos la actividad seleccionada en un flujo reactivo para controlar el estado
  private actividadSeleccionada$ = new BehaviorSubject<number | null>(null);

  // Variables de control de estado y sincronización
  idActividadSeleccionada: number | null = null;
  fechaCalendario: string = '';

  // AGREGADO: Configuración para el filtro horizontal por días de la semana
  diasSemana = [
    { nombre: 'Lunes', valor: 1 },
    { nombre: 'Martes', valor: 2 },
    { nombre: 'Miércoles', valor: 3 },
    { nombre: 'Jueves', valor: 4 },
    { nombre: 'Viernes', valor: 5 }
  ];

  diaSeleccionado$ = new BehaviorSubject<number | null>(null);
  desplazamientoSemana$ = new BehaviorSubject<number>(0); 
  
  turnos$!: Observable<any[]>; 
  turnosFiltrados$!: Observable<any[]>;
  rangoSemanaTexto: string = '';

  constructor(
    private turnoService: TurnoService, 
    private actividadService: ActividadService,
    private toastr: ToastrService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.cargarActividades();

    // 1. Escuchamos los cambios de semana para actualizar el texto superior
    this.desplazamientoSemana$.subscribe(offset => {
      this.actualizarTextoRangoSemana(offset);
    });

    // 2. ⚡ PIPELINE REACTIVO PRINCIPAL: Se arma una sola vez acá
    this.turnos$ = this.actividadSeleccionada$.pipe(
      switchMap(idActividad => {
        if (!idActividad) return of([]); // Si no hay actividad, devolvemos lista vacía
        return this.turnoService.listarTurnosPorActividad(idActividad);
      }),
      shareReplay(1) // Evita que se repitan peticiones HTTP innecesarias al suscribirse dos veces
    );
  }

  cargarTurnos(event: Event): void {
    const elementoSelect = event.target as HTMLSelectElement;
    const idActividad = Number(elementoSelect.value);

    if (idActividad) {
      this.idActividadSeleccionada = idActividad; // Guardamos el ID para mostrar el calendario
      this.diaSeleccionado$.next(1); // Reseteamos el filtro al cambiar de actividad
      this.actualizarFlujoTurnos(idActividad);
    }
  }

  // Paginación: Cambiar de semana
  cambiarSemana(direccion: number): void {
    const nuevoOffset = this.desplazamientoSemana$.value + direccion;
    this.desplazamientoSemana$.next(nuevoOffset);
  }

  // Volver a la semana en curso
  irSemanaActual(): void {
    this.desplazamientoSemana$.next(0);
  }

  // AGREGADO: Método auxiliar para cruzar los turnos del servidor con el día seleccionado
  private actualizarFlujoTurnos(idActividad: number): void {
    this.turnos$ = this.turnoService.listarTurnosPorActividad(idActividad);

    // Función auxiliar para obtener la fecha local en formato YYYY-MM-DD sin que se rompa por el UTC
    const formatearFechaLocal = (fecha: Date) => {
      const year = fecha.getFullYear();
      const month = String(fecha.getMonth() + 1).padStart(2, '0');
      const day = String(fecha.getDate()).padStart(2, '0');
      return `${year}-${month}-${day}`;
    };
    
    // Combinamos los turnos del servidor, el día seleccionado y la semana paginada
    // 3. Cruzamos los turnos del servidor con los filtros de día y semana
    this.turnosFiltrados$ = combineLatest([
      this.turnos$, 
      this.diaSeleccionado$, 
      this.desplazamientoSemana$
    ]).pipe(
      map(([turnos, dia, offsetSemana]) => {
        if (!turnos || turnos.length === 0 || dia === null) return [];
        
        const fechaObjetivo = this.getFechaPorDiaYOffset(dia, offsetSemana);
        const fechaObjetivoStr = formatearFechaLocal(fechaObjetivo);

        // incronización (Botones -> Calendario):
        // Cada vez que cambia el día o la semana por botón, actualizamos la fecha del input calendar
        this.fechaCalendario = fechaObjetivoStr;

        return turnos.filter(turno => {
          let fechaStr = turno.fechaHora;
          if (typeof fechaStr === 'string' && fechaStr.includes('T') && !fechaStr.includes('Z')) {
            fechaStr = fechaStr.replace('T', ' ');
          }
          const fechaTurno = new Date(fechaStr);
          const fechaTurnoStr = formatearFechaLocal(fechaTurno);

          return fechaTurnoStr === fechaObjetivoStr;
        });
      })
    );
  }

  cargarActividades(): void {
    this.actividades$ = this.actividadService.listarActividades();
  }

  

  seleccionarDia(valorDia: number): void {
    this.diaSeleccionado$.next(valorDia);
  }

  // 🚀 Sincronización (Calendario -> Botones)
  onFechaCalendarioChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.value) return;

    // Parseamos manualmente "YYYY-MM-DD" para evitar desajustes de huso horario (UTC)
    const [year, month, day] = input.value.split('-').map(Number);
    const fechaSeleccionada = new Date(year, month - 1, day);

    // Obtener el día de la semana (0 = Domingo, 1 = Lunes, ..., 6 = Sábado)
    let diaSemana = fechaSeleccionada.getDay();
    if (diaSemana === 0) diaSemana = 7; // Normalizamos Domingo a 7

    // Validación por si eligen fin de semana ya que tu grilla solo muestra Lunes a Viernes
    if (diaSemana > 5) {
      this.toastr.warning('La grilla de turnos solo muestra de Lunes a Viernes. Redireccionando al Lunes de esa semana.', 'Día no Laboral');
      diaSemana = 1; // Forzamos a que se posicione en el Lunes de esa semana elegida
    }

    // Calculamos el lunes de la semana de la fecha seleccionada
    const distanciaAlLunesSel = 1 - diaSemana;
    const lunesSemanaSeleccionada = new Date(year, month - 1, day + distanciaAlLunesSel);
    lunesSemanaSeleccionada.setHours(0, 0, 0, 0);

    // Calculamos el lunes de la semana actual real (Hoy)
    const hoy = new Date();
    const diaActual = hoy.getDay();
    const distanciaAlLunesHoy = diaActual === 0 ? -6 : 1 - diaActual;
    const lunesSemanaActual = new Date(hoy.getFullYear(), hoy.getMonth(), hoy.getDate() + distanciaAlLunesHoy);
    lunesSemanaActual.setHours(0, 0, 0, 0);

    // Calculamos la diferencia matemática exacta en semanas
    const diffTime = lunesSemanaSeleccionada.getTime() - lunesSemanaActual.getTime();
    const offsetSemana = Math.round(diffTime / (1000 * 60 * 60 * 24 * 7));

    // Emitimos los nuevos valores a los BehaviorSubjects reactivos
    this.diaSeleccionado$.next(diaSemana);
    this.desplazamientoSemana$.next(offsetSemana);
  }

  // Fuerza a abrir el calendario nativo al hacer clic en cualquier parte de la caja
  abrirSelectorFecha(event: Event): void {
    const input = event.target as HTMLInputElement;
    // Comprobamos si el navegador soporta esta función moderna
    if (typeof input.showPicker === 'function') {
      try {
        input.showPicker();
      } catch (error) {
        // Fallback silencioso por si algún navegador estricto lo bloquea
      }
    }
  }

  // Método helper para calcular la fecha exacta de un día de la semana según el desplazamiento
  private getFechaPorDiaYOffset(diaSemana: number, offsetSemana: number): Date {
    const hoy = new Date();
    const diaActual = hoy.getDay(); 
    const distanciaAlLunes = diaActual === 0 ? -6 : 1 - diaActual;
    
    const lunesEstaSemana = new Date(hoy.setDate(hoy.getDate() + distanciaAlLunes));
    lunesEstaSemana.setDate(lunesEstaSemana.getDate() + (offsetSemana * 7) + (diaSemana - 1));
    return lunesEstaSemana;
  }

  private actualizarTextoRangoSemana(offsetSemana: number): void {
    const lunes = this.getFechaPorDiaYOffset(1, offsetSemana);
    const viernes = this.getFechaPorDiaYOffset(5, offsetSemana);
    
    const opciones: Intl.DateTimeFormatOptions = { day: '2-digit', month: '2-digit' };
    const formatoLunes = lunes.toLocaleDateString('es-AR', opciones);
    const formatoViernes = viernes.toLocaleDateString('es-AR', opciones);
    
    if (offsetSemana === 0) {
      this.rangoSemanaTexto = `Semana Actual (${formatoLunes} al ${formatoViernes})`;
    } else {
      this.rangoSemanaTexto = `Semana del ${formatoLunes} al ${formatoViernes}`;
    }
  }

  modificarTurno(turno: any): void {
    this.router.navigate(['/panel-admin/turnos/editar', turno.id]);
  }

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
    this.mostrarModalEliminar = false; 
  }

  abrirModalSeleccionEliminar(turno: any): void {
    this.idAEliminar = turno.id;
    const tieneGrupoValido = turno.groupId && turno.groupId !== 'null' && turno.groupId.trim() !== '';

    if (tieneGrupoValido) {
      this.mostrarModalSeleccionEliminar = true;
    } else {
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
    if (this.idAEliminar !== null){
      this.turnoService.eliminarTurno(this.idAEliminar).subscribe({
        next: () => {
          this.toastr.success('El turno fue eliminado con éxito', 'Eliminación Exitosa');
          this.refrescarGrillaLuegoDeEliminar();
        },
        error: (err) => this.toastr.error('Error al eliminar el turno')
      });
    }
  }

  confirmarEliminarRecurrentes(): void {
    if (this.idAEliminar !== null){
      this.turnoService.eliminarRecurrentes(this.idAEliminar).subscribe({
        next: () => {
          this.toastr.success('Toda la serie de turnos fue eliminada con éxito');
          this.refrescarGrillaLuegoDeEliminar();
        },
        error: (err) => this.toastr.error('Error al eliminar la serie de turnos')
      });
    }
  }

  // Al estar todo automatizado con Subjects, refrescar es simplemente avisarle al flujo que vuelva a emitir
  private refrescarGrillaLuegoDeEliminar(): void {
    this.idAEliminar = null;
    const currentActividad = this.actividadSeleccionada$.value;
    if (currentActividad) {
      this.actividadSeleccionada$.next(currentActividad); 
    }
  }

  esTurnoPasado(fechaHora: any): boolean {
    if (!fechaHora) return false;
    let fechaStr = fechaHora;
    if (typeof fechaStr === 'string' && fechaStr.includes('T') && !fechaStr.includes('Z')) {
      fechaStr = fechaStr.replace('T', ' ');
    }
    const fechaTurno = new Date(fechaStr);
    const ahora = new Date();
    return fechaTurno < ahora;
  }

  verResenas(turno: any): void {
    this.toastr.info('Cargando las reseñas de este turno...', 'Ver Reseñas');
  }
}