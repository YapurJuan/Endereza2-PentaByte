package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import pentabyte.endereza2.dto.CancelacionRequestDTO;
import pentabyte.endereza2.dto.GenericResponseDTO;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.dto.ReservaPendiente;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.entity.Cancelacion;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.ListaEspera;
import pentabyte.endereza2.entity.Penalizacion;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoListaEspera;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.enums.TipoReembolso;
import pentabyte.endereza2.repository.CancelacionRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.PenalizacionRepository;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.TurnoRepository;

@Service
public class ReservaService {
    private final ReservaRepository reservaRepository;
    private final TurnoRepository turnoRepository;
    private final ClienteRepository clienteRepository;
    private final PersonaRepository personaRepository;
    private final ReembolsoRepository reembolsoRepository;
    private final PenalizacionRepository penalizacionRepository;
    private final SuscripcionRepository suscripcionRepository;
    private final CancelacionRepository cancelacionRepository;
    private final ListaEsperaRepository listaEsperaRepository;
    private final EmailService emailService;
    
    @Autowired
    public ReservaService(ReservaRepository reservaRepository, TurnoRepository turnoRepository, 
    		ClienteRepository clienteRepository, PersonaRepository personaRepository, 
    		ReembolsoRepository reembolsoRepository, PenalizacionRepository penalizacionRepository,
    		SuscripcionRepository suscripcionRepository, CancelacionRepository cancelacionRepository, 
    		ListaEsperaRepository listaEsperaRepository, EmailService emailService
    		) {
		this.reservaRepository = reservaRepository;
        this.turnoRepository = turnoRepository;
        this.clienteRepository = clienteRepository;
        this.personaRepository = personaRepository;
		this.reembolsoRepository = reembolsoRepository;
        this.penalizacionRepository = penalizacionRepository;
        this.suscripcionRepository = suscripcionRepository;
        this.cancelacionRepository = cancelacionRepository;
        this.listaEsperaRepository = listaEsperaRepository;
		this.emailService = emailService;
    }

