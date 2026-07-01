import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; 
import { Router } from '@angular/router'; 
import { ReservaService } from '../../services/reserva.service'; 
import { PagoService } from '../../services/pago.service'; 
import { ToastrService } from 'ngx-toastr';
import { SuscripcionService, SubsDetalles } from '../../services/suscripcion.service'; 
import { AuthService } from '../../services/auth.service';
import { jwtDecode } from 'jwt-decode';
import { ResenaService,PublicarResenaDTO } from '../../services/reseña.service';

// 👇 AQUÍ ESTÁ EL CAMBIO: Importación de la librería para generar el QR 👇
import { QRCodeComponent } from 'angularx-qrcode'; 

export interface ReservaListaDTO {
  id: number; 
  actividadNombre: string;
  fechaHora: string;
  estadoPago: string;
  activo: boolean;
  cancelada?: boolean; 
  idSuscripcion?: number; // <--- 1. AGREGAMOS ESTO PARA SABER SI ES DE UN ABONO
  asistio : boolean;
}

export interface ReservaDetalleDTO {
  id: number;
  actividadNombre: string;
  salaNombre: string;
  fechaHora: string;
  estadoPago: string;
  qrData: string | null;
  activo: boolean;
  asistio : boolean;
}

@Component({
  selector: 'app-historial-reservas',
  standalone: true,
  // 👇 AQUÍ ESTÁ EL CAMBIO: Se agrega QRCodeComponent a los imports 👇
  imports: [CommonModule, FormsModule, QRCodeComponent], 
  templateUrl: './historial-reservas.html',
  styleUrls: ['./historial-reservas.css']
})
export class HistorialReservasComponent implements OnInit {
  
  vistaActual: 'reservas' | 'suscripciones' = 'reservas';

  misReservas: ReservaListaDTO[] = [];
  reservasFiltradas: ReservaListaDTO[] = []; 
  cargando: boolean = true;
  errorMensaje: string | null = null;
  cargandoModal: boolean = false; 

  misSuscripciones: SubsDetalles[] = [];
  cargandoSubs: boolean = true;
  errorSubs: string | null = null;
  subSeleccionada: SubsDetalles | null = null;
  subACancelar: SubsDetalles | null = null;

  filtroTexto: string = '';
  filtroEstado: string = 'TODOS'; 
  filtroPago: string = 'TODOS';
  filtroCancelacion: string = 'VIGENTES';  
  ordenFecha: string = 'DESC';    
  filtrosVisibles: boolean = false;
  filtroAsistencia: string = 'TODOS';


  reservaACancelar: number | null = null;
  estadoPagoACancelar: string = '';
  tipoReembolsoSeleccionado: string = 'SIN_REEMBOLSO';
  cumpleAnticipacion: boolean = true;
  reservaSeleccionada: ReservaDetalleDTO | null = null;
  modalFormularioResenaVisible: boolean = false; // Controla el *ngIf del modal en el HTML
  reservaParaEvaluar: any = null;                // Guarda la reserva que el usuario va a calificar

  // Propiedades opcionales para capturar los datos del formulario de reseña
  puntajeSeleccionado: number = 0;
  estrellas: number[] = [1, 2, 3, 4, 5]; // Array para renderizar las 5 estrellas
  puntajeHover: number = 0;        // Puntuación temporal al pasar el mouse
  comentarioResena: string = '';
  toastVisible: boolean = false;
  toastMensaje: string = '';
  toastTipo: 'success' | 'error' | 'info' = 'info';
  private toastTimeout: any;
  modalResenaVisible: boolean = false;
  reservaParaResenar: any = null;
  // 👇 CONSTRUCTOR COMBINADO: Todos los servicios inyectados juntos 👇
  constructor(
    private reservaService: ReservaService,
    private suscripcionService: SuscripcionService, 
    private pagoService: PagoService,
    private authService: AuthService,
    private router: Router,
    private toastr: ToastrService, 
    private resenaService : ResenaService
  ) {}

  ngOnInit(): void {
    this.cargarHistorial();
    this.cargarSuscripciones();
  }

  toggleFiltros(): void {
    this.filtrosVisibles = !this.filtrosVisibles;
  }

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

  aplicarFiltros() {
    let resultado = this.misReservas.filter(reserva => {
      if (reserva.idSuscripcion) return false;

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
        coincideCancelacion = reserva.activo === false && !reserva.cancelada;
      }

      // 👇 NUEVA LÓGICA DE ASISTENCIA 👇
      let coincideAsistencia = true;
      if (this.filtroAsistencia === 'ASISTIO') {
        coincideAsistencia = reserva.asistio === true;
      } else if (this.filtroAsistencia === 'NO_ASISTIO') {
        coincideAsistencia = reserva.asistio !== true; // Captura false o undefined
      }

      // Agregamos coincideAsistencia al return final
      return coincideTexto && coincidePago && coincideCancelacion && coincideAsistencia;
    });
      
