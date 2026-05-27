package pentabyte.endereza2.entity;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import pentabyte.endereza2.enums.EstadoPago;


@Getter
@Setter

@Entity
public class Suscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaInicio;
    
    private LocalDateTime fechaCreacion;

    @Enumerated(EnumType.STRING)
    private EstadoPago estadoPago;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "turno_id")
    private Turno turno;
    
    @OneToMany(mappedBy = "suscripcion")
    private List<Pago> pagos = new ArrayList<>();
    
    @Column(nullable = false)
    private BigDecimal costo;
    
    @OneToMany(mappedBy = "suscripcion")
    // mappedBy dice: "El cable ya está configurado en la variable 'suscripcion' de la clase Reserva"
    private Set<Reserva> reservas = new HashSet<>();
    
    // Usamos Set para evitar duplicados y mejorar el rendimiento, como charlamos antes
    @Column(nullable = false)
    private boolean activo = true;
    
    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean pendiente = true;
    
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
