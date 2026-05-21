package pentabyte.endereza2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Reserva;
import java.util.List;
import pentabyte.endereza2.enums.EstadoPago;
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    //JOIN FETCH precarga las relaciones conflictivas
    @Query("SELECT DISTINCT r FROM Reserva r " +
           "LEFT JOIN FETCH r.pagos " +
           "JOIN FETCH r.cliente c " +
           "JOIN FETCH c.persona " +
           "WHERE r.turno.id = :turnoId")
    List<Reserva> findByTurnoId(@Param("turnoId") Long turnoId);
    
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reserva r WHERE r.turno.id = :turnoId AND r.cliente.id = :clienteId")
    boolean existsByTurnoIdAndClienteId(Long turnoId, Long clienteId);

    // El método que charlamos recién para la lista
    List<Reserva> findByClienteId(Long clienteId);

    List<Reserva> findByClienteAndEstadoPago(Cliente cliente,EstadoPago estadoPago);

    // 🛠️ MÉTODO 2: Para contar cuántas reservas activas tiene ya ese turno
    long countByTurnoId(Long idTurno);
}