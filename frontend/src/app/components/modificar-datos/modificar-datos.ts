import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms'; 
import { CommonModule } from '@angular/common'; 
import { ToastrService } from 'ngx-toastr';
import { Router, RouterLink } from '@angular/router';
import { ClienteService } from '../../services/Cliente.service';
import { PersonaService } from '../../services/persona.service';
import { AuthService } from '../../services/auth.service';
import { jwtDecode } from 'jwt-decode';

@Component({
  selector: 'app-modificar-datos',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink],
  templateUrl: './modificar-datos.html',
  styleUrl: './modificar-datos.css'
})
export class ModificarDatos implements OnInit {
  
  // Estructura limpia alineada con tus DTOs de Spring
  perfil: any = {
    id: 0,
    fechaNacimiento: '',
    obraSocial: '',
    historialClinico: '',
    persona: { id: 0, nombre: '', apellido: '', dni: '', email: '', telefono: '' }
  };

  esCliente: boolean = false;
  usuarioLogueadoDni!: string; // Lo usamos solo para ir a buscar los datos
  fechaMaxima: string = '';

  constructor(
    private authService: AuthService,
    private clienteService: ClienteService,
    private personaService: PersonaService,
    private toastr: ToastrService,
    private router: Router
  ) {}

  ngOnInit() {
    this.calcularFechaMaxima();
    this.obtenerDatosSesionReal();
  }

  calcularFechaMaxima() {
    const hoy = new Date();
    const anioMaximo = hoy.getFullYear() - 15;
    const mes = (hoy.getMonth() + 1).toString().padStart(2, '0');
    const dia = hoy.getDate().toString().padStart(2, '0');
    this.fechaMaxima = `${anioMaximo}-${mes}-${dia}`;
  }

  obtenerDatosSesionReal() {
    if (!this.authService.estaLogueado()) {
      this.router.navigate(['/login']);
      return;
    }

    try {
      this.esCliente = this.authService.tieneRol('ROL_CLIENTE');
      const token = this.authService.obtenerToken();
      if (token) {
        const decodedToken: any = jwtDecode(token);
        this.usuarioLogueadoDni = decodedToken.sub; // Sacamos el DNI del token
      }

      this.cargarDatosFormulario();
    } catch (error) {
      this.router.navigate(['/login']);
    }
  }

  cargarDatosFormulario() {
    if (this.esCliente) {
      // Buscamos por DNI para traer toda la info con sus IDs reales de la BD
      this.clienteService.obtenerPorDni(this.usuarioLogueadoDni).subscribe({
        next: (data) => {
          this.perfil = data; // Al mapear esto, this.perfil.id y this.perfil.persona.id ya tienen sus valores reales
        },
        error: () => this.toastr.error('No se pudieron recuperar tus datos de paciente.', 'Error')
      });
    } else {
      this.personaService.obtenerPorDni(this.usuarioLogueadoDni).subscribe({
        next: (data) => {
          this.perfil.persona = data; // Al mapear esto, this.perfil.persona.id ya tiene su valor real
        },
        error: () => this.toastr.error('No se pudieron recuperar tus datos personales.', 'Error')
      });
    }
  }

  onSubmit(formulario: NgForm) {
    if (formulario.invalid) {
      this.toastr.warning('Por favor, revisá los campos marcados en rojo.', 'Formulario Incompleto');
      return;
    }

    if (this.esCliente) {
      const fechaElegida = new Date(this.perfil.fechaNacimiento);
      const limitePermitido = new Date(this.fechaMaxima);
      if (fechaElegida > limitePermitido) {
        this.toastr.error('Debes tener al menos 15 años para atenderte en el centro.', 'Edad Insuficiente');
        return;
      }

      // ✨ ¡ACÁ ESTÁ EL CAMBIO! Mandamos el ID real que vino de la base de datos
      const idClienteReal = this.perfil.id; 
      
      this.clienteService.modificar(idClienteReal, this.perfil).subscribe({
        next: () => {
          this.toastr.success('Tus datos de perfil se actualizaron correctamente.', '¡Cambios Guardados!');
          this.router.navigate(['/perfil']);
        },
        error: (err) => this.manejarErroresBackend(err)
      });
    } else {
      // ✨ ¡ACÁ TAMBIÉN! Mandamos el ID de la persona real que vino de la base de datos
      const idPersonaReal = this.perfil.persona.id;

      this.personaService.modificar(idPersonaReal, this.perfil.persona).subscribe({
        next: () => {
          this.toastr.success('Tus datos personales se actualizaron correctamente.', '¡Cambios Guardados!');
          this.router.navigate(['/perfil']);
        },
        error: (err) => this.manejarErroresBackend(err)
      });
    }
  }

  manejarErroresBackend(err: any) {
    console.error('Error completo del backend:', err); // Clave mirar la consola (F12) para ver qué llegó

    let errorAMostrar = 'Ocurrió un error inesperado al procesar la solicitud.';

    // 1. Si el backend devolvió el mapa estructurado { "error": "mensaje" }
    if (err.error && typeof err.error === 'object' && err.error.error) {
      errorAMostrar = err.error.error;
    } 
    // 2. Si el backend devolvió un texto plano o un JSON sin parsear
    else if (err.error && typeof err.error === 'string') {
      try {
        const parsed = JSON.parse(err.error);
        errorAMostrar = parsed.error || err.error;
      } catch (e) {
        errorAMostrar = err.error; // Si no es JSON, es el texto limpio
      }
    }

    // 3. Lo mostramos en pantalla sin "Http failure" molestos
    this.toastr.error(errorAMostrar, 'Error');
  }
}
