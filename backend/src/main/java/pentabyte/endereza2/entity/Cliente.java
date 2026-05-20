package pentabyte.endereza2.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import pentabyte.endereza2.enums.Infraccion;

@Getter
@Setter
@Entity // indica a SpringBoot que debe crear una tabla en la BDD
public class Cliente {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer edad;
    private String obraSocial;
    private String historialClinico;

    // Cantidad de infracciones para penalizar
    @Enumerated(EnumType.ORDINAL)
    private Infraccion infraccion;

    // Aquí está la relación. MySQL creará una columna llamada "persona_id"
    @OneToOne
    @JsonIgnore
    @JoinColumn(name = "persona_id")
    private Persona persona;

}
