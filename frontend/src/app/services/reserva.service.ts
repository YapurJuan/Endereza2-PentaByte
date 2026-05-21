import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ReservaDetalle } from '../models/reserva-detalle'; // 1. Corregí la ruta según tu carpeta

@Injectable({
  providedIn: 'root'
})
export class ReservaService {
  
  // Mantenemos tu baseUrl
  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) { }

  // 1. Pide todas las actividades
  obtenerActividades(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/actividades/lista-actividades`);
  }

  // 2. Pide los turnos filtrados
  obtenerTurnosPorActividad(actividadId: number | string): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/turnos/disponibles?actividadId=${actividadId}`);
  }

  // 3. Envía la reserva final
  crearReserva(reservaData: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/reservas/realizarReservaCliente`, reservaData);
  }

  // 4. Nuevo método para el detalle y QR
  obtenerDetalle(id: number): Observable<ReservaDetalle> {
    // Usamos baseUrl (con minúscula) para ser consistentes con tus otros métodos
    return this.http.get<ReservaDetalle>(`${this.baseUrl}/reservas/detalle/${id}`);
  }

obtenerPendientesPorDni(dni: string): Observable<any[]> {
    // 🛠️ Corrección: Sacamos el "dni=" y dejamos la variable limpia
    return this.http.get<any[]>(`${this.baseUrl}/reservas/listaReservas/${dni}`);
  }

  // Llamada al PagoController
  registrarPagoReserva(idReserva: number): Observable<any> {
    // 🛠️ Corrección 1: Cambiamos <number> por <any> porque el backend devuelve un JSON
    // 🛠️ Corrección 2: Sacamos el "idReserva="
    // 🛠️ Corrección 3: Agregamos el `{}` al final como body del POST
    return this.http.post<any>(`${this.baseUrl}/pagos/reserva/${idReserva}`, {});
  }
}