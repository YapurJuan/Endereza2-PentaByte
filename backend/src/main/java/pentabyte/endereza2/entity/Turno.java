package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@Setter
@Entity
public class Turno {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer cupo;
    private LocalDateTime fechaHora;

    @Transient
    private Integer cuposDisponibles;
    
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "actividad_id")
    private Actividad actividad;

    @ManyToOne
    @JoinColumn(name = "sala_id")
    private Sala sala;

    @ManyToOne
    @JoinColumn(name = "persona_id")
    private Persona encargado;

    @Column(nullable = false)
    private Boolean activo = true;
    
    // Identificador único para el grupo de turnos recurrentes
    @Column(name = "group_id")
    private String groupId;
}