package pentabyte.endereza2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class RecuperarPasswordDTO {
	private String token;
	private String passwordNueva;
}
