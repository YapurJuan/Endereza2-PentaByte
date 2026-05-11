package pentabyte.endereza2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;

import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Cliente; 
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.enums.EstadoPago; 

import java.util.List;
import java.util.Optional;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ReembolsoRepository reembolsoRepository;

    @Transactional
    public String realizarReserva(Long turnoid, Long clienteId) {
        // 1. Buscar el turno y su actividad
        Turno turno = turnoRepository.findById(turnoid)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));
        
        Actividad actividadActual = turno.getActividad();

        // 1.2 Validad si ya tengo una reserva para este turno
        //boolean yaReservado = reservaRepository.existsByTurnoIdAndClienteId(turnoid, clienteId);
        //if (yaReservado) {
        //    throw new RuntimeException("Ya tienes una reserva para este turno");
       //}
        // 2. Validar si hay cupos disponibles para este turn
        long cuposUsados = reservaRepository.countByTurnoId(turnoid);
        if (cuposUsados > turno.getCupo()) { 
            throw new RuntimeException("No hay cupos disponibles");
        }

        // 3. Buscar al cliente
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 4. Crear la reserva
        Reserva reserva = new Reserva();
        reserva.setTurno(turno);
        reserva.setCliente(cliente);

        // 5. Obtener los créditos del cliente que no han sido utilizadas
        List<Reembolso> reembolsosDisponibles = reembolsoRepository.buscarCreditosDisponibles(clienteId);

        Optional<Reembolso> creditoValido = reembolsosDisponibles.stream()
            .filter(r -> r.getReserva() != null && 
                         r.getReserva().getTurno().getActividad().getId().equals(actividadActual.getId()))
            .findFirst();

        if (creditoValido.isPresent()) {

            Reembolso r = creditoValido.get();
            r.setUtilizado(true); 
            reembolsoRepository.save(r);
            
            reserva.setEstadoPago(EstadoPago.PAGO);
            reservaRepository.save(reserva);
            return "Reserva registrada y pagada con crédito (Actividad: " + actividadActual.getNombre() + ")";
        } else {

            reserva.setEstadoPago(EstadoPago.NO_PAGO);
            reservaRepository.save(reserva);
            return "Reserva registrada con éxito. Pendiente de pago.";
        }
    } 
}