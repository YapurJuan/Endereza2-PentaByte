package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.*;
import pentabyte.endereza2.enums.EstadoPago;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@Setter
@Entity
public class Reserva {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private EstadoPago estadoPago;

    private Double costo;
    private Boolean asistencia;
    private Boolean activo;

    @PrePersist
    protected void antesDeGuardar() {
        if (this.activo == null) {
            this.activo = true;
        }
    }

    @JsonIgnore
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
}
