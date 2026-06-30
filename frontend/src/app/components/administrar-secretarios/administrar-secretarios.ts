import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-administrar-secretarios',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './administrar-secretarios.html',
  styleUrl: './administrar-secretarios.css',
})

export class AdministrarSecretarios implements OnInit {
  secretarios: any[] = [];
  
  // Variables para controlar el flujo de Alta
  mostrarFormularioAlta: boolean = false;
  dniBusqueda: string = '';
  estadoBusqueda: 'INICIAL' | 'ENCONTRADO' | 'NO_ENCONTRADO' = 'INICIAL';
  
  personaEncontrada: any = null;
  telefonoOpcional: string = '';

  // Variables para controlar el modal
  mostrarModalBaja: boolean = false;
  dniParaBaja: string = '';

  // Variables para el modal de agregar teléfono a secretario existente
  mostrarModalTelefono: boolean = false;
  dniParaTelefono: string = '';
  nuevoTelefonoParaAsignar: string = '';

  // Creamos la variable que bloqueará el calendario
  fechaMaxima: string = '';

  // Para controlar si el email ya existe en la Base de Datos
  emailExistente: boolean = false;
  
  // Objeto para el secretario nuevo
  nuevoSecretario: any = { 
    dni: '', nombre: '', apellido: '', email: '', fechaNacimiento: '', telefono: '' 
  };

  constructor(private http: HttpClient, private toastr: ToastrService) {}

  ngOnInit(): void {
    this.cargarSecretarios();

    const hoy = new Date();
    // Restamos 15 años al año actual
    const anioMaximo = hoy.getFullYear() - 18;
    
    // Formateamos mes y día para que siempre tengan 2 dígitos (ej: "05" en vez de "5")
    const mes = (hoy.getMonth() + 1).toString().padStart(2, '0');
    const dia = hoy.getDate().toString().padStart(2, '0');

    // Armamos el formato estándar YYYY-MM-DD que requiere HTML
    this.fechaMaxima = `${anioMaximo}-${mes}-${dia}`;
  }

  // Carga la lista inicial de secretarios
  cargarSecretarios() {
    this.http.get<any[]>('http://localhost:8080/api/personas/secretarios').subscribe({
      next: (data) => this.secretarios = data,
      error: (err) => console.error('Error al cargar secretarios', err)
    });
  }

  // Alterna la visibilidad del formulario superior
  toggleFormulario() {
    this.mostrarFormularioAlta = !this.mostrarFormularioAlta;
    this.resetearFormulario();
  }

  resetearFormulario() {
    this.estadoBusqueda = 'INICIAL';
    this.dniBusqueda = '';
    this.telefonoOpcional = '';
    this.nuevoSecretario = { dni: '', nombre: '', apellido: '', email: '', fechaNacimiento: '', telefono: '' };
  }

  verificarDni() {
    if (!this.dniBusqueda) {
      this.toastr.warning('Por favor, ingresá un DNI para buscar.', 'Atención');
      return;
    }

    this.http.get(`http://localhost:8080/api/personas/verificar-dni/${this.dniBusqueda}`).subscribe({
      next: (res: any) => {
        // Chequeamos si en su lista de roles ya existe el ROL_SECRETARIO
        // (Soporta si res.roles es un array de strings o un array de objetos)
        const yaEsSecretario = res.roles && res.roles.some((rol: any) => rol.nombre === 'ROL_SECRETARIO' || rol === 'ROL_SECRETARIO');

        if (yaEsSecretario) {
          this.toastr.warning('El DNI ingresado ya pertenece a un secretario activo.', 'Secretario Duplicado');
          this.resetearFormulario(); // Limpiamos la búsqueda y evitamos que siga
          return; 
        }

        this.personaEncontrada = res;
        this.estadoBusqueda = 'ENCONTRADO';
      },
      error: (err) => {
        if (err.status === 404) {
          this.estadoBusqueda = 'NO_ENCONTRADO';
          this.nuevoSecretario.dni = this.dniBusqueda;
          // Asignamos el DNI como contraseña por defecto
          this.nuevoSecretario.password = this.dniBusqueda;
        } else {
          this.toastr.error('Hubo un error al verificar el DNI en el servidor.', 'Error');
        }
      }
    });
  }

  asignarRol() {
  const payload = { telefono: this.telefonoOpcional };
  
  // Recuperamos el token de donde lo tengas guardado (ejemplo: localStorage)
  const token = localStorage.getItem('token'); 
  
  // Creamos la cabecera de autorización
  const headers = new HttpHeaders({
    'Authorization': `Bearer ${token}` 
  });

  // Le pasamos las cabeceras como tercer parámetro al método PUT
  this.http.put(`http://localhost:8080/api/personas/asignar-secretario/${this.dniBusqueda}`, payload, { headers })
    .subscribe({
      next: () => {
        this.toastr.success('El nuevo secretario fue asignado correctamente.', '¡Éxito!');
        this.toggleFormulario();
        this.cargarSecretarios();
      },
      error: (err) => {
        console.error("Detalle del error:", err);
        if (err.status === 403) {
          this.toastr.error('No tenés permisos de administrador para hacer esto.', 'Acceso Denegado');
        } else {
          this.toastr.error('Error al asignar el rol. Intentá de nuevo.', 'Error');
        }  
      }
    });
}

