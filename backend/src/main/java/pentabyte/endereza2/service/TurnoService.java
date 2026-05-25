package pentabyte.endereza2.service;


import org.springframework.stereotype.Service;

import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.repository.TurnoRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Duration;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.ActividadRepository;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.ReembolsoRepository;
import pentabyte.endereza2.repository.SalaRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoPago;
import pentabyte.endereza2.enums.TipoReembolso;
import pentabyte.endereza2.entity.Sala;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.dto.TurnoDTO;
import pentabyte.endereza2.service.EmailService;

import pentabyte.endereza2.exception.EncargadoOcupadoException;
import pentabyte.endereza2.exception.SalaOcupadaException;
import pentabyte.endereza2.exception.CupoInvalidoException;
import pentabyte.endereza2.exception.TurnoNoEncontradoException;


@Service
public class TurnoService {
	private final TurnoRepository turnoRepository;
	private final SalaRepository salaRepository;
	private final PersonaRepository personaRepository;
	private final ActividadRepository actividadRepository;
	private final ReservaRepository reservaRepository;
	private final EmailService emailService;
	private final ReembolsoRepository reembolsoRepository;

	 @Autowired
     public TurnoService(TurnoRepository turnoRepository, SalaRepository salaRepository, PersonaRepository personaRepository,
	    		ActividadRepository actividadRepository, ReservaRepository reservaRepository,
	    		EmailService emailService, ReembolsoRepository reembolsoRepository) {
         this.turnoRepository = turnoRepository;
         this.salaRepository = salaRepository;
         this.personaRepository = personaRepository;
         this.actividadRepository = actividadRepository;
         this.reservaRepository = reservaRepository;
         this.emailService = emailService;
         this.reembolsoRepository = reembolsoRepository;
     }

    public Turno buscarPorId(Long idTurno) {

        return turnoRepository.findById(idTurno)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró ningún turno con el ID " + idTurno));
    }


    @Transactional
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public Turno modificar(Long id, TurnoDTO dto) {
    	Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado con ID: " + id));

        // 2. Buscamos las nuevas entidades por los IDs del DTO
        Persona nuevoEncargado = personaRepository.findById(dto.getEncargadoId())
                .orElseThrow(() -> new RuntimeException("Encargado no encontrado"));
        Actividad nuevaActividad = actividadRepository.findById(dto.getActividadId())
                .orElseThrow(() -> new RuntimeException("Actividad no encontrada"));
        Sala nuevaSala = salaRepository.findById(dto.getSalaId())
                .orElseThrow(() -> new RuntimeException("Sala no encontrada"));
        
        turno.setActividad(nuevaActividad);
        turno.setEncargado(nuevoEncargado);
        turno.setSala(nuevaSala);
        turno.setCupo(dto.getCupo());
        turno.setFechaHora(dto.getFechaHora());

        // Lo desvinculamos de su grupo recurrente para que sea una excepción independiente
        turno.setGroupId(null);
        
        this.validarYGuardar(turno, "modificar");
        
        return turno;
   	}

    @Transactional
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public void modificarRecurrentes(Long id, TurnoDTO dto) {
        // 1. Buscamos el turno base que sirve de referencia
        Turno turnoBase = turnoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turno no encontrado con ID: " + id));

        // Si por alguna razón el turno no tiene groupId (ej. registros viejos en la BD)
        if (turnoBase.getGroupId() == null) {
            turnoBase.setGroupId(java.util.UUID.randomUUID().toString());
            turnoRepository.save(turnoBase);
        }

        LocalDateTime fechaOriginal = turnoBase.getFechaHora();

        // 2. Buscamos directamente por el groupId. Ya no dependemos de filtros manuales de sala, hora o día
         List<Turno> ocurrencias = turnoRepository.findByGroupIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(
                turnoBase.getGroupId(), fechaOriginal.minusSeconds(1));

        // 3. Cargamos las nuevas entidades
        Persona nuevoEncargado = personaRepository.findById(dto.getEncargadoId())
                .orElseThrow(() -> new RuntimeException("Encargado no encontrado"));
        Actividad nuevaActividad = actividadRepository.findById(dto.getActividadId())
                .orElseThrow(() -> new RuntimeException("Actividad no encontrada"));
        Sala nuevaSala = salaRepository.findById(dto.getSalaId())
                .orElseThrow(() -> new RuntimeException("Sala no encontrada"));

        // 4. Calculamos el desplazamiento de tiempo (Soporta cambios de hora, minutos y de día de la semana)
        Duration diferenciaTiempo = Duration.between(fechaOriginal, dto.getFechaHora());

        // 5. Aplicamos los cambios a cada ocurrencia
        for (Turno t : ocurrencias) {
            t.setCupo(dto.getCupo());
            t.setEncargado(nuevoEncargado);
            t.setSala(nuevaSala);
            t.setActividad(nuevaActividad);

			// Le sumamos la diferencia calculada a la fecha de cada ocurrencia
            t.setFechaHora(t.getFechaHora().plus(diferenciaTiempo));
            
            this.validarYGuardar(t, "modificar");
        }
    }

