package pentabyte.endereza2.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.service.TurnoService;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.dto.TurnoDTO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/turnos") // La ruta base para tus endpoints
@CrossOrigin(origins = "http://localhost:4200")
public class TurnoController {
	private final TurnoService turnoService;
	private final TurnoRepository turnoRepository;
	
	// Inyección por constructor
    @Autowired
    public TurnoController(TurnoService turnoService, TurnoRepository turnoRepository) {
        this.turnoService = turnoService;
        this.turnoRepository = turnoRepository;
    }
    
    @PostMapping
    public ResponseEntity<TurnoDTO> crear(@Valid @RequestBody TurnoDTO turno){
    	TurnoDTO creado = turnoService.crearTurno(turno);
    	return new ResponseEntity<>(creado, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TurnoDTO> modificar(@PathVariable Long id, @Valid @RequestBody TurnoDTO turno){
    	Turno modificado = turnoService.modificar(id, turno);
    	return ResponseEntity.ok(TurnoDTO.fromEntity(modificado));
    }

    @PutMapping("/recurrentes/{id}")
    public ResponseEntity<Map<String, String>> modificarRecurrentes(@PathVariable Long id, @Valid @RequestBody TurnoDTO turno){
        turnoService.modificarRecurrentes(id, turno);
        return ResponseEntity.ok(Map.of("mensaje", "Todas las ocurrencias recurrentes han sido modificadas."));
    }
    
    @DeleteMapping("/recurrentes/{id}")
    public ResponseEntity<Map<String, String>> eliminarRecurrentes(@PathVariable Long id){
        turnoService.eliminarRecurrente(id);
        return ResponseEntity.ok(Map.of("mensaje", "Todas las ocurrencias recurrentes han sido eliminadas."));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> eliminarOcurrencia(@PathVariable Long id) {
        turnoService.eliminarOcurrencia(id);
        return ResponseEntity.ok(Map.of("mensaje", "Turno eliminado con éxito."));
    }
    
    // Cambiamos a @RequestParam para que coincida con ReservaService y sea más estándar para filtros
    @GetMapping("/disponibles")
    public ResponseEntity<List<TurnoDTO>> obtenerTurnosDisponibles(@RequestParam Long actividadId) {
        // 1. Capturamos el momento exacto en el servidor
        LocalDateTime ahora = LocalDateTime.now();
        
        // 2. Buscamos los turnos posteriores a mi fecha actual 

        List<TurnoDTO> turnos = turnoRepository.findByActividadIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(actividadId, ahora)
        						.stream().map(t -> TurnoDTO.fromEntity(t)).toList();

        
        return ResponseEntity.ok(turnos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TurnoDTO> obtenerTurnoPorId(@PathVariable Long id){
    	return ResponseEntity.ok(turnoService.findTurnoById(id));
    }
}
