package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Turno;

import java.time.LocalDateTime;
import java.util.List;



@Repository
public interface TurnoRepository extends JpaRepository<Turno,Long> {

   List<Turno> findByActividadIdAndFechaHoraAfterOrderByFechaHoraAsc(Long actividadId, LocalDateTime fechaActual);
   List<Turno> findByActividadIdAndFechaHoraBetween(Long actividadId, LocalDateTime inicio, LocalDateTime fin);
   List<Turno> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);
}
