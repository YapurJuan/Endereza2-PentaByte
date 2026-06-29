import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ClienteService } from '../../services/Cliente.service';
import { AuthService } from '../../services/auth.service';
import { ToastrService } from 'ngx-toastr';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-baja-logica',
  standalone: true,
  templateUrl: './baja-cliente.html',
  styleUrls: ['./baja-cliente.css']
})
export class BajaLogicaComponent implements OnInit {

  // Declaramos la variable a nivel de clase para guardar el ID numérico
  clienteIdLogueado!: number; 

  constructor(
    private clienteService: ClienteService,
    private authService: AuthService,
    
    private router: Router,
    private toastr: ToastrService,
  ) {}

  // Este método se ejecuta automáticamente apenas carga el componente
  ngOnInit() {
    this.obtenerIdDesdeDni();
  }

  obtenerIdDesdeDni() {
    // 1. Obtenemos el DNI del token
    const dni = this.authService.obtenerDniUsuarioLogueado(); 
    
    if (dni) {
      // 2. Llamamos a tu endpoint existente para traer los datos del cliente
      this.clienteService.obtenerPorDni(dni).subscribe({
        next: (clienteData: any) => {
          // 3. Guardamos el ID real de la base de datos
          this.clienteIdLogueado = clienteData.id; 
        },
        error: () => {
          this.toastr.error('No se pudo cargar la información de tu cuenta.', 'Error');
        }
      });
    }
  }
eliminarCuenta() {
  if (!this.clienteIdLogueado) {
    this.toastr.warning('Cargando información, por favor aguardá un segundo.', 'Aviso');
    return;
  }

  // Lanzamos la pregunta en formato "Toast" con botones
  Swal.fire({
    icon: 'warning',
    title: '¿Seguro que querés darte de baja?',
    text: 'Perderás el acceso al sistema.',

    customClass: {
      title: 'leading-normal mt-4 mb-2' 
    },

    showConfirmButton: true,
    showCancelButton: true,
    confirmButtonColor: '#e30613',
    cancelButtonColor: '#6c757d',
    confirmButtonText: 'Sí, desactivar',
    cancelButtonText: 'Cancelar'
  }).then((result) => {
    
    // Si el usuario hace clic en "Sí, desactivar"
    if (result.isConfirmed) {
      
      this.clienteService.bajaLogica(this.clienteIdLogueado).subscribe({
        next: (respuesta: any) => {
          // Usamos tu ngx-toastr para avisar que la baja en la base de datos salió bien
          this.toastr.success(respuesta.mensaje || 'Cuenta desactivada con éxito', '¡Cuenta desactivada!');
          
          localStorage.clear();
          this.router.navigate(['/login']);
        },
        error: (err) => {
          const mensajeError = err.error?.error || 'Ocurrió un error al intentar eliminar la cuenta.';
          this.toastr.error(mensajeError, 'Operación denegada');
        }
      });
      
    }
  });
  }
}