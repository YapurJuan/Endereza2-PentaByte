package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Persona;

@Repository // indica a Spring Boot que esto es un repositorio
public interface PersonaRepository extends JpaRepository<Persona, Long> {
    // JpaRepository<claseQueManeja, tipoDeDato>
Optional<Persona> findByEmail(String email);
    // Spring Boot programa el CRUD por detras
}
