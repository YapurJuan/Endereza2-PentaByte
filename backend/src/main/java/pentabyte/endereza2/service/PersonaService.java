package pentabyte.endereza2.service;

import java.util.Optional;

import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ClienteDTO;
import pentabyte.endereza2.dto.PersonaDTO;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.exception.TurnoNoEncontradoException;
import pentabyte.endereza2.repository.PersonaRepository;

@Service
public class PersonaService {
	
	private final PersonaRepository personaRepository;
	private final ClienteService clienteService;
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	public PersonaService(PersonaRepository personaRepository,@Lazy ClienteService clienteService, PasswordEncoder passwordEncoder) {
		this.personaRepository = personaRepository;
		this.clienteService = clienteService;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public Persona modificarPersona(Long id, PersonaDTO persona) {
		Persona personaExistente = this.personaRepository.findById(id)
    			.orElseThrow(() -> new RuntimeException("Persona no encontrada con id: " + id));
		
		// valido que el dni sea el mismo
    	if((persona.getDni() != null) && !persona.getDni().equals(personaExistente.getDni())) {
    		throw new RuntimeException("No puede modificarse el dni");
    	}
    	
    	if (persona.getEmail() != null && !persona.getEmail().trim().isEmpty()) {
	    	// valido que el email no exista
	    	Optional<Persona> busquedaEmail = this.personaRepository.findByEmail(persona.getEmail());
	    	if(busquedaEmail.isPresent() && !busquedaEmail.get().getId().equals(personaExistente.getId())) {
	    		throw new RuntimeException("El email ingresado ya se encuentra registrado");
	    	}
	    	personaExistente.setEmail(persona.getEmail());
    	}
    	
    	personaExistente.setNombre(persona.getNombre());
    	personaExistente.setApellido(persona.getApellido());
    	personaExistente.setTelefono(persona.getTelefono());
    	
    	return this.personaRepository.save(personaExistente);
	}
	
	@Transactional
	public Persona modificarContrasenia(String dni, String contraseniaActual, String contraseniaNueva) {
		Persona persona = this.personaRepository.findByDni(dni)
				.orElseThrow(() -> new RuntimeException("Persona no encontrada dni: " + dni));
		
		if(!this.passwordEncoder.matches(contraseniaActual, persona.getPassword())) {
			throw new RuntimeException("La contraseña actual ingresada es incorrecta");
		}
		this.clienteService.validarPassword(contraseniaNueva);
		String nuevaEncriptada = this.passwordEncoder.encode(contraseniaNueva);
		persona.setPassword(nuevaEncriptada);
		return this.personaRepository.save(persona);
	}
	
	@Transactional 
	public Persona recuperarPassword(String token, String passwordNueva) {
		Persona persona = this.personaRepository.findByTokenRecuperacion(token)
				.orElseThrow(() -> new RuntimeException("El enlace de recuperación es inválido o ya ha expirado."));
		
		this.clienteService.validarPassword(passwordNueva);
		String nuevaEncriptada = this.passwordEncoder.encode(passwordNueva);
		persona.setPassword(nuevaEncriptada);
		persona.setTokenRecuperacion(null);
		return this.personaRepository.save(persona);
	}
	
	public PersonaDTO findPersonaById(Long id) {
    	// 1. Buscamos el turno activo. Si no existe, disparamos la excepción personalizada del grupo
        Persona encontrado = this.personaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada ID: " + id));
        return PersonaDTO.fromEntity(encontrado);
    }
	
	public PersonaDTO findPersonaByDni(String dni) {
    	// 1. Buscamos el turno activo. Si no existe, disparamos la excepción personalizada del grupo
        Persona encontrado = this.personaRepository.findByDni(dni)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada ID: " + dni));
        return PersonaDTO.fromEntity(encontrado);
    }
}
