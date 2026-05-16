package pentabyte.endereza2.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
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
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, AuthenticationProvider authenticationProvider) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationProvider = authenticationProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. CONFIGURACIÓN DE CORS (La "Aduana")
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // 2. DESACTIVAR CSRF (Necesario para que funcionen los POST con JWT)
            .csrf(csrf -> csrf.disable())

            // 3. REGLAS DE ACCESO (Quién pasa y quién no)
            .authorizeHttpRequests(auth -> auth
                // Permitir PREFLIGHT (OPTIONS) para todos los endpoints
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Rutas que CUALQUIERA puede usar (Públicas - Sin Token)
                .requestMatchers("/api/auth/login").permitAll()
                .requestMatchers("/api/auth/check").authenticated() 
                .requestMatchers("/api/dev/**").permitAll()
                .requestMatchers("/api/clientes/**").permitAll()
                .requestMatchers("/api/actividades", "/api/actividades/**").permitAll() 
                .requestMatchers("/api/turnos/disponibles").permitAll()
                
                // Rutas que requieren LOGIN (Con Token)
                .requestMatchers("/api/reservas/**").authenticated()
                .requestMatchers("/api/turnos/**").authenticated()

                // El resto de la app queda protegida por defecto
                .anyRequest().authenticated()
            )

            // 4. GESTIÓN DE SESIÓN (Sin estado, usamos Tokens)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // 5. FILTROS Y PROVEEDORES
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Bean para que Angular pueda hablar con Spring
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Orígenes permitidos (4200 es el principal)
        configuration.setAllowedOrigins(Arrays.asList(
            "http://localhost:4200", 
            "http://localhost:4020"
        ));
        
        // Métodos permitidos
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // Cabeceras permitidas
        configuration.setAllowedHeaders(Arrays.asList("*"));
        
        // Permitir credenciales (cookies, auth headers)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}