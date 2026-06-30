import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// 1. Interfaces (Contratos) para que TypeScript sepa qué datos llegan
export interface ResumenTurnoDTO {
  turnoId: number;
  actividadNombre: string;
  fechaHora: string;
  promedio: number;
  totalResenas: number;
}

export interface ComentarioDTO {
  clienteNombre: string;
  fecha: string; 
  valoracion: number;
  descripcion: string;
}

export interface DetalleValoracionDTO {
  promedioGeneral: number;
  totalResenas: number;
  distribucionEstrellas: { [key: number]: number }; // Ejemplo: { 1: 0, 5: 12 }
  comentarios: ComentarioDTO[];
}

@Injectable({
  providedIn: 'root'
})
export class ResenaService {
  
  // Usamos inject() que es la forma moderna de Angular (versión 14+)
  private http = inject(HttpClient);
  
  // URL base apuntando a tu controlador de Spring Boot. 
  // IMPORTANTE: Ajustá esta URL a tu configuración (ej: environment.apiUrl + '/admin/resenas')
  private apiUrl = 'http://localhost:8080/api/admin/resenas'; 

  constructor() { }

  // Obtener las tarjetas principales
  obtenerResumenGeneral(): Observable<ResumenTurnoDTO[]> {
    return this.http.get<ResumenTurnoDTO[]>(`${this.apiUrl}/resumen`);
  }

  // Obtener el detalle Play Store de una actividad específica
  obtenerDetalleTurno(turnoId: number): Observable<DetalleValoracionDTO> {
    return this.http.get<DetalleValoracionDTO>(`${this.apiUrl}/turno/${turnoId}`);
  }
}