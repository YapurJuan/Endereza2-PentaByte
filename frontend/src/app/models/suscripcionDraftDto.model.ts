import { TurnoDosDTO } from './Turno.model';

export interface suscripcionDrafDto{
    mesNombre: string,
    mesNumero: number,
    costoClaseSuscripcion: number; // 🚀 El BigDecimal de Java se maneja como number acá
  
    // Mapeo directo de las listas del backend de Penta Byte
    turnosDisponibles: TurnoDosDTO[];
    turnosSinCupo: TurnoDosDTO[];
    opcionesAlternativas: TurnoDosDTO[];
}

export interface confirmarSuscripcionDto {
  turnosAReservarIds: number[];
  turnosListaEsperaIds: number[];
}