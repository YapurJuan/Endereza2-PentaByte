package pentabyte.endereza2.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Asegurate de importar tu repositorio de Persona
import pentabyte.endereza2.repository.PersonaRepository; 

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

    private final PersonaRepository personaRepository;

    // 1. Buscamos al usuario en la base de datos (por su email)
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> personaRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("No se encontró el usuario con email: " + username));
    }

    // 2. Proveedor de Autenticación: junta el usuario de la BD con el desencriptador de contraseñas
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // 3. El Manager que maneja la autenticación general (lo usa tu AuthService para el login)
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // 4. El encriptador oficial del sistema
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}