package pentabyte.endereza2.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pentabyte.endereza2.entity.Reembolso;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReembolsoDTO {
	private Long id;
	private boolean utilizado;
    private boolean pagado;
    private LocalDate fechaCreacion;
    private ReservaReembolsoDTO reserva;
    private SuscripcionReembolsoDTO suscripcion;
    
    public static ReembolsoDTO fromEntity(Reembolso reembolso) {
    	ReembolsoDTO dto = new ReembolsoDTO();
		dto.setId(reembolso.getId());
		dto.setUtilizado(reembolso.isUtilizado());
		dto.setPagado(reembolso.isPagado());
		dto.setReserva((reembolso.getReserva()!= null) ? ReservaReembolsoDTO.fromEntity(reembolso.getReserva()) : null);
		dto.setSuscripcion((reembolso.getSuscripcion()!= null) ? SuscripcionReembolsoDTO.fromEntity(reembolso.getSuscripcion()) : null);
		dto.setFechaCreacion(reembolso.getFechaCreacion());

		return dto;
	}
}
