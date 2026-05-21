package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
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

   List<Turno> findByActividadIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(Long actividadId, LocalDateTime fechaActual);
   // 🛠️ AGREGÁ ESTA LÍNEA PARA PRUEBAS: Trae los 4 turnos de una
   List<Turno> findByGroupIdAndActivoTrueAndFechaHoraAfterOrderByFechaHoraAsc(String groupId, LocalDateTime fechaActual);

   List<Turno> findByActividadId(Long actividadId);
}
