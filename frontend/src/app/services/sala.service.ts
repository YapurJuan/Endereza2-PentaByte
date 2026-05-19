import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class SalaService {

  // Viendo tu código del back, la ruta quedó fija en:
  private apiUrl = 'http://localhost:8080/api/salas';

  constructor(private http: HttpClient) { }

  // 🚀 ESTE ES EL QUE LLAMA TU COMPONENTE TURNO-FORM EN EL ngOnInit
  listarSalas(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }
}