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

import pentabyte.endereza2.dto.CancelacionRequestDTO;
import pentabyte.endereza2.dto.ConfirmarSuscripcionDTO;
import pentabyte.endereza2.dto.GenericResponseDTO;
import pentabyte.endereza2.dto.SuscripcionDraftDTO;
import pentabyte.endereza2.dto.TurnoDosDTO;
import pentabyte.endereza2.dto.SubsDetalles;

import pentabyte.endereza2.entity.Cancelacion;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.ListaEspera;
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Suscripcion;
import pentabyte.endereza2.entity.Turno;

import pentabyte.endereza2.enums.EstadoListaEspera;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.enums.TipoReembolso;

import pentabyte.endereza2.repository.CancelacionRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.TurnoRepository;

import pentabyte.endereza2.service.EmailService;

@Service
public class SuscripcionService {
	private final TurnoRepository turnoRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final ReservaRepository reservaRepository;
    private final ListaEsperaRepository listaEsperaRepository;
    private final ClienteRepository clienteRepository;
    private final CancelacionRepository cancelacionRepository;
    private final ReservaService reservaService;
    private final ReembolsoRepository reembolsoRepository;
    private final EmailService emailService;
    
    public SuscripcionService(TurnoRepository turnoRepository, 
                              SuscripcionRepository suscripcionRepository,
                              ReservaRepository reservaRepository, 
                              ListaEsperaRepository listaEsperaRepository,
                              ClienteRepository clienteRepository,
                              ReservaService reservaService,
                              CancelacionRepository cancelacionRepository,
                              ReembolsoRepository reembolsoRepository,
                              EmailService emailService) {
        this.turnoRepository = turnoRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.reservaRepository = reservaRepository;
        this.listaEsperaRepository = listaEsperaRepository;
        this.clienteRepository = clienteRepository;
        this.cancelacionRepository = cancelacionRepository;
        this.reservaService = reservaService;
        this.reembolsoRepository = reembolsoRepository;
        this.emailService = emailService;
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

        // Calculamos el mes objetivo ANTES de hacer nada
        LocalDateTime fechaTurno = turnoBase.getFechaHora();
        LocalDateTime inicioDelMes = fechaTurno.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        // ====================================================================================
        // BARRERA DE SEGURIDAD: ¿Ya tiene este abono comprado para este mes?
        // ====================================================================================
        boolean yaTieneSuscripcion = suscripcionRepository
                .existsByClienteIdAndTurnoActividadIdAndFechaInicioAndPendienteFalseAndActivoTrue(
                        cliente.getId(), turnoBase.getActividad().getId(), inicioDelMes);

        if (yaTieneSuscripcion) {
            throw new RuntimeException("Ya posees un abono mensual para esta actividad en este mes. Dirígete a tu Historial para gestionarlo o abonar saldos pendientes.");
        }

        // ----------------------------------------------------------------------------------
        // RECICLAJE DE SUSCRIPCIÓN PENDIENTE (Borradores abandonados)
        // ----------------------------------------------------------------------------------
        Optional<Suscripcion> suscripcionAbandonada = suscripcionRepository
                .findByClienteIdAndTurnoActividadIdAndPendienteTrue(cliente.getId(), turnoBase.getActividad().getId());

        Suscripcion suscripcion;
        if (suscripcionAbandonada.isPresent()) {
            suscripcion = suscripcionAbandonada.get();
            System.out.println("♻️ Reciclando Suscripción pendiente ID: " + suscripcion.getId());
            
            reservaRepository.deleteBySuscripcionId(suscripcion.getId());
            listaEsperaRepository.deleteBySuscripcionId(suscripcion.getId());
            
            suscripcion.getReservas().clear(); 
        } else {
            suscripcion = new Suscripcion();
            suscripcion.setCliente(cliente);
            suscripcion.setTurno(turnoBase); 
        }

        // ----------------------------------------------------------------------------------
        // CONFIGURACIÓN DE FECHAS Y ESTADO
        // ----------------------------------------------------------------------------------
        suscripcion.setFechaCreacion(LocalDateTime.now());
        suscripcion.setFechaInicio(inicioDelMes); 

        suscripcion.setCosto(costoMensual);
        suscripcion.setEstadoPago(EstadoPago.NO_PAGO);
        
        // Nace pendiente de pago, pero ACTIVA (no cancelada)
        suscripcion.setPendiente(true); 
        suscripcion.setActivo(true);
        
        suscripcion = suscripcionRepository.save(suscripcion);
        
        // ----------------------------------------------------------------------------------
        // CONTROL DE 1 ACCIÓN POR SEMANA 
        // ----------------------------------------------------------------------------------
        Set<LocalDate> semanasOcupadas = new HashSet<>();

        // Procesamos RESERVAS HIJAS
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
            
            reserva.setPendiente(true); 
            reserva.setActivo(true); 
            
            suscripcion.getReservas().add(reserva);
            reservaRepository.save(reserva);
        }
        
