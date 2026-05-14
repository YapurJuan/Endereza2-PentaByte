import { Component } from '@angular/core';
import { ActividadForm } from '../../components/actividad-form/actividad-form';

@Component({
  selector: 'app-crear-actividad',
  imports: [ ActividadForm ],
  templateUrl: './crear-actividad.html',
  styleUrl: './crear-actividad.css',
})
export class CrearActividad {}
