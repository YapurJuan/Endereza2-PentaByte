package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.service.PersonaService;
import pentabyte.endereza2.dto.ClienteDTO;
import pentabyte.endereza2.dto.PersonaDTO;
import pentabyte.endereza2.dto.RecuperarPasswordDTO;
import pentabyte.endereza2.dto.SolicitudRecuperacionDTO;
import pentabyte.endereza2.dto.PasswordRequestDTO;

import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/personas") // URL de la puerta de entrada
@CrossOrigin(origins = "http://localhost:4200") // ¡Evitamos el error de CORS con Angular!
public class PersonaController {

     // "intercomunicador" que llama al repositorio
    private PersonaRepository personaRepository;
    private PersonaService personaService;

    @Autowired
    public PersonaController(PersonaRepository personaRepository, PersonaService personaService) {
    	this.personaRepository = personaRepository;
    	this.personaService = personaService;
    }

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

    @PutMapping("/modificarDatos/{id}")
    public ResponseEntity<?> modificarPersona(@PathVariable Long id,@RequestBody PersonaDTO persona){
    	try {
    		Persona actualizada = this.personaService.modificarPersona(id, persona);
    		return new ResponseEntity<>(PersonaDTO.fromEntity(actualizada), HttpStatus.OK);
    	} catch (Exception e) {
    		return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
    	}
    }

    @PutMapping("/modificarPassword/{dni}")
    public ResponseEntity<?> modificarPassword(@PathVariable String dni, @RequestBody PasswordRequestDTO passwordDto){
    	try {
            Persona actualizada = this.personaService.modificarContrasenia(
                    dni,
                    passwordDto.getPasswordActual(),
                    passwordDto.getPasswordNueva()
            );
            return new ResponseEntity<>(PersonaDTO.fromEntity(actualizada), HttpStatus.OK);
        } catch (Exception e) {
            // ✨ CLAVE: Devolvemos un estado BAD_REQUEST (400) con el mensaje exacto de la excepción
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/recuperarPassword")
    public ResponseEntity<?> recuperarPassword(@RequestBody RecuperarPasswordDTO request){
    	try {
            Persona actualizada = this.personaService.recuperarPassword(
                    request.getToken(),
                    request.getPasswordNueva()
            );
            return new ResponseEntity<>(PersonaDTO.fromEntity(actualizada), HttpStatus.OK);
        } catch (Exception e) {
            // ✨ CLAVE: Devolvemos un estado BAD_REQUEST (400) con el mensaje exacto de la excepción
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/solicitarRecuperacion")
    public ResponseEntity<?> solicitarRecuperacion(@RequestBody SolicitudRecuperacionDTO request) {
        try {
            this.personaService.generarTokenRecuperacion(request.getEmail());
            // Por seguridad, devolvemos un mensaje genérico de éxito
            return ResponseEntity.ok(Map.of("mensaje", "Se ha enviado el enlace de recuperación al email ingresado."));
        } catch (Exception e) {
            // Excepción si el mail no existe o hay problemas de BD
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonaDTO> obtenerPorId(@PathVariable Long id){
    	return ResponseEntity.ok(this.personaService.findPersonaById(id));
    }

    @GetMapping("/por-dni/{dni}")
    public ResponseEntity<PersonaDTO> obtenerPorId(@PathVariable String dni){
    	return ResponseEntity.ok(this.personaService.findPersonaByDni(dni));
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


    // --- ENDPOINTS PARA EL ENCARGADO ---
    // Caso A: Asignar rol de encargado a cuenta existente
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @PutMapping("/asignar-encargado/{dni}")
    public ResponseEntity<?> asignarEncargadoExistente(@PathVariable String dni, @RequestBody Map<String, String> datos) {
        Persona personaActualizada = personaService.asignarRolEncargado(dni, datos.get("telefono"));
        return ResponseEntity.ok(PersonaDTO.fromEntity(personaActualizada));
    }

    // Caso B: Registrar datos completos de un encargado nuevo (Sin password)
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @PostMapping("/crear-encargado")
    public ResponseEntity<?> crearEncargadoCompleto(@RequestBody Persona persona) {
        try {
            Persona nuevoEncargado = personaService.crearEncargadoNuevo(persona);
            return ResponseEntity.status(HttpStatus.CREATED).body(PersonaDTO.fromEntity(nuevoEncargado));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    // Dar de baja a un encargado
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    @PutMapping("/quitar-encargado/{dni}")
    public ResponseEntity<?> darDeBajaEncargado(@PathVariable String dni) {
        try {
            personaService.quitarRolEncargado(dni);
            return ResponseEntity.ok(Collections.singletonMap("mensaje", "Se ha quitado el rol de encargado exitosamente."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        }
    }
}
