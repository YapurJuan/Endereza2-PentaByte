package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.service.ActividadService;

import java.util.List;

@RestController
@RequestMapping("/api/actividades")
@CrossOrigin(origins = "http://localhost:4200")// permite que angular se conecte
public class ActividadController {
	@Autowired
    private ActividadService actividadService;

    @GetMapping
    public List<Actividad> getActividades() {
        return actividadService.listarTodas();
    }
}
