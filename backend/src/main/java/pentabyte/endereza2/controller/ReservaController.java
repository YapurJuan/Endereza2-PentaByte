package pentabyte.endereza2.controller;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pentabyte.endereza2.dto.QRRequest;
import pentabyte.endereza2.dto.CancelacionRequestDTO;
import pentabyte.endereza2.dto.GenericResponseDTO;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.dto.ReservaRequestDTO;
import pentabyte.endereza2.service.ReservaService;
import pentabyte.endereza2.repository.ReservaRepository;
import java.util.List;
import java.util.Map;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.dto.ReservaPendiente;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "http://localhost:4200")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    // ====================================================================================
    // 1. Crear Reserva Individual (Actualizado: Usa el DNI del Token)
    // ====================================================================================
    @PostMapping("/realizarReservaCliente")
    public ResponseEntity<?> crearReserva(
            @RequestBody ReservaRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            // Extraemos el DNI del cliente autenticado
            String dni = userDetails.getUsername(); 
            
            // Mandamos el DNI al servicio (reemplazando el 1L)
            Map<String, Object> resultado = reservaService.reservaCliente(request.getTurnoId(), dni);
            return ResponseEntity.ok(resultado);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ====================================================================================
    // 1.5 Crear Reserva de Pack (Actualizado: Usa el DNI del Token)
    // ====================================================================================
    @PreAuthorize("hasAuthority('ROL_CLIENTE')")
    @PostMapping("/pack")
    public ResponseEntity<?> reservarPack(
            @RequestBody ReservaPackRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            // Extraemos el DNI del cliente autenticado
            String dni = userDetails.getUsername(); 
            
            // Mandamos el DNI al servicio
            Map<String, Object> resultado = reservaService.reservaPackCliente(request.getTurnosIds(), dni);
            return ResponseEntity.ok(resultado);
            
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ====================================================================================
    // 2. Obtener Detalle de Reserva
    // ====================================================================================
    @GetMapping("/detalle/{id}")
    public ResponseEntity<?> obtenerDetalle(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
                
        try {
            String dni = userDetails.getUsername();
            ReservaDetalleDTO detalle = reservaService.obtenerDetalleReserva(id, dni);
            return ResponseEntity.ok(detalle);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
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
    
    // ====================================================================================
    // 3. Cancelar Reserva
    // ====================================================================================
    @PostMapping("/cancelar")
    public ResponseEntity<?> cancelarReserva(
            @RequestBody CancelacionRequestDTO request,
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            String identificador = userDetails.getUsername();
            GenericResponseDTO respuesta = reservaService.cancelarReserva(request, identificador);
            return ResponseEntity.ok(respuesta);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ====================================================================================
    // 4. Ingresar a Lista de Espera 
    // ====================================================================================
    @PostMapping("/ingresarListaEspera")
    public ResponseEntity<?> ingresarListaEspera(
            @RequestBody ReservaRequestDTO request, 
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            String identificador = userDetails.getUsername(); 
            GenericResponseDTO respuesta = reservaService.ingresarListaEspera(request.getTurnoId(), identificador);
            return ResponseEntity.ok(respuesta);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", e.getMessage()));
        }
    }

    // ====================================================================================
    // 5. Mis Reservas 
    // ====================================================================================
    @GetMapping("/mis-reservas")
    public ResponseEntity<?> obtenerMisReservas(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String dniUsuario = userDetails.getUsername();
            List<ReservaDetalleDTO> misReservas = reservaService.obtenerMisReservas(dniUsuario);
            return ResponseEntity.ok(misReservas);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
        }
    }
    //@PreAuthorize("hasAnyAuthority('ROL_SECRETARIO', 'ROL_ADMIN')")
    @PostMapping("/asistencia")
    public ResponseEntity<?> registrarAsistencia(@RequestBody QRRequest request) {
        
        try {
            String textoDelQR = request.getDatosQr();
            
            if (textoDelQR == null || textoDelQR.trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("mensaje", "El código QR no puede estar vacío"));
            }

            GenericResponseDTO respuesta;

            // 1. ¿Es un QR de Suscripción/Abono Mensual? (Formato: "SUB-45")
            if (textoDelQR.startsWith("SUB-")) {
                Long idSub = Long.parseLong(textoDelQR.substring(4).trim());
                
                // Llamamos al método puente que creamos en el Service
                respuesta = reservaService.registrarAsistenciaPorSuscripcion(idSub);
            } 
            
            // 2. ¿Es un QR de Reserva dinámica? (Formato: "38123456-152")
            else if (textoDelQR.contains("-")) {
                String[] partes = textoDelQR.split("-");
                
                // Validación rápida por si el QR está mal formado
                if (partes.length < 2) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("mensaje", "Formato de QR dinámico inválido"));
                }
                
                String dni = partes[0].trim();
                Long id = Long.parseLong(partes[1].trim());
                
                // Llamamos a tu método original
                respuesta = reservaService.registrarAsistencia(dni, id);
            } 
            
            // 3. Formato estático (Formato: Solo "DNI", ej: "38123456")
            else {
                String dni = textoDelQR.trim();
                
                // Llamamos a tu método original pasando null en el ID
                respuesta = reservaService.registrarAsistencia(dni, null);
            }

            // Si el registro fue exitoso o manejado por las validaciones del Service, 
            // enviamos el DTO de respuesta con el status OK (200) para el frontend.
            return ResponseEntity.ok(respuesta);

        } catch (NumberFormatException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", "El formato numérico del QR es inválido"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}


// ====================================================================================
// CLASES DTO INTERNAS
// ====================================================================================
class ReservaPackRequest {
    private List<Long> turnosIds;
    public List<Long> getTurnosIds() { return turnosIds; }
    public void setTurnosIds(List<Long> turnosIds) { this.turnosIds = turnosIds; }
}