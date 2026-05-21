package pentabyte.endereza2.enums;

public enum EstadoListaEspera {
    
    // El cliente está haciendo fila virtual, esperando que alguien cancele.
    PENDIENTE, 
    
    // El sistema detectó un lugar libre y le transformó la espera en una Reserva real.
    ASIGNADO,  
    
    // (Opcional pero recomendado) Por si el cliente se cansa de esperar 
    // y decide salirse de la fila antes de que se le asigne un turno.
    CANCELADO  
}