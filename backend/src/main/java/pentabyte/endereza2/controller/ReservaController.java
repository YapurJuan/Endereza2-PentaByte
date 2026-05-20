package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import pentabyte.endereza2.dto.CancelacionRequestDTO;
import pentabyte.endereza2.dto.GenericResponseDTO;
import pentabyte.endereza2.dto.ReservaRequestDTO;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.service.ReservaService;
import pentabyte.endereza2.repository.ReservaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    // 1. Crear reservaCliente
    @PostMapping("/realizarReservaCliente")
    public ResponseEntity<GenericResponseDTO> crearReserva(
            @RequestBody ReservaRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {

        String identificador = userDetails.getUsername(); 
        
        // El servicio ya devuelve el DTO estructurado
        GenericResponseDTO respuesta = reservaService.reservaCliente(request.getTurnoId(), identificador);
        
        return ResponseEntity.ok(respuesta);
    }

   // 2. Obtener detalle de reserva (PROTEGIDO CONTRA IDOR)
   @GetMapping("/detalle/{id}")
    public ResponseEntity<ReservaDetalleDTO> obtenerDetalle(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        // Como usas un Global Exception Handler, el try-catch no es necesario.
        // Si el servicio falla, la excepción volará hasta tu @ControllerAdvice.
        String dni = userDetails.getUsername();
        ReservaDetalleDTO detalle = reservaService.obtenerDetalleReserva(id, dni);
        
        return ResponseEntity.ok(detalle);
    }

    // 3. Cancelar reserva
    @PostMapping("/cancelar")
    public ResponseEntity<GenericResponseDTO> cancelarReserva(
            @RequestBody CancelacionRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {

        String identificador = userDetails.getUsername();

        GenericResponseDTO respuesta = reservaService.cancelarReserva(request, identificador);

        return ResponseEntity.ok(respuesta);
    }

    // 4. Ingresar a Lista de Espera (Corregido)
    @PostMapping("/ingresarListaEspera")
    public ResponseEntity<GenericResponseDTO> ingresarListaEspera(
            @RequestBody ReservaRequestDTO request, // Cambiado para reusar el DTO que trae el turnoId
            @AuthenticationPrincipal UserDetails userDetails) {

        String identificador = userDetails.getUsername(); // Obtenemos el DNI por seguridad

        // Llamamos al método correcto del servicio
        GenericResponseDTO respuesta = reservaService.ingresarListaEspera(request.getTurnoId(), identificador);

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/mis-reservas")
    public ResponseEntity<List<ReservaDetalleDTO>> obtenerMisReservas(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        String dniUsuario = userDetails.getUsername();

        List<ReservaDetalleDTO> misReservas = reservaService.obtenerMisReservas(dniUsuario);

        return ResponseEntity.ok(misReservas);
    }
}