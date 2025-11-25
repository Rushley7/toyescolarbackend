package cl.toysescolar.backend.dto;

import lombok.Data;

@Data
public class ProductDto {
    private String name;
    private String description;
    private Integer price;
    private Integer stock;
    private String category;
    private String imageUrl;
}