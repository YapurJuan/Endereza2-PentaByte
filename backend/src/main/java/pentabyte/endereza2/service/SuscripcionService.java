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
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.dto.SubsDetalles;
import pentabyte.endereza2.enums.EstadoPago;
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
        
        // ¡MAGIA PURA! Traemos solo los habituales usando el group_id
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

        // Detectamos ausencias (feriados, cancelaciones del profe)
        List<LocalDate> fechasAusentes = new ArrayList<>();
        for (LocalDate fechaIdeal : fechasIdeales) {
            boolean existe = habituales.stream()
                    .anyMatch(t -> t.getFechaHora().toLocalDate().equals(fechaIdeal));
            if (!existe) {
                fechasAusentes.add(fechaIdeal);
            }
        }
        
        draft.setTurnosDisponibles(habituales.stream()
                .filter(t -> reservaRepository.countByTurnoIdAndActivoTrue(t.getId()) < t.getCupo())
                .map(TurnoDosDTO::new).toList());

        draft.setTurnosSinCupo(habituales.stream()
                .filter(t -> reservaRepository.countByTurnoIdAndActivoTrue(t.getId()) >= t.getCupo())
                .map(TurnoDosDTO::new).toList());
        
        // Buscamos alternativas SOLO para las semanas donde hay ausencias
        List<Turno> alternativas = new ArrayList<>();
        if (!fechasAusentes.isEmpty()) {
            // Necesitamos traer los de la misma actividad para ofrecer reemplazos
            List<Turno> turnosMismaActividad = turnoRepository.findByActividadIdAndActivoTrueAndFechaHoraBetween(
                    turnoBase.getActividad().getId(), inicioMes, finMes);
            
            for (LocalDate fechaAusente : fechasAusentes) {
                LocalDate inicioSemana = fechaAusente.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate finSemana = fechaAusente.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
                
                List<Turno> altsParaEstaSemana = turnosMismaActividad.stream()
                        .filter(t -> reservaRepository.countByTurnoIdAndActivoTrue(t.getId()) < t.getCupo()) // <-- El cambio está acá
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
    public Map<String, Object> confirmarSuscripcionMensual(ConfirmarSuscripcionDTO orden) {
        Cliente cliente = clienteRepository.findById(1L).orElseThrow(); // Asumo que 1L es temporal por tu sesión
        
        // 1. Extraemos el turno base de la orden (puede ser el primero a reservar o a esperar)
        Long idTurnoReferencia = orden.getTurnosAReservarIds().isEmpty() ? 
                                 orden.getTurnosListaEsperaIds().get(0) : 
                                 orden.getTurnosAReservarIds().get(0);
                                 
        Turno turnoBase = turnoRepository.findById(idTurnoReferencia).orElseThrow();
        BigDecimal costoMensual = turnoBase.getActividad().getCostoSuscripcion();

        // 2. Creamos la Suscripción y le cargamos el COSTO TOTAL
        Suscripcion suscripcion = new Suscripcion();
        suscripcion.setCliente(cliente);
        suscripcion.setTurno(turnoBase); // Opcional, pero bueno para saber de qué es la suscripción
        suscripcion.setFechaInicio(LocalDateTime.now()); 
        suscripcion.setCosto(costoMensual); // EL PADRE LLEVA LA DEUDA
        suscripcion.setEstadoPago(EstadoPago.NO_PAGO);
        suscripcionRepository.save(suscripcion);
        
        // 3. VALIDACIÓN ESTRICTA: Control de 1 acción por semana (Evita acaparamiento)
        Set<LocalDate> semanasOcupadas = new HashSet<>();

        // Procesamos RESERVAS (Habituales o Alternativas, es lo mismo)
        for (Long turnoId : orden.getTurnosAReservarIds()) {
            Turno t = turnoRepository.findById(turnoId).orElseThrow();
            
            // Validamos que no intente ocupar más de un turno en la misma semana
            LocalDate lunesDeEstaSemana = t.getFechaHora().toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            if (!semanasOcupadas.add(lunesDeEstaSemana)) {
                throw new RuntimeException("Error: Estás intentando tomar más de un turno para la semana del " + lunesDeEstaSemana);
            }
            
            long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrue(t.getId());
            if (cuposUsados >= t.getCupo()) {
                throw new RuntimeException("El turno con ID " + t.getId() + " ya no tiene cupos disponibles.");
            }
            
            Reserva reserva = new Reserva();
            reserva.setTurno(t);
            reserva.setCliente(cliente);
            reserva.setSuscripcion(suscripcion);
            
            // MAGIA: Las reservas hijas valen 0
            reserva.setCosto(BigDecimal.ZERO);
            reserva.setEstadoPago(EstadoPago.PAGO); // Como valen 0, nacen "pagas" operativamente
            
            suscripcion.getReservas().add(reserva);
            reservaRepository.save(reserva);
            
           
        }
        
        // Procesamos LISTA DE ESPERA
        for (Long turnoId : orden.getTurnosListaEsperaIds()) {
            Turno t = turnoRepository.findById(turnoId).orElseThrow();
            
            // Validamos que no se anote en lista de espera si ya eligió una alternativa para esta semana
            LocalDate lunesDeEstaSemana = t.getFechaHora().toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            if (!semanasOcupadas.add(lunesDeEstaSemana)) {
                throw new RuntimeException("Error: No podés entrar en lista de espera si ya elegiste un turno (o alternativa) para la semana del " + lunesDeEstaSemana);
            }
            
            ListaEspera espera = new ListaEspera();
            espera.setTurno(t);
            espera.setCliente(cliente);
            // La magia de la relación que descubriste
            espera.setSuscripcion(suscripcion); 
            
            listaEsperaRepository.save(espera);
        }
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Suscripción creada con éxito.");
        respuesta.put("suscripcionId", suscripcion.getId()); 
        
        return respuesta;
    }
    public List<SubsDetalles> armarListaSubs(String dni){
        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con DNI: " + dni));
        List<Suscripcion> listaSuscripciones = suscripcionRepository.findByClienteIdAndActivoTrue(cliente.getId());       
        return listaSuscripciones.stream().map(sub -> { 
                SubsDetalles detalleSub = new SubsDetalles();
                detalleSub.setId(sub.getId());
                detalleSub.setFechaInicio(sub.getFechaInicio());
                detalleSub.setActividad(sub.getTurno().getActividad().getNombre());
                detalleSub.setCosto(sub.getCosto());
                detalleSub.setEstadoPago(sub.getEstadoPago());
                detalleSub.setHoraTurno(sub.getTurno().getFechaHora());
                detalleSub.setSala(sub.getTurno().getSala().getNombre());    
                return detalleSub;
                }).toList();
              
    }
}
