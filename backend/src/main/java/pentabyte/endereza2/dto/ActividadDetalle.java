package pentabyte.endereza2.dto;

public class ActividadDetalle {
    
    private String nombre;
    private String descripcion;

    // Constructor vacío
    public ActividadDetalle() {
    }

    // Getters y Setters explícitos (Sin depender de Lombok)
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
