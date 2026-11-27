package com.portfolio.e_commerceAPI.dtos;

import com.portfolio.e_commerceAPI.entities.OrderItem;
import java.math.BigDecimal;

public record OrderItemSummaryDTO(
        Long id,
        Integer quantity,
        BigDecimal price,
        Long productId,
        String productName
) {

    public OrderItemSummaryDTO(OrderItem inputData) {
        this(
                inputData.getId(),
                inputData.getQuantity(),
                inputData.getPrice(),
                inputData.getProduct().getId(),
                inputData.getProduct().getName()
        );
    }
}
