package pentabyte.endereza2.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pentabyte.endereza2.service.ClienteService;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.dto.ClienteDTO;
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
    
    @PutMapping("/modificarDatos/{id}")
    public ResponseEntity<?> modificarDatos(@PathVariable Long id, @RequestBody ClienteDTO cliente){
    	try {
    		Cliente actualizado = this.clienteService.modificarCliente(id, cliente);
    		return new ResponseEntity<>(ClienteDTO.fromEntity(actualizado), HttpStatus.OK);
    	} catch (Exception e) {
    		return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
    	}
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ClienteDTO> obtenerPorId(@PathVariable Long id){
    	return ResponseEntity.ok(this.clienteService.findClienteById(id));
    }
    
    @GetMapping("/por-dni/{dni}")
    public ResponseEntity<ClienteDTO> obtenerPorDni(@PathVariable String dni) {
    	return ResponseEntity.ok(this.clienteService.findClienteByDni(dni));
    }
    
    @DeleteMapping("/baja/{id}")
    public ResponseEntity<?> darDeBajaCliente(@PathVariable Long id) {
        try {
            // Llamamos al método del servicio que armamos previamente
            this.clienteService.darDeBajaCliente(id);
            
            // Si no lanza excepción, devolvemos un 200 OK con el mensaje de éxito
            return ResponseEntity.ok(Map.of(
                "estado", "OK",
                "mensaje", "Cuenta desactivada con éxito."
            ));
        } catch (Exception e) {
            // Si atrapa la excepción (ej. por tener reservas pendientes), devuelve un 400 Bad Request
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                        "estado", "FALLO",
                        "error", e.getMessage()
                    ));
        }
    }
}
