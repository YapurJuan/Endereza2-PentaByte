package pentabyte.endereza2.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pentabyte.endereza2.dto.CrearSuscripcionRequest;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.TurnoRepository;

import java.time.LocalDateTime;

@Service
public class SuscripcionService {

    @Autowired
    private SuscripcionRepository suscripcionRepository;
    
    @Autowired
    private ReservaRepository reservaRepository;
    
    @Autowired
    private ClienteRepository clienteRepository;
    
    @Autowired
    private TurnoRepository turnoRepository;

    @Transactional
    public Suscripcion crearSuscripcionConReservas(CrearSuscripcionRequest request) {
        
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RuntimeException("No se encontró el cliente"));

        Suscripcion nuevaSuscripcion = new Suscripcion();
        nuevaSuscripcion.setCliente(cliente);
        nuevaSuscripcion.setFechaInicio(LocalDateTime.now());
        
        if (request.getEsSena()) {
            nuevaSuscripcion.setEstadoPago(EstadoPago.Señado); 
        } else {
            nuevaSuscripcion.setEstadoPago(EstadoPago.NoPago); 
        }

        Suscripcion suscripcionGuardada = suscripcionRepository.save(nuevaSuscripcion);

        // Variable para guardar el valor fijo de la suscripción
        Double valorSuscripcionFijo = null;

        for (Long turnoId : request.getTurnosIds()) {
            Turno turno = turnoRepository.findById(turnoId)
                    .orElseThrow(() -> new RuntimeException("No se encontró el turno con ID: " + turnoId));

            // --- 🔒 VALIDACIÓN DE CUPOS ---
            if (turno.getCupo() <= 0) {
                throw new RuntimeException("El turno del " + turno.getFechaHora() + " ya no tiene cupos disponibles.");
            }
            turno.setCupo(turno.getCupo() - 1);
            turnoRepository.save(turno);

            // --- 💰 EXTRACCIÓN DEL PRECIO DE LA SUSCRIPCIÓN ---
            // Como todos los turnos son de la misma actividad, solo necesitamos sacar el precio una vez
            if (valorSuscripcionFijo == null) {
                // Viajamos por los objetos: Turno -> Actividad -> CostoSuscripcion
                valorSuscripcionFijo = turno.getActividad().getCostoSuscripcion();
            }

            // --- 📅 CREACIÓN DE LA RESERVA ---
            Reserva nuevaReserva = new Reserva();
            nuevaReserva.setCliente(cliente);
            nuevaReserva.setTurno(turno);
            nuevaReserva.setSuscripcion(suscripcionGuardada);
            nuevaReserva.setAsistencia(false);
            nuevaReserva.setEstadoPago(nuevaSuscripcion.getEstadoPago()); 
            
            // A nivel informativo, guardamos en la reserva el costo individual normal de esa actividad
            nuevaReserva.setCosto(turno.getActividad().getCosto());

            reservaRepository.save(nuevaReserva);
        }

        // Validación de seguridad por si Angular mandó una lista de turnos vacía
        if (valorSuscripcionFijo == null) {
            throw new RuntimeException("No se enviaron turnos para procesar la suscripción.");
        }

        // Aplicamos la regla del 50% utilizando el valor fijo de la tabla Actividad
        double montoACobrar = request.getEsSena() ? (valorSuscripcionFijo / 2) : valorSuscripcionFijo;

        // Guardamos el monto final a cobrar en la suscripción (asegurate de tener el atributo en tu entidad)
        suscripcionGuardada.setMontoTotal(montoACobrar);
        suscripcionRepository.save(suscripcionGuardada);
        
        return suscripcionGuardada;
    }
}