	@Transactional
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public void eliminarRecurrente(Long id){
		// 1. Buscamos el turno base que sirve de referencia
        Turno turnoBase = turnoRepository.findById(id)
                .orElseThrow(() -> new TurnoNoEncontradoException("Turno no encontrado con ID: " + id));

		// Si por alguna razón el turno no tiene groupId (ej. registros viejos en la BD)
        if (turnoBase.getGroupId() == null) {
            turnoBase.setGroupId(java.util.UUID.randomUUID().toString());
            turnoRepository.save(turnoBase);
        }

		LocalDateTime fechaOriginal = turnoBase.getFechaHora();

        // 2. Buscamos directamente por el groupId. Ya no dependemos de filtros manuales de sala, hora o día
        List<Turno> ocurrencias = turnoRepository.findByGroupIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(
                turnoBase.getGroupId(), fechaOriginal.minusSeconds(1));

		// 3. Eliminamos cada ocurrencia
        for (Turno t : ocurrencias) {
            this.eliminarOcurrencia(t.getId());
        }
	}
    
    @Transactional
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public void eliminarOcurrencia(Long id){
    	// busco si el turno existe
    	Turno ocurrencia = turnoRepository.findById(id)
    			.orElseThrow(() -> new TurnoNoEncontradoException("Turno no encontrado con ID: " + id));
    	
    	if (ocurrencia.getActivo() != null && !ocurrencia.getActivo()) {
            throw new RuntimeException("El turno ya se encuentra cancelado.");
        }
    	
    	// trae de la BBDD las reservas hechas para el turno a eliminar
    	List<Reserva> reservas = reservaRepository.findByTurnoId(ocurrencia.getId());
    	
    	// crea un reembolso de credito para cada reserva de la lista
    	for (Reserva r : reservas) {

			//hago borrado logico de las reservas
			r.setActivo(false);
    		
			if(r.getEstadoPago() != null && r.getEstadoPago() != EstadoPago.NO_PAGO){
				Reembolso reembolso = new Reembolso();
				reembolso.setReserva(r);
				reembolso.setTipoReembolso(TipoReembolso.DINERO);
				reembolso.setUtilizado(false);
				this.reembolsoRepository.save(reembolso);
			}
			reservaRepository.save(r);
    	}
    	
		// hago borrado logico
		ocurrencia.setActivo(false);
    	turnoRepository.save(ocurrencia);
    }
    
