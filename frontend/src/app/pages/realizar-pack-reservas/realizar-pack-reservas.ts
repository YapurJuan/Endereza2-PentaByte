import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { ReservaService } from '../../services/reserva.service';
import { TurnoService } from '../../services/turno.service';
import { ActividadService } from '../../services/actividad.service';
import { ToastrService } from 'ngx-toastr';
import { Observable, tap } from 'rxjs'; // 🚀 Importamos tap para capturar datos en el flujo
import { FormsModule } from '@angular/forms';
@Component({
  selector: 'app-realizar-pack-reservas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule,FormsModule],
  templateUrl: './realizar-pack-reservas.html'
})
export class RealizarPackReservas {
// --- VARIABLES DE ACTIVIDADES (NUEVO) ---
  actividades: any[] = [];
  actividadSeleccionada: number | null = null;
  cargandoActividades: boolean = true;

  // --- VARIABLES DE TURNOS Y CARRITO ---
  turnosDisponibles: any[] = []; 
  turnosSeleccionados: number[] = []; 
  cargandoTurnos: boolean = false;
  procesandoReserva: boolean = false;
  fechaFiltro: string = '';
  // --- VARIABLES DE TOAST ---
  toastVisible: boolean = false;
  toastMensaje: string = '';
  toastTipo: 'success' | 'error' | 'info' = 'info';
  private toastTimeout: any;

  constructor(
    private reservaService: ReservaService,
    private actividadService : ActividadService,
    private turnoService : TurnoService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // Al entrar, lo primero que hacemos es traer las actividades para el filtro
    this.cargarActividades();
  }

  // ==========================================
  // CARGA DE DATOS DESDE EL BACKEND
  // ==========================================

  cargarActividades(): void {
    this.cargandoActividades = true;
    this.actividadService.listarActividades().subscribe({
      next: (datos: any[]) => {
        this.actividades = datos;
        this.cargandoActividades = false;
      },
      error: (err) => {
        console.error('Error al cargar actividades:', err);
        this.mostrarToast('No se pudieron cargar las actividades.', 'error');
        this.cargandoActividades = false;
      }
    });
  }

  /**
   * Este método se ejecuta desde el HTML cuando el usuario cambia el <select>
   */
  onActividadCambiada(): void {
    // Si vuelve a la opción por defecto (null), limpiamos la grilla
    if (!this.actividadSeleccionada) {
      this.turnosDisponibles = [];
      this.turnosSeleccionados = []; // Opcional: vaciar carrito si cambia de actividad
      return;
    }

    // Buscamos los turnos de la actividad elegida
    this.cargandoTurnos = true;
    this.turnoService.listarTurnosPorActividad(this.actividadSeleccionada).subscribe({
      next: (datos: any[]) => {
        console.log('Mis turnos desde Spring Boot:', datos);
        this.turnosDisponibles = datos;
        this.cargandoTurnos = false;
      },
      error: (err) => {
        console.error('Error al cargar turnos por actividad:', err);
        this.mostrarToast('Ocurrió un error al cargar los turnos disponibles.', 'error');
        this.cargandoTurnos = false;
      }
    });
  }

  // ==========================================
  // LÓGICA DE SELECCIÓN MÚLTIPLE (CARRITO)
  // ==========================================

  toggleSeleccionTurno(idTurno: number): void {
    const indice = this.turnosSeleccionados.indexOf(idTurno);
    if (indice > -1) {
      this.turnosSeleccionados.splice(indice, 1);
    } else {
      this.turnosSeleccionados.push(idTurno);
    }
  }

  esTurnoSeleccionado(idTurno: number): boolean {
    return this.turnosSeleccionados.includes(idTurno);
  }

  // ==========================================
  // ENVÍO AL BACKEND
  // ==========================================

  confirmarReservaPack(): void {
    if (this.turnosSeleccionados.length < 2) {
      this.mostrarToast('Debes seleccionar al menos 2 turnos para armar un pack.', 'error');
      return;
    }

    this.procesandoReserva = true;

    this.reservaService.reservarPack(this.turnosSeleccionados).subscribe({
      next: (respuesta: any) => {
        this.mostrarToast(respuesta.mensaje || '¡Pack reservado con éxito!', 'success');
        this.procesandoReserva = false;
        this.turnosSeleccionados = []; 
        
        setTimeout(() => {
          this.router.navigate(['/historial']);
        }, 2000);
      },
      error: (err) => {
        console.error('Error al reservar el pack:', err);
        const msjError = err.error?.mensaje || 'No se pudo procesar la reserva del pack.';
        this.mostrarToast(msjError, 'error');
        this.procesandoReserva = false;
      }
    });
  }

  mostrarToast(mensaje: string, tipo: 'success' | 'error' | 'info' = 'info'): void {
    this.toastMensaje = mensaje;
    this.toastTipo = tipo;
    this.toastVisible = true;
    if (this.toastTimeout) clearTimeout(this.toastTimeout);
    this.toastTimeout = setTimeout(() => { this.toastVisible = false; }, 3500);
  }
  estaLleno(turno: any): boolean {
    return turno.cupoActual >= turno.cupoMaximo;
  }

  /**
   * Método para anotarse a la lista de espera
   */
  anotarseListaEspera(idTurno: number): void {
    // TODO: Acá llamarías a un nuevo método en tu reservaService
    // this.reservaService.unirseListaEspera(idTurno).subscribe(...)
    
    this.mostrarToast('Procesando solicitud para la lista de espera...', 'info');
    
    // Simulamos el éxito por ahora
    setTimeout(() => {
      this.mostrarToast('¡Te anotaste en la lista de espera exitosamente!', 'success');
    }, 1000);
  }

  get turnosFiltrados(): any[] {
    if (!this.fechaFiltro) {
      return this.turnosDisponibles; // Si no hay filtro, devuelve todos
    }
    // El input tipo 'date' devuelve 'YYYY-MM-DD', chequeamos si la fechaHora lo incluye
    return this.turnosDisponibles.filter(turno => 
      turno.fechaHora.includes(this.fechaFiltro)
    );
  }
  vaciarCarrito(): void {
    this.turnosSeleccionados = [];
    this.mostrarToast('Se vació la selección de clases', 'info');
  }
}
