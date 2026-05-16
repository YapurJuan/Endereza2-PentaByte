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

        // saco el DNI (o email) del token
        String identificador = userDetails.getUsername(); 
        
        // Le paso el identificador al service
        String resultado = reservaService.reservaCliente(request.getTurnoId(), identificador);
        
        return ResponseEntity.ok(GenericResponseDTO.success(resultado));
    }

   // 2. Obtener detalle de reserva (PROTEGIDO CONTRA IDOR)
    @GetMapping("/detalle/{id}")
    public ResponseEntity<?> obtenerDetalle(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        // Sacamos el DNI del usuario que hace la petición
        String dniUsuario = userDetails.getUsername(); 

        // Le pasamos el ID y el DNI al servicio para que verifique si es el dueño
        ReservaDetalleDTO detalle = reservaService.obtenerDetalleReserva(id, dniUsuario);
        
        return ResponseEntity.ok(detalle);
    }
    // 3. Cancelar reserva
    @PostMapping("/cancelar")
    public ResponseEntity<?> cancelarReserva(
            @RequestBody CancelacionRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {

        // Extraemos el DNI del usuario autenticado de la misma forma
        String identificador = userDetails.getUsername();

        // Le pasamos el DTO con los datos de la cancelación y el DNI al service
        String resultado = reservaService.cancelarReserva(request, identificador);

        // Devolvemos el mensaje de éxito (con crédito o penalización) al frontend
        return ResponseEntity.ok(GenericResponseDTO.success(resultado));
    }
}