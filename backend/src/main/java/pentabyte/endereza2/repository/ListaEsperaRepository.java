package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.ListaEspera;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoListaEspera;
import java.util.Optional;
import java.util.*;

@Repository
public interface ListaEsperaRepository extends JpaRepository<ListaEspera,Long> {

    Optional<ListaEspera> findFirstByTurnoIdAndEstadoOrderByFechaHoraAsc(Long turnoId, EstadoListaEspera estado);

    boolean existsByClienteAndTurnoAndEstadoIn(Cliente cli, Turno turno, List<EstadoListaEspera> estados);
}
