export interface ReservaDetalle {
  id: number;
  actividadNombre: string;
  fechaHora: string;
  salaNombre: string;
  estadoPago: string;
  qrData: string | null;
}

export interface ReservaListaDTO {
  id: number; 
  actividadNombre: string;
  fechaHora: string;
  estadoPago: string;
  activo: boolean;
  cancelada: boolean;
}

export interface ReservaDetalleDTO {
  id: number;
  actividadNombre: string;
  salaNombre: string;
  fechaHora: string;
  estadoPago: string;
  qrData: string | null;
  activo: boolean;
  cancelada: boolean;
  
}
