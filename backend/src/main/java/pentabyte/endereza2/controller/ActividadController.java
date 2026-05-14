package pentabyte.endereza2.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.service.ActividadService;

@RestController
@RequestMapping("/api/actividades") // La ruta base para tus endpoints
@CrossOrigin(origins = "http://localhost:4200")
public class ActividadController {

    private final ActividadService actividadService;

    // Inyección por constructor
    @Autowired
    public ActividadController(ActividadService actividadService) {
        this.actividadService = actividadService;
    }

    @PostMapping
    public ResponseEntity<Actividad> crear(@Valid @RequestBody Actividad actividad) {
        // Nota: Corrige el nombre a 'crearActividad' (sin la 'r' extra)
        Actividad creada = actividadService.crearActividad(actividad);
        return new ResponseEntity<>(creada, HttpStatus.CREATED);
    }
}