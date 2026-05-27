package pentabyte.endereza2.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.Suscripcion;
import java.util.List;
@Repository
public interface SuscripcionRepository extends JpaRepository<Suscripcion,Long> {
    List<Suscripcion> findByClienteIdAndActivoTrue(Long clienteId);
	
	// Busca suscripciones fantasmas creadas hace más de 15 minutos
    List<Suscripcion> findByPendienteTrueAndFechaInicioBefore(LocalDateTime limite);

    boolean existsByClienteIdAndTurnoActividadIdAndFechaInicioAndPendienteFalseAndActivoTrue(
            Long clienteId, Long actividadId, LocalDateTime fechaInicio);
	Optional<Suscripcion> findByClienteIdAndTurnoActividadIdAndPendienteTrue(Long clienteId, Long actividadId);
}
