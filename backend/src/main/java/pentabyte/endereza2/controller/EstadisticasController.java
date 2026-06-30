package pentabyte.endereza2.controller;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Import PreAuthorize
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.service.EstadisticasServices;
import pentabyte.endereza2.dto.EstadisticasFinancierasDto;
import pentabyte.endereza2.dto.EstadisticasDemandaDto;
import pentabyte.endereza2.dto.EstadisticasReseñasDto;
import java.util.Map;
import java.util.HashMap;
@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasController {
    @Autowired
    private EstadisticasServices estadisticasServices;

    @GetMapping("/financieras") 
    public ResponseEntity<?> estadisticasFinancieras() {
        try {
            // Llama al servicio que procesa la matemática pesada de reservas y suscripciones
            EstadisticasFinancierasDto estadisticas = this.estadisticasServices.traerDtoFinancieros();
            return ResponseEntity.status(HttpStatus.OK).body(estadisticas);
        }
        catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("mensaje", "No se pudo obtener los datos financieros");
            error.put("detalles", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);    
        }
    }

    @GetMapping("/demanda")
    public ResponseEntity<?> estadisticasDemanda() {
        try {
            EstadisticasDemandaDto estadisticas = this.estadisticasServices.traerDtoDemanda();
            return ResponseEntity.status(HttpStatus.OK).body(estadisticas);
        }
        catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("mensaje", "No se pudo obtener los datos de demanda");
            error.put("detalles", e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);    
        }
    }
    /* 
    public ResponseEntity<?> estadisticasReseñas(){}

*/
}