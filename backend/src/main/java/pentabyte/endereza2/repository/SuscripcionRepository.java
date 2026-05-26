package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Suscripcion;
import java.util.List;
@Repository
public interface SuscripcionRepository extends JpaRepository<Suscripcion,Long> {
    List<Suscripcion> findByClienteIdAndActivoTrue(Long clienteId);
}
