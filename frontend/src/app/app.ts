import { Component, OnInit, inject } from '@angular/core';
import { RouterOutlet, Router } from '@angular/router';
import { NavbarComponent } from './components/navbar/navbar'; 
import { AuthService } from './services/auth.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NavbarComponent], 
  templateUrl: './app.html',
  styleUrls: ['./app.css']   
})
export class AppComponent implements OnInit {
  title = 'frontend';

  // Inyectamos los servicios necesarios
  private authService = inject(AuthService);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  ngOnInit() {
    // Configuramos un vigilante que revisa el token cada 1 minuto (60000 milisegundos)
    setInterval(() => {
      const token = this.authService.obtenerToken();
      
      // Si hay un token en el storage PERO ya expiró su tiempo de vida
      if (token && this.authService.tokenExpirado()) {
        
        // 1. Limpiamos el storage (matamos al zombie)
        this.authService.logout();
        
        // 2. Avisamos al usuario
        this.toastr.warning('Tu sesión ha expirado por inactividad. Por favor, volvé a ingresar.', 'Sesión cerrada');
        
        // 3. Lo mandamos al login para que empiece limpio
        this.router.navigate(['/login']);
      }
    }, 60000); 
  }
}