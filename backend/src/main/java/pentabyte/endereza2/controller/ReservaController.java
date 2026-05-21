package pentabyte.endereza2.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.service.ReservaService;
import pentabyte.endereza2.repository.ReservaRepository;
import java.util.List;
import java.util.Map;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.dto.ReservaPendiente;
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
            String resultado = reservaService.reservaCliente(request.getTurnoId(), clienteIdLogueado);
            return ResponseEntity.ok("{\"mensaje\": \"" + resultado + "\"}");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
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
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @PreAuthorize("hasAnyAuthority('ROL_SECRETARIO', 'ROL_ADMIN')")
    @GetMapping("/listaReservas/{dni}")
    public ResponseEntity<?> listaReservas(@PathVariable  String dni) {
        try {
            List<ReservaPendiente> reservasCliente = this.reservaService.getReservas(dni);
            return ResponseEntity.ok(reservasCliente);
        } catch (Exception e) {
            // Empaquetamos el error en un Map para que sea un solo argumento válido
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
}

// Clase para el JSON de creación
class ReservaRequest {
    private Long turnoId;
    public Long getTurnoId() { return turnoId; }
    public void setTurnoId(Long turnoId) { this.turnoId = turnoId; }
}