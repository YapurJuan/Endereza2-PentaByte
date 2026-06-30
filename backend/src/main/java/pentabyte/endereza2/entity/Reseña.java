package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import pentabyte.endereza2.enums.Valoracion;
import lombok.*;


@Getter
@Setter
@Entity
public class Reseña {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descripcion;

    
    
    @Enumerated(EnumType.ORDINAL)
    private Valoracion valoracion;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "turno_id")
    private Turno turno;
}
