package pentabyte.endereza2.service;

import pentabyte.endereza2.dto.AuthResponse;
import pentabyte.endereza2.dto.LoginRequest;
import pentabyte.endereza2.security.*;
import pentabyte.endereza2.repository.PersonaRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final PersonaRepository personaRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(PersonaRepository personaRepository, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.personaRepository = personaRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse login(LoginRequest request) {
        // 1. El AuthenticationManager usa BCrypt para comparar la contraseña que
        // llegó en el request con la que está guardada y hasheada en MySQL.
        // Si la contraseña está mal, Spring cortará la ejecución acá mismo devolviendo error 403.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getDni(), request.getPassword())
        );

        // 2. Si pasó la línea anterior, las credenciales son 100% correctas.
        // Buscamos a la persona para tener sus datos completos.
        UserDetails userDetails = personaRepository.findByDni(request.getDni())
                .orElseThrow();

        // 3. Fabricamos el pasaporte digital usando su DNI
        String tokenGenerado = jwtService.generarToken(userDetails);

        // 4. Lo metemos en la cajita de respuesta y se lo mandamos al Controlador
        return new AuthResponse(tokenGenerado);
    }
}