  crearNuevo() {
    if (!this.nuevoSecretario.nombre || !this.nuevoSecretario.apellido || !this.nuevoSecretario.fechaNacimiento || !this.nuevoSecretario.email) {
      this.toastr.warning('Por favor, completá todos los campos antes de guardar.', 'Campos incompletos');
      return; // Cortamos la ejecución acá para que no llame al backend
    }

    // VALIDACIÓN FRONTEND: Edad (Por si el usuario escribe a mano burlando el calendario)
    const fechaElegida = new Date(this.nuevoSecretario.fechaNacimiento);
    const limitePermitido = new Date(this.fechaMaxima);
    
    if (fechaElegida > limitePermitido) {
      this.toastr.error('El secretario debe ser mayor de 18 años.', 'Edad Insuficiente');
      // Forzamos el error en el formulario para que se pinte de rojo
      //formulario.controls['fechaNacimiento'].setErrors({'menorDeEdad': true});
      return;
    }
    
    this.http.post('http://localhost:8080/api/personas/crear-secretario', this.nuevoSecretario).subscribe({
      next: () => {
        this.toastr.success('El nuevo secretario fue registrado exitosamente. Se envió su clave de acceso al correo ingresado', '¡Secretario Creado!');
        this.toggleFormulario();
        this.cargarSecretarios(); // Recargamos la lista
      },
      error: (err) => {
        console.error("Error al crear:", err);

        // Atrapamos el error específico del correo duplicado
        if (err.error && err.error.error === "El email ya está registrado") {
          this.emailExistente = true; // <--- Activamos tu variable
          this.toastr.error('El correo ingresado ya está en uso.', 'Email duplicado');
        } else {
          this.toastr.error('Ocurrió un problema al guardar los datos del secretario.', 'Error');
        }
      }
    });
  }



  // 1. Abre el modal y guarda a quién queremos dar de baja
  abrirModalBaja(dni: string) {
    this.dniParaBaja = dni;
    this.mostrarModalBaja = true;
  }

  // 2. Cierra el modal sin hacer nada
  cerrarModalBaja() {
    this.mostrarModalBaja = false;
    this.dniParaBaja = '';
  }

  // 3. Ejecuta la baja real
  confirmarBaja() {
    if (!this.dniParaBaja) return;

    this.http.put(`http://localhost:8080/api/personas/quitar-secretario/${this.dniParaBaja}`, {}).subscribe({
      next: () => {
        this.toastr.success('El acceso de secretario ha sido revocado.', 'Baja completada');
        // Cerramos el modal
        this.cerrarModalBaja();
        // Recargamos la lista para que el secretario desaparezca
        this.cargarSecretarios(); 
      },
      error: (err) => {
        console.error("Error en la baja:", err);
        this.toastr.error('No se pudo procesar la baja del secretario.', 'Error');
        this.cerrarModalBaja();
      }
    });
  }

  // NUEVO: Lógica para el modal de teléfono
  abrirModalTelefono(dni: string) {
    this.dniParaTelefono = dni;
    this.nuevoTelefonoParaAsignar = ''; 
    this.mostrarModalTelefono = true;
  }

  cerrarModalTelefono() {
    this.mostrarModalTelefono = false;
    this.dniParaTelefono = '';
    this.nuevoTelefonoParaAsignar = '';
  }

  guardarTelefonoRapido() {
    if (!this.nuevoTelefonoParaAsignar) {
      this.toastr.warning('Ingresá un número de teléfono válido.', 'Atención');
      return;
    }

    const payload = { telefono: this.nuevoTelefonoParaAsignar };
    const token = localStorage.getItem('token'); 
    const headers = new HttpHeaders({ 'Authorization': `Bearer ${token}` });

    // Reutilizamos el endpoint. Como ya tiene el rol, solo le actualizará el teléfono.
    this.http.put(`http://localhost:8080/api/personas/asignar-secretario/${this.dniParaTelefono}`, payload, { headers })
      .subscribe({
        next: () => {
          this.toastr.success('Teléfono registrado correctamente.', '¡Éxito!');
          this.cerrarModalTelefono();
          this.cargarSecretarios(); // Recargamos para que aparezca en la tarjetita
        },
        error: () => {
          this.toastr.error('No se pudo guardar el teléfono.', 'Error');
          this.cerrarModalTelefono();
        }
      });
  }
}