    // =================================================================================
    // 1. CREACIÓN DE RESERVA INDIVIDUAL (Fusionado: Seguridad + MercadoPago)
    // =================================================================================
    @Transactional
    public Map<String, Object> reservaCliente(Long turnoid, String dni) {
        Turno turno = turnoRepository.findById(turnoid)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));

        if (!turno.getActivo() || !turno.getActividad().isActivo()) {
            throw new RuntimeException("Este turno o actividad ya no se encuentra disponible.");
        }

        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("No se encontró un cliente vinculado al DNI: " + dni));

        Long clienteId = cliente.getId();

        boolean yaReservado = reservaRepository.existsByTurnoIdAndClienteIdAndActivoTrue(turnoid, clienteId);
        if (yaReservado) {
            throw new RuntimeException("Ya tienes una reserva activa para este turno.");
        }

        // CAMBIO: Contamos cupos excluyendo fantasmas
        long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrueAndPendienteFalse(turnoid);
        if (cuposUsados >= turno.getCupo()) { 
            throw new RuntimeException("No hay cupos disponibles para este turno.");
        }

        return crearReservaYCobrar(turno, cliente);
    }

    private Map<String, Object> crearReservaYCobrar(Turno turno, Cliente cliente) {
        Actividad actividadActual = turno.getActividad();

        // LA MAGIA DEL RECICLAJE ACÁ TAMBIÉN
        Optional<Reserva> pendienteOpt = reservaRepository
                .findByTurnoIdAndClienteIdAndPendienteTrue(turno.getId(), cliente.getId());
        
        Reserva reserva;
        if (pendienteOpt.isPresent()) {
            reserva = pendienteOpt.get(); // ¡Reciclamos!
        } else {
            reserva = new Reserva();
            reserva.setTurno(turno);
            reserva.setCliente(cliente);
        }

        // Seteamos los datos base (sin descuento de pack)
        reserva.setCosto(actividadActual.getCosto());
        reserva.setAsistencia(false); 
        
        // ¡ATENCIÓN! Como es individual, LA ACTIVAMOS y le sacamos lo pendiente
        reserva.setActivo(true);
        reserva.setPendiente(false);

        Map<String, Object> respuesta = new HashMap<>();
        List<Reembolso> reembolsosDisponibles = reembolsoRepository.buscarCreditosDisponibles(cliente.getId());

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
            respuesta.put("pagadoConCredito", true);
        } else {
            reserva.setEstadoPago(EstadoPago.NO_PAGO);
            reservaRepository.save(reserva);

            respuesta.put("mensaje", "Reserva registrada con éxito. Pendiente de pago.");
            respuesta.put("pagadoConCredito", false);
        }

        respuesta.put("reservaId", reserva.getId());
        return respuesta;
    }

    // =================================================================================
    // 2. CREACIÓN DE PACK (Actualizado a DNI)
    // =================================================================================
    @Transactional
    public Map<String, Object> reservaPackCliente(List<Long> turnosIds, String dni) {
        if (turnosIds == null || turnosIds.size() < 2) {
            throw new RuntimeException("Un pack debe contener al menos 2 turnos");
        }

        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con DNI: " + dni));

        List<Turno> turnosAAsignar = new ArrayList<>();
        for (Long id : turnosIds) {
            Turno t = turnoRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Turno no encontrado: " + id));

            if (!t.getActivo() || !t.getActividad().isActivo()) {
                throw new RuntimeException("El turno " + t.getId() + " ya no se encuentra disponible.");
            }
            
            // Verificamos si YA TIENE este turno reservado de verdad (ignora los pendientes)
            boolean yaReservadoReal = reservaRepository.existsByTurnoIdAndClienteIdAndPendienteFalse(id, cliente.getId());
            if (yaReservadoReal) {
                throw new RuntimeException("Ya tienes una reserva confirmada para un turno seleccionado");
            }

            // Validamos cupos (ignorando a los fantasmas)
            long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrueAndPendienteFalse(id);
            if (cuposUsados >= t.getCupo()) {
                throw new RuntimeException("El turno " + t.getId() + " ya no tiene cupos disponibles.");
            }
            turnosAAsignar.add(t);
        }

        // ==========================================
        // 1. LÓGICA DE DESCUENTOS (Optimizada para BigDecimal)
        // ==========================================
        boolean tienePenalizacionActiva = penalizacionRepository.existsByClienteIdAndActivoTrue(cliente.getId());
        BigDecimal multiplicador = BigDecimal.ONE; // 1.0 (Sin descuento por defecto)

        if (tienePenalizacionActiva) {
            Penalizacion p = penalizacionRepository.findByClienteIdAndActivoTrue(cliente.getId());
            p.setActivo(false);
            p.setFechaFin(LocalDateTime.now());
            penalizacionRepository.save(p);
            // El multiplicador queda en 1.0
        } else {
            if (turnosAAsignar.size() == 2) {
                multiplicador = new BigDecimal("0.90"); // 10% de descuento
            } else if (turnosAAsignar.size() >= 3) {
                multiplicador = new BigDecimal("0.80"); // 20% de descuento
            }
        }

        List<Long> idsReservasCreadas = new ArrayList<>();

        // ==========================================
        // 2. RECICLAJE Y ASIGNACIÓN DE PRECIO FINAL
        // ==========================================
        for (Turno turno : turnosAAsignar) {
            BigDecimal precioBaseActividad = turno.getActividad().getCosto();
            
            // BLINDAJE: Calculamos el precio y le forzamos 2 decimales. 
            // Si no hacemos esto, a veces da números como 4500.000001 y JPA tira error.
            BigDecimal precioFinal = precioBaseActividad.multiply(multiplicador).setScale(2, RoundingMode.HALF_UP);

            Optional<Reserva> pendienteOpt = reservaRepository
                .findByTurnoIdAndClienteIdAndPendienteTrue(turno.getId(), cliente.getId());
            
            Reserva reserva;
            if (pendienteOpt.isPresent()) {
                reserva = pendienteOpt.get();
                System.out.println("Reciclando reserva pendiente ID: " + reserva.getId());
            } else {
                reserva = new Reserva();
                reserva.setTurno(turno);
                reserva.setCliente(cliente);
            }

            // Acá ocurre la magia de la independencia:
            reserva.setCosto(precioFinal); // Ahora su "100%" es este precio rebajado
            reserva.setEstadoPago(EstadoPago.NO_PAGO); 
            reserva.setAsistencia(false);
            
            // Siguen siendo fantasmas porque es un Pack y deben pagar la seña
            reserva.setPendiente(true); 
            reserva.setActivo(false); 
            
            reserva = reservaRepository.save(reserva);
            idsReservasCreadas.add(reserva.getId());
        }

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Pack de " + turnosAAsignar.size() + " clases generado. Aguardando pago.");
        respuesta.put("reservaIds", idsReservasCreadas); 

        return respuesta;
    }

    // =================================================================================
    // 3. OBTENER DETALLE (El de tu compañero, es más seguro)
    // =================================================================================
    @Transactional(readOnly = true)
    public ReservaDetalleDTO obtenerDetalleReserva(Long id, String dni) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada con ID: " + id));

        String dniDueño = reserva.getCliente().getPersona().getDni();
        if (!dniDueño.equals(dni)) {
            throw new RuntimeException("Acceso denegado: No tienes permiso para ver esta reserva");
        }

        ReservaDetalleDTO dto = new ReservaDetalleDTO();
        dto.setId(reserva.getId());
        dto.setEstadoPago(reserva.getEstadoPago());

        if (reserva.getTurno() != null) {
            dto.setFechaHora(reserva.getTurno().getFechaHora());
            if (reserva.getTurno().getActividad() != null) {
                dto.setActividadNombre(reserva.getTurno().getActividad().getNombre());
            }
            if (reserva.getTurno().getSala() != null) {
                dto.setSalaNombre(reserva.getTurno().getSala().getNombre());
            }
        }
        dto.setActivo(reserva.isActivo());

        if (reserva.getEstadoPago() == EstadoPago.PAGO) {
            dto.setQrData(dni + "-" + reserva.getId());
        } else {
            dto.setQrData(null);
        }

        return dto;
    }

    // =================================================================================
    // 4. CANCELACIONES Y LISTA DE ESPERA (De tu compañero)
    // =================================================================================
     @Transactional
    public GenericResponseDTO cancelarReserva(CancelacionRequestDTO request, String dni) {
        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Reserva reserva = reservaRepository.findById(request.getIdTarget())
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada")); 

        boolean estaPago = EstadoPago.PAGO == reserva.getEstadoPago();
        darDeBajaReserva(cliente, reserva);
        gestionarListaEsperaOCupo(reserva.getTurno());

        long horasAnticipacion = Duration.between(LocalDateTime.now(), reserva.getTurno().getFechaHora()).toHours();
        boolean conAnticipacion = horasAnticipacion >= 48;

        Cancelacion cancelacion = new Cancelacion();
        cancelacion.setFecha(LocalDateTime.now());
        cancelacion.setCliente(cliente);
        cancelacion.setReserva(reserva);
        cancelacion.setUtilizada(false);

        // Solo es crédito si lo pidió Y además había pagado
        boolean esCredito = request.getTipoCompensacion() == TipoReembolso.CREDITO && estaPago;
        cancelacion.setCredito(esCredito);

        TipoReembolso tipo = request.getTipoCompensacion();
        String mensajeRespuesta = "";

        if (conAnticipacion) {
            // SOLO creamos el reembolso si la reserva estaba pagada previamente
            if (estaPago) {
                Reembolso reembolso = new Reembolso();
                reembolso.setReserva(reserva);
                reembolso.setUtilizado(false);

                if (TipoReembolso.CREDITO == tipo) {
                    reembolso.setTipoReembolso(TipoReembolso.CREDITO);
                    mensajeRespuesta = "Cancelación registrada con éxito. Se te ha otorgado un Crédito disponible para la misma actividad.";
                } else if (TipoReembolso.DINERO == tipo) {
                    reembolso.setTipoReembolso(TipoReembolso.DINERO);
                    mensajeRespuesta = "Cancelación registrada con éxito. Tu solicitud de reembolso monetario quedó pendiente de aprobación.";
                    this.emailService.notificarReembolsoDineroReserva(reserva);
                } 
                reembolsoRepository.save(reembolso);
            } else {
                // Si canceló a tiempo pero no había pagado, no hay reembolso
                mensajeRespuesta = "Cancelación registrada con éxito. Al no registrar pagos previos, no se generan reembolsos.";
            }

        } else { 
            long totalCancelaciones = cancelacionRepository.countByClienteId(cliente.getId());

            if (totalCancelaciones != 0 && (totalCancelaciones % 3 == 0)) {
                Penalizacion penalizacion = new Penalizacion();
                penalizacion.setCliente(cliente);
                penalizacion.setFechaInicio(LocalDateTime.now());
                penalizacion.setActivo(true);
                penalizacionRepository.save(penalizacion);
                mensajeRespuesta = "Cancelación registrada fuera de término. Se ha generado una penalización por acumulación de 3 cancelaciones.";
            } else {
                mensajeRespuesta = "Cancelación registrada fuera de término.";
            }
        }

        cancelacionRepository.save(cancelacion);
        return GenericResponseDTO.success(mensajeRespuesta);
    }



    private void darDeBajaReserva(Cliente cliente, Reserva reserva) {
        reserva.setActivo(false);
    }

    public void gestionarListaEsperaOCupo(Turno turno) {
        long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrue(turno.getId());

        if (cuposUsados < turno.getCupo()) {
            Optional<ListaEspera> proximoEnEspera = listaEsperaRepository
                    .findFirstByTurnoIdAndEstadoOrderByFechaHoraAsc(turno.getId(), EstadoListaEspera.PENDIENTE);

            if (proximoEnEspera.isPresent()) {
                ListaEspera espera = proximoEnEspera.get();
                Cliente clienteAsignado = espera.getCliente();

                // Llama al método unificado. Ignoramos el Map que retorna porque acá es automático.
                crearReservaYCobrar(turno, clienteAsignado);
                
                this.emailService.notificarListaEspera(clienteAsignado, turno);
                
                espera.setEstado(EstadoListaEspera.ASIGNADO);
                listaEsperaRepository.save(espera);
            }
        }
    }

    @Transactional
    public GenericResponseDTO ingresarListaEspera(Long turnoId, String dni) {
        Turno turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new EntityNotFoundException("El turno especificado no existe."));

        long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrue(turnoId);
        if (cuposUsados < turno.getCupo()) {
            throw new IllegalStateException("No es posible ingresar a la lista de espera. El turno cuenta con cupos disponibles para reservar.");
        }

        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new EntityNotFoundException("El usuario especificado no existe."));

        boolean yaAsignadoOEnEspera = listaEsperaRepository.existsByClienteAndTurnoAndEstadoIn(
                cliente,
                turno,
                List.of(EstadoListaEspera.PENDIENTE, EstadoListaEspera.ASIGNADO)
        );

        if (yaAsignadoOEnEspera) {
            throw new IllegalStateException("Ya posees una reserva o te encuentras en la lista de espera para este turno.");
        }

        ListaEspera reservaEnLista = new ListaEspera();
        reservaEnLista.setCliente(cliente);
        reservaEnLista.setTurno(turno);
        reservaEnLista.setFechaHora(LocalDateTime.now());
        reservaEnLista.setEstado(EstadoListaEspera.PENDIENTE); // <-- Agregado estado inicial

        listaEsperaRepository.save(reservaEnLista);

        return GenericResponseDTO.success("Se agregó correctamente a lista de espera.");
    }

    @Transactional(readOnly = true)
    public List<ReservaPendiente> getReservas(String dni) throws Exception {
        // 1. Buscamos a la persona y validamos
        Persona persona = personaRepository.findByDni(dni).orElse(null);
        if (persona == null) {
            throw new EntityNotFoundException("No existe una persona con ese DNI");
        }

        // 2. Buscamos al cliente y validamos
        Cliente cliente = clienteRepository.findByPersona(persona);
        if (cliente == null) {
            throw new RuntimeException("La persona existe pero no está registrada como cliente");
        }

        // 3. Buscamos las reservas (Corregido el error de tipeo AreservaRepository)
        List<Reserva> reservas = reservaRepository.findByClienteAndEstadoPagoAndActivoTrue(cliente, EstadoPago.NO_PAGO);
        
        if (reservas.isEmpty()) {
            throw new RuntimeException("El cliente no tiene reservas pendientes de pago");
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

    @Transactional(readOnly = true)
    public List<ReservaDetalleDTO> obtenerMisReservas(String dni) {
        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        List<Reserva> misReservas = reservaRepository.findByClienteId(cliente.getId());

        return misReservas.stream().map(reserva -> {
            ReservaDetalleDTO dto = new ReservaDetalleDTO();
            if (reserva.getTurno() != null) {
                dto.setFechaHora(reserva.getTurno().getFechaHora());
                if (reserva.getTurno().getActividad() != null) {
                    dto.setActividadNombre(reserva.getTurno().getActividad().getNombre());
                    dto.setEstadoPago(reserva.getEstadoPago());
                    dto.setId(reserva.getId());
                    dto.setActivo(reserva.isActivo());
                    dto.setAsistio(reserva.getAsistencia());
                    dto.setIdSuscripcion(reserva.getSuscripcion() != null ? reserva.getSuscripcion().getId() : null);               }
                    dto.setCancelada(cancelacionRepository.existsByReservaId(reserva.getId()));
                
            }
            return dto;
        }).collect(Collectors.toList());
    }

    // =================================================================================
    // 5. REGISTRO DE ASISTENCIA  (Suscripciones y turnos individuales)
    // =================================================================================
    @Transactional
    public GenericResponseDTO registrarAsistencia(String dni, Long reservaId) {
    // 1. Validar Cliente
    Optional<Cliente> clienteOpt = clienteRepository.findByPersonaDni(dni);
    
    if (clienteOpt.isEmpty()) {
        return GenericResponseDTO.error("El cliente no existe");
    }
    
    Cliente cliente = clienteOpt.get();
    LocalDateTime ahora = LocalDateTime.now();
    Reserva reserva = null;

    // 2. Buscar la Reserva (Dinámica o Estática)
    if (reservaId != null) {
        reserva = reservaRepository.findById(reservaId).orElse(null);
    } else {
        reserva = reservaRepository.findFirstByClienteIdAndActivoTrueAndTurno_FechaHoraBetween(
                cliente.getId(), ahora.minusMinutes(30), ahora.plusMinutes(30)
        ).orElse(null);
    }

    // 3. Validaciones iniciales
    if (reserva == null) {
        return GenericResponseDTO.error("Error: La reserva no corresponde al turno.");
    }
    
    // Validar que la reserva pertenezca al cliente
    if (!reserva.getCliente().getId().equals(cliente.getId())) {
        return GenericResponseDTO.error("Error: Esta reserva no corresponde al DNI escaneado.");
    }

    //Control estricto de horario (+/- 30 min) 👇
    LocalDateTime inicioClase = reserva.getTurno().getFechaHora();
    if (ahora.isBefore(inicioClase.minusMinutes(30)) || ahora.isAfter(inicioClase.plusMinutes(30))) {
        return GenericResponseDTO.error("Error: El turno de esta reserva no corresponde al horario actual.");
    }

    // Validar si la asistencia ya fue registrada
    if (reserva.getAsistencia()) { 
        return GenericResponseDTO.error("Atención: La asistencia para este turno ya fue registrada previamente.");
    }

    // 4. Validar Pago / Periodo de Gracia
    if (reserva.getEstadoPago() != EstadoPago.PAGO) {
        boolean esSuscripcion = reserva.getSuscripcion() != null;
        int diaDelMes = ahora.getDayOfMonth();

        if (esSuscripcion && diaDelMes <= 10) {
            // Se permite igual, marcamos asistencia
            reserva.setAsistencia(true);
            reservaRepository.saveAndFlush(reserva);
            return GenericResponseDTO.success("Asistencia registrada (Aviso: Pago pendiente - Periodo de gracia)");
        } else {
            return GenericResponseDTO.error("No se puede registrar: El cliente tiene el pago pendiente.");
        }
    }

    // 5. Registro Exitoso
    System.out.println("🚨 Registrando asistencia para ID: " + reserva.getId());
    reserva.setAsistencia(true);

    reservaRepository.saveAndFlush(reserva);
    
    return GenericResponseDTO.success("Se registró la asistencia correctamente.");
}


    @Transactional
    public GenericResponseDTO registrarAsistenciaPorSuscripcion(Long suscripcionId) {
    LocalDateTime ahora = LocalDateTime.now();
    
    // 1. Buscamos qué turno de este abono corresponde al horario actual (+/- 30 min)
    Optional<Reserva> reservaOpt = reservaRepository.findFirstBySuscripcionIdAndActivoTrueAndTurno_FechaHoraBetween(
            suscripcionId, 
            ahora.minusMinutes(30), 
            ahora.plusMinutes(30)
    );

    if (reservaOpt.isEmpty()) {
        return GenericResponseDTO.error("Error: No tienes un turno asignado en este horario para tu abono mensual.");
    }

    Reserva reservaActual = reservaOpt.get();
    
    // 2. Obtenemos el DNI del cliente asociado a esta reserva
    // (Ajusta 'getPersona().getDni()' según cómo tengas armada tu entidad Cliente)
    String dniCliente = reservaActual.getCliente().getPersona().getDni();

    // 3. ¡Reutilizamos tu método original que ya tiene todas las validaciones!
    return this.registrarAsistencia(dniCliente, reservaActual.getId());
}
}