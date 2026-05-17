import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, CommonModule], // Vital para leer los inputs del HTML
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class LoginComponent {
  // Esta "cajita" guardará lo que el usuario escriba en vivo
  credenciales = {
    dni: '',
    password: ''
  };
  
  // Para mostrar un cartel rojo si se equivocan
  mensajeError = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  iniciarSesion() {
    // Limpiamos el error previo si lo hubiera
    this.mensajeError = '';

    // Mandamos al cadete a hablar con Spring Boot
    this.authService.login(this.credenciales).subscribe({
      next: (respuesta) => {
        console.log('¡Pasaporte recibido!', respuesta);
        // Lo mandamos a la página principal (o a la lista de turnos)
        this.router.navigate(['/home'], { replaceUrl: true });
      },
      error: (err) => {
        console.error('El Guardia nos rebotó:', err);
        this.mensajeError = 'DNI o contraseña incorrectos. Intentá de nuevo.';
      }
    });
  }
}