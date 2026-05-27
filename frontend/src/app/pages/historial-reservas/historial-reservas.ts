import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; 
import { Router } from '@angular/router'; 
import { ReservaService } from '../../services/reserva.service'; 
import { PagoService } from '../../services/pago.service'; // Asegurate de que la ruta sea correcta
import { ToastrService } from 'ngx-toastr';

export interface ReservaListaDTO {
  id: number; 
  actividadNombre: string;
  fechaHora: string;
  estadoPago: string;
  activo: boolean;
}

export interface ReservaDetalleDTO {
  id: number;
  actividadNombre: string;
  salaNombre: string;
  fechaHora: string;
  estadoPago: string;
  qrData: string | null;
  activo: boolean;
}

@Component({
  selector: 'app-historial-reservas',
  standalone: true,
  imports: [CommonModule, FormsModule], 
  templateUrl: './historial-reservas.html',
  styleUrls: ['./historial-reservas.css']
})
export class HistorialReservasComponent implements OnInit {
  
  misReservas: ReservaListaDTO[] = [];
  reservasFiltradas: ReservaListaDTO[] = []; 
  
  cargando: boolean = true;
  errorMensaje: string | null = null;

  // --- VARIABLES DE LOS FILTROS ---
  filtroTexto: string = '';
  filtroEstado: string = 'TODOS'; 
  filtroPago: string = 'TODOS';   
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

  // 👇 LA SOLUCIÓN AL ERROR: Inyectamos PagoService y ToastrService 👇
  constructor(
    private reservaService: ReservaService,
    private router: Router,
    private pagoService: PagoService,
    private toastr: ToastrService 
  ) {}

  ngOnInit(): void {
    this.cargarHistorial();
  }

  // --- LÓGICA DE FILTRADO Y ORDENAMIENTO ---
  aplicarFiltros(): void {
    let resultado = [...this.misReservas];

    // 1. Filtro por Texto (Nombre de Actividad)
    if (this.filtroTexto.trim() !== '') {
      const texto = this.filtroTexto.toLowerCase();
      resultado = resultado.filter(r => r.actividadNombre.toLowerCase().includes(texto));
    }

    // 2. Filtro por Estado de la Reserva (Activo / Cancelada)
    if (this.filtroEstado !== 'TODOS') {
      const isActivo = this.filtroEstado === 'ACTIVO';
      resultado = resultado.filter(r => r.activo === isActivo);
    }

    // 3. Filtro por Estado de Pago
    if (this.filtroPago !== 'TODOS') {
      resultado = resultado.filter(r => r.estadoPago === this.filtroPago);
    }

    // 4. Ordenamiento por Fecha
    resultado.sort((a, b) => {
      const fechaA = new Date(a.fechaHora).getTime();
      const fechaB = new Date(b.fechaHora).getTime();
      
      if (this.ordenFecha === 'DESC') {
        return fechaB - fechaA; // Más recientes primero
      } else {
        return fechaA - fechaB; // Más antiguas primero
      }
    });

    this.reservasFiltradas = resultado;
  }

  // --- CARGA DE DATOS ---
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

  // 👇 El método de pago que armamos, ahora sin errores 👇
  pagar(reservaId: number): void {
    this.cargando = true; // Mostramos el spinner mientras MP genera el link

    this.pagoService.generarLinkPago(reservaId).subscribe({
      next: (respuestaMP: any) => {
        const linkDePago = respuestaMP.initPoint; 
        
        if (linkDePago) {
          window.location.href = linkDePago; // ¡Salto directo a Mercado Pago!
        } else {
          this.cargando = false;
          this.toastr.error('Mercado Pago no devolvió el enlace.', 'Error'); 
        }
      },
      error: (err) => {
        this.cargando = false;
        console.error('🕵️‍♂️ ERROR DETALLADO DE MP:', err);
        this.toastr.error('Falló la conexión con la pasarela de pagos.', 'Error');
      }
    });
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
  
}