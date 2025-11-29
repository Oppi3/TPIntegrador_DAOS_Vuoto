package ar.edu.daos.Vuoto.asistidos;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/asistidos")
public class AsistidoController {

    private final AsistidoService asistidoService;

    public AsistidoController(AsistidoService asistidoService) {
        this.asistidoService = asistidoService;
    }

    @GetMapping
    public List<Map<String, Object>> listarTodos() {
        return asistidoService.listarTodos()
                .stream()
                .map(this::toResource)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        try {
            Asistido asistido = asistidoService.buscarPorId(id);
            return ResponseEntity.ok(toResource(asistido));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Asistido nuevo) {
        try {
            Asistido creado = asistidoService.crear(nuevo);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResource(creado));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Asistido datos) {
        try {
            Asistido actualizado = asistidoService.actualizar(id, datos);
            return ResponseEntity.ok(toResource(actualizado));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            asistidoService.eliminar(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // ===== HATEOAS simple =====
    private Map<String, Object> toResource(Asistido asistido) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", asistido.getId());
        data.put("dni", asistido.getDni());
        data.put("nombreCompleto", asistido.getNombreCompleto());
        data.put("domicilio", asistido.getDomicilio());
        data.put("fechaNacimiento", asistido.getFechaNacimiento());
        data.put("edad", asistido.getEdad());
        data.put("idCiudad", asistido.getIdCiudad());

        Map<String, String> links = new LinkedHashMap<>();
        // link a sí mismo
        links.put("self", "/asistidos/" + asistido.getId());
        // link a sus asistencias (S03)
        links.put("asistencias", "/asistencias?asistidoId=" + asistido.getId());
        // link al servicio de ciudades (S00 / ya dado por el profe)
        links.put("ciudad", "/ciudades/" + asistido.getIdCiudad());

        data.put("_links", links);
        return data;
    }
}
