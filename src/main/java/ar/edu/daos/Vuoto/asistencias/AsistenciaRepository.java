package ar.edu.daos.Vuoto.asistencias;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    // Por ahora no necesitamos métodos extra
}
