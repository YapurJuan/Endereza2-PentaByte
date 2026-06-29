package pentabyte.endereza2.dto;
import lombok.Getter;
import lombok.Setter;
import java.util.*;
@Getter
@Setter
public class EstadisticasDemandaDto {
    // Acá irán los nombres ["Tren Superior", "Tren Inferior", "Yoga"]
    private List<String> labels = new ArrayList<>(); 
    
    // Acá irán las cantidades [150, 80, 45]
    private List<Long> data = new ArrayList<>();
}
