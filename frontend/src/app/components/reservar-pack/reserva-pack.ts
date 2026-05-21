import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { ReservaService } from '../../services/reserva.service';
import { TurnoService } from '../../services/turno.service';
import { ToastrService } from 'ngx-toastr';
import { Observable, tap } from 'rxjs'; // 🚀 Importamos tap para capturar datos en el flujo

@Component({
  selector: 'app-realizar-suscripcion',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './reservar-pack.html'
})
export class ReservarPack implements OnInit {
  suscripcionForm!: FormGroup;
  costoSuscripcion: number = 0;
  totalAPagar: number = 0;
  // 🚀 Ahora son Observables para engancharse dinámicamente con el backend
  actividades$!: Observable<any[]>;
  turnosDisponibles$!: Observable<any[]>;
  
  // Guardamos una copia local de las actividades para buscar el precio sin romper el flujo reactivo
  private listaActividadesLocales: any[] = [];

  constructor(
    private fb: FormBuilder, 
    private router: Router,
    private reservaService: ReservaService,
    private turnoService: TurnoService,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.cargarActividades();
    this.escucharCambiosDeTurnos();
  }

  private initForm() {
    this.suscripcionForm = this.fb.group({
      actividadId: ['', Validators.required],
      turnosIds: [[], Validators.required]
    });
  }

  cargarActividades(): void {
    // Traemos las actividades de kinesiología y guardamos una copia local usando 'tap'
    this.actividades$ = this.reservaService.obtenerActividades().pipe(
      tap(actividades => this.listaActividadesLocales = actividades)
    );
  }

  private escucharCambiosDeTurnos(): void {
    this.suscripcionForm.get('turnosIds')?.valueChanges.subscribe((idsSeleccionados: number[]) => {
      const cantidadTurnos = idsSeleccionados ? idsSeleccionados.length : 0;
      this.totalAPagar = cantidadTurnos * this.costoSuscripcion;
    });
  }

  // Se ejecuta cada vez que el usuario cambia de actividad en el <select>
  onActividadChange(event: Event): void {
    const elementoSelect = event.target as HTMLSelectElement;
    const idActividad = Number(elementoSelect.value);
    
    if (!idActividad) {
      this.costoSuscripcion = 0;
      this.suscripcionForm.get('turnosIds')?.setValue([]);
      return;
    }

    // 1. Buscamos el costo de la suscripción de esa actividad elegida en la lista guardada
    const actividadSeleccionada = this.listaActividadesLocales.find(a => a.id === idActividad);
    this.costoSuscripcion = actividadSeleccionada ? actividadSeleccionada.costo : 0;

    // 2. Cargamos dinámicamente el Observable de los turnos fijos de esa actividad
    this.turnosDisponibles$ = this.turnoService.listarTurnosPorActividad(idActividad);
    
    // Reseteamos los turnos previamente seleccionados para evitar inconsistencias de otra actividad
    this.suscripcionForm.get('turnosIds')?.setValue([]);
  }

  enviarSuscripcion(): void {
    if (this.suscripcionForm.invalid) {
      this.toastr.warning('Por favor, seleccioná una actividad y sus turnos.');
      return;
    }

    const payload = {
      actividadId: this.suscripcionForm.value.actividadId,
      turnosIds: this.suscripcionForm.value.turnosIds,
      montoTotal: this.totalAPagar // Opcional, por si el backend requiere el total calculado
    };

    console.log('Enviando al backend de Penta Byte:', payload);
    
    // Acá irá la integración con Mercado Pago usando el preferenceId que les mande el backend
  }
}