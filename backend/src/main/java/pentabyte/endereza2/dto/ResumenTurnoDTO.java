package pentabyte.endereza2.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResumenTurnoDTO {
	private Long turnoId;
    private String actividadNombre;
    private LocalDateTime fechaHora;
    private Double promedio;
    private Long totalResenas;
}
