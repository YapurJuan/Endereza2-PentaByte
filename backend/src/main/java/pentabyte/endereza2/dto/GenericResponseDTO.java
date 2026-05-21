package pentabyte.endereza2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GenericResponseDTO {
    private String mensaje;
    private String error;

    public static GenericResponseDTO success(String mensaje) {
        return new GenericResponseDTO(mensaje, null);
    }

    public static GenericResponseDTO error(String error) {
        return new GenericResponseDTO(null, error);
    }
}
