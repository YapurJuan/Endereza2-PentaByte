package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.service.ActividadService;

import java.util.List;

@RestController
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
