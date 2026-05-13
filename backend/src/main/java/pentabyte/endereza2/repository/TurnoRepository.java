package pentabyte.endereza2.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Turno;

@Repository
public interface TurnoRepository extends JpaRepository<Turno,Long> {
	public List<Turno> findByFechaHora(LocalDateTime fechaHora);
}
