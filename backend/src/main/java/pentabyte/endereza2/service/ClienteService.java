package pentabyte.endereza2.service;

import org.springframework.stereotype.Service;

import java.util.Optional;

import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.PenalizacionRepository;

@Service
public class ClienteService {
	private final ClienteRepository clienteRepository;
    private final PenalizacionRepository penalizacionRepository;
    
    public ClienteService(ClienteRepository clienteRepository, PenalizacionRepository penalizacionRepository) {
        this.clienteRepository = clienteRepository;
        this.penalizacionRepository = penalizacionRepository;
    }
    public boolean tienePenalizacionesActivas(Long idPersona) {
        // Buscamos si esta Persona tiene un perfil de Cliente creado
        Optional<Cliente> clienteOpt = clienteRepository.findByPersona_Id(idPersona);

        // Si, por ejemplo, es un Secretario que nunca reservó, no tiene perfil de Cliente
        if (clienteOpt.isEmpty()) {
            return false; 
        }

        Cliente perfilCliente = clienteOpt.get();

        // Buscamos las penalizaciones usando el IdCliente real
        return penalizacionRepository.existsByClienteAndActiva(perfilCliente, true); 
    }
}
