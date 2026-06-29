package pentabyte.endereza2.service;
import java.util.Optional;
import pentabyte.endereza2.dto.AuthResponse;
import pentabyte.endereza2.dto.LoginRequest;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.security.*;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.ClienteRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final PersonaRepository personaRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    private ClienteRepository clienteRepository;

    public AuthService(PersonaRepository personaRepository, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.personaRepository = personaRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse login(LoginRequest request) {
    // 1. Validamos las credenciales (DNI y Contraseña)
    authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getDni(), request.getPassword())
    );

    // 2. Si las credenciales son correctas, traemos la Persona de la base de datos
    // Fíjate que casteamos a 'Persona' para poder acceder a los métodos de tu entidad
    Persona persona = personaRepository.findByDni(request.getDni())
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
    Optional <Cliente> clienteOpt = clienteRepository.findByPersonaDni(request.getDni());
    if (clienteOpt.isPresent()) {
            Cliente cliente = clienteOpt.get(); 
            
            if (!cliente.isActivo()) {
                throw new RuntimeException("Tu cuenta se encuentra inactiva. Por favor, regístrate nuevamente para reactivarla.");
            }
        }

    // 4. Si está activo, fabricamos el token JWT
    String tokenGenerado = jwtService.generarToken(persona);

    // 5. Devolvemos el token al frontend
    return new AuthResponse(tokenGenerado);
}
}
