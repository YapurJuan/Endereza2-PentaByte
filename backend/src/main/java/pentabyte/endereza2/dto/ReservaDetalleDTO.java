package pentabyte.endereza2.dto;

import lombok.Data;
import pentabyte.endereza2.enums.EstadoPago;
import java.time.LocalDateTime;

@Data
public class ReservaDetalleDTO {
    private Long id;
    private String actividadNombre;
    private LocalDateTime fechaHora;
    private String salaNombre;
    private EstadoPago estadoPago;
    private String qrData;
    private Boolean activo;
    private Long idSuscripcion;
    private Boolean cancelada;
    private Boolean asistio;
}