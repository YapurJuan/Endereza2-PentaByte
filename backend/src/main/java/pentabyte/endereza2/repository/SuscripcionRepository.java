package pentabyte.endereza2.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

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

    // 1. INGRESOS REALES: Suma los pagos de las suscripciones para una actividad
    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Suscripcion s " +
           "JOIN s.pagos p " +
           "JOIN s.turno t " +
           "WHERE t.actividad.id = :actividadId " +
           "AND s.activo = true")
    BigDecimal sumarIngresosSuscripcionPorActividad(@Param("actividadId") Long actividadId);

    // 2. COSTO TOTAL: Suma el costo base de las suscripciones para una actividad
    @Query("SELECT COALESCE(SUM(s.costo), 0) FROM Suscripcion s " +
           "JOIN s.turno t " +
           "WHERE t.actividad.id = :actividadId " +
           "AND s.activo = true")
    BigDecimal sumarCostoSuscripcionPorActividad(@Param("actividadId") Long actividadId);
}
