package pentabyte.endereza2.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data // ¡Magia! Con esto ya tenés todos los setters y getters creados
public class SuscripcionDraftDTO {
    
    private String mesNombre;
    private int mesNumero;
    private BigDecimal costoClaseSuscripcion;
    
    // Turnos donde SÍ hay lugar disponible
    private List<TurnoDTO> turnosDisponibles;
    
    // Turnos del horario habitual que están LLENOS
    private List<TurnoDTO> turnosSinCupo;
    
    // Lista de TODOS los turnos con cupo del mes como reemplazo
    private List<TurnoDTO> opcionesAlternativas;
    
}