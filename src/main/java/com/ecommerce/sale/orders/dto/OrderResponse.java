package com.ecommerce.sale.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        long orderId,
        long productId,
        UUID userId,
        int quantity,
        Instant orderedAt,
        BigDecimal finalPrice
) {

}
