import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { TurnoService } from '../../services/turno.service';
import { ReservaService } from '../../services/reserva.service'; 
import { SalaService } from '../../services/sala.service'; 
import { PersonaService } from '../../services/persona.service';
import { ToastrService } from 'ngx-toastr';
import { TurnoDTO } from '../../models/Turno.model';


@Component({
  selector: 'app-turno-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule
  ],
  templateUrl: './turno-form.html',
  styles: []
})

export class TurnoFormComponent implements OnInit {
  //modal para elegir modificacion unica o semanal
  mostrarModalModificacion: boolean = false;
  turnoForm!: FormGroup;
  minFecha: string = '';  // 👈 Guardará el momento actual para el input html
  
  // 🚀 VARIABLES NUEVAS PARA EL MODO EDICIÓN
  isEditMode: boolean = false;
  turnoIdInmadiato!: number;
  groupIdActual: string | null = null;

  // Listas para los desplegables (*ngFor en el HTML)
  salas: any[] = [];
  actividades: any[] = [];
  encargados: any[] = [];

  constructor(
    private fb: FormBuilder,
    private turnoService: TurnoService,
    private reservaService: ReservaService,
    private salaService: SalaService,
    private personaService: PersonaService,
    private toastr: ToastrService,
    private router: Router,
    private route: ActivatedRoute // 👈 Inyectamos la ruta activa
  ) {}


  ngOnInit() {
    this.calcularFechaMinima();
    this.initForm();
    this.cargarDatosIniciales();
    // 🚀 CHECKEAMOS SI ESTAMOS EDITANDO
    this.comprobarModoEdicion();
  }

  // Define el límite inferior dinámico para el input datetime-local
  private calcularFechaMinima() {
    const ahora = new Date();
    const anio = ahora.getFullYear();
    const mes = String(ahora.getMonth() + 1).padStart(2, '0');
    const dia = String(ahora.getDate()).padStart(2, '0');
    
    this.minFecha = `${anio}-${mes}-${dia}`; // Formato "YYYY-MM-DD" para input tipo date
  }

  // 1. Inicializamos el formulario reactivo

  private initForm() {
    this.turnoForm = this.fb.group({
      fecha: ['', [Validators.required, this.validarFinDeSemana]], // Validador de días
      hora: ['', [Validators.required, this.validarRangoHorario]],  // Validador de horas
      cupo: [1, [Validators.required, Validators.min(1)]],
      salaId: ['', Validators.required],
      actividadId: ['', Validators.required],
      encargadoId: ['', Validators.required]
    });
  }

  // 🛠️ FUNCIÓN CLAVE: Detecta el ID en la ruta
  private comprobarModoEdicion() {
    // Si tu ruta es /turnos/editar/:id, acá capturamos ese ":id"
    const idParam = this.route.snapshot.paramMap.get('id');
    
    if (idParam) {
      this.isEditMode = true;
      this.turnoIdInmadiato = Number(idParam);

      // Le pedimos a Java los datos de ese turno viejo para precargar el formulario
      this.turnoService.findById(this.turnoIdInmadiato).subscribe({
        next: (turnoViejo) => {
          // Desarmamos el "LocalDateTime" (YYYY-MM-DDTHH:mm:ss) en fecha y hora
          const [fechaPart, horaPart] = turnoViejo.fechaHora.split('T');
          this.groupIdActual = turnoViejo.groupId || null;
          const horaLimpia = horaPart.substring(0, 5); // saca los segundos (:00)

          // 🚀 Pintamos los datos viejos en los inputs
          this.turnoForm.patchValue({
            fecha: fechaPart,
            hora: horaLimpia,
            cupo: turnoViejo.cupo,
            salaId: turnoViejo.salaId,
            actividadId: turnoViejo.actividadId,
            encargadoId: turnoViejo.encargadoId
          });
          //¡LÍNEA NUEVA! Deshabilitamos el select de actividad en modo edición
          this.turnoForm.get('actividadId')?.disable();
        },
        error: (err) => this.toastr.error('No se pudo recuperar el turno a modificar')
      });
    }
  }

  // 🛠️ Validador exclusivo para bloquear Sábados y Domingos
  private validarFinDeSemana(control: AbstractControl): ValidationErrors | null {
    if (!control.value) return null;
    
    // Al instanciar "YYYY-MM-DD" directo puede desfasarse por la zona horaria, agregamos la corrección
    const fechaSeleccionada = new Date(control.value + 'T00:00:00');
    const diaSemana = fechaSeleccionada.getDay(); // 0 = Domingo, 6 = Sábado
    
    if (diaSemana === 0 || diaSemana === 6) {
      return { finDeSemana: true };
    }
    return null;
  }

  // 🛠️ Validador exclusivo para la hora (por si escriben a mano en el teclado)
  private validarRangoHorario(control: AbstractControl): ValidationErrors | null {
    if (!control.value) return null;

    const [horas, minutos] = control.value.split(':').map(Number);
    const tiempoEnMinutos = (horas * 60) + minutos;
    
    const minPermitido = 8 * 60;  // 08:00
    const maxPermitido = 19 * 60; // 19:00

    if (tiempoEnMinutos < minPermitido || tiempoEnMinutos > maxPermitido) {
      return { horarioInvalido: true };
    }
    return null;
  }

