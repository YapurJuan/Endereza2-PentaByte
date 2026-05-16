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

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PersonaRepository personaRepository;

    @PostMapping("/mock-login")
    public ResponseEntity<Map<String, String>> generarTokenSimulado() {

        // 1. Buscamos un usuario que exista en tu BD
        String dniSimulado = "12345678"; 
        Persona persona = personaRepository.findByDni(dniSimulado)
                .orElseThrow(() -> new RuntimeException("Usuario de prueba no encontrado en la BD. Por favor, registrá uno con DNI 12345678."));

        // 2. Usamos el servicio oficial de JWT
        String token = jwtService.generarToken(persona);

        // 3. Armamos la respuesta
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("mensaje", "Token de desarrollo REAL generado para " + persona.getNombre());

        return ResponseEntity.ok(response);
    }
}
