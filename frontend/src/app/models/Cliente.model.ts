import { Persona } from './Persona.model';
export interface Cliente{
    id? : number
    fechaNacimiento: string; // Angular maneja las fechas como string (formato ISO)
    persona : Persona 
    breveHistorialClinico? : string 
    obraSocial : string 

}