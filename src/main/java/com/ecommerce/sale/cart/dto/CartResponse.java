package com.ecommerce.sale.cart.dto;

import java.time.Instant;
import java.util.UUID;

public record CartResponse(
        Long cartId,
        Long flashSaleId,
        Long productSku,
        UUID userId,
        Integer quantity,
        Instant timestamp
) {

}
