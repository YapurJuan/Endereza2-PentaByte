package pentabyte.endereza2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.repository.ActividadRepository;
import pentabyte.endereza2.exception.ActividadExistenteException;
import pentabyte.endereza2.exception.CostoSuscripcionInvalidoException;

import java.util.List;
import java.util.Optional;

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
	@PreAuthorize("hasAuthority('ROL_ADMIN')")
	public Actividad crearActividad(Actividad actividad) {
		Optional<Actividad> busqueda = actividadRepository.findByNombre(actividad.getNombre());

		if (busqueda.isPresent()) {
			throw new ActividadExistenteException("Ya existe una actividad con ese nombre.");
		}
		if (actividad.getCostoSuscripcion() >= (actividad.getCosto() * 4)) {
			throw new CostoSuscripcionInvalidoException("El precio con suscripción debe ser menor al precio normal de 4 clases");
		}
		return actividadRepository.save(actividad);
	}
}
