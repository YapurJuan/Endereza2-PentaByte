package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Sala;
import pentabyte.endereza2.repository.SalaRepository;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/salas") // URL de la puerta de entrada
public class SalaController {

    @Autowired
    private SalaRepository salaRepository;

    @GetMapping
    public List<Sala> obtenerTodas() {
        return salaRepository.findAll();
    }

}