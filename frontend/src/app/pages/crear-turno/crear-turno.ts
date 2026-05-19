import { Component } from '@angular/core';
import { TurnoFormComponent } from '../../components/turno-form/turno-form';

@Component({
  selector: 'app-crear-turno',
  standalone: true,
  imports: [TurnoFormComponent],
  templateUrl: './crear-turno.html',
  styleUrl: './crear-turno.css',
})
export class CrearTurno {}
