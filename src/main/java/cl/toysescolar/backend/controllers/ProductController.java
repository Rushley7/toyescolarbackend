package cl.toysescolar.backend.controllers;

import cl.toysescolar.backend.models.Product;
import cl.toysescolar.backend.repositories.ProductRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/products")
@Tag(name = "Productos")
public class ProductController {
    private final ProductRepository repo;

    public ProductController(ProductRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Listar productos")
    @GetMapping
    public List<Map<String, Object>> list() {
        return repo.findAllByOrderByIdAsc().stream().map(p -> {
            java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("name", p.getName());
            m.put("description", p.getDescription() == null ? "" : p.getDescription());
            m.put("price", p.getPrice() == null ? 0 : p.getPrice());
            m.put("stock", p.getStock() == null ? 0 : p.getStock());
            m.put("category", p.getCategory() == null ? "" : p.getCategory());
            m.put("imageUrl", p.getImageUrl() == null ? "" : p.getImageUrl());
            return m;
        }).toList();
    }

    @Operation(summary = "Obtener producto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Optional<Product> opt = repo.findById(id);
        if (opt.isPresent()) {
            return ResponseEntity.ok(opt.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Producto no encontrado"));
    }

    @Operation(summary = "Crear producto")
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Product req) {
        Product p = repo.save(req);
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("id", p.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @Operation(summary = "Editar producto")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody Product req) {
        return repo.findById(id).map(p -> {
            p.setName(req.getName());
            p.setDescription(req.getDescription());
            p.setPrice(req.getPrice());
            p.setStock(req.getStock());
            p.setCategory(req.getCategory());
            p.setImageUrl(req.getImageUrl());
            repo.save(p);
            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("id", p.getId());
            return ResponseEntity.ok(body);
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Producto no encontrado")));
    }

    @Operation(summary = "Eliminar producto")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Producto no encontrado"));
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}