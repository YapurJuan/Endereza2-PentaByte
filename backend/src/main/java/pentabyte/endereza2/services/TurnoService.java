package pentabyte.endereza2.services;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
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
    public Turno crearTurno(Turno turnoBase) {
    	//el turno llega solo con los ids entonces busco los objetos completos y los seteo
    	Sala salaReal = salaRepository.findById(turnoBase.getSala().getId())
    			.orElseThrow(() -> new RuntimeException("Sala no encontrada"));
    	Persona encargadoReal = personaRepository.findById(turnoBase.getEncargado().getId())
    			.orElseThrow(() -> new RuntimeException("Encargado no encontrado"));
    	Actividad actividadReal = actividadRepository.findById(turnoBase.getActividad().getId())
    			.orElseThrow(() -> new RuntimeException("Actividad no encontrada"));
    	turnoBase.setSala(salaReal);
    	turnoBase.setEncargado(encargadoReal);
    	turnoBase.setActividad(actividadReal);

    	//defino el limite un anio despues de la fecha seleccinada
    	LocalDateTime fechaActual = turnoBase.getFechaHora();
    	LocalDateTime fechaLimite = fechaActual.plusYears(1);
    	
    	//itero mientras no agregue todas las ocurrencias del anio
    	while (fechaActual.isBefore(fechaLimite)) {
    		// Creamos la instancia para esta semana específica
            Turno ocurrencia = new Turno();
            ocurrencia.setCupo(turnoBase.getCupo());
            ocurrencia.setActividad(turnoBase.getActividad());
            ocurrencia.setSala(turnoBase.getSala());
            ocurrencia.setEncargado(turnoBase.getEncargado());
            
            // Asignamos la fecha calculada en esta iteración
            ocurrencia.setFechaHora(fechaActual);

            // Ejecutamos tus validaciones y guardamos
            this.validarYGuardar(ocurrencia);

            // Saltamos a la semana siguiente para la próxima iteración
            fechaActual = fechaActual.plusWeeks(1);
    	}
    	
    	return turnoBase;
    }
    
    private void validarYGuardar(Turno turno) {
    	List<Turno> busqueda = turnoRepository.findByFechaHora(turno.getFechaHora());
    	
    	if(!busqueda.isEmpty()) {
    		if(busqueda.stream().anyMatch(t -> t.getSala().getId().equals(turno.getSala().getId()))) {
    			throw new SalaOcupadaException("No se puede crear el turno. La sala seleccionada para el turno se encuentra ocupada en esa fecha");
    		}
    		
    		if(busqueda.stream().anyMatch(t -> t.getEncargado().getId().equals(turno.getEncargado().getId()))) {
    			throw new EncargadoOcupadoException("No puede crearse el turno. El encargado tiene otro turno registrado en esa fecha");
    		}
    	}
		
		if(turno.getCupo() > turno.getSala().getCapacidad()) {
			throw new CupoInvalidoException("No se puede crear el turno, excede la capacidad de la sala");
		}
    	
    	turnoRepository.save(turno);
    }
}
