package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Reembolso;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ReembolsoRepository extends JpaRepository<Reembolso, Long> {

    // Navegamos: r (Reembolso) -> reserva -> cliente -> id
    @Query("SELECT r FROM Reembolso r WHERE r.reserva.cliente.id = :idCliente AND r.utilizado = false AND r.tipoReembolso = 'CREDITO'")
    List<Reembolso> buscarCreditosDisponibles(@Param("idCliente") Long idCliente);

    void deleteByReservaId(Long reservaId);
}