  // 2. Cargamos las listas desde los servicios correspondientes

  cargarDatosIniciales() {
    this.reservaService.obtenerActividades().subscribe({
      next: (data) => {
        this.actividades = data; // Guardamos lo que responde Java
      },
      error: (err) => console.error('Error al cargar actividades desde Java:', err)
    });

    this.salaService.listarSalas().subscribe({
      next: (data) => this.salas = data,
      error: (err) => console.error('Error al cargar salas', err)
    });

    this.personaService.listarEncargados().subscribe({
      next: (data) => this.encargados = data,
      error: (err) => console.error('Error al cargar encargados', err)
    });
  }

  // 3. Getters para que las alertas del HTML funcionen de una

  get fechaCtrl() { return this.turnoForm.get('fecha'); }
  get horaCtrl() { return this.turnoForm.get('hora'); }
  get cupoCtrl() { return this.turnoForm.get('cupo'); }
  get salaIdCtrl() { return this.turnoForm.get('salaId'); }
  get actividadIdCtrl() { return this.turnoForm.get('actividadId'); }
  get encargadoIdCtrl() { return this.turnoForm.get('encargadoId'); }

  crearDTO(): TurnoDTO {
    const formValue = this.turnoForm.getRawValue();

    // Formateamos la fecha del <input type="datetime-local"> al formato ISO que Java espera ("YYYY-MM-DDTHH:mm:ss")
    // El input nativo devuelve "YYYY-MM-DDTHH:mm", le agregamos los segundos manualmente para blindar el LocalDateTime
    // 🚀 JUNTAMOS LOS DOS VALORES: "YYYY-MM-DD" + "T" + "HH:mm" + ":00"
    const fechaFormateada = `${formValue.fecha}T${formValue.hora}:00`;

    const turnoDTO: TurnoDTO = {
      fechaHora: fechaFormateada,
      cupo: Number(formValue.cupo),
      salaId: Number(formValue.salaId),
      actividadId: Number(formValue.actividadId),
      encargadoId: Number(formValue.encargadoId),
      groupId: this.groupIdActual
    };

    return turnoDTO;
  }

  // 4. Envío de datos corregido y limpio
  onSubmit() {
    if (this.turnoForm.invalid) {
      this.toastr.warning('Por favor, completá todos los campos correctamente.');
      this.turnoForm.markAllAsTouched();
      return;
    }

    if (this.isEditMode) {
      // muestro el modal para ver que modificar llamo
      if (this.groupIdActual === null) {
        this.confirmarModificarSoloEste();  
      } else {
        this.mostrarModalModificacion = true;
      }
      
    } else {
      const turnoDTO: TurnoDTO = this.crearDTO();

      // hace el post porque no esta en edit mode
      this.turnoService.crearTurno(turnoDTO).subscribe({
        next: () => {
          this.toastr.success('Serie de turnos creada con éxito (1 año)');
          this.turnoForm.reset({ cupo: 1, salaId: '', actividadId: '', encargadoId: '' });
          this.router.navigate(['/panel-admin']); // Te manda al home o a la grilla
        },

        error: (err) => {
          let msg = 'Error al crear la serie de turnos';
          
          if (err.status === 400 && typeof err.error === 'object') {
            // Si es un error de validación de campos (mapa de errores)
            const validationErrors = Object.values(err.error).join(', ');
            msg = validationErrors || err.error?.message || msg;
          } else if (err.error?.message) {
            // Si es una excepción lógica (CupoInvalido, etc)
            msg = err.error.message;
          }

          this.toastr.error(msg, 'Error de Validación');
        }
      });
    }
  }

  confirmarModificarSoloEste(): void{
    this.mostrarModalModificacion = false;
    // MODO EDICIÓN: Llamamos al PUT de tu servicio
    const turnoDTO: TurnoDTO = this.crearDTO();
    this.turnoService.modificarTurno(this.turnoIdInmadiato, turnoDTO).subscribe({
      next: () => {
        this.toastr.success('El turno fue modificado con éxito', 'Modificación exitosa');
        this.router.navigate(['/panel-admin/administrar-turnos']);
      },
      error: (err) => this.toastr.error(err.error?.message ,'Error')
    });
  }

  confirmarModificarRecurrentes(): void {
    this.mostrarModalModificacion = false;
    const turnoDTO: TurnoDTO = this.crearDTO();
    // Llamamos al método "modificarRecurrentes" del backend que calcula la diferencia de tiempo
    this.turnoService.modificarRecurrentes(this.turnoIdInmadiato, turnoDTO).subscribe({
      next: (res) => {
        this.toastr.success('Toda la serie de turnos fue modificada con éxito');
        this.router.navigate(['/panel-admin/administrar-turnos']);
      },
      error: (err) => this.toastr.error('Error al modificar la serie de turnos')
    });
  }
}