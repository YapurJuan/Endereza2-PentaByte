package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.dto.PersonaDTO;
import pentabyte.endereza2.service.PersonaService;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/personas") // URL de la puerta de entrada
@CrossOrigin(origins = "http://localhost:4200") // ¡Evitamos el error de CORS con Angular!
public class PersonaController {

    @Autowired // "intercomunicador" que llama al repositorio
    private PersonaRepository personaRepository;

    @Autowired
    private PersonaService personaService;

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


    // --- ENDPOINTS PARA EL SECRETARIO ---

    @GetMapping("/secretarios")
    public List<PersonaDTO> listarSecretarios(){
        return personaRepository.findByRoles_Nombre("ROL_SECRETARIO").stream()
                .map(PersonaDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // Verificar si el DNI existe
    @GetMapping("/verificar-dni/{dni}")
    public ResponseEntity<?> verificarDni(@PathVariable String dni) {
        return personaService.buscarPorDni(dni)
                .map(persona -> ResponseEntity.ok(PersonaDTO.fromEntity(persona))) // Mapeamos a DTO por seguridad
                .orElse(ResponseEntity.notFound().build()); // Si no existe devuelve 404
    }

    // Caso A: Asignar rol a cuenta existente
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @PutMapping("/asignar-secretario/{dni}")
    public ResponseEntity<?> asignarSecretarioExistente(@PathVariable String dni, @RequestBody Map<String, String> datos) {
        String telefono = datos.get("telefono");
        Persona personaActualizada = personaService.asignarRolSecretario(dni, telefono);
        return ResponseEntity.ok(PersonaDTO.fromEntity(personaActualizada));
    }

    // Caso B: Registrar datos completos de uno nuevo
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @PostMapping("/crear-secretario")
    public ResponseEntity<?> crearSecretarioCompleto(@RequestBody Persona persona) {
        try {
            Persona nuevoSecretario = personaService.crearSecretarioNuevo(persona);
            return ResponseEntity.status(HttpStatus.CREATED).body(PersonaDTO.fromEntity(nuevoSecretario));
        } catch (RuntimeException e) {
            // Si salta el error del email, le devolvemos un 400 (Bad Request) con el mensaje
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    // Dar de baja a un secretario
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @PutMapping("/quitar-secretario/{dni}")
    public ResponseEntity<?> darDeBajaSecretario(@PathVariable String dni) {
        try {
            personaService.quitarRolSecretario(dni);
            // Devolvemos un 200 OK con un mensaje de éxito
            return ResponseEntity.ok(Collections.singletonMap("mensaje", "Se ha quitado el rol de secretario exitosamente. El usuario ahora es solo cliente."));
        } catch (RuntimeException e) {
            // Si algo falla (no existe el DNI o no era secretario), devolvemos un 400 Bad Request
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        }
    }
}
