package pentabyte.endereza2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.ListaEspera;

@Repository
public interface ListaEsperaRepository extends JpaRepository<ListaEspera,Long> {
	List<ListaEspera> findByTurnoIdOrderByPrioridadAltaDescFechaHoraAsc(Long turnoId);
}
