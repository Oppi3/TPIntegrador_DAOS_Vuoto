package ar.edu.daos.Vuoto.asistencias;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "asistencias")
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idAsistido;

    @Column(nullable = false)
    private Long idRacion;

    @Column(nullable = false)
    private LocalDate fechaEntrega;

    // === Getters y setters ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdAsistido() {
        return idAsistido;
    }

    public void setIdAsistido(Long idAsistido) {
        this.idAsistido = idAsistido;
    }

    public Long getIdRacion() {
        return idRacion;
    }

    public void setIdRacion(Long idRacion) {
        this.idRacion = idRacion;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }
}
