package ar.edu.daos.Vuoto.asistidos;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AsistidoService {

    private final AsistidoRepository asistidoRepository;

    public AsistidoService(AsistidoRepository asistidoRepository) {
        this.asistidoRepository = asistidoRepository;
    }

    public List<Asistido> listarTodos() {
        return asistidoRepository.findAll();
    }

    public Asistido buscarPorId(Long id) {
        return asistidoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Asistido no encontrado"));
    }

    public Asistido crear(Asistido asistido) {
        // Validar nombre completo único
        asistidoRepository.findByNombreCompleto(asistido.getNombreCompleto())
                .ifPresent(a -> {
                    throw new IllegalArgumentException("Ya existe un asistido con ese nombre completo");
                });

        // Validar DNI único si viene cargado
        if (asistido.getDni() != null && !asistido.getDni().isBlank()) {
            asistidoRepository.findByDni(asistido.getDni())
                    .ifPresent(a -> {
                        throw new IllegalArgumentException("Ya existe un asistido con ese DNI");
                    });
        }

        asistido.setId(null); // forzamos creación
        return asistidoRepository.save(asistido);
    }

    public Asistido actualizar(Long id, Asistido datos) {
        Asistido existente = buscarPorId(id);

        // Si cambió el nombre, validamos
        if (!existente.getNombreCompleto().equals(datos.getNombreCompleto())) {
            asistidoRepository.findByNombreCompleto(datos.getNombreCompleto())
                    .ifPresent(a -> {
                        throw new IllegalArgumentException("Ya existe un asistido con ese nombre completo");
                    });
        }

        // Si cambió el DNI y no está vacío, validamos
        if (datos.getDni() != null && !datos.getDni().isBlank()) {
            if (existente.getDni() == null || !existente.getDni().equals(datos.getDni())) {
                asistidoRepository.findByDni(datos.getDni())
                        .ifPresent(a -> {
                            throw new IllegalArgumentException("Ya existe un asistido con ese DNI");
                        });
            }
        }

        existente.setDni(datos.getDni());
        existente.setNombreCompleto(datos.getNombreCompleto());
        existente.setDomicilio(datos.getDomicilio());
        existente.setFechaNacimiento(datos.getFechaNacimiento());
        existente.setEdad(datos.getEdad());
        existente.setIdCiudad(datos.getIdCiudad());

        return asistidoRepository.save(existente);
    }

    public void eliminar(Long id) {
        Asistido existente = buscarPorId(id);
        asistidoRepository.delete(existente);
    }
}
