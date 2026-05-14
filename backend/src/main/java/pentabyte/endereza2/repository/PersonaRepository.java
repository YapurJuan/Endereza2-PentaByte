package pentabyte.endereza2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Persona;
import java.util.Optional;

@Repository // indica a Spring Boot que esto es un repositorio
public interface PersonaRepository extends JpaRepository<Persona, Long> {
    // JpaRepository<claseQueManeja, tipoDeDato>

    // Spring Boot programa el CRUD por detras


    // El método que usará Spring Security para buscar al usuario
    Optional<Persona> findByDni(String dni);

    Optional<Persona> findByEmail(String email);
}
