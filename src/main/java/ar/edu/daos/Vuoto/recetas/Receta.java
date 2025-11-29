package ar.edu.daos.Vuoto.recetas;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "recetas")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private Double pesoRacion;

    @Column(nullable = false)
    private Integer caloriasPorRacion;

    // === Getters y setters ===

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Double getPesoRacion() {
        return pesoRacion;
    }

    public void setPesoRacion(Double pesoRacion) {
        this.pesoRacion = pesoRacion;
    }

    public Integer getCaloriasPorRacion() {
        return caloriasPorRacion;
    }

    public void setCaloriasPorRacion(Integer caloriasPorRacion) {
        this.caloriasPorRacion = caloriasPorRacion;
    }
}
