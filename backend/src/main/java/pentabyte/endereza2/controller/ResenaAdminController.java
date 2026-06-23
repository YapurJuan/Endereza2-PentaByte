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
import pentabyte.endereza2.dto.ResumenActividadDTO;
import pentabyte.endereza2.service.ResenaAdminService;

@RestController
@RequestMapping("/admin/resenas") // Ajustá la ruta base según tu proyecto
@RequiredArgsConstructor
public class ResenaAdminController {

    private final ResenaAdminService resenaAdminService;

    // Protegemos el endpoint para que solo personal autorizado lo vea
    @PreAuthorize("hasAnyRole('ADMIN', 'SECRETARIO')") 
    @GetMapping("/resumen")
    public ResponseEntity<List<ResumenActividadDTO>> obtenerResumenGeneral() {
        List<ResumenActividadDTO> resumen = resenaAdminService.obtenerResumenGeneral();
        return ResponseEntity.ok(resumen);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SECRETARIO')")
    @GetMapping("/actividad/{id}")
    public ResponseEntity<DetalleValoracionDTO> obtenerDetalleActividad(@PathVariable Long id) {
        DetalleValoracionDTO detalle = resenaAdminService.obtenerDetallePorActividad(id);
        return ResponseEntity.ok(detalle);
    }
}