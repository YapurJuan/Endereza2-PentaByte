import { Component } from '@angular/core';
import { Cliente } from '../../models/Cliente.model';
import { ClienteService } from '../../services/Cliente.service';
import { FormsModule } from '@angular/forms'; // 1. Importar esto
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

  onSubmit() {
    // Enviamos el objeto completo al servicio
    this.clienteService.registrar(this.nuevoCliente).subscribe({
      next: (response) => {
        alert('¡Cliente registrado con éxito en Endereza2!');
        console.log(response);
      },
      error: (error) => {
        console.error('Error en el registro:', error);
      }
    });
  }
}
