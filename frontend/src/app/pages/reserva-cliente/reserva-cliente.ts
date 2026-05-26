// --- IMPORTACIONES ---
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReservaService } from '../../services/reserva.service';
import { PagoService } from '../../services/pago.service'; 
import { ToastrService } from 'ngx-toastr';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatNativeDateModule } from '@angular/material/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-reserva-cliente',
  standalone: true,
  imports: [
    CommonModule, 
    FormsModule, 
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatNativeDateModule
  ],
  templateUrl: './reserva-cliente.html',
  styleUrls: ['./reserva-cliente.css'] 
})
export class ReservaClienteComponent implements OnInit {
  
  // --- VARIABLES DE ESTADO ---
  reserva = { turnoId: '' };
  actividadSeleccionadaId = '';
  listaActividades: any[] = [];
  turnosFiltrados: any[] = []; 
  turnosDelDia: any[] = []; 
  turnoSeleccionado: any = null;
  cargando: boolean = false; // La usamos para bloquear el botón de pago

  // --- CONSTRUCTOR ---
  constructor(
<<<<<<< HEAD
    private reservaService: ReservaService,
    private pagoService: PagoService, 
    private toastr: ToastrService,
    private router: Router 
=======
    private reservaService: ReservaService, // Para hacer peticiones (GET, POST) a tu backend
    private toastr: ToastrService,           // Para mostrar los carteles verdes o rojos
    private router: Router
>>>>>>> feb8124895432370788aaaf40c2286926419fbe9
  ) {}

  ngOnInit() {
    this.reservaService.obtenerActividades().subscribe({
      next: (data) => {
        this.listaActividades = data;
        if (this.listaActividades.length === 0) {
          this.toastr.info('No hay actividades disponibles en este momento.', 'Aviso');
        }
      },
      error: (err) => {
        console.error('Error al cargar actividades desde Java:', err);
        this.toastr.error('No se pudieron cargar las actividades. Verificá tu conexión.', 'Error de Carga');
      }
    });
  }

  // --- LÓGICA DE INTERFAZ ---
  onActividadChange() {
    this.reserva.turnoId = ''; 
    this.turnosFiltrados = [];
    this.turnosDelDia = [];
    this.turnoSeleccionado = null;

    if (this.actividadSeleccionadaId) {
      this.reservaService.obtenerTurnosPorActividad(this.actividadSeleccionadaId).subscribe({
        next: (turnos) => {
          this.turnosFiltrados = turnos;
          if (this.turnosFiltrados.length === 0) {
            this.toastr.info('No hay turnos programados para esta actividad próximamente.', 'Sin turnos');
          }
        },
        error: (err) => {
          this.toastr.error('No se pudieron cargar los turnos.', 'Error');
        }
      });
    }
  }

