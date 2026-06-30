package pentabyte.endereza2.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.Suscripcion;
import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
@Repository
public interface SuscripcionRepository extends JpaRepository<Suscripcion,Long> {
    List<Suscripcion> findByClienteIdAndActivoTrue(Long clienteId);
	
	// Busca suscripciones fantasmas creadas hace más de 15 minutos
    List<Suscripcion> findByPendienteTrueAndFechaInicioBefore(LocalDateTime limite);

    boolean existsByClienteIdAndTurnoActividadIdAndFechaInicioAndPendienteFalseAndActivoTrue(
            Long clienteId, Long actividadId, LocalDateTime fechaInicio);
	Optional<Suscripcion> findByClienteIdAndTurnoActividadIdAndPendienteTrue(Long clienteId, Long actividadId);
    
    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Suscripcion s JOIN s.pagos p WHERE s.activo = true")
    BigDecimal sumarIngresosPorAbonos();

    @Query("SELECT COALESCE(SUM(s.costo), 0) FROM Suscripcion s WHERE s.activo = true")
    BigDecimal sumarCostoTotalAbonos();
}
