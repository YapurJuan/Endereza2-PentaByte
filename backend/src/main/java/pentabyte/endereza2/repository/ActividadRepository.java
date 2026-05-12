package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Actividad;

@Repository
public interface ActividadRepository extends JpaRepository<Actividad, Long> {

}
