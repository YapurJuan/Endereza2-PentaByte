import { Component, OnInit} from '@angular/core';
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
export class RegistroClienteComponent implements OnInit{
  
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
    // Reemplazamos 'edad: null' por 'fechaNacimiento: '''
    fechaNacimiento: ''
  };

  // 1 Confirmar clave. NUEVAS VARIABLES PARA LAS CONTRASEÑAS ✨
  confirmarPassword: string = '';
  mostrarContrasena: boolean = false;
  mostrarConfirmacion: boolean = false;

  // Creamos la variable que bloqueará el calendario
  fechaMaxima: string = '';

  // Para controlar si el email ya existe en la Base de Datos
  emailExistente: boolean = false;
  dniExistente: boolean = false;

  constructor(
    private clienteService: ClienteService, 
    private toastr: ToastrService,
    private router: Router
  ) {}

  // Función que se ejecuta al cargar la pantalla
  ngOnInit() {
    const hoy = new Date();
    // Restamos 15 años al año actual
    const anioMaximo = hoy.getFullYear() - 15;
    
    // Formateamos mes y día para que siempre tengan 2 dígitos (ej: "05" en vez de "5")
    const mes = (hoy.getMonth() + 1).toString().padStart(2, '0');
    const dia = hoy.getDate().toString().padStart(2, '0');

    // Armamos el formato estándar YYYY-MM-DD que requiere HTML
    this.fechaMaxima = `${anioMaximo}-${mes}-${dia}`;
  }

  onSubmit(formulario: NgForm) {

    // VALIDACIÓN FRONTEND: confirmacion de contraseñas
    if (this.nuevoCliente.persona.password !== this.confirmarPassword) {
      this.toastr.error('Las contraseñas no coinciden. Por favor, reviselas.', 'Error de Contraseña');
      return;
    }

    // VALIDACIÓN FRONTEND: Edad (Por si el usuario escribe a mano burlando el calendario)
    const fechaElegida = new Date(this.nuevoCliente.fechaNacimiento);
    const limitePermitido = new Date(this.fechaMaxima);
    
    if (fechaElegida > limitePermitido) {
      this.toastr.error('Debes tener al menos 15 años para poder registrarte.', 'Edad Insuficiente');
      // Forzamos el error en el formulario para que se pinte de rojo
      formulario.controls['fechaNacimiento'].setErrors({'menorDeEdad': true});
      return;
    }
    
    // 1. Verificamos si el formulario es válido
    if (formulario.invalid) {
      // TOAST DE ADVERTENCIA: Le avisa al usuario que revise los campos
      this.toastr.warning('Revisá los campos marcados en rojo antes de continuar.', 'Error en el Registro');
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
        this.toastr.success('El registro se completó con éxito.', '¡Registro Exitoso!');
        formulario.resetForm(); 
        this.router.navigate(['/home']);
      },
      error: (err) => {
        console.error('Error al registrar paciente:', err);
        
        // Pasamos el error a texto en minúsculas para buscar palabras clave
        const mensajeError = JSON.stringify(err.error).toLowerCase();

        // VALIDACIÓN BACKEND: DNI o Email duplicado
        if (err.status === 400 || err.status === 409) {
          
          if (mensajeError.includes('dni')) {
            this.dniExistente = true;
            this.toastr.error('El DNI ingresado ya está registrado en nuestro sistema.', 'DNI Registrado');
          } 
          else if (mensajeError.includes('email') || mensajeError.includes('correo')) {
            this.emailExistente = true;
            this.toastr.error('El email ingresado ya está registrado en nuestro sistema.', 'Email Registrado');
          } 
          else {
            this.toastr.error('Verifique los datos ingresados.', 'Error en el Registro');
          }

        } else {
          this.toastr.error('Hubo un problema al intentar registrarte.', 'Error Servidor');
        }
      }
    });
  }
}