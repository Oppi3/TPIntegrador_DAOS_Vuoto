package ar.edu.daos.Vuoto.asistencias;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/asistencias")
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    public AsistenciaController(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    @GetMapping
    public List<Map<String, Object>> listarTodas() {
        return asistenciaService.listarTodas()
                .stream()
                .map(this::toResource)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        try {
            Asistencia asistencia = asistenciaService.buscarPorId(id);
            return ResponseEntity.ok(toResource(asistencia));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Asistencia nueva) {
        try {
            Asistencia creada = asistenciaService.crear(nueva);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResource(creada));
        } catch (IllegalArgumentException e) {
            // errores de validación: asistido/ración no existen, fecha mal, sin stock, etc.
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint opcional para cambiar solo la fecha de entrega
    @PutMapping("/{id}/fecha-entrega")
    public ResponseEntity<?> actualizarFechaEntrega(@PathVariable Long id,
                                                    @RequestBody String nuevaFechaTexto) {
        try {
            // Esperamos un string "YYYY-MM-DD"
            var nuevaFecha = java.time.LocalDate.parse(nuevaFechaTexto.replace("\"", ""));
            Asistencia actualizada = asistenciaService.actualizarSoloFecha(id, nuevaFecha);
            return ResponseEntity.ok(toResource(actualizada));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            asistenciaService.eliminar(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // ===== HATEOAS simple =====
    private Map<String, Object> toResource(Asistencia asistencia) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", asistencia.getId());
        data.put("idAsistido", asistencia.getIdAsistido());
        data.put("idRacion", asistencia.getIdRacion());
        data.put("fechaEntrega", asistencia.getFechaEntrega());

        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", "/asistencias/" + asistencia.getId());
        links.put("asistido", "/asistidos/" + asistencia.getIdAsistido());
        links.put("racion", "/raciones/" + asistencia.getIdRacion());
        // Link directo a la receta asociada a la ración (según pide el enunciado)
        links.put("receta", "/recetas/{recetaId-de-la-racion}");

        data.put("_links", links);
        return data;
    }
}
