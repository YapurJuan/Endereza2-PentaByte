import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

// Reflejamos exactamente los mismos atributos que agregaste en tu SubsDetalles de Java
export interface SubsDetalles {
  id: number;
  fechaInicio: string; // Angular recibe las fechas de Java como string ISO (ej: "2026-05-24T10:00:00")
  costo: number;
  actividad: string;
  estadoPago: string; // 'PAGO' | 'NO_PAGO'
  activo: boolean;
  sala: string;
  horaTurno: string;
  pendiente: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class SuscripcionService {
  
  // Ajustá esta ruta base al RequestMapping de tu controlador en Spring Boot
  private apiUrl = 'http://localhost:8080/api/suscripciones'; 

  constructor(private http: HttpClient) { }

  /**
   * Trae el historial de abonos mensuales de un cliente específico
   */
  getSubsDelCliente(dni : string): Observable<SubsDetalles[]> {
    return this.http.get<SubsDetalles[]>(`${this.apiUrl}/subsDelCliente/${dni}`);
  }
  cancelarSuscripcion(id: number): Observable<any> {
    const token = localStorage.getItem('token_endereza2'); // O usá tu authService
    let headers = new HttpHeaders();
    if (token) {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    
    // Asegurate de que la URL coincida con tu Controller de Java
    return this.http.put(`${this.apiUrl}/cancelar/${id}`, {}, { headers });
  }
}