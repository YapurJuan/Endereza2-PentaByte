package pentabyte.endereza2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.service.MercadoPagoService;
import pentabyte.endereza2.dto.PagoResponseDTO;

import java.util.Map;
import java.util.Optional;
import java.math.BigDecimal;

@RestController

public class PagoController {

    private final ReservaRepository reservaRepository;
    private final MercadoPagoService mercadoPagoService;

    public PagoController(ReservaRepository reservaRepository, MercadoPagoService mercadoPagoService) {
        this.reservaRepository = reservaRepository;
        this.mercadoPagoService = mercadoPagoService;
    }

    
}

