package pentabyte.endereza2.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Reserva;
import pentabyte.endereza2.enums.EstadoPago;
import java.math.BigDecimal;
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    // 1. Verificar si el cliente ya tiene una reserva activa para ese turno (Baja Lógica)
    boolean existsByTurnoIdAndClienteIdAndActivoTrue(Long turnoId, Long clienteId);

    // 2. Contar solo los cupos que están REALMENTE ocupados (Baja Lógica)
    long countByTurnoIdAndPendienteTrue(Long turnoId);
    long countByTurnoIdAndActivoTrue(Long turnoId);

    boolean existsByActivoTrueAndTurnoIdAndClienteId(Long turnoId, Long clienteId);

    
    long countByTurnoIdAndActivoTrueAndPendienteFalse(Long turnoId);
    
    boolean existsByTurnoIdAndClienteIdAndPendienteFalse(Long turnoId, Long clienteId);

    // 2. Buscador de fantasmas: Traemos la reserva pendiente para ese turno específico
    Optional<Reserva> findByTurnoIdAndClienteIdAndPendienteTrue(Long turnoId, Long clienteId);

    //JOIN FETCH precarga las relaciones conflictivas
    @Query("SELECT DISTINCT r FROM Reserva r " +
           "LEFT JOIN FETCH r.pagos " +
           "JOIN FETCH r.cliente c " +
           "JOIN FETCH c.persona " +
           "WHERE r.turno.id = :turnoId AND r.activo = true")
    List<Reserva> findByTurnoId(@Param("turnoId") Long turnoId);
    

    boolean existsByTurnoIdAndClienteId(Long turnoId, Long clienteId);

    // El método que charlamos recién para la lista
    List<Reserva> findByClienteId(Long clienteId);

    List<Reserva> findByClienteAndEstadoPagoAndActivoTrue(Cliente cliente,EstadoPago estadoPago);

    // 🛠️ MÉTODO 2: Para contar cuántas reservas activas tiene ya ese turno
    
    void deleteBySuscripcionId(Long suscripcionId);
    
    List<Reserva> findByPendienteTrueAndFechaCreacionBefore(LocalDateTime limite);
    
    List<Reserva> findByEstadoPagoAndFechaCreacionBefore(EstadoPago estado, LocalDateTime limite);
    List<Reserva> findBySuscripcionId(Long suscripcionId);
    long countByTurnoId(Long idTurno);

    boolean existsByTurnoIdAndActivoTrue(long idTurno);

    Optional<Reserva> findFirstByClienteIdAndActivoTrueAndTurno_FechaHoraBetween(
        Long clienteId, 
        LocalDateTime inicioVentana, 
        LocalDateTime finVentana
    );
    

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Reserva r JOIN r.pagos p WHERE r.suscripcion IS NULL AND r.activo = true")
    BigDecimal sumarIngresosPorReservasIndividuales();

    // Suma el COSTO TOTAL de las reservas sueltas activas
    @Query("SELECT COALESCE(SUM(r.costo), 0) FROM Reserva r WHERE r.suscripcion IS NULL AND r.activo = true")
    BigDecimal sumarCostoTotalReservasIndividuales();

    // Cuenta las reservas agrupándolas por la actividad asociada al turno
    @Query("SELECT a.nombre, COUNT(r.id) " +
           "FROM Reserva r " +
           "JOIN r.turno t " +
           "JOIN t.actividad a " +
           "WHERE r.activo = true " +
           "GROUP BY a.nombre " +
           "ORDER BY COUNT(r.id) DESC") // Los ordena del más popular al menos popular
    List<Object[]> contarReservasPorActividad();
    boolean existsByCliente_IdAndAsistencia(Long  clienteId, String estado);
    boolean existsByClienteIdAndActivo(Long clienteId, boolean activo);

    // 1. INGRESOS REALES: Suma los pagos de reservas individuales (sin suscripción) para una actividad
    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Reserva r " +
           "JOIN r.pagos p " +
           "JOIN r.turno t " +
           "WHERE t.actividad.id = :actividadId " +
           "AND r.activo = true " +
           "AND r.suscripcion IS NULL")
    BigDecimal sumarIngresosIndividualesPorActividad(@Param("actividadId") Long actividadId);

    // 2. COSTO TOTAL: Suma el costo base de las reservas individuales para una actividad
    @Query("SELECT COALESCE(SUM(r.costo), 0) FROM Reserva r " +
           "JOIN r.turno t " +
           "WHERE t.actividad.id = :actividadId " +
           "AND r.activo = true " +
           "AND r.suscripcion IS NULL")
    BigDecimal sumarCostoIndividualesPorActividad(@Param("actividadId") Long actividadId);
    Optional<Reserva> findFirstBySuscripcionIdAndActivoTrueAndTurno_FechaHoraBetween(
    Long suscripcionId, 
    LocalDateTime inicio, 
    LocalDateTime fin
);
}
