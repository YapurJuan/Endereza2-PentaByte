package pentabyte.endereza2.dto;

import lombok.Data;
import java.util.List;
import java.util.ArrayList;

@Data // Nos ahorramos escribir los getters y setters
public class ConfirmarSuscripcionDTO {
    
    private List<Long> turnosAReservarIds = new ArrayList<>();
    
    // Lo mismo acá
    private List<Long> turnosListaEsperaIds = new ArrayList<>();
    
}
