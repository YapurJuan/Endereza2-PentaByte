package pentabyte.endereza2.service;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ClienteDTO;
import pentabyte.endereza2.dto.PersonaDTO;
import pentabyte.endereza2.dto.TurnoDTO;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Rol;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.exception.ActividadNoEncontradaException;
import pentabyte.endereza2.exception.TurnoNoEncontradoException;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.PenalizacionRepository;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.RolRepository;
import pentabyte.endereza2.repository.ReservaRepository;

@Service
public class ClienteService {
	private final ClienteRepository clienteRepository;
    private final PenalizacionRepository penalizacionRepository;
    private final PersonaService personaService;
    


    @Autowired
    private PersonaRepository personaRepository;
    @Autowired
    private RolRepository rolRepository;
    // 1. Inyectamos la herramienta de encriptación de Spring Security
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private ReservaRepository reservaRepository;
    
    
    public ClienteService(ClienteRepository clienteRepository, PenalizacionRepository penalizacionRepository,
    						PersonaService personaService) {
        this.clienteRepository = clienteRepository;
        this.penalizacionRepository = penalizacionRepository;
        this.personaService = personaService;
    }
    
    public boolean tienePenalizacionesActivas(Long idPersona) {
        // Buscamos si esta Persona tiene un perfil de Cliente creado
        Optional<Cliente> clienteOpt = clienteRepository.findByPersona_Id(idPersona);

        // Si, por ejemplo, es un Secretario que nunca reservó, no tiene perfil de Cliente
        if (clienteOpt.isEmpty()) {
            return false; 
        }

        Cliente perfilCliente = clienteOpt.get();

        // Buscamos las penalizaciones usando el IdCliente real
        return penalizacionRepository.existsByClienteAndActivo(perfilCliente, true);
    }


    @Transactional
public void registrarCliente(Cliente cliente) throws Exception {
    Persona personaRecibida = cliente.getPersona();
    Persona personaAGuardar;

    // 1. Buscamos si la persona ya existe en la BD por su DNI
    Optional<Persona> existenteOpt = personaRepository.findByDni(personaRecibida.getDni());

    if (existenteOpt.isPresent()) {
        personaAGuardar = existenteOpt.get(); // Reutilizamos la que ya está en MariaDB
        
        // Buscamos si ya hay un registro de Cliente asociado a esta Persona
        Cliente clienteExistente = clienteRepository.findByPersona(personaAGuardar);
        
        // Validamos si lo encontró (es decir, si no es nulo)
        if (clienteExistente != null) {
    
        // Si el cliente NO está activo, significa que se dio de baja antes, entonces reactivo su cuenta
        if (!clienteExistente.isActivo()) {
                
                // 1. Volvemos a activar las banderas de estado
                clienteExistente.setActivo(true);
                // personaAGuardar.setActivo(true); // Descomentá esta línea si también le agregaste 'activo' a Persona
                
                // 2. Actualizamos los datos personales por si cambiaron al volver a registrarse
                personaAGuardar.setNombre(personaRecibida.getNombre());
                personaAGuardar.setApellido(personaRecibida.getApellido());
                personaAGuardar.setEmail(personaRecibida.getEmail());
                personaAGuardar.setTelefono(personaRecibida.getTelefono());
                
                // 3. Actualizamos los datos propios del Cliente (ej: Obra Social)
                clienteExistente.setObraSocial(cliente.getObraSocial());
                
                // 4. Validamos y encriptamos la nueva contraseña que ingresó
                String nuevaPassword = personaRecibida.getPassword();
                if (nuevaPassword != null && !nuevaPassword.trim().isEmpty()) {
                    validarPassword(nuevaPassword);
                    String passwordEncriptada = passwordEncoder.encode(nuevaPassword);
                    personaAGuardar.setPassword(passwordEncriptada);
                }
                
                // 5. Guardamos los cambios en los mismos registros que ya existían
                personaRepository.save(personaAGuardar);
                clienteRepository.save(clienteExistente);
                
                return;
            }
        }

        // Si llegó acá, significa que la persona existe pero no era un cliente inactivo.
        // Mantenemos tu lógica original:
        
        // Si ya existe y ya tiene contraseña, significa que ya es un usuario activo (ej: un secretario o un cliente activo)
        if (personaAGuardar.getPassword() != null && !personaAGuardar.getPassword().trim().isEmpty()) {
            throw new Exception("Ya existe un usuario activo con este DNI.");
        }
        
        // Si existe pero NO tiene contraseña, la "ascendemos" a usuario (flujo viejo)
        String nuevaPassword = personaRecibida.getPassword();
        if (nuevaPassword != null && !nuevaPassword.trim().isEmpty()) {
            validarPassword(nuevaPassword);
            
            String passwordEncriptada = passwordEncoder.encode(nuevaPassword);
            personaAGuardar.setPassword(passwordEncriptada);                
            this.asignarRolCliente(personaAGuardar);
        }
        
    } else {
        // 2. Si no existe en absoluto, es una persona 100% nueva (Registro tradicional)
        if (personaRepository.findByEmail(personaRecibida.getEmail()).isPresent()) {
            throw new Exception("El email ya está registrado por otra persona");
        }
        if (personaRecibida.getPassword() != null && !personaRecibida.getPassword().trim().isEmpty()) {
            validarPassword(personaRecibida.getPassword());
            
            String passwordEncriptada = passwordEncoder.encode(personaRecibida.getPassword());
            personaRecibida.setPassword(passwordEncriptada);
            this.asignarRolCliente(personaRecibida);
        }
        personaAGuardar = personaRecibida;
    }

    // 3. Guardamos la persona nueva o ascendida
    personaRepository.save(personaAGuardar);
    
    // Finalmente vinculamos y guardamos el cliente nuevo
    cliente.setPersona(personaAGuardar);
    cliente.setActivo(true);
    clienteRepository.save(cliente);
}
    
