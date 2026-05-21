package pentabyte.endereza2.dto;

import java.math.BigDecimal;

public record DetalleCobroDTO(
		BigDecimal montoFinal, 
	    String descripcion
) {}
