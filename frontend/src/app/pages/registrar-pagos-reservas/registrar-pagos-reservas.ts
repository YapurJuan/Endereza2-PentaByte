import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReservaService } from '../../services/reserva.service'; 
import { ToastrService } from 'ngx-toastr';
import Swal from 'sweetalert2';
export interface PendienteDTO {
  id: number;
  actividad: string;
  fecha: string;
  monto: number;
}

@Component({
  selector: 'app-registrar-pagos-reservas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './registrar-pagos-reservas.html',
  styleUrl: './registrar-pagos-reservas.css'
})
export class RegistrarPagosReservas { // 👈 Sin la palabra Component

  dniBusqueda: string = '';
  listaPendientes: PendienteDTO[] = [];

  constructor(
    private reservaService : ReservaService,
    private toastr: ToastrService

  ) {}

  buscarPorDni() {
    if (!this.dniBusqueda.trim()) {
      this.toastr.warning('Por favor, ingresá un DNI válido.');
      return;
    }

    this.reservaService.obtenerPendientesPorDni(this.dniBusqueda).subscribe({
      next: (data: PendienteDTO[]) => {
        this.listaPendientes = data;
      },
      error: (err) => {
        const mensajeError = err.error?.error || 'No se pudieron recuperar las reservas.';
        this.toastr.warning(mensajeError);
        this.listaPendientes = [];
      }
    });
  }

  registrarPago(idReserva: number) {
    Swal.fire({
      title: '¿Confirmar pago?',
      text: '¿Estás seguro de que querés registrar este pago en el sistema?',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#16a34a', // Verde estilo Tailwind para aceptar
      cancelButtonColor: '#dc2626',  // Rojo estilo Tailwind para cancelar
      confirmButtonText: 'Sí, registrar',
      cancelButtonText: 'Cancelar'
    }).then((result: any) => {
      
      // Si el usuario hace clic en el botón verde ("Sí, registrar")
      if (result.isConfirmed) {
        this.reservaService.registrarPagoReserva(idReserva).subscribe({
          next: (res) => {
            this.toastr.success('El pago se guardó correctamente.', '¡Pago Registrado!');
            this.buscarPorDni(); 
          },
          error: (err) => {
            const mensajeError = err.error?.error || 'Ocurrió un error al intentar registrar el pago.';
            this.toastr.error(mensajeError, 'Error al pagar');
          }
        });
      }
    });
  }
  
}