    // (Aquí sigue tu código de ordenamiento por fecha intacto...)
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
    console.log('✅ Botón Ver Detalle presionado. ID:', id);
    this.cargandoModal = true; 
    
    this.reservaService.obtenerDetalleReserva(id).subscribe({
      next: (detalle: any) => {
        console.log('✅ Datos recibidos del backend:', detalle);
        this.cargandoModal = false;
        this.reservaSeleccionada = detalle; 
      },
      error: (err) => {
        this.cargandoModal = false;
        console.error('❌ Error al obtener detalle:', err);
        this.mostrarToast('No tienes permisos o la reserva no existe.', 'error');
      }
    });
  }

  cerrarModalDetalle(): void {
    this.reservaSeleccionada = null;
  }
  abrirModalReseña(id: number): void {

      
    
  }

  cerrarModalReseña(): void {
    
  }
  pagarReserva(reservaId: number): void {
    this.cargando = true; 
    this.pagoService.generarLinkPago(reservaId).subscribe({
      next: (respuestaMP: any) => {
        const linkDePago = respuestaMP.initPoint; 
        if (linkDePago) {
          window.location.href = linkDePago; 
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
  
  pagarSuscripcion(id: number): void {
    this.cargando = true; 
    this.mostrarToast('Redirigiendo a la pasarela de pago para abonar tu suscripción...', 'info');

    this.pagoService.generarLinkSuscripcion(id).subscribe({
      next: (respuestaMP: any) => {
        const linkDePago = respuestaMP.initPoint; 
        if (linkDePago) {
          window.location.href = linkDePago; 
        } else {
          this.cargando = false;
          this.toastr.error('Mercado Pago no devolvió el enlace de la suscripción.', 'Error'); 
        }
      },
      error: (err) => {
        this.cargando = false;
        console.error('🕵️‍♂️ ERROR DETALLADO DE MP EN ABONOS:', err);
        this.toastr.error('Falló la conexión para pagar el abono mensual.', 'Error');
      }
    });
  }

  abrirModalCancelacion(reserva: ReservaListaDTO): void {
    console.log('Botón Cancelar presionado. Reserva:', reserva);

    // 1. Convertimos la fecha de la reserva asegurándonos de incluir la hora exacta
    let fechaReserva = new Date(reserva.fechaHora);
    if (isNaN(fechaReserva.getTime())) {
      const partes = String(reserva.fechaHora).split(/[\s/:-]/); 
      if (partes.length >= 3) {
        const dia = parseInt(partes[0], 10);
        const mes = parseInt(partes[1], 10) - 1;
        const anio = parseInt(partes[2], 10);
        const horas = partes[3] ? parseInt(partes[3], 10) : 0;
        const minutos = partes[4] ? parseInt(partes[4], 10) : 0;
        // Ahora sí armamos la fecha con su hora y minuto
        fechaReserva = new Date(anio, mes, dia, horas, minutos);
      }
    }

    const ahora = new Date();

    // 1: ¿Ya asistio?
    if (reserva.asistio) {
      this.mostrarToast('No puedes cancelar una reserva a la que ya asististe.', 'error');
      return; // Cortamos la ejecución acá, el modal no se abre
    }

    // 2: ¿El turno ya paso?
    if (fechaReserva.getTime() < ahora.getTime()) {
      this.mostrarToast('No puedes cancelar un turno que ya pasó.', 'error');
      return; // Cortamos la ejecución acá
    }

    // 2.1: sigo con la logica anterior
    this.reservaACancelar = reserva.id;
    this.estadoPagoACancelar = reserva.estadoPago; 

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

  mostrarToast(mensaje: string, tipo: 'success' | 'error' | 'info' = 'info'): void {
    this.toastMensaje = mensaje;
    this.toastTipo = tipo;
    this.toastVisible = true;
    if (this.toastTimeout) clearTimeout(this.toastTimeout);
    this.toastTimeout = setTimeout(() => { this.toastVisible = false; }, 3500);
  }

  abrirModalDetalleSub(sub: SubsDetalles): void {
    console.log('✅ Abriendo detalle de abono:', sub);
    this.subSeleccionada = sub;
  }
  
  cerrarModalDetalleSub(): void {
    this.subSeleccionada = null;
  }

  obtenerTurnosDeSub(subId: number): ReservaListaDTO[] {
    return this.misReservas.filter(r => r.idSuscripcion === subId);
  }

  abrirModalCancelacionSub(sub: SubsDetalles): void {
    this.subACancelar = sub;
  }
  
  cerrarModalCancelacionSub(): void {
    this.subACancelar = null;
  }
  
  confirmarCancelacionSub(): void {
    if (!this.subACancelar) return;

    this.cargandoSubs = true;

    this.suscripcionService.cancelarSuscripcion(this.subACancelar.id).subscribe({
      next: (respuesta) => {
        this.mostrarToast(respuesta.mensaje || `El abono de ${this.subACancelar!.actividad} fue dado de baja.`, 'success');
        this.cerrarModalCancelacionSub();
        this.cargarSuscripciones(); 
        this.cargarHistorial();     
      },
      error: (err) => {
        this.cargandoSubs = false;
        console.error('Error al cancelar la suscripción:', err);
        this.mostrarToast('No se pudo cancelar el abono. Inténtalo más tarde.', 'error');
        this.cerrarModalCancelacionSub();
      }
    });
  }

  esSuscripcionFinalizada(fechaInicio: string): boolean {
    if (!fechaInicio) return false;
    const fechaSub = new Date(fechaInicio);
    const hoy = new Date();
    return (hoy.getFullYear() > fechaSub.getFullYear()) || 
           (hoy.getFullYear() === fechaSub.getFullYear() && hoy.getMonth() > fechaSub.getMonth());
  }
  /**
   * Método nuevo para manejar el click de "Dejar Reseña"
   */
  abrirModalResena(reserva: any): void {
    this.reservaParaEvaluar = reserva;
    this.modalFormularioResenaVisible = true;
  
    // Reiniciamos los campos del formulario por si abre otra reseña después
    this.puntajeSeleccionado = 0;
    this.comentarioResena = '';
    
    console.log('Abriendo formulario de reseña para la actividad:', reserva.actividadNombre);
  }

  /**
   * Método para cerrar el modal de la reseña
   */
  cerrarModalResena(): void {
    this.modalFormularioResenaVisible = false;
    this.reservaParaEvaluar = null;
    this.puntajeSeleccionado = 0;
    this.comentarioResena = '';
  }

  enviarResena(): void {
  if (this.puntajeSeleccionado === 0) {
    this.toastr.error('Por favor, selecciona una calificación antes de publicar.');
    return;
  }

  // Armamos el cuerpo exacto sin depender de variables de sesión o Auth
  const bodyResena: PublicarResenaDTO = {
    idReserva: this.reservaParaEvaluar.id, // El ID que llegó de la tarjeta al hacer click
    valoracion: this.puntajeSeleccionado,
    descripcion: this.comentarioResena.trim() || undefined
  };

  // Disparamos la petición limpiamente
  this.resenaService.publicarResena(bodyResena).subscribe({
    next: (response) => {
      console.log('Reseña guardada:', response);
      this.cerrarModalResena();
      this.mostrarToast('¡Tu reseña fue publicada con éxito! Gracias.', 'success');    },
    error: (err) => {
      console.error('Error:', err);
      this.mostrarToast('Hubo un problema al guardar la reseña. Inténtalo de nuevo.', 'error');    }
  });
}

  // Guarda la calificación cuando el usuario hace click en una estrella
  seleccionarPuntaje(valor: number): void {
    this.puntajeSeleccionado = valor;
  }

  // Cambia el estado visual temporal al pasar el mouse
  manejarHover(valor: number): void {
    this.puntajeHover = valor;
  }

  // Limpia el estado temporal cuando el mouse sale de la zona de estrellas
  limpiarHover(): void {
    this.puntajeHover = 0;
  }

  obtenerEstadoAsistencia(reserva: ReservaListaDTO): string {
  if (reserva.asistio) {
    return 'Presente';
  }
  
  // Convertimos la fecha de la reserva para compararla con hoy
  const fechaReserva = new Date(reserva.fechaHora);
  const ahora = new Date();

  // Si la fecha ya pasó y asistio sigue siendo false
  if (fechaReserva.getTime() < ahora.getTime() && reserva.asistio === false) {
    return 'Ausente';
  }

  // Si la fecha todavía no pasó (es a futuro)
  return 'Pendiente';
}

esReservaFutura(fechaReserva: string | Date): boolean {
  if (!fechaReserva) return false;
  
  const hoy = new Date();
  const fecha = new Date(fechaReserva);
  
  // Devuelve true si la fecha de la reserva es mayor a la fecha actual (es en el futuro)
  return fecha.getTime() > hoy.getTime();
}

}