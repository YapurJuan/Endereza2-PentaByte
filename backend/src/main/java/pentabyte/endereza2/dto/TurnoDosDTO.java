package pentabyte.endereza2.dto;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;
import pentabyte.endereza2.entity.Turno;

@Data // Genera getters, setters y toString automáticamente
@NoArgsConstructor // Genera un constructor vacío por las dudas
public class TurnoDosDTO {
    
    private Long id;
    private LocalDateTime fechaHora;
    private int cupo;

    // ESTE ES EL CONSTRUCTOR MÁGICO QUE ARREGLA TU ERROR DE ::new
    public TurnoDosDTO(Turno turno) {
        this.id = turno.getId();
        this.fechaHora = turno.getFechaHora();
        this.cupo = turno.getCupo();
    }
}
