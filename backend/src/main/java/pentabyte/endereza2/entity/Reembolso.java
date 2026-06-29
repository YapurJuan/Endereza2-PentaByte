package pentabyte.endereza2.entity;
import java.time.LocalDate;

import jakarta.persistence.*;
import pentabyte.endereza2.enums.TipoReembolso;

import lombok.*;


@Getter
@Setter
@Entity // indica a SpringBoot que debe crear una tabla en la BDD
public class Reembolso {
    
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoReembolso tipoReembolso;   
    
    private boolean utilizado;
    
    private boolean pagado;
    
    private LocalDate fechaCreacion;

    @OneToOne
    @JoinColumn(name = "reserva_id", nullable = true) // 👈 Ahora puede ser null
    private Reserva reserva;    

    @ManyToOne // 👈 AGREGAMOS ESTA RELACIÓN
    @JoinColumn(name = "suscripcion_id", nullable = true)
    private Suscripcion suscripcion; 
}
