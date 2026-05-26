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

    // Le cambiamos el nombre para que tenga sentido con lo que guarda
    private Integer lugaresLibres;

    private String groupId;
    
    // MÉTODO 1: Mantiene vivo al TurnoService y al resto de tu backend
    public static TurnoDTO fromEntity(Turno turno) {
        return fromEntity(turno, 0L);
    }

    // MÉTODO 2: El que calcula la disponibilidad en tiempo real
    public static TurnoDTO fromEntity(Turno turno, Long reservasCalculadas) {
        // Hacemos el cálculo seguro usando solo getCupo()
        int reservas = reservasCalculadas != null ? reservasCalculadas.intValue() : 0;
        int libres = turno.getCupo() - reservas;
        
        return new TurnoDTO(
                turno.getId(),
                turno.getCupo(), 
                turno.getFechaHora(), 
                turno.getEncargado().getId(), 
                turno.getActividad().getId(), 
                turno.getSala().getId(),
                libres < 0 ? 0 : libres, // Si da negativo, clava un 0
                turno.getGroupId()
        );
    }
}