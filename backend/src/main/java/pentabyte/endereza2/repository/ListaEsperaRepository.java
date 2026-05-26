package pentabyte.endereza2.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.ListaEspera;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoListaEspera;

@Repository
public interface ListaEsperaRepository extends JpaRepository<ListaEspera,Long> {

	@Query("SELECT l FROM ListaEspera l WHERE l.turno.id = :turnoId " +
	           "ORDER BY CASE WHEN l.suscripcion IS NOT NULL THEN 1 ELSE 0 END DESC, l.fechaHora ASC")
	    List<ListaEspera> findByTurnoIdOrdenadoPorPrioridad(@Param("turnoId") Long turnoId);
	
	void deleteBySuscripcionId(Long suscripcionId);
	
	List<ListaEspera> findBySuscripcionId(Long suscripcionId);

    Optional<ListaEspera> findFirstByTurnoIdAndEstadoOrderByFechaHoraAsc(Long turnoId, EstadoListaEspera estado);

    boolean existsByClienteAndTurnoAndEstadoIn(Cliente cli, Turno turno, List<EstadoListaEspera> estados);

}
