package ar.edu.daos.Vuoto.recetas;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RecetaRepository extends JpaRepository<Receta, Long> {

    Optional<Receta> findByNombre(String nombre);
}
