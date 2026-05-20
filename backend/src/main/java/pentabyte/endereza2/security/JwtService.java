package pentabyte.endereza2.security;

import java.util.List;
import java.util.stream.Collectors;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    // La "Firma"  Endereza2.
    // Es una clave de 256 bits codificada en Base64.
    // IMPORTANTE: En la vida real, esto nunca se deja en el código, se guarda en variables de entorno.
    private static final String SECRET_KEY = "586E3272357538782F413F4428472B4B6250645367566B597033733676397924";

    // METODO PRINCIPAL: Crea el token a partir del usuario que inició sesión
public String generarToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();
        
        // 1. Extraemos TODOS los permisos/roles de Spring Security y los guardamos en una lista
        List<String> roles = userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toList());
        
        // 2. Metemos la lista en la valija bajo la etiqueta "roles"
        extraClaims.put("roles", roles);
        
        // 3. Ahora sí, le pasamos los claims cargados a tu constructor
        return construirToken(extraClaims, userDetails);
    }

    private String construirToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        // Extraemos el nombre del primer rol/autoridad que tenga el usuario
        String role = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROL_CLIENTE");

        // ¡ESTO ES LO QUE BUSCAMOS! El nombre del campo debe coincidir con el front
        extraClaims.put("rol", role); 
        
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername()) // Aquí guardamos el DNI
                .setIssuedAt(new Date(System.currentTimeMillis()))
                // Fecha de expiración: Fecha actual + 2 horas (en milisegundos)
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 2))
                .signWith(obtenerFirma(), SignatureAlgorithm.HS256)
                .compact();
    }

    // METODO PARA LEER: Extrae el DNI (Username) que viene encriptado en el Token
    public String extraerUsername(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    // METODO DE VALIDACIÓN: Revisa que el token pertenezca al usuario y no esté vencido
    public boolean esTokenValido(String token, UserDetails userDetails) {
        final String username = extraerUsername(token);
        return (username.equals(userDetails.getUsername()) && !esTokenExpirado(token));
    }

    // =======================================================
    //  MÉTODOS INTERNOS (Criptografía y lectura de Claims)
    // =======================================================
    private boolean esTokenExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }

    private Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration);
    }

    public <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodosLosClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extraerTodosLosClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(obtenerFirma())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key obtenerFirma() {
        // Usamos los bytes directos de la clave para evitar errores de decodificación Base64/Hex
        // La clave debe tener al menos 32 caracteres (256 bits)
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }
}
