package pentabyte.endereza2.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class PublicarReseñaDto {
    private Long idReserva;
    private int valoracion;
    private String descripcion;
}
