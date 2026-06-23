import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { jwtDecode } from 'jwt-decode';
import { SolicitarRecuperacion } from '../../components/generar-link-recuperacion/generar-link-recuperacion';

@Component({
  selector: 'app-login',
  standalone: true,
  // ¡Faltaba agregarlo en esta lista de acá abajo! 👇
  imports: [FormsModule, CommonModule, RouterModule, SolicitarRecuperacion], 
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class LoginComponent {
  mostrarOlvidarPassword: boolean = false;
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
        console.log('1. Token bruto recibido:', respuesta.token);
        
        try {
          // Decodificamos el token acá mismo en caliente
          const tokenDecodificado: any = jwtDecode(respuesta.token);
          console.log('2. Token decodificado en vivo:', tokenDecodificado);

          // Sacamos la lista de roles del token recién llegado
          const roles: string[] = tokenDecodificado.roles || [];
          console.log('3. Lista de roles extraída:', roles);

          // Hacemos el chequeo directo sobre la variable local
          if (roles.includes('ROL_ADMIN')) {
            console.log('4. ¡COINCIDENCIA DETECTADA! Redirigiendo a /panel-admin');
            this.router.navigate(['/panel-admin'], { replaceUrl: true });        
          } else {
            console.log('4. Usuario normal. Redirigiendo a /home');
            this.router.navigate(['/home'], { replaceUrl: true });
          }

        } catch (error) {
          console.error('Error fatal al procesar el token en el login:', error);
          this.router.navigate(['/home']);
        }
      },
      error: (err) => {
        console.error('El Guardia nos rebotó:', err);
        this.mensajeError = 'DNI o contraseña incorrectos. Intentá de nuevo.';
      }
    });
  }
}