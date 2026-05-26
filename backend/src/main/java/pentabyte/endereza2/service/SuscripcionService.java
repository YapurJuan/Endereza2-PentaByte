package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
import pentabyte.endereza2.enums.EstadoListaEspera;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.CancelacionRepository;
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
    private final CancelacionRepository cancelacionRepository;
    private final ReservaService reservaService;
    
    public SuscripcionService(TurnoRepository turnoRepository, 
                              SuscripcionRepository suscripcionRepository,
                              ReservaRepository reservaRepository, 
                              ListaEsperaRepository listaEsperaRepository,
                              ClienteRepository clienteRepository,
                              ReservaService reservaService,
                              CancelacionRepository cancelacionRepository) {
        this.turnoRepository = turnoRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.reservaRepository = reservaRepository;
        this.listaEsperaRepository = listaEsperaRepository;
        this.clienteRepository = clienteRepository;
        this.cancelacionRepository = cancelacionRepository;
        this.reservaService = reservaService;
    }

    public SuscripcionDraftDTO simularSuscripcionMensual(Long turnoBaseId) {
        Turno turnoBase = turnoRepository.findById(turnoBaseId)
                .orElseThrow(() -> new RuntimeException("Turno base no encontrado"));
        
        LocalDate hoy = LocalDate.now();
        YearMonth mesDestino = (hoy.getDayOfMonth() > 10) ? YearMonth.now().plusMonths(1) : YearMonth.now();
        
        LocalDateTime inicioMes = mesDestino.atDay(1).atStartOfDay();
        LocalDateTime finMes = mesDestino.atEndOfMonth().atTime(23, 59, 59);
        
        List<Turno> habituales = turnoRepository.findByGroupIdAndActivoTrueAndFechaHoraBetween(
                turnoBase.getGroupId(), inicioMes, finMes);
        
        SuscripcionDraftDTO draft = new SuscripcionDraftDTO();
        draft.setMesNombre(mesDestino.getMonth().name());
        draft.setMesNumero(mesDestino.getMonthValue());
        draft.setCostoClaseSuscripcion(turnoBase.getActividad().getCostoSuscripcion());
        
        // Calculamos las fechas ideales exactas
        List<LocalDate> fechasIdeales = new ArrayList<>();
        LocalDate diaAux = mesDestino.atDay(1);
        while (diaAux.getDayOfWeek() != turnoBase.getFechaHora().getDayOfWeek()) {
            diaAux = diaAux.plusDays(1);
        }
        while (diaAux.getMonth() == mesDestino.getMonth()) {
            fechasIdeales.add(diaAux);
            diaAux = diaAux.plusWeeks(1);
        }

        List<LocalDate> fechasAusentes = new ArrayList<>();
        for (LocalDate fechaIdeal : fechasIdeales) {
            boolean existe = habituales.stream()
                    .anyMatch(t -> t.getFechaHora().toLocalDate().equals(fechaIdeal));
            if (!existe) {
                fechasAusentes.add(fechaIdeal);
            }
        }
        
        // VITAL: Usamos el método que IGNORA las reservas PENDIENTES
        draft.setTurnosDisponibles(habituales.stream()
                .filter(t -> reservaRepository.countByTurnoIdAndActivoTrueAndPendienteFalse(t.getId()) < t.getCupo())
                .map(TurnoDosDTO::new).toList());

        draft.setTurnosSinCupo(habituales.stream()
                .filter(t -> reservaRepository.countByTurnoIdAndActivoTrueAndPendienteFalse(t.getId()) >= t.getCupo())
                .map(TurnoDosDTO::new).toList());
        
        List<Turno> alternativas = new ArrayList<>();
        if (!fechasAusentes.isEmpty()) {
            List<Turno> turnosMismaActividad = turnoRepository.findByActividadIdAndActivoTrueAndFechaHoraBetween(
                    turnoBase.getActividad().getId(), inicioMes, finMes);
            
            for (LocalDate fechaAusente : fechasAusentes) {
                LocalDate inicioSemana = fechaAusente.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate finSemana = fechaAusente.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
                
                List<Turno> altsParaEstaSemana = turnosMismaActividad.stream()
                        // VITAL: Ignorar pendientes en las alternativas también
                        .filter(t -> reservaRepository.countByTurnoIdAndActivoTrueAndPendienteFalse(t.getId()) < t.getCupo()) 
                        .filter(t -> !t.getFechaHora().toLocalDate().isBefore(inicioSemana) && !t.getFechaHora().toLocalDate().isAfter(finSemana))
                        .filter(t -> !habituales.contains(t)) 
                        .toList();
                        
                alternativas.addAll(altsParaEstaSemana);
            }
        }
        
        draft.setOpcionesAlternativas(alternativas.stream().distinct().map(TurnoDosDTO::new).toList());
        return draft;
    }

    // ====================================================================================
    // 2. CONFIRMADOR DE SUSCRIPCIÓN (Lógica estricta y Costo $0)
    // ====================================================================================
    @Transactional
    public Map<String, Object> confirmarSuscripcionMensual(ConfirmarSuscripcionDTO orden, String dni) {
        Cliente cliente = clienteRepository.findByPersonaDni(dni).orElseThrow();
        
        Long idTurnoReferencia = orden.getTurnosAReservarIds().isEmpty() ? 
                                 orden.getTurnosListaEsperaIds().get(0) : 
                                 orden.getTurnosAReservarIds().get(0);
                                 
        Turno turnoBase = turnoRepository.findById(idTurnoReferencia).orElseThrow();
        BigDecimal costoMensual = turnoBase.getActividad().getCostoSuscripcion();

        // ----------------------------------------------------------------------------------
        // RECICLAJE DE SUSCRIPCIÓN PENDIENTE
        // ¿Ya había intentado suscribirse a esta actividad y lo dejó abandonado?
        // ----------------------------------------------------------------------------------
        // Necesitás agregar este método a tu SuscripcionRepository: 
        // Optional<Suscripcion> findByClienteIdAndTurnoActividadIdAndPendienteTrue(Long clienteId, Long actividadId);
        
        Optional<Suscripcion> suscripcionAbandonada = suscripcionRepository
                .findByClienteIdAndTurnoActividadIdAndPendienteTrue(cliente.getId(), turnoBase.getActividad().getId());

        Suscripcion suscripcion;
        if (suscripcionAbandonada.isPresent()) {
            suscripcion = suscripcionAbandonada.get();
            System.out.println("♻️ Reciclando Suscripción pendiente ID: " + suscripcion.getId());
            
            // Como las fechas/turnos elegidos ahora pueden ser distintos a los del borrador viejo,
            // tenemos que VACIAR las reservas y listas de espera hijas atadas a ese borrador
            // (Asegurate de tener métodos de delete por suscripcionId en los repositorios correspondientes)
            reservaRepository.deleteBySuscripcionId(suscripcion.getId());
            listaEsperaRepository.deleteBySuscripcionId(suscripcion.getId());
            
            // Vaciamos la lista en memoria por si acaso
            suscripcion.getReservas().clear(); 
        } else {
            suscripcion = new Suscripcion();
            suscripcion.setCliente(cliente);
            suscripcion.setTurno(turnoBase); 
        }

        suscripcion.setFechaInicio(LocalDateTime.now()); 
        suscripcion.setCosto(costoMensual);
        suscripcion.setEstadoPago(EstadoPago.NO_PAGO);
        
        // ¡VITAL! Nace o se mantiene como fantasma inactiva
        suscripcion.setPendiente(true); 
        suscripcion.setActivo(false);
        
        suscripcion = suscripcionRepository.save(suscripcion); // Guardamos para generar ID
        
        // ----------------------------------------------------------------------------------
        // CONTROL DE 1 ACCIÓN POR SEMANA 
        // ----------------------------------------------------------------------------------
        Set<LocalDate> semanasOcupadas = new HashSet<>();

        // Procesamos RESERVAS HIJAS (Nacen Fantasmas también)
        for (Long turnoId : orden.getTurnosAReservarIds()) {
            Turno t = turnoRepository.findById(turnoId).orElseThrow();
            
            LocalDate lunesDeEstaSemana = t.getFechaHora().toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            if (!semanasOcupadas.add(lunesDeEstaSemana)) {
                throw new RuntimeException("Error: Estás intentando tomar más de un turno para la semana del " + lunesDeEstaSemana);
            }
            
            long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrueAndPendienteFalse(t.getId());
            if (cuposUsados >= t.getCupo()) {
                throw new RuntimeException("El turno con ID " + t.getId() + " ya no tiene cupos disponibles.");
            }
            
            Reserva reserva = new Reserva();
            reserva.setTurno(t);
            reserva.setCliente(cliente);
            reserva.setSuscripcion(suscripcion);
            
            reserva.setCosto(BigDecimal.ZERO);
            reserva.setEstadoPago(EstadoPago.PAGO); 
            reserva.setAsistencia(false);
            
            // FANTASMAS: Dependen de que papá Suscripción se pague para volverse activas
            reserva.setPendiente(true); 
            reserva.setActivo(false); 
            
            suscripcion.getReservas().add(reserva);
            reservaRepository.save(reserva);
        }
        
        // Procesamos LISTA DE ESPERA (También nacen Fantasmas)
        for (Long turnoId : orden.getTurnosListaEsperaIds()) {
            Turno t = turnoRepository.findById(turnoId).orElseThrow();
            
            LocalDate lunesDeEstaSemana = t.getFechaHora().toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            if (!semanasOcupadas.add(lunesDeEstaSemana)) {
                throw new RuntimeException("Error: No podés entrar en lista de espera si ya elegiste un turno para la semana del " + lunesDeEstaSemana);
            }
            
            ListaEspera espera = new ListaEspera();
            espera.setTurno(t);
            espera.setCliente(cliente);
            espera.setSuscripcion(suscripcion);
            espera.setFechaHora(LocalDateTime.now());
            // TODO: Si tu ListaEspera tiene atributo pendiente/activo, setealo a fantasma acá.
            // Si no tiene, el EstadoListaEspera.PENDIENTE_PAGO podría ser útil, o dejarlo así y limpiarlo en el cron.
            espera.setEstado(EstadoListaEspera.PENDIENTE); 
            
            listaEsperaRepository.save(espera);
        }
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Suscripción lista. Aguardando pago de seña.");
        respuesta.put("suscripcionId", suscripcion.getId()); 
        
        return respuesta;
    }
    @Transactional
    public Map<String, Object> cancelarSuscripcionCompleta(Long suscripcionId, String dni) {
        
        // 1. Validaciones iniciales
        Suscripcion suscripcion = suscripcionRepository.findById(suscripcionId)
                .orElseThrow(() -> new RuntimeException("Suscripción no encontrada con ID: " + suscripcionId));

        if (!suscripcion.getCliente().getPersona().getDni().equals(dni)) {
            throw new RuntimeException("Acceso denegado: No tienes permiso para cancelar esta suscripción.");
        }

        if (!suscripcion.isActivo()) {
            throw new RuntimeException("Esta suscripción ya se encuentra cancelada.");
        }

        // 2. Desactivar el contrato padre
        suscripcion.setActivo(false);
        suscripcionRepository.save(suscripcion);

        LocalDateTime ahora = LocalDateTime.now();
        int clasesFuturasLiberadas = 0;

        // 3. Liberar Reservas Hijas (Solo las futuras)
        List<Reserva> reservasHijas = reservaRepository.findBySuscripcionId(suscripcionId);
        for (Reserva reserva : reservasHijas) {
            // Solo cancelamos las que no hayan pasado todavía
            if (reserva.isActivo() && reserva.getTurno().getFechaHora().isAfter(ahora)) {
                reserva.setActivo(false);
                reservaRepository.save(reserva);
                clasesFuturasLiberadas++;

                // Usamos el método público del ReservaService para que la lista de espera avance
                reservaService.gestionarListaEsperaOCupo(reserva.getTurno());
            }
        }

        // 4. Limpiar sus posiciones en Lista de Espera (si estaba esperando algún turno en particular)
        List<ListaEspera> listasEsperaAsociadas = listaEsperaRepository.findBySuscripcionId(suscripcionId);
        for (ListaEspera espera : listasEsperaAsociadas) {
            if (espera.getEstado() == EstadoListaEspera.PENDIENTE) {
                espera.setEstado(EstadoListaEspera.CANCELADO);
                listaEsperaRepository.save(espera);
            }
        }

        // 5. Registrar UN ÚNICO evento de cancelación para auditoría
        pentabyte.endereza2.entity.Cancelacion cancelacionSuscripcion = new pentabyte.endereza2.entity.Cancelacion();
        cancelacionSuscripcion.setFecha(ahora);
        cancelacionSuscripcion.setCliente(suscripcion.getCliente());
        cancelacionSuscripcion.setSuscripcion(suscripcion); // Guardamos la referencia al padre
        cancelacionSuscripcion.setUtilizada(false);
        cancelacionSuscripcion.setCredito(false); // Las suscripciones no dan crédito al cancelar
        
        cancelacionRepository.save(cancelacionSuscripcion);

        // 6. Respuesta final (Sin lógicas de penalización)
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Suscripción cancelada exitosamente. Se han liberado " + clasesFuturasLiberadas + " turnos futuros.");
        respuesta.put("suscripcionId", suscripcionId);
        
        return respuesta;
    }
}
