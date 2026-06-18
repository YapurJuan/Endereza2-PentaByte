package pentabyte.endereza2.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.CrossOrigin;
import pentabyte.endereza2.service.ClienteService;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.repository.ClienteRepository;


import pentabyte.endereza2.dto.GenericResponseDTO;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    @Autowired
    private ClienteService clienteService;
    @Autowired
    private ClienteRepository clienteRepository;

    @PostMapping("/registrarse")
    public ResponseEntity<Map<String, String>> registrarCliente(@RequestBody Cliente cliente) {
        
        // Creamos un Map que actuará como nuestro objeto JSON de respuesta
        Map<String, String> respuesta = new HashMap<>();

        try {
            // El servicio intenta hacer el registro
            clienteService.registrarCliente(cliente);
            
            // Si sale bien, armamos el JSON de éxito
            respuesta.put("mensaje", "Cliente registrado con éxito.");
            respuesta.put("estado", "OK");
            
            return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
            
        } catch (Exception e) {
// Esto imprime la cascada de errores (Stacktrace) en la consola de tu Dell
            e.printStackTrace(); 
    
    // Al usar e.toString(), si es un objeto nulo nos dirá "java.lang.NullPointerException" en vez de null
            respuesta.put("error", e.toString()); 
            respuesta.put("estado", "FALLO");
    
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }
    
    @PreAuthorize("hasAuthority('ROL_CLIENTE')")
    @PostMapping("/darDeBaja")
    public ResponseEntity<?> darDeBajaUsuario(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            String dni = userDetails.getUsername(); 
            
            clienteService.bajaLogicaUsuario(dni);
            
            return ResponseEntity.ok(Map.of("mensaje", "Tu cuenta ha sido dada de baja exitosamente."));

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "Ocurrió un error inesperado al procesar la baja."));
        }
    }
}

