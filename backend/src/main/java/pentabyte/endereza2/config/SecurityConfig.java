package pentabyte.endereza2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Desactivamos CSRF porque usamos JWT
            .authorizeHttpRequests(auth -> auth
                // Acá le decimos qué rutas NO piden token:
                .requestMatchers("/api/clientes/registrarse").permitAll() // ¡Para que siga funcionando tu código de hoy!
                .requestMatchers("/api/dev/mock-login").permitAll() // La ruta temporal para el front
                // El resto del sistema SÍ pide token:
                .anyRequest().authenticated() 
            );
            
        return http.build();
    }

    // Esto es vital para encriptar las contraseñas al registrar
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}