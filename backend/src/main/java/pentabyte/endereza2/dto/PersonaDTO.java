package pentabyte.endereza2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pentabyte.endereza2.entity.Persona;

import java.util.List;
import java.util.stream.Collectors;
import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PersonaDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String dni;
    private Set<String> roles = new HashSet<>();

    // Método estático para convertir de Entidad a DTO fácilmente
    public static PersonaDTO fromEntity(Persona persona) {
        return new PersonaDTO(
            persona.getId(), persona.getNombre(), persona.getApellido(), 
            persona.getEmail(), persona.getTelefono(), persona.getDni(), 
            persona.getRoles().stream()
                   .map(rol -> rol.getNombre())
                   .collect(Collectors.toSet())
        );
    }
}
