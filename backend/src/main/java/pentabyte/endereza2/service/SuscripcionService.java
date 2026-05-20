package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ConfirmarSuscripcionDTO;
import pentabyte.endereza2.dto.SuscripcionDraftDTO;
import pentabyte.endereza2.dto.TurnoDTO;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.ListaEspera;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.TurnoRepository;

@Service
public class SuscripcionService {
	private final TurnoRepository turnoRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final ReservaRepository reservaRepository;
    private final ListaEsperaRepository listaEsperaRepository;
    private final ClienteRepository clienteRepository;

    public SuscripcionService(TurnoRepository turnoRepository, 
                              SuscripcionRepository suscripcionRepository,
                              ReservaRepository reservaRepository, 
                              ListaEsperaRepository listaEsperaRepository,
                              ClienteRepository clienteRepository) {
        this.turnoRepository = turnoRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.reservaRepository = reservaRepository;
        this.listaEsperaRepository = listaEsperaRepository;
        this.clienteRepository = clienteRepository;
    }

    public SuscripcionDraftDTO simularSuscripcionMensual(Long turnoBaseId) {
        Turno turnoBase = turnoRepository.findById(turnoBaseId)
                .orElseThrow(() -> new RuntimeException("Turno base no encontrado"));
        
        LocalDate hoy = LocalDate.now();
        YearMonth mesDestino = (hoy.getDayOfMonth() > 10) ? YearMonth.now().plusMonths(1) : YearMonth.now();
        
        LocalDateTime inicioMes = mesDestino.atDay(1).atStartOfDay();
        LocalDateTime finMes = mesDestino.atEndOfMonth().atTime(23, 59, 59);
        
        List<Turno> todosLosTurnosDelMes = turnoRepository.findByFechaHoraBetween(inicioMes, finMes);
        List<Turno> turnosMismaActividad = todosLosTurnosDelMes.stream()
                .filter(t -> t.getActividad().getId().equals(turnoBase.getActividad().getId()))
                .toList();
        
        SuscripcionDraftDTO draft = new SuscripcionDraftDTO();
        draft.setMesNombre(mesDestino.getMonth().name());
        draft.setMesNumero(mesDestino.getMonthValue());
        draft.setCostoClaseSuscripcion(BigDecimal.valueOf(turnoBase.getActividad().getCostoSuscripcion().doubleValue()));
        
        List<Turno> habituales = todosLosTurnosDelMes.stream()
                .filter(t -> t.getFechaHora().getDayOfWeek() == turnoBase.getFechaHora().getDayOfWeek())
                .filter(t -> t.getFechaHora().toLocalTime().equals(turnoBase.getFechaHora().toLocalTime()))
                .toList();
                
        draft.setTurnosDisponibles(habituales.stream().filter(t -> t.getCupo() > 0).map(TurnoDTO::new).toList());
        draft.setTurnosSinCupo(habituales.stream().filter(t -> t.getCupo() <= 0).map(TurnoDTO::new).toList());
        
        draft.setOpcionesAlternativas(todosLosTurnosDelMes.stream()
                .filter(t -> t.getCupo() > 0)
                .filter(t -> !habituales.contains(t))
                .map(TurnoDTO::new).toList());
                
        return draft;
    }

    @Transactional
    public Map<String, Object> confirmarSuscripcionMensual(ConfirmarSuscripcionDTO orden) {
        Cliente cliente = clienteRepository.findById(1L).orElseThrow();
        
        Suscripcion suscripcion = new Suscripcion();
        suscripcion.setCliente(cliente);
        suscripcion.setFechaInicio(LocalDateTime.now()); // Guardamos el instante de creación
        suscripcion.setEstadoPago(EstadoPago.NO_PAGO);
        suscripcionRepository.save(suscripcion);
        
        int reservadas = 0;
        int enEspera = 0;

        for (Long turnoId : orden.getTurnosAReservarIds()) {
            Turno t = turnoRepository.findById(turnoId).orElseThrow();
            if (t.getCupo() <= 0) {
                throw new RuntimeException("El turno con ID " + t.getId() + " ya no tiene cupos.");
            }
            
            Reserva reserva = new Reserva();
            reserva.setTurno(t);
            reserva.setCliente(cliente);
            reserva.setSuscripcion(suscripcion);
            reserva.setCosto(t.getActividad().getCostoSuscripcion());
            reserva.setEstadoPago(EstadoPago.NO_PAGO);
            
            suscripcion.getReservas().add(reserva);
            
            reservaRepository.save(reserva);
            
            t.setCupo(t.getCupo() - 1);
            turnoRepository.save(t);
            reservadas++;
        }
        
        for (Long turnoId : orden.getTurnosListaEsperaIds()) {
            Turno t = turnoRepository.findById(turnoId).orElseThrow();
            
            ListaEspera espera = new ListaEspera();
            espera.setTurno(t);
            espera.setCliente(cliente);
            espera.setPrioridadAlta(true);
            listaEsperaRepository.save(espera);
            enEspera++;
        }
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Suscripción creada con éxito.");
        respuesta.put("suscripcionId", suscripcion.getId()); // ¡Acá está la clave para Angular!
        
        return respuesta;
    }
}
