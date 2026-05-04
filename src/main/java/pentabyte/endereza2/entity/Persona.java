package pentabyte.endereza2.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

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
    private List<Rol> roles; // Ahora es una lista, no un objeto único
