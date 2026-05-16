import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { QRCodeComponent } from 'angularx-qrcode'; 
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { FormsModule } from '@angular/forms'; 
import { ReservaService } from '../../services/reserva.service';
import { ReservaDetalle } from '../../models/reserva-detalle';

@Component({
  selector: 'app-detalle-reserva',
  standalone: true,
  imports: [CommonModule, QRCodeComponent, MatSnackBarModule, FormsModule], 
  templateUrl: './detalle-reserva.html',
  styleUrls: ['./detalle-reserva.css'] 
})
export class DetalleReservaComponent implements OnInit {
  reserva!: ReservaDetalle;
  loading: boolean = true;
  
  // Guarda la opción seleccionada del menú desplegable ('CREDITO' o 'DINERO')
  tipoElegido: string = 'CREDITO'; 

  constructor(
    private route: ActivatedRoute,
    private router: Router, 
    private reservaService: ReservaService,
    private snackBar: MatSnackBar 
  ) { }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    if (id) {
      this.reservaService.obtenerDetalle(id).subscribe({
        next: (data) => {
          this.reserva = data;
          this.loading = false;
        },
        error: (err) => {
          console.error('Error al traer la reserva', err);
          this.loading = false;
        }
      });
    }
  }

  ejecutarCancelacion(): void {
    const seguro = window.confirm('¿Estás seguro de que querés cancelar esta reserva?');
    
    if (seguro && this.reserva) {
      this.reservaService.cancelarReserva(this.reserva.id, this.tipoElegido).subscribe({
        next: (response) => {
          this.snackBar.open(response.message || 'Reserva cancelada con éxito', 'Cerrar', {
            duration: 4000, 
            horizontalPosition: 'center',
            verticalPosition: 'bottom',
            panelClass: ['snackbar-exito'] 
          });
          
          this.router.navigate(['/']); 
        },
        error: (err) => {
          this.snackBar.open(err.error?.message || 'Error al cancelar la reserva', 'Cerrar', {
            duration: 4000,
            horizontalPosition: 'center',
            verticalPosition: 'bottom',
            panelClass: ['snackbar-error'] 
          });
        }
      });
    }
  }
}