package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;
import pentabyte.endereza2.enums.EstadoPago;

import java.time.LocalDateTime;

@Data
@Entity
public class Suscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaInicio;

    @Enumerated(EnumType.STRING)
    private EstadoPago estadoPago;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "turno_id")
    private Turno turno;
}
