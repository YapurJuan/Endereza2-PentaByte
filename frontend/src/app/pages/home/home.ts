import { Component } from '@angular/core';

@Component({
  selector: 'app-home',
  standalone: true, // <-- ¡Esto es obligatorio para que funcione con tus rutas actuales!
  imports: [],
  templateUrl: './home.html',
  styleUrls: ['./home.css'] // <-- Corregido a plural y con corchetes de arreglo
})
export class HomeComponent {
}