package pentabyte.endereza2.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.repository.PersonaRepository;

import java.util.List;

@RestController // Indica a Spring Boot que esta clase es un controlador
@RequestMapping("/api/personas") // URL de la puerta de entrada
public class PersonaController {

    @Autowired // "intercomunicador" que llama al repositorio
    private PersonaRepository personaRepository;

    // Metodo para leer (GET) - Ejemplo: pide la lista completa
    @GetMapping
    public List<Persona> obtenerTodas() {
        return personaRepository.findAll();
    }

    // Metodo para crear (POST)
    @PostMapping
    public Persona crearPersona(@RequestBody Persona persona) {
        // @RequestBody transforma el JSON en un objeto Persona
        return personaRepository.save(persona);
    }

}
