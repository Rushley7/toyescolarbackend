package cl.toysescolar.backend.services.impl;

import cl.toysescolar.backend.dto.ProductDto;
import cl.toysescolar.backend.models.Product;
import cl.toysescolar.backend.repositories.ProductRepository;
import cl.toysescolar.backend.services.ProductService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Product> list(String name, String category) {
        if (name != null && !name.isBlank()) {
            return productRepository.findByNameContainingIgnoreCase(name);
        }
        if (category != null && !category.isBlank()) {
            return productRepository.findByCategoryIgnoreCase(category);
        }
        return productRepository.findAll();
    }

    @Override
    public Product getById(Long id) {
        return productRepository.findById(id).orElseThrow();
    }

    @Override
    public Product create(ProductDto dto) {
        validateCreate(dto);
        Product p = Product.builder()
                .name(trim(dto.getName()))
                .description(trim(dto.getDescription()))
                .price(dto.getPrice())
                .stock(dto.getStock())
                .category(trim(dto.getCategory()))
                .imageUrl(trim(dto.getImageUrl()))
                .build();
        return productRepository.save(p);
    }

    @Override
    public Product update(Long id, ProductDto dto) {
        validateUpdate(dto);
        Product p = productRepository.findById(id).orElseThrow();
        if (dto.getName() != null) p.setName(trim(dto.getName()));
        if (dto.getDescription() != null) p.setDescription(trim(dto.getDescription()));
        if (dto.getPrice() != null) p.setPrice(dto.getPrice());
        if (dto.getStock() != null) p.setStock(dto.getStock());
        if (dto.getCategory() != null) p.setCategory(trim(dto.getCategory()));
        if (dto.getImageUrl() != null) p.setImageUrl(trim(dto.getImageUrl()));
        return productRepository.save(p);
    }

    @Override
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    private void validateCreate(ProductDto dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) throw new IllegalArgumentException("name requerido");
        if (dto.getPrice() == null || dto.getPrice() < 0) throw new IllegalArgumentException("price inválido");
        if (dto.getStock() == null || dto.getStock() < 0) throw new IllegalArgumentException("stock inválido");
        if (dto.getCategory() == null || dto.getCategory().trim().isEmpty()) throw new IllegalArgumentException("category requerido");
        if (dto.getImageUrl() != null && !dto.getImageUrl().trim().isEmpty()) validateImageUrl(dto.getImageUrl().trim());
    }

    private void validateUpdate(ProductDto dto) {
        if (dto.getName() != null && dto.getName().trim().isEmpty()) throw new IllegalArgumentException("name vacío");
        if (dto.getPrice() != null && dto.getPrice() < 0) throw new IllegalArgumentException("price inválido");
        if (dto.getStock() != null && dto.getStock() < 0) throw new IllegalArgumentException("stock inválido");
        if (dto.getCategory() != null && dto.getCategory().trim().isEmpty()) throw new IllegalArgumentException("category vacío");
        if (dto.getImageUrl() != null && dto.getImageUrl().trim().isEmpty()) throw new IllegalArgumentException("imageUrl vacío");
        if (dto.getImageUrl() != null) validateImageUrl(dto.getImageUrl().trim());
    }

    private void validateImageUrl(String url) {
        if (isFileName(url)) {
            warnIfMissingLocalImage(url);
        } else {
            if (!(url.startsWith("http://") || url.startsWith("https://") || url.startsWith("/"))) {
                throw new IllegalArgumentException("imageUrl debe ser nombre de archivo o URL");
            }
        }
    }

    private boolean isFileName(String url) {
        return !(url.startsWith("http://") || url.startsWith("https://") || url.startsWith("/"));
    }

    private boolean hasSupportedExtension(String url) {
        String lower = url.toLowerCase();
        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp");
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }

    private void warnIfMissingLocalImage(String filename) {
        try {
            ClassPathResource resource = new ClassPathResource("static/Images/" + filename);
            if (!resource.exists()) {
                log.warn("imageUrl '{}' no existe en static/Images (validación suave)", filename);
            }
        } catch (Exception e) {
            log.warn("Error verificando imageUrl '{}': {}", filename, e.getMessage());
        }
    }
}