package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Turno;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;



@Repository
public interface TurnoRepository extends JpaRepository<Turno,Long> {
	public Optional<Turno> findByIdAndActivoTrue(Long id);
	
	public List<Turno> findByFechaHoraAndActivoTrue(LocalDateTime fechaHora);

    List<Turno> findByActividadIdAndActivoTrue(Long actividadId);

	List<Turno> findByActividadIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(Long actividadId, LocalDateTime fechaActual);
    List<Turno> findByActividadIdAndFechaHoraBetweenAndActivoTrue(Long actividadId, LocalDateTime inicio, LocalDateTime fin);
   List<Turno> findByFechaHoraBetweenAndActivoTrue(LocalDateTime inicio, LocalDateTime fin);
    // Buscar por grupo de recurrencia trayendo solo los activos
   List<Turno> findByGroupIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(String groupId, LocalDateTime fecha);

   boolean existsBySalaIdAndFechaHoraAndIdNot(Long salaId, LocalDateTime fechaHora, Long id);
// 1. Busca los turnos habituales (mismo grupo) que estén activos en el mes
   List<Turno> findByGroupIdAndActivoTrueAndFechaHoraBetween(String groupId, LocalDateTime inicio, LocalDateTime fin);

   // 2. Busca los turnos para sugerir alternativas (misma actividad) activos en el mes
   List<Turno> findByActividadIdAndActivoTrueAndFechaHoraBetween(Long actividadId, LocalDateTime inicio, LocalDateTime fin);


    @Modifying // Obligatorio para operaciones de UPDATE o DELETE
    @Query("UPDATE Turno t SET t.activo = false WHERE t.actividad.id = :actividadId AND t.activo = true")
    void desactivarTurnosPorActividadId(@Param("actividadId") Long actividadId);


   List<Turno> findByActividadId(Long actividadId);
   
   
   @Query("SELECT t FROM Turno t WHERE t.actividad.id = :actividadId AND t.activo = true AND t.fechaHora >= :hoy " +
          "AND t.id IN (SELECT MIN(t2.id) FROM Turno t2 WHERE t2.actividad.id = :actividadId " +
          "AND t2.activo = true AND t2.fechaHora >= :hoy GROUP BY t2.groupId)")
   List<Turno> findTurnosBasePorActividadAgrupados(@Param("actividadId") Long actividadId, @Param("hoy") LocalDateTime hoy);

}
