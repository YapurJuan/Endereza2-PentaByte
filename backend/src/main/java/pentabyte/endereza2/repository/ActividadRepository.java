package pentabyte.endereza2.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pentabyte.endereza2.entity.Actividad;

@Repository
public interface ActividadRepository extends JpaRepository<Actividad, Long> {
	public Optional<Actividad> findByNombre(String nombre);
	public Optional<Actividad> findByNombreAndActivoTrue(String nombre);
	public List<Actividad> findByActivoTrue();
	List<Actividad> findByActivo(boolean activo);
}
