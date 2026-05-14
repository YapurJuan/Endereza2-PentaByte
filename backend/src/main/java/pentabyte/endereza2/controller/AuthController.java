package pentabyte.endereza2.controller;

import pentabyte.endereza2.dto.AuthResponse;
import pentabyte.endereza2.dto.LoginRequest;
import pentabyte.endereza2.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200") // Permiso para que Angular no sea bloqueado
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        // Recibimos el JSON, se lo pasamos al cerebro, y devolvemos un 200 OK con el Token
        return ResponseEntity.ok(authService.login(request));
    }
}
