package pentabyte.endereza2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;

import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.ListaEsperaRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.CancelacionRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.repository.PenalizacionRepository;

import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.dto.ReservaDetalleDTO;
import pentabyte.endereza2.dto.CancelacionRequestDTO;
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

import java.time.LocalDateTime;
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
    public String reservaCliente(Long turnoid, String dni) { // <-- CAMBIADO A String dni
        // 1. Buscar el turno y su actividad
        Turno turno = turnoRepository.findById(turnoid)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado"));

        // 2. BUSCAR AL CLIENTE POR DNI (Nueva lógica de seguridad)
        // Usamos la relación Cliente -> Persona -> DNI
        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("No se encontró un cliente vinculado al DNI: " + dni));
        
        Long clienteId = cliente.getId(); // Obtenemos el ID real para el resto de la lógica

        // 3. Validar si ya tengo una reserva para este turno
        boolean yaReservado = reservaRepository.existsByTurnoIdAndClienteId(turnoid, clienteId);
        if (yaReservado) {
            throw new RuntimeException("Ya tienes una reserva para este turno");
        }

        // 4. Validar cupos
        long cuposUsados = reservaRepository.countByTurnoIdAndActivaTrue(turnoid);
        if (cuposUsados >= turno.getCupo()) { // Corregido a >= para ser exactos con el cupo
            throw new RuntimeException("No hay cupos disponibles");
        }

       return crearReservaYCobrar(turno, cliente);
    } 
    private String crearReservaYCobrar(Turno turno, Cliente cliente) {
    Actividad actividadActual = turno.getActividad();

    // 1. Crear la reserva
    Reserva reserva = new Reserva();
    reserva.setTurno(turno);
    reserva.setCliente(cliente);
    reserva.setCosto(actividadActual.getCosto());
    reserva.setAsistencia(false); 
    reserva.setActiva(true);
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

        //Seguridad
        // Navegamos por las relaciones: Reserva -> Cliente -> Persona -> DNI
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

        // Lógica del código QR
        if (reserva.getEstadoPago() == EstadoPago.PAGO) {
            dto.setQrData("END2-RESERVA-" + reserva.getId());
        } else {
            dto.setQrData(null);
        }

        return dto;
    }
    @Transactional
    public String cancelarReserva(CancelacionRequestDTO request, String dni) {
        
        // Busco al cliente
        Cliente cliente = clienteRepository.findByPersonaDni(dni)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
                
        Reserva reserva = reservaRepository.findById(request.getReservaId())
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada")); // Agregado "Reserva" al mensaje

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
        
        String mensajeRespuesta;

        // 4. LÓGICA DE COMPENSACIONES Y PENALIZACIONES
        if (conAnticipacion) {
            // --- CON ANTICIPACIÓN (>= 48hs) ---
            Reembolso reembolso = new Reembolso();
            reembolso.setReserva(reserva);
            reembolso.setUtilizado(false);   
            
            if (esCredito) {
                reembolso.setTipoReembolso(TipoReembolso.CREDITO); 
                mensajeRespuesta = "Cancelación registrada con éxito. Se te ha otorgado un Crédito disponible para la misma actividad.";
            } else {
                reembolso.setTipoReembolso(TipoReembolso.DINERO); 
                mensajeRespuesta = "Cancelación registrada con éxito. Tu solicitud de reembolso monetario quedó pendiente de aprobación.";
            }
            reembolsoRepository.save(reembolso);

        } else {
            // --- FUERA DE TÉRMINO (< 48hs) ---
            
            // Contamos las cancelaciones previas usando el cliente_id
            long totalCancelaciones = cancelacionRepository.countByClienteId(cliente.getId());

            // Si el total de registros previos da resto 2, esta cancelación actual es la 3ra, 6ta, 9na...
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

         
        // Guardo la cancelacion al final, posterior a la verificacion y calculo de consecuencias 
        cancelacionRepository.save(cancelacion);

        return mensajeRespuesta;
    }

    private void darDeBajaReserva(Cliente cliente, Reserva reserva) {
    // 1. Realizo la baja logica
    reserva.setActiva(false);
    }

    private void gestionarListaEsperaOCupo(Turno turno) {
    // 1. Contamos cuántas reservas REALMENTE activas quedan ahora en el turno
    long cuposUsados = reservaRepository.countByTurnoIdAndActivaTrue(turno.getId());

    // 2. Si los cupos soniguales al máximo permitido, significa que hay una vacante libre
    if (cuposUsados == turno.getCupo()) {
        
        // 3. Vamos a buscar si hay alguien en la cola de espera esperando con estado PENDIENTE
        Optional<ListaEspera> proximoEnEspera = listaEsperaRepository
                .findFirstByTurnoIdAndEstadoOrderByFechaHoraAsc(turno.getId(), EstadoListaEspera.PENDIENTE);

        // 4. Si encontramos un cliente esperando, le asignamos la vacante al instante
        if (proximoEnEspera.isPresent()) {
            ListaEspera espera = proximoEnEspera.get();
            Cliente clienteAsignado = espera.getCliente();

            // 5. Creamos la nueva reserva activa para este cliente de la lista de espera
            crearReservaYCobrar(turno, clienteAsignado);

            // 6. Cambiamos el estado del registro de la lista de espera para cerrarlo
            espera.setEstado(EstadoListaEspera.ASIGNADO);
            listaEsperaRepository.save(espera);

            //servicio de mensajería 
            //emailService.notificarCupoLiberado(clienteAsignado)) para avisarle al usuario que entró
        }
    }
}

}