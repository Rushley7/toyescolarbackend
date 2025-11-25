package cl.toysescolar.backend.services;

import cl.toysescolar.backend.dto.ProductDto;
import cl.toysescolar.backend.models.Product;

import java.util.List;

public interface ProductService {
    List<Product> list(String name, String category);
    Product getById(Long id);
    Product create(ProductDto dto);
    Product update(Long id, ProductDto dto);
    void delete(Long id);
}