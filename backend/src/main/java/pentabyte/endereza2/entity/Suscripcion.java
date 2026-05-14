package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;
import pentabyte.endereza2.enums.EstadoPago;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Setter 
@Getter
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

    @OneToMany(mappedBy = "suscripcion")
    // mappedBy dice: "El cable ya está configurado en la variable 'suscripcion' de la clase Reserva"
    private Set<Reserva> reservas = new HashSet<>();
    // Usamos Set para evitar duplicados y mejorar el rendimiento, como charlamos antes
}
