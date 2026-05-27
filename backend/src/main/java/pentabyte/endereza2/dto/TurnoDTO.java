package pentabyte.endereza2.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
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

	private Integer cuposDisponibles;

    private String groupId;

    // MÉTODO 1: Mantiene vivo al TurnoService y al resto de tu backend
    public static TurnoDTO fromEntity(Turno turno) {
        return fromEntity(turno, 0L);
    }
	
	// Método estático para convertir de Entidad a DTO fácilmente
    public static TurnoDTO fromEntity(Turno turno) {
		TurnoDTO dto = new TurnoDTO();
		dto.setId(turno.getId());
		dto.setCupo(turno.getCupo());
		dto.setFechaHora(turno.getFechaHora());
		dto.setEncargadoId(turno.getEncargado().getId());
		dto.setActividadId(turno.getActividad().getId());
		dto.setSalaId(turno.getSala().getId());
		dto.setGroupId(turno.getGroupId());

		// cuposDisponibles no lo seteamos acá, porque lo calcula el TurnoService luego

		return dto;
	}
}
