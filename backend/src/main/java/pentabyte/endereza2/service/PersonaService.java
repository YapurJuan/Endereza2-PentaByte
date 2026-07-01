package pentabyte.endereza2.service;

import java.util.HashSet;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ClienteDTO;
import pentabyte.endereza2.dto.PersonaDTO;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.entity.Rol;
import pentabyte.endereza2.exception.TurnoNoEncontradoException;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.RolRepository;

import java.security.SecureRandom;

@Service
public class PersonaService {

	private final PersonaRepository personaRepository;
	private final ClienteService clienteService;
	private final EmailService emailService;
	private PasswordEncoder passwordEncoder;

	@Autowired
	private ClienteRepository clienteRepository;

	@Autowired
	private RolRepository rolRepository;

	@Autowired
	public PersonaService(PersonaRepository personaRepository,@Lazy ClienteService clienteService,
			PasswordEncoder passwordEncoder, EmailService emailService) {
		this.personaRepository = personaRepository;
		this.clienteService = clienteService;
		this.passwordEncoder = passwordEncoder;
		this.emailService = emailService;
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

		if (persona.getFechaExpiracionToken() == null || persona.getFechaExpiracionToken().isBefore(java.time.LocalDateTime.now())) {
			// Opcional: Limpiamos los campos en la BD si ya vino vencido para que no quede basura
			persona.setTokenRecuperacion(null);
			persona.setFechaExpiracionToken(null);
			this.personaRepository.save(persona);

			throw new RuntimeException("El enlace de recuperación ha expirado. Por favor, solicite uno nuevo.");
		}

		this.clienteService.validarPassword(passwordNueva);
		String nuevaEncriptada = this.passwordEncoder.encode(passwordNueva);
		persona.setPassword(nuevaEncriptada);

		persona.setTokenRecuperacion(null);
		persona.setFechaExpiracionToken(null);

		return this.personaRepository.save(persona);
	}

