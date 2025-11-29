package ar.edu.daos.Vuoto.raciones;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class RacionService {

    private final RacionRepository racionRepository;

    public RacionService(RacionRepository racionRepository) {
        this.racionRepository = racionRepository;
    }

    public List<Racion> listarTodas() {
        return racionRepository.findAll();
    }

    public Racion buscarPorId(Long id) {
        return racionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ración no encontrada"));
    }

    public Racion crear(Racion racion) {
        // Validar fechas
        validarFechas(racion.getFechaPreparacion(), racion.getFechaVencimiento());

        // stockRestante lo maneja el sistema: al crear es igual al preparado
        racion.setId(null); // forzamos creación nueva
        racion.setStockRestante(racion.getStockPreparado());

        return racionRepository.save(racion);
    }

    public Racion actualizar(Long id, Racion datos) {
        Racion existente = buscarPorId(id);

        // Validar fechas del objeto que viene
        validarFechas(datos.getFechaPreparacion(), datos.getFechaVencimiento());

        // Actualizamos solo los campos permitidos (NO stockRestante)
        existente.setStockPreparado(datos.getStockPreparado());
        existente.setRecetaId(datos.getRecetaId());
        existente.setFechaPreparacion(datos.getFechaPreparacion());
        existente.setFechaVencimiento(datos.getFechaVencimiento());

        // stockRestante se mantiene como esté (lo manejará S03 Asistencias)
        return racionRepository.save(existente);
    }

    public void eliminar(Long id) {
        Racion existente = buscarPorId(id);
        racionRepository.delete(existente);
    }

    private void validarFechas(LocalDate fechaPrep, LocalDate fechaVto) {
        if (fechaPrep == null || fechaVto == null) {
            throw new IllegalArgumentException("Las fechas de preparación y vencimiento son obligatorias");
        }
        // fechaVencimiento debe ser posterior a fechaPreparacion
        if (!fechaVto.isAfter(fechaPrep)) {
            throw new IllegalArgumentException("La fecha de vencimiento debe ser posterior a la fecha de preparación");
        }
    }
}
