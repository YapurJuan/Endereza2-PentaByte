package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Cliente;
import java.util.*;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Spring busca automáticamente: Cliente -> Persona (entidad) -> Dni (atributo)
    Optional<Cliente> findByPersonaDni(String dni);
}