package pentabyte.endereza2.entity;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import pentabyte.endereza2.enums.TipoReembolso;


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
    
    public Reembolso() {
    	this.fechaCreacion = LocalDate.now();
    }
}
