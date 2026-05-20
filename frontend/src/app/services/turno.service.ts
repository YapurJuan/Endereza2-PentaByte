import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http'; // <-- Asegurate de tener este import
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TurnoService {
  
  // 1. La URL tiene que apuntar al puerto de Spring Boot (8080), no al de Angular (4200)
  private apiUrl = 'http://localhost:8080/api/turnos'; 

  // 2. Inyectamos el HttpClient en el constructor
  constructor(private http: HttpClient) { }

  listarTurnosPorActividad(idActividad: number): Observable<any[]> {
    // 3. Usamos el this.http.get para disparar la petición externa
    // Esto va a armar: http://localhost:8080/api/turnos/disponibles/1
    return this.http.get<any[]>(`${this.apiUrl}/disponibles/${idActividad}`);
  }
}