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

    // Método para crear la actividad (el POST)
    crearTurno(turno: TurnoDTO): Observable<TurnoDTO> {
        return this.http.post<TurnoDTO>(this.apiUrl, turno);
    }
}