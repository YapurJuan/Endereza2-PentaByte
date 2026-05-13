package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.service.ReservaService;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @PostMapping("/realizarReservaCliente")
    public ResponseEntity<String> crearReserva(
            @RequestParam Long turnoId, 
            @RequestParam Long clienteId) {
        
        try {
            // Llamamos al servicio y capturamos el mensaje de éxito
            String mensaje = reservaService.realizarReserva(turnoId, clienteId);
            return ResponseEntity.ok(mensaje);
            
        } catch (RuntimeException e) {
            // Si el servicio lanza una excepción (ej: "No hay cupos"), 
            // devolvemos un error 400 (Bad Request) con el motivo.
            return ResponseEntity.badRequest().body(e.getMessage());
            
        } catch (Exception e) {
            // Error genérico por si algo inesperado explota
            return ResponseEntity.internalServerError().body("Error interno: " + e.getMessage());
        }
    }
}