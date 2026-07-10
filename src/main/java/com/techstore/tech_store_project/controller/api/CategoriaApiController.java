package com.techstore.tech_store_project.controller.api;

import com.techstore.tech_store_project.model.Categoria;
import com.techstore.tech_store_project.repository.CategoriaRepository;
import com.techstore.tech_store_project.repository.ProductoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RF-04: API REST de categorías para el frontend React.
 */
@RestController
@RequestMapping("/api/categorias")
public class CategoriaApiController {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaApiController(CategoriaRepository categoriaRepository,
                                  ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @GetMapping
    public List<Map<String, Object>> listar() {
        return categoriaRepository.findAll().stream().map(this::toDto).toList();
    }

    // RF-04: Registrar categoría validando nombre único y generando código automático
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Categoria categoria) {
        if (categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El nombre es obligatorio."));
        }
        if (categoriaRepository.existsByNombreIgnoreCase(categoria.getNombre())) {
            return ResponseEntity.status(409).body(Map.of("mensaje", "Ya existe una categoría con ese nombre."));
        }
        long total = categoriaRepository.count() + 1;
        categoria.setCodigo(String.format("CAT-%02d", total));
        categoria.setActiva(true);
        categoriaRepository.save(categoria);
        return ResponseEntity.ok(toDto(categoria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Categoria cambios) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada: " + id));

        if (!existente.getNombre().equalsIgnoreCase(cambios.getNombre())
                && categoriaRepository.existsByNombreIgnoreCase(cambios.getNombre())) {
            return ResponseEntity.status(409).body(Map.of("mensaje", "Ya existe una categoría con ese nombre."));
        }
        existente.setNombre(cambios.getNombre());
        existente.setDescripcion(cambios.getDescripcion());
        categoriaRepository.save(existente);
        return ResponseEntity.ok(toDto(existente));
    }

    @PostMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id) {
        Categoria cat = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada: " + id));
        cat.setActiva(!cat.isActiva());
        categoriaRepository.save(cat);
        return ResponseEntity.ok(toDto(cat));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (productoRepository.countByCategoriaId(id) > 0) {
            return ResponseEntity.status(409)
                    .body(Map.of("mensaje", "No se puede eliminar: la categoría tiene productos asociados."));
        }
        categoriaRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private Map<String, Object> toDto(Categoria c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("codigo", c.getCodigo());
        m.put("nombre", c.getNombre());
        m.put("descripcion", c.getDescripcion());
        m.put("activa", c.isActiva());
        m.put("productos", productoRepository.countByCategoriaId(c.getId()));
        return m;
    }
}
