package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
<<<<<<< HEAD
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.service.ActividadService;
=======
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.repository.ActividadRepository;
>>>>>>> fe4a4f7 (Agrego controladores de backend y comentarios en frontend)

import java.util.List;

@RestController
<<<<<<< HEAD
@RequestMapping("/api/actividades")
@CrossOrigin(origins = "http://localhost:4200") // permite que angular se conecte
public class ActividadController {
	private final ActividadService actividadService;

	@Autowired
	public ActividadController(ActividadService actividadService) {
		this.actividadService = actividadService;
	}

	@GetMapping
	public List<Actividad> getActividades() {
		return actividadService.listarTodas();
	}

	@PostMapping
	public ResponseEntity<Actividad> crear(@Valid @RequestBody Actividad actividad) {
		Actividad creada = actividadService.crearActividad(actividad);
		return new ResponseEntity<>(creada, HttpStatus.CREATED);
	}
}
=======
@RequestMapping("/api/actividades") // Su propia ruta base
@CrossOrigin(origins = "http://localhost:4200") // Para que Angular pueda llamarlo sin problemas de CORS
public class ActividadController {

    @Autowired
    private ActividadRepository actividadRepository;

    // El GET que pide Angular para llenar el primer selector
    @GetMapping
    public ResponseEntity<List<Actividad>> obtenerTodasLasActividades() {
        List<Actividad> actividades = actividadRepository.findAll();
        return ResponseEntity.ok(actividades);
    }
}
>>>>>>> fe4a4f7 (Agrego controladores de backend y comentarios en frontend)
