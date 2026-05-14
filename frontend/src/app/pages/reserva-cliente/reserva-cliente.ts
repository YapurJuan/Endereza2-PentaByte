import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReservaService } from '../../services/reserva.service';
import { ToastrService } from 'ngx-toastr'; // <-- 1. Importamos el servicio de Toasts

@Component({
  selector: 'app-reserva-cliente',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reserva-cliente.html',
  styleUrls: ['./reserva-cliente.css']
})
export class ReservaClienteComponent implements OnInit {
  
  // Lo único que se enviará al backend
  reserva = { turnoId: '' };
  
  // Variables para manejar la interfaz
  actividadSeleccionadaId = ''; 
  listaActividades: any[] = []; 
  turnosFiltrados: any[] = [];   

  // 2. Inyectamos ToastrService en el constructor junto a tu servicio
  constructor(
    private reservaService: ReservaService,
    private toastr: ToastrService 
  ) {}

  ngOnInit() {
    this.reservaService.obtenerActividades().subscribe({
      next: (data) => {
        this.listaActividades = data;
      },
      error: (err) => console.error('Error al cargar actividades desde Java:', err)
    });
  }

  onActividadChange() {
    this.reserva.turnoId = ''; 
    this.turnosFiltrados = [];

    if (this.actividadSeleccionadaId) {
      this.reservaService.obtenerTurnosPorActividad(this.actividadSeleccionadaId).subscribe({
        next: (turnos) => {
          this.turnosFiltrados = turnos;
        },
        error: (err) => {
          console.error('Error al traer los turnos filtrados:', err);
          this.toastr.error('No se pudieron cargar los turnos.', 'Error');
        }
      });
    }
  }

  onSubmit() {
    this.reservaService.crearReserva(this.reserva).subscribe({
      next: (respuesta) => {
        // 3. Toast verde para el éxito (Lee el mensaje que mande tu backend)
        const mensajeExito = respuesta?.mensaje || '¡Reserva confirmada con éxito!';
        this.toastr.success(mensajeExito, 'Excelente');
      },
      error: (err) => {
        console.error(err);
        
        // 4. Toast rojo capturando tu RuntimeException ("Ya tienes una reserva...", "No hay cupos", etc.)
        const mensajeError = err.error?.error || err.error || 'Hubo un problema al procesar la reserva.';
        this.toastr.error(mensajeError, 'Error en la reserva');
      }
    });
  }
}