package pentabyte.endereza2.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor // Usamos Lombok para inyectar fácilmente el filtro y el proveedor
public class SecurityConfig {

    // Inyectamos las clases de JWT que trajo tu compañero en su rama
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(Customizer.withDefaults()) // ¡Tu configuración de CORS intacta!
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Acá agregamos "/auth/**" o la ruta que use tu compañero para el login real
                .requestMatchers("/api/clientes/registrarse", "/api/dev/mock-login", "/auth/**").permitAll()
                .anyRequest().authenticated() 
            )
            // ESTO ES VITAL PARA JWT: Le decimos a Spring que no guarde sesiones, que use el token
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) 
            )
            // Le decimos quién provee la autenticación
            .authenticationProvider(authenticationProvider)
            // Metemos el filtro JWT ANTES del filtro normal de usuario y contraseña
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
            
        return http.build();
    }

    // Tu Bean para configurar qué orígenes permitimos (Angular) queda exactamente igual
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200")); 
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /* * NOTA SOBRE PASSWORD ENCODER: 
     * En los sistemas con JWT, el PasswordEncoder suele ir en un archivo llamado "ApplicationConfig". 
     * Si ves que te tira un error de "Bean repetido" por el PasswordEncoder, borralo de acá. 
     * Si no te tira error, dejaselo.
     */
}