import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Actividad } from '../models/actividad.model';

export interface ActividadDetalle {
  nombre: string;
  descripcion: string;
}
@Injectable({
  providedIn: 'root' //Significa que este servicio está disponible en toda la aplicación
})

export class ActividadService { //export permite que este archivo se pueda usar en otros lados

  // La URL de tu API de Spring Boot
  private apiUrl = 'http://localhost:8080/api/actividades';

  //inyecta HttpClient y lo guarda automaticamente en una variable http
  constructor(private http: HttpClient) { } 

  // Método para crear la actividad (el POST)
  crearActividad(actividad: Actividad): Observable<Actividad> {
    return this.http.post<Actividad>(this.apiUrl, actividad);
  }

  listarActividades():Observable<any[]>{
    return this.http.get<any[]>('http://localhost:8080/api/actividades/lista-actividades');
  }
  
  getActividadesHome(): Observable<ActividadDetalle[]> {
    return this.http.get<ActividadDetalle[]>(`${this.apiUrl}/getDetallesActividad`);
  }
  // Método para eliminar
  eliminarActividad(id: number): Observable<any> {
  // Asegurate de que la URL coincida con tu backend
    return this.http.delete(`http://localhost:8080/api/actividades/${id}`);
  }

  // Método para modificar
  actualizarActividad(id: number, actividad: any): Observable<any> {
    return this.http.put(`http://localhost:8080/api/actividades/${id}`, actividad);
  }
}