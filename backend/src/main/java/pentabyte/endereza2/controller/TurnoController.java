package pentabyte.endereza2.controller;

//import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.services.TurnoService;

@RestController
@RequestMapping("/api/turnos") // La ruta base para tus endpoints
public class TurnoController {
	private final TurnoService turnoService;
	
	// Inyección por constructor
    @Autowired
    public TurnoController(TurnoService turnoService) {
        this.turnoService = turnoService;
    }
    
    @PostMapping
    public ResponseEntity<Turno> crear(@RequestBody Turno turno){
    	Turno creado = turnoService.crearTurno(turno);
    	return new ResponseEntity<>(creado, HttpStatus.CREATED);
    }
}
