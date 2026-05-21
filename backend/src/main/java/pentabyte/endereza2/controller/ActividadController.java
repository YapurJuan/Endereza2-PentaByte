package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Import PreAuthorize
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.dto.ActividadDetalle;
import pentabyte.endereza2.service.ActividadService;
import pentabyte.endereza2.dto.ActividadDTO;
import pentabyte.endereza2.repository.ActividadRepository;
import java.util.Optional;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/actividades")
@CrossOrigin(origins = "http://localhost:4200") // Permite que Angular se conecte sin problemas de CORS
public class ActividadController {

    private final ActividadService actividadService;
    private final ActividadRepository actividadRepository;

    @Autowired
    public ActividadController(ActividadService actividadService, ActividadRepository actividadRepository) {
        this.actividadService = actividadService;
        this.actividadRepository = actividadRepository;
    }

    // GET que pide Angular para llenar el selector
    @GetMapping("/lista-actividades")
    public List<ActividadDTO> getActividades() {
        return actividadService.listarTodas();
    }

    @GetMapping("/getDetallesActividad")
    public ResponseEntity<List<ActividadDetalle>> getDatosActividad(){
        // 1. Buscamos solo las actividades activas usando el nombre correcto del método
        List<Actividad> listActividades = actividadRepository.findByActivoTrue();
        
        // 2. Mapeamos la lista y la guardamos en la variable listaDetalles
        List<ActividadDetalle> listaDetalles = listActividades.stream().map(actividad -> {
            ActividadDetalle actividadDetalle = new ActividadDetalle();
            actividadDetalle.setNombre(actividad.getNombre());
            actividadDetalle.setDescripcion(actividad.getDescripcion());
            return actividadDetalle; 
        }).toList();

        // 3. Devolvemos el ResponseEntity con la lista adentro
        return ResponseEntity.ok(listaDetalles); 
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public ResponseEntity<Actividad> crear(@Valid @RequestBody Actividad actividad) {
        Actividad creada = actividadService.crearActividad(actividad);
        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public ResponseEntity<Actividad> actualizar(@PathVariable Long id, @Valid @RequestBody Actividad actividad) {
        Actividad actualizada = actividadService.actualizarActividad(id, actividad);
        return new ResponseEntity<>(actualizada, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        actividadService.eliminarActividad(id);
        return ResponseEntity.noContent().build();
    }
}