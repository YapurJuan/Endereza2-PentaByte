package pentabyte.endereza2.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pentabyte.endereza2.dto.ActividadDTO;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.exception.ActividadExistenteException;
import pentabyte.endereza2.exception.ActividadNoEncontradaException; // Import the new exception
import pentabyte.endereza2.exception.CostoSuscripcionInvalidoException;
import pentabyte.endereza2.repository.ActividadRepository;
import pentabyte.endereza2.repository.TurnoRepository;


@Service
public class ActividadService {

	private final ActividadRepository actividadRepository;
	private final TurnoRepository turnoRepository; // 1. INYECTAR EL REPOSITORIO DE TURNOS
	private final TurnoService turnoService;


	public ActividadService(ActividadRepository actividadRepository, TurnoRepository turnoRepository,
	                        TurnoService turnoService) {
		this.turnoRepository = turnoRepository; // 2. ASIGNARLO EN EL CONSTRUCTOR
		this.actividadRepository = actividadRepository;
		this.turnoService = turnoService;
	}

	public List<ActividadDTO> listarTodas() {
		List<ActividadDTO> actividades = actividadRepository.findByActivoTrue().stream()
                .map(ActividadDTO::fromEntity)
                .collect(Collectors.toList());

		return actividades;
	}

	@Transactional
	@PreAuthorize("hasAuthority('ROL_ADMIN')")
	public Actividad crearActividad(Actividad actividad) {
		Optional<Actividad> busqueda = actividadRepository.findByNombreAndActivoTrue(actividad.getNombre());

		if (busqueda.isPresent()) {
			throw new ActividadExistenteException("Ya existe una actividad con ese nombre.");
		}
		BigDecimal costoPorCuatro = actividad.getCosto().multiply(BigDecimal.valueOf(4));
		if (actividad.getCostoSuscripcion().compareTo(costoPorCuatro) >= 0) {
		    throw new CostoSuscripcionInvalidoException("El precio con suscripción debe ser menor al precio normal...");
		}
		return actividadRepository.save(actividad);
	}

	@Transactional
	@PreAuthorize("hasAuthority('ROL_ADMIN')")
	public Actividad actualizarActividad(Long id, Actividad actividadActualizada) {
		Actividad actividadExistente = actividadRepository.findById(id)
				.orElseThrow(() -> new ActividadNoEncontradaException("Actividad no encontrada con ID: " + id));

		// Si la actividad está marcada como eliminada, no se puede modificar
		if (!actividadExistente.isActivo()) {
			throw new ActividadNoEncontradaException("No se puede modificar una actividad eliminada.");
		}

		// Validar si el nuevo nombre ya existe en otra actividad (excluyendo la actual)
		Optional<Actividad> busquedaPorNombre = actividadRepository.findByNombreAndActivoTrue(actividadActualizada.getNombre());
		if (busquedaPorNombre.isPresent() && !busquedaPorNombre.get().getId().equals(id)) {
			throw new ActividadExistenteException("Ya existe otra actividad con el nombre: " + actividadActualizada.getNombre());
		}

		if (actividadActualizada.getCostoSuscripcion().compareTo(actividadActualizada.getCosto().multiply(new BigDecimal("4"))) >= 0) {
			throw new CostoSuscripcionInvalidoException("El precio con suscripción debe ser menor al precio normal de 4 clases");
		}

		actividadExistente.setNombre(actividadActualizada.getNombre());
		actividadExistente.setDescripcion(actividadActualizada.getDescripcion());
		actividadExistente.setCosto(actividadActualizada.getCosto());
		actividadExistente.setCostoSuscripcion(actividadActualizada.getCostoSuscripcion());

		return actividadRepository.save(actividadExistente);
	}

	@Transactional
	@PreAuthorize("hasAuthority('ROL_ADMIN')")
	public void eliminarActividad(Long id) {
		Actividad actividad = actividadRepository.findById(id)
				.orElseThrow(() -> new ActividadNoEncontradaException("No se puede eliminar. Actividad no encontrada con ID: " + id));
		
		actividad.setActivo(false);
		actividadRepository.save(actividad);

		// 3. Borrado lógico en cascada de todos sus turnos asociados
		List<Turno> turnos = turnoRepository.findByActividadIdAndActivoTrue(id);

		for(Turno t : turnos) {
			this.turnoService.eliminarOcurrencia(t.getId());
		}
	}
}