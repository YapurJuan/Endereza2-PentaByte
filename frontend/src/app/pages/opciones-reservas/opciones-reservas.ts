import { Component } from '@angular/core';
import { RouterModule } from '@angular/router'; // <-- EL IMPORT CLAVE
import { CommonModule } from '@angular/common'; // <-- ¡Acá está la magia!
@Component({
  selector: 'app-opciones-reservas',
  standalone: true,
  imports: [CommonModule, RouterModule], // <-- AGREGADO ACÁ
  templateUrl: './opciones-reservas.html'
})
export class OpcionesReservas {}
