package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Penalizacion;
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.PenalizacionRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.TurnoRepository;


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
    private final PenalizacionRepository penalizacionRepository;
    private final SuscripcionRepository suscripcionRepository;
    
    public ReservaService(ReservaRepository reservaRepository, ClienteRepository clienteRepository, PenalizacionRepository penalizacionRepository, SuscripcionRepository suscripcionRepository) { 
    		this.reservaRepository = reservaRepository;
    		this.clienteRepository = clienteRepository;
    		this.penalizacionRepository = penalizacionRepository;
    		this.suscripcionRepository = suscripcionRepository;
    }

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
        if (cuposUsados >= turno.getCupo()) { 
            throw new RuntimeException("No hay cupos disponibles");
        }

        // 3. Buscar al cliente
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 4. Crear la reserva
        Reserva reserva = new Reserva();
        reserva.setTurno(turno);
        reserva.setCliente(cliente);
        reserva.setCosto(actividadActual.getCosto());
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
    @Transactional
    public String reservaPackCliente(List<Long> turnosIds, Long clienteId) {
        if (turnosIds == null || turnosIds.size() < 2) {
            throw new RuntimeException("Un pack debe contener al menos 2 turnos");
        }

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 1. Validar cupos de todos los turnos antes de hacer nada
        List<Turno> turnosAAsignar = new ArrayList<>();
        for (Long id : turnosIds) {
            Turno t = turnoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Turno no encontrado: " + id));
            
            long cuposUsados = reservaRepository.countByTurnoId(id);
            if (cuposUsados >= t.getCupo()) {
                throw new RuntimeException("El turno " + t.getId() + " ya no tiene cupos disponibles.");
            }
            turnosAAsignar.add(t);
        }

        // 2. Revisar si el cliente tiene una penalización ACTIVA
        boolean tienePenalizacionActiva = penalizacionRepository.existsByClienteIdAndActivaTrue(clienteId);

        // 3. Calcular el porcentaje de descuento
        double porcentajeDescuento = 0.0;
        
        if (tienePenalizacionActiva) {
            // Regla: Si está penalizado, no hay beneficio de descuento
            porcentajeDescuento = 0.0;
            
            // ¡Regla de negocio! "para dejar de estar activa tenes que reservar un pack y ahi se cambia el estado"
            // Buscamos la penalización activa y la marcamos como usada/inactiva
            Penalizacion p = penalizacionRepository.findByClienteIdAndActivaTrue(clienteId);
            p.setActiva(false);
            p.setFechaFin(LocalDateTime.now());
            penalizacionRepository.save(p);
        } else {
            // Si no está penalizado, aplicamos los beneficios del pack
            if (turnosAAsignar.size() == 2) {
                porcentajeDescuento = 0.10; // 10%
            } else if (turnosAAsignar.size() >= 3) {
                porcentajeDescuento = 0.20; // 20%
            }
        }

        // 4. Crear las reservas individuales aplicando el precio prorrateado
        for (Turno turno : turnosAAsignar) {
BigDecimal precioBaseActividad = turno.getActividad().getCosto(); 
            
            // Conversión del descuento a BigDecimal y multiplicación correcta
            BigDecimal multiplicador = BigDecimal.valueOf(1.0 - porcentajeDescuento);
            BigDecimal precioConDescuento = precioBaseActividad.multiply(multiplicador);

            Reserva reserva = new Reserva();
            reserva.setTurno(turno);
            reserva.setCliente(cliente);
            reserva.setCosto(precioConDescuento); // <-- Cada reserva nace con SU precio rebajado guardado
            reserva.setEstadoPago(EstadoPago.NO_PAGO); // Nacen sin pagar para ir a Mercado Pago juntas
            
            reservaRepository.save(reserva);
        }

        return "Pack de " + turnosAAsignar.size() + " clases reservado con éxito.";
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
    
}