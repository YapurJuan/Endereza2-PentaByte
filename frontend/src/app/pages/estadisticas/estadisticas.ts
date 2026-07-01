import { Component, OnInit } from '@angular/core';
// 1. El adaptador de Angular para poder usar la etiqueta baseChart en el HTML
import { BaseChartDirective } from 'ng2-charts';
import { CommonModule } from '@angular/common';
// 2. Los tipos de datos estrictos de Chart.js para que no te tire error de tipado
import { ChartConfiguration, ChartData, ChartType } from 'chart.js';
import { EstadisticasService,EstadisticasFinancieras,EstadisticasDemanda } from '../../services/Estadisticas.service';
import { FormsModule } from '@angular/forms';
import { ActividadService } from '../../services/actividad.service';
@Component({
  selector: 'app-estadisticas',
  imports: [CommonModule, BaseChartDirective,FormsModule],  
  templateUrl: './estadisticas.html',
  styleUrl: './estadisticas.css',
})
export class Estadisticas implements OnInit{
  public ingresosType: ChartType = 'doughnut';
  public demandaType: ChartType = 'bar';
  public demandaCargada: boolean = false;
  public actividades: any[] = []; 
  public actividadSeleccionada: number | null = null;
  // El gráfico arranca vacío [0, 0]
  public ingresosData: ChartData<'doughnut'> = {
    labels: ['Abonos Mensuales', 'Reservas Individuales'],
    datasets: [{
      data: [0, 0], 
      backgroundColor: ['#3b82f6', '#8b5cf6'],
      hoverBackgroundColor: ['#2563eb', '#7c3aed'],
      borderWidth: 0
    }]
  };
  // Grafico de demanda comienza vacio
  public demandaData: ChartData<'bar'> = {
    labels: [], 
    datasets: [{
      data: [],
      label: 'Cantidad de Reservas',
      backgroundColor: '#3b82f6', // Un azul para que combine con el diseño
      hoverBackgroundColor: '#2563eb',
      borderRadius: 6 // Le redondea las puntas a las barras (queda muy moderno)
    }]
  };

  public opcionesDemanda: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false } // Ocultamos la leyenda superior porque es redundante
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: { stepSize: 1 } // Fuerza a que el eje Y muestre números enteros (no podés tener 1.5 reservas)
        ,title: {
          display: true,
          text: 'Cantidad de Reservas', // El texto que querés mostrar
          color: '#6b7280', // Un gris sutil para que combine con el resto de la tarjeta
          font: {
            size: 13,
            weight: 'bold'
          },
          padding: { bottom: 10 } // Le da un poco de aire separándolo de los números
        }
      }
    }
  };

  public opcionesIngresos: ChartConfiguration['options'] = {
    responsive: true,
    plugins: { legend: { position: 'bottom' } }
  };

  // Variable para guardar la info suelta (para la cajita de "Ingresos Totales")
  public datosFinancieros: EstadisticasFinancieras | null = null;

  // Inyectamos tu nuevo servicio
  constructor(private estadisticasService: EstadisticasService,private actividadService: ActividadService) {}

  // Apenas carga la página, llamamos al backend
  ngOnInit(): void {
    this.cargarActividades();
    this.cargarFinanzas();
    this.cargarDemanda();
  }

  cargarActividades(): void {
    // Usamos el método que ya tenías en tu ActividadService
    this.actividadService.listarActividades().subscribe({
      next: (data) => {
        // Asignamos la lista que viene del backend
        this.actividades = data;
      },
      error: (err) => {
        console.error("Error al cargar la lista de actividades para el filtro", err);
      }
    });
  }
  cargarFinanzas(): void {
    // Si actividadSeleccionada es null, pasamos undefined para el global
    const id = this.actividadSeleccionada !== null ? this.actividadSeleccionada : undefined;

    this.estadisticasService.getEstadisticasFinancieras(id).subscribe({
      next: (datos) => {
        this.datosFinancieros = datos;

        // Actualización del gráfico
        this.ingresosData = {
          labels: ['Abonos Mensuales', 'Reservas Individuales'],
          datasets: [{
            data: [datos.totalAbonos, datos.totalReservasIndividuales],
            backgroundColor: ['#3b82f6', '#8b5cf6'],
            hoverBackgroundColor: ['#2563eb', '#7c3aed'],
            borderWidth: 0
          }]
        };
      },
      error: (err) => console.error('Error al cargar las finanzas:', err)
    });
  }
  onFiltroCambio(): void {
    this.cargarFinanzas();
  }
  cargarDemanda(): void {
    this.estadisticasService.getEstadisticasDemanda().subscribe({
      next: (datos) => {
        // ACTUALIZAMOS EL GRÁFICO reasignando el objeto por completo
        this.demandaData = {
          // Acá usamos las listas exactas que mandaste desde tu DTO de Spring Boot
          labels: datos.labels, 
          datasets: [{
            data: datos.data,
            label: 'Cantidad de Reservas',
            backgroundColor: '#3b82f6',
            hoverBackgroundColor: '#2563eb',
            borderRadius: 6
          }]
        };
        // Le avisamos al HTML que ya puede pintar el canvas
        this.demandaCargada = true; 
      },
      error: (err) => {
        console.error('Error al cargar la demanda:', err);
      }
    });
  }
  get finanzasVacias(): boolean {
    if (!this.datosFinancieros) return true;
    return this.datosFinancieros.ingresosTotales === 0;
  }

  // Verifica si el arreglo de reservas está vacío o si todas las actividades tienen 0
  get demandaVacia(): boolean {
    const datos = this.demandaData.datasets[0].data as number[];
    if (!datos || datos.length === 0) return true;
    
    // El .every() se fija si TODOS los números adentro de la lista son cero
    return datos.every(valor => valor === 0);
  }

}
