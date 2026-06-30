package pentabyte.endereza2.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pentabyte.endereza2.dto.ReembolsoDTO;
import pentabyte.endereza2.service.ReembolsoService;

@RestController
@RequestMapping("/api/reembolsos")
@CrossOrigin(origins = "http://localhost:4200")
public class ReembolsoController {
	private final ReembolsoService reembolsoService;
	
	@Autowired
	public ReembolsoController(ReembolsoService reembolsoService) {
		this.reembolsoService = reembolsoService;
	}
	
	@PreAuthorize("hasAuthority('ROL_ADMIN')")
    @GetMapping("/listarReembolsos")
    public ResponseEntity<?> listaReembolsos() {
        try {
            List<ReembolsoDTO> reembolsos = this.reembolsoService.obtenerReembolsosEnDinero();
            return ResponseEntity.ok(reembolsos);
        } catch (Exception e) {
            // Empaquetamos el error en un Map para que sea un solo argumento válido
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
	
	@PreAuthorize("hasAuthority('ROL_ADMIN')")
	@GetMapping("/listarReembolsosPorDni")
    public ResponseEntity<?> listarPorDni(@RequestParam String dni) {
		try {
			List<ReembolsoDTO> reembolsos = this.reembolsoService.obtenerReembolsosDineroPorDni(dni);
			return ResponseEntity.ok(reembolsos);
		} catch (Exception e) {
            // Empaquetamos el error en un Map para que sea un solo argumento válido
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
	}
	
	@PreAuthorize("hasAuthority('ROL_ADMIN')")
	@PatchMapping("/cambiarEstado/{id}")
	public ResponseEntity<?> cambiarEstadoPago(@PathVariable Long id) {
		try {
			ReembolsoDTO reembolso = this.reembolsoService.cambiarEstadoPago(id);
			return ResponseEntity.ok(reembolso);
		} catch (Exception e) {
            // Empaquetamos el error en un Map para que sea un solo argumento válido
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
	}
}
