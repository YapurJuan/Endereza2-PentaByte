package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Persona;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Cliente findByPersona(Persona persona);
    Optional<Cliente> findByPersonaDni(String dni);

}
