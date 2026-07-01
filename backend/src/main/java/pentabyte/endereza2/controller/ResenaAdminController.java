package pentabyte.endereza2.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import pentabyte.endereza2.dto.DetalleValoracionDTO;
import pentabyte.endereza2.dto.ResumenTurnoDTO;
import pentabyte.endereza2.service.ResenaAdminService;

@RestController
@RequestMapping("api/admin/resenas") // Ajustá la ruta base según tu proyecto
@RequiredArgsConstructor
public class ResenaAdminController {

    private final ResenaAdminService resenaAdminService;

    // Protegemos el endpoint para que solo personal autorizado lo vea
    @PreAuthorize("hasAnyAuthority('ROL_ADMIN', 'ROL_SECRETARIO')") 
    @GetMapping("/resumen")
    public ResponseEntity<List<ResumenTurnoDTO>> obtenerResumenGeneral() {
        List<ResumenTurnoDTO> resumen = resenaAdminService.obtenerResumenGeneral();
        return ResponseEntity.ok(resumen);
    }

    @PreAuthorize("hasAnyAuthority('ROL_ADMIN', 'ROL_SECRETARIO')")
    @GetMapping("/turno/{id}")
    public ResponseEntity<DetalleValoracionDTO> obtenerDetalleTurno(@PathVariable Long id) {
        DetalleValoracionDTO detalle = resenaAdminService.obtenerDetallePorTurno(id);
        return ResponseEntity.ok(detalle);
    }
}