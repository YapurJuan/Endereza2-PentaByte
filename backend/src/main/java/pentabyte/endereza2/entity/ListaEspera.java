package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import pentabyte.endereza2.enums.EstadoListaEspera;
import lombok.*;



@Getter
@Setter
@Entity
public class ListaEspera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;

    @ManyToOne
    @JoinColumn(name = "suscripcion_id", nullable = true)
    private Suscripcion suscripcion;
    private EstadoListaEspera estado;


    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "turno_id")
    private Turno turno;
    @PrePersist
    protected void onCreate() {
        this.fechaHora = LocalDateTime.now(); // Te automatiza setear la fecha/hora actual
    }
 // Método "helper" opcional pero súper útil para mantener tu código limpio
    public boolean tienePrioridadAlta() {
        return this.suscripcion != null;
    }
}