  private parsearFecha(fechaJava: any): Date {
    if (Array.isArray(fechaJava)) {
      return new Date(fechaJava[0], fechaJava[1] - 1, fechaJava[2], fechaJava[3] || 0, fechaJava[4] || 0);
    }
    if (typeof fechaJava === 'string') {
      return new Date(fechaJava.replace(' ', 'T'));
    }
    return new Date(fechaJava);
  }

<<<<<<< HEAD
  onFechaSeleccionada(event: any) {
    const fechaElegida = event.value; 
    this.turnoSeleccionado = null; 
    this.reserva.turnoId = ''; 
=======
  // Se ejecuta cuando el usuario hace clic en un día del calendario
  // 1. MODIFICAMOS onFechaSeleccionada PARA AGREGAR EL TEXTO DEL DÍA
  onFechaSeleccionada(event: any) {
    const fechaElegida = event.value; 
    this.turnoSeleccionado = null;    
    this.reserva.turnoId = '';        
>>>>>>> feb8124895432370788aaaf40c2286926419fbe9

    if (!fechaElegida || !this.turnosFiltrados) {
      this.turnosDelDia = [];
      return;
    }

<<<<<<< HEAD
    this.turnosDelDia = this.turnosFiltrados
      .filter(turno => {
        const fechaTurno = this.parsearFecha(turno.fechaHora);
=======
    const dias = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
    const meses = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];

    this.turnosDelDia = this.turnosFiltrados
      .filter(turno => {
        const fechaTurno = this.parsearFecha(turno.fechaHora); 
>>>>>>> feb8124895432370788aaaf40c2286926419fbe9
        return fechaTurno.getFullYear() === fechaElegida.getFullYear() &&
               fechaTurno.getMonth() === fechaElegida.getMonth() &&
               fechaTurno.getDate() === fechaElegida.getDate();
      })
      .map(turno => {
        const fecha = this.parsearFecha(turno.fechaHora);
        const horas = fecha.getHours().toString().padStart(2, '0');
        const minutos = fecha.getMinutes().toString().padStart(2, '0');
        
        // Creamos un texto amigable para el día
        const diaNombre = dias[fecha.getDay()];
        const mesNombre = meses[fecha.getMonth()];
        const fechaTexto = `${diaNombre} ${fecha.getDate()} de ${mesNombre}`;
        
        return {
<<<<<<< HEAD
          ...turno,
          horaFormateada: `${horas}:${minutos}`
=======
          ...turno, 
          horaFormateada: `${horas}:${minutos}`, 
          fechaTexto: fechaTexto, // Agregamos la fecha formateada
          cupo: turno.cuposDisponibles !== undefined ? turno.cuposDisponibles : turno.cupo // Aseguramos que exista la variable cupo
>>>>>>> feb8124895432370788aaaf40c2286926419fbe9
        };
      });
  }

<<<<<<< HEAD
  seleccionarTurno(turno: any) {
    this.turnoSeleccionado = turno; 
    this.reserva.turnoId = turno.id; 
=======
  // 2. REEMPLAZAMOS seleccionarTurno y onSubmit POR ESTAS DOS FUNCIONES DIRECTAS
  reservarTurno(turno: any) {
    this.reserva.turnoId = turno.id;
    this.enviarReserva();
  }

  ingresarListaEspera(turno: any) {
    this.reserva.turnoId = turno.id;
    // Aquí puedes llamar a un endpoint distinto si tienes uno, 
    // o enviar un flag extra en tu objeto reserva. Por ahora mostramos un aviso.
    this.toastr.info('Te has anotado en la lista de espera para las ' + turno.horaFormateada, 'Lista de Espera');
    // this.reservaService.agregarListaEspera(this.reserva)...
>>>>>>> feb8124895432370788aaaf40c2286926419fbe9
  }

  filtroFechasDisponibles = (d: Date | null): boolean => {
    const fechaCalendario = d || new Date();

    if (!this.turnosFiltrados || this.turnosFiltrados.length === 0) {
      return false; 
    }

    return this.turnosFiltrados.some(turno => {
      const fechaTurno = this.parsearFecha(turno.fechaHora);
      return fechaTurno.getFullYear() === fechaCalendario.getFullYear() &&
             fechaTurno.getMonth() === fechaCalendario.getMonth() &&
             fechaTurno.getDate() === fechaCalendario.getDate();
    });
  }

<<<<<<< HEAD
  // --- ENVÍO DE DATOS (RESERVA + SALTO A MERCADO PAGO) ---
  onSubmit(quierePagarAhora: boolean) {
    const token = localStorage.getItem('token_endereza2'); 
=======
  // --- ENVÍO DE DATOS ---
  // 3. LA LÓGICA DE ENVÍO QUE ANTES ESTABA EN onSubmit
  enviarReserva() {
    const token = localStorage.getItem('token_endereza2');
>>>>>>> feb8124895432370788aaaf40c2286926419fbe9
    
    if (!token || token === 'null' || token === 'undefined') {
      this.toastr.error('Debes iniciar sesión para reservar.', 'Sesión Requerida');
      return;
    }

<<<<<<< HEAD
    this.cargando = true; // Bloqueamos el botón mientras procesamos

    this.reservaService.crearReserva(this.reserva).subscribe({
      next: (respuestaBackend: any) => {
        const idGenerado = respuestaBackend.reservaId;
        const mensajeExito = respuestaBackend?.mensaje || '¡Reserva confirmada con éxito!';
        
        if (quierePagarAhora) {
          this.toastr.info('Redirigiendo a Mercado Pago...', 'Aguardá un momento');
          
          this.pagoService.generarLinkPago(idGenerado).subscribe({
            next: (respuestaMP: any) => {
              // Obtenemos el link de pago que armó tu Java
              const linkDePago = respuestaMP.initPoint; 
              
              if (linkDePago) {
                window.location.href = linkDePago; // Salto directo a MP
              } else {
                this.cargando = false;
                this.toastr.error('Mercado Pago no generó el enlace de pago.', 'Error');
              }
            },
            error: (err: any) => {
              this.cargando = false;
              this.toastr.error('Falló la conexión con Mercado Pago.', 'Error');
            }
          });
        } else {
          this.cargando = false;
          this.toastr.success(mensajeExito, 'Excelente');
          this.router.navigate(['/mis-reservas']);
        }
      },
      error: (err) => {
        this.cargando = false; // Desbloqueamos si hay error
        let mensajeError = 'Hubo un problema al procesar la reserva.';
        
=======
    this.reservaService.crearReserva(this.reserva).subscribe({
      next: (respuesta) => {
        const mensajeExito = respuesta?.mensaje || '¡Reserva confirmada con éxito!';
        this.toastr.success(mensajeExito, 'Excelente');
        this.router.navigate(['/historial-reservas']);
      },
      error: (err) => {
        let mensajeError = 'Hubo un problema al procesar la reserva.';
>>>>>>> feb8124895432370788aaaf40c2286926419fbe9
        if (err.error && typeof err.error === 'string') {
          mensajeError = err.error;
        } else if (err.error?.mensaje) {
          mensajeError = err.error.mensaje;
        } else if (err.error?.error) {
          mensajeError = err.error.error;
        } else if (err.status === 403) {
          mensajeError = 'No tienes permiso para realizar esta acción. Verificá tu sesión.';
        }
        this.toastr.error(mensajeError, 'Error');
      }
    });
  }

  // --- LISTA DE ESPERA ---
  ingresarListaEspera() {
    const token = localStorage.getItem('token_endereza2');
    
    if (!token || token === 'null' || token === 'undefined') {
      this.toastr.error('Debes iniciar sesión para anotarte en la lista de espera.', 'Sesión Requerida');
      return;
    }

    this.reservaService.ingresarListaEspera(this.reserva).subscribe({
      next: (respuesta: any) => {
        const msj = respuesta?.mensaje || "¡Te agregamos a la lista de espera!";
        this.toastr.success(msj, 'Anotado');
        this.router.navigate(['/mis-reservas']);
      },
      error: (err) => {
        let msjErr = err.error?.mensaje || "No pudimos agregarte a la lista de espera.";
        this.toastr.error(msjErr, 'Error');
      }
    });
  }
}