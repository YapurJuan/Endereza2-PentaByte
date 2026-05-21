package pentabyte.endereza2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthCheckController {

    @GetMapping("/check")
    public ResponseEntity<?> checkAuth(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body("{\"error\": \"No autenticado\"}");
        }
        
        Map<String, Object> info = new HashMap<>();
        info.put("username", userDetails.getUsername());
        info.put("authorities", userDetails.getAuthorities());
        info.put("mensaje", "Autenticación válida para el usuario: " + userDetails.getUsername());
        
        return ResponseEntity.ok(info);
    }
}
