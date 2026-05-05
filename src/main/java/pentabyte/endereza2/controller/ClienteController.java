package pentabyte.endereza2.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.entity.Cliente;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;
}