        // Procesamos LISTA DE ESPERA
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
            espera.setEstado(EstadoListaEspera.PENDIENTE); 
            
            listaEsperaRepository.save(espera);
        }
        
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Suscripción lista. Aguardando pago.");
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
                detalleSub.setActivo(sub.isActivo());
                detalleSub.setPendiente(sub.isPendiente());
                return detalleSub;
                }).toList();
    }
              
    @Transactional
    public Map<String, Object> cancelarSuscripcionCompleta(CancelacionRequestDTO request, String dni) {
        Long suscripcionId = request.getIdTarget();
        
        Suscripcion suscripcion = suscripcionRepository.findById(suscripcionId)
                .orElseThrow(() -> new RuntimeException("Suscripción no encontrada con ID: " + suscripcionId));

        if (!suscripcion.getCliente().getPersona().getDni().equals(dni)) {
            throw new RuntimeException("Acceso denegado: No tienes permiso para cancelar esta suscripción.");
        }
        if (!suscripcion.isActivo()) {
            throw new RuntimeException("Esta suscripción ya se encuentra cancelada.");
        }

        LocalDateTime ahora = LocalDateTime.now();

        // ----------------------------------------------------------------------------------
        // 🧮 CÁLCULO DE ANTICIPACIÓN (Contra la clase más próxima a comenzar)
        // ----------------------------------------------------------------------------------
        List<Reserva> reservasHijas = reservaRepository.findBySuscripcionId(suscripcionId);
        
        // Buscamos cuál es la fecha del turno activo más cercano en el futuro
        Optional<LocalDateTime> proximaClaseFecha = reservasHijas.stream()
                .filter(Reserva::isActivo)
                .map(r -> r.getTurno().getFechaHora())
                .filter(fecha -> fecha.isAfter(ahora))
                .min(LocalDateTime::compareTo);

        boolean conAnticipacion = false;
        if (proximaClaseFecha.isPresent()) {
            long horasRestantes = java.time.Duration.between(ahora, proximaClaseFecha.get()).toHours();
            conAnticipacion = horasRestantes >= 48; // 👈 Validamos las 48 horas obligatorias
        }

        // ----------------------------------------------------------------------------------
        // 🛠️ PROCESO DE BAJA (Apagar padre, hijos y listas de espera)
        // ----------------------------------------------------------------------------------
        suscripcion.setActivo(false);
        suscripcionRepository.save(suscripcion);

        int clasesLiberadas = 0;
        for (Reserva reserva : reservasHijas) {
            if (reserva.isActivo() && reserva.getTurno().getFechaHora().isAfter(ahora)) {
                reserva.setActivo(false);
                reservaRepository.save(reserva);
                clasesLiberadas++;

                reservaService.gestionarListaEsperaOCupo(reserva.getTurno());
            }
        }

        List<ListaEspera> listasEsperaAsociadas = listaEsperaRepository.findBySuscripcionId(suscripcionId);
        for (ListaEspera espera : listasEsperaAsociadas) {
            if (espera.getEstado() == EstadoListaEspera.PENDIENTE) {
                espera.setEstado(EstadoListaEspera.CANCELADO);
                listaEsperaRepository.save(espera);
            }
        }

        // Guardamos el registro de la cancelación en el historial de auditoría (Sin penalizar)
        Cancelacion cancelacionSuscripcion = new Cancelacion();
        cancelacionSuscripcion.setFecha(ahora);
        cancelacionSuscripcion.setCliente(suscripcion.getCliente());
        cancelacionSuscripcion.setSuscripcion(suscripcion);
        cancelacionSuscripcion.setUtilizada(false);
        cancelacionSuscripcion.setCredito(request.getTipoCompensacion() == TipoReembolso.CREDITO);
        cancelacionRepository.save(cancelacionSuscripcion);

        // ----------------------------------------------------------------------------------
        // 💰 APLICACIÓN DE COMPENSACIONES SEGÚN ANTICIPACIÓN Y ESTADO DE PAGO
        // ----------------------------------------------------------------------------------
        String mensajeRespuesta = "Suscripción cancelada exitosamente. Se liberaron " + clasesLiberadas + " turnos futuros.";
        TipoReembolso tipo = request.getTipoCompensacion();
        EstadoPago estadoPago = suscripcion.getEstadoPago();

        if (conAnticipacion) {
            boolean estaPagoCompleto = (EstadoPago.PAGO == estadoPago);
            boolean estaSeniado = (EstadoPago.SENIADO == estadoPago);

            if (TipoReembolso.CREDITO == tipo && estaPagoCompleto) {
                // Generamos crédito si pagó la totalidad
                Reembolso reembolso = new Reembolso();
                reembolso.setSuscripcion(suscripcion);
                reembolso.setTipoReembolso(TipoReembolso.CREDITO);
                reembolso.setUtilizado(false);
                reembolsoRepository.save(reembolso);
                mensajeRespuesta += " Se te ha otorgado un Crédito a favor de la suscripción.";

            } else if (TipoReembolso.DINERO == tipo && (estaPagoCompleto || estaSeniado)) {
                // Generamos devolución monetaria si pagó todo o la seña
                Reembolso reembolso = new Reembolso();
                reembolso.setSuscripcion(suscripcion);
                reembolso.setTipoReembolso(TipoReembolso.DINERO);
                reembolso.setUtilizado(false);
                reembolsoRepository.save(reembolso);
                mensajeRespuesta += " Tu solicitud de reembolso monetario quedó registrada y pendiente de aprobación.";
                this.emailService.notificarReembolsoDineroSuscripcion(suscripcion, estaPagoCompleto);
            } else {
                // Eligió SIN_REEMBOLSO o no cumplía con los estados de pago requeridos
                mensajeRespuesta += " No se otorgará ninguna devolución por condiciones de pago o elección propia.";
            }
        } else {
            // Fuera de término (< 48 horas)
            mensajeRespuesta += " Cancelación registrada fuera de término (menos de 48 hs para la próxima clase). No se otorgan devoluciones ni créditos.";
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", mensajeRespuesta);
        respuesta.put("suscripcionId", suscripcionId);
        
        return respuesta;
    }

    // =================================================================================
    // 5. REGISTRO DE ASISTENCIA(Suscripciones y Turnos individuales)
    // =================================================================================
    @Transactional
    public GenericResponseDTO registrarAsistencia(String dni, Long reservaId) {
        // 1. Validar que el cliente exista (Aplica para todos los escenarios)
        Optional<Cliente> clienteOpt = clienteRepository.findByPersonaDni(dni);
        if (clienteOpt.isEmpty()) {
            return GenericResponseDTO.error("El cliente no posee un turno para una actividad en el horario actual");
        }
        Cliente cliente = clienteOpt.get();

        LocalDateTime ahora = LocalDateTime.now();
        Reserva reserva = null;

        // 2. Buscar la reserva dependiendo de los datos que llegaron
        if (reservaId != null) {
            // CASO A: QR Dinamico (Viene con ID de reserva)
            Optional<Reserva> reservaOpt = reservaRepository.findById(reservaId);
            
            if (reservaOpt.isPresent() && reservaOpt.get().isActivo()) {
                Reserva resTemp = reservaOpt.get();
                // Validamos que el DNI del QR coincida con el dueño y que esté en horario
                if (resTemp.getCliente().getId().equals(cliente.getId())) {
                    LocalDateTime inicioClase = resTemp.getTurno().getFechaHora();
                    if (ahora.isAfter(inicioClase.minusMinutes(30)) && ahora.isBefore(inicioClase.plusMinutes(30))) {
                        reserva = resTemp;
                    }
                }
            }
        } else {
            // CASO B: QR Estático de Suscripción (Solo viene el DNI, reservaId es null)
            // Buscamos automáticamente si tiene alguna reserva para este momento
            Optional<Reserva> reservaActualOpt = reservaRepository
                .findFirstByClienteIdAndActivoTrueAndTurno_FechaHoraBetween(
                    cliente.getId(), 
                    ahora.minusMinutes(30), 
                    ahora.plusMinutes(30)
                );
            if (reservaActualOpt.isPresent()) {
                reserva = reservaActualOpt.get();
            }
        }

        // 3. ESCENARIO 3 (Criterio de Aceptación): No se encontró turno válido
        if (reserva == null) {
            return GenericResponseDTO.error("El cliente no posee un turno para una actividad en el horario actual");
        }

        // 4. ESCENARIO 2 (Criterio de Aceptación): Validación de pago y período de gracia
        if (reserva.getEstadoPago() != EstadoPago.PAGO) {
            boolean esReservaDeSuscripcion = reserva.getSuscripcion() != null;
            int diaDelMes = ahora.getDayOfMonth();

            // Período de gracia del 1 al 10 exclusivo para suscripciones
            if (esReservaDeSuscripcion && diaDelMes <= 10) {
                reserva.setAsistencia(true);
                reservaRepository.save(reserva);
                return GenericResponseDTO.success("Se registró la asistencia. (Aviso: El cliente tiene el pago pendiente del mes en curso)");
            }
            
            return GenericResponseDTO.error("Pago pendiente, no se registró la asistencia");
        }

        // 5. ESCENARIO 1 (Criterio de Aceptación): Registro exitoso
        reserva.setAsistencia(true);
        reservaRepository.save(reserva);
        
        return GenericResponseDTO.success("Se registró la asistencia");
    }
}
