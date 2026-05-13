package pentabyte.endereza2.security;

import pentabyte.endereza2.repository.PersonaRepository;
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

@Configuration
public class ApplicationConfig {

    private final PersonaRepository repository;

    public ApplicationConfig(PersonaRepository repository) {
        this.repository = repository;
    }

    /**
     * 1. EL BUSCADOR: Le dice a Spring cómo encontrar al usuario en MySQL usando el DNI
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> repository.findByDni(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    /**
     * 2. EL PROVEEDOR: Conecta el buscador de usuarios con el encriptador de contraseñas
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * 3. EL GERENTE: Es el encargado de coordinar todo el proceso de autenticación
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * 4. EL ENCRIPTADOR: El algoritmo BCrypt transformará las contraseñas en textos seguros.
     *  (Cuando registremos usuarios, las contraseñas en MySQL tienen que estar encriptadas con BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
