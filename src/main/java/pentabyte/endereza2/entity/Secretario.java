package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity // indica a SpringBoot que debe crear una tabla en la BDD
public class Secretario {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private String telefono;

    // Aquí está la relación. MySQL creará una columna llamada "persona_id"
    @OneToOne
    @JoinColumn(name = "persona_id")
    private Persona persona;
}
