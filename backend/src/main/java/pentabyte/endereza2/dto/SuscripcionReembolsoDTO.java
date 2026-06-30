package pentabyte.endereza2.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import pentabyte.endereza2.entity.Suscripcion;

@Data
public class SuscripcionReembolsoDTO {
	private Long id;
	private String actividadNombre;
	private BigDecimal costo;
	private Long clienteId;
	private LocalDateTime fechaHora;
	
	public static SuscripcionReembolsoDTO fromEntity(Suscripcion s) {
		SuscripcionReembolsoDTO dto = new SuscripcionReembolsoDTO();
		dto.setId(s.getId());
		dto.setActividadNombre(s.getTurno().getActividad().getNombre());
		dto.setCosto(s.getCosto());
		dto.setClienteId(s.getCliente().getId());
		dto.setFechaHora(s.getTurno().getFechaHora());
		
		return dto;
	}
}
