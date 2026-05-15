package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pentabyte.endereza2.dto.PagoResponseDTO;
import pentabyte.endereza2.dto.PagoRequestDTO;
import pentabyte.endereza2.dto.DetalleCobroDTO;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.service.MercadoPagoService;
import pentabyte.endereza2.service.CalculadoraPagosService;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "http://localhost:4200") // Para que Angular no rebote por CORS
public class MercadoPagoController {
	private final MercadoPagoService mercadoPagoService;
    private final CalculadoraPagosService calculadoraPagosService;
    
    @Autowired
    public MercadoPagoController(MercadoPagoService mercadoPagoService, CalculadoraPagosService calculadoraPagosService) {
        this.mercadoPagoService = mercadoPagoService;
        this.calculadoraPagosService = calculadoraPagosService;
    }
    @PostMapping("/crear-preferencia/{idActividad}")
    public ResponseEntity<PagoResponseDTO> crearPreferencia(@RequestBody PagoRequestDTO pedido) {

    	DetalleCobroDTO detalleCalculado = calculadoraPagosService.calcularMonto(pedido);

        //  Le pedimos al servicio de Mercado Pago que genere la preferencia (ID y Link)
        PagoResponseDTO respuesta = mercadoPagoService.crearPreferenciaPago(detalleCalculado);

        //  Devolvemos el DTO con estado 200 OK
        return ResponseEntity.ok(respuesta);
    }
}
