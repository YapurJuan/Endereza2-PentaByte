package pentabyte.endereza2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.Reserva;
import java.util.List;

@Repository

public interface ReservaRepository extends JpaRepository<Reserva,Long> {
    long countByTurnoIdAndActivoTrue(Long turnoId);
    
    List<Reserva> findBySuscripcionIdAndActivoTrue(Long suscripcionId);




    //JOIN FETCH precarga las relaciones conflictivas
    @Query("SELECT DISTINCT r FROM Reserva r " +
           "LEFT JOIN FETCH r.pagos " +
           "JOIN FETCH r.cliente c " +
           "JOIN FETCH c.persona " +
           "WHERE r.turno.id = :turnoId AND r.activo = true")
    List<Reserva> findByTurnoId(@Param("turnoId") Long turnoId);
    
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Reserva r WHERE r.turno.id = :turnoId AND r.cliente.id = :clienteId AND r.activo = true")
    boolean existsByTurnoIdAndClienteId(Long turnoId, Long clienteId);

    
    long countByTurnoId(Long turnoId);



    // El método que charlamos recién para la lista
    List<Reserva> findByClienteId(Long clienteId);



}

