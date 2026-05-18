package pentabyte.endereza2.service;

import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.repository.ActividadRepository;
import pentabyte.endereza2.repository.PersonaRepository;
import pentabyte.endereza2.repository.SalaRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.entity.Sala;
import pentabyte.endereza2.entity.Persona;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.dto.TurnoDTO;

import pentabyte.endereza2.exception.EncargadoOcupadoException;
import pentabyte.endereza2.exception.SalaOcupadaException;
import pentabyte.endereza2.exception.CupoInvalidoException;

@Service
public class TurnoService {
	private final TurnoRepository turnoRepository;
	private final SalaRepository salaRepository;
	private final PersonaRepository personaRepository;
	private final ActividadRepository actividadRepository;
	 // Spring inyecta la dependencia a través de este constructor
    @Autowired
    public TurnoService(TurnoRepository turnoRepository, SalaRepository salaRepository, PersonaRepository personaRepository, ActividadRepository actividadRepository) {
        this.turnoRepository = turnoRepository;
        this.salaRepository = salaRepository;
        this.personaRepository = personaRepository;
        this.actividadRepository = actividadRepository;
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
        
        this.validarYGuardar(turno);
        
        return turno;
   	}
    
    @Transactional
    @PreAuthorize("hasAuthority('ROL_ADMIN')")
    public Turno crearTurno(TurnoDTO turnoBase) {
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

            // Ejecutamos tus validaciones y guardamos
            this.validarYGuardar(ocurrencia);

            // Saltamos a la semana siguiente para la próxima iteración
            fechaActual = fechaActual.plusWeeks(1);
    	}
    	
    	return primerTurnoCreado;
    }
    
    private void validarYGuardar(Turno turno) {
    	List<Turno> busqueda = turnoRepository.findByFechaHora(turno.getFechaHora());
    	
    	if(!busqueda.isEmpty()) {
    		if(busqueda.stream().anyMatch(t -> !t.getId().equals(turno.getId()) && 
    											t.getSala().getId().equals(turno.getSala().getId()))) {
    			throw new SalaOcupadaException("No se puede crear el turno. La sala seleccionada para el turno se encuentra ocupada en la fecha " 
    					+ turno.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'")));
    		}
    		
    		if(busqueda.stream().anyMatch(t -> !t.getId().equals(turno.getId()) &&
    											t.getEncargado().getId().equals(turno.getEncargado().getId()))) {
    			throw new EncargadoOcupadoException("No puede crearse el turno. El encargado tiene otro turno registrado en la fecha " 
    					+ turno.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm 'hs'")));
    		}
    	}
		
		if(turno.getCupo() > turno.getSala().getCapacidad()) {
			throw new CupoInvalidoException("No se puede crear el turno, excede la capacidad de la sala");
		}
    	
    	turnoRepository.save(turno);
    }
}
