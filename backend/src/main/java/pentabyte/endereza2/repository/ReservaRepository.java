package pentabyte.endereza2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.Reserva;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva,Long> {
    long countByTurnoId(Long turnoId);
    
    List<Reserva> findBySuscripcionId(Long suscripcionId);
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reserva r WHERE r.turno.id = :turnoId AND r.cliente.id = :clienteId")
    boolean existsByTurnoIdAndClienteId(Long turnoId, Long clienteId);
}
