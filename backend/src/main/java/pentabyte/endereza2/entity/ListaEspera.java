package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import pentabyte.endereza2.enums.EstadoListaEspera;
import lombok.*;



@Getter
@Setter
@Entity
public class ListaEspera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;
    private EstadoListaEspera estado;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "turno_id")
    private Turno turno;
}
