package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus; // IMPORTANTE
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import pentabyte.endereza2.dto.CancelacionRequestDTO;
import pentabyte.endereza2.dto.GenericResponseDTO;
import pentabyte.endereza2.dto.ReservaRequestDTO;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.service.ReservaService;
// import pentabyte.endereza2.repository.ReservaRepository; // (No lo estabas usando aquí, mejor ocultarlo)

import java.util.HashMap; // IMPORTANTE
import java.util.List;
import java.util.Map;     // IMPORTANTE

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    // 1. Crear reservaCliente
    @PostMapping("/realizarReservaCliente")
    public ResponseEntity<?> crearReserva(
            @RequestBody ReservaRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String identificador = userDetails.getUsername(); 
            GenericResponseDTO respuesta = reservaService.reservaCliente(request.getTurnoId(), identificador);
            return ResponseEntity.ok(respuesta); // HTTP 200

        } catch (RuntimeException e) {
            // Atrapamos el error "Ya tienes una reserva..." o "No hay cupos..."
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", e.getMessage());
            // Devolvemos 409 Conflict para que Angular lea el mensaje y no salte el 403
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
        }
    }

   // 2. Obtener detalle de reserva
   @GetMapping("/detalle/{id}")
    public ResponseEntity<?> obtenerDetalle(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        try {
            String dni = userDetails.getUsername();
            ReservaDetalleDTO detalle = reservaService.obtenerDetalleReserva(id, dni);
            return ResponseEntity.ok(detalle);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    // 3. Cancelar reserva
    @PostMapping("/cancelar")
    public ResponseEntity<?> cancelarReserva(
            @RequestBody CancelacionRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            String identificador = userDetails.getUsername();
            GenericResponseDTO respuesta = reservaService.cancelarReserva(request, identificador);
            return ResponseEntity.ok(respuesta);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", e.getMessage());
            // Si falla la cancelación (ej: límite de horas pasado), tiramos 400 Bad Request
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    // 4. Ingresar a Lista de Espera 
    @PostMapping("/ingresarListaEspera")
    public ResponseEntity<?> ingresarListaEspera(
            @RequestBody ReservaRequestDTO request, 
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            String identificador = userDetails.getUsername(); 
            GenericResponseDTO respuesta = reservaService.ingresarListaEspera(request.getTurnoId(), identificador);
            return ResponseEntity.ok(respuesta);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
        }
    }

    // 5. Mis Reservas
    @GetMapping("/mis-reservas")
    public ResponseEntity<?> obtenerMisReservas(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String dniUsuario = userDetails.getUsername();
            List<ReservaDetalleDTO> misReservas = reservaService.obtenerMisReservas(dniUsuario);
            return ResponseEntity.ok(misReservas);

        } catch (RuntimeException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("mensaje", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}