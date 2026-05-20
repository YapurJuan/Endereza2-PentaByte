import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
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

  turnoForm!: FormGroup;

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
    private router: Router
  ) {}


  ngOnInit() {
    this.initForm();
    this.cargarDatosIniciales();
  }


  // 1. Inicializamos el formulario reactivo

  private initForm() {
    this.turnoForm = this.fb.group({
      fechaHora: ['', Validators.required], // Al usar <input type="datetime-local"> viene todo junto
      cupo: [1, [Validators.required, Validators.min(1)]],
      salaId: ['', Validators.required],
      actividadId: ['', Validators.required],
      encargadoId: ['', Validators.required]
    });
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

  get fechaHoraCtrl() { return this.turnoForm.get('fechaHora'); }
  get cupoCtrl() { return this.turnoForm.get('cupo'); }
  get salaIdCtrl() { return this.turnoForm.get('salaId'); }
  get actividadIdCtrl() { return this.turnoForm.get('actividadId'); }
  get encargadoIdCtrl() { return this.turnoForm.get('encargadoId'); }

  // 4. Envío de datos corregido y limpio

  onSubmit() {
    if (this.turnoForm.invalid) {
      this.toastr.warning('Por favor, completá todos los campos correctamente.');
      this.turnoForm.markAllAsTouched();
      return;
    }

    const formValue = this.turnoForm.value;

    // Formateamos la fecha del <input type="datetime-local"> al formato ISO que Java espera ("YYYY-MM-DDTHH:mm:ss")
    // El input nativo devuelve "YYYY-MM-DDTHH:mm", le agregamos los segundos manualmente para blindar el LocalDateTime
    const fechaFormateada = `${formValue.fechaHora}:00`;

    const turnoDTO: TurnoDTO = {
      fechaHora: fechaFormateada,
      cupo: Number(formValue.cupo),
      salaId: Number(formValue.salaId),
      actividadId: Number(formValue.actividadId),
      encargadoId: Number(formValue.encargadoId)
    };

    this.turnoService.crearTurno(turnoDTO).subscribe({
      next: () => {
        this.toastr.success('Serie de turnos creada con éxito (1 año)', '¡Golazo!');
        this.turnoForm.reset({ cupo: 1, salaId: '', actividadId: '', encargadoId: '' });
        this.router.navigate(['/home']); // Te manda al home o a la grilla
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