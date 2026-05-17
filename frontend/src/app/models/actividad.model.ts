export interface Actividad {
    id?: number;              // El '?' significa que es opcional (el ID no existe cuando creás una nueva)
    nombre: string;
    descripcion: string;
    costo: number;            // En TS, tanto Double como Integer son 'number'
    costoSuscripcion: number;
}