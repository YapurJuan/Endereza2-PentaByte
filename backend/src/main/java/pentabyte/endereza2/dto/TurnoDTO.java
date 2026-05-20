package pentabyte.endereza2.dto;


import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data

public class TurnoDTO {
	@NotNull(message = "El cupo es obligatorio")
	private Integer cupo;
	
	@NotNull(message = "La fecha es obligatoria")
	private LocalDateTime fechaHora;
	
	@NotNull(message = "El ID del encargado es obligatorio")
	private Long encargadoId;
	
	@NotNull(message = "El ID de la actividad es obligatorio")
	private Long actividadId;
	
	@NotNull(message = "El ID de la sala es obligatorio")
	private Long salaId;
}

