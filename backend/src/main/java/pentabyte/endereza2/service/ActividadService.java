package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.exception.ActividadExistenteException;
import pentabyte.endereza2.exception.CostoSuscripcionInvalidoException;
import pentabyte.endereza2.repository.ActividadRepository;

@Service
public class ActividadService {

	private final ActividadRepository actividadRepository;

	@Autowired
	public ActividadService(ActividadRepository actividadRepository) {
		this.actividadRepository = actividadRepository;
	}

	public List<Actividad> listarTodas() {
		return actividadRepository.findAll();
	}

	@Transactional
	public Actividad crearActividad(Actividad actividad) {
		Optional<Actividad> busqueda = actividadRepository.findByNombre(actividad.getNombre());

		if (busqueda.isPresent()) {
			throw new ActividadExistenteException("Ya existe una actividad con ese nombre.");
		}
		BigDecimal costoPorCuatro = actividad.getCosto().multiply(BigDecimal.valueOf(4));
		if (actividad.getCostoSuscripcion().compareTo(costoPorCuatro) >= 0) {
		    throw new CostoSuscripcionInvalidoException("El precio con suscripción debe ser menor al precio normal...");
		}
		return actividadRepository.save(actividad);
	}
}
