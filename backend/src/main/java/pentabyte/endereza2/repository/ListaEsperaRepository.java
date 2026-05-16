package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.ListaEspera;
import pentabyte.endereza2.enums.EstadoListaEspera;
import java.util.Optional;

@Repository
public interface ListaEsperaRepository extends JpaRepository<ListaEspera,Long> {

    Optional<ListaEspera> findFirstByTurnoIdAndEstadoOrderByFechaHoraAsc(Long turnoId, EstadoListaEspera estado);
}
