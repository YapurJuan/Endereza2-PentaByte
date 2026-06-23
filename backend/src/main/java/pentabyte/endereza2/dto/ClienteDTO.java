package pentabyte.endereza2.dto;

import java.time.LocalDate;

import lombok.Data;
import pentabyte.endereza2.entity.Cliente;

@Data
public class ClienteDTO {
	private Long id;

    private LocalDate fechaNacimiento; // para usar calendario en el registro
    private String obraSocial;
    private String historialClinico;
    
    private PersonaDTO persona;
    
    public static ClienteDTO fromEntity(Cliente cliente) {
    	ClienteDTO dto = new ClienteDTO();
    	
    	dto.setId(cliente.getId());
    	dto.setFechaNacimiento(cliente.getFechaNacimiento());
    	dto.setObraSocial(cliente.getObraSocial());
    	dto.setHistorialClinico(cliente.getHistorialClinico());
    	dto.setPersona(PersonaDTO.fromEntity(cliente.getPersona()));
    	
    	return dto;
    }
}
