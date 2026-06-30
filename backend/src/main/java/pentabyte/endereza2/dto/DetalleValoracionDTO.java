package pentabyte.endereza2.dto;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class DetalleValoracionDTO {
    private Double promedioGeneral;
    private Long totalResenas;
    private Map<Integer, Long> distribucionEstrellas; // Ej: {5=80, 4=20, 3=10, 2=5, 1=5}
    private List<ComentarioDTO> comentarios; // Solo los que tienen texto
}
