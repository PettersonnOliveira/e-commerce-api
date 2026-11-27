package com.portfolio.e_commerceAPI.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record ProductRequestDTO(
        @NotBlank(message = "O nome do produto é obrigatório")
        String name,

        @NotBlank(message = "A descrição do produto é obrigatória")
        String description,

        @NotNull(message = "O preço é obrigatório")
        BigDecimal price,

        @NotNull(message = "O estoque é obrigatório")
        @PositiveOrZero(message = "O estoque não pode ser negativo")
        Integer stock,

        @NotNull(message = "A categoria é obrigatória")
        Long categoryId,

        String imageUrl
) {
}
