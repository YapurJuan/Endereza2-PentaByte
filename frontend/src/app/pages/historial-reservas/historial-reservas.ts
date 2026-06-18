import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router'; 
import { ReservaService } from '../../services/reserva.service'; 
import { SuscripcionService, SubsDetalles } from '../../services/suscripcion.service'; 
import { AuthService } from '../../services/auth.service';
import { ReservaListaDTO, ReservaDetalleDTO } from '../../models/reserva-detalle';

@Component({
  selector: 'app-historial-reservas',
  standalone: true,
  imports: [CommonModule, FormsModule], 
  templateUrl: './historial-reservas.html',
  styleUrls: ['./historial-reservas.css']
})
export class HistorialReservasComponent implements OnInit {
  
  // --- ESTADO DE LAS PESTAÑAS (TABS) ---
  vistaActual: 'reservas' | 'suscripciones' = 'reservas';

  // --- VARIABLES DE RESERVAS INDIVIDUALES ---
  misReservas: ReservaListaDTO[] = [];
  reservasFiltradas: ReservaListaDTO[] = [];
   
  cargando: boolean = true;
  errorMensaje: string | null = null;

  // --- VARIABLES DE SUSCRIPCIONES ---
  misSuscripciones: SubsDetalles[] = [];
  cargandoSubs: boolean = true;
  errorSubs: string | null = null;
  subSeleccionada: SubsDetalles | null = null;
  subACancelar: SubsDetalles | null = null;

  // --- VARIABLES DE LOS FILTROS (Para Reservas) ---
  filtroTexto: string = '';
  filtroEstado: string = 'TODOS'; 
  filtroPago: string = 'TODOS';
  filtroCancelacion: string = 'TODOS';  
  ordenFecha: string = 'DESC';    

  // --- VARIABLES PARA MODALES Y TOAST ---
  reservaACancelar: number | null = null;
  estadoPagoACancelar: string = '';
  tipoReembolsoSeleccionado: string = 'SIN_REEMBOLSO';
  cumpleAnticipacion: boolean = true;
  reservaSeleccionada: ReservaDetalleDTO | null = null;
  
  toastVisible: boolean = false;
  toastMensaje: string = '';
  toastTipo: 'success' | 'error' | 'info' = 'info';
  private toastTimeout: any;

  // --- VARIABLES DE INTERFAZ ---
  filtrosVisibles: boolean = false;

  constructor(
    private reservaService: ReservaService,
    private suscripcionService: SuscripcionService,
    private router: Router,
    private authService : AuthService 
  ) {}

  ngOnInit(): void {
    this.cargarHistorial();
    this.cargarSuscripciones();
  }
  
   toggleFiltros(): void {
    this.filtrosVisibles = !this.filtrosVisibles;
  }

  // --- CARGA DE DATOS: RESERVAS INDIVIDUALES ---
  cargarHistorial(): void {
    this.cargando = true;
    this.errorMensaje = null;

    this.reservaService.obtenerMisReservas().subscribe({
      next: (datos: ReservaListaDTO[]) => {
        this.misReservas = datos;
        this.aplicarFiltros(); 
        this.cargando = false;
      },
      error: (err) => {
        console.error('Error al cargar historial', err);
        this.errorMensaje = 'Ocurrió un error al intentar cargar tu historial.';
        this.cargando = false;
      }
    });
  } 
  // --- CARGA DE DATOS: SUSCRIPCIONES ---
  cargarSuscripciones(): void {
    this.cargandoSubs = true;
    this.errorSubs = null;
    const dniUsuario = this.authService.obtenerDniUsuarioLogueado(); 

    if (dniUsuario) {
      this.suscripcionService.getSubsDelCliente(dniUsuario).subscribe({
        next: (datos: SubsDetalles[]) => {
          this.misSuscripciones = datos;
          this.cargandoSubs = false;
        },
        error: (err) => {
          console.error('Error al cargar historial de suscripciones', err);
          this.errorSubs = 'Ocurrió un error al intentar cargar tus abonos mensuales.';
          this.cargandoSubs = false;
        }
      });
    } else {
      this.errorSubs = 'No se encontró la sesión del usuario.';
      this.cargandoSubs = false;
    }
  }