	@Transactional
	public void generarTokenRecuperacion(String email) {
	    // 1. Buscamos que el email exista en el sistema de Endereza2
	    Persona persona = this.personaRepository.findByEmail(email)
	            .orElseThrow(() -> new RuntimeException("El correo electrónico ingresado no está registrado."));

	    // 2. Generamos un token único, aleatorio y seguro (Ej: "4f3b2a1c-8d7e-...")
	    String token = UUID.randomUUID().toString();

	    LocalDateTime tiempoLimite = LocalDateTime.now().plusMinutes(15);

	    // 3. Lo guardamos en la columna de la persona
	    persona.setTokenRecuperacion(token);
	    persona.setFechaExpiracionToken(tiempoLimite);
	    this.personaRepository.save(persona);

	    this.emailService.enviarLinkRecuperacion(persona, token);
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

	// SECRETARIOS:
	// 1. Buscar si la persona ya existe para el front
	public Optional<Persona> buscarPorDni(String dni) {
		return personaRepository.findByDni(dni);
	}

	// 2. Escenario A: La persona ya existe, solo le agregamos el rol de secretario
	@Transactional
	public Persona asignarRolSecretario(String dni, String telefonoOpcional) {
		Persona persona = personaRepository.findByDni(dni)
				.orElseThrow(() -> new RuntimeException("La persona no existe"));

		// Buscamos el rol de secretario en la BD
		Rol rolSecretario = rolRepository.findByNombre("ROL_SECRETARIO")
				.orElseThrow(() -> new RuntimeException("El rol ROL_SECRETARIO no está configurado en el sistema"));

		// Agregamos el rol sin pisar los anteriores (así conserva ROL_CLIENTE si ya lo tenía)
		if (!persona.getRoles().contains(rolSecretario)) {
			persona.getRoles().add(rolSecretario);
		}

		// Si mandaron un teléfono, se lo actualizamos
		if (telefonoOpcional != null && !telefonoOpcional.isBlank()) {
			persona.setTelefono(telefonoOpcional);
		}

		return personaRepository.save(persona);
	}

	//  Metodo para generar una contraseña de 10 caracteres
	private String generarPasswordAleatorio() {
		String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
		StringBuilder pwd = new StringBuilder();
		SecureRandom rnd = new SecureRandom();
		while (pwd.length() < 10) {
			int index = (int) (rnd.nextFloat() * caracteres.length());
			pwd.append(caracteres.charAt(index));
		}
		return pwd.toString();
	}

	// 3. Escenario B: No existe, se crea completo con el rol asignado
	@Transactional
	public Persona crearSecretarioNuevo(Persona nuevaPersona) {
		// 1. Validar si el email ya existe en el sistema
		if (personaRepository.findByEmail(nuevaPersona.getEmail()).isPresent()) {
			throw new RuntimeException("El email ya está registrado");
		}

		// Generamos la contraseña en texto plano (La guardamos en una variable para el correo)
		String passwordPlano = generarPasswordAleatorio();

		// 2. Hashear la contraseña antes de guardar
		String contraseniaHasheada = passwordEncoder.encode(passwordPlano);
		nuevaPersona.setPassword(contraseniaHasheada);

		// 3. Buscar y asignar los roles
		Rol rolSecretario = rolRepository.findByNombre("ROL_SECRETARIO")
				.orElseThrow(() -> new RuntimeException("El rol ROL_SECRETARIO no está configurado"));

		Rol rolCliente = rolRepository.findByNombre("ROL_CLIENTE")
				.orElseThrow(() -> new RuntimeException("El rol ROL_CLIENTE no está configurado"));

		// Inicializamos el conjunto de roles si viene vacío o null
		if (nuevaPersona.getRoles() == null) {
			nuevaPersona.setRoles(new HashSet<>());
		}

		// Le inyectamos AMBOS roles a la misma cuenta
		nuevaPersona.getRoles().add(rolSecretario);
		nuevaPersona.getRoles().add(rolCliente);

		// 4. Guardamos la persona en la base de datos
		Persona personaGuardada = personaRepository.save(nuevaPersona);

		Cliente nuevoClientePerfil = new Cliente();
		nuevoClientePerfil.setPersona(personaGuardada);
		// 4. Guardamos el perfil en la tabla 'clientes'
		clienteRepository.save(nuevoClientePerfil);

		emailService.enviarCredencialesSecretario(personaGuardada, passwordPlano);

		return personaGuardada;
	}

	// Dar de baja a un secretario (quitarle el rol)
	@Transactional
	public Persona quitarRolSecretario(String dni) {
		Persona persona = personaRepository.findByDni(dni)
				.orElseThrow(() -> new RuntimeException("La persona no existe en el sistema"));

		Rol rolSecretario = rolRepository.findByNombre("ROL_SECRETARIO")
				.orElseThrow(() -> new RuntimeException("El rol ROL_SECRETARIO no está configurado"));

		// Verificamos si realmente tiene el rol antes de intentar quitarlo
		if (persona.getRoles().contains(rolSecretario)) {
			persona.getRoles().remove(rolSecretario);
			// Borramos el teléfono de la base de datos
			persona.setTelefono(null);
		} else {
			throw new RuntimeException("El usuario ingresado no posee el rol de secretario.");
		}

		// Guardamos los cambios. La persona seguirá existiendo con su ROL_CLIENTE.
		return personaRepository.save(persona);
	}


	// ENCARGADOS:
	// 1. Escenario A: El DNI ya existía, solo le agregamos el ROL_ENCARGADO
	@Transactional
	public Persona asignarRolEncargado(String dni, String telefonoOpcional) {
		Persona persona = personaRepository.findByDni(dni)
				.orElseThrow(() -> new RuntimeException("La persona no existe en el sistema"));

		Rol rolEncargado = rolRepository.findByNombre("ROL_ENCARGADO")
				.orElseThrow(() -> new RuntimeException("El rol ROL_ENCARGADO no está configurado"));

		// Agregamos el rol de encargado a su lista sin pisar los que ya tiene
		if (!persona.getRoles().contains(rolEncargado)) {
			persona.getRoles().add(rolEncargado);
		}

		if (telefonoOpcional != null && !telefonoOpcional.isBlank()) {
			persona.setTelefono(telefonoOpcional);
		}

		return personaRepository.save(persona);
	}

	// 2. Escenario B: El DNI es nuevo, se registra completo pero SIN contraseña (null)
	@Transactional
	public Persona crearEncargadoNuevo(Persona nuevaPersona) {
		// Validamos el email solo si el administrador ingresó uno
		if (nuevaPersona.getEmail() != null && !nuevaPersona.getEmail().isBlank()) {
			if (personaRepository.findByEmail(nuevaPersona.getEmail()).isPresent()) {
				throw new RuntimeException("El email ya está registrado");
			}
		}

		// Regla de negocio: Al no necesitar cuenta de logueo, el password va NULL
		nuevaPersona.setPassword(null);

		Rol rolEncargado = rolRepository.findByNombre("ROL_ENCARGADO")
				.orElseThrow(() -> new RuntimeException("El rol ROL_ENCARGADO no está configurado"));

		if (nuevaPersona.getRoles() == null) {
			nuevaPersona.setRoles(new HashSet<>());
		}
		nuevaPersona.getRoles().add(rolEncargado);

		return personaRepository.save(nuevaPersona);
	}

	// 3. Dar de baja a un encargado (Quitar el rol de profesor y limpiar teléfono)
	@Transactional
	public Persona quitarRolEncargado(String dni) {
		Persona persona = personaRepository.findByDni(dni)
				.orElseThrow(() -> new RuntimeException("La persona no existe en el sistema"));

		Rol rolEncargado = rolRepository.findByNombre("ROL_ENCARGADO")
				.orElseThrow(() -> new RuntimeException("El rol ROL_ENCARGADO no está configurado"));

		if (persona.getRoles().contains(rolEncargado)) {
			persona.getRoles().remove(rolEncargado);
			persona.setTelefono(null); // Borramos el teléfono corporativo por privacidad
		} else {
			throw new RuntimeException("El usuario ingresado no posee el rol de encargado.");
		}

		return personaRepository.save(persona);
	}
}
