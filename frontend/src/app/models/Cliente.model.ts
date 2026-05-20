import { Persona } from './Persona.model';
export interface Cliente{
    id? : number
    edad : number | null
    persona : Persona 
    breveHistorialClinico? : string 
    obraSocial : string 

}