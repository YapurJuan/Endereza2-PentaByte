package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;


@Getter
@Setter
@Entity
public class Penalizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Boolean activa;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;
}
