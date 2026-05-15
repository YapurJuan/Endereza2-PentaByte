package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.service.ReservaService;
//import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "http://localhost:4200") //Conexcion con Angular
public class ReservaController {

    @Autowired
    private ReservaService reservaService;



    
    @PostMapping("/realizarReservaCliente")
    public ResponseEntity<?> crearReserva(@RequestBody ReservaRequest request) {
        try {
            Long clienteIdLogueado = 1L; 

            String resultado = reservaService.reservaCliente(request.getTurnoId(), clienteIdLogueado);
            
            // Devolvemos el mensaje de éxito 
            return ResponseEntity.ok("{\"mensaje\": \"" + resultado + "\"}");

        } catch (RuntimeException e) {
            // Devolvemos el mensaje de error si salta alguna de las validadciones
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}

// Una pequeña clase DTO (Data Transfer Object) para mapear el JSON que envía Angular
class ReservaRequest {
    private Long turnoId;

    public Long getTurnoId() { return turnoId; }
    public void setTurnoId(Long turnoId) { this.turnoId = turnoId; }
}