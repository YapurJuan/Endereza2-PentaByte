import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ReservaService {
  
  // La URL base que conecta con tu Spring Boot
  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) { }

  // 1. Pide todas las actividades al ActividadController
  obtenerActividades(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/actividades`);
  }

  // 2. Pide los turnos filtrados al TurnoController
  obtenerTurnosPorActividad(actividadId: number | string): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/turnos/disponibles?actividadId=${actividadId}`);
  }

  // 3. Envía la reserva final al ReservaController
  crearReserva(reservaData: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/reservas/realizarReservaCliente`, reservaData);
  }
}