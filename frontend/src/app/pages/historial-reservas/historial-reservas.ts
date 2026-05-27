import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router'; 
import { ReservaService } from '../../services/reserva.service'; 
import { SuscripcionService, SubsDetalles } from '../../services/suscripcion.service'; // <--- IMPORTAMOS EL NUEVO SERVICIO
import { AuthService } from '../../services/auth.service';
import { jwtDecode } from 'jwt-decode';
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
  
  // --- ESTADO DE LAS PESTAÑAS (TABS) ---
  vistaActual: 'reservas' | 'suscripciones' = 'reservas';

  // --- VARIABLES DE RESERVAS INDIVIDUALES ---
  misReservas: ReservaListaDTO[] = [];
  reservasFiltradas: ReservaListaDTO[] = []; 
  cargando: boolean = true;
  errorMensaje: string | null = null;

  // --- VARIABLES DE SUSCRIPCIONES (NUEVO) ---
  misSuscripciones: SubsDetalles[] = [];
  cargandoSubs: boolean = true;
  errorSubs: string | null = null;
 subSeleccionada: SubsDetalles | null = null;
  subACancelar: SubsDetalles | null = null;

  // --- VARIABLES DE LOS FILTROS (Para Reservas) ---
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

  constructor(
    private reservaService: ReservaService,
    private suscripcionService: SuscripcionService, // <--- INYECTAMOS EL SERVICIO
    private router: Router,
    private authService : AuthService 
  ) {}

  ngOnInit(): void {
    // Cargamos ambos historiales al iniciar el componente
    this.cargarHistorial();
    this.cargarSuscripciones();
  }

  // --- CARGA DE DATOS: SUSCRIPCIONES (NUEVO) ---
  cargarSuscripciones(): void {
    this.cargandoSubs = true;
    this.errorSubs = null;

    // 1. Buscamos el token usando tu método seguro
    const token = this.authService.obtenerToken(); 

    if (token) {
      // 2. Decodificamos para extraer la información
      const decodedToken: any = jwtDecode(token);
      
      // 3. Atrapamos el DNI (que está en la propiedad 'sub')
      const dniUsuario = decodedToken.sub; 

      // 4. Hacemos la petición (el interceptor le inyecta el header en el camino)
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

  // --- LÓGICA DE FILTRADO Y ORDENAMIENTO (Reservas) ---
  aplicarFiltros(): void {
    let resultado = [...this.misReservas];

    if (this.filtroTexto.trim() !== '') {
      const texto = this.filtroTexto.toLowerCase();
      resultado = resultado.filter(r => r.actividadNombre.toLowerCase().includes(texto));
    }

    if (this.filtroEstado !== 'TODOS') {
      const isActivo = this.filtroEstado === 'ACTIVO';
      resultado = resultado.filter(r => r.activo === isActivo);
    }

    if (this.filtroPago !== 'TODOS') {
      resultado = resultado.filter(r => r.estadoPago === this.filtroPago);
    }

    resultado.sort((a, b) => {
      const fechaA = new Date(a.fechaHora).getTime();
      const fechaB = new Date(b.fechaHora).getTime();
      
      if (this.ordenFecha === 'DESC') {
        return fechaB - fechaA; 
      } else {
        return fechaA - fechaB; 
      }
    });

    this.reservasFiltradas = resultado;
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
    // Como ya traemos todos los datos en el DTO, no hace falta llamar al backend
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

    // TODO: Aquí deberás llamar a tu SuscripcionService para dar de baja. 
    // Por ahora, simulamos el éxito:
    this.mostrarToast(`La suscripción a ${this.subACancelar.actividad} fue dada de baja con éxito.`, 'success');
    
    this.cerrarModalCancelacionSub();
    // this.cargarSuscripciones(); // Para recargar la lista luego de cancelar
  }
}