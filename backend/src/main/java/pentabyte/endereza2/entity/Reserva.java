package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;
import pentabyte.endereza2.enums.EstadoPago;

import java.util.HashSet;
import java.util.Set;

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

    @ManyToMany
    @JoinTable(
            name = "pago_reserva", // Nombre de la tabla intermedia
            joinColumns = @JoinColumn(name = "reserva_id"),
            inverseJoinColumns = @JoinColumn(name = "pago_id")
    )
    private Set<Pago> pagos = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "suscripcion_id", nullable = true)
    // nullable = true representa el (0,1): la reserva puede no tener suscripción
    private Suscripcion suscripcion;

    @Column(nullable = false)
    private boolean activo = true;
}
