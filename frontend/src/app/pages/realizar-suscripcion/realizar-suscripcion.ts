
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';

@Component({
  selector: 'app-realizar-suscripcion',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './realizar-suscripcion.html'
})
export class RealizarSuscripcion implements OnInit {
  suscripcionForm!: FormGroup;
  costoSuscripcion: number = 0;
  
  // Mocks de datos (Esto después lo vinculan a sus servicios API con HttpClient)
  actividades = [
    { id: 1, nombre: 'Kinesiología General', costoSuscripcion: 15000 },
    { id: 2, nombre: 'Pilates Terapéutico', costoSuscripcion: 18000 }
  ];

  // Estructura de turnos semánticos (Día y hora fijos)
  todoLosTurnos: any = {
    1: [
      { id: 101, dia: 'Lunes', hora: '10:00', cupo: 3 },
      { id: 102, dia: 'Miércoles', hora: '10:00', cupo: 2 },
      { id: 103, dia: 'Viernes', hora: '14:00', cupo: 5 }
    ],
    2: [
      { id: 201, dia: 'Martes', hora: '09:00', cupo: 4 },
      { id: 202, dia: 'Jueves', hora: '09:00', cupo: 1 }
    ]
  };

  turnosDisponibles: any[] = [];

  constructor(private fb: FormBuilder, private router: Router) {}

  ngOnInit(): void {
    this.suscripcionForm = this.fb.group({
      actividadId: ['', Validators.required],
      turnosIds: [[], Validators.required]
    });
  }

  // Se ejecuta cada vez que el usuario cambia de actividad
  onActividadChange(): void {
    const idActividad = Number(this.suscripcionForm.get('actividadId')?.value);
    
    // 1. Buscamos el costo de la suscripción de esa actividad elegida
    const actividadSeleccionada = this.actividades.find(a => a.id === idActividad);
    this.costoSuscripcion = actividadSeleccionada ? actividadSeleccionada.costoSuscripcion : 0;

    // 2. Filtramos los turnos fijos por día y hora de esa actividad
    this.turnosDisponibles = this.todoLosTurnos[idActividad] || [];
    
    // Reseteamos los turnos previamente seleccionados para evitar inconsistencias
    this.suscripcionForm.get('turnosIds')?.setValue([]);
  }

  enviarSuscripcion(): void {
    if (this.suscripcionForm.invalid) return;

    const payload = {
      // El clienteId no lo mandamos acá si el backend lo extrae directamente del Token de sesión JWT
      turnosIds: this.suscripcionForm.value.turnosIds
    };

    console.log('Enviando al backend de Penta Byte:', payload);
    
    // Acá iría el llamado a su SuscripcionService.crearSuscripcionConReservas(payload)
    // Y luego la redirección a la pasarela de Mercado Pago con el preferenceId.
  }
}