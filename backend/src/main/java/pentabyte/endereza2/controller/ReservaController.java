package pentabyte.endereza2.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.service.ReservaService;
import pentabyte.endereza2.repository.ReservaRepository;

@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "http://localhost:4200") // Conexión con Angular
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    // 1. Endpoint para crear la reserva (el que ya tenías)
    @PostMapping("/realizarReservaCliente")
    public ResponseEntity<?> crearReserva(@RequestBody ReservaRequest request) {
        try {
            Long clienteIdLogueado = 1L; 
            // Ahora recibimos el Map directo desde el service
            Map<String, Object> resultado = reservaService.reservaCliente(request.getTurnoId(), clienteIdLogueado);
            
            // Spring Boot transforma este Map en un JSON hermoso automáticamente
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            // Mandamos el error también en formato JSON para que Angular lo lea fácil
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 2. Endpoint para ver el detalle con el QR (lo nuevo para tu User Story)
    // Usamos GET porque estamos consultando datos, y pasamos el ID por la URL
    @GetMapping("/detalle/{id}")
    public ResponseEntity<?> obtenerDetalle(@PathVariable Long id) {
        try {
            ReservaDetalleDTO detalle = reservaService.obtenerDetallePorId(id);
            return ResponseEntity.ok(detalle);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @PostMapping("/pack")
    public ResponseEntity<?> reservarPack(@RequestBody ReservaPackRequest request) {
        try {
            Long clienteIdLogueado = 1L; 
            // Recibimos el Map con el mensaje y la lista de IDs
            Map<String, Object> resultado = reservaService.reservaPackCliente(request.getTurnosIds(), clienteIdLogueado);
            
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

   /* @GetMapping("/listaReservas/{idCliente}")
    public ResponseEntiy<?> listaReservas(@PathVariable Long idCliente){
        try {
         List<Reserva> reservasCliente = this.reservaService.getReservas(id);
        return ResponseEntityt.ok(reservasCliente);
        }
        catch(Exception e){
            return ResponseEntity.badRequest().body("error", e.getMessage() );
        }
    }
    */
}

// Clase para el JSON de creación
class ReservaRequest {
    private Long turnoId;
    public Long getTurnoId() { return turnoId; }
    public void setTurnoId(Long turnoId) { this.turnoId = turnoId; }
}
class ReservaPackRequest {
    private List<Long> turnosIds;
    public List<Long> getTurnosIds() { return turnosIds; }
    public void setTurnosIds(List<Long> turnosIds) { this.turnosIds = turnosIds; }
}

class ReservaSuscripcionRequest {
    private Long turnoBaseId;
    public Long getTurnoBaseId() { return turnoBaseId; }
    public void setTurnoBaseId(Long turnoBaseId) { this.turnoBaseId = turnoBaseId; }
}