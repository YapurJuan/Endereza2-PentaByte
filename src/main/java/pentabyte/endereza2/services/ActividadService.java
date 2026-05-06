package pentabyte.endereza2.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import pentabyte.endereza2.repository.ActividadRepository;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.exception.ActividadExistenteException;
import pentabyte.endereza2.exception.CostoSuscripcionInvalidoException;

@Service
public class ActividadService {
	private final ActividadRepository actividadRepository;

    // Spring inyecta la dependencia a través de este constructor
    @Autowired
    public ActividadService(ActividadRepository actividadRepository) {
        this.actividadRepository = actividadRepository;
    }
    
	@Transactional 
	public Actividad crearActividad(Actividad actividad) {
		Optional<Actividad> busqueda = actividadRepository.findByNombre(actividad.getNombre());
		
		if(busqueda.isPresent()) {
			throw new ActividadExistenteException("Ya existe una actividad con ese nombre.");
		}
		if(actividad.getCostoSuscripcion() >= actividad.getCosto()) {
			throw new CostoSuscripcionInvalidoException("El precio con suscripción debe ser menor al precio normal");
		}
		return actividadRepository.save(actividad);
	}
}
