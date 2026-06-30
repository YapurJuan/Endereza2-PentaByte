package pentabyte.endereza2.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import pentabyte.endereza2.entity.Reserva;

@Data
public class ReservaReembolsoDTO {
	private Long id;
	private String actividadNombre;
	private BigDecimal costo;
	private Long clienteId;
	private LocalDateTime fechaHora;
	
	public static ReservaReembolsoDTO fromEntity(Reserva r) {
		ReservaReembolsoDTO dto = new ReservaReembolsoDTO();
		dto.setId(r.getId());
		dto.setActividadNombre(r.getTurno().getActividad().getNombre());
		dto.setCosto(r.getCosto());
		dto.setClienteId(r.getCliente().getId());
		dto.setFechaHora(r.getTurno().getFechaHora());
		
		return dto;
	}
}
