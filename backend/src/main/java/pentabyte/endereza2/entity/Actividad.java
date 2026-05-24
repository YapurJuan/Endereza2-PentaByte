package pentabyte.endereza2.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;



@Getter
@Setter
@Entity
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre no puede estar vacío")
    private String nombre;
    
    @Column(columnDefinition = "TEXT")
    @NotBlank(message = "La descripción no puede estar vacía")
    private String descripcion;
    
    @NotNull(message = "El costo es obligatorio")
    @Positive(message = "El costo debe ser un número positivo")
    private BigDecimal costo;
    
    @NotNull(message = "El costo de suscripción es obligatorio")
    @PositiveOrZero(message = "El costo de suscripción no puede ser negativo")

    private BigDecimal costoSuscripcion;

    @Column(nullable = false)
    private boolean activo = true;

}
