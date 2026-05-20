package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Reserva;
import java.util.*;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva,Long> {

    // 1. Verificar si el cliente ya tiene una reserva activa para ese turno (Baja Lógica)
    boolean existsByTurnoIdAndClienteIdAndActivaTrue(Long turnoId, Long clienteId);

    // 2. Contar solo los cupos que están REALMENTE ocupados (Baja Lógica)
    long countByTurnoIdAndActivaTrue(Long turnoId);

    // 3. El método viejo que tenías con la query manual (por si lo usás en otra parte)
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reserva r WHERE r.turno.id = :turnoId AND r.cliente.id = :clienteId")
    boolean existsByTurnoIdAndClienteId(Long turnoId, Long clienteId);

    List<Reserva> findByClienteId(Long clienteId);


    
}
