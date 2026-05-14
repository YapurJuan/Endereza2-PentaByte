import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pentabyte.endereza2.repository.ReservaRepository;
import pentabyte.endereza2.repository.TurnoRepository;
import pentabyte.endereza2.repository.SuscripcionRepository;
import pentabyte.endereza2.repository.ClienteRepository;
import pentabyte.endereza2.entity.suscripcion;
import pentabyte.endereza2.entity.turno;
@Service
public class ClienteService {
    @Autowired
    private TurnoRepository turnoRepository;
    
    @Autowired
    private ReservaRepository reservaRepository;
    
    @Autowired
    private SuscripcionRepository suscripcionRepository;    

}
