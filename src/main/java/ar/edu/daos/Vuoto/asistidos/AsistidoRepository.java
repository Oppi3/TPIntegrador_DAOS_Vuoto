package ar.edu.daos.Vuoto.asistidos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AsistidoRepository extends JpaRepository<Asistido, Long> {

    Optional<Asistido> findByNombreCompleto(String nombreCompleto);

    Optional<Asistido> findByDni(String dni);
}
