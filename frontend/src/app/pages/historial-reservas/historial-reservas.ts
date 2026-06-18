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
export interface ReservaListaDTO {
  id: number; 
  actividadNombre: string;
  fechaHora: string;
  estadoPago: string;
  activo: boolean;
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
    private authService : AuthService,
    private router: Router,
    private toastr: ToastrService, 
    private resenaService : ResenaService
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

    const token = this.authService.obtenerToken(); 

    if (token) {
      const decodedToken: any = jwtDecode(token);
      const dniUsuario = decodedToken.sub; 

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
    // <--- 2. FILTRAMOS DE ENTRADA: Solo mostramos las que NO tienen suscripción
    let resultado = this.misReservas.filter(r => !r.idSuscripcion);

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
        console.log(this.misReservas);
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

    // Llamamos al servicio de pagos especializado en suscripciones
    this.pagoService.generarLinkSuscripcion(id).subscribe({
      next: (respuestaMP: any) => {
        const linkDePago = respuestaMP.initPoint; 
        
        if (linkDePago) {
          window.location.href = linkDePago; // Saca al usuario hacia Mercado Pago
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

  // --- MODALES DE SUSCRIPCIONES Y TURNOS ASOCIADOS ---
  


  abrirModalDetalleSub(sub: SubsDetalles): void {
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
        this.cargarSuscripciones(); // Recargamos para que Angular actualice los estados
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
    
    // Si el año actual es mayor, o si es el mismo año pero el mes actual es mayor, ya finalizó.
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
    alert('Por favor, selecciona una calificación antes de publicar.');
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

}