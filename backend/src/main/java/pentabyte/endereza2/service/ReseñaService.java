package pentabyte.endereza2.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.repository.ReseñaRepository;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.dto.ReseñaRequest;
import pentabyte.endereza2.enums.Valoracion; // O la ruta exacta de tu enum
import pentabyte.endereza2.dto.PublicarReseñaDto;
import pentabyte.endereza2.dto.MisReseñasDto;
import pentabyte.endereza2.dto.ModificarReseñaDto;
@Service
public class ReseñaService {

    @Autowired
    private PersonaRepository personaRepository;
    @Autowired
    private ReseñaRepository reseñaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ReservaRepository reservaRepository; 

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
@Transactional
    public void publicarReseña(PublicarReseñaDto reseñaDto) throws Exception {
        // 1. Buscamos la reserva asociada para validar
        Reserva reserva = reservaRepository.findById(reseñaDto.getIdReserva())
                .orElseThrow(() -> new Exception("No se encontró la reserva especificada."));

        // 2. Validamos la regla de negocio: el cliente debe haber asistido a la clase/turno
        if (reserva.getAsistencia()) {
            
            Cliente cliente = reserva.getCliente();

            // 🟢 NUEVA VALIDACIÓN: Verificamos si este cliente ya opinó sobre este turno
            if (reseñaRepository.existsByTurnoIdAndClienteId(reserva.getTurno().getId(), cliente.getId())) {
                throw new Exception("Ya dejó una reseña para este turno.");
            }

            // 3. Vinculamos el cliente a la instancia de la reseña
            Reseña reseña = new Reseña();
            reseña.setCliente(cliente);
            reseña.setDescripcion(reseñaDto.getDescripcion());
            reseña.setTurno(reserva.getTurno());
            try {
                reseña.setValoracion(Valoracion.desdeInt(reseñaDto.getValoracion()));
            } 
            catch (IllegalArgumentException e) {
                throw new Exception(e.getMessage());
            }
            
            // 4. Guardamos la reseña a través de su repositorio correspondiente
            reseñaRepository.save(reseña);
        } else {
            throw new Exception("No se puede publicar una reseña si no se registró asistencia a la reserva.");
        }
    }

    @Transactional
    public List<MisReseñasDto> misReseñas(String dni) throws Exception{
        Persona persona = personaRepository.findByDni(dni).orElseThrow(()-> new Exception("no se encontro una persona con ese DNI"));
        Cliente cliente = clienteRepository.findByPersona(persona);
        List<Reseña> reseñasCliente = reseñaRepository.findAllByCliente(cliente);
        return reseñasCliente.stream().map(r -> {
            MisReseñasDto dto = new MisReseñasDto();
            dto.setFechaHora(r.getTurno().getFechaHora());
            dto.setIdReseña(r.getId());
            dto.setActividad(r.getTurno().getActividad().getNombre());
            dto.setDescripcion(r.getDescripcion());
            dto.setValoracion(MisReseñasDto.convertirEnumAInt(r.getValoracion()));
            return dto;}
        ).toList();
    }

    @Transactional
    public void modificarDatos(ModificarReseñaDto dto) throws Exception { 
        
        Reseña reseña = reseñaRepository.findById(dto.getIdReseña())
                .orElseThrow(() -> new Exception("No se encontró la reseña con el ID especificado"));
        
        reseña.setValoracion(Valoracion.desdeInt(dto.getValoracion()));
        reseña.setDescripcion(dto.getDescripcion());
        
        reseñaRepository.save(reseña);
    }

    @Transactional
    public void eliminarReseña(Long idReseña) throws Exception {
        // Buena práctica: Verificar si existe antes de intentar borrarla
        if (!reseñaRepository.existsById(idReseña)) {
            throw new Exception("No se encontró la reseña con el ID especificado");
        }
        
        reseñaRepository.deleteById(idReseña);
    }

    
}
