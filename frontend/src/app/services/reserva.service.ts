import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ReservaDetalle } from '../models/reserva-detalle'; 
import { HttpClient, HttpHeaders } from '@angular/common/http';
// (y el resto de tus imports...)
export interface ReservaPackRequest {
    turnosIds: number[];
  }

@Injectable({
  providedIn: 'root'
})
export class ReservaService {
  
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
    const token = localStorage.getItem('token_endereza2'); 
    let headers = new HttpHeaders();
    if (token && token !== 'null' && token !== 'undefined') {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    // ¡Ojo de no olvidarte de mandar el objeto { headers }!
    return this.http.post(`${this.baseUrl}/reservas/realizarReservaCliente`, reservaData, { headers: headers });
  }

  // 4. Metodo para el detalle y QR
  obtenerDetalleReserva(id: number): Observable<ReservaDetalle> {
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
    // 5. Metodo para cancelar mi reserva
  cancelarReserva(reservaId: number, tipoCompensacion: string): Observable<any> {
    const requestBody = {
      idTarget: reservaId,
      tipoCompensacion: tipoCompensacion // Puede ser 'CREDITO' o 'DINERO'
    }
    return this.http.post<any>(`${this.baseUrl}/reservas/cancelar`, requestBody);
  }

  // 6. Obtener el historial de mis reservas
  obtenerMisReservas(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/reservas/mis-reservas`);
  }

reservarPack(turnosIds: number[]): Observable<any> {
    // 1. Envolvemos el array en el objeto que espera el backend
    const request = {
      turnosIds: turnosIds
    };

    // 2. Recuperamos el token
    const token = localStorage.getItem('token_endereza2'); 
    
    // 3. Armamos las cabeceras con el Token
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}` 
    });
    
    // 4. ¡LA MAGIA!: Agregamos las opciones con los headers al final
    return this.http.post<any>(`${this.baseUrl}/reservas/pack`, request, { headers: headers });
  }
  // 7. Ingresar a Lista de Espera (NUEVO)
  ingresarListaEspera(reservaData: any): Observable<any> {
    const token = localStorage.getItem('token_endereza2'); 
    let headers = new HttpHeaders();
    
    if (token && token !== 'null' && token !== 'undefined') {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    
    // Apunta al endpoint de lista de espera en tu ReservaController
    return this.http.post<any>(`${this.baseUrl}/reservas/ingresarListaEspera`, reservaData, { headers });
  }
  generarLinkPagoPack(idsReservas: number[], esSena: boolean): Observable<any> {
    const token = localStorage.getItem('token'); 
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}` 
    });

    // Pasamos el booleano en la URL y el array en el body
    return this.http.post<any>(`${this.baseUrl}/pagos/generar-link-pack?esSena=${esSena}`, idsReservas, { headers: headers });
  }

  registrarAsistencia(codigoEscaneado: string): Observable<any> {
    const payload = {
      datosQr: codigoEscaneado
    };
    
    return this.http.post(`${this.baseUrl}/reservas/asistencia`, payload);
  }
}