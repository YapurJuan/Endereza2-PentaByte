package pentabyte.endereza2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.CancelacionRepository;
import pentabyte.endereza2.repository.PenalizacionRepository;

import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.dto.CancelacionRequestDTO;
import pentabyte.endereza2.dto.GenericResponseDTO; // <-- DTO Importado
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.entity.Cancelacion;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.ListaEspera;
import pentabyte.endereza2.entity.Penalizacion;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.enums.EstadoListaEspera;
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.enums.TipoReembolso;
import java.util.stream.Collectors;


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

    @Autowired
    private CancelacionRepository cancelacionRepository;

    @Autowired
    private PenalizacionRepository penalizacionRepository;

    @Autowired
    private ListaEsperaRepository listaEsperaRepository;

    @Autowired
    private PersonaRepository personaRepository;

    @Transactional
    public GenericResponseDTO reservaCliente(Long turnoid, String dni) { 
        // 1. Buscar el turno y su actividad
        Turno turno = turnoRepository.findById(turnoid)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));

        // 2. BUSCAR AL CLIENTE POR DNI (Nueva lógica de seguridad)
        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("No se encontró un cliente vinculado al DNI: " + dni));
        
        Long clienteId = cliente.getId(); 

        // 3. Validar si ya tengo una reserva para este turno
        boolean yaReservado = reservaRepository.existsByActivoTrueAndTurnoIdAndClienteId(turnoid, clienteId);
        if (yaReservado) {
            throw new RuntimeException("Ya tienes una reserva para este turno");
        }

        // 4. Validar cupos
        long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrue(turnoid);
        if (cuposUsados >= turno.getCupo()) { 
            throw new RuntimeException("No hay cupos disponibles");
        }

       String mensaje = crearReservaYCobrar(turno, cliente);
       return GenericResponseDTO.success(mensaje); // <-- Retorno mediante DTO
    } 

    private String crearReservaYCobrar(Turno turno, Cliente cliente) {
        Actividad actividadActual = turno.getActividad();

        // 1. Crear la reserva
        Reserva reserva = new Reserva();
        reserva.setTurno(turno);
        reserva.setCliente(cliente);
        reserva.setCosto(actividadActual.getCosto());
        reserva.setAsistencia(false); 
        reserva.setActivo(true);

        // 2. Lógica de créditos/reembolsos
        List<Reembolso> reembolsosDisponibles = reembolsoRepository.buscarCreditosDisponibles(cliente.getId());

        Optional<Reembolso> creditoValido = reembolsosDisponibles.stream()
            .filter(r -> r.getReserva() != null && 
                         r.getReserva().getTurno().getActividad().getId().equals(actividadActual.getId()))
            .findFirst();

        // 3. Evaluar el pago y guardar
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

    public ReservaDetalleDTO obtenerDetalleReserva(Long id, String dni) {
        // 1. Buscamos la reserva en la base de datos
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada con ID: " + id));

        // Seguridad
        String dniDueño = reserva.getCliente().getPersona().getDni();
        if (!dniDueño.equals(dni)) {
            throw new RuntimeException("Acceso denegado: No tienes permiso para ver esta reserva");
        }

        // 2. Si el DNI coincide continuamos con el detalle de la reserva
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
        dto.setActivo(reserva.getActivo());
        // Lógica del código QR
        if (reserva.getEstadoPago() == EstadoPago.PAGO) {
            dto.setQrData("END2-RESERVA-" + reserva.getId());
        } else {
            dto.setQrData(null);
        }

        return dto;
    }

    @Transactional
    public GenericResponseDTO cancelarReserva(CancelacionRequestDTO request, String dni) {
        
        // Busco al cliente
        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
                
        Reserva reserva = reservaRepository.findById(request.getReservaId())
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada")); 

        // Busco si la reserva esta paga o seniada
        boolean estaPago = EstadoPago.PAGO == reserva.getEstadoPago();
        // 1. Damos de baja la reserva actual y gestiono la reserva
        darDeBajaReserva(cliente, reserva);
        gestionarListaEsperaOCupo(reserva.getTurno());

        // 2. Evaluamos la anticipación (48 horas)
        long horasAnticipacion = Duration.between(LocalDateTime.now(), reserva.getTurno().getFechaHora()).toHours();
        boolean conAnticipacion = horasAnticipacion >= 48;

        // 3. CREAMOS LA CANCELACIÓN (Asociada a Cliente)
        Cancelacion cancelacion = new Cancelacion();
        cancelacion.setFecha(LocalDateTime.now());
        cancelacion.setCliente(cliente);
        cancelacion.setReserva(reserva);
        cancelacion.setUtilizada(false);
        
        boolean esCredito = request.getTipoCompensacion() == TipoReembolso.CREDITO;
        cancelacion.setCredito(esCredito);

        TipoReembolso tipo = request.getTipoCompensacion();
        
        String mensajeRespuesta = "";

        // 4. LÓGICA DE COMPENSACIONES Y PENALIZACIONES
        if (conAnticipacion && estaPago) {
            // --- CON ANTICIPACIÓN (>= 48hs) ---
            Reembolso reembolso = new Reembolso();
            reembolso.setReserva(reserva);
            reembolso.setUtilizado(false);   
            
            if (!estaPago) {
                reembolso.setTipoReembolso(TipoReembolso.SIN_REEMBOLSO);
                mensajeRespuesta = "Cancelacion registrada con exito. No se otorgara ninguna devolucion monetaria";
            }

            if (TipoReembolso.CREDITO == tipo) {
                reembolso.setTipoReembolso(TipoReembolso.CREDITO); 
                mensajeRespuesta = "Cancelación registrada con éxito. Se te ha otorgado un Crédito disponible para la misma actividad.";
            } else if (TipoReembolso.DINERO == tipo) {
                reembolso.setTipoReembolso(TipoReembolso.DINERO); 
                mensajeRespuesta = "Cancelación registrada con éxito. Tu solicitud de reembolso monetario quedó pendiente de aprobación.";
            }

            reembolsoRepository.save(reembolso);

        } else {
            // --- FUERA DE TÉRMINO (< 48hs) ---
            long totalCancelaciones = cancelacionRepository.countByClienteId(cliente.getId());

            if (totalCancelaciones % 3 == 2) {
                Penalizacion penalizacion = new Penalizacion();
                penalizacion.setCliente(cliente);
                penalizacion.setFechaInicio(LocalDateTime.now());
                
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

    private void gestionarListaEsperaOCupo(Turno turno) {
        long cuposUsados = reservaRepository.countByTurnoIdAndActivoTrue(turno.getId());

        if (cuposUsados == turno.getCupo()) {
            
            Optional<ListaEspera> proximoEnEspera = listaEsperaRepository
                    .findFirstByTurnoIdAndEstadoOrderByFechaHoraAsc(turno.getId(), EstadoListaEspera.PENDIENTE);

            if (proximoEnEspera.isPresent()) {
                ListaEspera espera = proximoEnEspera.get();
                Cliente clienteAsignado = espera.getCliente();

                crearReservaYCobrar(turno, clienteAsignado);

                espera.setEstado(EstadoListaEspera.ASIGNADO);
                listaEsperaRepository.save(espera);
            }
        }
    }

    @Transactional
    public GenericResponseDTO ingresarListaEspera( Long turnoId, String dni) {
        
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

        listaEsperaRepository.save(reservaEnLista);

        return GenericResponseDTO.success("Se agregó correctamente a lista de espera. Será notificado si se le asigna un cupo a la actividad."); // <-- Retorno mediante DTO
    }



    public List<ReservaDetalleDTO> obtenerMisReservas(String dni) {
    // 1. Buscamos al cliente por su DNI (Seguridad)
    Cliente cliente = clienteRepository.findByPersonaDni(dni)
            .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

    // 2. Buscamos todas las reservas de este cliente
    List<Reserva> misReservas = reservaRepository.findByClienteId(cliente.getId());

    // 3. Convertimos a nuestro nuevo DTO minimalista
    return misReservas.stream().map(reserva -> {
        ReservaDetalleDTO dto = new ReservaDetalleDTO();
        
        if (reserva.getTurno() != null) {
            dto.setFechaHora(reserva.getTurno().getFechaHora());
            
            if (reserva.getTurno().getActividad() != null) {
                dto.setActividadNombre(reserva.getTurno().getActividad().getNombre());
                dto.setEstadoPago(reserva.getEstadoPago());
                dto.setId(reserva.getId()); 
                dto.setActivo(reserva.getActivo());
            }
        }
        
        return dto;
    }).collect(Collectors.toList());
}
}