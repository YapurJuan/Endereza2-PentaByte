import { Component } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-actividad-form', //usar este formulario en otra página, vas a escribir <app-actividad-form></app-actividad-form>
  imports: [ReactiveFormsModule],
  templateUrl: './actividad-form.html',
  styleUrl: './actividad-form.css',
})
export class ActividadForm {}
