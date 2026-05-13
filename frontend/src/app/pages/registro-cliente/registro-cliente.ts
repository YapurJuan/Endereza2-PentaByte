import { Component } from '@angular/core';
import { Cliente } from '../../models/Cliente.model';
import { ClienteService } from '../../services/Cliente.service';
import { FormsModule,NgForm } from '@angular/forms'; // 1. Importar esto
import { CommonModule } from '@angular/common'; // Opcional, pero útil

@Component({
  selector: 'app-registro-cliente',
  standalone: true, // Asegúrate de que esto sea true
  imports: [FormsModule, CommonModule],
  templateUrl: './registro-cliente.html',
  styleUrls: ['./registro-cliente.css']
})
export class RegistroClienteComponent {
  
  // Inicializamos el objeto vacío para que el HTML no tire error de "undefined"
  nuevoCliente: Cliente = {
    persona: {
      nombre: '',
      apellido: '',
      dni: '',
      telefono: '',
      email: '',
      password: ''
    },
    obraSocial: '',
    breveHistorialClinico: '',
    edad: null
  };

  constructor(private clienteService: ClienteService) {}

  // 3. El método ahora recibe el formulario y evalúa si es válido
  onSubmit(formulario: NgForm) {
    
    // Si el formulario no cumple las reglas (ej: menor de 15 años, contraseña débil, campos vacíos)
    if (formulario.invalid) {
      console.log('El formulario tiene errores, no se envía la petición.');
      
      // Esta línea hace que todos los campos "se toquen" automáticamente
      // Así se pintan en rojo todos los mensajes de error a la vez si el usuario quiso enviar el form vacío
      Object.values(formulario.controls).forEach(control => {
        control.markAsTouched();
      });
      
      return; // Corta la ejecución acá, no llama al servicio
    }

    // Si llega a esta línea, es porque el formulario está 100% perfecto
    console.log('Formulario válido. Listo para enviar al backend de Endereza2:', this.nuevoCliente);
    
    
    this.clienteService.registrar(this.nuevoCliente).subscribe({
      next: (respuesta) => {
        alert('¡Paciente registrado con éxito!');
        formulario.resetForm(); // Limpia el formulario después de guardar
      },
      error: (err) => {
        console.error('Error al registrar paciente:', err);
      }
    });
  
  }
}
