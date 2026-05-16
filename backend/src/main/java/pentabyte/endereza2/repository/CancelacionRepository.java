package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Cancelacion;




@Repository
public interface CancelacionRepository extends JpaRepository<Cancelacion, Long> {
    long countByClienteId(Long clienteId);
}