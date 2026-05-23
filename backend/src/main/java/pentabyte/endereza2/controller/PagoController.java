package pentabyte.endereza2.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.service.MercadoPagoService;
import pentabyte.endereza2.service.PagoService;

import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.service.MercadoPagoService;
import pentabyte.endereza2.dto.PagoResponseDTO;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/pagos") // Lo ideal es que PagoController responda a /pagos
public class PagoController {
    
    private final ReservaRepository reservaRepository;
    private final MercadoPagoService mercadoPagoService;
    private final PagoService pagoService;

    public PagoController(ReservaRepository reservaRepository, MercadoPagoService mercadoPagoService, PagoService pagoService) {
        this.reservaRepository = reservaRepository;
        this.mercadoPagoService = mercadoPagoService;
        this.pagoService = pagoService;
    }

    @PreAuthorize("hasAnyAuthority('ROL_SECRETARIO', 'ROL_ADMIN')")
    @PostMapping("/reserva/{idReserva}") // 👈 Agregamos el método HTTP
    public ResponseEntity<Map<String,String>> registrarPagoReserva(@PathVariable Long idReserva) {
        try {
            this.pagoService.registrarPago(idReserva);
            Map<String,String> respuesta = new HashMap<>(); // 👈 Agregamos el diamante <>
            respuesta.put("mensaje", "reserva registrada como pagada");
            respuesta.put("estado", "ok");
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
        } catch (Exception e) {
            Map<String,String> error = new HashMap<>();
            error.put("error", e.getMessage());
            // 👈 Retornamos un 400 con el mensaje de error para que Angular lo muestre
            return ResponseEntity.badRequest().body(error); 
        }
    }
}


