package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity // indica a SpringBoot que debe crear una tabla en la BDD
public class Cliente {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer edad;
    private String obraSocial;
    private String historiaClinica;

    // Aquí está la relación. MySQL creará una columna llamada "persona_id"
    @OneToOne
    @JoinColumn(name = "persona_id")
    private Persona persona;

}
