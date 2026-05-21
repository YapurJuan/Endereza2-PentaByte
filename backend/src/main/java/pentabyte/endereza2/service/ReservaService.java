package pentabyte.endereza2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;

import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Cliente; 
import pentabyte.endereza2.entity.Persona; 
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.enums.EstadoPago; 
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.dto.ReservaPendiente;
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
    private PersonaRepository personaRepository;

    @Autowired
    private ReembolsoRepository reembolsoRepository;

    @Transactional
    public String reservaCliente(Long turnoid, Long clienteId) {
        // 1. Buscar el turno y su actividad
        Turno turno = turnoRepository.findById(turnoid)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));
        
        Actividad actividadActual = turno.getActividad();

         //1.2 Validad si ya tengo una reserva para este turno
        boolean yaReservado = reservaRepository.existsByTurnoIdAndClienteId(turnoid, clienteId);
        if (yaReservado) {
            throw new RuntimeException("Ya tienes una reserva para este turno");
       }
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

    public ReservaDetalleDTO obtenerDetallePorId(Long id) {
    // 1. Buscamos la reserva. Si no existe, lanzamos error.
    Reserva reserva = reservaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reserva no encontrada con ID: " + id));

    // 2. Creamos el DTO y empezamos a pasarle los datos
    ReservaDetalleDTO dto = new ReservaDetalleDTO();
    dto.setId(reserva.getId());
    dto.setEstadoPago(reserva.getEstadoPago());

    // 3. Obtenemos datos del turno, actividad y sala (con chequeo de nulos por seguridad)
    if (reserva.getTurno() != null) {
        dto.setFechaHora(reserva.getTurno().getFechaHora());
        
        if (reserva.getTurno().getActividad() != null) {
            dto.setActividadNombre(reserva.getTurno().getActividad().getNombre());
        }
        
        if (reserva.getTurno().getSala() != null) {
            dto.setSalaNombre(reserva.getTurno().getSala().getNombre());
        }
    }

    // 4. Lógica de los Criterios de Aceptación
    // Escenario 1: Si está PAGO, mandamos el dato para el QR
    if (reserva.getEstadoPago() == EstadoPago.PAGO) {
        dto.setQrData("END2-RESERVA-" + reserva.getId());
    } else {
        // Escenario 2: Si no está pago, mandamos null
        dto.setQrData(null);
    }

    return dto;
}

public List<ReservaPendiente> getReservas(String dni) throws Exception {
        // 1. Buscamos a la persona y validamos
            Persona persona = personaRepository.findByDni(dni).orElse(null);        
            if (persona == null) {
            throw new Exception("No existe una persona con ese DNI");
        }

        // 2. Buscamos al cliente y validamos
        Cliente cliente = clienteRepository.findByPersona(persona);
        if (cliente == null) {
            throw new Exception("La persona existe pero no está registrada como cliente");
        }

        // 3. Buscamos las reservas (Corregido el error de tipeo AreservaRepository)
        List<Reserva> reservas = reservaRepository.findByClienteAndEstadoPago(cliente, EstadoPago.NO_PAGO);
        
        if (reservas.isEmpty()) {
            throw new Exception("El cliente no tiene reservas pendientes de pago");
        }

        // 4. Transformamos la lista de Entidades a DTOs para evitar el bucle infinito
        return reservas.stream().map(reserva -> {
            ReservaPendiente dto = new ReservaPendiente();
            dto.setId(reserva.getId());
            dto.setMonto(reserva.getCosto());
            
            // Navegamos por los objetos para sacar solo el texto de la actividad y la fecha
            // (Ajustá los getters según cómo se llamen en tus clases Turno y Actividad)
            dto.setActividad(reserva.getTurno().getActividad().getNombre());
            dto.setFecha(reserva.getTurno().getFechaHora());
            
            return dto;
        }).toList(); // .toList() funciona perfecto en Java 17
    }

}