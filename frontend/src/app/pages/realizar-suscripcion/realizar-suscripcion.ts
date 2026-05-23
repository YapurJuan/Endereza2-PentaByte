import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { ReservaService } from '../../services/reserva.service';
import { TurnoService } from '../../services/turno.service';
import { SuscripcionService } from '../../services/suscripcionService'; // 🚀 Asegurar importación
import { ToastrService } from 'ngx-toastr';
import { Observable, tap } from 'rxjs'; 
import { suscripcionDrafDto, confirmarSuscripcionDto } from '../../models/suscripcionDraftDto.model';
import { TurnoDosDTO } from '../../models/Turno.model';

@Component({
  selector: 'app-realizar-suscripcion',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './realizar-suscripcion.html'
})
export class RealizarSuscripcion implements OnInit {
  suscripcionForm!: FormGroup;
  costoSuscripcion: number = 0;
  totalAPagar: number = 0;
  
  actividades$!: Observable<any[]>;
  turnosBase$!: Observable<any[]>; // Turnos agrupados por GroupId para el paso 1
  
  // 🚀 Datos de la simulación activa (Fase 1)
  draftActivo: suscripcionDrafDto | null = null;
  
  // Estructuras temporales para guardar las elecciones explícitas del usuario en la UI
  turnosSeleccionadosAEspera: Set<number> = new Set<number>();
  turnosSeleccionadosAReservar: Set<number> = new Set<number>();

  private listaActividadesLocales: any[] = [];

  constructor(
    private fb: FormBuilder, 
    private router: Router,
    private reservaService: ReservaService,
    private turnoService: TurnoService,
    private suscripcionService: SuscripcionService, // 🚀 Inyectamos conector correcto
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.cargarActividades();
  }

  private initForm() {
    this.suscripcionForm = this.fb.group({
      actividadId: ['', Validators.required],
      turnoBaseId: ['', Validators.required] // 🚀 Ahora seleccionamos un solo turno base inicial
    });

    // Escuchamos cuando cambia el turno base seleccionado para ejecutar la FASE 1
    this.suscripcionForm.get('turnoBaseId')?.valueChanges.subscribe((idTurno: string) => {
      if (idTurno) {
        this.ejecutarFase1Simulacion(Number(idTurno));
      } else {
        this.limpiarSimulacion();
      }
    });
  }

  cargarActividades(): void {
    this.actividades$ = this.reservaService.obtenerActividades().pipe(
      tap(actividades => this.listaActividadesLocales = actividades)
    );
  }

  onActividadChange(event: Event): void {
    const elementoSelect = event.target as HTMLSelectElement;
    const idActividad = Number(elementoSelect.value);
    
    this.limpiarSimulacion();
    this.suscripcionForm.get('turnoBaseId')?.setValue('');
    
    if (!idActividad) {
      this.costoSuscripcion = 0;
      return;
    }

    const actividadSeleccionada = this.listaActividadesLocales.find(a => a.id === idActividad);
    this.costoSuscripcion = actividadSeleccionada ? actividadSeleccionada.costoSuscripcion : 0;

    // Cargamos los turnos agrupados modelo usando tu nuevo endpoint
    this.turnosBase$ = this.turnoService.listarTurnosPorActividadYGroupId(idActividad);
  }

  // ==========================================
  // FASE 1: SIMULACIÓN
  // ==========================================
  private ejecutarFase1Simulacion(idTurno: number) {
    this.suscripcionService.simularSuscripcion(idTurno).subscribe({
      next: (draft: suscripcionDrafDto) => {
        this.draftActivo = draft;
        
        // Inicialmente asumimos que quiere reservar todos los disponibles que calculó el back
        this.turnosSeleccionadosAReservar.clear();
        this.turnosSeleccionadosAEspera.clear();
        
        draft.turnosDisponibles.forEach(t => this.turnosSeleccionadosAReservar.add(t.id));
        
        this.calcularPrecioFinal();
      },
      error: () => {
        this.toastr.error('No se pudo simular el calendario del mes para este turno.');
        this.limpiarSimulacion();
      }
    });
  }

  // Manejadores para los Checkboxes del HTML
  toggleReserva(id: number, checked: boolean) {
    if (checked) {
      this.turnosSeleccionadosAReservar.add(id);
    } else {
      this.turnosSeleccionadosAReservar.delete(id);
    }
    this.calcularPrecioFinal();
  }

  toggleListaEspera(id: number, checked: boolean) {
    if (checked) {
      this.turnosSeleccionadosAEspera.add(id);
    } else {
      this.turnosSeleccionadosAEspera.delete(id);
    }
    this.calcularPrecioFinal();
  }

  private calcularPrecioFinal() {
    // Cobramos únicamente las semanas que se reservan efectivamente (ya sean habituales o alternativas)
    const cantidadReservaEfectiva = this.turnosSeleccionadosAReservar.size;
    this.totalAPagar = this.costoSuscripcion;
  }

  private limpiarSimulacion() {
    this.draftActivo = null;
    this.turnosSeleccionadosAReservar.clear();
    this.turnosSeleccionadosAEspera.clear();
    this.totalAPagar = 0;
  }

  // ==========================================
  // FASE 2: CONFIRMACIÓN FINAL
  // ==========================================
  enviarSuscripcion(): void {
    if (this.suscripcionForm.invalid || !this.draftActivo) {
      this.toastr.warning('Por favor, completá los datos de simulación.');
      return;
    }

    if (this.turnosSeleccionadosAReservar.size === 0 && this.turnosSeleccionadosAEspera.size === 0) {
      this.toastr.warning('Debes seleccionar al menos una reserva o lista de espera para procesar el abono.');
      return;
    }

    // Estructuramos el DTO final exacto para el @RequestBody de Java
    const payload: confirmarSuscripcionDto = {
      turnosAReservarIds: Array.from(this.turnosSeleccionadosAReservar),
      turnosListaEsperaIds: Array.from(this.turnosSeleccionadosAEspera)
    };

    console.log('Enviando FASE 2 a Penta Byte:', payload);

    this.suscripcionService.confirmarSuscripcion(payload).subscribe({
      next: (res) => {
        this.toastr.success('Suscripción generada con éxito.');
        console.log('Suscripcion ID recibido del backend:', res.suscripcionId);
        // Acá se ejecuta Mercado Pago con el ID devuelto...
      },
      error: (err) => {
        const msg = err.error?.error || 'Error al guardar la suscripción.';
        this.toastr.error(msg, 'Validación del Servidor');
      }
    });
  }
}