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
  imports: [FormsModule, CommonModule, RouterModule, SolicitarRecuperacion], 
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class LoginComponent {
  mostrarOlvidarPassword: boolean = false;
  credenciales = {
    dni: '',
    password: ''
  };
  
  mensajeError = '';

  constructor(
    private authService: AuthService,
    public router: Router
  ) {}

  iniciarSesion() {
    this.mensajeError = '';

    this.authService.login(this.credenciales).subscribe({
      next: (respuesta) => {
        try {
          const tokenDecodificado: any = jwtDecode(respuesta.token);
          const roles: string[] = tokenDecodificado.roles || [];

          if (roles.includes('ROL_ADMIN')) {
            this.router.navigate(['/panel-admin'], { replaceUrl: true });        
          } else {
            this.router.navigate(['/home'], { replaceUrl: true });
          }

        } catch (error) {
          console.error('Error fatal al procesar el token en el login:', error);
          this.router.navigate(['/home']);
        }
      },
      error: (err) => {
        console.error('El Guardia nos rebotó:', err);
        this.mensajeError = 'DNI o contraseña incorrectos. Intente de nuevo.';
      }
    });
  }
}