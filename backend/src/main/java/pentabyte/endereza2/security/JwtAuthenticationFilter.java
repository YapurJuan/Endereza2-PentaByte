package pentabyte.endereza2.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
            
        // 1. Atajamos la cabecera "Authorization" donde debería venir el token
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String dniUsuario;

        // 2. Si no hay cabecera o no empieza con "Bearer ", lo dejamos pasar.
        // (Capaz está intentando hacer Login, que es una ruta pública)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 3. Extraemos el Token (ignoramos los primeros 7 caracteres de la palabra "Bearer ")
            jwt = authHeader.substring(7);
            // Usamos JwtService para leer el DNI encriptado
            dniUsuario = jwtService.extraerUsername(jwt);

            // 4. Si encontramos un DNI y el usuario aún no está autenticado en la memoria de Spring...
            if (dniUsuario != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Vamos a buscar a la Persona a la base de datos
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(dniUsuario);

                // 5. Validamos que el token sea de él y no esté vencido
                if (jwtService.esTokenValido(jwt, userDetails)) {

                    // 6. Le decimos a Spring Security que esta persona tiene permiso para entrar
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Guardamos el pase en la sesión actual
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Si el token es inválido, expiró o el usuario no existe,
            // simplemente ignoramos el error y dejamos que la petición siga.
            // Si la ruta era protegida, Spring Security la rebotará después.
            // Si era pública (como /api/actividades), pasará sin problemas.
            System.err.println("Error procesando JWT: " + e.getMessage());
        }

        // 7. Termino la revisión, que pase la petición al siguiente filtro o controlador
        filterChain.doFilter(request, response);
    }
}