    @Transactional
    public Cliente modificarCliente(Long id, ClienteDTO cliente) {
    	PersonaDTO persona = cliente.getPersona();
    	
    	// valido que existan el cliente y la persona que tine asociada
    	Cliente existente = this.clienteRepository.findById(id)
    			.orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    	Persona personaExistente = this.personaRepository.findById(existente.getPersona().getId())
    			.orElseThrow(() -> new RuntimeException("Persona no encontrada asociada al cliente con id: " + id));
    	
    	if (persona.getId() != null && !persona.getId().equals(existente.getPersona().getId())) {
            throw new RuntimeException("Error de seguridad: El ID de la persona no corresponde al cliente especificado.");
        }
    	
    	
    	// valido que la edad siga siendo mayor a 15 años
    	if(ChronoUnit.YEARS.between(cliente.getFechaNacimiento(), LocalDate.now()) < 15) {
    		throw new RuntimeException("La fecha de nacimiento corresponde a una persona menor de 15 años");
    	}
    	
    	existente.setFechaNacimiento(cliente.getFechaNacimiento());
    	existente.setHistorialClinico(cliente.getHistorialClinico());
    	existente.setObraSocial(cliente.getObraSocial());


    	this.personaService.modificarPersona(personaExistente.getId(), persona);
    	return this.clienteRepository.save(existente);

    }

    public void validarPassword(String password) {
        // Explicación del patrón:
        // (?=.*[A-Z])        -> Al menos una letra mayúscula
        // (?=.*[0-9])        -> Al menos un número
        // (?=.*[@#$%^&+=!*]) -> Al menos un carácter especial
        // .{6,}              -> Longitud mínima de 6 caracteres
        String pattern = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[@#$%^&+=!*]).{6,}$";
        
        if (!password.matches(pattern)) {
            throw new RuntimeException("La contraseña debe tener al menos 6 caracteres, incluir una mayúscula, un número y un carácter especial.");
        }
    }

    private void asignarRolCliente(Persona p) throws Exception{
        Rol rolCliente = rolRepository.findByNombre("ROL_CLIENTE")
                .orElseThrow(() -> new Exception("Error del sistema: El rol ROL_CLIENTE no existe en la base de datos."));
        // Como es una relación @ManyToMany, usamos getRoles().add()
        p.getRoles().add(rolCliente);
    }
    
    public ClienteDTO findClienteById(Long id) {
    	// 1. Buscamos el turno activo. Si no existe, disparamos la excepción personalizada del grupo
        Cliente encontrado = this.clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
        return ClienteDTO.fromEntity(encontrado);
    }
    
    public ClienteDTO findClienteByDni(String dni) {
    	// 1. Buscamos el turno activo. Si no existe, disparamos la excepción personalizada del grupo
        Cliente encontrado = this.clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con dni: " + dni));
        return ClienteDTO.fromEntity(encontrado);
    }

    @Transactional
    public void darDeBajaCliente(Long idCliente) {
        // 1. Buscamos el cliente en la base de datos
        Cliente cliente = this.clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + idCliente));

        // 2. Validamos la regla de negocio: No debe tener turnos pendientes
        boolean tieneReservasActivas = reservaRepository.existsByClienteIdAndActivo(idCliente, true);
        if (tieneReservasActivas) {
            throw new RuntimeException("No puede eliminar su cuenta porque tiene reservas pendientes, debe cancelarlas o proseguir una vez asistido a las mismas.");
        }

        // 3. Aplicamos la baja lógica al cliente
        cliente.setActivo(false);

        
        //cliente.getPersona().setActivo(false);

 
        this.clienteRepository.save(cliente);
    }

    
}

