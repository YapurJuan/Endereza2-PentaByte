export interface Persona{
  id?: number;
  nombre: string;
  apellido: string;
  dni: string;
  telefono: string; // Refactorizado según tu diseño de DB
  email: string;
  password?: string;    
}