package com.portfolio.e_commerceAPI.dtos;

import com.portfolio.e_commerceAPI.entities.Product;
import java.math.BigDecimal;

public record ProductResponseDTO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        String imageUrl,
        CategoryResponseDTO category
) {
    public ProductResponseDTO(Product inputData) {
        this(
                inputData.getId(),
                inputData.getName(),
                inputData.getDescription(),
                inputData.getPrice(),
                inputData.getStock(),
                inputData.getImageUrl(),
                new CategoryResponseDTO(inputData.getCategory())
        );
    }
}
