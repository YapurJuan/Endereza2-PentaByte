package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Reembolso;
import pentabyte.endereza2.enums.TipoReembolso;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ReembolsoRepository extends JpaRepository<Reembolso, Long> {

    // Navegamos: r (Reembolso) -> reserva -> cliente -> id
    @Query("SELECT r FROM Reembolso r WHERE r.reserva.cliente.id = :idCliente AND r.utilizado = false AND r.tipoReembolso = 'CREDITO'")
    List<Reembolso> buscarCreditosDisponibles(@Param("idCliente") Long idCliente);

    void deleteByReservaId(Long reservaId);
    
    List<Reembolso> findByTipoReembolsoOrderByFechaCreacionDesc(TipoReembolso tipoReembolso);
    
    @Query("SELECT r FROM Reembolso r WHERE r.tipoReembolso = :tipo " +
            "AND ((r.reserva IS NOT NULL AND r.reserva.cliente.persona.dni = :dni) " +
            "OR (r.suscripcion IS NOT NULL AND r.reserva.cliente.persona.dni = :dni)) " +
            "ORDER BY r.fechaCreacion DESC")
     List<Reembolso> findReembolsosDineroByDni(@Param("tipo") TipoReembolso tipo, @Param("dni") String dni);
    
    Optional<Reembolso> findById(Long id);
}