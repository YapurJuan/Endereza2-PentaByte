export interface ReservaDetalle {
  id: number;
  actividadNombre: string;
  fechaHora: string;
  salaNombre: string;
  estadoPago: string;
  qrData: string | null;
}