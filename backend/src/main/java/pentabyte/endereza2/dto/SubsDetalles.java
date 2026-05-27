package pentabyte.endereza2.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import pentabyte.endereza2.enums.EstadoPago;
@Data
public class SubsDetalles {
    private Long id; // Agregado
    private LocalDateTime fechaInicio;
    private BigDecimal costo;
    private String actividad;
    private EstadoPago estadoPago; // Agregado
    private LocalDateTime horaTurno;
    private String sala;
    private boolean activo;
    private boolean pendiente;
}
