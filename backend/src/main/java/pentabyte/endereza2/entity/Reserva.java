package pentabyte.endereza2.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import pentabyte.endereza2.enums.EstadoPago;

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


    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean pendiente = true;
    
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime fechaCreacion;
    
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
