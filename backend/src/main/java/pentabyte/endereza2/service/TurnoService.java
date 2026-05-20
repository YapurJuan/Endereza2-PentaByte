package pentabyte.endereza2.service;

import org.springframework.stereotype.Service;

import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.repository.TurnoRepository;

@Service
public class TurnoService {
	private final TurnoRepository turnoRepository;

    public TurnoService(TurnoRepository turnoRepository) {
        this.turnoRepository = turnoRepository;
    }

    public Turno buscarPorId(Long idTurno) {

        return turnoRepository.findById(idTurno)
                .orElseThrow(() -> new RuntimeException("Error: No se encontró ningún turno con el ID " + idTurno));
    }
}
