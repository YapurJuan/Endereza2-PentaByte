package pentabyte.endereza2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pentabyte.endereza2.entity.Actividad;
import pentabyte.endereza2.repository.ActividadRepository;

import java.util.List;

@Service
public class ActividadService {
	
	@Autowired
	private ActividadRepository actividadRepository;
	
	public List<Actividad> listarTodas() {
        return actividadRepository.findAll();
    }
}
