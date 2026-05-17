package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Import PreAuthorize
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.service.ActividadService;

import java.util.List;

@RestController
@RequestMapping("/api/actividades")
@CrossOrigin(origins = "http://localhost:4200") // Permite que Angular se conecte sin problemas de CORS
public class ActividadController {

    private final ActividadService actividadService;

    @Autowired
    public ActividadController(ActividadService actividadService) {
        this.actividadService = actividadService;
    }

    // GET que pide Angular para llenar el selector
    @GetMapping
    public List<Actividad> getActividades() {
        return actividadService.listarTodas();
    }

    @PreAuthorize("hasRole('ROL_ADMINISTRADOR')")
    @PostMapping
    public ResponseEntity<Actividad> crear(@Valid @RequestBody Actividad actividad) {
        Actividad creada = actividadService.crearActividad(actividad);
        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ROL_ADMINISTRADOR')") // Add this annotation
    @PutMapping("/{id}")
    public ResponseEntity<Actividad> actualizar(@PathVariable Long id, @Valid @RequestBody Actividad actividad) {
        Actividad actualizada = actividadService.actualizarActividad(id, actividad);
        return new ResponseEntity<>(actualizada, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ROL_ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        actividadService.eliminarActividad(id);
        return ResponseEntity.noContent().build();
    }
}