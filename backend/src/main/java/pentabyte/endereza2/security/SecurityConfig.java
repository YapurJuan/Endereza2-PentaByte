package pentabyte.endereza2.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.http.HttpMethod;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Permite que @PreAuthorize funcione en los Services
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
                // 1. ACTIVAMOS LA ADUANA (CORS) - ¡Esta es la línea que faltaba!
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // 2. Desactivamos CSRF
                .csrf(csrf -> csrf.disable())

                // 3. EL MAPA DE PUERTAS UNIFICADO
                .authorizeHttpRequests(auth -> auth
                        //  Las rutas que no piden tokens:
                        .requestMatchers("/api/actividades/getDetallesActividad").permitAll()
                        .requestMatchers("/api/suscripciones/subsDelCliente/**").permitAll()
                        .requestMatchers("/api/clientes/registrarse").permitAll()
                        .requestMatchers("/api/dev/mock-login").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/personas/recuperarPassword").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/personas/solicitarRecuperacion").permitAll()
                        .requestMatchers("/api/actividades/lista-actividades").permitAll()
                        // 🛠️ Agregamos la ruta exacta para que el permitAll funcione sin token si es necesario
                        .requestMatchers("/api/turnos/disponibles", "/api/turnos/disponibles/**").permitAll()
                        .requestMatchers("/api/auth/**").permitAll()
                        //Solo los administradores pueden hacer POST en las actividades
                        .requestMatchers(HttpMethod.POST, "/api/actividades/**").hasAuthority("ROL_ADMIN")
                        // Permitir que vean la lista de actividades (base y subrutas)
                        .requestMatchers(HttpMethod.GET, "/api/actividades", "/api/actividades/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/reseñas/publicar").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/reseñas/misReseñas/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/reseñas/modificar").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/reseñas/eliminarReseñas/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/clientes/modificarDatos/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/personas/modificarDatos/**").authenticated()
                        //Solo los administradores pueden hacer POST o PUT o DELETE en los turnos
                        .requestMatchers(HttpMethod.POST, "/api/turnos", "/api/turnos/**").hasAuthority("ROL_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/turnos", "/api/turnos/**").hasAuthority("ROL_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/turnos", "/api/turnos/**").hasAuthority("ROL_ADMIN")
                        //Pero quizás los pacientes necesitan hacer GET para ver los disponibles
                        .requestMatchers(HttpMethod.GET, "/api/turnos/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/estadisticas/financieras").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/estadisticas/demanda").permitAll()

                        // Reglas para personas (encargados)
                        .requestMatchers(HttpMethod.GET, "/api/personas", "/api/personas/**").authenticated()
                        
                        // Endpoint secretario / admin para ver reservas de otros
                        .requestMatchers(HttpMethod.GET, "/api/reservas/listaReservas/**").hasAnyAuthority("ROL_SECRETARIO", "ROL_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/pagos/reserva/**").hasAnyAuthority("ROL_SECRETARIO", "ROL_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/reservas/asistencia", "/api/reservas/asistencia/**").permitAll()
                        
                        // 🔓 EL WEBHOOK SIEMPRE ABIERTO (Para que Mercado Pago pueda entrar)
                        .requestMatchers("/api/pagos/webhook").permitAll()
                        .requestMatchers("/api/pagos/generar-link-pack").permitAll()

                        .requestMatchers("/api/reservas/pack/**").permitAll()

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        
                        // 🔒 EL RESTO PROTEGIDO
                        .requestMatchers("/api/pagos/**").authenticated()
                        // Aseguramos que tanto /api/salas como /api/salas/ sub-rutas funcionen
                        .requestMatchers(HttpMethod.GET, "/api/salas", "/api/salas/**").authenticated()

                        .requestMatchers("/api/admin/resenas/**").hasAnyAuthority("ROL_ADMIN", "ROL_SECRETARIO")


                        // Todo lo demás requiere Token
                        .anyRequest().authenticated()
                )

                // 4. El modo "Ligero" para los JWT
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 5. Conectamos los motores
                .authenticationProvider(authenticationProvider)
               .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Bean para configurar qué orígenes permitimos (Angular)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200")); // Origen de tu Angular
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}