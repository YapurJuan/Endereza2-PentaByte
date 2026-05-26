package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.*;
import pentabyte.endereza2.enums.EstadoPago;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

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

    private BigDecimal costo;
    private Boolean asistencia;
    private LocalDateTime fechaCreacion;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean pendiente = true;
    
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

    @Column(nullable = false)
    private boolean activo = true;
    
    public Reserva() {
    	this.fechaCreacion = LocalDateTime.now();
    }

    
    public BigDecimal getMontoPagado() {
        if (this.pagos == null || this.pagos.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return this.pagos.stream()
                         .map(Pago::getMonto)
                         .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal getMontoRestante() {
        if (this.costo == null) {
            return BigDecimal.ZERO;
        }
        return this.costo.subtract(getMontoPagado());
    }

}
