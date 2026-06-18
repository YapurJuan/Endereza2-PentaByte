import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// Definimos una interfaz limpia para el Body que espera Spring Boot
export interface PublicarResenaDTO {
  idReserva: number;          // El ID de la reserva
  valoracion: number;      // La calificación (1 a 5)
  descripcion?: string; // El comentario opcional
}
export interface MisResenasDTO {
  idReseña: number;     // ID único de la reseña para poder editar o eliminar
  descripcion: string;  // El comentario escrito por el paciente
  valoracion: number;   // El número entero de estrellas (del 1 al 5)
  fechaHora: string;    // La fecha y hora que llega de Java (ideal formatearla con el DatePipe de Angular)
  actividad: string;    // El nombre de la práctica (ej: "Kinesiología Traumatológica")
}
@Injectable({
  providedIn: 'root'
})
export class ResenaService {

  // Cambiá esta URL por la que corresponda a tu entorno/configuración del proyecto
  private apiUrl = 'http://localhost:8080/api/reseña'; 

  constructor(private http: HttpClient) { }

  /**
   * Envía la reseña al backend mapeando el idCliente en la URL y el DTO en el Body
   */
  publicarResena( datosResena: PublicarResenaDTO): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/publicar`, datosResena);  
  }

  obtenerMisResenas(dni: string): Observable<MisResenasDTO[]> {
    // Usamos template literals (las comillas invertidas ``) para inyectar el DNI en la URL
    return this.http.get<MisResenasDTO[]>(`${this.apiUrl}/misReseñas/${dni}`);
  }
  eliminarResena(idReseña: number): Observable<any> {
    console.log('Simulando eliminación de reseña ID:', idReseña);
    // Temporalmente podés retornar un observable vacío o comentarlo si preferís
    return new Observable(subscriber => subscriber.next({ mensaje: 'Simulado' }));
  }

  /**
   * Modifica una reseña existente (Preparado para cuando esté el backend)
   */
  modificarResena(idReseña: number, datos: { descripcion: string, puntos: number }): Observable<any> {
    console.log('Simulando modificación de reseña ID:', idReseña, datos);
    return new Observable(subscriber => subscriber.next({ mensaje: 'Simulado' }));
  }
}

