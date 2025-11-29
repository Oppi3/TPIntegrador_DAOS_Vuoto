package ar.edu.daos.Vuoto.raciones;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RacionRepository extends JpaRepository<Racion, Long> {
    // Por ahora no necesitamos métodos extra
}
