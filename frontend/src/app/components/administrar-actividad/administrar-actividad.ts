import { Component } from '@angular/core';
import { ActividadService } from '../../services/actividad.service';
import { Observable } from 'rxjs';
import { CommonModule } from '@angular/common'; // <-- Agregá esta línea arriba de todo
@Component({
  selector: 'app-administrar-actividad',
  imports: [CommonModule],
  templateUrl: './administrar-actividad.html',
  styleUrl: './administrar-actividad.css',
})
export class AdministrarActividad {
    actividades!: Observable<any[]>;

  constructor(private actividadService : ActividadService){}
  ngOnInit(){
    this.cargarActividades();
  }
  cargarActividades():void{
    this.actividades = this.actividadService.listarActividades();
  }
  // En tu archivo administrar-actividad.ts

  modificarActividad(actividad: any): void {
    // Al pasarle el objeto 'actividad' completo, ya tenés todos sus datos 
    // listos para rellenar un formulario de edición.
    console.log('Modificando actividad:', actividad);
    // Acá podrías abrir un modal o navegar a otra ruta, ej: 
    // this.router.navigate(['/panel-admin/editar-actividad', actividad.id]);
  }

  eliminarActividad(id: number): void {
    // Para eliminar, solo necesitamos el ID.
    console.log('Intentando eliminar la actividad con ID:', id);
    // Acá iría un confirm() y luego llamarías a this.actividadService.eliminar(id)
  }
}
