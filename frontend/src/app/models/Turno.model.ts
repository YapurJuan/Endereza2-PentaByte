export interface Turno{
  id?: number;
  cupo:number;
  fechaYhora: Date;
  actividadId: number;
  salaId: number; // Refactorizado según tu diseño de DB
  email: string;
  encargadoId: number;    
}