  // --- LÓGICA DE FILTRADO Y ORDENAMIENTO ---
  aplicarFiltros() {
    let resultado = this.misReservas.filter(reserva => {
      
      const coincideTexto = !this.filtroTexto || 
        reserva.actividadNombre.toLowerCase().includes(this.filtroTexto.toLowerCase());

      const coincidePago = this.filtroPago === 'TODOS' || 
        reserva.estadoPago === this.filtroPago;

      let coincideCancelacion = true;
      if (this.filtroCancelacion === 'VIGENTES') {
        coincideCancelacion = reserva.activo === true;
      } else if (this.filtroCancelacion === 'CANCELADAS_USUARIO') {
        coincideCancelacion = reserva.cancelada === true; 
      } else if (this.filtroCancelacion === 'CANCELADAS_CENTRO') {
        coincideCancelacion = reserva.activo === false;
      }

      return coincideTexto && coincidePago && coincideCancelacion;
    });
      
    // Ordenamiento robusto de fechas
    resultado.sort((a, b) => {
      const obtenerMilisegundos = (fecha: any): number => {
        if (!fecha) return 0;
        let timestamp = new Date(fecha).getTime();
        if (!isNaN(timestamp)) return timestamp;
        
        const partes = String(fecha).split(/[\s/:-]/); 
        if (partes.length >= 3) {
          const dia = parseInt(partes[0], 10);
          const mes = parseInt(partes[1], 10) - 1;
          const anio = parseInt(partes[2], 10);
          const horas = partes[3] ? parseInt(partes[3], 10) : 0;
          const minutos = partes[4] ? parseInt(partes[4], 10) : 0;
          return new Date(anio, mes, dia, horas, minutos).getTime();
        }
        return 0; 
      };

      const tiempoA = obtenerMilisegundos(a.fechaHora);
      const tiempoB = obtenerMilisegundos(b.fechaHora);

      return this.ordenFecha === 'DESC' ? tiempoB - tiempoA : tiempoA - tiempoB;
    });

    this.reservasFiltradas = resultado;
  }

  // --- MÉTODOS DEL MODAL DE DETALLE Y PAGOS ---
  abrirModalDetalle(id: number): void {
    this.reservaService.obtenerDetalleReserva(id).subscribe({
      next: (detalle: any) => {
        this.reservaSeleccionada = detalle;
      },
      error: (err) => {
        console.error('Error al obtener detalle:', err);
        this.mostrarToast('No tienes permisos o la reserva no existe.', 'error');
      }
    });
  }

  cerrarModalDetalle(): void {
    this.reservaSeleccionada = null;
  }

  pagarReserva(id: number): void {
    this.mostrarToast('Redirigiendo a la pasarela de pago de la reserva...', 'info');
  }

  pagarSuscripcion(id: number): void {
    this.mostrarToast('Redirigiendo a la pasarela de pago para abonar la totalidad de tu suscripción...', 'info');
  }

  // --- LÓGICA DEL MODAL DE CANCELACIÓN ---
  abrirModalCancelacion(reserva: ReservaListaDTO): void {
    this.reservaACancelar = reserva.id;
    this.estadoPagoACancelar = reserva.estadoPago; 

    const fechaReserva = new Date(reserva.fechaHora);
    const ahora = new Date();
    const diferenciaMilisegundos = fechaReserva.getTime() - ahora.getTime();
    this.cumpleAnticipacion = (diferenciaMilisegundos / (1000 * 60 * 60)) >= 48;
    this.tipoReembolsoSeleccionado = this.cumpleAnticipacion ? 'CREDITO' : 'SIN_REEMBOLSO'; 
  }

  cerrarModal(): void {
    this.reservaACancelar = null;
    this.estadoPagoACancelar = ''; 
  }

  actualizarSeleccion(event: any): void {
    this.tipoReembolsoSeleccionado = event.target.value;
  }

  confirmarCancelacion(): void {
    if (this.reservaACancelar === null) return;

    this.reservaService.cancelarReserva(this.reservaACancelar, this.tipoReembolsoSeleccionado).subscribe({
      next: (respuesta) => {
        this.mostrarToast(respuesta.mensaje || 'Cancelación procesada con éxito.', 'success');
        this.cerrarModal(); 
        this.cargarHistorial(); 
      },
      error: (err) => {
        console.error('Error al cancelar la reserva:', err);
        this.mostrarToast('No se pudo procesar la cancelación. Inténtalo de nuevo.', 'error');
        this.cerrarModal();
      }
    });
  }

  // --- MÉTODO PARA MOSTRAR NOTIFICACIONES TOAST ---
  mostrarToast(mensaje: string, tipo: 'success' | 'error' | 'info' = 'info'): void {
    this.toastMensaje = mensaje;
    this.toastTipo = tipo;
    this.toastVisible = true;
    if (this.toastTimeout) clearTimeout(this.toastTimeout);
    this.toastTimeout = setTimeout(() => { this.toastVisible = false; }, 3500);
  }

  abrirModalDetalleSub(sub: SubsDetalles): void {
    this.subSeleccionada = sub;
  }

  cerrarModalDetalleSub(): void {
    this.subSeleccionada = null;
  }

  abrirModalCancelacionSub(sub: SubsDetalles): void {
    this.subACancelar = sub;
  }

  cerrarModalCancelacionSub(): void {
    this.subACancelar = null;
  }

  confirmarCancelacionSub(): void {
    if (!this.subACancelar) return;
    this.mostrarToast(`La suscripción a ${this.subACancelar.actividad} fue dada de baja con éxito.`, 'success');
    this.cerrarModalCancelacionSub();
  }
}