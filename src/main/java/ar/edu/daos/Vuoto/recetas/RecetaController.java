package ar.edu.daos.Vuoto.recetas;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recetas")
public class RecetaController {

    private final RecetaService recetaService;

    public RecetaController(RecetaService recetaService) {
        this.recetaService = recetaService;
    }

    @GetMapping
    public List<Map<String, Object>> listarTodas() {
        return recetaService.listarTodas()
                .stream()
                .map(this::toResource)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        try {
            Receta receta = recetaService.buscarPorId(id);
            return ResponseEntity.ok(toResource(receta));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Receta nueva) {
        try {
            Receta creada = recetaService.crear(nueva);
            return ResponseEntity.status(HttpStatus.CREATED).body(toResource(creada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Receta datos) {
        try {
            Receta actualizada = recetaService.actualizar(id, datos);
            return ResponseEntity.ok(toResource(actualizada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            recetaService.eliminar(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // ===== HATEOAS simple =====
    private Map<String, Object> toResource(Receta receta) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", receta.getId());
        data.put("nombre", receta.getNombre());
        data.put("pesoRacion", receta.getPesoRacion());
        data.put("caloriasPorRacion", receta.getCaloriasPorRacion());

        Map<String, String> links = new LinkedHashMap<>();
        // link a sí misma
        links.put("self", "/recetas/" + receta.getId());
        // link a las raciones de esa receta (preparaciones)
        links.put("preparaciones", "/raciones?recetaId=" + receta.getId());

        data.put("_links", links);
        return data;
    }
}
