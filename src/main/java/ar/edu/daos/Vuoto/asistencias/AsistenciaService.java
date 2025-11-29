package ar.edu.daos.Vuoto.asistencias;

import ar.edu.daos.Vuoto.asistidos.AsistidoRepository;
import ar.edu.daos.Vuoto.raciones.Racion;
import ar.edu.daos.Vuoto.raciones.RacionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final AsistidoRepository asistidoRepository;
    private final RacionRepository racionRepository;

    public AsistenciaService(AsistenciaRepository asistenciaRepository,
                             AsistidoRepository asistidoRepository,
                             RacionRepository racionRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.asistidoRepository = asistidoRepository;
        this.racionRepository = racionRepository;
    }

    public List<Asistencia> listarTodas() {
        return asistenciaRepository.findAll();
    }

    public Asistencia buscarPorId(Long id) {
        return asistenciaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Asistencia no encontrada"));
    }

    public Asistencia crear(Asistencia asistencia) {
        // Validar que exista el asistido
        asistidoRepository.findById(asistencia.getIdAsistido())
                .orElseThrow(() -> new IllegalArgumentException("Asistido no encontrado"));

        // Validar que exista la ración
        Racion racion = racionRepository.findById(asistencia.getIdRacion())
                .orElseThrow(() -> new IllegalArgumentException("Ración no encontrada"));

        // Validar fecha de entrega
        validarFechaEntrega(asistencia.getFechaEntrega(), racion.getFechaVencimiento());

        // Validar stock de la ración (opcional pero lógico)
        if (racion.getStockRestante() == null || racion.getStockRestante() <= 0) {
            throw new IllegalArgumentException("No hay stock disponible para la ración seleccionada");
        }

        // Descontar 1 del stock restante
        racion.setStockRestante(racion.getStockRestante() - 1);
        racionRepository.save(racion);

        // Forzamos creación nueva
        asistencia.setId(null);
        return asistenciaRepository.save(asistencia);
    }

    public Asistencia actualizarSoloFecha(Long id, LocalDate nuevaFechaEntrega) {
        Asistencia existente = buscarPorId(id);

        Racion racion = racionRepository.findById(existente.getIdRacion())
                .orElseThrow(() -> new IllegalArgumentException("Ración no encontrada"));

        validarFechaEntrega(nuevaFechaEntrega, racion.getFechaVencimiento());

        existente.setFechaEntrega(nuevaFechaEntrega);
        return asistenciaRepository.save(existente);
    }

    public void eliminar(Long id) {
        Asistencia existente = buscarPorId(id);
        // Para simplificar, NO devolvemos stock a la ración al eliminar
        asistenciaRepository.delete(existente);
    }

    private void validarFechaEntrega(LocalDate fechaEntrega, LocalDate fechaVencimiento) {
        if (fechaEntrega == null) {
            throw new IllegalArgumentException("La fecha de entrega es obligatoria");
        }
        if (fechaVencimiento == null) {
            throw new IllegalArgumentException("La fecha de vencimiento de la ración no está definida");
        }
        // No puede ser posterior al vencimiento
        if (fechaEntrega.isAfter(fechaVencimiento)) {
            throw new IllegalArgumentException("La fecha de entrega no puede ser posterior a la fecha de vencimiento de la ración");
        }
    }
}
