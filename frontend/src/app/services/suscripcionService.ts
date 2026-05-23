import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { suscripcionDrafDto, confirmarSuscripcionDto } from '../models/suscripcionDraftDto.model';

@Injectable({
  providedIn: 'root'
})
export class SuscripcionService {
  private apiUrl = 'http://localhost:8080/api/suscripciones';

  constructor(private http: HttpClient) { } 

  // 🚀 Ahora devuelve el DTO con el desglose completo del mes
  simularSuscripcion(idTurno: number): Observable<suscripcionDrafDto> {
    return this.http.get<suscripcionDrafDto>(`${`${this.apiUrl}/simular`}/${idTurno}`);
  }

  // 🚀 Envía las listas de IDs seleccionadas por el paciente
  confirmarSuscripcion(dto: confirmarSuscripcionDto): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/confirmar`, dto);
  }
}