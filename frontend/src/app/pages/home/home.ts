import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActividadService, ActividadDetalle } from '../../services/actividad.service';
import { RouterLink } from '@angular/router'; // 👈 Agregá esto arriba
@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule,RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class HomeComponent implements OnInit {

  listaActividades: ActividadDetalle[] = [];
  cargando: boolean = true; // Útil para mostrar un "Cargando..." en el HTML

  constructor(private actividadService: ActividadService) {}

  // Este método se ejecuta solito apenas se abre la Home
  ngOnInit(): void {
    this.cargarActividades();
  }

  cargarActividades() {
    this.actividadService.getActividadesHome().subscribe({
      next: (data: ActividadDetalle[]) => {
        this.listaActividades = data;
        this.cargando = false;
      },
      error: (err) => {
        console.error('Error al intentar traer los servicios del centro:', err);
        this.cargando = false;
        // Al ser la Home pública, si falla el backend a veces es mejor 
        // fallar silenciosamente en consola o mostrar un texto genérico 
        // en el HTML en lugar de tirarle un alert rojo al paciente.
      }
    });
  }
}