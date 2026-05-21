package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import java.math.BigDecimal;

import lombok.*;



@Getter
@Setter
@Entity
public class Pago {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;
    private BigDecimal monto;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;
    @ManyToOne
    @JoinColumn(name = "suscripcion_id", nullable = true)
    private Suscripcion suscripcion;
    @ManyToMany(mappedBy = "pagos")
    private Set<Reserva> reservas = new HashSet<>();
}
