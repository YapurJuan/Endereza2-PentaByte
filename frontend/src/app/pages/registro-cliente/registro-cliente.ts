import { Component } from '@angular/core';
import { Cliente } from '../../models/Cliente.model';
import { ClienteService } from '../../services/Cliente.service';
import { FormsModule, NgForm } from '@angular/forms'; 
import { CommonModule } from '@angular/common'; 
import { ToastrService } from 'ngx-toastr';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-registro-cliente',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './registro-cliente.html',
  styleUrls: ['./registro-cliente.css'] // Si borraste este archivo CSS antes, podés quitar esta línea
})
export class RegistroClienteComponent {
  
  nuevoCliente: Cliente = {
    persona: {
      nombre: '',
      apellido: '',
      dni: '',
      telefono: '', // (Nota: Si tu modelo Cliente te obliga a mandarlo, dejalo en blanco como acá)
      email: '',
      password: ''
    },
    obraSocial: '',
    breveHistorialClinico: '',
    edad: null
  };

  constructor(
    private clienteService: ClienteService, 
    private toastr: ToastrService,
    private router: Router
  ) {}

  onSubmit(formulario: NgForm) {
    
    // 1. Verificamos si el formulario es válido
    if (formulario.invalid) {
      console.log('El formulario tiene errores, no se envía la petición.');
      
      // TOAST DE ADVERTENCIA: Le avisa al usuario que revise los campos
      this.toastr.warning('Revisá los campos marcados en rojo antes de continuar.', 'Formulario Incompleto');
      
      Object.values(formulario.controls).forEach(control => {
        control.markAsTouched();
      });
      
      return; 
    }

    console.log('Formulario válido. Listo para enviar al backend de Endereza2:', this.nuevoCliente);
    
    // 2. Llamada real al backend
    this.clienteService.registrar(this.nuevoCliente).subscribe({
      next: (respuesta) => {
        // TOAST DE ÉXITO: Reemplaza al viejo alert()
        this.toastr.success('El registro se completo con exito.', '¡Registro Exitoso!');
        
        formulario.resetForm(); 

        this.router.navigate(['/login']);
      },
      error: (err) => {
        console.error('Error al registrar paciente:', err);
        
        // TOAST DE ERROR: Útil si el backend está caído o tira error
        this.toastr.error('Hubo un problema al intentar registrarse.', 'Error de Servidor');
      }
    });
  }
}