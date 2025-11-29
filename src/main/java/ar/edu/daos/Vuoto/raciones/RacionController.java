package ar.edu.daos.Vuoto.raciones;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/raciones")
public class RacionController {

    private final RacionService racionService;

    public RacionController(RacionService racionService) {
        this.racionService = racionService;
    }

    @GetMapping
    public List<Map<String, Object>> listarTodas() {
        return racionService.listarTodas()
                .stream()
                .map(this::toResource)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        try {
            Racion racion = racionService.buscarPorId(id);
            return ResponseEntity.ok(toResource(racion));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Racion nueva) {
        try {
            Racion creada = racionService.crear(nueva);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResource(creada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Racion datos) {
        try {
            Racion actualizada = racionService.actualizar(id, datos);
            return ResponseEntity.ok(toResource(actualizada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            racionService.eliminar(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // ===== HATEOAS simple =====
    private Map<String, Object> toResource(Racion racion) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", racion.getId());
        data.put("stockPreparado", racion.getStockPreparado());
        data.put("stockRestante", racion.getStockRestante());
        data.put("recetaId", racion.getRecetaId());
        data.put("fechaPreparacion", racion.getFechaPreparacion());
        data.put("fechaVencimiento", racion.getFechaVencimiento());

        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", "/raciones/" + racion.getId());
        links.put("receta", "/recetas/" + racion.getRecetaId());

        data.put("_links", links);
        return data;
    }
}
