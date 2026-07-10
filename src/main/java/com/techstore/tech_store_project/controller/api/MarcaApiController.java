package com.techstore.tech_store_project.controller.api;

import com.techstore.tech_store_project.model.Marca;
import com.techstore.tech_store_project.repository.MarcaRepository;
import com.techstore.tech_store_project.repository.ProductoRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * API REST de marcas para el frontend React.
 */
@RestController
@RequestMapping("/api/marcas")
public class MarcaApiController {

    private final MarcaRepository marcaRepository;
    private final ProductoRepository productoRepository;

    public MarcaApiController(MarcaRepository marcaRepository,
                              ProductoRepository productoRepository) {
        this.marcaRepository = marcaRepository;
        this.productoRepository = productoRepository;
    }

    @GetMapping
    public List<Map<String, Object>> listar() {
        return marcaRepository.findAll().stream().map(this::toDto).toList();
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Marca marca) {
        if (marca.getNombre() == null || marca.getNombre().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El nombre es obligatorio."));
        }
        if (marcaRepository.existsByNombreIgnoreCase(marca.getNombre())) {
            return ResponseEntity.status(409).body(Map.of("mensaje", "Ya existe una marca con ese nombre."));
        }
        marca.setActiva(true);
        marcaRepository.save(marca);
        return ResponseEntity.ok(toDto(marca));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @RequestBody Marca cambios) {
        Marca existente = marcaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada: " + id));

        if (!existente.getNombre().equalsIgnoreCase(cambios.getNombre())
                && marcaRepository.existsByNombreIgnoreCase(cambios.getNombre())) {
            return ResponseEntity.status(409).body(Map.of("mensaje", "Ya existe una marca con ese nombre."));
        }
        existente.setNombre(cambios.getNombre());
        existente.setDescripcion(cambios.getDescripcion());
        marcaRepository.save(existente);
        return ResponseEntity.ok(toDto(existente));
    }

    @PostMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada: " + id));
        marca.setActiva(!marca.isActiva());
        marcaRepository.save(marca);
        return ResponseEntity.ok(toDto(marca));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        if (productoRepository.countByMarcaId(id) > 0) {
            return ResponseEntity.status(409)
                    .body(Map.of("mensaje", "No se puede eliminar: la marca tiene productos asociados."));
        }
        marcaRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private Map<String, Object> toDto(Marca m) {
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("id", m.getId());
        dto.put("nombre", m.getNombre());
        dto.put("descripcion", m.getDescripcion());
        dto.put("activa", m.isActiva());
        dto.put("productos", productoRepository.countByMarcaId(m.getId()));
        return dto;
    }
}
