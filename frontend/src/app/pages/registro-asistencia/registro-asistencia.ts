import { Component } from '@angular/core';
import { CommonModule } from '@angular/common'; 
import { ZXingScannerModule } from '@zxing/ngx-scanner'; 

import { ReservaService } from '../../services/reserva.service';
import { ToastrService } from 'ngx-toastr'; 

@Component({
  selector: 'app-registro-asistencia',
  standalone: true, 
  imports: [CommonModule, ZXingScannerModule], 
  templateUrl: './registro-asistencia.html',
  styleUrls: ['./registro-asistencia.css']
})
export class RegistroAsistencia {
  
  procesando: boolean = false;

  constructor(
    private reservaService: ReservaService,
    private toastr: ToastrService
  ) { }

 onQrEscaneado(resultadoQr: string): void {
    if (this.procesando) return;
    this.procesando = true;

    this.reservaService.registrarAsistencia(resultadoQr).subscribe({
      next: (res: any) => {
        console.log('JSON recibido del servidor:', res);

        // 1. Detectamos si hay error: si la propiedad 'error' tiene contenido, es un fallo.
        // Si 'error' es null o undefined, asumimos que fue un éxito.
        if (res.error) {
          this.toastr.error(res.error, 'Atención');
        } else {
          // 2. Si no hubo error, mostramos el mensaje de éxito
          this.toastr.success(res.mensaje || 'Operación exitosa', 'Éxito');
        }
        
        this.reactivarEscaner();
      },
      error: (err) => {
        console.error('Error HTTP al registrar asistencia', err);
        // El servidor devolvió un error de nivel HTTP (como 400, 500)
        const mensajeError = err.error?.error || err.error?.mensaje || 'Error de conexión';
        this.toastr.error(mensajeError, 'Error del Sistema');
        this.reactivarEscaner();
      }
    });
  }

  private reactivarEscaner() {
    setTimeout(() => {
      this.procesando = false;
    }, 2500); 
  }
}