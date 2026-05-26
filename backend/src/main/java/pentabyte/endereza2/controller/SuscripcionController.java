package pentabyte.endereza2.controller;

import java.util.Map;
import java.util.List;
import pentabyte.endereza2.dto.SubsDetalles;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pentabyte.endereza2.dto.ConfirmarSuscripcionDTO;
import pentabyte.endereza2.dto.SuscripcionDraftDTO;
import pentabyte.endereza2.service.SuscripcionService;

@RestController
@RequestMapping("/api/suscripciones")
@CrossOrigin(origins = "http://localhost:4200")
public class SuscripcionController {
	private final SuscripcionService suscripcionService;

    public SuscripcionController(SuscripcionService suscripcionService) {
        this.suscripcionService = suscripcionService;
    }

    // PASO 1: Simular el mes en base a un turno elegido (GET)
    @GetMapping("/simular/{turnoBaseId}")
    public ResponseEntity<SuscripcionDraftDTO> simularSuscripcion(@PathVariable Long turnoBaseId) {
        SuscripcionDraftDTO draft = suscripcionService.simularSuscripcionMensual(turnoBaseId);
        return ResponseEntity.ok(draft);
    }

    // PASO 2: Confirmar las decisiones finales del usuario (POST)
    @PostMapping("/confirmar")
    public ResponseEntity<?> confirmarSuscripcion(@RequestBody ConfirmarSuscripcionDTO orden) {
        try {
        	Map<String, Object> resultado = suscripcionService.confirmarSuscripcionMensual(orden);
            return ResponseEntity.ok(resultado); // Angular recibe { "mensaje": "...", "suscripcionId": 5 }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/subsDelCliente/{dni}")
    public ResponseEntity<?> subsDelCliente(@PathVariable String dni){
            List<SubsDetalles> lista = suscripcionService.armarListaSubs(dni);
            return ResponseEntity.ok(lista);

    }
}
