package pentabyte.endereza2.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.dto.ResumenTurnoDTO;
import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.enums.Valoracion;
import pentabyte.endereza2.entity.Cliente;

@Repository
public interface ReseñaRepository extends JpaRepository<Reseña,Long> {
    List<Reseña> findByTurnoActividadIdAndValoracion(Long actividadId,Valoracion valoracion);

 // 1. Trae solo turnos con reseñas, su promedio y total de opiniones
    @Query("SELECT new pentabyte.endereza2.dto.ResumenTurnoDTO(t.id, a.nombre, t.fechaHora, AVG(r.valoracion), COUNT(r)) " +
           "FROM Reseña r JOIN r.turno t JOIN t.actividad a " +
           "GROUP BY t.id, a.nombre, t.fechaHora " +
           "ORDER BY t.fechaHora DESC")
    List<ResumenTurnoDTO> obtenerResumenPorTurno();

    // 2. Distribución de estrellas estilo Play Store para un turno específico
    @Query("SELECT r.valoracion, COUNT(r) FROM Reseña r " +
           "WHERE r.turno.id = :turnoId " +
           "GROUP BY r.valoracion")
    List<Object[]> contarDistribucionEstrellasPorTurno(@Param("turnoId") Long turnoId);

    // 3. Comentarios con texto de un turno específico
    @Query("SELECT r FROM Reseña r " +
           "WHERE r.turno.id = :turnoId " +
           "AND r.descripcion IS NOT NULL AND TRIM(r.descripcion) != ''")
    List<Reseña> buscarComentariosValidosPorTurno(@Param("turnoId") Long turnoId);

    List<Reseña> findAllByCliente(Cliente cliente); // Debe llamarse exactamente así
    
       boolean existsByTurnoIdAndClienteId(Long turnoId, Long clienteId);
}