    @Transactional
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public TurnoDTO crearTurno(TurnoDTO turnoBase) {
    	//el turno llega solo con los ids entonces busco los objetos completos y los seteo
    	Sala salaReal = salaRepository.findById(turnoBase.getSalaId())
    			.orElseThrow(() -> new RuntimeException("Sala no encontrada"));
    	Persona encargadoReal = personaRepository.findById(turnoBase.getEncargadoId())
    			.orElseThrow(() -> new RuntimeException("Encargado no encontrado"));
    	Actividad actividadReal = actividadRepository.findById(turnoBase.getActividadId())
    			.orElseThrow(() -> new RuntimeException("Actividad no encontrada"));
    	
    	Turno primerTurnoCreado = new Turno();
    	primerTurnoCreado.setSala(salaReal);
    	primerTurnoCreado.setEncargado(encargadoReal);
    	primerTurnoCreado.setActividad(actividadReal);
    	primerTurnoCreado.setCupo(turnoBase.getCupo());
    	primerTurnoCreado.setFechaHora(turnoBase.getFechaHora());
    	
    	//defino el limite un anio despues de la fecha seleccinada
    	LocalDateTime fechaActual = turnoBase.getFechaHora();
    	LocalDateTime fechaLimite = fechaActual.plusYears(1);

        // genero un UUID único para toda esta serie de turnos semanales
        String nuevoGroupId = java.util.UUID.randomUUID().toString();
        primerTurnoCreado.setGroupId(nuevoGroupId);
    	
    	//itero mientras no agregue todas las ocurrencias del anio
    	while (fechaActual.isBefore(fechaLimite)) {
    		// Creamos la instancia para esta semana específica
            Turno ocurrencia = new Turno();
            ocurrencia.setCupo(primerTurnoCreado.getCupo());
            ocurrencia.setActividad(primerTurnoCreado.getActividad());
            ocurrencia.setSala(primerTurnoCreado.getSala());
            ocurrencia.setEncargado(primerTurnoCreado.getEncargado());
            
            // Asignamos la fecha calculada en esta iteración
            ocurrencia.setFechaHora(fechaActual);

            // Vinculamos esta ocurrencia al grupo
            ocurrencia.setGroupId(nuevoGroupId);

            // Ejecutamos tus validaciones y guardamos
            this.validarYGuardar(ocurrencia, "crear");

            // Saltamos a la semana siguiente para la próxima iteración
            fechaActual = fechaActual.plusWeeks(1);
    	}
    	
    	return turnoBase;
    }
    
    private void validarYGuardar(Turno turno, String op) {
    	List<Turno> busqueda = turnoRepository.findByFechaHoraAndActivoTrue(turno.getFechaHora());
    	
    	if(!busqueda.isEmpty()) {
    		if(busqueda.stream().anyMatch(t -> !t.getId().equals(turno.getId()) && 
    											t.getSala().getId().equals(turno.getSala().getId()))) {
    			throw new SalaOcupadaException("No se puede " + op + " el turno. La sala seleccionada para el turno se encuentra ocupada en la fecha " 
    					+ turno.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'")));
    		}
    		
    		if(busqueda.stream().anyMatch(t -> !t.getId().equals(turno.getId()) &&
    											t.getEncargado().getId().equals(turno.getEncargado().getId()))) {
    			throw new EncargadoOcupadoException("No se puede puede " + op + " el turno. El encargado tiene otro turno registrado en la fecha " 
    					+ turno.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'")));
    		}
    	}
		
		if(turno.getCupo() > turno.getSala().getCapacidad()) {
			throw new CupoInvalidoException("No se puede " + op + " el turno, excede la capacidad de la sala");
		}
    	
    	turnoRepository.save(turno);
    }

    public TurnoDTO findTurnoById(Long id) {
    	// 1. Buscamos el turno activo. Si no existe, disparamos la excepción personalizada del grupo
        Turno encontrado = this.turnoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new TurnoNoEncontradoException("Turno no encontrado o inactivo con ID: " + id));
        return TurnoDTO.fromEntity(encontrado);
    }
    

    public List<TurnoDTO> obtenerTurnosDisponiblesParaAngular(Long actividadId) {
        // 1. Buscamos la fecha actual
        LocalDateTime ahora = LocalDateTime.now();

        // 2. Buscamos los turnos futuros
        List<Turno> turnos = turnoRepository.findByActividadIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(actividadId, ahora);

        // 3. Convertimos a DTO y calculamos los cupos reales
        return turnos.stream().map(turno -> {
            // Contamos cuántas reservas existen para este turno
            long ocupados = reservaRepository.countByTurnoIdAndActivoTrue(turno.getId());

            // Calculamos la disponibilidad real
            int disponibles = turno.getCupo() - (int) ocupados;

            // Creamos el DTO
            TurnoDTO dto = TurnoDTO.fromEntity(turno);

            // Le inyectamos el cálculo al DTO (evitamos números negativos)
            dto.setCuposDisponibles(disponibles < 0 ? 0 : disponibles);

            return dto;
        }).toList();
    }
}
