package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Penalizacion;

@Repository
public interface PenalizacionRepository extends JpaRepository<Penalizacion,Long> {
}
