import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { ReservaService } from '../../services/reserva.service';
import { TurnoService } from '../../services/turno.service';
import { ActividadService } from '../../services/actividad.service';
import { ToastrService } from 'ngx-toastr';
import { Observable, tap } from 'rxjs'; 
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-realizar-pack-reservas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, FormsModule],
  templateUrl: './realizar-pack-reservas.html'
})
export class RealizarPackReservas implements OnInit {
  
  // --- VARIABLES DE ACTIVIDADES ---
  actividades: any[] = [];
  actividadSeleccionada: number | null = null;
  cargandoActividades: boolean = true;

  // --- VARIABLES DE TURNOS Y CARRITO ---
  turnosDisponibles: any[] = []; 
  turnosSeleccionados: number[] = []; 
  cargandoTurnos: boolean = false;
  procesandoReserva: boolean = false;
  fechaFiltro: string = '';
  
  // --- VARIABLES DEL MODAL DE PAGO ---
  mostrarModalPago: boolean = false;
  idsReservasCreadas: number[] = [];
  
  // --- VARIABLES DE TOAST ---
  toastVisible: boolean = false;
  toastMensaje: string = '';
  toastTipo: 'success' | 'error' | 'info' = 'info';
  private toastTimeout: any;

  constructor(
    private reservaService: ReservaService,
    private actividadService: ActividadService,
    private turnoService: TurnoService,
    private router: Router
  ) {}

  ngOnInit(): void {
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

  onActividadCambiada(): void {
    if (!this.actividadSeleccionada) {
      this.turnosDisponibles = [];
      this.turnosSeleccionados = []; 
      return;
    }

    this.cargandoTurnos = true;
    this.turnoService.listarTurnosPorActividad(this.actividadSeleccionada).subscribe({
      next: (datos: any[]) => {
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

  vaciarCarrito(): void {
    this.turnosSeleccionados = [];
    this.mostrarToast('Se vació la selección de clases', 'info');
  }

  // ==========================================
  // FLUJO DE RESERVA Y PAGO
  // ==========================================

  confirmarReservaPack(): void {
    if (this.turnosSeleccionados.length < 2) {
      this.mostrarToast('Debes seleccionar al menos 2 turnos para armar un pack.', 'error');
      return;
    }

    this.procesandoReserva = true;
    //this.mostrarToast('Registrando tus reservas, aguardá un momento...', 'info');

    this.reservaService.reservarPack(this.turnosSeleccionados).subscribe({
      next: (respuestaReserva: any) => {
        this.idsReservasCreadas = respuestaReserva.reservaIds;
        this.mostrarToast('¡Petición procesada! Elegí tu método de pago.', 'success');
        this.procesandoReserva = false;
        
        // Vaciamos el carrito y abrimos el modal
        this.turnosSeleccionados = []; 
        this.mostrarModalPago = true;
      },
      error: (errReserva) => {
        console.error('Error al crear el pack en la BD:', errReserva);
        this.mostrarToast(errReserva.error?.mensaje || 'Error al procesar el pack.', 'error');
        this.procesandoReserva = false;
      }
    });
  }

  generarPagoPack(esSena: boolean): void {
    this.mostrarToast('Redirigiendo a la pasarela de pago...', 'info');

    this.reservaService.generarLinkPagoPack(this.idsReservasCreadas, esSena).subscribe({
      next: (respuestaPago) => {
        if (respuestaPago && respuestaPago.initPoint) {
          window.location.href = respuestaPago.initPoint;
        }
      },
      error: (errPago) => {
        console.error('Error al conectar con Mercado Pago:', errPago);
        this.mostrarToast('Falló la redirección. Podés abonar este pack desde tu Historial.', 'error');
        this.mostrarModalPago = false; 
        
        // Opcional: Como falló el pago pero la reserva se hizo, lo mandamos al historial
        setTimeout(() => this.router.navigate(['/historial']), 2000);
      }
    });
  }

  cerrarModalPago(): void {
    this.mostrarModalPago = false;
    //this.mostrarToast('Podrás pagar este pack más tarde desde tu Historial.', 'info');
    
    // Si cierra el modal, lo redirigimos al historial para que vea sus reservas
    setTimeout(() => this.router.navigate(['/reservar-pack']));
  }

  // ==========================================
  // MÉTODOS DE UTILIDAD Y LISTA DE ESPERA
  // ==========================================

  estaLleno(turno: any): boolean {
    return turno.cupoActual >= turno.cupoMaximo;
  }

  anotarseListaEspera(idTurno: number): void {
    this.mostrarToast('Procesando solicitud para la lista de espera...', 'info');
    setTimeout(() => {
      this.mostrarToast('¡Te anotaste en la lista de espera exitosamente!', 'success');
    }, 1000);
  }

  get turnosFiltrados(): any[] {
    if (!this.fechaFiltro) {
      return this.turnosDisponibles; 
    }
    return this.turnosDisponibles.filter(turno => 
      turno.fechaHora.includes(this.fechaFiltro)
    );
  }

  mostrarToast(mensaje: string, tipo: 'success' | 'error' | 'info' = 'info'): void {
    this.toastMensaje = mensaje;
    this.toastTipo = tipo;
    this.toastVisible = true;
    if (this.toastTimeout) clearTimeout(this.toastTimeout);
    this.toastTimeout = setTimeout(() => { this.toastVisible = false; }, 3500);
  }
}