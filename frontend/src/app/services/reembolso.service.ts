import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Reembolso } from '../models/reembolso.model';

@Injectable({
  providedIn: 'root'
})
export class ReembolsoService{
    private apiUrl = 'http://localhost:8080/api/reembolsos';

  constructor(private http: HttpClient) { }

  listarReembolsos(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/listarReembolsos`);
  }

  listarReembolsosPorDni(dni: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/listarReembolsosPorDni?dni=${dni}`);
  }

  cambiarEstadoPago(id: number): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/cambiarEstado/${id}`,{});
  }
}