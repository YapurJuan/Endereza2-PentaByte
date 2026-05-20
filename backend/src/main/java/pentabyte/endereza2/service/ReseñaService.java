package pentabyte.endereza2.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.repository.ReseñaRepository;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.dto.ReseñaRequest;
import pentabyte.endereza2.enums.Valoracion; // O la ruta exacta de tu enum
@Service
public class ReseñaService {

    @Autowired
    private ReseñaRepository reseñaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    // 1. Cambié el nombre a "traerReseñasPositivas" para que coincida EXACTAMENTE con tu Controlador
    // 2. Agregamos "throws Exception" porque usás el throw de abajo
    public List<ReseñaRequest> traerReseñasPositivas(Long idActividad) throws Exception {
        
        // NOTA: Si tu "Valoracion" es un Enum, pasamos el Enum dentro de la lista. 
        // Si llega a ser un número entero (int), cambiá "pentabyte.endereza2.entity.Valoracion.CINCO_ESTRELLAS" por un 5 a secas.
// Cambiamos "AndValoracionIn" por "AndValoracion" y le pasamos el Enum directo
        List<Reseña> reseñas = reseñaRepository.findByTurnoActividadIdAndValoracion(
        idActividad, 
        pentabyte.endereza2.enums.Valoracion.CINCO_ESTRELLAS
        );

        // Cambiado "entidades" por "reseñas" que es tu variable real
        if (reseñas != null && !reseñas.isEmpty()) {
            return reseñas.stream().map(r -> {
                ReseñaRequest req = new ReseñaRequest();
                req.setDescripcion(r.getDescripcion());
                
                // Si getValoracion() ya devuelve el Enum, y este tiene un método para sacar el número:
                req.setValoracion(r.getValoracion().getValor()); 
                
                req.setNombreCliente(r.getCliente().getPersona().getNombre());
                req.setApellidoCliente(r.getCliente().getPersona().getApellido());
                return req;
            }).toList();
        } else { 
            throw new Exception("No hay reseñas de la actividad");
        }
    }
}
