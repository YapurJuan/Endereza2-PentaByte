package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Penalizacion;
import pentabyte.endereza2.entity.Cliente;

@Repository
public interface PenalizacionRepository extends JpaRepository<Penalizacion,Long> {
	
	boolean existsByClienteAndActivo(Cliente cliente, Boolean activa);
	boolean existsByClienteIdAndActivoTrue(Long clienteId);
    
    Penalizacion findByClienteIdAndActivoTrue(Long clienteId);
}
