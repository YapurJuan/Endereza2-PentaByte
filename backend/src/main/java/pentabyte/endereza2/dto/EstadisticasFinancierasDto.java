package pentabyte.endereza2.dto;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class EstadisticasFinancierasDto {
    private BigDecimal ingresosTotales;
    private BigDecimal totalAbonos;
    private BigDecimal totalReservasIndividuales;
    private double porcentajeAbonos;
    private double porcentajeReservasIndividuales;

    private BigDecimal dineroACobrarTotal;
    private BigDecimal deudaAbonos;
    private BigDecimal deudaReservasIndividuales;
}
