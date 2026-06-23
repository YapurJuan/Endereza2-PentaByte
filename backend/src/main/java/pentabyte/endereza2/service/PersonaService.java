package pentabyte.endereza2.service;

import java.util.HashSet;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Rol;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.RolRepository;

@Service
public class PersonaService {

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private RolRepository rolRepository; // Para buscar el ROL_SECRETARIO

    @Autowired
    private PasswordEncoder passwordEncoder;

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

    // 3. Escenario B: No existe, se crea completo con el rol asignado
    @Transactional
    public Persona crearSecretarioNuevo(Persona nuevaPersona) {
        // 1. Validar si el email ya existe en el sistema
        if (personaRepository.findByEmail(nuevaPersona.getEmail()).isPresent()) {
            throw new RuntimeException("El email ya está registrado");
        }

        // 2. Hashear la contraseña antes de guardar
        String contraseniaHasheada = passwordEncoder.encode(nuevaPersona.getPassword());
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

        return personaRepository.save(nuevaPersona);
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
}
