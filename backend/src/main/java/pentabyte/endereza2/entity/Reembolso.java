package pentabyte.endereza2.entity;
import jakarta.persistence.*;
import pentabyte.endereza2.enums.TipoReembolso;

import lombok.*;


@Getter
@Setter
@Entity // indica a SpringBoot que debe crear una tabla en la BDD
public class Reembolso {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoReembolso tipoReembolso;   
    private boolean utilizado;

    @OneToOne
    @JoinColumn(name = "reserva_id")
    private Reserva reserva;    
}
