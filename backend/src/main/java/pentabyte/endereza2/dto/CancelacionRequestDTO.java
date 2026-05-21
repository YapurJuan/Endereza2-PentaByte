package pentabyte.endereza2.dto;

import lombok.Data;
import pentabyte.endereza2.enums.TipoReembolso;

@Data
public class CancelacionRequestDTO {
    private long reservaId;
    private TipoReembolso tipoCompensacion;
    
}
