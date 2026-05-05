package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Reserva;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva,Long> {
}
