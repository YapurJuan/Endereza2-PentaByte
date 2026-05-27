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
import pentabyte.endereza2.repository.ReservaRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/turnos")
public class TurnoController {
    
    private final TurnoService turnoService;
    private final TurnoRepository turnoRepository;
    
    @Autowired
    private ReservaRepository reservaRepository;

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
      
    @GetMapping("/disponibles")
    public ResponseEntity<List<TurnoDTO>> obtenerTurnosDisponibles(@RequestParam Long actividadId) {
        LocalDateTime ahora = LocalDateTime.now();
        
        List<TurnoDTO> turnos = turnoRepository.findByActividadIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(actividadId, ahora)
                .stream()
                .map(t -> {
                    
                    long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrueAndPendienteFalse(t.getId());
                    
                    TurnoDTO dto = TurnoDTO.fromEntity(t);
                    int disponibles = t.getCupo() - (int) cuposUsados;
                    dto.setCuposDisponibles(disponibles < 0 ? 0 : disponibles); 
                    return dto;
                })
                .toList();
        
        return ResponseEntity.ok(turnos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TurnoDTO> obtenerTurnoPorId(@PathVariable Long id){
        return ResponseEntity.ok(turnoService.findTurnoById(id));
    }

    @GetMapping("/listaDeTurnosParaPack/{idActividad}")
    public ResponseEntity<List<TurnoDTO>> listaTurnosPack(@PathVariable long idActividad){
        return ResponseEntity.ok(List.of());
    }

    
    @GetMapping("/actividad/{actividadId}/base")
    public ResponseEntity<List<TurnoDTO>> obtenerTurnosBasePorActividad(@PathVariable Long actividadId) {
        // 1. Generamos la fecha actual en el momento exacto de la petición
        LocalDateTime hoy = LocalDateTime.now();
        
        // 2. Llamamos al método del repositorio que armamos con la @Query
        List<Turno> turnosBase = turnoRepository.findTurnosBasePorActividadAgrupados(actividadId, hoy);
        
        // 3. Convertimos la lista de Entidades a DTOs usando el método que ya tenés creado
        List<TurnoDTO> dtos = turnosBase.stream()
                                        .map(TurnoDTO::fromEntity)
                                        .toList();
        
        // 4. Retornamos la lista limpia con un estado 200 OK
        return ResponseEntity.ok(dtos);
    }
}
