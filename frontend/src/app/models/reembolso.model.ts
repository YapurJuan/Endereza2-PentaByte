export interface ReservaReembolsoDTO {
  id: number;
  actividadNombre: string;
  costo: number;
  clienteId: number;
  fechaHora: string;
}

export interface SuscripcionReembolsoDTO {
  id: number;
  actividadNombre: string;
  costo: number;
  clienteId: number;
  fechaHora: string;
}

export interface Reembolso {
  id: number;
  utilizado: boolean;
  pagado: boolean;
  fechaCreacion: string;
  reserva?: ReservaReembolsoDTO | null;
  suscripcion?: SuscripcionReembolsoDTO | null;
}