import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ResenaService, ResumenTurnoDTO, DetalleValoracionDTO } from '../../services/resena';

@Component({
  selector: 'app-ver-resenas',
  standalone: true,
  imports: [CommonModule],
  // 1. CAMBIO: Borramos la línea de styleUrls y le sacamos la coma al final de esta línea 👇
  templateUrl: './ver-resenas.component.html' 
})
export class VerResenasComponent implements OnInit {
  
  private resenaService = inject(ResenaService);

  // Estados
  cargandoGeneral: boolean = true;
  cargandoDetalle: boolean = false;
  errorMensaje: string = '';

  // Datos
  listaResumen: ResumenTurnoDTO[] = [];
  detalleActual: DetalleValoracionDTO | null = null;
  turnoSeleccionadoNombre: string = '';

  // Para dibujar las estrellas fácilmente en el HTML
  estrellasArray = [1, 2, 3, 4, 5];

  ngOnInit(): void {
    this.cargarResumenGeneral();
  }
  // Acordate de usar el nombre real de tu variable donde guardás la lista y la fecha
// Supongamos que tu array se llama 'resumenTurnos'

// Reemplazá tus funciones anteriores por estas dos:

  onFechaChange(valor: string, selectPromedio: HTMLSelectElement) {
    // 1. Reseteamos visualmente el menú de promedios
    selectPromedio.value = '';

    // 2. Ordenamos la lista
    if (valor === 'recientes') {
      this.listaResumen.sort((a, b) => new Date(b.fechaHora).getTime() - new Date(a.fechaHora).getTime());
    } else if (valor === 'antiguas') {
      this.listaResumen.sort((a, b) => new Date(a.fechaHora).getTime() - new Date(b.fechaHora).getTime());
    }
  }

  onPromedioChange(valor: string, selectFecha: HTMLSelectElement) {
    // 1. Reseteamos visualmente el menú de fechas
    selectFecha.value = '';

    // 2. Ordenamos la lista
    if (valor === 'mejores') {
      this.listaResumen.sort((a, b) => b.promedio - a.promedio);
    } else if (valor === 'peores') {
      this.listaResumen.sort((a, b) => a.promedio - b.promedio);
    }
  }
  cargarResumenGeneral() {
    this.cargandoGeneral = true;
    this.resenaService.obtenerResumenGeneral().subscribe({
      next: (datos) => {
        this.listaResumen = datos;
        this.cargandoGeneral = false;
      },
      error: (err) => {
        console.error('Error al cargar resumen:', err);
        this.errorMensaje = 'No se pudieron cargar las valoraciones.';
        this.cargandoGeneral = false;
      }
    });
  }

  verDetalle(turno: ResumenTurnoDTO) {
    this.cargandoDetalle = true;
    this.turnoSeleccionadoNombre = turno.actividadNombre;
    
    this.resenaService.obtenerDetalleTurno(turno.turnoId).subscribe({
      next: (datos) => {
        this.detalleActual = datos;
        this.cargandoDetalle = false;
      },
      error: (err) => {
        console.error('Error al cargar detalle:', err);
        this.errorMensaje = 'No se pudo cargar el detalle de este turno.';
        this.cargandoDetalle = false;
      }
    });
  }

  volverAlListado() {
    this.detalleActual = null;
    this.turnoSeleccionadoNombre = '';
  }

  // Funciones de ayuda para el diseño
  getPorcentajeEstrellas(cantidad: number, total: number): number {
    if (total === 0) return 0;
    return (cantidad / total) * 100;
  }

  // Para iterar el diccionario de distribución en orden inverso (5, 4, 3, 2, 1)
  getKeysInversas(obj: any): string[] {
    if (!obj) return [];
    return Object.keys(obj).sort((a, b) => Number(b) - Number(a));
  }

  // 2. CAMBIO: Agregamos esta pequeña función al final para que el HTML no tire error 👇
  anyCast(val: any): any {
    return val;
  }
}