package pentabyte.endereza2.controller;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import pentabyte.endereza2.security.JwtService;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.entity.Persona;

@RestController
@RequestMapping("/api/dev")
public class DevAuthController {

    // Generamos una clave secreta temporal para firmar el token.
    // (En producción, esta clave irá en el application.properties)
    private final Key secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    @PostMapping("/mock-login")
    public ResponseEntity<Map<String, String>> generarTokenSimulado() {
        
        // 1. Hardcodeamos los datos de un usuario que exista en tu BD
        String emailSimulado = "sand@correo.com"; // Debe existir en tu BD para que luego los filtros no fallen
        String rolSimulado = "ROL_CLIENTE";
        
        // 2. Establecemos el tiempo de vida del token (ej: 24 horas)
        long tiempoExpiracion = 86400000;

        // 3. Construimos el JWT real
        String token = Jwts.builder()
                .setSubject(emailSimulado) // El "dueño" del token
                .claim("rol", rolSimulado) // Información extra útil para el front
                .setIssuedAt(new Date()) // Fecha de creación
                .setExpiration(new Date(System.currentTimeMillis() + tiempoExpiracion)) // Fecha de muerte
                .signWith(secretKey) // Firmamos criptográficamente
                .compact();

        // 4. Armamos la respuesta en formato JSON
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("mensaje", "Token de desarrollo generado exitosamente para Penta Byte.");

        return ResponseEntity.ok(response);
    }
}
