package pentabyte.endereza2.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pentabyte.endereza2.entity.Cliente;
import pentabyte.endereza2.entity.Persona;
import java.util.Optional;
import pentabyte.endereza2.entity.Turno;
import pentabyte.endereza2.enums.EstadoListaEspera;

import java.util.*;


import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Cliente findByPersona(Persona persona);


	Optional<Cliente> findByPersona_Id(Long idPersona);


    Optional<Cliente> findByPersonaDni(String dni);
    //boolean existsByCliente_IdAndAsistencia(Long clienteId, boolean estado);
    

}
