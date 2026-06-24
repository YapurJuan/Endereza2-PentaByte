import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Persona } from '../models/Persona.model';
import { PasswordRequest, RecuperarPasswordRequest } from '../models/passwordRequest.model';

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

  obtenerPorId(id: number): Observable<Persona> {
    return this.http.get<Persona>(`${this.apiUrl}/${id}`);
  }

  obtenerPorDni(dni: string): Observable<Persona> {
    return this.http.get<Persona>(`${this.apiUrl}/por-dni/${dni}`);
  }

  modificar(id: number, persona: Persona): Observable<Persona> {
    return this.http.put<Persona>(`${this.apiUrl}/modificarDatos/${id}`, persona);
  }

  modificarPassword(dni: string, passwords: PasswordRequest): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/modificarPassword/${dni}`, passwords);
  }

  recuperarPassword(password: RecuperarPasswordRequest){
    return this.http.put<any>(`${this.apiUrl}/recuperarPassword`, password);
  }

  solicitarRecuperacion(email: string): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/solicitarRecuperacion`, { email });
  }
}