package pentabyte.endereza2.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<GenericResponseDTO> registrarCliente(@RequestBody Cliente cliente) throws Exception {
        // El servicio intenta hacer el registro
        clienteService.registrarCliente(cliente);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(GenericResponseDTO.success("Cliente registrado con éxito."));
    }    
}
