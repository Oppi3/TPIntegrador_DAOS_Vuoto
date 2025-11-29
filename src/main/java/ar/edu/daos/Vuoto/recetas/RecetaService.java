package ar.edu.daos.Vuoto.recetas;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecetaService {

    private final RecetaRepository recetaRepository;

    public RecetaService(RecetaRepository recetaRepository) {
        this.recetaRepository = recetaRepository;
    }

    public List<Receta> listarTodas() {
        return recetaRepository.findAll();
    }

    public Receta buscarPorId(Long id) {
        return recetaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Receta no encontrada"));
    }

    public Receta crear(Receta receta) {
        // Validación simple: nombre único
        recetaRepository.findByNombre(receta.getNombre())
                .ifPresent(r -> {
                    throw new IllegalArgumentException("Ya existe una receta con ese nombre");
                });

        receta.setId(null); // forzamos creación nueva
        return recetaRepository.save(receta);
    }

    public Receta actualizar(Long id, Receta datos) {
        Receta existente = buscarPorId(id);

        // Si cambió el nombre, verificamos que no exista en otra receta
        if (!existente.getNombre().equals(datos.getNombre())) {
            recetaRepository.findByNombre(datos.getNombre())
                    .ifPresent(r -> {
                        throw new IllegalArgumentException("Ya existe una receta con ese nombre");
                    });
        }

        existente.setNombre(datos.getNombre());
        existente.setPesoRacion(datos.getPesoRacion());
        existente.setCaloriasPorRacion(datos.getCaloriasPorRacion());

        return recetaRepository.save(existente);
    }

    public void eliminar(Long id) {
        Receta existente = buscarPorId(id);
        recetaRepository.delete(existente);
    }
}
