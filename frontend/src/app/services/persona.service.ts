import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PersonaService {

  private apiUrl = 'http://localhost:8080/api/personas';

  constructor(private http: HttpClient) { }

  // Trae todas las personas de la base de datos
  listarPersonas(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  // 🚀 ESTE ES EL QUE SE CONECTA CON TU NUEVO @GetMapping("/encargados")
  listarEncargados(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/encargados`);
  }
}