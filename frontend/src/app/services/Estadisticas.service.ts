import { Injectable } from '@angular/core';
import { HttpClient,HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface EstadisticasFinancieras {
  ingresosTotales: number;
  totalAbonos: number;
  totalReservasIndividuales: number;
  porcentajeAbonos: number;
  porcentajeReservasIndividuales: number;
  dineroACobrarTotal: number;
  deudaAbonos: number;
  deudaReservasIndividuales: number;
}

export interface EstadisticasDemanda {
  labels: string[]; // ["Pilates", "Kinesiología", "Yoga"]
  data: number[];   // [120, 85, 40]
}

@Injectable({
  providedIn: 'root'
})
export class EstadisticasService {
  
  // 2. La URL base de tu controlador en Spring Boot
  // (Ajustá el puerto 8080 o la ruta si en tu backend es distinta)
  private apiUrl = 'http://localhost:8080/api/estadisticas';

  // 3. Inyectamos HttpClient para poder hacer las peticiones
  constructor(private http: HttpClient) { }

  // 4. El método que llama al endpoint @GetMapping("/financieras")
  getEstadisticasFinancieras(actividadId?: number): Observable<EstadisticasFinancieras> {
    let params = new HttpParams();
    
    // Si el componente nos envía un ID, lo agregamos como parámetro de consulta
    if (actividadId !== undefined && actividadId !== null) {
      params = params.set('actividadId', actividadId.toString());
    }

    return this.http.get<EstadisticasFinancieras>(`${this.apiUrl}/financieras`, { params });
  }
  getEstadisticasDemanda(): Observable<EstadisticasDemanda> {
    return this.http.get<EstadisticasDemanda>(`${this.apiUrl}/demanda`);
  }
}