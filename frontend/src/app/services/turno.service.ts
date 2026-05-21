import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TurnoDTO } from '../models/Turno.model';
@Injectable({
    providedIn: 'root' //Significa que este servicio está disponible en toda la aplicación
})

export class TurnoService { //export permite que este archivo se pueda usar en otros lados

    // La URL de tu API de Spring Boot
    private apiUrl = 'http://localhost:8080/api/turnos';

    //inyecta HttpClient y lo guarda automaticamente en una variable http
    constructor(private http: HttpClient) { } 

    // Método para crear el turno (el POST)
    crearTurno(turno: TurnoDTO): Observable<TurnoDTO> {
        return this.http.post<TurnoDTO>(this.apiUrl, turno);
    }

    // Método para modifcar un turno (el PUT)
    modificarTurno(id: number,turno: TurnoDTO): Observable<TurnoDTO> {
        return this.http.put<TurnoDTO>(`${this.apiUrl}/${id}`, turno);
    }

    // Método para modifcar todos los turnos a partir del seleccionado (el PUT)
    modificarRecurrentes(id: number,turno: TurnoDTO): Observable<TurnoDTO> {
        return this.http.put<TurnoDTO>(`${this.apiUrl}/recurrentes/${id}`, turno);
    }

    // Método para eliminar un turno (el DELETE)
    eliminarTurno(id: number): Observable<any> {
        return this.http.delete<any>(`${this.apiUrl}/${id}`);
    }

    // Método para eliminar todos los turnos a partir del seleccionado (el DELETE)
    eliminarRecurrentes(id: number): Observable<any> {
        return this.http.delete<any>(`${this.apiUrl}/recurrentes/${id}`);
    }

    findById(id: number): Observable<TurnoDTO> {
        return this.http.get<TurnoDTO>(`${this.apiUrl}/${id}`);
    }

    listarTurnosPorActividad(idActividad: number): Observable<any[]> {
        // Corregimos la URL para usar parámetros de consulta (?actividadId=1)
        // Así unificamos con lo que hace ReservaService
        return this.http.get<any[]>(`${this.apiUrl}/disponibles?actividadId=${idActividad}`);
    }

    listarTurnosPorActividadYGroupId(actividadId: number): Observable<TurnoDTO[]> {
        return this.http.get<TurnoDTO[]>(`${this.apiUrl}/actividad/${actividadId}/base`);
    }
}