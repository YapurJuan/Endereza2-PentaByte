package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.dto.CrearSuscripcionRequest;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.service.MercadoPagoService;
import pentabyte.endereza2.service.SuscripcionService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/suscripciones")
public class SuscripcionController {

    @Autowired
    private SuscripcionService suscripcionService;

    // Descomentado e inyectado el servicio de cobros
    @Autowired
    private MercadoPagoService mercadoPagoService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> crearSuscripcion(@RequestBody CrearSuscripcionRequest request) {
        
        // 1. El servicio hace el trabajo pesado: valida cupos, saca el precio de la Actividad y guarda en BD
        Suscripcion nuevaSuscripcion = suscripcionService.crearSuscripcionConReservas(request);

        // 2. Le pasamos el ID y el monto final (ya calculado) a Mercado Pago
        String linkDePago = mercadoPagoService.crearPreferenciaDePago(
                nuevaSuscripcion.getId(), 
                nuevaSuscripcion.getMontoTotal()
        );

        // 3. Armamos el JSON final para que Angular redirija al paciente
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "¡Turnos reservados correctamente! Redirigiendo al pago...");
        respuesta.put("suscripcionId", nuevaSuscripcion.getId());
        respuesta.put("init_point", linkDePago);

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
}
