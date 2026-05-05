package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class Penalizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Boolean activa;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;
}
