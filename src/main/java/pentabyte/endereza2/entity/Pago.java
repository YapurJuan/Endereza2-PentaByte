package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class Pago {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;
    private Double monto;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;
}
