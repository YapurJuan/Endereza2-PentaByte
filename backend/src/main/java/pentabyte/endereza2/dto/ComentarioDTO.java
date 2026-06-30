package pentabyte.endereza2.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ComentarioDTO {
    private String clienteNombre;
    private LocalDateTime fecha;
    private Integer valoracion;
    private String descripcion;
}