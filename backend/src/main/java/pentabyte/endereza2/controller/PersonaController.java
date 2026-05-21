package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.dto.PersonaDTO;

import java.util.List;
import java.util.stream.Collectors;
@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/api/personas") // URL de la puerta de entrada
public class PersonaController {

    @Autowired // "intercomunicador" que llama al repositorio
    private PersonaRepository personaRepository;

    // Metodo para leer (GET) - Ejemplo: pide la lista completa
    @GetMapping
    public List<PersonaDTO> obtenerTodas() {
        return personaRepository.findAll().stream()
                .map(PersonaDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/encargados")
    public List<PersonaDTO> listarEncargados(){
        return personaRepository.findByRoles_Nombre("ROL_ENCARGADO").stream()
                .map(PersonaDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // Metodo para crear (POST)
    @PostMapping
    public Persona crearPersona(@RequestBody Persona persona) {
        // @RequestBody transforma el JSON en un objeto Persona
        return personaRepository.save(persona);
    }

}
