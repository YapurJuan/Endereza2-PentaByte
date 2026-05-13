package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
@Entity // indica a SpringBoot que debe crear una tabla en la BDD
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long dni;
    private String nombre;
    private String apellido;
    private String email;
    private String password;
    private String telefono;

    @ManyToMany
    @JoinTable(
            name = "persona_roles", // Nombre de la tabla intermedia
            joinColumns = @JoinColumn(name = "persona_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    private Set<Rol> roles = new HashSet<>();
}
