package pentabyte.endereza2.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class ModificarReseñaDto {
    
    private Long idReseña;

    @Min(value = 1, message = "La valoración mínima es 1")
    @Max(value = 5, message = "La valoración máxima es 5")
    private int valoracion;

    
    private String descripcion;

    // --- GETTERS Y SETTERS MANUALES (A prueba de fallos con la 'ñ') ---
    
    public Long getIdReseña() { 
        return idReseña; 
    }
    
    public void setIdReseña(Long idReseña) { 
        this.idReseña = idReseña; 
    }

    public int getValoracion() { 
        return valoracion; 
    }
    
    public void setValoracion(int valoracion) { 
        this.valoracion = valoracion; 
    }

    public String getDescripcion() { 
        return descripcion; 
    }
    
    public void setDescripcion(String descripcion) { 
        this.descripcion = descripcion; 
    }
}