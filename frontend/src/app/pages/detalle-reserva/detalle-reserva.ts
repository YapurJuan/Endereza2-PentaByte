import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { QRCodeComponent } from 'angularx-qrcode'; // <--- CAMBIADO AQUÍ
import { ReservaService } from '../../services/reserva.service';
import { ReservaDetalle } from '../../models/reserva-detalle';

@Component({
  selector: 'app-detalle-reserva',
  standalone: true,
  imports: [CommonModule, QRCodeComponent], // <--- CAMBIADO AQUÍ
  templateUrl: './detalle-reserva.html',
  styleUrls: ['./detalle-reserva.css'] // <--- LIMPIADO EL ERROR DEL npm install
})
export class DetalleReservaComponent implements OnInit {
  reserva!: ReservaDetalle;
  loading: boolean = true;

  constructor(
    private route: ActivatedRoute,
    private reservaService: ReservaService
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
}