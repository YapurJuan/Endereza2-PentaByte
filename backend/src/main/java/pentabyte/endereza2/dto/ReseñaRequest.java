package pentabyte.endereza2.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReseñaRequest {
   private int valoracion;
   private String descripcion;
   private String nombreCliente;
   private String apellidoCliente; 
}
