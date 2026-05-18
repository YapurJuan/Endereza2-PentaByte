package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.repository.TurnoRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/turnos") // <-- Su propia ruta base
@CrossOrigin(origins = "http://localhost:4200")
public class TurnoController {

    @Autowired
    private TurnoRepository turnoRepository;

   //Busco los turnos por actividad posteriores a mi fecha actual
    @GetMapping("/disponibles")
    public ResponseEntity<List<Turno>> obtenerTurnosDisponibles(@RequestParam Long actividadId) {
        // 1. Capturamos el momento exacto en el servidor
        LocalDateTime ahora = LocalDateTime.now();
        
        // 2. Buscamos los turnos posteriores a mi fecha actual 
        List<Turno> turnos = turnoRepository.findByActividadIdAndFechaHoraAfterOrderByFechaHoraAsc(actividadId, ahora);
        
        return ResponseEntity.ok(turnos);
    }
}