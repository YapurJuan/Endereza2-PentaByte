package pentabyte.endereza2.dto;

import lombok.Data;

@Data
public class ResumenActividadDTO {
    private Long actividadId;
    private String actividadNombre;
    private Double promedio; // Ej: 4.5
    private Long totalResenas; // Para mostrar "Basado en 120 opiniones"
}
