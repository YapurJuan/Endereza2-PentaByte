package pentabyte.endereza2.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import pentabyte.endereza2.enums.Valoracion;
@Getter
@Setter
public class MisReseñasDto {
    private LocalDateTime fechaHora;
    private String descripcion;
    private Long idReserva;
    private String actividad;
    private int valoracion;
    private Long idReseña;
    public static int convertirEnumAInt(Valoracion valoracion){
        return  valoracion.getValor();
    }
    
}
