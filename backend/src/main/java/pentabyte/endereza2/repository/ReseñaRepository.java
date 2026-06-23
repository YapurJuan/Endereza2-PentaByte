package pentabyte.endereza2.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.enums.Valoracion;
import pentabyte.endereza2.entity.Cliente;

@Repository
public interface ReseñaRepository extends JpaRepository<Reseña,Long> {
    List<Reseña> findByTurnoActividadIdAndValoracion(Long actividadId,Valoracion valoracion);
    List<Reseña> findAllByCliente(Cliente cliente); // Debe llamarse exactamente así
}
