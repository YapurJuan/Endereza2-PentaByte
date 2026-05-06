package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Pago;

@Repository
public interface PagoRepository extends JpaRepository<Pago,Long> {
}
