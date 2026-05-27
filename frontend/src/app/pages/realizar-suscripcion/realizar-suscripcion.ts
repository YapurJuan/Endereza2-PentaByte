import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { ReservaService } from '../../services/reserva.service';
import { TurnoService } from '../../services/turno.service';
import { SuscripcionService } from '../../services/suscripcionService'; 
import { PagoService } from '../../services/pago.service'; // 🚀 IMPORTANTE: Inyectamos el servicio de pagos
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
  turnosBase$!: Observable<any[]>; 
  
  draftActivo: suscripcionDrafDto | null = null;
  
  turnosSeleccionadosAEspera: Set<number> = new Set<number>();
  turnosSeleccionadosAReservar: Set<number> = new Set<number>();

  private listaActividadesLocales: any[] = [];

  // 🚀 VARIABLES DE CONTROL NUEVAS PARA LA UI
  mostrarOpcionesPago: boolean = false;
  cargando: boolean = false;

  constructor(
    private fb: FormBuilder, 
    private router: Router,
    private reservaService: ReservaService,
    private turnoService: TurnoService,
    private suscripcionService: SuscripcionService, 
    private pagoService: PagoService, // 🚀 Agregado al constructor
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.cargarActividades();
  }

  private initForm() {
    this.suscripcionForm = this.fb.group({
      actividadId: ['', Validators.required],
      turnoBaseId: ['', Validators.required] 
    });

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
    this.mostrarOpcionesPago = false; // 🚀 Ocultamos opciones si cambia de actividad
    
    if (!idActividad) {
      this.costoSuscripcion = 0;
      return;
    }

    const actividadSeleccionada = this.listaActividadesLocales.find(a => a.id === idActividad);
    this.costoSuscripcion = actividadSeleccionada ? actividadSeleccionada.costoSuscripcion : 0;

    this.turnosBase$ = this.turnoService.listarTurnosPorActividadYGroupId(idActividad);
  }

  // ==========================================
  // FASE 1: SIMULACIÓN
  // ==========================================
  private ejecutarFase1Simulacion(idTurno: number) {
    this.suscripcionService.simularSuscripcion(idTurno).subscribe({
      next: (draft: suscripcionDrafDto) => {
        this.draftActivo = draft;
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
    const cantidadReservaEfectiva = this.turnosSeleccionadosAReservar.size;
    this.totalAPagar = this.costoSuscripcion;
  }

  private limpiarSimulacion() {
    this.draftActivo = null;
    this.turnosSeleccionadosAReservar.clear();
    this.turnosSeleccionadosAEspera.clear();
    this.totalAPagar = 0;
    this.mostrarOpcionesPago = false; // 🚀 Reiniciamos la vista de pago
  }

  // ==========================================
  // FASE 2: CONFIRMACIÓN FINAL Y PAGO (SALTO DIRECTO)
  // ==========================================
  // 🚀 Modificamos el método para que reciba el tipo de pago elegido
  enviarSuscripcion(tipoPago: 'SENA' | 'COMPLETO'): void {
    if (this.suscripcionForm.invalid || !this.draftActivo) {
      this.toastr.warning('Por favor, completá los datos de simulación.');
      return;
    }

    if (this.turnosSeleccionadosAReservar.size === 0 && this.turnosSeleccionadosAEspera.size === 0) {
      this.toastr.warning('Debes seleccionar al menos una reserva o lista de espera para procesar el abono.');
      return;
    }

    this.cargando = true; // Mostramos el mensaje "Redirigiendo a Mercado Pago..." y bloqueamos botones

    const payload: confirmarSuscripcionDto = {
      turnosAReservarIds: Array.from(this.turnosSeleccionadosAReservar),
      turnosListaEsperaIds: Array.from(this.turnosSeleccionadosAEspera)
    };

    // 1. Guardamos la suscripción (fantasma) en la Base de Datos
    this.suscripcionService.confirmarSuscripcion(payload).subscribe({
      next: (res) => {
        const idGenerado = res.suscripcionId;
        
        // 🚀 Evaluamos si tocó el botón de Seña (true) o Completo (false)
        const pagarSoloSena = tipoPago === 'SENA';
        
        // 2. Pedimos el link a Mercado Pago pasando el booleano
        this.pagoService.generarLinkSuscripcion(idGenerado, pagarSoloSena).subscribe({
          next: (respuestaMP: any) => {
            const linkDePago = respuestaMP.initPoint; 
            
            if (linkDePago) {
              window.location.href = linkDePago; // ¡Salto directo!
            } else {
              this.cargando = false;
              this.toastr.error('Mercado Pago no devolvió el enlace.', 'Error');
            }
          },
          error: (errMP) => {
            this.cargando = false;
            this.toastr.error('Falló la conexión con la pasarela de pagos.', 'Error');
          }
        });
      },
      error: (err) => {
      this.cargando = false;
      const msg = err.error?.error || err.error?.mensaje || 'Error al guardar la suscripción.';
      this.toastr.error(msg, 'Validación del Servidor');
    }
    }); // <-- Este cierra el subscribe de suscripcionService (Tu Backend)
  
  } // Cierra el método enviarSuscripcion()

}

