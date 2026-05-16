import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cliente } from '../models/Cliente.model'; // Importas tu modelo

@Injectable({
  providedIn: 'root'
})
export class ClienteService {
  // La URL de tu backend (asegurate que coincida con tu Server de Spring)
  private apiUrl = 'http://localhost:8080/api/clientes';

  constructor(private http: HttpClient) { }

  /**
   * Método para registrar un nuevo cliente.
   * Envía el objeto compuesto (Persona + Datos de Cliente) al backend.
   */
  registrar(cliente: Cliente): Observable<any> {
    return this.http.post(`${this.apiUrl}/registrarse`, cliente);
  }

  /**
   * Podés agregar más métodos según necesites, por ejemplo:
   * obtenerTodos(), obtenerPorDni(dni), etc.
   */
}