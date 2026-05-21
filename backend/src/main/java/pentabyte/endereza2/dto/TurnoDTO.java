package pentabyte.endereza2.dto;


import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;

import lombok.Data;
import lombok.NoArgsConstructor;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Turno;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TurnoDTO {
	private Long id; // 👈 Fundamental para que el front pueda modificar/eliminar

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

	private String groupId;
	
	// Método estático para convertir de Entidad a DTO fácilmente
    public static TurnoDTO fromEntity(Turno turno) {
        return new TurnoDTO(
                turno.getId(),
        		turno.getCupo(), turno.getFechaHora(), 
        		turno.getEncargado().getId(), turno.getActividad().getId(), 
        		turno.getSala().getId(),
				turno.getGroupId());
    }
}

