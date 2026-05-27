import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

// 1. Creamos una interfaz para mapear el PagoResponseDTO de tu Java
export interface PagoResponseDTO {
  // Ajustá estos nombres según cómo se llamen las variables en tu PagoResponseDTO de Java
  idPreferencia: string; 
  urlPago: string;       
}

@Injectable({
  providedIn: 'root'
})
export class PagoService {

  private apiUrl = 'http://localhost:8080/api/pagos'; 

  constructor(private http: HttpClient) {}

  /**
   * Genera el link de Mercado Pago para una Reserva Individual.
   */
  generarLinkPago(reservaId: string | number): Observable<PagoResponseDTO> {
    const token = localStorage.getItem('token_endereza2'); 
    
    let headers = new HttpHeaders();
    if (token && token !== 'null' && token !== 'undefined') {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }

    // Le sacamos el responseType: 'text' porque ahora Java devuelve un JSON (PagoResponseDTO)
    return this.http.post<PagoResponseDTO>(`${this.apiUrl}/generar-link/${reservaId}`, {}, { headers });
  }

  /**
   * Genera el link para un Pack de Clases
   */
  generarLinkPack(reservaIds: number[], esSena: boolean = false): Observable<PagoResponseDTO> {
    const token = localStorage.getItem('token_endereza2');
    
    let headers = new HttpHeaders();
    if (token && token !== 'null' && token !== 'undefined') {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }

    return this.http.post<PagoResponseDTO>(`${this.apiUrl}/generar-link-pack?esSena=${esSena}`, reservaIds, { headers });
  }

  /**
   * Genera el link para una Suscripción Mensual
   */
  generarLinkSuscripcion(suscripcionId: string | number, esSena: boolean = false): Observable<PagoResponseDTO> {
    const token = localStorage.getItem('token_endereza2');
    
    let headers = new HttpHeaders();
    if (token && token !== 'null' && token !== 'undefined') {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }

    // 👇 CORRECCIÓN: Cambiamos ?esSena= por ?sena= para que coincida con Java
    // (Y agregale /pagos si tu apiUrl llega solo hasta /api)
    return this.http.post<PagoResponseDTO>(`${this.apiUrl}/generar-link-suscripcion/${suscripcionId}?sena=${esSena}`, {}, { headers });
  }
}