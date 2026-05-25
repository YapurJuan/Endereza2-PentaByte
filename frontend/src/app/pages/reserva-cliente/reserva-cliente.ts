// --- IMPORTACIONES ---
// Traigo las herramientas de Angular, el servicio para hablar con tu backend en Java,
// las alertas visuales (Toastr) y los módulos del calendario de Material.
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReservaService } from '../../services/reserva.service';
import { ToastrService } from 'ngx-toastr';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatNativeDateModule } from '@angular/material/core';
import { Router } from '@angular/router';

// --- CONFIGURACIÓN DEL COMPONENTE ---
@Component({
  selector: 'app-reserva-cliente',
  standalone: true, // Indica que no usa app.module.ts
  imports: [
    CommonModule, 
    FormsModule, 
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatNativeDateModule
  ],
  templateUrl: './reserva-cliente.html', // El HTML 
  styleUrls: ['./reserva-cliente.css']   // El CSS 
})
export class ReservaClienteComponent implements OnInit {
  
  // --- 1. VARIABLES DE ESTADO ---
  
  // Este es el objeto final que se le envia a Java (Spring Boot) cuando el usuario le dé a "Confirmar"
  reserva = { turnoId: '' };
  
  // Variables para la Actividad (Paso 1)
  actividadSeleccionadaId = ''; // Guarda el ID de la actividad elegida en el desplegable
  listaActividades: any[] = []; // Guarda todas las actividades que vienen de la base de datos

  // Variables para los Turnos y el Calendario (Pasos 2 y 3)
  turnosFiltrados: any[] = [];  // Guarda TODOS los turnos disponibles para la actividad elegida
  turnosDelDia: any[] = [];     // Guarda SOLO los turnos del día que el usuario tocó en el calendario
  turnoSeleccionado: any = null;// Guarda el turno específico (ej: 10:00) que el usuario clickeó para pintar el botón de rojo

  // --- 2. CONSTRUCTOR Y ARRANQUE ---

  // Inyectamos los servicios que necesitamos usar
  constructor(
    private reservaService: ReservaService, // Para hacer peticiones (GET, POST) a tu backend
    private toastr: ToastrService,           // Para mostrar los carteles verdes o rojos
    private router: Router
  ) {}

  // Se ejecuta automáticamente apenas carga la pantalla
  ngOnInit() {
    // Pedimos la lista de actividades (Pilates, Rehabilitación, etc.) para llenar el primer <select>
    this.reservaService.obtenerActividades().subscribe({
      next: (data) => {
        this.listaActividades = data; // Guardamos lo que responde Java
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

  // --- 3. LÓGICA DE INTERFAZ ---

  // Se ejecuta cuando el usuario cambia la actividad en el desplegable
  onActividadChange() {
    console.log('Actividad cambiada. ID seleccionado:', this.actividadSeleccionadaId);
    
    // Limpiamos todo para que no queden datos de la actividad anterior
    this.reserva.turnoId = ''; 
    this.turnosFiltrados = [];
    this.turnosDelDia = [];
    this.turnoSeleccionado = null;

    // Si realmente eligió una actividad válida
    if (this.actividadSeleccionadaId) {
      console.log('Buscando turnos en el backend para ID:', this.actividadSeleccionadaId);
      // Vamos a Java a buscar todos los turnos disponibles de esa actividad
      this.reservaService.obtenerTurnosPorActividad(this.actividadSeleccionadaId).subscribe({
        next: (turnos) => {
          console.log('Turnos recibidos del backend:', turnos);
          this.turnosFiltrados = turnos; // Guardamos los turnos
          if (this.turnosFiltrados.length === 0) {
            this.toastr.info('No hay turnos programados para esta actividad próximamente.', 'Sin turnos');
          }
        },
        error: (err) => {
          console.error('Error al traer los turnos filtrados:', err);
          this.toastr.error('No se pudieron cargar los turnos.', 'Error');
        }
      });
    }
  }

  // --- TRADUCTOR DE FECHAS DE JAVA A JAVASCRIPT ---
  // Función "parche" para que Angular entienda la fecha sin importar cómo se lo mande Spring Boot/MySQL
  private parsearFecha(fechaJava: any): Date {
    // Si Java la manda separada en números: [2026, 5, 24, 10, 0]
    if (Array.isArray(fechaJava)) {
      // Meses en JS empiezan en 0, por eso restamos 1 al mes
      return new Date(fechaJava[0], fechaJava[1] - 1, fechaJava[2], fechaJava[3] || 0, fechaJava[4] || 0);
    }
    // Si Java la manda como texto: "2026-05-24 10:00:00"
    if (typeof fechaJava === 'string') {
      // Cambiamos el espacio por una "T" para que navegadores estrictos (como Firefox) no se rompan
      return new Date(fechaJava.replace(' ', 'T'));
    }
    // Si ya viene bien armada
    return new Date(fechaJava);
  }

  // Se ejecuta cuando el usuario hace clic en un día del calendario
  // 1. MODIFICAMOS onFechaSeleccionada PARA AGREGAR EL TEXTO DEL DÍA
  onFechaSeleccionada(event: any) {
    const fechaElegida = event.value; 
    this.turnoSeleccionado = null;    
    this.reserva.turnoId = '';        

    if (!fechaElegida || !this.turnosFiltrados) {
      this.turnosDelDia = [];
      return;
    }

    const dias = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
    const meses = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];

    this.turnosDelDia = this.turnosFiltrados
      .filter(turno => {
        const fechaTurno = this.parsearFecha(turno.fechaHora); 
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
          ...turno, 
          horaFormateada: `${horas}:${minutos}`, 
          fechaTexto: fechaTexto, // Agregamos la fecha formateada
          cupo: turno.cuposDisponibles !== undefined ? turno.cuposDisponibles : turno.cupo // Aseguramos que exista la variable cupo
        };
      });
  }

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
  }

  // --- LÓGICA DEL CALENDARIO ---
  // Esta función le dice al calendario qué días pintar de negro (clickeables) y cuáles de gris (bloqueados)
  filtroFechasDisponibles = (d: Date | null): boolean => {
    const fechaCalendario = d || new Date();

    // Si la lista está vacía, bloqueamos todos los días del calendario
    if (!this.turnosFiltrados || this.turnosFiltrados.length === 0) {
      return false; 
    }

    // Revisamos si el día que el calendario está dibujando (fechaCalendario) coincide con algún turno de nuestra lista
    return this.turnosFiltrados.some(turno => {
      const fechaTurno = this.parsearFecha(turno.fechaHora);
      return fechaTurno.getFullYear() === fechaCalendario.getFullYear() &&
             fechaTurno.getMonth() === fechaCalendario.getMonth() &&
             fechaTurno.getDate() === fechaCalendario.getDate();
    });
  }

  // --- ENVÍO DE DATOS ---
  // 3. LA LÓGICA DE ENVÍO QUE ANTES ESTABA EN onSubmit
  enviarReserva() {
    const token = localStorage.getItem('token_endereza2');
    
    if (!token || token === 'null' || token === 'undefined') {
      this.toastr.error('Debes iniciar sesión para reservar.', 'Sesión Requerida');
      return;
    }

    this.reservaService.crearReserva(this.reserva).subscribe({
      next: (respuesta) => {
        const mensajeExito = respuesta?.mensaje || '¡Reserva confirmada con éxito!';
        this.toastr.success(mensajeExito, 'Excelente');
        this.router.navigate(['/historial-reservas']);
      },
      error: (err) => {
        let mensajeError = 'Hubo un problema al procesar la reserva.';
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
}