package pentabyte.endereza2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pentabyte.endereza2.entity.Actividad;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActividadDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private Double costo;
    private Double costoSuscripcion;

    public static ActividadDTO fromEntity(Actividad actividad) {
        return new ActividadDTO(
            actividad.getId(), actividad.getNombre(), actividad.getDescripcion(),
            actividad.getCosto(), actividad.getCostoSuscripcion()
        );
    }
}
