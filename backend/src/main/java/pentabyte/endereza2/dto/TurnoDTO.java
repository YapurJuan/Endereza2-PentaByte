package pentabyte.endereza2.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import pentabyte.endereza2.entity.Turno;
import java.time.LocalDateTime;

@Data // Genera getters, setters y toString automáticamente
@NoArgsConstructor // Genera un constructor vacío por las dudas
public class TurnoDTO {
    
    private Long id;
    private LocalDateTime fechaHora;
    private int cupo;

    // ESTE ES EL CONSTRUCTOR MÁGICO QUE ARREGLA TU ERROR DE ::new
    public TurnoDTO(Turno turno) {
        this.id = turno.getId();
        this.fechaHora = turno.getFechaHora();
        this.cupo = turno.getCupo();
    }
}
