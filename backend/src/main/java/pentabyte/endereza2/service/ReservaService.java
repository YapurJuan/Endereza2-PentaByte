package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    public Map<String, Object> reservaCliente(Long turnoid, Long clienteId) {
        // 1. Buscar el turno y validar borrado lógico
        Turno turno = turnoRepository.findById(turnoid)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));
                
        if (!turno.getActivo() || !turno.getActividad().isActivo()) {
            throw new RuntimeException("Este turno o actividad ya no se encuentra disponible.");
        }
        
        Actividad actividadActual = turno.getActividad();

        // 1.2 Validar si ya tengo una reserva para este turno
        // OJO: Asegurate de que este método en el Repositorio valide "AndActivoTrue" 
        // o que tengas el @SQLRestriction en la entidad Reserva.
        boolean yaReservado = reservaRepository.existsByTurnoIdAndClienteId(turnoid, clienteId);
        if (yaReservado) {
            throw new RuntimeException("Ya tenés una reserva activa para este turno.");
        }

        // 2. Validar si hay cupos disponibles
        long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrue(turnoid);
        if (cuposUsados >= turno.getCupo()) { 
            throw new RuntimeException("No hay cupos disponibles para este turno.");
        }

        // 3. Buscar al cliente
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 4. Crear la reserva
        Reserva reserva = new Reserva();
        reserva.setTurno(turno);
        reserva.setCliente(cliente);
        reserva.setCosto(actividadActual.getCosto());
        
        Map<String, Object> respuesta = new HashMap<>();

        // 5. Lógica de Reembolsos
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
            
            respuesta.put("mensaje", "Reserva registrada y pagada con crédito a favor.");
        } else {
            reserva.setEstadoPago(EstadoPago.NO_PAGO);
            reservaRepository.save(reserva);
            
            respuesta.put("mensaje", "Reserva registrada con éxito. Pendiente de pago.");
        }
        
        // ¡DEVOLVEMOS EL ID AL FRONTEND!
        respuesta.put("reservaId", reserva.getId());
        return respuesta;
    }
     
    @Transactional
    public Map<String, Object> reservaPackCliente(List<Long> turnosIds, Long clienteId) {
        if (turnosIds == null || turnosIds.size() < 2) {
            throw new RuntimeException("Un pack debe contener al menos 2 turnos");
        }

        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 1. Validar cupos y estado lógico de todos los turnos antes de hacer nada
        List<Turno> turnosAAsignar = new ArrayList<>();
        for (Long id : turnosIds) {
            Turno t = turnoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Turno no encontrado: " + id));
            
            if (!t.getActivo() || !t.getActividad().isActivo()) {
                throw new RuntimeException("El turno " + t.getId() + " ya no se encuentra disponible.");
            }
            
            long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrue(id);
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
            porcentajeDescuento = 0.0;
            Penalizacion p = penalizacionRepository.findByClienteIdAndActivaTrue(clienteId);
            p.setActiva(false);
            p.setFechaFin(LocalDateTime.now());
            penalizacionRepository.save(p);
        } else {
            if (turnosAAsignar.size() == 2) {
                porcentajeDescuento = 0.10; // 10%
            } else if (turnosAAsignar.size() >= 3) {
                porcentajeDescuento = 0.20; // 20%
            }
        }

        // 4. Crear las reservas y RECOLECTAR SUS IDs
        List<Long> idsReservasCreadas = new ArrayList<>();
        BigDecimal multiplicador = BigDecimal.valueOf(1.0 - porcentajeDescuento);

        for (Turno turno : turnosAAsignar) {
            BigDecimal precioBaseActividad = turno.getActividad().getCosto(); 
            BigDecimal precioConDescuento = precioBaseActividad.multiply(multiplicador);

            Reserva reserva = new Reserva();
            reserva.setTurno(turno);
            reserva.setCliente(cliente);
            reserva.setCosto(precioConDescuento); 
            reserva.setEstadoPago(EstadoPago.NO_PAGO); 
            
            reserva = reservaRepository.save(reserva);
            
            // Guardamos el ID recién generado por la base de datos
            idsReservasCreadas.add(reserva.getId());
            

        }

        // 5. Armar la respuesta para Angular
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Pack de " + turnosAAsignar.size() + " clases reservado con éxito.");
        respuesta.put("reservaIds", idsReservasCreadas); // ¡EL FRONTEND AHORA TIENE LOS IDs!

        return respuesta;
    }
    
    public ReservaDetalleDTO obtenerDetallePorId(Long id) {
        // 1. Buscamos la reserva
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada con ID: " + id));

        // Validación de borrado lógico
        if (!reserva.isActivo()) {
            throw new RuntimeException("Esta reserva ha sido cancelada.");
        }

        // 2. Creamos el DTO y empezamos a pasarle los datos
        ReservaDetalleDTO dto = new ReservaDetalleDTO();
        dto.setId(reserva.getId());
        dto.setEstadoPago(reserva.getEstadoPago());

        // 3. Obtenemos datos del turno, actividad y sala 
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
        if (reserva.getEstadoPago() == EstadoPago.PAGO) {
            dto.setQrData("END2-RESERVA-" + reserva.getId());
        } else {
            dto.setQrData(null);
        }

        return dto;
    }

}
/* 
public Lisr<Reserva> getReservas(Long id) throws Exception{
    List<Reserva> reservas = reservaRepository.findByClienteId(id);
    if (reservas == null)
        throw new Exception("No se puedo recuperar las reservas del cliente");
    return reservas;
}
*/

