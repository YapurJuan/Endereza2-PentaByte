package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;
import pentabyte.endereza2.enums.EstadoPago;

@Data
@Entity
public class Reserva {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private EstadoPago estadoPago; // "Pago", "NoPago", "Señado"

    private Double costo;
    private Boolean asistencia;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "turno_id")
    private Turno turno;

}
