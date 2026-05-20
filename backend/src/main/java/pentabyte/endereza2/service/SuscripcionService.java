package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ConfirmarSuscripcionDTO;
import pentabyte.endereza2.dto.SuscripcionDraftDTO;
import pentabyte.endereza2.dto.TurnoDosDTO;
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
        
        List<LocalDate> fechasIdeales = new ArrayList<>();
        LocalDate diaAux = mesDestino.atDay(1);
        
     // Buscamos el primer día del mes que coincida con el día de la semana del turno base
        while (diaAux.getDayOfWeek() != turnoBase.getFechaHora().getDayOfWeek()) {
            diaAux = diaAux.plusDays(1);
        }
        // Sumamos todas las fechas de ese día en el mes
        while (diaAux.getMonth() == mesDestino.getMonth()) {
            fechasIdeales.add(diaAux);
            diaAux = diaAux.plusWeeks(1);
        }

        // REGLA 3: Clasificamos (Habituales encontrados vs. Ausencias)
        List<Turno> habituales = new ArrayList<>();
        List<LocalDate> fechasAusentes = new ArrayList<>();
        
        for (LocalDate fechaIdeal : fechasIdeales) {
            Optional<Turno> turnoEncontrado = turnosMismaActividad.stream()
                    .filter(t -> t.getFechaHora().toLocalDate().equals(fechaIdeal))
                    .filter(t -> t.getFechaHora().toLocalTime().equals(turnoBase.getFechaHora().toLocalTime()))
                    .findFirst();
                    
            if (turnoEncontrado.isPresent()) {
                habituales.add(turnoEncontrado.get());
            } else {
                fechasAusentes.add(fechaIdeal);
            }
        }
        
        // Guardamos los habituales que sí existen
        draft.setTurnosDisponibles(habituales.stream().filter(t -> t.getCupo() > 0).map(TurnoDosDTO::new).toList());
        draft.setTurnosSinCupo(habituales.stream().filter(t -> t.getCupo() <= 0).map(TurnoDosDTO::new).toList());
        
        // REGLA 4: Si hay ausencias, buscamos alternativas en la MISMA SEMANA
        List<Turno> alternativas = new ArrayList<>();
        List<String> avisos = new ArrayList<>();
        
        for (LocalDate fechaAusente : fechasAusentes) {
            // Determinamos el Lunes y el Domingo de la semana de la ausencia
            LocalDate inicioSemana = fechaAusente.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate finSemana = fechaAusente.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            
            List<Turno> altsParaEstaSemana = turnosMismaActividad.stream()
                    .filter(t -> t.getCupo() > 0)
                    // Que caigan dentro de esa semana
                    .filter(t -> !t.getFechaHora().toLocalDate().isBefore(inicioSemana) && !t.getFechaHora().toLocalDate().isAfter(finSemana))
                    // Que no sean los habituales que ya listamos
                    .filter(t -> !habituales.contains(t)) 
                    .toList();
                    
            alternativas.addAll(altsParaEstaSemana);
            
            avisos.add("El día " + fechaAusente + " no hay clase programada. Se sugieren alternativas en esa misma semana.");
        }
        
        // Limpiamos duplicados en las alternativas por si dos ausencias caen en semanas superpuestas
        draft.setOpcionesAlternativas(alternativas.stream().distinct().map(TurnoDosDTO::new).toList());
        
        // Opcional: Podrías agregar un campo en tu SuscripcionDraftDTO para mandar los mensajes al frontend
        // draft.setMensajesInformativos(avisos);
        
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
