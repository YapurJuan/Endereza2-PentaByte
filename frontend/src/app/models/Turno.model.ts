// ============================================================================
// 1. Lo que mandás al Backend para CREAR o MODIFICAR (Machea con tu TurnoDTO de Java)
// ============================================================================
export interface TurnoDTO {
  id?: number;              
  fechaHora: string;        // Formato ISO: YYYY-MM-DDTHH:mm:ss
  cupo: number;
  cuposDisponibles?: number;
  salaId: number;
  actividadId: number;
  encargadoId: number;
  groupId?: string | null;  
}

// ============================================================================
// 2. Lo que RECIBÍS del Backend (Machea con tu Entity de Java para listados/detalles)
// ============================================================================
export interface Turno {
  id: number;
  fechaHora: string;
  cupo: number;
  activo: boolean;
  groupId: string | null;
  
  // Relaciones completas
  sala: any;        
  actividad: any;   
  encargado: any;   
}

export interface TurnoDosDTO{
  id: number;
  fechaHora: Date;
  cupo: number;
}