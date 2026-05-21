package pentabyte.endereza2.dto;

import lombok.Data;
import java.time.LocalDateTime;
@Data
public class ReservaPendiente {
    private Long id;
    private String actividad; 
    private LocalDateTime fecha; 
    private Double monto;
}
