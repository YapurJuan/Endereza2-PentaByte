package pentabyte.endereza2.dto;

import java.util.List;


public record PagoRequestDTO (
		Long idUsuario,       
	    String tipoPago,      // Va a recibir: "INDIVIDUAL", "SUSCRIPCION", o "PACK"
	    List<Long> idsItems,  // Va a recibir una lista de números ej: [1, 2, 5]
	    boolean pagoTotal
){}
