package pentabyte.endereza2.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.dto.ResumenActividadDTO;
import pentabyte.endereza2.entity.Reseña;
import pentabyte.endereza2.enums.Valoracion;
@Repository
public interface ReseñaRepository extends JpaRepository<Reseña,Long> {
    List<Reseña> findByTurnoActividadIdAndValoracion(Long actividadId,Valoracion valoracion);
    @Query("SELECT new pentabyte.endereza2.dto.ResumenActividadDTO(a.id, a.nombre, AVG(r.valoracion), COUNT(r)) " +
            "FROM Resena r JOIN r.reserva res JOIN res.turno t JOIN t.actividad a " +
            "GROUP BY a.id, a.nombre")
     List<ResumenActividadDTO> obtenerResumenPorActividad();

     // 2. Para la distribución de barras (Cuántos 5, cuántos 4...)
     @Query("SELECT r.valoracion, COUNT(r) FROM Resena r " +
            "WHERE r.reserva.turno.actividad.id = :actividadId " +
            "GROUP BY r.valoracion")
     List<Object[]> contarDistribucionEstrellas(@Param("actividadId") Long actividadId);

     // 3. Traer SOLO los comentarios que tienen texto escrito (para la parte de abajo)
     @Query("SELECT r FROM Resena r " +
            "WHERE r.reserva.turno.actividad.id = :actividadId " +
            "AND r.descripcion IS NOT NULL AND TRIM(r.descripcion) != '' " +
            "ORDER BY r.fechaCreacion DESC")
     List<Reseña> buscarComentariosValidosPorActividad(@Param("actividadId") Long actividadId);
}
