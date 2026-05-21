package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Cliente;
import java.util.Optional;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {


	Optional<Cliente> findByPersona_Id(Long idPersona);

    Optional<Cliente> findByPersonaDni(String dni);

}
