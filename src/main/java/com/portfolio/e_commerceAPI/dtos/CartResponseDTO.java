package com.portfolio.e_commerceAPI.dtos;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDTO(
        Long id,
        List<CartItemResponseDTO> items,
        BigDecimal total
) {}
