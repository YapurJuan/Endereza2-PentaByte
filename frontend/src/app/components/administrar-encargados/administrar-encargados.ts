import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-administrar-encargados',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './administrar-encargados.html',
  styleUrl: './administrar-encargados.css',
})
export class AdministrarEncargados implements OnInit {
  encargados: any[] = [];
  
  mostrarFormularioAlta: boolean = false;
  dniBusqueda: string = '';
  estadoBusqueda: 'INICIAL' | 'ENCONTRADO' | 'NO_ENCONTRADO' = 'INICIAL';
  
  personaEncontrada: any = null;
  telefonoOpcional: string = '';

  mostrarModalBaja: boolean = false;
  dniParaBaja: string = '';

  mostrarModalTelefono: boolean = false;
  dniParaTelefono: string = '';
  nuevoTelefonoParaAsignar: string = '';

  // Creamos la variable que bloqueará el calendario
  fechaMaxima: string = '';

  emailExistente: boolean = false;
  
  nuevoEncargado: any = { 
    dni: '', nombre: '', apellido: '', email: '', fechaNacimiento: '', telefono: '' 
  };

  constructor(private http: HttpClient, private toastr: ToastrService) {}

  ngOnInit(): void {
    this.cargarEncargados();

    const hoy = new Date();
    // Restamos 18 años al año actual
    const anioMaximo = hoy.getFullYear() - 18;
    
    // Formateamos mes y día para que siempre tengan 2 dígitos (ej: "05" en vez de "5")
    const mes = (hoy.getMonth() + 1).toString().padStart(2, '0');
    const dia = hoy.getDate().toString().padStart(2, '0');

    // Armamos el formato estándar YYYY-MM-DD que requiere HTML
    this.fechaMaxima = `${anioMaximo}-${mes}-${dia}`;
  }

  cargarEncargados() {
    // Reutilizamos el endpoint de encargados que ya tenías hecho
    this.http.get<any[]>('http://localhost:8080/api/personas/encargados').subscribe({
      next: (data) => this.encargados = data,
      error: (err) => console.error('Error al cargar encargados', err)
    });
  }

  toggleFormulario() {
    this.mostrarFormularioAlta = !this.mostrarFormularioAlta;
    this.resetearFormulario();
  }

  resetearFormulario() {
    this.estadoBusqueda = 'INICIAL';
    this.dniBusqueda = '';
    this.telefonoOpcional = '';
    this.emailExistente = false;
    this.nuevoEncargado = { dni: '', nombre: '', apellido: '', email: '', telefono: '' };
  }

  verificarDni() {
    if (!this.dniBusqueda) {
      this.toastr.warning('Por favor, ingresá un DNI para buscar.', 'Atención');
      return;
    }

    this.http.get(`http://localhost:8080/api/personas/verificar-dni/${this.dniBusqueda}`).subscribe({
      next: (res: any) => {
        const yaEsEncargado = res.roles && res.roles.some((rol: any) => rol.nombre === 'ROL_ENCARGADO' || rol === 'ROL_ENCARGADO');

        if (yaEsEncargado) {
          this.toastr.warning('El DNI ingresado ya pertenece a un encargado activo.', 'Usuario Duplicado');
          this.resetearFormulario();
          return; 
        }

        this.personaEncontrada = res;
        this.estadoBusqueda = 'ENCONTRADO';
      },
      error: (err) => {
        if (err.status === 404) {
          this.estadoBusqueda = 'NO_ENCONTRADO';
          this.nuevoEncargado.dni = this.dniBusqueda;
        } else {
          this.toastr.error('Error al verificar el DNI.', 'Error');
        }
      }
    });
  }

  // probando
  asignarRol() {
    const payload = { telefono: this.telefonoOpcional };
    const token = localStorage.getItem('token'); 
    const headers = new HttpHeaders({ 'Authorization': `Bearer ${token}` });

    this.http.put(`http://localhost:8080/api/personas/asignar-encargado/${this.dniBusqueda}`, payload, { headers })
      .subscribe({
        next: () => {
          this.toastr.success('El rol de encargado fue asignado correctamente.', '¡Éxito!');
          this.toggleFormulario();
          this.cargarEncargados();
        },
        error: (err) => {
          this.toastr.error('Error al asignar el rol.', 'Error');
        }
      });
  }

  crearNuevo() {
    if (!this.nuevoEncargado.nombre || !this.nuevoEncargado.apellido || !this.nuevoEncargado.fechaNacimiento || !this.nuevoEncargado.email) {
      this.toastr.warning('Por favor, completá todos los campos antes de guardar.', 'Campos incompletos');
      return; // Cortamos la ejecución acá para que no llame al backend
    }

    // VALIDACIÓN FRONTEND: Edad (Por si el usuario escribe a mano burlando el calendario)
    const fechaElegida = new Date(this.nuevoEncargado.fechaNacimiento);
    const limitePermitido = new Date(this.fechaMaxima);
    
    if (fechaElegida > limitePermitido) {
      this.toastr.error('El secretario debe ser mayor de 18 años.', 'Edad Insuficiente');
      // Forzamos el error en el formulario para que se pinte de rojo
      //formulario.controls['fechaNacimiento'].setErrors({'menorDeEdad': true});
      return;
    }

    this.http.post('http://localhost:8080/api/personas/crear-encargado', this.nuevoEncargado).subscribe({
      next: () => {
        this.toastr.success('El encargado fue registrado exitosamente.', '¡Guardado!');
        this.toggleFormulario();
        this.cargarEncargados(); 
      },
      error: (err) => {
        if (err.error && err.error.error === "El email ya está registrado") {
          this.emailExistente = true;
          this.toastr.error('El correo ingresado ya está en uso.', 'Email duplicado');
        } else {
          this.toastr.error('Ocurrió un problema al guardar los datos.', 'Error');
        }
      }
    });
  }

  abrirModalBaja(dni: string) {
    this.dniParaBaja = dni;
    this.gridModalBaja(true);
  }

  gridModalBaja(estado: boolean) {
    this.mostrarModalBaja = estado;
    if(!estado) this.dniParaBaja = '';
  }

  confirmarBaja() {
    if (!this.dniParaBaja) return;
    this.http.put(`http://localhost:8080/api/personas/quitar-encargado/${this.dniParaBaja}`, {}).subscribe({
      next: () => {
        this.toastr.success('El acceso de encargado ha sido revocado.', 'Baja completada');
        this.gridModalBaja(false);
        this.cargarEncargados(); 
      },
      error: () => {
        this.toastr.error('No se pudo procesar la baja.', 'Error');
        this.gridModalBaja(false);
      }
    });
  }

  abrirModalTelefono(dni: string) {
    this.dniParaTelefono = dni;
    this.nuevoTelefonoParaAsignar = ''; 
    this.mostrarModalTelefono = true;
  }

  cerrarModalTelefono() {
    this.mostrarModalTelefono = false;
    this.dniParaTelefono = '';
  }

  guardarTelefonoRapido() {
    if (!this.nuevoTelefonoParaAsignar) return;
    const payload = { telefono: this.nuevoTelefonoParaAsignar };
    this.http.put(`http://localhost:8080/api/personas/asignar-encargado/${this.dniParaTelefono}`, payload).subscribe({
      next: () => {
        this.toastr.success('Teléfono registrado correctamente.', '¡Éxito!');
        this.cerrarModalTelefono();
        this.cargarEncargados();
      },
      error: () => this.toastr.error('No se pudo guardar.', 'Error')
    });
  }
}