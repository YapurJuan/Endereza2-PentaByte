package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class ListaEspera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;
    @ManyToOne
    @JoinColumn(name = "suscripcion_id", nullable = true)
    private Suscripcion suscripcion;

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

